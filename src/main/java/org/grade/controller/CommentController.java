package org.grade.controller;

import org.grade.common.Result;
import org.grade.model.dto.Comment.IntelCommentRequest;
import org.grade.model.dto.Comment.KnowledgeExtendRequest;
import org.grade.model.dto.Comment.PutCommentRequest;
import org.grade.model.dto.Comment.QusetionComment;
import org.grade.model.dto.User.StudentInquireRequest;
import org.grade.service.ICommentService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/comment")
public class CommentController {
    @Resource
    private ICommentService commentService;

    @GetMapping("/selectClass")
    public Result selectClass() {
        return commentService.selectClass();
    }

    @PostMapping("/studentList")
    public Result studentList(@RequestBody StudentInquireRequest request) {
        return commentService.studentList(request);
    }

    @PostMapping("/intelComment")
    public Result intelComment(@RequestBody IntelCommentRequest request) {
        return commentService.intelComment(request);
    }

    @PostMapping("/put")
    public Result putComment(@RequestBody PutCommentRequest request) {
        return commentService.putComment(request);
    }

    @PostMapping("/extend")
    public Result extend(@RequestBody KnowledgeExtendRequest request) {
        return commentService.extend(request);
    }

//    获取该学生所有考试试卷和当前试卷学情扩展内容
    @PostMapping("/paperList")
    public Result paperList(@RequestBody QusetionComment request){return commentService.paperList(request);}

//    获取该试卷学情扩展的所有记录
    @PostMapping("/question")
    public Result question(@RequestBody QusetionComment request){return commentService.question(request);}

//    修改或者添加该试卷的知识拓展
    @PostMapping("/change")
    public Result change(@RequestBody QusetionComment request){return commentService.change(request);}
}
