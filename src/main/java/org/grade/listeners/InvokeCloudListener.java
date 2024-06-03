package org.grade.listeners;

import cn.hutool.core.util.BooleanUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONUtil;
import org.grade.bean.dto.IntelGradingDTO;
import org.grade.common.ServiceException;
import org.grade.model.Region;
import org.grade.bean.dto.ScoreDTO;
import org.grade.service.IRegionService;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Base64;
import java.util.HashMap;

@Component
public class InvokeCloudListener {
    @Resource
    private IRegionService regionService;
    @Value("${api.grade.url}")
    private String GRADE_URL;
    @Value("${api.grade.request.header}")
    private String GRADE_REQUEST_HEADER;
    @Value("${api.grade.request.secret}")
    private String GRADE_REQUEST_SECRET;

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "grade.queue", durable = "true"),
            exchange = @Exchange(name = "intel.topic", type = ExchangeTypes.TOPIC),
            key = "intel.grade",
            arguments = @Argument(name = "x-queue-mode", value = "lazy")
    ))
    public void intelGrading(IntelGradingDTO gradingDTO) {
        // 3.利用hutool工具的HttpRequest请求调用python接口
        String url = GRADE_URL;

        // 解码Base64字符串
        String studentBase64 = (String) gradingDTO.getParamMap().get("student");
        String answerBase64 = (String) gradingDTO.getParamMap().get("answer");

        byte[] studentBytes = Base64.getDecoder().decode(studentBase64);
        byte[] answerBytes = Base64.getDecoder().decode(answerBase64);

        try {
            Path tempStudentPath = Files.createTempFile("studentTemp", null);
            Path tempAnswerPath = Files.createTempFile("answerTemp", null);
            Files.write(tempStudentPath, studentBytes, StandardOpenOption.CREATE);
            Files.write(tempAnswerPath, answerBytes, StandardOpenOption.CREATE);

            File student = tempStudentPath.toFile();
            File answer = tempAnswerPath.toFile();

            HashMap<String, Object> paramMap = new HashMap<>();
            paramMap.put("student", student);
            paramMap.put("answer", answer);

            HttpResponse execute = HttpRequest.post(url)
                    .header(GRADE_REQUEST_HEADER, GRADE_REQUEST_SECRET)
                    .form(paramMap)
                    .execute();

            // 3.1.判断接口是否调用成功
            int status = execute.getStatus();
            if (status != 200) {
                throw new ServiceException("执行失败，错误码：" + status);
            }
            // 3.2.将返回值转为Bean，存入数据库中
            String json = execute.body();
            ScoreDTO scoreDTO = JSONUtil.toBean(json, ScoreDTO.class);

            boolean update = regionService.lambdaUpdate()
                    .eq(Region::getRegionId, gradingDTO.getRegionId())
                    .set(Region::getRegionScore, scoreDTO.getScore())
                    .set(Region::getIsGraded, true)
                    .set(Region::getRegionContent, scoreDTO.getContent()).update();

            if (BooleanUtil.isFalse(update)) {
                throw new RuntimeException("评分细则保存失败");
            }

            // 删除临时文件
            Files.delete(tempStudentPath);
            Files.delete(tempAnswerPath);
        } catch (Exception e) {
            throw new RuntimeException("文件处理失败", e);
        }
    }
}
