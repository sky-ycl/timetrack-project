package com.ycl.timetrack.app.controller;

import com.ycl.timetrack.service.common.Result;
import com.ycl.timetrack.service.dto.LoginDto;
import com.ycl.timetrack.service.dto.SendCodeDto;
import com.ycl.timetrack.service.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * Description: 认证接口（公开接口，无需登录）
 * Author: ycl
 * Date: 2026-06-25
 */
@Tag(name = "认证接口")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    /**
     * 发送邮箱验证码
     *
     * @param dto 邮箱地址
     */
    @Operation(summary = "发送邮箱验证码")
    @PostMapping("/send-code")
    public Result<Void> sendCode(@Valid @RequestBody SendCodeDto dto) {
        authService.sendCode(dto);
        return Result.success();
    }

    /**
     * 邮箱验证码登录
     *
     * @param dto 邮箱 + 验证码
     * @return token 和用户信息
     */
    @Operation(summary = "邮箱验证码登录")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDto dto) {
        return Result.success(authService.login(dto));
    }
}
