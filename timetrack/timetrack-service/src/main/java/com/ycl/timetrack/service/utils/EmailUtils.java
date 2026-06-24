package com.ycl.timetrack.service.utils;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailUtils {

    private final JavaMailSender mailSender;

    public void sendVerifyCode(String email, String code) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom("1474492324@qq.com");
            helper.setTo(email);
            helper.setSubject("每日打卡 - 验证码");
            helper.setText("<p>您的验证码是：<strong>" + code + "</strong>，5分钟内有效。</p>", true);
            mailSender.send(message);
            log.info("验证码已发送至: {}", email);
        } catch (MessagingException e) {
            log.error("邮件发送失败: {}", email, e);
            throw new RuntimeException("邮件发送失败");
        }
    }
}
