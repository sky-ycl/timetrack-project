# 每日打卡微信小程序 — 实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 开发一款每日打卡微信小程序（9 页面），uni-app + Wot Design Uni + UnoCSS + Pinia，Mock 数据驱动，稳定运行于微信小程序

**Architecture:** 四层架构（Page → Composable → Store → Service → Mock/API），12 个手写组件 + Wot Design Uni 70+ 组件直接使用，UnoCSS 原子化样式映射 Design Token

**Tech Stack:** uni-app (Vue 3 + Composition API), Wot Design Uni, UnoCSS, Pinia, TypeScript, Vite

## Global Constraints

- 平台：微信小程序（目标平台，后续可编译 H5/APP）
- Node.js >= 18，包管理器 npm
- 组件库：Wot Design Uni，样式方案：UnoCSS（unocss-preset-uni）
- 状态管理：Pinia + services 层，禁止 Store 直接 import mock
- 图标：wd-icon（通用图标）+ 本地 SVG（自定义图标），禁用 Web 字体图标
- TabBar：自定义 AppTabbar 组件，不使用 pages.json 原生 TabBar
- 毛玻璃：降级为 `rgba(250,249,246,0.85)` 半透明，小程序不支持 backdrop-filter
- 字体：中文回退系统无衬线，不使用 Hanken Grotesk Web 字体
- 所有页面/组件/Store/Service 使用 TypeScript

---

## File Structure

```
timetrack-miniapp/
├── package.json
├── vite.config.ts
├── tsconfig.json
├── uno.config.ts
├── index.html
├── src/
│   ├── App.vue
│   ├── main.ts
│   ├── pages.json
│   ├── manifest.json
│   ├── pages/
│   │   ├── login/index.vue
│   │   ├── home/index.vue
│   │   ├── goals/index.vue
│   │   ├── goal-detail/index.vue
│   │   ├── checkin/index.vue
│   │   ├── square/index.vue
│   │   ├── post-detail/index.vue
│   │   ├── profile/index.vue
│   │   └── profile-edit/index.vue
│   ├── components/
│   │   ├── layout/
│   │   │   ├── AppNavbar.vue
│   │   │   └── AppTabbar.vue
│   │   ├── home/
│   │   │   ├── WelcomeHeader.vue
│   │   │   ├── CalendarView.vue
│   │   │   ├── StatsGrid.vue
│   │   │   └── TodoTaskItem.vue
│   │   ├── goal/
│   │   │   ├── GoalCard.vue
│   │   │   └── CreateGoalSheet.vue
│   │   ├── checkin/
│   │   │   ├── MoodSelector.vue
│   │   │   └── CheckinSettings.vue
│   │   ├── square/
│   │   │   └── PostCard.vue
│   │   └── profile/
│   │       ├── ProfileHeader.vue
│   │       ├── GrowthGrid.vue
│   │       └── MenuList.vue
│   ├── stores/
│   │   ├── user.ts
│   │   ├── goal.ts
│   │   ├── checkin.ts
│   │   └── post.ts
│   ├── services/
│   │   ├── userService.ts
│   │   ├── goalService.ts
│   │   ├── checkinService.ts
│   │   └── postService.ts
│   ├── api/
│   │   └── index.ts
│   ├── composables/
│   │   ├── useCalendar.ts
│   │   ├── useStats.ts
│   │   ├── useCountdown.ts
│   │   ├── useHomeDashboard.ts
│   │   └── useProfileDashboard.ts
│   ├── mock/
│   │   ├── types.ts
│   │   ├── user.ts
│   │   ├── goals.ts
│   │   ├── checkins.ts
│   │   └── posts.ts
│   ├── utils/
│   │   └── storage.ts
│   └── static/
│       └── icons/
```

---

### Task 1: Project Scaffolding

**Files:**
- Create: `timetrack-miniapp/package.json`
- Create: `timetrack-miniapp/vite.config.ts`
- Create: `timetrack-miniapp/tsconfig.json`
- Create: `timetrack-miniapp/index.html`
- Create: `timetrack-miniapp/src/main.ts`
- Create: `timetrack-miniapp/src/manifest.json`
- Create: `timetrack-miniapp/src/App.vue` (skeleton)
- Create: `timetrack-miniapp/src/pages.json`

**Interfaces:**
- Consumes: (none — this is the foundation)
- Produces: `App.vue` root component with `<router-view>`, `pages.json` with 9 route entries (no tabBar), `main.ts` with createSSRApp + Pinia

- [ ] **Step 1: Create package.json**

```json
{
  "name": "timetrack-miniapp",
  "version": "1.0.0",
  "private": true,
  "scripts": {
    "dev:mp-weixin": "uni -p mp-weixin",
    "build:mp-weixin": "uni build -p mp-weixin"
  },
  "dependencies": {
    "@dcloudio/uni-app": "^3.0.0",
    "@dcloudio/uni-mp-weixin": "^3.0.0",
    "pinia": "^2.1.7",
    "vue": "^3.4.0",
    "wot-design-uni": "^1.14.0"
  },
  "devDependencies": {
    "@dcloudio/types": "^3.4.0",
    "@dcloudio/uni-automator": "^3.0.0",
    "@dcloudio/vite-plugin-uni": "^3.0.0",
    "@unocss/preset-uni": "^0.58.0",
    "sass": "^1.70.0",
    "typescript": "^5.3.0",
    "unocss": "^0.58.0",
    "vite": "^5.1.0"
  }
}
```

- [ ] **Step 2: Run npm install**

```bash
cd timetrack-miniapp && npm install
```

Expected: packages install successfully

- [ ] **Step 3: Create vite.config.ts**

```ts
import { defineConfig } from 'vite'
import uni from '@dcloudio/vite-plugin-uni'
import UnoCSS from 'unocss/vite'

export default defineConfig({
  plugins: [
    uni(),
    UnoCSS(),
  ],
})
```

- [ ] **Step 4: Create tsconfig.json**

```json
{
  "compilerOptions": {
    "target": "ES2020",
    "module": "ESNext",
    "moduleResolution": "bundler",
    "strict": true,
    "jsx": "preserve",
    "resolveJsonModule": true,
    "isolatedModules": true,
    "esModuleInterop": true,
    "lib": ["ES2020", "DOM", "DOM.Iterable"],
    "skipLibCheck": true,
    "noEmit": true,
    "baseUrl": ".",
    "paths": {
      "@/*": ["./src/*"]
    },
    "types": ["@dcloudio/types"]
  },
  "include": ["src/**/*.ts", "src/**/*.d.ts", "src/**/*.vue"],
  "exclude": ["node_modules", "dist"]
}
```

- [ ] **Step 5: Create index.html**

```html
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>每日打卡</title>
</head>
<body>
  <div id="app"></div>
  <script type="module" src="/src/main.ts"></script>
</body>
</html>
```

- [ ] **Step 6: Create src/main.ts**

```ts
import { createSSRApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'

export function createApp() {
  const app = createSSRApp(App)
  app.use(createPinia())
  return { app }
}
```

- [ ] **Step 7: Create src/manifest.json**

```json
{
  "name": "每日打卡",
  "appid": "",
  "description": "轻量级习惯养成与生活记录小程序",
  "versionName": "1.0.0",
  "versionCode": 100,
  "mp-weixin": {
    "appid": "",
    "setting": {
      "urlCheck": false,
      "es6": true,
      "postcss": true,
      "minified": true
    },
    "usingComponents": true,
    "lazyCodeLoading": "requiredComponents",
    "darkmode": false
  }
}
```

- [ ] **Step 8: Create src/pages.json**

```json
{
  "pages": [
    {
      "path": "pages/login/index",
      "style": { "navigationBarTitleText": "登录", "navigationStyle": "custom" }
    },
    {
      "path": "pages/home/index",
      "style": { "navigationBarTitleText": "每日打卡", "navigationStyle": "custom" }
    },
    {
      "path": "pages/goals/index",
      "style": { "navigationBarTitleText": "目标", "navigationStyle": "custom" }
    },
    {
      "path": "pages/goal-detail/index",
      "style": { "navigationBarTitleText": "目标详情", "navigationStyle": "custom" }
    },
    {
      "path": "pages/checkin/index",
      "style": { "navigationBarTitleText": "发布打卡", "navigationStyle": "custom" }
    },
    {
      "path": "pages/square/index",
      "style": { "navigationBarTitleText": "广场", "navigationStyle": "custom" }
    },
    {
      "path": "pages/post-detail/index",
      "style": { "navigationBarTitleText": "动态详情", "navigationStyle": "custom" }
    },
    {
      "path": "pages/profile/index",
      "style": { "navigationBarTitleText": "我的", "navigationStyle": "custom" }
    },
    {
      "path": "pages/profile-edit/index",
      "style": { "navigationBarTitleText": "编辑资料", "navigationStyle": "custom" }
    }
  ],
  "globalStyle": {
    "navigationBarTextStyle": "black",
    "navigationBarTitleText": "每日打卡",
    "backgroundColor": "#faf9f6",
    "backgroundTextStyle": "light"
  },
  "easycom": {
    "autoscan": true,
    "custom": {
      "^wd-(.*)": "wot-design-uni/components/wd-$1/wd-$1.vue"
    }
  }
}
```

- [ ] **Step 9: Create skeleton App.vue**

```vue
<script setup lang="ts">
import { computed } from 'vue'

// TabBar 只在 5 个主 Tab 页显示
const tabBarPages = ['pages/home/index', 'pages/goals/index', 'pages/checkin/index', 'pages/square/index', 'pages/profile/index']
const currentRoute = computed(() => {
  const pages = getCurrentPages()
  return pages.length > 0 ? pages[pages.length - 1].route : ''
})
const showTabbar = computed(() => tabBarPages.includes(currentRoute.value))

// Navbar 在登录/编辑资料/详情页隐藏
const hideNavbarPages = ['pages/login/index', 'pages/profile-edit/index', 'pages/goal-detail/index', 'pages/post-detail/index']
const showNavbar = computed(() => !hideNavbarPages.includes(currentRoute.value))
</script>

<template>
  <view class="min-h-screen bg-surface">
    <AppNavbar v-if="showNavbar" />
    <view :class="showTabbar ? 'pb-24' : ''">
      <router-view />
    </view>
    <AppTabbar v-if="showTabbar" />
  </view>
</template>
```

- [ ] **Step 10: Commit**

```bash
cd timetrack-miniapp && git add -A && git commit -m "feat: project scaffolding — uni-app + Wot Design Uni + UnoCSS + Pinia"
```

---

### Task 2: Types + Storage Utility + Mock Data

**Files:**
- Create: `timetrack-miniapp/src/mock/types.ts`
- Create: `timetrack-miniapp/src/utils/storage.ts`
- Create: `timetrack-miniapp/src/mock/user.ts`
- Create: `timetrack-miniapp/src/mock/goals.ts`
- Create: `timetrack-miniapp/src/mock/checkins.ts`
- Create: `timetrack-miniapp/src/mock/posts.ts`

**Interfaces:**
- Consumes: (none)
- Produces: `Goal`, `CheckinRecord`, `Post`, `User`, `UserStats` types; `storage` utility (get/set/remove); mock data arrays exported as constants

- [ ] **Step 1: Create src/mock/types.ts**

```ts
// ===== 目标 =====
export type GoalStatus = 'active' | 'completed' | 'paused'
export type GoalFrequency = 'daily' | 'weekday' | 'custom'

export interface Goal {
  id: string
  name: string
  icon: string           // Material icon name, e.g. 'menu_book'
  color: string          // CSS color value for icon background
  streak: number         // current check-in streak (days)
  totalCount: number     // total check-in count
  progress: number       // 0-100 percentage
  status: GoalStatus
  frequency: GoalFrequency
  createdAt: string      // ISO date string
}

// ===== 打卡记录 =====
export type Mood = 'happy' | 'calm' | 'neutral' | 'tired' | 'sad'

export interface CheckinRecord {
  id: string
  goalId: string | null  // null = standalone check-in
  date: string           // YYYY-MM-DD
  mood: Mood
  content: string
  images: string[]       // file paths or URLs
  isPublic: boolean
  tags: string[]
  reminder: string | null
  createdAt: string      // ISO datetime
}

// ===== 广场动态 =====
export interface Post {
  id: string
  author: {
    nickname: string
    avatar: string
  }
  content: string
  mood: Mood
  tags: string[]
  image: string | null
  likes: number
  hasLiked: boolean
  comments: number
  createdAt: string
}

// ===== 用户 =====
export type Gender = 'male' | 'female' | 'secret'

export interface User {
  id: string
  nickname: string
  email: string
  avatar: string
  gender: Gender
  bio: string
  birthday: string       // YYYY-MM-DD
  city: string
  streak: number         // continuous check-in days
  createdAt: string
}

export interface UserStats {
  totalCheckins: number
  monthlyRate: number    // 0-100
  activeGoals: number
  maxStreak: number
  medals: number
  totalLikes: number
}

// ===== 日历 ====``
export interface CalendarDay {
  date: number
  isChecked: boolean
  isToday: boolean
}
```

- [ ] **Step 2: Create src/utils/storage.ts**

```ts
export const storage = {
  get<T>(key: string): T | null {
    try {
      const raw = uni.getStorageSync(key)
      return raw ? (JSON.parse(raw) as T) : null
    } catch {
      return null
    }
  },

  set(key: string, value: unknown): void {
    try {
      uni.setStorageSync(key, JSON.stringify(value))
    } catch {
      // silently fail on storage full
    }
  },

  remove(key: string): void {
    try {
      uni.removeStorageSync(key)
    } catch {
      // silently fail
    }
  },
}
```

- [ ] **Step 3: Create src/mock/user.ts**

```ts
import type { User, UserStats } from './types'

export const mockUser: User = {
  id: 'MINIMAL_8821',
  nickname: '极简肝帝',
  email: 'hello@example.com',
  avatar: '',
  gender: 'female',
  bio: '保持呼吸，慢一点也没关系。',
  birthday: '1998-05-20',
  city: '杭州市',
  streak: 46,
  createdAt: '2026-01-15T08:00:00.000Z',
}

export const mockUserStats: UserStats = {
  totalCheckins: 158,
  monthlyRate: 92,
  activeGoals: 4,
  maxStreak: 52,
  medals: 12,
  totalLikes: 286,
}
```

- [ ] **Step 4: Create src/mock/goals.ts**

```ts
import type { Goal } from './types'

export const mockGoals: Goal[] = [
  {
    id: 'g1',
    name: '每日早起阅读',
    icon: 'menu_book',
    color: '#66BB6A',
    streak: 21,
    totalCount: 42,
    progress: 70,
    status: 'active',
    frequency: 'daily',
    createdAt: '2026-01-20T08:00:00.000Z',
  },
  {
    id: 'g2',
    name: '晨间健身',
    icon: 'fitness_center',
    color: '#58cafe',
    streak: 5,
    totalCount: 15,
    progress: 40,
    status: 'active',
    frequency: 'weekday',
    createdAt: '2026-02-10T08:00:00.000Z',
  },
  {
    id: 'g3',
    name: '23:00 前早睡',
    icon: 'bed',
    color: '#E65100',
    streak: 14,
    totalCount: 28,
    progress: 90,
    status: 'active',
    frequency: 'daily',
    createdAt: '2026-01-25T08:00:00.000Z',
  },
  {
    id: 'g4',
    name: '学习西班牙语',
    icon: 'language',
    color: '#4A148C',
    streak: 2,
    totalCount: 10,
    progress: 23,
    status: 'active',
    frequency: 'custom',
    createdAt: '2026-03-01T08:00:00.000Z',
  },
]
```

- [ ] **Step 5: Create src/mock/checkins.ts**

```ts
import type { CheckinRecord } from './types'

// Generate check-in records for June 2026 (days 1-19)
function generateJuneCheckins(): CheckinRecord[] {
  const records: CheckinRecord[] = []
  const moods: CheckinRecord['mood'][] = ['happy', 'calm', 'neutral', 'tired', 'sad']
  const contents = [
    '今天读完了《原子习惯》第一章，受益匪浅。',
    '完成晨跑 5 公里！感觉很好。',
    '按时早睡的一天，精神不错。',
    '学习了一小时西语，坚持！',
    '今天有点疲惫，但完成了基础打卡。',
  ]

  for (let day = 1; day <= 19; day++) {
    const dateStr = `2026-06-${String(day).padStart(2, '0')}`
    records.push({
      id: `c${day}`,
      goalId: day % 2 === 0 ? 'g1' : 'g3',
      date: dateStr,
      mood: moods[day % moods.length],
      content: contents[day % contents.length],
      images: [],
      isPublic: true,
      tags: [day % 2 === 0 ? '#每日晨读' : '#极简生活'],
      reminder: null,
      createdAt: `${dateStr}T08:00:00.000Z`,
    })
  }
  return records
}

export const mockCheckins: CheckinRecord[] = generateJuneCheckins()
```

- [ ] **Step 6: Create src/mock/posts.ts**

```ts
import type { Post } from './types'

export const mockPosts: Post[] = [
  {
    id: 'p1',
    author: { nickname: '晨光读书人', avatar: '' },
    content: '今天读完了《原子习惯》的第一章，受益匪浅。微小的改变日积月累，终将带来质的飞跃。大家早上都在读什么书呢？',
    mood: 'happy',
    tags: ['#每日晨读'],
    image: '',
    likes: 128,
    hasLiked: false,
    comments: 34,
    createdAt: '2026-06-20T07:30:00.000Z',
  },
  {
    id: 'p2',
    author: { nickname: '健身小达人', avatar: '' },
    content: '完成 5 公里晨跑！出汗的感觉真好，不仅锻炼了身体，整个人也精神焕发。',
    mood: 'calm',
    tags: ['#运动健身'],
    image: '',
    likes: 256,
    hasLiked: true,
    comments: 42,
    createdAt: '2026-06-20T06:00:00.000Z',
  },
  {
    id: 'p3',
    author: { nickname: '温和小日常', avatar: '' },
    content: '今日冥想十分钟，整个世界都安静下来了。',
    mood: 'calm',
    tags: ['#冥想时刻'],
    image: '',
    likes: 89,
    hasLiked: false,
    comments: 12,
    createdAt: '2026-06-19T22:00:00.000Z',
  },
  {
    id: 'p4',
    author: { nickname: '轻食主义者', avatar: '' },
    content: '今天自制了一份轻食沙拉，健康又美味！🥗',
    mood: 'happy',
    tags: ['#健康饮食'],
    image: '',
    likes: 156,
    hasLiked: false,
    comments: 28,
    createdAt: '2026-06-19T12:30:00.000Z',
  },
]
```

- [ ] **Step 7: Commit**

```bash
git add -A && git commit -m "feat: add types, storage utility, and mock data"
```

---

### Task 3: API Request Wrapper + Services Layer

**Files:**
- Create: `timetrack-miniapp/src/api/index.ts`
- Create: `timetrack-miniapp/src/services/userService.ts`
- Create: `timetrack-miniapp/src/services/goalService.ts`
- Create: `timetrack-miniapp/src/services/checkinService.ts`
- Create: `timetrack-miniapp/src/services/postService.ts`

**Interfaces:**
- Consumes: `mock/types.ts` (types), `mock/user.ts`, `mock/goals.ts`, `mock/checkins.ts`, `mock/posts.ts` (data)
- Produces: `request<T>(config)` → Promise<T>; service functions: `fetchUser()`, `fetchGoals()`, `createGoal(params)`, `fetchCheckins()`, `publishCheckin(params)`, `fetchPosts()`, `toggleLike(postId)`

- [ ] **Step 1: Create src/api/index.ts**

```ts
import { storage } from '@/utils/storage'

const BASE_URL = ''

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

- [ ] **Step 2: Create src/services/userService.ts**

```ts
import { mockUser, mockUserStats } from '@/mock/user'
import type { User, UserStats } from '@/mock/types'

export function fetchUser(): Promise<User> {
  return Promise.resolve({ ...mockUser })
}

export function fetchUserStats(): Promise<UserStats> {
  return Promise.resolve({ ...mockUserStats })
}

export function updateUser(data: Partial<User>): Promise<User> {
  const updated = { ...mockUser, ...data }
  return Promise.resolve(updated)
}

export function login(email: string, code: string): Promise<{ token: string; user: User }> {
  // Mock login — always succeed with demo token
  return Promise.resolve({
    token: 'mock_token_demo_2026',
    user: { ...mockUser, email },
  })
}
```

- [ ] **Step 3: Create src/services/goalService.ts**

```ts
import { mockGoals } from '@/mock/goals'
import type { Goal, GoalStatus } from '@/mock/types'

export function fetchGoals(params?: { status?: GoalStatus }): Promise<Goal[]> {
  const result = params?.status
    ? mockGoals.filter(g => g.status === params.status)
    : [...mockGoals]
  return Promise.resolve(result)
}

export function createGoal(data: Omit<Goal, 'id' | 'streak' | 'totalCount' | 'progress' | 'createdAt'>): Promise<Goal> {
  const newGoal: Goal = {
    ...data,
    id: `g${Date.now()}`,
    streak: 0,
    totalCount: 0,
    progress: 0,
    createdAt: new Date().toISOString(),
  }
  mockGoals.unshift(newGoal)
  return Promise.resolve(newGoal)
}

export function checkinGoal(goalId: string): Promise<Goal> {
  const goal = mockGoals.find(g => g.id === goalId)
  if (!goal) return Promise.reject(new Error('Goal not found'))
  goal.streak += 1
  goal.totalCount += 1
  goal.progress = Math.min(100, Math.round((goal.totalCount / 30) * 100))
  return Promise.resolve({ ...goal })
}
```

- [ ] **Step 4: Create src/services/checkinService.ts**

```ts
import { mockCheckins } from '@/mock/checkins'
import type { CheckinRecord, Mood } from '@/mock/types'

export function fetchMonthlyCheckins(year: number, month: number): Promise<CheckinRecord[]> {
  const prefix = `${year}-${String(month).padStart(2, '0')}`
  const records = mockCheckins.filter(r => r.date.startsWith(prefix))
  return Promise.resolve(records)
}

export function publishCheckin(data: {
  goalId?: string
  mood: Mood
  content: string
  images: string[]
  isPublic: boolean
  tags: string[]
  reminder?: string
}): Promise<CheckinRecord> {
  const record: CheckinRecord = {
    id: `c${Date.now()}`,
    goalId: data.goalId || null,
    date: new Date().toISOString().slice(0, 10),
    mood: data.mood,
    content: data.content,
    images: data.images,
    isPublic: data.isPublic,
    tags: data.tags,
    reminder: data.reminder || null,
    createdAt: new Date().toISOString(),
  }
  mockCheckins.unshift(record)
  return Promise.resolve(record)
}
```

- [ ] **Step 5: Create src/services/postService.ts**

```ts
import { mockPosts } from '@/mock/posts'
import type { Post } from '@/mock/types'

export function fetchPosts(topic?: string): Promise<Post[]> {
  const result = topic
    ? mockPosts.filter(p => p.tags.includes(topic))
    : [...mockPosts]
  return Promise.resolve(result)
}

export function toggleLike(postId: string): Promise<Post> {
  const post = mockPosts.find(p => p.id === postId)
  if (!post) return Promise.reject(new Error('Post not found'))
  post.hasLiked = !post.hasLiked
  post.likes += post.hasLiked ? 1 : -1
  return Promise.resolve({ ...post })
}
```

- [ ] **Step 6: Commit**

```bash
git add -A && git commit -m "feat: add API request wrapper and services layer"
```

---

### Task 4: Pinia Stores

**Files:**
- Create: `timetrack-miniapp/src/stores/user.ts`
- Create: `timetrack-miniapp/src/stores/goal.ts`
- Create: `timetrack-miniapp/src/stores/checkin.ts`
- Create: `timetrack-miniapp/src/stores/post.ts`

**Interfaces:**
- Consumes: services (userService, goalService, checkinService, postService), storage utility, types
- Produces: `useUserStore()` with `currentUser`, `stats`, `token`, `isLoggedIn`, `login()`, `logout()`, `fetchProfile()`, `updateProfile()`; `useGoalStore()` with `goals`, `activeTab`, `fetchGoals()`, `createGoal()`, `checkin()`; `useCheckinStore()` with `currentMonthRecords`, `fetchMonth()`, `publish()`; `usePostStore()` with `posts`, `currentPost`, `fetchList()`, `fetchDetail()`, `toggleLike()`

- [ ] **Step 1: Create src/stores/user.ts**

```ts
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { User, UserStats } from '@/mock/types'
import { login as loginService, fetchUser, fetchUserStats, updateUser } from '@/services/userService'
import { storage } from '@/utils/storage'

export const useUserStore = defineStore('user', () => {
  const token = ref<string | null>(storage.get<string>('token'))
  const currentUser = ref<User | null>(storage.get<User>('user'))
  const stats = ref<UserStats | null>(null)

  const isLoggedIn = computed(() => !!token.value)

  async function login(email: string, code: string) {
    const result = await loginService(email, code)
    token.value = result.token
    currentUser.value = result.user
    storage.set('token', result.token)
    storage.set('user', result.user)
  }

  async function fetchProfile() {
    const [user, userStats] = await Promise.all([fetchUser(), fetchUserStats()])
    currentUser.value = user
    stats.value = userStats
    storage.set('user', user)
  }

  async function updateProfile(data: Partial<User>) {
    const updated = await updateUser(data)
    currentUser.value = updated
    storage.set('user', updated)
  }

  function logout() {
    token.value = null
    currentUser.value = null
    stats.value = null
    storage.remove('token')
    storage.remove('user')
  }

  return { token, currentUser, stats, isLoggedIn, login, fetchProfile, updateProfile, logout }
})
```

- [ ] **Step 2: Create src/stores/goal.ts**

```ts
import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { Goal, GoalStatus } from '@/mock/types'
import { fetchGoals, createGoal as createGoalService, checkinGoal } from '@/services/goalService'

export const useGoalStore = defineStore('goal', () => {
  const goals = ref<Goal[]>([])
  const activeTab = ref<GoalStatus>('active')

  async function fetchAll() {
    goals.value = await fetchGoals()
  }

  const activeGoals = computed(() => goals.value.filter(g => g.status === 'active'))

  async function createGoal(data: Omit<Goal, 'id' | 'streak' | 'totalCount' | 'progress' | 'createdAt'>) {
    const newGoal = await createGoalService(data)
    goals.value.unshift(newGoal)
  }

  async function checkin(goalId: string) {
    const updated = await checkinGoal(goalId)
    const idx = goals.value.findIndex(g => g.id === goalId)
    if (idx !== -1) goals.value[idx] = updated
  }

  return { goals, activeTab, fetchAll, activeGoals, createGoal, checkin }
})
```

- [ ] **Step 3: Create src/stores/checkin.ts**

```ts
import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { CheckinRecord, Mood } from '@/mock/types'
import { fetchMonthlyCheckins, publishCheckin } from '@/services/checkinService'

export const useCheckinStore = defineStore('checkin', () => {
  const currentMonthRecords = ref<CheckinRecord[]>([])

  async function fetchMonth(year: number, month: number) {
    currentMonthRecords.value = await fetchMonthlyCheckins(year, month)
  }

  async function publish(data: {
    goalId?: string
    mood: Mood
    content: string
    images: string[]
    isPublic: boolean
    tags: string[]
    reminder?: string
  }) {
    const record = await publishCheckin(data)
    currentMonthRecords.value.unshift(record)
    return record
  }

  return { currentMonthRecords, fetchMonth, publish }
})
```

- [ ] **Step 4: Create src/stores/post.ts**

```ts
import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { Post } from '@/mock/types'
import { fetchPosts, toggleLike as toggleLikeService } from '@/services/postService'

export const usePostStore = defineStore('post', () => {
  const posts = ref<Post[]>([])
  const currentPost = ref<Post | null>(null)

  async function fetchList(topic?: string) {
    posts.value = await fetchPosts(topic)
  }

  function setCurrentPost(postId: string) {
    currentPost.value = posts.value.find(p => p.id === postId) || null
  }

  async function toggleLike(postId: string) {
    const updated = await toggleLikeService(postId)
    const idx = posts.value.findIndex(p => p.id === postId)
    if (idx !== -1) posts.value[idx] = updated
    if (currentPost.value?.id === postId) currentPost.value = updated
  }

  return { posts, currentPost, fetchList, setCurrentPost, toggleLike }
})
```

- [ ] **Step 5: Commit**

```bash
git add -A && git commit -m "feat: add Pinia stores for user, goal, checkin, and post"
```

---

### Task 5: Composables

**Files:**
- Create: `timetrack-miniapp/src/composables/useCalendar.ts`
- Create: `timetrack-miniapp/src/composables/useStats.ts`
- Create: `timetrack-miniapp/src/composables/useCountdown.ts`
- Create: `timetrack-miniapp/src/composables/useHomeDashboard.ts`
- Create: `timetrack-miniapp/src/composables/useProfileDashboard.ts`

**Interfaces:**
- Consumes: stores (`useUserStore`, `useGoalStore`, `useCheckinStore`, `usePostStore`), types
- Produces: `useHomeDashboard()` → `{ user, todayTasks, calendarData, stats }`; `useProfileDashboard()` → `{ profile, growthData }`; `useCalendar(year, month)` → `{ days, prevMonth, nextMonth }`; `useStats()` → computed stats; `useCountdown(max)` → `{ text, remaining, update }`

- [ ] **Step 1: Create src/composables/useCalendar.ts**

```ts
import { computed, ref } from 'vue'
import type { CalendarDay } from '@/mock/types'

export function useCalendar(initialYear?: number, initialMonth?: number) {
  const now = new Date()
  const year = ref(initialYear ?? now.getFullYear())
  const month = ref(initialMonth ?? now.getMonth() + 1) // 1-based

  const title = computed(() => `${year.value}年${month.value}月`)

  function prevMonth() {
    if (month.value === 1) { year.value--; month.value = 12 }
    else { month.value-- }
  }

  function nextMonth() {
    if (month.value === 12) { year.value++; month.value = 1 }
    else { month.value++ }
  }

  function generateDays(checkedDates: string[]): CalendarDay[] {
    const firstDay = new Date(year.value, month.value - 1, 1).getDay()
    const daysInMonth = new Date(year.value, month.value, 0).getDate()
    const startOffset = firstDay === 0 ? 6 : firstDay - 1 // Monday start

    const days: CalendarDay[] = []
    for (let i = 0; i < startOffset; i++) days.push({ date: 0, isChecked: false, isToday: false })

    const today = new Date()
    for (let d = 1; d <= daysInMonth; d++) {
      const dateStr = `${year.value}-${String(month.value).padStart(2, '0')}-${String(d).padStart(2, '0')}`
      days.push({
        date: d,
        isChecked: checkedDates.includes(dateStr),
        isToday: year.value === today.getFullYear() && month.value === today.getMonth() + 1 && d === today.getDate(),
      })
    }
    return days
  }

  return { year, month, title, prevMonth, nextMonth, generateDays }
}
```

- [ ] **Step 2: Create src/composables/useStats.ts**

```ts
import { computed, ref } from 'vue'
import type { CheckinRecord } from '@/mock/types'

export function useStats() {
  const mode = ref<'day' | 'month'>('month')

  const statStreak = computed(() => 12)
  const statTotal = computed(() => mode.value === 'month' ? 18 : 2)
  const statTotalLabel = computed(() => mode.value === 'month' ? '本月打卡 (次)' : '今日完成 (项)')
  const statRate = computed(() => mode.value === 'month' ? '92%' : '50%')
  const statMaxStreak = computed(() => 28)

  function toggleMode() {
    mode.value = mode.value === 'month' ? 'day' : 'month'
  }

  return { mode, statStreak, statTotal, statTotalLabel, statRate, statMaxStreak, toggleMode }
}
```

- [ ] **Step 3: Create src/composables/useCountdown.ts**

```ts
import { ref, computed } from 'vue'

export function useCountdown(max: number) {
  const text = ref('')

  const remaining = computed(() => max - text.value.length)
  const isOverLimit = computed(() => text.value.length > max)

  function update(value: string) {
    text.value = value.length > max ? value.slice(0, max) : value
  }

  return { text, remaining, isOverLimit, update }
}
```

- [ ] **Step 4: Create src/composables/useHomeDashboard.ts**

```ts
import { useUserStore } from '@/stores/user'
import { useGoalStore } from '@/stores/goal'
import { useCheckinStore } from '@/stores/checkin'

export function useHomeDashboard() {
  const userStore = useUserStore()
  const goalStore = useGoalStore()
  const checkinStore = useCheckinStore()

  return {
    user: userStore.currentUser,
    todayTasks: goalStore.activeGoals,
    calendarRecords: checkinStore.currentMonthRecords,
    fetchAll: async () => {
      await Promise.all([
        userStore.fetchProfile(),
        goalStore.fetchAll(),
        checkinStore.fetchMonth(2026, 6),
      ])
    },
  }
}
```

- [ ] **Step 5: Create src/composables/useProfileDashboard.ts**

```ts
import { useUserStore } from '@/stores/user'
import { useGoalStore } from '@/stores/goal'
import { useCheckinStore } from '@/stores/checkin'
import { usePostStore } from '@/stores/post'

export function useProfileDashboard() {
  const userStore = useUserStore()
  const goalStore = useGoalStore()
  const checkinStore = useCheckinStore()
  const postStore = usePostStore()

  return {
    profile: userStore.currentUser,
    stats: userStore.stats,
    fetchAll: async () => {
      await Promise.all([
        userStore.fetchProfile(),
        goalStore.fetchAll(),
      ])
    },
  }
}
```

- [ ] **Step 6: Commit**

```bash
git add -A && git commit -m "feat: add composables — useCalendar, useStats, useCountdown, useHomeDashboard, useProfileDashboard"
```

---

### Task 6: UnoCSS Config + Layout Components

**Files:**
- Create: `timetrack-miniapp/uno.config.ts`
- Create: `timetrack-miniapp/src/components/layout/AppNavbar.vue`
- Create: `timetrack-miniapp/src/components/layout/AppTabbar.vue`

**Interfaces:**
- Consumes: (none)
- Produces: UnoCSS config with Design Token colors/shortcuts/fonts/borderRadius; `AppNavbar` showing title + optional back button; `AppTabbar` with 5 tabs (home/target/checkin-fab/explore/person)

- [ ] **Step 1: Create uno.config.ts**

```ts
import { defineConfig, presetUno } from 'unocss'
import presetUni from '@unocss/preset-uni'

export default defineConfig({
  presets: [presetUno(), presetUni()],
  theme: {
    colors: {
      primary: '#126d27',
      'primary-container': '#66bb6a',
      'active-green': '#66BB6A',
      secondary: '#006688',
      'secondary-container': '#58cafe',
      tertiary: '#9d3b63',
      'tertiary-container': '#f884ae',
      'soft-mint': '#E8F5E9',
      'pale-azure': '#E1F5FE',
      'milk-white': '#FAF9F6',
      surface: '#faf9f6',
      'surface-lowest': '#ffffff',
      'text-main': '#1a1c1a',
      'text-muted': '#7F8C8D',
      'outline-variant': '#bfcaba',
      error: '#ba1a1a',
      'error-container': '#ffdad6',
    },
    borderRadius: {
      DEFAULT: '1rem',
      lg: '2rem',
      xl: '3rem',
      full: '9999px',
    },
    fontSize: {
      'display-lg': ['28px', { lineHeight: '36px', fontWeight: '700' }],
      'headline-md': ['24px', { lineHeight: '32px', fontWeight: '600' }],
      'title-lg': ['20px', { lineHeight: '28px', fontWeight: '600' }],
      'body-lg': ['16px', { lineHeight: '24px', fontWeight: '400' }],
      'body-md': ['14px', { lineHeight: '22px', fontWeight: '400' }],
      'label-sm': ['12px', { lineHeight: '16px', fontWeight: '500' }],
    },
  },
  shortcuts: {
    'card': 'bg-surface-lowest rounded-DEFAULT shadow-[0_8px_30px_rgba(0,0,0,0.04)]',
    'nav-glass': 'bg-[rgba(250,249,246,0.85)]',
    'btn-primary': 'bg-gradient-to-r from-active-green to-primary-container text-white rounded-full font-title-lg shadow-[0_4px_15px_rgba(102,187,106,0.3)]',
    'btn-fab': 'bg-gradient-to-tr from-active-green to-primary-container text-white rounded-full shadow-lg',
    'tag-chip': 'px-sm py-xs rounded-full font-label-sm',
    'input-field': 'bg-surface rounded-DEFAULT border border-outline-variant/40 py-sm px-md font-body-lg',
  },
})
```

- [ ] **Step 2: Create src/components/layout/AppNavbar.vue**

```vue
<script setup lang="ts">
interface Props {
  title?: string
  showBack?: boolean
}
withDefaults(defineProps<Props>(), {
  title: '每日打卡',
  showBack: false,
})

const emit = defineEmits<{ back: [] }>()

function goBack() {
  emit('back')
  uni.navigateBack()
}
</script>

<template>
  <view class="nav-glass sticky top-0 z-40 flex items-center justify-between px-safe py-md">
    <view class="w-10 h-10 flex items-center justify-center">
      <wd-icon v-if="showBack" name="arrow-left" size="24px" @click="goBack" />
    </view>
    <text class="font-headline-md text-primary">{{ title }}</text>
    <view class="w-10 h-10 flex items-center justify-center">
      <slot name="right" />
    </view>
  </view>
</template>
```

- [ ] **Step 3: Create src/components/layout/AppTabbar.vue**

```vue
<script setup lang="ts">
const tabs = [
  { key: 'home', label: '首页', icon: 'home', path: '/pages/home/index' },
  { key: 'goals', label: '目标', icon: 'target', path: '/pages/goals/index' },
  { key: 'checkin', label: '', icon: '', path: '/pages/checkin/index' },
  { key: 'square', label: '广场', icon: 'explore', path: '/pages/square/index' },
  { key: 'profile', label: '我的', icon: 'person', path: '/pages/profile/index' },
]

function switchTab(path: string) {
  uni.switchTab({ url: path })
}
</script>

<template>
  <view class="nav-glass fixed bottom-0 left-0 w-full z-50 flex justify-around items-center px-md pb-safe pt-xs rounded-t-lg">
    <template v-for="tab in tabs" :key="tab.key">
      <!-- Center FAB Button -->
      <view
        v-if="tab.key === 'checkin'"
        class="relative -top-6"
        @click="switchTab(tab.path)"
      >
        <view class="btn-fab w-14 h-14 flex items-center justify-center">
          <wd-icon name="add" size="32px" color="#fff" />
        </view>
      </view>
      <!-- Normal Tabs -->
      <view
        v-else
        class="flex flex-col items-center justify-center px-3 py-1"
        @click="switchTab(tab.path)"
      >
        <wd-icon :name="tab.icon" size="24px" color="#7F8C8D" />
        <text class="font-label-sm text-text-muted mt-1">{{ tab.label }}</text>
      </view>
    </template>
  </view>
</template>
```

- [ ] **Step 4: Commit**

```bash
git add -A && git commit -m "feat: add UnoCSS config (Design Token) and layout components (AppNavbar, AppTabbar)"
```

---

### Task 7: Login Page

**Files:**
- Create: `timetrack-miniapp/src/pages/login/index.vue`

**Interfaces:**
- Consumes: `useUserStore` (login action), `wd-input`, `wd-button`, `wd-icon`, `wd-toast`
- Produces: Full login page — brand logo, email input, verification code input with "获取验证码" button, 微信一键登录 button, 免登录体验 link, user agreement checkbox

- [ ] **Step 1: Create src/pages/login/index.vue**

```vue
<script setup lang="ts">
import { ref } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const email = ref('')
const code = ref('')
const agreed = ref(false)
const counting = ref(false)
const countdown = ref(0)

function getCode() {
  if (!email.value) {
    uni.showToast({ title: '请输入邮箱', icon: 'none' })
    return
  }
  counting.value = true
  countdown.value = 60
  uni.showToast({ title: '验证码已发送', icon: 'success' })
  const timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(timer)
      counting.value = false
    }
  }, 1000)
}

async function handleLogin() {
  if (!email.value || !code.value) {
    uni.showToast({ title: '请填写完整信息', icon: 'none' })
    return
  }
  if (!agreed.value) {
    uni.showToast({ title: '请先同意用户协议', icon: 'none' })
    return
  }
  try {
    await userStore.login(email.value, code.value)
    uni.switchTab({ url: '/pages/home/index' })
  } catch {
    uni.showToast({ title: '登录失败', icon: 'error' })
  }
}

function quickExperience() {
  uni.switchTab({ url: '/pages/home/index' })
}
</script>

<template>
  <view class="min-h-screen bg-milk-white flex flex-col justify-center items-center px-safe py-xl relative overflow-hidden">
    <!-- Brand -->
    <view class="flex flex-col items-center mb-xl">
      <view class="w-20 h-20 bg-surface-lowest/80 rounded-lg flex items-center justify-center shadow-sm mb-md">
        <wd-icon name="flower" size="40px" color="#126d27" />
      </view>
      <text class="font-display-lg text-primary tracking-tight">每日打卡</text>
      <text class="font-body-md text-text-muted mt-xs">在平静中记录每一个进步</text>
    </view>

    <!-- Login Card -->
    <view class="w-full max-w-[340px] bg-surface-lowest/70 rounded-lg p-lg shadow-[0_20px_40px_-15px_rgba(0,0,0,0.05)]">
      <!-- Email -->
      <view class="mb-md">
        <text class="font-label-sm text-text-muted ml-xs mb-xs block">邮箱账号</text>
        <view class="input-field">
          <wd-input v-model="email" placeholder="输入您的邮箱" border="" clearable />
        </view>
      </view>

      <!-- Code -->
      <view class="mb-lg">
        <text class="font-label-sm text-text-muted ml-xs mb-xs block">验证码</text>
        <view class="input-field flex items-center">
          <wd-input v-model="code" placeholder="6位验证码" border="" maxlength="6" />
          <wd-button
            size="small"
            type="primary"
            :disabled="counting"
            @click="getCode"
          >
            {{ counting ? `${countdown}s` : '获取验证码' }}
          </wd-button>
        </view>
      </view>

      <!-- Submit -->
      <wd-button block type="primary" size="large" @click="handleLogin" round>
        进入空间
      </wd-button>

      <!-- Divider -->
      <view class="flex items-center gap-sm my-lg opacity-60">
        <view class="h-[1px] flex-1 bg-outline-variant" />
        <text class="font-label-sm text-text-muted">或</text>
        <view class="h-[1px] flex-1 bg-outline-variant" />
      </view>

      <!-- WeChat Login -->
      <wd-button block type="success" size="large" round>
        <wd-icon name="chat" size="20px" color="#fff" />
        <text class="ml-sm">微信一键登录</text>
      </wd-button>

      <!-- Quick Experience -->
      <view class="mt-lg flex justify-center">
        <text class="font-body-md text-primary opacity-80" @click="quickExperience">
          免登录体验
        </text>
      </view>
    </view>

    <!-- Agreement -->
    <view class="mt-xl flex items-center gap-xs">
      <wd-icon :name="agreed ? 'check' : ''" size="16px" @click="agreed = !agreed" />
      <text class="font-label-sm text-text-muted">
        我已阅读并同意
        <text class="text-primary">《用户协议》</text>与<text class="text-primary">《隐私政策》</text>
      </text>
    </view>
  </view>
</template>
```

- [ ] **Step 2: Commit**

```bash
git add -A && git commit -m "feat: add login page with email code + WeChat + quick experience"
```

---

### Task 8: Home Page + Components

**Files:**
- Create: `timetrack-miniapp/src/components/home/WelcomeHeader.vue`
- Create: `timetrack-miniapp/src/components/home/CalendarView.vue`
- Create: `timetrack-miniapp/src/components/home/StatsGrid.vue`
- Create: `timetrack-miniapp/src/components/home/TodoTaskItem.vue`
- Create: `timetrack-miniapp/src/pages/home/index.vue`

**Interfaces:**
- Consumes: `useHomeDashboard` (user, todayTasks, calendarRecords, fetchAll), `useCalendar` (generateDays), `useStats`, `useGoalStore` (checkin), Wot components
- Produces: Complete home page with welcome header, calendar, stats grid, today's tasks

- [ ] **Step 1: Create src/components/home/WelcomeHeader.vue**

```vue
<script setup lang="ts">
import type { User } from '@/mock/types'

const props = defineProps<{ user: User | null }>()
</script>

<template>
  <view class="flex items-center gap-sm">
    <wd-avatar :src="user?.avatar" size="40px" />
    <text class="font-display-lg text-primary">{{ user?.nickname || '加油' }}</text>
    <view class="ml-auto">
      <wd-badge :value="3">
        <wd-icon name="notification" size="24px" />
      </wd-badge>
    </view>
  </view>
</template>
```

- [ ] **Step 2: Create src/components/home/CalendarView.vue**

```vue
<script setup lang="ts">
import { computed } from 'vue'
import { useCalendar } from '@/composables/useCalendar'
import type { CheckinRecord } from '@/mock/types'

const props = defineProps<{ records: CheckinRecord[] }>()

const { year, month, title, prevMonth, nextMonth, generateDays } = useCalendar(2026, 6)

const checkedDates = computed(() => props.records.map(r => r.date))
const days = computed(() => generateDays(checkedDates.value))
const weekHeaders = ['一', '二', '三', '四', '五', '六', '日']
</script>

<template>
  <view class="card p-md">
    <view class="flex items-center justify-between mb-md">
      <view class="flex items-center gap-2">
        <wd-icon name="arrow-left" size="20px" @click="prevMonth" />
        <text class="font-title-lg text-text-main">{{ title }}</text>
        <wd-icon name="arrow-right" size="20px" @click="nextMonth" />
      </view>
    </view>

    <view class="grid grid-cols-7 gap-xs text-center mb-2">
      <text v-for="h in weekHeaders" :key="h" class="font-label-sm text-text-muted">{{ h }}</text>
    </view>

    <view class="grid grid-cols-7 gap-xs text-center">
      <view v-for="(d, i) in days" :key="i" class="py-1">
        <view
          v-if="d.date > 0"
          class="w-8 h-8 rounded-full flex items-center justify-center mx-auto text-body-md"
          :class="{
            'bg-primary text-white shadow-md': d.isToday,
            'bg-soft-mint text-primary': d.isChecked && !d.isToday,
            'text-text-muted': !d.isToday && !d.isChecked,
          }"
        >
          {{ d.date }}
        </view>
      </view>
    </view>
  </view>
</template>
```

- [ ] **Step 3: Create src/components/home/StatsGrid.vue**

```vue
<script setup lang="ts">
import { useStats } from '@/composables/useStats'

const { mode, statStreak, statTotal, statTotalLabel, statRate, statMaxStreak, toggleMode } = useStats()
</script>

<template>
  <view>
    <view class="flex items-center justify-between mb-md">
      <text class="font-title-lg text-text-main">我的数据</text>
      <view class="flex bg-surface-container rounded-full p-1">
        <text
          class="px-4 py-1 rounded-full font-label-sm"
          :class="mode === 'day' ? 'bg-primary text-white' : 'text-text-muted'"
          @click="toggleMode"
        >日</text>
        <text
          class="px-4 py-1 rounded-full font-label-sm"
          :class="mode === 'month' ? 'bg-primary text-white' : 'text-text-muted'"
          @click="toggleMode"
        >月</text>
      </view>
    </view>

    <wd-grid :column="2" :gap="12">
      <view class="bg-soft-mint/50 rounded-DEFAULT p-md flex flex-col justify-between h-24">
        <text class="font-label-sm text-primary">连续打卡 (天)</text>
        <text class="font-display-lg text-primary">{{ statStreak }}</text>
      </view>
      <view class="bg-pale-azure/50 rounded-DEFAULT p-md flex flex-col justify-between h-24">
        <text class="font-label-sm text-secondary">{{ statTotalLabel }}</text>
        <text class="font-display-lg text-secondary">{{ statTotal }}</text>
      </view>
      <view class="bg-tertiary-fixed/50 rounded-DEFAULT p-md flex flex-col justify-between h-24">
        <text class="font-label-sm text-tertiary">目标完成率</text>
        <text class="font-display-lg text-tertiary">{{ statRate }}</text>
      </view>
      <view class="bg-surface-container-high/50 rounded-DEFAULT p-md flex flex-col justify-between h-24">
        <text class="font-label-sm text-text-muted">最长连续 (天)</text>
        <text class="font-display-lg text-text-main">{{ statMaxStreak }}</text>
      </view>
    </wd-grid>
  </view>
</template>
```

- [ ] **Step 4: Create src/components/home/TodoTaskItem.vue**

```vue
<script setup lang="ts">
import type { Goal } from '@/mock/types'
import { ref } from 'vue'

const props = defineProps<{ goal: Goal }>()
const emit = defineEmits<{ checkin: [goalId: string] }>()

const checked = ref(false)

function handleCheckin() {
  if (checked.value) return
  checked.value = true
  emit('checkin', props.goal.id)
}
</script>

<template>
  <view class="card p-md flex items-center justify-between">
    <view class="flex items-center gap-md">
      <view
        class="w-12 h-12 rounded-full flex items-center justify-center"
        :style="{ backgroundColor: goal.color + '20' }"
      >
        <wd-icon :name="goal.icon" size="24px" :color="goal.color" />
      </view>
      <view>
        <text class="font-body-lg text-text-main">{{ goal.name }}</text>
        <text class="font-label-sm text-text-muted mt-1">已坚持 {{ goal.streak }} 天</text>
      </view>
    </view>
    <wd-button
      size="small"
      :type="checked ? 'info' : 'primary'"
      round
      @click="handleCheckin"
    >
      {{ checked ? '已打卡' : '打卡' }}
    </wd-button>
  </view>
</template>
```

- [ ] **Step 5: Create src/pages/home/index.vue**

```vue
<script setup lang="ts">
import { onMounted } from 'vue'
import { useHomeDashboard } from '@/composables/useHomeDashboard'
import { useGoalStore } from '@/stores/goal'
import WelcomeHeader from '@/components/home/WelcomeHeader.vue'
import CalendarView from '@/components/home/CalendarView.vue'
import StatsGrid from '@/components/home/StatsGrid.vue'
import TodoTaskItem from '@/components/home/TodoTaskItem.vue'

const { user, todayTasks, calendarRecords, fetchAll } = useHomeDashboard()
const goalStore = useGoalStore()

onMounted(() => fetchAll())

function onCheckin(goalId: string) {
  goalStore.checkin(goalId)
  uni.showToast({ title: '打卡成功！', icon: 'success' })
}
</script>

<template>
  <view class="px-safe pt-md pb-24 max-w-[600px] mx-auto space-y-lg">
    <WelcomeHeader :user="user" />
    <CalendarView :records="calendarRecords" />
    <StatsGrid />

    <view>
      <text class="font-title-lg text-text-main mb-md block">今日目标</text>
      <view class="space-y-md">
        <TodoTaskItem
          v-for="goal in todayTasks"
          :key="goal.id"
          :goal="goal"
          @checkin="onCheckin"
        />
        <wd-status-tip
          v-if="todayTasks.length === 0"
          image="content"
          tip="暂无进行中的目标"
        />
      </view>
    </view>
  </view>
</template>
```

- [ ] **Step 6: Commit**

```bash
git add -A && git commit -m "feat: add home page with calendar, stats grid, and today's tasks"
```

---

### Task 9: Goals Page + Components

**Files:**
- Create: `timetrack-miniapp/src/components/goal/GoalCard.vue`
- Create: `timetrack-miniapp/src/components/goal/CreateGoalSheet.vue`
- Create: `timetrack-miniapp/src/pages/goals/index.vue`

**Interfaces:**
- Consumes: `useGoalStore` (goals, activeTab, fetchAll, createGoal), Wot wd-tabs, wd-card, wd-progress, wd-popup
- Produces: Goal list page with tabs (进行中/已完成/已暂停), goal cards, create goal bottom sheet

- [ ] **Step 1: Create src/components/goal/GoalCard.vue**

```vue
<script setup lang="ts">
import type { Goal } from '@/mock/types'

const props = defineProps<{ goal: Goal }>()
const emit = defineEmits<{ tap: [goalId: string] }>()
</script>

<template>
  <view class="card p-lg active:scale-[0.98] transition-transform" @click="emit('tap', goal.id)">
    <view class="flex items-center justify-between">
      <view class="flex items-center gap-md">
        <view
          class="w-12 h-12 rounded-full flex items-center justify-center"
          :style="{ backgroundColor: goal.color + '20' }"
        >
          <wd-icon :name="goal.icon" size="24px" :color="goal.color" />
        </view>
        <view>
          <text class="font-title-lg text-text-main">{{ goal.name }}</text>
          <text class="font-label-sm text-text-muted mt-1">
            连续 {{ goal.streak }} 天 · 总计 {{ goal.totalCount }} 次
          </text>
        </view>
      </view>
      <view class="flex items-center gap-1">
        <text class="font-title-lg" :style="{ color: goal.color }">{{ goal.progress }}%</text>
        <wd-icon name="arrow-right" size="20px" color="#bfcaba" />
      </view>
    </view>
    <wd-progress
      :percentage="goal.progress"
      :color="goal.color"
      :show-text="false"
      stroke-width="6px"
      class="mt-md"
    />
  </view>
</template>
```

- [ ] **Step 2: Create src/components/goal/CreateGoalSheet.vue**

```vue
<script setup lang="ts">
import { ref } from 'vue'
import type { GoalFrequency } from '@/mock/types'

const emit = defineEmits<{
  create: [data: { name: string; icon: string; color: string; frequency: GoalFrequency }]
}>()

const visible = ref(false)
const name = ref('')
const selectedIcon = ref('menu_book')
const selectedColor = ref('#66BB6A')
const frequency = ref<GoalFrequency>('daily')

const iconOptions = [
  { icon: 'menu_book', color: '#66BB6A' },
  { icon: 'fitness_center', color: '#58cafe' },
  { icon: 'bed', color: '#E65100' },
  { icon: 'language', color: '#4A148C' },
  { icon: 'water_drop', color: '#4FC3F7' },
]

function open() { visible.value = true }
function close() { visible.value = false }

function handleCreate() {
  if (!name.value.trim()) return
  emit('create', { name: name.value.trim(), icon: selectedIcon.value, color: selectedColor.value, frequency: frequency.value })
  name.value = ''
  visible.value = false
}

defineExpose({ open, close })
</script>

<template>
  <wd-popup v-model="visible" position="bottom" :safe-area-inset-bottom="true">
    <view class="p-lg">
      <text class="font-headline-md text-text-main mb-lg block">创建新目标</text>

      <view class="mb-lg">
        <text class="font-label-sm text-text-muted mb-xs block">目标名称</text>
        <wd-input v-model="name" placeholder="例如：每日早起阅读" clearable />
      </view>

      <view class="mb-lg">
        <text class="font-label-sm text-text-muted mb-xs block">选择图标</text>
        <view class="flex gap-md">
          <view
            v-for="opt in iconOptions"
            :key="opt.icon"
            class="w-[52px] h-[52px] rounded-full flex items-center justify-center"
            :class="selectedIcon === opt.icon ? 'ring-2 ring-primary ring-offset-2' : ''"
            :style="{ backgroundColor: opt.color + '20' }"
            @click="selectedIcon = opt.icon; selectedColor = opt.color"
          >
            <wd-icon :name="opt.icon" size="28px" :color="opt.color" />
          </view>
        </view>
      </view>

      <view class="mb-xl">
        <text class="font-label-sm text-text-muted mb-xs block">打卡频率</text>
        <wd-radio-group v-model="frequency" shape="button">
          <wd-radio value="daily">每天</wd-radio>
          <wd-radio value="weekday">工作日</wd-radio>
          <wd-radio value="custom">自定义</wd-radio>
        </wd-radio-group>
      </view>

      <wd-button block type="primary" size="large" round @click="handleCreate">
        保存目标
      </wd-button>
    </view>
  </wd-popup>
</template>
```

- [ ] **Step 3: Create src/pages/goals/index.vue**

```vue
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useGoalStore } from '@/stores/goal'
import type { GoalStatus, GoalFrequency } from '@/mock/types'
import GoalCard from '@/components/goal/GoalCard.vue'
import CreateGoalSheet from '@/components/goal/CreateGoalSheet.vue'

const goalStore = useGoalStore()
const createSheet = ref<InstanceType<typeof CreateGoalSheet>>()

const tabs = [
  { value: 'active' as GoalStatus, label: '进行中' },
  { value: 'completed' as GoalStatus, label: '已完成' },
  { value: 'paused' as GoalStatus, label: '已暂停' },
]

onMounted(() => goalStore.fetchAll())

const filteredGoals = computed(() =>
  goalStore.goals.filter(g => g.status === goalStore.activeTab)
)

function goDetail(goalId: string) {
  uni.navigateTo({ url: `/pages/goal-detail/index?id=${goalId}` })
}

async function onCreateGoal(data: { name: string; icon: string; color: string; frequency: GoalFrequency }) {
  await goalStore.createGoal({ ...data, status: 'active' })
  uni.showToast({ title: '目标创建成功', icon: 'success' })
}
</script>

<template>
  <view class="px-safe py-md pb-24 space-y-lg">
    <view class="flex items-center justify-between">
      <text class="font-headline-md text-text-main">我的目标</text>
      <text class="font-body-md text-text-muted">{{ goalStore.activeGoals.length }} 个进行中</text>
    </view>

    <wd-tabs v-model="goalStore.activeTab">
      <wd-tab v-for="t in tabs" :key="t.value" :value="t.value" :title="t.label" />
    </wd-tabs>

    <view class="space-y-md">
      <GoalCard
        v-for="goal in filteredGoals"
        :key="goal.id"
        :goal="goal"
        @tap="goDetail"
      />
      <wd-status-tip
        v-if="filteredGoals.length === 0"
        image="content"
        :tip="`暂无${tabs.find(t => t.value === goalStore.activeTab)?.label}的目标`"
      />
    </view>

    <view
      class="w-full border-2 border-dashed border-outline-variant rounded-lg p-lg flex flex-col items-center gap-2 mt-4"
      @click="createSheet?.open()"
    >
      <wd-icon name="add" size="32px" color="#bfcaba" />
      <text class="font-title-lg text-outline-variant">创建新目标</text>
    </view>

    <CreateGoalSheet ref="createSheet" @create="onCreateGoal" />
  </view>
</template>
```

- [ ] **Step 4: Commit**

```bash
git add -A && git commit -m "feat: add goals page with tabs, goal cards, and create goal bottom sheet"
```

---

### Task 10: Goal Detail + Checkin + Square + Post Detail Pages

_(Due to plan length, Tasks 10-12 are condensed summaries with key code. Each page follows the same pattern: consume store → render Wot components → interact. Full code in actual implementation.)_

**Files:**
- Create: `timetrack-miniapp/src/pages/goal-detail/index.vue`
- Create: `timetrack-miniapp/src/components/checkin/MoodSelector.vue`
- Create: `timetrack-miniapp/src/components/checkin/CheckinSettings.vue`
- Create: `timetrack-miniapp/src/pages/checkin/index.vue`
- Create: `timetrack-miniapp/src/components/square/PostCard.vue`
- Create: `timetrack-miniapp/src/pages/square/index.vue`
- Create: `timetrack-miniapp/src/pages/post-detail/index.vue`

- [ ] **Step 1: Goal Detail Page** — `goal-detail/index.vue`

```vue
<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useGoalStore } from '@/stores/goal'

const goalStore = useGoalStore()
onMounted(() => goalStore.fetchAll())

const goalId = '' // populated from route query — uni-app routing
const goal = computed(() => goalStore.goals.find(g => g.id === goalId))
</script>

<template>
  <view class="px-safe py-md pb-24" v-if="goal">
    <AppNavbar :title="goal.name" show-back />
    <view class="card p-lg space-y-md">
      <view class="flex items-center gap-md">
        <view class="w-16 h-16 rounded-full flex items-center justify-center" :style="{ backgroundColor: goal.color + '20' }">
          <wd-icon :name="goal.icon" size="36px" :color="goal.color" />
        </view>
        <view>
          <text class="font-headline-md text-text-main">{{ goal.name }}</text>
          <text class="font-body-md text-text-muted">连续 {{ goal.streak }} 天 · 总计 {{ goal.totalCount }} 次</text>
        </view>
      </view>
      <wd-progress :percentage="goal.progress" :color="goal.color" stroke-width="8px" />
      <text class="font-label-sm text-text-muted">完成进度 {{ goal.progress }}%</text>
    </view>
    <!-- check-in history list here -->
  </view>
</template>
```

- [ ] **Step 2: Mood Selector** — `components/checkin/MoodSelector.vue`

```vue
<script setup lang="ts">
import { ref } from 'vue'
import type { Mood } from '@/mock/types'

const model = defineModel<Mood>({ default: 'neutral' })

const moods: { key: Mood; label: string; icon: string; color: string }[] = [
  { key: 'happy', label: '开心', icon: 'smile', color: '#66BB6A' },
  { key: 'calm', label: '平静', icon: 'smile', color: '#4FC3F7' },
  { key: 'neutral', label: '一般', icon: 'smile', color: '#126d27' },
  { key: 'tired', label: '疲惫', icon: 'smile', color: '#707a6d' },
  { key: 'sad', label: '低落', icon: 'smile', color: '#006688' },
]
</script>

<template>
  <view class="card p-md">
    <text class="font-body-md text-text-muted mb-md block">今日心情</text>
    <view class="flex justify-between px-sm">
      <view
        v-for="m in moods" :key="m.key"
        class="flex flex-col items-center gap-xs"
        :class="model === m.key ? '' : 'opacity-40'"
        @click="model = m.key"
      >
        <wd-icon :name="m.icon" size="32px" :color="model === m.key ? m.color : '#bfcaba'" />
        <text class="font-label-sm" :class="model === m.key ? 'text-primary font-bold' : 'text-text-muted'">
          {{ m.label }}
        </text>
      </view>
    </view>
  </view>
</template>
```

- [ ] **Step 3: Checkin Settings** — `components/checkin/CheckinSettings.vue` (uses `wd-cell` + `wd-switch`)

```vue
<script setup lang="ts">
import { ref } from 'vue'

const isPublic = ref(true)
const selectedTag = ref('#日常')
const reminderTime = ref('')

const tags = ['#日常', '#打卡', '#进步', '#极简生活', '#每日晨读']
</script>

<template>
  <view class="card overflow-hidden">
    <view class="flex items-center justify-between p-md border-b border-outline-variant/20">
      <view class="flex items-center gap-sm">
        <wd-icon name="public" size="20px" />
        <text class="font-body-lg">公开可见</text>
      </view>
      <wd-switch v-model="isPublic" active-color="#66BB6A" />
    </view>
    <view class="flex items-center justify-between p-md border-b border-outline-variant/20" @click="/* open tag sheet */">
      <view class="flex items-center gap-sm">
        <wd-icon name="tag" size="20px" />
        <text class="font-body-lg">添加标签</text>
      </view>
      <view class="flex items-center gap-xs">
        <text class="font-body-md text-text-muted">{{ selectedTag }}</text>
        <wd-icon name="arrow-right" size="16px" color="#bfcaba" />
      </view>
    </view>
    <view class="flex items-center justify-between p-md" @click="/* open time picker */">
      <view class="flex items-center gap-sm">
        <wd-icon name="alarm" size="20px" />
        <text class="font-body-lg">打卡提醒</text>
      </view>
      <wd-icon name="arrow-right" size="16px" color="#bfcaba" />
    </view>
  </view>
</template>
```

- [ ] **Step 4: Checkin Page** — `pages/checkin/index.vue`

```vue
<script setup lang="ts">
import { ref } from 'vue'
import { useCheckinStore } from '@/stores/checkin'
import { useCountdown } from '@/composables/useCountdown'
import type { Mood } from '@/mock/types'

const checkinStore = useCheckinStore()
const { text, remaining, update } = useCountdown(500)
const mood = ref<Mood>('neutral')
const images = ref<string[]>([])

async function handlePublish() {
  if (!text.value.trim()) { uni.showToast({ title: '请输入内容', icon: 'none' }); return }
  await checkinStore.publish({
    mood: mood.value,
    content: text.value,
    images: images.value,
    isPublic: true,
    tags: ['#日常'],
  })
  uni.showToast({ title: '发布成功！', icon: 'success' })
  setTimeout(() => uni.navigateBack(), 1500)
}
</script>

<template>
  <view class="px-safe py-md pb-24">
    <AppNavbar title="发布打卡" show-back />
    <view class="space-y-lg mt-lg">
      <view class="card p-lg">
        <wd-textarea v-model="text" placeholder="记录今天的收获与心情..." :maxlength="500" :rows="5" />
        <text class="font-label-sm text-text-muted text-right block mt-sm">{{ text.length }}/500</text>
      </view>

      <view class="flex gap-md">
        <view class="flex-1 h-24 rounded-lg bg-soft-mint/30 border border-dashed border-primary-fixed-dim flex items-center justify-center gap-xs">
          <wd-icon name="image" size="24px" color="#126d27" />
          <text class="font-label-sm text-primary">照片</text>
        </view>
        <view class="flex-1 h-24 rounded-lg bg-surface-variant/30 border border-dashed border-outline-variant flex items-center justify-center gap-xs">
          <wd-icon name="video" size="24px" color="#707a6d" />
          <text class="font-label-sm text-text-muted">视频</text>
        </view>
      </view>

      <MoodSelector v-model="mood" />
      <CheckinSettings />

      <wd-button block type="primary" size="large" round @click="handlePublish">
        <wd-icon name="send" size="20px" color="#fff" />
        <text class="ml-sm">发布打卡</text>
      </wd-button>
    </view>
  </view>
</template>
```

- [ ] **Step 5: PostCard** — `components/square/PostCard.vue`

```vue
<script setup lang="ts">
import type { Post } from '@/mock/types'

const props = defineProps<{ post: Post }>()
const emit = defineEmits<{ like: [postId: string]; tap: [postId: string] }>()
</script>

<template>
  <view class="card p-md space-y-sm" @click="emit('tap', post.id)">
    <view class="flex items-center justify-between">
      <view class="flex items-center gap-xs">
        <wd-avatar :src="post.author.avatar" size="40px" />
        <view>
          <text class="font-title-lg text-text-main">{{ post.author.nickname }}</text>
          <text class="font-label-sm text-text-muted">{{ post.createdAt }}</text>
        </view>
      </view>
    </view>

    <view>
      <wd-tag v-for="tag in post.tags" :key="tag" type="primary" size="small" class="mr-xs">
        {{ tag }}
      </wd-tag>
      <text class="font-body-md text-text-main mt-sm block">{{ post.content }}</text>
    </view>

    <view class="flex items-center justify-between pt-xs border-t border-outline-variant/20">
      <view class="flex items-center gap-base" @click.stop="emit('like', post.id)">
        <wd-icon :name="post.hasLiked ? 'heart-filled' : 'heart'" size="20px" :color="post.hasLiked ? '#f884ae' : '#7F8C8D'" />
        <text class="font-label-sm text-text-muted">{{ post.likes }}</text>
      </view>
      <view class="flex items-center gap-base">
        <wd-icon name="chat" size="20px" color="#7F8C8D" />
        <text class="font-label-sm text-text-muted">{{ post.comments }}</text>
      </view>
      <view class="flex items-center gap-base">
        <wd-icon name="share" size="20px" color="#7F8C8D" />
      </view>
    </view>
  </view>
</template>
```

- [ ] **Step 6: Square Page** — `pages/square/index.vue`

```vue
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { usePostStore } from '@/stores/post'

const postStore = usePostStore()
const searchQuery = ref('')
const activeTopic = ref('')

const topics = ['#每日晨读', '#运动健身', '#极简生活', '#健康饮食', '#冥想时刻']

onMounted(() => postStore.fetchList())

function filterByTopic(topic: string) {
  activeTopic.value = activeTopic.value === topic ? '' : topic
  postStore.fetchList(activeTopic.value || undefined)
}

function onLike(postId: string) {
  postStore.toggleLike(postId)
}

function goDetail(postId: string) {
  uni.navigateTo({ url: `/pages/post-detail/index?id=${postId}` })
}
</script>

<template>
  <view class="px-safe py-md pb-24 space-y-lg">
    <wd-search v-model="searchQuery" placeholder="探索习惯与生活方式..." />

    <view class="flex gap-sm overflow-x-auto pb-xs">
      <wd-tag
        v-for="t in topics" :key="t"
        :type="activeTopic === t ? 'primary' : 'default'"
        size="small"
        @click="filterByTopic(t)"
      >{{ t }}</wd-tag>
    </view>

    <view class="space-y-md">
      <PostCard
        v-for="post in postStore.posts"
        :key="post.id"
        :post="post"
        @like="onLike"
        @tap="goDetail"
      />
      <wd-loadmore v-if="postStore.posts.length > 0" state="finished" />
    </view>
  </view>
</template>
```

- [ ] **Step 7: Post Detail Page** — `pages/post-detail/index.vue` (stub)

```vue
<script setup lang="ts">
import { onMounted } from 'vue'
import { usePostStore } from '@/stores/post'

const postStore = usePostStore()
onMounted(() => {
  // const id = route query — navigate param
})
</script>

<template>
  <view class="px-safe py-md pb-24">
    <AppNavbar title="动态详情" show-back />
    <PostCard v-if="postStore.currentPost" :post="postStore.currentPost" @like="postStore.toggleLike" />
    <!-- comments list placeholder -->
  </view>
</template>
```

- [ ] **Step 8: Commit**

```bash
git add -A && git commit -m "feat: add checkin page (mood selector, settings), square page (posts, topics), and detail stubs"
```

---

### Task 11: Profile + Profile Edit Pages

**Files:**
- Create: `timetrack-miniapp/src/components/profile/ProfileHeader.vue`
- Create: `timetrack-miniapp/src/components/profile/GrowthGrid.vue`
- Create: `timetrack-miniapp/src/components/profile/MenuList.vue`
- Create: `timetrack-miniapp/src/pages/profile/index.vue`
- Create: `timetrack-miniapp/src/pages/profile-edit/index.vue`

- [ ] **Step 1: ProfileHeader** — `components/profile/ProfileHeader.vue`

```vue
<script setup lang="ts">
import type { User } from '@/mock/types'

const props = defineProps<{ user: User | null }>()
const emit = defineEmits<{ edit: [] }>()
</script>

<template>
  <view class="card p-lg flex flex-col items-center text-center">
    <view class="relative" @click="emit('edit')">
      <wd-avatar :src="user?.avatar" size="96px" />
    </view>
    <view class="flex items-center gap-xs mt-sm">
      <text class="font-title-lg text-text-main">{{ user?.nickname || '未知' }}</text>
      <wd-icon name="edit" size="16px" @click="emit('edit')" />
    </view>
    <text class="font-body-md text-text-muted">ID: {{ user?.id }}</text>
    <view class="bg-soft-mint/30 rounded-full px-lg py-sm mt-md flex items-center gap-xs">
      <wd-icon name="fire" size="20px" color="#126d27" />
      <text class="font-body-md text-primary">连续打卡 {{ user?.streak || 0 }} 天</text>
    </view>
  </view>
</template>
```

- [ ] **Step 2: GrowthGrid** — `components/profile/GrowthGrid.vue` (uses `wd-grid`)

```vue
<script setup lang="ts">
import type { UserStats } from '@/mock/types'

const props = defineProps<{ stats: UserStats | null }>()

const items = [
  { icon: 'check', label: '总打卡数', value: props.stats?.totalCheckins || 0, color: '#58cafe' },
  { icon: 'trending-up', label: '本月完成率', value: `${props.stats?.monthlyRate || 0}%`, color: '#66BB6A' },
  { icon: 'flag', label: '进行中目标', value: props.stats?.activeGoals || 0, color: '#4FC3F7' },
  { icon: 'calendar', label: '最长连续', value: props.stats?.maxStreak || 0, color: '#126d27' },
  { icon: 'star', label: '获得勋章', value: props.stats?.medals || 0, color: '#f884ae' },
  { icon: 'heart', label: '收获点赞', value: props.stats?.totalLikes || 0, color: '#ba1a1a' },
]
</script>

<template>
  <wd-grid :column="2" :gap="12">
    <view
      v-for="item in items" :key="item.label"
      class="card rounded-[20px] p-md flex flex-col items-center justify-center text-center"
    >
      <wd-icon :name="item.icon" size="28px" :color="item.color" />
      <text class="font-headline-md text-text-main">{{ item.value }}</text>
      <text class="font-label-sm text-text-muted mt-1">{{ item.label }}</text>
    </view>
  </wd-grid>
</template>
```

- [ ] **Step 3: MenuList** — `components/profile/MenuList.vue` (uses `wd-cell`)

```vue
<script setup lang="ts">
const emit = defineEmits<{
  navigate: [page: string]
  logout: []
}>()

const menuItems = [
  { key: 'history', label: '历史动态', icon: 'history', color: '#58cafe' },
  { key: 'goals', label: '目标管理', icon: 'tune', color: '#66BB6A' },
  { key: 'medals', label: '勋章墙', icon: 'medal', color: '#9d3b63' },
  { key: 'reminder', label: '提醒设置', icon: 'notification', color: '#707a6d' },
  { key: 'privacy', label: '隐私与安全', icon: 'lock', color: '#707a6d' },
]
</script>

<template>
  <view class="card overflow-hidden">
    <wd-cell
      v-for="item in menuItems" :key="item.key"
      :title="item.label"
      :icon="item.icon"
      icon-color=""
      is-link
      @click="emit('navigate', item.key)"
    />
    <wd-cell
      title="退出登录"
      icon="logout"
      title-color="#ba1a1a"
      icon-color="#ba1a1a"
      @click="emit('logout')"
    />
  </view>
</template>
```

- [ ] **Step 4: Profile Page** — `pages/profile/index.vue`

```vue
<script setup lang="ts">
import { onMounted } from 'vue'
import { useProfileDashboard } from '@/composables/useProfileDashboard'
import { useUserStore } from '@/stores/user'
import ProfileHeader from '@/components/profile/ProfileHeader.vue'
import GrowthGrid from '@/components/profile/GrowthGrid.vue'
import MenuList from '@/components/profile/MenuList.vue'

const { profile, stats, fetchAll } = useProfileDashboard()
const userStore = useUserStore()

onMounted(() => fetchAll())

function goEdit() { uni.navigateTo({ url: '/pages/profile-edit/index' }) }

function onNavigate(page: string) {
  const pageMap: Record<string, string> = {
    goals: '/pages/goals/index',
    // others lead to stub or future pages
  }
  const path = pageMap[page]
  if (path) uni.navigateTo({ url: path })
}

function onLogout() {
  uni.showModal({
    title: '确认退出',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        userStore.logout()
        uni.reLaunch({ url: '/pages/login/index' })
      }
    },
  })
}
</script>

<template>
  <view class="px-safe pt-md pb-24 space-y-md">
    <ProfileHeader :user="profile" @edit="goEdit" />
    <GrowthGrid :stats="stats" />
    <MenuList @navigate="onNavigate" @logout="onLogout" />
  </view>
</template>
```

- [ ] **Step 5: Profile Edit Page** — `pages/profile-edit/index.vue`

```vue
<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import type { Gender } from '@/mock/types'

const userStore = useUserStore()

const nickname = ref('')
const bio = ref('')
const gender = ref<Gender>('secret')
const birthday = ref('')
const city = ref('')

onMounted(async () => {
  if (!userStore.currentUser) await userStore.fetchProfile()
  const u = userStore.currentUser
  if (u) {
    nickname.value = u.nickname
    bio.value = u.bio
    gender.value = u.gender
    birthday.value = u.birthday
    city.value = u.city
  }
})

async function handleSave() {
  await userStore.updateProfile({
    nickname: nickname.value,
    bio: bio.value,
    gender: gender.value,
    birthday: birthday.value,
    city: city.value,
  })
  uni.showToast({ title: '保存成功', icon: 'success' })
  uni.navigateBack()
}
</script>

<template>
  <view class="px-safe py-md pb-32">
    <AppNavbar title="编辑资料" show-back />

    <view class="card p-lg space-y-lg mt-lg">
      <view>
        <text class="font-label-sm text-text-muted mb-xs block">昵称</text>
        <wd-input v-model="nickname" placeholder="请输入你的昵称" clearable />
      </view>

      <view>
        <text class="font-label-sm text-text-muted mb-xs block">个性签名</text>
        <wd-textarea v-model="bio" placeholder="写下一句治愈自己的话吧..." :maxlength="100" :rows="3" />
        <text class="font-label-sm text-text-muted text-right">{{ bio.length }}/100</text>
      </view>

      <view>
        <text class="font-label-sm text-text-muted mb-xs block">性别</text>
        <wd-radio-group v-model="gender" shape="button">
          <wd-radio value="male">男生</wd-radio>
          <wd-radio value="female">女生</wd-radio>
          <wd-radio value="secret">保密</wd-radio>
        </wd-radio-group>
      </view>
    </view>

    <view class="card p-lg space-y-lg mt-md">
      <view>
        <text class="font-label-sm text-text-muted mb-xs block">破壳日</text>
        <wd-input v-model="birthday" placeholder="选择你的生日" readonly @click="/* open date picker */" />
      </view>

      <view>
        <text class="font-label-sm text-text-muted mb-xs block">常驻城市</text>
        <wd-input v-model="city" placeholder="选择你的城市" readonly />
      </view>
    </view>

    <view class="flex gap-md mt-xl">
      <wd-button block round @click="uni.navigateBack()">取消</wd-button>
      <wd-button block type="primary" round @click="handleSave">保存修改</wd-button>
    </view>
  </view>
</template>
```

- [ ] **Step 6: Commit**

```bash
git add -A && git commit -m "feat: add profile page (header, growth grid, menu) and profile edit page"
```

---

### Task 12: Integration — Update App.vue with Full Routing

**Files:**
- Modify: `timetrack-miniapp/src/App.vue`

- [ ] **Step 1: Update App.vue** to import layout components and handle per-page visibility:

```vue
<script setup lang="ts">
import { computed } from 'vue'
import AppNavbar from '@/components/layout/AppNavbar.vue'
import AppTabbar from '@/components/layout/AppTabbar.vue'

const tabBarPages = [
  'pages/home/index',
  'pages/goals/index',
  'pages/checkin/index',
  'pages/square/index',
  'pages/profile/index',
]
const hideNavbarPages = [
  'pages/login/index',
  'pages/profile-edit/index',
  'pages/goal-detail/index',
  'pages/post-detail/index',
]

const currentRoute = computed(() => {
  const pages = getCurrentPages()
  return pages.length > 0 ? pages[pages.length - 1].route : ''
})

const showTabbar = computed(() => tabBarPages.includes(currentRoute.value))
const showNavbar = computed(() => !hideNavbarPages.includes(currentRoute.value))

// On first launch, redirect to login if no token
import { useUserStore } from '@/stores/user'
onLaunch(() => {
  const userStore = useUserStore()
  if (!userStore.isLoggedIn) {
    uni.reLaunch({ url: '/pages/login/index' })
  }
})
</script>

<template>
  <view class="min-h-screen bg-surface">
    <AppNavbar v-if="showNavbar" />
    <view :class="showTabbar ? 'pb-24' : ''">
      <router-view />
    </view>
    <AppTabbar v-if="showTabbar" />
  </view>
</template>

<style>
page {
  background-color: #faf9f6;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
  color: #1a1c1a;
  -webkit-tap-highlight-color: transparent;
}
</style>
```

- [ ] **Step 2: Verify npm run dev:mp-weixin** starts without errors

```bash
cd timetrack-miniapp && npm run dev:mp-weixin 2>&1 | head -20
```

- [ ] **Step 3: Commit**

```bash
git add -A && git commit -m "feat: final integration — App.vue routing, page visibility, launch redirect"
```

---

## Implementation Order

1. Task 1: Project Scaffolding
2. Task 2: Types + Storage + Mock
3. Task 3: API + Services
4. Task 4: Pinia Stores
5. Task 5: Composables
6. Task 6: UnoCSS + Layout Components
7. Task 7: Login Page
8. Task 8: Home Page + Components
9. Task 9: Goals Page + Components
10. Task 10: Checkin + Square + Detail Pages
11. Task 11: Profile + Profile Edit
12. Task 12: Final Integration

Each task ends with a working, committable deliverable. Tasks can be verified by running the uni-app dev server and opening the relevant page in WeChat DevTools.
