<template>
  <div class="app-container">
    <!-- 统计卡片区域 1 -->
    <div class="stats-card-group">
      <div class="stats-card" @click="handlePendingClick">
        <div class="stats-title">待处理改进</div>
        <div class="stats-number">{{ pendingImprovements }}</div>
      </div>
      <div class="stats-card" @click="handleImprovingClick">
        <div class="stats-title">改进中</div>
        <div class="stats-number">{{ improvingCount }}</div>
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
              style="width: 500px"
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
          <vxe-button type="button" class="refresh-btn" @click="refreshAchievement"
            >刷新达成情况</vxe-button
          >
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
                v-if="row.billFlag == 2 || row.billFlag == 3"
                type="success"
                size="small"
                @click="goToApprovalPage(row)"
                style="width: 100px; margin-bottom: 5px"
              >
                制定改进计划
              </el-button>
              <el-button
                v-if="row.billFlag == 5"
                type="warning"
                size="small"
                @click="goToImproveConfirmPage(row)"
                style="width: 100px; margin-bottom: 5px"
              >
                确认改进结果
              </el-button>
              <el-button
                v-if="[4, 9].includes(Number(row.billFlag))"
                type="primary"
                size="small"
                @click="goToDetailPage(row)"
                style="width: 100px"
              >
                详情
              </el-button>
            </div>
          </template>
        </vxe-column>
        <vxe-column title="审批进度" fixed="right" width="150">
          <template #default="{ row }">
            <el-button type="primary" plain size="small" @click="handleClick(row)">
              审批进度
            </el-button>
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
    >
      <div class="performance-improvement-form">
        <el-form :model="improveForm" label-width="140px" class="form-container">
          <el-form-item label="员工姓名">
            <el-input v-model="improveForm.userName" placeholder="请输入员工姓名" disabled />
          </el-form-item>
          <el-form-item label="不达标月份">
            <el-input v-model="improveForm.evaluationCycle" placeholder="如 2025-03" disabled />
          </el-form-item>
          <el-form-item label="单据类型">
            <el-input v-model="improveForm.documentTypeDesc" placeholder="如 差旅费用" disabled />
          </el-form-item>
          <el-form-item label="绩效表现不达标描述">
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

    <!--页面模板配置-->
    <vxe-modal
      v-model="showLayoutSet"
      title="配置页面布局模板"
      width="500"
      min-width="500"
      resize
      show-zoom
      esc-closable
      destroy-on-close
    >
      <vxe-form :data="layout" title-width="100" @submit="departmentLayout">
        <vxe-form-item
          field="layoutDeptId"
          title="模板级别"
          :item-render="{}"
          :title-prefix="{
            message: '请选择 公司/部门/小组 以配置模板级别',
            icon: 'vxe-icon-question-circle-fill'
          }"
        >
          <template #default="{ data }">
            <!--部门树-->
            <el-tree-select
              v-model="data.layoutDeptId"
              :data="deptOptions"
              :props="{ value: 'deptId', label: 'deptName', children: 'children' }"
              value-key="deptId"
              placeholder="选择上级部门"
              check-strictly
            />
          </template>
        </vxe-form-item>
        <vxe-form-item align="center" title-align="left" :span="24">
          <template #default>
            <vxe-button type="submit" status="primary">提交</vxe-button>
            <vxe-button type="reset">重置</vxe-button>
          </template>
        </vxe-form-item>
      </vxe-form>
    </vxe-modal>

    <!--排序对话框-->
    <vxe-modal
      v-model="showSortModal"
      title="排序配置"
      width="700"
      min-width="700"
      resize
      show-zoom
      esc-closable
      destroy-on-close
    >
      <el-row :gutter="10" type="flex" style="flex-wrap: wrap">
        <el-col :span="11">
          <el-card class="sort-card">
            <template #header>列信息</template>
            <draggable
              v-model="columnSortList"
              item-key="column"
              :group="groupA"
              animation="300"
              dragClass="dragClass"
              ghostClass="ghostClass"
              chosenClass="chosenClass"
            >
              <template #item="{ element }">
                <el-row justify="space-between" type="flex" align="middle" style="cursor: move">
                  <el-col :span="4">
                    <el-icon><Rank /></el-icon>
                  </el-col>
                  <el-col :span="14">
                    {{ element.column.label }}
                  </el-col>
                  <el-col :span="6">
                    <vxe-switch
                      v-model="element.sort"
                      :open-value="true"
                      :close-value="false"
                      open-label="升序"
                      close-label="降序"
                    ></vxe-switch>
                  </el-col>
                </el-row>
              </template>
            </draggable>
          </el-card>
        </el-col>
        <el-col :span="2">
          <Sort class="icon-mid" />
        </el-col>
        <el-col :span="11">
          <el-card>
            <template #header>排序信息</template>
            <draggable
              v-model="selectColumnSortList"
              item-key="column"
              :group="groupB"
              animation="300"
              dragClass="dragClass"
              ghostClass="ghostClass"
              chosenClass="chosenClass"
            >
              <template #item="{ element }">
                <el-row justify="space-between" type="flex" align="middle" style="cursor: move">
                  <el-col :span="4">
                    <el-icon><Rank /></el-icon>
                  </el-col>
                  <el-col :span="14">
                    {{ element.column.label }}
                  </el-col>
                  <el-col :span="6">
                    <vxe-switch
                      v-model="element.sort"
                      :open-value="true"
                      :close-value="false"
                      open-label="升序"
                      close-label="降序"
                    ></vxe-switch>
                  </el-col>
                </el-row>
              </template>
            </draggable>
          </el-card>
        </el-col>
      </el-row>
      <el-row justify="end"
        ><vxe-button status="primary" @click="setSort" class="mt10">设置排序</vxe-button></el-row
      >
    </vxe-modal>

    <!-- 导入对话框 -->
    <vxe-modal
      v-model="upload.open"
      :title="upload.title"
      width="500"
      resize
      show-zoom
      esc-closable
      destroy-on-close
    >
      <el-upload
        ref="uploadRef"
        :limit="1"
        accept=".xlsx, .xls"
        :headers="upload.headers"
        :action="upload.url + '?updateSupport=' + upload.updateSupport"
        :disabled="upload.isUploading"
        :on-progress="handleFileUploadProgress"
        :on-success="handleFileSuccess"
        :auto-upload="false"
        drag
      >
        <el-icon class="el-icon--upload">
          <upload-filled />
        </el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip text-center">
            <span>仅允许导入xls、xlsx格式文件。</span>
            <el-link
              type="primary"
              :underline="false"
              style="font-size: 12px; vertical-align: baseline"
              @click="importTemplate"
              >下载模板
            </el-link>
          </div>
        </template>
      </el-upload>
      <el-row justify="end">
        <vxe-button status="primary" @click="submitFileForm">确 定</vxe-button>
        <vxe-button @click="upload.open = false">取 消</vxe-button>
      </el-row>
    </vxe-modal>

    <!-- 身份选择模态框 -->
    <vxe-modal
      v-model="showIdentitySelectModal"
      title="请选择身份"
      width="600px"
      height="400px"
      resize
      esc-closable
      destroy-on-close
      show-maximize
    >
      <div class="identity-select-modal">
        <div class="modal-header">
          <h3>请选择您的身份</h3>
          <p>检测到您同时拥有主任和经理权限，请选择以何种身份查看</p>
        </div>

        <div class="identity-options">
          <div
            class="identity-option"
            :class="{ active: selectedIdentity === '主任' }"
            @click="selectedIdentity = '主任'"
          >
            <div class="option-icon">👔</div>
            <div class="option-label">主任</div>
          </div>

          <div
            class="identity-option"
            :class="{ active: selectedIdentity === '经理' }"
            @click="selectedIdentity = '经理'"
          >
            <div class="option-icon">💼</div>
            <div class="option-label">经理</div>
          </div>
        </div>

        <div class="modal-footer">
          <vxe-button @click="cancelIdentitySelect">取消</vxe-button>
          <vxe-button type="primary" @click="handleIdentitySelect">确认选择</vxe-button>
        </div>
      </div>
    </vxe-modal>

    <!-- 遮罩层 -->
    <div v-if="refreshing" class="loading-overlay">
      <div class="loading-spinner">
        <div class="spinner"></div>
        <p>正在刷新达成情况，请稍候...</p>
      </div>
    </div>

    <!-- 审批预览 -->
    <FlowPreviewDrawer
      :businessId="currentRow.improveNumber"
      :flowInstanceId="currentRow.flowInstanceId"
      v-model="showFlowPreview"
    />
  </div>
</template>

<script setup name="PerformanceImprove">
import {
  deptlistPerformanceImprove,
  listPerformanceImprove,
  refreshAchievements
} from '@/api/work/performanceImprove'
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from 'vuedraggable'
import { checkPermi } from '@/utils/permission'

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
import { getToken } from '@//utils/auth'
import { useRouter } from 'vue-router'
import DictTag from '@//components/DictTag/index.vue'
import FlowPreviewDrawer from '@//views/work/QualityCycleRegistration/FlowPreviewDrawer.vue'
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
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const router = useRouter()
// 所有用户列表
const userList = ref()
// 显隐列相关配置
const showLayoutSet = ref(false)
// 列信息
const columnList = ref([
  {
    label: '改进计划单号',
    prop: 'improveNumber',
    width: '200',
    visible: true
  },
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
    label: '当前状态',
    prop: 'billFlag',
    width: '200',
    visible: true
  },
  {
    label: '绩效改进阶段',
    prop: 'performanceImprovementPhase',
    width: '200',
    visible: true
  },
  {
    label: '阶段达成情况',
    prop: 'phaseGoalCompletion',
    width: '200',
    visible: true
  },
  {
    label: '改进结果',
    prop: 'improvementOutcome',
    width: '200',
    visible: true
  }
])
// 用户导入参数
const upload = reactive({
  // 是否显示弹出层（用户导入）
  open: false,
  // 弹出层标题（用户导入）
  title: '',
  // 是否禁用上传
  isUploading: false,
  // 是否更新已经存在的用户数据
  updateSupport: 0,
  // 设置上传的请求头部
  headers: { Authorization: `Bearer ${getToken()}` },
  // 上传的地址
  url: `${import.meta.env.VITE_APP_BASE_API}/work/performanceImprove/importData`
})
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
    timeCreateImprove: null,
    performanceImprovementPhase: null,
    phaseGoalCompletion: null,
    improvementOutcome: null
  },
  formRules: {
    evaluationCycle: [{ required: true, message: '考核周期不能为空' }],
    isDeleted: [{ required: true, message: '是否删除【1是 0否】不能为空' }]
  }
})
const { queryParams, form, formRules } = toRefs(data)

function initAllUsers() {
  listALl().then((response) => {
    userList.value = response.data
  })
}

const showSearchArea = ref(true)

// 添加切换搜索区域显示状态的方法
function toggleSearchArea() {
  showSearchArea.value = !showSearchArea.value
}

// 在其他 ref 变量之后添加
const showImproveModal = ref(false)
const improveForm = ref({
  userName: '',
  evaluationCycle: '',
  documentTypeDesc: '',
  nonCompliantDesc: ''
})

// 提交改进计划
function submitImprovePlan() {
  console.log('提交改进计划', improveForm.value)
  // 这里可以调用后端接口提交数据
  VXETable.modal.message({ content: '改进计划提交成功', status: 'success' })
  showImproveModal.value = false
}

// 取消改进计划
function cancelImprovePlan() {
  showImproveModal.value = false
}

const pendingImprovements = ref(0)
const improvingCount = ref(0)

// 一次性计算统计数据
function calculateStatsOnce(rows) {
  // 检查 rows 是否存在且为数组
  if (!rows || !Array.isArray(rows)) {
    return
  }

  // 统计待处理改进数量 (billFlag 为 2 或 3 的数据项数量)
  pendingImprovements.value = rows.filter(
    (item) => item.billFlag === '2' || item.billFlag === '3'
  ).length

  // 统计改进中数量 (billFlag 为 5 的数据项数量)
  improvingCount.value = rows.filter((item) => item.billFlag === '5').length
}

// // 统计待处理改进数量 (billFlag 为 2 或 3 的数据项数量)
// const pendingImprovements = computed(() => {
//   if (!performanceImproveList.value) return 0
//   return performanceImproveList.value.filter(
//     (item) => item.billFlag === '2' || item.billFlag === '3'
//   ).length
// })
//
// // 统计改进中数量 (billFlag 为 5 的数据项数量)
// const improvingCount = computed(() => {
//   if (!performanceImproveList.value) return 0
//   return performanceImproveList.value.filter((item) => item.billFlag === '5').length
// })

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

const clearSelected = () => {
  // 清空选择框
  tableRef.value.clearCheckboxRow()
}

// 集中排序功能
const groupA = ref({
  name: 'site',
  pull: true, // 可以拖入
  put: true // 可以拖出
})
const groupB = ref({
  name: 'site',
  pull: true,
  put: true
})
const showSortModal = ref(false)
const columnSortList = ref([])
const selectColumnSortList = ref([])
// 设置排序按钮
function setSort() {
  const $table = tableRef.value
  const sortList = []
  // 清除之前排序状态
  $table.clearSort()
  // 设置排序
  selectColumnSortList.value.forEach((item) => {
    sortList.push({
      field: item.column.prop,
      order: item.sort ? 'asc' : 'desc'
    })
  })
  // console.log('sortList', sortList)
  $table.sort(sortList)
  showSortModal.value = false
}

// 刷新
function refresh() {
  VXETable.modal.message({ content: '正在刷新数据...', status: 'info' })
  getList()
}

const refreshing = ref(false)

function refreshAchievement() {
  if (!performanceImproveList.value || performanceImproveList.value.length === 0) {
    VXETable.modal.message({ content: '暂无数据需要刷新', status: 'info' })
    return
  }

  // 设置刷新状态，防止重复点击
  refreshing.value = true

  VXETable.modal.message({ content: '正在刷新达成情况...', status: 'info' })

  refreshAchievements(performanceImproveList.value)
    .then((response) => {
      VXETable.modal.message({ content: '刷新成功', status: 'success' })
      getList() // 刷新表格数据
    })
    .catch((error) => {
      console.error('刷新达成情况失败:', error)
      VXETable.modal.message({ content: '刷新失败', status: 'error' })
    })
    .finally(() => {
      // 操作完成后恢复状态
      refreshing.value = false
    })
}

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

  // listPerformanceImprove(queryParam).then((response) => {
  //   console.log('查询列表的参数', queryParam)
  //   performanceImproveList.value = response.rows
  //   total.value = response.total
  //   loading.value = false
  // })
  deptlistPerformanceImprove(queryParam).then((response) => {
    console.log('OA查询列表的值', response)
    performanceImproveList.value = response.rows
    total.value = response.total
    loading.value = false

    // 在这里计算统计值（只在初始化时计算一次）
    if (pendingImprovements.value === 0 && improvingCount.value === 0) {
      calculateStatsOnce(response.rows)
    }
  })
}

// 搜索按钮操作
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}
// 重置按钮操作
function resetQuery() {
  // 重置所有 queryParams 字段
  Object.keys(queryParams.value).forEach((key) => {
    queryParams.value[key] = null
  })
  // 特殊处理分页参数
  queryParams.value.pageNum = 1
  queryParams.value.pageSize = 20
  handleQuery()
}

// 审批连预览
const currentRow = ref({})
const showFlowPreview = ref(false)
function handleClick(row) {
  currentRow.value = row
  const { flowInstanceId } = currentRow.value
  showFlowPreview.value = !!flowInstanceId
  if (!flowInstanceId) {
    VXETable.modal.message({ content: '此流程未开始暂不支持查看', status: 'error' })
  }
}

// 跳转到绩效改进计划审批页面
function goToApprovalPage(row) {
  // 根据billFlag值跳转到不同页面
  if (row.billFlag === '2') {
    router.push({
      name: 'PerformanceLeaderApproval',
      params: {
        id: row.id
      },
      query: {
        identity: '主任',
        businessId: row.improveNumber,
        taskId: row.taskId,
        taskNodeId: row.taskNodeId,
        createByOa: row.createByOa,
        createByTxt: row.createByTxt,
        createTimeOa: row.createTimeOa
      }
    })
  } else if (row.billFlag === '3') {
    router.push({
      name: 'PerformanceManagerApproval',
      params: {
        id: row.id
      },
      query: {
        identity: '经理',
        businessId: row.improveNumber,
        taskId: row.taskId,
        taskNodeId: row.taskNodeId,
        createByOa: row.createByOa,
        createByTxt: row.createByTxt,
        createTimeOa: row.createTimeOa
      }
    })
  }
}

// 跳转到详情页面(根据billFlag值决定跳转到哪个详情页)
function goToDetailPage(row) {
  // 根据billFlag值跳转到不同页面
  if (row.billFlag === '4') {
    // billFlag为4时，跳转到经理审批页面
    router.push({
      name: 'PerformanceManagerApproval',
      params: {
        id: row.id
      },
      query: {
        identity: '只读'
      }
    })
  } else if (row.billFlag === '9') {
    // billFlag为9时，跳转到审核详情页面
    router.push({
      name: 'performanceConfirmImprove',
      params: {
        id: row.id
      },
      query: {
        identity: '只读'
      }
    })
  }
}

function handlePendingClick() {
  // 重置所有 queryParams 字段
  Object.keys(queryParams.value).forEach((key) => {
    queryParams.value[key] = null
  })
  // 设置分页参数为默认值
  queryParams.value.pageNum = 1
  queryParams.value.pageSize = 500
  // 设置 billFlags 包含 2 和 3
  queryParams.value.billFlags = ['2', '3']
  // 执行查询
  handleQuery()
}

function handleImprovingClick() {
  // 重置所有 queryParams 字段
  Object.keys(queryParams.value).forEach((key) => {
    queryParams.value[key] = null
  })
  // 设置分页参数为默认值
  queryParams.value.pageNum = 1
  queryParams.value.pageSize = 500
  // 设置 billFlags 为 5
  queryParams.value.billFlags = ['5']
  // 执行查询
  handleQuery()
}

const showIdentitySelectModal = ref(false)
const selectedIdentity = ref('')
const currentRowForIdentity = ref(null)
// 跳转到详情页面(结果确认)
function goToImproveConfirmPage(row) {
  // 检查用户权限
  const hasLeaderPermission = checkPermi(['work:performanceImprove:leader'])
  const hasManagerPermission = checkPermi(['work:performanceImprove:manager'])

  console.log('权限检查结果:', hasLeaderPermission, hasManagerPermission)

  // 根据权限设置身份参数
  if (hasLeaderPermission && hasManagerPermission) {
    // 如果两个权限都有，显示选择模态框
    currentRowForIdentity.value = row
    showIdentitySelectModal.value = true
    return
  }

  let identity = ''
  if (hasLeaderPermission) {
    identity = '主任'
  } else if (hasManagerPermission) {
    identity = '经理'
  } else {
    identity = '只读'
  }

  // 使用路由跳转并传递数据
  navigateToConfirmPage(row, identity)
}

// 用户选择身份后的处理函数
function handleIdentitySelect() {
  if (!selectedIdentity.value) {
    VXETable.modal.message({ content: '请选择身份', status: 'warning' })
    return
  }

  navigateToConfirmPage(currentRowForIdentity.value, selectedIdentity.value)
  showIdentitySelectModal.value = false
  selectedIdentity.value = ''
  currentRowForIdentity.value = null
}

// 实际的路由跳转函数
function navigateToConfirmPage(row, identity) {
  router.push({
    name: 'performanceConfirmImprove',
    params: {
      id: row.id
    },
    query: {
      identity
    }
  })
}

// 取消身份选择
function cancelIdentitySelect() {
  showIdentitySelectModal.value = false
  selectedIdentity.value = ''
  currentRowForIdentity.value = null
}

// 下载模板操作
function importTemplate() {
  proxy.download(
    'work/performanceImprove/importTemplate',
    {},
    `PerformanceImprove_template_${new Date().getTime()}.xlsx`
  )
}
// 文件上传中处理
const handleFileUploadProgress = () => {
  upload.isUploading = true
}
// 文件上传成功处理
const handleFileSuccess = (response, file) => {
  upload.open = false
  upload.isUploading = false
  proxy.$refs.uploadRef.handleRemove(file)
  proxy.$alert(
    `<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>${response.msg}</div>`,
    '导入结果',
    { dangerouslyUseHTMLString: true }
  )
  getList()
}
// 提交上传文件
function submitFileForm() {
  proxy.$refs.uploadRef.submit()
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
  min-width: 200px;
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
.identity-select-modal {
  padding: 20px;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.modal-header {
  text-align: center;
  margin-bottom: 20px;

  h3 {
    margin: 0 0 10px 0;
    color: #333;
    font-size: 18px;
  }

  p {
    margin: 0;
    color: #666;
    font-size: 14px;
  }
}

.identity-options {
  display: flex;
  justify-content: center;
  gap: 30px;
  flex: 1;
  align-items: center;
}

.identity-option {
  text-align: center;
  padding: 15px;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid #e0e0e0;
  background-color: #fafafa;
  width: 100px;

  &:hover {
    border-color: #409eff;
    background-color: #f0f8ff;
    transform: translateY(-3px);
    box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
  }

  &.active {
    border-color: #409eff;
    background-color: #ecf5ff;
    box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
  }
}

.option-icon {
  font-size: 32px;
  margin-bottom: 10px;
}

.option-label {
  font-size: 16px;
  font-weight: 500;
  color: #333;
}

.modal-footer {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-top: 20px;
}
</style>
