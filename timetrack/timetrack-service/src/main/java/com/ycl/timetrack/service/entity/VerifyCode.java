package com.ycl.timetrack.service.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ycl.timetrack.service.common.BaseEntity;
import lombok.*;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Description: 验证码实体
 * Author: ycl
 * Date: 2026-06-25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName(value = "verify_code", autoResultMap = true)
public class VerifyCode extends BaseEntity implements Serializable {

    /** 验证码主键ID */
    @TableId(value = "verify_code_id", type = IdType.ASSIGN_ID)
    private Long verifyCodeId;

    /** 接收验证码的邮箱 */
    private String email;

    /** 6位数字验证码 */
    private String code;

    /** 是否已使用：0未使用 1已使用 */
    private Integer used;

    /** 验证码过期时间 */
    private LocalDateTime expireTime;
}
