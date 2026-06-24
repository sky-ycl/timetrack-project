package com.ycl.timetrack.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ycl.timetrack.service.common.BaseEntity;
import lombok.*;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("user")
public class User extends BaseEntity {
    private String openid;
    private String email;
    private String nickname;
    private String avatar;
    private Integer gender;
    private String bio;
    private LocalDate birthday;
    private String city;
    private Integer streak;
    private Integer maxStreak;
}
