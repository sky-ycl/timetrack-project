package com.ycl.timetrack.service.service;

import com.ycl.timetrack.service.dto.PostPageQuery;
import java.util.Map;

public interface PostService {
    Map<String, Object> page(Long userId, PostPageQuery query);
    Map<String, Object> toggleLike(Long userId, Long postId);
}
