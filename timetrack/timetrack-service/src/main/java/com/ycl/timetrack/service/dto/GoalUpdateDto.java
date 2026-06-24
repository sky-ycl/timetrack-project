package com.ycl.timetrack.service.dto;

import lombok.Data;

@Data
public class GoalUpdateDto {
    private String name;
    private String icon;
    private String color;
    private Integer status;
    private Integer frequency;
}
