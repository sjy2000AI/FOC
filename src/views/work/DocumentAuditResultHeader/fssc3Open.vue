<template>
  <div>
    <!-- 单据头部详情区域 -->
    <div class="document-header" v-if="currentDocument">
      <!-- 作业单号标题区 (固定显示) → 按钮放这里同行最后 -->
      <div class="job-number-container">
        <el-row align="middle" type="flex" justify="space-between">
          <el-col :span="22">
            <div class="job-number-title">
              作业单号 {{ currentDocument.documentNumber }}
              <span class="badge-type">
                {{ currentDocument.processType }}-{{ currentDocument.peocessTypeDesc }}
              </span>
              <span class="badge-business">
                {{ currentDocument.businessType }}-{{ currentDocument.businessTypeDesc }}
              </span>
            </div>
          </el-col>

          <!-- 按钮组：放在标题行最后 -->
          <el-col :span="2" style="text-align: right">
            <el-tooltip effect="dark" content="展开/折叠详情" placement="top-start">
              <el-button
                icon="FolderOpened"
                @click="isDetailOpen = !isDetailOpen"
                type="primary"
                plain
                circle
                size="small"
              ></el-button>
            </el-tooltip>

            <el-tooltip effect="dark" content="刷新内嵌界面" placement="top-start">
              <el-button
                icon="Refresh"
                @click="refreshIframe"
                type="primary"
                plain
                circle
                size="small"
                style="margin-left: 8px"
              ></el-button>
            </el-tooltip>
          </el-col>
        </el-row>
      </div>

      <!-- 折叠/展开控制区 -->
      <transition name="el-fade-in-linear">
        <div class="header-detail" v-if="isDetailOpen">
          <!-- 第一行字段 -->
          <el-row :gutter="20" class="header-row">
            <el-col :span="6">
              <div class="field-item">
                <label>公司：</label>
                <span>{{ currentDocument.companyCode }} ({{ currentDocument.companyDesc }})</span>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="field-item">
                <label>提单人：</label>
                <span>{{ currentDocument.applicantDesc || '-' }}</span>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="field-item">
                <label>单据日期：</label>
                <span>{{ currentDocument.applyDate || '-' }}</span>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="field-item">
                <label>集团：</label>
                <span>{{ currentDocument.groupName || '-' }}</span>
              </div>
            </el-col>
          </el-row>

          <!-- 第二行字段 -->
          <el-row :gutter="20" class="header-row">
            <el-col :span="6">
              <div class="field-item">
                <label>客户：</label>
                <span>{{ currentDocument.client }} ({{ currentDocument.clientName }})</span>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="field-item">
                <label>销售组织：</label>
                <span>{{ currentDocument.sellOrg }} ({{ currentDocument.sellOrgName }})</span>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="field-item">
                <label>事业部：</label>
                <span
                  >{{ currentDocument.businessDept }} ({{ currentDocument.businessDeptName }})</span
                >
              </div>
            </el-col>
            <el-col :span="6">
              <div class="field-item">
                <label>系统：</label>
                <span>{{ currentDocument.systemCode }} ({{ currentDocument.systemName }})</span>
              </div>
            </el-col>
          </el-row>

          <el-row :gutter="20" class="header-row">
            <el-col :span="24">
              <div class="field-item">
                <label>人工开票要求：</label>
                <span>{{ currentDocument.invoiceRequire }}</span>
              </div>
            </el-col>
          </el-row>
        </div>
      </transition>
    </div>

    <!--     内嵌 iframe 区域 -->
    <div class="iframe-container">
      <iframe v-if="isShowIframe" id="myIframe" :src="fssc3Url"> </iframe>
    </div>

    <!-- 底部审批按钮区域 -->
    <el-row :gutter="10" style="margin: 15px" justify="end">
      <!-- 人工开票 / 开票失败处理 按钮 -->
      <el-col :span="1.5">
        <el-button type="warning" plain :disabled="isFromPool === '1'" @click="handleInvoiceClick">
          <span
            v-if="
              currentDocument.processType === 'AR15' && currentDocument.invoiceProcParam === 'E'
            "
          >
            开票失败处理
          </span>
          <span v-else>人工开票</span>
        </el-button>
      </el-col>

      <!-- 驳回 / 作废业务单 按钮 动态切换 -->
      <el-col :span="1.5">
        <el-button
          icon="CloseBold"
          type="danger"
          plain
          @click="onClickBack"
          :loading="ccpLoading"
          :disabled="isFromPool === '1'"
        >
          <!-- ✅ 核心：AR17=作废业务单，AR15=驳回 -->
          <span v-if="currentDocument.processType === 'AR17'">作废业务单</span>
          <span v-else-if="currentDocument.processType === 'AR15'">驳回</span>
          <span v-else>作废业务单</span>
        </el-button>
      </el-col>

      <el-col :span="10">
        <el-input
          v-model="comment"
          placeholder="请输入审批意见"
          :disabled="isFromPool === '1'"
          maxlength="500"
          show-word-limit
        >
          <template #suffix>
            <el-button
              icon="el-icon-view"
              circle
              @click="showCommentModal = true"
              :disabled="isFromPool === '1'"
            ></el-button>
          </template>
        </el-input>
      </el-col>

      <!-- 通过 -->
      <el-col :span="1.5">
        <el-button
          icon="Select"
          type="success"
          plain
          @click="onClickPass"
          :loading="ccpLoading"
          :disabled="isFromPool === '1'"
          >通过</el-button
        >
      </el-col>
    </el-row>

    <!-- 审批意见弹窗 -->
    <vxe-modal
      v-model="showCommentModal"
      title="审批意见"
      :width="1000 + 'px'"
      :height="300 + 'px'"
      :mask="false"
      :body-style="{ padding: '10px' }"
      :style="{ position: 'absolute' }"
      resize
      show-zoom
      destroy-on-close
    >
      <div class="modal-content-container">
        <el-input
          v-model="comment"
          type="textarea"
          :autosize="{ minRows: 10 }"
          placeholder="请输入审批意见"
          :disabled="isFromPool === '1'"
          maxlength="500"
          show-word-limit
          :autofocus="true"
          style="width: 100%; height: 100%; box-sizing: border-box"
        ></el-input>
      </div>
    </vxe-modal>
  </div>
</template>

<script setup>
import { getCurrentInstance, onMounted, ref } from 'vue'
import {
  getEpmpendingByDocumentNumber,
  getBatchMasterOrder,
  getPiaoyitongJumpUrl,
  bizOrderCancel,
  commitCheckPointNew
} from '@//api/work/epmpending'
import { useRoute } from 'vue-router'
import { getToken } from '@/utils/auth'

const { proxy } = getCurrentInstance()
const route = useRoute()

// 页面参数
const documentNumber = ref(null)
const pushTimes = ref()
const isFromPool = ref(null)

// 审批相关
const comment = ref('')
const showCommentModal = ref(false)
const ccpLoading = ref(false)

// iframe 相关
const currentDocument = ref({})
const fssc3Url = ref('')
const isShowIframe = ref(true)

// 详情展开/折叠
const isDetailOpen = ref(false)

onMounted(() => {
  documentNumber.value = route.params?.documentId
  pushTimes.value = route.params?.pushTimes
  isFromPool.value = route.params?.isFromPool

  getEpmpendingByDocumentNumber(documentNumber.value, pushTimes.value).then((response) => {
    currentDocument.value = response.data

    const token = getToken()
    const currentHostName = window.location.hostname
    let ccpHostName = ''

    switch (currentHostName) {
      case 'fop-sit.wilmar.cn':
        ccpHostName = 'https://fssc-sit.wilmar.cn'
        break
      case 'foc-uat.wilmar.cn':
        ccpHostName = 'https://fssc-uat.wilmar.cn'
        break
      case 'foc.wilmar.cn':
        ccpHostName = 'https://ifssc.wilmar.cn'
        break
      default:
        ccpHostName = 'https://fssc-uat.wilmar.cn'
    }

    const fromParam = 'myHandle'
    fssc3Url.value = `${ccpHostName}/focForm?businessId=${currentDocument.value.documentNumber}${
      currentDocument.value.formId ? `&formId=${currentDocument.value.formId}` : ''
    }${
      currentDocument.value.taskNodeId ? `&taskNodeId=${currentDocument.value.taskNodeId}` : ''
    }&token=${token}&from=${fromParam}`
  })
})

// 刷新 iframe
function refreshIframe() {
  isShowIframe.value = false
  setTimeout(() => (isShowIframe.value = true), 500)
}

// 关闭页签
function handleCloseTab() {
  proxy.$tab.closeOpenPage({ path: '/work/mywork/myTodo/epmpending' })
}

// ===================== 获取开票状态（AR15 / AR17 均按单据号查询）=====================
async function getInvoiceStatus() {
  const processType = currentDocument.value?.processType
  if (processType !== 'AR15' && processType !== 'AR17') {
    return { issuedStatus: '', msg: '', data: [] }
  }
  return await getBatchMasterOrder(documentNumber.value)
}

/** 从 getBatchMasterOrder 响应中取待作废业务单号（issuedStatus≠2） */
function normalizeBizOrderNosFromBatchRes(res) {
  const raw = res?.data
  if (Array.isArray(raw)) {
    return raw.map((x) => String(x).trim()).filter(Boolean)
  }
  if (raw != null && typeof raw === 'string') {
    return raw
      .split(',')
      .map((s) => s.trim())
      .filter(Boolean)
  }
  return []
}

// ===================== 通过 =====================
async function onClickPass() {
  if (ccpLoading.value) return
  if (isFromPool.value === '1') return
  ccpLoading.value = true

  try {
    const res = await getInvoiceStatus()
    const statusStr = (res.msg || '').trim()
    const trimmedStatuses = statusStr
      ? statusStr
          .split(',')
          .map((s) => s.trim())
          .filter((s) => s !== '')
      : []
    if (trimmedStatuses.length === 0) {
      proxy.$modal.notifyWarning('暂无开票数据，无法通过')
      return
    }
    const canPass = trimmedStatuses.every((s) => s === '2' || s === '0')
    if (!canPass) {
      proxy.$modal.notifyWarning('请先完成所有数据的开票，再点击通过')
      return
    }

    const passData = {
      isPass: true,
      opinion: comment.value || '同意',
      scoreList: []
    }
    await commitCheckPointNew(passData, documentNumber.value, pushTimes.value)
    proxy.$modal.notifySuccess('审批通过')
    handleCloseTab()
  } catch (err) {
    proxy.$modal.notifyError('审批失败')
  } finally {
    ccpLoading.value = false
  }
}

// ===================== 驳回 / 作废业务单（统一入口，内部区分逻辑） =====================
async function onClickBack() {
  if (ccpLoading.value) return
  if (isFromPool.value === '1') return
  ccpLoading.value = true

  try {
    const res = await getInvoiceStatus()
    const statusStr = (res.msg || '').trim()
    const trimmedStatuses = statusStr
      ? statusStr
          .split(',')
          .map((s) => s.trim())
          .filter((s) => s !== '')
      : []
    const allStatusIs2 = trimmedStatuses.length > 0 && trimmedStatuses.every((s) => s === '2')

    if (allStatusIs2) {
      proxy.$modal.notifyWarning('已全部开票无法驳回')
      return
    }

    // 作废业务单：使用查询接口返回的、issuedStatus 不为 2 的 bizOrderNo
    const bizOrderNos = normalizeBizOrderNosFromBatchRes(res)
    if (!bizOrderNos.length) {
      proxy.$modal.notifyError('未获取到需作废的业务单号，无法驳回')
      return
    }
    const cancelRes = await bizOrderCancel(bizOrderNos, documentNumber.value)
    const cancelData = cancelRes.data

    console.log('cancelData', cancelRes)
    if (cancelData.code !== '1') {
      proxy.$modal.notifyError(cancelData.errMsg || '业务单作废失败')
      return
    }

    // ✅ 核心逻辑：
    // AR17 → isPass: true（作废后往下走）
    // AR15 → isPass: false（驳回）
    const processType = currentDocument.value?.processType
    let isPass = false
    if (processType === 'AR17') {
      isPass = true
    } else if (processType === 'AR15') {
      isPass = false
    }

    const backData = {
      isPass,
      opinion: comment.value || (processType === 'AR17' ? '作废业务单' : '驳回'),
      scoreList: []
    }

    await commitCheckPointNew(backData, documentNumber.value, pushTimes.value)
    proxy.$modal.notifySuccess(processType === 'AR17' ? '已作废业务单' : '已驳回')
    handleCloseTab()
  } catch (err) {
    proxy.$modal.notifyError('操作失败')
  } finally {
    ccpLoading.value = false
  }
}

// ===================== 统一按钮入口 =====================
function handleInvoiceClick() {
  // 严格按你的条件
  if (
    currentDocument.value.processType === 'AR15' &&
    currentDocument.value.invoiceProcParam === 'E'
  ) {
    handleManualFailure()
  } else {
    handleManualInvoice()
  }
}

// ===================== 人工开票 =====================
async function handleManualInvoice() {
  try {
    const res = await getPiaoyitongJumpUrl(documentNumber.value, pushTimes.value, 'sellerBill')
    window.open(res.data.url, '_blank')
  } catch (err) {
    console.error('跳转票易通失败', err)
    proxy.$modal.notifyError('人工开票跳转失败')
  }
}

// ===================== 开票失败处理 =====================
async function handleManualFailure() {
  try {
    const res = await getPiaoyitongJumpUrl(documentNumber.value, pushTimes.value, 'preinvoice')
    window.open(res.data.url, '_blank')
  } catch (err) {
    console.error('跳转票易通失败', err)
    proxy.$modal.notifyError('开票失败处理跳转失败')
  }
}
</script>

<style scoped lang="scss">
// 头部操作栏
.header-actions {
  margin: 10px 20px 0;
  display: flex;
  justify-content: flex-end;

  .el-col {
    margin-left: 10px;
  }
}

// 单据头部容器
.document-header {
  margin: 10px 20px;
  background: #f8f9fa;
  padding: 15px;
  border-radius: 4px;
  position: relative;
  z-index: 10;
}

// 作业单号标题 (固定显示)
.job-number-container {
  margin-bottom: 10px;

  .job-number-title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;

    .badge-type {
      margin-left: 15px;
      padding: 2px 8px;
      background: #e6f7ff;
      border: 1px solid #91d5ff;
      border-radius: 4px;
      font-size: 12px;
      color: #1890ff;
    }

    .badge-business {
      margin-left: 15px;
      padding: 2px 8px;
      background: #f6ffed;
      border: 1px solid #b7eb8f;
      border-radius: 4px;
      font-size: 12px;
      color: #52c41a;
    }
  }
}

// 详情区域
.header-detail {
  background: #ffffff;
  padding: 15px;
  border-radius: 4px;
  margin-top: 10px;
  border: 1px solid #e8e8e8;

  .header-row {
    margin-bottom: 12px;
  }

  .field-item {
    label {
      font-weight: 500;
      color: #606266;
      margin-right: 5px;
    }
    span {
      color: #303133;
    }
  }
}

// 分割线样式
:deep(.el-divider--content) {
  font-weight: 600;
  font-size: 14px;
}

// iframe 容器
.iframe-container {
  margin: 0 20px 20px;
  width: 98%;
  height: 70vh;
  overflow: auto;
  position: relative;

  iframe {
    width: 100%;
    height: 100%;
    position: absolute;
    transform-origin: top left;
    transform: scale(1);
  }
}

// 弹窗样式
.modal-content-container {
  height: calc(100% - 20px);
  padding: 10px;
  box-sizing: border-box;

  :deep(.el-textarea__inner) {
    height: 100% !important;
    resize: none;
  }
}
</style>
