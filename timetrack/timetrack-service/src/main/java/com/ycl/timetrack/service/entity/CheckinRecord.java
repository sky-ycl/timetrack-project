package com.ycl.timetrack.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ycl.timetrack.service.common.BaseEntity;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("checkin_record")
public class CheckinRecord extends BaseEntity {
    private Long userId;
    private Long goalId;
    private String content;
    private Integer mood;
    private String images;
    private Integer isPublic;
    private String tags;
}
