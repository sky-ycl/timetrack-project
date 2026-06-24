package com.ycl.timetrack.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.ycl.timetrack.service.exception.BusinessException;
import com.ycl.timetrack.service.common.ErrorCode;
import com.ycl.timetrack.service.dto.GoalCreateDto;
import com.ycl.timetrack.service.dto.GoalUpdateDto;
import com.ycl.timetrack.service.entity.Goal;
import com.ycl.timetrack.service.mapper.GoalMapper;
import com.ycl.timetrack.service.service.GoalService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoalServiceImpl implements GoalService {

    private final GoalMapper goalMapper;

    @Override
    public List<Goal> list(Long userId, Integer status) {
        LambdaQueryWrapper<Goal> wrapper = new LambdaQueryWrapper<Goal>()
                .eq(Goal::getUserId, userId);
        if (status != null) {
            wrapper.eq(Goal::getStatus, status);
        }
        wrapper.orderByDesc(Goal::getCreateTime);
        return goalMapper.selectList(wrapper);
    }

    @Override
    public Goal create(Long userId, GoalCreateDto dto) {
        Goal goal = Goal.builder()
                .userId(userId)
                .name(dto.getName())
                .icon(dto.getIcon())
                .color(dto.getColor())
                .status(0)
                .frequency(dto.getFrequency() != null ? dto.getFrequency() : 0)
                .customDays(dto.getCustomDays() != null ? dto.getCustomDays().toString() : null)
                .streak(0)
                .totalCount(0)
                .build();
        goalMapper.insert(goal);
        return goal;
    }

    @Override
    public void update(Long userId, Long goalId, GoalUpdateDto dto) {
        Goal goal = getGoal(userId, goalId);
        if (dto.getName() != null) goal.setName(dto.getName());
        if (dto.getIcon() != null) goal.setIcon(dto.getIcon());
        if (dto.getColor() != null) goal.setColor(dto.getColor());
        if (dto.getStatus() != null) goal.setStatus(dto.getStatus());
        if (dto.getFrequency() != null) goal.setFrequency(dto.getFrequency());
        goalMapper.updateById(goal);
    }

    @Override
    public void delete(Long userId, Long goalId) {
        Goal goal = getGoal(userId, goalId);
        goalMapper.deleteById(goal.getId());
    }

    @Override
    public Map<String, Object> checkin(Long userId, Long goalId) {
        Goal goal = getGoal(userId, goalId);
        goal.setStreak(goal.getStreak() + 1);
        goal.setTotalCount(goal.getTotalCount() + 1);
        int progress = Math.min(100, Math.round((float) goal.getTotalCount() / 30 * 100));
        goalMapper.updateById(goal);

        Map<String, Object> result = new HashMap<>();
        result.put("streak", goal.getStreak());
        result.put("totalCount", goal.getTotalCount());
        result.put("progress", progress);
        return result;
    }

    private Goal getGoal(Long userId, Long goalId) {
        Goal goal = goalMapper.selectById(goalId);
        if (goal == null || !goal.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.GOAL_NOT_FOUND);
        }
        return goal;
    }
}
