# timetrack-service — 公共服务层

## 模块定位
核心业务层，包含 Entity、Mapper、Service、配置、工具类。被 timetrack-app 和 timetrack-admin 依赖。

## 包结构（待创建）
```
com.ycl.timetrack.service/
├── entity/                  # 数据库实体
│   ├── User.java
│   ├── Goal.java
│   ├── CheckinRecord.java
│   ├── Post.java
│   ├── PostLike.java
│   └── VerifyCode.java
├── mapper/                  # MyBatis-Plus Mapper 接口
│   ├── UserMapper.java
│   ├── GoalMapper.java
│   ├── CheckinRecordMapper.java
│   ├── PostMapper.java
│   ├── PostLikeMapper.java
│   └── VerifyCodeMapper.java
├── service/                 # 业务接口
│   ├── UserService.java
│   ├── GoalService.java
│   ├── CheckinService.java
│   ├── PostService.java
│   └── impl/                # 业务实现
│       ├── UserServiceImpl.java
│       ├── GoalServiceImpl.java
│       ├── CheckinServiceImpl.java
│       └── PostServiceImpl.java
├── dto/                     # 数据传输对象
│   ├── LoginDto.java
│   ├── SendCodeDto.java
│   ├── GoalDto.java
│   ├── CheckinDto.java
│   └── PostDto.java
├── config/                  # 配置类
│   ├── MybatisPlusConfig.java
│   ├── RedisConfig.java
│   ├── SaTokenConfig.java
│   └── MinioConfig.java
├── common/                  # 公共类
│   ├── Result.java          # 统一响应 { code, message, data }
│   ├── BaseEntity.java      # 实体公共字段
│   ├── ErrorCode.java       # 错误码枚举
│   └── BusinessException.java
└── utils/                   # 工具类
    ├── MinioUtils.java      # MinIO 上传/下载
    └── EmailUtils.java      # SMTP 邮件发送
```

## Entity 规范
- 所有 Entity 继承 `BaseEntity`（deleted, state, create_time, create_account_id, modify_time, modify_account_id）
- 使用 `@TableName` 指定表名
- 使用 `@TableLogic` 标记 deleted 字段（逻辑删除）
- 字段名与数据库列名一致（下划线转驼峰）

## Service 规范
- 接口定义在 `service/`，实现在 `service/impl/`
- 使用 `@Slf4j` 日志
- 业务异常抛出 `BusinessException`
- 事务使用 `@Transactional`

## Mapper 规范
- 继承 `BaseMapper<Entity>`
- 简单 CRUD 使用 MyBatis-Plus 内置方法
- 复杂查询可在 XML 中编写（`resources/mapper/`）
