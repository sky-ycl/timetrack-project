# 代码规范文档
---

## 目录

- [1. 代码格式](#1-代码格式)
- [2. 命名规范](#2-命名规范)
- [3. 分层架构规范](#3-分层架构规范)
- [4. 注解使用规范](#4-注解使用规范)
- [5. 注释规范](#5-注释规范)
- [6. 异常处理规范](#6-异常处理规范)
- [7. API 设计规范](#7-api-设计规范)
- [8. 数据库与 ORM 规范](#8-数据库与-orm-规范)
- [9. 日志规范](#9-日志规范)
- [10. Null 处理规范](#10-null-处理规范)

---

## 1. 代码格式

### 1.1 缩进

- 使用 **4 个空格** 缩进，不使用 Tab 制表符
- POM 文件同样使用 4 空格缩进

### 1.2 花括号

- 采用 **K&R 风格（Egyptian Braces）**，左花括号不换行

```java
public class ChatController {
    public void method() {
        if (condition) {
            // ...
        }
    }
}
```

### 1.3 行宽

- 建议行宽不超过 **120 个字符**
- 方法链式调用、注解等允许适当超出，但不建议超过 150 字符

### 1.4 空行

- package 声明后空一行
- import 区块与类声明之间空一行
- 连续相同注解的字段声明之间不空行
- 方法之间空一行

---

## 2. 命名规范

### 2.1 包名

- 全小写，使用 `.` 分隔层级
- 遵循 `com.abin.mallchat.common.{业务域}.{层}` 的层级结构

```java
com.abin.mallchat.common.chat.controller
com.abin.mallchat.common.user.service.impl
```

### 2.2 类名

- 使用 **PascalCase**，后缀体现类的职责：

| 类型 | 后缀 | 示例 |
|------|------|------|
| 控制器 | `*Controller` | `ChatController` |
| 服务接口 | `*Service` | `ChatService` |
| 服务实现 | `*ServiceImpl` | `ChatServiceImpl` |
| 数据访问对象 | `*Dao` | `MessageDao` |
| Mapper 接口 | `*Mapper` | `MessageMapper` |
| 适配器 | `*Adapter` | `MessageAdapter` |
| 工厂类 | `*Factory` | `MsgHandlerFactory` |
| 策略类 | `*Strategy` | `LikeStrategy` |
| 配置类 | `*Config` / `*Configuration` | `MybatisPlusConfig` |
| 切面类 | `*Aspect` | `FrequencyControlAspect` |
| 事件类 | `*Event` | `MessageSendEvent` |
| 消费者 | `*Consumer` | `ChatMsgConsumer` |
| 缓存类 | `*Cache` | `UserCache` |

### 2.3 方法名

- 使用 **camelCase**，动词开头，语义清晰：

```java
// 查询类 — get* / list* / page*
getMsgPage()
getUserInfo()

// 操作类 — 动词直接开头
sendMsg()
modifyName()
recallMsg()

// 构建类 — build*
buildMsgSave()
buildMsgResp()

// 判断类 — is* / has*
isHotRoom()
hasPower()
```

### 2.4 变量名与参数名

- 使用 **camelCase**

```java
private MessageDao messageDao;
private Long receiveUid;
private Integer roomId;
```

### 2.5 常量名

- 使用 **UPPER_SNAKE_CASE**

```java
public static final long ROOM_GROUP_ID = 1L;
private static final String MALLCHAT_EXECUTOR = "mallchatExecutor";
```

---

## 3. 分层架构规范

### 3.1 各层职责

| 层级 | 职责 | 约束 |
|------|------|------|
| **Controller** | 接收请求、参数校验、调用 Service、封装返回 | 禁止包含业务逻辑，保持轻薄 |
| **Service** | 核心业务逻辑、事务管理 | 接口 + 实现分离，接口定义在 `service/`，实现在 `service/impl/` |
| **Dao** | 数据库访问封装、复杂查询 | 继承 `ServiceImpl<Mapper, Entity>`，使用 LambdaQueryWrapper |
| **Mapper** | MyBatis 映射接口 | 继承 `BaseMapper<Entity>`，简单 CRUD 无需额外方法 |

### 3.2 数据对象流转

```
Request  →  VO (request/)  →  DTO (domain/dto/)  →  Entity (domain/entity/)
                                                        ↓
Response ←  VO (response/) ←  DTO (domain/dto/)  ←  Entity (domain/entity/)
```

- **VO（View Object）**：面向前端，分为 `request/` 和 `response/`
- **DTO（Data Transfer Object）**：面向服务间传输
- **Entity**：面向数据库，与表结构一一对应
- **Adapter**：负责 VO ↔ DTO ↔ Entity 之间的转换

---

## 4. 注解使用规范

### 4.1 Lombok 注解

**实体类 / VO / DTO：**

```java
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChatMessageReq {
    private Long roomId;
    private Integer msgType;
}
```

**数据库实体（继承场景）：**

```java
@Data
@EqualsAndHashCode(callSuper = false)
@TableName(value = "message", autoResultMap = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Message implements Serializable {
    // ...
}
```

**服务类与工具类：**

```java
@Service
@Slf4j
public class ChatServiceImpl implements ChatService {
    // ...
}
```

**枚举类：**

```java
@Getter
public enum MessageTypeEnum {
    // ...
}
```

### 4.2 Spring 注解

- Controller 层：`@RestController` + `@RequestMapping`
- Service 层：`@Service`（接口实现类）
- 配置类：`@Configuration`
- 依赖注入：`@Autowired`（字段注入，每个字段独立标注）
- 事务：`@Transactional` 标注在 Service 方法上
- 事件监听：`@EventListener`

### 4.3 Swagger 注解

```java
@Api(tags = "聊天接口")
@RestController
public class ChatController {

    @ApiOperation("发送消息")
    public ApiResult<ChatMessageResp> sendMsg(@Valid @RequestBody ChatMessageReq request) {
        // ...
    }
}
```

请求/响应对象使用 `@ApiModel` 和 `@ApiModelProperty` 标注字段说明。

### 4.4 校验注解

- 请求对象字段使用 `@NotNull` 等 `javax.validation` 注解
- Controller 方法参数使用 `@Valid` 触发校验

```java
public ApiResult<ChatMessageResp> sendMsg(@Valid @RequestBody ChatMessageReq request) {
```

### 4.5 自定义注解

| 注解 | 用途 |
|------|------|
| `@FrequencyControl` | 接口限流（支持多种策略） |
| `@RedissonLock` | 分布式锁 |
| `@SecureInvoke` | 事务安全执行（可靠事务） |

---

## 5. 注释规范

### 5.1 类注释

使用 Javadoc，包含描述、作者、日期：

```java
/**
 * Description: 消息处理类
 * Author: <a href="https://github.com/zongzibinbin">abin</a>
 * Date: 2023-03-26
 */
```

### 5.2 方法注释

公开方法建议添加 Javadoc，说明参数和返回值：

```java
/**
 * 获取消息分页
 *
 * @param request 请求参数
 * @param uid     当前用户ID
 * @return 消息分页结果
 */
public CursorPageBaseResp<ChatMessageResp> getMsgPage(ChatMessagePageReq request, Long uid) {
```

### 5.3 行内注释

- 使用中文注释说明业务逻辑
- 紧跟在相关代码上方或右侧

```java
//全员群跳过校验
if (Objects.equals(room.getId(), ChatService.ROOM_GROUP_ID)) {
    return;
}

//发布消息发送事件
applicationEventPublisher.publishEvent(new MessageSendEvent(this, message));
```

### 5.4 TODO 注释

```java
// TODO 这里也可以告知群成员 群聊已被删除的消息
```

---

## 6. 异常处理规范

### 6.1 异常体系

- 基础异常：`BusinessException extends RuntimeException`
- 错误码接口：`ErrorEnum`，定义 `getErrorCode()` 和 `getErrorMsg()`
- 具体实现：`CommonErrorEnum`（通用错误）、`BusinessErrorEnum`（业务错误）

### 6.2 抛出方式

**使用 AssertUtil 工具类进行前置校验：**

```java
AssertUtil.isNotEmpty(room, "房间号有误");
AssertUtil.isTrue(hasPower, "没有权限");
AssertUtil.equal(uid, message.getFromUid(), "只能查询自己发送的消息");
```

**直接抛出 BusinessException：**

```java
throw new BusinessException(errorEnum.getErrorCode(),
    MessageFormat.format(errorEnum.getErrorMsg(), args));
```

### 6.3 异常捕获

- Service 层不吞异常，由全局异常处理器统一处理
- 特殊场景需要记录日志后重新抛出
- 禁止空 catch 块

---

## 7. API 设计规范

### 7.1 URL 规范

- **app 模块**统一前缀：`/api/`
- **admin 模块**统一前缀：`/admin/`
- 按业务域划分：`/api/chat/`、`/api/user/`、`/api/room/`、`/api/user/friend/`
- 公开接口路径包含 `/public/`：`/api/chat/public/msg/page`

### 7.2 HTTP 方法

| 方法 | 用途 | 示例 |
|------|------|------|
| `GET` | 查询（列表、分页、详情） | `GET /api/chat/public/msg/page` |
| `POST` | 创建操作 | `POST /api/chat/msg` |
| `PUT` | 更新操作 | `PUT /api/user/name` |
| `DELETE` | 删除操作 | `DELETE /api/user/friend` |

### 7.3 响应格式

所有接口统一返回 `ApiResult<T>`：

```java
public class ApiResult<T> {
    private Boolean success;   // 是否成功
    private Integer errCode;   // 错误码
    private String errMsg;     // 错误信息
    private T data;            // 业务数据
}
```

使用方式：

```java
// 成功
return ApiResult.success(data);
return ApiResult.success();

// 失败
return ApiResult.fail(code, msg);
return ApiResult.fail(ErrorEnum.COMMON_ERROR);
```

### 7.4 分页

项目提供两种分页方式：

| 类型 | 请求对象 | 响应对象 | 适用场景 |
|------|---------|---------|---------|
| 偏移量分页 | `PageBaseReq` | `PageBaseResp<T>` | 常规列表 |
| 游标分页 | `CursorPageBaseReq` | `CursorPageBaseResp<T>` | 消息列表、好友列表 |

### 7.5 认证

- 需认证接口：路径中不含 `/public/`
- 免认证接口：路径中包含 `/public/`
- 认证方式：JWT Token

---

## 8. 数据库与 ORM 规范

### 8.1 实体类

- 与数据库表一一对应，位于 `domain/entity/` 包下
- 必须实现 `Serializable` 接口
- 使用 `@TableName` 注解指定表名
- 使用 `@TableField` 标注非标字段映射

```java
@Data
@EqualsAndHashCode(callSuper = false)
@TableName(value = "message", autoResultMap = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Message implements Serializable {
    private Long id;
    private Long fromUid;
    private Long roomId;
    private Integer msgType;
    // ...
}
```

### 8.2 Mapper 接口

- 继承 `BaseMapper<Entity>`
- 简单 CRUD 不需要额外方法
- Mapper 接口位于 `mapper/` 包下

```java
public interface MessageMapper extends BaseMapper<Message> {
}
```

### 8.3 复杂 SQL

- 复杂查询优先使用 MyBatis XML Mapper 文件
- XML 文件位置：`resources/mapper/{业务域}/` 或与 Mapper 接口同包的 `xml/` 子目录
- 简单条件查询使用 `LambdaQueryWrapper` 在 Java 代码中构建

```java
// LambdaQueryWrapper 示例
wrapper.le(Objects.nonNull(lastMsgId), Message::getId, lastMsgId);
wrapper.gt(Objects.nonNull(readTime), Message::getCreateTime, readTime);
wrapper.orderByDesc(Message::getId);
```

### 8.4 DAO 层

- 继承 `ServiceImpl<Mapper, Entity>`（MyBatis-Plus）
- 使用 `@Service` 注解（非 `@Repository`）
- 封装对单个表的复杂操作

---

## 9. 日志规范

### 9.1 日志声明

使用 Lombok `@Slf4j` 注解，字段名为 `log`：

```java
@Service
@Slf4j
public class ChatServiceImpl implements ChatService {
}
```

### 9.2 日志级别使用

| 级别 | 用途 |
|------|------|
| `log.error()` | 系统异常、不可恢复错误，必须附带异常堆栈 |
| `log.warn()` | 可预期的异常、限流触发、降级处理 |
| `log.info()` | 关键业务节点、操作审计 |
| `log.debug()` | 调试信息、参数详情 |

### 9.3 日志格式

```java
// 参数化日志（推荐）
log.warn("frequencyControl limit key:{}, count:{}", key, count);

// 异常日志必须携带堆栈
log.error(e.getMessage(), e);

// 避免字符串拼接（旧代码中存在，新代码应使用参数化）
// 不推荐: log.debug("缓存删除数量：" + count + "个");
// 推荐:   log.debug("缓存删除数量：{}个", count);
```

### 9.4 日志配置

- 日志格式：管道分隔 `|%level|%d{yyyy-MM-dd HH:mm:ss.SSS}|%thread|%X{tid}|uid=%X{uid}|%msg|%X{callChain}%n`
- 业务日志：`/data/logs/mallchat-chat-server/mallchat-chat-server.log`（保留 30 天，上限 5GB）
- 错误日志：`/data/logs/mallchat-chat-server/mallchat-chat-server.error.log`（保留 30 天，上限 2GB）
- MDC 变量：`tid`（链路追踪ID）、`uid`（用户ID）

---

## 10. Null 处理规范

项目中目前存在多种 Null 检查风格，建议统一为以下规范：

### 10.1 MyBatis-Plus 条件构建

使用 `Objects.nonNull()` / `Objects.isNull()`：

```java
wrapper.eq(Objects.nonNull(roomId), Message::getRoomId, roomId);
wrapper.le(Objects.nonNull(lastMsgId), Message::getId, lastMsgId);
```

### 10.2 业务逻辑判断

优先使用 `Objects.nonNull()`：

```java
if (Objects.nonNull(count) && count >= frequencyControlCount) {
    // ...
}
```

### 10.3 链式转换

适合使用 `Optional` 的场景（如链式属性提取、默认值兜底）：

```java
Optional.ofNullable(cursor)
    .map(Double::parseDouble)
    .orElse(null);
```

### 10.4 工具类内部

工具类内部允许直接使用 `!= null` / `== null`：

```java
if (keys != null && keys.length > 0) {
    // ...
}
```

---

## 附录：快速参考

### Controller 模板

```java
@Api(tags = "XX接口")
@RestController
@RequestMapping("/api/xxx")  // app 模块用 /api/，admin 模块用 /admin/
@Slf4j
public class XxxController {

    @Autowired
    private XxxService xxxService;

    @ApiOperation("查询XX")
    @GetMapping
    public ApiResult<XxxResp> getXxx(@Valid XxxReq request) {
        return ApiResult.success(xxxService.getXxx(request));
    }
}
```

### Service 模板

```java
public interface XxxService {
    XxxResp getXxx(XxxReq request);
}

@Service
@Slf4j
public class XxxServiceImpl implements XxxService {

    @Autowired
    private XxxDao xxxDao;

    @Override
    public XxxResp getXxx(XxxReq request) {
        // 业务逻辑
    }
}
```

### Entity 模板

```java
@Data
@EqualsAndHashCode(callSuper = false)
@TableName(value = "xxx", autoResultMap = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Xxx implements Serializable {
    private Long id;
    // ...
}
```

### Request VO 模板

```java
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("XX请求")
public class XxxReq {
    @NotNull
    @ApiModelProperty("XX字段")
    private Long id;
}
```

### Response VO 模板

```java
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("XX响应")
public class XxxResp {
    @ApiModelProperty("XX字段")
    private Long id;
}
```
