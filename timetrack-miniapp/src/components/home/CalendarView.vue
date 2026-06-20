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
