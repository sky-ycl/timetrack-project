# 每日打卡小程序 — 接口文档

**Base URL**：`http://localhost:8080`  
**认证方式**：Sa-Token，请求头 `Authorization: {token}`  
**响应格式**：统一 `{ "code": 200, "message": "success", "data": {} }`

---

## 目录

- [1. 用户认证](#1-用户认证)
- [2. 用户信息](#2-用户信息)
- [3. 目标管理](#3-目标管理)
- [4. 打卡记录](#4-打卡记录)
- [5. 广场动态](#5-广场动态)
- [6. 错误码](#6-错误码)

---

## 1. 用户认证

> 公开接口，无需登录

### 1.1 发送邮箱验证码

**POST** `/api/auth/send-code`

**请求体：**
```json
{
  "email": "1474492324@qq.com"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|:----:|------|
| email | string | 是 | 邮箱地址 |

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

**业务逻辑：**
- 生成 6 位随机验证码
- 存入 Redis，key=`verify:code:{email}`，5 分钟过期
- 通过 SMTP 发送到指定邮箱（发件人：1474492324@qq.com）

---

### 1.2 邮箱验证码登录

**POST** `/api/auth/login`

**请求体：**
```json
{
  "email": "1474492324@qq.com",
  "code": "123456"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|:----:|------|
| email | string | 是 | 邮箱地址 |
| code | string | 是 | 6 位验证码 |

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "user": {
      "id": 1,
      "openid": null,
      "email": "1474492324@qq.com",
      "nickname": "用户1474",
      "avatar": null,
      "gender": 0,
      "bio": null,
      "birthday": null,
      "city": null,
      "streak": 0,
      "maxStreak": 0,
      "deleted": 0,
      "state": 1,
      "createTime": "2026-06-25T10:30:00",
      "createAccountId": null,
      "modifyTime": "2026-06-25T10:30:00",
      "modifyAccountId": null
    }
  }
}
```

**业务逻辑：**
- 校验验证码是否正确且未过期
- 验证通过后删除 Redis 中的验证码
- 邮箱未注册则自动创建用户（昵称默认"用户xxxx"）
- 调用 Sa-Token 登录，返回 token

---

## 2. 用户信息

> 需登录，请求头携带 `Authorization: {token}`

### 2.1 获取用户信息

**GET** `/api/user/profile`

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "openid": null,
    "email": "1474492324@qq.com",
    "nickname": "极简肝帝",
    "avatar": "http://localhost:9000/timetrack/avatar/xxx.jpg",
    "gender": 2,
    "bio": "保持呼吸，慢一点也没关系。",
    "birthday": "1998-05-20",
    "city": "杭州市",
    "streak": 46,
    "maxStreak": 52,
    "deleted": 0,
    "state": 1,
    "createTime": "2026-06-25T10:30:00",
    "createAccountId": null,
    "modifyTime": "2026-06-25T10:30:00",
    "modifyAccountId": null
  }
}
```

---

### 2.2 更新用户信息

**PUT** `/api/user/profile`

**请求体：**
```json
{
  "nickname": "新昵称",
  "bio": "新的个性签名",
  "gender": 1,
  "birthday": "1998-05-20",
  "city": "杭州市"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|:----:|------|
| nickname | string | 否 | 昵称 |
| bio | string | 否 | 个性签名 |
| gender | integer | 否 | 0保密 1男 2女 |
| birthday | string | 否 | 生日，格式 YYYY-MM-DD |
| city | string | 否 | 城市 |

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

**业务逻辑：** 只更新传入的非 null 字段（部分更新）

---

### 2.3 上传头像

**POST** `/api/user/avatar`

**请求类型：** `multipart/form-data`

| 字段 | 类型 | 必填 | 说明 |
|------|------|:----:|------|
| file | file | 是 | 图片文件 |

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "url": "http://localhost:9000/timetrack/avatar/550e8400-e29b-41d4-a716-446655440000.jpg"
  }
}
```

**业务逻辑：**
- 文件上传到 MinIO `avatar/` 目录，UUID 重命名
- 更新用户 avatar 字段
- 返回完整 URL

---

### 2.4 获取用户统计数据

**GET** `/api/user/stats`

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "totalCheckins": 158,
    "monthlyRate": 92,
    "activeGoals": 4,
    "maxStreak": 52,
    "medals": 0,
    "totalLikes": 0
  }
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| totalCheckins | integer | 总打卡次数（从 checkin_record 表统计） |
| monthlyRate | integer | 本月完成率（暂为固定值，待完善计算逻辑） |
| activeGoals | integer | 进行中目标数（goal 表 status=0） |
| maxStreak | integer | 最长连续打卡天数 |
| medals | integer | 获得勋章数（暂为 0，待实现勋章系统） |
| totalLikes | integer | 收获点赞数（暂为 0，待实现统计逻辑） |

---

## 3. 目标管理

> 需登录

### 3.1 获取目标列表

**GET** `/api/goals?status={status}`

**Query 参数：**

| 字段 | 类型 | 必填 | 说明 |
|------|------|:----:|------|
| status | integer | 否 | 0进行中 1已完成 2暂停，不传则返回全部 |

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "userId": 1,
      "name": "每日早起阅读",
      "icon": "menu_book",
      "color": "#66BB6A",
      "status": 0,
      "frequency": 0,
      "customDays": null,
      "streak": 21,
      "totalCount": 42,
      "deleted": 0,
      "state": 1,
      "createTime": "2026-06-01T08:00:00",
      "createAccountId": 1,
      "modifyTime": "2026-06-25T08:00:00",
      "modifyAccountId": 1
    }
  ]
}
```

---

### 3.2 创建目标

**POST** `/api/goals`

**请求体：**
```json
{
  "name": "每日早起阅读",
  "icon": "menu_book",
  "color": "#66BB6A",
  "frequency": 0,
  "customDays": [1, 3, 5]
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|:----:|------|
| name | string | 是 | 目标名称 |
| icon | string | 否 | 图标标识 |
| color | string | 否 | 颜色值（如 #66BB6A） |
| frequency | integer | 否 | 0每天 1工作日 2自定义，默认 0 |
| customDays | integer[] | 否 | 自定义周几（0=周日 1=周一 ... 6=周六） |

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 5,
    "userId": 1,
    "name": "每日早起阅读",
    "icon": "menu_book",
    "color": "#66BB6A",
    "status": 0,
    "frequency": 0,
    "customDays": "[1,3,5]",
    "streak": 0,
    "totalCount": 0,
    "deleted": 0,
    "state": 1,
    "createTime": "2026-06-25T12:00:00",
    "createAccountId": 1,
    "modifyTime": "2026-06-25T12:00:00",
    "modifyAccountId": 1
  }
}
```

---

### 3.3 更新目标

**PUT** `/api/goals/{id}`

**路径参数：**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 目标 ID |

**请求体：**（所有字段可选，只传需要更新的字段）
```json
{
  "name": "新目标名称",
  "icon": "fitness_center",
  "color": "#58cafe",
  "status": 1,
  "frequency": 1
}
```

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

---

### 3.4 删除目标

**DELETE** `/api/goals/{id}`

**路径参数：**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 目标 ID |

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

**业务逻辑：** 逻辑删除（设置 deleted=1）

---

### 3.5 目标打卡

**POST** `/api/goals/{id}/checkin`

**路径参数：**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 目标 ID |

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "streak": 22,
    "totalCount": 43,
    "progress": 72
  }
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| streak | integer | 当前连续天数 |
| totalCount | integer | 总打卡次数 |
| progress | integer | 完成进度 0-100（按 totalCount/30*100 计算） |

**业务逻辑：**
- streak +1
- totalCount +1
- progress = min(100, round(totalCount / 30 * 100))

---

## 4. 打卡记录

> 需登录

### 4.1 发布打卡

**POST** `/api/checkins`

**请求体：**
```json
{
  "goalId": 1,
  "content": "今天读完了《原子习惯》第一章，受益匪浅。",
  "mood": 0,
  "images": ["http://localhost:9000/timetrack/checkin/img1.jpg"],
  "isPublic": true,
  "tags": ["#每日晨读"]
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|:----:|------|
| goalId | long | 否 | 关联目标 ID |
| content | string | 是 | 打卡内容（最多 1000 字） |
| mood | integer | 否 | 心情：0开心 1平静 2一般 3疲惫 4低落，默认 2 |
| images | string[] | 否 | 图片 URL 列表 |
| isPublic | boolean | 否 | 是否公开，默认 false |
| tags | string[] | 否 | 标签列表 |

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 100,
    "userId": 1,
    "goalId": 1,
    "content": "今天读完了《原子习惯》第一章，受益匪浅。",
    "mood": 0,
    "images": "[\"http://localhost:9000/timetrack/checkin/img1.jpg\"]",
    "isPublic": 1,
    "tags": "[\"#每日晨读\"]",
    "deleted": 0,
    "state": 1,
    "createTime": "2026-06-25T20:00:00",
    "createAccountId": 1,
    "modifyTime": "2026-06-25T20:00:00",
    "modifyAccountId": 1
  }
}
```

**业务逻辑（事务）：**
1. 创建 checkin_record
2. 如果 `isPublic=true`，自动在 post 表创建广场动态
3. 如果关联 goalId，更新目标的 streak 和 totalCount
4. 更新用户的 streak 和 maxStreak

---

### 4.2 获取月度打卡记录

**GET** `/api/checkins?year={year}&month={month}`

**Query 参数：**

| 字段 | 类型 | 必填 | 说明 |
|------|------|:----:|------|
| year | integer | 是 | 年份（如 2026） |
| month | integer | 是 | 月份（如 6） |

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "userId": 1,
      "goalId": 1,
      "content": "今天读完了第一章",
      "mood": 0,
      "images": "[]",
      "isPublic": 1,
      "tags": "[\"#每日晨读\"]",
      "deleted": 0,
      "state": 1,
      "createTime": "2026-06-01T08:00:00",
      "createAccountId": 1,
      "modifyTime": "2026-06-01T08:00:00",
      "modifyAccountId": 1
    }
  ]
}
```

---

### 4.3 上传打卡媒体

**POST** `/api/checkins/media`

**请求类型：** `multipart/form-data`

| 字段 | 类型 | 必填 | 说明 |
|------|------|:----:|------|
| file | file | 是 | 图片或视频文件 |

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "url": "http://localhost:9000/timetrack/checkin/550e8400-e29b-41d4-a716-446655440000.jpg"
  }
}
```

---

## 5. 广场动态

> 需登录

### 5.1 获取动态列表

**GET** `/api/posts?page={page}&size={size}&topic={topic}`

**Query 参数：**

| 字段 | 类型 | 必填 | 说明 |
|------|------|:----:|------|
| page | integer | 否 | 页码，默认 1 |
| size | integer | 否 | 每页条数，默认 10 |
| topic | string | 否 | 话题筛选（如 #每日晨读） |

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "list": [
      {
        "id": 1,
        "author": {
          "nickname": "晨光读书人",
          "avatar": "http://localhost:9000/timetrack/avatar/xxx.jpg"
        },
        "content": "今天读完了《原子习惯》的第一章，受益匪浅。",
        "image": "http://localhost:9000/timetrack/checkin/img1.jpg",
        "tags": "[\"#每日晨读\"]",
        "likesCount": 128,
        "commentsCount": 34,
        "createTime": "2026-06-20T07:30:00",
        "hasLiked": false
      }
    ],
    "total": 100,
    "page": 1,
    "size": 10
  }
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 动态 ID |
| author.nickname | string | 作者昵称 |
| author.avatar | string | 作者头像 URL |
| content | string | 动态内容 |
| image | string | 封面图 URL |
| tags | string | 标签 JSON 字符串 |
| likesCount | integer | 点赞数 |
| commentsCount | integer | 评论数 |
| createTime | string | 发布时间 |
| hasLiked | boolean | 当前用户是否已点赞 |

---

### 5.2 点赞/取消点赞

**POST** `/api/posts/{id}/like`

**路径参数：**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 动态 ID |

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "liked": true,
    "likesCount": 129
  }
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| liked | boolean | 点赞后的状态（true=已赞，false=已取消） |
| likesCount | integer | 最新点赞数 |

**业务逻辑：** 切换模式 — 已赞则取消，未赞则点赞

---

## 6. 错误码

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 参数错误 |
| 401 | 未登录 |
| 403 | 无权限 |
| 500 | 服务器内部错误 |
| 1001 | 验证码已过期 |
| 1002 | 验证码错误 |
| 1003 | 用户不存在 |
| 1004 | 目标不存在 |

**错误响应示例：**
```json
{
  "code": 1002,
  "message": "验证码错误",
  "data": null
}
```
