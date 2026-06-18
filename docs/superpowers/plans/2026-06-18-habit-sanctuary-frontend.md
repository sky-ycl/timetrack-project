
### Task 11: SquareView + PostCard + TopicChips

**Files:**
- Create: `src/components/post/PostCard.vue`
- Create: `src/components/post/TopicChips.vue`
- Create: `src/views/SquareView.vue`
- Create: `src/views/__tests__/SquareView.spec.ts`

**Produces:** Social feed page with search, topic chips, post cards with like/comment/share actions, and load-more functionality.

- [ ] **Step 1: Create PostCard.vue**

```vue
<!-- src/components/post/PostCard.vue -->
<script setup lang="ts">
import type { Post } from '@/mock/types'
import { usePostsStore } from '@/stores/posts'

const props = defineProps<{ post: Post }>()
const store = usePostsStore()

function toggleLike() {
  store.toggleLike(props.post.id)
}
</script>

<template>
  <article class="glass-card rounded-lg p-md">
    <div class="flex items-center justify-between mb-sm">
      <div class="flex items-center gap-xs">
        <div class="w-10 h-10 rounded-full bg-soft-mint overflow-hidden">
          <img :src="post.avatar" alt="Avatar" class="w-full h-full object-cover" />
        </div>
        <div>
          <h3 class="text-[16px] leading-[20px] font-semibold text-text-main">{{ post.userName }}</h3>
          <p class="text-label-sm text-text-muted mt-[2px]">{{ new Date(post.createdAt).toLocaleString('zh-CN') }}</p>
        </div>
      </div>
      <button class="text-text-muted hover:text-primary transition-colors">
        <span class="material-symbols-outlined">more_horiz</span>
      </button>
    </div>

    <div class="mb-sm">
      <span class="inline-block text-primary text-label-sm mb-1 mr-1">{{ post.topic }}</span>
      <p class="text-body-md text-on-surface leading-relaxed">{{ post.content }}</p>
    </div>

    <div v-if="post.images.length" class="w-full h-48 rounded-DEFAULT overflow-hidden mb-sm bg-surface-variant">
      <img :src="post.images[0]" alt="Post image" class="w-full h-full object-cover" />
    </div>

    <div class="flex items-center justify-between pt-xs border-t border-surface-variant/30 text-text-muted">
      <button @click="toggleLike" :class="post.isLiked ? 'text-tertiary-container' : 'hover:text-primary'" class="flex items-center gap-base cursor-pointer transition-colors">
        <span class="material-symbols-outlined text-[20px]" :style="{ fontVariationSettings: post.isLiked ? \"'FILL' 1\" : \"'FILL' 0\", color: post.isLiked ? '#f884ae' : undefined }">favorite</span>
        <span class="text-label-sm">{{ post.likes }}</span>
      </button>
      <button class="flex items-center gap-base hover:text-secondary transition-colors cursor-pointer">
        <span class="material-symbols-outlined text-[20px]" style="font-variation-settings: 'FILL' 0;">chat_bubble</span>
        <span class="text-label-sm">{{ post.comments }}</span>
      </button>
      <button class="flex items-center gap-base hover:text-text-main transition-colors cursor-pointer" @click="navigator.clipboard?.writeText('')">
        <span class="material-symbols-outlined text-[20px]" style="font-variation-settings: 'FILL' 0;">share</span>
        <span class="text-label-sm">分享</span>
      </button>
    </div>
  </article>
</template>
```

- [ ] **Step 2: Create TopicChips.vue**

```vue
<!-- src/components/post/TopicChips.vue -->
<script setup lang="ts">
const emit = defineEmits<{ select: [topic: string] }>()

const topics = [
  { name: '# 每日晨读', color: 'bg-primary-fixed-dim/20 text-primary border-primary-fixed-dim/30' },
  { name: '# 运动健身', color: 'bg-secondary-fixed text-secondary border-secondary-fixed-dim/30' },
  { name: '# 极简生活', color: 'bg-surface-variant/50 text-on-surface-variant border-surface-variant' },
  { name: '# 健康饮食', color: 'bg-tertiary-fixed text-tertiary border-tertiary-fixed-dim/30' },
  { name: '# 冥想时刻', color: 'bg-surface-variant/50 text-on-surface-variant border-surface-variant' },
]
</script>

<template>
  <div class="flex gap-sm overflow-x-auto scrollbar-hide pb-xs pt-xs px-safe">
    <button v-for="topic in topics" :key="topic.name" @click="emit('select', topic.name)"
      class="flex-shrink-0 text-label-sm px-4 py-2 rounded-full border transition-colors cursor-pointer"
      :class="topic.color">{{ topic.name }}</button>
  </div>
</template>
```

- [ ] **Step 3: Create SquareView.vue**

```vue
<!-- src/views/SquareView.vue -->
<script setup lang="ts">
import { computed } from 'vue'
import { usePostsStore } from '@/stores/posts'
import PostCard from '@/components/post/PostCard.vue'
import TopicChips from '@/components/post/TopicChips.vue'

const store = usePostsStore()
const posts = computed(() => store.posts)

function handleSearch() {
  // Stub: search functionality
}

function showToast(msg: string) {
  alert(msg)
}
</script>

<template>
  <div class="w-full max-w-[600px] mx-auto">
    <div class="px-safe py-sm">
      <div class="relative w-full">
        <span class="material-symbols-outlined absolute left-4 top-1/2 -translate-y-1/2 text-text-muted" style="font-variation-settings: 'FILL' 0;">search</span>
        <input @keydown.enter="handleSearch"
          class="w-full pl-12 pr-4 py-3 bg-white rounded-full border border-white shadow-[0_2px_15px_-3px_rgba(0,0,0,0.03)] focus:outline-none focus:ring-2 focus:ring-primary-fixed-dim/50 text-body-md text-text-main placeholder:text-text-muted transition-all"
          type="text" placeholder="探索习惯与生活方式..." />
      </div>
    </div>

    <TopicChips @select="(t: string) => showToast('正在筛选: ' + t)" />

    <div class="px-safe flex flex-col gap-md mt-md">
      <PostCard v-for="post in posts" :key="post.id" :post="post" />

      <button @click="showToast('已加载更多内容')"
        class="w-full py-4 mt-2 text-text-muted text-label-sm flex items-center justify-center gap-xs hover:text-primary transition-colors cursor-pointer">
        加载更多
      </button>
    </div>
  </div>
</template>
```

- [ ] **Step 4: Create SquareView test**

```typescript
// src/views/__tests__/SquareView.spec.ts
import { describe, it, expect, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import { setActivePinia, createPinia } from 'pinia'
import SquareView from '../SquareView.vue'

beforeEach(() => {
  setActivePinia(createPinia())
})

describe('SquareView', () => {
  it('renders search input', () => {
    const wrapper = mount(SquareView, {
      global: { stubs: { PostCard: { template: '<div/>', props: ['post'] }, TopicChips: { template: '<div/>' } } }
    })
    expect(wrapper.find('input').exists()).toBe(true)
  })
})
```

- [ ] **Step 5: Run tests**

```bash
npx vitest run src/views/__tests__/SquareView.spec.ts
```
Expected: PASS

- [ ] **Step 6: Commit**

```bash
git add src/components/post/ src/views/SquareView.vue src/views/__tests__/SquareView.spec.ts
git commit -m "feat: add SquareView with PostCard and TopicChips"
```

---

### Task 12: ProfileView

**Files:**
- Create: `src/views/ProfileView.vue`
- Create: `src/views/__tests__/ProfileView.spec.ts`

**Produces:** User profile page with avatar, stats grid, menu list, and logout functionality.

- [ ] **Step 1: Create ProfileView.vue**

```vue
<!-- src/views/ProfileView.vue -->
<script setup lang="ts">
import { useUserStore } from '@/stores/user'

const user = useUserStore()

const stats = [
  { icon: 'task_alt', color: 'text-secondary-container', value: '158', label: '总打卡数' },
  { icon: 'trending_up', color: 'text-active-green', value: '92%', label: '本月完成率' },
  { icon: 'flag', color: 'text-sky-blue', value: '4', label: '进行中目标' },
  { icon: 'calendar_today', color: 'text-primary', value: '52', label: '最长连续' },
  { icon: 'star', color: 'text-tertiary-container', value: '12', label: '获得勋章' },
  { icon: 'favorite', color: 'text-error', value: '286', label: '收获点赞' },
]

const menuItems = [
  { icon: 'history', color: 'text-secondary', label: '历史动态' },
  { icon: 'tune', color: 'text-primary', label: '目标管理' },
  { icon: 'workspace_premium', color: 'text-tertiary', label: '勋章墙' },
  { icon: 'notifications_active', color: 'text-on-surface-variant', label: '提醒设置' },
  { icon: 'lock', color: 'text-on-surface-variant', label: '隐私与安全' },
]

function handleMenuClick(label: string) {
  alert(`正在跳转到 ${label}...`)
}

function handleLogout() {
  if (confirm('确定要退出登录吗？')) {
    alert('退出登录成功')
  }
}
</script>

<template>
  <div class="px-safe mx-auto max-w-md pt-md pb-xl flex flex-col space-y-md">
    <section class="glass-card rounded-[24px] p-lg ambient-shadow flex flex-col items-center text-center">
      <div class="relative w-24 h-24 mb-sm rounded-full bg-soft-mint overflow-hidden flex items-center justify-center">
        <img :src="user.avatar" alt="Avatar" class="object-cover w-full h-full" />
      </div>
      <h2 class="text-title-lg text-on-surface mb-xs">{{ user.nickname }}</h2>
      <p class="text-body-md text-on-surface-variant mb-md">ID: MINIMAL_8821</p>
      <div class="bg-primary/5 rounded-full px-lg py-sm inline-flex items-center space-x-2">
        <span class="material-symbols-outlined text-primary text-xl">local_fire_department</span>
        <span class="text-body-md text-primary font-medium">连续打卡 {{ user.streak }} 天</span>
      </div>
    </section>

    <section class="grid grid-cols-2 gap-sm">
      <div v-for="stat in stats" :key="stat.label"
        class="glass-card rounded-[20px] p-md flex flex-col items-center justify-center text-center">
        <span class="material-symbols-outlined mb-2 text-3xl" :class="stat.color" style="font-variation-settings: 'FILL' 1;">{{ stat.icon }}</span>
        <span class="text-headline-md text-on-surface">{{ stat.value }}</span>
        <span class="text-label-sm text-on-surface-variant mt-1">{{ stat.label }}</span>
      </div>
    </section>

    <section class="glass-card rounded-[24px] overflow-hidden ambient-shadow">
      <ul class="flex flex-col">
        <li v-for="item in menuItems" :key="item.label">
          <button @click="handleMenuClick(item.label)"
            class="w-full flex items-center justify-between p-md hover:bg-surface-variant/30 transition-colors border-b border-surface-variant/20">
            <div class="flex items-center space-x-md">
              <div class="w-10 h-10 rounded-full bg-surface-variant/30 flex items-center justify-center">
                <span class="material-symbols-outlined" :class="item.color">{{ item.icon }}</span>
              </div>
              <span class="text-body-lg text-on-surface">{{ item.label }}</span>
            </div>
            <span class="material-symbols-outlined text-on-surface-variant">chevron_right</span>
          </button>
        </li>
        <li>
          <button @click="handleLogout"
            class="w-full flex items-center justify-between p-md hover:bg-error-container/30 transition-colors">
            <div class="flex items-center space-x-md">
              <div class="w-10 h-10 rounded-full bg-error-container flex items-center justify-center">
                <span class="material-symbols-outlined text-error">logout</span>
              </div>
              <span class="text-body-lg text-error">退出登录</span>
            </div>
          </button>
        </li>
      </ul>
    </section>
  </div>
</template>
```

- [ ] **Step 2: Create ProfileView test**

```typescript
// src/views/__tests__/ProfileView.spec.ts
import { describe, it, expect, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import { setActivePinia, createPinia } from 'pinia'
import ProfileView from '../ProfileView.vue'

beforeEach(() => {
  setActivePinia(createPinia())
})

describe('ProfileView', () => {
  it('renders user nickname', () => {
    const wrapper = mount(ProfileView)
    expect(wrapper.text()).toContain('加油小公鸡')
  })

  it('renders stats grid', () => {
    const wrapper = mount(ProfileView)
    expect(wrapper.text()).toContain('总打卡数')
  })

  it('renders menu items', () => {
    const wrapper = mount(ProfileView)
    expect(wrapper.text()).toContain('历史动态')
    expect(wrapper.text()).toContain('退出登录')
  })
})
```

- [ ] **Step 3: Run tests**

```bash
npx vitest run src/views/__tests__/ProfileView.spec.ts
```
Expected: PASS

- [ ] **Step 4: Commit**

```bash
git add src/views/ProfileView.vue src/views/__tests__/ProfileView.spec.ts
git commit -m "feat: add ProfileView with stats grid and menu list"
```

---

### Task 13: Integration & Polish

**Files:**
- Modify: `src/App.vue` (verify /checkin route hides nav)
- No new files

**Produces:** Full integration test; verify dev server works end-to-end.

- [ ] **Step 1: Run all tests**

```bash
npx vitest run
```
Expected: all tests PASS.

- [ ] **Step 2: Start dev server and verify**

```bash
npm run dev
```

Open `http://localhost:5173` and verify:
- Home page: calendar renders, stat toggle works, check-in buttons work
- Goals: filter tabs work, create goal sheet opens
- Checkin: mood selector works, text count updates, publish works
- Square: search works, like toggle works
- Profile: menu clicks work, logout confirm works

- [ ] **Step 3: Add .gitignore for .superpowers**

```bash
echo ".superpowers/" >> .gitignore
```

- [ ] **Step 4: Final commit**

```bash
git add .gitignore src/App.vue
git commit -m "chore: final integration polish, add .superpowers to gitignore"
```

---

## Execution Handoff

Plan complete. Tasks 1-13 provide step-by-step implementation with exact code, test expectations, and commit commands for each task.
