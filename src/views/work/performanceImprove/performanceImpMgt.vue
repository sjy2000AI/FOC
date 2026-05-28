<template>
  <div class="app-container">
    <!-- 统计卡片区域 -->
    <div class="stats-card-group">
      <div class="stats-card" @click="handlePendingClick">
        <div class="stats-title">待处理改进</div>
        <div class="stats-number">{{ pendingImprovements }}</div>
      </div>
      <div class="stats-card" @click="handleNonCompliantClick">
        <div class="stats-title">连续2个月~不达标</div>
        <div class="stats-number">{{ continuousNonCompliantCount }}</div>
      </div>
      <div class="stats-card" @click="handleTriggeredThisMonthClick">
        <div class="stats-title">本月已触发改进</div>
        <div class="stats-number">{{ triggeredThisMonth }}</div>
      </div>
    </div>
    <!-- 查询区域容器 -->
    <div class="query-container">
      <div class="query-header" @click="toggleSearchArea">
        <span class="query-title">员工绩效查询</span>
        <i
          :class="showSearchArea ? 'el-icon-arrow-up' : 'el-icon-arrow-down'"
          style="margin-left: 10px; font-size: 14px"
        ></i>
      </div>
      <!--查询表单-->
      <vxe-form
        :data="queryParams"
        inline
        title-align="right"
        title-width="100"
        @submit="handleQuery"
        @reset="resetQuery"
        class="query-form"
        v-show="showSearchArea"
      >
        <!-- 表单项内容保持不变 -->
        <vxe-form-item title="员工ID/姓名" field="ownerId">
          <template #default="{ data }">
            <vxe-select
              v-model="data.ownerId"
              placeholder="请选择员工"
              filterable
              transfer
              style="width: 300px"
              clearable
            >
              <vxe-option
                v-for="(item, index) in userList"
                :key="index"
                :label="
                  item.nickName +
                  (item.myTeam ? '   ' + item.myTeam : '') +
                  (item.userCode !== '-' ? '   ' + item.userCode : '')
                "
                :value="item.userCode"
              >
                <span style="width: 50px" class="text-ellipsis">{{ item.nickName }}</span>
                <span
                  style="margin-left: 10px; color: var(--el-text-color-secondary); width: 300px"
                  class="text-ellipsis"
                >
                  {{
                    (item.myTeam ? '-' + item.myTeam : '')
                  }}
                </span>
                <span
                  style="margin-left: 10px; color: var(--el-text-color-secondary); min-width: 50px"
                  class="text-ellipsis"
                >
                  {{ item.userCode }}
                </span>
              </vxe-option>
            </vxe-select>
          </template>
        </vxe-form-item>

        <vxe-form-item title="部门" field="myDept">
          <template #default="{ data }">
            <vxe-select v-model="data.myDept" placeholder="选择部门" clearable>
              <vxe-option
                v-for="dict in work_performance_improve_dept"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </vxe-select>
          </template>
        </vxe-form-item>

        <vxe-form-item title="考核周期" field="period">
          <template #default="{ data }">
            <vxe-input
              v-model="data.evaluationCycle"
              placeholder="请选择月份"
              type="month"
              value-format="yyyy-MM"
              clearable
              @keyup.enter="handleQuery"
            ></vxe-input>
          </template>
        </vxe-form-item>

        <vxe-form-item title="改进状态" field="billFlags">
          <template #default="{ data }">
            <vxe-select v-model="data.billFlags" placeholder="选择改进状态" clearable multiple>
              <vxe-option
                v-for="dict in uniqueBillFlags"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </vxe-select>
          </template>
        </vxe-form-item>

        <vxe-form-item>
          <template #default>
            <vxe-button type="submit" status="primary">查询</vxe-button>
            <vxe-button type="reset">重置</vxe-button>
          </template>
        </vxe-form-item>
      </vxe-form>
    </div>
    <!-- 查询结果区域容器 -->
    <div class="result-container">
      <div class="result-header">
        <span class="result-title">查询结果</span>
        <div class="header-buttons">
          <vxe-button type="button" class="refresh-btn" @click="refresh">刷新</vxe-button>
        </div>
      </div>
      <!--表格-->
      <vxe-table
        border
        round
        show-overflow
        :height="tableHeight"
        size="small"
        ref="tableRef"
        align="center"
        :loading="loading"
        :data="performanceImproveList"
        :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
        :column-config="{ resizable: true, isHover: true }"
        :row-config="{ isCurrent: true }"
        :scroll-y="{ enabled: true }"
        @checkbox-change="checkboxChange"
        @checkbox-all="selectAllCheckboxChange"
        class="mytable-scrollbar"
      >
        <template v-for="(column, index) of columnList" :key="index">
          <vxe-column
            v-if="column.prop === 'billFlag'"
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            align="center"
            sortable
          >
            <template #filter="{ column }">
              <vxe-input
                clearable
                type="text"
                v-for="(option, index) in column.filters"
                v-model="option.data"
                @change="confirmFilterEvent(option)"
                placeholder="请输入"
              ></vxe-input>
            </template>
            <template #default="{ row }">
              <dict-tag :options="work_performance_improve_billflag" :value="row.billFlag" />
            </template>
          </vxe-column>

          <vxe-column
            v-else
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            :filters="filterOptions"
            :filter-method="filterMethod"
            align="center"
            sortable
          >
            <template #filter="{ $panel, column }">
              <el-input
                clearable
                v-for="(option, index) in column.filters"
                :key="index"
                v-model="option.data"
                @input="$panel.changeOption($event, !!option.data, option)"
                @keyup.enter="$panel.confirmFilter()"
                @change="clearSelected"
                placeholder="按回车确认筛选"
              ></el-input>
            </template>
          </vxe-column>
        </template>

        <vxe-column title="操作" width="120" align="center" fixed="right">
          <template #default="{ row }">
            <div class="button-group">
              <el-button
                v-if="row.billFlag == 1"
                type="success"
                size="small"
                @click="onTriggerImprove(row)"
                style="width: 100px; margin-bottom: 5px"
              >
                触发改进
              </el-button>
              <el-button
                v-if="[2, 3, 4, 5, 9].includes(Number(row.billFlag))"
                type="primary"
                size="small"
                @click="onViewDetail(row)"
                style="width: 100px"
              >
                详情
              </el-button>
            </div>
          </template>
        </vxe-column>
      </vxe-table>
      <!--分页-->
      <vxe-pager
        background
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        @page-change="getList"
        :page-sizes="[20, 50, 100, 500, 1000, 5000, 10000]"
        :layouts="[
          'Home',
          'PrevJump',
          'PrevPage',
          'JumpNumber',
          'NextPage',
          'NextJump',
          'End',
          'Sizes',
          'FullJump',
          'Total'
        ]"
      >
      </vxe-pager>
    </div>

    <vxe-modal
      v-model="showImproveModal"
      title="新建绩效改进计划"
      width="1000"
      height="500"
      resize
      esc-closable
      destroy-on-close
      show-maximize
      remember-height
      :rules="formRules"
    >
      <div class="performance-improvement-form">
        <el-form
          :model="improveForm"
          ref="improveFormRef"
          :rules="formRules"
          label-width="140px"
          class="form-container"
        >
          <el-form-item label="员工姓名">
            <el-input v-model="improveForm.userName" placeholder="请输入员工姓名" disabled />
          </el-form-item>
          <el-form-item label="不达标月份">
            <el-input v-model="improveForm.evaluationCycle" placeholder="如 2025-03" disabled />
          </el-form-item>
          <el-form-item label="单据类型">
            <el-input v-model="improveForm.documentTypeDesc" placeholder="如 差旅费用" disabled />
          </el-form-item>
          <el-form-item label="绩效表现不达标描述" prop="nonCompliantDesc">
            <el-input
              type="textarea"
              v-model="improveForm.nonCompliantDesc"
              :rows="5"
              placeholder="请详细说明绩效不达标的具体表现"
            />
          </el-form-item>
          <el-form-item class="button-group">
            <el-button type="primary" plain @click="submitImprovePlan">提交审批</el-button>
            <el-button @click="cancelImprovePlan">取消</el-button>
          </el-form-item>
        </el-form>
      </div>
    </vxe-modal>

    <!-- 提交过程中的全局加载遮罩 -->
    <div v-if="submitting" class="global-loading-overlay">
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
  </div>
</template>

<script setup name="PerformanceImprove">
import { listPerformanceImprove, submitPerImpByGen } from '@/api/work/performanceImprove'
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
  computed
} from 'vue'
import DictTag from '@//components/DictTag/index.vue'
import { listALl } from '@//api/system/user'

const { proxy } = getCurrentInstance()
const tableRef = ref()
const toolbarRef = ref()
const performanceImproveList = ref([])
const loading = ref(true)
const { work_performance_improve_dept, work_performance_improve_billflag } = proxy.useDict(
  'work_performance_improve_dept',
  'work_performance_improve_billflag'
)
// 所有用户列表
const userList = ref()
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const submitting = ref(false)
// 列信息
const columnList = ref([
  {
    label: '员工ID',
    prop: 'ownerId',
    width: '200',
    visible: true
  },
  {
    label: '姓名',
    prop: 'userName',
    width: '200',
    visible: true
  },
  {
    label: '组别',
    prop: 'myTeam',
    width: '200',
    visible: true
  },
  {
    label: '考核周期',
    prop: 'evaluationCycle',
    width: '200',
    visible: true
  },
  {
    label: '单据类型',
    prop: 'documentTypeDesc',
    width: '200',
    visible: true
  },
  {
    label: '不达标项目',
    prop: 'nonCompliantItem',
    width: '200',
    visible: true
  },
  {
    label: '连续月数',
    prop: 'nonCompliantMonth',
    width: '200',
    visible: true
  },
  {
    label: '历史改进',
    prop: 'histImprovement',
    width: '200',
    visible: true
  },
  {
    label: '当前状态',
    prop: 'billFlag',
    width: '200',
    visible: true
  }
])
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    improveNumber: null,
    ownerId: null,
    userName: null,
    myTeam: null,
    evaluationTeam: null,
    evaluationCycle: null,
    dayDocumentStandCountTarget: null,
    dayDocumentStandCountFinished: null,
    documentTypeDesc: null,
    errorPercentTarget: null,
    errorPercentFinished: null,
    nonCompliantItem: null,
    nonCompliantMonth: null,
    nonCompliantDesc: null,
    causeAnalysisDesc: null,
    isCreaedImprove: null,
    noCauseAnalysisDesc: null,
    improveMethods: null,
    timeImproveStart: null,
    timeImproveEnd: null,
    histImprovement: null,
    billFlag: null,
    timeCreateImprove: null
  },
  formRules: {
    nonCompliantDesc: [{ required: true, message: '绩效表现不达标描述不能为空' }],
    isDeleted: [{ required: true, message: '是否删除【1是 0否】不能为空' }]
  }
})
const { queryParams, form, formRules } = toRefs(data)

// 在其他 ref 变量之后添加
const showImproveModal = ref(false)
const improveForm = ref({
  userName: '',
  evaluationCycle: '',
  documentTypeDesc: '',
  nonCompliantDesc: ''
})

// 修改 onTriggerImprove 函数
function onTriggerImprove(row) {
  // 初始化表单数据
  improveForm.value = {
    id: row.id,
    userName: row.userName || '',
    evaluationCycle: row.evaluationCycle || '',
    documentTypeDesc: row.documentTypeDesc || '',
    nonCompliantDesc: ''
  }
  // 显示弹窗
  showImproveModal.value = true
}

// 提交改进计划
function submitImprovePlan() {
  // 设置提交状态为true，显示遮罩
  submitting.value = true
  // 通过 ID 查找完整记录
  const originalRecord = performanceImproveList.value.find(
    (item) => item.id === improveForm.value.id
  )
  const submitData = {
    ...originalRecord,
    nonCompliantDesc: improveForm.value.nonCompliantDesc,
    timeCreateImprove: new Date().toISOString().slice(0, 19).replace('T', ' ')
  }
  console.log('需要提交的值为', submitData)
  // 提交数据
  submitPerImpByGen(submitData)
    .then((response) => {
      VXETable.modal.message({ content: '改进计划提交成功', status: 'success' })
      showImproveModal.value = false
      // 可选：刷新列表或执行其他操作
      getList()
    })
    .catch((error) => {
      console.error('提交失败:', error)
    })
    .finally(() => {
      // 无论成功还是失败，都要关闭遮罩
      submitting.value = false
    })
}

// 取消改进计划
function cancelImprovePlan() {
  showImproveModal.value = false
}

const pendingImprovements = ref(0)
const continuousNonCompliantCount = ref(0)
const triggeredThisMonth = ref(0)

// 动态获取三个数值，因需求现在废弃
// 统计待处理改进数量
// const pendingImprovements = computed(() => {
//   if (!performanceImproveList.value) return 0
//   return performanceImproveList.value.filter((item) => item.billFlag === '1').length
// })
//
// // 统计连续2个月以上不达标的数量
// const continuousNonCompliantCount = computed(() => {
//   if (!performanceImproveList.value) return 0
//   return performanceImproveList.value.filter(
//     (item) => item.nonCompliantMonth && parseInt(item.nonCompliantMonth, 10) >= 2
//   ).length
// })
//
// // 统计本月已触发改进数量
// const triggeredThisMonth = computed(() => {
//   if (!performanceImproveList.value) return 0
//
//   const now = new Date()
//   const firstDayOfMonth = new Date(now.getFullYear(), now.getMonth(), 1)
//   const lastDayOfMonth = new Date(now.getFullYear(), now.getMonth() + 1, 0)
//
//   return performanceImproveList.value.filter((item) => {
//     if (!item.timeCreateImprove) return false
//     const createDate = new Date(item.timeCreateImprove)
//     return createDate >= firstDayOfMonth && createDate <= lastDayOfMonth
//   }).length
// })

/**
 * 方法
 */
nextTick(() => {
  // 将表格和工具栏进行关联
  const $table = tableRef.value
  const $toolbar = toolbarRef.value
  if ($table && $toolbar) {
    $table.connect($toolbar)
  }
})

// 一次性计算统计数据
function calculateStatsOnce(rows) {
  // 统计待处理改进数量
  pendingImprovements.value = rows.filter((item) => item.billFlag === '1').length

  // 统计连续2个月以上不达标的数量
  continuousNonCompliantCount.value = rows.filter(
    (item) => item.nonCompliantMonth && parseInt(item.nonCompliantMonth, 10) >= 2
  ).length

  // 统计本月已触发改进数量
  const now = new Date()
  const firstDayOfMonth = new Date(now.getFullYear(), now.getMonth(), 1)
  const lastDayOfMonth = new Date(now.getFullYear(), now.getMonth() + 1, 0)

  triggeredThisMonth.value = rows.filter((item) => {
    if (!item.timeCreateImprove) return false
    const createDate = new Date(item.timeCreateImprove)
    return createDate >= firstDayOfMonth && createDate <= lastDayOfMonth
  }).length
}

function initAllUsers() {
  listALl().then((response) => {
    userList.value = response.data
  })
}

// 表格选中事件
const checkedRows = ref([])
function checkboxChange() {
  checkedRows.value = tableRef.value.getCheckboxRecords()
  single.value = checkedRows.value.length !== 1
  multiple.value = !checkedRows.value.length
}
function resetSingleMultiple() {
  single.value = true
  multiple.value = true
}
function selectAllCheckboxChange(checked) {
  checkedRows.value = checked.records
  single.value = checkedRows.value.length !== 1
  multiple.value = !checkedRows.value.length
}

// 表头筛选功能
const filterOptions = ref([{ data: '' }])
const filterMethod = ({ option, row, column }) => {
  if (option.data) {
    return XEUtils.toValueString(row[column.field])
      .toUpperCase()
      .includes(option.data.toUpperCase())
  }
  return true
}
const confirmFilterEvent = (option) => {
  const $table = tableRef.value
  if ($table) {
    // 设置为选中状态
    // eslint-disable-next-line no-param-reassign
    option.checked = true
    // 修改条件之后，需要手动调用 updateData 处理表格数据
    $table.updateData()
  }
}

// 在其他 ref 变量声明之后添加
const showSearchArea = ref(true)

// 添加切换搜索区域显示状态的方法
function toggleSearchArea() {
  showSearchArea.value = !showSearchArea.value
}

const clearSelected = () => {
  // 清空选择框
  tableRef.value.clearCheckboxRow()
}

// 实现 onViewDetail 方法
function onViewDetail(row) {
  const identity = '综合'

  switch (Number(row.billFlag)) {
    case 2:
    case 3:
      // 跳转到经理审批页面，增加 identity 参数
      proxy.$router.push({
        name: 'PerformanceLeaderApproval',
        params: {
          id: row.id
        },
        query: {
          identity
        }
      })
      break
    case 4:
      // 跳转到经理审批页面，增加 identity 参数
      proxy.$router.push({
        name: 'PerformanceManagerApproval',
        params: {
          id: row.id
        },
        query: {
          identity
        }
      })
      break
    case 5:
    case 9:
      // 跳转到绩效改进结果确认页面，增加 identity 参数
      proxy.$router.push({
        name: 'performanceConfirmImprove',
        params: {
          id: row.id
        },
        query: {
          identity
        }
      })
      break
    default:
      // 其他情况跳转到绩效改进计划详情页
      proxy.$router.push({
        name: 'performanceImpAuditDetail',
        params: {
          id: row.id
        }
      })
  }
}

// 合并相同标签的选项
const uniqueBillFlags = computed(() => {
  if (!work_performance_improve_billflag.value) return []

  const uniqueMap = new Map()
  work_performance_improve_billflag.value.forEach((dict) => {
    if (!uniqueMap.has(dict.label)) {
      uniqueMap.set(dict.label, {
        ...dict,
        value: [dict.value] // 初始化为数组
      })
    } else {
      // 如果标签已存在，将值添加到数组中
      uniqueMap.get(dict.label).value.push(dict.value)
    }
  })

  // 将 map 转换为数组，并处理值为数组的情况
  return Array.from(uniqueMap.values()).map((item) => ({
    ...item,
    value: item.value.length === 1 ? item.value[0] : item.value
  }))
})

// 查询列表
function getList() {
  loading.value = true
  // 重刷一遍single和multiple
  resetSingleMultiple()
  // 清空表格选择框
  clearSelected()

  // 处理 billFlags 参数
  const queryParam = { ...queryParams.value }

  // 正确处理合并后的 billFlags 值
  if (Array.isArray(queryParam.billFlags)) {
    const expandedBillFlags = []
    queryParam.billFlags.forEach((flag) => {
      if (Array.isArray(flag)) {
        // 如果是数组（合并的值），展开添加
        expandedBillFlags.push(...flag)
      } else {
        // 如果是单个值，直接添加
        expandedBillFlags.push(flag)
      }
    })
    queryParam.billFlags = expandedBillFlags
  }

  // 如果没有选择特定状态，则使用默认值
  if (!queryParam.billFlags || queryParam.billFlags.length === 0) {
    queryParam.billFlags = ['1', '2', '3', '4', '5', '9']
  }

  listPerformanceImprove(queryParam).then((response) => {
    console.log('查询列表的参数', queryParam)
    performanceImproveList.value = response.rows
    total.value = response.total
    loading.value = false

    // 在这里计算统计值（只在初始化时计算一次）
    if (
      pendingImprovements.value === 0 &&
      continuousNonCompliantCount.value === 0 &&
      triggeredThisMonth.value === 0
    ) {
      calculateStatsOnce(response.rows)
    }
  })
}

// 刷新
function refresh() {
  VXETable.modal.message({ content: '正在刷新数据...', status: 'info' })
  getList()
}

// 搜索按钮操作
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}
// 重置按钮操作
function resetQuery() {
  queryParams.value.overNonCompliantMonth = null
  queryParams.value.billFlags = null
  queryParams.value.timeCreateImproveRange = null
  // 重置所有 queryParams 字段
  Object.keys(queryParams.value).forEach((key) => {
    queryParams.value[key] = null
  })
  // 特殊处理分页参数
  queryParams.value.pageNum = 1
  queryParams.value.pageSize = 20
  handleQuery()
}

function handlePendingClick() {
  // 重置所有 queryParams 字段
  Object.keys(queryParams.value).forEach((key) => {
    queryParams.value[key] = null
  })
  // 设置分页参数为默认值
  queryParams.value.pageNum = 1
  queryParams.value.pageSize = 500
  // 设置 billFlag 为 1
  queryParams.value.billFlags = ['1']
  // 执行查询
  handleQuery()
}

function handleNonCompliantClick() {
  // 重置所有 queryParams 字段
  Object.keys(queryParams.value).forEach((key) => {
    queryParams.value[key] = null
  })
  // 设置分页参数为默认值
  queryParams.value.pageNum = 1
  queryParams.value.pageSize = 500
  // 设置 overNonCompliantMonth 为 2
  queryParams.value.overNonCompliantMonth = '2'
  // 执行查询
  handleQuery()
}

function handleTriggeredThisMonthClick() {
  // 重置所有 queryParams 字段
  Object.keys(queryParams.value).forEach((key) => {
    queryParams.value[key] = null
  })
  // 设置分页参数为默认值
  queryParams.value.pageNum = 1
  queryParams.value.pageSize = 500
  // 设置 timeCreateImproveRange 为当前月份
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  queryParams.value.timeCreateImproveRange = `${year}-${month}`
  // 执行查询
  handleQuery()
  // 刷新数据
  getList()
}

// 导出按钮操作
function handleExport() {
  proxy.download(
    'work/performanceImprove/export',
    {
      ...queryParams.value
    },
    `绩效改进_${new Date().getTime()}.xlsx`
  )
}

// 表格高度动态变化
const tableHeight = ref(500)
const calculateFirstSectionHeight = () => {
  // 获取当前窗口的高度
  const windowHeight = window.innerHeight
  // 偏移量，即需要减去的像素值
  const offset = 250
  // 转换为字符串，并添加单位 'px'，将
  tableHeight.value = `${windowHeight - offset}px`
  // 打印高度
  // console.log(tableHeight.value);
}

onMounted(() => {
  // 获取所有用户列表
  initAllUsers()
  // 获取数据
  getList()
  // 调用 calculateFirstSectionHeight 函数来计算并更新第一部分的 高
  calculateFirstSectionHeight()
  // 使用 window.addEventListener 监听窗口大小变化事件，在窗口大小发生变化时自动重新计算和更新第一部分的高度。
  window.addEventListener('resize', calculateFirstSectionHeight)
})

onBeforeUnmount(() => {
  // 取消监听窗口大小变化事件，以避免出现内存泄漏。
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
  //display: flex;
  //align-items: center;
  //justify-content: space-between;
}
.item:hover {
  background-color: #fdfdfd;
  cursor: move;
}
.item + .item {
  border-top: none;
  //margin-top: 6px;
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
.stats-card-group {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  padding: 10px;
}
.stats-card {
  border: 1px solid transparent;
  border-radius: 8px;
  padding: 16px;
  min-width: 150px;
  text-align: center;
  background:
    linear-gradient(#fff, #fff) padding-box,
    linear-gradient(90deg, #e5e7eb, #f3f4f6, #e5e7eb) border-box;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: transform 0.2s ease;
}
.stats-card:hover {
  transform: translateY(-2px);
}
.stats-title {
  font-size: 14px;
  color: #6b7280;
  margin-bottom: 8px;
}
.stats-number {
  font-size: 20px;
  font-weight: 600;
  color: #111827;
}
.query-container {
  border: 1px solid transparent;
  border-radius: 8px;
  background:
    linear-gradient(#fff, #fff) padding-box,
    linear-gradient(135deg, #e5e7eb, #f3f4f6, #e5e7eb) border-box;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  margin-bottom: 20px;
}

.query-header {
  padding: 16px 20px 10px 20px;
  border-bottom: 1px solid #f0f0f0;
}

.query-title {
  font-size: 16px;
  font-weight: 600;
  color: #374151;
  position: relative;
  padding-left: 12px;
}

.query-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 2px;
  width: 4px;
  height: 16px;
  background: linear-gradient(to bottom, #6b7280, #9ca3af);
  border-radius: 2px;
}

.query-form {
  padding: 20px;
}
.result-container {
  border: 1px solid transparent;
  border-radius: 8px;
  background:
    linear-gradient(#fff, #fff) padding-box,
    linear-gradient(135deg, #e5e7eb, #f3f4f6, #e5e7eb) border-box;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  margin-bottom: 20px;
}

.result-header {
  padding: 16px 20px 10px 20px;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.result-title {
  font-size: 16px;
  font-weight: 600;
  color: #374151;
  position: relative;
  padding-left: 12px;
}

.result-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 2px;
  width: 4px;
  height: 16px;
  background: linear-gradient(to bottom, #6b7280, #9ca3af);
  border-radius: 2px;
}

.performance-improvement-form {
  padding: 24px;
  border-radius: 12px;
  background: linear-gradient(145deg, #ffffff, #f8f9fa);
}

.performance-improvement-form h2 {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 20px;
  color: #333;
}

.form-container {
  width: 100%;
}

.button-group {
  display: flex;
  gap: 12px;
  margin-top: 16px;
  justify-content: center;
}

:deep(.el-textarea__inner) {
  border-radius: 6px;
  transition: all 0.3s ease;
}

:deep(.el-textarea__inner:hover),
:deep(.el-textarea__inner:focus) {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

:deep(.el-button) {
  border-radius: 6px;
  padding: 8px 20px;
  transition: all 0.3s ease;
}

:deep(.el-button:hover) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

:deep(.el-button--primary) {
  background: linear-gradient(90deg, #409eff, #66b1ff);
  border: none;
}

:deep(.el-button--default) {
  background: linear-gradient(90deg, #f0f0f0, #e0e0e0);
  border: none;
  color: #666;
}

.header-buttons {
  display: flex;
  gap: 10px;
}

.refresh-btn {
  background-color: #00b894;
  color: white;
  border: none;
  border-radius: 6px;
  padding: 8px 16px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;

  &:hover {
    background-color: #00a785;
    transform: translateY(-1px);
    box-shadow: 0 4px 8px rgba(0, 184, 148, 0.3);
  }

  &:active {
    transform: translateY(0);
  }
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

.loading-text {
  font-size: 16px;
  font-weight: 500;
  color: #606266;
  text-align: center;
  letter-spacing: 1px;
}
.query-header {
  padding: 16px 20px 10px 20px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer; // 添加鼠标手势
  user-select: none; // 防止文本选中

  &:hover {
    background-color: #f9f9f9; // 添加悬停效果
  }
}

.query-title {
  font-size: 16px;
  font-weight: 600;
  color: #374151;
  position: relative;
  padding-left: 12px;
}
</style>
