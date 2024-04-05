package org.grade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.grade.common.Result;
import org.grade.model.dto.Task.TaskAddRequest;
import org.grade.model.dto.Task.TaskListRequest;
import org.grade.model.dto.Task.TaskPageRequest;
import org.grade.model.dto.User.TeacherInquireRequest;
import org.grade.model.entity.Task;

public interface ITaskService extends IService<Task> {
    Result addList(TaskAddRequest request);

    Result inquire(TaskListRequest request);

    Result teacherList(TeacherInquireRequest request);

    Result taskPage(TaskPageRequest request);
}
