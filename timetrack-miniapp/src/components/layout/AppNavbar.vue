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
    <text class="text-headline-md text-primary">{{ title }}</text>
    <view class="w-10 h-10 flex items-center justify-center">
      <slot name="right" />
    </view>
  </view>
</template>
