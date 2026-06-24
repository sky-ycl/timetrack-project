package com.ycl.timetrack.service.common;

import lombok.Getter;

/**
 * Description: 错误码枚举
 * Date: 2026-06-24
 */
@Getter
public enum ErrorCode {
    SUCCESS(200, "success"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未登录"),
    FORBIDDEN(403, "无权限"),
    INTERNAL_ERROR(500, "服务器错误"),
    VERIFY_CODE_EXPIRED(1001, "验证码已过期"),
    VERIFY_CODE_ERROR(1002, "验证码错误"),
    USER_NOT_FOUND(1003, "用户不存在"),
    GOAL_NOT_FOUND(1004, "目标不存在");

    private final Integer code;
    private final String message;

    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
