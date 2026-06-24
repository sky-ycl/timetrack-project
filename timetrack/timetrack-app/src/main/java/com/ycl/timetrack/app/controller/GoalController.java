package com.ycl.timetrack.app.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.ycl.timetrack.service.common.Result;
import com.ycl.timetrack.service.dto.GoalCreateDto;
import com.ycl.timetrack.service.dto.GoalUpdateDto;
import com.ycl.timetrack.service.entity.Goal;
import com.ycl.timetrack.service.service.GoalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
public class GoalController {

    private final GoalService goalService;

    @GetMapping
    public Result<List<Goal>> list(@RequestParam(required = false) Integer status) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(goalService.list(userId, status));
    }

    @PostMapping
    public Result<Goal> create(@Valid @RequestBody GoalCreateDto dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(goalService.create(userId, dto));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody GoalUpdateDto dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        goalService.update(userId, id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long userId = StpUtil.getLoginIdAsLong();
        goalService.delete(userId, id);
        return Result.success();
    }

    @PostMapping("/{id}/checkin")
    public Result<Map<String, Object>> checkin(@PathVariable Long id) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(goalService.checkin(userId, id));
    }
}
