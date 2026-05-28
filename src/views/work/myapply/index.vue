<template>
  <div class="app-container">
    <!--查询表单-->
    <vxe-form
      :data="queryParams"
      v-show="showSearch"
      title-align="right"
      title-width="100"
      @submit="handleQuery"
      @reset="resetQuery"
    >
      <vxe-form-item title="提单日期" field="proposalDate" :item-render="{}">
        <template #default="{ data }">
          <el-date-picker
            v-model="daterangeExamDate"
            value-format="YYYY-MM-DD"
            type="daterange"
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 210px"
          ></el-date-picker>
        </template>
      </vxe-form-item>
      <vxe-form-item title="建议类型" field="proposalTypeList" :item-render="{}">
        <template #default="{ data }">
          <vxe-select
            v-model="data.proposalTypeList"
            multiple
            placeholder="请选择"
            style="width: 250px"
            clearable
          >
            <vxe-option
              v-for="dict in suggest_type"
              :key="dict.value"
              :label="dict.label"
              :value="dict.label"
            />
          </vxe-select>
        </template>
      </vxe-form-item>
      <vxe-form-item title="单据状态" field="evaluatorResultList" :item-render="{}">
        <template #default="{ data }">
          <vxe-select
            v-model="data.evaluatorResultList"
            multiple
            placeholder="请选择"
            style="width: 250px"
            clearable
          >
            <vxe-option
              v-for="dict in evaluator_result"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </vxe-select>
        </template>
      </vxe-form-item>
      <vxe-form-item>
        <template #default>
          <vxe-button type="submit" status="primary">搜索</vxe-button>
          <vxe-button type="reset">重置</vxe-button>
        </template>
      </vxe-form-item>
    </vxe-form>

    <!--工具栏-->
    <vxe-toolbar ref="toolbarRef">
      <template #buttons>
        <el-row :gutter="10" class="mb8">
          <!-- 作废按钮：仅选中1条时启用 -->
          <el-col :span="1.5">
            <el-button plain @click="handleDelete" v-hasPermi="['work:myapply:remove']"
              >作废</el-button
            >
          </el-col>
          <el-col :span="1.5">
            <el-button
              plain
              :disabled="single"
              @click="handleUpdate"
              v-hasPermi="['work:myapply:edit']"
              >修改</el-button
            >
          </el-col>
          <el-col :span="1.5">
            <el-button plain :disabled="single" @click="handleCopy">参照发起申请</el-button>
          </el-col>
        </el-row>
      </template>
      <template #tools>
        <!--刷新-->
        <el-tooltip effect="dark" content="刷新" placement="top">
          <vxe-button class="tool-item" circle icon="vxe-icon-refresh" @click="handleQuery()" />
        </el-tooltip>
        <!--隐藏搜索-->
        <el-tooltip effect="dark" :content="showSearch ? '隐藏搜索' : '显示搜索'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-search"
            @click="showSearch = !showSearch"
          />
        </el-tooltip>
        <!--排序-->
        <el-tooltip effect="dark" :content="'排序配置'" placement="top">
          <vxe-button class="tool-item" circle icon="vxe-icon-sort" @click="onClickSort" />
        </el-tooltip>
        <!--列显隐-->
        <el-tooltip effect="dark" content="列配置" placement="top">
          <span>
            <el-popover title="列配置" :width="200" placement="left" trigger="click">
              <div class="checkbox_overflow">
                <!-- 单列拖拽 -->
                <draggable
                  v-model="columnList"
                  item-key="prop"
                  @change="getEend"
                  chosen-class="chosen"
                  force-fallback="true"
                  animation="300"
                  dragClass="dragClass"
                  ghostClass="ghostClass"
                  chosenClass="chosenClass"
                >
                  <template #item="{ element }">
                    <el-row type="flex" justify="center" align="middle">
                      <el-col :span="4" style="cursor: move">
                        <el-icon><Rank /></el-icon>
                      </el-col>
                      <el-col :span="20">
                        <vxe-checkbox
                          v-model="element.visible"
                          :content="element.label"
                          size="default"
                          :checked-value="true"
                          :unchecked-value="false"
                        >
                        </vxe-checkbox>
                      </el-col>
                    </el-row>
                  </template>
                </draggable>
              </div>
              <el-row justify="end">
                <el-button type="warning" size="small" @click="handleLayoutSet">配置模板</el-button>
                <el-button type="primary" size="small" @click="personalLayout">保存</el-button>
              </el-row>
              <!--触发按钮-->
              <template #reference>
                <vxe-button
                  class="tool-item"
                  circle
                  icon="vxe-icon-custom-column"
                  style="float: right"
                ></vxe-button>
              </template>
            </el-popover>
          </span>
        </el-tooltip>
      </template>
    </vxe-toolbar>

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
      :data="myapplyList"
      :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
      :column-config="{ resizable: true, isHover: true }"
      :row-config="{ isCurrent: true }"
      :scroll-y="{ enabled: true }"
      @checkbox-change="checkboxChange"
      @checkbox-all="selectAllCheckboxChange"
      class="mytable-scrollbar"
    >
      <vxe-column type="checkbox" width="50"></vxe-column>
      <vxe-column type="seq" width="50"></vxe-column>
      <template v-for="(column, index) of columnList" :key="index">
        <vxe-column
          v-if="column.prop === 'evaluatorResult'"
          :field="column.prop"
          :title="column.label"
          :width="column.width"
          :visible="column.visible"
          align="center"
        >
          <template #filter="{ column }">
            <vxe-input
              type="text"
              v-for="(option, index) in column.filters"
              v-model="option.data"
              @change="confirmFilterEvent(option)"
              placeholder="请输入"
              clearable
            ></vxe-input>
          </template>
          <template #default="{ row }">
            <dict-tag :options="evaluator_result" :value="row.evaluatorResult" />
          </template>
        </vxe-column>
        <vxe-column
          v-else-if="column.prop === 'billFlag'"
          :field="column.prop"
          :title="column.label"
          :width="column.width"
          :visible="column.visible"
          align="center"
        >
          <template #filter="{ column }">
            <vxe-input
              type="text"
              v-for="(option, index) in column.filters"
              v-model="option.data"
              @change="confirmFilterEvent(option)"
              placeholder="请输入"
              clearable
            ></vxe-input>
          </template>
          <template #default="{ row }">
            <dict-tag
              v-if="Number(row.evaluatorResult) === 3"
              :options="suggest_bill"
              :value="row.billFlag"
            />
          </template>
        </vxe-column>
        <vxe-column
          v-else-if="column.prop === 'suggestionNumber'"
          :field="column.prop"
          :title="column.label"
          :width="column.width"
          :visible="column.visible"
          :filters="filterOptions"
          :filter-method="filterMethod"
          :filter-reset-method="clearSelected"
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
          <template #default="{ row }">
            <el-button type="text" @click="handleTiao(row)">
              {{ row.suggestionNumber }}
            </el-button>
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
            <input
              v-for="(option, index) in column.filters"
              :key="index"
              v-model="option.data"
              @input="$panel.changeOption($event, !!option.data, option)"
              @keyup.enter="$panel.confirmFilter()"
              @change="clearSelected"
              placeholder="按回车确认筛选"
            />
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
      <el-row justify="end">
        <vxe-button status="primary" @click="setSort" class="mt10">设置排序</vxe-button>
      </el-row>
    </vxe-modal>

    <!-- 作废原因弹窗（纯输入框，无表单结构） -->
    <el-dialog v-model="deleteReasonModal" title="填写作废原因" width="500px">
      <el-input
        v-model="form.deletedReason"
        type="textarea"
        :rows="5"
        placeholder="请详细填写作废原因"
        style="width: 100%; margin-bottom: 16px"
      ></el-input>
      <template #footer>
        <el-button @click="deleteReasonModal = false">取消</el-button>
        <el-button type="primary" @click="confirmDelete">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Myapply">
import { listMyapply, getMyapply, delMyapply, addMyapply, updateMyapply } from '@//api/work/myapply'
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from 'vuedraggable'
import { listSeleUser, deptTreeSelect } from '@/api/system/user'
import { getlayout, saveLayoutDept, saveLayoutPersonal } from '@//api/system/layout'
import {
  getCurrentInstance,
  nextTick,
  onMounted,
  onBeforeUnmount,
  reactive,
  ref,
  toRefs
} from 'vue'
import { getDept, listDept } from '@//api/system/dept'
import { getToken } from '@//utils/auth'
import { useRouter } from 'vue-router'
// 导入 Element Plus 必要组件
import { ElDialog, ElInput, ElButton } from 'element-plus'

const { proxy } = getCurrentInstance()
const tableRef = ref()
const toolbarRef = ref()
const myapplyList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(false)
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref('')
const showDetail = ref(false)
const { suggest_type, evaluator_result, suggest_bill } = proxy.useDict(
  'suggest_type',
  'evaluator_result',
  'suggest_bill'
)
const daterangeExamDate = ref([])
const seleuserLi = ref(undefined)
const router = useRouter()
// 显隐列相关配置
const showLayoutSet = ref(false)
// 列信息
const columnList = ref([
  {
    label: '循环名称',
    prop: 'loopName',
    width: '200',
    visible: true
  },
  {
    label: '建议单号',
    prop: 'suggestionNumber',
    width: '200',
    visible: true
  },
  {
    label: '关联建议单号',
    prop: 'relateSuggestionNumber',
    width: '200',
    visible: true
  },
  {
    label: '建议类型',
    prop: 'proposalType',
    width: '200',
    visible: true
  },
  {
    label: '现状',
    prop: 'situationDesc',
    width: '200',
    visible: true
  },
  {
    label: '建议方案',
    prop: 'proposal',
    width: '200',
    visible: true
  },
  {
    label: '提单日期',
    prop: 'proposalDate',
    width: '200',
    visible: true
  },
  {
    label: '单据状态',
    prop: 'evaluatorResult',
    width: '200',
    visible: true
  },
  {
    label: '评估结果',
    prop: 'billFlag',
    width: '200',
    visible: true
  },
  {
    label: '评估人',
    prop: 'evaluator',
    width: '200',
    visible: true
  },
  {
    label: '评估日期',
    prop: 'evaluateDate',
    width: '200',
    visible: true
  }
])
// 用户导入参数
const upload = reactive({
  open: false,
  title: '',
  isUploading: false,
  updateSupport: 0,
  headers: { Authorization: `Bearer ${getToken()}` },
  url: `${import.meta.env.VITE_APP_BASE_API}/work/myapply/importData`
})
// 表单相关参数
const data = reactive({
  form: {
    deletedReason: '' // 作废原因字段
  },
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    applicant: null,
    applicantDept: null,
    proposalDate: null,
    proposalType: null,
    evaluatorResult: null,
    deptList: [],
    proposalTypeList: [],
    evaluatorResultList: []
  },
  formRules: {}
})
const { queryParams, form, formRules } = toRefs(data)

// 作废相关配置
const deleteReasonModal = ref(false) // 作废弹窗显示状态
const currentDeleteId = ref('') // 存储当前要作废的单条ID

/**
 * 核心方法
 */
nextTick(() => {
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

// 初始化页面布局
function initLayout() {
  getlayout('work_myapply').then((res) => {
    if (res.msg !== null && res.msg !== undefined) {
      const list = JSON.parse(res.msg)
      for (let i = 0; i < columnList.value.length; i += 1) {
        if (list.some((item) => item.prop === columnList.value[i].prop) === false) {
          list.push(columnList.value[i])
        }
      }
      columnList.value = list
    }
    initColumnSort()
  })
}

// 个人级别布局
function personalLayout() {
  saveLayoutPersonal(JSON.stringify(columnList.value), 'work_myapply')
    .then(() => {
      VXETable.modal.message({ content: '个人布局保存成功', status: 'success' })
      showLayoutSet.value = false
    })
    .catch((error) => {
      VXETable.modal.confirm({ content: error, status: 'error' })
    })
  initColumnSort()
}

// 部门级别布局
const deptOptions = ref([])
const layout = reactive({
  layoutDeptId: null
})
function handleLayoutSet() {
  showLayoutSet.value = true
  listDept().then((response) => {
    deptOptions.value = proxy.handleTree(response.data, 'deptId')
  })
}
function departmentLayout() {
  getDept(layout.layoutDeptId).then((res) => {
    VXETable.modal.confirm(`模板配置层级为 ${res.data.deptName}`).then(() => {
      saveLayoutDept(JSON.stringify(columnList.value), 'work_myapply', layout.layoutDeptId)
        .then(() => {
          VXETable.modal.message({ content: '部门布局保存成功', status: 'success' })
          showLayoutSet.value = false
        })
        .catch((error) => {
          VXETable.modal.confirm({ content: error, status: 'error' })
          showLayoutSet.value = false
        })
    })
  })
  initColumnSort()
}

// 列顺序拖拽事件
const getEend = () => {
  loading.value = true
  loading.value = false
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
    option.checked = true
    $table.updateData()
  }
}

const clearSelected = () => {
  tableRef.value.clearCheckboxRow()
}

// 集中排序功能
const groupA = ref({
  name: 'site',
  pull: true,
  put: true
})
const groupB = ref({
  name: 'site',
  pull: true,
  put: true
})
const showSortModal = ref(false)
const columnSortList = ref([])
const selectColumnSortList = ref([])
function onClickSort() {
  showSortModal.value = true
}
function initColumnSort() {
  columnSortList.value = []
  columnList.value.forEach((item) => {
    if (item.visible === true) {
      columnSortList.value.push({
        column: item,
        sort: true
      })
    }
  })
}
function setSort() {
  const $table = tableRef.value
  const sortList = []
  $table.clearSort()
  selectColumnSortList.value.forEach((item) => {
    sortList.push({
      field: item.column.prop,
      order: item.sort ? 'asc' : 'desc'
    })
  })
  $table.sort(sortList)
  showSortModal.value = false
}

// 查询列表
function getList() {
  loading.value = true
  resetSingleMultiple()
  clearSelected()
  queryParams.value.params = {}
  if (daterangeExamDate.value != null && daterangeExamDate.value !== '') {
    queryParams.value.params.beginExamDate = daterangeExamDate.value[0]
    queryParams.value.params.endExamDate = daterangeExamDate.value[1]
  }
  listMyapply(queryParams.value).then((response) => {
    myapplyList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    suggestionNumber: null,
    ownerId: null,
    applicant: null,
    applicantDept: null,
    applicantGroup: null,
    applicantUsercode: null,
    relateSuggestionNumber: null,
    situationDesc: null,
    proposal: null,
    proposalDate: null,
    processNumber: null,
    documentNumber: null,
    loopName: null,
    proposalType: null,
    stdFileName: null,
    isInterVersion: null,
    changeType: null,
    systemRelated: null,
    exterSysname: null,
    coursewareName: null,
    evaluator: null,
    evaluateDate: null,
    evaluatorResult: null,
    billFlag: null,
    rejectionReason: null,
    background: null,
    requireSummary: null,
    expectProfit: null,
    profitType: null,
    jiraNo: null,
    isManagerApproved: null,
    dueDate: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    remark: null,
    version: null,
    isDeleted: null,
    deletedReason: '' // 重置时清空作废原因
  }
}

// 搜索按钮操作
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

// 重置按钮操作
function resetQuery() {
  daterangeExamDate.value = []
  handleQuery()
}

// 修改按钮操作
function handleUpdate() {
  reset()
  // 1. 先判断是否选中1条数据
  if (checkedRows.value.length !== 1) {
    VXETable.modal.message({ content: '请选择一条数据进行作废', status: 'warning' })
    return
  }

  const targetRow = checkedRows.value[0]
  const { suggestionNumber } = targetRow
  const evaluatorResult = targetRow?.evaluatorResult
  console.log('evaluatorResult', evaluatorResult)
  router.push({
    path: '/work/mysuggest/editApply',
    query: {
      suggestionNumber,
      evaluatorResult
    }
  })
}

// 跳转按钮操作
function handleTiao(row) {
  reset()
  const { suggestionNumber } = row
  const { evaluatorResult } = row
  router.push({
    path: '/work/mysuggest/editApply',
    query: {
      suggestionNumber,
      evaluatorResult
    }
  })
}

// 参照发起功能
function handleCopy() {
  if (checkedRows.value.length !== 1) {
    VXETable.modal.message({ content: '请选择一条数据进行作废', status: 'warning' })
    return
  }
  const targetRow = checkedRows.value[0]
  const { id } = targetRow

  router.push({
    path: '/work/mysuggest/createApply',
    query: {
      id
    }
  })
}

// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    updateMyapply(form.value)
      .then(() => {
        VXETable.modal.message({ content: '修改成功', status: 'success' })
        open.value = false
        getList()
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
      .finally(() => {
        submitLoading.value = false
      })
  } else {
    addMyapply(form.value)
      .then(() => {
        VXETable.modal.message({ content: '新增成功', status: 'success' })
        open.value = false
        getList()
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
      .finally(() => {
        submitLoading.value = false
      })
  }
}

// 打开作废弹窗（单条作废）
function handleDelete() {
  // 1. 先判断是否选中1条数据
  if (checkedRows.value.length !== 1) {
    VXETable.modal.message({ content: '请选择一条数据进行作废', status: 'warning' })
    return
  }

  // 2. 获取选中行数据，判断 evaluatorResult 是否为 1（已作废）
  const selectedRow = checkedRows.value[0]
  const { evaluatorResult } = selectedRow

  // 3. 统一处理：转为数字类型（兼容字符串"1"、数字1、数组[1]）
  let isAlreadyDeleted = false
  if (Array.isArray(evaluatorResult)) {
    // 数组场景：判断是否包含数字1（兼容数组元素是字符串"1"的情况）
    isAlreadyDeleted = evaluatorResult.some((res) => Number(res) === 1)
  } else {
    // 非数组场景：转为数字后判断是否等于1（兼容字符串"1"和数字1）
    isAlreadyDeleted = Number(evaluatorResult) === 1
  }

  // 4. 已作废则提示，阻止后续操作
  if (isAlreadyDeleted) {
    VXETable.modal.message({ content: '该申请已作废，不可重复作废', status: 'warning' })
    return
  }

  // 5. 未作废则继续打开弹窗
  currentDeleteId.value = selectedRow.id
  form.value.deletedReason = '' // 清空原有原因
  deleteReasonModal.value = true
}

// 确认作废（核心修改）
function confirmDelete() {
  const reason = form.value.deletedReason?.trim()
  if (!reason) {
    VXETable.modal.message({ content: '请填写作废原因', status: 'warning' })
    return
  }

  const deleteParams = {
    id: currentDeleteId.value,
    deletedReason: reason // 传递作废原因
  }

  delMyapply(deleteParams)
    .then(() => {
      VXETable.modal.message({ content: '作废成功', status: 'success' })
      deleteReasonModal.value = false
      form.value.deletedReason = ''
      currentDeleteId.value = ''
      getList()
    })
    .catch((error) => {
      VXETable.modal.confirm({
        content: `作废失败：${error.message || '未知错误'}`,
        status: 'error'
      })
    })
}

// 表格高度动态变化
const tableHeight = ref(500)
const calculateFirstSectionHeight = () => {
  const windowHeight = window.innerHeight
  const offset = 250
  tableHeight.value = `${windowHeight - offset}px`
}

// 查询用户下拉选项
function getUserSelet() {
  listSeleUser().then((response) => {
    seleuserLi.value = response.data
  })
}

/** 查询部门下拉树结构 */
function getDeptTree() {
  deptTreeSelect().then((response) => {
    deptOptions.value = response.data
  })
}

// 生命周期
onMounted(() => {
  initLayout()
  getList()
  getUserSelet()
  getDeptTree()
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
/*定义要拖拽元素的样式*/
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
</style>
