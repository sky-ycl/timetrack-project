# timetrack-app — 小程序 API 模块

## 模块定位
微信小程序后端 API 入口，Spring Boot 启动模块。

## 依赖
- timetrack-service（公共业务层）

## 包结构（待创建）
```
com.ycl.timetrack.app/
├── TimetrackAppApplication.java    # Spring Boot 启动类
└── controller/
    ├── AuthController.java          # 认证：发送验证码、邮箱登录
    ├── UserController.java          # 用户：获取/更新信息、头像上传、统计数据
    ├── GoalController.java          # 目标：CRUD、目标打卡
    ├── CheckinController.java       # 打卡：发布打卡、月度查询、媒体上传
    └── PostController.java          # 广场：动态列表、点赞
```

## 资源文件
- `src/main/resources/application.yml` — 全局配置

## 接口规范
- 路径前缀：`/capi/`
- 统一响应：`Result<T>`（code, message, data）
- 需登录接口通过 Sa-Token 注解 `@SaCheckLogin` 保护
- 参数校验使用 `@Valid` + `@NotNull` 等

## 关键配置
- 端口：8080
- Sa-Token 超时：30 天
- MySQL：timetrack 库
- Redis：localhost:6379
- MinIO：bucket = timetrack
- SMTP：smtp.qq.com:465，邮箱 1474492324@qq.com
