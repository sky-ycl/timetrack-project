package com.ycl.timetrack.service.utils;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.ycl.timetrack.service.config.MailConfig;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

/**
 * Description: 邮件工具类
 * Author: ycl
 * Date: 2026-06-25
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EmailUtils {

    private final JavaMailSender mailSender;
    private final MailConfig mailConfig;

    /**
     * 发送验证码邮件
     *
     * @param email 接收邮箱
     * @param code  6位验证码
     */
    public void sendVerifyCode(String email, String code) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom(mailConfig.getFrom());
            helper.setTo(email);
            helper.setSubject(mailConfig.getSubject());
            helper.setText("<p>您的验证码是：<strong>" + code + "</strong>，5分钟内有效。</p>", true);
            mailSender.send(message);
            log.info("验证码已发送至: {}", email);
        } catch (MessagingException e) {
            log.error("邮件发送失败: {}", email, e);
            throw new RuntimeException("邮件发送失败");
        }
    }
}
