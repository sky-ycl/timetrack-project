package com.ycl.timetrack.service.service;

import com.ycl.timetrack.service.dto.GoalCreateDto;
import com.ycl.timetrack.service.dto.GoalUpdateDto;
import com.ycl.timetrack.service.entity.Goal;
import java.util.List;
import java.util.Map;

public interface GoalService {
    List<Goal> list(Long userId, Integer status);
    Goal create(Long userId, GoalCreateDto dto);
    void update(Long userId, Long goalId, GoalUpdateDto dto);
    void delete(Long userId, Long goalId);
    Map<String, Object> checkin(Long userId, Long goalId);
}
