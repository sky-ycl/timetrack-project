package com.ycl.timetrack.service.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ycl.timetrack.service.exception.BusinessException;
import com.ycl.timetrack.service.common.ErrorCode;
import com.ycl.timetrack.service.dto.LoginDto;
import com.ycl.timetrack.service.dto.SendCodeDto;
import com.ycl.timetrack.service.entity.User;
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

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final EmailUtils emailUtils;
    private final StringRedisTemplate redisTemplate;
    private final UserMapper userMapper;

    private static final String CODE_PREFIX = "verify:code:";
    private static final long CODE_EXPIRE_MINUTES = 5;

    @Override
    public void sendCode(SendCodeDto dto) {
        String code = String.format("%06d", new Random().nextInt(1000000));
        redisTemplate.opsForValue().set(
                CODE_PREFIX + dto.getEmail(),
                code,
                CODE_EXPIRE_MINUTES,
                TimeUnit.MINUTES
        );
        emailUtils.sendVerifyCode(dto.getEmail(), code);
    }

    @Override
    public Map<String, Object> login(LoginDto dto) {
        // 校验验证码
        String cachedCode = redisTemplate.opsForValue().get(CODE_PREFIX + dto.getEmail());
        if (cachedCode == null) {
            throw new BusinessException(ErrorCode.VERIFY_CODE_EXPIRED);
        }
        if (!cachedCode.equals(dto.getCode())) {
            throw new BusinessException(ErrorCode.VERIFY_CODE_ERROR);
        }
        redisTemplate.delete(CODE_PREFIX + dto.getEmail());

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
        }

        // Sa-Token 登录
        StpUtil.login(user.getId());
        String token = StpUtil.getTokenValue();

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        return result;
    }
}
