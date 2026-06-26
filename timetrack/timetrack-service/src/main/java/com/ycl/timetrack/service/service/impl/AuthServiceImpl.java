package com.ycl.timetrack.service.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ycl.timetrack.service.common.ErrorCode;
import com.ycl.timetrack.service.constant.RedisKey;
import com.ycl.timetrack.service.dto.LoginDto;
import com.ycl.timetrack.service.dto.SendCodeDto;
import com.ycl.timetrack.service.entity.User;
import com.ycl.timetrack.service.exception.BusinessException;
import com.ycl.timetrack.service.mapper.UserMapper;
import com.ycl.timetrack.service.service.AuthService;
import com.ycl.timetrack.service.utils.EmailUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * Description: 认证服务实现
 * Author: ycl
 * Date: 2026-06-25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final EmailUtils emailUtils;
    private final StringRedisTemplate redisTemplate;
    private final UserMapper userMapper;

    /** 验证码有效期（分钟） */
    private static final long CODE_EXPIRE_MINUTES = 5;

    /**
     * 发送邮箱验证码
     * 生成6位随机数字，存入Redis，通过SMTP发送
     */
    @Override
    public void sendCode(SendCodeDto dto) {
        // 生成6位随机验证码
        String code = String.format("%06d", new Random().nextInt(1000000));

        // 存入Redis，5分钟过期
        redisTemplate.opsForValue().set(
                RedisKey.verifyCode(dto.getEmail()),
                code,
                CODE_EXPIRE_MINUTES,
                TimeUnit.MINUTES
        );

        // 发送邮件
        emailUtils.sendVerifyCode(dto.getEmail(), code);
        log.info("验证码已发送 email:{}", dto.getEmail());
    }

    /**
     * 邮箱验证码登录
     * 校验验证码 → 查找或创建用户 → Sa-Token 登录
     */
    @Override
    public Map<String, Object> login(LoginDto dto) {
        // 校验验证码
        String cachedCode = redisTemplate.opsForValue().get(RedisKey.verifyCode(dto.getEmail()));
        if (cachedCode == null) {
            throw new BusinessException(ErrorCode.VERIFY_CODE_EXPIRED);
        }
        if (!cachedCode.equals(dto.getCode())) {
            throw new BusinessException(ErrorCode.VERIFY_CODE_ERROR);
        }
        // 验证通过后删除验证码
        redisTemplate.delete(RedisKey.verifyCode(dto.getEmail()));

        // 查找或创建用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getEmail, dto.getEmail())
        );
        if (user == null) {
            user = User.builder()
                    .email(dto.getEmail())
                    .nickname("用户" + dto.getEmail().substring(0, 4))
                    .gender(0)
                    .streak(0)
                    .maxStreak(0)
                    .build();
            userMapper.insert(user);
            log.info("新用户注册 userId:{}", user.getUserId());
        }

        // Sa-Token 登录
        StpUtil.login(user.getUserId());
        String token = StpUtil.getTokenValue();
        log.info("用户登录成功 userId:{}", user.getUserId());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        return result;
    }
}
