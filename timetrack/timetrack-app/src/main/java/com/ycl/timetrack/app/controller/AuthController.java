package com.ycl.timetrack.app.controller;

import com.ycl.timetrack.service.common.Result;
import com.ycl.timetrack.service.dto.LoginDto;
import com.ycl.timetrack.service.dto.SendCodeDto;
import com.ycl.timetrack.service.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/send-code")
    public Result<Void> sendCode(@Valid @RequestBody SendCodeDto dto) {
        authService.sendCode(dto);
        return Result.success();
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDto dto) {
        return Result.success(authService.login(dto));
    }
}
