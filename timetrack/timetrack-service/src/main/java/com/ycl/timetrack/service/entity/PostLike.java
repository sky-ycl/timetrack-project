package com.ycl.timetrack.service.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ycl.timetrack.service.common.BaseEntity;
import lombok.*;
import java.io.Serializable;

/**
 * Description: 点赞记录实体
 * Author: ycl
 * Date: 2026-06-25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName(value = "post_like", autoResultMap = true)
public class PostLike extends BaseEntity implements Serializable {

    /** 点赞主键ID */
    @TableId(value = "post_like_id", type = IdType.ASSIGN_ID)
    private Long postLikeId;

    /** 动态ID */
    private Long postId;

    /** 点赞用户ID */
    private Long userId;
}
