<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import { adminApi } from '@/api/admin'
import type { DiaryEntry, MediaType } from '@/api/types'
import { diaryCover, excerpt, formatDateWithWeekday, todayIso } from '@/utils/format'
import ImageUploader from '@/admin/components/ImageUploader.vue'
import WashiTape from '@/components/deco/WashiTape.vue'

const route = useRoute()
const router = useRouter()
const id = computed(() => (route.params.id ? Number(route.params.id) : null))

const blank = (): DiaryEntry => ({
  diaryDate: todayIso(),
  title: '',
  content: '',
  mood: '😺',
  weather: '☀️',
  mediaType: 'none',
  mediaUrl: '',
  previewUrl: null,
  layoutJson: null,
  likes: 0,
  published: false,
})

const form = reactive<DiaryEntry>(blank())
const loading = ref(false)
const saving = ref(false)

const MOODS = ['😺', '😻', '😴', '😋', '😈', '😤', '😾', '😢', '🤪', '😎', '🥱', '😐', '🙀', '💡']
const WEATHERS = ['☀️', '☁️', '🌧️', '⛈️', '❄️', '🌫️', '🌈', '🌙', '💨']

onMounted(async () => {
  if (!id.value) return
  loading.value = true
  try {
    const e = await adminApi.diary.get(id.value)
    Object.assign(form, e, { mediaUrl: e.mediaUrl ?? '' })
  } catch (err) {
    ElMessage.error((err as Error).message || '加载失败')
  } finally {
    loading.value = false
  }
})

const cover = computed(() => diaryCover(form))

function validate(): string | null {
  if (!form.title.trim()) return '标题还没写'
  if (!form.diaryDate) return '要选一个日期'
  return null
}

async function save(publish: boolean, goScrapbook = false) {
  const problem = validate()
  if (problem) {
    ElMessage.warning(problem)
    return
  }
  saving.value = true
  try {
    const payload: Partial<DiaryEntry> = { ...form, published: publish }
    const saved = id.value ? await adminApi.diary.update(id.value, payload) : await adminApi.diary.create(payload)
    if (goScrapbook) {
      router.push(`/admin/diary/${saved.id}/scrapbook`)
    } else {
      ElMessage.success('已保存')
      router.push('/admin/diary')
    }
  } catch (e) {
    ElMessage.error((e as Error).message || '保存失败')
  } finally {
    saving.value = false
  }
}

function setMediaType(t: MediaType) {
  form.mediaType = t
}
</script>

<template>
  <div v-loading="loading" class="grid gap-8 xl:grid-cols-[1fr_340px]">
    <section class="rounded-md bg-[var(--color-card)] p-6 shadow-[var(--shadow-card)]">
      <div class="grid grid-cols-[minmax(0,1fr)] gap-5 sm:grid-cols-[220px_minmax(0,1fr)]">
        <label class="block">
          <span class="cute text-[13px] text-ink-soft">日期</span>
          <el-date-picker v-model="form.diaryDate" type="date" value-format="YYYY-MM-DD" class="!w-full" />
        </label>
        <label class="block">
          <span class="cute text-[13px] text-ink-soft">天气</span>
          <div class="mt-1 flex flex-wrap gap-1">
            <button
              v-for="w in WEATHERS"
              :key="w"
              type="button"
              class="inline-flex h-9 w-9 items-center justify-center rounded-md border-2 text-[18px] transition-transform hover:-translate-y-0.5"
              :class="form.weather === w ? '-rotate-6 border-ink bg-[var(--color-sun)]' : 'border-transparent hover:border-[var(--color-line)]'"
              @click="form.weather = w"
            >
              {{ w }}
            </button>
          </div>
        </label>
        <label class="block sm:col-span-2">
          <span class="cute text-[13px] text-ink-soft">标题 <span class="text-ink-faint">（必填）</span></span>
          <el-input v-model="form.title" maxlength="200" show-word-limit placeholder="今天干了什么坏事" class="!mt-1" />
        </label>
        <div class="block sm:col-span-2">
          <span class="cute text-[13px] text-ink-soft">心情</span>
          <div class="mt-1 flex flex-wrap gap-1">
            <button
              v-for="m in MOODS"
              :key="m"
              type="button"
              class="inline-flex h-9 w-9 items-center justify-center rounded-md border-2 text-[18px] transition-transform hover:-translate-y-0.5"
              :class="form.mood === m ? '-rotate-6 border-ink bg-[var(--color-sun)]' : 'border-transparent hover:border-[var(--color-line)]'"
              @click="form.mood = m"
            >
              {{ m }}
            </button>
          </div>
        </div>
        <div class="block sm:col-span-2">
          <span class="cute text-[13px] text-ink-soft">正文 <span class="text-ink-faint">（空行会分段）</span></span>
          <el-input v-model="form.content" type="textarea" :rows="8" placeholder="慢慢写，本喵听着。" class="!mt-1" />
        </div>
        <div class="block sm:col-span-2">
          <span class="cute text-[13px] text-ink-soft">照片或视频</span>
          <div class="mt-1 flex flex-wrap items-center gap-4 rounded-md border-2 border-dashed border-[var(--color-line)] p-4">
            <el-radio-group :model-value="form.mediaType" @update:model-value="(v: string | number | boolean | undefined) => setMediaType(v as MediaType)">
              <el-radio-button value="none">不放</el-radio-button>
              <el-radio-button value="image">图片</el-radio-button>
              <el-radio-button value="video">视频</el-radio-button>
            </el-radio-group>
            <ImageUploader
              v-if="form.mediaType !== 'none'"
              class="min-w-0 max-w-full"
              :model-value="form.mediaUrl ?? ''"
              :type="form.mediaType === 'video' ? 'video' : 'image'"
              :hint="form.mediaType === 'video' ? '建议 1 分钟内，mp4 / webm' : '建议横向照片'"
              @update:model-value="(v: string) => { form.mediaUrl = v }"
            />
          </div>
        </div>
      </div>

      <div class="mt-6 flex flex-wrap items-center gap-3 border-t border-dashed border-[var(--color-line)] pt-5">
        <el-button :disabled="saving" @click="router.back()">返回</el-button>
        <el-button :disabled="saving" @click="save(form.published)">{{ id ? '保存修改' : '保存为草稿' }}</el-button>
        <el-button type="primary" plain :disabled="saving" @click="save(true)">保存并发表</el-button>
        <el-button type="primary" :disabled="saving" @click="save(form.published, true)">保存并去手账排版 →</el-button>
        <el-switch v-model="form.published" active-text="发表" inactive-text="草稿" class="ml-auto" />
      </div>
    </section>

    <!-- 预览 -->
    <aside class="xl:sticky xl:top-6 xl:self-start">
      <p class="cute mb-2 text-[13px] text-ink-faint">前台预览</p>
      <div class="relative mx-auto max-w-[300px]">
        <WashiTape tone="rose" class="absolute -top-3 left-1/2 z-[2] -translate-x-1/2" :width="96" :rotate="-4" />
        <div class="polaroid polaroid-tilt p-3 pb-4" style="--rot: -2deg">
          <img :src="cover" alt="" class="block aspect-[4/3] w-full bg-[var(--color-paper-deep)] object-cover">
          <div class="px-1 pt-3">
            <div class="cute flex items-center justify-between text-[13px] opacity-70">
              <span>{{ formatDateWithWeekday(form.diaryDate) }}</span>
              <span class="text-lg leading-none">{{ form.mood }} {{ form.weather }}</span>
            </div>
            <h3 class="hand mt-1 text-[26px] leading-tight">{{ form.title || '（标题）' }}</h3>
            <p class="cute mt-1 line-clamp-2 text-[14px] leading-relaxed opacity-75">{{ excerpt(form.content, 64) || '（正文）' }}</p>
          </div>
        </div>
      </div>
      <p class="cute mt-4 text-center text-[12px] text-ink-faint">
        {{ form.published ? '发表后前台立即可见' : '草稿只有后台能看到' }}
      </p>
    </aside>
  </div>
</template>
