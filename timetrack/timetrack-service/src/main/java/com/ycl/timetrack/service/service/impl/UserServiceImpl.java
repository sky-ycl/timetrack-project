package com.ycl.timetrack.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ycl.timetrack.service.common.ErrorCode;
import com.ycl.timetrack.service.dto.UserProfileUpdateDto;
import com.ycl.timetrack.service.entity.CheckinRecord;
import com.ycl.timetrack.service.entity.Goal;
import com.ycl.timetrack.service.entity.User;
import com.ycl.timetrack.service.exception.BusinessException;
import com.ycl.timetrack.service.mapper.CheckinRecordMapper;
import com.ycl.timetrack.service.mapper.GoalMapper;
import com.ycl.timetrack.service.mapper.UserMapper;
import com.ycl.timetrack.service.service.UserService;
import com.ycl.timetrack.service.utils.MinioUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.HashMap;
import java.util.Map;

/**
 * Description: 用户服务实现
 * Author: ycl
 * Date: 2026-06-25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final GoalMapper goalMapper;
    private final CheckinRecordMapper checkinRecordMapper;
    private final MinioUtils minioUtils;

    /**
     * 获取用户信息
     */
    @Override
    public User getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        return user;
    }

    /**
     * 更新用户信息（部分更新，只更新非null字段）
     */
    @Override
    public void updateProfile(Long userId, UserProfileUpdateDto dto) {
        User user = getProfile(userId);
        if (dto.getNickname() != null) user.setNickname(dto.getNickname());
        if (dto.getBio() != null) user.setBio(dto.getBio());
        if (dto.getGender() != null) user.setGender(dto.getGender());
        if (dto.getBirthday() != null) user.setBirthday(dto.getBirthday());
        if (dto.getCity() != null) user.setCity(dto.getCity());
        userMapper.updateById(user);
        log.info("用户信息更新 userId:{}", userId);
    }

    /**
     * 上传头像到MinIO并更新用户记录
     */
    @Override
    public String uploadAvatar(Long userId, MultipartFile file) {
        String url = minioUtils.uploadFile(file, "avatar");
        User user = getProfile(userId);
        user.setAvatar(url);
        userMapper.updateById(user);
        log.info("头像上传成功 userId:{}", userId);
        return url;
    }

    /**
     * 获取用户统计数据
     * 包含总打卡数、进行中目标数、最长连续等
     */
    @Override
    public Map<String, Object> getStats(Long userId) {
        User user = getProfile(userId);

        // 查询总打卡数
        long totalCheckins = checkinRecordMapper.selectCount(
                new LambdaQueryWrapper<CheckinRecord>()
                        .eq(CheckinRecord::getUserId, userId)
        );

        // 查询进行中目标数
        long activeGoals = goalMapper.selectCount(
                new LambdaQueryWrapper<Goal>()
                        .eq(Goal::getUserId, userId)
                        .eq(Goal::getStatus, 0)
        );

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCheckins", totalCheckins);
        stats.put("monthlyRate", 92); // TODO: 计算本月完成率
        stats.put("activeGoals", activeGoals);
        stats.put("maxStreak", user.getMaxStreak());
        stats.put("medals", 0); // TODO: 勋章系统
        stats.put("totalLikes", 0); // TODO: 统计获赞数
        return stats;
    }
}
