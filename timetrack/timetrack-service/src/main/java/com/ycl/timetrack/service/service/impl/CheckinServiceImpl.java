package com.ycl.timetrack.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ycl.timetrack.service.dto.CheckinCreateDto;
import com.ycl.timetrack.service.entity.CheckinRecord;
import com.ycl.timetrack.service.entity.Goal;
import com.ycl.timetrack.service.entity.Post;
import com.ycl.timetrack.service.entity.User;
import com.ycl.timetrack.service.mapper.CheckinRecordMapper;
import com.ycl.timetrack.service.mapper.GoalMapper;
import com.ycl.timetrack.service.mapper.PostMapper;
import com.ycl.timetrack.service.mapper.UserMapper;
import com.ycl.timetrack.service.service.CheckinService;
import com.ycl.timetrack.service.utils.MinioUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CheckinServiceImpl implements CheckinService {

    private final CheckinRecordMapper checkinRecordMapper;
    private final GoalMapper goalMapper;
    private final PostMapper postMapper;
    private final UserMapper userMapper;
    private final MinioUtils minioUtils;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public CheckinRecord publish(Long userId, CheckinCreateDto dto) {
        CheckinRecord record = CheckinRecord.builder()
                .userId(userId)
                .goalId(dto.getGoalId())
                .content(dto.getContent())
                .mood(dto.getMood() != null ? dto.getMood() : 2)
                .images(toJson(dto.getImages()))
                .isPublic(dto.getIsPublic() != null && dto.getIsPublic() ? 1 : 0)
                .tags(toJson(dto.getTags()))
                .build();
        checkinRecordMapper.insert(record);

        // 同步广场
        if (record.getIsPublic() == 1) {
            Post post = Post.builder()
                    .userId(userId)
                    .checkinId(record.getId())
                    .content(dto.getContent())
                    .image(dto.getImages() != null && !dto.getImages().isEmpty() ? dto.getImages().get(0) : null)
                    .tags(toJson(dto.getTags()))
                    .likesCount(0)
                    .commentsCount(0)
                    .build();
            postMapper.insert(post);
        }

        // 更新目标打卡
        if (dto.getGoalId() != null) {
            Goal goal = goalMapper.selectById(dto.getGoalId());
            if (goal != null && goal.getUserId().equals(userId)) {
                goal.setStreak(goal.getStreak() + 1);
                goal.setTotalCount(goal.getTotalCount() + 1);
                goalMapper.updateById(goal);
            }
        }

        // 更新用户连续打卡
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setStreak(user.getStreak() + 1);
            if (user.getStreak() > user.getMaxStreak()) {
                user.setMaxStreak(user.getStreak());
            }
            userMapper.updateById(user);
        }

        return record;
    }

    @Override
    public List<CheckinRecord> getMonthly(Long userId, Integer year, Integer month) {
        String prefix = String.format("%d-%02d", year, month);
        return checkinRecordMapper.selectList(
                new LambdaQueryWrapper<CheckinRecord>()
                        .eq(CheckinRecord::getUserId, userId)
                        .apply("DATE_FORMAT(create_time, '%Y-%m') = {0}", prefix)
                        .orderByAsc(CheckinRecord::getCreateTime)
        );
    }

    @Override
    public String uploadMedia(Long userId, MultipartFile file) {
        return minioUtils.uploadFile(file, "checkin");
    }

    private String toJson(Object obj) {
        if (obj == null) return null;
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return null;
        }
    }
}
