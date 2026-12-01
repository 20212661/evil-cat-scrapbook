<script setup lang="ts">
import { useRoute } from 'vue-router'
import SiteHeader from './SiteHeader.vue'
import SiteFooter from './SiteFooter.vue'
import PaperSheet from './PaperSheet.vue'
import PeekingCat from '@/components/deco/PeekingCat.vue'
import DeskDecor from './DeskDecor.vue'
import BackToTop from './BackToTop.vue'

const route = useRoute()
</script>

<template>
  <div class="relative flex min-h-screen flex-col pb-14">
    <DeskDecor />
    <SiteHeader />
    <main class="relative z-[1] mx-auto w-full max-w-6xl flex-1 px-3 sm:px-6">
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
    <BackToTop />
  </div>
</template>
