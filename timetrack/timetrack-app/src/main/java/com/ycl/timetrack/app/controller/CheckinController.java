package com.ycl.timetrack.app.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.ycl.timetrack.service.common.Result;
import com.ycl.timetrack.service.dto.CheckinCreateDto;
import com.ycl.timetrack.service.entity.CheckinRecord;
import com.ycl.timetrack.service.service.CheckinService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/checkins")
@RequiredArgsConstructor
public class CheckinController {

    private final CheckinService checkinService;

    @PostMapping
    public Result<CheckinRecord> publish(@Valid @RequestBody CheckinCreateDto dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(checkinService.publish(userId, dto));
    }

    @GetMapping
    public Result<List<CheckinRecord>> getMonthly(
            @RequestParam Integer year,
            @RequestParam Integer month) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(checkinService.getMonthly(userId, year, month));
    }

    @PostMapping("/media")
    public Result<Map<String, String>> uploadMedia(@RequestParam("file") MultipartFile file) {
        Long userId = StpUtil.getLoginIdAsLong();
        String url = checkinService.uploadMedia(userId, file);
        return Result.success(Map.of("url", url));
    }
}
