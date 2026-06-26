package com.ycl.timetrack.service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Description: 邮件配置类
 * Author: ycl
 * Date: 2026-06-25
 */
@Data
@Component
@ConfigurationProperties(prefix = "mail")
public class MailConfig {

    /** 发件人邮箱 */
    private String from;

    /** 邮件主题 */
    private String subject;
}
