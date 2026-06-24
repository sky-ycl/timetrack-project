package com.ycl.timetrack.service.dto;

import lombok.Data;

@Data
public class PostPageQuery {
    private Integer page = 1;
    private Integer size = 10;
    private String topic;
}
