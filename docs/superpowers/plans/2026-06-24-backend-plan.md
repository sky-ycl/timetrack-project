# 每日打卡后端 — 实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 为打卡微信小程序实现完整的后端 API，分 7 个阶段逐步完成

**Architecture:** Spring Boot 3 多模块（app + service），service 层包含 Entity/Mapper/Service/Config/工具类，app 层仅包含 Controller

**Tech Stack:** Java 21, Spring Boot 3.x, MyBatis-Plus 3.5.x, Sa-Token 1.38.x, Redis 7.x, MinIO, MySQL 8.x

## Global Constraints

- Java 21 + Spring Boot 3.x + MyBatis-Plus 3.5.x
- Sa-Token 认证，Redis 缓存/验证码，MinIO 对象存储，MySQL 8
- app 模块接口前缀 `/api/`，admin 模块 `/admin/`
- 所有 Entity 继承 BaseEntity（deleted, state, create_time, create_account_id, modify_time, modify_account_id）
- Entity 使用 @Data @Builder @NoArgsConstructor @AllArgsConstructor
- Service 接口在 service/，实现在 service/impl/，实现类 @Service + @Slf4j
- Controller 返回 Result<T>（Result.success / Result.fail）
- 需登录接口用 @SaCheckLogin
- 表名 snake_case，字段名 snake_case，JSON 字段 TEXT 类型，逻辑删除 deleted（0未删除 1已删除）
- SMTP 邮箱：1474492324@qq.com

---

## File Structure

```
timetrack/
├── pom.xml                              # 父 POM（Spring Boot 3 依赖管理）
├── timetrack-service/
│   ├── pom.xml
│   └── src/main/java/com/ycl/timetrack/service/
│       ├── common/
│       │   ├── Result.java              # 统一响应 { code, message, data }
│       │   ├── BaseEntity.java          # 公共字段基类
│       │   ├── ErrorCode.java           # 错误码枚举
│       │   └── BusinessException.java   # 业务异常
│       ├── entity/
│       │   ├── User.java
│       │   ├── Goal.java
│       │   ├── CheckinRecord.java
│       │   ├── Post.java
│       │   ├── PostLike.java
│       │   └── VerifyCode.java
│       ├── mapper/
│       │   ├── UserMapper.java
│       │   ├── GoalMapper.java
│       │   ├── CheckinRecordMapper.java
│       │   ├── PostMapper.java
│       │   ├── PostLikeMapper.java
│       │   └── VerifyCodeMapper.java
│       ├── dto/
│       │   ├── SendCodeDto.java
│       │   ├── LoginDto.java
│       │   ├── GoalCreateDto.java
│       │   ├── GoalUpdateDto.java
│       │   ├── CheckinCreateDto.java
│       │   ├── UserProfileUpdateDto.java
│       │   └── PostPageQuery.java
│       ├── service/
│       │   ├── AuthService.java
│       │   ├── UserService.java
│       │   ├── GoalService.java
│       │   ├── CheckinService.java
│       │   ├── PostService.java
│       │   └── impl/
│       │       ├── AuthServiceImpl.java
│       │       ├── UserServiceImpl.java
│       │       ├── GoalServiceImpl.java
│       │       ├── CheckinServiceImpl.java
│       │       └── PostServiceImpl.java
│       ├── config/
│       │   ├── MybatisPlusConfig.java
│       │   ├── RedisConfig.java
│       │   ├── SaTokenConfig.java
│       │   └── MinioConfig.java
│       └── utils/
│           ├── MinioUtils.java
│           └── EmailUtils.java
└── timetrack-app/
    ├── pom.xml
    └── src/main/
        ├── java/com/ycl/timetrack/app/
        │   ├── TimetrackAppApplication.java
        │   └── controller/
        │       ├── AuthController.java
        │       ├── UserController.java
        │       ├── GoalController.java
        │       ├── CheckinController.java
        │       └── PostController.java
        └── resources/
            └── application.yml
```

---

### Task 1: 项目骨架 — POM 依赖 + 公共类

**Files:**
- Modify: `timetrack/pom.xml`（父 POM 添加 Spring Boot 依赖管理）
- Modify: `timetrack/timetrack-service/pom.xml`（添加 service 层依赖）
- Modify: `timetrack/timetrack-app/pom.xml`（添加 app 层依赖）
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/common/Result.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/common/BaseEntity.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/common/ErrorCode.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/exception/BusinessException.java`

**Interfaces:**
- Produces: `Result<T>` with static methods `success()`, `success(data)`, `fail(code, msg)`, `fail(errorCode)`
- Produces: `BaseEntity` with fields: deleted, state, createTime, createAccountId, modifyTime, modifyAccountId
- Produces: `ErrorCode` enum with: SUCCESS(200), PARAM_ERROR(400), UNAUTHORIZED(401), FORBIDDEN(403), INTERNAL_ERROR(500)
- Produces: `BusinessException extends RuntimeException` with errorCode and message

- [ ] **Step 1: 更新父 POM**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.5</version>
        <relativePath/>
    </parent>

    <groupId>com.ycl</groupId>
    <artifactId>timetrack</artifactId>
    <version>1.0-SNAPSHOT</version>
    <packaging>pom</packaging>

    <modules>
        <module>timetrack-admin</module>
        <module>timetrack-service</module>
        <module>timetrack-app</module>
    </modules>

    <properties>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <mybatis-plus.version>3.5.5</mybatis-plus.version>
        <sa-token.version>1.38.0</sa-token.version>
        <minio.version>8.5.7</minio.version>
    </properties>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>com.baomidou</groupId>
                <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
                <version>${mybatis-plus.version}</version>
            </dependency>
            <dependency>
                <groupId>cn.dev33</groupId>
                <artifactId>sa-token-spring-boot3-starter</artifactId>
                <version>${sa-token.version}</version>
            </dependency>
            <dependency>
                <groupId>cn.dev33</groupId>
                <artifactId>sa-token-redis-jackson</artifactId>
                <version>${sa-token.version}</version>
            </dependency>
            <dependency>
                <groupId>io.minio</groupId>
                <artifactId>minio</artifactId>
                <version>${minio.version}</version>
            </dependency>
            <dependency>
                <groupId>com.ycl</groupId>
                <artifactId>timetrack-service</artifactId>
                <version>${project.version}</version>
            </dependency>
        </dependencies>
    </dependencyManagement>
</project>
```

- [ ] **Step 2: 更新 timetrack-service/pom.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.ycl</groupId>
        <artifactId>timetrack</artifactId>
        <version>1.0-SNAPSHOT</version>
    </parent>

    <artifactId>timetrack-service</artifactId>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-redis</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-mail</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>cn.dev33</groupId>
            <artifactId>sa-token-spring-boot3-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>cn.dev33</groupId>
            <artifactId>sa-token-redis-jackson</artifactId>
        </dependency>
        <dependency>
            <groupId>io.minio</groupId>
            <artifactId>minio</artifactId>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>org.apache.commons</groupId>
            <artifactId>commons-pool2</artifactId>
        </dependency>
    </dependencies>
</project>
```

- [ ] **Step 3: 更新 timetrack-app/pom.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.ycl</groupId>
        <artifactId>timetrack</artifactId>
        <version>1.0-SNAPSHOT</version>
    </parent>

    <artifactId>timetrack-app</artifactId>

    <dependencies>
        <dependency>
            <groupId>com.ycl</groupId>
            <artifactId>timetrack-service</artifactId>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] **Step 4: 创建 Result.java**

```java
// exception 包
package com.ycl.timetrack.service.exception;

import lombok.Data;

@Data
public class Result<T> {
    private Integer code;
    private String message;
    private T data;

    public static <T> Result<T> success() {
        Result<T> r = new Result<>();
        r.setCode(200);
        r.setMessage("success");
        return r;
    }

    public static <T> Result<T> success(T data) {
        Result<T> r = new Result<>();
        r.setCode(200);
        r.setMessage("success");
        r.setData(data);
        return r;
    }

    public static <T> Result<T> fail(Integer code, String message) {
        Result<T> r = new Result<>();
        r.setCode(code);
        r.setMessage(message);
        return r;
    }

    public static <T> Result<T> fail(ErrorCode errorCode) {
        Result<T> r = new Result<>();
        r.setCode(errorCode.getCode());
        r.setMessage(errorCode.getMessage());
        return r;
    }
}
```

- [ ] **Step 5: 创建 BaseEntity.java**

```java
// exception 包
package com.ycl.timetrack.service.exception;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableLogic
    private Integer deleted;

    private Integer state;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT)
    private Long createAccountId;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime modifyTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long modifyAccountId;
}
```

- [ ] **Step 6: 创建 ErrorCode.java**

```java
// exception 包
package com.ycl.timetrack.service.exception;

import lombok.Getter;

@Getter
public enum ErrorCode {
    SUCCESS(200, "success"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未登录"),
    FORBIDDEN(403, "无权限"),
    INTERNAL_ERROR(500, "服务器错误"),
    VERIFY_CODE_EXPIRED(1001, "验证码已过期"),
    VERIFY_CODE_ERROR(1002, "验证码错误"),
    USER_NOT_FOUND(1003, "用户不存在"),
    GOAL_NOT_FOUND(1004, "目标不存在");

    private final Integer code;
    private final String message;

    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
```

- [ ] **Step 7: 创建 BusinessException.java**

```java
// exception 包
package com.ycl.timetrack.service.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
    private final Integer code;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
```

- [ ] **Step 8: 验证编译**

```bash
cd timetrack && mvn compile -pl timetrack-service -am
```

Expected: BUILD SUCCESS

- [ ] **Step 9: Commit**

```bash
git add -A && git commit -m "feat: 项目骨架 — Spring Boot 3 POM 依赖、BaseEntity、统一响应、业务异常"
```

---

### Task 2: 配置类 + application.yml

**Files:**
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/config/MybatisPlusConfig.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/config/RedisConfig.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/config/SaTokenConfig.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/config/MinioConfig.java`
- Create: `timetrack/timetrack-app/src/main/java/com/ycl/timetrack/app/TimetrackAppApplication.java`
- Create: `timetrack/timetrack-app/src/main/resources/application.yml`

**Interfaces:**
- Produces: `MybatisPlusConfig` with `MetaObjectHandler` 自动填充 createTime/modifyTime/createAccountId/modifyAccountId
- Produces: `MinioConfig` 读取 `minio.*` 配置，注册 `MinioClient` Bean
- Produces: `SaTokenConfig` 配置拦截器，排除 `/api/auth/**` 公开接口
- Produces: `application.yml` 完整配置

- [ ] **Step 1: 创建 MybatisPlusConfig.java**

```java
package com.ycl.timetrack.service.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.LocalDateTime;

@Configuration
public class MybatisPlusConfig {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor());
        return interceptor;
    }

    @Bean
    public MetaObjectHandler metaObjectHandler() {
        return new MetaObjectHandler() {
            @Override
            public void insertFill(MetaObject metaObject) {
                this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
                this.strictInsertFill(metaObject, "modifyTime", LocalDateTime.class, LocalDateTime.now());
                // createAccountId 和 modifyAccountId 由 Sa-Token 获取当前用户ID填充
            }

            @Override
            public void updateFill(MetaObject metaObject) {
                this.strictUpdateFill(metaObject, "modifyTime", LocalDateTime.class, LocalDateTime.now());
            }
        };
    }
}
```

- [ ] **Step 2: 创建 MinioConfig.java**

```java
package com.ycl.timetrack.service.config;

import io.minio.MinioClient;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "minio")
public class MinioConfig {
    private String endpoint;
    private String accessKey;
    private String secretKey;
    private String bucketName;

    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }
}
```

- [ ] **Step 3: 创建 SaTokenConfig.java**

```java
package com.ycl.timetrack.service.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(handle -> StpUtil.checkLogin()))
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/**");
    }
}
```

- [ ] **Step 4: 创建 RedisConfig.java**

```java
package com.ycl.timetrack.service.config;

import org.springframework.context.annotation.Configuration;

@Configuration
public class RedisConfig {
    // Redis 使用 Spring Boot 自动配置即可
    // Sa-Token 的 Redis 集成通过 sa-token-redis-jackson 自动生效
}
```

- [ ] **Step 5: 创建 TimetrackAppApplication.java**

```java
package com.ycl.timetrack.app;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.ycl.timetrack")
@MapperScan("com.ycl.timetrack.service.mapper")
public class TimetrackAppApplication {
    public static void main(String[] args) {
        SpringApplication.run(TimetrackAppApplication.class, args);
    }
}
```

- [ ] **Step 6: 创建 application.yml**

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/timetrack?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8
    username: root
    password: your_password
  data:
    redis:
      host: localhost
      port: 6379
      database: 0
  mail:
    host: smtp.qq.com
    port: 465
    username: 1474492324@qq.com
    password: your_smtp_password
    properties:
      mail:
        smtp:
          ssl:
            enable: true

mybatis-plus:
  mapper-locations: classpath*:mapper/**/*.xml
  configuration:
    map-underscore-to-camel-case: true
  global-config:
    db-config:
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0

sa-token:
  token-name: Authorization
  timeout: 2592000
  is-concurrent: true
  is-share: true
  token-style: uuid

minio:
  endpoint: http://localhost:9000
  access-key: minioadmin
  secret-key: minioadmin
  bucket-name: timetrack
```

- [ ] **Step 7: 验证编译**

```bash
cd timetrack && mvn compile -pl timetrack-app -am
```

Expected: BUILD SUCCESS

- [ ] **Step 8: Commit**

```bash
git add -A && git commit -m "feat: 配置类 — MyBatis-Plus、Redis、Sa-Token、MinIO + application.yml"
```

---

### Task 3: Entity + Mapper

**Files:**
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/entity/User.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/entity/Goal.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/entity/CheckinRecord.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/entity/Post.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/entity/PostLike.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/entity/VerifyCode.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/mapper/UserMapper.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/mapper/GoalMapper.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/mapper/CheckinRecordMapper.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/mapper/PostMapper.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/mapper/PostLikeMapper.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/mapper/VerifyCodeMapper.java`

**Interfaces:**
- Produces: 6 Entity 类，均继承 BaseEntity
- Produces: 6 Mapper 接口，均继承 BaseMapper<Entity>

- [ ] **Step 1: 创建 User.java**

```java
package com.ycl.timetrack.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ycl.timetrack.service.common.BaseEntity;
import lombok.*;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("user")
public class User extends BaseEntity {
    private String openid;
    private String email;
    private String nickname;
    private String avatar;
    private Integer gender;
    private String bio;
    private LocalDate birthday;
    private String city;
    private Integer streak;
    private Integer maxStreak;
}
```

- [ ] **Step 2: 创建 Goal.java**

```java
package com.ycl.timetrack.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ycl.timetrack.service.common.BaseEntity;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("goal")
public class Goal extends BaseEntity {
    private Long userId;
    private String name;
    private String icon;
    private String color;
    private Integer status;
    private Integer frequency;
    private String customDays;
    private Integer streak;
    private Integer totalCount;
}
```

- [ ] **Step 3: 创建 CheckinRecord.java**

```java
package com.ycl.timetrack.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ycl.timetrack.service.common.BaseEntity;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("checkin_record")
public class CheckinRecord extends BaseEntity {
    private Long userId;
    private Long goalId;
    private String content;
    private Integer mood;
    private String images;
    private Integer isPublic;
    private String tags;
}
```

- [ ] **Step 4: 创建 Post.java**

```java
package com.ycl.timetrack.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ycl.timetrack.service.common.BaseEntity;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("post")
public class Post extends BaseEntity {
    private Long userId;
    private Long checkinId;
    private String content;
    private String image;
    private String tags;
    private Integer likesCount;
    private Integer commentsCount;
}
```

- [ ] **Step 5: 创建 PostLike.java**

```java
package com.ycl.timetrack.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ycl.timetrack.service.common.BaseEntity;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("post_like")
public class PostLike extends BaseEntity {
    private Long postId;
    private Long userId;
}
```

- [ ] **Step 6: 创建 VerifyCode.java**

```java
package com.ycl.timetrack.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ycl.timetrack.service.common.BaseEntity;
import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("verify_code")
public class VerifyCode extends BaseEntity {
    private String email;
    private String code;
    private Integer used;
    private LocalDateTime expireAt;
}
```

- [ ] **Step 7: 创建 6 个 Mapper 接口**

每个 Mapper 文件内容相同模式：

```java
package com.ycl.timetrack.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ycl.timetrack.service.entity.User;

public interface UserMapper extends BaseMapper<User> {
}
```

其余 5 个同理，替换泛型参数即可：GoalMapper, CheckinRecordMapper, PostMapper, PostLikeMapper, VerifyCodeMapper。

- [ ] **Step 8: 验证编译**

```bash
cd timetrack && mvn compile -pl timetrack-service -am
```

Expected: BUILD SUCCESS

- [ ] **Step 9: Commit**

```bash
git add -A && git commit -m "feat: 添加 Entity 和 Mapper — User、Goal、CheckinRecord、Post、PostLike、VerifyCode"
```

---

### Task 4: 用户认证 — AuthService + AuthController

**Files:**
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/dto/SendCodeDto.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/dto/LoginDto.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/service/AuthService.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/service/impl/AuthServiceImpl.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/utils/EmailUtils.java`
- Create: `timetrack/timetrack-app/src/main/java/com/ycl/timetrack/app/controller/AuthController.java`

**Interfaces:**
- Produces: `AuthService.sendCode(email)` — 发送验证码，存入 Redis（5分钟过期）
- Produces: `AuthService.login(email, code)` — 验证码校验，返回 Sa-Token
- Produces: `POST /api/auth/send-code` — 请求体 SendCodeDto
- Produces: `POST /api/auth/login` — 请求体 LoginDto，返回 { token, user }

- [ ] **Step 1: 创建 SendCodeDto.java**

```java
package com.ycl.timetrack.service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SendCodeDto {
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;
}
```

- [ ] **Step 2: 创建 LoginDto.java**

```java
package com.ycl.timetrack.service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginDto {
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;

    @NotBlank(message = "验证码不能为空")
    private String code;
}
```

- [ ] **Step 3: 创建 EmailUtils.java**

```java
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
```

- [ ] **Step 4: 创建 AuthService 接口**

```java
package com.ycl.timetrack.service.service;

import com.ycl.timetrack.service.dto.LoginDto;
import com.ycl.timetrack.service.dto.SendCodeDto;
import java.util.Map;

public interface AuthService {
    void sendCode(SendCodeDto dto);
    Map<String, Object> login(LoginDto dto);
}
```

- [ ] **Step 5: 创建 AuthServiceImpl.java**

```java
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
```

- [ ] **Step 6: 创建 AuthController.java**

```java
package com.ycl.timetrack.app.controller;

import com.ycl.timetrack.service.common.Result;
import com.ycl.timetrack.service.dto.LoginDto;
import com.ycl.timetrack.service.dto.SendCodeDto;
import com.ycl.timetrack.service.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/send-code")
    public Result<Void> sendCode(@Valid @RequestBody SendCodeDto dto) {
        authService.sendCode(dto);
        return Result.success();
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDto dto) {
        return Result.success(authService.login(dto));
    }
}
```

- [ ] **Step 7: 验证编译**

```bash
cd timetrack && mvn compile -pl timetrack-app -am
```

Expected: BUILD SUCCESS

- [ ] **Step 8: Commit**

```bash
git add -A && git commit -m "feat: 用户认证 — 邮箱验证码发送、登录、Sa-Token 会话"
```

---

### Task 5: 用户模块 — UserService + UserController

**Files:**
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/dto/UserProfileUpdateDto.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/service/UserService.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/service/impl/UserServiceImpl.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/utils/MinioUtils.java`
- Create: `timetrack/timetrack-app/src/main/java/com/ycl/timetrack/app/controller/UserController.java`

**Interfaces:**
- Produces: `UserService.getProfile(userId)` — 返回 User
- Produces: `UserService.updateProfile(userId, dto)` — 更新昵称/签名/性别/生日/城市
- Produces: `UserService.uploadAvatar(userId, file)` — 上传头像到 MinIO
- Produces: `UserService.getStats(userId)` — 返回 UserStats
- Produces: `GET /api/user/profile` — @SaCheckLogin
- Produces: `PUT /api/user/profile` — @SaCheckLogin
- Produces: `POST /api/user/avatar` — @SaCheckLogin, multipart
- Produces: `GET /api/user/stats` — @SaCheckLogin

- [ ] **Step 1: 创建 UserProfileUpdateDto.java**

```java
package com.ycl.timetrack.service.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class UserProfileUpdateDto {
    private String nickname;
    private String bio;
    private Integer gender;
    private LocalDate birthday;
    private String city;
}
```

- [ ] **Step 2: 创建 MinioUtils.java**

```java
package com.ycl.timetrack.service.utils;

import com.ycl.timetrack.service.config.MinioConfig;
import io.minio.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class MinioUtils {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;

    public String uploadFile(MultipartFile file, String directory) {
        try {
            String objectName = directory + "/" + UUID.randomUUID() + getExtension(file.getOriginalFilename());

            // 确保 bucket 存在
            boolean exists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(minioConfig.getBucketName()).build()
            );
            if (!exists) {
                minioClient.makeBucket(
                        MakeBucketArgs.builder().bucket(minioConfig.getBucketName()).build()
                );
            }

            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .object(objectName)
                            .stream(file.getInputStream(), file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );

            return minioConfig.getEndpoint() + "/" + minioConfig.getBucketName() + "/" + objectName;
        } catch (Exception e) {
            log.error("MinIO 上传失败", e);
            throw new RuntimeException("文件上传失败");
        }
    }

    private String getExtension(String filename) {
        if (filename == null) return "";
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot) : "";
    }
}
```

- [ ] **Step 3: 创建 UserService 接口**

```java
package com.ycl.timetrack.service.service;

import com.ycl.timetrack.service.dto.UserProfileUpdateDto;
import com.ycl.timetrack.service.entity.User;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;

public interface UserService {
    User getProfile(Long userId);
    void updateProfile(Long userId, UserProfileUpdateDto dto);
    String uploadAvatar(Long userId, MultipartFile file);
    Map<String, Object> getStats(Long userId);
}
```

- [ ] **Step 4: 创建 UserServiceImpl.java**

```java
package com.ycl.timetrack.service.service.impl;

import com.ycl.timetrack.service.exception.BusinessException;
import com.ycl.timetrack.service.common.ErrorCode;
import com.ycl.timetrack.service.dto.UserProfileUpdateDto;
import com.ycl.timetrack.service.entity.User;
import com.ycl.timetrack.service.mapper.CheckinRecordMapper;
import com.ycl.timetrack.service.mapper.GoalMapper;
import com.ycl.timetrack.service.mapper.PostMapper;
import com.ycl.timetrack.service.mapper.UserMapper;
import com.ycl.timetrack.service.service.UserService;
import com.ycl.timetrack.service.utils.MinioUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final GoalMapper goalMapper;
    private final CheckinRecordMapper checkinRecordMapper;
    private final PostMapper postMapper;
    private final MinioUtils minioUtils;

    @Override
    public User getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        return user;
    }

    @Override
    public void updateProfile(Long userId, UserProfileUpdateDto dto) {
        User user = getProfile(userId);
        if (dto.getNickname() != null) user.setNickname(dto.getNickname());
        if (dto.getBio() != null) user.setBio(dto.getBio());
        if (dto.getGender() != null) user.setGender(dto.getGender());
        if (dto.getBirthday() != null) user.setBirthday(dto.getBirthday());
        if (dto.getCity() != null) user.setCity(dto.getCity());
        userMapper.updateById(user);
    }

    @Override
    public String uploadAvatar(Long userId, MultipartFile file) {
        String url = minioUtils.uploadFile(file, "avatar");
        User user = getProfile(userId);
        user.setAvatar(url);
        userMapper.updateById(user);
        return url;
    }

    @Override
    public Map<String, Object> getStats(Long userId) {
        User user = getProfile(userId);
        long totalCheckins = checkinRecordMapper.selectCount(
                new LambdaQueryWrapper<com.ycl.timetrack.service.entity.CheckinRecord>()
                        .eq(com.ycl.timetrack.service.entity.CheckinRecord::getUserId, userId)
        );
        long activeGoals = goalMapper.selectCount(
                new LambdaQueryWrapper<com.ycl.timetrack.service.entity.Goal>()
                        .eq(com.ycl.timetrack.service.entity.Goal::getUserId, userId)
                        .eq(com.ycl.timetrack.service.entity.Goal::getStatus, 0)
        );

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCheckins", totalCheckins);
        stats.put("monthlyRate", 92); // TODO: 计算本月完成率
        stats.put("activeGoals", activeGoals);
        stats.put("maxStreak", user.getMaxStreak());
        stats.put("medals", 0); // TODO: 勋章系统
        stats.put("totalLikes", 0); // TODO: 统计获赞数
        return stats;
    }
}
```

- [ ] **Step 5: 创建 UserController.java**

```java
package com.ycl.timetrack.app.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.ycl.timetrack.service.common.Result;
import com.ycl.timetrack.service.dto.UserProfileUpdateDto;
import com.ycl.timetrack.service.entity.User;
import com.ycl.timetrack.service.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    public Result<User> getProfile() {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(userService.getProfile(userId));
    }

    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody UserProfileUpdateDto dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        userService.updateProfile(userId, dto);
        return Result.success();
    }

    @PostMapping("/avatar")
    public Result<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        Long userId = StpUtil.getLoginIdAsLong();
        String url = userService.uploadAvatar(userId, file);
        return Result.success(Map.of("url", url));
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(userService.getStats(userId));
    }
}
```

- [ ] **Step 6: 验证编译**

```bash
cd timetrack && mvn compile -pl timetrack-app -am
```

Expected: BUILD SUCCESS

- [ ] **Step 7: Commit**

```bash
git add -A && git commit -m "feat: 用户模块 — 获取/更新用户信息、头像上传 MinIO、用户统计"
```

---

### Task 6: 目标管理 — GoalService + GoalController

**Files:**
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/dto/GoalCreateDto.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/dto/GoalUpdateDto.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/service/GoalService.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/service/impl/GoalServiceImpl.java`
- Create: `timetrack/timetrack-app/src/main/java/com/ycl/timetrack/app/controller/GoalController.java`

**Interfaces:**
- Produces: `GoalService.list(userId, status)` — 返回 Goal 列表
- Produces: `GoalService.create(userId, dto)` — 创建目标
- Produces: `GoalService.update(userId, goalId, dto)` — 更新目标
- Produces: `GoalService.delete(userId, goalId)` — 逻辑删除
- Produces: `GoalService.checkin(userId, goalId)` — 打卡，返回 { streak, totalCount, progress }
- Produces: `GET /api/goals?status=active` — @SaCheckLogin
- Produces: `POST /api/goals` — @SaCheckLogin
- Produces: `PUT /api/goals/{id}` — @SaCheckLogin
- Produces: `DELETE /api/goals/{id}` — @SaCheckLogin
- Produces: `POST /api/goals/{id}/checkin` — @SaCheckLogin

- [ ] **Step 1: 创建 GoalCreateDto.java**

```java
package com.ycl.timetrack.service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.List;

@Data
public class GoalCreateDto {
    @NotBlank(message = "目标名称不能为空")
    private String name;
    private String icon;
    private String color;
    private Integer frequency;
    private List<Integer> customDays;
}
```

- [ ] **Step 2: 创建 GoalUpdateDto.java**

```java
package com.ycl.timetrack.service.dto;

import lombok.Data;

@Data
public class GoalUpdateDto {
    private String name;
    private String icon;
    private String color;
    private Integer status;
    private Integer frequency;
}
```

- [ ] **Step 3: 创建 GoalService 接口**

```java
package com.ycl.timetrack.service.service;

import com.ycl.timetrack.service.dto.GoalCreateDto;
import com.ycl.timetrack.service.dto.GoalUpdateDto;
import com.ycl.timetrack.service.entity.Goal;
import java.util.List;
import java.util.Map;

public interface GoalService {
    List<Goal> list(Long userId, Integer status);
    Goal create(Long userId, GoalCreateDto dto);
    void update(Long userId, Long goalId, GoalUpdateDto dto);
    void delete(Long userId, Long goalId);
    Map<String, Object> checkin(Long userId, Long goalId);
}
```

- [ ] **Step 4: 创建 GoalServiceImpl.java**

```java
package com.ycl.timetrack.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ycl.timetrack.service.exception.BusinessException;
import com.ycl.timetrack.service.common.ErrorCode;
import com.ycl.timetrack.service.dto.GoalCreateDto;
import com.ycl.timetrack.service.dto.GoalUpdateDto;
import com.ycl.timetrack.service.entity.Goal;
import com.ycl.timetrack.service.mapper.GoalMapper;
import com.ycl.timetrack.service.service.GoalService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoalServiceImpl implements GoalService {

    private final GoalMapper goalMapper;

    @Override
    public List<Goal> list(Long userId, Integer status) {
        LambdaQueryWrapper<Goal> wrapper = new LambdaQueryWrapper<Goal>()
                .eq(Goal::getUserId, userId);
        if (status != null) {
            wrapper.eq(Goal::getStatus, status);
        }
        wrapper.orderByDesc(Goal::getCreateTime);
        return goalMapper.selectList(wrapper);
    }

    @Override
    public Goal create(Long userId, GoalCreateDto dto) {
        Goal goal = Goal.builder()
                .userId(userId)
                .name(dto.getName())
                .icon(dto.getIcon())
                .color(dto.getColor())
                .status(0)
                .frequency(dto.getFrequency() != null ? dto.getFrequency() : 0)
                .customDays(dto.getCustomDays() != null ? dto.getCustomDays().toString() : null)
                .streak(0)
                .totalCount(0)
                .build();
        goalMapper.insert(goal);
        return goal;
    }

    @Override
    public void update(Long userId, Long goalId, GoalUpdateDto dto) {
        Goal goal = getGoal(userId, goalId);
        if (dto.getName() != null) goal.setName(dto.getName());
        if (dto.getIcon() != null) goal.setIcon(dto.getIcon());
        if (dto.getColor() != null) goal.setColor(dto.getColor());
        if (dto.getStatus() != null) goal.setStatus(dto.getStatus());
        if (dto.getFrequency() != null) goal.setFrequency(dto.getFrequency());
        goalMapper.updateById(goal);
    }

    @Override
    public void delete(Long userId, Long goalId) {
        Goal goal = getGoal(userId, goalId);
        goalMapper.deleteById(goal.getId());
    }

    @Override
    public Map<String, Object> checkin(Long userId, Long goalId) {
        Goal goal = getGoal(userId, goalId);
        goal.setStreak(goal.getStreak() + 1);
        goal.setTotalCount(goal.getTotalCount() + 1);
        int progress = Math.min(100, Math.round((float) goal.getTotalCount() / 30 * 100));
        goalMapper.updateById(goal);

        Map<String, Object> result = new HashMap<>();
        result.put("streak", goal.getStreak());
        result.put("totalCount", goal.getTotalCount());
        result.put("progress", progress);
        return result;
    }

    private Goal getGoal(Long userId, Long goalId) {
        Goal goal = goalMapper.selectById(goalId);
        if (goal == null || !goal.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.GOAL_NOT_FOUND);
        }
        return goal;
    }
}
```

- [ ] **Step 5: 创建 GoalController.java**

```java
package com.ycl.timetrack.app.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.ycl.timetrack.service.common.Result;
import com.ycl.timetrack.service.dto.GoalCreateDto;
import com.ycl.timetrack.service.dto.GoalUpdateDto;
import com.ycl.timetrack.service.entity.Goal;
import com.ycl.timetrack.service.service.GoalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
public class GoalController {

    private final GoalService goalService;

    @GetMapping
    public Result<List<Goal>> list(@RequestParam(required = false) Integer status) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(goalService.list(userId, status));
    }

    @PostMapping
    public Result<Goal> create(@Valid @RequestBody GoalCreateDto dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(goalService.create(userId, dto));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody GoalUpdateDto dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        goalService.update(userId, id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long userId = StpUtil.getLoginIdAsLong();
        goalService.delete(userId, id);
        return Result.success();
    }

    @PostMapping("/{id}/checkin")
    public Result<Map<String, Object>> checkin(@PathVariable Long id) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(goalService.checkin(userId, id));
    }
}
```

- [ ] **Step 6: 验证编译**

```bash
cd timetrack && mvn compile -pl timetrack-app -am
```

- [ ] **Step 7: Commit**

```bash
git add -A && git commit -m "feat: 目标管理 — 目标 CRUD、目标打卡、进度计算"
```

---

### Task 7: 打卡记录 — CheckinService + CheckinController

**Files:**
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/dto/CheckinCreateDto.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/service/CheckinService.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/service/impl/CheckinServiceImpl.java`
- Create: `timetrack/timetrack-app/src/main/java/com/ycl/timetrack/app/controller/CheckinController.java`

**Interfaces:**
- Produces: `CheckinService.publish(userId, dto)` — 发布打卡，若 isPublic 则同步 post
- Produces: `CheckinService.getMonthly(userId, year, month)` — 月度打卡记录
- Produces: `POST /api/checkins` — @SaCheckLogin
- Produces: `GET /api/checkins?year=&month=` — @SaCheckLogin
- Produces: `POST /api/checkins/media` — @SaCheckLogin, multipart

- [ ] **Step 1: 创建 CheckinCreateDto.java**

```java
package com.ycl.timetrack.service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.List;

@Data
public class CheckinCreateDto {
    private Long goalId;
    @NotBlank(message = "打卡内容不能为空")
    private String content;
    private Integer mood;
    private List<String> images;
    private Boolean isPublic;
    private List<String> tags;
}
```

- [ ] **Step 2: 创建 CheckinService 接口**

```java
package com.ycl.timetrack.service.service;

import com.ycl.timetrack.service.dto.CheckinCreateDto;
import com.ycl.timetrack.service.entity.CheckinRecord;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface CheckinService {
    CheckinRecord publish(Long userId, CheckinCreateDto dto);
    List<CheckinRecord> getMonthly(Long userId, Integer year, Integer month);
    String uploadMedia(Long userId, MultipartFile file);
}
```

- [ ] **Step 3: 创建 CheckinServiceImpl.java**

```java
package com.ycl.timetrack.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ycl.timetrack.service.exception.BusinessException;
import com.ycl.timetrack.service.common.ErrorCode;
import com.ycl.timetrack.service.dto.CheckinCreateDto;
import com.ycl.timetrack.service.entity.CheckinRecord;
import com.ycl.timetrack.service.entity.Goal;
import com.ycl.timetrack.service.entity.Post;
import com.ycl.timetrack.service.entity.User;
import com.ycl.timetrack.service.mapper.CheckinRecordMapper;
import com.ycl.timetrack.service.mapper.GoalMapper;
import com.ycl.timetrack.service.mapper.PostMapper;
import com.ycl.timetrack.service.mapper.UserMapper;
import com.ycl.timetrack.service.service.CheckinService;
import com.ycl.timetrack.service.utils.MinioUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CheckinServiceImpl implements CheckinService {

    private final CheckinRecordMapper checkinRecordMapper;
    private final GoalMapper goalMapper;
    private final PostMapper postMapper;
    private final UserMapper userMapper;
    private final MinioUtils minioUtils;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public CheckinRecord publish(Long userId, CheckinCreateDto dto) {
        CheckinRecord record = CheckinRecord.builder()
                .userId(userId)
                .goalId(dto.getGoalId())
                .content(dto.getContent())
                .mood(dto.getMood() != null ? dto.getMood() : 2)
                .images(toJson(dto.getImages()))
                .isPublic(dto.getIsPublic() != null && dto.getIsPublic() ? 1 : 0)
                .tags(toJson(dto.getTags()))
                .build();
        checkinRecordMapper.insert(record);

        // 同步广场
        if (record.getIsPublic() == 1) {
            Post post = Post.builder()
                    .userId(userId)
                    .checkinId(record.getId())
                    .content(dto.getContent())
                    .image(dto.getImages() != null && !dto.getImages().isEmpty() ? dto.getImages().get(0) : null)
                    .tags(toJson(dto.getTags()))
                    .likesCount(0)
                    .commentsCount(0)
                    .build();
            postMapper.insert(post);
        }

        // 更新目标打卡
        if (dto.getGoalId() != null) {
            Goal goal = goalMapper.selectById(dto.getGoalId());
            if (goal != null && goal.getUserId().equals(userId)) {
                goal.setStreak(goal.getStreak() + 1);
                goal.setTotalCount(goal.getTotalCount() + 1);
                goalMapper.updateById(goal);
            }
        }

        // 更新用户连续打卡
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setStreak(user.getStreak() + 1);
            if (user.getStreak() > user.getMaxStreak()) {
                user.setMaxStreak(user.getStreak());
            }
            userMapper.updateById(user);
        }

        return record;
    }

    @Override
    public List<CheckinRecord> getMonthly(Long userId, Integer year, Integer month) {
        String prefix = String.format("%d-%02d", year, month);
        return checkinRecordMapper.selectList(
                new LambdaQueryWrapper<CheckinRecord>()
                        .eq(CheckinRecord::getUserId, userId)
                        .apply("DATE_FORMAT(create_time, '%Y-%m') = {0}", prefix)
                        .orderByAsc(CheckinRecord::getCreateTime)
        );
    }

    @Override
    public String uploadMedia(Long userId, MultipartFile file) {
        return minioUtils.uploadFile(file, "checkin");
    }

    private String toJson(Object obj) {
        if (obj == null) return null;
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return null;
        }
    }
}
```

- [ ] **Step 4: 创建 CheckinController.java**

```java
package com.ycl.timetrack.app.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.ycl.timetrack.service.common.Result;
import com.ycl.timetrack.service.dto.CheckinCreateDto;
import com.ycl.timetrack.service.entity.CheckinRecord;
import com.ycl.timetrack.service.service.CheckinService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/checkins")
@RequiredArgsConstructor
public class CheckinController {

    private final CheckinService checkinService;

    @PostMapping
    public Result<CheckinRecord> publish(@Valid @RequestBody CheckinCreateDto dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(checkinService.publish(userId, dto));
    }

    @GetMapping
    public Result<List<CheckinRecord>> getMonthly(
            @RequestParam Integer year,
            @RequestParam Integer month) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(checkinService.getMonthly(userId, year, month));
    }

    @PostMapping("/media")
    public Result<Map<String, String>> uploadMedia(@RequestParam("file") MultipartFile file) {
        Long userId = StpUtil.getLoginIdAsLong();
        String url = checkinService.uploadMedia(userId, file);
        return Result.success(Map.of("url", url));
    }
}
```

- [ ] **Step 5: 验证编译**

```bash
cd timetrack && mvn compile -pl timetrack-app -am
```

- [ ] **Step 6: Commit**

```bash
git add -A && git commit -m "feat: 打卡记录 — 发布打卡、月度查询、媒体上传、自动同步广场"
```

---

### Task 8: 广场模块 — PostService + PostController

**Files:**
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/dto/PostPageQuery.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/service/PostService.java`
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/service/impl/PostServiceImpl.java`
- Create: `timetrack/timetrack-app/src/main/java/com/ycl/timetrack/app/controller/PostController.java`

**Interfaces:**
- Produces: `PostService.page(userId, query)` — 分页查询动态，包含 author 信息和 hasLiked
- Produces: `PostService.toggleLike(userId, postId)` — 点赞/取消，返回 { liked, likesCount }
- Produces: `GET /api/posts?page=1&size=10&topic=xxx` — @SaCheckLogin
- Produces: `POST /api/posts/{id}/like` — @SaCheckLogin

- [ ] **Step 1: 创建 PostPageQuery.java**

```java
package com.ycl.timetrack.service.dto;

import lombok.Data;

@Data
public class PostPageQuery {
    private Integer page = 1;
    private Integer size = 10;
    private String topic;
}
```

- [ ] **Step 2: 创建 PostService 接口**

```java
package com.ycl.timetrack.service.service;

import com.ycl.timetrack.service.dto.PostPageQuery;
import java.util.Map;

public interface PostService {
    Map<String, Object> page(Long userId, PostPageQuery query);
    Map<String, Object> toggleLike(Long userId, Long postId);
}
```

- [ ] **Step 3: 创建 PostServiceImpl.java**

```java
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

@Slf4j
@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostMapper postMapper;
    private final PostLikeMapper postLikeMapper;
    private final UserMapper userMapper;

    @Override
    public Map<String, Object> page(Long userId, PostPageQuery query) {
        Page<Post> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<Post>()
                .orderByDesc(Post::getCreateTime);
        if (query.getTopic() != null && !query.getTopic().isEmpty()) {
            wrapper.like(Post::getTags, query.getTopic());
        }

        Page<Post> result = postMapper.selectPage(page, wrapper);

        List<Map<String, Object>> list = new ArrayList<>();
        for (Post post : result.getRecords()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", post.getId());

            // 作者信息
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

            // 是否已点赞
            long liked = postLikeMapper.selectCount(
                    new LambdaQueryWrapper<PostLike>()
                            .eq(PostLike::getPostId, post.getId())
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

    @Override
    public Map<String, Object> toggleLike(Long userId, Long postId) {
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
            postLikeMapper.deleteById(existing.getId());
            post.setLikesCount(Math.max(0, post.getLikesCount() - 1));
            liked = false;
        } else {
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
```

- [ ] **Step 4: 创建 PostController.java**

```java
package com.ycl.timetrack.app.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.ycl.timetrack.service.common.Result;
import com.ycl.timetrack.service.dto.PostPageQuery;
import com.ycl.timetrack.service.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @GetMapping
    public Result<Map<String, Object>> page(PostPageQuery query) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(postService.page(userId, query));
    }

    @PostMapping("/{id}/like")
    public Result<Map<String, Object>> toggleLike(@PathVariable Long id) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(postService.toggleLike(userId, id));
    }
}
```

- [ ] **Step 5: 验证编译**

```bash
cd timetrack && mvn compile -pl timetrack-app -am
```

- [ ] **Step 6: Commit**

```bash
git add -A && git commit -m "feat: 广场模块 — 动态分页列表、点赞/取消、作者信息查询"
```

---

### Task 9: 全局异常处理 + SQL 初始化脚本

**Files:**
- Create: `timetrack/timetrack-service/src/main/java/com/ycl/timetrack/service/common/GlobalExceptionHandler.java`
- Create: `timetrack/timetrack-app/src/main/resources/schema.sql`

**Interfaces:**
- Produces: `GlobalExceptionHandler` 捕获 BusinessException、MethodArgumentNotValidException、NotLoginException，统一返回 Result
- Produces: `schema.sql` 包含 6 张表的 CREATE TABLE 语句

- [ ] **Step 1: 创建 GlobalExceptionHandler.java**

```java
// exception 包
package com.ycl.timetrack.service.exception;

import cn.dev33.satoken.exception.NotLoginException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusiness(BusinessException e) {
        log.warn("业务异常: code={}, msg={}", e.getCode(), e.getMessage());
        return Result.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidation(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        return Result.fail(400, msg);
    }

    @ExceptionHandler(NotLoginException.class)
    public Result<Void> handleNotLogin(NotLoginException e) {
        return Result.fail(401, "未登录");
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.fail(500, "服务器内部错误");
    }
}
```

- [ ] **Step 2: 创建 schema.sql**

```sql
-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `openid` VARCHAR(64) DEFAULT NULL,
  `email` VARCHAR(128) DEFAULT NULL,
  `nickname` VARCHAR(32) DEFAULT NULL,
  `avatar` VARCHAR(256) DEFAULT NULL,
  `gender` TINYINT DEFAULT 0,
  `bio` VARCHAR(256) DEFAULT NULL,
  `birthday` DATE DEFAULT NULL,
  `city` VARCHAR(32) DEFAULT NULL,
  `streak` INT DEFAULT 0,
  `max_streak` INT DEFAULT 0,
  `deleted` TINYINT DEFAULT 0,
  `state` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `create_account_id` BIGINT DEFAULT NULL,
  `modify_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `modify_account_id` BIGINT DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_email` (`email`),
  UNIQUE KEY `uk_openid` (`openid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 目标表
CREATE TABLE IF NOT EXISTS `goal` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `name` VARCHAR(64) NOT NULL,
  `icon` VARCHAR(32) DEFAULT NULL,
  `color` VARCHAR(16) DEFAULT NULL,
  `status` TINYINT DEFAULT 0,
  `frequency` TINYINT DEFAULT 0,
  `custom_days` VARCHAR(32) DEFAULT NULL,
  `streak` INT DEFAULT 0,
  `total_count` INT DEFAULT 0,
  `deleted` TINYINT DEFAULT 0,
  `state` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `create_account_id` BIGINT DEFAULT NULL,
  `modify_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `modify_account_id` BIGINT DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='目标表';

-- 打卡记录表
CREATE TABLE IF NOT EXISTS `checkin_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `goal_id` BIGINT DEFAULT NULL,
  `content` VARCHAR(1000) DEFAULT NULL,
  `mood` TINYINT DEFAULT 2,
  `images` TEXT DEFAULT NULL,
  `is_public` TINYINT DEFAULT 1,
  `tags` VARCHAR(256) DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  `state` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `create_account_id` BIGINT DEFAULT NULL,
  `modify_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `modify_account_id` BIGINT DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_goal_id` (`goal_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打卡记录表';

-- 广场动态表
CREATE TABLE IF NOT EXISTS `post` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `checkin_id` BIGINT DEFAULT NULL,
  `content` VARCHAR(1000) DEFAULT NULL,
  `image` VARCHAR(256) DEFAULT NULL,
  `tags` VARCHAR(256) DEFAULT NULL,
  `likes_count` INT DEFAULT 0,
  `comments_count` INT DEFAULT 0,
  `deleted` TINYINT DEFAULT 0,
  `state` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `create_account_id` BIGINT DEFAULT NULL,
  `modify_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `modify_account_id` BIGINT DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='广场动态表';

-- 点赞记录表
CREATE TABLE IF NOT EXISTS `post_like` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `post_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `deleted` TINYINT DEFAULT 0,
  `state` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `create_account_id` BIGINT DEFAULT NULL,
  `modify_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `modify_account_id` BIGINT DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_user` (`post_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点赞记录表';

-- 验证码表
CREATE TABLE IF NOT EXISTS `verify_code` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `email` VARCHAR(128) NOT NULL,
  `code` VARCHAR(6) NOT NULL,
  `used` TINYINT DEFAULT 0,
  `expire_at` DATETIME NOT NULL,
  `deleted` TINYINT DEFAULT 0,
  `state` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `create_account_id` BIGINT DEFAULT NULL,
  `modify_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `modify_account_id` BIGINT DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='验证码表';
```

- [ ] **Step 3: 验证编译**

```bash
cd timetrack && mvn compile -pl timetrack-app -am
```

- [ ] **Step 4: Commit**

```bash
git add -A && git commit -m "feat: 全局异常处理 + SQL 初始化脚本（6 张表）"
```

---

## 实施顺序

| 任务 | 内容 | 验证 |
|------|------|------|
| 1 | POM 依赖 + 公共类（Result, BaseEntity, ErrorCode, BusinessException） | `mvn compile` |
| 2 | 配置类 + application.yml | `mvn compile` |
| 3 | Entity + Mapper（6 个实体 + 6 个 Mapper） | `mvn compile` |
| 4 | 用户认证（AuthService + AuthController） | `mvn compile` |
| 5 | 用户模块（UserService + UserController + MinioUtils） | `mvn compile` |
| 6 | 目标管理（GoalService + GoalController） | `mvn compile` |
| 7 | 打卡记录（CheckinService + CheckinController） | `mvn compile` |
| 8 | 广场模块（PostService + PostController） | `mvn compile` |
| 9 | 全局异常处理 + SQL 初始化脚本 | `mvn compile` |

每个任务独立可编译，按顺序执行。
