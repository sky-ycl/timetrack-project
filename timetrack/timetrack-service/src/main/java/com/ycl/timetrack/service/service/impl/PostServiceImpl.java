package com.ycl.timetrack.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ycl.timetrack.service.dto.PostPageQuery;
import com.ycl.timetrack.service.entity.Post;
import com.ycl.timetrack.service.entity.PostLike;
import com.ycl.timetrack.service.entity.User;
import com.ycl.timetrack.service.mapper.PostLikeMapper;
import com.ycl.timetrack.service.mapper.PostMapper;
import com.ycl.timetrack.service.mapper.UserMapper;
import com.ycl.timetrack.service.service.PostService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.*;

/**
 * Description: 广场动态服务实现
 * Author: ycl
 * Date: 2026-06-25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostMapper postMapper;
    private final PostLikeMapper postLikeMapper;
    private final UserMapper userMapper;

    /**
     * 分页查询动态列表
     * 包含作者信息和当前用户是否已点赞
     */
    @Override
    public Map<String, Object> page(Long userId, PostPageQuery query) {
        Page<Post> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<Post>()
                .orderByDesc(Post::getCreateTime);

        // 按话题筛选
        if (query.getTopic() != null && !query.getTopic().isEmpty()) {
            wrapper.like(Post::getTags, query.getTopic());
        }

        Page<Post> result = postMapper.selectPage(page, wrapper);

        // 组装返回数据（包含作者信息和点赞状态）
        List<Map<String, Object>> list = new ArrayList<>();
        for (Post post : result.getRecords()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", post.getPostId());

            // 查询作者信息
            User author = userMapper.selectById(post.getUserId());
            if (author != null) {
                item.put("author", Map.of(
                        "nickname", author.getNickname() != null ? author.getNickname() : "",
                        "avatar", author.getAvatar() != null ? author.getAvatar() : ""
                ));
            }

            item.put("content", post.getContent());
            item.put("image", post.getImage());
            item.put("tags", post.getTags());
            item.put("likesCount", post.getLikesCount());
            item.put("commentsCount", post.getCommentsCount());
            item.put("createTime", post.getCreateTime());

            // 判断当前用户是否已点赞
            long liked = postLikeMapper.selectCount(
                    new LambdaQueryWrapper<PostLike>()
                            .eq(PostLike::getPostId, post.getPostId())
                            .eq(PostLike::getUserId, userId)
            );
            item.put("hasLiked", liked > 0);

            list.add(item);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", list);
        data.put("total", result.getTotal());
        data.put("page", query.getPage());
        data.put("size", query.getSize());
        return data;
    }

    /**
     * 点赞/取消点赞（切换模式）
     * 已赞则取消，未赞则点赞
     */
    @Override
    public Map<String, Object> toggleLike(Long userId, Long postId) {
        // 查询是否已点赞
        PostLike existing = postLikeMapper.selectOne(
                new LambdaQueryWrapper<PostLike>()
                        .eq(PostLike::getPostId, postId)
                        .eq(PostLike::getUserId, userId)
        );

        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new RuntimeException("动态不存在");
        }

        boolean liked;
        if (existing != null) {
            // 取消点赞
            postLikeMapper.deleteById(existing.getPostLikeId());
            post.setLikesCount(Math.max(0, post.getLikesCount() - 1));
            liked = false;
        } else {
            // 点赞
            PostLike like = PostLike.builder().postId(postId).userId(userId).build();
            postLikeMapper.insert(like);
            post.setLikesCount(post.getLikesCount() + 1);
            liked = true;
        }
        postMapper.updateById(post);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("liked", liked);
        result.put("likesCount", post.getLikesCount());
        return result;
    }
}
