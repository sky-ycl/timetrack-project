package com.ycl.timetrack.service.service;

import com.ycl.timetrack.service.dto.LoginDto;
import com.ycl.timetrack.service.dto.SendCodeDto;
import java.util.Map;

/**
 * Description: 认证服务接口
 * Author: ycl
 * Date: 2026-06-25
 */
public interface AuthService {

    /**
     * 发送邮箱验证码
     *
     * @param dto 发送验证码请求
     */
    void sendCode(SendCodeDto dto);

    /**
     * 邮箱验证码登录
     *
     * @param dto 登录请求
     * @return 登录结果（包含 token 和用户信息）
     */
    Map<String, Object> login(LoginDto dto);
}
