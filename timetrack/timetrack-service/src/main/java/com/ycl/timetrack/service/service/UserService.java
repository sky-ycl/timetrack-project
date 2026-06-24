package com.ycl.timetrack.service.service;

import com.ycl.timetrack.service.dto.UserProfileUpdateDto;
import com.ycl.timetrack.service.entity.User;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;

public interface UserService {
    User getProfile(Long userId);
    void updateProfile(Long userId, UserProfileUpdateDto dto);
    String uploadAvatar(Long userId, MultipartFile file);
    Map<String, Object> getStats(Long userId);
}
