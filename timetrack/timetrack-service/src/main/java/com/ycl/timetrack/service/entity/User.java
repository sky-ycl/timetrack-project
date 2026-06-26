package com.ycl.timetrack.service.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ycl.timetrack.service.common.BaseEntity;
import lombok.*;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * Description: 用户实体
 * Author: ycl
 * Date: 2026-06-25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName(value = "user", autoResultMap = true)
public class User extends BaseEntity implements Serializable {

    /** 用户主键ID */
    @TableId(value = "user_id", type = IdType.ASSIGN_ID)
    private Long userId;

    /** 微信小程序 openid */
    private String openid;

    /** 邮箱地址（用于邮箱登录） */
    private String email;

    /** 用户昵称 */
    private String nickname;

    /** 头像URL（MinIO地址） */
    private String avatar;

    /** 性别：0保密 1男 2女 */
    private Integer gender;

    /** 个性签名 */
    private String bio;

    /** 生日 */
    private LocalDate birthday;

    /** 常驻城市 */
    private String city;

    /** 当前连续打卡天数 */
    private Integer streak;

    /** 历史最长连续打卡天数 */
    private Integer maxStreak;
}
