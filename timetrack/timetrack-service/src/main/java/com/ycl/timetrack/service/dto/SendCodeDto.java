package com.ycl.timetrack.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Description: 发送验证码请求
 * Author: ycl
 * Date: 2026-06-25
 */
@Data
@Schema(description = "发送验证码请求")
public class SendCodeDto {

    /** 邮箱地址 */
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Schema(description = "邮箱地址", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;
}
