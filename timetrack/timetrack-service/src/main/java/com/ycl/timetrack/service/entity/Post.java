package com.ycl.timetrack.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ycl.timetrack.service.common.BaseEntity;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("post")
public class Post extends BaseEntity {
    private Long userId;
    private Long checkinId;
    private String content;
    private String image;
    private String tags;
    private Integer likesCount;
    private Integer commentsCount;
}
