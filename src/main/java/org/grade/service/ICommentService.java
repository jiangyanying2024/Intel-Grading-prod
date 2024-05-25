package org.grade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.grade.common.Result;
import org.grade.model.dto.Comment.IntelCommentRequest;
import org.grade.model.dto.Comment.KnowledgeExtendRequest;
import org.grade.model.dto.Comment.PutCommentRequest;
import org.grade.model.dto.Comment.QusetionComment;
import org.grade.model.dto.User.StudentInquireRequest;
import org.grade.model.entity.Comment;

public interface ICommentService extends IService<Comment> {
    Result selectClass();

    Result studentList(StudentInquireRequest request);

    Result intelComment(IntelCommentRequest request);

    Result putComment(PutCommentRequest request);

    Result extend(KnowledgeExtendRequest request);

    Result paperList(QusetionComment request);
    Result question(QusetionComment request);
    Result change(QusetionComment request);

}
