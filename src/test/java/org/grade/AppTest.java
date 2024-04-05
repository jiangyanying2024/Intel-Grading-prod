package org.grade;

import cn.hutool.core.io.FileUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import org.grade.common.Result;
import org.grade.model.dto.Region.Point;
import org.grade.model.dto.Region.RegionPutScoreRequest;
import org.grade.utils.OSSUtil;
import org.grade.utils.PyUtil;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;

import static org.grade.constant.PythonConstants.SEG_SCRIPT_PATH;

@SpringBootTest
public class AppTest {
    @Resource
    private RabbitTemplate rabbitTemplate;
    @Resource
    private OSSUtil ossUtil;

    @Test
    public void main() {
        String url = "https://j816l9ab0bi4v5t9.aistudio-hub.baidu.com/ocr";
        String json = JSONUtil.toJsonStr("{\n" +
                "    \"title\": \"https://modox.oss-cn-hangzhou.aliyuncs.com/grade/region/西部第一高级中学/思想政治/7030223005/31b519ab-9e48-4323-9c4f-8b24807f6ee0.png\",\n" +
                "    \"student\": \"https://modox.oss-cn-hangzhou.aliyuncs.com/grade/region/西部第一高级中学/思想政治/7030223005/31b519ab-9e48-4323-9c4f-8b24807f6ee0.png\",\n" +
                "    \"answer\": \"https://modox.oss-cn-hangzhou.aliyuncs.com/grade/region/西部第一高级中学/思想政治/7030223005/31b519ab-9e48-4323-9c4f-8b24807f6ee0.png\"\n" +
                "}\n");
        HttpResponse execute = HttpUtil.createPost(url)
                .header("", "")
                .body(json)
                .execute();

        int status = execute.getStatus();
        System.out.println(status);
    }


    @Test
    public void mapper() {
        RegionPutScoreRequest request = new RegionPutScoreRequest();
        request.setRegionId("1769287679700172801");
        request.setRegionScore(1);
        String token = "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJncmRfdXNlciIsImlhdCI6MTcxMjE5NDA3MywiZXhwIjoxNzEyMjMwMDczLCJ1c2VySWQiOiIxNzU3Njk4NTc3NzIwNzgyODUwIn0.LwESYTiam9893za8307GEuOtUCbDWP3JxvKSdOeWrOA";
        HttpResponse execute = HttpRequest.post("http://localhost:8080/grading/region/putScore")
                .header("token", token)
                .body(JSONUtil.toJsonStr(request))
                .execute();
        System.out.println(execute.body());
    }

    @Test
    public void formTest() throws IOException {
        String fileUrl = "https://modox.oss-cn-hangzhou.aliyuncs.com/grade/region/西部第一高级中学/思想政治/7030223005/31b519ab-9e48-4323-9c4f-8b24807f6ee0.png";
        String suffix = fileUrl.substring(fileUrl.lastIndexOf('.'));
        byte[] bytes = HttpUtil.downloadBytes(fileUrl);

        Path tempFilePath = Files.createTempFile("fileTemp", suffix);
        Files.write(tempFilePath, bytes, StandardOpenOption.CREATE);


        HashMap<String, Object> paramMap = new HashMap<>();
        paramMap.put("file", tempFilePath.toFile());

        String url = "http://localhost:8080/grading/user/avatar";
        String token = "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJncmRfdXNlciIsImlhdCI6MTcxMjE5NDA3MywiZXhwIjoxNzEyMjMwMDczLCJ1c2VySWQiOiIxNzU3Njk4NTc3NzIwNzgyODUwIn0.LwESYTiam9893za8307GEuOtUCbDWP3JxvKSdOeWrOA";
        HttpResponse execute = HttpRequest.put(url)
                .header("token", token)
                .form(paramMap)
                .execute();
        System.out.println(execute.body());
    }
}
