<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import { adminApi } from '@/api/admin'
import type { CatProfile } from '@/api/types'
import ImageUploader from '@/admin/components/ImageUploader.vue'

const blank = (): CatProfile => ({
  name: '', englishName: '', avatarUrl: '', profession: '', hobbies: '', lifeGoal: '', catchphrase: '',
  bio: '', personalityTags: '', favoriteThings: '', fearThings: '', birthday: '',
})

const form = reactive<CatProfile>(blank())
const loading = ref(false)
const saving = ref(false)

onMounted(async () => {
  loading.value = true
  try {
    Object.assign(form, blank(), await adminApi.profile.get())
  } catch (e) {
    ElMessage.error((e as Error).message || '加载失败')
  } finally {
    loading.value = false
  }
})

async function save() {
  if (!form.name.trim()) { ElMessage.warning('名字不能为空'); return }
  saving.value = true
  try {
    await adminApi.profile.save(form)
    ElMessage.success('已保存，前台已更新')
  } catch (e) {
    ElMessage.error((e as Error).message || '保存失败')
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <div v-loading="loading" class="grid gap-6 xl:grid-cols-[300px_1fr]">
    <section class="rounded-md bg-[var(--color-card)] p-5 shadow-[var(--shadow-card)] xl:sticky xl:top-6 xl:self-start">
      <p class="cute mb-2 text-[13px] text-ink-soft">头像</p>
      <ImageUploader :model-value="form.avatarUrl" type="image" hint="正方形最好看" @update:model-value="(v: string) => (form.avatarUrl = v)" />
      <div v-if="form.avatarUrl" class="mt-4 overflow-hidden rounded-md border-4 border-white shadow" style="transform: rotate(-2deg)">
        <img :src="form.avatarUrl" alt="" class="aspect-square w-full object-cover">
        <p class="hand bg-white px-2 py-1 text-center text-[16px]" style="color: #51423B">{{ form.name || '（名字）' }}</p>
      </div>
    </section>

    <section class="rounded-md bg-[var(--color-card)] p-6 shadow-[var(--shadow-card)]">
      <el-form label-position="top" class="grid gap-x-6 sm:grid-cols-2">
        <el-form-item label="名字">
          <el-input v-model="form.name" maxlength="64" placeholder="邪恶小猫咪" />
        </el-form-item>
        <el-form-item label="英文名">
          <el-input v-model="form.englishName" maxlength="64" placeholder="Little Evil Cat" />
        </el-form-item>
        <el-form-item label="生日">
          <el-input v-model="form.birthday" maxlength="32" placeholder="2024-03-15" />
        </el-form-item>
        <el-form-item label="职业">
          <el-input v-model="form.profession" maxlength="128" placeholder="职业捣蛋鬼" />
        </el-form-item>
        <el-form-item label="爱好">
          <el-input v-model="form.hobbies" maxlength="255" placeholder="吃饭和睡觉" />
        </el-form-item>
        <el-form-item label="人生目标">
          <el-input v-model="form.lifeGoal" maxlength="255" placeholder="拥有吃不完的罐头。" />
        </el-form-item>
        <el-form-item label="口头禅" class="sm:col-span-2">
          <el-input v-model="form.catchphrase" maxlength="255" placeholder="喵？（假装无辜）" />
        </el-form-item>
        <el-form-item label="性格标签（用逗号分隔）" class="sm:col-span-2">
          <el-input v-model="form.personalityTags" maxlength="512" placeholder="傲娇,吃货,拆家小能手" />
        </el-form-item>
        <el-form-item label="喜欢的（用逗号分隔）">
          <el-input v-model="form.favoriteThings" type="textarea" :rows="2" maxlength="512" placeholder="罐头、纸箱、阳光" />
        </el-form-item>
        <el-form-item label="害怕的（用逗号分隔）">
          <el-input v-model="form.fearThings" type="textarea" :rows="2" maxlength="512" placeholder="吸尘器、洗澡水" />
        </el-form-item>
        <el-form-item label="自我介绍" class="sm:col-span-2">
          <el-input v-model="form.bio" type="textarea" :rows="5" maxlength="2000" show-word-limit placeholder="一只被捡回家的狸花猫……" />
        </el-form-item>
      </el-form>
      <div class="mt-2 flex justify-end">
        <el-button type="primary" size="large" :loading="saving" @click="save">保存资料</el-button>
      </div>
    </section>
  </div>
</template>
