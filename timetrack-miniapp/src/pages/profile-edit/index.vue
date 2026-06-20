<template>
  <view class="page">
    <!-- Avatar -->
    <view class="avatar-section">
      <view class="avatar-wrap" @tap="changeAvatar">
        <image class="avatar" :src="avatarUrl" mode="aspectFill" />
        <view class="camera-badge">
          <text class="camera-icon">📷</text>
        </view>
      </view>
      <text class="avatar-hint">点击更换头像</text>
    </view>

    <!-- Basic Info -->
    <view class="form-card">
      <view class="form-group">
        <text class="form-label">昵称</text>
        <view class="input-wrap">
          <input class="form-input" v-model="nickname" placeholder="请输入昵称" />
        </view>
      </view>
      <view class="form-group">
        <view class="label-row">
          <text class="form-label">个性签名</text>
          <text class="char-count">{{ bio.length }}/100</text>
        </view>
        <view class="input-wrap">
          <textarea class="form-textarea" v-model="bio" placeholder="写下一句治愈自己的话吧..." maxlength="100" />
        </view>
      </view>
      <view class="form-group">
        <text class="form-label">性别</text>
        <view class="gender-row">
          <view class="gender-btn" :class="{ active: gender === 'male' }" @tap="gender = 'male'">
            <text>👦</text><text>男生</text>
          </view>
          <view class="gender-btn" :class="{ active: gender === 'female' }" @tap="gender = 'female'">
            <text>👧</text><text>女生</text>
          </view>
          <view class="gender-btn" :class="{ active: gender === 'secret' }" @tap="gender = 'secret'">
            <text>🔒</text><text>保密</text>
          </view>
        </view>
      </view>
    </view>

    <!-- Extra Info -->
    <view class="form-card">
      <view class="form-group">
        <text class="form-label">破壳日</text>
        <view class="input-wrap">
          <picker mode="date" :value="birthday" @change="birthday = $event.detail.value">
            <text class="form-input picker-text">{{ birthday || '选择日期' }}</text>
          </picker>
        </view>
      </view>
      <view class="form-group">
        <text class="form-label">常驻城市</text>
        <view class="input-wrap">
          <input class="form-input" v-model="city" placeholder="选择你的城市" />
        </view>
      </view>
    </view>

    <!-- Buttons -->
    <view class="btn-row">
      <view class="btn-cancel" @tap="goBack">
        <text class="btn-cancel-text">取消</text>
      </view>
      <view class="btn-save" @tap="handleSave">
        <text class="btn-save-text">保存修改</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const avatarUrl = ref('https://lh3.googleusercontent.com/aida-public/AB6AXuBtM5p4VnkCZdvP5166hA6CqcplLDJFU_ZJlZomJ09pyaSKFUhzDHJ_3WKtUCFL36ZQuL_PJo6dsrdXmJY0kPKkV-acMAqmBH6cCccqpuMpArCXivEoKoaVSPCyoyyi-F1s8H4vxfj4Jwl-T0gz69PbhEu4S3R1Eo_QDYt_Git205eJXoy71or-NINSggKHUh6w057rtRploTIrEKGPYSQ5TgXaoLDM1DBo5PwFWwHkQE7DWoJVMlvnNK666fMKKV9r_3F7lj3O4erN')
const nickname = ref('清晨拾叶')
const bio = ref('保持呼吸，慢一点也没关系。')
const gender = ref('female')
const birthday = ref('1998-05-20')
const city = ref('杭州市')

function changeAvatar() {
  uni.chooseImage({
    count: 1,
    success: (res) => {
      avatarUrl.value = res.tempFilePaths[0]
    }
  })
}

function goBack() {
  uni.navigateBack()
}

function handleSave() {
  uni.showToast({ title: '保存成功！', icon: 'success' })
  setTimeout(() => uni.navigateBack(), 1500)
}
</script>

<style scoped>
.page { padding: 24rpx; padding-bottom: 200rpx; }

.avatar-section { display: flex; flex-direction: column; align-items: center; padding: 24rpx 0; margin-bottom: 24rpx; }
.avatar-wrap { position: relative; width: 192rpx; height: 192rpx; border-radius: 50%; overflow: hidden; border: 4rpx solid #ffffff; box-shadow: 0 8px 30px rgba(0,0,0,0.04); }
.avatar { width: 100%; height: 100%; }
.camera-badge { position: absolute; bottom: 0; right: 0; background: #ffffff; border-radius: 50%; padding: 8rpx; box-shadow: 0 4px 12px rgba(0,0,0,0.1); }
.camera-icon { font-size: 32rpx; }
.avatar-hint { font-size: 24rpx; color: rgba(64,73,62,0.8); margin-top: 16rpx; }

.form-card {
  background: #ffffff; border-radius: 48rpx; padding: 32rpx; margin-bottom: 24rpx;
  box-shadow: 0 8px 30px rgba(0,0,0,0.04);
}
.form-group { margin-bottom: 32rpx; }
.form-group:last-child { margin-bottom: 0; }
.form-label { font-size: 24rpx; color: #40493e; margin-bottom: 12rpx; display: block; }
.label-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12rpx; }
.char-count { font-size: 24rpx; color: rgba(64,73,62,0.4); }
.char-count.warn { color: #ba1a1a; }

.input-wrap { background: #faf9f6; border-radius: 24rpx; border: 1rpx solid rgba(227,226,224,0.4); overflow: hidden; }
.form-input { width: 100%; padding: 20rpx 24rpx; font-size: 32rpx; color: #1a1c1a; }
.form-textarea { width: 100%; padding: 20rpx 24rpx; font-size: 28rpx; color: #1a1c1a; min-height: 120rpx; }
.picker-text { color: #1a1c1a; }

.gender-row { display: flex; gap: 16rpx; }
.gender-btn {
  flex: 1; padding: 20rpx; border-radius: 24rpx;
  background: #faf9f6; border: 1rpx solid rgba(227,226,224,0.4);
  display: flex; align-items: center; justify-content: center; gap: 8rpx;
  font-size: 28rpx; color: #40493e;
}
.gender-btn.active { background: #E8F5E9; border-color: #66bb6a; color: #126d27; }

.btn-row { display: flex; gap: 24rpx; position: fixed; bottom: 40rpx; left: 24rpx; right: 24rpx; }
.btn-cancel {
  width: 30%; padding: 24rpx; border-radius: 9999rpx;
  background: rgba(227,226,224,0.3); display: flex; align-items: center; justify-content: center;
}
.btn-cancel-text { font-size: 32rpx; font-weight: 500; color: #40493e; }
.btn-save {
  flex: 1; padding: 24rpx; border-radius: 9999rpx;
  background: linear-gradient(135deg, #66BB6A, #81C784);
  display: flex; align-items: center; justify-content: center; gap: 8rpx;
  box-shadow: 0 4px 15px rgba(102,187,106,0.3);
}
.btn-save-text { font-size: 32rpx; font-weight: 700; color: #ffffff; }
</style>
