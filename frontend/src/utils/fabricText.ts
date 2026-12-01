import type { Canvas, StaticCanvas, Textbox } from 'fabric'

const CJK = /[\u3400-\u9fff\uf900-\ufaff\u3000-\u303f\uff66-\uff9f]/

/**
 * Fabric 的 Textbox 默认按空格换行。中文没有空格，整句会被当成一个"词"：
 * 不折行、还会把文本框宽度撑成整句的自然宽度，溢出到页面外。
 *
 * 这里在布局载入后给所有含中文的文本框打开"按字符换行"，并把宽度恢复成保存时的值
 * （载入时宽度已被撑开，所以要从原始 JSON 里按顺序取回）。
 * 兼容旧数据：布局保存时没有这个设置也没关系，渲染前统一补上。
 */
export function enableCjkWrap(canvas: Canvas | StaticCanvas, layoutJson: string) {
  let saved: { objects?: Array<{ width?: number }> } | null = null
  try {
    saved = JSON.parse(layoutJson)
  } catch {
    saved = null
  }
  const savedObjects = saved?.objects ?? []

  canvas.getObjects().forEach((o, i) => {
    const t = o as Textbox
    if (t.type !== 'textbox' || typeof t.text !== 'string' || !CJK.test(t.text) || t.splitByGrapheme) return
    t.splitByGrapheme = true
    const w = savedObjects[i]?.width
    if (typeof w === 'number' && Number.isFinite(w) && w > 0) {
      t.width = w
    }
    t.initDimensions()
    t.setCoords()
    t.dirty = true
  })
}
