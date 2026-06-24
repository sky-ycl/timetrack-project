package com.ycl.timetrack.service.dto.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Description: 任务响应
 * Author: ycl
 * Date: 2024-01-15
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("任务响应")
public class TaskResponse {

    /**
     * 任务ID
     */
    @ApiModelProperty("任务ID")
    private Long id;

    /**
     * 标题
     */
    @ApiModelProperty("标题")
    private String title;

    /**
     * 内容
     */
    @ApiModelProperty("内容")
    private String content;

    /**
     * 状态 0待办 1进行中 2已完成
     */
    @ApiModelProperty("状态 0待办 1进行中 2已完成")
    private Integer status;

    /**
     * 标签JSON数组
     */
    @ApiModelProperty("标签JSON数组")
    private String tags;

    /**
     * 开始时间
     */
    @ApiModelProperty("开始时间")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @ApiModelProperty("结束时间")
    private LocalDateTime endTime;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
}
