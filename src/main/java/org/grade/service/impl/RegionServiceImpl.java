package org.grade.service.impl;

import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.grade.common.Result;
import org.grade.mapper.RegionMapper;
import org.grade.mapper.UserMapper;
import org.grade.model.dto.Region.*;
import org.grade.model.entity.AnswerSheet;
import org.grade.model.entity.Region;
import org.grade.model.entity.Template;
import org.grade.model.entity.TestPaper;
import org.grade.model.vo.RegionVO;
import org.grade.model.vo.ScoreAndContent;
import org.grade.model.vo.ScoreVO;
import org.grade.service.IAnswerSheetService;
import org.grade.service.IRegionService;
import org.grade.service.ITemplateService;
import org.grade.service.ITestPaperService;
import org.grade.utils.OSSUtil;
import org.grade.utils.PyUtil;
import org.grade.utils.SecurityUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import static org.grade.constant.OSSConstants.*;
import static org.grade.constant.PythonConstants.SEG_SCRIPT_PATH;

@Service
public class RegionServiceImpl extends ServiceImpl<RegionMapper, Region> implements IRegionService {
    @Resource
    private IAnswerSheetService answerSheetService;
    @Resource
    private ITestPaperService testPaperService;
    @Resource
    private ITemplateService templateService;
    @Resource
    private OSSUtil ossUtil;
    @Resource
    private UserMapper userMapper;
    @Override
    @Transactional
    public Result addRegion(RegionAddRequest request, MultipartFile[] files) throws IOException {
        // 1.将坐标点数组转为json字符串存入testPaper表中
        List<Point> pointList = request.getPointList();
        String jsonPoint = JSONUtil.toJsonStr(pointList);
        boolean update = testPaperService.lambdaUpdate()
                .eq(TestPaper::getPaperId, request.getPaperId())
                .set(TestPaper::getPaperPoint, jsonPoint).update();
        if (BooleanUtil.isFalse(update)) {
            return Result.fail("坐标点更新失败");
        }

        // 2.将空白模板上传至阿里云oss
        // todo 可能有多个模板
        String paperId = request.getPaperId();
        // 2.1.遍历所有模板文件
        for (MultipartFile file : files) {
            try {
                String filename = file.getOriginalFilename();
                InputStream inputStream = file.getInputStream();
                String storageUrl = URL_STORAGE_TEMPLATE + paperId + FILE_SEPARATOR;
                // 2.2.获取存储路径
                String imageUrl = ossUtil.upload(filename, inputStream, storageUrl);
                Template build = Template.builder()
                        .paperId(paperId)
                        .tmpImage(imageUrl).build();
                // 2.3.构建wrapper，如果存在就更新，不存在则创建
                LambdaQueryWrapper<Template> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(Template::getPaperId, paperId);

                templateService.saveOrUpdate(build, wrapper);
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        }
        // 3.获取该题组所有答题卡
        List<AnswerSheet> list = answerSheetService.lambdaQuery()
                .eq(AnswerSheet::getPaperId, request.getPaperId()).list();
        // 3.1.如果没有学生答题卡，则返回错误
        if (list.size() == 0) {
            return Result.fail("不存在学生答题卡");
        }
        if (pointList.size() == 0) {
            return Result.fail("请先划分阅卷区域");
        }
        // 4.遍历所有学生答题卡
        // 4.1.获取学校名和学科
        TestPaper testPaper = testPaperService.lambdaQuery()
                .eq(TestPaper::getPaperId, request.getPaperId())
                .one();
        String schoolName = testPaper.getSchoolName();
        String paperSubject = testPaper.getPaperSubject();

        for (AnswerSheet sheet: list) {
            // 4.1.获取每个答题卡image、imageUrl和studentNumber
            String imageUrl = sheet.getImageUrl();
            // 4.2.拼接存储url
            String storageUrl = URL_STORAGE_REGION
                    + schoolName + FILE_SEPARATOR + paperSubject + FILE_SEPARATOR
                    + sheet.getStudentNumber() + FILE_SEPARATOR;
            // 4.3.获取文件名
            String fileName = sheet.getImageUrl()
                    .substring(sheet.getImageUrl().lastIndexOf('/'));
            int num = 0;
            // 4.4.迭代坐标集合，调用Python脚本，将每一张答题卡进行截取
            for (Point point : pointList) {
                num += 1;
                String jsonStr = JSONUtil.toJsonStr(point);
                byte[] bytes = PyUtil.SegScript(SEG_SCRIPT_PATH, jsonStr, imageUrl);
                // 获取python脚本传递的byte流
                String regionUrl = ossUtil.upload(fileName, new ByteArrayInputStream(bytes), storageUrl);

                // 判断是否存在过被分割的答题卡，若存在，进行更新
                boolean isUpdate = lambdaUpdate()
                        .eq(Region::getSheetId, sheet.getSheetId())
                        .eq(Region::getRegionNumber, num)
                        .set(Region::getRegionImage, regionUrl)
                        .update();
                if (BooleanUtil.isTrue(isUpdate)) {
                    continue;
                }

                // 将region传入数据库
                Region build = Region.builder()
                        .sheetId(sheet.getSheetId())
                        .regionImage(regionUrl)
                        .regionScore(0)
                        .regionNumber(num).build();
                save(build);
            }
        }

        return Result.ok("上传完毕");
    }

    @Override
    public Result imageList(RegionListRequest request) {
        // 根据userId，paperId和regionNumber，获取需要阅的图片集
        // 1.前置准备
        // 1.1.获取paperId、regionNumber和userId，定义map存储区域
        List<RegionVO> list = new ArrayList<>();
        String paperId = request.getPaperId();
        Integer regionNumber = request.getRegionNumber();
        String userId = request.getUserId();
        // 1.2.stream流获取答题卡Id集合
        List<String> sheetIds = answerSheetService.lambdaQuery()
                .eq(AnswerSheet::getPaperId, paperId).list()
                .stream().map(x -> x.getSheetId()).collect(Collectors.toList());
        // 1.3.根据sheetIds集合和regionNumber、userId获取需要评阅的对应区域
        for (String sheetId : sheetIds) {
            Region region = lambdaQuery()
                    .eq(Region::getSheetId, sheetId)
                    .eq(Region::getRegionNumber, regionNumber)
                    .isNotNull(Region::getUserId)
                    .eq(Region::getUserId, userId)
                    .one();
            if (ObjectUtil.isNull(region)) {
                continue;
            }
            RegionVO build = RegionVO.builder()
                    .regionImage(region.getRegionImage())
                    .isGraded(region.getIsGraded())
                    .regionId(region.getRegionId()).build();
            list.add(build);
        }
        if (list.isEmpty()) {
            return Result.fail("该题组尚未划分区域");
        }

        return Result.ok(list);
    }

    @Override
    public Result getScore(RegionGetScoreRequest request) {
        String regionId = request.getRegionId();
        // 获取评分
        Integer regionScore = lambdaQuery().eq(Region::getRegionId, regionId)
                .one().getRegionScore();
        return Result.ok(regionScore);
    }

    @Override
    public Result putScore(RegionPutScoreRequest request) {
        String regionId = request.getRegionId();
        Integer regionScore = request.getRegionScore();
        boolean update = lambdaUpdate()
                .eq(Region::getRegionId, regionId)
                .set(Region::getRegionScore, regionScore)
                .set(Region::getIsGraded, true).update();
        if (!update) {
            return Result.fail("更新失败");
        }
        return Result.ok("更新成功");
    }

    @Override
    public Result getNumber(RegionGetNumberRequest request) {
        String paperId = request.getPaperId();
        Integer regionNumber = request.getRegionNumber();
        String userId = request.getUserId();
        int num = 0;
        // 根据paperId查询所有答题卡
        List<String> sheetIds = answerSheetService.lambdaQuery()
                .eq(AnswerSheet::getPaperId, paperId).list()
                .stream().map(x -> x.getSheetId()).collect(Collectors.toList());

        for (String sheetId : sheetIds) {
            Region region = lambdaQuery()
                    .eq(Region::getSheetId, sheetId)
                    .eq(Region::getRegionNumber, regionNumber)
                    .isNotNull(Region::getUserId)
                    .eq(Region::getUserId, userId)
                    .one();
            if (ObjectUtil.isNotNull(region) && BooleanUtil.isTrue(region.getIsGraded())) {
                num++;
            }
        }

        return Result.ok(num);
    }
    @Value("${api.grade.url}")
    private String GRADE_URL;
    @Value("${api.grade.request.header}")
    private String GRADE_REQUEST_HEADER;
    @Value("${api.grade.request.secret}")
    private String GRADE_REQUEST_SECRET;
    @Override
    public Result putIntelScore(RegionIntelScoreRequest request, MultipartFile images) {
        // 1.获取对应参数
        String regionImage = request.getRegionImage();
        String regionId = request.getRegionId();
        String filename = images.getOriginalFilename();

        // 2.与算法接口进行联调
        ScoreVO scoreVO = null;
        try {
            // 2.1.获取学生答案和标准答案的二进制
            byte[] studentBytes = HttpUtil.downloadBytes(regionImage);
            byte[] answerBytes = images.getBytes();
            // 2.2.获取学生答案的前缀
            if (filename == null) {
                throw new RuntimeException("文件名为空");
            }
            String suffix1 = regionImage.substring(regionImage.lastIndexOf('.'));
            String suffix2 = filename.substring(filename.lastIndexOf('.'));


            // 2.3.将图片写入临时文件
            Path tempStudentPath = Files.createTempFile("studentTemp", suffix1);
            Path tempAnswerPath = Files.createTempFile("answerTemp", suffix2);
            Files.write(tempStudentPath, studentBytes, StandardOpenOption.CREATE);
            Files.write(tempAnswerPath, answerBytes, StandardOpenOption.CREATE);

            // 2.4.将临时文件转为File
            File student = tempStudentPath.toFile();
            File answer = tempAnswerPath.toFile();

            // 3.利用hutool工具的HttpRequest请求调用python接口
            String url = GRADE_URL;
            HashMap<String, Object> paramMap = new HashMap<>();
            paramMap.put("student", student);
            paramMap.put("answer", answer);
            HttpResponse execute = HttpRequest.post(url)
                    .header(GRADE_REQUEST_HEADER, GRADE_REQUEST_SECRET)
                    .form(paramMap)
                    .execute();
            if (ObjectUtil.isNull(execute)) {
                throw new RuntimeException("调用结果为空");
            }

            // 3.1.判断接口是否调用成功
            int status = execute.getStatus();
            if (status != 200) {
                return Result.fail("执行失败，错误码：" + status);
            }
            // 3.2.将返回值转为Bean，存入数据库中
            String json = execute.body();
            scoreVO = JSONUtil.toBean(json, ScoreVO.class);

            boolean update = lambdaUpdate()
                    .eq(Region::getRegionId, regionId)
                    .set(Region::getRegionScore, scoreVO.getScore())
                    .set(Region::getIsGraded, true)
                    .set(Region::getRegionContent, scoreVO.getContent()).update();

            // 3.4.回收临时文件
            Files.delete(tempStudentPath);
            Files.delete(tempAnswerPath);

            if (BooleanUtil.isFalse(update)) {
                throw new RuntimeException("评分细则保存失败");
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return Result.ok(scoreVO);
    }

    @Override
    public Result getContent(RegionGetContentRequest request) {
        String regionId = request.getRegionId();
        // 获取评分
        String content = lambdaQuery().eq(Region::getRegionId, regionId)
                .one().getRegionContent();
        return Result.ok(content);
    }

    @Override
    public Result regionList(RegionImageRequest request) {
        // 前置准备
        String paperId = request.getPaperId();
        String userId = SecurityUtil
                .getUserFromHolder().getUserId();
        String studentNumber = userMapper.getStudentNumber(userId);
        // 查询数据库，获取sheetId
        String sheetId = answerSheetService.lambdaQuery()
                .eq(AnswerSheet::getPaperId, paperId)
                .eq(AnswerSheet::getStudentNumber, studentNumber)
                .one().getSheetId();

        List<RegionVO> collect = lambdaQuery()
                .eq(Region::getSheetId, sheetId).list().stream()
                .map(region -> new RegionVO(region.getRegionId(), region.getIsGraded(), region.getRegionImage()))
                .collect(Collectors.toList());

        return Result.ok(collect);
    }

    @Override
    public Result getContentAndScore(RegionContentRequest request) {
        String regionId = request.getRegionId();

        Region one = lambdaQuery()
                .eq(Region::getRegionId, regionId)
                .one();
        ScoreAndContent build = ScoreAndContent.builder()
                .score(one.getRegionScore())
                .content(one.getRegionContent())
                .build();
        return Result.ok(build);
    }

}
