package com.ycl.timetrack.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDate;

/**
 * Description: 用户信息更新请求
 * Author: ycl
 * Date: 2026-06-25
 */
@Data
@Schema(description = "用户信息更新请求")
public class UserProfileUpdateDto {

    /** 昵称 */
    @Schema(description = "昵称")
    private String nickname;

    /** 个性签名 */
    @Schema(description = "个性签名")
    private String bio;

    /** 性别：0保密 1男 2女 */
    @Schema(description = "性别：0保密 1男 2女")
    private Integer gender;

    /** 生日 */
    @Schema(description = "生日", example = "1998-05-20")
    private LocalDate birthday;

    /** 常驻城市 */
    @Schema(description = "常驻城市")
    private String city;
}
