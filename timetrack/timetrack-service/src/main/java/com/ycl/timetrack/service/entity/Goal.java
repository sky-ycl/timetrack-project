package com.ycl.timetrack.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ycl.timetrack.service.common.BaseEntity;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("goal")
public class Goal extends BaseEntity {
    private Long userId;
    private String name;
    private String icon;
    private String color;
    private Integer status;
    private Integer frequency;
    private String customDays;
    private Integer streak;
    private Integer totalCount;
}
