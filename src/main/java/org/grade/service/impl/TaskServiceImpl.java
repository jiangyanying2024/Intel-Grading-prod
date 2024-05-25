package org.grade.service.impl;

import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.grade.common.Result;
import org.grade.mapper.TaskMapper;
import org.grade.mapper.TeacherMapper;
import org.grade.mapper.UserMapper;
import org.grade.model.dto.Task.TaskAddRequest;
import org.grade.model.dto.Task.TaskListRequest;
import org.grade.model.dto.Task.TaskPageRequest;
import org.grade.model.dto.User.TeacherInquireRequest;
import org.grade.model.entity.*;
import org.grade.model.vo.TaskVO;
import org.grade.model.vo.TeacherVO;
import org.grade.service.IAnswerSheetService;
import org.grade.service.IRegionService;
import org.grade.service.ITaskService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> implements ITaskService {
    @Resource
    private UserMapper userMapper;
    @Resource
    private TeacherMapper teacherMapper;
    @Resource
    private IAnswerSheetService answerSheetService;
    @Resource
    private IRegionService regionService;
    @Override
    @Transactional
    public Result addList(TaskAddRequest request) {
        // 开启事务，如果出现异常，全部回滚
        // 1.前置准备
        // 1.1.获取paperId和regionNumber，定义map存储区域
        List<Region> list = new ArrayList<>();
        String paperId = request.getTaskList().get(0).getPaperId();
        Integer regionNumber = request.getTaskList().get(0).getRegionNumber();
        // 1.2.stream流获取答题卡Id集合
        List<String> sheetIds = answerSheetService.lambdaQuery()
                .eq(AnswerSheet::getPaperId, paperId).list()
                .stream().map(x -> x.getSheetId()).collect(Collectors.toList());
        if (sheetIds.isEmpty()) {
            return Result.fail("该题组不存在答题卡");
        }
        // 1.3.根据sheetIds集合和regionNumber获取需要评阅的对应区域
        for (String sheetId : sheetIds) {
            Region region = regionService.lambdaQuery()
                    .eq(Region::getSheetId, sheetId)
                    .eq(Region::getRegionNumber, regionNumber).one();
            list.add(region);
        }
        if (list.isEmpty()) {
            return Result.fail("该题组尚未划分区域");
        }
        // 2.迭代器迭代每个角色
        Iterator<Task> iterator = request.getTaskList().iterator();
        while (iterator.hasNext()) {
            // 2.1.获取list的每个元素，设置
            Task task = iterator.next();
            task.setCompletedNum(0);
            boolean save = save(task);
            if (BooleanUtil.isFalse(save)) {
                throw new RuntimeException("插入异常");
            }
            // 2.2.遍历map，为每个角色分配区域
            int num = 0;
            for (Region region: list) {
                // 如果已经分配过，跳过
                String userId = regionService.lambdaQuery()
                        .eq(Region::getRegionId, region.getRegionId()).one().getUserId();
                if (StrUtil.isNotBlank(userId)) {
                    continue;
                }
                // 如果分配完毕，结束循环
                if (Integer.compare(num, task.getTaskNum()) != -1) {
                    break;
                }
                // 为老师分配区域
                region.setUserId(task.getUserId());
                boolean update = regionService.lambdaUpdate()
                        .eq(Region::getRegionId, region.getRegionId())
                        .update(region);
                if (BooleanUtil.isFalse(update)) {
                    throw new RuntimeException("更新异常");
                }
                num++;
            }
        }
        return Result.ok("任务分配成功！");
    }

    @Override
    public Result inquire(TaskListRequest request) {
        // 1.构建查询条件，根据paperId查询任务
        // 1.1.获取paperId
        String paperId = request.getPaperId();
        // 1.2.构建查询条件
        QueryWrapper<Task> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("paper_id", paperId);

        // 2.构建分页对象
        Page<Task> page = new Page<>(request.getCurrent(), request.getSize());
        IPage<Task> taskPage = page(page, queryWrapper);

        // 3.如果查询不到数据
        if (taskPage.getRecords().isEmpty()) {
            return Result.fail("您所在的学校尚未上传过样卷");
        }

        // 4.添加TaskVO的list集合
        List<TaskVO> taskVoList = new LinkedList<>();
        for (Task task : taskPage.getRecords()) {
            User user = userMapper.selectById(task.getUserId());
            TaskVO build = TaskVO.builder()
                    .taskId(task.getTaskId()).taskNum(task.getTaskNum())
                    .regionNumber(task.getRegionNumber())
                    .completedNum(task.getCompletedNum()).taskName(task.getTaskName())
                    .userName(user.getUserName()).userPhone(user.getUserAccount()).build();
            taskVoList.add(build);
        }

        // 5.设置IPage属性
        IPage<TaskVO> taskVoPage = new Page<>();
        taskVoPage.setRecords(taskVoList);
        taskVoPage.setTotal(taskPage.getTotal());
        taskVoPage.setPages(taskPage.getPages());
        taskVoPage.setSize(taskPage.getSize());
        taskVoPage.setCurrent(taskPage.getCurrent());

        // 5.打印查询结果
        System.out.println("-------------------------------");
        System.out.println(taskVoPage.getRecords()); // 获取查询结果列表
        System.out.println("Total: " + taskVoPage.getTotal()); // 获取总记录数
        System.out.println("Pages: " + taskVoPage.getPages()); // 获取总页数
        System.out.println("Current Page: " + taskVoPage.getCurrent()); // 获取当前页码
        System.out.println("Page Size: " + taskVoPage.getSize()); // 获取每页大小
        System.out.println("-------------------------------");

        return Result.ok(taskVoPage);
    }

    @Override
    public Result teacherList(TeacherInquireRequest request) {
        // 1.获取本校所有的user
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUserSchool, request.getSchool());
        List<User> list = userMapper.selectList(wrapper);
        // 2.判断集合是否为空
        if (list.isEmpty()) {
            return Result.fail("该学校暂无教师用户");
        }
        // 3.筛出所有满足条件的teacher
        List<TeacherVO> teacherList = new LinkedList<>();
        for (User user : list) {
            // 获取每个用户的roleId
            String userId = user.getUserId();
            Integer roleId = userMapper.getRoleId(userId);
            // roleId不是老师，跳过
            if (!roleId.equals(2)) {
                continue;
            }
            // 获取teacher对象，利用JSONUtil将字符串转为集合
            Teacher teacher = teacherMapper.selectById(user.getUserId());
            List<String> subjectList = JSONUtil.
                    toList(teacher.getSubject(), String.class);
            // 如果不是该科老师，跳过
            if (!subjectList.contains(request.getSubject())) {
                continue;
            }
            // 将对应学科的老师加入结果集中
            TeacherVO teacherVO = TeacherVO.builder()
                    .userId(user.getUserId())
                    .userImage(user.getUserImage())
                    .userName(user.getUserName())
                    .build();
            teacherList.add(teacherVO);
        }

        return Result.ok(teacherList);
    }

    @Override
    public Result taskPage(TaskPageRequest request) {
        String userId = request.getUserId();
        LambdaQueryWrapper<Task> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Task::getUserId, userId)
                .orderByDesc(Task::getEndTime);

        Page<Task> page = new Page<>(request.getCurrent(), request.getSize());
        IPage<Task> iPage = page(page, queryWrapper);

        if (iPage.getRecords().isEmpty()) {
            return Result.fail("您尚未被分配阅卷任务");
        }

        return Result.ok(iPage);
    }

}
