<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const nickname = ref('清晨拾叶')
const bio = ref('保持呼吸，慢一点也没关系。')
const gender = ref<'male' | 'female' | 'secret'>('female')
const birthday = ref('1998-05-20')
const city = ref('杭州市')

const maxBioLength = 100

function handleSave() {
  window.alert('保存成功！')
  router.back()
}

function goBack() {
  router.back()
}
</script>

<template>
  <div class="min-h-dvh bg-background text-on-surface flex flex-col pb-[100px]">
    <!-- Top Navigation -->
    <header class="glass-header sticky top-0 z-40 w-full px-safe py-md flex items-center justify-between border-b border-surface-variant/30">
      <button @click="goBack" class="p-xs -ml-xs rounded-full hover:bg-surface-variant/30 transition-colors text-on-surface-variant active:scale-95 duration-200">
        <span class="material-symbols-outlined" style="font-variation-settings: 'FILL' 0;">arrow_back_ios_new</span>
      </button>
      <h1 class="text-headline-md text-on-surface flex-1 text-center font-bold tracking-tight">编辑资料</h1>
      <div class="w-10"></div>
    </header>

    <main class="flex-1 w-full max-w-[600px] mx-auto px-safe pt-lg pb-xl space-y-lg">
      <!-- Avatar Section -->
      <section class="flex flex-col items-center justify-center pt-md pb-xs">
        <div class="relative group cursor-pointer active:scale-95 transition-transform duration-200">
          <div class="w-24 h-24 rounded-full overflow-hidden border-2 border-surface-container-lowest shadow-[0_8px_30px_rgba(0,0,0,0.04)]" style="box-shadow: 0 8px 30px rgba(0,0,0,0.04), inset 0 0 0 1px rgba(255,255,255,0.8);">
            <img alt="Avatar" class="w-full h-full object-cover" src="https://lh3.googleusercontent.com/aida-public/AB6AXuBtM5p4VnkCZdvP5166hA6CqcplLDJFU_ZJlZomJ09pyaSKFUhzDHJ_3WKtUCFL36ZQuL_PJo6dsrdXmJY0kPKkV-acMAqmBH6cCccqpuMpArCXivEoKoaVSPCyoyyi-F1s8H4vxfj4Jwl-T0gz69PbhEu4S3R1Eo_QDYt_Git205eJXoy71or-NINSggKHUh6w057rtRploTIrEKGPYSQ5TgXaoLDM1DBo5PwFWwHkQE7DWoJVMlvnNK666fMKKV9r_3F7lj3O4erN" />
          </div>
          <!-- Camera Badge -->
          <div class="absolute bottom-0 right-0 bg-surface-container-lowest rounded-full p-1.5 shadow-md border border-surface-variant/20">
            <div class="bg-soft-mint text-primary rounded-full w-7 h-7 flex items-center justify-center">
              <span class="material-symbols-outlined text-[16px]" style="font-variation-settings: 'FILL' 1;">photo_camera</span>
            </div>
          </div>
        </div>
        <p class="mt-sm text-label-sm text-on-surface-variant/80">点击更换头像</p>
      </section>

      <!-- Form Cards -->
      <div class="space-y-md">
        <!-- Basic Info Card -->
        <div class="bg-surface-container-lowest rounded-[24px] p-lg shadow-[0_8px_30px_rgba(0,0,0,0.04)]" style="box-shadow: 0 8px 30px rgba(0,0,0,0.04), inset 0 0 0 1px rgba(255,255,255,0.8);">
          <!-- Nickname -->
          <div class="mb-lg">
            <label class="block text-label-sm text-on-surface-variant mb-xs ml-xs">昵称</label>
            <div class="relative flex items-center bg-surface rounded-xl border border-surface-variant/40 overflow-hidden focus-within:border-primary-container focus-within:ring-2 focus-within:ring-soft-mint transition-all">
              <span class="material-symbols-outlined absolute left-sm text-on-surface-variant/50">person_outline</span>
              <input v-model="nickname" class="w-full bg-transparent border-none py-sm pl-[40px] pr-sm text-body-lg text-on-surface placeholder-on-surface-variant/40 focus:ring-0" placeholder="请输入你的昵称" type="text" />
            </div>
          </div>

          <!-- Bio -->
          <div class="mb-lg">
            <label class="flex justify-between items-center text-label-sm text-on-surface-variant mb-xs ml-xs">
              <span>个性签名</span>
              <span :class="bio.length >= 90 ? 'text-error' : 'text-on-surface-variant/40'">{{ bio.length }}/{{ maxBioLength }}</span>
            </label>
            <div class="relative bg-surface rounded-xl border border-surface-variant/40 overflow-hidden focus-within:border-primary-container focus-within:ring-2 focus-within:ring-soft-mint transition-all">
              <textarea v-model="bio" :maxlength="maxBioLength" class="w-full bg-transparent border-none p-sm text-body-md text-on-surface placeholder-on-surface-variant/40 focus:ring-0 resize-none" placeholder="写下一句治愈自己的话吧..." rows="3"></textarea>
            </div>
          </div>

          <!-- Gender -->
          <div>
            <label class="block text-label-sm text-on-surface-variant mb-sm ml-xs">性别</label>
            <div class="flex gap-sm">
              <label class="flex-1 cursor-pointer">
                <input v-model="gender" value="male" class="peer sr-only" type="radio" />
                <div class="flex items-center justify-center gap-xs py-sm rounded-xl border border-surface-variant/40 bg-surface peer-checked:bg-soft-mint peer-checked:border-primary-container peer-checked:text-primary text-on-surface-variant transition-all">
                  <span class="material-symbols-outlined text-[18px]">male</span>
                  <span class="text-body-md">男生</span>
                </div>
              </label>
              <label class="flex-1 cursor-pointer">
                <input v-model="gender" value="female" class="peer sr-only" type="radio" />
                <div class="flex items-center justify-center gap-xs py-sm rounded-xl border border-surface-variant/40 bg-surface peer-checked:bg-soft-mint peer-checked:border-primary-container peer-checked:text-primary text-on-surface-variant transition-all">
                  <span class="material-symbols-outlined text-[18px]">female</span>
                  <span class="text-body-md">女生</span>
                </div>
              </label>
              <label class="flex-1 cursor-pointer">
                <input v-model="gender" value="secret" class="peer sr-only" type="radio" />
                <div class="flex items-center justify-center gap-xs py-sm rounded-xl border border-surface-variant/40 bg-surface peer-checked:bg-soft-mint peer-checked:border-primary-container peer-checked:text-primary text-on-surface-variant transition-all">
                  <span class="material-symbols-outlined text-[18px]">lock</span>
                  <span class="text-body-md">保密</span>
                </div>
              </label>
            </div>
          </div>
        </div>

        <!-- Additional Details Card -->
        <div class="bg-surface-container-lowest rounded-[24px] p-lg shadow-[0_8px_30px_rgba(0,0,0,0.04)]" style="box-shadow: 0 8px 30px rgba(0,0,0,0.04), inset 0 0 0 1px rgba(255,255,255,0.8);">
          <!-- Birthday -->
          <div class="mb-lg">
            <label class="block text-label-sm text-on-surface-variant mb-xs ml-xs">破壳日</label>
            <div class="relative flex items-center bg-surface rounded-xl border border-surface-variant/40 overflow-hidden focus-within:border-primary-container focus-within:ring-2 focus-within:ring-soft-mint transition-all">
              <span class="material-symbols-outlined absolute left-sm text-on-surface-variant/50">cake</span>
              <input v-model="birthday" class="w-full bg-transparent border-none py-sm pl-[40px] pr-sm text-body-lg text-on-surface focus:ring-0" type="date" />
            </div>
          </div>

          <!-- City -->
          <div>
            <label class="block text-label-sm text-on-surface-variant mb-xs ml-xs">常驻城市</label>
            <div class="relative flex items-center bg-surface rounded-xl border border-surface-variant/40 overflow-hidden focus-within:border-primary-container focus-within:ring-2 focus-within:ring-soft-mint transition-all">
              <span class="material-symbols-outlined absolute left-sm text-on-surface-variant/50">location_on</span>
              <input v-model="city" class="w-full bg-transparent border-none py-sm pl-[40px] pr-sm text-body-lg text-on-surface placeholder-on-surface-variant/40 focus:ring-0" placeholder="选择你的城市" type="text" />
              <span class="material-symbols-outlined absolute right-sm text-on-surface-variant/40 pointer-events-none">chevron_right</span>
            </div>
          </div>
        </div>
      </div>
    </main>

    <!-- Bottom Action Area -->
    <div class="fixed bottom-0 left-0 w-full glass-header pb-safe pt-md px-safe border-t border-surface-variant/20 z-50">
      <div class="max-w-[600px] mx-auto flex gap-md">
        <button @click="goBack" class="w-1/3 py-sm rounded-full text-body-lg font-medium text-on-surface-variant bg-surface-variant/30 hover:bg-surface-variant/50 transition-colors active:scale-95 duration-200">
          取消
        </button>
        <button @click="handleSave" class="flex-1 py-sm rounded-full text-body-lg font-bold text-on-primary flex items-center justify-center gap-xs" style="background: linear-gradient(135deg, #66BB6A 0%, #81C784 100%); box-shadow: 0 4px 15px rgba(102, 187, 106, 0.3);">
          <span class="material-symbols-outlined text-[20px]" style="font-variation-settings: 'FILL' 1;">check_circle</span>
          保存修改
        </button>
      </div>
    </div>
  </div>
</template>
