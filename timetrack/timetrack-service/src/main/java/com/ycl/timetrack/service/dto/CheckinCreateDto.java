package com.ycl.timetrack.service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.List;

@Data
public class CheckinCreateDto {
    private Long goalId;
    @NotBlank(message = "打卡内容不能为空")
    private String content;
    private Integer mood;
    private List<String> images;
    private Boolean isPublic;
    private List<String> tags;
}
