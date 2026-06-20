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
