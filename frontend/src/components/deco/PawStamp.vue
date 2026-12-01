<script setup lang="ts">
/** 猫爪盖章点赞：点一下，一枚猫爪"啪"地盖在按钮上，然后计数 +1。 */
import { ref, watch } from 'vue'
import PawIcon from '@/components/deco/PawIcon.vue'
import { publicApi } from '@/api/public'

const props = withDefaults(defineProps<{
  count: number
  type: 'diary' | 'photo' | 'video'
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
// 小彩蛋：盖章时飘出几颗小爱心和小鱼干
type Bit = { id: string; kind: 'heart' | 'fish'; dx: number; dy: number; rot: number; delay: number; size: number }
const bits = ref<Bit[]>([])
function burst(seed: number) {
  if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return
  const list: Bit[] = Array.from({ length: 6 }, (_, i) => ({
    id: `${seed}-${i}`,
    kind: i % 3 === 2 ? 'fish' : 'heart',
    dx: (Math.random() - 0.5) * 90,
    dy: -(38 + Math.random() * 46),
    rot: (Math.random() - 0.5) * 70,
    delay: Math.random() * 120,
    size: 12 + Math.random() * 8,
  }))
  bits.value.push(...list)
  window.setTimeout(() => {
    bits.value = bits.value.filter((b) => !b.id.startsWith(`${seed}-`))
  }, 1300)
}

async function stamp() {
  if (busy.value) return
  busy.value = true
  const id = Date.now()
  stamps.value.push({ id, rot: -32 + Math.random() * 64, x: (Math.random() - 0.5) * 28, y: (Math.random() - 0.5) * 12 })
  burst(id)
  window.setTimeout(() => {
    stamps.value = stamps.value.filter((s) => s.id !== id)
  }, 900)
  try {
    const n = props.type === 'diary' ? await publicApi.likeDiary(props.id)
      : props.type === 'video' ? await publicApi.likeVideo(props.id)
        : await publicApi.likePhoto(props.id)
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
    @click.stop.prevent="stamp"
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
      <span
        v-for="b in bits"
        :key="b.id"
        class="paw-bit pointer-events-none absolute left-1/2 top-1/2 block"
        :style="{ '--dx': `${b.dx}px`, '--dy': `${b.dy}px`, '--r': `${b.rot}deg`, width: `${b.size}px`, height: `${b.size}px`, animationDelay: `${b.delay}ms` }"
        aria-hidden="true"
      >
        <svg v-if="b.kind === 'heart'" viewBox="0 0 24 24" class="h-full w-full"><path d="M12 21 C5 15.5 2 12.2 2 8.3 2 5.4 4.3 3 7.1 3 9.1 3 10.9 4.2 12 6 13.1 4.2 14.9 3 16.9 3 19.7 3 22 5.4 22 8.3 22 12.2 19 15.5 12 21 Z" fill="#E68A9C" stroke="#51423B" stroke-width="1.6" stroke-linejoin="round" /></svg>
        <svg v-else viewBox="0 0 32 20" class="h-full w-[150%]"><path d="M3 10 Q10 2 20 4 Q26 6 28 10 Q26 14 20 16 Q10 18 3 10 Z M28 10 L31 5 L31 15 Z" fill="#A9C7DD" stroke="#51423B" stroke-width="1.6" stroke-linejoin="round" /><circle cx="22" cy="9" r="1.4" fill="#51423B" /></svg>
      </span>
    </span>
    <span class="tabular-nums">{{ local }}</span>
    <span class="hidden sm:inline">{{ label }}</span>
  </button>
</template>

<style scoped>
.paw-bit {
  opacity: 0;
  animation: paw-bit-fly 1.1s cubic-bezier(0.2, 0.7, 0.3, 1) forwards;
}
@keyframes paw-bit-fly {
  0% { opacity: 0; transform: translate(-50%, -50%) scale(0.3) rotate(0deg); }
  15% { opacity: 1; }
  70% { opacity: 1; }
  100% { opacity: 0; transform: translate(calc(-50% + var(--dx)), calc(-50% + var(--dy))) scale(1) rotate(var(--r)); }
}
</style>
