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

/**
 * Description: 打卡服务实现
 * Author: ycl
 * Date: 2026-06-25
 */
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

    /**
     * 发布打卡（事务）
     * 1. 创建打卡记录
     * 2. 如果公开，自动同步广场动态
     * 3. 如果关联目标，更新目标打卡数据
     * 4. 更新用户连续打卡天数
     */
    @Override
    @Transactional
    public CheckinRecord publish(Long userId, CheckinCreateDto dto) {
        // 构建打卡记录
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
        log.info("打卡记录创建 recordId:{}", record.getCheckinRecordId());

        // 同步广场动态
        if (record.getIsPublic() == 1) {
            Post post = Post.builder()
                    .userId(userId)
                    .checkinId(record.getCheckinRecordId())
                    .content(dto.getContent())
                    .image(dto.getImages() != null && !dto.getImages().isEmpty() ? dto.getImages().get(0) : null)
                    .tags(toJson(dto.getTags()))
                    .likesCount(0)
                    .commentsCount(0)
                    .build();
            postMapper.insert(post);
        }

        // 更新目标打卡数据
        if (dto.getGoalId() != null) {
            Goal goal = goalMapper.selectById(dto.getGoalId());
            if (goal != null && goal.getUserId().equals(userId)) {
                goal.setStreak(goal.getStreak() + 1);
                goal.setTotalCount(goal.getTotalCount() + 1);
                goalMapper.updateById(goal);
            }
        }

        // 更新用户连续打卡天数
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

    /**
     * 获取月度打卡记录
     * 按年月筛选，使用 DATE_FORMAT 格式化 create_time
     */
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

    /**
     * 上传打卡媒体文件到 MinIO
     */
    @Override
    public String uploadMedia(Long userId, MultipartFile file) {
        return minioUtils.uploadFile(file, "checkin");
    }

    /**
     * 对象转JSON字符串，序列化失败返回null
     */
    private String toJson(Object obj) {
        if (obj == null) return null;
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return null;
        }
    }
}
