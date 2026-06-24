package com.ycl.timetrack.service.dto.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * Description: 创建任务请求
 * Author: ycl
 * Date: 2024-01-15
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("创建任务请求")
public class TaskCreateRequest {

    /**
     * 任务标题
     */
    @NotBlank
    @Size(max = 100)
    @ApiModelProperty("任务标题")
    private String title;

    /**
     * 任务内容
     */
    @ApiModelProperty("任务内容")
    private String content;

    /**
     * 标签JSON数组
     */
    @ApiModelProperty("标签JSON数组")
    private String tags;
}
