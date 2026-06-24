package com.ycl.timetrack.app.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.ycl.timetrack.service.common.Result;
import com.ycl.timetrack.service.dto.UserProfileUpdateDto;
import com.ycl.timetrack.service.entity.User;
import com.ycl.timetrack.service.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @SaCheckLogin
    @GetMapping("/profile")
    public Result<User> getProfile() {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(userService.getProfile(userId));
    }

    @SaCheckLogin
    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody UserProfileUpdateDto dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        userService.updateProfile(userId, dto);
        return Result.success();
    }

    @SaCheckLogin
    @PostMapping("/avatar")
    public Result<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        Long userId = StpUtil.getLoginIdAsLong();
        String url = userService.uploadAvatar(userId, file);
        return Result.success(Map.of("url", url));
    }

    @SaCheckLogin
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(userService.getStats(userId));
    }
}
