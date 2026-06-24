package com.ycl.timetrack.service.service.impl;

import com.ycl.timetrack.service.exception.BusinessException;
import com.ycl.timetrack.service.common.ErrorCode;
import com.ycl.timetrack.service.dto.UserProfileUpdateDto;
import com.ycl.timetrack.service.entity.CheckinRecord;
import com.ycl.timetrack.service.entity.Goal;
import com.ycl.timetrack.service.entity.User;
import com.ycl.timetrack.service.mapper.CheckinRecordMapper;
import com.ycl.timetrack.service.mapper.GoalMapper;
import com.ycl.timetrack.service.mapper.UserMapper;
import com.ycl.timetrack.service.service.UserService;
import com.ycl.timetrack.service.utils.MinioUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final GoalMapper goalMapper;
    private final CheckinRecordMapper checkinRecordMapper;
    private final MinioUtils minioUtils;

    @Override
    public User getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        return user;
    }

    @Override
    public void updateProfile(Long userId, UserProfileUpdateDto dto) {
        User user = getProfile(userId);
        if (dto.getNickname() != null) user.setNickname(dto.getNickname());
        if (dto.getBio() != null) user.setBio(dto.getBio());
        if (dto.getGender() != null) user.setGender(dto.getGender());
        if (dto.getBirthday() != null) user.setBirthday(dto.getBirthday());
        if (dto.getCity() != null) user.setCity(dto.getCity());
        userMapper.updateById(user);
    }

    @Override
    public String uploadAvatar(Long userId, MultipartFile file) {
        String url = minioUtils.uploadFile(file, "avatar");
        User user = getProfile(userId);
        user.setAvatar(url);
        userMapper.updateById(user);
        return url;
    }

    @Override
    public Map<String, Object> getStats(Long userId) {
        User user = getProfile(userId);
        long totalCheckins = checkinRecordMapper.selectCount(
                new LambdaQueryWrapper<CheckinRecord>()
                        .eq(CheckinRecord::getUserId, userId)
        );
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
