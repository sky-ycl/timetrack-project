package com.ycl.timetrack.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Description: 更新目标请求（部分更新，字段可选）
 * Author: ycl
 * Date: 2026-06-25
 */
@Data
@Schema(description = "更新目标请求")
public class GoalUpdateDto {

    /** 目标名称 */
    @Schema(description = "目标名称")
    private String name;

    /** 图标标识 */
    @Schema(description = "图标标识")
    private String icon;

    /** 主题颜色 */
    @Schema(description = "主题颜色")
    private String color;

    /** 目标状态：0进行中 1已完成 2暂停 */
    @Schema(description = "目标状态：0进行中 1已完成 2暂停")
    private Integer status;

    /** 打卡频率：0每天 1工作日 2自定义 */
    @Schema(description = "打卡频率：0每天 1工作日 2自定义")
    private Integer frequency;
}
