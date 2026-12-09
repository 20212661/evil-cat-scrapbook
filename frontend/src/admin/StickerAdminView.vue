<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import { adminApi } from '@/api/admin'
import type { Sticker } from '@/api/types'
import ImageUploader from '@/admin/components/ImageUploader.vue'

const items = ref<Sticker[]>([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    items.value = await adminApi.stickers.list()
  } catch (e) {
    ElMessage.error((e as Error).message || '加载失败')
  } finally {
    loading.value = false
  }
}
onMounted(load)

const blank = (): Sticker => ({ name: '', mood: '', imageUrl: '', downloads: 0, sortOrder: items.value.length })
const dialog = ref(false)
const editing = ref<Sticker>(blank())
const saving = ref(false)

function openCreate() {
  editing.value = blank()
  dialog.value = true
}
function openEdit(s: Sticker) {
  editing.value = { ...s }
  dialog.value = true
}

async function save() {
  if (!editing.value.imageUrl) { ElMessage.warning('先上传贴纸图片'); return }
  if (!editing.value.name.trim()) { ElMessage.warning('给贴纸起个名字'); return }
  saving.value = true
  try {
    if (editing.value.id) await adminApi.stickers.update(editing.value.id, editing.value)
    else await adminApi.stickers.create(editing.value)
    ElMessage.success('已保存')
    dialog.value = false
    await load()
  } catch (e) {
    ElMessage.error((e as Error).message || '保存失败')
  } finally {
    saving.value = false
  }
}

async function remove(s: Sticker) {
  try {
    await ElMessageBox.confirm(`确定删除「${s.name}」吗？`, '删除贴纸', { confirmButtonText: '删除', cancelButtonText: '算了', type: 'warning' })
  } catch {
    return
  }
  try {
    await adminApi.stickers.remove(s.id!)
    ElMessage.success('已删除')
    await load()
  } catch (e) {
    ElMessage.error((e as Error).message || '删除失败')
  }
}

async function move(s: Sticker, dir: -1 | 1) {
  const list = [...items.value]
  const i = list.findIndex((x) => x.id === s.id)
  const j = i + dir
  if (i < 0 || j < 0 || j >= list.length) return
  ;[list[i], list[j]] = [list[j], list[i]]
  items.value = list
  try {
    for (const [idx, x] of list.entries()) {
      if (x.sortOrder !== idx) await adminApi.stickers.update(x.id!, { sortOrder: idx })
    }
  } catch (e) {
    ElMessage.error((e as Error).message || '排序失败')
    await load()
  }
}
</script>

<template>
  <div v-loading="loading">
    <div class="mb-4 flex flex-wrap items-center gap-3">
      <p class="cute text-[13px] text-ink-faint">透明背景的 PNG 或 SVG 效果最好。共 {{ items.length }} 张。</p>
      <div class="ml-auto">
        <el-button type="primary" @click="openCreate">＋ 添加贴纸</el-button>
      </div>
    </div>

    <div class="grid grid-cols-2 gap-3 sm:grid-cols-3 sm:gap-5 xl:grid-cols-5 2xl:grid-cols-6">
      <div v-for="s in items" :key="s.id" class="admin-card group flex flex-col items-center rounded-md bg-[var(--color-card)] p-4 pb-2 shadow-[var(--shadow-card)]">
        <img :src="s.imageUrl" :alt="s.name" class="aspect-square w-full max-w-[130px] object-contain transition-transform duration-300 group-hover:-rotate-6 group-hover:scale-105">
        <p class="hand mt-2 text-[18px] leading-tight text-ink">{{ s.name }}</p>
        <p class="cute mt-0.5 text-[11px] text-ink-faint">#{{ s.mood || '未分类' }} · 被拿走 {{ s.downloads }} 次</p>
        <div class="mt-3 flex w-full flex-wrap items-center gap-x-2 gap-y-1 border-t border-dashed border-[var(--color-line)] pt-2">
          <el-button size="small" type="primary" link @click="openEdit(s)">✎ 编辑</el-button>
          <span class="order-last flex basis-full items-center justify-center rounded-full bg-[var(--color-paper-deep)] p-0.5 sm:order-none sm:ml-auto sm:inline-flex sm:basis-auto">
            <button type="button" class="sort-btn" title="往前挪" aria-label="往前挪" @click="move(s, -1)">‹</button>
            <button type="button" class="sort-btn" title="往后挪" aria-label="往后挪" @click="move(s, 1)">›</button>
          </span>
          <el-button size="small" type="danger" link class="ml-auto sm:ml-0" @click="remove(s)">删除</el-button>
        </div>
      </div>
    </div>

    <el-dialog v-model="dialog" :title="editing.id ? '编辑贴纸' : '添加贴纸'" width="min(600px, 94vw)" destroy-on-close>
      <div class="grid gap-4 sm:grid-cols-[220px_1fr]">
        <div>
          <span class="cute text-[13px] text-ink-soft">图片</span>
          <div class="mt-1">
            <ImageUploader :model-value="editing.imageUrl" type="image" hint="PNG / SVG" @update:model-value="(v: string) => (editing.imageUrl = v)" />
          </div>
        </div>
        <el-form label-position="top" class="min-w-0">
          <el-form-item label="名字">
            <el-input v-model="editing.name" maxlength="100" placeholder="本喵觉得可以" />
          </el-form-item>
          <el-form-item label="情绪分类">
            <el-input v-model="editing.mood" maxlength="64" placeholder="点赞 / 生气 / 睡觉 …" />
          </el-form-item>
          <el-form-item label="排序（越小越靠前）">
            <el-input-number v-model="editing.sortOrder" :min="0" class="!w-full" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
