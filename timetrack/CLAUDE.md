# timetrack-parent — 父模块

## 项目定位
每日打卡微信小程序后端，Maven 多模块项目。

## 技术栈
- Java 21
- Spring Boot 3.x
- MyBatis-Plus 3.5.x
- Sa-Token 1.38.x（认证鉴权）
- Redis 7.x（缓存、验证码）
- MinIO（对象存储，图片/视频）
- MySQL 8.x（数据库）
- SMTP（QQ邮箱验证码）

## 模块结构
| 模块 | 说明 |
|------|------|
| timetrack-service | 公共服务层：Entity、Mapper、Service、Config、工具类 |
| timetrack-app | 微信小程序 API：Controller 层，依赖 service |
| timetrack-admin | 后台管理 API：预留，暂不实现 |

## 包名约定
- `com.ycl.timetrack` 根包
- Controller: `com.ycl.timetrack.app.controller`
- Entity: `com.ycl.timetrack.service.entity`
- Mapper: `com.ycl.timetrack.service.mapper`
- Service: `com.ycl.timetrack.service.service`

## 编码规范
- 使用 Lombok 简化 Entity（@Data, @Builder, @NoArgsConstructor, @AllArgsConstructor）
- Controller 返回统一响应 `Result<T>` （code + message + data）
- 所有表继承 BaseEntity（deleted, state, create_time, create_account_id, modify_time, modify_account_id）
- 使用 MyBatis-Plus LambdaQueryWrapper 进行数据库查询
- 接口路径统一 `/capi/` 前缀

## 关键文档
- 后端架构：docs/design/backend-architecture.md
- PRD：docs/design/PRD-design.md
- 前端设计：docs/superpowers/specs/2026-06-20-checkin-miniapp-design.md
