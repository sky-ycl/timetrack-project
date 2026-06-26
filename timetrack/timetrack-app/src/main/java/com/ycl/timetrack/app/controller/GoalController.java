package com.ycl.timetrack.app.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.ycl.timetrack.service.common.Result;
import com.ycl.timetrack.service.dto.GoalCreateDto;
import com.ycl.timetrack.service.dto.GoalUpdateDto;
import com.ycl.timetrack.service.entity.Goal;
import com.ycl.timetrack.service.service.GoalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * Description: 目标管理接口
 * Author: ycl
 * Date: 2026-06-25
 */
@Tag(name = "目标接口")
@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
@Slf4j
public class GoalController {

    private final GoalService goalService;

    /**
     * 获取目标列表
     *
     * @param status 目标状态筛选（可选）
     */
    @Operation(summary = "获取目标列表")
    @GetMapping
    public Result<List<Goal>> list(@RequestParam(required = false) Integer status) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(goalService.list(userId, status));
    }

    /**
     * 创建目标
     *
     * @param dto 创建请求
     * @return 创建的目标
     */
    @Operation(summary = "创建目标")
    @PostMapping
    public Result<Goal> create(@Valid @RequestBody GoalCreateDto dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(goalService.create(userId, dto));
    }

    /**
     * 更新目标
     *
     * @param id  目标ID
     * @param dto 更新请求
     */
    @Operation(summary = "更新目标")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody GoalUpdateDto dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        goalService.update(userId, id, dto);
        return Result.success();
    }

    /**
     * 删除目标
     *
     * @param id 目标ID
     */
    @Operation(summary = "删除目标")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long userId = StpUtil.getLoginIdAsLong();
        goalService.delete(userId, id);
        return Result.success();
    }

    /**
     * 对目标执行打卡
     *
     * @param id 目标ID
     * @return 打卡结果（streak, totalCount, progress）
     */
    @Operation(summary = "目标打卡")
    @PostMapping("/{id}/checkin")
    public Result<Map<String, Object>> checkin(@PathVariable Long id) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(goalService.checkin(userId, id));
    }
}
