<script setup lang="ts">
/**
 * 图片 / 视频上传：上传到后端 /api/admin/upload，回填 url（v-model）。
 * 支持点击选择和拖拽。
 */
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import type { UploadRequestOptions } from 'element-plus'
import { adminApi } from '@/api/admin'
import { MAX_VIDEO_MB } from '@/utils/video'

const props = withDefaults(defineProps<{
  modelValue: string
  type?: 'image' | 'video'
  hint?: string
}>(), { type: 'image', hint: '' })

const emit = defineEmits<{ (e: 'update:modelValue', v: string): void }>()

const uploading = ref(false)
const progress = ref(0)

function validate(file: File) {
  if (props.type === 'video') {
    if (!/\.(mp4|webm|mov)$/i.test(file.name)) {
      ElMessage.warning('只支持 mp4 / webm / mov 视频')
      return false
    }
  } else if (!/\.(jpe?g|png|webp|gif|svg)$/i.test(file.name)) {
    ElMessage.warning('只支持 jpg / png / webp / gif / svg 图片')
    return false
  }
  const limit = props.type === 'video' ? MAX_VIDEO_MB : 60
  if (file.size > limit * 1024 * 1024) {
    ElMessage.warning(props.type === 'video'
      ? `视频不能超过 ${MAX_VIDEO_MB}MB，长视频建议先压缩，或者传到 B 站后在「猫咪影院」里贴链接`
      : '文件不能超过 60MB')
    return false
  }
  return true
}

async function doUpload(options: UploadRequestOptions) {
  const file = options.file as File
  if (!validate(file)) return
  uploading.value = true
  progress.value = 0
  try {
    const res = await adminApi.upload(file, (p) => { progress.value = p })
    emit('update:modelValue', res.url)
    ElMessage.success('上传成功')
  } catch (e) {
    ElMessage.error((e as Error).message || '上传失败')
  } finally {
    uploading.value = false
  }
}

function clear() {
  emit('update:modelValue', '')
}
</script>

<template>
  <div>
    <div
      v-if="modelValue"
      class="group relative inline-block min-w-0 max-w-full overflow-hidden rounded-md border-2 border-dashed border-[var(--color-line)] bg-[var(--color-paper-deep)]"
      :class="type === 'video' ? 'w-[320px]' : 'w-[220px]'"
    >
      <video v-if="type === 'video'" :src="modelValue" controls class="block w-full" preload="metadata" />
      <img v-else :src="modelValue" alt="已上传的图片" class="block aspect-[4/3] w-full object-contain">
      <button
        type="button"
        class="absolute right-1 top-1 inline-flex h-6 w-6 items-center justify-center rounded-full bg-[rgba(81,66,59,0.7)] text-[12px] text-white opacity-0 transition-opacity group-hover:opacity-100"
        aria-label="移除"
        title="移除"
        @click="clear"
      >
        ✕
      </button>
    </div>

    <el-upload
      v-else
      drag
      :show-file-list="false"
      :http-request="doUpload"
      :accept="type === 'video' ? 'video/*' : 'image/*'"
      :disabled="uploading"
      class="inline-block!"
    >
      <div class="flex w-52 flex-col items-center justify-center gap-1 py-5 text-ink-soft">
        <span class="text-2xl">{{ uploading ? `${progress}%` : type === 'video' ? '▶' : '＋' }}</span>
        <span class="cute text-[13px]">{{ uploading ? '上传中…' : '点击或拖拽上传' }}</span>
        <span v-if="hint" class="text-[11px] text-ink-faint">{{ hint }}</span>
      </div>
    </el-upload>
  </div>
</template>
