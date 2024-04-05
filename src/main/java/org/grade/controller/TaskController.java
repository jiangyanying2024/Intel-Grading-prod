package org.grade.controller;

import org.grade.common.Result;
import org.grade.model.dto.Task.TaskAddRequest;
import org.grade.model.dto.Task.TaskListRequest;
import org.grade.model.dto.Task.TaskPageRequest;
import org.grade.model.dto.User.TeacherInquireRequest;
import org.grade.service.ITaskService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/task")
public class TaskController {
    @Resource
    private ITaskService taskService;

    @PostMapping("/teacherList")
    public Result teacher(@RequestBody TeacherInquireRequest request) {
        return taskService.teacherList(request);
    }

    @PostMapping("/addList")
    public Result addList(@RequestBody TaskAddRequest request) {
        return taskService.addList(request);
    }

    @PostMapping("/taskList")
    public Result inquire(@RequestBody TaskListRequest request){
        return taskService.inquire(request);
    }

    @PostMapping("/taskPage")
    public Result taskPage(@RequestBody TaskPageRequest request){
        return taskService.taskPage(request);
    }
}
