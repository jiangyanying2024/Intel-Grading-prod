package org.grade.utils;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ObjectUtil;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClient;
import org.apache.commons.compress.compressors.CompressorException;
import org.grade.constant.ConstantPropertiesUtils;
import org.grade.model.entity.AnswerSheet;
import org.grade.model.entity.TestPaper;
import org.grade.service.IAnswerSheetService;
import org.grade.service.ITestPaperService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;

import static org.grade.constant.OSSConstants.*;
import static org.grade.constant.PythonConstants.QR_SCRIPT_PATH;

@Component
public class OSSUtil {
    @Resource
    private CompressUtil compressUtil;
    @Resource
    private ConstantPropertiesUtils constantPropertiesUtils;
    @Resource
    private IAnswerSheetService answerSheetService;
    @Resource
    private ITestPaperService testPaperService;

    /**
     * 上传图片
     * @param originalFilename
     * @param inputStream
     * @param fileUrl
     * @return
     * @throws IOException
     */
    public String upload(String originalFilename, InputStream inputStream, String fileUrl) throws IOException {
        String endpoint = constantPropertiesUtils.getEndpoint();
        String keyID = constantPropertiesUtils.getKeyId();
        String keySecret = constantPropertiesUtils.getKeySecret();
        String bucketName = constantPropertiesUtils.getBucketName();

        //避免重名，使用uuid+原文件后缀名
        if (originalFilename == null) {
            return "文件名为空";
        }
        // UUID生成文件名并拼接拓展名
        UUID uuid = UUID.randomUUID();
        String fileName = originalFilename.indexOf('.') == -1 ? uuid + originalFilename
                : uuid + originalFilename.substring(originalFilename.lastIndexOf("."));

        // 上传文件到 OSS
        OSS ossClient = new OSSClient(endpoint, keyID, keySecret);
        ossClient.putObject(bucketName, fileUrl + fileName, inputStream);

        // 文件访问路径
        String storagePath = URL_HTTPS + bucketName
                + URL_POINT + endpoint + FILE_SEPARATOR + fileUrl + fileName;
        // 关闭ossClient
        ossClient.shutdown();


        // 把上传到oss的路径返回
        return storagePath;
    }

    /**
     * 解压各班答题卡压缩包，并上传答题卡
     * @param originalFileName
     * @param inputStream
     * @throws IOException
     * @throws CompressorException
     */
    public void uploadSheets(String originalFileName, InputStream inputStream, String storageUrl, String paperId) throws IOException, CompressorException {
        // 将文件存储进temp
        Path tempFile = Files.createTempFile("temp", null);
        Files.copy(inputStream, tempFile, StandardCopyOption.REPLACE_EXISTING);
        // 获取源文件名
        if (originalFileName == null) {
            throw new RuntimeException("文件名为空！");
        }

        // 将原始文件名全部转为小写，便于比较格式
        String lowerCaseFileName = originalFileName.toLowerCase();
        // 调用将每个班级的压缩包解压，传入oss
        Map<String, InputStream> streamMap = compressUtil.decompress(tempFile, lowerCaseFileName);
        // 加锁保证原子性
        Integer sheetNum;
        synchronized (this) {
            // 获取当前已上传班级的答题卡数量
            sheetNum = testPaperService.lambdaQuery().eq(TestPaper::getPaperId, paperId).one().getSheetNum();
            if (ObjectUtil.isEmpty(sheetNum)) {
                sheetNum = 0;
            }
            // 将答题卡数量更新
            testPaperService.lambdaUpdate()
                    .set(TestPaper::getSheetNum, sheetNum + streamMap.size())
                    .eq(TestPaper::getPaperId, paperId)
                    .update();
        }
        for (Map.Entry<String, InputStream> entry : streamMap.entrySet()) {
            // 上传图片，并获取每张图片的存储路径
            String url = upload(entry.getKey(), entry.getValue(), storageUrl);
            // 调用py脚本，根据图片的条形码扫出学号
            String number = null;
            try {
                number = PyUtil.QrScript(QR_SCRIPT_PATH, url);
            } catch (RuntimeException e) {
                System.out.println(e.getMessage());
            }
            answerSheetService.save(new AnswerSheet(paperId, number, url, DateTime.now(), 0));
        }
    }
}
