package com.ycl.timetrack.service.dto.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Description: 任务分页查询请求
 * Author: ycl
 * Date: 2024-01-15
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("任务分页查询请求")
public class TaskPageRequest extends PageBaseReq {

    /**
     * 状态筛选 0待办 1进行中 2已完成
     */
    @ApiModelProperty("状态筛选 0待办 1进行中 2已完成")
    private Integer status;

    /**
     * 关键词搜索
     */
    @ApiModelProperty("关键词搜索")
    private String keyword;
}
