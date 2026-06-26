package com.ycl.timetrack.service.service;

import com.ycl.timetrack.service.dto.UserProfileUpdateDto;
import com.ycl.timetrack.service.entity.User;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;

/**
 * Description: 用户服务接口
 * Author: ycl
 * Date: 2026-06-25
 */
public interface UserService {

    /**
     * 获取用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    User getProfile(Long userId);

    /**
     * 更新用户信息（部分更新）
     *
     * @param userId 用户ID
     * @param dto    更新请求
     */
    void updateProfile(Long userId, UserProfileUpdateDto dto);

    /**
     * 上传用户头像
     *
     * @param userId 用户ID
     * @param file   头像文件
     * @return 头像URL
     */
    String uploadAvatar(Long userId, MultipartFile file);

    /**
     * 获取用户统计数据
     *
     * @param userId 用户ID
     * @return 统计数据（totalCheckins, monthlyRate, activeGoals, maxStreak, medals, totalLikes）
     */
    Map<String, Object> getStats(Long userId);
}
