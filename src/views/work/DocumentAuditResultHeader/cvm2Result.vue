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
          <td class="value">
            <el-link type="primary" @click="getSsoUrl(headerInfo.documentNumber)">{{
              headerInfo.documentNumber
            }}</el-link>
          </td>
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
      </template>
      <template #checkProjectDefault="{ row }">
        <el-link type="primary" :underline="false" @click="handleToSubAudit(row)">
          <span>{{ row.checkPoint }}</span>
        </el-link>
      </template>
      <template #isPassDefault="{ row }">
        <el-button v-if="row.isPass === 1" type="success" plain @click="onBackDocument(row)">
          <el-icon>
            <CircleCheckFilled />
          </el-icon>
          通过
        </el-button>
        <el-button v-else type="danger" plain @click="onPassDocument(row)">
          <el-icon>
            <CircleCloseFilled />
          </el-icon>
          驳回
        </el-button>
      </template>

      <template #passCommEdit="{ row }">
        <el-select
          v-model="row.passComm"
          filterable
          clearable
          placeholder="输入搜索过单意见"
          :disabled="row.isPass === 0"
          style="width: 100%; margin-top: 5px; margin-bottom: 5px"
        >
          <el-option
            v-for="(item, index) in passList"
            :key="index"
            :value="item.approvalOpinion"
            :label="item.approvalOpinion"
          ></el-option>
        </el-select>
        <el-autocomplete
                v-model="row.passComm"
                placeholder="请自定义输入过单意见"
                :fetch-suggestions="querySearch"
                :trigger-on-focus="false"
                :rows="3"
                type="textarea"
                :maxlength="500"
                show-word-limit
                :disabled="row.isPass === 0"    style="width: 100%; margin-bottom: 5px"
                @select="handleSelect"
        />
      </template>
      <template #backBigTypeEdit="{ row }">
        <el-select
          v-model="row.backBigType"
          filterable
          clearable
          placeholder="输入搜索退单大类"
          :disabled="row.isPass === 1"
          style="width: 100%; margin-top: 5px; margin-bottom: 5px"
          @change="clearBackSmallComm(row)"
        >
          <el-option
            v-for="(item, index) in filterBackList"
            :key="index"
            :value="item.approvalOpinionClass"
            :label="item.approvalOpinionClass"
          >
          </el-option>
        </el-select>
      </template>
      <template #backSmallTypeEdit="{ row }">
        <el-select
          v-model="row.backSmallType"
          filterable
          clearable
          placeholder="输入搜索退单小类"
          :disabled="row.isPass === 1"
          style="width: 100%; margin-top: 5px; margin-bottom: 5px"
          @focus="onBackBigTypeChange(row.backBigType)"
        >
          <el-option
            v-for="(item, index) in filterBackList1"
            :key="index"
            :value="item.approvalOpinionSubclass"
            :label="item.approvalOpinionSubclass"
          >
          </el-option>
        </el-select>
      </template>
      <template #backCommEdit="{ row }">
        <el-select
          v-model="row.backComm"
          filterable
          clearable
          placeholder="输入搜索退单意见"
          :disabled="row.isPass === 1"
          style="width: 100%; margin-top: 5px; margin-bottom: 5px"
          @focus="onBackSmallTypeChange(row.backBigType, row.backSmallType)"
        >
          <el-option
            v-for="(item, index) in backList_2"
            :key="index"
            :value="item.approvalOpinion"
            :label="item.approvalOpinion"
          >
          </el-option>
        </el-select>
        <el-autocomplete
                v-model="row.backComm"
                placeholder="请自定义输入退单意见"
                :fetch-suggestions="querySearch"
                :trigger-on-focus="false"
                :rows="3"
                type="textarea"
                :maxlength="500"
                show-word-limit
                :disabled="row.isPass === 1"    style="width: 100%; margin-bottom: 5px"
                @select="handleSelect"
        />
      </template>
      <template #busStanCommEdit="{ row }">
        <el-select
          v-model="row.busStanComm"
          clearable
          filterable
          placeholder="输入搜索业务规范意见"
          :disabled="row.isPass === 0"
          style="width: 100%; margin-top: 5px; margin-bottom: 5px"
        >
          <el-option
            v-for="(item, index) in bussStandList"
            :key="index"
            :value="item.approvalOpinion"
            :label="item.approvalOpinion"
          >
          </el-option>
        </el-select>
        <el-autocomplete
                v-model="row.busStanComm"
                placeholder="请自定义输入业务规范意见"
                :fetch-suggestions="querySearch"
                :trigger-on-focus="false"
                :rows="3"
                type="textarea"
                :maxlength="500"
                show-word-limit
                :disabled="row.isPass === 0"
                style="width: 100%; margin-bottom: 5px"
                @select="handleSelect"
        />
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
        <el-button type="primary" plain icon="Paperclip" @click="onClickTurnOver">
          流转记录
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="Tools"
          @click="getAccTreatSsoUrl(documentId)"
          :loading="loading2"
          :disabled="isFromPoolBoolean"
          >会计处理</el-button
        >
      </el-col>
      <!--下面这个按钮先隐藏-->
      <el-col :span="1.5" v-if="false">
        <el-badge :value="currentFoldNum" class="item" type="danger">
          <el-button
            type="info"
            plain
            :icon="foldButtonIcon"
            @click="onClickFold"
            :disabled="isFromPoolBoolean"
          >
            {{ foldButtonName }}
          </el-button>
        </el-badge>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="Download"
          @click="onSaveButton"
          :disabled="isFromPoolBoolean"
          >暂存</el-button
        >
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="info"
          plain
          icon="Upload"
          @click="commitCheckPoint"
          :loading="loading3"
          :disabled="isFromPoolBoolean"
          >提交</el-button
        >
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
    <!--批量添加弹窗-->
    <vxe-modal
      resize
      destroy-on-close
      show-footer
      show-confirm-button
      show-cancel-button
      v-model="showEditPopup"
      title="批量填写"
      width="50vw"
      height="60vh"
      :confirm-closable="false"
      @confirm="confirmEvent"
    >
      <vxe-form>
        <vxe-form-item
          field="isPass"
          title="操作"
          title-width="100"
          title-align="center"
          :span="24"
          :item-render="{}"
          class="first-field"
        >
          <el-button type="success" plain @click="onBackDocumentRef(formRef)">
            <el-icon>
              <CircleCheckFilled />
            </el-icon>
            通过
          </el-button>
          <el-button type="danger" plain @click="onPassDocumentRef(formRef)">
            <el-icon>
              <CircleCloseFilled />
            </el-icon>
            驳回
          </el-button>
        </vxe-form-item>
        <vxe-form-item
          field="passComm"
          v-if="formRef.isPass == 1"
          title="过单意见"
          title-width="100"
          title-align="center"
          :span="24"
          :item-render="{}"
          class="second-field"
        >
          <el-row>
            <el-select
              v-model="formRef.passComm"
              filterable
              clearable
              placeholder="输入搜索过单意见"
              style="width: 40%; margin-top: 5px; margin-bottom: 5px"
            >
              <el-option
                v-for="(item, index) in passList"
                :key="index"
                :value="item.approvalOpinion"
                :label="item.approvalOpinion"
              ></el-option>
            </el-select>
          </el-row>
          <el-input
            v-model="formRef.passComm"
            placeholder="请自定义输入过单意见"
            :rows="3"
            type="textarea"
            :maxlength="500"
            show-word-limit
            style="width: 40%; margin-bottom: 5px"
          />
        </vxe-form-item>

        <vxe-form-item
          field="backBigType"
          v-if="formRef.isPass == 0"
          title="退单大类"
          title-align="center"
          title-width="100"
          :span="24"
          :item-render="{}"
        >
          <el-select
            v-model="formRef.backBigType"
            filterable
            clearable
            placeholder="输入搜索退单大类"
            style="width: 40%; margin-top: 5px; margin-bottom: 5px"
            @change="clearBackSmallCommRef(formRef)"
          >
            <el-option
              v-for="(item, index) in filterBackList"
              :key="index"
              :value="item.approvalOpinionClass"
              :label="item.approvalOpinionClass"
            >
            </el-option>
          </el-select>
        </vxe-form-item>
        <vxe-form-item
          field="backComm"
          v-if="formRef.isPass == 0"
          title="退单意见"
          title-align="center"
          title-width="100"
          :span="24"
          :item-render="{}"
        >
          <el-row>
            <el-select
              v-model="formRef.backComm"
              filterable
              clearable
              placeholder="输入搜索退单意见"
              style="width: 40%; margin-top: 5px; margin-bottom: 5px"
              @focus="onBackSmallTypeChange(formRef.backBigType, formRef.backSmallType)"
            >
              <el-option
                v-for="(item, index) in backList_2"
                :key="index"
                :value="item.approvalOpinion"
                :label="item.approvalOpinion"
              >
              </el-option>
            </el-select>
          </el-row>
          <el-input
            v-model="formRef.backComm"
            placeholder="请自定义输入退单意见"
            :rows="3"
            type="textarea"
            :maxlength="500"
            show-word-limit
            style="width: 40%; margin-bottom: 5px"
          />
        </vxe-form-item>
        <vxe-form-item
          field="backSmallType"
          v-if="formRef.isPass == 0"
          title="退单小类"
          title-align="center"
          title-width="100"
          :span="24"
          :item-render="{}"
        >
          <el-select
            v-model="formRef.backSmallType"
            filterable
            clearable
            placeholder="输入搜索退单小类"
            style="width: 40%; margin-top: 5px; margin-bottom: 5px"
            @focus="onBackBigTypeChange(formRef.backBigType)"
          >
            <el-option
              v-for="(item, index) in filterBackList1"
              :key="index"
              :value="item.approvalOpinionSubclass"
              :label="item.approvalOpinionSubclass"
            >
            </el-option>
          </el-select>
        </vxe-form-item>
        <vxe-form-item
          field="busStanComm"
          v-if="formRef.isPass == 1"
          title="业务规范意见"
          title-width="100"
          :span="24"
          :item-render="{}"
          class="sixth-field"
        >
          <el-row>
            <el-select
              v-model="formRef.busStanComm"
              clearable
              filterable
              placeholder="输入搜索业务规范意见"
              style="width: 40%; margin-top: 5px; margin-bottom: 5px"
            >
              <el-option
                v-for="(item, index) in bussStandList"
                :key="index"
                :value="item.approvalOpinion"
                :label="item.approvalOpinion"
              >
              </el-option>
            </el-select>
          </el-row>
          <el-input
            v-model="formRef.busStanComm"
            placeholder="请自定义输入业务规范意见"
            :rows="3"
            type="textarea"
            :maxlength="500"
            show-word-limit
            style="width: 40%; margin-bottom: 5px"
          />
        </vxe-form-item>
      </vxe-form>
    </vxe-modal>
  </div>
</template>

<script setup>
import Sortable from 'sortablejs'
import VXETable from 'vxe-table'

import {
  listResultExpenselineCheckpoint,
  updateResultExpenselineCheckpoint,
  getResultExpenselineCheckpoint,
  getByDocumentId,
  updateDocumentAuditResultHeader,
  updateResultExpenselineCheckpointBatch,
  updateResultExpenselineCheckpointBatchTemp
} from '@//api/work/DocumentAuditResultHeader'

import {
  getCurrentInstance,
  nextTick,
  onBeforeUnmount,
  onMounted,
  onUnmounted,
  reactive,
  ref,
  toRefs
} from 'vue'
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
import {getBackBigType} from "@//api/work/ApprovalScore";
import useResultOcrStore from '@//store/modules/resultOcr'
import { setStartTime } from '@//api/work/epmpendingflow'
import { size } from 'lodash'
import { getFoldNum } from '@//api/work/checkpoint'
import XEUtils from 'xe-utils'
import { encryptData } from '@//utils/cryptoUtils'

const optionsData = ref([
  { label: '通过', value: '1' },
  { label: '驳回', value: '0' }
])
const selectsData = ref([])
const showEditPopup = ref(false)

const formRef = ref({})
const confirmEvent = async () => {
  const data = formRef.value
  console.log(formRef.value.isPass)
  console.log(selectsData)
  const $grid = xGrid2.value
  const allList = $grid.getTableData().tableData
  const res = allList.filter((item) => selectsData.value.includes(item.id))
  if (formRef.value.isPass == 1) {
    for (let i = 0; i < res.length; i++) {
      res[i].isPass = data.isPass * 1
      res[i].passComm = data.passComm
      res[i].busStanComm = data.busStanComm
      res[i].backBigType = ''
      res[i].backSmallType = ''
      res[i].backComm = ''
    }
  } else if (formRef.value.isPass == 0) {
    for (let i = 0; i < res.length; i++) {
      res[i].isPass = data.isPass * 1
      res[i].passComm = ''
      res[i].busStanComm = ''
      res[i].backBigType = data.backBigType
      res[i].backSmallType = data.backSmallType
      res[i].backComm = data.backComm
    }
  }
  showEditPopup.value = false
  if ($grid) {
    $grid.clearCheckboxRow()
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
  applicantDesc: null
})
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
const showSearch = ref(true)
const ids = ref([])
const single = ref(true)
const multiple = ref(true)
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
// const foldButtonIcon = ref('ZoomIn')
const isFromPoolBoolean = ref(false)
const currentFoldNum = ref(0)
// 折叠数量
const foldNum = ref(0)
// 展开数量
const unFoldNum = ref(0)

const tableHeight = ref(600)

const addPassCommToCache = (value) => {
  // 定义存储键
  const storageKey = 'passCommHistory';

  // 获取现有的历史记录
  let history = JSON.parse(localStorage.getItem(storageKey)) || [];

  // 检查是否已经存在相同的记录
  if (!history.includes(value)) {
    // 将新的过单意见添加到历史记录中
    history.push(value);

    // 限制历史记录的数量（例如，最多保存20条记录）
    if (history.length > 20) {
      history = history.slice(-10);
    }

    // 保存更新后的历史记录到 localStorage
    localStorage.setItem(storageKey, JSON.stringify(history));
  }
};

const querySearch = (queryString, cb) => {
  // 定义存储键
  const storageKey = 'passCommHistory';

  // 获取现有的历史记录
  let history = JSON.parse(localStorage.getItem(storageKey)) || [];

  try {
    if (queryString && typeof queryString === 'string') {
      // 过滤历史记录以匹配查询字符串
      const results = history.filter(item => {
        return item && typeof item === 'string' && item.toLowerCase().includes(queryString.toLowerCase());
      });
      // 调用回调函数返回结果
      cb(results.map(item => ({ value: item })));
    } else {
      // 如果 queryString 为空或 undefined，直接返回所有历史记录
      cb(history.map(item => ({ value: item })));
    }
  } catch (error) {
    // 处理错误情况，返回空数组
    cb([]);
  }
};


const gridOptions2 = reactive({
  border: true,
  stripe: false,
  showFooter: true,
  height: tableHeight,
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
    isHover: true
    // isCurrent: true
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
      { code: 'add', name: '批量填写' }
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
        disabled: isFromPoolBoolean
      },
      {
        code: 'reboot',
        name: '重置',
        icon: 'vxe-icon-warning-triangle',
        type: 'text',
        tooltip: true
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
  editConfig: {
    trigger: 'click',
    mode: 'row',
    showStatus: true
  },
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
  },
  rowStyle: (row) => {
    if (row.row.checkResult === 1 && row.row.isPass === 1) {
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
    }
  },
  columns: [
    { type: 'checkbox', width: 70, fixed: 'left' },
    { type: 'seq', width: 60, fixed: 'left' },
    {
      field: 'checkResult',
      sortable: true,
      title: '校验结果',
      width: 100,
      fixed: 'left',
      slots: { default: 'checkResultDefault' }
    },
    {
      field: 'checkProject',
      sortable: true,
      align: 'left',
      title: '项目',
      width: 250
    },
    {
      title: '校验点',
      sortable: true,
      align: 'left',
      field: 'checkPoint',
      width: 300,
      filterRender: { name: 'input' },
      slots: {
        default: 'checkProjectDefault'
      }
    },
    {
      field: 'errMsg',
      sortable: true,
      align: 'left',
      width: 300,
      title: '报错内容'
    },
    {
      field: 'isPass',
      sortable: true,
      title: '操作',
      width: 100,
      slots: { default: 'isPassDefault' }
    },
    {
      field: 'passComm',
      sortable: true,
      title: '过单意见',
      editRender: {},
      width: 300,
      slots: { edit: 'passCommEdit' }
    },
    {
      field: 'backBigType',
      sortable: true,
      title: '退单大类',
      editRender: {},
      width: 300,
      slots: { edit: 'backBigTypeEdit' }
    },
    {
      field: 'backSmallType',
      sortable: true,
      title: '退单小类',
      editRender: {},
      width: 300,
      slots: { edit: 'backSmallTypeEdit' }
    },
    {
      field: 'backComm',
      sortable: true,
      title: '退单意见',
      editRender: {},
      width: 300,
      slots: { edit: 'backCommEdit' }
    },
    {
      field: 'busStanComm',
      sortable: true,
      title: '业务规范意见',
      editRender: {},
      width: 300,
      slots: { edit: 'busStanCommEdit' }
    }
  ],
  columns_data: []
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
    selectsData.value = params.records.map((item) => item.id)
  },
  checkboxAll(params) {
    selectsData.value = params.records.map((item) => item.id)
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

  toolbarButtonClick({ code }) {
    const $grid = xGrid2.value
    if ($grid) {
      if (code == 'add') {
        if (selectsData.value.length == 0) {
          alert('请选择数据')
          return
        }
        showEditPopup.value = true
        formRef.value.isPass = null
        formRef.value.passComm = ''
        formRef.value.backBigType = ''
        formRef.value.backSmallType = ''
        formRef.value.backComm = ''
        formRef.value.busStanComm = ''
        console.log('添加')
      }
    }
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
        case 'reboot': {
          localStorage.removeItem('isSubOpened')
          localStorage.removeItem('rowData')
          break
        }
      }
    }
  }
}

const getCurrentFoldNum = () => {
  getFoldNum(myDocumemtId.value, pushTimes.value).then((res) => {
    foldNum.value = res.data[0]
    unFoldNum.value = res.data[1]
    currentFoldNum.value = unFoldNum.value
  })
}

const onClickFold = () => {
  const $grid = xGrid2.value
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
          foldButtonIcon.value = isAllQuery.value === true ? 'ZoomOut' : 'ZoomIn'
          currentFoldNum.value = isAllQuery.value === true ? foldNum.value : unFoldNum.value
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

function meanNum(list, field) {
  let count = 0
  list.forEach((item) => {
    count += Number(item[field])
  })
  return count / list.length
}

function sumNum(list, field) {
  let count = 0
  list.forEach((item) => {
    count += Number(item[field])
  })
  return count
}

// 底部行
function footerMethod({ columns, data }) {
  return [
    columns.map((column, columnIndex) => {
      if (columnIndex === 0) {
        return '平均'
      }
      if (['age', 'sex'].includes(column.property)) {
        return meanNum(data, column.property)
      }
      return null
    }),
    columns.map((column, columnIndex) => {
      if (columnIndex === 0) {
        return '和值'
      }
      if (['age', 'sex'].includes(column.property)) {
        return sumNum(data, column.property)
      }
      return null
    })
  ]
}

// 列拖拽设置
function columnDrop2() {
  nextTick(() => {
    const $table = proxy.$refs.xGrid2
    // console.log('$table', $table.$el)
    sortable2.value = Sortable.create(
      $table.$el.querySelector('.body--wrapper>.vxe-table--header .vxe-header--row'),
      {
        handle: '.vxe-header--column',
        onEnd: ({ item, newIndex, oldIndex }) => {
          const { fullColumn, tableColumn } = $table.getTableColumn() // 获取当前表格的列,全量表头列和当前渲染中的表头列
          const targetThElem = item
          const wrapperElem = targetThElem.parentNode
          // console.log('wrapperElem', wrapperElem)
          const newColumn = fullColumn[newIndex] // newComn是目标的位置
          if (newColumn.fixed != undefined) {
            // console.log('错误的移动')
            const oldThElem = wrapperElem.children[oldIndex]
            if (newIndex > oldIndex) {
              wrapperElem.insertBefore(targetThElem, oldThElem)
            } else {
              wrapperElem.insertBefore(
                targetThElem,
                oldThElem ? oldThElem.nextElementSibling : oldThElem
              )
            }
            VXETable.modal.message({
              content: '固定列不允许拖动，即将还原操作！',
              status: 'error'
            })
            return
          }
          // 获取列索引 columnIndex > fullColumn
          const oldColumnIndex = $table.getColumnIndex(tableColumn[oldIndex])
          const newColumnIndex = $table.getColumnIndex(tableColumn[newIndex])
          // 移动到目标列
          const currRow = fullColumn.splice(oldColumnIndex, 1)[0]
          fullColumn.splice(newColumnIndex, 0, currRow)
          $table.loadColumn(fullColumn) // 列重载
          // 存到需要展示的地方
          gridOptions2.columns_data = []
          for (let j = 0; j < fullColumn.length; j++) {
            // 每次拖拽后保存的值和顺序
            if (fullColumn[j].visible) {
              // console.log(fullColumn[j].field)
              const obj = { field: '', title: '', fixed: '', showOverflow: '' }
              obj.field = fullColumn[j].field
              obj.title = fullColumn[j].title
              obj.fixed = fullColumn[j].fixed
              obj.showOverflow = fullColumn[j].showOverflow
              gridOptions2.columns_data.push(obj)
            }
          }
        }
      }
    )
  })
}

// 获取数据List
function getList() {
  return new Promise((resolve) => {
    loading3.value = true
    // gridOptions2.loading = true
    queryParams.value.documentId = myDocumemtId.value
    queryParams.value.pushTimes = pushTimes.value
    listResultExpenselineCheckpoint(queryParams.value, isAllQuery.value).then((response) => {
      const list = response.rows
      console.log(list.value)
      total.value = response.total
      // gridOptions2.loading = false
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
    headerInfo.applicantLevel = res.data.applicantLevel
    headerInfo.createByContact = res.data.createByContact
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

// 过单操作
function onPassDocument(row) {
  const $grid = xGrid2.value
  // isPass设置为1
  row.isPass = 1
  row.backBigType = ''
  row.approvalOpinionCode=''
  row.backSmallType = ''
  row.backComm = ''
}

// 退单操作
function onBackDocument(row) {
  const $grid = xGrid2.value
  // isPass设置为0
  row.isPass = 0
  row.approvalOpinionCode=''
  row.passComm = ''
  row.busStanComm = ''
}

function onPassDocumentRef(formRef) {
  const $grid = xGrid2.value
  // isPass设置为1
  formRef.isPass = 0
  formRef.backBigType = ''
  formRef.backSmallType = ''
  formRef.backComm = ''
}

// 退单操作
function onBackDocumentRef(formRef) {
  const $grid = xGrid2.value
  // isPass设置为0
  formRef.isPass = 1
  formRef.passComm = ''
  formRef.busStanComm = ''
}
// 批量保存数据 (不校验)
function saveBatchNoCheck(isShow) {
  return new Promise(function (resolve, reject) {
    const $grid = xGrid2.value
    const tableDataList = $grid.getTableData().tableData
    // console.log(tableDataList)
    updateResultExpenselineCheckpointBatchTemp(tableDataList)
      .then(() => {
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
      .catch((error) => {
        // 清除提交按钮的loading
        loading3.value = false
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

function commitCheckPoint() {
    const startSeconds = new Date().getTime();
    loading3.value = true;
    const $grid = xGrid2.value;
    const allList = $grid.getTableData().tableData;

    // 创建一个包含所有 getBackBigType 请求的 Promise 数组
    const backBigTypePromises = [];

    allList.forEach(row => {
        if (row.passComm) {
            addPassCommToCache(row.passComm);
        }
        if (row.backComm) {
            addPassCommToCache(row.backComm);
        }
        if (row.busStanComm) {
            addPassCommToCache(row.busStanComm);
        }

        // 增加条件判断，只有 row.backBigType 存在时才进行 getBackBigType 请求
        if (row.backBigType) {
            const promise = getBackBigType({ backBigType: row.backBigType, backSmallType: row.backSmallType })
                    .then((response) => {
                        if (!response ||!response.data ||!response.data.approvalOpinionCode) {
                            const errorMessage = `获取审批意见代码失败，请重新选择退单大小类！错误退单大类：${row.backBigType}，退单小类：${row.backSmallType}`;
                            throw new Error(errorMessage);
                            VXETable.modal.message({ content: errorMessage, status: 'error' });
                        }
                        row.approvalOpinionCode = response.data.approvalOpinionCode;
                    });
            backBigTypePromises.push(promise);
        }
    });

    // 等待所有 getBackBigType 请求完成
    Promise.all(backBigTypePromises)
            .then(() => {
                // 前端不做校验，校验给后端做
                saveBatchNoCheck(false).then((response) => {
                    // 保存成功
                    if (response) {
                        setTimeout(() => {
                            proxy.$modal.loading('系统提交中...');
                            // 表格中所有数据交给后端处理
                            commitAuditResult(allList, myDocumemtId.value, pushTimes.value)
                                    .then((response) => {
                                        if (response.code === 200) {
                                            VXETable.modal.message({ content: response.msg, status:'success' });
                                        } else {
                                            VXETable.modal.confirm({ content: response.msg, status: 'error' });
                                        }
                                        // 清除提交按钮的 loading
                                        loading3.value = false;
                                        proxy.$modal.closeLoading();
                                        handleCloseTab();
                                    })
                                    .catch((error) => {
                                        // 清除提交按钮的 loading
                                        loading3.value = false;
                                        proxy.$modal.closeLoading();
                                        console.log(error);
                                        VXETable.modal.confirm({ content: error.message, status: 'error' });
                                    });
                        }, 100);
                    }
                    // 保存失败
                    else {
                        loading3.value = false;
                        proxy.$modal.closeLoading();
                    }
                    const endSeconds = new Date().getTime();
                    // console.log(`花费的时间(ms)：${endSeconds - startSeconds}`);
                });
            })
            .catch((error) => {
                // 清除提交按钮的 loading
                loading3.value = false;
                console.log(error);
                VXETable.modal.confirm({ content: error.message, status: 'error' });
            });
}

// 提交审核结果至EPM
function commitCheckPointToEpm() {
  commitAuditResultToEpm().then((response) => {})
}

// 点击”暂存“按钮
function onSaveButton() {
  const $grid = xGrid2.value
  const tableDataList = $grid.getTableData().tableData
  tableDataList.forEach(row => {
    if (row.passComm) {
      addPassCommToCache(row.passComm)
    }
    if (row.backComm) {
      addPassCommToCache(row.backComm)
    }
    if (row.busStanComm) {
      addPassCommToCache(row.busStanComm)
    }
  })
  saveBatchNoCheck(true)
  $grid.clearAll()
}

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

// 退单大类选择改变后，清空退单小类和退单意见
function clearBackSmallComm(row) {
  // console.log(row)
  row.backSmallType = null
  row.backComm = null
  // 下拉选择框清空
  filterBackList1.value = []
  backList_2.value = []
}

function clearBackSmallCommRef(formRef) {
  // console.log(row)
  formRef.backSmallType = null
  formRef.backComm = null
  // 下拉选择框清空
  filterBackList1.value = []
  backList_2.value = []
}

// 退单小类选择改变后，清空退单意见
function clearBackComm(row) {
  row.backComm = null
  // 下拉选择框清空
  backList_2.value = []
}

// 选择退单大类
const backList_1 = ref([]) // 退单小类级联
const filterBackList1 = ref([])
function onBackBigTypeChange(backBigType) {
  // console.log('退单小类级联触发')
  if (backBigType) {
    backList_1.value = []
    backList.value.forEach((item) => {
      if (XEUtils.isEqual(item.approvalOpinionClass, backBigType)) {
        backList_1.value.push(item)
      }
    })
    filterBackList1.value = uniqueArrayByProperty(backList_1.value, 'approvalOpinionSubclass')
  }
}

const backList_2 = ref([]) // 退单意见级联
function onBackSmallTypeChange(backBigType, backSmallType) {
  console.log(backBigType, backSmallType)
  // console.log('退单意见级联触发')
  if (backBigType && backSmallType) {
    backList_2.value = []
    backList.value.forEach((item) => {
      if (
        XEUtils.isEqual(item.approvalOpinionClass, backBigType) &&
        XEUtils.isEqual(item.approvalOpinionSubclass, backSmallType)
      ) {
        backList_2.value.push(item)
        console.log(backList_2.value)
      }
    })
  }
}

const resultOcrStore = useResultOcrStore()
const updateSharedData = () => {
  try {
    localStorage.setItem('data', JSON.stringify({ id: 1, name: 'kris3' }))
  } catch (e) {
    localStorage.clear()
  }
}

// 处理单据开始时间
function handleSetStartTime() {
  setStartTime(myDocumemtId.value, pushTimes.value).then((response) => {})
}

// 处理二级审核界面
function handleToSubAudit(row) {
  const dataToEncrypt = {
    documentId: row.documentId,
    itemNo: row.itemNo,
    pushTimes: pushTimes.value,
    checkpointId: row.id,
    isFromPool: isFromPool.value
  }
  const encryptedData = encryptData(dataToEncrypt)
  const url = `/work/audit-ocr/index?encryptedData=${encryptedData}`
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
    window.open(url, '_blank')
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

// 表格高度动态变化
const calculateFirstSectionHeight = () => {
  // 获取当前窗口的高度
  const windowHeight = window.innerHeight
  // 偏移量，即需要减去的像素值
  const offset = 320
  // 转换为字符串，并添加单位 'px'，将
  tableHeight.value = `${windowHeight - offset}px`
  // 打印高度
  // console.log(tableHeight.value);
}

onMounted(() => {
  // 调用 calculateFirstSectionHeight 函数来计算并更新第一部分的 高
  calculateFirstSectionHeight()
  // 使用 window.addEventListener 监听窗口大小变化事件，在窗口大小发生变化时自动重新计算和更新第一部分的高度。
  window.addEventListener('resize', calculateFirstSectionHeight)
})

onBeforeUnmount(() => {
  // 取消监听窗口大小变化事件，以避免出现内存泄漏。
  window.removeEventListener('resize', calculateFirstSectionHeight)
})

onMounted(() => {
  // 接收路由参数
  myDocumemtId.value = route.params && route.params.documentId
  isFromPool.value = route.params && route.params.isFromPool
  pushTimes.value = route.params && route.params.pushTimes
  // 如果是从任务池跳转过来的，默认用全量查询
  if (isFromPool.value === '1') {
    isAllQuery.value = true
    isFromPoolBoolean.value = true
  }
  setTaiTou()

  // 获取展开折叠数量
  getCurrentFoldNum()

  // 初始化列拖拽
  columnDrop2()

  // 初始化下拉列表
  initPassBackDrop()

  // 设置单据开始时间
  handleSetStartTime()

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

.first-field,
.second-field,
.sixth-field {
  width: 100%;
}

.grouped-fields {
  display: flex;
  width: 100%;
}

.grouped-fields > * {
  flex: 1;
}

table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
}
th,
td {
  border: 1.5px solid #ebeef5;
  padding: 8px;
  text-align: center;
}
.header {
  background-color: #f5f7fa;
  font-weight: bold;
  width: 120px;
}
.value {
  background-color: #ffffff;
}
</style>
