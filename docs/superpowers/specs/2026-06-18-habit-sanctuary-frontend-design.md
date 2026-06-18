# Habit Sanctuary 前端设计文档

**版本**：v1.0
**日期**：2026-06-18
**状态**：已确认

---

## 1. 概述

基于 PRD 文档和 UI 原型，开发 Habit Sanctuary（每日打卡小程序）前端应用。采用单体 SPA 架构，5 个页面全部实现，使用 Mock 数据驱动，后续可无缝对接 Java 后端。

---

## 2. 技术栈

| 项目 | 选型 | 版本 |
|------|------|------|
| 框架 | Vue 3 (Composition API) | 3.5+ |
| 构建工具 | Vite | 6+ |
| 路由 | Vue Router | 4+ |
| 状态管理 | Pinia | 2+ |
| CSS | Tailwind CSS | 4+ |
| 图标 | Material Symbols Outlined | Google Fonts |
| 字体 | Hanken Grotesk | Google Fonts |
| 语言 | TypeScript | 5+ |

UI 组件以纯 Tailwind 手写为主体，仅在复杂交互处按需引入组件库。

---

## 3. 项目结构

```
src/
├── assets/                 # 静态资源（图标、图片）
├── components/
│   ├── layout/             # 布局组件
│   │   ├── AppHeader.vue   # 顶部导航栏
│   │   └── BottomNav.vue   # 底部导航栏
│   ├── calendar/
│   │   └── MonthCalendar.vue
│   ├── goal/
│   │   ├── GoalCard.vue
│   │   └── CreateGoalSheet.vue
│   ├── checkin/
│   │   ├── TaskCard.vue
│   │   └── MoodSelector.vue
│   ├── post/
│   │   ├── PostCard.vue
│   │   └── TopicChips.vue
│   └── common/
│       ├── Toast.vue
│       └── Toggle.vue
├── composables/
│   ├── useCalendar.ts
│   └── useCheckin.ts
├── mock/
│   ├── goals.ts
│   ├── checkins.ts
│   └── posts.ts
├── router/
│   └── index.ts
├── stores/
│   ├── user.ts
│   ├── goals.ts
│   ├── checkins.ts
│   └── posts.ts
├── views/
│   ├── HomeView.vue
│   ├── GoalsView.vue
│   ├── CheckinView.vue
│   ├── SquareView.vue
│   └── ProfileView.vue
├── style.css               # Tailwind 入口 + 全局样式
├── App.vue                 # 根组件
└── main.ts
```

---

## 4. 路由设计

| 路径 | 页面 | 底部导航 |
|------|------|----------|
| `/` | 首页 | 首页（高亮） |
| `/goals` | 目标页 | 目标（高亮） |
| `/checkin` | 发布打卡页 | 无底部导航（模态页） |
| `/square` | 广场页 | 广场（高亮） |
| `/profile` | 我的 | 我的（高亮） |

- `/checkin` 作为模态页弹出，不显示底部导航栏，顶部显示关闭按钮
- 路由切换时底部导航栏保持常驻（App.vue 中 BottomNav 不随路由变化）
- 页面使用 keep-alive 缓存，避免切换时重新渲染

---

## 5. 数据模型

```typescript
// 用户
interface User {
  id: string
  nickname: string
  avatar: string
  streak: number
  maxStreak: number
}

// 目标
interface Goal {
  id: string
  name: string
  icon: string
  color: string
  bgColor: string
  frequency: 'daily' | 'weekday' | 'custom'
  status: 'active' | 'completed' | 'paused'
  streak: number
  totalCount: number
  progress: number
  createdAt: string
}

// 打卡记录
interface Checkin {
  id: string
  goalId: string
  date: string
  content: string
  mood: 'happy' | 'calm' | 'neutral' | 'tired' | 'sad'
  images: string[]
  isPublic: boolean
  tags: string[]
  createdAt: string
}

// 广场动态
interface Post {
  id: string
  userId: string
  userName: string
  avatar: string
  content: string
  images: string[]
  topic: string
  likes: number
  comments: number
  isLiked: boolean
  createdAt: string
}
```

---

## 6. Pinia Stores

| Store | 职责 | 关键 actions |
|-------|------|-------------|
| `useUserStore` | 用户信息、登录状态 | `login()`, `logout()` |
| `useGoalsStore` | 目标 CRUD | `addGoal()`, `updateGoal()`, `getActiveGoals()` |
| `useCheckinsStore` | 打卡记录 | `checkin()`, `getTodayCheckins()`, `getMonthCheckins()` |
| `usePostsStore` | 广场动态 | `fetchPosts()`, `toggleLike()`, `loadMore()` |

---

## 7. Mock 数据策略

- 每个 store 内置初始 mock 数据（写在 `mock/` 目录）
- 首次加载时从 localStorage 读取，无则用 mock 初始化
- 所有变更（打卡、创建目标等）写入 localStorage，刷新不丢失
- 后续对接后端时，只需替换 store 的 actions 实现

---

## 8. 页面设计

### 8.1 布局（App.vue）

```
┌─────────────────────┐
│     AppHeader       │  ← /checkin 时隐藏
├─────────────────────┤
│                     │
│     <RouterView>    │  ← keep-alive 缓存
│                     │
├─────────────────────┤
│     BottomNav       │  ← /checkin 时隐藏
└─────────────────────┘
```

### 8.2 首页 HomeView

- MonthCalendar：动态生成当月日历，打卡日显示绿色圆点，今日高亮（绿色填充 + ring 边框）
- 左右箭头切换月份
- "日/月" 切换统计面板（连续打卡、本月打卡、完成率、最长连续）
- TaskCard：今日目标列表，打卡按钮点击后变为"已打卡 ✓"，样式变为灰色

### 8.3 目标页 GoalsView

- 筛选标签栏：进行中 / 已完成 / 已暂停（顶部 tab 切换）
- GoalCard：显示名称、图标、进度条、连续天数、百分比，点击进入详情
- CreateGoalSheet：底部弹出表单，包含目标名称输入、图标选择（横向滚动）、打卡频率选择（每天/工作日/自定义）

### 8.4 发布打卡页 CheckinView

- 模态页，顶部关闭按钮（X）
- 文字输入 + 实时字数统计（0/500），超出截断
- MoodSelector：5 种心情单选，选中高亮 + 光晕效果
- 媒体上传按钮（照片/视频，纯 UI）
- 公开可见开关（Toggle）、标签选择、提醒设置
- 发布按钮 → Toast 提示"发布成功"

### 8.5 广场页 SquareView

- 搜索框（回车触发 Toast 提示搜索内容）
- TopicChips：横向滚动话题标签，点击 Toast 提示筛选
- PostCard：用户信息、内容、图片、点赞/评论/分享按钮
- 点赞切换：心形图标 FILL 切换 + 数字 ±1 + 颜色变化
- "加载更多"按钮 → 模拟加载动画 → Toast 提示

### 8.6 我的 ProfileView

- 个人信息卡片（头像、昵称、ID、连续打卡天数 + 火焰图标）
- 6 宫格数据统计（总打卡、完成率、进行中目标、最长连续、勋章、点赞）
- 菜单列表：历史动态、目标管理、勋章墙、提醒设置、隐私与安全 → Toast 提示跳转
- 退出登录 → confirm 确认弹窗

---

## 9. 样式方案

### Tailwind 主题配置（tailwind.config.ts）

从原型提取的自定义设计令牌：

**颜色**：primary (#126d27)、active-green (#66BB6A)、soft-mint (#E8F5E9)、pale-azure (#E1F5FE)、secondary (#006688)、tertiary (#9d3b63)、error (#ba1a1a) 等完整色板

**圆角**：DEFAULT 1rem、lg 2rem、xl 3rem、full 9999px

**间距**：base 4px、xs 8px、sm 12px、md 16px、lg 24px、xl 32px

**字体**：label-sm (12px)、body-md (14px)、body-lg (16px)、title-lg (20px)、headline-md (24px)、display-lg-mobile (28px)

### 全局样式

- 页面最小高度 `min-h-dvh`（适配移动端视口）
- 底部安全区 `pb-safe`（适配 iPhone 底部横条）
- 玻璃拟态：`backdrop-blur-md` + 半透明背景
- 卡片阴影：`shadow-[0_8px_30px_rgb(0,0,0,0.04)]`
- 滚动条隐藏：`scrollbar-hide`

---

## 10. 开发规范

- 组件文件名：PascalCase（GoalCard.vue）
- Store 文件名：useXxxStore.ts
- Composable 文件名：useXxx.ts
- Mock 数据与类型定义放同目录
- 所有中文 UI 文案直接写在模板中（不做 i18n）
