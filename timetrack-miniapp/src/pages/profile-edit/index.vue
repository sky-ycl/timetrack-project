<script setup lang="ts">
import { ref, onMounted } from 'vue'
import AppNavbar from '@/components/layout/AppNavbar.vue'
import { useUserStore } from '@/stores/user'
import type { Gender } from '@/mock/types'

const userStore = useUserStore()

const nickname = ref('')
const bio = ref('')
const gender = ref<Gender>('secret')
const birthday = ref('')
const city = ref('')
const showDatePicker = ref(false)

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
  <view class="px-safe pb-32" style="padding-top: calc(var(--status-bar-height) + 20px);">
    <AppNavbar title="编辑资料" show-back />

    <view class="card p-lg flex-col gap-lg mt-lg">
      <view>
        <text class="text-label-sm text-text-muted mb-xs block">昵称</text>
        <wd-input v-model="nickname" placeholder="请输入你的昵称" clearable />
      </view>

      <view>
        <text class="text-label-sm text-text-muted mb-xs block">个性签名</text>
        <wd-textarea v-model="bio" placeholder="写下一句治愈自己的话吧..." :maxlength="100" :rows="3" />
        <text class="text-label-sm text-text-muted text-right">{{ bio.length }}/100</text>
      </view>

      <view>
        <text class="text-label-sm text-text-muted mb-xs block">性别</text>
        <wd-radio-group v-model="gender" shape="button">
          <wd-radio value="male">男生</wd-radio>
          <wd-radio value="female">女生</wd-radio>
          <wd-radio value="secret">保密</wd-radio>
        </wd-radio-group>
      </view>
    </view>

    <view class="card p-lg flex-col gap-lg mt-md">
      <view>
        <text class="text-label-sm text-text-muted mb-xs block">破壳日</text>
        <view @click="showDatePicker = true">
          <wd-input v-model="birthday" placeholder="选择你的生日" readonly />
        </view>
        <wd-popup v-model="showDatePicker" position="bottom">
          <wd-datetime-picker v-model="birthday" type="date" @confirm="showDatePicker = false" />
        </wd-popup>
      </view>

      <view>
        <text class="text-label-sm text-text-muted mb-xs block">常驻城市</text>
        <wd-input v-model="city" placeholder="选择你的城市" readonly />
      </view>
    </view>

    <view class="flex gap-md mt-xl">
      <wd-button block round @click="uni.navigateBack()">取消</wd-button>
      <wd-button block type="primary" round @click="handleSave">保存修改</wd-button>
    </view>
  </view>
</template>
