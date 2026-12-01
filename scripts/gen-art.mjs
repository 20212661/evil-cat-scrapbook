// 生成占位素材：
//   backend/src/main/resources/seed/*.svg   —— 占位"照片"（狸花猫日常插画），后台上传真实照片后即被替换
//   frontend/public/stickers/*.svg          —— 专属粗糙涂鸦贴纸（黑线手绘风），用于表情包页和全站装饰
// 运行：node scripts/gen-art.mjs
import { mkdirSync, writeFileSync } from 'node:fs'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const ROOT = join(dirname(fileURLToPath(import.meta.url)), '..')
const SEED = join(ROOT, 'backend', 'src', 'main', 'resources', 'seed')
const STICKERS = join(ROOT, 'frontend', 'public', 'stickers')

const C = {
  ink: '#51423B', cat: '#A89C90', dark: '#6B615A', light: '#EFE7DC', pink: '#DBA3A0',
  sage: '#A8B59A', kraft: '#E5CFAD', paper: '#F6F0E4', white: '#FFFDF8',
}
const HAND = "Segoe Print, Comic Sans MS, cursive"

// ===================================================================
// 一、占位照片插画
// ===================================================================

const wrap = (w, h, bg, body) => `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${w} ${h}" width="${w}" height="${h}">
<defs>
  <filter id="grain" x="0" y="0" width="100%" height="100%">
    <feTurbulence type="fractalNoise" baseFrequency="0.85" numOctaves="2" stitchTiles="stitch"/>
    <feColorMatrix type="saturate" values="0"/>
  </filter>
  <linearGradient id="sky" x1="0" y1="0" x2="0" y2="1">
    <stop offset="0" stop-color="#C9E0EA"/><stop offset="1" stop-color="#EEF3EA"/>
  </linearGradient>
</defs>
<rect width="${w}" height="${h}" fill="${bg}"/>
${body}
<rect width="${w}" height="${h}" filter="url(#grain)" opacity="0.07"/>
</svg>
`

function pawPrint(x, y, s = 1, fill = C.ink) {
  return `<g transform="translate(${x} ${y}) scale(${s})" fill="${fill}">
    <ellipse cx="0" cy="10" rx="16" ry="13"/>
    <ellipse cx="-22" cy="-10" rx="7" ry="9"/><ellipse cx="-8" cy="-21" rx="7" ry="9"/>
    <ellipse cx="8" cy="-21" rx="7" ry="9"/><ellipse cx="22" cy="-10" rx="7" ry="9"/>
  </g>`
}

/** 正面猫头，中心在 (0,0)。 */
function head({ eyes = 'open', mouth = 'w', collar = false, outline = true } = {}) {
  const e = {
    open: (x) => `<ellipse cx="${x}" cy="-6" rx="9" ry="12" fill="${C.ink}"/><circle cx="${x + 3}" cy="-10" r="3" fill="#fff"/>`,
    happy: (x) => `<path d="M${x - 10},-2 Q${x},-14 ${x + 10},-2" stroke="${C.ink}" stroke-width="4.5" fill="none" stroke-linecap="round"/>`,
    closed: (x) => `<path d="M${x - 10},-6 Q${x},2 ${x + 10},-6" stroke="${C.ink}" stroke-width="4.5" fill="none" stroke-linecap="round"/>`,
    wide: (x) => `<circle cx="${x}" cy="-6" r="13" fill="#fff" stroke="${C.ink}" stroke-width="3"/><circle cx="${x}" cy="-6" r="6" fill="${C.ink}"/><circle cx="${x + 2}" cy="-9" r="2" fill="#fff"/>`,
    squint: (x) => `<path d="M${x - 9},-6 L${x + 9},-6" stroke="${C.ink}" stroke-width="4.5" stroke-linecap="round"/>`,
    sad: (x) => `<path d="M${x - 9},-10 Q${x},-2 ${x + 9},-10" stroke="${C.ink}" stroke-width="4.5" fill="none" stroke-linecap="round"/>`,
    angry: (x) => {
      const dir = x < 0 ? 1 : -1
      return `<path d="M${x - 9 * dir},-4 Q${x},-12 ${x + 9 * dir},-4" stroke="${C.ink}" stroke-width="4.5" fill="none" stroke-linecap="round"/>
              <path d="M${x - 12 * dir},-18 L${x + 10 * dir},-12" stroke="${C.ink}" stroke-width="5" stroke-linecap="round"/>`
    },
  }[eyes]
  const m = {
    w: `<path d="M0,22 Q-7,32 -14,26 M0,22 Q7,32 14,26" stroke="${C.ink}" stroke-width="3.5" fill="none" stroke-linecap="round"/>`,
    small: `<path d="M-5,25 Q0,30 5,25" stroke="${C.ink}" stroke-width="3.5" fill="none" stroke-linecap="round"/>`,
    frown: `<path d="M-10,31 Q0,23 10,31" stroke="${C.ink}" stroke-width="3.5" fill="none" stroke-linecap="round"/>`,
    open: `<path d="M-16,24 Q0,56 16,24 Q0,30 -16,24 Z" fill="#C96F6F" stroke="${C.ink}" stroke-width="3.5" stroke-linejoin="round"/>
           <path d="M-10,26 L-6,33 M-2,27 L0,35 M6,27 L4,33" stroke="#fff" stroke-width="3" stroke-linecap="round"/>
           <ellipse cx="0" cy="43" rx="8" ry="4.5" fill="${C.pink}"/>`,
  }[mouth]
  const outlineShape = outline ? `
    <path d="M-64,-28 L-80,-96 L-16,-64 Z" fill="${C.cat}" stroke="${C.ink}" stroke-width="4" stroke-linejoin="round"/>
    <path d="M-58,-42 L-66,-80 L-30,-60 Z" fill="${C.pink}"/>
    <path d="M64,-28 L80,-96 L16,-64 Z" fill="${C.cat}" stroke="${C.ink}" stroke-width="4" stroke-linejoin="round"/>
    <path d="M58,-42 L66,-80 L30,-60 Z" fill="${C.pink}"/>
    <ellipse cx="0" cy="0" rx="72" ry="62" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
    <path d="M-18,-58 L-12,-32 M0,-62 L0,-34 M18,-58 L12,-32" stroke="${C.dark}" stroke-width="7" stroke-linecap="round" fill="none"/>
    <path d="M-70,-12 L-50,-6 M70,-12 L50,-6" stroke="${C.dark}" stroke-width="6" stroke-linecap="round"/>` : `
    <path d="M-18,-58 L-12,-32 M0,-62 L0,-34 M18,-58 L12,-32" stroke="${C.dark}" stroke-width="7" stroke-linecap="round" fill="none"/>`
  return `<g>${outlineShape}
    <ellipse cx="0" cy="20" rx="32" ry="20" fill="${C.light}"/>
    ${e(-28)}${e(28)}
    <ellipse cx="-46" cy="16" rx="9" ry="5" fill="${C.pink}" opacity="0.6"/><ellipse cx="46" cy="16" rx="9" ry="5" fill="${C.pink}" opacity="0.6"/>
    <path d="M-7,14 L7,14 L0,23 Z" fill="${C.pink}" stroke="${C.ink}" stroke-width="3" stroke-linejoin="round"/>
    ${m}
    <path d="M-40,12 L-72,6 M-40,22 L-72,24 M40,12 L72,6 M40,22 L72,24" stroke="${C.ink}" stroke-width="2.5" stroke-linecap="round"/>
    ${collar ? `<path d="M-30,58 Q0,74 30,58" stroke="${C.sage}" stroke-width="9" fill="none" stroke-linecap="round"/><circle cx="0" cy="72" r="7" fill="${C.kraft}" stroke="${C.ink}" stroke-width="3"/>` : ''}
  </g>`
}

function sitting(x, y, s = 1, face = {}, tail = true) {
  const tailSvg = tail ? `
    <path d="M62,150 Q130,160 118,96" stroke="${C.ink}" stroke-width="34" fill="none" stroke-linecap="round"/>
    <path d="M62,150 Q130,160 118,96" stroke="${C.cat}" stroke-width="26" fill="none" stroke-linecap="round"/>
    <path d="M104,120 Q110,108 118,98" stroke="${C.dark}" stroke-width="9" fill="none" stroke-linecap="round"/>` : ''
  return `<g transform="translate(${x} ${y}) scale(${s})">${tailSvg}
    <ellipse cx="0" cy="110" rx="80" ry="78" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
    <path d="M-60,84 Q-48,106 -62,126 M60,84 Q48,106 62,126" stroke="${C.dark}" stroke-width="8" fill="none" stroke-linecap="round"/>
    <ellipse cx="0" cy="122" rx="40" ry="50" fill="${C.light}"/>
    <ellipse cx="-30" cy="182" rx="24" ry="14" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
    <ellipse cx="30" cy="182" rx="24" ry="14" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
    <path d="M-30,176 L-30,186 M30,176 L30,186" stroke="${C.ink}" stroke-width="2.5"/>
    ${head(face)}
  </g>`
}

function room({ wall = '#F1E4D0', floor = '#E2CBA8', w = 800, h = 600, extra = '' } = {}) {
  const fy = Math.round(h * 0.66)
  return `<rect width="${w}" height="${h}" fill="${wall}"/>
  <rect y="${fy}" width="${w}" height="${h - fy}" fill="${floor}"/>
  <rect y="${fy - 10}" width="${w}" height="10" fill="#F7F1E6"/>${extra}`
}

function plant(x, y, s = 1) {
  return `<g transform="translate(${x} ${y}) scale(${s})">
    <path d="M-30,-70 Q-62,-130 -20,-165 Q-8,-120 0,-80 Q10,-145 42,-152 Q52,-110 20,-70 Q62,-100 72,-58 Q40,-48 10,-60 Z" fill="${C.sage}" stroke="${C.ink}" stroke-width="3" stroke-linejoin="round"/>
    <path d="M-34,-62 L34,-62 L26,0 L-26,0 Z" fill="#D9A27E" stroke="${C.ink}" stroke-width="3" stroke-linejoin="round"/>
    <rect x="-40" y="-72" width="80" height="14" rx="4" fill="#C98D68" stroke="${C.ink}" stroke-width="3"/>
  </g>`
}

function windowFrame(x, y, w, h) {
  return `<rect x="${x}" y="${y}" width="${w}" height="${h}" fill="url(#sky)" stroke="${C.ink}" stroke-width="4"/>
  <line x1="${x + w / 2}" y1="${y}" x2="${x + w / 2}" y2="${y + h}" stroke="${C.ink}" stroke-width="4"/>
  <line x1="${x}" y1="${y + h / 2}" x2="${x + w}" y2="${y + h / 2}" stroke="${C.ink}" stroke-width="4"/>
  <rect x="${x - 12}" y="${y + h}" width="${w + 24}" height="14" fill="${C.white}" stroke="${C.ink}" stroke-width="3"/>`
}

const tail2 = (p) => `<path d="${p}" stroke="${C.ink}" stroke-width="28" fill="none" stroke-linecap="round"/><path d="${p}" stroke="${C.cat}" stroke-width="20" fill="none" stroke-linecap="round"/>`

const scenes = {
  'sleeping': wrap(800, 600, '#E9DCC8', `
    ${room({ wall: '#E9DCC8', floor: '#D9BF9C' })}
    <rect x="60" y="300" width="680" height="230" rx="40" fill="#D8A9A4" stroke="${C.ink}" stroke-width="4"/>
    <path d="M100,340 Q400,310 700,340 M100,410 Q400,380 700,410 M100,480 Q400,450 700,480" stroke="#C98D88" stroke-width="10" fill="none" stroke-linecap="round"/>
    <g transform="translate(400 330)">
      <ellipse cx="0" cy="40" rx="170" ry="108" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
      <path d="M-20,-50 Q10,30 -20,120 M70,-40 Q100,40 70,130 M140,0 Q160,70 130,130" stroke="${C.dark}" stroke-width="12" fill="none" stroke-linecap="round"/>
      <g transform="translate(-70 -10) scale(0.95)">${head({ eyes: 'closed', mouth: 'small' })}</g>
      <path d="M150,70 Q170,160 60,150 Q-60,152 -150,110" stroke="${C.ink}" stroke-width="30" fill="none" stroke-linecap="round"/>
      <path d="M150,70 Q170,160 60,150 Q-60,152 -150,110" stroke="${C.cat}" stroke-width="22" fill="none" stroke-linecap="round"/>
      <path d="M150,70 Q170,160 60,150" stroke="${C.dark}" stroke-width="7" fill="none" stroke-dasharray="14 18" stroke-linecap="round"/>
    </g>
    <text x="560" y="210" font-size="54" font-weight="700" fill="${C.ink}" font-family="${HAND}" transform="rotate(-12 560 210)">z</text>
    <text x="612" y="166" font-size="40" font-weight="700" fill="${C.ink}" font-family="${HAND}" transform="rotate(-12 612 166)">z</text>
    <text x="650" y="130" font-size="30" font-weight="700" fill="${C.ink}" font-family="${HAND}" transform="rotate(-12 650 130)">z</text>
  `),

  'box': wrap(800, 600, '#F1E4D0', `
    ${room({ extra: plant(110, 400, 0.9) + windowFrame(560, 80, 170, 160) })}
    <g transform="translate(400 420)">
      <path d="M-150,-90 L-225,-165 L-120,-120 Z" fill="#D9BC90" stroke="${C.ink}" stroke-width="4" stroke-linejoin="round"/>
      <path d="M150,-90 L225,-165 L120,-120 Z" fill="#D9BC90" stroke="${C.ink}" stroke-width="4" stroke-linejoin="round"/>
      <path d="M-50,-100 L0,-190 L50,-100 Z" fill="#E5CFAD" stroke="${C.ink}" stroke-width="4" stroke-linejoin="round"/>
      <g transform="translate(0 -130) scale(0.95)">${head({ eyes: 'happy' })}</g>
      <path d="M-160,-90 L160,-90 L160,90 L-160,90 Z" fill="#E5CFAD" stroke="${C.ink}" stroke-width="4"/>
      <rect x="-28" y="-90" width="56" height="180" fill="${C.pink}" opacity="0.55"/>
      <ellipse cx="-72" cy="-90" rx="26" ry="16" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
      <ellipse cx="72" cy="-90" rx="26" ry="16" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
      <path d="M-72,-98 L-72,-84 M-62,-98 L-62,-84 M72,-98 L72,-84 M62,-98 L62,-84" stroke="${C.ink}" stroke-width="2.5"/>
      <line x1="-160" y1="-90" x2="160" y2="-90" stroke="${C.ink}" stroke-width="4"/>
      ${pawPrint(100, 20, 1.1, 'rgba(81,66,59,0.35)')}
      ${pawPrint(-105, 45, 0.8, 'rgba(81,66,59,0.25)')}
    </g>
  `),

  'yawn': wrap(600, 750, '#CDD3BF', `
    <rect width="600" height="750" fill="#CDD3BF"/>
    <circle cx="300" cy="380" r="262" fill="#DDE1CF"/>
    <rect x="430" y="50" width="140" height="240" fill="${C.paper}" opacity="0.5"/>
    <rect x="40" y="120" width="60" height="180" fill="${C.paper}" opacity="0.35"/>
    <g transform="translate(300 400) scale(2.7)">${head({ eyes: 'happy', mouth: 'open' })}</g>
  `),

  'cup': wrap(800, 600, '#EFE6DA', `
    ${room({ wall: '#EFE6DA', floor: '#D8C3A3' })}
    <rect x="40" y="380" width="720" height="26" fill="#C9A77E" stroke="${C.ink}" stroke-width="4"/>
    <rect x="80" y="406" width="26" height="170" fill="#B8966D" stroke="${C.ink}" stroke-width="4"/>
    <rect x="694" y="406" width="26" height="170" fill="#B8966D" stroke="${C.ink}" stroke-width="4"/>
    ${sitting(610, 250, 0.9, { eyes: 'wide', mouth: 'small' })}
    <path d="M556,318 Q470,318 418,356" stroke="${C.ink}" stroke-width="34" fill="none" stroke-linecap="round"/>
    <path d="M556,318 Q470,318 418,356" stroke="${C.cat}" stroke-width="26" fill="none" stroke-linecap="round"/>
    <g transform="translate(330 322) rotate(-32)">
      <path d="M-40,-30 L40,-30 L34,40 L-34,40 Z" fill="${C.white}" stroke="${C.ink}" stroke-width="4" stroke-linejoin="round"/>
      <path d="M40,-10 Q78,-10 70,14 Q66,30 34,28" fill="none" stroke="${C.ink}" stroke-width="4"/>
      <ellipse cx="0" cy="-30" rx="40" ry="10" fill="#B97A5A" stroke="${C.ink}" stroke-width="4"/>
      <path d="M-70,-60 Q-92,-30 -80,4 M-96,-70 Q-120,-40 -108,0" stroke="#B97A5A" stroke-width="5" fill="none" stroke-dasharray="6 8" stroke-linecap="round"/>
    </g>
    <path d="M250,240 L300,262 M236,296 L288,308 M250,350 L292,352" stroke="${C.ink}" stroke-width="4" stroke-linecap="round"/>
    <text x="330" y="200" font-size="64" font-weight="700" fill="${C.ink}" text-anchor="middle" font-family="${HAND}">!</text>
  `),

  'wall': wrap(800, 600, '#EDE3D3', `
    <rect width="800" height="600" fill="#EDE3D3"/>
    <rect x="620" y="0" width="180" height="400" fill="#E3D7C3"/>
    <rect y="400" width="800" height="200" fill="#D9C4A6"/>
    <rect y="392" width="800" height="10" fill="#F7F1E6"/>
    <line x1="620" y1="0" x2="620" y2="392" stroke="#D3C5AD" stroke-width="6"/>
    <circle cx="700" cy="250" r="8" fill="${C.ink}"/>
    <path d="M700,242 L700,196" stroke="${C.ink}" stroke-width="2"/>
    <path d="M692,250 L676,244 M692,254 L676,258 M708,250 L724,244 M708,254 L724,258" stroke="${C.ink}" stroke-width="2"/>
    <g transform="translate(330 400)">
      <path d="M-90,0 Q-112,-120 -40,-172 Q10,-202 60,-160 Q102,-118 90,0 Z" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
      <path d="M-80,-60 Q-58,-50 -70,-20 M-60,-110 Q-38,-100 -50,-70" stroke="${C.dark}" stroke-width="8" fill="none" stroke-linecap="round"/>
      <g transform="translate(70 -182)">
        <path d="M-40,-20 Q-40,-70 10,-70 Q60,-68 60,-20 Q58,24 10,24 Q-40,22 -40,-20 Z" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
        <path d="M-20,-64 L-28,-106 L6,-74 Z" fill="${C.cat}" stroke="${C.ink}" stroke-width="4" stroke-linejoin="round"/>
        <path d="M30,-66 L48,-102 L52,-62 Z" fill="${C.cat}" stroke="${C.ink}" stroke-width="4" stroke-linejoin="round"/>
        <circle cx="30" cy="-28" r="6" fill="${C.ink}"/>
        <path d="M58,-12 L66,-8" stroke="${C.ink}" stroke-width="3" stroke-linecap="round"/>
        <path d="M56,-4 Q60,4 50,4" stroke="${C.ink}" stroke-width="3" fill="none" stroke-linecap="round"/>
        <path d="M50,-8 L86,-16 M50,-2 L88,0" stroke="${C.ink}" stroke-width="2.5" stroke-linecap="round"/>
      </g>
      ${tail2('M-90,0 Q-142,22 -120,-62')}
      <path d="M-134,-32 Q-126,-46 -120,-62" stroke="${C.dark}" stroke-width="8" fill="none" stroke-linecap="round"/>
      <ellipse cx="-30" cy="0" rx="44" ry="16" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
    </g>
  `),

  'sunbeam': wrap(800, 600, '#EDE3D3', `
    <rect width="800" height="600" fill="#EDE3D3"/>
    <rect y="372" width="800" height="228" fill="#DEC9A8"/>
    <rect y="364" width="800" height="10" fill="#F7F1E6"/>
    ${windowFrame(60, 60, 180, 220)}
    <circle cx="130" cy="150" r="26" fill="#F9D77A"/>
    <path d="M70,296 L250,296 L580,600 L200,600 Z" fill="#FBE7A6" opacity="0.6"/>
    <g transform="translate(390 500)">
      <ellipse cx="0" cy="0" rx="180" ry="56" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
      <path d="M-110,-30 Q-90,20 -120,48 M-40,-50 Q-20,20 -50,50 M40,-52 Q60,20 30,50 M110,-36 Q130,20 100,48" stroke="${C.dark}" stroke-width="12" fill="none" stroke-linecap="round"/>
      <ellipse cx="150" cy="38" rx="62" ry="16" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
      <g transform="translate(-170 -34) scale(0.85)">${head({ eyes: 'closed', mouth: 'small' })}</g>
      ${tail2('M180,-10 Q232,-60 204,-124')}
      <path d="M214,-96 Q222,-110 204,-124" stroke="${C.dark}" stroke-width="8" fill="none" stroke-linecap="round"/>
    </g>
  `),

  'zoomies': wrap(800, 600, '#3B3648', `
    <rect width="800" height="600" fill="#3B3648"/>
    <rect y="430" width="800" height="170" fill="#4A4358"/>
    <circle cx="650" cy="120" r="50" fill="#F3E5B8"/>
    <circle cx="636" cy="106" r="9" fill="#E6D39B"/><circle cx="668" cy="134" r="6" fill="#E6D39B"/>
    <circle cx="120" cy="90" r="3" fill="#F3E5B8"/><circle cx="200" cy="160" r="2" fill="#F3E5B8"/><circle cx="300" cy="70" r="2.5" fill="#F3E5B8"/>
    <circle cx="420" cy="140" r="2" fill="#F3E5B8"/><circle cx="520" cy="60" r="2" fill="#F3E5B8"/><circle cx="240" cy="230" r="2" fill="#F3E5B8"/>
    <path d="M60,370 L250,370 M100,410 L262,410 M40,450 L240,450" stroke="#F3E5B8" stroke-width="6" stroke-linecap="round" opacity="0.7"/>
    <g transform="translate(490 390)">
      <ellipse cx="0" cy="0" rx="150" ry="50" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
      <path d="M-100,-30 Q-80,20 -110,45 M-30,-48 Q-10,20 -40,48 M50,-45 Q70,20 40,48" stroke="${C.dark}" stroke-width="12" fill="none" stroke-linecap="round"/>
      <path d="M-120,20 L-182,92 M-90,30 L-142,100 M110,20 L172,86 M80,30 L132,100" stroke="${C.ink}" stroke-width="34" stroke-linecap="round"/>
      <path d="M-120,20 L-182,92 M-90,30 L-142,100 M110,20 L172,86 M80,30 L132,100" stroke="${C.cat}" stroke-width="26" stroke-linecap="round"/>
      <g transform="translate(150 -40) scale(0.8)">${head({ eyes: 'wide', mouth: 'open' })}</g>
      ${tail2('M-150,-10 Q-212,-64 -254,-22')}
    </g>
  `),

  'bath': wrap(800, 600, '#DCE8EA', `
    <rect width="800" height="600" fill="#DCE8EA"/>
    <path d="M0,120 H800 M0,240 H800 M0,360 H800 M100,0 V400 M200,0 V400 M300,0 V400 M400,0 V400 M500,0 V400 M600,0 V400 M700,0 V400" stroke="#C9DADD" stroke-width="3"/>
    <rect y="400" width="800" height="200" fill="#C4D6DB"/>
    <path d="M170,400 L200,510 Q400,548 600,510 L630,400" fill="${C.white}" stroke="${C.ink}" stroke-width="4"/>
    <ellipse cx="400" cy="400" rx="230" ry="60" fill="${C.white}" stroke="${C.ink}" stroke-width="4"/>
    <g transform="translate(400 330)">
      <path d="M-110,60 L-132,20 L-100,10 L-122,-30 L-85,-26 L-96,-70 L-60,-56 L-55,-100 L-30,-72 L0,-112 L25,-72 L55,-100 L60,-56 L96,-70 L85,-26 L122,-30 L100,10 L132,20 L110,60 Z" fill="${C.cat}" stroke="${C.ink}" stroke-width="4" stroke-linejoin="round"/>
      <g transform="translate(0 -8) scale(0.92)">${head({ eyes: 'sad', mouth: 'frown', outline: false })}</g>
    </g>
    <ellipse cx="400" cy="396" rx="210" ry="46" fill="#A9CBE0" opacity="0.85"/>
    <ellipse cx="400" cy="400" rx="210" ry="46" fill="none" stroke="#8FB8D8" stroke-width="4"/>
    <path d="M250,170 q12,24 0,36 q-12,-12 0,-36 M560,190 q12,24 0,36 q-12,-12 0,-36 M640,150 q10,20 0,30 q-10,-10 0,-30" fill="#8FB8D8"/>
    <circle cx="620" cy="320" r="14" fill="none" stroke="#8FB8D8" stroke-width="3"/><circle cx="660" cy="280" r="9" fill="none" stroke="#8FB8D8" stroke-width="3"/>
    <circle cx="180" cy="300" r="11" fill="none" stroke="#8FB8D8" stroke-width="3"/><circle cx="150" cy="345" r="6" fill="none" stroke="#8FB8D8" stroke-width="3"/>
  `),

  'bug': wrap(800, 600, '#EDE3D3', `
    <rect width="800" height="600" fill="#EDE3D3"/>
    <rect y="330" width="800" height="270" fill="#D9BE9A"/>
    <path d="M0,380 H800 M0,440 H800 M0,500 H800 M0,560 H800" stroke="#C9AC86" stroke-width="3"/>
    <g transform="translate(200 470)">
      <ellipse cx="0" cy="0" rx="11" ry="7" fill="${C.ink}"/>
      <ellipse cx="-8" cy="-8" rx="8" ry="4" fill="${C.paper}" opacity="0.85" transform="rotate(-30 -8 -8)"/>
      <ellipse cx="8" cy="-8" rx="8" ry="4" fill="${C.paper}" opacity="0.85" transform="rotate(30 8 -8)"/>
      <path d="M0,-6 Q-4,-34 6,-52" stroke="${C.ink}" stroke-width="2" stroke-dasharray="3 4" fill="none"/>
    </g>
    <g transform="translate(540 400)">
      <path d="M-130,90 Q-170,-4 -70,-34 Q40,-66 120,-92 Q180,-112 176,-30 L176,90 Z" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
      <path d="M-30,-24 Q-10,30 -22,84 M40,-50 Q60,20 50,86 M120,-80 Q140,0 130,84" stroke="${C.dark}" stroke-width="12" fill="none" stroke-linecap="round"/>
      <g transform="translate(-130 14) scale(0.92)">${head({ eyes: 'wide', mouth: 'small' })}</g>
      <ellipse cx="-110" cy="90" rx="44" ry="14" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
      ${tail2('M176,0 Q238,-44 268,10')}
      <path d="M254,-14 Q266,-6 268,10" stroke="${C.dark}" stroke-width="8" fill="none" stroke-linecap="round"/>
    </g>
  `),

  'window': wrap(800, 600, '#EDE3D3', `
    <rect width="800" height="600" fill="#EDE3D3"/>
    <rect x="200" y="40" width="420" height="330" fill="url(#sky)" stroke="${C.ink}" stroke-width="6"/>
    <path d="M200,330 Q320,260 440,320 Q560,250 620,300 L620,370 L200,370 Z" fill="${C.sage}"/>
    <circle cx="300" cy="232" r="40" fill="${C.sage}"/><rect x="292" y="252" width="16" height="60" fill="#9A7B5E"/>
    <path d="M480,150 q10,-12 20,0 q10,-12 20,0 M545,190 q8,-10 16,0 q8,-10 16,0" stroke="${C.ink}" stroke-width="3" fill="none" stroke-linecap="round"/>
    <line x1="410" y1="40" x2="410" y2="370" stroke="${C.ink}" stroke-width="6"/>
    <line x1="200" y1="205" x2="620" y2="205" stroke="${C.ink}" stroke-width="6"/>
    <rect x="170" y="370" width="480" height="26" fill="${C.white}" stroke="${C.ink}" stroke-width="4"/>
    <g transform="translate(410 215)">
      <ellipse cx="0" cy="70" rx="95" ry="85" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
      <path d="M-70,20 Q-50,70 -65,130 M0,0 Q15,70 0,150 M70,20 Q50,70 65,130" stroke="${C.dark}" stroke-width="12" fill="none" stroke-linecap="round"/>
      <g transform="translate(0 -60)">
        <path d="M-64,-28 L-80,-96 L-16,-64 Z" fill="${C.cat}" stroke="${C.ink}" stroke-width="4" stroke-linejoin="round"/>
        <path d="M64,-28 L80,-96 L16,-64 Z" fill="${C.cat}" stroke="${C.ink}" stroke-width="4" stroke-linejoin="round"/>
        <ellipse cx="0" cy="0" rx="72" ry="62" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
        <path d="M-18,-58 L-12,-30 M0,-62 L0,-32 M18,-58 L12,-30" stroke="${C.dark}" stroke-width="7" stroke-linecap="round" fill="none"/>
      </g>
      ${tail2('M90,100 Q164,122 152,36')}
      <path d="M152,36 Q152,20 140,14" stroke="${C.dark}" stroke-width="8" fill="none" stroke-linecap="round"/>
    </g>
  `),

  'loaf': wrap(800, 600, '#E9DCC8', `
    ${room({ wall: '#E9DCC8', floor: '#D9BF9C' })}
    <rect x="60" y="180" width="680" height="260" rx="30" fill="#B8C2A8" stroke="${C.ink}" stroke-width="4"/>
    <rect x="60" y="360" width="680" height="120" rx="24" fill="${C.sage}" stroke="${C.ink}" stroke-width="4"/>
    <rect x="40" y="300" width="90" height="190" rx="24" fill="#9FAE90" stroke="${C.ink}" stroke-width="4"/>
    <rect x="670" y="300" width="90" height="190" rx="24" fill="#9FAE90" stroke="${C.ink}" stroke-width="4"/>
    <rect x="40" y="480" width="720" height="30" fill="#8E7B66" stroke="${C.ink}" stroke-width="4"/>
    <g transform="translate(400 330)">
      <path d="M-160,30 Q-172,-60 -80,-70 Q0,-112 80,-70 Q172,-60 160,30 Q150,70 0,70 Q-150,70 -160,30 Z" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
      <path d="M-120,-30 Q-100,20 -120,60 M-50,-70 Q-30,10 -40,65 M50,-70 Q30,10 40,65 M120,-30 Q100,20 120,60" stroke="${C.dark}" stroke-width="12" fill="none" stroke-linecap="round"/>
      <g transform="translate(0 -62) scale(0.95)">${head({ eyes: 'happy' })}</g>
      <ellipse cx="-110" cy="66" rx="34" ry="12" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
      <ellipse cx="110" cy="66" rx="34" ry="12" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
      ${tail2('M150,40 Q206,62 172,6')}
    </g>
  `),

  'stretch': wrap(800, 600, '#F3E4CF', `
    ${room({ wall: '#F3E4CF', floor: '#DEC7A2' })}
    ${windowFrame(560, 70, 180, 170)}
    <circle cx="650" cy="130" r="30" fill="#F6C87A"/>
    <g transform="translate(410 430)">
      <path d="M-170,60 Q-160,10 -90,0 L90,-80 Q170,-70 160,20 Q150,60 90,60 Z" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
      <path d="M-50,14 Q-30,40 -40,60 M30,-40 Q50,10 40,58 M110,-60 Q130,0 120,58" stroke="${C.dark}" stroke-width="12" fill="none" stroke-linecap="round"/>
      <path d="M-120,42 L-204,60 M-98,52 L-182,66" stroke="${C.ink}" stroke-width="30" stroke-linecap="round"/>
      <path d="M-120,42 L-204,60 M-98,52 L-182,66" stroke="${C.cat}" stroke-width="22" stroke-linecap="round"/>
      <g transform="translate(-166 6) scale(0.9)">${head({ eyes: 'closed', mouth: 'small' })}</g>
      ${tail2('M150,-40 Q202,-96 234,-44')}
      <path d="M222,-72 Q232,-60 234,-44" stroke="${C.dark}" stroke-width="8" fill="none" stroke-linecap="round"/>
    </g>
  `),

  'kitten': wrap(800, 600, '#AEB5BE', `
    <rect width="800" height="600" fill="#AEB5BE"/>
    <rect y="420" width="800" height="180" fill="#8E949C"/>
    <path d="M60,20 L40,80 M160,60 L140,120 M260,10 L240,70 M360,50 L340,110 M460,20 L440,80 M560,60 L540,120 M660,10 L640,70 M740,50 L720,110 M100,160 L80,220 M300,170 L280,230 M500,160 L480,220 M700,170 L680,230" stroke="#E6EBF0" stroke-width="4" stroke-linecap="round"/>
    <ellipse cx="400" cy="540" rx="240" ry="18" fill="#A0A8B2" opacity="0.7"/>
    <g transform="translate(400 470)">
      <path d="M-120,-40 L-150,-104 L-60,-62 Z" fill="#B99870" stroke="${C.ink}" stroke-width="4" stroke-linejoin="round"/>
      <path d="M120,-40 L150,-104 L60,-62 Z" fill="#B99870" stroke="${C.ink}" stroke-width="4" stroke-linejoin="round"/>
      <g transform="translate(0 -70) scale(0.58)">${head({ eyes: 'wide', mouth: 'frown' })}</g>
      <path d="M-120,-40 L120,-40 L120,70 L-120,70 Z" fill="#CDAF86" stroke="${C.ink}" stroke-width="4"/>
      <line x1="-120" y1="-40" x2="120" y2="-40" stroke="${C.ink}" stroke-width="4"/>
      ${pawPrint(60, 20, 0.9, 'rgba(81,66,59,0.35)')}
    </g>
  `),

  'first-home': wrap(800, 600, '#F1E4D0', `
    ${room({ wall: '#F1E4D0', floor: '#D8C3A3' })}
    <g transform="translate(400 430)">
      <path d="M-150,-130 Q0,-210 150,-130" fill="none" stroke="${C.ink}" stroke-width="8" stroke-linecap="round"/>
      <rect x="-150" y="-130" width="300" height="170" rx="24" fill="#C9D3DD" stroke="${C.ink}" stroke-width="4"/>
      <rect x="-110" y="-100" width="220" height="110" rx="40" fill="#5B6670"/>
      <g transform="translate(0 -42) scale(0.72)">${head({ eyes: 'wide', mouth: 'small' })}</g>
      <ellipse cx="-40" cy="6" rx="22" ry="12" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
      <ellipse cx="40" cy="6" rx="22" ry="12" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
      <rect x="-150" y="6" width="300" height="34" rx="10" fill="#B5C1CC" stroke="${C.ink}" stroke-width="4"/>
    </g>
    <g transform="translate(660 480)">
      <path d="M-40,-24 Q-40,-2 -20,-2 L50,-2 Q62,-2 62,-12 Q62,-22 40,-22 L-10,-34 Q-30,-36 -40,-24 Z" fill="#9A7B5E" stroke="${C.ink}" stroke-width="3"/>
      <path d="M-40,-24 Q-40,-2 -20,-2 L30,-2 Q40,-2 40,-12 Q40,-22 20,-22 L-10,-34" fill="#B8966D" stroke="${C.ink}" stroke-width="3" transform="translate(40 -30)"/>
    </g>
  `),

  'door': wrap(800, 600, '#EDE3D3', `
    <rect width="800" height="600" fill="#EDE3D3"/>
    <rect y="440" width="800" height="160" fill="#D9BE9A"/>
    <rect x="150" y="40" width="420" height="400" fill="#C9A77E" stroke="${C.ink}" stroke-width="5"/>
    <rect x="570" y="40" width="70" height="400" fill="#FFF4C9" stroke="${C.ink}" stroke-width="5"/>
    <path d="M584,70 L626,70 M584,110 L626,110 M584,150 L626,150 M584,190 L626,190 M584,230 L626,230" stroke="#F9D77A" stroke-width="4"/>
    <rect x="180" y="70" width="170" height="340" fill="none" stroke="#A9865E" stroke-width="4"/>
    <rect x="380" y="70" width="160" height="340" fill="none" stroke="#A9865E" stroke-width="4"/>
    <circle cx="535" cy="250" r="12" fill="#8E7B66" stroke="${C.ink}" stroke-width="3"/>
    <g transform="translate(470 420)">
      <path d="M-50,160 Q-80,60 -30,-20 Q0,-60 40,-30 Q80,40 50,160 Z" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
      <path d="M-30,40 Q-10,90 -20,150 M20,20 Q40,90 30,150" stroke="${C.dark}" stroke-width="9" fill="none" stroke-linecap="round"/>
      <path d="M30,-20 L100,-126 M60,-10 L122,-104" stroke="${C.ink}" stroke-width="32" stroke-linecap="round"/>
      <path d="M30,-20 L100,-126 M60,-10 L122,-104" stroke="${C.cat}" stroke-width="24" stroke-linecap="round"/>
      <path d="M94,-136 L104,-128 M116,-114 L126,-106" stroke="${C.ink}" stroke-width="2.5"/>
      <g transform="translate(0 -50) scale(0.95)">${head({ eyes: 'happy' })}</g>
      ${tail2('M-50,120 Q-124,132 -112,60')}
      <ellipse cx="-30" cy="160" rx="30" ry="14" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
      <ellipse cx="30" cy="160" rx="30" ry="14" fill="${C.cat}" stroke="${C.ink}" stroke-width="4"/>
    </g>
  `),

  'birthday': wrap(800, 600, '#F3DDD8', `
    <rect width="800" height="600" fill="#F3DDD8"/>
    <g fill="${C.sage}"><rect x="120" y="80" width="16" height="8" transform="rotate(20 120 80)"/><rect x="640" y="120" width="16" height="8" transform="rotate(-30 640 120)"/><rect x="380" y="60" width="16" height="8" transform="rotate(10 380 60)"/></g>
    <g fill="${C.kraft}"><circle cx="200" cy="150" r="6"/><circle cx="700" cy="60" r="6"/><circle cx="320" cy="110" r="5"/></g>
    <g fill="${C.pink}"><rect x="90" y="220" width="16" height="8" transform="rotate(-15 90 220)"/><rect x="720" cy="200" width="16" height="8" transform="rotate(35 720 200)"/><circle cx="560" cy="70" r="5"/></g>
    <rect y="400" width="800" height="200" fill="#D8C3A3"/>
    <rect x="60" y="360" width="680" height="24" fill="${C.white}" stroke="${C.ink}" stroke-width="4"/>
    <g transform="translate(240 360)">
      <rect x="-80" y="-70" width="160" height="70" rx="10" fill="#FFF3E0" stroke="${C.ink}" stroke-width="4"/>
      <path d="M-80,-52 Q-60,-30 -40,-52 Q-20,-30 0,-52 Q20,-30 40,-52 Q60,-30 80,-52 L80,-70 L-80,-70 Z" fill="${C.pink}"/>
      <rect x="-4" y="-110" width="8" height="40" fill="${C.sage}" stroke="${C.ink}" stroke-width="2"/>
      <ellipse cx="0" cy="-120" rx="7" ry="12" fill="#F6C87A" stroke="${C.ink}" stroke-width="2"/>
    </g>
    ${sitting(560, 230, 0.95, { eyes: 'happy' })}
    <path d="M524,186 L560,70 L596,186 Z" fill="${C.pink}" stroke="${C.ink}" stroke-width="4" stroke-linejoin="round"/>
    <circle cx="560" cy="66" r="11" fill="${C.sage}" stroke="${C.ink}" stroke-width="3"/>
    <path d="M534,140 L586,156 M548,104 L576,114" stroke="${C.white}" stroke-width="4" stroke-linecap="round"/>
  `),

  'nails': wrap(800, 600, '#E6D8C3', `
    <rect width="800" height="600" fill="#E6D8C3"/>
    <g opacity="0.5">${Array.from({ length: 16 }, (_, i) => {
      const a = i * Math.PI / 8
      return `<path d="M400,300 L${(400 + Math.cos(a) * 650).toFixed(0)},${(300 + Math.sin(a) * 650).toFixed(0)}" stroke="#C9A77E" stroke-width="34"/>`
    }).join('')}</g>
    <rect y="440" width="800" height="160" fill="#D9BE9A"/>
    <g transform="translate(400 420)">
      <rect x="-180" y="-60" width="360" height="120" rx="60" fill="${C.pink}" stroke="${C.ink}" stroke-width="4"/>
      <path d="M-120,-58 Q-100,0 -120,58 M-40,-60 Q-20,0 -40,60 M40,-60 Q60,0 40,60 M120,-58 Q140,0 120,58" stroke="#C98D88" stroke-width="8" fill="none"/>
      <g transform="translate(0 -82) scale(0.95)">${head({ eyes: 'angry', mouth: 'frown' })}</g>
    </g>
    <g transform="translate(660 480) rotate(-20)">
      <path d="M0,0 L72,-12 M0,0 L72,12" stroke="#8E7B66" stroke-width="10" stroke-linecap="round"/>
      <path d="M-32,-14 L0,0 L-32,14 Z" fill="#C9D3DD" stroke="${C.ink}" stroke-width="3" stroke-linejoin="round"/>
      <circle cx="0" cy="0" r="5" fill="${C.ink}"/>
    </g>
    <g transform="translate(540 250)" stroke="${C.ink}" stroke-width="6" stroke-linecap="round" fill="none">
      <path d="M-6,-24 Q4,-13 -6,-2"/><path d="M6,-24 Q-4,-13 6,-2"/><path d="M-6,2 Q4,13 -6,24"/><path d="M6,2 Q-4,13 6,24"/>
      <path d="M-24,-6 Q-13,4 -2,-6"/><path d="M-24,6 Q-13,-4 -2,6"/><path d="M2,-6 Q13,4 24,-6"/><path d="M2,6 Q13,-4 24,6"/>
    </g>
  `),

  'avatar': wrap(600, 600, C.pink, `
    <rect width="600" height="600" fill="${C.pink}"/>
    <circle cx="300" cy="300" r="236" fill="${C.paper}"/>
    <g transform="translate(300 330) scale(1.9)">${head({ eyes: 'happy', collar: true })}</g>
    ${pawPrint(110, 120, 1.3, 'rgba(255,253,248,0.8)')}
    ${pawPrint(500, 480, 1.0, 'rgba(255,253,248,0.7)')}
  `),
}

// ===================================================================
// 二、粗糙涂鸦贴纸（黑线手绘风）
// ===================================================================
const INK = '#51423B'
const d = (p, w = 7) => `<path d="${p}" fill="none" stroke="${INK}" stroke-width="${w}" stroke-linecap="round" stroke-linejoin="round"/>`
const sticker = (body) => `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 240 240" width="240" height="240">${body}</svg>`

function doodleHead({ eyes = 'dots', mouth = 'w' } = {}) {
  const e = {
    dots: `<circle cx="105" cy="108" r="6" fill="${INK}"/><circle cx="150" cy="108" r="6" fill="${INK}"/>`,
    happy: d('M96,108 Q105,98 114,108', 6) + d('M141,108 Q150,98 159,108', 6),
    angry: d('M98,104 L112,110', 6) + d('M157,104 L143,110', 6) + d('M94,92 L114,99', 6) + d('M161,92 L141,99', 6),
    sleepy: d('M97,108 Q105,114 113,108', 6) + d('M142,108 Q150,114 158,108', 6),
    wide: `<circle cx="105" cy="108" r="9" fill="#fff" stroke="${INK}" stroke-width="5"/><circle cx="150" cy="108" r="9" fill="#fff" stroke="${INK}" stroke-width="5"/><circle cx="105" cy="108" r="3" fill="${INK}"/><circle cx="150" cy="108" r="3" fill="${INK}"/>`,
    smug: d('M96,106 L114,106', 6) + d('M141,106 L159,106', 6),
    sad: d('M97,104 Q105,112 113,104', 6) + d('M142,104 Q150,112 158,104', 6),
  }[eyes]
  const m = {
    w: d('M120,126 Q114,136 106,130 M120,126 Q126,136 134,130', 5),
    open: `<path d="M108,128 Q120,152 132,128 Q120,134 108,128 Z" fill="${INK}"/>`,
    frown: d('M110,138 Q120,128 130,138', 5),
    smile: d('M106,128 Q120,142 134,128', 5),
    flat: d('M110,132 L130,132', 5),
  }[mouth]
  return `<path d="M58,118 Q54,70 92,62 L84,28 L118,58 Q140,54 150,60 L182,26 L176,62 Q206,74 202,118 Q200,160 130,164 Q62,160 58,118 Z" fill="#fff" stroke="${INK}" stroke-width="7" stroke-linejoin="round"/>
    ${e}<path d="M114,118 L126,118 L120,126 Z" fill="${INK}"/>${m}
    ${d('M92,120 L62,114', 4)}${d('M92,128 L62,132', 4)}${d('M163,120 L193,114', 4)}${d('M163,128 L193,132', 4)}`
}
const doodleBody = `<path d="M80,164 Q70,232 120,234 Q170,232 160,164 Z" fill="#fff" stroke="${INK}" stroke-width="7" stroke-linejoin="round"/>`
const zzz = `<text x="178" y="70" font-size="34" font-weight="700" fill="${INK}" font-family="${HAND}">z</text><text x="204" y="44" font-size="24" font-weight="700" fill="${INK}" font-family="${HAND}">z</text>`
const heart = (x, y, s, fill = C.pink) => `<path transform="translate(${x} ${y}) scale(${s})" d="M0,10 C-8,-4 -30,4 -26,18 C-23,28 0,44 0,44 C0,44 23,28 26,18 C30,4 8,-4 0,10 Z" fill="${fill}" stroke="${INK}" stroke-width="5" stroke-linejoin="round"/>`

const stickers = {
  'thumbs-up': sticker(`${doodleBody}${doodleHead({ eyes: 'happy' })}
    ${d('M160,182 Q200,168 196,124')}<circle cx="196" cy="112" r="15" fill="#fff" stroke="${INK}" stroke-width="7"/>${d('M190,98 Q184,80 200,78')}
    ${d('M70,176 L70,212', 7)}<ellipse cx="100" cy="234" rx="20" ry="8" fill="#fff" stroke="${INK}" stroke-width="6"/><ellipse cx="140" cy="234" rx="20" ry="8" fill="#fff" stroke="${INK}" stroke-width="6"/>`),

  'angry': sticker(`${doodleBody}${doodleHead({ eyes: 'angry', mouth: 'frown' })}
    ${d('M82,186 Q120,166 158,186')}${d('M82,200 Q120,180 158,200')}
    <g transform="translate(204 56)" stroke="${INK}" stroke-width="6" stroke-linecap="round" fill="none"><path d="M-6,-22 Q4,-11 -6,0"/><path d="M6,-22 Q-4,-11 6,0"/><path d="M-6,4 Q4,15 -6,26"/><path d="M6,4 Q-4,15 6,26"/></g>`),

  'sleep': sticker(`<path d="M40,196 Q40,160 90,154 L196,158 Q226,164 222,196 Q218,220 130,222 Q50,222 40,196 Z" fill="#fff" stroke="${INK}" stroke-width="7" stroke-linejoin="round"/>
    <g transform="translate(20 40) scale(0.8)">${doodleHead({ eyes: 'sleepy', mouth: 'flat' })}</g>${zzz}
    ${d('M150,196 Q180,206 200,186', 6)}`),

  'heart': sticker(`${doodleBody}${doodleHead({ eyes: 'happy', mouth: 'smile' })}${heart(190, 60, 1)}${heart(212, 110, 0.6)}${heart(30, 80, 0.7)}
    ${d('M84,170 L60,130', 7)}<circle cx="58" cy="124" r="11" fill="#fff" stroke="${INK}" stroke-width="6"/>`),

  'knock-cup': sticker(`${d('M28,204 L216,204', 7)}
    <g transform="translate(0 46) scale(0.78)">${doodleBody}${doodleHead({ eyes: 'smug', mouth: 'smile' })}</g>
    ${d('M124,190 L162,182', 7)}
    <g transform="translate(184 176) rotate(28)"><path d="M-20,-24 L20,-24 L17,22 L-17,22 Z" fill="#fff" stroke="${INK}" stroke-width="6" stroke-linejoin="round"/><path d="M20,-12 Q38,-12 34,2 Q32,12 17,10" fill="none" stroke="${INK}" stroke-width="6"/></g>
    ${d('M150,140 L156,156', 5)}${d('M172,136 L176,150', 5)}`),

  'box': sticker(`<g transform="translate(20 30) scale(0.86)">${doodleHead({ eyes: 'happy' })}</g>
    <path d="M44,176 L196,176 L196,228 L44,228 Z" fill="${C.kraft}" stroke="${INK}" stroke-width="7" stroke-linejoin="round"/>
    ${d('M44,176 L16,148')}${d('M196,176 L224,148')}<line x1="44" y1="176" x2="196" y2="176" stroke="${INK}" stroke-width="7"/>
    <rect x="108" y="176" width="26" height="52" fill="${C.pink}" opacity="0.7"/>`),

  'fish': sticker(`${doodleBody}${doodleHead({ eyes: 'happy', mouth: 'open' })}
    <path d="M90,196 Q140,170 196,196 Q140,222 90,196 Z" fill="#A8C8D8" stroke="${INK}" stroke-width="6" stroke-linejoin="round"/>
    <path d="M196,196 L224,176 L218,196 L224,216 Z" fill="#A8C8D8" stroke="${INK}" stroke-width="6" stroke-linejoin="round"/>
    <circle cx="108" cy="192" r="4" fill="${INK}"/>${d('M130,184 Q140,196 130,208', 4)}
    ${d('M82,180 L92,196', 7)}${d('M158,180 L148,196', 7)}`),

  'wave': sticker(`${doodleBody}${doodleHead({ eyes: 'happy' })} ${d('M160,180 Q204,170 214,130', 7)}<circle cx="216" cy="120" r="13" fill="#fff" stroke="${INK}" stroke-width="7"/>
    ${d('M206,88 L198,72', 5)}${d('M222,86 L226,70', 5)}${d('M236,98 L246,88', 5)}`),

  'birthday': sticker(`${doodleBody}${doodleHead({ eyes: 'happy', mouth: 'open' })}
    <path d="M96,62 L128,12 L160,62 Z" fill="${C.pink}" stroke="${INK}" stroke-width="6" stroke-linejoin="round"/><circle cx="128" cy="10" r="7" fill="${C.sage}" stroke="${INK}" stroke-width="4"/>
    ${d('M108,44 L146,52', 4)}${heart(40, 70, 0.6, C.sage)}${heart(196, 90, 0.5, C.kraft)}`),

  'paw': sticker(`${pawPrint(120, 124, 3.8, INK)}`),

  'meow': sticker(`<path d="M34,38 Q34,16 56,16 L160,16 Q182,16 182,38 L182,84 Q182,106 160,106 L96,106 L70,134 L80,106 L56,106 Q34,106 34,84 Z" fill="#fff" stroke="${INK}" stroke-width="7" stroke-linejoin="round"/>
    <text x="108" y="84" font-size="52" text-anchor="middle" font-weight="700" fill="${INK}" font-family="KaiTi, STKaiti, cursive">喵</text>
    <g transform="translate(36 112) scale(0.78)">${doodleBody}${doodleHead({ eyes: 'dots', mouth: 'open' })}</g>`),

  'zoomies': sticker(`<path d="M30,150 Q36,110 90,106 L176,112 Q222,120 218,154 Q214,184 130,186 Q40,186 30,150 Z" fill="#fff" stroke="${INK}" stroke-width="7" stroke-linejoin="round"/>
    ${d('M70,182 L52,214', 7)}${d('M100,186 L92,218', 7)}${d('M160,186 L178,214', 7)}${d('M184,182 L206,210', 7)}
    <g transform="translate(124 30) scale(0.72)">${doodleHead({ eyes: 'wide', mouth: 'open' })}</g>
    ${d('M30,136 L4,136', 6)}${d('M34,158 L8,160', 6)}${d('M44,110 L22,96', 6)}${d('M96,82 L92,60', 6)}`),

  'sad': sticker(`${doodleBody}${doodleHead({ eyes: 'sad', mouth: 'frown' })}
    <path d="M102,118 q10,20 0,30 q-10,-10 0,-30 Z" fill="#8FB8D8" stroke="${INK}" stroke-width="4"/><path d="M150,118 q10,20 0,30 q-10,-10 0,-30 Z" fill="#8FB8D8" stroke="${INK}" stroke-width="4"/>`),

  'smug': sticker(`${doodleBody}${doodleHead({ eyes: 'smug', mouth: 'smile' })}
    ${d('M80,186 Q120,208 160,186', 7)}`),

  'star': sticker(`<path d="M120,30 L138,94 L204,94 L150,132 L170,198 L120,158 L70,198 L90,132 L36,94 L102,94 Z" fill="#F6C87A" stroke="${INK}" stroke-width="6" stroke-linejoin="round"/>
    <circle cx="106" cy="112" r="4" fill="${INK}"/><circle cx="134" cy="112" r="4" fill="${INK}"/>${d('M108,126 Q120,136 132,126', 4)}`),
}

// ===================================================================
mkdirSync(SEED, { recursive: true })
mkdirSync(STICKERS, { recursive: true })
for (const [name, svg] of Object.entries(scenes)) writeFileSync(join(SEED, `${name}.svg`), svg)
for (const [name, svg] of Object.entries(stickers)) writeFileSync(join(STICKERS, `${name}.svg`), svg)
console.log(`seed 插画 ${Object.keys(scenes).length} 张 → ${SEED}`)
console.log(`贴纸 ${Object.keys(stickers).length} 张 → ${STICKERS}`)
