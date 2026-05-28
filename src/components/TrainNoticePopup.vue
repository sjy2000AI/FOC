<template>
  <el-dialog
    v-model="visible"
    :show-close="false"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    :width="isExamDateChange ? '560px' : '760px'"
    class="train-notice-dialog"
    append-to-body
    destroy-on-close
  >
    <template #header>
      <div class="dialog-header">
        <div class="header-left" v-if="!isExamDateChange">
          <div class="warn-icon">!</div>
          <div class="title">{{ dialogTitle }}</div>
        </div>
        <div v-else class="change-header">
          <div class="change-title">{{ payload.subject || '培训变更' }}</div>
          <div class="change-date">{{ changePayload.noticeDate || '-' }}</div>
        </div>
      </div>
    </template>

    <div v-if="isExamDateChange" class="change-content">
      <div class="change-message">
        {{ changePayload.message || '您报名的岗位资质考试日期已调整' }}
      </div>
      <div class="change-box">
        <div class="change-row">
          <span class="k">考试日期</span>
          <span class="v old">{{ changePayload.oldExamDate || '-' }}</span>
          <span class="arrow">→</span>
          <span class="v new">{{ changePayload.newExamDate || '-' }}</span>
        </div>
        <div class="change-row">
          <span class="k">报名截止</span>
          <span class="v new">{{ changePayload.newDeadline || '-' }}</span>
        </div>
      </div>
      <div class="change-cert">涉及资质：{{ changePayload.certificates || '-' }}</div>
    </div>

    <div v-else class="content">
      <div class="row">
        <div class="label">主题：</div>
        <div class="value">{{ payload.subject || '-' }}</div>
      </div>

      <div class="row">
        <div class="label">内容：</div>
        <div class="value prewrap">{{ payload.contentText || '-' }}</div>
      </div>
    </div>

    <template #footer>
      <div class="footer">
        <el-button v-if="!isExamDateChange" @click="snooze" :disabled="actionLoading"
          >稍后提醒</el-button
        >
        <el-button type="primary" @click="acknowledge" :loading="actionLoading">我知道了</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getNotice, listMessage } from '@/api/system/notice'
import useUserStore from '@/store/modules/user'

const POLL_MS = 30_000
const SNOOZE_MS = 1 * 60_000
const SHOW_WINDOW_MS = 10 * 60_000

const userStore = useUserStore()
const { proxy } = getCurrentInstance()

// 👇 加载字典（和列表页完全一样）
const { train_certificate_name } = proxy.useDict('train_certificate_name')

const visible = ref(false)
const actionLoading = ref(false)

const current = ref(null)
const detail = ref(null)

const pollTimer = ref(null)
const showingId = ref(null)

const storageKeyAcked = 'train_notice_acked'
const storageKeySnooze = 'train_notice_snooze_until'
const ACKED_TTL_MS = 24 * 60 * 60_000

const payload = computed(() => {
  const d = detail.value || {}
  const rawContent =
    d.noticeContent ?? d.notice_content ?? d.content ?? d.noticeText ?? d.notice_text
  const decoded = decodeNoticeContent(rawContent)
  const parsed = parseTrainingPayload(decoded)

  const directStart =
    parseDateLike(
      d.startTime ??
        d.happenTime ??
        d.happen_time ??
        d.beginTime ??
        d.begin_time ??
        d.trainStartTime ??
        d.train_start_time ??
        d.planSendTime ??
        d.plan_send_time ??
        (Array.isArray(d.trainTimeRange) ? d.trainTimeRange[0] : null)
    ) || null
  const directEnd =
    parseDateLike(
      d.endTime ??
        d.finishTime ??
        d.finish_time ??
        d.trainEndTime ??
        d.train_end_time ??
        (Array.isArray(d.trainTimeRange) ? d.trainTimeRange[1] : null)
    ) || null

  const contentText = stripHtml(decoded)
  return {
    subject: parsed.subject || d.subject || d.trainSubject || '',
    contentText,
    startTime: directStart || parsed.startTime,
    endTime: directEnd || parsed.endTime,
    remindType: (d.remindType || parsed.remindType || current.value?.remindType || '')
      .toString()
      .toUpperCase()
  }
})

// ====================== 核心修改在这里 ======================
const changePayload = computed(() => {
  const d = detail.value || {}
  const rawContent = d.noticeContent ?? d.notice_content ?? d.content ?? ''
  const decoded = decodeNoticeContent(rawContent)
  try {
    const obj = JSON.parse(decoded)

    // 👇 把证书ID 转成名称（完全模仿列表写法）
    let certText = obj.certificates || ''
    if (certText && typeof certText === 'string') {
      const dictArr = train_certificate_name.value || []
      certText = certText
        .split(',')
        .map((id) => {
          const item = dictArr.find((i) => i.value === id)
          return item ? item.label : id
        })
        .filter(Boolean)
        .join('、')
    }

    return {
      scene: obj.scene || '',
      noticeDate: obj.noticeDate || (d.createTime ? String(d.createTime).slice(0, 10) : ''),
      message: obj.message || '',
      oldExamDate: obj.oldExamDate || '',
      newExamDate: obj.newExamDate || '',
      oldDeadline: obj.oldDeadline || '',
      newDeadline: obj.newDeadline || '',
      certificates: certText // 👈 已经是名称了
    }
  } catch {
    return {
      scene: '',
      noticeDate: d.createTime ? String(d.createTime).slice(0, 10) : '',
      message: '',
      oldExamDate: '',
      newExamDate: '',
      oldDeadline: '',
      newDeadline: '',
      certificates: ''
    }
  }
})
// ============================================================

const isExamDateChange = computed(() => {
  const title = String((detail.value?.noticeTitle ?? detail.value?.notice_title ?? '') || '')
  return title.includes('培训变更') || changePayload.value.scene === 'EXAM_DATE_CHANGE'
})

const dialogTitle = computed(() => {
  if (isExamDateChange.value) return '培训变更'
  const rt = (payload.value.remindType || current.value?.remindType || '').toString().toUpperCase()
  return rt === 'BEFORE_10_MIN' ? '培训即将开始' : '培训通知'
})

function decodeNoticeContent(content) {
  if (!content) return ''
  if (typeof content !== 'string') return String(content)

  const maybeB64 = /^[A-Za-z0-9+/=\s]+$/.test(content) && content.length % 4 === 0
  if (!maybeB64) return content
  try {
    return decodeURIComponent(escape(window.atob(content)))
  } catch {
    return content
  }
}

function stripHtml(s) {
  return String(s || '')
    .replace(/<[^>]*>/g, '')
    .replace(/&nbsp;/g, ' ')
    .trim()
}

function parseDateLike(input) {
  if (!input) return null
  if (input instanceof Date) return Number.isNaN(input.getTime()) ? null : input
  if (typeof input === 'number') {
    const d = new Date(input)
    return Number.isNaN(d.getTime()) ? null : d
  }
  const s = String(input).trim()
  const normalized = s.replace(/-/g, '/')
  const d = new Date(normalized)
  return Number.isNaN(d.getTime()) ? null : d
}

function parseTrainingPayload(decodedContent) {
  const text = stripHtml(decodedContent)

  try {
    const obj = JSON.parse(decodedContent)
    const subject = obj.subject ?? obj.trainSubject ?? obj.noticeTitle
    const remindType = obj.remindType ?? obj.remind_type ?? obj.remind ?? obj.remindTimeType

    const startTime = parseDateLike(
      obj.startTime ??
        obj.happenTime ??
        obj.beginTime ??
        obj.trainStartTime ??
        obj.planSendTime ??
        (Array.isArray(obj.trainTimeRange) ? obj.trainTimeRange[0] : null)
    )
    const endTime = parseDateLike(
      obj.endTime ??
        obj.finishTime ??
        obj.endTimeStr ??
        obj.trainEndTime ??
        (Array.isArray(obj.trainTimeRange) ? obj.trainTimeRange[1] : null)
    )

    return { subject, remindType, startTime, endTime }
  } catch {}

  const subject = pickAfter(text, /主题[:：]\s*/)

  const startEnd = pickTimeRange(text)
  const startTime = startEnd?.startTime || null
  const endTime = startEnd?.endTime || null

  return { subject, startTime, endTime }
}

function pickAfter(text, prefixRe) {
  const m = text.match(new RegExp(`${prefixRe.source}(.+?)(\\s{2,}|\\n|$)`))
  return m ? m[1].trim() : undefined
}

function pickTimeRange(text) {
  const m = text.match(
    /(\d{4}[/-]\d{1,2}[/-]\d{1,2})\s*(\d{1,2}:\d{2})(?::\d{2})?\s*[-~—]\s*(\d{4}[/-]\d{1,2}[/-]\d{1,2})?\s*(\d{1,2}:\d{2})(?::\d{2})?/
  )
  if (!m) return null
  const startDate = m[1]
  const startHM = m[2]
  const endDate = m[3] || startDate
  const endHM = m[4]
  const startTime = parseDateLike(`${startDate} ${startHM}:00`)
  const endTime = parseDateLike(`${endDate} ${endHM}:00`)
  if (!startTime || !endTime) return null
  return { startTime, endTime }
}

function getMap(key) {
  try {
    const raw = localStorage.getItem(key)
    const obj = raw ? JSON.parse(raw) : {}
    return obj && typeof obj === 'object' ? obj : {}
  } catch {
    return {}
  }
}

function setMapValue(key, id, ts, ttlMs) {
  const map = getMap(key)
  const now = Date.now()
  map[String(id)] = ts
  Object.entries(map).forEach(([k, v]) => {
    if (typeof v !== 'number' || now - v > ttlMs) delete map[k]
  })
  localStorage.setItem(key, JSON.stringify(map))
}

function isWithinTtl(key, id, ttlMs) {
  const map = getMap(key)
  const ts = map[String(id)]
  if (typeof ts !== 'number') return false
  return Date.now() - ts <= ttlMs
}

function setAcked(id) {
  setMapValue(storageKeyAcked, id, Date.now(), ACKED_TTL_MS)
}

function getSnoozeMap() {
  try {
    const raw = localStorage.getItem(storageKeySnooze)
    const obj = raw ? JSON.parse(raw) : {}
    return obj && typeof obj === 'object' ? obj : {}
  } catch {
    return {}
  }
}

function setSnooze(id, untilTs) {
  const map = getSnoozeMap()
  map[String(id)] = untilTs
  localStorage.setItem(storageKeySnooze, JSON.stringify(map))
}

function isSnoozed(id) {
  const map = getSnoozeMap()
  const until = map[String(id)]
  return typeof until === 'number' && until > Date.now()
}

function getRemindTypeFromRow(row) {
  return (row?.remindType || row?.remind_type || row?.remind || row?.remindTypeStr || '')
    .toString()
    .toUpperCase()
}

function getRowBlockReason(row) {
  if (!row) return 'row is null'
  const type = row.noticeType ?? row.notice_type ?? row.type ?? row.msgType ?? row.msg_type
  if (String(type) !== '4') return `type!=4 (got ${String(type)})`

  const title = row.noticeTitle ?? row.notice_title ?? row.title ?? ''
  if (!(String(title).includes('培训通知') || String(title).includes('培训变更'))) {
    return `title not includes 培训通知/培训变更 (got ${String(title)})`
  }

  const state = row.noticeState ?? row.notice_state ?? row.state ?? row.readFlag ?? row.read_flag
  if (!(state === 0 || String(state) === '0')) return `not unread (noticeState=${String(state)})`

  const noticeId = row.noticeId ?? row.notice_id ?? row.id
  if (!noticeId) return 'missing noticeId'

  if (isWithinTtl(storageKeyAcked, noticeId, ACKED_TTL_MS)) return 'already acked locally'
  if (isSnoozed(noticeId)) return 'snoozed locally'

  return null
}

function isWithinBefore10MinWindow(startTime) {
  if (!startTime) return false
  const diff = startTime.getTime() - Date.now()
  return diff > 0 && diff <= SHOW_WINDOW_MS
}

function shouldShowByRemindType(remindType, startTime) {
  if (remindType === 'SEND') return true
  if (remindType === 'BEFORE_10_MIN') return isWithinBefore10MinWindow(startTime)
  return true
}

function isExpiredByTime(startTime, endTime) {
  const now = Date.now()
  if (endTime && endTime.getTime() <= now) return true
  if (startTime && !endTime) return startTime.getTime() + 2 * 60 * 60_000 <= now
  return false
}

function rememberShown(noticeId) {
  setAcked(noticeId)
}

async function fetchAndShow(row) {
  const noticeId = row.noticeId ?? row.notice_id ?? row.id
  if (!noticeId) return
  if (showingId.value && String(showingId.value) === String(noticeId)) return

  showingId.value = noticeId
  current.value = row
  detail.value = row

  if (isExpiredByTime(payload.value.startTime, payload.value.endTime)) {
    console.info('[TrainNoticePopup] skip: expired', {
      noticeId,
      remindType: payload.value.remindType,
      startTime: payload.value.startTime,
      endTime: payload.value.endTime
    })
    rememberShown(noticeId)
    clearDialogState()
    return
  }

  const rt = (payload.value.remindType || getRemindTypeFromRow(row) || '').toString().toUpperCase()
  const st = payload.value.startTime
  if (!shouldShowByRemindType(rt, st)) {
    if (rt === 'BEFORE_10_MIN' && !st) {
      console.info('[TrainNoticePopup] skip: BEFORE_10_MIN but missing startTime', { noticeId, rt })
    } else {
      console.info('[TrainNoticePopup] skip: not in remind window', {
        noticeId,
        rt,
        startTime: st,
        diffMs: st ? st.getTime() - Date.now() : null
      })
    }
    clearDialogState()
    return
  }

  console.info('[TrainNoticePopup] show dialog', { noticeId, rt })
  visible.value = true
}

function clearDialogState() {
  visible.value = false
  actionLoading.value = false
  current.value = null
  detail.value = null
  showingId.value = null
}

async function tick() {
  if (visible.value) return
  if (!userStore.token) return

  try {
    const res = await listMessage({
      pageNum: 1,
      pageSize: 20,
      noticeState: 0,
      createTimeSort: 'desc'
    })
    const rows = res?.rows || []

    const candidates = []
    const reasonCount = new Map()
    rows.forEach((r) => {
      const reason = getRowBlockReason(r)
      if (reason === null) candidates.push(r)
      else reasonCount.set(reason, reasonCount.get(reason) || 1)
    })

    console.debug('[TrainNoticePopup] tick', {
      rows: rows.length,
      candidates: candidates.length,
      reasons: Object.fromEntries(
        Array.from(reasonCount.entries())
          .sort((a, b) => b[1] - a[1])
          .slice(0, 8)
      )
    })
    if (candidates.length === 0) return

    const sendOne = candidates.find((r) => getRemindTypeFromRow(r) === 'SEND')
    if (sendOne) {
      await fetchAndShow(sendOne)
      return
    }

    const beforeOne = candidates.find((r) => getRemindTypeFromRow(r) === 'BEFORE_10_MIN')
    if (beforeOne) {
      await fetchAndShow(beforeOne)
      return
    }

    await fetchAndShow(candidates[0])
  } catch (e) {
    console.warn('轮询系统消息失败', e)
  }
}

function startPolling() {
  stopPolling()
  tick()
  pollTimer.value = window.setInterval(() => {
    if (document.visibilityState === 'visible') tick()
  }, POLL_MS)
}

function stopPolling() {
  if (pollTimer.value) {
    clearInterval(pollTimer.value)
    pollTimer.value = null
  }
}

async function acknowledge() {
  if (!current.value) return
  const noticeId = current.value.noticeId ?? current.value.notice_id ?? current.value.id
  if (!noticeId) return

  actionLoading.value = true
  try {
    await getNotice(noticeId)
    setAcked(noticeId)
    await userStore.getInfo()
    clearDialogState()
  } catch (e) {
    console.error('确认培训通知失败', e)
    ElMessage.error('操作失败，请稍后重试')
  } finally {
    actionLoading.value = false
  }
}

function snooze() {
  if (!current.value) return
  const noticeId = current.value.noticeId ?? current.value.id
  if (!noticeId) return

  setSnooze(noticeId, Date.now() + SNOOZE_MS)
  clearDialogState()
}

onMounted(() => {
  startPolling()
  document.addEventListener('visibilitychange', onVisibilityChange)
})

function onVisibilityChange() {
  if (document.visibilityState === 'visible') tick()
}

onBeforeUnmount(() => {
  stopPolling()
  document.removeEventListener('visibilitychange', onVisibilityChange)
})
</script>

<style scoped>
.train-notice-dialog :deep(.el-dialog__header) {
  padding: 16px 20px 8px;
}
.train-notice-dialog :deep(.el-dialog__body) {
  padding: 10px 20px;
}
.train-notice-dialog :deep(.el-dialog__footer) {
  padding: 10px 20px 16px;
}

.dialog-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.change-header {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

/* 修复超大字号，改成正常桌面端字号 */
.change-title {
  font-size: 18px;
  font-weight: 700;
  color: #111;
}
.change-date {
  font-size: 14px;
  color: #888;
}

.warn-icon {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #ffa000;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  font-size: 16px;
}

.title {
  font-size: 16px;
  font-weight: 700;
  color: #111;
}

.content {
  padding: 6px 0;
}

.change-content {
  padding: 4px 0 10px;
}

.change-message {
  font-size: 15px;
  color: #333;
  margin: 6px 0 16px;
}

.change-box {
  background: #f6f8fb;
  border-radius: 12px;
  padding: 16px;
}

.change-row {
  display: flex;
  align-items: center;
  gap: 10px;
  line-height: 36px;
  font-size: 15px;
  margin-bottom: 8px;
}

.change-row .k {
  color: #4f4f4f;
  min-width: 100px;
}
.change-row .v {
  font-weight: 600;
}
.change-row .old {
  color: #888;
  text-decoration: line-through;
}
.change-row .new {
  color: #2f5ee6;
}
.change-row .arrow {
  color: #8b8b8b;
}

.change-cert {
  margin-top: 14px;
  font-size: 14px;
  color: #4f4f4f;
}

.row {
  display: flex;
  align-items: flex-start;
  line-height: 28px;
  margin: 8px 0;
  font-size: 14px;
}
.label {
  width: 70px;
  color: #111;
  font-weight: 600;
}
.value {
  flex: 1;
  color: #111;
  word-break: break-word;
}
.prewrap {
  white-space: pre-wrap;
}

.footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
