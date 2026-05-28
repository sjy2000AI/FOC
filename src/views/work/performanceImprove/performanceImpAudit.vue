<template>
  <div class="app-container">
    <!-- 统计卡片区域 -->
    <div class="stats-card-group">
      <div class="stats-card" @click="filterByBillFlag('5')">
        <div class="stats-title">改进中</div>
        <div class="stats-number">{{ improvingCount }}</div>
      </div>
      <div class="stats-card" @click="filterByBillFlag('9')">
        <div class="stats-title">历史改进记录</div>
        <div class="stats-number">{{ historyCount }}</div>
      </div>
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
        :row-config="{ isCurrent: true, height: 'auto' }"
        :scroll-y="{ enabled: true }"
        @checkbox-change="checkboxChange"
        @checkbox-all="selectAllCheckboxChange"
        class="mytable-scrollbar"
      >
        <template v-for="(column, index) of columnList" :key="index">
          <vxe-column
            v-if="column.prop === 'improveNumber'"
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            align="center"
            sortable
          >
            <template #default="{ row }">
              <!-- 将改进计划单号变为可点击链接 -->
              <a href="javascript:void(0)" class="link-text" @click="handleJumpToDetail(row.id)">
                {{ row.improveNumber }}
              </a>
            </template>
          </vxe-column>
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

          <!-- 特殊处理 phaseGoalCompletion 列，支持换行展示 -->
          <vxe-column
            v-else-if="column.prop === 'phaseGoalCompletion'"
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            :filters="filterOptions"
            :filter-method="filterMethod"
            align="center"
            sortable
          >
            <template #default="{ row }">
              <div class="phase-goal-content">
                <pre class="phase-goal-text">{{ row.phaseGoalCompletion }}</pre>
              </div>
            </template>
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

          <!-- 特殊处理 performanceImprovementPhase 列，支持换行展示 -->
          <vxe-column
            v-else-if="column.prop === 'performanceImprovementPhase'"
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            :filters="filterOptions"
            :filter-method="filterMethod"
            align="center"
            sortable
          >
            <template #default="{ row }">
              <div class="phase-goal-content">
                <pre class="phase-goal-text">{{ row.performanceImprovementPhase }}</pre>
              </div>
            </template>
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

          <!-- 特殊处理 improvementOutcome 列，支持换行展示 -->
          <vxe-column
            v-else-if="column.prop === 'improvementOutcome'"
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            :filters="filterOptions"
            :filter-method="filterMethod"
            align="center"
            sortable
          >
            <template #default="{ row }">
              <div class="phase-goal-content">
                <pre class="phase-goal-text">{{ row.improvementOutcome }}</pre>
              </div>
            </template>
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
    <!-- 遮罩层 -->
    <div v-if="refreshing" class="loading-overlay">
      <div class="loading-spinner">
        <div class="spinner"></div>
        <p>正在刷新达成情况，请稍候...</p>
      </div>
    </div>
  </div>
</template>

<script setup name="PerformanceImprove">
import { listPerformanceImprove, refreshAchievements } from '@/api/work/performanceImprove'
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from 'vuedraggable'

import {
  getCurrentInstance,
  nextTick,
  onMounted,
  onBeforeUnmount,
  reactive,
  ref,
  toRefs
} from 'vue'
import { getToken } from '@//utils/auth'
import DictTag from '@//components/DictTag/index.vue'
import { useRouter } from 'vue-router'
import { getUserProfile } from '@//api/system/user'

const { proxy } = getCurrentInstance()
const tableRef = ref()
const toolbarRef = ref()
const router = useRouter()
const performanceImproveList = ref([])
const loading = ref(true)
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const { work_performance_improve_dept, work_performance_improve_billflag } = proxy.useDict(
  'work_performance_improve_dept',
  'work_performance_improve_billflag'
)
// 显隐列相关配置
const showLayoutSet = ref(false)
// 列信息
const columnList = ref([
  {
    label: '改进计划单号',
    prop: 'improveNumber',
    width: '150',
    visible: true
  },
  {
    label: '考核周期',
    prop: 'evaluationCycle',
    width: '120',
    visible: true
  },
  {
    label: '单据类型',
    prop: 'documentTypeDesc',
    width: '150',
    visible: true
  },
  {
    label: '不达标项目',
    prop: 'nonCompliantItem',
    width: '150',
    visible: true
  },
  {
    label: '当前状态',
    prop: 'billFlag',
    width: '120',
    visible: true
  },
  {
    label: '绩效改进阶段',
    prop: 'performanceImprovementPhase',
    width: '224',
    visible: true
  },
  {
    label: '阶段达成情况',
    prop: 'phaseGoalCompletion',
    width: '250',
    visible: true
  },
  {
    label: '改进结果',
    prop: 'improvementOutcome',
    width: '300',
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
const { queryParams, form } = toRefs(data)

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

// 添加过滤方法
function filterByBillFlag(billFlag) {
  // 设置分页参数为默认值
  queryParams.value.pageNum = 1
  queryParams.value.pageSize = 500
  queryParams.value.billFlags = billFlag
  handleQuery()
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

const improvingCount = ref(0)
const historyCount = ref(0)
// 一次性计算统计数据
function calculateStatsOnce(rows) {
  // 统计改进中数量 (billFlag 为 5 的数据项数量)
  improvingCount.value = rows.filter((item) => item.billFlag === '5').length

  // 统计历史改进记录数量 (billFlag 为 9 的数据项数量)
  historyCount.value = rows.filter((item) => item.billFlag === '9').length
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

// 跳转到详情页
function handleJumpToDetail(id) {
  router.push({
    name: 'performanceImpAuditDetail',
    params: {
      id
    }
  })
}

// 查询列表
function getList() {
  loading.value = true
  // 重刷一遍single和multiple
  resetSingleMultiple()
  // 清空表格选择框
  clearSelected()

  // 获取用户信息并设置ownerId
  getUserProfile()
    .then((response) => {
      const user = response.data
      queryParams.value.ownerId = user.userCode
      queryParams.value.billFlags = ['5', '9']
      listPerformanceImprove(queryParams.value).then((res) => {
        performanceImproveList.value = res.rows
        total.value = res.total
        loading.value = false

        // 在这里计算统计值（只在初始化时计算一次）
        if (improvingCount.value === 0 && historyCount.value === 0) {
          calculateStatsOnce(res.rows)
        }
      })
    })
    .catch(() => {
      // 如果获取用户信息失败，仍然执行查询
      listPerformanceImprove(queryParams.value).then((response) => {
        performanceImproveList.value = response.rows
        total.value = response.total
        loading.value = false
      })
    })
  // listPerformanceImprove(queryParams.value).then((response) => {
  //   console.log('参数', queryParams.value)
  //   performanceImproveList.value = response.rows
  //   total.value = response.total
  //   loading.value = false
  // })
}

const refreshing = ref(false)

// 在组件方法中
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

// 搜索按钮操作
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}
// 重置按钮操作
function resetQuery() {
  handleQuery()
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

// 刷新
function refresh() {
  VXETable.modal.message({ content: '正在刷新数据...', status: 'info' })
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

onMounted(() => {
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

.link-text {
  color: #409eff;
  text-decoration: underline;
  cursor: pointer;
  &:hover {
    color: #66b1ff;
  }
}

.loading-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.3);
  z-index: 9999;
  display: flex;
  justify-content: center;
  align-items: center;
}

.loading-spinner {
  background: white;
  padding: 30px;
  border-radius: 8px;
  text-align: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #409eff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 15px;
}

@keyframes spin {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

// 阶段目标完成情况内容样式
.phase-goal-content {
  text-align: left;
  padding: 8px;
  height: 100%;
  overflow: auto;
}

.phase-goal-text {
  white-space: pre-wrap; // 保留换行符并自动换行
  word-wrap: break-word; // 长单词或URL地址换行到下一行
  word-break: break-all; // 允许在任意字符间换行
  margin: 0;
  padding: 0;
  font-size: 12px;
  line-height: 1.4;
  color: #606266;
  font-family: inherit;
}

// 如果需要在表格单元格内显示滚动条
:deep(.vxe-table--body .vxe-cell) {
  overflow: visible;
}
</style>
