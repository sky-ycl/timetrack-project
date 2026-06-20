# 每日打卡微信小程序 — 技术设计文档

**文档版本**：v1.1  
**创建日期**：2026-06-20  
**更新日期**：2026-06-21（review 修订）  
**关联 PRD**：[PRD-design.md](../../design/PRD-design.md)  
**关联 UI**：[UI设计文档.html](../../design/UI设计文档.html)

---

## 目录

1. [技术选型](#1-技术选型)
2. [项目目录结构](#2-项目目录结构)
3. [分层架构与数据流](#3-分层架构与数据流)
4. [组件树](#4-组件树)
5. [Design Token 配置](#5-design-token-配置)
6. [页面路由与导航](#6-页面路由与导航)
7. [Mock / API 分层策略](#7-mock--api-分层策略)
8. [状态持久化策略](#8-状态持久化策略)
9. [统一请求与错误处理](#9-统一请求与错误处理)
10. [兼容性处理](#10-兼容性处理)

---

## 1. 技术选型

| 维度 | 选型 | 说明 |
|------|------|------|
| 框架 | uni-app (Vue 3 + Composition API) | 跨端编译，目标微信小程序 |
| 组件库 | Wot Design Uni | 表单/弹窗/Picker/Upload/Toast 等高交互组件 |
| 样式方案 | UnoCSS | 原子化 CSS，映射 Design Token |
| 状态管理 | Pinia | 单向数据流，Store 与 Service 解耦 |
| 图标方案 | Wot Icon + 本地 SVG | 微信小程序不支持 Web 字体图标（Material Symbols） |
| 构建工具 | Vite | uni-app 官方推荐 |
| 语言 | TypeScript | 类型安全 |

### 组件分工原则

- **Wot Design Uni**：负责交互行为（开关切换、弹出动画、日期选择、文件上传、表单校验、Toast/MessageBox、图标）
- **UnoCSS**：负责视觉样式（颜色、圆角、阴影、间距、字体、渐变）
- **手写 Vue 组件**：负责自定义 Layout 和业务组件（日历、统计卡片、目标卡片、动态卡片、导航栏、心情选择器等）

---

## 2. 项目目录结构

```
timetrack-miniapp/
├── package.json
├── vite.config.ts
├── tsconfig.json
├── uno.config.ts               # UnoCSS Design Token 映射
├── index.html
├── src/
│   ├── App.vue
│   ├── main.ts
│   ├── pages.json              # 页面路由（不含原生 TabBar，使用自定义）
│   ├── manifest.json           # 微信小程序配置
│   ├── pages/
│   │   ├── login/index.vue         # 登录页
│   │   ├── home/index.vue          # 首页
│   │   ├── goals/index.vue         # 目标列表页
│   │   ├── goal-detail/index.vue   # ⚠️新增 目标详情页
│   │   ├── checkin/index.vue       # 打卡发布页
│   │   ├── square/index.vue        # 广场页
│   │   ├── post-detail/index.vue   # ⚠️新增 动态详情页
│   │   ├── profile/index.vue       # 我的页
│   │   └── profile-edit/index.vue  # 编辑资料页
│   ├── components/
│   │   ├── layout/
│   │   │   ├── AppNavbar.vue       # 顶部导航栏
│   │   │   └── AppTabbar.vue       # 底部 TabBar（自定义，非 pages.json 原生）
│   │   ├── home/
│   │   │   ├── WelcomeHeader.vue   # 用户头像 + 昵称 + 通知
│   │   │   ├── CalendarView.vue    # 月历组件
│   │   │   ├── StatsGrid.vue       # 四宫格数据统计
│   │   │   └── TodoTaskItem.vue    # 今日目标项
│   │   ├── goal/
│   │   │   ├── GoalTabs.vue        # 分类标签(进行中/已完成/已暂停)
│   │   │   ├── GoalCard.vue        # 目标卡片
│   │   │   └── CreateGoalSheet.vue # 创建目标 Bottom Sheet
│   │   ├── checkin/
│   │   │   ├── TextArea.vue        # 文字输入 + 字数统计
│   │   │   ├── MoodSelector.vue    # 心情选择器
│   │   │   ├── MediaUploader.vue   # 照片/视频上传
│   │   │   └── CheckinSettings.vue # 发布设置列表
│   │   ├── square/
│   │   │   ├── SearchBar.vue       # 搜索栏
│   │   │   ├── TopicTags.vue       # 热门话题横向滑动
│   │   │   └── PostCard.vue        # 动态卡片
│   │   ├── profile/
│   │   │   ├── ProfileHeader.vue   # 个人信息卡片
│   │   │   ├── GrowthGrid.vue      # 六宫格成长数据
│   │   │   └── MenuList.vue        # 功能菜单列表
│   │   └── shared/
│   │       ├── Avatar.vue          # 头像
│   │       ├── ProgressBar.vue     # 进度条
│   │       ├── EmptyState.vue      # 空状态
│   │       └── Toast.vue           # 轻提示
│   ├── stores/                    # Pinia Store（只管状态，不直接 import mock）
│   │   ├── user.ts             # 用户信息 + 登录状态 + token（持久化）
│   │   ├── goal.ts             # 目标 CRUD（目标本身，不含打卡行为）
│   │   ├── checkin.ts          # 打卡记录（打卡行为的记录）
│   │   └── post.ts             # 广场动态
│   ├── services/                # ⚠️新增 数据服务层（Store ↔ 数据源）
│   │   ├── userService.ts      # 用户数据获取
│   │   ├── goalService.ts      # 目标数据获取
│   │   ├── checkinService.ts   # 打卡数据获取
│   │   └── postService.ts      # 广场数据获取
│   ├── api/                     # ⚠️新增 API 配置层
│   │   ├── index.ts            # 统一 request 封装（拦截器、错误处理、loading）
│   │   ├── user.ts             # 用户相关 API 端点
│   │   ├── goal.ts             # 目标相关 API 端点
│   │   ├── checkin.ts          # 打卡相关 API 端点
│   │   └── post.ts             # 广场相关 API 端点
│   ├── composables/
│   │   ├── useCalendar.ts      # 日历逻辑
│   │   ├── useStats.ts         # 统计数据计算
│   │   ├── useCountdown.ts     # 字符计数等
│   │   ├── useHomeDashboard.ts      # ⚠️新增 首页多 Store 数据组装
│   │   └── useProfileDashboard.ts   # ⚠️新增 我的页多 Store 数据组装
│   ├── mock/                    # mock 数据（仅供 service 层引用）
│   │   ├── user.ts
│   │   ├── goals.ts
│   │   ├── checkins.ts
│   │   ├── posts.ts
│   │   └── types.ts            # 全局类型定义
│   ├── utils/
│   │   └── storage.ts          # ⚠️新增 持久化工具（uni.storage 封装）
│   └── static/
│       └── icons/              # 本地 SVG 图标
```

---

## 3. 分层架构与数据流

### 3.1 分层架构

```
┌──────────────────────────┐
│   Pages / Components     │  ← 只消费 composable，不直接调 service
├──────────────────────────┤
│   Composables            │  ← 组装多 Store 数据，提供页面级语义
├──────────────────────────┤
│   Stores (Pinia)         │  ← 单一数据域，通过 service 获取数据
├──────────────────────────┤
│   Services               │  ← 数据源切换层 (mock ←→ api)
├──────────────────────────┤
│   API / Mock             │  ← 底层数据源
└──────────────────────────┘

           utils/storage（持久化）横跨各层
           api/index.ts（统一 request/error/loading）在 API 层
```

### 3.2 数据流方向

```
Mock JSON ──> Service ──> Pinia Store ──> Composable ──> 页面/组件
                ↑                            (组装多Store)
              (或 API)
                
用户操作 ──> Composable ──> Store action ──> Service ──> Mock/API
```

### 3.3 Store 职责边界（严格拆分）

| Store | 职责 | 不负责 |
|-------|------|--------|
| `user` | 用户信息、登录状态、token | 目标、打卡、广场 |
| `goal` | 目标 CRUD（名称、图标、频率、进度、状态） | 打卡记录 |
| `checkin` | 打卡记录（日期、心情、内容、媒体、设置） | 目标元数据 |
| `post` | 广场动态（作者、内容、标签、点赞、评论） | 用户信息 |

### 3.4 Service 层的角色

```ts
// services/goalService.ts（示例）
import { mockGoals } from '@/mock/goals'
// 切后端时改为:
// import { goalApi } from '@/api/goal'

export function fetchGoals(): Promise<Goal[]> {
  // 当前: 直接返回 mock
  return Promise.resolve(mockGoals)
  // 切 API 时:
  // return goalApi.getList()
}

export function createGoal(data: CreateGoalParams): Promise<Goal> {
  // 当前: 本地模拟
  const newGoal = { id: Date.now().toString(), ...data }
  return Promise.resolve(newGoal)
  // 切 API 时:
  // return goalApi.create(data)
}
```

### 3.5 Composable 组装层（页面只消费 Composable）

```ts
// composables/useHomeDashboard.ts
export function useHomeDashboard() {
  const userStore = useUserStore()
  const goalStore = useGoalStore()
  const checkinStore = useCheckinStore()

  const user = computed(() => userStore.currentUser)
  const todayTasks = computed(() => goalStore.activeGoals)
  const calendarData = computed(() => checkinStore.monthlyCalendar)
  const stats = computed(() => /* 跨 store 计算 */)

  return { user, todayTasks, calendarData, stats }
}

// composables/useProfileDashboard.ts
export function useProfileDashboard() {
  const userStore = useUserStore()
  const goalStore = useGoalStore()
  const checkinStore = useCheckinStore()
  const postStore = usePostStore()

  const profile = computed(() => userStore.currentUser)
  const growthData = computed(() => /* 跨 store 组装 */)

  return { profile, growthData }
}
```

**页面层使用方式**（薄薄一层，只消费 composable）：

```vue
<!-- pages/home/index.vue -->
<script setup lang="ts">
const { user, todayTasks, calendarData, stats } = useHomeDashboard()
</script>
```

---

## 4. 组件树

### 4.1 页面组件树

```
App.vue
├── AppNavbar          (顶部导航栏 — 登录页/编辑资料页不显示)
├── <router-view>      (页面切换)
└── AppTabbar          (自定义底部Tab — 仅 5 个 Tab 页显示)

── 页面层级 ──

login/index.vue
  └── 自包含: 品牌标识 + 邮箱表单 + 微信按钮 + 协议勾选

home/index.vue               → 消费 useHomeDashboard()
  ├── WelcomeHeader           → 来自 composable 的 user
  ├── CalendarView            → 来自 composable 的 calendarData
  ├── StatsGrid               → 来自 composable 的 stats
  └── TodoTaskItem[]          → 来自 composable 的 todayTasks

goals/index.vue
  ├── GoalTabs                → 本地状态(activeTab)
  ├── GoalCard[]              → 读 goalStore (按 tab 过滤)
  └── CreateGoalSheet         → 写 goalStore → goalService.create()

goal-detail/index.vue         ⚠️新增
  └── (目标历史打卡记录、趋势统计)

checkin/index.vue
  ├── TextArea                → 本地状态(text) + useCountdown
  ├── MoodSelector            → 本地状态(mood)
  ├── MediaUploader           → 本地状态(files[])
  ├── CheckinSettings         → 本地状态(public/tag/reminder)
  └── [发布按钮]              → checkinStore.publish() → checkinService

square/index.vue
  ├── SearchBar               → 本地状态(query)
  ├── TopicTags               → 本地状态(activeTopic)
  └── PostCard[]              → 读 postStore

post-detail/index.vue         ⚠️新增
  └── (动态详情 + 评论列表)

profile/index.vue             → 消费 useProfileDashboard()
  ├── ProfileHeader           → 来自 composable 的 profile
  ├── GrowthGrid              → 来自 composable 的 growthData
  └── MenuList                → 纯展示 + 事件冒泡

profile-edit/index.vue
  └── 自包含表单              → 读/写 userStore → userService
```

---

## 5. Design Token 配置

### 5.1 UnoCSS 颜色映射

```ts
// uno.config.ts 核心颜色
colors: {
  primary:              '#126d27',
  'primary-container':  '#66bb6a',
  'active-green':       '#66BB6A',
  secondary:            '#006688',
  'secondary-container':'#58cafe',
  tertiary:             '#9d3b63',
  'tertiary-container': '#f884ae',
  'soft-mint':          '#E8F5E9',
  'pale-azure':         '#E1F5FE',
  'milk-white':         '#FAF9F6',
  surface:              '#faf9f6',
  'surface-lowest':     '#ffffff',
  'text-main':          '#1a1c1a',
  'text-muted':         '#7F8C8D',
  'outline-variant':    '#bfcaba',
  error:                '#ba1a1a',
  'error-container':    '#ffdad6',
}
```

### 5.2 UnoCSS Shortcuts（仅保留通用 UI 层，避免业务级 shortcut）

```ts
shortcuts: {
  // 卡片容器
  'card':           'bg-surface-lowest rounded-DEFAULT shadow-ambient',
  // 半透明导航（毛玻璃降级）
  'nav-glass':      'bg-surface/85',
  // 主按钮（绿色渐变）
  'btn-primary':    'bg-gradient-to-r from-active-green to-primary-container ' +
                    'text-white rounded-full font-title-lg shadow-btn',
  // 打卡 FAB 按钮
  'btn-fab':        'bg-gradient-to-tr from-active-green to-primary-container ' +
                    'text-white rounded-full shadow-lg',
  // 标签/芯片
  'tag-chip':       'px-sm py-xs rounded-full font-label-sm',
  // 输入框基础
  'input-field':    'bg-surface rounded-DEFAULT border border-outline-variant/40 ' +
                    'py-sm px-md font-body-lg',
}
```

> **原则**：shortcut 只保留纯 UI 通用层，业务按钮（如 btn-checkin-fab 改名 btn-fab）、卡片变体等在组件内直接用原子 class 组合。

### 5.3 字号/字重 Token

| Token | 值 | 用途 |
|-------|-----|------|
| `font-display-lg` | 28px / 36px, 700 | 首页大数字 |
| `font-headline-md` | 24px / 32px, 600 | 页面大标题 |
| `font-title-lg` | 20px / 28px, 600 | 卡片标题、按钮 |
| `font-body-lg` | 16px / 24px, 400 | 正文、输入 |
| `font-body-md` | 14px / 22px, 400 | 辅助正文 |
| `font-label-sm` | 12px / 16px, 500 | 标签、统计名 |

### 5.4 圆角/间距 Token

| Token | 值 | 用途 |
|-------|-----|------|
| `rounded-DEFAULT` | 1rem (16px) | 标准卡片 |
| `rounded-lg` | 2rem (32px) | 弹窗 |
| `rounded-full` | 9999px | 胶囊/头像 |
| `p-xs` ~ `p-xl` | 8~32px | 标准间距 |
| `p-safe` | 20px | 左右安全区 |

### 5.5 图标方案

~~Material Symbols~~ → **Wot Icon（首选） + 本地 SVG（自定义图标）**

| 用途 | 方案 | 说明 |
|------|------|------|
| 通用图标（home/target/person/add/search 等） | `<wd-icon>` | Wot Design Uni 内置，跨端兼容 |
| 自定义图标（心情表情、勋章等） | 本地 SVG 文件 | 放 `static/icons/`，用 `<image>` 引用 |
| TabBar 图标 | 本地 SVG | 5 个 Tab 图标，选中/未选中两套 |

---

## 6. 页面路由与导航

### 6.1 pages.json 路由配置（不使用原生 TabBar）

> **决策**：不使用 pages.json 原生 TabBar，统一用自定义 `AppTabbar` 组件。pages.json 只注册页面路径，`tabBar.list` 留空。

| 路径 | 页面 | TabBar | Navbar |
|------|------|:------:|:------:|
| `pages/home/index` | 首页 | ✅ Tab 1 | AppNavbar |
| `pages/goals/index` | 目标 | ✅ Tab 2 | AppNavbar |
| `pages/checkin/index` | 打卡 | ✅ Tab 3 (居中突出) | 自定义(返回+标题) |
| `pages/square/index` | 广场 | ✅ Tab 4 | AppNavbar |
| `pages/profile/index` | 我的 | ✅ Tab 5 | AppNavbar |
| `pages/login/index` | 登录 | ❌ | 无 |
| `pages/profile-edit/index` | 编辑资料 | ❌ | 自定义(返回+标题) |
| `pages/goal-detail/index` | 目标详情 | ❌ | 自定义(返回+标题) |
| `pages/post-detail/index` | 动态详情 | ❌ | 自定义(返回+标题) |

### 6.2 自定义 TabBar 特性

- 五个 Tab 由 `AppTabbar.vue` 组件渲染
- 打卡按钮居中放大，视觉上浮于导航栏之上
- 选中态/未选中态通过本地 SVG 图标切换 + 主色文字
- 导航栏样式：半透明背景 `rgba(250,249,246,0.85)`，顶部圆角，固定底部
- 登录页、编辑资料页、详情页不显示 TabBar（通过 `v-if` 路由判断控制）

### 6.3 页面间跳转

| 从 | 到 | 方式 |
|----|-----|------|
| 登录页 → 首页 | `uni.switchTab` | 登录成功后跳转 |
| 首页 → 打卡页 | `uni.navigateTo` | 点击打卡按钮 |
| 目标列表 → 目标详情 | `uni.navigateTo` | 点击目标卡片 |
| 广场 → 动态详情 | `uni.navigateTo` | 点击动态卡片 |
| 我的 → 编辑资料 | `uni.navigateTo` | 点击编辑按钮 |

---

## 7. Mock / API 分层策略

### 7.1 四层架构

```
Store (Pinia)        ← 只管状态，不感知数据来源
    ↓ 调用
Service              ← 数据源切换层（唯一需要改的地方）
    ↓ 引用
API / Mock           ← 底层实现
```

### 7.2 切换方式（唯一切换点）

```ts
// services/goalService.ts
// [当前] Mock 模式:
import { mockGoals } from '@/mock/goals'
export const fetchGoals = () => Promise.resolve(mockGoals)

// [切 API] 改为:
// import { goalApi } from '@/api/goal'
// export const fetchGoals = () => goalApi.getList()
```

切换时只改 service 文件的 import，Store / Composable / 页面零改动。

### 7.3 Mock 文件结构

```
src/mock/
├── types.ts       # 全局类型定义 (Goal, CheckinRecord, Post, User, Stats)
├── user.ts        # 单用户 mock
├── goals.ts       # Goal[] mock
├── checkins.ts    # CheckinRecord[] mock
└── posts.ts       # Post[] mock
```

### 7.4 API 文件结构

```
src/api/
├── index.ts       # 统一 request 封装（见第 9 节）
├── user.ts        # POST /login, GET /user/profile, PUT /user/profile
├── goal.ts        # GET /goals, POST /goals, PUT /goals/:id, DELETE /goals/:id
├── checkin.ts     # POST /checkins, GET /checkins?month=
└── post.ts        # GET /posts, POST /posts, POST /posts/:id/like
```

---

## 8. 状态持久化策略

| 数据 | 存储方式 | 说明 |
|------|---------|------|
| 登录 token | `uni.setStorageSync('token', ...)` | 持久化，重启可恢复 |
| 用户信息 | `uni.setStorageSync('user', ...)` | 持久化，重启快速展示 |
| 目标列表 | Pinia 运行时 | 进入目标页时重新 fetch |
| 打卡记录 | Pinia 运行时 | 进入首页时重新 fetch |
| 广场动态 | Pinia 运行时 | 进入广场时重新 fetch |
| 编辑中草稿 | 本地状态（pinia） | 离开页面即丢弃 |

```ts
// utils/storage.ts
export const storage = {
  get<T>(key: string): T | null {
    const raw = uni.getStorageSync(key)
    return raw ? JSON.parse(raw) : null
  },
  set(key: string, value: unknown): void {
    uni.setStorageSync(key, JSON.stringify(value))
  },
  remove(key: string): void {
    uni.removeStorageSync(key)
  },
}
```

### 启动恢复流程

```
App 启动 → userStore.init()
         → storage.get('token') → 有效 → storage.get('user') → 直接进入首页
         → storage.get('token') → 无效 → 跳转登录页
```

---

## 9. 统一请求与错误处理

### 9.1 统一 request 封装

```ts
// api/index.ts
import { storage } from '@/utils/storage'

const BASE_URL = '' // 或配置环境变量

interface RequestConfig {
  url: string
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  data?: Record<string, unknown>
  showLoading?: boolean
}

export async function request<T>(config: RequestConfig): Promise<T> {
  const { url, method = 'GET', data, showLoading = false } = config

  if (showLoading) uni.showLoading({ title: '加载中...', mask: true })

  try {
    const token = storage.get<string>('token')
    const res = await uni.request({
      url: `${BASE_URL}${url}`,
      method,
      data,
      header: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
    })

    if (res.statusCode !== 200) {
      throw new Error(`HTTP ${res.statusCode}`)
    }

    // 假设后端统一返回 { code: 0, data: T, message: string }
    const body = res.data as { code: number; data: T; message: string }
    if (body.code !== 0) {
      uni.showToast({ title: body.message, icon: 'none' })
      throw new Error(body.message)
    }

    return body.data
  } catch (err) {
    uni.showToast({ title: '网络异常，请稍后重试', icon: 'none' })
    throw err
  } finally {
    if (showLoading) uni.hideLoading()
  }
}
```

### 9.2 错误分级处理

| 场景 | 处理 |
|------|------|
| 网络超时 | Toast "网络异常" + 重试入口 |
| 401 未登录 | 清除 token → 跳转登录页 |
| 业务错误码 | Toast 后端 message |
| 表单校验失败 | 组件内 red border + 提示文字 |

### 9.3 Loading 管理

- **全局 loading**：`uni.showLoading()` → 仅用于登录/提交等关键操作
- **局部 loading**：列表下拉刷新 → `scroll-view` 的 `refresher-enabled`
- **骨架屏**：首页/广场首屏加载 → 预留空状态组件

---

## 10. 兼容性处理

### 10.1 样式兼容

| 设计特性 | 微信小程序 | 处理方式 |
|---------|:---:|------|
| `backdrop-filter: blur()` 毛玻璃 | ❌ | 降级为 `rgba(250,249,246,0.85)` 半透明背景 |
| `::webkit-scrollbar` 隐藏 | ⚠️ | 使用 `<scroll-view>` 替代原生滚动 |
| `mix-blend-mode` 背景光晕 | ⚠️ | 用 `opacity` + `radial-gradient` 模拟 |
| 外部 Web 字体（Hanken Grotesk） | ❌ | 中文回退系统无衬线字体；英文使用系统默认 |

### 10.2 组件兼容

| 使用方式 | 兼容性 |
|---------|:---:|
| Wot Design Uni 组件 | ✅ 全部微信小程序真机测试通过 |
| 自定义 TabBar 组件 | ✅ uni-app 支持自定义 TabBar |
| UnoCSS（unocss-preset-uni） | ✅ 已处理小程序 CSS 选择器限制 |

### 10.3 图标兼容

| 方案 | 兼容性 |
|------|:---:|
| `<wd-icon>` | ✅ Wot 内置，跨端兼容 |
| 本地 SVG `<image src="/static/icons/xxx.svg">` | ✅ 微信小程序支持 |

---

## 附录 A：Wot Design Uni 组件使用清单

| UI 元素 | Wot 组件 | 备注 |
|---------|---------|------|
| 开关 Toggle | `<wd-switch>` | active-color 设为 active-green |
| 底部弹出表单 | `<wd-popup position="bottom">` | 创建目标、选择标签/提醒 |
| 打卡提醒时间选择 | `<wd-datetime-picker>` | type="time" |
| 破壳日选择 | `<wd-datetime-picker type="date">` | 编辑资料页 |
| 城市选择 | `<wd-picker>` | 编辑资料页 |
| Toast 提示 | `<wd-toast>` | 打卡成功、点赞、发布 |
| 确认弹窗 | `<wd-message-box>` | 退出登录确认 |
| 进度条 | `<wd-progress>` | 目标完成进度 |
| 话题标签 | `<wd-tag>` | 热门话题 + 动态内标签 |
| 图标 | `<wd-icon>` | 所有通用图标 |
| 邮箱输入 | `<wd-input>` | 登录页 |
| 昵称/签名/搜索 | `<wd-input>` / `<wd-textarea>` | 表单 |
| 照片/视频上传 | `<wd-upload>` | 打卡页 |

## 附录 B：Store 设计速查

```ts
// stores/user.ts
interface UserState {
  token: string | null
  currentUser: User | null
  isLoggedIn: boolean
}
// actions: login(), logout(), fetchProfile(), updateProfile()

// stores/goal.ts
interface GoalState {
  goals: Goal[]
  activeTab: 'active' | 'completed' | 'paused'
}
// actions: fetchGoals(), createGoal(), updateGoal(), deleteGoal(), toggleStatus()

// stores/checkin.ts
interface CheckinState {
  records: CheckinRecord[]
  todayCheckins: CheckinRecord[]
}
// actions: fetchRecords(), fetchMonthly(), publish(), getStats()

// stores/post.ts
interface PostState {
  posts: Post[]
  currentPost: Post | null
}
// actions: fetchPosts(), fetchDetail(), toggleLike()
```
