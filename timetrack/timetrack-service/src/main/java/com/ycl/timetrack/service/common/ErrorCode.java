package com.ycl.timetrack.service.common;

import lombok.Getter;

/**
 * Description: 错误码枚举
 * Author: ycl
 * Date: 2026-06-25
 */
@Getter
public enum ErrorCode {

    /** 成功 */
    SUCCESS(200, "success"),

    /** 参数错误 */
    PARAM_ERROR(400, "参数错误"),

    /** 未登录 */
    UNAUTHORIZED(401, "未登录"),

    /** 无权限 */
    FORBIDDEN(403, "无权限"),

    /** 服务器内部错误 */
    INTERNAL_ERROR(500, "服务器错误"),

    /** 验证码已过期 */
    VERIFY_CODE_EXPIRED(1001, "验证码已过期"),

    /** 验证码错误 */
    VERIFY_CODE_ERROR(1002, "验证码错误"),

    /** 用户不存在 */
    USER_NOT_FOUND(1003, "用户不存在"),

    /** 目标不存在 */
    GOAL_NOT_FOUND(1004, "目标不存在");

    /** 错误码 */
    private final Integer code;

    /** 错误消息 */
    private final String message;

    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
