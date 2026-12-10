<script setup lang="ts">
/**
 * 手绘涂鸦猫，按本喵的样子上色：白底、橘色头顶带几道条纹、粉耳朵、橘色尾巴，深棕色粗轮廓。
 * sit：坐着  sleep：睡着  carry：叼着一页纸跑了（404） box：钻箱子 run：跑酷
 * 颜色来自 main.css 里的 --cat-* 变量。
 */
import { computed, useId } from 'vue'

const props = withDefaults(defineProps<{ variant?: 'sit' | 'sleep' | 'carry' | 'box' | 'run' }>(), { variant: 'sit' })

interface Shape {
  /** 头的轮廓 */
  head: string
  /** 头顶橘色那一块（会被裁在头里面） */
  cap: [number, number, number, number]
  /** 脸颊上的橘色小块，可空 */
  cheek?: [number, number, number, number]
  /** 额头条纹 */
  stripes: string
  /** 粉色内耳 */
  ears: string
  /** 身体轮廓，可空 */
  body?: string
  /** 身上的橘色斑（裁在身体里面），可空 */
  patch?: [number, number, number, number]
  /** 尾巴（橘色粗线） */
  tail?: string
}

const SHAPES: Record<string, Shape> = {
  sit: {
    head: 'M72,122 Q66,70 108,62 L98,26 L134,58 Q156,54 168,60 L202,28 L192,62 Q228,74 222,122 Q218,166 146,170 Q78,166 72,122 Z',
    cap: [145, 56, 92, 42], cheek: [214, 130, 22, 26],
    stripes: 'M136,68 L139,86 M150,64 L150,84 M164,68 L161,86',
    ears: 'M106,40 L112,60 L126,57 Z M196,42 L176,58 L188,60 Z',
    body: 'M150,150 Q160,190 110,192 Q60,190 70,150 Z', patch: [140, 178, 26, 22],
    tail: 'M70,160 Q30,170 40,120',
  },
  sleep: {
    head: 'M50,120 Q42,86 78,80 L72,54 L100,78 Q116,74 126,80 L152,54 L146,80 Q172,90 166,120 Q160,150 108,152 Q58,150 50,120 Z',
    cap: [108, 80, 68, 25],
    stripes: 'M98,84 L100,97 M108,82 L108,97 M118,84 L116,97',
    ears: 'M76,62 L80,78 L92,76 Z M148,62 L132,78 L144,79 Z',
    body: 'M28,150 Q28,110 80,104 L196,108 Q230,114 226,150 Q222,180 128,182 Q40,182 28,150 Z', patch: [196, 128, 42, 30],
    tail: 'M150,150 Q186,166 206,140',
  },
  carry: {
    head: 'M40,112 Q34,62 76,54 L66,20 L100,46 Q120,42 130,48 L160,22 L150,52 Q184,64 180,108 Q176,150 108,154 Q48,150 40,112 Z',
    cap: [110, 50, 84, 40], cheek: [46, 118, 18, 22],
    stripes: 'M100,56 L102,74 M112,52 L112,72 M124,56 L122,74',
    ears: 'M72,32 L78,50 L92,46 Z M154,34 L136,48 L148,52 Z',
    body: 'M60,140 Q70,100 120,98 L176,104 Q206,112 200,146 Q194,172 130,174 Q70,172 60,140 Z', patch: [180, 132, 36, 30],
  },
  box: {
    head: 'M52,98 Q46,58 86,50 L78,20 L110,44 Q128,40 138,46 L166,20 L158,46 Q190,56 186,96 Q182,134 118,138 Q60,134 52,98 Z',
    cap: [120, 44, 80, 32], cheek: [180, 104, 16, 20],
    stripes: 'M110,50 L112,66 M122,46 L122,64 M134,50 L132,66',
    ears: 'M84,32 L90,48 L104,44 Z M160,32 L144,44 L156,48 Z',
  },
  run: {
    head: 'M126,46 Q122,20 150,16 L146,2 L166,16 Q178,14 184,18 L202,4 L198,18 Q216,26 214,48 Q210,72 170,74 Q132,72 126,46 Z',
    cap: [170, 16, 52, 18],
    stripes: 'M164,20 L166,31 M172,18 L172,31 M180,20 L178,31',
    ears: 'M150,8 L154,16 L162,15 Z M198,10 L188,17 L196,18 Z',
    body: 'M30,140 Q36,100 90,96 L176,102 Q222,110 218,144 Q214,174 130,176 Q40,176 30,140 Z', patch: [74, 118, 44, 26],
    tail: 'M30,120 Q4,100 2,130',
  },
}

const s = computed(() => SHAPES[props.variant])
const uid = useId()
const headId = `cat-head-${uid}`
const bodyId = `cat-body-${uid}`
</script>

<template>
  <svg viewBox="0 0 240 200" class="doodle block h-auto w-full" fill="none" stroke="var(--cat-line)" stroke-width="6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
    <defs>
      <clipPath :id="headId"><path :d="s.head" /></clipPath>
      <clipPath v-if="s.body" :id="bodyId"><path :d="s.body" /></clipPath>
    </defs>

    <!-- 尾巴：深色粗线垫底，再叠一条橘色，看起来是带轮廓的橘尾巴 -->
    <template v-if="s.tail">
      <path :d="s.tail" stroke-width="14" />
      <path :d="s.tail" stroke="var(--cat-orange)" stroke-width="7" />
    </template>

    <!-- 身体 -->
    <template v-if="s.body">
      <path :d="s.body" fill="var(--cat-white)" stroke="none" />
      <ellipse v-if="s.patch" :clip-path="`url(#${bodyId})`" :cx="s.patch[0]" :cy="s.patch[1]" :rx="s.patch[2]" :ry="s.patch[3]" fill="var(--cat-orange)" stroke="none" />
      <path :d="s.body" />
    </template>

    <!-- 头：白底 → 头顶橘色 + 条纹 → 粉耳朵 → 轮廓压在最上面 -->
    <path :d="s.head" fill="var(--cat-white)" stroke="none" />
    <g :clip-path="`url(#${headId})`">
      <ellipse :cx="s.cap[0]" :cy="s.cap[1]" :rx="s.cap[2]" :ry="s.cap[3]" fill="var(--cat-orange)" stroke="none" />
      <ellipse v-if="s.cheek" :cx="s.cheek[0]" :cy="s.cheek[1]" :rx="s.cheek[2]" :ry="s.cheek[3]" fill="var(--cat-orange)" stroke="none" />
      <path :d="s.stripes" stroke="var(--cat-orange-deep)" stroke-width="5" />
    </g>
    <path :d="s.ears" fill="var(--cat-pink)" stroke="none" />
    <path :d="s.head" />

    <!-- 五官和每个姿势自己的小道具 -->
    <template v-if="variant === 'sit'">
      <circle cx="122" cy="112" r="6" fill="var(--cat-line)" stroke="none" />
      <circle cx="172" cy="112" r="6" fill="var(--cat-line)" stroke="none" />
      <path d="M138,124 L152,124 L145,133 Z" fill="var(--cat-pink)" stroke-width="3" />
      <path d="M145,133 Q138,144 130,137 M145,133 Q152,144 160,137" stroke-width="5" />
      <path d="M108,124 L76,118 M108,132 L80,136 M186,124 L218,118 M186,132 L214,136" stroke-width="4" />
      <path d="M92,188 L92,198 M128,188 L128,198" stroke-width="4" />
    </template>
    <template v-else-if="variant === 'sleep'">
      <path d="M80,112 Q90,122 100,112 M118,112 Q128,122 138,112" stroke-width="5" />
      <path d="M104,126 L114,126 L109,133 Z" fill="var(--cat-pink)" stroke-width="3" />
      <path d="M170,60 L186,44 M186,44 L178,46 M186,44 L184,52" stroke-width="4" />
      <path d="M196,30 L210,16 M210,16 L202,18 M210,16 L208,24" stroke-width="4" />
    </template>
    <template v-else-if="variant === 'carry'">
      <circle cx="88" cy="100" r="5" fill="var(--cat-line)" stroke="none" /><circle cx="134" cy="100" r="5" fill="var(--cat-line)" stroke="none" />
      <path d="M104,114 L116,114 L110,122 Z" fill="var(--cat-pink)" stroke-width="3" />
      <!-- 叼着的纸 -->
      <path d="M110,122 L82,150 L100,186 L128,160 Z" fill="#FFFDF8" stroke-width="4" />
      <path d="M96,150 L112,138 M100,160 L118,148 M104,170 L118,158" stroke-width="2.5" />
      <path d="M200,124 L236,112 M204,138 L238,136" stroke-width="4" />
      <path d="M70,170 L60,190 M100,172 L96,192" stroke-width="4" />
    </template>
    <template v-else-if="variant === 'box'">
      <circle cx="100" cy="88" r="5" fill="var(--cat-line)" stroke="none" /><circle cx="144" cy="88" r="5" fill="var(--cat-line)" stroke="none" />
      <path d="M116,100 L128,100 L122,108 Z" fill="var(--cat-pink)" stroke-width="3" />
      <path d="M122,108 Q116,116 110,110 M122,108 Q128,116 134,110" stroke-width="4" />
      <path d="M40,128 L200,128 L200,184 L40,184 Z" fill="#E5CFAD" />
      <path d="M40,128 L14,104 M200,128 L226,104" />
      <line x1="108" y1="128" x2="108" y2="184" stroke="#DBA3A0" stroke-width="14" opacity="0.8" />
    </template>
    <template v-else>
      <path d="M70,172 L52,196 M100,176 L92,196 M160,176 L178,196 M184,172 L206,190" stroke-width="6" />
      <circle cx="160" cy="42" r="4" fill="var(--cat-line)" stroke="none" /><circle cx="190" cy="42" r="4" fill="var(--cat-line)" stroke="none" />
      <path d="M172,52 L180,52 L176,58 Z" fill="var(--cat-pink)" stroke-width="2.5" />
      <path d="M30,126 L2,126 M34,146 L6,150 M46,104 L24,92" stroke-width="4" />
    </template>
  </svg>
</template>
