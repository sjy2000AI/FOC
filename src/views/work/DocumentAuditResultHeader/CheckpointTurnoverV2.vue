<!-- 列拖拽 -->
<template>
  <div class="app-container">
    <el-card v-show="showError" class="common-card-error">
      <el-icon color="#F56C6C"><Warning /></el-icon>
      <span style="font-size: 15px; color: #f56c6c; margin-left: 5px">{{ errorMsg }}</span>
    </el-card>
    <!--单据抬头-->
      <el-card style="margin-bottom: 10px">
          <table>
              <tr>
                  <td class="header">单号</td>
                  <td class="value"><el-link type="primary" @click="getSsoUrl(headerInfo.documentNumber)">{{
                      headerInfo.documentNumber
                      }}</el-link></td>
                  <td class="header">公司</td>
                  <td class="value">{{ headerInfo.companyCode }}</td>
                  <td class="header">费用(投入)小类</td>
                  <td class="value" colspan="3">{{ headerInfo.totalCostType }}</td>
              </tr>
              <tr>
                  <td class="header">申请人</td>
                  <td class="value">{{ headerInfo.applicantDesc }}</td>
                  <td class="header">申请人级别</td>
                  <td class="value">{{ headerInfo.applicantLevel }}</td>
                  <td class="header">提单人</td>
                  <td class="value">{{ headerInfo.submitterDesc }}</td>
                  <td class="header">提单人联系方式</td>
                  <td class="value">{{ headerInfo.createByContact }}</td>
              </tr>
              <tr>
                  <td class="header">事由</td>
                  <td class="value" colspan="7" style="text-align: left;">{{ headerInfo.reason }}</td>
              </tr>
          </table>
      </el-card>
    <vxe-grid
            ref="xGrid2"
            v-bind="gridOptions2"
            v-on="gridEvents"
            @custom="customEvent"
            :custom-config="{ storage: true }"
            id="toolbar"
            class="mytable-scrollbar"
            style="z-index: 0"
    >
      <template #checkResultDefault="{ row }">
        <svg-icon
                v-if="row.checkResult === 1"
                icon-class="pass"
                style="width: 25px; height: 25px"
        />
        <svg-icon
                v-else-if="row.checkResult === 0"
                icon-class="nopass"
                style="width: 25px; height: 25px"
        />
        <el-tag v-else-if="!row.checkResult" type="info">非智能审核</el-tag>
      </template>
      <template #checkProjectDefault="{ row }">
        <span v-if="row.checkProject">{{ row.checkProject }}</span>
        <el-tag v-else-if="!row.checkResult" type="info">非智能审核</el-tag>
      </template>
      <template #checkPointDefault="{ row }">
        <el-link v-if="row.checkPoint"
                 type="primary" :underline="false"
                 @click="handleToSubAudit(row)">
          {{ row.checkPoint }}
        </el-link>
        <el-tag v-else-if="!row.checkResult" type="info">非智能审核</el-tag>
      </template>
      <template #errMsgDefault="{ row }">
        <span v-if="row.errMsg">{{ row.errMsg }}</span>
        <el-tag v-else-if="!row.checkResult" type="info">非智能审核</el-tag>
      </template>

      <template #isPassDefault1="{ row }">
        <el-button v-if="row.isPass1 === 1" type="success" plain>
          <el-icon><CircleCheckFilled /></el-icon>
          通过
        </el-button>
        <el-button v-else-if="row.isPass1 === 0" type="danger" plain>
          <el-icon><CircleCloseFilled /></el-icon>
          驳回
        </el-button>
      </template>
      <template #isPassDefault2="{ row }">
        <el-button v-if="row.isPass2 === 1" type="success" plain>
          <el-icon><CircleCheckFilled /></el-icon>
          通过
        </el-button>
        <el-button v-else-if="row.isPass2 === 0" type="danger" plain>
          <el-icon><CircleCloseFilled /></el-icon>
          驳回
        </el-button>
      </template>
      <template #isPassDefault3="{ row }">
        <el-button v-if="row.isPass3 === 1" type="success" plain>
          <el-icon><CircleCheckFilled /></el-icon>
          通过
        </el-button>
        <el-button v-else-if="row.isPass3 === 0" type="danger" plain>
          <el-icon><CircleCloseFilled /></el-icon>
          驳回
        </el-button>
      </template>

      <template #toolbar_buttons>
        <vxe-button icon="el-icon-plus" @click="importExcel()" status="primary"
        >导入Excel</vxe-button
        >
        <vxe-button icon="vxe-icon--download" @click="exportExcel()" status="primary"
        >导出模板</vxe-button
        >
      </template>
    </vxe-grid>

    <el-row :gutter="20" class="mb8" justify="end" style="margin-top: 10px">
      <el-col :span="1.5">
        <el-button
          type="info"
          plain
          icon="DataAnalysis"
          @click="goBackToOriginalPage"
          v-if="isFromQualitySampling"
        >抽检记录</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="info"
          plain
          icon="DataAnalysis"
          @click="goBackToOriginalPage"
          v-if="isFromFlawpending"
        >瑕疵分析/申诉</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
                type="success"
                plain
                icon="Link"
                @click="toRawAuditPage()"
        >原始审核界面</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Paperclip" @click="onClickTurnOver">
          流转记录
        </el-button>
      </el-col>
    </el-row>

    <!--单据流转记录-->
    <vxe-modal
            v-model="showTurnover"
            title="单据流转记录"
            width="1000"
            resize
            show-zoom
            destroy-on-close
            show-overflow
            height="400"
    >
      <el-table :data="turnOverList" v-loading="turnOverloading" size="small" highlight-current-row>
        <el-table-column type="index" width="50" />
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

<script setup name="CheckpointTurnoverV2">
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import {
  getByDocumentId,
  updateResultExpenselineCheckpointBatch,
  updateResultExpenselineCheckpointBatchTemp,
  listCheckpointTurnover
} from '@/api/work/DocumentAuditResultHeader'

import {
  defineProps,
  getCurrentInstance,
  onBeforeUnmount,
  onMounted,
  reactive,
  ref,
  toRefs
} from "vue";
import { useRoute } from 'vue-router'
import { getTurnOverByDocumentNumber } from '@//api/work/EpmpendingTurnover'
import {
  commitAuditResult,
  commitAuditResultToEpm,
  getAccTreatEpmUrl,
  getCvm1ResultUrl,
  getDocuEpmUrl
} from '@//api/work/epmpending'
import { getPassBackDrop } from '@//api/work/ApprovalFlow'
import useResultOcrStore from '@//store/modules/resultOcr'
import { setStartTime } from '@//api/work/epmpendingflow'
import { getEpmpendingByDocumentNumber } from '@//api/work/epmpending'
import { encryptData } from '@//utils/cryptoUtils';

// 抬头信息
const documentId = ref()
const company = ref()
const reason = ref()
const totalCostType = ref()
// 页面参数接收
const myDocumemtId = ref(null)
const isFromPool = ref(null) // 是否从任务池跳转过来
// 是否全量查询
const isAllQuery = ref(false)
// 本单据对应的id
const pushTimes = ref()
// 查询参数
const data = reactive({
  form: {},
  queryParams: {
    // pageNum: 1,
    // pageSize: 10,
    documentId: null,
    companyCode: null,
    department: null,
    businessType: null,
    costCenter: null,
    createAt: null,
    businessId: null,
    createByAudit: null,
    applicant: null,
    applicantLevel: null,
    createByContact: null,
    verificationAmount: null,
    documentDesc: null,
    paymentAmount: null,
    currency: null,
    attachmentPages: null,
    invoiceAmount: null,
    deductionAmount: null,
    suspenseAmount: null,
    paymentMethod: null,
    expectPayDate: null,
    reservedDeposit: null,
    depositDueDate: null,
    deductGsAmount: null,
    contractNo: null,
    businessIdOa: null,
    businessLine: null,
    overDue: null,
    advLimit: null,
    createByEmail: null,
    reconYear: null,
    reconMonth: null,
    amount: null,
    payComNum: null,
    vendorTxt: null,
    bank: null,
    cnaps: null,
    accountName: null,
    account: null,
    accountGroup: null,
    bankComments: null,
    actvApplyNo: null,
    actvRectAmount: null,
    actvBudgetAmount: null,
    rectApplyNo: null,
    reimbAmount: null,
    hasComplianceInvoice: null,
    virtualInvoiceTaxAmount: null,
    actvSummary: null,
    resourceRepFlag: null,
    paymentTxt: null,
    propPlanApplyNo: null,
    prepayAmount: null,
    prepayReimbAmount: null,
    verAmount: null,
    personalIncomeTaxAmount: null,
    isContractExpe: null,
    deductAmount: null,
    payAmount: null,
    expenseType: null,
    applyPayAmt: null,
    alreadyAmt: null,
    currentPayAmt: null,
    isUsedFw: null,
    salesCategoryId: null,
    createTime: null,
    isPass: null,
    buttonStatus: null,
    pushTimes: null
  },
  rules: {
    backBigType: [{ required: true, message: '退单大类不能为空', trigger: 'blur' }],
    backSmallType: [{ required: true, message: '退单小类不能为空', trigger: 'blur' }],
    backComm: [{ required: true, message: '退单意见不能为空', trigger: 'blur' }]
  }
})
const { queryParams, form, rules } = toRefs(data)

const { proxy } = getCurrentInstance()
const route = useRoute()
const total = ref(0)
// grid的ref
const xGrid2 = ref()
const sortable2 = ref()
// 本单流转记录表
const turnOverList = ref()
const turnOverloading = ref(false)
// 报错信息card
const showError = ref(false)
const errorMsg = ref('')
// 展开/折叠按钮名称
const foldButtonName = ref('展开')
const foldButtonIcon = ref('vxe-icon-fullscreen')
const isFromPoolBoolean = ref(false)

//跳回原页面
const props = defineProps({
  fromUrl: {
    type: String,
    default: ''
  }
})

// 判断来源页面类型的变量
const isFromQualitySampling = ref(false) // 是否来自质量抽检页面
const isFromFlawpending = ref(false)     // 是否来自瑕疵分析/申诉页面

// 解析fromUrl，判断来源类型
const analyzeFromUrl = () => {
  if (!props.fromUrl) return;

  // 解码URL（避免编码后的关键字无法识别）
  const decodedFromUrl = decodeURIComponent(props.fromUrl);

  // 判断是否包含质量抽检关键字
  if (decodedFromUrl.includes('qualitySampling')) {
    isFromQualitySampling.value = true;
  }

  // 判断是否包含瑕疵分析关键字
  if (decodedFromUrl.includes('Flawpending')) {
    isFromFlawpending.value = true;
  }
}

// 实现回跳方法
const goBackToOriginalPage = () => {
  if (props.fromUrl) {
    window.open(props.fromUrl, '_blank')
  }
}

// 抬头信息
const headerInfo = reactive({
  documentNumber: null,
  companyCode: null,
  reason: null,
  totalCostType: null,
  // 提单人、申请人、申请人级别、提单人联系方式
  submitterDesc: null,
  applicantDesc: null,
})

const isExists1 = ref(false)
const isExists2 = ref(false)
const isExists3 = ref(false)

const rawEpmpending = ref(null)
// 表格高度动态变化
const tableHeight = ref(500)

const gridOptions2 = reactive({
  border: true,
  stripe: false,
  showFooter: true,
  'show-overflow': true,
  height: tableHeight.value,
  size: 'small',
  loading: false,
  class: 'sortable-column-demo',
  columnConfig: {
    useKey: true,
    // minWidth: 200,
    resizable: true,
    isHover: true
  },
  'row-config': {
    isHover: true,
    isCurrent: true
  },
  'sort-config': {
    multiple: true,
    chronological: true,
    trigger: 'cell'
  },
  scrollX: {
    enabled: false
  },
  'header-align': 'center',
  footerMethod: null,
  toolbarConfig: {
    buttons: [
      // { code: 'insert_actived', name: '新增' },
      // { code: 'delete', name: '直接删除' },
      // { code: 'mark_cancel', name: '删除/取消' },
      // { code: 'save', name: '保存', status: 'success' }
    ],
    tools: [
      {
        code: 'myFold',
        name: foldButtonName,
        icon: foldButtonIcon,
        type: 'text',
        tooltip: true,
        disabled: isFromPoolBoolean,
      },
      {
        code: 'reboot',
        name: '重置',
        icon: 'vxe-icon-warning-triangle',
        type: 'text',
        tooltip: true,
      }
    ],
    export: true,
    zoom: true,
    refresh: true,
    custom: {
      trigger: 'click',
      immediate: 'immediate'
    }
  },
  align: 'center',
  'keep-source': true,
  'filter-config': {
    showIcon: true
  },
  proxyConfig: {
    props: {
      result: 'result',
      total: 'page.total'
    },
    ajax: {
      /*
      查询方法，可以通过 proxy-config.props 配置读取响应结构的字段；
      如果使用了服务端排序，sort 属性可以获取相关信息；
      如果使用了服务端过滤，filter 属性可以获取相关信息；如果使用了表单，form 属性可以获取相关信息
       */
      query: ({ page }) => {
        return getList()
      },
      /*
      全量查询方法，和 query 同样属于查询方法，区别是 queryAll 只会被特殊行为触发，
      例如导出模式 export-config.mode=all 时会触发该方法并将返回值进行导出
       */
      queryAll: () => {
        return null
      },
      // 删除方法，提交的参数 { removeRecords }
      delete: ({ body }) => {
        // return delApi(body.removeRecords)
      },
      // 保存方法，body 参数 { insertRecords, updateRecords, removeRecords, pendingRecords }
      save: ({ body }) => {
        return saveBatch()
      }
    }
  },
  exportConfig: {
    remote: false,
    // 默认选中类型
    type: 'xlsx',
    // 局部自定义类型
    types: ['xlsx', 'csv', 'html', 'xml', 'txt'],
    // 自定义数据量列表
    modes: ['current', 'all'],
    useStyle: true
    // 设置导出表样式
  },
  rowStyle: (row) => {
    /*    if (row.row.checkResult === 1 && row.row.isPass === 1) {
        }
        // console.log('row', row)
        else if (
          !(
            (row.row.isPass === 0 &&
              !XEUtils.isEmpty(row.row.backBigType) &&
              !XEUtils.isEmpty(row.row.backSmallType) &&
              !XEUtils.isEmpty(row.row.backComm)) ||
            (row.row.isPass === 1 &&
              (!XEUtils.isEmpty(row.row.passComm) || !XEUtils.isEmpty(row.row.busStanComm)))
          )
        ) {
          return {
            backgroundColor: '#fff7e6'
          }
        }*/
  },
  columns: [
    { type: 'seq', width: 60, fixed: 'left' },
    {
      field: 'checkResult',
      sortable: true,
      title: '校验结果',
      width: 120,
      fixed: 'left',
      slots: { default: 'checkResultDefault' }
    },
    {
      field: 'checkProject',
      sortable: true,
      align: 'left',
      title: '项目',
      width: 250,
      slots: { default: 'checkProjectDefault' }
    },
    {
      title: '校验点',
      sortable: true,
      align: 'left',
      field: 'checkPoint',
      width: 300,
      filterRender: { name: 'input' },
      slots: {
        default: 'checkPointDefault'
      }
    },
    {
      field: 'errMsg',
      sortable: true,
      align: 'left',
      width: 300,
      title: '报错内容',
      slots: {
        default: 'errMsgDefault'
      }
    },
    {
      title: '操作',
      children: [
        {
          field: 'isPass1',
          sortable: true,
          title: '一审',
          width: 100,
          slots: { default: 'isPassDefault1' },
          visible: isExists1.value,
        },
        {
          field: 'isPass2',
          sortable: true,
          title: '二审',
          width: 100,
          slots: { default: 'isPassDefault2' },
          visible: isExists2.value,
        },
        {
          field: 'isPass3',
          sortable: true,
          title: '退单',
          width: 100,
          slots: { default: 'isPassDefault3' },
          visible: isExists3.value,
        },
      ]
    },
    {
      title: '过单意见',
      children: [
        {
          field: 'passComm1',
          sortable: true,
          title: '一审',
          editRender: {},
          width: 200,
          visible: isExists1,
        },
        {
          field: 'passComm2',
          sortable: true,
          title: '二审',
          editRender: {},
          width: 200,
          visible: isExists2,
        },
        {
          field: 'passComm3',
          sortable: true,
          title: '退单',
          editRender: {},
          width: 200,
          visible: isExists3,
        },
      ]
    },
    {
      title: '退单大类',
      children: [
        {
          field: 'backBigType1',
          sortable: true,
          title: '一审',
          editRender: {},
          width: 200,
          visible: isExists1,
        },
        {
          field: 'backBigType2',
          sortable: true,
          title: '二审',
          editRender: {},
          width: 200,
          visible: isExists2,
        },
        {
          field: 'backBigType3',
          sortable: true,
          title: '退单',
          editRender: {},
          width: 200,
          visible: isExists3,
        },
      ]
    },
    {
      title: '退单小类',
      children: [
        {
          field: 'backSmallType1',
          sortable: true,
          title: '一审',
          editRender: {},
          width: 200,
          visible: isExists1,
        },
        {
          field: 'backSmallType2',
          sortable: true,
          title: '二审',
          editRender: {},
          width: 200,
          visible: isExists2,
        },
        {
          field: 'backSmallType3',
          sortable: true,
          title: '退单',
          editRender: {},
          width: 200,
          visible: isExists3,
        },
      ]
    },
    {
      title: '退单意见',
      children: [
        {
          field: 'backComm1',
          sortable: true,
          title: '一审',
          editRender: {},
          width: 200,
          visible: isExists1,
        },
        {
          field: 'backComm2',
          sortable: true,
          title: '二审',
          editRender: {},
          width: 200,
          visible: isExists2,
        },
        {
          field: 'backComm3',
          sortable: true,
          title: '退单',
          editRender: {},
          width: 200,
          visible: isExists3,
        },
      ]
    },
    {
      title: '业务规范意见',
      children: [
        {
          field: 'busStanComm1',
          sortable: true,
          title: '一审',
          editRender: {},
          width: 200,
          visible: isExists1,
        },
        {
          field: 'busStanComm2',
          sortable: true,
          title: '二审',
          editRender: {},
          width: 200,
          visible: isExists2,
        },
        {
          field: 'busStanComm3',
          sortable: true,
          title: '退单',
          editRender: {},
          width: 200,
          visible: isExists3,
        },
      ]
    },
  ],
})

const gridEvents = {
  headerCellClick(params) {
    const { column } = params
    // console.log(`表头单元格点击${column.title}`)
  },
  headerCellDblclick(params) {
    const { column } = params
    // console.log(`表头单元格双击${column.title}`)
  },
  headerCellMenu(params) {
    const { column } = params
    // console.log(`表头右键单元格 ${column.title}`)
  },
  cellClick(params) {
    const { column } = params
    // console.log(`单元格点击${column.title}`)
  },
  cellDblclick(params) {
    const { column } = params
    // console.log(`单元格双击${column.title}`)
  },
  cellMenu(params) {
    const { row } = params
    // console.log(`单元格右键行 ${row.name}`)
  },
  footerCellClick(params) {
    const { column } = params
    // console.log(`表尾单元格点击${column.title}`)
  },
  footerCellDblclick(params) {
    const { column } = params
    // console.log(`表尾单元格双击${column.title}`)
  },
  footerCellMenu(params) {
    const { column } = params
    // console.log(`表尾右键单元格 ${column.title}`)
  },
  checkboxChange(params) {
    // console.log(`复选框切换 ${params.checked}`)
  },
  checkboxAll(params) {
    // console.log(`复选框全选切换 ${params.checked}`)
  },
  scroll(params) {
    // console.log(`滚动事件scrollTop=${params.scrollTop} scrollLeft=${params.scrollLeft}`)
  },
  zoom(params) {
    // console.log(`表格全屏 type=${params.type}`)
  },
  custom(params) {
    // console.log(`表格自定义列 type=${params.type}`)
  },
  // 右边的tool点击事件
  toolbarToolClick({ code }) {
    const $grid = xGrid2.value
    if ($grid) {
      switch (code) {
              // 自定义折叠
        case 'myFold': {
          // 打开笼罩层
          proxy.$modal.loading('正在加载中...')
          saveBatchNoCheck(false)
                  .then((response) => {
                    isAllQuery.value = !isAllQuery.value
                    // 重新加载数据
                    getList()
                            .then((response) => {
                              $grid.reloadData(response)
                              // 修改按钮名称
                              foldButtonName.value = isAllQuery.value === true ? '折叠' : '展开'
                              // 修改按钮图标
                              foldButtonIcon.value =
                                      isAllQuery.value === true ? 'vxe-icon-minimize' : 'vxe-icon-fullscreen'
                              // 关闭笼罩层
                              proxy.$modal.closeLoading()
                            })
                            .catch(() => {
                              // 关闭笼罩层
                              proxy.$modal.closeLoading()
                            })
                  })
                  .catch(() => {
                    // 关闭笼罩层
                    proxy.$modal.closeLoading()
                  })
          break
        }
        case 'reboot':{
          localStorage.removeItem('isSubOpened')
          localStorage.removeItem('rowData')
          break;
        }
      }
    }
  }
}

// 可以将选中的返回给后端(customDataList)
function customEvent() {
  const customDataList = []
  proxy.$refs.xGrid2.getColumns().forEach((item) => {
    if (item.type != 'seq') {
      customDataList.push(item.property)
    }
  })
  // console.log(customDataList)
}

// 获取数据List
function getList() {
  return new Promise((resolve) => {
    loading3.value = true
    // gridOptions2.loading = true
    queryParams.value.documentId = myDocumemtId.value
    queryParams.value.pushTimes = pushTimes.value
    listCheckpointTurnover(queryParams.value).then((response) => {
      const list = response.rows
      total.value = response.total
      list.forEach((item) => {
        if (item.isTurnover1 === true){
          isExists1.value = true
        }
        if (item.isTurnover2 === true){
          isExists2.value = true
        }
        if (item.isTurnover3 === true){
          isExists3.value = true
        }
      })
      console.log(isExists1.value, isExists2.value, isExists3.value)
      // 组装新的columns属性给表格
      const columnOption = [
        { type: 'seq', width: 60, fixed: 'left' },
        {
          title: '校验结果',
          field: 'checkResult',
          sortable: true,
          width: 120,
          fixed: 'left',
          slots: { default: 'checkResultDefault' }
        },
        {
          title: '项目',
          field: 'checkProject',
          sortable: true,
          align: 'left',
          width: 250,
          slots: { default: 'checkProjectDefault' }
        },
        {
          title: '校验点',
          sortable: true,
          align: 'left',
          field: 'checkPoint',
          width: 300,
          filterRender: { name: 'input' },
          slots: {
            default: 'checkPointDefault'
          }
        },
        {
          title: '报错内容',
          field: 'errMsg',
          sortable: true,
          align: 'left',
          width: 300,
          slots: {
            default: 'errMsgDefault'
          }
        },
        {
          title: '操作',
          children: [
            {
              field: 'isPass1',
              sortable: true,
              title: '一审',
              width: 100,
              slots: { default: 'isPassDefault1' },
              visible: isExists1.value,
            },
            {
              field: 'isPass2',
              sortable: true,
              title: '二审',
              width: 100,
              slots: { default: 'isPassDefault2' },
              visible: isExists2.value,
            },
            {
              field: 'isPass3',
              sortable: true,
              title: '退单',
              width: 100,
              slots: { default: 'isPassDefault3' },
              visible: isExists3.value,
            },
          ]
        },
        {
          title: '过单意见',
          children: [
            {
              field: 'passComm1',
              sortable: true,
              title: '一审',
              editRender: {},
              width: 200,
              visible: isExists1.value,
            },
            {
              field: 'passComm2',
              sortable: true,
              title: '二审',
              editRender: {},
              width: 200,
              visible: isExists2.value,
            },
            {
              field: 'passComm3',
              sortable: true,
              title: '退单',
              editRender: {},
              width: 200,
              visible: isExists3.value,
            },
          ]
        },
        {
          title: '退单大类',
          children: [
            {
              field: 'backBigType1',
              sortable: true,
              title: '一审',
              editRender: {},
              width: 200,
              visible: isExists1.value,
            },
            {
              field: 'backBigType2',
              sortable: true,
              title: '二审',
              editRender: {},
              width: 200,
              visible: isExists2.value,
            },
            {
              field: 'backBigType3',
              sortable: true,
              title: '退单',
              editRender: {},
              width: 200,
              visible: isExists3.value,
            },
          ]
        },
        {
          title: '退单小类',
          children: [
            {
              field: 'backSmallType1',
              sortable: true,
              title: '一审',
              editRender: {},
              width: 200,
              visible: isExists1.value,
            },
            {
              field: 'backSmallType2',
              sortable: true,
              title: '二审',
              editRender: {},
              width: 200,
              visible: isExists2.value,
            },
            {
              field: 'backSmallType3',
              sortable: true,
              title: '退单',
              editRender: {},
              width: 200,
              visible: isExists3.value,
            },
          ]
        },
        {
          title: '退单意见',
          children: [
            {
              field: 'backComm1',
              sortable: true,
              title: '一审',
              editRender: {},
              width: 200,
              visible: isExists1.value,
            },
            {
              field: 'backComm2',
              sortable: true,
              title: '二审',
              editRender: {},
              width: 200,
              visible: isExists2.value,
            },
            {
              field: 'backComm3',
              sortable: true,
              title: '退单',
              editRender: {},
              width: 200,
              visible: isExists3.value,
            },
          ]
        },
        {
          title: '业务规范意见',
          children: [
            {
              field: 'busStanComm1',
              sortable: true,
              title: '一审',
              editRender: {},
              width: 200,
              visible: isExists1.value,
            },
            {
              field: 'busStanComm2',
              sortable: true,
              title: '二审',
              editRender: {},
              width: 200,
              visible: isExists2.value,
            },
            {
              field: 'busStanComm3',
              sortable: true,
              title: '退单',
              editRender: {},
              width: 200,
              visible: isExists3.value,
            },
          ]
        },
      ];
      gridOptions2.columns = columnOption
      resolve(list)
      loading3.value = false
    })
  })
}

// 初始化抬头信息
function setTaiTou() {
  getByDocumentId(myDocumemtId.value, pushTimes.value).then((res) => {
    documentId.value = res.data.documentId
    company.value = res.data.companyCode
    reason.value = res.data.documentDesc
    totalCostType.value = res.data.totalCostType

    headerInfo.documentNumber = res.data.documentId
    headerInfo.companyCode = res.data.companyCode
    headerInfo.reason = res.data.documentDesc
    headerInfo.totalCostType = res.data.totalCostType
    headerInfo.submitterDesc = res.data.submitterDesc
    headerInfo.applicantDesc = res.data.applicantDesc
    headerInfo.applicantLevel=res.data.applicantLevel
    headerInfo.createByContact=res.data.createByContact
  })
}

// 筛选事件
const confirmFilterEvent = (option) => {
  const $grid = xGrid2.value
  if ($grid) {
    // 设置为选中状态
    option.checked = true
    // 修改条件之后，需要手动调用 updateData 处理表格数据
    $grid.updateData()
  }
}

// 跳转cvm1审核结果的url
const loading1 = ref(false)
function getCvm1Url(documentNumber) {
  loading1.value = true
  getCvm1ResultUrl(myDocumemtId.value, pushTimes.value).then((response) => {
    if (response.code === 200) {
      window.open(response.data)
    } else {
      proxy.$modal.notifyError(response.msg)
    }
    loading1.value = false
  })
}

// 获取单据单点到epm的url
function getSsoUrl(documentNumber) {
  const isApprove = isFromPool.value === '1' ? 'N' : 'Y'
  getDocuEpmUrl(myDocumemtId.value, isApprove, pushTimes.value).then((response) => {
    if (response.code === 200) {
      // proxy.$modal.notifySuccess('EPM单点跳转链接获取成功')
      window.open(response.data)
    } else {
      // proxy.$modal.notifyError('EPM单点跳转链接获取失败')
    }
  })
}

// 获取单据单点到epm的url
const loading2 = ref(false)
function getAccTreatSsoUrl(documentNumber) {
  loading2.value = true
  getAccTreatEpmUrl(documentNumber).then((response) => {
    if (response.code === 200) {
      // proxy.$modal.notifySuccess('EPM单点跳转链接获取成功')
      window.open(response.data)
    } else {
      proxy.$modal.notifyError('EPM单点跳转链接获取失败')
    }
    loading2.value = false
  })
}

// 批量保存数据 (不校验)
function saveBatchNoCheck(isShow) {
  return new Promise(function (resolve, reject) {
    const $grid = xGrid2.value
    const tableDataList = $grid.getTableData().tableData
    console.log(tableDataList)
    updateResultExpenselineCheckpointBatchTemp(tableDataList).then(() => {
      // 重新加载数据
      // getList().then((response) => {
      //   $grid.reloadData(response)
      // })

      if (isShow === true) {
        VXETable.modal.message({ content: '暂存成功', status: 'success' })
      }
      showError.value = false
      resolve(true)
    })
  })
}

// 批量保存数据
function saveBatch() {
  return new Promise(function (resolve, reject) {
    const $grid = xGrid2.value
    let passFlag = true
    let errorItem = null
    // 提交前检查被修改的数据，检查是否符合规则
    const tableDataList = $grid.getTableData().tableData
    // 被更新数组长度不为0时，才走检查逻辑
    // if (tableDataList.length > 0) {
    // console.log('tableDataList', tableDataList)
    for (const item of tableDataList) {
      // 如果校验结果为通过 && isPass为通过，则不用检查
      if (item.checkResult === 1 && item.isPass === 1) {
        continue
      }
      // 驳回状态，三个项目必填
      if (
              item.isPass === 0 &&
              (XEUtils.isEmpty(item.backBigType) ||
                      XEUtils.isEmpty(item.backSmallType) ||
                      XEUtils.isEmpty(item.backComm))
      ) {
        passFlag = false
        errorItem = item
      }
      // 通过状态，两个项目必填其一
      else if (
              item.isPass === 1 &&
              XEUtils.isEmpty(item.passComm) &&
              XEUtils.isEmpty(item.busStanComm)
      ) {
        passFlag = false
        errorItem = item
      }
    }
    if (passFlag) {
      updateResultExpenselineCheckpointBatch(tableDataList).then((response) => {
        // 重新加载数据
        getList().then((response) => {
          $grid.reloadData(response)
        })
      })
      // VXETable.modal.message({ content: '全部通过检查，保存成功！', status: 'success' })
      showError.value = false
      // loading3.value = false
      resolve(true)
    }
    VXETable.modal.message({
      content: `未通过检查，保存失败！未通过校验点：《${errorItem.checkPoint}》`,
      status: 'error'
    })
    showError.value = true
    errorMsg.value = `未通过检查，保存失败！未通过校验点：《${errorItem.checkPoint}》`
    // loading3.value = false
    resolve(false)
  })
}

// 获取流转记录列表
const showTurnover = ref(false)
function onClickTurnOver() {
  showTurnover.value = true
  turnOverloading.value = true
  getTurnOverByDocumentNumber(documentId.value, pushTimes.value, isFromPool.value).then(
          (response) => {
            turnOverList.value = response.data
            turnOverloading.value = false
          }
  )
}

// 提交按钮的操作
const loading3 = ref(false)

// 页面关闭前提醒
function handleBeforeUnload(event) {
  event.returnValue = '当前页面填写的数据尚未保存，确认离开吗?'
  localStorage.removeItem('isSubOpened')
}

// 关闭当前页签
function handleCloseTab() {
  loading3.value = false
  proxy.$modal.closeLoading()
  const obj = { path: '/work/mywork/myTodo/epmpending' }
  proxy.$tab.closeOpenPage(obj)
}

// 导出xlsx
function exportExcel() {
  const $grid = xGrid2.value
  $grid.exportData({
    filename: '出库地址明细模板',
    sheetName: 'Sheet1',
    type: 'xlsx',
    types: ['xlsx', 'csv', 'html', 'xml', 'txt'],
    useStyle: true, // 是否导出样式
    isFooter: false, // 是否导出表尾（比如合计）
    // 过滤那个字段导出
    columnFilterMethod(column, $columnIndex) {
      return !(column.$columnIndex === 0)
      // 0是复选框 不导出
    }
  })
}

// 初始化退单、过单意见的下拉列表
// 过单意见List
const passList = ref([])
const filterPassList = ref()
// 退单意见List
const backList = ref([])
const filterBackList = ref()
// 业务规范意见List
const bussStandList = ref([])
const filterBussStandList = ref()
function initPassBackDrop() {
  getPassBackDrop({ documentNumber: myDocumemtId.value, pushTimes: pushTimes.value }).then(
          (response) => {
            // 组装
            response.data.forEach((item) => {
              if (XEUtils.isEqual(item.approvalOpinionType, '过单意见')) {
                passList.value.push(item)
              } else if (XEUtils.isEqual(item.approvalOpinionType, '退单意见')) {
                backList.value.push(item)
              } else if (XEUtils.isEqual(item.approvalOpinionType, '业务规范意见')) {
                bussStandList.value.push(item)
              }
            })
            // 退单大类去重
            filterBackList.value = uniqueArrayByProperty(backList.value, 'approvalOpinionClass')
          }
  )
}
// 列表去重（根据）
function uniqueArrayByProperty(array, key) {
  const map = new Map()
  const result = []

  for (const item of array) {
    if (!map.has(item[key])) {
      map.set(item[key], true)
      result.push(item)
    }
  }
  return result
}
const backList_2 = ref([]) // 退单意见级联

// 处理二级审核界面
function handleToSubAudit(row) {
    const dataToEncrypt = {
        documentId: row.documentId,
        itemNo: row.itemNo,
        pushTimes: pushTimes.value,
        checkpointId: row.id,
        isFromPool: isFromPool.value
    };
    const encryptedData = encryptData(dataToEncrypt);
    const url = `/work/audit-ocr/index?encryptedData=${encryptedData}`;
  if (localStorage.getItem('isSubOpened') && localStorage.getItem('isSubOpened') === 'true') {
    // 不是第一次打开，直接改localStorage即可
    localStorage.setItem(
            'rowData',
            JSON.stringify({
              documentId: row.documentId,
              itemNo: row.itemNo,
              pushTimes: pushTimes.value,
              checkpointId: row.id,
              isFromPool: isFromPool.value
            })
    )
  }
  // 是第一次打开，需要href
  else {
      window.open(url, '_blank');
    localStorage.setItem('isSubOpened', 'true')
    localStorage.setItem(
            'rowData',
            JSON.stringify({
              documentId: row.documentId,
              itemNo: row.itemNo,
              pushTimes: pushTimes.value,
              checkpointId: row.id,
              isFromPool: isFromPool.value
            })
    )
  }
}

const toRawAuditPage = () => {
  window.open(`/work/audit-result/index/${rawEpmpending.value.pushTimes}/${rawEpmpending.value.documentNumber}/${rawEpmpending.value.isCvm1}/${rawEpmpending.value.isCvm2}/1`)
}

const calculateFirstSectionHeight = () => {
  // 获取当前窗口的高度
  const windowHeight = window.innerHeight;
  // 偏移量，即需要减去的像素值
  const offset = 300;
  // 转换为字符串，并添加单位 'px'，将
  tableHeight.value = `${windowHeight - offset}px`;
  gridOptions2.height = tableHeight.value
}

onMounted(() => {
  // 调用 calculateFirstSectionHeight 函数来计算并更新第一部分的 高
  calculateFirstSectionHeight();
  // 使用 window.addEventListener 监听窗口大小变化事件，在窗口大小发生变化时自动重新计算和更新第一部分的高度。
  window.addEventListener('resize', calculateFirstSectionHeight);
})

onMounted(() => {
  // 接收路由参数
  myDocumemtId.value = route.params && route.params.documentId
  pushTimes.value = route.params && route.params.pushTimes
  isFromPool.value = route.params && route.params.isFromPool
  // 如果是从任务池跳转过来的，默认用全量查询
  if (isFromPool.value === '1') {
    isAllQuery.value = true
    isFromPoolBoolean.value = true
  }

  // 获取单据信息
  getEpmpendingByDocumentNumber(myDocumemtId.value, pushTimes.value).then((res)=>{
    rawEpmpending.value = res.data
  })

  // 设置抬头信息
  setTaiTou()

  // 初始化下拉列表
  initPassBackDrop()

  // 解析来源URL
  analyzeFromUrl();

  // 添加监听器: 页面关闭时
  window.addEventListener('beforeunload', handleBeforeUnload, false)

})

onBeforeUnmount(() => {
  if (sortable2.value) {
    sortable2.value.destroy()
  }

  // 删除监听器: 页面关闭时
  window.removeEventListener('beforeunload', handleBeforeUnload, false)
})

</script>

<style lang="scss" scoped>
.sortable-column-demo .vxe-header--row .vxe-header--column.sortable-ghost,
.sortable-column-demo .vxe-header--row .vxe-header--column.sortable-chosen {
  background-color: #dfecfb;
}

.sortable-column-demo .vxe-header--row .vxe-header--column.col--fixed {
  cursor: no-drop;
}

.common-card {
  margin-bottom: 20px;
  border: 0px;
  border-radius: 10px;
  padding: 10px;
}

.common-card-form {
  margin-bottom: 20px;
  border: 0px;
  border-radius: 10px;
  padding: 10px;
  padding: 10px 10px 0px 10px !important;
}

.common-card-error {
  margin-bottom: 10px;
  border: 0px;
  border-radius: 10px;
}

:deep(.el-descriptions__label.el-descriptions__cell.is-bordered-label) {
  width: 180px;
}

.mytable-scrollbar ::-webkit-scrollbar {
  width: 10px;
  height: 10px;
}

/* 滚动条样式 */
.mytable-scrollbar ::-webkit-scrollbar-track {
  background-color: #ffffff;
}

.mytable-scrollbar ::-webkit-scrollbar-thumb {
  background-color: #bfbfbf;
  border-radius: 5px;
  border: 1px solid #f1f1f1;
  box-shadow: inset 0 0 6px rgba(0, 0, 0, 0.3);
}

.mytable-scrollbar ::-webkit-scrollbar-thumb:hover {
  background-color: #a8a8a8;
}

.mytable-scrollbar ::-webkit-scrollbar-thumb:active {
  background-color: #787878;
}

.mytable-scrollbar ::-webkit-scrollbar-corner {
  background-color: #ffffff;
}

:deep(.vxe-toolbar .vxe-tools--wrapper) {
  flex-wrap: wrap;
  margin-right: 12px;
}
table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;

}
th, td {
  border: 1.5px solid #ebeef5;
  padding: 8px;
  text-align: center;
}
.header {
  background-color: #F5F7FA;
  font-weight: bold;
  width: 120px;
}
.value {
  background-color: #ffffff;
}
</style>
