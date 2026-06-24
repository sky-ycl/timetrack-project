package com.ycl.timetrack.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ycl.timetrack.service.common.PageBaseResp;
import com.ycl.timetrack.service.dto.task.TaskCreateRequest;
import com.ycl.timetrack.service.dto.task.TaskPageRequest;
import com.ycl.timetrack.service.dto.task.TaskResponse;
import com.ycl.timetrack.service.entity.Task;
import com.ycl.timetrack.service.service.TaskDao;
import com.ycl.timetrack.service.service.TaskService;
import com.ycl.timetrack.service.utils.AssertUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Description: 任务服务实现
 * Author: ycl
 * Date: 2024-01-15
 */
@Service
@Slf4j
public class TaskServiceImpl implements TaskService {

    @Autowired
    private TaskDao taskDao;

    /**
     * 创建任务
     *
     * @param request 创建请求
     * @param userId  用户ID
     * @return 任务详情
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public TaskResponse createTask(TaskCreateRequest request, Long userId) {
        log.info("创建任务 userId:{}, title:{}", userId, request.getTitle());

        // 构建任务实体
        Task task = buildTask(request, userId);

        // 保存到数据库
        taskDao.save(task);

        log.info("创建任务成功 taskId:{}", task.getId());

        // 转换为响应对象
        return buildTaskResponse(task);
    }

    /**
     * 获取任务分页
     *
     * @param request 请求参数
     * @param userId  用户ID
     * @return 分页结果
     */
    @Override
    public PageBaseResp<TaskResponse> getTaskPage(TaskPageRequest request, Long userId) {
        // 构建查询条件
        LambdaQueryWrapper<Task> wrapper = buildPageQueryWrapper(request, userId);

        // 执行分页查询
        Page<Task> page = new Page<>(request.getPageNo(), request.getPageSize());
        taskDao.page(page, wrapper);

        // 转换响应对象列表
        List<TaskResponse> records = page.getRecords().stream()
                .map(this::buildTaskResponse)
                .collect(Collectors.toList());

        // 构建分页响应
        return PageBaseResp.<TaskResponse>builder()
                .list(records)
                .isLast(page.getCurrent() >= page.getPages())
                .build();
    }

    /**
     * 更新任务状态
     *
     * @param taskId 任务ID
     * @param status 状态
     * @param userId 用户ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long taskId, Integer status, Long userId) {
        // 获取并校验任务权限
        Task task = getAndCheckTask(taskId, userId);

        // 更新状态
        log.info("更新任务状态 taskId:{}, oldStatus:{}, newStatus:{}", taskId, task.getStatus(), status);
        task.setStatus(status);
        taskDao.updateById(task);
    }

    /**
     * 删除任务
     *
     * @param taskId 任务ID
     * @param userId 用户ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTask(Long taskId, Long userId) {
        // 获取并校验任务权限
        Task task = getAndCheckTask(taskId, userId);

        // 删除任务
        log.info("删除任务 taskId:{}", taskId);
        taskDao.removeById(taskId);
    }

    /**
     * 获取并校验任务权限
     *
     * @param taskId 任务ID
     * @param userId 用户ID
     * @return 任务实体
     */
    private Task getAndCheckTask(Long taskId, Long userId) {
        // 查询任务
        Task task = taskDao.getById(taskId);

        // 校验任务存在
        AssertUtil.isNotEmpty(task, "任务不存在");

        // 校验操作权限
        AssertUtil.equal(userId, task.getUserId(), "只能操作自己的任务");

        return task;
    }

    /**
     * 构建任务实体
     *
     * @param request 创建请求
     * @param userId  用户ID
     * @return 任务实体
     */
    private Task buildTask(TaskCreateRequest request, Long userId) {
        return Task.builder()
                .userId(userId)
                .title(request.getTitle())
                .content(request.getContent())
                .tags(request.getTags())
                .status(0)
                .build();
    }

    /**
     * 构建分页查询条件
     *
     * @param request 查询请求
     * @param userId  用户ID
     * @return 查询条件
     */
    private LambdaQueryWrapper<Task> buildPageQueryWrapper(TaskPageRequest request, Long userId) {
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        // 按用户筛选
        wrapper.eq(Task::getUserId, userId);
        // 按状态筛选（可选）
        wrapper.eq(Objects.nonNull(request.getStatus()), Task::getStatus, request.getStatus());
        // 按关键词搜索（可选）
        wrapper.like(Objects.nonNull(request.getKeyword()), Task::getTitle, request.getKeyword());
        // 按创建时间降序
        wrapper.orderByDesc(Task::getCreateTime);
        return wrapper;
    }

    /**
     * 构建任务响应对象
     *
     * @param task 任务实体
     * @return 任务响应
     */
    private TaskResponse buildTaskResponse(Task task) {
        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .content(task.getContent())
                .status(task.getStatus())
                .tags(task.getTags())
                .startTime(task.getStartTime())
                .endTime(task.getEndTime())
                .createTime(task.getCreateTime())
                .build();
    }
}
