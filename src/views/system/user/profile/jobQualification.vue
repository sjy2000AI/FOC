<template>
  <div class="job-qual">
    <div class="toolbar">
      <el-button type="primary" @click="openEnrollDialog()">报名</el-button>
    </div>

    <el-table v-loading="loading" :data="certRows" border stripe style="width: 100%">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column label="岗位名称" min-width="160" align="center">
        <template #default="{ row }">
          <dict-tag :options="train_certificate_name" :value="row.certificateName" />
        </template>
      </el-table-column>
      <el-table-column label="是否有效" width="120" align="center">
        <template #default="{ row }">
          <el-tag v-if="statusKey(row) === 'not_started'" type="info" effect="plain">未开始</el-tag>
          <el-tag v-else-if="statusKey(row) === 'expired'" type="danger" effect="plain">已失效</el-tag>
          <el-tag v-else-if="statusKey(row) === 'expiring'" type="warning" effect="plain">即将到期</el-tag>
          <el-tag v-else type="success" effect="plain">生效中</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="失效日期" width="120" align="center">
        <template #default="{ row }">
          {{ row.effectiveEnd ? parseTime(row.effectiveEnd, '{y}-{m}-{d}') : '—' }}
        </template>
      </el-table-column>
      <el-table-column label="首次获得日期" width="130" align="center">
        <template #default="{ row }">
          {{ row.firstEffectiveStart ? parseTime(row.firstEffectiveStart, '{y}-{m}-{d}') : '—' }}
        </template>
      </el-table-column>
      <el-table-column v-if="showMaturityCalcStartColumn" label="成熟期计算起始日期" width="150" align="center">
        <template #default="{ row }">
          {{ resolveMaturityCalcStartDate(row) ? parseTime(resolveMaturityCalcStartDate(row), '{y}-{m}-{d}') : '' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" align="center" fixed="right">
        <template #default="{ row }">
          <el-button
            v-if="canRenew(row)"
            link
            type="primary"
            @click="openEnrollDialog(row, 'renew')"
          >续期报名</el-button>
          <el-button
            v-if="canRecert(row)"
            link
            type="warning"
            @click="openEnrollDialog(row, 'recert')"
          >重新认证</el-button>
          <span v-if="!canRenew(row) && !canRecert(row)" class="muted">—</span>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog
      v-model="dialogVisible"
      title="岗位资质报名"
      width="560px"
      destroy-on-close
      class="enroll-dialog"
      @closed="resetDialog"
    >
      <div class="user-banner">
        <div class="user-banner__main">
          {{ displayUserCode }} · {{ displayNickName }}
        </div>
        <div class="user-banner__sub">{{ deptLine }}</div>
      </div>

      <el-form ref="formRef" :model="enrollForm" :rules="formRules" label-width="110px" label-position="top">
        <el-form-item label="选择资质" prop="certificateNames" required>
          <el-select
            v-model="enrollForm.certificateNames"
            placeholder="请选择"
            filterable
            multiple
            clearable
            collapse-tags
            :max-collapse-tags="5"
            collapse-tags-tooltip
            style="width: 100%"
          >
            <el-option
              v-for="opt in enrollableCertOptions"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="岗位类型" prop="postType" required>
          <el-radio-group v-model="enrollForm.postType">
            <el-radio
              v-for="d in train_certificate_posttype"
              :key="d.value"
              :label="d.value"
            >{{ d.label }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="计划考试日期" prop="planExamDate" required>
          <div class="exam-row">
            <el-date-picker
              v-model="enrollForm.planExamDate"
              type="date"
              value-format="YYYY-MM-DD"
              placeholder="选择日期"
              style="width: 220px"
              @change="onExamDateChange"
            />
            <el-button class="exam-nearest" @click="applyNearestExamDate">最近考试日</el-button>
          </div>
        </el-form-item>
      </el-form>

      <el-alert
        v-if="deadlineHint"
        type="warning"
        :closable="false"
        show-icon
        class="mb12"
      >
        <template #title>
          <span>报名截止：{{ deadlineHint }}（考前{{ signupWorkingDays }}个工作日）</span>
        </template>
      </el-alert>
      <el-alert type="info" :closable="false" show-icon>
        <template #title>
          <span>请注意：若遇特殊情况，考试时间发生变化以最新通知为准</span>
        </template>
      </el-alert>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitEnroll">提交报名</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, getCurrentInstance, ref, watch } from 'vue'
import { parseTime } from '@/utils/ruoyi'
import { listCertificate } from '@/api/train/certificate'
import { getExamDateConfig } from '@/api/train/examDateConfig'
import { addEnrollRegister } from '@/api/train/enrollRegister'
import { listBasicPermit } from '@/api/work/permit'
import { listAllWorkDocumenMdata } from '@/api/work/WorkDocumenMdata'
import { resolvePlannedExamDate, subtractWorkingDays } from '@/utils/trainEnroll'

const props = defineProps({
  user: { type: Object, default: () => ({}) },
  postGroup: { type: [String, Object], default: '' }
})

const { proxy } = getCurrentInstance()
const { train_certificate_name, train_certificate_posttype } = proxy.useDict(
  'train_certificate_name',
  'train_certificate_posttype'
)

const loading = ref(false)
const certRows = ref([])
const basicPermitRows = ref([])
const billTypeCodeByDesc = ref({})
const mDataRows = ref([])
const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const examConfig = ref(null)
/** 考前工作日数，来自考试日期配置 signupDeadlineDays */
const signupWorkingDays = ref(5)

const enrollForm = ref({
  certificateNames: [],
  postType: '',
  planExamDate: '',
  registerDeadline: ''
})

const formRules = {
  certificateNames: [{
    required: true,
    type: 'array',
    min: 1,
    message: '请至少选择一个资质',
    trigger: 'change'
  }],
  postType: [{ required: true, message: '请选择岗位类型', trigger: 'change' }],
  planExamDate: [{ required: true, message: '请选择计划考试日期', trigger: 'change' }]
}

const displayUserCode = computed(() => props.user?.userCode || props.user?.userName || '—')
const displayNickName = computed(() => props.user?.nickName || '—')

const deptLine = computed(() => {
  const dept = props.user?.myDept || ''
  const team = props.user?.myTeam || ''
  const post = typeof props.postGroup === 'string' ? props.postGroup : ''
  const parts = [dept, team, post].filter(Boolean)
  return parts.length ? parts.join(' · ') : '—'
})

const certBillTypeMapping = {
  '费用审核岗-差旅': ['差旅费用'],
  '费用审核岗-日常': ['日常费用', '采购业务'],
  '费用审核岗-营销A': ['营销费用A'],
  '费用审核岗-营销B': ['营销费用B'],
  '费用审核岗-运费&采购': ['运费及采购销售费用'],
  主数据审核岗: ['客户主数据', '供应商主数据']
}

const certBillTypeMappingEntries = Object.entries(certBillTypeMapping)

const certNameValueLabelMap = computed(() => {
  const dict = train_certificate_name?.value ?? train_certificate_name
  const list = Array.isArray(dict) ? dict : []
  const map = {}
  list.forEach((item) => {
    if (item?.value != null && item?.label) {
      map[String(item.value)] = item.label
    }
  })
  return map
})

function effectiveLeftOf(row) {
  if (row.effectiveLeft != null && row.effectiveLeft !== '') {
    return Number(row.effectiveLeft)
  }
  if (!row.effectiveEnd) return null
  const end = new Date(String(row.effectiveEnd).slice(0, 10))
  const now = new Date()
  now.setHours(0, 0, 0, 0)
  if (Number.isNaN(end.getTime())) return null
  return Math.ceil((end.getTime() - now.getTime()) / (24 * 3600 * 1000))
}

function statusKey(row) {
  const left = effectiveLeftOf(row)
  if (left === null || left === undefined || Number.isNaN(left)) return 'not_started'
  if (left < 0) return 'expired'
  if (left < 90) return 'expiring'
  return 'active'
}

function canRenew(row) {
  const left = effectiveLeftOf(row)
  if (left === null || left === undefined || Number.isNaN(left)) return false
  return left >= 0 && left < 90
}

function canRecert(row) {
  const left = effectiveLeftOf(row)
  if (left === null || left === undefined || Number.isNaN(left)) return false
  return left < 0
}

/** 下拉：字典资质，排除「仍有效且剩余天数≥90」的已有资质（无需报名） */
const enrollableCertOptions = computed(() => {
  const dict = train_certificate_name?.value ?? train_certificate_name
  const list = Array.isArray(dict) ? dict : []
  // 同名资质按创建时间最新一条判断是否可报名
  const byName = new Map()
  ;(certRows.value || []).forEach((r) => {
    const key = r?.certificateName
    if (!key) return
    const old = byName.get(key)
    if (!old || rowTimeMs(r) > rowTimeMs(old)) {
      byName.set(key, r)
    }
  })
  return list.filter((d) => {
    const row = byName.get(d.value)
    if (!row) return true
    const left = effectiveLeftOf(row)
    if (left === null || left === undefined || Number.isNaN(left)) return true
    if (left < 0) return true
    if (left < 90) return true
    return false
  })
})

function rowTimeMs(row) {
  const t = row?.createTime || row?.updateTime || row?.firstEffectiveStart || row?.effectiveEnd
  if (!t) return 0
  const ms = new Date(t).getTime()
  return Number.isNaN(ms) ? 0 : ms
}

const deadlineHint = computed(() => {
  if (!enrollForm.value.planExamDate) return ''
  const n = Number(signupWorkingDays.value) || 5
  return subtractWorkingDays(enrollForm.value.planExamDate, n)
})

const showMaturityCalcStartColumn = computed(() => {
  return (certRows.value || []).some((row) => !!resolveMaturityCalcStartDate(row))
})

async function loadExamConfig() {
  try {
    const res = await getExamDateConfig()
    examConfig.value = res?.data || {}
    signupWorkingDays.value = Number(examConfig.value.signupDeadlineDays ?? 5)
  } catch {
    examConfig.value = {}
  }
}

function syncDeadlineField() {
  if (enrollForm.value.planExamDate) {
    const n = Number(signupWorkingDays.value) || 5
    enrollForm.value.registerDeadline = subtractWorkingDays(enrollForm.value.planExamDate, n)
  } else {
    enrollForm.value.registerDeadline = ''
  }
}

function onExamDateChange() {
  syncDeadlineField()
}

function applyNearestExamDate() {
  const d = resolvePlannedExamDate(examConfig.value || {})
  if (d) {
    enrollForm.value.planExamDate = d
    syncDeadlineField()
  } else {
    proxy.$modal?.msgWarning?.('暂无可用考试日，请先在考试日期配置中维护')
  }
}

async function fetchCerts() {
  const name = props.user?.nickName || props.user?.userName
  if (!name) {
    certRows.value = []
    return
  }
  loading.value = true
  try {
    const res = await listCertificate({
      pageNum: 1,
      pageSize: 500,
      userName: name
    })
    certRows.value = res.rows || []
  } finally {
    loading.value = false
  }
}

async function fetchMaturityContext() {
  const userCode = props.user?.userCode
  if (!userCode) {
    basicPermitRows.value = []
    billTypeCodeByDesc.value = {}
    mDataRows.value = []
    return
  }
  try {
    const [basicRes, mDataRes] = await Promise.all([
      listBasicPermit({ userCode }),
      listAllWorkDocumenMdata()
    ])
    basicPermitRows.value = basicRes?.data || []
    mDataRows.value = mDataRes?.data || []
    const mapper = {}
    ;(mDataRows.value || []).forEach((item) => {
      if (item?.documentTypeDesc && item?.documentTypeCode) {
        mapper[item.documentTypeDesc] = item.documentTypeCode
      }
    })
    billTypeCodeByDesc.value = mapper
  } catch {
    basicPermitRows.value = []
    billTypeCodeByDesc.value = {}
    mDataRows.value = []
  }
}

function normalizeText(v) {
  return String(v || '')
    .trim()
    .toLowerCase()
    .replace(/[\s\-_/&（）()]/g, '')
}

function getMappedBillTypeDescs(certificateName) {
  if (!certificateName) return []
  const rawName = String(certificateName)
  const displayName = certNameValueLabelMap.value[rawName] || rawName
  if (certBillTypeMapping[displayName]) return certBillTypeMapping[displayName]
  const normalizedCertName = normalizeText(displayName)
  const matched = certBillTypeMappingEntries.find(([key]) => {
    const normalizedKey = normalizeText(key)
    return normalizedKey === normalizedCertName || normalizedKey.includes(normalizedCertName) || normalizedCertName.includes(normalizedKey)
  })
  return matched?.[1] || []
}

function resolveMaturityCalcStartDate(row) {
  const billTypeDescs = getMappedBillTypeDescs(row?.certificateName)
  if (!billTypeDescs.length) return ''
  const targetCodeSet = new Set(
    billTypeDescs
    .map((desc) => billTypeCodeByDesc.value[desc])
    .filter(Boolean)
  )
  // 兜底：主数据名称存在细微差异时，按归一化名称再次匹配编码
  const targetNameSet = new Set(billTypeDescs.map((d) => normalizeText(d)).filter(Boolean))
  ;(mDataRows.value || []).forEach((item) => {
    const desc = normalizeText(item?.documentTypeDesc)
    if (!desc || !item?.documentTypeCode) return
    if ([...targetNameSet].some((name) => desc.includes(name) || name.includes(desc))) {
      targetCodeSet.add(item.documentTypeCode)
    }
  })
  if (!targetCodeSet.size) return ''
  const matched = (basicPermitRows.value || []).find(
    (item) => {
      if (!item?.maturityCalcStartDate) return false
      const billTypeCode = String(item.billType || '')
      if (billTypeCode && targetCodeSet.has(billTypeCode)) return true
      const rawNames = [
        item.billType,
        item.billTypeName,
        item.billTypeDesc,
        item.documentTypeDesc
      ].map((v) => normalizeText(v)).filter(Boolean)
      return rawNames.some((name) =>
        [...targetNameSet].some((target) => name.includes(target) || target.includes(name))
      )
    }
  )
  return matched?.maturityCalcStartDate || ''
}

function logMaturityMatchDebug() {
  try {
    const userLabel = `${props.user?.nickName || props.user?.userName || ''}(${props.user?.userCode || ''})`
    const noBasicPermit = !Array.isArray(basicPermitRows.value) || basicPermitRows.value.length === 0
    if (noBasicPermit) {
      console.warn(`[岗位资质-成熟期调试] ${userLabel} 未匹配：该员工无基础权限信息`)
      return
    }
    ;(certRows.value || []).forEach((row) => {
      const mappedDescs = getMappedBillTypeDescs(row?.certificateName)
      const mappedCodes = mappedDescs
        .map((desc) => billTypeCodeByDesc.value[desc])
        .filter(Boolean)
      const resolved = resolveMaturityCalcStartDate(row)
      if (!mappedDescs.length) {
        console.warn(`[岗位资质-成熟期调试] ${userLabel} 未匹配：资质「${row?.certificateName || ''}」未配置岗位-单据类型对应关系`)
        return
      }
      if (!mappedCodes.length) {
        console.warn(`[岗位资质-成熟期调试] ${userLabel} 未匹配：资质「${row?.certificateName || ''}」对应单据类型「${mappedDescs.join('、')}」在单据主数据中未找到编码`)
        return
      }
      if (!resolved) {
        console.warn(`[岗位资质-成熟期调试] ${userLabel} 未匹配：资质「${row?.certificateName || ''}」未找到成熟期计算起始日期（目标编码：${mappedCodes.join(', ')}）`)
      }
    })
  } catch (e) {
    console.log('[岗位资质-成熟期调试] 打印失败:', e)
  }
}

watch(
  () => [props.user?.nickName, props.user?.userName],
  () => {
    fetchCerts()
  },
  { immediate: true }
)

watch(
  () => props.user?.userCode,
  () => {
    fetchMaturityContext()
  },
  { immediate: true }
)

watch(
  () => [certRows.value, basicPermitRows.value, mDataRows.value, props.user?.userCode],
  () => {
    logMaturityMatchDebug()
  },
  { deep: true }
)

function resetDialog() {
  enrollForm.value = {
    certificateNames: [],
    postType: '',
    planExamDate: '',
    registerDeadline: ''
  }
  formRef.value?.resetFields?.()
}

async function openEnrollDialog(row, _mode) {
  await loadExamConfig()
  resetDialog()
  const firstPost = (train_certificate_posttype?.value ?? train_certificate_posttype)?.[0]?.value
  enrollForm.value.postType = firstPost || ''
  if (row?.certificateName) {
    enrollForm.value.certificateNames = [row.certificateName]
    if (row.postType) enrollForm.value.postType = row.postType
  }
  applyNearestExamDate()
  dialogVisible.value = true
}

async function submitEnroll() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  syncDeadlineField()
  submitting.value = true
  const name = props.user?.nickName || props.user?.userName
  try {
    const certs = enrollForm.value.certificateNames || []
    const reqs = certs.map((cert) => addEnrollRegister({
      userName: name,
      certificateName: cert,
      postType: enrollForm.value.postType,
      planExamDate: enrollForm.value.planExamDate,
      registerDeadline: enrollForm.value.registerDeadline,
      deptId: props.user?.deptId,
      deptName: props.user?.myDept,
      teamName: props.user?.myTeam
    }))
    await Promise.all(reqs)
    proxy.$modal?.msgSuccess?.(`报名成功，已生成${certs.length}条记录`)
    dialogVisible.value = false
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped lang="scss">
.job-qual {
  min-height: 200px;
}
.toolbar {
  margin-bottom: 12px;
}
.muted {
  color: #909399;
  font-size: 13px;
}
.user-banner {
  background: #f2f3f5;
  border-radius: 8px;
  padding: 12px 14px;
  margin-bottom: 16px;
}
.user-banner__main {
  font-weight: 600;
  font-size: 15px;
  color: #303133;
}
.user-banner__sub {
  margin-top: 6px;
  font-size: 13px;
  color: #606266;
}
.exam-row {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}
.exam-nearest {
  color: #606266;
}
.mb12 {
  margin-bottom: 12px;
  margin-top: 8px;
}
</style>
