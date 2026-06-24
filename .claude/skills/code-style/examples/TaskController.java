package com.ycl.timetrack.app.controller;

import com.ycl.timetrack.service.common.PageBaseResp;
import com.ycl.timetrack.service.common.Result;
import com.ycl.timetrack.service.dto.task.TaskCreateRequest;
import com.ycl.timetrack.service.dto.task.TaskPageRequest;
import com.ycl.timetrack.service.dto.task.TaskResponse;
import com.ycl.timetrack.service.service.TaskService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * Description: 任务接口
 * Author: ycl
 * Date: 2024-01-15
 */
@Api(tags = "任务接口")
@RestController
@RequestMapping("/api/task")
@Slf4j
public class TaskController {

    @Autowired
    private TaskService taskService;

    /**
     * 创建任务
     *
     * @param request 创建请求
     * @return 任务详情
     */
    @SaCheckLogin
    @ApiOperation("创建任务")
    @PostMapping
    public Result<TaskResponse> createTask(@Valid @RequestBody TaskCreateRequest request) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(taskService.createTask(request, userId));
    }

    /**
     * 获取任务列表
     *
     * @param request 分页请求
     * @return 分页结果
     */
    @SaCheckLogin
    @ApiOperation("获取任务列表")
    @GetMapping("/page")
    public Result<PageBaseResp<TaskResponse>> getTaskPage(@Valid TaskPageRequest request) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(taskService.getTaskPage(request, userId));
    }

    /**
     * 更新任务状态
     *
     * @param taskId 任务ID
     * @param status 状态
     * @return 操作结果
     */
    @SaCheckLogin
    @ApiOperation("更新任务状态")
    @PutMapping("/{taskId}/status")
    public Result<Void> updateStatus(@PathVariable Long taskId, @RequestParam Integer status) {
        Long userId = StpUtil.getLoginIdAsLong();
        taskService.updateStatus(taskId, status, userId);
        return Result.success();
    }

    /**
     * 删除任务
     *
     * @param taskId 任务ID
     * @return 操作结果
     */
    @SaCheckLogin
    @ApiOperation("删除任务")
    @DeleteMapping("/{taskId}")
    public Result<Void> deleteTask(@PathVariable Long taskId) {
        Long userId = StpUtil.getLoginIdAsLong();
        taskService.deleteTask(taskId, userId);
        return Result.success();
    }
}
