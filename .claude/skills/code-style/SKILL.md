---
name: backend-code-standards
description: 后端代码规范守护者 — 确保生成、修改、调整的 Java/Spring Boot 代码严格遵循项目规范。当你需要生成后端代码、修改后端代码、调整业务逻辑、新增功能、重构代码、检查代码规范时，必须使用此 skill。覆盖范围：类定义、属性命名、方法签名、注解使用、分层架构、异常处理、日志规范、API 设计、数据库 ORM、Null 处理。
---

# 后端代码规范

本 skill 定义 timetrack 项目的后端代码规范。在生成或修改任何 Java 代码时，严格遵循以下规则。

---

## 技术栈

- Java 21 + Spring Boot 3.x + MyBatis-Plus 3.5.x
- Sa-Token（认证）+ Redis（缓存/验证码）+ MinIO（对象存储）+ MySQL 8

---

## 模块职责

| 模块 | 职责 | 说明 |
|------|------|------|
| `timetrack-service` | Entity、Mapper、Service、Config、工具类 | 被 app/admin 依赖 |
| `timetrack-app` | Controller（小程序 API 入口） | 用户端接口 |
| `timetrack-admin` | Controller（管理后台入口） | 预留，暂不实现 |

---

## 包名规范

```
com.ycl.timetrack.app.controller        # Controller（app 模块）
com.ycl.timetrack.admin.controller      # Controller（admin 模块）
com.ycl.timetrack.service.entity        # 实体
com.ycl.timetrack.service.mapper        # Mapper
com.ycl.timetrack.service.service       # Service 接口
com.ycl.timetrack.service.service.impl  # Service 实现
com.ycl.timetrack.service.dto           # DTO
com.ycl.timetrack.service.config        # 配置类
com.ycl.timetrack.service.common        # 公共类（Result, BaseEntity, ErrorCode, BusinessException）
com.ycl.timetrack.service.utils         # 工具类
```

---

## 注释规范

所有类、方法、属性都必须添加 Javadoc 多行注释。

### 类注释

```java
/**
 * Description: 任务服务实现
 * Author: ycl
 * Date: 2024-01-15
 */
@Service
@Slf4j
public class TaskServiceImpl implements TaskService {
}
```

### 方法注释

公开方法必须添加 Javadoc，包含 `@param` 和 `@return` 标签：

```java
/**
 * 创建任务
 *
 * @param request 创建请求
 * @param userId  用户ID
 * @return 任务详情
 */
public TaskResponse createTask(TaskCreateRequest request, Long userId) {
}
```

```java
/**
 * 删除任务
 *
 * @param taskId 任务ID
 * @param userId 用户ID
 */
public void deleteTask(Long taskId, Long userId) {
}
```

### 方法逻辑注释

方法体内的关键业务逻辑需要添加行内注释，说明逻辑目的：

```java
public TaskResponse createTask(TaskCreateRequest request, Long userId) {
    // 构建任务实体
    Task task = buildTask(request, userId);

    // 保存到数据库
    taskDao.save(task);

    log.info("创建任务成功 taskId:{}", task.getId());

    // 转换为响应对象
    return buildTaskResponse(task);
}
```

### 属性注释

```java
/**
 * 任务ID
 */
private Long id;

/**
 * 任务标题
 */
private String title;

/**
 * 任务标签（JSON数组）
 */
@TableField(typeHandler = JacksonTypeHandler.class)
private String tags;
```

### 注释禁止事项

- 禁止在注释中添加 HTML 标签（`<p>`、`<link/>`、`<br>` 等）
- 禁止添加前端样式相关内容
- 注释保持简洁纯文本，只描述代码本身的功能和用途

---

## 方法设计原则

### 单一职责

每个方法只做一件事，职责明确。主方法（Service 层公开方法）应保持简洁，避免过长。

### 方法长度

- 主方法应保持简洁，逻辑清晰，避免过长
- 当方法过长或逻辑复杂时，应拆分为私有方法
- 每个方法应有清晰的输入输出

### 逻辑提取

相同或相似的逻辑应抽离为独立方法，避免代码重复：

```java
// 错误 ❌ - 重复代码
public void updateTask(Long taskId, Long userId) {
    Task task = taskDao.getById(taskId);
    AssertUtil.isNotEmpty(task, "任务不存在");
    AssertUtil.equal(userId, task.getUserId(), "只能操作自己的任务");
    // ...
}

public void deleteTask(Long taskId, Long userId) {
    Task task = taskDao.getById(taskId);
    AssertUtil.isNotEmpty(task, "任务不存在");
    AssertUtil.equal(userId, task.getUserId(), "只能操作自己的任务");
    // ...
}

// 正确 ✅ - 提取公共逻辑
private Task getAndCheckTask(Long taskId, Long userId) {
    Task task = taskDao.getById(taskId);
    AssertUtil.isNotEmpty(task, "任务不存在");
    AssertUtil.equal(userId, task.getUserId(), "只能操作自己的任务");
    return task;
}

public void updateTask(Long taskId, Long userId) {
    Task task = getAndCheckTask(taskId, userId);
    // ...
}

public void deleteTask(Long taskId, Long userId) {
    Task task = getAndCheckTask(taskId, userId);
    // ...
}
```

### 可维护性

- 方法名应清晰表达意图
- 参数不宜过多（建议不超过 4 个）
- 避免嵌套过深（建议不超过 3 层）
- 使用 early return 减少嵌套

### 可扩展性

- 预留扩展点，但不过度设计
- 使用策略模式处理多种类型
- 使用模板方法模式处理相似流程

---

## 代码格式

### 缩进与花括号

- 使用 4 个空格缩进，不使用 Tab
- K&R 风格花括号（左花括号不换行）
- 行宽不超过 120 字符（链式调用、注解可适当超出，不超过 150）

---

## 命名规范

### 类名（PascalCase，后缀体现职责）

| 类型 | 后缀 | 示例 |
|------|------|------|
| 控制器 | `*Controller` | `TaskController` |
| 服务接口 | `*Service` | `TaskService` |
| 服务实现 | `*ServiceImpl` | `TaskServiceImpl` |
| 数据访问对象 | `*Dao` | `TaskDao` |
| Mapper 接口 | `*Mapper` | `TaskMapper` |
| 适配器 | `*Adapter` | `TaskAdapter` |
| 配置类 | `*Config` | `MybatisPlusConfig` |
| 切面类 | `*Aspect` | `FrequencyControlAspect` |
| 事件类 | `*Event` | `TaskCreateEvent` |
| 消费者 | `*Consumer` | `TaskMsgConsumer` |
| 枚举类 | `*Enum` | `TaskStatusEnum` |
| 请求对象 | `*Request` | `TaskCreateRequest` |
| 响应对象 | `*Response` | `TaskResponse` |

### 方法名（camelCase，动词开头）

- 查询类：`get*` / `list*` / `page*` → `getTaskInfo()`、`listByUserId()`
- 操作类：动词直接开头 → `createTask()`、`updateStatus()`
- 构建类：`build*` → `buildTaskResp()`
- 判断类：`is*` / `has*` → `isExpired()`、`hasPermission()`

### 变量名与参数名

- camelCase：`taskId`、`receiveUid`、`createTime`

### 常量名

- UPPER_SNAKE_CASE：`DEFAULT_PAGE_SIZE`、`MAX_RETRY_COUNT`

---

## 分层架构

### 各层职责与约束

| 层级 | 职责 | 约束 |
|------|------|------|
| **Controller** | 接收请求、参数校验、调用 Service、封装返回 | 禁止业务逻辑，保持轻薄 |
| **Service** | 核心业务逻辑、事务管理 | 接口 + 实现分离 |
| **Dao** | 数据库访问封装、复杂查询 | 继承 `ServiceImpl<Mapper, Entity>` |
| **Mapper** | MyBatis 映射接口 | 继承 `BaseMapper<Entity>` |

### 数据对象流转

```
Request → VO (request/) → DTO (domain/dto/) → Entity (domain/entity/)
Response ← VO (response/) ← DTO (domain/dto/) ← Entity (domain/entity/)
```

---

## 注解规范

### Entity / VO / DTO

```java
/**
 * 创建任务请求
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("创建任务请求")
public class TaskCreateRequest {

    /**
     * 任务标题
     */
    @NotBlank
    @ApiModelProperty("任务标题")
    private String title;
}
```

### 数据库实体（继承 BaseEntity）

```java
@Data
@EqualsAndHashCode(callSuper = false)
@TableName(value = "task", autoResultMap = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Task extends BaseEntity implements Serializable {

    /**
     * 任务ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 任务标题
     */
    private String title;

    /**
     * 标签
     */
    private String tags;
}
```

### Service 实现类

```java
@Service
@Slf4j
public class TaskServiceImpl implements TaskService {
}
```

### Controller

```java
@Api(tags = "任务接口")
@RestController
@RequestMapping("/api/task")
@Slf4j
public class TaskController {

    @Autowired
    private TaskService taskService;

    @SaCheckLogin
    @ApiOperation("创建任务")
    @PostMapping
    public Result<TaskResponse> createTask(@Valid @RequestBody TaskCreateRequest request) {
        return Result.success(taskService.createTask(request));
    }
}
```

### 注入方式

- 使用 `@Autowired` 字段注入，每个字段独立标注

### 事务

- `@Transactional` 标注在 Service 方法上（非 Controller）

---

## API 设计规范

### URL 规范

- app 模块前缀：`/api/`
- admin 模块前缀：`/admin/`
- 按业务域划分：`/api/task/`、`/api/user/`、`/api/record/`
- 公开接口路径包含 `/public/`：`/api/task/public/list`

### HTTP 方法

| 方法 | 用途 | 示例 |
|------|------|------|
| `GET` | 查询 | `GET /api/task/public/list` |
| `POST` | 创建/操作 | `POST /api/task` |
| `PUT` | 更新 | `PUT /api/task/status` |
| `DELETE` | 删除 | `DELETE /api/task` |

### 响应格式

统一返回 `Result<T>`：

```java
return Result.success(data);           // 成功
return Result.success();               // 成功无数据
return Result.fail(ErrorCode.xxx);     // 失败
```

### 认证

- 需认证：路径中不含 `/public/`，使用 `@SaCheckLogin`
- 免认证：路径中包含 `/public/`

---

## 异常处理

### 异常体系

- 基础异常：`BusinessException extends RuntimeException`
- 错误码：`ErrorCode` 枚举

### 抛出方式

```java
// 前置校验
AssertUtil.isNotEmpty(task, "任务不存在");
AssertUtil.isTrue(hasPermission, "没有权限");

// 直接抛出
throw new BusinessException(ErrorCode.TASK_NOT_FOUND);
```

### 捕获规范

- Service 层不吞异常，由全局异常处理器统一处理
- 禁止空 catch 块
- 特殊场景需记录日志后重新抛出

---

## 日志规范

### 声明

使用 `@Slf4j`，字段名为 `log`：

```java
@Service
@Slf4j
public class TaskServiceImpl implements TaskService {
}
```

### 日志级别

| 级别 | 用途 |
|------|------|
| `log.error()` | 系统异常、不可恢复错误，必须附带异常堆栈 `log.error(e.getMessage(), e)` |
| `log.warn()` | 可预期异常、限流触发、降级处理 |
| `log.info()` | 关键业务节点、操作审计 |
| `log.debug()` | 调试信息、参数详情 |

### 格式要求

- 使用参数化日志：`log.info("创建任务 userId:{}, title:{}", userId, title)`
- 禁止字符串拼接：不要用 `"创建任务：" + title`

---

## 数据库与 ORM 规范

### 实体类

- 继承 `BaseEntity`（提供 deleted, state, create_time, create_account_id, modify_time, modify_account_id）
- 实现 `Serializable`
- 表名：snake_case
- 字段名：snake_case（MyBatis-Plus 自动驼峰转换）

### Mapper

```java
public interface TaskMapper extends BaseMapper<Task> {
}
```

### Dao

```java
@Service
public class TaskDao extends ServiceImpl<TaskMapper, Task> {
}
```

### 查询构建

使用 `LambdaQueryWrapper`：

```java
wrapper.eq(Objects.nonNull(userId), Task::getUserId, userId);
wrapper.le(Objects.nonNull(lastId), Task::getId, lastId);
wrapper.orderByDesc(Task::getId);
```

---

## Null 处理

| 场景 | 方式 |
|------|------|
| MyBatis-Plus 条件构建 | `Objects.nonNull()` / `Objects.isNull()` |
| 业务逻辑判断 | 优先 `Objects.nonNull()` |
| 链式转换 | `Optional.ofNullable(...).map(...).orElse(...)` |
| 工具类内部 | 允许 `!= null` / `== null` |

---

## 代码检查清单

在生成或修改代码后，逐项检查：

1. **包名位置**：文件是否放在正确的包下
2. **类名后缀**：是否符合类型后缀规范（Controller/Service/ServiceImpl/Dao/Mapper 等）
3. **命名规范**：请求对象以 `*Request` 结尾，响应对象以 `*Response` 结尾
4. **注解完整性**：
   - Entity：`@Data @Builder @AllArgsConstructor @NoArgsConstructor @TableName`
   - Service 实现：`@Service @Slf4j`
   - Controller：`@Api @RestController @RequestMapping @Slf4j`
   - 请求对象：`@Data @Builder @AllArgsConstructor @NoArgsConstructor @ApiModel`
   - 响应对象：`@Data @Builder @AllArgsConstructor @NoArgsConstructor @ApiModel`
5. **注释完整性**：
   - 类：必须有 Javadoc 注释（Description、Author、Date）
   - 方法：公开方法必须有 Javadoc，包含 `@param` 和 `@return` 标签
   - 属性：必须有 Javadoc 注释说明用途
   - 方法体内：关键业务逻辑需要添加行内注释说明逻辑目的
   - 禁止在注释中添加 HTML 标签或前端样式内容
6. **方法设计**：
   - 主方法是否逻辑清晰、简洁易读
   - 是否提取了重复逻辑
   - 是否使用 early return 减少嵌套
7. **方法命名**：是否动词开头、语义清晰
8. **响应封装**：是否使用 `Result<T>` 返回
9. **参数校验**：请求参数是否使用 `@Valid` + `@NotNull` 等
10. **认证注解**：非公开接口是否添加 `@SaCheckLogin`
11. **日志规范**：是否使用参数化日志，异常日志是否携带堆栈
12. **Null 处理**：是否按场景选择合适的 Null 检查方式
13. **异常处理**：是否使用 `BusinessException` / `AssertUtil`，无空 catch 块

---

## 代码样例

完整代码样例位于 `examples/` 目录，包含一个完整的任务模块实现：

| 文件 | 说明 |
|------|------|
| `Task.java` | Entity 实体类，继承 BaseEntity |
| `TaskMapper.java` | Mapper 接口，继承 BaseMapper |
| `TaskDao.java` | Dao 数据访问层，继承 ServiceImpl |
| `TaskCreateRequest.java` | 创建任务请求 VO |
| `TaskPageRequest.java` | 分页查询请求 VO |
| `TaskResponse.java` | 任务响应 VO |
| `TaskService.java` | Service 接口定义 |
| `TaskServiceImpl.java` | Service 实现，含完整业务逻辑 |
| `TaskController.java` | Controller 接口层 |
| `ErrorCode.java` | 错误码枚举 |

**重要**：生成代码前先读取 `examples/` 下的相关文件作为参考模板。
