package com.ycl.timetrack.service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.List;

@Data
public class GoalCreateDto {
    @NotBlank(message = "目标名称不能为空")
    private String name;
    private String icon;
    private String color;
    private Integer frequency;
    private List<Integer> customDays;
}
