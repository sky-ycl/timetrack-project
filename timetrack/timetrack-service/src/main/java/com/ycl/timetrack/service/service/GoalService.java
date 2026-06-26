package com.ycl.timetrack.service.service;

import com.ycl.timetrack.service.dto.GoalCreateDto;
import com.ycl.timetrack.service.dto.GoalUpdateDto;
import com.ycl.timetrack.service.entity.Goal;
import java.util.List;
import java.util.Map;

/**
 * Description: 目标服务接口
 * Author: ycl
 * Date: 2026-06-25
 */
public interface GoalService {

    /**
     * 获取目标列表
     *
     * @param userId 用户ID
     * @param status 目标状态筛选（可选）
     * @return 目标列表
     */
    List<Goal> list(Long userId, Integer status);

    /**
     * 创建目标
     *
     * @param userId 用户ID
     * @param dto    创建请求
     * @return 创建的目标
     */
    Goal create(Long userId, GoalCreateDto dto);

    /**
     * 更新目标（部分更新）
     *
     * @param userId 用户ID
     * @param goalId 目标ID
     * @param dto    更新请求
     */
    void update(Long userId, Long goalId, GoalUpdateDto dto);

    /**
     * 删除目标（逻辑删除）
     *
     * @param userId 用户ID
     * @param goalId 目标ID
     */
    void delete(Long userId, Long goalId);

    /**
     * 对目标执行打卡
     *
     * @param userId 用户ID
     * @param goalId 目标ID
     * @return 打卡结果（streak, totalCount, progress）
     */
    Map<String, Object> checkin(Long userId, Long goalId);
}
