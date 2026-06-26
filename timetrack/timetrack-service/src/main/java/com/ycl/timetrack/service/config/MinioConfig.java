package com.ycl.timetrack.service.config;

import io.minio.MinioClient;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Description: MinIO 对象存储配置
 * Author: ycl
 * Date: 2026-06-25
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "minio")
public class MinioConfig {

    /** MinIO 服务端点 */
    private String endpoint;

    /** 访问密钥 */
    private String accessKey;

    /** 访问密钥密码 */
    private String secretKey;

    /** 存储桶名称 */
    private String bucketName;

    /**
     * 注册 MinIO 客户端 Bean
     */
    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }
}
