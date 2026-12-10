<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import { adminApi } from '@/api/admin'
import type { DiaryEntry } from '@/api/types'

const rows = ref<DiaryEntry[]>([])
const total = ref(0)
const page = ref(1)
const PAGE_SIZE = 10
const keyword = ref('')
const status = ref<boolean | null>(null)
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const r = await adminApi.diary.page({
      page: page.value,
      size: PAGE_SIZE,
      keyword: keyword.value.trim() || undefined,
      published: status.value,
    })
    rows.value = r.records
    total.value = r.total
  } catch (e) {
    ElMessage.error((e as Error).message || '加载失败')
  } finally {
    loading.value = false
  }
}

onMounted(load)
watch([page, status], load)

function search() {
  page.value = 1
  load()
}

async function togglePublish(row: DiaryEntry) {
  try {
    const saved = await adminApi.diary.publish(row.id!, row.published)
    row.published = saved.published
    ElMessage.success(saved.published ? '已发表，前台可见' : '已转为草稿，前台隐藏')
  } catch (e) {
    row.published = !row.published
    ElMessage.error((e as Error).message || '操作失败')
  }
}

async function remove(row: DiaryEntry) {
  try {
    await ElMessageBox.confirm(`确定删除「${row.title}」吗？手账版式也会一起删掉。`, '删除日记', {
      confirmButtonText: '删除',
      cancelButtonText: '算了',
      type: 'warning',
    })
  } catch {
    return
  }
  try {
    await adminApi.diary.remove(row.id!)
    ElMessage.success('已删除')
    if (rows.value.length === 1 && page.value > 1) page.value -= 1
    else load()
  } catch (e) {
    ElMessage.error((e as Error).message || '删除失败')
  }
}

function onStatusChange(v: boolean | '') {
  status.value = v === '' ? null : v
  page.value = 1
}
import PawIcon from '@/components/deco/PawIcon.vue'
import { diaryCover } from '@/utils/format'
// 有手账预览图或图片附件时才显示缩略图；视频日记显示心情占位
const hasThumb = (e: { previewUrl?: string | null; mediaUrl?: string | null; mediaType?: string | null }) => !diaryCover(e).startsWith('/stickers/')
</script>

<template>
  <div>
    <div class="mb-4 flex flex-wrap items-center gap-3">
      <el-input v-model="keyword" placeholder="搜标题或内容" clearable class="!w-full sm:!w-60" @keyup.enter="search" @clear="search" />
      <el-select :model-value="status ?? ''" placeholder="状态" clearable class="!w-32" @change="onStatusChange">
        <el-option label="已发表" :value="true" />
        <el-option label="草稿" :value="false" />
      </el-select>
      <el-button @click="search">搜索</el-button>
      <div class="ml-auto flex items-center gap-3">
        <span class="cute text-[13px] text-ink-faint">共 {{ total }} 篇</span>
        <RouterLink to="/admin/diary/new" custom v-slot="{ navigate }">
          <el-button type="primary" @click="navigate">＋ 写日记</el-button>
        </RouterLink>
      </div>
    </div>

    <el-table v-loading="loading" :data="rows" class="admin-table rounded-md bg-[var(--color-card)] shadow-[var(--shadow-card)]" empty-text="还没有日记，写一篇吧">
      <el-table-column label="封面" width="96">
        <template #default="{ row }">
          <div class="flex h-14 w-20 items-center justify-center overflow-hidden rounded-[3px] border-2 border-white bg-[var(--color-paper-deep)] shadow">
            <img v-if="hasThumb(row)" :src="diaryCover(row)" alt="" class="h-full w-full object-cover">
            <span v-else class="text-2xl">{{ row.mood || '📝' }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="diaryDate" label="日期" width="118" />
      <el-table-column label="标题" min-width="220" show-overflow-tooltip>
        <template #default="{ row }">
          <RouterLink :to="`/admin/diary/${row.id}/edit`" class="row-title hover:text-rose-deep">{{ row.title }}</RouterLink>
          <span v-if="!row.published" class="cute ml-2 rounded-full bg-[var(--color-sun)] px-2 py-0.5 align-middle text-[11px] text-[#51423B]">草稿</span>
        </template>
      </el-table-column>
      <el-table-column label="心情 / 天气" width="110">
        <template #default="{ row }"><span class="text-[18px]">{{ row.mood }} {{ row.weather }}</span></template>
      </el-table-column>
      <el-table-column label="版式" width="92">
        <template #default="{ row }">
          <el-tag :type="row.layoutJson ? 'success' : 'info'" size="small" effect="plain">{{ row.layoutJson ? '手账页' : '普通' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="猫爪" width="80">
        <template #default="{ row }"><span class="cute inline-flex items-center gap-1 text-ink-soft"><PawIcon class="h-3.5 w-3.5" />{{ row.likes }}</span></template>
      </el-table-column>
      <el-table-column label="发表" width="78">
        <template #default="{ row }">
          <el-switch :model-value="row.published" @change="(v: string | number | boolean) => { row.published = !!v; togglePublish(row as DiaryEntry) }" />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <div class="flex items-center gap-1">
            <RouterLink :to="`/admin/diary/${row.id}/scrapbook`" custom v-slot="{ navigate }">
              <el-button size="small" type="primary" round @click="navigate">✎ 手账</el-button>
            </RouterLink>
            <RouterLink :to="`/admin/diary/${row.id}/edit`" custom v-slot="{ navigate }">
              <el-button size="small" link class="!ml-2" @click="navigate">编辑</el-button>
            </RouterLink>
            <el-button size="small" type="danger" link @click="remove(row as DiaryEntry)">删除</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <div class="mt-4 flex justify-end">
      <el-pagination v-model:current-page="page" :page-size="PAGE_SIZE" :total="total" layout="total, prev, pager, next" background />
    </div>

    <p class="cute mt-4 text-[13px] leading-relaxed text-ink-faint">
      「手账」= 打开可视化编辑器，拖拽照片、贴纸、胶带和手写文字来排版这一页；没做手账版式的日记，前台会用默认版式展示。
    </p>
  </div>
</template>
