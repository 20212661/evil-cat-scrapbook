<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import { adminApi } from '@/api/admin'
import type { Photo } from '@/api/types'
import ImageUploader from '@/admin/components/ImageUploader.vue'

const photos = ref<Photo[]>([])
const loading = ref(false)
const filter = ref<string>('')

const tags = computed(() => Array.from(new Set(photos.value.map((p) => p.tagName).filter((t): t is string => !!t))))
const shown = computed(() => photos.value.filter((p) => !filter.value || p.tagName === filter.value))

async function load() {
  loading.value = true
  try {
    photos.value = await adminApi.photos.list()
  } catch (e) {
    ElMessage.error((e as Error).message || '加载失败')
  } finally {
    loading.value = false
  }
}
onMounted(load)

const blank = (): Photo => ({
  title: '', backNote: '', url: '', takenAt: null, tagName: '', rotation: -2, width: 800, height: 600, likes: 0, sortOrder: photos.value.length,
})

const dialog = ref(false)
const editing = ref<Photo>(blank())
const saving = ref(false)

function openCreate() {
  editing.value = blank()
  dialog.value = true
}
function openEdit(p: Photo) {
  editing.value = { ...p, takenAt: p.takenAt }
  dialog.value = true
}

async function save() {
  if (!editing.value.url) { ElMessage.warning('先上传一张照片'); return }
  if (!editing.value.title.trim()) { ElMessage.warning('写个标题吧'); return }
  saving.value = true
  try {
    if (editing.value.id) await adminApi.photos.update(editing.value.id, editing.value)
    else await adminApi.photos.create(editing.value)
    ElMessage.success('已保存')
    dialog.value = false
    await load()
  } catch (e) {
    ElMessage.error((e as Error).message || '保存失败')
  } finally {
    saving.value = false
  }
}

async function remove(p: Photo) {
  try {
    await ElMessageBox.confirm(`确定删除「${p.title}」吗？`, '删除照片', { confirmButtonText: '删除', cancelButtonText: '算了', type: 'warning' })
  } catch {
    return
  }
  try {
    await adminApi.photos.remove(p.id!)
    ElMessage.success('已删除')
    await load()
  } catch (e) {
    ElMessage.error((e as Error).message || '删除失败')
  }
}

/** 上移 / 下移：交换排序后整体提交 */
async function move(p: Photo, dir: -1 | 1) {
  const list = [...photos.value]
  const i = list.findIndex((x) => x.id === p.id)
  const j = i + dir
  if (i < 0 || j < 0 || j >= list.length) return
  ;[list[i], list[j]] = [list[j], list[i]]
  photos.value = list
  try {
    await adminApi.photos.reorder(list.map((x, idx) => ({ id: x.id!, sortOrder: idx })))
  } catch (e) {
    ElMessage.error((e as Error).message || '排序失败')
    await load()
  }
}

function onUploaded(url: string) {
  editing.value.url = url
}
</script>

<template>
  <div v-loading="loading">
    <div class="mb-4 flex flex-wrap items-center gap-3">
      <el-radio-group v-model="filter">
        <el-radio-button value="">全部</el-radio-button>
        <el-radio-button v-for="t in tags" :key="t" :value="t">{{ t }}</el-radio-button>
      </el-radio-group>
      <span class="cute text-[13px] text-ink-faint">{{ photos.length }} 张</span>
      <div class="ml-auto">
        <el-button type="primary" @click="openCreate">＋ 添加照片</el-button>
      </div>
    </div>

    <p v-if="!loading && !photos.length" class="cute rounded-md bg-[var(--color-card)] p-8 text-center text-[14px] text-ink-faint shadow-[var(--shadow-card)]">
      照片墙还是空的。点「添加照片」上传第一张，翻到背面还可以写一句话。
    </p>

    <div class="grid grid-cols-2 gap-3 sm:grid-cols-3 sm:gap-5 xl:grid-cols-4 2xl:grid-cols-5">
      <div v-for="p in shown" :key="p.id" class="admin-card group relative rounded-md bg-[var(--color-card)] p-2.5 pb-2 shadow-[var(--shadow-card)]">
        <img :src="p.url" :alt="p.title" class="block aspect-[4/3] w-full rounded-[3px] object-cover transition-transform duration-300 group-hover:scale-[1.02]">
        <p class="hand mt-2 truncate text-[17px] leading-tight text-ink">{{ p.title }}</p>
        <p class="cute mt-0.5 truncate text-[11px] text-ink-faint">
          {{ p.takenAt || '日期未填' }}<span v-if="p.tagName"> · #{{ p.tagName }}</span> · {{ p.likes }} 爪
        </p>
        <p v-if="p.backNote" class="hand mt-1 line-clamp-1 text-[13px] italic text-ink-soft">“{{ p.backNote }}”</p>
        <div class="mt-3 flex w-full flex-wrap items-center gap-x-2 gap-y-1 border-t border-dashed border-[var(--color-line)] pt-2">
          <el-button size="small" type="primary" link @click="openEdit(p)">✎ 编辑</el-button>
          <span class="order-last flex basis-full items-center justify-center rounded-full bg-[var(--color-paper-deep)] p-0.5 sm:order-none sm:ml-auto sm:inline-flex sm:basis-auto">
            <button type="button" class="sort-btn" title="往前挪" aria-label="往前挪" @click="move(p, -1)">‹</button>
            <button type="button" class="sort-btn" title="往后挪" aria-label="往后挪" @click="move(p, 1)">›</button>
          </span>
          <el-button size="small" type="danger" link class="ml-auto sm:ml-0" @click="remove(p)">删除</el-button>
        </div>
      </div>
    </div>

    <el-dialog v-model="dialog" :title="editing.id ? '编辑照片' : '添加照片'" width="min(640px, 94vw)" destroy-on-close>
      <div class="grid gap-4 sm:grid-cols-[220px_1fr]">
        <div>
          <span class="cute text-[13px] text-ink-soft">照片</span>
          <div class="mt-1">
            <ImageUploader :model-value="editing.url" type="image" hint="建议横向，jpg / png / webp" @update:model-value="onUploaded" />
          </div>
        </div>
        <el-form label-position="top" class="min-w-0">
          <el-form-item label="标题（照片下方的一行字）">
            <el-input v-model="editing.title" maxlength="200" />
          </el-form-item>
          <el-form-item label="背面的手写记录（可空）">
            <el-input v-model="editing.backNote" type="textarea" :rows="2" maxlength="1000" placeholder="翻到背面能看到的话" />
          </el-form-item>
          <div class="grid grid-cols-2 gap-3">
            <el-form-item label="拍摄日期">
              <el-date-picker v-model="editing.takenAt" type="date" value-format="YYYY-MM-DD" class="!w-full" />
            </el-form-item>
            <el-form-item label="分类标签">
              <el-input v-model="editing.tagName" maxlength="64" placeholder="睡觉 / 捣蛋 / 日常" />
            </el-form-item>
            <el-form-item label="贴的角度（度）">
              <el-input-number v-model="editing.rotation" :min="-10" :max="10" :step="0.5" class="!w-full" />
            </el-form-item>
            <el-form-item label="宽 × 高（决定比例）">
              <div class="flex items-center gap-1">
                <el-input-number v-model="editing.width" :min="1" :controls="false" class="!w-full" />
                <span>×</span>
                <el-input-number v-model="editing.height" :min="1" :controls="false" class="!w-full" />
              </div>
            </el-form-item>
          </div>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
