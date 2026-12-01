<script setup lang="ts">
import { useRoute } from 'vue-router'
import SiteHeader from './SiteHeader.vue'
import SiteFooter from './SiteFooter.vue'
import PaperSheet from './PaperSheet.vue'
import PeekingCat from '@/components/deco/PeekingCat.vue'

const route = useRoute()
</script>

<template>
  <div class="relative flex min-h-screen flex-col pb-14">
    <SiteHeader />
    <main class="relative mx-auto w-full max-w-5xl px-3 sm:px-6">
      <PaperSheet>
        <template #edge>
          <!-- 页面加载时，猫咪从纸的边缘探出脑袋 -->
          <PeekingCat v-if="route.name === 'home'" />
        </template>
        <RouterView v-slot="{ Component }">
          <Transition name="page" mode="out-in">
            <component :is="Component" :key="route.path" />
          </Transition>
        </RouterView>
      </PaperSheet>
    </main>
    <SiteFooter />
  </div>
</template>
