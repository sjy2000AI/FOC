<template>
  <div class="app-container">
    <!-- 抽检单据号 & 业务单据号 -->
    <el-row :gutter="20" class="mb-4">
      <el-col :span="8">
        <el-form-item label="抽检单据号：" prop="samplingTaskNo">
          <el-input v-model="qualitySamplingInfo.samplingTaskNo" disabled />
        </el-form-item>
      </el-col>
      <el-col :span="8">
        <el-form-item label="业务单据号：" prop="documentNumber">
          <el-input v-model="qualitySamplingInfo.documentNumber" disabled />
        </el-form-item>
      </el-col>
    </el-row>

    <el-form :model="qualitySamplingInfo" :rules="formRules" ref="infoFormRef">
      <!-- 是否瑕疵 / 是否质量事故 / 涉及金额 -->
      <el-row :gutter="20" class="mb-4">
        <el-col :span="8">
          <el-form-item label="是否瑕疵：" prop="isXcFlag">
            <el-select
              v-model="qualitySamplingInfo.isXcFlag"
              placeholder="请选择"
              style="width: 90%"
              :disabled="onlyRead"
            >
              <el-option label="是" value="1" />
              <el-option label="否" value="0" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8" v-if="qualitySamplingInfo.isXcFlag === '1'">
          <el-form-item label="是否质量事故：" prop="isQualityAccident">
            <el-select
              v-model="qualitySamplingInfo.isQualityAccident"
              placeholder="请选择"
              clearable
              :disabled="onlyRead"
            >
              <el-option label="是" value="1" />
              <el-option label="否" value="0" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col
          :span="8"
          v-if="
            qualitySamplingInfo.isQualityAccident === '1' && qualitySamplingInfo.isXcFlag === '1'
          "
        >
          <el-form-item label="质量事故涉及金额：" prop="involvedAmount">
            <el-input-number
              v-model="qualitySamplingInfo.involvedAmount"
              :precision="2"
              :step="1"
              :disabled="onlyRead"
            />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>

    <!-- 动态瑕疵表单 -->
    <el-form
      v-if="qualitySamplingInfo.isXcFlag === '1'"
      :model="dynamicForm"
      :rules="dynamicRules"
      ref="flawFormRef"
    >
      <!-- 动态渲染多组校验点 -->
      <div
        v-for="(group, index) in qualitySamplingFlawList"
        :key="index"
        class="check-point-group"
        :class="{ selected: selectedCardIndex === index }"
        @click="selectCard(index)"
      >
        <el-card shadow="hover" class="mb-4">
          <el-row :gutter="20">
            <!-- 费用小类 -->
            <el-col :span="8">
              <el-form-item
                label="费用小类："
                :prop="`qualitySamplingFlawList[${index}].costClass`"
              >
                <el-select
                  v-model="group.costClass"
                  placeholder="请选择"
                  @change="handleCostClassChange(index)"
                  clearable
                  style="width: 100%"
                  multiple
                  :disabled="onlyRead"
                >
                  <el-option
                    v-for="item in costClassOptions"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                  />
                </el-select>
              </el-form-item>
            </el-col>

            <!-- 校验点 -->
            <el-col :span="8">
              <el-form-item label="校验点：" :prop="`qualitySamplingFlawList[${index}].checkPoint`">
                <el-select
                  v-model="group.checkPoint"
                  placeholder="请选择"
                  multiple
                  clearable
                  style="width: 100%"
                >
                  <el-option
                    v-for="item in checkPointOptions"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                    :disabled="onlyRead"
                  />
                </el-select>
              </el-form-item>
            </el-col>

            <!-- 轮次 -->
            <el-col :span="8">
              <el-form-item
                label="轮次："
                :prop="`qualitySamplingFlawList[${index}].flawPushTimes`"
              >
                <el-select
                  v-model="group.flawPushTimes"
                  placeholder="请选择轮次"
                  clearable
                  style="width: 100%"
                  @change="handleFlawPushTimesChange($event, group, index)"
                  :disabled="onlyRead"
                >
                  <el-option
                    v-for="batch in flawPushTimesList"
                    :key="batch.value"
                    :label="batch.label"
                    :value="batch.value"
                  />
                </el-select>
              </el-form-item>
            </el-col>

            <!-- 瑕疵责任节点 -->
            <el-col :span="8">
              <el-form-item
                label="瑕疵责任节点："
                :prop="`qualitySamplingFlawList[${index}].xcNodeDesc`"
              >
                <el-select
                  v-model="group.xcNodeDesc"
                  placeholder="请选择"
                  multiple
                  clearable
                  style="width: 100%"
                >
                  <el-option
                    v-for="batch in group.xcNodeDescOptions"
                    :key="batch.value"
                    :label="batch.label"
                    :value="batch.value"
                    :disabled="onlyRead"
                  />
                </el-select>
              </el-form-item>
            </el-col>

            <!-- 问题类型 -->
            <el-col :span="8">
              <el-form-item
                label="问题类型："
                :prop="`qualitySamplingFlawList[${index}].issueType`"
              >
                <el-select
                  v-model="group.issueType"
                  placeholder="请选择"
                  multiple
                  clearable
                  style="width: 100%"
                  @change="handleIssueTypeChange(index)"
                  :disabled="onlyRead"
                >
                  <el-option
                    v-for="dict in quality_sampling_issuetype"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.value"
                  />
                </el-select>
              </el-form-item>
            </el-col>

            <!-- 问题描述 -->
            <el-col :span="16">
              <el-form-item
                label="问题描述："
                :prop="`qualitySamplingFlawList[${index}].issueDesc`"
              >
                <el-input
                  v-model="group.issueDesc"
                  type="textarea"
                  :rows="3"
                  placeholder="请输入问题描述"
                  :disabled="onlyRead"
                />
              </el-form-item>
            </el-col>
          </el-row>

          <!-- 删除按钮（可选） -->
          <el-row v-if="qualitySamplingFlawList.length > 1" justify="end">
            <el-button type="danger" icon="Minus" @click="removeItem(index)" :disabled="onlyRead">
              删除本组
            </el-button>
          </el-row>
        </el-card>
      </div>

      <!-- 添加校验点按钮 -->
      <el-row class="mb-4">
        <el-col :span="24">
          <el-button type="primary" icon="Plus" @click="addItem" :disabled="onlyRead">
            添加瑕疵责任节点
          </el-button>
        </el-col>
      </el-row>
    </el-form>

    <!-- 我的建议模块 -->
    <div class="suggestion-section">
      <div class="section-header">
        <vxe-button
          status="primary"
          class="suggestion-btn"
          @click="addSuggestion"
          :disabled="onlyRead"
          >我的建议</vxe-button
        >
      </div>
      <vxe-table
        border
        round
        show-overflow
        align="center"
        :data="improveSuggestions"
        style="margin-top: 16px; width: 100%"
        ref="tableRef"
        @checkbox-change="checkboxChange"
        @checkbox-all="selectAllCheckboxChange"
        :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
        :column-config="{ resizable: true, isHover: true }"
        :row-config="{ isCurrent: true }"
        :scroll-y="{ enabled: true }"
        :disabled="true"
        :loading="suggestListLoading"
      >
        <vxe-column type="checkbox" min-width="4%"></vxe-column>
        <vxe-column type="seq" min-width="4%"></vxe-column>
        <vxe-column title="改善建议单号" field="suggestionNumber" min-width="16%">
          <template #default="{ row }">
            <el-button type="text" @click="handleUpdate(row)">
              {{ row.suggestionNumber }}
            </el-button>
          </template>
        </vxe-column>
        <vxe-column title="建议类型" field="proposalType" min-width="12%"></vxe-column>
        <vxe-column title="发起人" field="applicant" min-width="12%"></vxe-column>
        <vxe-column title="发起时间" field="proposalDate" min-width="20%"></vxe-column>
        <vxe-column title="评估结果" field="billFlag" min-width="12%">
          <template #default="{ row }">
            <dict-tag :options="suggest_bill" :value="row.billFlag" />
          </template>
        </vxe-column>
        <vxe-column title="JIRA单号" field="jiraNo" min-width="16%"> </vxe-column>
      </vxe-table>
    </div>
  </div>

  <!-- 底部按钮区域 -->
  <div class="table-bottom-button">
    <vxe-button
      status="warning"
      @click="saveDraft"
      v-hasPermi="['work:qualitySamplingFlaw:saveDraft']"
      v-if="!onlyRead"
      >暂存</vxe-button
    >
    <vxe-button
      status="primary"
      @click="submit"
      v-hasPermi="['work:qualitySamplingFlaw:submit']"
      v-if="!onlyRead"
    >
      提交
    </vxe-button>
    <vxe-button status="default" @click="cancel" v-hasPermi="['work:qualitySamplingFlaw:cancel']">
      取消
    </vxe-button>
  </div>

  <!-- 全局加载遮罩 -->
  <div v-if="globalLoading" class="global-loading-overlay">
    <div class="loading-container">
      <div class="loading-spinner">
        <div class="spinner-ring"></div>
        <div class="spinner-ring"></div>
        <div class="spinner-ring"></div>
        <div class="spinner-ring"></div>
      </div>
      <div class="loading-text">数据提交中，请稍候...</div>
    </div>
  </div>
</template>

<script setup name="QualitySamplingInfo">
import {
  listQualitySamplingInfo,
  getQualitySamplingInfo,
  delQualitySamplingInfo,
  addQualitySamplingInfo,
  updateQualitySamplingInfo,
  saveQuaSamFlawDraft,
  getflawPushTimes,
  getDropdownData,
  submitQuaSamFlaw
} from '@/api/work/qualitySamplingInfo'
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'

import {
  getCurrentInstance,
  nextTick,
  onMounted,
  onBeforeUnmount,
  reactive,
  ref,
  toRefs,
  watch
} from 'vue'
import { getToken } from '@//utils/auth'
import { useRoute, useRouter } from 'vue-router'
import { listMyapplyFlaw, listMyapplyQua } from '@//api/work/myapply'
import { listQualitySamplingFlaw } from '@//api/work/qualitySamplingFlaw'
import { getFlawNodeOptions } from '@//api/work/PerformanceImproveInfo'

const { proxy } = getCurrentInstance()
const tableRef = ref()
const infoFormRef = ref()
const flawFormRef = ref()
const toolbarRef = ref()
const router = useRouter()

// 主表单数据
const qualitySamplingInfo = ref({
  id: null,
  taskNo: null,
  samplingTaskNo: null,
  userCode: null,
  userName: null,
  documentNumber: null,
  documentType: null,
  businessTypeDesc: null,
  costTypeDesc: null,
  totalAmount: null,
  ownerFlag: null,
  documentRisk: null,
  focArrTime: null,
  approveTime: null,
  taskCompletionDate: null,
  businessDocumentStatus: null,
  billFlag: null,
  isDefectFound: null,
  isDefectComfirmed: null,
  isSamplerDefect: null,
  isXcFlag: null,
  isQualityAccident: null,
  involvedAmount: null,
  createBy: null,
  createTime: null,
  updateBy: null,
  updateTime: null,
  remark: null,
  version: null,
  isDeleted: null
})

// 动态表单相关
const qualitySamplingFlawList = ref([])
const dynamicForm = ref({
  qualitySamplingFlawList: qualitySamplingFlawList.value
})
const dynamicRules = ref({})

// 其他响应式数据
const loading = ref(true)
const showSearch = ref(false)
const single = ref(true)
const multiple = ref(true)
const route = useRoute()
const selectedCardIndex = ref(-1)
const mySamplingTaskNo = ref(route.params.samplingTaskNo || '')
// 解密函数
const decryptOnlyRead = (encryptedValue, taskId) => {
  try {
    // Base64解码
    const decoded = atob(encryptedValue)
    const salt = 'FSSC_QUALITY_SAMPLING_2026'
    const prefix = `${taskId}_${salt}_`

    // 验证格式并提取值
    if (decoded.startsWith(prefix)) {
      const value = decoded.substring(prefix.length)
      return value === 'true'
    }
    return false
  } catch (error) {
    console.warn('解密失败:', error)
    return false
  }
}
const onlyRead = ref(false)
if (route.query.onlyRead) {
  onlyRead.value = decryptOnlyRead(route.query.onlyRead, mySamplingTaskNo.value)
}
const { quality_sampling_issuetype, evaluator_result, suggest_bill } = proxy.useDict(
  'quality_sampling_issuetype',
  'evaluator_result',
  'suggest_bill'
)
const flawPushTimesList = ref([])
const tableHeight = ref(500)
const globalLoading = ref(false)
// 全局费用小类选项和校验点选项
const costClassOptions = ref([])
const checkPointOptions = ref([])
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    samplingTaskNo: null,
    documentNumber: null,
    documentType: null,
    businessTypeDesc: null,
    costTypeDesc: null,
    totalAmount: null,
    ownerFlag: null,
    documentRisk: null,
    approveTime: null,
    taskCompletionDate: null,
    businessDocumentStatus: null,
    billFlag: null,
    createTime: null,
    remark: null
  },
  formRules: {
    isXcFlag: [{ required: true, message: '请选择是否瑕疵', trigger: 'change' }],
    isQualityAccident: [],
    involvedAmount: [
      {
        trigger: ['change', 'blur'],
        validator: async (rule, value, callback) => {
          // 1. 空值不校验（非必填）
          if (value === null || value === undefined || value === '') {
            callback()
            return
          }
          // 3. 校验金额≤单据金额（totalAmount）
          const { totalAmount } = qualitySamplingInfo.value
          if (totalAmount === null || totalAmount === undefined) {
            callback(new Error('单据金额未加载，无法校验'))
            return
          }
          if (value > totalAmount) {
            callback(new Error(`质量事故涉及金额不能超过单据金额（${totalAmount}）`))
            return
          }
          // 4. 校验通过
          callback()
        }
      }
    ]
  }
})
const { queryParams, form, formRules } = toRefs(data)

// 初始化表格工具栏关联
nextTick(() => {
  const $table = tableRef.value
  const $toolbar = toolbarRef.value
  if ($table && $toolbar) {
    $table.connect($toolbar)
  }
})

// 获取批次列表的方法
async function fetchFlawPushTimes(documentNumber) {
  try {
    const response = await getflawPushTimes(documentNumber)
    flawPushTimesList.value = response.data || []
  } catch (error) {
    console.error('获取批次列表失败:', error)
  }
}

// 获取费用小类/校验点下拉数据
async function fetchDropdownData(documentNumber) {
  try {
    const response = await getDropdownData(documentNumber)

    if (response.data) {
      // 将费用小类和校验点数据存储到全局的 costClassOptions 中
      costClassOptions.value = response.data.costTypeList
      checkPointOptions.value = response.data.checkpointList
    }
  } catch (error) {
    console.error('获取下拉数据失败:', error)
    await VXETable.modal.message({ content: '获取下拉数据失败', status: 'error' })
  }
}

// 费用小类变更校验处理
function handleCostClassChange(index) {
  nextTick(async () => {
    if (flawFormRef.value) {
      flawFormRef.value.clearValidate(`qualitySamplingFlawList[${index}].costClass`)
      await flawFormRef.value.validateField(`qualitySamplingFlawList[${index}].costClass`)
    }
  })
}

// 轮次选择change事件处理方法
async function handleFlawPushTimesChange(value, group, index) {
  try {
    // 如果清空了轮次选择，则清空对应的瑕疵责任节点
    if (!value) {
      group.xcNodeDesc = []
      return
    }

    // 获取业务单据号
    const { documentNumber } = qualitySamplingInfo.value

    if (!documentNumber) {
      await VXETable.modal.message({ content: '业务单据号未获取到', status: 'warning' })
      return
    }

    const response = await getFlawNodeOptions(value, documentNumber)

    if (response.data && Array.isArray(response.data)) {
      // 更新当前组的瑕疵责任节点选项
      group.xcNodeDescOptions = response.data.map((item) => ({
        label: item.label || item,
        value: item.value || item
      }))

      // 如果之前已选择的节点不在新选项中，则清空选择
      if (Array.isArray(group.xcNodeDesc)) {
        const validOptions = group.xcNodeDescOptions.map((opt) => opt.value)
        group.xcNodeDesc = group.xcNodeDesc.filter((selected) => validOptions.includes(selected))
      }
    } else {
      // 如果没有返回数据，使用默认选项
      group.xcNodeDescOptions = [{ label: '暂无，请先选择轮次', value: '暂无' }]
    }

    // 触发表单校验更新
    nextTick(async () => {
      if (flawFormRef.value) {
        flawFormRef.value.clearValidate(`qualitySamplingFlawList[${index}].xcNodeDesc`)
      }
    })
  } catch (error) {
    // 出错时使用默认选项
    group.xcNodeDescOptions = [{ label: '暂无，请先选择轮次', value: '暂无' }]
  }
}

// 表格选中事件
const checkedRows = ref([])
function resetSingleMultiple() {
  single.value = true
  multiple.value = true
}

// 查询列表
function getList() {
  queryParams.value.samplingTaskNo = mySamplingTaskNo.value
  if (!onlyRead.value) {
    queryParams.value.billFlag = '4'
  }
  loading.value = true
  resetSingleMultiple()
  listQualitySamplingInfo(queryParams.value).then((response) => {
    qualitySamplingInfo.value = response.rows[0]
    fetchDropdownData(response.rows[0].documentNumber)
    getImproveSuggestionsList(response.rows[0].samplingTaskNo)
    loading.value = false
  })
}

/**
 * 为指定索引的瑕疵组生成完整校验规则
 * @param {number} index 瑕疵组索引
 * @param {object} group 瑕疵组数据
 */
function generateFlawRules(index, group) {
  // 1. 费用小类必填规则
  dynamicRules.value[`qualitySamplingFlawList[${index}].costClass`] = [
    {
      required: true,
      message: '请选择费用小类',
      trigger: 'change',
      validator: (rule, value, callback) => {
        if (value === '' || value === null || value === undefined) {
          callback(new Error('请选择费用小类'))
        } else {
          callback()
        }
      }
    }
  ]

  // 2. 问题类型必填规则
  dynamicRules.value[`qualitySamplingFlawList[${index}].issueType`] = [
    {
      required: true,
      message: '请选择问题类型',
      trigger: 'change',
      validator: (rule, value, callback) => {
        if (!Array.isArray(value) || value.length === 0) {
          callback(new Error('请选择问题类型'))
        } else {
          callback()
        }
      }
    }
  ]

  // 3. 问题描述必填规则
  dynamicRules.value[`qualitySamplingFlawList[${index}].issueDesc`] = [
    {
      required: true,
      message: '请输入问题描述',
      trigger: 'blur',
      validator: (rule, value, callback) => {
        const trimValue = (value || '').trim()
        if (trimValue === '') {
          callback(new Error('请输入问题描述'))
        } else {
          callback()
        }
      }
    }
  ]

  // 4. 「执行问题」联动规则（轮次/瑕疵责任节点）
  const isExecIssue = Array.isArray(group.issueType) && group.issueType.includes('执行问题')
  // 轮次规则
  if (isExecIssue) {
    dynamicRules.value[`qualitySamplingFlawList[${index}].flawPushTimes`] = [
      {
        required: true,
        message: '请选择轮次',
        trigger: 'change',
        validator: async (rule, value, callback) => {
          if (value === null || value === undefined || value === '') {
            callback(new Error('请选择轮次'))
          } else {
            callback()
          }
        }
      }
    ]
  } else {
    dynamicRules.value[`qualitySamplingFlawList[${index}].flawPushTimes`] = []
  }
  // 瑕疵责任节点规则
  if (isExecIssue) {
    dynamicRules.value[`qualitySamplingFlawList[${index}].xcNodeDesc`] = [
      {
        required: true,
        message: '请选择瑕疵责任节点',
        trigger: 'change',
        validator: async (rule, value, callback) => {
          if (!Array.isArray(value) || value.length === 0) {
            callback(new Error('请选择瑕疵责任节点'))
          } else {
            callback()
          }
        }
      }
    ]
  } else {
    dynamicRules.value[`qualitySamplingFlawList[${index}].xcNodeDesc`] = []
  }
}

// 获取质量抽检瑕疵列表
async function getQualitySamplingFlawList() {
  try {
    const query = {
      samplingTaskNo: mySamplingTaskNo.value
    }
    const response = await listQualitySamplingFlaw(query)

    const rawData = response.rows || []

    // 将字符串形式的字段转换回数组
    qualitySamplingFlawList.value = rawData.map((item) => ({
      ...item,
      checkPoint:
        typeof item.checkPoint === 'string' && item.checkPoint
          ? item.checkPoint.split(';')
          : item.checkPoint,
      xcNodeDesc:
        typeof item.xcNodeDesc === 'string' && item.xcNodeDesc
          ? item.xcNodeDesc.split(';')
          : item.xcNodeDesc,
      issueType:
        typeof item.issueType === 'string' && item.issueType
          ? item.issueType.split(';')
          : item.issueType,
      costClass:
        typeof item.costClass === 'string' && item.costClass
          ? item.costClass.split(';')
          : item.costClass
    }))

    dynamicForm.value.qualitySamplingFlawList = qualitySamplingFlawList.value

    qualitySamplingFlawList.value.forEach((group, index) => {
      generateFlawRules(index, group)
    })
  } catch (error) {
    await VXETable.modal.message({ content: '获取瑕疵列表失败', status: 'error' })
  }
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    taskNo: null,
    samplingTaskNo: null,
    userCode: null,
    userName: null,
    documentNumber: null,
    documentType: null,
    businessTypeDesc: null,
    costTypeDesc: null,
    totalAmount: null,
    ownerFlag: null,
    documentRisk: null,
    focArrTime: null,
    approveTime: null,
    taskCompletionDate: null,
    businessDocumentStatus: null,
    billFlag: null,
    isDefectFound: null,
    isDefectComfirmed: null,
    isSamplerDefect: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    remark: null,
    version: null,
    isDeleted: null
  }
}

// 添加瑕疵项(带复制的)
// function addItem() {
//   let newItem = {
//     samplingTaskNo: null,
//     documentNumber: null,
//     costClass: undefined,
//     checkPoint: [],
//     flawPushTimes: null,
//     xcNodeDesc: [],
//     xcNodeDescOptions: [],
//     issueType: [],
//     issueDesc: '',
//     version: undefined,
//     checkPointOptions: [{ value: '', label: '请先选择轮次' }]
//   };
//
//   // 核心修复：增加空值判断，仅当索引有效且对应元素存在时才复制属性
//   if (selectedCardIndex.value !== -1 && qualitySamplingFlawList.value[selectedCardIndex.value]) {
//     const selectedItem = qualitySamplingFlawList.value[selectedCardIndex.value];
//     newItem = {
//       ...selectedItem,
//       id: undefined,
//       checkPoint: Array.isArray(selectedItem.checkPoint) ? [...selectedItem.checkPoint] : [], // 加固数组判断
//       xcNodeDesc: Array.isArray(selectedItem.xcNodeDesc) ? [...selectedItem.xcNodeDesc] : [],
//       issueType: Array.isArray(selectedItem.issueType) ? [...selectedItem.issueType] : []
//     };
//   }
//
//   const newIndex = qualitySamplingFlawList.value.length;
//   qualitySamplingFlawList.value.push(newItem);
//
//   dynamicForm.value.qualitySamplingFlawList = qualitySamplingFlawList.value;
//
//   // 复用通用函数
//   generateFlawRules(newIndex, newItem);
//
//   selectedCardIndex.value = -1;
// }

// 添加瑕疵项
function addItem() {
  const newItem = {
    samplingTaskNo: null,
    documentNumber: null,
    costClass: undefined,
    checkPoint: [],
    flawPushTimes: null,
    xcNodeDesc: [],
    xcNodeDescOptions: [],
    issueType: [],
    issueDesc: '',
    version: undefined,
    checkPointOptions: [{ value: '', label: '请先选择轮次' }]
  }

  const newIndex = qualitySamplingFlawList.value.length
  qualitySamplingFlawList.value.push(newItem)

  dynamicForm.value.qualitySamplingFlawList = qualitySamplingFlawList.value

  // 复用通用函数
  generateFlawRules(newIndex, newItem)

  selectedCardIndex.value = -1
}

// 删除瑕疵项
function removeItem(index) {
  // 如果删除的是当前选中的卡片，重置选中索引
  if (selectedCardIndex.value === index) {
    selectedCardIndex.value = -1
  }

  qualitySamplingFlawList.value.splice(index, 1)
  dynamicForm.value.qualitySamplingFlawList = qualitySamplingFlawList.value

  delete dynamicRules.value[`qualitySamplingFlawList[${index}].costClass`]
  delete dynamicRules.value[`qualitySamplingFlawList[${index}].issueType`]
  delete dynamicRules.value[`qualitySamplingFlawList[${index}].issueDesc`]
  delete dynamicRules.value[`qualitySamplingFlawList[${index}].flawPushTimes`]
  delete dynamicRules.value[`qualitySamplingFlawList[${index}].xcNodeDesc`]

  // ========== 重新生成剩余组的规则（复用通用函数） ==========
  qualitySamplingFlawList.value.forEach((group, newIndex) => {
    generateFlawRules(newIndex, group)
  })
}

// 获取我的建议
const improveSuggestions = ref([])
const suggestListLoading = ref(false) // 加载状态

// 获取我的建议列表数据
async function getImproveSuggestionsList(samplingTaskNo) {
  try {
    suggestListLoading.value = true
    // 固定参数：第一页，500条
    const params = {
      pageNum: 1, // 固定第一页
      pageSize: 500, // 固定500条
      samplingTaskNo
    }
    // 调用后端接口
    const response = await listMyapplyQua(params)
    improveSuggestions.value = response.rows || [] // 直接赋值所有数据
  } catch (error) {
    console.error('获取改善建议列表失败:', error)
    await VXETable.modal.message({
      content: `获取改善建议列表失败：${error.message || '网络错误'}`,
      status: 'error'
    })
    improveSuggestions.value = []
  } finally {
    suggestListLoading.value = false
  }
}

function addSuggestion() {
  const { documentNumber } = qualitySamplingInfo.value
  const { samplingTaskNo } = qualitySamplingInfo.value
  const quaId = '1'
  router.push({
    path: '/work/mysuggest/createApply',
    query: {
      origin: 'qualitySampling',
      documentNumber,
      samplingTaskNo,
      quaId
    }
  })
}

// 我的申请跳转
function handleUpdate(row) {
  reset()
  const currentUrl = window.location.href
  const suggestionNumber =
    row.suggestionNumber || checkedRows.value.map((item) => item.suggestionNumber)
  const evaluatorResult =
    row.evaluatorResult || checkedRows.value.map((item) => item.evaluatorResult)
  router.push({
    path: '/work/mysuggest/editApply',
    query: {
      suggestionNumber, // 建议单号参数
      evaluatorResult,
      currentUrl
    }
  })
}

// 核心：问题类型变更，动态更新轮次、瑕疵责任节点的必填规则
function handleIssueTypeChange(index) {
  nextTick(async () => {
    if (!flawFormRef.value) return
    const currentGroup = qualitySamplingFlawList.value[index]

    // 1. 确认「执行问题」匹配逻辑
    const isExecIssue =
      Array.isArray(currentGroup.issueType) && currentGroup.issueType.includes('执行问题')

    // 2. 强制清除旧校验状态
    flawFormRef.value.clearValidate([
      `qualitySamplingFlawList[${index}].flawPushTimes`,
      `qualitySamplingFlawList[${index}].xcNodeDesc`
    ])

    // 3. 轮次规则：用空数组替代delete，让表单感知规则变化
    if (isExecIssue) {
      dynamicRules.value[`qualitySamplingFlawList[${index}].flawPushTimes`] = [
        {
          required: true,
          message: '请选择轮次',
          trigger: 'change',
          // 新增：异步校验函数（避免同步校验的Promise异常）
          validator: async (rule, value, callback) => {
            if (value === null || value === undefined || value === '') {
              callback(new Error('请选择轮次'))
            } else {
              callback()
            }
          }
        }
      ]
    } else {
      dynamicRules.value[`qualitySamplingFlawList[${index}].flawPushTimes`] = [] // 清空规则，不校验
    }

    // 4. 瑕疵责任节点规则：用空数组替代delete
    if (isExecIssue) {
      dynamicRules.value[`qualitySamplingFlawList[${index}].xcNodeDesc`] = [
        {
          required: true,
          message: '请选择瑕疵责任节点',
          trigger: 'change',
          validator: async (rule, value, callback) => {
            if (!Array.isArray(value) || value.length === 0) {
              callback(new Error('请选择瑕疵责任节点'))
            } else {
              callback()
            }
          }
        }
      ]
    } else {
      dynamicRules.value[`qualitySamplingFlawList[${index}].xcNodeDesc`] = [] // 清空规则，不校验
    }

    // 5. 修复核心：捕获 validateField 的 Promise 异常
    try {
      await flawFormRef.value.validateField([
        `qualitySamplingFlawList[${index}].flawPushTimes`,
        `qualitySamplingFlawList[${index}].xcNodeDesc`
      ])
    } catch (error) {
      // 静默捕获校验失败的异常，不抛出到控制台
      console.log('校验提示已显示，异常已捕获:', error)
    }
  })
}

// 选择卡片
function selectCard(index) {
  selectedCardIndex.value = index
}

// 暂存方法
async function saveDraft() {
  try {
    // 显示加载中
    globalLoading.value = true
    // 校验主表单
    // const mainValid = await new Promise((resolve) => {
    //   infoFormRef.value.validate((valid) => resolve(valid));
    // });
    //
    // if (!mainValid) {
    //   globalLoading.value = false
    //   await VXETable.modal.message({ content: "必填项校验失败，请检查", status: 'error' });
    //   return;
    // }

    // 处理主表单数据，确保 null 值被正确转换
    const processedMainData = {
      ...qualitySamplingInfo.value,
      // 将 null 转换为空字符串，确保后端能正确接收
      isQualityAccident: qualitySamplingInfo.value.isQualityAccident ?? '',
      involvedAmount: qualitySamplingInfo.value.involvedAmount ?? 0
    }

    const draftData = {
      qualitySamplingInfo: processedMainData,
      qualitySamplingFlawList: []
    }
    console.log('draft', draftData)

    // 如果启用了瑕疵校验，则校验动态表单
    if (qualitySamplingInfo.value.isXcFlag === '1') {
      // 校验动态表单
      // await flawFormRef.value.validate();

      // 处理瑕疵列表数据
      const processedFlawList = qualitySamplingFlawList.value.map((item) => {
        return {
          ...item,
          checkPoint:
            Array.isArray(item.checkPoint) && item.checkPoint.length > 0
              ? item.checkPoint.join(';')
              : '',
          xcNodeDesc:
            Array.isArray(item.xcNodeDesc) && item.xcNodeDesc.length > 0
              ? item.xcNodeDesc.join(';')
              : '',
          issueType:
            Array.isArray(item.issueType) && item.issueType.length > 0
              ? item.issueType.join(';')
              : '',
          costClass:
            Array.isArray(item.costClass) && item.costClass.length > 0
              ? item.costClass.join(';')
              : ''
        }
      })

      draftData.qualitySamplingFlawList = processedFlawList
    }

    // 调用后端接口保存草稿
    await saveQuaSamFlawDraft(draftData)
    await VXETable.modal.message({ content: '草稿保存成功', status: 'success' })

    // 暂存成功后更新版本号 - 调用列表刷新方法
    getList()
    getQualitySamplingFlawList().then(() => {
      nextTick(() => {
        // 触发表单重新校验，让规则生效
        if (flawFormRef.value) {
          flawFormRef.value.clearValidate()
        }
      })
    })
  } catch (error) {
    console.error('保存草稿失败:', error)
    await VXETable.modal.message({ content: '必填项校验失败，请检查', status: 'error' })
  } finally {
    globalLoading.value = false
  }
}

// 提交方法
async function submit() {
  try {
    // 显示加载中
    globalLoading.value = true
    // 校验主表单
    const mainValid = await new Promise((resolve) => {
      infoFormRef.value.validate((valid) => resolve(valid))
    })

    if (!mainValid) {
      globalLoading.value = false
      await VXETable.modal.message({ content: '必填项校验失败，请检查', status: 'error' })
      return
    }

    const submitData = {
      qualitySamplingInfo: qualitySamplingInfo.value,
      qualitySamplingFlawList: []
    }

    // 如果启用了瑕疵校验，则校验动态表单
    if (qualitySamplingInfo.value.isXcFlag === '1') {
      // 校验动态表单
      await flawFormRef.value.validate()

      // 检查同一轮次下，瑕疵责任节点是否有重复
      const flawPushTimeNodeMap = new Map()
      for (const item of qualitySamplingFlawList.value) {
        if (
          !item.flawPushTimes ||
          !Array.isArray(item.xcNodeDesc) ||
          item.xcNodeDesc.length === 0
        ) {
          continue
        }

        const pushTime = item.flawPushTimes
        const nodes = item.xcNodeDesc

        if (!flawPushTimeNodeMap.has(pushTime)) {
          flawPushTimeNodeMap.set(pushTime, new Set())
        }

        const existingNodes = flawPushTimeNodeMap.get(pushTime)

        // 检查当前项的节点是否与该轮次已有的节点重复
        const duplicateNodes = nodes.filter((node) => existingNodes.has(node))

        if (duplicateNodes.length > 0) {
          globalLoading.value = false
          await VXETable.modal.message({
            content: `轮次【${pushTime}】下的瑕疵责任节点存在重复：${duplicateNodes.join('、')}`,
            status: 'error'
          })
          return
        }

        // 将当前项的节点添加到该轮次的节点集合中
        nodes.forEach((node) => existingNodes.add(node))
      }

      // 检查是否包含标准问题或系统问题，如果是则我的建议不能为空
      const hasStandardOrSystemIssue = qualitySamplingFlawList.value.some((item) => {
        if (Array.isArray(item.issueType)) {
          return item.issueType.includes('标准问题') || item.issueType.includes('系统问题')
        }
        return false
      })

      if (hasStandardOrSystemIssue) {
        // 检查我的建议是否为空
        if (!improveSuggestions.value || improveSuggestions.value.length === 0) {
          globalLoading.value = false
          await VXETable.modal.message({
            content: '当问题类型包含标准问题或系统问题时，我的建议不能为空',
            status: 'error'
          })
          return
        }
      }

      // 处理瑕疵列表数据
      const processedFlawList = qualitySamplingFlawList.value.map((item) => {
        return {
          ...item,
          checkPoint:
            Array.isArray(item.checkPoint) && item.checkPoint.length > 0
              ? item.checkPoint.join(';')
              : '',
          xcNodeDesc:
            Array.isArray(item.xcNodeDesc) && item.xcNodeDesc.length > 0
              ? item.xcNodeDesc.join(';')
              : '',
          issueType:
            Array.isArray(item.issueType) && item.issueType.length > 0
              ? item.issueType.join(';')
              : '',
          costClass:
            Array.isArray(item.costClass) && item.costClass.length > 0
              ? item.costClass.join(';')
              : ''
        }
      })

      submitData.qualitySamplingFlawList = processedFlawList
    }

    // 调用后端接口提交数据
    console.log('提交数据:', submitData)
    await submitQuaSamFlaw(submitData)
    await VXETable.modal.message({ content: '提交成功', status: 'success' })

    // 提交成功后跳转上一页面
    router.go(-1) // 返回上一页

    // 暂存成功后更新版本号 - 调用列表刷新方法
    getList()
    getQualitySamplingFlawList().then(() => {
      nextTick(() => {
        // 触发表单重新校验，让规则生效
        if (flawFormRef.value) {
          flawFormRef.value.clearValidate()
        }
      })
    })
  } catch (error) {
    globalLoading.value = false
    console.error('提交失败:', error)
    await VXETable.modal.message({ content: '提交失败，请检查数据', status: 'error' })
  }
  globalLoading.value = false
}

// 取消方法
function cancel() {
  router.go(-1)
}

// 表格选中事件
function checkboxChange() {
  checkedRows.value = tableRef.value.getCheckboxRecords()
}

function selectAllCheckboxChange(checked) {
  checkedRows.value = checked.records
  single.value = checkedRows.value.length !== 1
  multiple.value = !checkedRows.value.length
}

// 计算表格高度
const calculateFirstSectionHeight = () => {
  const windowHeight = window.innerHeight
  const offset = 250
  tableHeight.value = `${windowHeight - offset}px`
}

// 监听是否瑕疵状态变化
watch(
  [() => qualitySamplingInfo.value.isXcFlag, () => qualitySamplingInfo.value.isQualityAccident],
  ([newIsXcFlag, newIsQualityAccident], [oldIsXcFlag, oldIsQualityAccident]) => {
    // 切换为瑕疵时
    if (
      (oldIsXcFlag === '0' && newIsXcFlag === '1') ||
      (oldIsXcFlag === null && newIsXcFlag === '1')
    ) {
      fetchFlawPushTimes(qualitySamplingInfo.value.documentNumber)
      formRules.value.isQualityAccident = [
        { required: true, message: '请选择是否质量事故', trigger: 'change' }
      ]

      if (qualitySamplingFlawList.value.length === 0) {
        addItem()
      }
    }

    // 切换为非瑕疵时
    if (oldIsXcFlag === '1' && newIsXcFlag === '0') {
      qualitySamplingInfo.value.isQualityAccident = null
      qualitySamplingInfo.value.involvedAmount = null
      qualitySamplingFlawList.value = []
      dynamicForm.value.qualitySamplingFlawList = []
      formRules.value.isQualityAccident = []
      dynamicRules.value = {}
    }

    // 质量事故从是变否
    if (oldIsQualityAccident === '1' && newIsQualityAccident === '0') {
      qualitySamplingInfo.value.involvedAmount = null
    }

    // ========== 动态控制涉及金额的校验规则生效 ==========
    nextTick(async () => {
      if (!infoFormRef.value) return
      // 清除旧校验状态
      infoFormRef.value.clearValidate('involvedAmount')
      // 仅当「是瑕疵+是质量事故」时，触发涉及金额的校验
      if (newIsXcFlag === '1' && newIsQualityAccident === '1') {
        try {
          await infoFormRef.value.validateField('involvedAmount')
        } catch (error) {
          // 静默捕获校验失败，仅显示提示不报错
        }
      }
    })
  },
  { immediate: true }
)

// 生命周期
onMounted(() => {
  if (mySamplingTaskNo.value) {
    getList()
    getQualitySamplingFlawList().then(() => {
      nextTick(() => {
        // 触发表单重新校验，让规则生效
        if (flawFormRef.value) {
          flawFormRef.value.clearValidate()
        }
      })
    })
  }
  calculateFirstSectionHeight()
  window.addEventListener('resize', calculateFirstSectionHeight)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', calculateFirstSectionHeight)
})
</script>

<style lang="scss" scoped>
/* 滚动条样式 */
.mytable-scrollbar ::-webkit-scrollbar {
  width: 10px;
  height: 10px;
}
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

.tool-item {
  margin-left: 12px;
}

.checkbox_overflow {
  overflow: scroll;
  max-height: 200px;
  overflow-x: hidden;
  margin-bottom: 15px;
  .checkbox_item {
    margin-left: 10px;
  }
}

:deep(.el-descriptions__label.el-descriptions__cell.is-bordered-label) {
  width: 130px;
}

.item {
  height: 23px;
}
.item:hover {
  background-color: #fdfdfd;
  cursor: move;
}
.item + .item {
  border-top: none;
}

.chosenClass {
  background-color: #87cefa !important;
  opacity: 1 !important;
}
.sort-card {
  height: 385px;
  overflow-y: auto;
}
.icon-mid {
  width: 3em;
  height: 3em;
  margin: 20px 0 0 5px;
  -webkit-transform: rotate(-90deg);
}

.check-point-group {
  margin-bottom: 20px;
  .el-card {
    border-radius: 8px;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
    transition: all 0.3s ease;

    &:hover {
      box-shadow: 0 4px 20px 0 rgba(0, 0, 0, 0.15);
      transform: translateY(-2px);
    }
  }

  .el-form-item {
    margin-bottom: 16px;
  }

  .el-row {
    margin-bottom: 12px;
  }

  .el-button--danger {
    font-size: 14px;
    padding: 6px 12px;
    border-radius: 4px;
    background-color: #f56c6c;
    border-color: #f56c6c;
    transition:
      background-color 0.3s ease,
      transform 0.2s ease;

    &:hover {
      background-color: #ff4d4f;
      border-color: #ff4d4f;
    }

    &:active {
      transform: scale(0.95);
    }

    .el-icon {
      margin-right: 4px;
    }
  }

  .el-select,
  .el-input-number,
  .el-textarea {
    .el-input__inner,
    .el-textarea__inner {
      border-color: #dcdfe6;
      &:focus {
        border-color: #409eff;
      }
    }
  }
}

@media (max-width: 768px) {
  .check-point-group {
    .el-col {
      width: 100%;
      margin-bottom: 12px;
    }

    .el-button--danger {
      width: 100%;
      text-align: center;
    }
  }
}

.check-point-group.selected {
  .el-card {
    border-color: #409eff;
    box-shadow: 0 0 10px rgba(64, 158, 255, 0.5);
    background-color: #ecf5ff;
  }
}

.table-bottom-button {
  position: fixed;
  bottom: 20px;
  right: 20px;
  z-index: 999;
  display: flex;
  gap: 12px;
}

.suggestion-section {
  margin-top: 20px;
  padding: 16px;
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.section-header {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}

.suggestion-btn {
  font-size: 16px;
  font-weight: 700;
  padding: 8px 20px;
  border: none;
  background-color: #409eff;
  color: white;
}

.global-loading-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(2px);
  z-index: 9999;
  display: flex;
  justify-content: center;
  align-items: center;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30px 40px;
  background-color: rgba(255, 255, 255, 0.95);
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
}

/* 动态加载动画 */
.loading-spinner {
  position: relative;
  width: 100px;
  height: 100px;
  margin-bottom: 20px;
}

.spinner-ring {
  position: absolute;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  border: 4px solid transparent;
  border-top-color: #409eff;
  animation: spinner-ring-rotate 2s linear infinite;
}

.spinner-ring:nth-child(1) {
  animation-delay: -1.5s;
  border-top-color: #409eff;
}

.spinner-ring:nth-child(2) {
  animation-delay: -1s;
  border-top-color: #67c23a;
}

.spinner-ring:nth-child(3) {
  animation-delay: -0.5s;
  border-top-color: #e6a23c;
}

.spinner-ring:nth-child(4) {
  animation-delay: 0s;
  border-top-color: #f56c6c;
}

@keyframes spinner-ring-rotate {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}
</style>
