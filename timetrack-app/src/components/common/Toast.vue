<script setup lang="ts">
defineProps<{ message: string; show: boolean }>()
</script>

<template>
  <Teleport to="body">
    <div v-if="show" class="fixed bottom-24 left-1/2 -translate-x-1/2 bg-inverse-surface text-inverse-on-surface px-4 py-2 rounded-full text-label-sm z-[100] shadow-lg">
      {{ message }}
    </div>
  </Teleport>
</template>
