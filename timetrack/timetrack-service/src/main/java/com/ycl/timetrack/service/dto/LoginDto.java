package com.ycl.timetrack.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Description: 邮箱验证码登录请求
 * Author: ycl
 * Date: 2026-06-25
 */
@Data
@Schema(description = "邮箱验证码登录请求")
public class LoginDto {

    /** 邮箱地址 */
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Schema(description = "邮箱地址", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    /** 6位验证码 */
    @NotBlank(message = "验证码不能为空")
    @Schema(description = "6位验证码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;
}
