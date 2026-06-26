package com.ycl.timetrack.app.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.ycl.timetrack.service.common.Result;
import com.ycl.timetrack.service.dto.PostPageQuery;
import com.ycl.timetrack.service.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * Description: 广场动态接口
 * Author: ycl
 * Date: 2026-06-25
 */
@Tag(name = "广场接口")
@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
@Slf4j
public class PostController {

    private final PostService postService;

    /**
     * 分页查询动态列表
     *
     * @param query 分页查询参数（page, size, topic）
     * @return 动态列表（含作者信息、hasLiked）
     */
    @Operation(summary = "分页查询动态列表")
    @GetMapping
    public Result<Map<String, Object>> page(PostPageQuery query) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(postService.page(userId, query));
    }

    /**
     * 点赞/取消点赞（切换）
     *
     * @param id 动态ID
     * @return 点赞状态和最新点赞数
     */
    @Operation(summary = "点赞/取消点赞")
    @PostMapping("/{id}/like")
    public Result<Map<String, Object>> toggleLike(@PathVariable Long id) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(postService.toggleLike(userId, id));
    }
}
