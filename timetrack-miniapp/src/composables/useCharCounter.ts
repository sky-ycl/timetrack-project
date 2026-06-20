import { ref, computed } from 'vue'

export function useCharCounter(max: number) {
  const text = ref('')

  const remaining = computed(() => max - text.value.length)
  const isOverLimit = computed(() => text.value.length > max)

  function update(value: string) {
    text.value = value.length > max ? value.slice(0, max) : value
  }

  return { text, remaining, isOverLimit, update }
}
