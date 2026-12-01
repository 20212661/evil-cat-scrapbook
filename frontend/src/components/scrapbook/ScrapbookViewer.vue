<script setup lang="ts">
/**
 * 把后台手账编辑器保存的 Fabric.js JSON 渲染成一张只读的手账页。
 * 画布逻辑尺寸固定 720 × 960，按容器宽度等比缩放。
 */
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { PAGE_H, PAGE_W } from '@/constants/scrapbook'
import { enableCjkWrap } from '@/utils/fabricText'

const props = defineProps<{ layoutJson: string }>()

const wrap = ref<HTMLDivElement>()
const el = ref<HTMLCanvasElement>()
type FabricNS = typeof import('fabric')
let canvas: InstanceType<FabricNS['StaticCanvas']> | null = null
let fabricNS: FabricNS | null = null
let ro: ResizeObserver | null = null
let seq = 0

function fit() {
  if (!wrap.value || !canvas) return
  const scale = Math.min(1, wrap.value.clientWidth / PAGE_W)
  canvas.setZoom(scale)
  canvas.setDimensions({ width: Math.floor(PAGE_W * scale), height: Math.floor(PAGE_H * scale) })
}

async function render() {
  if (!el.value) return
  const mine = ++seq
  fabricNS ??= await import('fabric')
  if (mine !== seq) return
  // 等手写字体就绪，否则画布上的文字会用回退字体
  try { await document.fonts.ready } catch { /* ignore */ }
  canvas?.dispose()
  canvas = new fabricNS.StaticCanvas(el.value, { width: PAGE_W, height: PAGE_H, renderOnAddRemove: false, enableRetinaScaling: true })
  try {
    await canvas.loadFromJSON(props.layoutJson)
    if (mine !== seq) return
    enableCjkWrap(canvas, props.layoutJson)
    canvas.renderAll()
    fit()
  } catch (e) {
    console.error('手账布局渲染失败', e)
  }
}

onMounted(async () => {
  await render()
  if (wrap.value && 'ResizeObserver' in window) {
    ro = new ResizeObserver(() => fit())
    ro.observe(wrap.value)
  }
})
watch(() => props.layoutJson, render)
onBeforeUnmount(() => {
  seq++
  ro?.disconnect()
  canvas?.dispose()
  canvas = null
})
</script>

<template>
  <div ref="wrap" class="scrapbook-viewer flex w-full justify-center">
    <div class="mx-auto inline-block max-w-full overflow-hidden rounded-[3px] bg-[var(--color-paper-deep)] shadow-[var(--shadow-card)]">
      <canvas ref="el" class="block" />
    </div>
  </div>
</template>
