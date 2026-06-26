package com.ycl.timetrack.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.List;

/**
 * Description: 创建目标请求
 * Author: ycl
 * Date: 2026-06-25
 */
@Data
@Schema(description = "创建目标请求")
public class GoalCreateDto {

    /** 目标名称 */
    @NotBlank(message = "目标名称不能为空")
    @Schema(description = "目标名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    /** 图标标识 */
    @Schema(description = "图标标识，如 menu_book")
    private String icon;

    /** 主题颜色 */
    @Schema(description = "主题颜色，如 #66BB6A")
    private String color;

    /** 打卡频率：0每天 1工作日 2自定义 */
    @Schema(description = "打卡频率：0每天 1工作日 2自定义")
    private Integer frequency;

    /** 自定义打卡日 */
    @Schema(description = "自定义打卡日，如 [1,3,5] 表示周一三五")
    private List<Integer> customDays;
}
