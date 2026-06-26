package com.ycl.timetrack.service.service;

import com.ycl.timetrack.service.dto.PostPageQuery;
import java.util.Map;

/**
 * Description: 广场动态服务接口
 * Author: ycl
 * Date: 2026-06-25
 */
public interface PostService {

    /**
     * 分页查询动态列表
     *
     * @param userId 当前用户ID（用于判断 hasLiked）
     * @param query  分页查询参数
     * @return 分页结果（list, total, page, size）
     */
    Map<String, Object> page(Long userId, PostPageQuery query);

    /**
     * 点赞/取消点赞（切换）
     *
     * @param userId 用户ID
     * @param postId 动态ID
     * @return 点赞结果（liked, likesCount）
     */
    Map<String, Object> toggleLike(Long userId, Long postId);
}
