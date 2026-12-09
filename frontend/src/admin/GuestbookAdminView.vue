<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import { adminApi } from '@/api/admin'
import type { GuestbookMessage } from '@/api/types'
import { formatDateTime } from '@/utils/format'

const rows = ref<GuestbookMessage[]>([])
const total = ref(0)
const page = ref(1)
const PAGE_SIZE = 10
const tab = ref<'all' | 'pending' | 'approved'>('all')
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const r = await adminApi.guestbook.page({
      page: page.value,
      size: PAGE_SIZE,
      approved: tab.value === 'all' ? null : tab.value === 'approved',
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
watch([page, tab], load)

function switchTab(t: 'all' | 'pending' | 'approved') {
  tab.value = t
  page.value = 1
}

async function toggleApprove(row: GuestbookMessage) {
  try {
    const saved = await adminApi.guestbook.update(row.id!, { ...row, approved: row.approved })
    row.approved = saved.approved
    ElMessage.success(saved.approved ? '已通过，前台可见' : '已撤下')
  } catch (e) {
    row.approved = !row.approved
    ElMessage.error((e as Error).message || '操作失败')
  }
}

const replyDialog = ref(false)
const replying = ref<GuestbookMessage | null>(null)
const replyText = ref('')
const saving = ref(false)

function openReply(row: GuestbookMessage) {
  replying.value = row
  replyText.value = row.reply ?? ''
  replyDialog.value = true
}

async function saveReply() {
  if (!replying.value) return
  saving.value = true
  try {
    const saved = await adminApi.guestbook.update(replying.value.id!, { ...replying.value, reply: replyText.value })
    Object.assign(replying.value, saved)
    ElMessage.success('回复已保存')
    replyDialog.value = false
  } catch (e) {
    ElMessage.error((e as Error).message || '保存失败')
  } finally {
    saving.value = false
  }
}

async function remove(row: GuestbookMessage) {
  try {
    await ElMessageBox.confirm('确定删除这封信吗？', '删除来信', { confirmButtonText: '删除', cancelButtonText: '算了', type: 'warning' })
  } catch {
    return
  }
  try {
    await adminApi.guestbook.remove(row.id!)
    ElMessage.success('已删除')
    if (rows.value.length === 1 && page.value > 1) page.value -= 1
    else load()
  } catch (e) {
    ElMessage.error((e as Error).message || '删除失败')
  }
}

const STYLE: Record<string, string> = { letter: '信纸', postcard: '明信片', note: '便签' }
</script>

<template>
  <div>
    <el-tabs :model-value="tab" class="mb-2" @tab-change="(t: string | number) => switchTab(t as 'all' | 'pending' | 'approved')">
      <el-tab-pane label="全部" name="all" />
      <el-tab-pane label="待审核" name="pending" />
      <el-tab-pane label="已通过" name="approved" />
    </el-tabs>

    <el-table v-loading="loading" :data="rows" class="admin-table rounded-md bg-[var(--color-card)] shadow-[var(--shadow-card)]" empty-text="这里没有信">
      <el-table-column prop="nickname" label="署名" width="130" show-overflow-tooltip />
      <el-table-column label="内容" min-width="260">
        <template #default="{ row }">
          <p class="cute line-clamp-3 text-[14px] leading-relaxed">{{ row.content }}</p>
          <p v-if="row.reply" class="hand mt-1 text-[14px] text-rose-deep">回复：{{ row.reply }}</p>
        </template>
      </el-table-column>
      <el-table-column label="样式" width="86">
        <template #default="{ row }"><el-tag size="small" effect="plain">{{ STYLE[row.letterStyle] ?? row.letterStyle }}</el-tag></template>
      </el-table-column>
      <el-table-column label="时间" width="150">
        <template #default="{ row }"><span class="cute text-[12px] text-ink-soft">{{ formatDateTime(row.createdAt) }}</span></template>
      </el-table-column>
      <el-table-column label="通过" width="78">
        <template #default="{ row }">
          <el-switch :model-value="row.approved" @change="(v: string | number | boolean) => { row.approved = !!v; toggleApprove(row as GuestbookMessage) }" />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="170" fixed="right">
        <template #default="{ row }">
          <el-button size="small" plain @click="openReply(row as GuestbookMessage)">回复</el-button>
          <el-button size="small" type="danger" plain @click="remove(row as GuestbookMessage)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="mt-4 flex justify-end">
      <el-pagination v-model:current-page="page" :page-size="PAGE_SIZE" :total="total" layout="total, prev, pager, next" background />
    </div>

    <el-dialog v-model="replyDialog" title="以本喵的名义回复" width="min(520px, 94vw)">
      <div v-if="replying" class="mb-3 rounded-md bg-[var(--color-paper-deep)] p-3">
        <p class="cute text-[14px] leading-relaxed text-ink-soft">{{ replying.content }}</p>
        <p class="hand mt-1 text-right text-[14px]">—— {{ replying.nickname }}</p>
      </div>
      <el-input v-model="replyText" type="textarea" :rows="3" maxlength="1000" placeholder="没听见。喵。" show-word-limit />
      <template #footer>
        <el-button @click="replyDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveReply">保存回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>
