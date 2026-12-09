<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import { adminApi } from '@/api/admin'
import type { CatVideo, VideoSource } from '@/api/types'
import ImageUploader from '@/admin/components/ImageUploader.vue'
import { MAX_VIDEO_MB, bilibiliEmbedUrl, formatDuration, parseBilibili, probeVideo } from '@/utils/video'
import { todayIso } from '@/utils/format'

const videos = ref<CatVideo[]>([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    videos.value = await adminApi.videos.list()
  } catch (e) {
    ElMessage.error((e as Error).message || '加载失败')
  } finally {
    loading.value = false
  }
}
onMounted(load)

const blank = (): CatVideo => ({
  title: '', description: '', sourceType: 'upload', videoUrl: null, bvid: null, biliPage: 1, coverUrl: null,
  durationSec: null, width: null, height: null, tagName: '', takenAt: todayIso(), likes: 0,
  sortOrder: videos.value.length, published: true,
})

const dialog = ref(false)
const editing = ref<CatVideo>(blank())
const saving = ref(false)
const biliInput = ref('')

function openCreate() {
  editing.value = blank()
  biliInput.value = ''
  dialog.value = true
}
function openEdit(v: CatVideo) {
  editing.value = { ...v }
  biliInput.value = v.bvid ? `https://www.bilibili.com/video/${v.bvid}/${v.biliPage > 1 ? `?p=${v.biliPage}` : ''}` : ''
  dialog.value = true
}
function setSource(s: VideoSource) {
  editing.value.sourceType = s
}

// ---------- 上传视频文件 ----------
const fileInput = ref<HTMLInputElement>()
const uploading = ref(false)
const progress = ref(0)
const stage = ref('')

async function onPick(e: Event) {
  const input = e.target as HTMLInputElement
  const file = input.files?.[0]
  input.value = ''
  if (!file) return
  if (!/\.(mp4|webm|mov)$/i.test(file.name)) {
    ElMessage.warning('只支持 mp4 / webm / mov 视频')
    return
  }
  if (file.size > MAX_VIDEO_MB * 1024 * 1024) {
    await ElMessageBox.alert(
      `这段视频有 ${(file.size / 1024 / 1024).toFixed(0)}MB，超过了 ${MAX_VIDEO_MB}MB 的上限。可以先用手机相册的「剪辑」裁短，或者用压缩工具压一下；很长的视频建议传到 B 站，再选「B 站链接」贴进来。`,
      '视频太大了',
      { confirmButtonText: '知道了' },
    ).catch(() => {})
    return
  }
  uploading.value = true
  progress.value = 0
  try {
    stage.value = '读取视频信息…'
    const info = await probeVideo(file)
    stage.value = '上传视频中…'
    const uploaded = await adminApi.upload(file, (p) => { progress.value = p })
    editing.value.videoUrl = uploaded.url
    editing.value.durationSec = info.duration ? Math.round(info.duration) : null
    editing.value.width = info.width
    editing.value.height = info.height
    if (info.cover) {
      stage.value = '保存封面…'
      const cover = await adminApi.upload(new File([info.cover], 'cover.jpg', { type: 'image/jpeg' }))
      editing.value.coverUrl = cover.url
    } else if (!editing.value.coverUrl) {
      ElMessage.info('这段视频的画面浏览器读不出来，没法自动截封面，可以在右边手动传一张。部分 iPhone 拍的 .mov 在电脑浏览器里可能放不了，建议转成 mp4。')
    }
    if (!editing.value.title.trim()) editing.value.title = file.name.replace(/\.[^.]+$/, '').slice(0, 60)
    ElMessage.success('视频传好了')
  } catch (err) {
    ElMessage.error((err as Error).message || '上传失败')
  } finally {
    uploading.value = false
    stage.value = ''
  }
}

// ---------- B 站链接 ----------
const parsedBili = computed(() => parseBilibili(biliInput.value))
const biliHint = computed(() => {
  if (!biliInput.value.trim()) return ''
  if (biliInput.value.includes('b23.tv')) return 'b23.tv 短链接解析不了，请在浏览器打开后复制地址栏的完整链接'
  return parsedBili.value ? `识别到 ${parsedBili.value.bvid}${parsedBili.value.page > 1 ? `（第 ${parsedBili.value.page} P）` : ''}` : '没找到 BV 号'
})

async function save() {
  const v = editing.value
  if (v.sourceType === 'upload' && !v.videoUrl) { ElMessage.warning('先上传一段视频'); return }
  if (v.sourceType === 'bilibili') {
    if (!parsedBili.value) { ElMessage.warning('请贴 B 站视频链接，或者直接填 BV 号'); return }
    v.bvid = parsedBili.value.bvid
    v.biliPage = parsedBili.value.page
  }
  if (!v.title.trim()) { ElMessage.warning('写个标题吧'); return }
  saving.value = true
  try {
    if (v.id) await adminApi.videos.update(v.id, v)
    else await adminApi.videos.create(v)
    ElMessage.success('已保存')
    dialog.value = false
    await load()
  } catch (e) {
    ElMessage.error((e as Error).message || '保存失败')
  } finally {
    saving.value = false
  }
}

async function remove(v: CatVideo) {
  try {
    await ElMessageBox.confirm(`确定删除「${v.title}」吗？`, '删除视频', { confirmButtonText: '删除', cancelButtonText: '算了', type: 'warning' })
  } catch {
    return
  }
  try {
    await adminApi.videos.remove(v.id!)
    ElMessage.success('已删除')
    await load()
  } catch (e) {
    ElMessage.error((e as Error).message || '删除失败')
  }
}

async function togglePublish(v: CatVideo) {
  try {
    await adminApi.videos.update(v.id!, { ...v, published: !v.published })
    v.published = !v.published
  } catch (e) {
    ElMessage.error((e as Error).message || '操作失败')
  }
}

async function move(v: CatVideo, dir: -1 | 1) {
  const list = [...videos.value]
  const i = list.findIndex((x) => x.id === v.id)
  const j = i + dir
  if (i < 0 || j < 0 || j >= list.length) return
  ;[list[i], list[j]] = [list[j], list[i]]
  videos.value = list
  try {
    await adminApi.videos.reorder(list.map((x, idx) => ({ id: x.id!, sortOrder: idx })))
  } catch (e) {
    ElMessage.error((e as Error).message || '排序失败')
    await load()
  }
}
</script>

<template>
  <div v-loading="loading">
    <div class="mb-4 flex flex-wrap items-center gap-3">
      <p class="cute text-[13px] text-ink-faint">
        共 {{ videos.length }} 段。上传的视频单个最多 {{ MAX_VIDEO_MB }}MB；更长的视频建议传到 B 站，再贴链接进来，省服务器空间和流量。
      </p>
      <div class="ml-auto">
        <el-button type="primary" @click="openCreate">＋ 添加视频</el-button>
      </div>
    </div>

    <div v-if="!loading && !videos.length" class="flex flex-col items-center rounded-md bg-[var(--color-card)] p-10 text-center shadow-[var(--shadow-card)]">
      <img src="/stickers/laptop.png" alt="" class="w-28 opacity-90">
      <p class="hand mt-2 text-[22px] text-ink">影院还没排片</p>
      <p class="cute mt-1 text-[13px] text-ink-faint">点右上角「添加视频」，上传一段本喵的录像，或者贴一条 B 站链接。</p>
    </div>

    <div class="grid grid-cols-1 gap-5 sm:grid-cols-2 xl:grid-cols-3 2xl:grid-cols-4">
      <div v-for="v in videos" :key="v.id" class="admin-card group relative rounded-md bg-[var(--color-card)] p-2.5 pb-2 shadow-[var(--shadow-card)]" :class="{ 'opacity-60': !v.published }">
        <div class="relative aspect-video overflow-hidden rounded-[3px] bg-[#2E2622]">
          <img v-if="v.coverUrl" :src="v.coverUrl" :alt="v.title" class="h-full w-full object-cover transition-transform duration-300 group-hover:scale-[1.02]">
          <div v-else class="flex h-full items-center justify-center bg-[var(--color-kraft)]"><img src="/stickers/huh.png" alt="" class="h-2/3 opacity-70"></div>
          <span v-if="v.sourceType === 'bilibili'" class="cute absolute left-2 top-2 rounded-full bg-[#FB7299] px-2 py-0.5 text-[11px] text-white">B站</span>
          <span v-if="!v.published" class="cute absolute right-2 top-2 rounded-full bg-[var(--color-sun)] px-2 py-0.5 text-[11px] text-[#51423B]">未发表</span>
          <span v-if="v.durationSec" class="cute absolute bottom-2 right-2 rounded-full bg-[rgba(46,38,34,0.75)] px-2 py-0.5 text-[11px] tabular-nums text-white">{{ formatDuration(v.durationSec) }}</span>
        </div>
        <p class="hand mt-2 truncate text-[18px] leading-tight text-ink">{{ v.title }}</p>
        <p class="cute mt-0.5 truncate text-[11px] text-ink-faint">
          {{ v.takenAt || '日期未填' }}<span v-if="v.tagName"> · #{{ v.tagName }}</span> · {{ v.likes }} 爪
        </p>
        <div class="mt-3 flex w-full items-center gap-2 border-t border-dashed border-[var(--color-line)] pt-2">
          <el-button size="small" type="primary" link @click="openEdit(v)">✎ 编辑</el-button>
          <el-button size="small" link @click="togglePublish(v)">{{ v.published ? '撤下' : '发表' }}</el-button>
          <span class="ml-auto inline-flex items-center rounded-full bg-[var(--color-paper-deep)] p-0.5">
            <button type="button" class="sort-btn" title="往前挪" aria-label="往前挪" @click="move(v, -1)">‹</button>
            <button type="button" class="sort-btn" title="往后挪" aria-label="往后挪" @click="move(v, 1)">›</button>
          </span>
          <el-button size="small" type="danger" link @click="remove(v)">删除</el-button>
        </div>
      </div>
    </div>

    <el-dialog v-model="dialog" :title="editing.id ? '编辑视频' : '添加视频'" width="min(760px, 94vw)" destroy-on-close :close-on-click-modal="!uploading">
      <el-radio-group :model-value="editing.sourceType" class="mb-4" @update:model-value="(v) => setSource(v as VideoSource)">
        <el-radio-button value="upload">上传视频文件</el-radio-button>
        <el-radio-button value="bilibili">B 站链接</el-radio-button>
      </el-radio-group>

      <div class="grid gap-5 sm:grid-cols-[300px_1fr]">
        <!-- 左：视频本身 + 封面 -->
        <div class="space-y-4">
          <template v-if="editing.sourceType === 'upload'">
            <div>
              <span class="cute text-[13px] text-ink-soft">视频文件</span>
              <video v-if="editing.videoUrl && !uploading" :src="editing.videoUrl" class="mt-1 block aspect-video w-full rounded bg-black" controls preload="metadata" />
              <button
                type="button"
                class="mt-1 flex w-full flex-col items-center justify-center rounded-md border-2 border-dashed border-[var(--color-line)] bg-[var(--color-paper)] px-4 py-5 text-center transition-colors hover:border-[var(--color-rose)]"
                :class="editing.videoUrl && !uploading ? '!mt-2 !py-2' : ''"
                :disabled="uploading"
                @click="fileInput?.click()"
              >
                <template v-if="uploading">
                  <span class="cute text-[13px] text-ink-soft">{{ stage }}</span>
                  <el-progress :percentage="progress" :stroke-width="10" class="mt-2 w-full" />
                </template>
                <template v-else-if="editing.videoUrl">
                  <span class="cute text-[13px] text-ink-soft">换一段视频</span>
                </template>
                <template v-else>
                  <img src="/stickers/box.png" alt="" class="w-16 opacity-80">
                  <span class="cute mt-1 text-[14px] text-ink">点这里选视频</span>
                  <span class="cute mt-0.5 text-[12px] text-ink-faint">mp4 / webm / mov，最多 {{ MAX_VIDEO_MB }}MB<br>会自动截一帧当封面</span>
                </template>
              </button>
              <input ref="fileInput" type="file" accept="video/mp4,video/webm,video/quicktime,.mp4,.webm,.mov" class="hidden" @change="onPick">
            </div>
          </template>

          <template v-else>
            <div>
              <span class="cute text-[13px] text-ink-soft">B 站视频链接（或 BV 号）</span>
              <el-input v-model="biliInput" class="!mt-1" placeholder="https://www.bilibili.com/video/BV1xx411c7mD/" clearable />
              <p v-if="biliHint" class="cute mt-1 text-[12px]" :class="parsedBili ? 'text-[#6F7D63]' : 'text-rose-deep'">{{ biliHint }}</p>
              <iframe
                v-if="parsedBili"
                :key="parsedBili.bvid + parsedBili.page"
                :src="bilibiliEmbedUrl({ bvid: parsedBili.bvid, biliPage: parsedBili.page }, false)"
                class="mt-2 block aspect-video w-full rounded bg-black"
                allowfullscreen
                sandbox="allow-scripts allow-same-origin allow-popups allow-presentation"
                title="B 站视频预览"
              />
            </div>
          </template>

          <div>
            <span class="cute text-[13px] text-ink-soft">封面 <span class="text-ink-faint">{{ editing.sourceType === 'upload' ? '（自动截取，可以换）' : '（B 站视频需要自己传一张）' }}</span></span>
            <div class="mt-1">
              <ImageUploader :model-value="editing.coverUrl ?? ''" type="image" hint="横图最好看" @update:model-value="(u: string) => (editing.coverUrl = u || null)" />
            </div>
          </div>
        </div>

        <!-- 右：文字信息 -->
        <el-form label-position="top" class="min-w-0">
          <el-form-item label="标题">
            <el-input v-model="editing.title" maxlength="200" placeholder="比如：凌晨三点的跑酷现场" />
          </el-form-item>
          <el-form-item label="说点什么（可空）">
            <el-input v-model="editing.description" type="textarea" :rows="3" maxlength="1000" placeholder="放映时显示在电视下面的字幕卡上" />
          </el-form-item>
          <div class="grid grid-cols-2 gap-3">
            <el-form-item label="拍摄日期">
              <el-date-picker v-model="editing.takenAt" type="date" value-format="YYYY-MM-DD" class="!w-full" />
            </el-form-item>
            <el-form-item label="分类标签">
              <el-input v-model="editing.tagName" maxlength="64" placeholder="捣蛋 / 睡觉 / 吃饭" />
            </el-form-item>
          </div>
          <el-form-item label="前台可见">
            <el-switch v-model="editing.published" active-text="发表" inactive-text="先藏着" />
          </el-form-item>
          <p v-if="editing.sourceType === 'upload' && editing.durationSec" class="cute text-[12px] text-ink-faint">
            时长 {{ formatDuration(editing.durationSec) }}<span v-if="editing.width"> · {{ editing.width }}×{{ editing.height }}</span>
          </p>
        </el-form>
      </div>
      <template #footer>
        <el-button :disabled="uploading" @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" :disabled="uploading" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
