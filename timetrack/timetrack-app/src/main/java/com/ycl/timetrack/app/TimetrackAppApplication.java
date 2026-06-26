package com.ycl.timetrack.app;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Description: 每日打卡小程序启动类
 * Author: ycl
 * Date: 2026-06-25
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.ycl.timetrack")
@MapperScan("com.ycl.timetrack.service.mapper")
public class TimetrackAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(TimetrackAppApplication.class, args);
    }
}
