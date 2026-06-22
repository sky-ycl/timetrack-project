# timetrack-admin — 后台管理模块（预留）

## 模块定位
后台管理 API，用于数据管理、用户管理、内容审核等。当前阶段**预留**，暂不实现。

## 依赖
- timetrack-service（公共业务层）

## 计划功能（待后续实现）
- 用户管理（列表、封禁、解封）
- 内容审核（动态审核、举报处理）
- 数据统计（用户增长、打卡趋势）
- 系统配置

## 包结构（待创建）
```
com.ycl.timetrack.admin/
├── TimetrackAdminApplication.java
└── controller/
```

## 说明
此模块当前仅包含 pom.xml 骨架，所有功能暂不实现。优先完成 timetrack-app 和 timetrack-service 的开发。
