package com.ycl.timetrack.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Description: 广场动态分页查询参数
 * Author: ycl
 * Date: 2026-06-25
 */
@Data
@Schema(description = "广场动态分页查询参数")
public class PostPageQuery {

    /** 页码，默认 1 */
    @Schema(description = "页码", example = "1")
    private Integer page = 1;

    /** 每页条数，默认 10 */
    @Schema(description = "每页条数", example = "10")
    private Integer size = 10;

    /** 话题筛选 */
    @Schema(description = "话题筛选，如 #每日晨读")
    private String topic;
}
