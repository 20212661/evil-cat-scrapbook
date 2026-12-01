<script setup lang="ts">
/**
 * 黑线涂鸦猫（粗糙电脑涂鸦风），用 currentColor 描边，跟随主题墨色。
 * sit：坐着  sleep：睡着  carry：叼着一页纸跑了（404） box：钻箱子 run：跑酷
 */
withDefaults(defineProps<{ variant?: 'sit' | 'sleep' | 'carry' | 'box' | 'run' }>(), { variant: 'sit' })
</script>

<template>
  <svg viewBox="0 0 240 200" class="doodle block h-auto w-full" fill="none" stroke="currentColor" stroke-width="6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
    <template v-if="variant === 'sit'">
      <path d="M150,150 Q160,190 110,192 Q60,190 70,150 Z" fill="var(--color-paper)" />
      <path d="M72,122 Q66,70 108,62 L98,26 L134,58 Q156,54 168,60 L202,28 L192,62 Q228,74 222,122 Q218,166 146,170 Q78,166 72,122 Z" fill="var(--color-paper)" />
      <circle cx="122" cy="112" r="6" fill="currentColor" stroke="none" />
      <circle cx="172" cy="112" r="6" fill="currentColor" stroke="none" />
      <path d="M138,124 L152,124 L145,133 Z" fill="currentColor" stroke="none" />
      <path d="M145,133 Q138,144 130,137 M145,133 Q152,144 160,137" stroke-width="5" />
      <path d="M108,124 L76,118 M108,132 L80,136 M186,124 L218,118 M186,132 L214,136" stroke-width="4" />
      <path d="M70,160 Q30,170 40,120" />
      <path d="M92,188 L92,198 M128,188 L128,198" stroke-width="4" />
    </template>
    <template v-else-if="variant === 'sleep'">
      <path d="M28,150 Q28,110 80,104 L196,108 Q230,114 226,150 Q222,180 128,182 Q40,182 28,150 Z" fill="var(--color-paper)" />
      <path d="M50,120 Q42,86 78,80 L72,54 L100,78 Q116,74 126,80 L152,54 L146,80 Q172,90 166,120 Q160,150 108,152 Q58,150 50,120 Z" fill="var(--color-paper)" />
      <path d="M80,112 Q90,122 100,112 M118,112 Q128,122 138,112" stroke-width="5" />
      <path d="M104,126 L114,126 L109,133 Z" fill="currentColor" stroke="none" />
      <path d="M150,150 Q186,166 206,140" />
      <path d="M170,60 L186,44 M186,44 L178,46 M186,44 L184,52" stroke-width="4" />
      <path d="M196,30 L210,16 M210,16 L202,18 M210,16 L208,24" stroke-width="4" />
    </template>
    <template v-else-if="variant === 'carry'">
      <path d="M60,140 Q70,100 120,98 L176,104 Q206,112 200,146 Q194,172 130,174 Q70,172 60,140 Z" fill="var(--color-paper)" />
      <path d="M40,112 Q34,62 76,54 L66,20 L100,46 Q120,42 130,48 L160,22 L150,52 Q184,64 180,108 Q176,150 108,154 Q48,150 40,112 Z" fill="var(--color-paper)" />
      <circle cx="88" cy="100" r="5" fill="currentColor" stroke="none" /><circle cx="134" cy="100" r="5" fill="currentColor" stroke="none" />
      <path d="M104,114 L116,114 L110,122 Z" fill="currentColor" stroke="none" />
      <!-- 叼着的纸 -->
      <path d="M110,122 L82,150 L100,186 L128,160 Z" fill="var(--color-card)" stroke-width="4" />
      <path d="M96,150 L112,138 M100,160 L118,148 M104,170 L118,158" stroke-width="2.5" />
      <path d="M200,124 L236,112 M204,138 L238,136" stroke-width="4" />
      <path d="M70,170 L60,190 M100,172 L96,192" stroke-width="4" />
    </template>
    <template v-else-if="variant === 'box'">
      <path d="M52,98 Q46,58 86,50 L78,20 L110,44 Q128,40 138,46 L166,20 L158,46 Q190,56 186,96 Q182,134 118,138 Q60,134 52,98 Z" fill="var(--color-paper)" />
      <circle cx="100" cy="88" r="5" fill="currentColor" stroke="none" /><circle cx="144" cy="88" r="5" fill="currentColor" stroke="none" />
      <path d="M116,100 L128,100 L122,108 Z" fill="currentColor" stroke="none" />
      <path d="M122,108 Q116,116 110,110 M122,108 Q128,116 134,110" stroke-width="4" />
      <path d="M40,128 L200,128 L200,184 L40,184 Z" fill="var(--color-kraft)" />
      <path d="M40,128 L14,104 M200,128 L226,104" />
      <line x1="108" y1="128" x2="108" y2="184" stroke="var(--color-rose)" stroke-width="14" opacity="0.7" />
    </template>
    <template v-else>
      <path d="M30,140 Q36,100 90,96 L176,102 Q222,110 218,144 Q214,174 130,176 Q40,176 30,140 Z" fill="var(--color-paper)" />
      <path d="M70,172 L52,196 M100,176 L92,196 M160,176 L178,196 M184,172 L206,190" stroke-width="6" />
      <path d="M126,46 Q122,20 150,16 L146,2 L166,16 Q178,14 184,18 L202,4 L198,18 Q216,26 214,48 Q210,72 170,74 Q132,72 126,46 Z" fill="var(--color-paper)" />
      <circle cx="160" cy="42" r="4" fill="currentColor" stroke="none" /><circle cx="190" cy="42" r="4" fill="currentColor" stroke="none" />
      <path d="M172,52 L180,52 L176,58 Z" fill="currentColor" stroke="none" />
      <path d="M30,126 L2,126 M34,146 L6,150 M46,104 L24,92" stroke-width="4" />
      <path d="M30,120 Q4,100 2,130" />
    </template>
  </svg>
</template>
