package com.ycl.timetrack.service.service;

import com.ycl.timetrack.service.common.PageBaseResp;
import com.ycl.timetrack.service.dto.task.TaskCreateRequest;
import com.ycl.timetrack.service.dto.task.TaskPageRequest;
import com.ycl.timetrack.service.dto.task.TaskResponse;

/**
 * Description: 任务服务接口
 * Author: ycl
 * Date: 2024-01-15
 */
public interface TaskService {

    /**
     * 创建任务
     *
     * @param request 创建请求
     * @param userId  用户ID
     * @return 任务详情
     */
    TaskResponse createTask(TaskCreateRequest request, Long userId);

    /**
     * 获取任务分页
     *
     * @param request 请求参数
     * @param userId  用户ID
     * @return 分页结果
     */
    PageBaseResp<TaskResponse> getTaskPage(TaskPageRequest request, Long userId);

    /**
     * 更新任务状态
     *
     * @param taskId 任务ID
     * @param status 状态
     * @param userId 用户ID
     */
    void updateStatus(Long taskId, Integer status, Long userId);

    /**
     * 删除任务
     *
     * @param taskId 任务ID
     * @param userId 用户ID
     */
    void deleteTask(Long taskId, Long userId);
}
