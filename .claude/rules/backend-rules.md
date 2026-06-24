# 后端项目规范

## 技术栈（不可更改）
- Java 21 + Spring Boot 3.x + MyBatis-Plus 3.5.x
- Sa-Token（认证）+ Redis（缓存/验证码）+ MinIO（对象存储）+ MySQL 8
- SMTP 邮件：QQ 邮箱 1474492324@qq.com

## 模块职责（不可混淆）
- `timetrack-service`：Entity、Mapper、Service、Config、工具类（被 app/admin 依赖）
- `timetrack-app`：Controller（小程序 API 入口）
- `timetrack-admin`：预留，暂不实现

## 包名规范
```
com.ycl.timetrack.app.controller    # Controller
com.ycl.timetrack.service.entity    # 实体
com.ycl.timetrack.service.mapper    # Mapper
com.ycl.timetrack.service.service   # Service 接口
com.ycl.timetrack.service.service.impl  # Service 实现
com.ycl.timetrack.service.dto       # DTO
com.ycl.timetrack.service.config    # 配置类
com.ycl.timetrack.service.common    # 公共类（Result, BaseEntity, ErrorCode）
com.ycl.timetrack.service.exception # 异常类（BusinessException 及后续其他异常）
com.ycl.timetrack.service.utils     # 工具类
```

## Entity 规范
- 所有 Entity 继承 BaseEntity（deleted, state, create_time, create_account_id, modify_time, modify_account_id）
- 使用 @Data @Builder @NoArgsConstructor @AllArgsConstructor
- @TableName 指定表名
- @TableField(typeHandler = JacksonTypeHandler.class) 标记 JSON 字段

## Service 规范
- 接口定义在 service/，实现在 service/impl/
- 实现类 @Service + @Slf4j
- 业务异常抛 BusinessException
- @Transactional 标注在需要事务的方法上

## Controller 规范
- @RestController + @RequestMapping("/api/xxx")（app 模块）
- @RestController + @RequestMapping("/admin/xxx")（admin 模块）
- 需登录接口用 @SaCheckLogin
- 返回 Result<T>（Result.success / Result.fail）

## 数据库规范
- 表名：snake_case
- 字段名：snake_case（MyBatis-Plus 自动驼峰转换）
- JSON 字段用 TEXT 类型存储
- 逻辑删除字段：deleted（0未删除 1已删除）

## 接口规范
- app 路径前缀：/api/
- admin 路径前缀：/admin/
- GET 查询，POST 创建/操作，PUT 更新，DELETE 删除
- 统一响应：{ "code": 200, "message": "success", "data": {} }
