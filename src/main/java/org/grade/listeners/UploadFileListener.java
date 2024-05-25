package org.grade.listeners;

import org.apache.commons.compress.compressors.CompressorException;
import org.grade.common.FileDTO;
import org.grade.model.entity.PaperImage;
import org.grade.model.entity.TestPaper;
import org.grade.service.IPaperImageService;
import org.grade.service.ITestPaperService;
import org.grade.utils.OSSUtil;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Map;

import static org.grade.constant.OSSConstants.FILE_SEPARATOR;

/**
 * 上传文件监听器，异步批量上传文件到云端
 */
@Component
public class UploadFileListener {
    @Resource
    private OSSUtil ossUtil;
    @Resource
    private IPaperImageService paperImageService;
    @Resource
    private ITestPaperService testPaperService;

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "paper.queue", durable = "true"),
            exchange = @Exchange(name = "upload.topic", type = ExchangeTypes.TOPIC),
            key = "upload.paper",
            arguments = @Argument(name = "x-queue-mode", value = "lazy")
    ))
    public void uploadPapers(FileDTO fileDTO) throws IOException {
        // 批量上传样卷
        for (Map.Entry<String, byte[]> file: fileDTO.getMap().entrySet()) {
            // 上传文件并获取oss地址
            String ossUrl = ossUtil.upload(file.getKey(), new ByteArrayInputStream(file.getValue()), fileDTO.getStorageUrl());
            paperImageService.save(new PaperImage(ossUrl, fileDTO.getPaperId()));
        }
        // 样卷全部上传成功后，更新状态
        testPaperService.lambdaUpdate()
                .set(TestPaper::getPaperStatus, 1)
                .eq(TestPaper::getPaperId, fileDTO.getPaperId())
                .update();
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "sheet.queue", durable = "true"),
            exchange = @Exchange(name = "upload.topic", type = ExchangeTypes.TOPIC),
            key = "upload.sheet",
            arguments = @Argument(name = "x-queue-mode", value = "lazy")
    ))
    public void uploadSheets(FileDTO fileDTO) throws IOException, CompressorException {

        // 上传每个班级的答题卡
        for (Map.Entry<String, byte[]> file: fileDTO.getMap().entrySet()) {
            // 获取班级名称
            String className = file.getKey().substring(0, file.getKey().indexOf('_'));
            // 拼接存储路径
            String storageUrl = fileDTO.getStorageUrl() +
                    className + FILE_SEPARATOR;
            ossUtil.uploadSheets(file.getKey(), new ByteArrayInputStream(file.getValue()),
                    storageUrl, fileDTO.getPaperId());
        }

        // 答题卡全部上传成功后，更新状态
        testPaperService.lambdaUpdate()
                .set(TestPaper::getSheetStatus, 1)
                .eq(TestPaper::getPaperId, fileDTO.getPaperId())
                .update();
    }
}
