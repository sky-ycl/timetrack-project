package com.ycl.timetrack.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Description: 任务实体
 * Author: ycl
 * Date: 2024-01-15
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName(value = "task", autoResultMap = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Task extends BaseEntity implements Serializable {

    /**
     * 任务ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 任务标题
     */
    private String title;

    /**
     * 任务内容
     */
    private String content;

    /**
     * 状态 0待办 1进行中 2已完成
     */
    private Integer status;

    /**
     * 标签
     */
    private String tags;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;
}
