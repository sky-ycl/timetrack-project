package com.ycl.timetrack.service.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class UserProfileUpdateDto {
    private String nickname;
    private String bio;
    private Integer gender;
    private LocalDate birthday;
    private String city;
}
