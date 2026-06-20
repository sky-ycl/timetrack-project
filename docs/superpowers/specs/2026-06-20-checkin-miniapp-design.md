# 每日打卡微信小程序 — 技术设计文档

**文档版本**：v1.0  
**创建日期**：2026-06-20  
**关联 PRD**：[PRD-design.md](../../design/PRD-design.md)  
**关联 UI**：[UI设计文档.html](../../design/UI设计文档.html)

---

## 目录

1. [技术选型](#1-技术选型)
2. [项目目录结构](#2-项目目录结构)
3. [组件树与数据流](#3-组件树与数据流)
4. [Design Token 配置](#4-design-token-配置)
5. [页面路由与导航](#5-页面路由与导航)
6. [Mock 数据策略](#6-mock-数据策略)
7. [兼容性处理](#7-兼容性处理)

---

## 1. 技术选型

| 维度 | 选型 | 说明 |
|------|------|------|
| 框架 | uni-app (Vue 3 + Composition API) | 跨端编译，目标微信小程序 |
| 组件库 | Wot Design Uni | 表单/弹窗/Picker/Upload/Toast 等高交互组件 |
| 样式方案 | UnoCSS | 原子化 CSS，映射 Design Token |
| 状态管理 | Pinia | 单向数据流，Store 与 Mock 解耦 |
| Mock 数据 | JSON 文件 + 本地 import | 前端独立开发，切换到真实 API 时改 import 路径 |
| 构建工具 | Vite | uni-app 官方推荐 |
| 语言 | TypeScript | 类型安全 |

### 组件分工原则

- **Wot Design Uni**：负责交互行为（开关切换、弹出动画、日期选择、文件上传、表单校验、Toast/MessageBox）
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
│   ├── pages.json              # 页面路由 + TabBar 配置
│   ├── manifest.json           # 微信小程序配置
│   ├── pages/
│   │   ├── login/index.vue     # 登录页
│   │   ├── home/index.vue      # 首页
│   │   ├── goals/index.vue     # 目标页
│   │   ├── checkin/index.vue   # 打卡发布页
│   │   ├── square/index.vue    # 广场页
│   │   ├── profile/index.vue   # 我的页
│   │   └── profile-edit/index.vue  # 编辑资料页
│   ├── components/
│   │   ├── layout/
│   │   │   ├── AppNavbar.vue       # 顶部导航栏
│   │   │   └── AppTabbar.vue       # 底部 TabBar（5 标签）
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
│   ├── stores/
│   │   ├── user.ts             # 用户信息 + 登录状态
│   │   ├── goals.ts            # 目标 CRUD + 打卡记录
│   │   ├── checkins.ts         # 打卡数据
│   │   └── posts.ts            # 广场动态
│   ├── composables/
│   │   ├── useCalendar.ts      # 日历逻辑
│   │   ├── useStats.ts         # 统计数据计算
│   │   └── useCountdown.ts     # 字符计数等
│   ├── mock/
│   │   ├── user.ts             # 用户 mock
│   │   ├── goals.ts            # 目标 mock
│   │   ├── checkins.ts         # 打卡 mock
│   │   └── posts.ts            # 广场 mock
│   └── static/
│       └── icons/              # TabBar 图标
```

---

## 3. 组件树与数据流

### 3.1 页面组件树

```
App.vue
├── AppNavbar          (顶部导航栏 — 登录页/编辑资料页不显示)
├── <router-view>      (页面切换)
└── AppTabbar          (底部Tab — 登录页/编辑资料页不显示)

── 页面层级 ──

login/index.vue
  └── 自包含: 品牌标识 + 邮箱表单 + 微信按钮 + 协议勾选

home/index.vue
  ├── WelcomeHeader    → 读 stores/user
  ├── CalendarView     → 读 stores/checkins, 用 useCalendar
  ├── StatsGrid        → 读 stores/checkins, 用 useStats
  └── TodoTaskItem[]   → 读 stores/goals, 点击打卡 → stores/goals.checkin()

goals/index.vue
  ├── GoalTabs         → 本地状态(activeTab)
  ├── GoalCard[]       → 读 stores/goals (按 tab 过滤)
  └── CreateGoalSheet  → 写 stores/goals.create()

checkin/index.vue
  ├── TextArea         → 本地状态(text) + useCountdown
  ├── MoodSelector     → 本地状态(mood)
  ├── MediaUploader    → 本地状态(files[])
  ├── CheckinSettings  → 本地状态(public/tag/reminder)
  └── [发布按钮]       → stores/checkins.publish()

square/index.vue
  ├── SearchBar        → 本地状态(query)
  ├── TopicTags        → 本地状态(activeTopic)
  └── PostCard[]       → 读 stores/posts

profile/index.vue
  ├── ProfileHeader    → 读 stores/user
  ├── GrowthGrid       → 读 stores/checkins + stores/goals
  └── MenuList         → 纯展示 + 事件冒泡

profile-edit/index.vue
  └── 自包含表单       → 读/写 stores/user
```

### 3.2 数据流方向

```
Mock JSON ──import──> Pinia Store ──read──> 页面/组件（单向）
                         ↑
用户操作 ──dispatch──> (action)
```

- 页面/组件只读 Store，写操作通过 Store 的 action
- 各 Store 之间不直接交叉引用，由页面层协调多 Store 的数据组合
- 切换到真实 API 时，只需修改 Store action 内部实现（从 `import mockData` 改为 `uni.request`），页面/组件零改动

---

## 4. Design Token 配置

### 4.1 UnoCSS 颜色映射

```ts
// uno.config.ts 核心颜色
colors: {
  primary:              '#126d27',   // 主色
  'primary-container':  '#66bb6a',   // 主色容器
  'active-green':       '#66BB6A',   // 激活绿
  secondary:            '#006688',   // 辅助色
  'secondary-container':'#58cafe',   // 辅助色容器
  tertiary:             '#9d3b63',   // 第三色
  'tertiary-container': '#f884ae',   // 第三色容器
  'soft-mint':          '#E8F5E9',   // 柔和薄荷
  'pale-azure':         '#E1F5FE',   // 淡天蓝
  'milk-white':         '#FAF9F6',   // 奶白
  surface:              '#faf9f6',   // 页面背景
  'surface-lowest':     '#ffffff',   // 卡片底色
  'text-main':          '#1a1c1a',   // 主文字
  'text-muted':         '#7F8C8D',   // 辅助文字
  'outline-variant':    '#bfcaba',   // 边框
  error:                '#ba1a1a',   // 错误色
  'error-container':    '#ffdad6',   // 错误底色
}
```

### 4.2 UnoCSS Shortcuts

```ts
shortcuts: {
  'card':           'bg-surface-lowest rounded-lg shadow-ambient',
  'nav-glass':      'bg-surface/85',                    // 毛玻璃降级
  'btn-primary':    'bg-gradient-to-r from-active-green to-primary-container ' +
                    'text-white rounded-full font-title-lg shadow-btn',
  'btn-checkin-fab':'bg-gradient-to-tr from-active-green to-primary-container ' +
                    'text-white rounded-full shadow-lg',
  'tag-chip':       'px-sm py-xs rounded-full font-label-sm border',
  'input-field':    'bg-surface rounded-DEFAULT border border-outline-variant/40 ' +
                    'py-sm px-md font-body-lg focus:border-primary-container',
}
```

### 4.3 字号/字重 Token

| Token | 值 | 用途 |
|-------|-----|------|
| `font-display-lg` | 28px / 36px, 700 | 首页大数字 |
| `font-headline-md` | 24px / 32px, 600 | 页面大标题 |
| `font-title-lg` | 20px / 28px, 600 | 卡片标题、按钮 |
| `font-body-lg` | 16px / 24px, 400 | 正文、输入 |
| `font-body-md` | 14px / 22px, 400 | 辅助正文 |
| `font-label-sm` | 12px / 16px, 500 | 标签、统计名 |

### 4.4 圆角/间距 Token

| Token | 值 | 用途 |
|-------|-----|------|
| `rounded-DEFAULT` | 1rem (16px) | 标准卡片 |
| `rounded-lg` | 2rem (32px) | 弹窗 |
| `rounded-full` | 9999px | 胶囊/头像 |
| `p-xs` ~ `p-xl` | 8~32px | 标准间距 |
| `p-safe` | 20px | 左右安全区 |

---

## 5. 页面路由与导航

### 5.1 pages.json 路由配置

| 路径 | 页面 | TabBar | Navbar |
|------|------|:------:|:------:|
| `pages/home/index` | 首页 | ✅ Tab 1 | AppNavbar |
| `pages/goals/index` | 目标 | ✅ Tab 2 | AppNavbar |
| `pages/checkin/index` | 打卡 | ✅ Tab 3 (居中突出) | 自定义(返回+标题) |
| `pages/square/index` | 广场 | ✅ Tab 4 | AppNavbar |
| `pages/profile/index` | 我的 | ✅ Tab 5 | AppNavbar |
| `pages/login/index` | 登录 | ❌ | 无 |
| `pages/profile-edit/index` | 编辑资料 | ❌ | 自定义(返回+标题) |

### 5.2 TabBar 配置

- 首页（home 图标）、目标（target 图标）、打卡（add_circle，居中放大突出）、广场（explore 图标）、我的（person 图标）
- 选中态：实心填充 + 主色高亮
- 未选中：线性描边 + 灰色
- 导航栏：半透明背景 `rgba(250,249,246,0.85)`，顶部圆角，固定底部

### 5.3 页面间跳转

| 从 | 到 | 方式 |
|----|-----|------|
| 登录页 → 首页 | `uni.switchTab` | 登录成功后跳转 |
| 首页 → 打卡页 | `uni.navigateTo` | 点击打卡按钮 |
| 我的 → 编辑资料 | `uni.navigateTo` | 点击编辑按钮 |
| 目标列表 → 目标详情 | `uni.navigateTo` | 点击目标卡片（预留） |
| 广场 → 动态详情 | `uni.navigateTo` | 点击动态（预留） |

---

## 6. Mock 数据策略

### 6.1 Mock 文件结构

```
src/mock/
├── user.ts       # { id, nickname, avatar, email, streak, stats{} }
├── goals.ts      # Goal[] (id, name, icon, streak, totalCount, progress, status, frequency)
├── checkins.ts   # CheckinRecord[] (date, goalId, mood, content, images, isPublic, tags)
└── posts.ts      # Post[] (id, author, content, mood, image, tags, likes, comments, time)
```

### 6.2 Store 与 Mock 的对接方式

```ts
// stores/goals.ts (示例)
import { defineStore } from 'pinia'
import { mockGoals } from '@/mock/goals'
import type { Goal } from '@/mock/types'

export const useGoalsStore = defineStore('goals', () => {
  const goals = ref<Goal[]>(mockGoals)  // ← 当前: mock import

  // 切换到真实 API 时:
  // const goals = ref<Goal[]>([])
  // async function fetchGoals() {
  //   const res = await uni.request({ url: '/api/goals' })
  //   goals.value = res.data
  // }

  function createGoal(data: CreateGoalParams) { ... }
  function updateGoal(id: string, data: Partial<Goal>) { ... }
  function checkin(goalId: string) { ... }

  return { goals, createGoal, updateGoal, checkin }
})
```

### 6.3 类型定义

`src/mock/types.ts` 集中定义所有数据类型（Goal, CheckinRecord, Post, User, Stats），供 Mock 数据和 Store 共用。

---

## 7. 兼容性处理

### 7.1 已处理的兼容性问题

| 设计特性 | 微信小程序 | 处理方式 |
|---------|:---:|------|
| `backdrop-filter: blur()` 毛玻璃 | ❌ | 降级为 `rgba(250,249,246,0.85)` 半透明背景 |
| `::webkit-scrollbar` 隐藏 | ⚠️ | 使用 `<scroll-view>` 替代原生滚动 |
| `mix-blend-mode` 背景光晕 | ⚠️ | 用 `opacity` + `radial-gradient` 模拟 |
| 字体 `Hanken Grotesk` | ❌ 不支持外部 Web 字体 | 中文回退系统默认无衬线字体，仅英文使用 Hanken Grotesk（通过 base64 内联或放弃） |

### 7.2 Wot Design Uni 兼容性

Wot Design Uni 全部组件均已在微信小程序真机上测试通过，不存在兼容性问题。关键组件使用确认：
- `<wd-popup>` → 底部弹出表单
- `<wd-switch>` → 公开可见 Toggle
- `<wd-upload>` → 照片/视频上传
- `<wd-datetime-picker>` → 日期/时间选择
- `<wd-picker>` → 城市选择
- `<wd-toast>` → 轻提示
- `<wd-message-box>` → 确认弹窗
- `<wd-progress>` → 进度条
- `<wd-input>`, `<wd-textarea>` → 表单输入
- `<wd-icon>` → Material Icons

### 7.3 UnoCSS 兼容性

`unocss-preset-uni` 专门为 uni-app 适配，已处理小程序端的 CSS 选择器限制（不支持属性选择器、部分伪类等），不会有兼容问题。

---

## 附录：Wot Design Uni 组件使用清单

| UI 元素（来自设计文档） | Wot 组件 | 备注 |
|---|---|---|
| 开关 Toggle（公开可见） | `<wd-switch>` | 改 active-color 为 active-green |
| 底部弹出表单（创建目标） | `<wd-popup position="bottom">` | 圆角顶部 + 自定义内容 |
| 打卡提醒时间选择 | `<wd-datetime-picker>` | type="time" |
| 照片/视频上传 | `<wd-upload>` | accept="image/*,video/*" |
| 破壳日选择 | `<wd-datetime-picker type="date">` | 编辑资料页 |
| 城市选择 | `<wd-picker>` | 编辑资料页 |
| Toast 提示 | `<wd-toast>` | 打卡成功、点赞、发布 |
| 确认弹窗 | `<wd-message-box>` | 退出登录确认 |
| 进度条 | `<wd-progress>` | 目标完成进度 |
| 话题标签 | `<wd-tag>` | 热门话题横向滑动 及 动态内标签 |
| 图标 | `<wd-icon>` | 所有 Material Symbols |
| 邮箱输入 | `<wd-input>` | 登录页 |
| 昵称/签名/搜索输入 | `<wd-input>` / `<wd-textarea>` | 各页面表单 |
