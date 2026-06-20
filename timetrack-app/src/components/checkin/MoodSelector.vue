<script setup lang="ts">
import { ref } from 'vue'

const moods = [
  { key: 'happy', icon: 'sentiment_very_satisfied', color: 'text-active-green', label: '开心' },
  { key: 'calm', icon: 'sentiment_satisfied', color: 'text-sky-blue', label: '平静' },
  { key: 'neutral', icon: 'sentiment_neutral', color: 'text-primary', label: '一般' },
  { key: 'tired', icon: 'sentiment_dissatisfied', color: 'text-outline', label: '疲惫' },
  { key: 'sad', icon: 'sentiment_very_dissatisfied', color: 'text-secondary', label: '低落' },
] as const

type MoodKey = typeof moods[number]['key']
const selected = ref<MoodKey>('neutral')
const emit = defineEmits<{ 'update:modelValue': [value: string] }>()

function select(mood: typeof moods[number]) {
  selected.value = mood.key
  emit('update:modelValue', mood.key)
}
</script>

<template>
  <div class="bg-surface-container-lowest rounded-lg p-md shadow-[0_10px_30px_rgba(0,0,0,0.05)]" style="box-shadow: 0 10px 30px rgba(0,0,0,0.05), inset 0 0 0 1px rgba(255,255,255,0.8);">
    <h2 class="text-body-md text-on-surface-variant mb-md">今日心情</h2>
    <div class="flex justify-between items-center px-sm">
      <button v-for="mood in moods" :key="mood.key" @click="select(mood)"
        :class="selected === mood.key ? 'relative scale-110' : 'opacity-40 hover:opacity-100'"
        class="flex flex-col items-center gap-xs transition-all">
        <div v-if="selected === mood.key" class="absolute inset-0 bg-primary-fixed opacity-20 rounded-full scale-150 blur-sm"></div>
        <span class="material-symbols-outlined relative z-10" :class="[mood.color, selected === mood.key ? 'text-[36px]' : 'text-[32px]']" style="font-variation-settings: 'FILL' 1;">{{ mood.icon }}</span>
        <span class="text-label-sm" :class="selected === mood.key ? 'text-primary font-bold' : 'text-on-surface-variant'">{{ mood.label }}</span>
      </button>
    </div>
  </div>
</template>
