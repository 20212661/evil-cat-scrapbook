<script setup lang="ts">
/**
 * 可视化手账编辑器（Fabric.js 6）
 * 左：素材（照片 / 贴纸 / 胶带 / 文字 / 印章）  中：720×960 的手账页  右：选中对象的属性
 * 布局序列化成 JSON 存到后端，再次打开可以继续编辑；前台用同一个 JSON 渲染成只读页面。
 */
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref, shallowRef, watch } from 'vue'
import { onBeforeRouteLeave, useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import * as fabric from 'fabric'
import { adminApi } from '@/api/admin'
import type { DiaryEntry, Photo, Sticker } from '@/api/types'
import { formatDateWithWeekday } from '@/utils/format'
import { FONT_CUTE, FONT_HAND, FONT_LATIN, INK, PAGE_H, PAGE_W, ROSE } from '@/constants/scrapbook'
import { enableCjkWrap } from '@/utils/fabricText'
import ScrapbookViewer from '@/components/scrapbook/ScrapbookViewer.vue'

type ToolTab = 'photo' | 'sticker' | 'tape' | 'text' | 'stamp'
const TOOLS: { value: ToolTab; label: string }[] = [
  { value: 'photo', label: '照片' },
  { value: 'sticker', label: '贴纸' },
  { value: 'tape', label: '胶带' },
  { value: 'text', label: '文字' },
  { value: 'stamp', label: '印章' },
]
interface TapeStyle { name: string; color: string; pattern: 'dots' | 'stripes' | 'diag' | 'grid' }

const PAPERS = [
  { name: '手账纸白', color: '#F6F0E4' },
  { name: '复古牛皮', color: '#F0DFC2' },
  { name: '豆沙粉', color: '#F7E6E3' },
  { name: '鼠尾草绿', color: '#ECEFDF' },
  { name: '奶白', color: '#FCF8F0' },
]
const TAPES: TapeStyle[] = [
  { name: '豆沙波点', color: '#DBA3A0', pattern: 'dots' },
  { name: '鼠尾草条纹', color: '#A8B59A', pattern: 'stripes' },
  { name: '牛皮斜纹', color: '#E5CFAD', pattern: 'diag' },
  { name: '奶黄波点', color: '#F4DEA6', pattern: 'dots' },
  { name: '灰格纹', color: '#CFC2AD', pattern: 'grid' },
]
const FONTS = [
  { label: '手写体', value: FONT_HAND },
  { label: '可爱体', value: FONT_CUTE },
  { label: '英文手写', value: FONT_LATIN },
  { label: '楷体', value: '"KaiTi", "STKaiti", serif' },
  { label: '系统默认', value: 'sans-serif' },
]

const route = useRoute()
const router = useRouter()
const id = Number(route.params.id)

const entry = ref<DiaryEntry | null>(null)
const photos = ref<Photo[]>([])
const stickers = ref<Sticker[]>([])

const canvasEl = ref<HTMLCanvasElement>()
const stage = ref<HTMLDivElement>()
let canvas: fabric.Canvas | null = null
let ro: ResizeObserver | null = null

const toolTab = ref<ToolTab>('photo')
const zoom = ref(0.6)
const paperColor = ref('#F6F0E4')
const brushOn = ref(false)
const dirty = ref(false)
const saving = ref(false)
const active = shallowRef<fabric.FabricObject | null>(null)

// ---------- 历史（撤销 / 重做）----------
const history = ref<string[]>([])
const redoStack = ref<string[]>([])
let busy = false // 载入 / 还原过程中不记历史
let commitTimer: number | undefined

const canUndo = computed(() => history.value.length > 1)
const canRedo = computed(() => redoStack.value.length > 0)

function snapshot() {
  return JSON.stringify(canvas!.toObject())
}
function pushHistory() {
  if (busy || !canvas) return
  history.value.push(snapshot())
  if (history.value.length > 80) history.value.shift()
  redoStack.value = []
  dirty.value = true
}
/** 用户的一次操作完成：立即标记脏、稍后（防抖）记一条历史。
 *  还原布局（busy）时 Fabric 会触发 object:added，这些不能进历史，否则会把重做栈清掉。 */
function commit() {
  if (busy || !canvas) return
  dirty.value = true
  window.clearTimeout(commitTimer)
  commitTimer = window.setTimeout(pushHistory, 80)
}
async function restore(json: string) {
  busy = true
  try {
    await canvas!.loadFromJSON(json)
    enableCjkWrap(canvas!, json)
    canvas!.discardActiveObject()
    canvas!.renderAll()
  } finally {
    busy = false
  }
  syncPanel()
}
async function undo() {
  if (!canUndo.value) return
  window.clearTimeout(commitTimer)
  redoStack.value.push(history.value.pop()!)
  await restore(history.value[history.value.length - 1])
  dirty.value = true
}
async function redo() {
  const s = redoStack.value.pop()
  if (!s) return
  history.value.push(s)
  await restore(s)
  dirty.value = true
}

// ---------- 属性面板 ----------
const common = reactive({ angle: 0, scale: 1, opacity: 1 })
type Align = 'left' | 'center' | 'right'
const textProps = reactive({ text: '', fontSize: 30, fontFamily: FONT_HAND, fill: INK, textAlign: 'left' as Align, lineHeight: 1.4 })

const isText = computed(() => active.value instanceof fabric.IText)
function imgSrc(o: fabric.FabricObject) {
  return o instanceof fabric.FabricImage ? (o.getSrc?.() ?? '') : ''
}
const kindLabel = computed(() => {
  const o = active.value
  if (!o) return ''
  if (o instanceof fabric.Group) return '印章 / 组合'
  if (o instanceof fabric.IText) return '文字'
  if (o instanceof fabric.FabricImage) {
    const src = imgSrc(o)
    if (src.startsWith('data:')) return '胶带'
    if (src.includes('/stickers/')) return '贴纸'
    return '照片'
  }
  if (o instanceof fabric.Path) return '涂鸦笔迹'
  return '形状'
})

function syncPanel() {
  const o = canvas?.getActiveObject() ?? null
  active.value = o
  if (!o) return
  common.angle = Math.round(o.angle)
  common.scale = Number(o.scaleX.toFixed(2))
  common.opacity = Number(o.opacity.toFixed(2))
  if (isText.value) {
    const t = o as fabric.IText
    textProps.text = t.text
    textProps.fontSize = t.fontSize ?? 30
    textProps.fontFamily = t.fontFamily ?? FONT_HAND
    textProps.fill = typeof t.fill === 'string' ? t.fill : INK
    const a = t.textAlign ?? 'left'
    textProps.textAlign = a === 'center' || a === 'right' ? a : 'left'
    textProps.lineHeight = t.lineHeight ?? 1.4
  }
}
function applyAngle() { active.value?.set({ angle: common.angle }); canvas?.requestRenderAll() }
function applyScale() { active.value?.set({ scaleX: common.scale, scaleY: common.scale }); canvas?.requestRenderAll() }
function applyOpacity() { active.value?.set({ opacity: common.opacity }); canvas?.requestRenderAll() }
function applyText() {
  const t = active.value
  if (!(t instanceof fabric.IText)) return
  t.set({
    text: textProps.text,
    fontSize: textProps.fontSize,
    fontFamily: textProps.fontFamily,
    fill: textProps.fill,
    textAlign: textProps.textAlign,
    lineHeight: textProps.lineHeight,
  })
  canvas?.requestRenderAll()
}

function layer(dir: 'up' | 'down' | 'top' | 'bottom') {
  const o = active.value
  if (!o || !canvas) return
  if (dir === 'up') canvas.bringObjectForward(o)
  else if (dir === 'down') canvas.sendObjectBackwards(o)
  else if (dir === 'top') canvas.bringObjectToFront(o)
  else canvas.sendObjectToBack(o)
  canvas.requestRenderAll()
  commit()
}
async function duplicate() {
  const o = active.value
  if (!o || !canvas) return
  const copy = await o.clone()
  copy.set({ left: (o.left ?? 0) + 24, top: (o.top ?? 0) + 24 })
  canvas.add(copy)
  canvas.setActiveObject(copy)
  canvas.requestRenderAll()
  commit()
}
function removeActive() {
  const o = active.value
  if (!o || !canvas) return
  canvas.remove(o)
  canvas.discardActiveObject()
  canvas.requestRenderAll()
  commit()
}

// ---------- 添加素材 ----------
function centerOf(o: fabric.FabricObject) {
  const w = (o.width ?? 0) * (o.scaleX ?? 1)
  const h = (o.height ?? 0) * (o.scaleY ?? 1)
  o.set({ left: (PAGE_W - w) / 2, top: (PAGE_H - h) / 2 })
}

/** @param shadow 照片带一点投影，贴纸和胶带不带 */
async function addImage(url: string, target = 320, shadow = true) {
  if (!canvas) return
  try {
    const img = await fabric.FabricImage.fromURL(url)
    const s = target / Math.max(img.width ?? target, img.height ?? target)
    img.set({ scaleX: s, scaleY: s })
    if (shadow) {
      img.shadow = new fabric.Shadow({ color: 'rgba(81,66,59,0.3)', blur: 16, offsetX: 4, offsetY: 8 })
    }
    centerOf(img)
    canvas.add(img)
    canvas.setActiveObject(img)
    canvas.requestRenderAll()
    commit()
  } catch {
    ElMessage.error('这张图加载失败')
  }
}

function tapeSvg(t: TapeStyle) {
  let pat = ''
  if (t.pattern === 'dots') {
    pat = Array.from({ length: 10 }, (_, i) => `<circle cx='${14 + i * 24}' cy='${30}' r='4' fill='rgba(255,255,255,0.75)'/>`).join('')
      + Array.from({ length: 9 }, (_, i) => `<circle cx='${26 + i * 24}' cy='${14}' r='3' fill='rgba(255,255,255,0.55)'/><circle cx='${26 + i * 24}' cy='${46}' r='3' fill='rgba(255,255,255,0.55)'/>`).join('')
  } else if (t.pattern === 'stripes') {
    pat = Array.from({ length: 8 }, (_, i) => `<rect x='${10 + i * 30}' y='0' width='8' height='60' fill='rgba(255,255,255,0.5)'/>`).join('')
  } else if (t.pattern === 'diag') {
    pat = Array.from({ length: 14 }, (_, i) => `<path d='M${i * 20 - 30},60 l60,-60' stroke='rgba(255,255,255,0.45)' stroke-width='5'/>`).join('')
  } else {
    pat = Array.from({ length: 7 }, (_, i) => `<rect x='${8 + i * 34}' y='0' width='2' height='60' fill='rgba(81,66,59,0.25)'/>`).join('')
      + `<rect x='0' y='29' width='240' height='2' fill='rgba(81,66,59,0.25)'/>`
  }
  const svg = `<svg xmlns='http://www.w3.org/2000/svg' width='240' height='60' viewBox='0 0 240 60'>`
    + `<path d='M0,8 L8,0 L232,1 L240,9 L238,30 L240,52 L230,60 L7,59 L0,51 L2,30 Z' fill='${t.color}'/>${pat}</svg>`
  return `data:image/svg+xml;charset=utf-8,${encodeURIComponent(svg)}`
}
const tapePreview = (t: TapeStyle) => tapeSvg(t)

async function addTape(t: TapeStyle) {
  if (!canvas) return
  const img = await fabric.FabricImage.fromURL(tapeSvg(t), {}, { scaleX: 0.5, scaleY: 0.5, angle: -6 })
  centerOf(img)
  canvas.add(img)
  canvas.setActiveObject(img)
  canvas.requestRenderAll()
  commit()
}

function addText(kind: 'hand' | 'body' | 'latin') {
  if (!canvas) return
  const cfg = {
    hand: { text: '双击改字', fontSize: 46, fontFamily: FONT_HAND, fill: INK, width: 560, lineHeight: 1.25 },
    body: { text: '在这里写正文……', fontSize: 22, fontFamily: FONT_CUTE, fill: '#6B615A', width: 520, lineHeight: 1.7 },
    latin: { text: 'my little diary', fontSize: 40, fontFamily: FONT_LATIN, fill: ROSE, width: 420, lineHeight: 1.1 },
  }[kind]
  const t = new fabric.Textbox(cfg.text, {
    left: 80, top: PAGE_H * 0.42, width: cfg.width, fontSize: cfg.fontSize, fontFamily: cfg.fontFamily,
    fill: cfg.fill, lineHeight: cfg.lineHeight, splitByGrapheme: kind !== 'latin',
  })
  canvas.add(t)
  canvas.setActiveObject(t)
  canvas.requestRenderAll()
  commit()
}

function addBodyFromEntry() {
  if (!canvas || !entry.value?.content) return
  const t = new fabric.Textbox(entry.value.content, {
    left: 84, top: PAGE_H * 0.45, width: PAGE_W - 168, fontSize: 22, fontFamily: FONT_CUTE, fill: INK, lineHeight: 1.8,
    splitByGrapheme: true,
  })
  canvas.add(t)
  canvas.setActiveObject(t)
  canvas.requestRenderAll()
  commit()
}

function addStamp() {
  if (!canvas) return
  const text = formatDateWithWeekday(entry.value?.diaryDate)
  const frame = new fabric.Rect({ width: 230, height: 58, fill: 'transparent', stroke: ROSE, strokeWidth: 3, rx: 8, ry: 8 })
  const tb = new fabric.Textbox(text, { left: 0, top: 13, width: 230, fontSize: 28, fontFamily: FONT_HAND, fill: ROSE, textAlign: 'center' })
  const g = new fabric.Group([frame, tb], { left: 70, top: PAGE_H - 130, angle: -6 })
  canvas.add(g)
  canvas.setActiveObject(g)
  canvas.requestRenderAll()
  commit()
}

function toggleBrush() {
  if (!canvas) return
  brushOn.value = !brushOn.value
  canvas.isDrawingMode = brushOn.value
  if (brushOn.value) {
    const brush = new fabric.PencilBrush(canvas)
    brush.color = INK
    brush.width = 4
    canvas.freeDrawingBrush = brush
  } else {
    canvas.discardActiveObject()
  }
}

// ---------- 页面 ----------
function setPaper(color: string) {
  if (!canvas) return
  canvas.backgroundColor = color
  canvas.requestRenderAll()
  commit()
}

function setZoom(z: number) {
  zoom.value = Math.round(z * 100) / 100
  if (!canvas) return
  canvas.setZoom(zoom.value)
  canvas.setDimensions({ width: Math.round(PAGE_W * zoom.value), height: Math.round(PAGE_H * zoom.value) })
}
function zoomBy(d: number) { setZoom(zoom.value + d) }
function fitZoom() {
  if (!stage.value) return
  const z = Math.min((stage.value.clientWidth - 72) / PAGE_W, (stage.value.clientHeight - 72) / PAGE_H, 1.25)
  setZoom(Math.max(0.2, z))
}

/** 初始版式：拍立得 + 胶带 + 标题 + 日期印章 + 一张贴纸 */
async function buildStarter(e: DiaryEntry) {
  if (!canvas) return
  busy = true
  try {
    canvas.clear()
    canvas.backgroundColor = paperColor.value
    let y = 80
    if (e.mediaType === 'image' && e.mediaUrl) {
      try {
        const img = await fabric.FabricImage.fromURL(e.mediaUrl)
        const s = Math.min(500 / (img.width ?? 500), 380 / (img.height ?? 380))
        img.set({ scaleX: s, scaleY: s })
        img.shadow = new fabric.Shadow({ color: 'rgba(81,66,59,0.3)', blur: 16, offsetX: 4, offsetY: 8 })
        const w = (img.width ?? 0) * s
        const h = (img.height ?? 0) * s
        const x = (PAGE_W - w) / 2
        const frame = new fabric.Rect({
          left: x - 20, top: y - 20, width: w + 40, height: h + 40 + 34, fill: '#FFFDF8', rx: 2, ry: 2,
          shadow: new fabric.Shadow({ color: 'rgba(81,66,59,0.28)', blur: 18, offsetX: 6, offsetY: 10 }),
        })
        img.set({ left: x, top: y })
        const tape = await fabric.FabricImage.fromURL(tapeSvg(TAPES[0]), {}, { scaleX: 0.5, scaleY: 0.5, angle: -7 })
        tape.set({ left: PAGE_W / 2 - 60, top: y - 40 })
        canvas.add(frame, img, tape)
        y += h + 110
      } catch {
        /* 图片加载失败就跳过 */
      }
    }
    const title = new fabric.Textbox(e.title, {
      left: 84, top: y, width: PAGE_W - 168, fontSize: 50, fontFamily: FONT_HAND, fill: INK, lineHeight: 1.2,
      splitByGrapheme: true,
    })
    canvas.add(title)
    const date = formatDateWithWeekday(e.diaryDate)
    const frame = new fabric.Rect({ width: 230, height: 58, fill: 'transparent', stroke: ROSE, strokeWidth: 3, rx: 8, ry: 8 })
    const tb = new fabric.Textbox(date, { left: 0, top: 13, width: 230, fontSize: 28, fontFamily: FONT_HAND, fill: ROSE, textAlign: 'center' })
    canvas.add(new fabric.Group([frame, tb], { left: 70, top: PAGE_H - 130, angle: -6 }))
    const stickerUrl = stickers.value[0]?.imageUrl || '/stickers/paw.svg'
    try {
      const st = await fabric.FabricImage.fromURL(stickerUrl)
      const ss = 170 / Math.max(st.width ?? 170, st.height ?? 170)
      st.set({ scaleX: ss, scaleY: ss, left: PAGE_W - 230, top: PAGE_H - 230, angle: 10 })
      canvas.add(st)
    } catch {
      /* ignore */
    }
    canvas.renderAll()
  } finally {
    busy = false
  }
}

async function resetPage() {
  if (!entry.value) return
  try {
    await ElMessageBox.confirm('重置会清掉页面上所有东西，恢复成初始版式。确定吗？', '重置页面', {
      confirmButtonText: '重置', cancelButtonText: '算了', type: 'warning',
    })
  } catch {
    return
  }
  await buildStarter(entry.value)
  syncPanel()
  commit()
}

// ---------- 预览 / 保存 ----------
const previewOpen = ref(false)
const previewJson = ref('')
function openPreview() {
  if (!canvas) return
  canvas.discardActiveObject()
  previewJson.value = JSON.stringify(canvas.toObject())
  previewOpen.value = true
}

async function save(publish: boolean) {
  if (!canvas || saving.value) return
  saving.value = true
  try {
    canvas.discardActiveObject()
    canvas.renderAll()
    const json = JSON.stringify(canvas.toObject())
    const preview = canvas.toDataURL({ format: 'jpeg', quality: 0.86, multiplier: 1 })
    const saved = await adminApi.diary.saveLayout(id, json, preview)
    if (publish && !saved.published) await adminApi.diary.publish(id, true)
    entry.value = saved
    dirty.value = false
    ElMessage.success(publish ? '已保存并发表，前台立刻可见' : '手账已保存')
  } catch (e) {
    ElMessage.error((e as Error).message || '保存失败')
  } finally {
    saving.value = false
  }
}

// ---------- 键盘 ----------
function onKey(e: KeyboardEvent) {
  const t = e.target as HTMLElement | null
  const inField = !!t && (t.tagName === 'INPUT' || t.tagName === 'TEXTAREA' || t.isContentEditable)
  const mod = e.ctrlKey || e.metaKey
  const key = e.key.toLowerCase()
  if (mod && key === 'z' && !inField) { e.preventDefault(); if (e.shiftKey) redo(); else undo(); return }
  if (mod && key === 'y' && !inField) { e.preventDefault(); redo(); return }
  if (mod && key === 'd' && !inField && active.value) { e.preventDefault(); duplicate(); return }
  if ((e.key === 'Delete' || e.key === 'Backspace') && !inField && active.value) {
    const editing = active.value instanceof fabric.IText && active.value.isEditing
    if (!editing) { e.preventDefault(); removeActive() }
  }
}

// ---------- 生命周期 ----------
onMounted(async () => {
  try {
    await Promise.all([
      document.fonts.load('46px "Ma Shan Zheng"'),
      document.fonts.load('22px "ZCOOL KuaiLe"'),
      document.fonts.load('40px "Caveat"'),
    ])
  } catch { /* 字体没加载到也能编辑，只是预览字体会回退 */ }

  canvas = new fabric.Canvas(canvasEl.value, {
    width: PAGE_W, height: PAGE_H, backgroundColor: paperColor.value, preserveObjectStacking: true,
  })
  canvas.on('selection:created', syncPanel)
  canvas.on('selection:updated', syncPanel)
  canvas.on('selection:cleared', syncPanel)
  canvas.on('object:modified', () => { syncPanel(); commit() })
  canvas.on('object:added', commit)
  canvas.on('object:removed', commit)
  canvas.on('text:editing:exited', () => { syncPanel(); commit() })

  const [e, ps, ss] = await Promise.all([adminApi.diary.get(id), adminApi.photos.list(), adminApi.stickers.list()])
  entry.value = e
  photos.value = ps
  stickers.value = ss

  if (e.layoutJson) {
    busy = true
    try {
      await canvas.loadFromJSON(e.layoutJson)
      enableCjkWrap(canvas, e.layoutJson)
    } catch {
      await buildStarter(e)
      dirty.value = true
    } finally {
      busy = false
    }
  } else {
    await buildStarter(e)
    dirty.value = true
  }
  const bg = canvas.backgroundColor
  paperColor.value = typeof bg === 'string' ? bg : '#F6F0E4'
  canvas.renderAll()

  await nextTick()
  fitZoom()
  history.value = [snapshot()]
  if (stage.value && 'ResizeObserver' in window) {
    ro = new ResizeObserver(() => fitZoom())
    ro.observe(stage.value)
  }
  window.addEventListener('keydown', onKey)
})

onBeforeUnmount(() => {
  window.removeEventListener('keydown', onKey)
  ro?.disconnect()
  window.clearTimeout(commitTimer)
  canvas?.dispose()
  canvas = null
})

// 有未保存的修改时，离开前确认
onBeforeRouteLeave(async (_to, _from, next) => {
  if (!dirty.value) return next()
  try {
    await ElMessageBox.confirm('这一页还有没保存的修改，离开就没了。确定离开？', '还没保存', {
      confirmButtonText: '不保存，离开', cancelButtonText: '留下来', type: 'warning',
    })
    next()
  } catch {
    next(false)
  }
})

watch(toolTab, (t) => { if (t !== 'text' && brushOn.value) toggleBrush() })
</script>

<template>
  <div class="flex flex-col rounded-md bg-[var(--color-card)] shadow-[var(--shadow-card)] lg:h-[calc(100vh-150px)] lg:min-h-[560px] lg:overflow-hidden">
    <!-- 顶栏 -->
    <div class="flex flex-wrap items-center gap-2 border-b border-[var(--color-line)] px-3 py-2">
      <el-button size="small" @click="router.push('/admin/diary')">← 日记列表</el-button>
      <el-button size="small" @click="router.push(`/admin/diary/${id}/edit`)">改文字 / 换照片</el-button>
      <div class="mr-2 min-w-0">
        <p class="hand truncate text-[18px] leading-tight text-ink">{{ entry?.title || '手账编辑' }}</p>
        <p class="cute text-[11px] text-ink-faint">{{ entry?.diaryDate }} · 页面 {{ PAGE_W }} × {{ PAGE_H }}</p>
      </div>
      <el-button-group size="small">
        <el-button :disabled="!canUndo" title="Ctrl+Z" @click="undo">撤销</el-button>
        <el-button :disabled="!canRedo" title="Ctrl+Shift+Z" @click="redo">重做</el-button>
      </el-button-group>
      <el-select v-model="paperColor" size="small" class="!w-32" @change="setPaper">
        <el-option v-for="p in PAPERS" :key="p.color" :label="p.name" :value="p.color" />
      </el-select>
      <el-button-group size="small">
        <el-button @click="zoomBy(-0.1)">−</el-button>
        <el-button class="!w-16" title="适应窗口" @click="fitZoom">{{ Math.round(zoom * 100) }}%</el-button>
        <el-button @click="zoomBy(0.1)">＋</el-button>
      </el-button-group>
      <el-button size="small" :type="brushOn ? 'primary' : 'default'" @click="toggleBrush">✎ 涂鸦笔</el-button>
      <div class="ml-auto flex items-center gap-2">
        <span v-if="dirty" class="cute text-[12px] text-rose-deep">● 有未保存的修改</span>
        <span v-else-if="entry?.layoutJson" class="cute text-[12px] text-ink-faint">已保存</span>
        <el-button size="small" @click="openPreview">预览</el-button>
        <el-button size="small" type="primary" plain :loading="saving" @click="save(false)">保存</el-button>
        <el-button size="small" type="primary" :loading="saving" @click="save(true)">保存并发表</el-button>
      </div>
    </div>

    <div class="flex min-h-0 flex-1 flex-col lg:flex-row">
      <!-- 左：素材 -->
      <aside class="flex w-full max-h-[42vh] shrink-0 flex-col border-t border-[var(--color-line)] lg:order-1 lg:max-h-none lg:w-64 lg:border-t-0 lg:border-r">
        <div class="flex shrink-0 gap-1 border-b border-[var(--color-line)] px-2 py-1.5" role="tablist" aria-label="素材类型">
          <button
            v-for="t in TOOLS"
            :key="t.value"
            type="button"
            role="tab"
            :aria-selected="toolTab === t.value"
            class="cute flex-1 rounded-md px-1 py-1.5 text-[12px] leading-none transition-colors"
            :class="toolTab === t.value ? 'bg-[var(--color-ink)] text-[var(--color-paper)]' : 'text-ink-soft hover:bg-[var(--color-paper-deep)] hover:text-ink'"
            @click="toolTab = t.value"
          >
            {{ t.label }}
          </button>
        </div>
        <div class="min-h-0 flex-1 overflow-y-auto p-3">
          <template v-if="toolTab === 'photo'">
            <p class="cute mb-2 text-[12px] text-ink-faint">点一下就放到页面中间</p>
            <div class="grid grid-cols-4 gap-2 lg:grid-cols-2">
              <button v-if="entry?.mediaUrl && entry.mediaType === 'image'" type="button" class="mat relative" title="本篇日记的照片" @click="addImage(entry.mediaUrl, 340)">
                <img :src="entry.mediaUrl" alt="">
                <span class="absolute left-1 top-1 rounded bg-[var(--color-rose-deep)] px-1 text-[10px] leading-4 text-white">本篇</span>
              </button>
              <button v-for="p in photos" :key="p.id" type="button" class="mat" :title="p.title" @click="addImage(p.url, 340)">
                <img :src="p.url" :alt="p.title" loading="lazy">
              </button>
            </div>
            <p class="cute mt-3 text-[12px] leading-relaxed text-ink-faint">照片不够？去 <RouterLink to="/admin/photos" class="link-hand" target="_blank">照片墙</RouterLink> 上传。</p>
          </template>

          <template v-else-if="toolTab === 'sticker'">
            <div class="grid grid-cols-6 gap-2 lg:grid-cols-3">
              <button v-for="s in stickers" :key="s.id" type="button" class="mat aspect-square p-1" :title="s.name" @click="addImage(s.imageUrl, 170, false)">
                <img :src="s.imageUrl" :alt="s.name" class="object-contain" loading="lazy">
              </button>
            </div>
          </template>

          <template v-else-if="toolTab === 'tape'">
            <div class="space-y-2">
              <button v-for="t in TAPES" :key="t.name" type="button" class="mat flex w-full items-center gap-3 !p-2" @click="addTape(t)">
                <img :src="tapePreview(t)" alt="" class="h-7 w-24 object-contain">
                <span class="cute text-[13px]">{{ t.name }}</span>
              </button>
            </div>
            <p class="cute mt-3 text-[12px] leading-relaxed text-ink-faint">胶带斜着贴在照片的角上最有感觉。选中后可以旋转、拉长。</p>
          </template>

          <template v-else-if="toolTab === 'text'">
            <div class="space-y-2">
              <el-button class="w-full" @click="addText('hand')">＋ 手写标题</el-button>
              <el-button class="w-full" @click="addText('body')">＋ 手账正文</el-button>
              <el-button class="w-full" @click="addText('latin')">＋ English</el-button>
              <el-button class="w-full" plain :disabled="!entry?.content" @click="addBodyFromEntry">＋ 把日记正文加进来</el-button>
            </div>
            <p class="cute mt-3 text-[12px] leading-relaxed text-ink-faint">
              双击文字可以直接改，右侧能改字号、字体、颜色。<br><br>
              小提示：如果没把正文放进页面，前台会在手账页下面自动显示日记正文；放了就不重复显示。
            </p>
          </template>

          <template v-else>
            <el-button class="w-full" @click="addStamp">＋ 日期印章</el-button>
            <p class="cute mt-3 text-[12px] leading-relaxed text-ink-faint">
              印章上的日期取自这篇日记的日期（{{ formatDateWithWeekday(entry?.diaryDate) }}）。要换日期，回「改文字」里改。
            </p>
          </template>
        </div>
      </aside>

      <!-- 中：画布 -->
      <div ref="stage" class="desk-stage h-[52vh] min-h-[300px] w-full shrink-0 overflow-auto lg:order-2 lg:h-auto lg:min-h-0 lg:flex-1">
        <div class="flex min-h-full min-w-full items-center justify-center">
          <canvas ref="canvasEl" class="!shadow-[var(--shadow-lift)]" />
        </div>
      </div>

      <!-- 右：属性 -->
      <aside class="flex w-full shrink-0 flex-col border-t border-[var(--color-line)] lg:order-3 lg:w-60 lg:border-t-0 lg:border-l">
        <p class="cute border-b border-[var(--color-line)] px-4 py-2 text-[12px] text-ink-faint">属性</p>
        <div v-if="!active" class="cute flex-1 overflow-y-auto p-4 text-[13px] leading-relaxed text-ink-soft">
          <div class="flex flex-col items-center pb-4 pt-2 text-center">
            <img src="/stickers/bowtie.png" alt="" class="w-20 -rotate-6 opacity-90">
            <p class="hand mt-2 text-[19px] leading-tight text-ink">点选页面上的东西</p>
            <p class="mt-1 text-[12px] text-ink-faint">选中后这里会出现它的属性</p>
          </div>
          <ul class="hidden space-y-2 rounded-md bg-[var(--color-paper)] p-3 lg:block">
            <li class="flex justify-between gap-2"><span>移动</span><span class="text-ink-faint">拖动</span></li>
            <li class="flex justify-between gap-2"><span>缩放</span><span class="text-ink-faint">拖四角</span></li>
            <li class="flex justify-between gap-2"><span>旋转</span><span class="text-ink-faint">拖上方小箭头</span></li>
          </ul>
          <p class="hidden mb-2 mt-4 text-[12px] text-ink-faint lg:block">快捷键</p>
          <ul class="hidden space-y-2 lg:block">
            <li class="flex items-center justify-between gap-2"><span>删除</span><kbd class="key">Delete</kbd></li>
            <li class="flex items-center justify-between gap-2"><span>撤销</span><span><kbd class="key">Ctrl</kbd> <kbd class="key">Z</kbd></span></li>
            <li class="flex items-center justify-between gap-2"><span>重做</span><span><kbd class="key">Ctrl</kbd> <kbd class="key">Shift</kbd> <kbd class="key">Z</kbd></span></li>
            <li class="flex items-center justify-between gap-2"><span>复制</span><span><kbd class="key">Ctrl</kbd> <kbd class="key">D</kbd></span></li>
          </ul>
        </div>
        <div v-else class="space-y-4 overflow-y-auto p-4">
          <p class="hand text-[18px] leading-tight text-ink">{{ kindLabel }}</p>

          <template v-if="isText">
            <label class="block">
              <span class="cute text-[12px] text-ink-soft">内容</span>
              <el-input v-model="textProps.text" type="textarea" :rows="3" @input="applyText" @change="commit" />
            </label>
            <label class="block">
              <span class="cute text-[12px] text-ink-soft">字号 {{ textProps.fontSize }}</span>
              <el-slider v-model="textProps.fontSize" :min="12" :max="120" @input="applyText" @change="commit" />
            </label>
            <label class="block">
              <span class="cute text-[12px] text-ink-soft">字体</span>
              <el-select v-model="textProps.fontFamily" size="small" class="!w-full" @change="(v: string) => { textProps.fontFamily = v; applyText(); commit() }">
                <el-option v-for="f in FONTS" :key="f.value" :label="f.label" :value="f.value" />
              </el-select>
            </label>
            <label class="flex items-center justify-between">
              <span class="cute text-[12px] text-ink-soft">颜色</span>
              <el-color-picker v-model="textProps.fill" size="small" @change="() => { applyText(); commit() }" />
            </label>
            <label class="flex items-center justify-between">
              <span class="cute text-[12px] text-ink-soft">对齐</span>
              <el-radio-group v-model="textProps.textAlign" size="small" @change="() => { applyText(); commit() }">
                <el-radio-button value="left">左</el-radio-button>
                <el-radio-button value="center">中</el-radio-button>
                <el-radio-button value="right">右</el-radio-button>
              </el-radio-group>
            </label>
            <label class="block">
              <span class="cute text-[12px] text-ink-soft">行距 {{ textProps.lineHeight.toFixed(1) }}</span>
              <el-slider v-model="textProps.lineHeight" :min="1" :max="2.5" :step="0.1" @input="applyText" @change="commit" />
            </label>
          </template>

          <label class="block">
            <span class="cute text-[12px] text-ink-soft">旋转 {{ common.angle }}°</span>
            <el-slider v-model="common.angle" :min="-180" :max="180" @input="applyAngle" @change="commit" />
          </label>
          <label class="block">
            <span class="cute text-[12px] text-ink-soft">大小 {{ Math.round(common.scale * 100) }}%</span>
            <el-slider v-model="common.scale" :min="0.1" :max="3" :step="0.02" @input="applyScale" @change="commit" />
          </label>
          <label class="block">
            <span class="cute text-[12px] text-ink-soft">不透明 {{ Math.round(common.opacity * 100) }}%</span>
            <el-slider v-model="common.opacity" :min="0.05" :max="1" :step="0.05" @input="applyOpacity" @change="commit" />
          </label>

          <div class="grid grid-cols-2 gap-2">
            <el-button size="small" @click="layer('up')">上移一层</el-button>
            <el-button size="small" @click="layer('down')">下移一层</el-button>
            <el-button size="small" @click="layer('top')">置顶</el-button>
            <el-button size="small" @click="layer('bottom')">置底</el-button>
          </div>
          <div class="grid grid-cols-2 gap-2">
            <el-button size="small" @click="duplicate">复制一份</el-button>
            <el-button size="small" type="danger" plain @click="removeActive">删除</el-button>
          </div>
          <el-button size="small" plain class="w-full" @click="resetPage">重置为初始版式</el-button>
        </div>
      </aside>
    </div>

    <el-dialog v-model="previewOpen" title="前台效果预览（和访客看到的一样）" width="min(540px, 94vw)" destroy-on-close>
      <ScrapbookViewer v-if="previewOpen" :layout-json="previewJson" />
    </el-dialog>
  </div>
</template>

<style scoped>
.mat {
  position: relative;
  overflow: hidden;
  border-radius: 6px;
  border: 2px dashed var(--color-line);
  background: var(--color-paper-deep);
  cursor: pointer;
  transition: transform 0.15s, border-color 0.15s;
}
.mat:hover {
  transform: translateY(-2px) rotate(-1deg);
  border-color: var(--color-rose-deep);
}
.mat img {
  display: block;
  width: 100%;
  aspect-ratio: 4 / 3;
  object-fit: cover;
}
.mat.aspect-square img {
  aspect-ratio: 1 / 1;
}
.desk-stage {
  background-color: var(--color-desk);
  background-image:
    radial-gradient(ellipse at 50% 0%, rgba(255, 255, 255, 0.35), transparent 60%),
    var(--grain-strong);
}
</style>
