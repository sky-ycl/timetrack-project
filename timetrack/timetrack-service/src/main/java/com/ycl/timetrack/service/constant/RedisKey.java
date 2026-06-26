package com.ycl.timetrack.service.constant;

/**
 * Description: Redis Key 常量定义
 * 命名规则：业务域:实体:标识
 * Author: ycl
 * Date: 2026-06-25
 */
public final class RedisKey {

    private RedisKey() {
    }

    /** 验证码 key: verify:code:{email} */
    public static final String VERIFY_CODE = "verify:code:%s";

    /**
     * 生成验证码 key
     *
     * @param email 邮箱地址
     * @return Redis key
     */
    public static String verifyCode(String email) {
        return String.format(VERIFY_CODE, email);
    }
}
