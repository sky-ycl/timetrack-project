package com.ycl.timetrack.app.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.ycl.timetrack.service.common.Result;
import com.ycl.timetrack.service.dto.PostPageQuery;
import com.ycl.timetrack.service.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @GetMapping
    public Result<Map<String, Object>> page(PostPageQuery query) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(postService.page(userId, query));
    }

    @PostMapping("/{id}/like")
    public Result<Map<String, Object>> toggleLike(@PathVariable Long id) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(postService.toggleLike(userId, id));
    }
}
