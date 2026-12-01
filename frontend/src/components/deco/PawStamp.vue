<script setup lang="ts">
/** 猫爪盖章点赞：点一下，一枚猫爪"啪"地盖在按钮上，然后计数 +1。 */
import { ref, watch } from 'vue'
import PawIcon from '@/components/deco/PawIcon.vue'
import { publicApi } from '@/api/public'

const props = withDefaults(defineProps<{
  count: number
  type: 'diary' | 'photo'
  id: number
  label?: string
  /** 放在浅色拍立得上时用深色字 */
  onLight?: boolean
}>(), { label: '个爪', onLight: false })

const emit = defineEmits<{ (e: 'liked', count: number): void }>()

const local = ref(props.count)
watch(() => props.count, (v) => { local.value = v })

const busy = ref(false)
const stamps = ref<{ id: number; rot: number; x: number; y: number }[]>([])

async function stamp() {
  if (busy.value) return
  busy.value = true
  const id = Date.now()
  stamps.value.push({ id, rot: -32 + Math.random() * 64, x: (Math.random() - 0.5) * 28, y: (Math.random() - 0.5) * 12 })
  window.setTimeout(() => {
    stamps.value = stamps.value.filter((s) => s.id !== id)
  }, 900)
  try {
    const n = props.type === 'diary' ? await publicApi.likeDiary(props.id) : await publicApi.likePhoto(props.id)
    local.value = n
    emit('liked', n)
  } catch {
    /* 点赞失败不打扰访客 */
  } finally {
    window.setTimeout(() => { busy.value = false }, 500)
  }
}
</script>

<template>
  <button
    type="button"
    class="cute relative inline-flex items-center gap-1.5 rounded-full px-2.5 py-1 text-[15px] transition-colors"
    :class="onLight ? 'text-[#7B6A5F] hover:text-[#C48481]' : 'text-ink-soft hover:text-rose-deep'"
    :aria-label="`盖个猫爪，已有 ${local} ${label}`"
    :title="`盖个猫爪（${local}）`"
    @click.stop="stamp"
  >
    <span class="relative inline-block h-5 w-5">
      <PawIcon class="h-5 w-5 transition-transform group-hover:scale-110" />
      <span
        v-for="s in stamps"
        :key="s.id"
        class="stamp-anim absolute block h-8 w-8 text-rose-deep"
        :style="{ '--rot': `${s.rot}deg`, left: `${s.x}px`, top: `${s.y}px` }"
      >
        <PawIcon class="h-8 w-8" />
      </span>
    </span>
    <span class="tabular-nums">{{ local }}</span>
    <span class="hidden sm:inline">{{ label }}</span>
  </button>
</template>
