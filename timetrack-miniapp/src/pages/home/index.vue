<template>
  <view class="page">
    <!-- Calendar -->
    <view class="calendar-card">
      <view class="calendar-header">
        <view class="month-nav">
          <text class="nav-btn" @tap="prevMonth">‹</text>
          <text class="month-title">{{ year }}年{{ month + 1 }}月</text>
          <text class="nav-btn" @tap="nextMonth">›</text>
        </view>
      </view>
      <view class="weekday-row">
        <text class="weekday" v-for="d in weekdays" :key="d">{{ d }}</text>
      </view>
      <view class="days-grid">
        <view v-for="(item, i) in days" :key="i" class="day-cell">
          <view v-if="!item.blank" class="day-circle" :class="dayClass(item.day)">
            <text class="day-text">{{ item.day }}</text>
            <view v-if="hasChecked(item.day) && !isToday(item.day)" class="dot"></view>
          </view>
        </view>
      </view>
    </view>

    <!-- Stats -->
    <view class="section">
      <view class="section-header">
        <text class="section-title">我的数据</text>
      </view>
      <view class="stats-grid">
        <view class="stat-card stat-green">
          <text class="stat-label">连续打卡 (天)</text>
          <text class="stat-value">12</text>
        </view>
        <view class="stat-card stat-blue">
          <text class="stat-label">本月打卡 (次)</text>
          <text class="stat-value">18</text>
        </view>
        <view class="stat-card stat-pink">
          <text class="stat-label">目标完成率</text>
          <text class="stat-value">92%</text>
        </view>
        <view class="stat-card stat-gray">
          <text class="stat-label">最长连续 (天)</text>
          <text class="stat-value">28</text>
        </view>
      </view>
    </view>

    <!-- Today Goals -->
    <view class="section">
      <text class="section-title">今日目标</text>
      <view class="goal-list">
        <view class="goal-card" v-for="goal in activeGoals" :key="goal.id">
          <view class="goal-info">
            <view class="goal-icon" :style="{ backgroundColor: goal.bgColor, color: goal.color }">
              <text class="icon-text">{{ goal.icon }}</text>
            </view>
            <view class="goal-detail">
              <text class="goal-name">{{ goal.name }}</text>
              <text class="goal-streak">已坚持 {{ goal.streak }} 天</text>
            </view>
          </view>
          <view class="checkin-btn" :class="{ checked: isChecked(goal.id) }" @tap="doCheckin(goal.id)">
            <text class="btn-text">{{ isChecked(goal.id) ? '已打卡 ✓' : '打卡' }}</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useGoalsStore } from '@/stores/goals'

const goalsStore = useGoalsStore()
const activeGoals = computed(() => goalsStore.activeGoals)
const weekdays = ['一', '二', '三', '四', '五', '六', '日']

const currentDate = ref(new Date())
const today = new Date()
const checkedGoals = ref<Set<string>>(new Set())

const year = computed(() => currentDate.value.getFullYear())
const month = computed(() => currentDate.value.getMonth())

function daysInMonth(y: number, m: number) {
  return new Date(y, m + 1, 0).getDate()
}

function firstDayOffset(y: number, m: number) {
  const day = new Date(y, m, 1).getDay()
  return day === 0 ? 6 : day - 1
}

const days = computed(() => {
  const result: { day: number; blank: boolean }[] = []
  const offset = firstDayOffset(year.value, month.value)
  const total = daysInMonth(year.value, month.value)
  for (let i = 0; i < offset; i++) result.push({ day: 0, blank: true })
  for (let d = 1; d <= total; d++) result.push({ day: d, blank: false })
  return result
})

function isToday(day: number) {
  return year.value === today.getFullYear() && month.value === today.getMonth() && day === today.getDate()
}

function hasChecked(day: number) {
  return day < today.getDate() && day > 0
}

function dayClass(day: number) {
  if (isToday(day)) return 'today'
  if (hasChecked(day)) return 'checked-day'
  return ''
}

function prevMonth() {
  currentDate.value = new Date(year.value, month.value - 1, 1)
}

function nextMonth() {
  currentDate.value = new Date(year.value, month.value + 1, 1)
}

function isChecked(goalId: string) {
  return checkedGoals.value.has(goalId)
}

function doCheckin(goalId: string) {
  checkedGoals.value.add(goalId)
}
</script>

<style scoped>
.page { padding: 24rpx; padding-bottom: 200rpx; }

.calendar-card {
  background: #ffffff;
  border-radius: 32rpx;
  padding: 24rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 8px 30px rgba(0,0,0,0.04);
}
.calendar-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24rpx; }
.month-nav { display: flex; align-items: center; gap: 16rpx; }
.nav-btn { font-size: 40rpx; color: #40493e; padding: 8rpx 16rpx; }
.month-title { font-size: 36rpx; font-weight: 600; color: #1a1c1a; }

.weekday-row { display: flex; margin-bottom: 16rpx; }
.weekday { flex: 1; text-align: center; font-size: 24rpx; color: #7F8C8D; }

.days-grid { display: flex; flex-wrap: wrap; }
.day-cell { width: 14.28%; display: flex; justify-content: center; padding: 8rpx 0; }
.day-circle {
  width: 64rpx; height: 64rpx; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  position: relative;
}
.day-text { font-size: 28rpx; color: #40493e; }
.today { background: #126d27; }
.today .day-text { color: #ffffff; font-weight: 500; }
.checked-day { background: #E8F5E9; }
.checked-day .day-text { color: #126d27; font-weight: 500; }
.dot { position: absolute; bottom: -4rpx; width: 12rpx; height: 12rpx; border-radius: 50%; background: #66BB6A; }

.section { margin-bottom: 24rpx; }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16rpx; }
.section-title { font-size: 36rpx; font-weight: 600; color: #1a1c1a; }

.stats-grid { display: flex; flex-wrap: wrap; gap: 16rpx; }
.stat-card {
  width: calc(50% - 8rpx); padding: 24rpx; border-radius: 16rpx;
  display: flex; flex-direction: column; justify-content: space-between; height: 192rpx;
  border: 1rpx solid rgba(255,255,255,0.5);
  box-shadow: 0 4px 20px rgba(0,0,0,0.02);
}
.stat-green { background: rgba(232,245,233,0.5); }
.stat-blue { background: rgba(225,245,254,0.5); }
.stat-pink { background: rgba(255,217,227,0.5); }
.stat-gray { background: rgba(233,232,229,0.5); }
.stat-label { font-size: 24rpx; color: #126d27; }
.stat-blue .stat-label { color: #006688; }
.stat-pink .stat-label { color: #9d3b63; }
.stat-gray .stat-label { color: #40493e; }
.stat-value { font-size: 56rpx; font-weight: 700; color: #126d27; }
.stat-blue .stat-value { color: #006688; }
.stat-pink .stat-value { color: #9d3b63; }
.stat-gray .stat-value { color: #1a1c1a; }

.goal-list { display: flex; flex-direction: column; gap: 16rpx; margin-top: 16rpx; }
.goal-card {
  background: #ffffff; border-radius: 16rpx; padding: 24rpx;
  display: flex; align-items: center; justify-content: space-between;
  box-shadow: 0 4px 20px rgba(0,0,0,0.03);
  border: 1rpx solid rgba(227,226,224,0.2);
}
.goal-info { display: flex; align-items: center; gap: 24rpx; }
.goal-icon { width: 96rpx; height: 96rpx; border-radius: 50%; display: flex; align-items: center; justify-content: center; }
.icon-text { font-size: 40rpx; }
.goal-detail { display: flex; flex-direction: column; }
.goal-name { font-size: 32rpx; font-weight: 500; color: #1a1c1a; }
.goal-streak { font-size: 24rpx; color: #7F8C8D; margin-top: 4rpx; }

.checkin-btn {
  padding: 16rpx 40rpx; border-radius: 9999rpx;
  background: linear-gradient(to right, #66BB6A, #66bb6a);
  box-shadow: 0 4px 10px rgba(102,187,106,0.3);
}
.checkin-btn .btn-text { color: #ffffff; font-size: 24rpx; }
.checked { background: #e3e2e0; box-shadow: none; }
.checked .btn-text { color: #7F8C8D; }
</style>
