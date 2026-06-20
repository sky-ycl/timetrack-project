<script setup lang="ts">
import { onLaunch } from '@dcloudio/uni-app'

onLaunch(() => {
  console.log('App Launch')
})
</script>

<style>
/* 全局样式 */
page {
  background-color: #FAF9F6;
  font-family: 'Hanken Grotesk', sans-serif;
  -webkit-tap-highlight-color: transparent;
  min-height: 100vh;
}

/* 自定义样式 */
.glass-card {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 1);
}

.glass-header {
  background-color: rgba(250, 249, 246, 0.85);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
}

.ambient-shadow {
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.04);
}

.inner-glow {
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.8);
}

/* 隐藏滚动条 */
.scrollbar-hide::-webkit-scrollbar {
  display: none;
}
.scrollbar-hide {
  -ms-overflow-style: none;
  scrollbar-width: none;
}
</style>
