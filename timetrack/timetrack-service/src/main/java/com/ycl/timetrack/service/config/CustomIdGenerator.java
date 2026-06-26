package com.ycl.timetrack.service.config;

import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import com.ycl.timetrack.service.utils.IdUtils;
import org.springframework.stereotype.Component;

/**
 * Description: MyBatis-Plus 自定义ID生成器
 * 使用雪花算法生成唯一主键，替代数据库自增
 * Author: ycl
 * Date: 2026-06-26
 */
@Component
public class CustomIdGenerator implements IdentifierGenerator {

    /**
     * 生成Long类型唯一ID
     */
    @Override
    public Number nextId(Object entity) {
        return IdUtils.nextId();
    }
}
