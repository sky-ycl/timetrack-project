package com.ycl.timetrack.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ycl.timetrack.service.common.BaseEntity;
import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("verify_code")
public class VerifyCode extends BaseEntity {
    private String email;
    private String code;
    private Integer used;
    private LocalDateTime expireTime;
}
