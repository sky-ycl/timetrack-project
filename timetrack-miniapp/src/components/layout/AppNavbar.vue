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
    <view class="w-10 h-10 flex items-center justify-center" @click="goBack">
      <image v-if="showBack" src="/static/icons/arrow-left.svg" mode="aspectFit" style="width: 24px; height: 24px;" />
    </view>
    <text class="text-headline-md text-primary">{{ title }}</text>
    <view class="w-10 h-10 flex items-center justify-center">
      <slot name="right" />
    </view>
  </view>
</template>
