<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import MoodSelector from '@/components/checkin/MoodSelector.vue'
import Toggle from '@/components/common/Toggle.vue'

const router = useRouter()
const content = ref('')
const mood = ref('neutral')
const isPublic = ref(true)
const maxLength = 500

function goBack() {
  router.back()
}

function handlePublish() {
  window.alert('发布成功！')
  router.back()
}
</script>

<template>
  <div class="min-h-dvh bg-background flex flex-col">
    <header class="w-full px-safe py-md flex items-center justify-between sticky top-0 z-40 bg-surface/70 backdrop-blur-md">
      <button @click="goBack" class="w-10 h-10 flex items-center justify-center rounded-full bg-surface-container-lowest shadow-md text-on-surface-variant" style="box-shadow: 0 10px 30px rgba(0,0,0,0.05), inset 0 0 0 1px rgba(255,255,255,0.8);">
        <span class="material-symbols-outlined">close</span>
      </button>
      <h1 class="text-headline-md text-primary">发布打卡</h1>
      <div class="w-10 h-10"></div>
    </header>

    <main class="flex-1 px-safe py-md flex flex-col gap-lg">
      <section class="bg-surface-container-lowest rounded-lg p-lg shadow-[0_10px_30px_rgba(0,0,0,0.05)] flex flex-col" style="box-shadow: 0 10px 30px rgba(0,0,0,0.05), inset 0 0 0 1px rgba(255,255,255,0.8);">
        <textarea v-model="content" class="w-full bg-transparent border-none resize-none text-body-lg text-on-surface placeholder:text-outline-variant focus:ring-0 p-0" placeholder="记录今天的收获与心情..." rows="5" :maxlength="maxLength"></textarea>
        <div class="flex items-center justify-end mt-sm">
          <span class="text-label-sm text-outline-variant">{{ content.length }}/{{ maxLength }}</span>
        </div>
      </section>

      <section class="flex gap-md">
        <button class="flex-1 h-24 rounded-lg bg-soft-mint/30 border border-dashed border-primary-fixed-dim flex flex-col items-center justify-center gap-base text-primary hover:bg-soft-mint/50 transition-colors">
          <span class="material-symbols-outlined text-[32px]">image</span>
          <span class="text-label-sm">照片</span>
        </button>
        <button class="flex-1 h-24 rounded-lg bg-surface-variant/30 border border-dashed border-outline-variant flex flex-col items-center justify-center gap-base text-on-surface-variant hover:bg-surface-variant/50 transition-colors">
          <span class="material-symbols-outlined text-[32px]">videocam</span>
          <span class="text-label-sm">视频</span>
        </button>
      </section>

      <MoodSelector v-model="mood" />

      <section class="bg-surface-container-lowest rounded-lg shadow-[0_10px_30px_rgba(0,0,0,0.05)] overflow-hidden" style="box-shadow: 0 10px 30px rgba(0,0,0,0.05), inset 0 0 0 1px rgba(255,255,255,0.8);">
        <div class="flex items-center justify-between p-md border-b border-surface-variant/50">
          <div class="flex items-center gap-sm text-on-surface">
            <span class="material-symbols-outlined text-on-surface-variant">public</span>
            <span class="text-body-lg">公开可见</span>
          </div>
          <Toggle v-model="isPublic" />
        </div>
        <button class="w-full flex items-center justify-between p-md border-b border-surface-variant/50 hover:bg-surface-variant/20 transition-colors">
          <div class="flex items-center gap-sm text-on-surface">
            <span class="material-symbols-outlined text-on-surface-variant">sell</span>
            <span class="text-body-lg">添加标签</span>
          </div>
          <div class="flex items-center gap-xs text-outline-variant">
            <span class="text-body-md">#日常</span>
            <span class="material-symbols-outlined">chevron_right</span>
          </div>
        </button>
        <button class="w-full flex items-center justify-between p-md hover:bg-surface-variant/20 transition-colors">
          <div class="flex items-center gap-sm text-on-surface">
            <span class="material-symbols-outlined text-on-surface-variant">alarm</span>
            <span class="text-body-lg">打卡提醒</span>
          </div>
          <span class="material-symbols-outlined text-outline-variant">chevron_right</span>
        </button>
      </section>
    </main>

    <div class="fixed bottom-0 left-0 w-full p-safe bg-gradient-to-t from-surface via-surface/90 to-transparent pt-xl z-50 pointer-events-none">
      <button @click="handlePublish" class="w-full h-14 rounded-full bg-gradient-to-r from-active-green to-primary-container text-white text-title-lg shadow-[0_8px_20px_rgba(102,187,106,0.3)] hover:shadow-none hover:translate-y-1 transition-all duration-200 pointer-events-auto flex items-center justify-center gap-sm">
        <span class="material-symbols-outlined">send</span>
        发布打卡
      </button>
    </div>
  </div>
</template>
