package com.ycl.timetrack.app.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.ycl.timetrack.service.common.Result;
import com.ycl.timetrack.service.dto.CheckinCreateDto;
import com.ycl.timetrack.service.entity.CheckinRecord;
import com.ycl.timetrack.service.service.CheckinService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;

/**
 * Description: 打卡记录接口
 * Author: ycl
 * Date: 2026-06-25
 */
@Tag(name = "打卡接口")
@RestController
@RequestMapping("/api/checkins")
@RequiredArgsConstructor
@Slf4j
public class CheckinController {

    private final CheckinService checkinService;

    /**
     * 发布打卡
     *
     * @param dto 打卡内容、心情、图片、标签等
     * @return 打卡记录
     */
    @Operation(summary = "发布打卡")
    @PostMapping
    public Result<CheckinRecord> publish(@Valid @RequestBody CheckinCreateDto dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(checkinService.publish(userId, dto));
    }

    /**
     * 获取月度打卡记录
     *
     * @param year  年份
     * @param month 月份
     * @return 打卡记录列表
     */
    @Operation(summary = "获取月度打卡记录")
    @GetMapping
    public Result<List<CheckinRecord>> getMonthly(
            @RequestParam Integer year,
            @RequestParam Integer month) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(checkinService.getMonthly(userId, year, month));
    }

    /**
     * 上传打卡媒体文件
     *
     * @param file 图片或视频文件
     * @return 文件URL
     */
    @Operation(summary = "上传打卡媒体文件")
    @PostMapping("/media")
    public Result<Map<String, String>> uploadMedia(@RequestParam("file") MultipartFile file) {
        Long userId = StpUtil.getLoginIdAsLong();
        String url = checkinService.uploadMedia(userId, file);
        return Result.success(Map.of("url", url));
    }
}
