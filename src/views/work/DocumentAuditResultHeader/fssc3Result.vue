<template>
  <div>
    <div class="iframe-container">
      <el-row justify="end" style="margin: 5px">
        <el-col :span="1.5">
          <el-tooltip effect="dark" content="刷新内嵌界面" placement="top-start">
            <el-button
              icon="Refresh"
              @click="refreshIframe"
              type="primary"
              plain
              circle
            ></el-button>
          </el-tooltip>
        </el-col>
      </el-row>
      <iframe v-if="isShowIframe" id="myIframe" :src="fssc3Url"> </iframe>
    </div>
    <el-row :gutter="10" style="margin: 15px" justify="end">
      <el-col :span="1.5">
        <el-button type="info" plain icon="Paperclip" @click="onClickTurnOver">
          流转记录
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="Tools"
          @click="getAccTreatSsoUrl()"
          :loading="loading2"
          :disabled="isFromPool === '1'"
          >会计处理</el-button
        >
      </el-col>
      <el-col :span="1.5">
        <el-button
          icon="CloseBold"
          type="danger"
          plain
          @click="onBackCheck"
          :loading="ccpLoading"
          :disabled="isFromPool === '1'"
          >驳回</el-button
        >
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
      <el-col :span="1.5">
        <el-button
          icon="Select"
          type="success"
          plain
          @click="onPassCheck"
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
            :width="1000+'px'"
            :height="300+'px'"
            :mask="false"
            :body-style="{ padding: '10px' }"
            :style="{ position: 'absolute'}"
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

    <vxe-modal
      v-model="showBackModal"
      title="信用扣分"
      width="1200"
      height="700"
      resize
      show-zoom
      destroy-on-close
    >
      <el-row :gutter="10" type="flex" justify="center" align="middle">
        <el-col :span="11">
          <h3>单据问题</h3>
          <vxe-table
            ref="tableLeftRef"
            border
            stripe
            round
            size="small"
            height="400"
            align="center"
            :loading="loadingScoreLeft"
            :column-config="{ resizable: true }"
            :row-config="{ isCurrent: true }"
            :data="scoreListLeft"
            row-id="id"
            @checkbox-change="checkboxChange"
            @checkbox-all="selectAllCheckboxChange"
          >
            <vxe-column type="checkbox" width="50" fixed="left"></vxe-column>
            <vxe-column type="seq" width="50" fixed="left"></vxe-column>
            <vxe-column
              field="approvalOpinionCode"
              title="意见编码"
              sortable
              :filters="filterOptions"
              :filter-method="filterMethod"
              :filter-recover-method="filterRecoverMethod"
            >
              <template #filter="{ $panel, column }">
                <el-input
                  v-for="(option, index) in column.filters"
                  :key="index"
                  v-model="option.data"
                  @input="$panel.changeOption($event, !!option.data, option)"
                  @keyup.enter="$panel.confirmFilter()"
                  placeholder="请输入"
                ></el-input>
              </template>
            </vxe-column>
            <vxe-column
              field="approvalOpinionClass"
              title="意见大类"
              sortable
              :filters="filterOptions"
              :filter-method="filterMethod"
              :filter-recover-method="filterRecoverMethod"
            >
              <template #filter="{ $panel, column }">
                <el-input
                  v-for="(option, index) in column.filters"
                  :key="index"
                  v-model="option.data"
                  @input="$panel.changeOption($event, !!option.data, option)"
                  @keyup.enter="$panel.confirmFilter()"
                  placeholder="请输入"
                ></el-input>
              </template>
            </vxe-column>
            <vxe-column
              field="approvalOpinionSubclass"
              title="意见小类"
              sortable
              :filters="filterOptions"
              :filter-method="filterMethod"
              :filter-recover-method="filterRecoverMethod"
            >
              <template #filter="{ $panel, column }">
                <el-input
                  v-for="(option, index) in column.filters"
                  :key="index"
                  v-model="option.data"
                  @input="$panel.changeOption($event, !!option.data, option)"
                  @keyup.enter="$panel.confirmFilter()"
                  placeholder="请输入"
                ></el-input>
              </template>
            </vxe-column>
            <vxe-column field="opinionScore" title="分值" width="50" sortable></vxe-column>
          </vxe-table>
        </el-col>
        <el-col :span="1.5">
          <vxe-button
            status="primary"
            icon="vxe-icon-arrow-right"
            @click="onClickConfig"
          ></vxe-button>
        </el-col>
        <el-col :span="11">
          <h3>问题项</h3>
          <vxe-table
            ref="tableRightRef"
            border
            stripe
            round
            size="small"
            height="400"
            align="center"
            :loading="loadingScoreRight"
            :column-config="{ resizable: true }"
            :row-config="{ isCurrent: true }"
            :data="commitForm.scoreList"
          >
            <vxe-column type="checkbox" width="50" fixed="left"></vxe-column>
            <vxe-column type="seq" width="50" fixed="left"></vxe-column>
            <vxe-column field="approvalOpinionCode" title="意见编码"></vxe-column>
            <vxe-column field="approvalOpinionClass" title="意见大类"></vxe-column>
            <vxe-column field="approvalOpinionSubclass" title="意见小类"></vxe-column>
            <vxe-column field="opinionScore" title="分值" width="50"></vxe-column>
            <vxe-column title="操作" width="50" show-overflow>
              <template #default="{ row }">
                <vxe-button
                  type="text"
                  status="danger"
                  icon="vxe-icon-delete"
                  @click="removeEvent(row)"
                ></vxe-button>
              </template>
            </vxe-column>
          </vxe-table>
        </el-col>
      </el-row>
      <el-row style="margin-top: 20px">
        <el-col :span="24">
          <vxe-form
            :data="commitForm"
            :rules="formRules"
            :loading="loading"
            @submit="submitEvent"
            @reset="resetEvent"
          >
            <vxe-form-item title="审批意见" field="opinion" :item-render="{}" :span="24">
              <template #default="{ data }">
                <vxe-textarea
                  v-model="data.opinion"
                  placeholder="请输入审批意见"
                  :rows="3"
                  showWordCount
                  :maxlength="500"
                >
                </vxe-textarea>
              </template>
            </vxe-form-item>
            <vxe-form-item align="right" span="24">
              <template #default>
                <vxe-button type="submit" status="primary" content="提交"></vxe-button>
                <vxe-button type="reset" content="重置"></vxe-button>
              </template>
            </vxe-form-item>
          </vxe-form>
        </el-col>
      </el-row>
    </vxe-modal>
    <!--单据流转记录-->
    <vxe-modal
      v-model="showTurnover"
      title="单据流转记录"
      width="1000"
      height="500"
      resize
      show-zoom
      destroy-on-close
      show-overflow
    >
      <el-table
        :data="turnOverList"
        v-loading="turnOverloading"
        border
        size="small"
        highlight-current-row
      >
        <el-table-column
          label="节点名称"
          prop="bussNodeNameDesc"
          align="center"
          show-overflow-tooltip
          width="200"
        />
        <el-table-column
          label="审批人"
          prop="approver"
          align="center"
          show-overflow-tooltip
          width="100"
        />
        <el-table-column
          label="授权人"
          prop="authorizer"
          align="center"
          show-overflow-tooltip
          width="100"
        />
        <el-table-column
          label="审批结果"
          prop="approveRes"
          align="center"
          show-overflow-tooltip
          width="150"
        >
          <template #default="scope">
            <span v-if="scope.row.approveRes === 'Y'">同意</span>
            <span v-else-if="scope.row.approveRes === 'N'">不同意</span>
            <span v-else-if="scope.row.approveRes === 'O'">任务被收回</span>
            <span v-else-if="scope.row.approveRes === 'A'">选择加签</span>
            <span v-else-if="scope.row.approveRes === 'B'">退回</span>
            <span v-else-if="scope.row.approveRes === 'C'">作废</span>
            <span v-else-if="scope.row.approveRes === 'S'">重新提交</span>
          </template>
        </el-table-column>
        <el-table-column
          label="审批意见"
          prop="approveComment"
          align="center"
          show-overflow-tooltip
          width=""
        />
        <el-table-column
          label="审批时间"
          prop="approveTime"
          align="center"
          show-overflow-tooltip
          width=""
        />
      </el-table>
    </vxe-modal>
  </div>
</template>

<script setup>
import { getCurrentInstance, onMounted, onUnmounted, reactive, ref } from 'vue'
import {
  commitAuditResultV1,
  getAccTreatEpmUrl,
  getCvm1ResultUrl,
  getDocuEpmUrl,
  getEpmpendingByDocumentNumber
} from '@//api/work/epmpending'
import { useRoute } from 'vue-router'
import { listApprovalScore } from '@//api/work/ApprovalScore'
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import { getTurnOverByDocumentNumber } from '@//api/work/EpmpendingTurnover'
import { getCheckpointCommV1 } from '@//api/work/checkpoint'
import { setStartTime } from '@//api/work/epmpendingflow'
import { getToken } from '@/utils/auth'
import {getBack} from "@//api/work/turnover";

const { proxy } = getCurrentInstance()
const route = useRoute()
// 页面参数接收
const documentNumber = ref(null)
const pushTimes = ref()

const url = ref(null)
// 审批意见
const comment = ref()
// 展示驳回意见弹窗
const showBackModal = ref(false)
// 回传后端的数据
const commitForm = reactive({
  // 审批结果
  isPass: null,
  // 审批意见
  opinion: null,
  // 扣分列表
  scoreList: []
})
const formRules = ref({
  opinion: [{ required: true, message: '请输入审批意见' }]
})
// table ref
const tableLeftRef = ref()
const tableRightRef = ref()
const isFromPool = ref(null) // 是否从任务池跳转过来
const isCcpChecked = ref(false)
// 提交按钮loading
const ccpLoading = ref(false)
// 审批意见弹窗
const showCommentModal = ref(false)

// 当前单据信息
const currentDocument = ref({
  createBy: null,
  createTime: null,
  updateBy: null,
  updateTime: null,
  remark: null,
  id: null,
  documentScore: null,
  documentRuleEngine: null,
  documentTypeCode: null,
  documentNumber: null,
  sourceDocumentNumber: null,
  documentType: null,
  pushTimes: null,
  documentLevel: null,
  documentRisk: null,
  businessType: null,
  processType: null,
  pendingDay: null,
  costType: null,
  reason: null,
  applicant: null,
  applicantDesc: null,
  submitter: null,
  submitterDesc: null,
  applyDate: null,
  taskDate: null,
  currentNode: null,
  currentNodeDesc: null,
  currentNodeId: null,
  instanceFirst: null,
  instanceFirstDesc: null,
  instanceSecond: null,
  instanceSecondDesc: null,
  instanceReject: '-',
  instanceRejectDesc: null,
  instanceFirstApprover: null,
  instanceSecondApprover: null,
  instanceBackApprover: null,
  companyCode: null,
  companyDesc: null,
  sellOrg: null,
  groupName: null,
  businessDept: null,
  clientName: null,
  systemCode: null,
  source: null,
  taskName: null,
  totalAmout: null,
  payee: null,
  taskType: null,
  ownerId: null,
  ownerName: null,
  ownerFlag: null,
  billFlag: null,
  peocessTypeDesc: null,
  businessTypeDesc: null,
  costTypeDesc: null,
  applicantLevel: null,
  isCvm1: null,
  isCvm2: null,
  resultCvm1: null,
  resultCvm2: null,
  isResubmit: null,
  isEpmTaskPool: null,
  originAttachmentUrl: null,
  originImageUrl: null,
  auditIsPerson: null,
  documentSpilitId: null,
  isAgainApproval: null,
  formId: null,
  taskNodeId: null,
  commitepmTryTimes: null,
  version: null,
  isDeleted: null
})
// 当前跳转fssc3 url
const fssc3Url = ref()
// CCP页面参数
const ProcessFromType = {
  FROM_TODO: 'myTodo', //待办
  FROM_APPLY: 'myApply', //申请
  FROM_DRAFT: 'myDraft', //草稿
  FROM_HANDLED: 'myHandle', //已办
  FROM_PROCESS_LIST: 'processList' //流程报表
}

const filterOptions = ref([{ data: '' }])
const filterMethod = ({ option, row, column }) => {
  if (option.data) {
    return XEUtils.toValueString(row[column.field]).indexOf(option.data) > -1
  }
  return true
}
const filterRecoverMethod = ({ option }) => {
  // 如果是自定义筛选模板，当为点击确认时，该选项将被恢复为默认值
  option.data = ''
}
const isShowIframe = ref(true)

onMounted(() => {
  // 接收路由参数
  documentNumber.value = route.params && route.params.documentId
  pushTimes.value = route.params && route.params.pushTimes
  isFromPool.value = route.params && route.params.isFromPool

  // 单据打开时间
  // handleSetStartTime(myDocumemtId.value, pushTimes.value);

  // 初始化单据信息
  getEpmpendingByDocumentNumber(documentNumber.value, pushTimes.value).then((response) => {
    currentDocument.value = response.data
    let fromParam;
    switch (currentDocument.value.billFlag) {
      case '0': case '1': case '2': case '3': case '4':case '8':
        fromParam = ProcessFromType.FROM_TODO;
        break;
      case '9':
        fromParam = ProcessFromType.FROM_HANDLED;
        break;
    }
    const token = getToken()
    let currentHostName = window.location.hostname
    console.log('当前域名',currentHostName)
    let ccpHostName = '';
    switch(currentHostName){
      case 'fop-sit.wilmar.cn':
        ccpHostName = 'https://fssc-sit.wilmar.cn'
        break;
      case 'foc-uat.wilmar.cn':
        ccpHostName = 'https://fssc-uat.wilmar.cn'
        break;
      case 'foc.wilmar.cn':
        ccpHostName = 'https://ifssc.wilmar.cn'
        break;
      default:
        ccpHostName = 'https://fssc-uat.wilmar.cn'
        break;
    }
    // FSSC3内嵌界面的url
    fssc3Url.value =
      `${ccpHostName}/focForm?` +
      `businessId=${currentDocument.value.documentNumber}${
        currentDocument.value.formId ? `&formId=${currentDocument.value.formId}` : ''
      }${
        currentDocument.value.taskNodeId ? `&taskNodeId=${currentDocument.value.taskNodeId}` : ''
      }&token=${token}&from=${fromParam}`
    console.log('fssc3Url', fssc3Url.value)
  })

  // 获取扣分明细列表
  getScoreList()
  // 初始化意见
  initComm()
  // 设置单据开始时间
  handleSetStartTime()

  // 接收ccp校验结果的监听器
  window.addEventListener(
    'message',
    ccpCheckBack,
    false
  )
})

onUnmounted(() => {
  // 删除ccp校验结果的监听器
  window.removeEventListener(
    'message',
    ccpCheckBack,
    false
  )
})

// 节流函数实现
function throttle(func, delay) {
  let lastExecution = 0 // 记录上一次执行的时间
  return function () {
    const currentTime = Date.now() // 获取当前时间
    if (currentTime - lastExecution > delay) {
      // 如果距离上一次执行的时间大于延迟时间
      func.apply(this, arguments) // 执行原函数
      lastExecution = currentTime // 更新上一次执行的时间
    }
  }
}

// ccp调用检查后返回 节流，控制500ms
const ccpCheckBack = throttle((event) => {
    console.log('校验结果监听器被触发')
    // 安全检查，确保消息来自正确的源 todo 这里生产环境域名未确定
    if (
            !(
                    event.origin.startsWith('https://fssc-sit.wilmar.cn') ||
                    event.origin.startsWith('https://fssc-uat.wilmar.cn') ||
                    event.origin.startsWith('https://ifssc.wilmar.cn')
            )
    ) {
      return
    }
    // 取消按钮loading
    ccpLoading.value = false
    if (event.data.onCheck) {
      // 关闭笼罩层
      // proxy.$modal.closeLoading()
      console.log(event.data.onCheck)
      // window.alert(event.data.onCheck)
      if (event.data.onCheck === 'failed') {
        proxy.$modal.notifyError('CCP检查不通过')
      } else if (event.data.onCheck === 'success') {
        proxy.$modal.notifySuccess('CCP检查通过')
        isCcpChecked.value = true
        if (
                localStorage.getItem('isClickBackCheck') !== null &&
                localStorage.getItem('isClickBackCheck') !== undefined
        ) {
          // 点击的是驳回按钮
          if (localStorage.getItem('isClickBackCheck') === 'true') {
            onClickBack()
          }
          // 点击的是通过按钮
          else if (localStorage.getItem('isClickBackCheck') === 'false') {
            onClickPass()
          } else {
            console.log('isClickBackCheck存储不符合规范')
          }
        }
      }
    }
  }, 500)

const loadingScoreLeft = ref(false)
const scoreListLeft = ref([])
function getScoreList() {
  const queryParams = {
    pageNum: 1,
    pageSize: 10000,
    approvalOpinionCode: null,
    approvalOpinionType: '退单意见',
    approvalOpinion: null,
    isDeleted: null,
    approvalOpinionClass: null,
    approvalOpinionSubclass: null,
    opinionScore: null,
    isAgainApproval: null,
    opinionScoreValid: null,
    isAgainValid: null
  }
  loadingScoreLeft.value = true
  listApprovalScore(queryParams).then((response) => {
    scoreListLeft.value = response.rows
    loadingScoreLeft.value = false
  })
}

// 关闭当前页签
function handleCloseTab() {
  const obj = { path: '/work/mywork/myTodo/epmpending' }
  proxy.$tab.closeOpenPage(obj)
}

const loading = ref(false)
// 表单提交
const submitEvent = () => {
  loading.value = true
  commitForm.isPass = false
  commitAuditResultV1(commitForm, documentNumber.value, pushTimes.value)
    .then((response) => {
      loading.value = false
      VXETable.modal.message({ content: '提交成功', status: 'success' })
      handleCloseTab()
    })
    .catch((error) => {
      loading.value = false
      VXETable.modal.confirm({ content: error, status: 'error' })
    })
}
// 表单重置
const resetEvent = () => {}

// 被选中的数据行
const checkedRows = ref([])
function checkboxChange() {
  checkedRows.value = tableLeftRef.value.getCheckboxRecords()
}
function selectAllCheckboxChange(checked) {
  checkedRows.value = checked.records
}
// 左侧表格选中的数据转移到右侧
const loadingScoreRight = ref(false)
function onClickConfig() {
    loadingScoreRight.value = true
    console.log('checkedRows', checkedRows.value)
    checkedRows.value.forEach((item) => {
        const fontItem = commitForm.scoreList.find(
                e => e.approvalOpinionCode === item.approvalOpinionCode &&
                        e.approvalOpinionClass === item.approvalOpinionClass &&
                        e.approvalOpinionSubclass === item.approvalOpinionSubclass &&
                        e.opinionScore === item.opinionScore
        )
        if (!fontItem) {
            // 如果右边列表中已有该数据，则不再插入
            if (XEUtils.indexOf(commitForm.scoreList, item) === -1) {
                commitForm.scoreList.push(item)
            }
        }
    })
    loadingScoreRight.value = false
}

// 表格删除数据事件
const removeEvent = async (row) => {
  const type = await VXETable.modal.confirm('确定要删除该数据?')
  if (type === 'confirm') {
    const i = XEUtils.indexOf(commitForm.scoreList, row)
    if (i !== -1) {
      XEUtils.remove(commitForm.scoreList, i)
    }
  }
}

// 获取单据单点到epm的url
function getSsoUrl(documentNumber) {
  const isApprove = isFromPool.value === '1' ? 'N' : 'Y'
  getDocuEpmUrl(documentNumber.value, isApprove, pushTimes.value).then((response) => {
    if (response.code === 200) {
      // proxy.$modal.notifySuccess('EPM单点跳转链接获取成功')
      url.value = response.data
    } else {
      // proxy.$modal.notifyError('EPM单点跳转链接获取失败')
    }
  })
}

// 点击驳回按钮-触发CCP校验
function onBackCheck() {
  localStorage.setItem('isClickBackCheck', true)
  // 触发ccp校验
  postCheckToCCP('N')
  // 打开笼罩层
  // proxy.$modal.loading('CCP校验中...')
  ccpLoading.value = true
}

// 点击通过按钮-触发CCP校验
function onPassCheck() {
  localStorage.setItem('isClickBackCheck', false)
  // 触发ccp校验
  postCheckToCCP('Y')
  // 打开笼罩层
  // proxy.$modal.loading('CCP校验中...')
  ccpLoading.value = true
}

// 驳回
function onClickBack() {
  showBackModal.value = true
  commitForm.opinion = comment
    getBack(documentNumber.value,pushTimes.value).then(r=> {
        for (let i = 0; i < r.data.length; i++) {
            const data = findLeft(scoreListLeft.value,r.data[i].backBigType,r.data[i].backSmallType)
            if (data) {
                commitForm.scoreList.push({
                    approvalOpinionCode : data.approvalOpinionCode,
                    approvalOpinionClass : r.data[i].backBigType,
                    approvalOpinionSubclass : r.data[i].backSmallType,
                    opinionScore : data.opinionScore,
                })
            }
        }
    })
}

// 通过
const passLoading = ref(false)
function onClickPass() {
  passLoading.value = true
  const data = {
    // 审批结果
    isPass: true,
    // 审批意见
    opinion: comment.value,
    // 扣分列表
    scoreList: []
  }
  commitAuditResultV1(data, documentNumber.value, pushTimes.value)
    .then((response) => {
      if (response.code === 200) {
        proxy.$modal.notifySuccess(response.msg)
        passLoading.value = false
        handleCloseTab()
      } else {
        passLoading.value = false
        proxy.$modal.notifyError(response.msg)
      }
    })
    .finally(() => {
      passLoading.value = false
    })
}

// 获取流转记录列表
const turnOverList = ref()
const turnOverloading = ref(false)
const showTurnover = ref(false)
function onClickTurnOver() {
  showTurnover.value = true
  turnOverloading.value = true
  getTurnOverByDocumentNumber(documentNumber.value, pushTimes.value, isFromPool.value).then(
    (response) => {
      turnOverList.value = response.data
      turnOverloading.value = false
    }
  )
}

// 获取单据单点到epm的url
const loading2 = ref(false)
function getAccTreatSsoUrl() {
  loading2.value = true
  getAccTreatEpmUrl(documentNumber.value).then((response) => {
    if (response.code === 200) {
      // proxy.$modal.notifySuccess('EPM单点跳转链接获取成功')
      window.open(response.data)
    } else {
      proxy.$modal.notifyError('EPM单点跳转链接获取失败')
    }
    loading2.value = false
  })
}

// 初始化审批意见
function initComm() {
  getCheckpointCommV1(documentNumber.value, pushTimes.value).then((response) => {
    comment.value = response.data
  })
}

function getCvm1Url(documentNumber) {
  getCvm1ResultUrl(documentNumber.value, pushTimes.value).then((response) => {
    if (response.code === 200) {
      window.open(response.data)
    } else {
      proxy.$modal.notifyError(response.msg)
    }
  })
}

// 处理单据开始时间
function handleSetStartTime() {
  setStartTime(documentNumber.value, pushTimes.value).then((response) => {})
}

const HandleProcessType = reactive({
  SAVE: 0, // 保存
  AGREE: 1, // 同意
  Revoke: 2, // 撤回
  REJECT: 3, // 驳回
  CANCEL: 4, // 作废
  SUBMIT: 5, // 提交,
  CLOSE: 7 // 关闭
})
// 测试调用iframe内部方法()
function postCheckToCCP(isPass) {
  const iframe = document.getElementById('myIframe')
  if (isPass === 'Y') {
    iframe.contentWindow.postMessage(
      { onCheck: true, handleProcessType: HandleProcessType.AGREE },
      '*'
    )
  } else {
    iframe.contentWindow.postMessage(
      { onCheck: true, handleProcessType: HandleProcessType.REJECT },
      '*'
    )
  }
}

// 延时0.5秒刷新
function refreshIframe() {
  isShowIframe.value = false
  setTimeout(function () {
    isShowIframe.value = true
  }, 500)
}
</script>

<style scoped lang="scss">
.iframe-container {
  margin: 20px;
  width: 98%;
  height: 80vh;
  overflow: auto; /* 隐藏超出容器的内容 */
  position: relative; /* 为绝对定位的子元素设置定位上下文 */
}
.iframe-container iframe {
  width: 100%;
  height: 100%;
  position: absolute; /* 脱离文档流，相对于最近的定位祖先元素（在此例中是.iframe-container）进行定位 */
  transform-origin: top left; /* 设置缩放的基准点 */
  transform: scale(1); /* 缩放iframe内容，这里的0.8表示缩小到原来的80% */
}
.full-height-container {
  height: calc(100% - 20px); // 留出滚动条空间
  padding: 10px;
  box-sizing: border-box;
}
.modal-content-container {
  height: calc(100% - 20px); // 留出滚动条空间
  padding: 10px;
  box-sizing: border-box;

  :deep(.el-textarea__inner) { // 深度选择器穿透
    height: 100% !important;
    resize: none; // 禁用用户手动调整
  }
}
</style>
