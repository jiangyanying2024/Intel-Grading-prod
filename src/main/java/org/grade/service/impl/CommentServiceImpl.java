package org.grade.service.impl;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.grade.common.Result;
import org.grade.mapper.CommentMapper;
import org.grade.mapper.QuestionMapper;
import org.grade.mapper.UserMapper;
import org.grade.model.dto.Comment.IntelCommentRequest;
import org.grade.model.dto.Comment.KnowledgeExtendRequest;
import org.grade.model.dto.Comment.PutCommentRequest;
import org.grade.model.dto.Comment.QusetionComment;
import org.grade.model.dto.User.StudentInquireRequest;
import org.grade.model.entity.AnswerSheet;
import org.grade.model.entity.Comment;
import org.grade.model.entity.Question;
import org.grade.model.entity.TestPaper;
import org.grade.model.vo.StudentVO;
import org.grade.service.ICommentService;
import org.grade.service.ITestPaperService;
import org.grade.utils.SecurityUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.List;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements ICommentService {
    @Resource
    private UserMapper userMapper;
    @Resource
    private QuestionMapper questionMapper;
    @Resource
    private AnswerSheetServiceImpl answerSheetService;
    @Resource
    private ITestPaperService testPaperService;

    @Override
    public Result selectClass() {
        String userId = SecurityUtil
                .getUserFromHolder().getUserId();
        String classStr = userMapper.selectClass(userId);
        List<String> classList = JSONUtil.toList(classStr, String.class);

        if (classList.isEmpty()) {
            return Result.fail("该老师未教授任何班级");
        }
        return Result.ok(classList);
    }

    @Override
    public Result studentList(StudentInquireRequest request) {
        // 获取班级和学校
        String studentClass = request.getStudentClass();
        String userSchool = SecurityUtil
                .getUserFromHolder().getUserSchool();

        List<StudentVO> list = userMapper.studentList(studentClass, userSchool);
        if (list.isEmpty()) {
            return Result.fail("该班级学生尚未注册账号");
        }
        return Result.ok(list);
    }

    @Value("${api.comment.url}")
    private String COMMENT_URL;
    @Value("${api.comment.request.header}")
    private String COMMENT_REQUEST_HEADER;
    @Value("${api.comment.request.secret}")
    private String COMMENT_REQUEST_SECRET;
    @Override
    public Result intelComment(IntelCommentRequest request) {
        // 拼接请求参数，获取request中的数据
        String name = request.getUserName();

        StringBuilder sb = new StringBuilder();
        sb.append("学生名字叫");
        sb.append(name);
        sb.append(", ");
        for (String tag : request.getTags()) {
            sb.append(tag);
            sb.append(',');
        }
        sb.deleteCharAt(sb.length() - 1);

        HashMap<String, Object> paramMap = new HashMap<>();
        paramMap.put("student", sb.toString());

        HttpResponse execute = HttpRequest.post(COMMENT_URL)
                .header(COMMENT_REQUEST_HEADER, COMMENT_REQUEST_SECRET)
                .form(paramMap)
                .execute();

        if (execute.getStatus() != 200) {
            return Result.fail("云端调用失败");
        }

        return Result.ok(execute.body());
    }

    @Override
    public Result putComment(PutCommentRequest request) {
        String userId = request.getUserId();

        QueryWrapper<Comment> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);

        Comment build = Comment.builder()
                .commentContent(request.getCommentContent())
                .commentName(request.getCommentName())
                .userId(userId)
                .build();
        boolean flag = saveOrUpdate(build, wrapper);
        if (!flag) {
            return Result.fail("更新失败");
        }

        return Result.ok("评语保存成功");
    }

    @Value("${api.extend.url}")
    private String EXTEND_URL;
    @Value("${api.extend.request.header}")
    private String EXTEND_REQUEST_HEADER;
    @Value("${api.extend.request.secret}")
    private String EXTEND_REQUEST_SECRET;
    @Override
    public Result extend(KnowledgeExtendRequest request) {
        // 获取paperId和studentNumber
        String paperId = request.getPaperId();
        String userId = SecurityUtil
                .getUserFromHolder().getUserId();
        String studentNumber = userMapper.getStudentNumber(userId);
        // 获取答题卡图片数据流
        String imageUrl = answerSheetService.lambdaQuery()
                .eq(AnswerSheet::getPaperId, paperId)
                .eq(AnswerSheet::getStudentNumber, studentNumber)
                .one().getImageUrl();
        byte[] imageBytes = HttpUtil.downloadBytes(imageUrl);
        String suffix = imageUrl.substring(imageUrl.lastIndexOf('.'));
        String body = null;
        try {
            // 存入临时文件
            Path tempImagePath = Files.createTempFile("imageTemp", suffix);
            Files.write(tempImagePath, imageBytes, StandardOpenOption.CREATE);
            // 从临时文件中获取file
            File student = tempImagePath.toFile();

            String url = EXTEND_URL;
            HashMap<String, Object> paramMap = new HashMap<>();
            paramMap.put("student", student);
            HttpResponse execute = HttpRequest.post(url)
                    .header(EXTEND_REQUEST_HEADER, EXTEND_REQUEST_SECRET)
                    .form(paramMap)
                    .execute();

            int status = execute.getStatus();
            if (status != 200) {
                return Result.fail("执行失败，错误码：" + status);
            }

            body = execute.body();

            Files.delete(tempImagePath);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return Result.ok(body);
    }

    @Override
    public Result paperList(QusetionComment request){
//      获取学生id
        String userId = SecurityUtil
                .getUserFromHolder().getUserId();

        // 1.构建查询条件，根据schoolName查询样卷（本校管理者只能查询本校试卷）
        // 1.1.获取schoolName
        String schoolName = request.getSchoolName();
        // 1.2.构建查询条件
        QueryWrapper<TestPaper> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("school_name", schoolName)
                .eq("paper_subject",request.getPaperSubject())
                .orderByDesc("create_time");

        List<TestPaper> testPaperPage = testPaperService.list(queryWrapper);

        // 5.打印查询结果
        System.out.println("-------------------------------");
        System.out.println(testPaperPage); // 获取查询结果列表
        System.out.println("-------------------------------");
        // 4.如果查询不到数据
        if (testPaperPage.isEmpty()) {
            return Result.fail("您所在的学校尚未上传过样卷");
        }

        // 5.打印查询结果
        System.out.println("-------------------------------");
        System.out.println(testPaperPage); // 获取查询结果列表
        System.out.println("-------------------------------");

//        // 6.新建返回对象
        QusetionComment qusetionComment = new QusetionComment();
        // 7.将试卷列表放入新建对象中
        qusetionComment.setTestPaperPage(testPaperPage);
        // 8.查询该试卷的考情分析记录
        LambdaQueryWrapper<Question> lqw = new LambdaQueryWrapper<>();
        lqw.eq(Question::getPaperId,request.getPaperId())
           .eq(Question::getUserId,userId);
        // 9.新建question对象
        Question question = questionMapper.selectOne(lqw);
        System.out.println(("==================================="));
        System.out.println(userId);
        System.out.println(request.getPaperId());
        System.out.println(("==================================="));
        // 10.将question对象加入返回对象
        qusetionComment.setQuestion(question);

        return Result.ok(qusetionComment);

    }

    //    获取该试卷学情扩展的所有记录
    @Override
    public Result question(QusetionComment request){
        //      获取学生id
        String userId = SecurityUtil
                .getUserFromHolder().getUserId();

        // 查询该试卷的考情分析记录
        LambdaQueryWrapper<Question> lqw = new LambdaQueryWrapper<>();
        lqw.eq(Question::getPaperId,request.getPaperId())
                .eq(Question::getUserId,userId);
        // 新建question对象
        Question question = questionMapper.selectOne(lqw);
        //将字符串转化成json对象
        if(question!=null){
            JSONArray jsonArray = new JSONArray(question.getQuestionContent());
            return Result.ok(jsonArray);
        }
        return Result.ok(question);
    }

    //    修改或者添加该试卷的知识拓展
    @Override
    public Result change(QusetionComment request){
        //      获取学生id
        String userId = SecurityUtil
                .getUserFromHolder().getUserId();
        System.out.println("++++++++++++++++++++++++++++++++++");
        System.out.println(request.getPaperContent());
        JSONArray jsonArray = new JSONArray(request.getPaperContent());
        String paperContent = jsonArray.toString();
        //新建一个question，并且放入所有数据
        Question question = new Question();
        question.setPaperId(request.getPaperId());
        question.setUserId(userId);
        question.setQuestionContent(paperContent);
        // 构建更新条件
        QueryWrapper<Question> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("paper_id", request.getPaperId());

        // 检查记录是否存在
        int existingRecords = questionMapper.selectCount(queryWrapper);
        if (existingRecords > 0) {
            // 如果记录存在，则更新
            int rowsAffected = questionMapper.update(question, queryWrapper);
            if (rowsAffected > 0) {
                return Result.ok("修改成功"); // 更新成功
            }
        }
        if (existingRecords <= 0) {
            // 如果记录不存在，则插入
            int rowsInserted = questionMapper.insert(question);
            if (rowsInserted > 0) {
                return Result.ok("新建成功"); // 插入新数据成功
            }
        }
        return Result.fail("出大事了");
    }
}
