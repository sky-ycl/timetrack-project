package com.ycl.timetrack.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.List;

/**
 * Description: 发布打卡请求
 * Author: ycl
 * Date: 2026-06-25
 */
@Data
@Schema(description = "发布打卡请求")
public class CheckinCreateDto {

    /** 关联目标ID */
    @Schema(description = "关联目标ID（可为空）")
    private Long goalId;

    /** 打卡文字内容 */
    @NotBlank(message = "打卡内容不能为空")
    @Schema(description = "打卡文字内容", requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;

    /** 今日心情：0开心 1平静 2一般 3疲惫 4低落 */
    @Schema(description = "今日心情：0开心 1平静 2一般 3疲惫 4低落")
    private Integer mood;

    /** 图片URL列表 */
    @Schema(description = "图片URL列表")
    private List<String> images;

    /** 是否公开到广场 */
    @Schema(description = "是否公开到广场")
    private Boolean isPublic;

    /** 话题标签列表 */
    @Schema(description = "话题标签列表")
    private List<String> tags;
}
