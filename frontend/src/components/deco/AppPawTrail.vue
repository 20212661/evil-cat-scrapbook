<script setup lang="ts">
/**
 * 鼠标移动时偶尔在纸上留下猫爪印：左右脚交替、朝向跟随移动方向，1.5 秒后淡出。
 * 触屏设备和"减少动态效果"模式下不启用。
 */
import { onBeforeUnmount, onMounted, ref } from 'vue'

interface Paw {
  id: number
  x: number
  y: number
  rot: number
  flip: boolean
  size: number
}

const paws = ref<Paw[]>([])
let nextId = 0
let last: { x: number; y: number } | null = null
let travelled = 0
let flip = false
const timers: number[] = []
const STEP = 120

function onMove(e: PointerEvent) {
  if (e.pointerType !== 'mouse') return
  const x = e.clientX
  const y = e.clientY
  if (!last) {
    last = { x, y }
    return
  }
  const dx = x - last.x
  const dy = y - last.y
  travelled += Math.hypot(dx, dy)
  if (travelled >= STEP) {
    travelled = 0
    flip = !flip
    const angle = (Math.atan2(dy, dx) * 180) / Math.PI
    const paw: Paw = { id: nextId++, x, y, rot: angle + (flip ? 28 : -28), flip, size: 15 + Math.random() * 6 }
    paws.value.push(paw)
    if (paws.value.length > 36) paws.value.shift()
    timers.push(window.setTimeout(() => {
      paws.value = paws.value.filter((p) => p.id !== paw.id)
    }, 1600))
  }
  last = { x, y }
}

onMounted(() => {
  if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return
  window.addEventListener('pointermove', onMove, { passive: true })
})
onBeforeUnmount(() => {
  window.removeEventListener('pointermove', onMove)
  timers.forEach((t) => clearTimeout(t))
})
</script>

<template>
  <svg
    v-for="p in paws"
    :key="p.id"
    class="paw-mark"
    viewBox="0 0 24 24"
    fill="currentColor"
    aria-hidden="true"
    :style="{
      left: `${p.x - p.size / 2}px`,
      top: `${p.y - p.size / 2}px`,
      width: `${p.size}px`,
      height: `${p.size}px`,
      '--rot': `${p.rot}deg`,
      scale: p.flip ? '-1 1' : '1 1',
    }"
  >
    <ellipse cx="12" cy="15.6" rx="5.4" ry="4.4" />
    <ellipse cx="5" cy="10.2" rx="2.1" ry="2.8" transform="rotate(-22 5 10.2)" />
    <ellipse cx="9.5" cy="6.3" rx="2.1" ry="2.9" transform="rotate(-7 9.5 6.3)" />
    <ellipse cx="14.6" cy="6.3" rx="2.1" ry="2.9" transform="rotate(7 14.6 6.3)" />
    <ellipse cx="19" cy="10.2" rx="2.1" ry="2.8" transform="rotate(22 19 10.2)" />
  </svg>
</template>
