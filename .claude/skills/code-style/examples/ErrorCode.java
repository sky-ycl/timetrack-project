package com.ycl.timetrack.service.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Description: 错误码定义
 * Author: ycl
 * Date: 2024-01-15
 */
@Getter
@AllArgsConstructor
public enum ErrorCode {

    // 通用错误码
    SUCCESS(200, "success"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未登录"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),
    SYSTEM_ERROR(500, "系统异常"),

    // 用户模块 1xxx
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_DISABLED(1002, "用户已禁用"),

    // 任务模块 2xxx
    TASK_NOT_FOUND(2001, "任务不存在"),
    TASK_STATUS_ERROR(2002, "任务状态异常"),
    TASK_NO_PERMISSION(2003, "无权操作该任务");

    /**
     * 错误码
     */
    private final Integer code;

    /**
     * 错误信息
     */
    private final String message;
}
