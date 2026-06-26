package com.ycl.timetrack.service.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ycl.timetrack.service.common.BaseEntity;
import lombok.*;
import java.io.Serializable;

/**
 * Description: 广场动态实体
 * Author: ycl
 * Date: 2026-06-25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName(value = "post", autoResultMap = true)
public class Post extends BaseEntity implements Serializable {

    /** 动态主键ID */
    @TableId(value = "post_id", type = IdType.ASSIGN_ID)
    private Long postId;

    /** 作者用户ID */
    private Long userId;

    /** 关联打卡记录ID（公开打卡自动生成） */
    private Long checkinId;

    /** 动态文字内容 */
    private String content;

    /** 封面图URL（取打卡第一张图） */
    private String image;

    /** 话题标签（JSON数组） */
    private String tags;

    /** 点赞数 */
    private Integer likesCount;

    /** 评论数 */
    private Integer commentsCount;
}
