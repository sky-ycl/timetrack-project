package com.ycl.timetrack.app.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.ycl.timetrack.service.common.Result;
import com.ycl.timetrack.service.dto.UserProfileUpdateDto;
import com.ycl.timetrack.service.entity.User;
import com.ycl.timetrack.service.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;

/**
 * Description: 用户信息接口
 * Author: ycl
 * Date: 2026-06-25
 */
@Tag(name = "用户接口")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    /**
     * 获取当前用户信息
     */
    @Operation(summary = "获取当前用户信息")
    @SaCheckLogin
    @GetMapping("/profile")
    public Result<User> getProfile() {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(userService.getProfile(userId));
    }

    /**
     * 更新用户信息（部分更新）
     *
     * @param dto 更新字段
     */
    @Operation(summary = "更新用户信息")
    @SaCheckLogin
    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody UserProfileUpdateDto dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        userService.updateProfile(userId, dto);
        return Result.success();
    }

    /**
     * 上传用户头像
     *
     * @param file 头像图片文件
     * @return 头像URL
     */
    @Operation(summary = "上传用户头像")
    @SaCheckLogin
    @PostMapping("/avatar")
    public Result<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        Long userId = StpUtil.getLoginIdAsLong();
        String url = userService.uploadAvatar(userId, file);
        return Result.success(Map.of("url", url));
    }

    /**
     * 获取用户统计数据
     */
    @Operation(summary = "获取用户统计数据")
    @SaCheckLogin
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(userService.getStats(userId));
    }
}
