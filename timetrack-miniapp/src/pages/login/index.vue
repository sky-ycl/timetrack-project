<script setup lang="ts">
import { ref } from 'vue'
import { useUserStore } from '@/stores/user'
import { sendCode } from '@/services/userService'

const userStore = useUserStore()
const email = ref('')
const code = ref('')
const agreed = ref(false)
const counting = ref(false)
const countdown = ref(0)

async function getCode() {
  if (!email.value) {
    uni.showToast({ title: '请输入邮箱', icon: 'none' })
    return
  }
  counting.value = true
  countdown.value = 60
  try {
    await sendCode(email.value)
    uni.showToast({ title: '验证码已发送', icon: 'success' })
  } catch {
    uni.showToast({ title: '发送失败，请稍后重试', icon: 'none' })
    counting.value = false
    countdown.value = 0
    return
  }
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

function handleWechatLogin() {
  // WeChat one-tap login — calls wx.login in production
  uni.showToast({ title: '微信登录（待接入）', icon: 'none' })
  quickExperience()
}
</script>

<template>
  <view class="min-h-screen bg-milk-white flex flex-col justify-center items-center px-safe py-xl relative overflow-hidden">
    <!-- Brand -->
    <view class="flex flex-col items-center mb-xl">
      <view class="w-20 h-20 bg-surface-lowest/80 rounded-lg flex items-center justify-center shadow-sm mb-md">
        <image src="/static/icons/spa.svg" mode="aspectFit" style="width: 40px; height: 40px;" />
      </view>
      <text class="text-display-lg text-primary tracking-tight">每日打卡</text>
      <text class="text-body-md text-text-muted mt-xs">在平静中记录每一个进步</text>
    </view>

    <!-- Login Card -->
    <view class="w-full max-w-[340px] bg-surface-lowest/70 rounded-lg p-lg shadow-[0_20px_40px_-15px_rgba(0,0,0,0.05)]">
      <!-- Email -->
      <view class="mb-md">
        <text class="text-label-sm text-text-muted ml-xs mb-xs block">邮箱账号</text>
        <view class="input-field">
          <wd-input v-model="email" placeholder="输入您的邮箱" border="" clearable />
        </view>
      </view>

      <!-- Code -->
      <view class="mb-lg">
        <text class="text-label-sm text-text-muted ml-xs mb-xs block">验证码</text>
        <view class="input-field flex items-center gap-sm">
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
        <text class="text-label-sm text-text-muted">或</text>
        <view class="h-[1px] flex-1 bg-outline-variant" />
      </view>

      <!-- WeChat Login -->
      <wd-button block type="success" size="large" round @click="handleWechatLogin">
        <wd-icon name="chat" size="20px" color="#fff" />
        <text class="ml-sm">微信一键登录</text>
      </wd-button>

      <!-- Quick Experience -->
      <view class="mt-lg flex justify-center">
        <text class="text-body-md text-primary opacity-80" @click="quickExperience">
          免登录体验
        </text>
      </view>
    </view>

    <!-- Agreement -->
    <view class="mt-xl flex items-center gap-xs">
      <wd-checkbox v-model="agreed" shape="square" />
      <text class="text-label-sm text-text-muted" @click="agreed = !agreed">
        我已阅读并同意
        <text class="text-primary">《用户协议》</text>与<text class="text-primary">《隐私政策》</text>
      </text>
    </view>
  </view>
</template>
