/**
 * 将 YYYY-MM-DD 解析为本地日历日（避免 new Date('yyyy-mm-dd') 按 UTC 解析在西半球变成前一天，导致工作日多退一天）
 */
function parseYmdLocal(dateStr) {
  const s = String(dateStr).slice(0, 10)
  const parts = s.split('-')
  if (parts.length !== 3) return null
  const y = Number(parts[0])
  const mo = Number(parts[1]) - 1
  const day = Number(parts[2])
  if (!y || mo < 0 || mo > 11 || !day) return null
  const d = new Date(y, mo, day)
  return Number.isNaN(d.getTime()) ? null : d
}

/**
 * 从考试日向前回退 n 个工作日（仅跳过周末；节假日需后端或日历数据再扩展）
 * 考试日当天不计入；从考试日前一天开始往回数满 n 个工作日。
 */
export function subtractWorkingDays(dateStr, workingDayCount) {
  if (!dateStr || workingDayCount <= 0) return dateStr
  const d = parseYmdLocal(dateStr)
  if (!d) return dateStr
  let left = workingDayCount
  while (left > 0) {
    d.setDate(d.getDate() - 1)
    const w = d.getDay()
    if (w !== 0 && w !== 6) left -= 1
  }
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}

/**
 * 根据考试日配置推算下一次考试日期（YYYY-MM-DD）；优先使用接口返回的 lastExamDate
 */
export function resolvePlannedExamDate(cfg) {
  const d = cfg || {}
  if (d.lastExamDate) return String(d.lastExamDate).slice(0, 10)
  const mode = d.mode || 'MONTHLY'
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  if (mode === 'CUSTOM') {
    const cd = toYmd(d.customDate || d.customDates)
    if (cd) return cd
  }
  const dayNum = Number(d.monthlyDay || 15)
  return nextMonthlyOccurrence(today, dayNum)
}

function toYmd(v) {
  if (!v) return ''
  if (typeof v === 'string') return v.slice(0, 10)
  if (Array.isArray(v) && v.length) return String(v[0] || '').slice(0, 10)
  return ''
}

function nextMonthlyOccurrence(from, dayOfMonth) {
  const y = from.getFullYear()
  const m = from.getMonth()
  const lastDay = new Date(y, m + 1, 0).getDate()
  const dom = Math.min(dayOfMonth, lastDay)
  let candidate = new Date(y, m, dom)
  candidate.setHours(0, 0, 0, 0)
  if (candidate < from) {
    const nm = m + 1
    const ny = nm > 11 ? y + 1 : y
    const nmm = nm > 11 ? 0 : nm
    const ld = new Date(ny, nmm + 1, 0).getDate()
    const nd = Math.min(dayOfMonth, ld)
    candidate = new Date(ny, nmm, nd)
  }
  const yy = candidate.getFullYear()
  const mm = String(candidate.getMonth() + 1).padStart(2, '0')
  const dd = String(candidate.getDate()).padStart(2, '0')
  return `${yy}-${mm}-${dd}`
}
