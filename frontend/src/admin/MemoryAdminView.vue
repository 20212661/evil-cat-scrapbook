<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import { adminApi } from '@/api/admin'
import type { MemoryItem, MilestoneType } from '@/api/types'
import ImageUploader from '@/admin/components/ImageUploader.vue'

const TYPES: { value: MilestoneType; label: string }[] = [
  { value: 'first_meeting', label: '第一次见面' },
  { value: 'first_home', label: '第一次到家' },
  { value: 'birthday', label: '生日' },
  { value: 'growth', label: '成长变化' },
  { value: 'other', label: '其他纪念' },
]

const items = ref<MemoryItem[]>([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    items.value = await adminApi.memories.list()
  } catch (e) {
    ElMessage.error((e as Error).message || '加载失败')
  } finally {
    loading.value = false
  }
}
onMounted(load)

const blank = (): MemoryItem => ({ title: '', memoryDate: null, description: '', photoUrl: '', milestoneType: 'growth', sortOrder: 0 })
const dialog = ref(false)
const editing = ref<MemoryItem>(blank())
const saving = ref(false)

function openCreate() {
  editing.value = blank()
  dialog.value = true
}
function openEdit(m: MemoryItem) {
  editing.value = { ...m }
  dialog.value = true
}

async function save() {
  if (!editing.value.title.trim()) { ElMessage.warning('写个纪念事项吧'); return }
  saving.value = true
  try {
    if (editing.value.id) await adminApi.memories.update(editing.value.id, editing.value)
    else await adminApi.memories.create(editing.value)
    ElMessage.success('已保存')
    dialog.value = false
    await load()
  } catch (e) {
    ElMessage.error((e as Error).message || '保存失败')
  } finally {
    saving.value = false
  }
}

async function remove(m: MemoryItem) {
  try {
    await ElMessageBox.confirm(`确定删除「${m.title}」吗？`, '删除纪念', { confirmButtonText: '删除', cancelButtonText: '算了', type: 'warning' })
  } catch {
    return
  }
  try {
    await adminApi.memories.remove(m.id!)
    ElMessage.success('已删除')
    await load()
  } catch (e) {
    ElMessage.error((e as Error).message || '删除失败')
  }
}
</script>

<template>
  <div v-loading="loading">
    <div class="mb-4 flex items-center justify-between">
      <p class="cute text-[13px] text-ink-faint">前台按日期正排成一条时间线。共 {{ items.length }} 条。</p>
      <el-button type="primary" @click="openCreate">＋ 添加纪念</el-button>
    </div>

    <el-table :data="items" class="admin-table rounded-md bg-[var(--color-card)] shadow-[var(--shadow-card)]" empty-text="还没有纪念 日">
      <el-table-column label="照片" width="92">
        <template #default="{ row }">
          <img v-if="row.photoUrl" :src="row.photoUrl" alt="" class="h-12 w-16 rounded-[3px] border-2 border-white object-cover shadow">
          <span v-else class="text-2xl">⚑</span>
        </template>
      </el-table-column>
      <el-table-column prop="memoryDate" label="日期" width="130" />
      <el-table-column label="事项" min-width="160">
        <template #default="{ row }"><span class="row-title">{{ row.title }}</span></template>
      </el-table-column>
      <el-table-column label="类型" width="120">
        <template #default="{ row }"><el-tag size="small" effect="plain">{{ TYPES.find((t) => t.value === row.milestoneType)?.label ?? row.milestoneType }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="description" label="描述" min-width="220" show-overflow-tooltip />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="primary" link @click="openEdit(row as MemoryItem)">✎ 编辑</el-button>
          <el-button size="small" type="danger" link @click="remove(row as MemoryItem)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" :title="editing.id ? '编辑纪念' : '添加纪念'" width="min(640px, 94vw)" destroy-on-close>
      <div class="grid gap-4 sm:grid-cols-[220px_1fr]">
        <div>
          <span class="cute text-[13px] text-ink-soft">照片</span>
          <div class="mt-1">
            <ImageUploader :model-value="editing.photoUrl" type="image" @update:model-value="(v: string) => (editing.photoUrl = v)" />
          </div>
        </div>
        <el-form label-position="top" class="min-w-0">
          <el-form-item label="事项">
            <el-input v-model="editing.title" maxlength="200" placeholder="第一次见面" />
          </el-form-item>
          <div class="grid grid-cols-2 gap-3">
            <el-form-item label="日期">
              <el-date-picker v-model="editing.memoryDate" type="date" value-format="YYYY-MM-DD" class="!w-full" />
            </el-form-item>
            <el-form-item label="类型">
              <el-select v-model="editing.milestoneType" class="!w-full">
                <el-option v-for="t in TYPES" :key="t.value" :label="t.label" :value="t.value" />
              </el-select>
            </el-form-item>
          </div>
          <el-form-item label="描述">
            <el-input v-model="editing.description" type="textarea" :rows="3" maxlength="2000" />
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
