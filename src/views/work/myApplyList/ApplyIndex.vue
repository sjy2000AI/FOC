<template>
  <div class="app-container">
    <!--查询表单-->
    <vxe-form
      :data="queryParams"
      v-show="showSearch"
      title-align="right"
      title-width="120"
      @submit="handleQuery"
      @reset="resetQuery"
    >
      <vxe-form-item title="单据号" field="suggestionNumber" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.suggestionNumber"
            placeholder="请输入"
            clearable
            style="width: 250px"
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="业务类型" field="proposalTypeList" :item-render="{}">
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
      <vxe-form-item title="评估人" field="evaluator" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.evaluator"
            placeholder="请输入"
            clearable
            style="width: 250px"
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="任务创建日期" field="proposalDate" :item-render="{}">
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
      <vxe-form-item>
        <template #default>
          <vxe-button type="submit" status="primary">搜索</vxe-button>
          <vxe-button type="reset">重置</vxe-button>
        </template>
      </vxe-form-item>
    </vxe-form>

    <div class="order-statistics">
      <div class="order-count-container">
        <div class="order-count-and-progress">
          <span class="claimable-text">
            <strong
              >待办任务(<strong>{{ total }}</strong
              >)</strong
            >
          </span>
        </div>
      </div>
    </div>
    <!--工具栏-->
    <vxe-toolbar ref="toolbarRef">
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
      :edit-config="{ trigger: 'click', mode: 'cell' }"
      @checkbox-change="checkboxChange"
      @checkbox-all="selectAllCheckboxChange"
      class="mytable-scrollbar"
    >
      <vxe-column type="checkbox" width="50"></vxe-column>
      <vxe-column type="seq" width="50"></vxe-column>
      <template v-for="(column, index) of columnList" :key="index">
        <!-- suggestionNumber 列 -->
        <vxe-column
          v-if="column.prop === 'suggestionNumber'"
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

        <!-- remark 列 -->
        <vxe-column
          v-else-if="column.prop === 'remark'"
          :field="column.prop"
          :title="column.label"
          :width="column.width || 350"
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

          <template #default="{ row }">
            <div class="remark-edit-container">
              <div class="edit-wrap" v-if="editingRowId === row.id">
                <div class="input-with-icon">
                  <el-input
                    v-model="tempRemark"
                    clearable
                    @keyup.enter="handleManualSave(row)"
                    @blur="handleEditBlur(row)"
                  />
                  <el-button
                    style="margin-left: 10px; width: 5px"
                    type="success"
                    :icon="Check"
                    @click="handleManualSave(row)"
                    plain
                  />
                </div>
              </div>
              <span v-else @click="enterEditMode(row)" style="cursor: pointer">
                {{ row.remark || '无' }}
              </span>
            </div>
          </template>
        </vxe-column>

        <vxe-column
          v-else-if="column.prop === 'proposalType'"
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
            <div style="padding: 10px; width: 220px">
              <select
                :value="column.filters && column.filters.length > 0 ? column.filters[0].data : ''"
                @change="
                  (e) => {
                    const value = e.target.value
                    // 确保filters数组存在
                    if (!column.filters || column.filters.length === 0) {
                      column.filters = [{ data: '' }]
                    }
                    // 更新筛选数据
                    column.filters[0].data = value
                    // 通知面板筛选状态改变
                    $panel.changeOption(e, !!value, column.filters[0])
                    // 确认筛选
                    $panel.confirmFilter()
                  }
                "
                style="width: 100%; padding: 5px; border-radius: 4px; border: 1px solid #dcdfe6"
              >
                <option value="">全部</option>
                <option value="审核标准变更">审核标准变更</option>
                <option value="作业标准变更">作业标准变更</option>
                <option value="系统优化建议">系统优化建议</option>
                <option value="培训课件建议">培训课件建议</option>
                <option value="管理建议">管理建议</option>
              </select>
            </div>
          </template>
          <template #default="{ row }">
            <!-- 判断：如果是审核标准变更，则拼接内外版本标识 -->
            <span v-if="row.proposalType === '审核标准变更'">
              {{ row.proposalType }}-{{ row.isInterVersion === 1 ? '内部' : '外部' }}
            </span>
            <!-- 其他情况，直接显示原始值 -->
            <span v-else>
              {{ row.proposalType }}
            </span>
          </template>
        </vxe-column>

        <!-- 其他列 -->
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

    <!-- 作废原因弹窗 -->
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

<script setup name="MyapplyList">
import {
  listMyapply,
  getMyapply,
  delMyapply,
  addMyapply,
  updateMyapply,
  updateRemarkApi,
  listDeptApply
} from '@//api/work/myapply'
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
import { ElDialog, ElInput, ElButton, ElMessage } from 'element-plus'
import { Check, Rank, Sort } from '@element-plus/icons-vue'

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
const { suggest_type, evaluator_result } = proxy.useDict('suggest_type', 'evaluator_result')
const daterangeExamDate = ref([])
const seleuserLi = ref(undefined)
const router = useRouter()

const showLayoutSet = ref(false)
const columnList = ref([
  { label: '单据号', prop: 'suggestionNumber', width: '200', visible: true },
  { label: '备注', prop: 'remark', width: '300', visible: true },
  { label: '业务类型', prop: 'proposalType', width: '200', visible: true },
  { label: '任务主题', prop: 'taskTitle', width: '200', visible: true },
  { label: '评估人', prop: 'evaluator', width: '200', visible: true },
  { label: '任务创建日期', prop: 'proposalDate', width: '200', visible: true }
])

const upload = reactive({
  open: false,
  title: '',
  isUploading: false,
  updateSupport: 0,
  headers: { Authorization: `Bearer ${getToken()}` },
  url: `${import.meta.env.VITE_APP_BASE_API}/work/myapply/importData`
})

const data = reactive({
  form: { deletedReason: '' },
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

const deleteReasonModal = ref(false)
const currentDeleteId = ref('')

const editingRowId = ref(null)
const tempRemark = ref('')

const enterEditMode = (row) => {
  editingRowId.value = row.id
  tempRemark.value = row.remark || ''
}

const handleManualSave = async (row) => {
  if (tempRemark.value === row.remark) {
    editingRowId.value = null
    return
  }
  try {
    await updateRemarkApi({ id: row.id, remark: tempRemark.value.trim() })
    row.remark = tempRemark.value.trim()
    editingRowId.value = null
    ElMessage.success('备注保存成功')
  } catch (error) {
    ElMessage.error(`保存失败：${error.message || '网络异常'}`)
  }
}

const handleEditBlur = (row) => {
  setTimeout(() => {
    editingRowId.value = null
  }, 200)
}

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

function initLayout() {
  getlayout('work_myapply').then((res) => {
    if (res.msg) {
      const list = JSON.parse(res.msg)
      columnList.value = columnList.value.map((item) => {
        const find = list.find((i) => i.prop === item.prop)
        return find || item
      })
    }
    initColumnSort()
  })
}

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

const deptOptions = ref([])
const layout = reactive({ layoutDeptId: null })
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
        })
    })
  })
  initColumnSort()
}

const getEend = () => {
  loading.value = true
  loading.value = false
}

// ✅ 修复筛选逻辑（支持业务类型多选）
const filterOptions = ref([{ data: '' }])
const filterMethod = ({ option, row, column }) => {
  if (option.data) {
    return XEUtils.toValueString(row[column.field])
      .toUpperCase()
      .includes(option.data.toUpperCase())
  }
  return true
}

const clearSelected = () => {
  tableRef.value.clearCheckboxRow()
}

const groupA = ref({ name: 'site', pull: true, put: true })
const groupB = ref({ name: 'site', pull: true, put: true })
const showSortModal = ref(false)
const columnSortList = ref([])
const selectColumnSortList = ref([])
function onClickSort() {
  showSortModal.value = true
}
function initColumnSort() {
  columnSortList.value = []
  columnList.value.forEach((item) => {
    if (item.visible) {
      columnSortList.value.push({ column: item, sort: true })
    }
  })
}
function setSort() {
  const $table = tableRef.value
  const sortList = []
  $table.clearSort()
  selectColumnSortList.value.forEach((item) => {
    sortList.push({ field: item.column.prop, order: item.sort ? 'asc' : 'desc' })
  })
  $table.sort(sortList)
  showSortModal.value = false
}

function getList() {
  loading.value = true
  resetSingleMultiple()
  clearSelected()
  queryParams.value.params = {}
  if (daterangeExamDate.value) {
    queryParams.value.params.beginExamDate = daterangeExamDate.value[0]
    queryParams.value.params.endExamDate = daterangeExamDate.value[1]
  }
  listDeptApply(queryParams.value).then((response) => {
    myapplyList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

function reset() {
  form.value = { deletedReason: '' }
}

function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

function resetQuery() {
  daterangeExamDate.value = []
  handleQuery()
}

function handleUpdate(row) {
  const selectedRows = row ? [row] : checkedRows.value
  if (selectedRows.length !== 1) {
    VXETable.modal.message({ content: '请选择一条数据进行修改', status: 'warning' })
    return
  }
  const targetRow = selectedRows[0]
  if (targetRow.evaluatorResult != 0) {
    VXETable.modal.message({ content: '该申请不可修改', status: 'warning' })
    return
  }
  router.push({
    path: '/work/mysuggest/editApply',
    query: { suggestionNumber: targetRow.suggestionNumber }
  })
}

function handleTiao(row) {
  if (!row || !row.suggestionNumber || !row.proposalType) {
    ElMessage.warning('参数不完整，无法跳转')
    return
  }
  reset()
  let targetPath = ''
  console.log('row.proposalType', row.proposalType)
  if (row.proposalType === '审核标准变更') {
    targetPath = '/work/myApplyList/auditDeptApply'
  } else if (row.proposalType === '系统优化建议') {
    targetPath = '/work/myApplyList/sysDeptApply'
  } else {
    ElMessage.warning(`暂不支持${row.proposalType}类型`)
    return
  }
  router.push({
    path: targetPath,
    query: {
      suggestionNumber: encodeURIComponent(row.suggestionNumber),
      taskId: row.taskId || '',
      taskNodeId: row.taskNodeId || '',
      taskNodeName: row.taskNodeName || ''
    }
  })
}

function handleCopy(row) {
  const selectedRows = row ? [row] : checkedRows.value
  if (selectedRows.length !== 1) {
    VXETable.modal.message({ content: '请选择一条数据进行参照发起', status: 'warning' })
    return
  }
  router.push({ path: '/work/mysuggest/createApply', query: { id: selectedRows[0].id } })
}

const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id) {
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

function handleDelete() {
  if (checkedRows.value.length !== 1) {
    VXETable.modal.message({ content: '请选择一条数据进行作废', status: 'warning' })
    return
  }
  const selectedRow = checkedRows.value[0]
  const isDeleted = Array.isArray(selectedRow.evaluatorResult)
    ? selectedRow.evaluatorResult.some((r) => Number(r) === 1)
    : Number(selectedRow.evaluatorResult) === 1
  if (isDeleted) {
    VXETable.modal.message({ content: '该申请已作废，不可重复作废', status: 'warning' })
    return
  }
  currentDeleteId.value = selectedRow.id
  form.value.deletedReason = ''
  deleteReasonModal.value = true
}

function confirmDelete() {
  const reason = form.value.deletedReason?.trim()
  if (!reason) {
    VXETable.modal.message({ content: '请填写作废原因', status: 'warning' })
    return
  }
  delMyapply({ id: currentDeleteId.value, deletedReason: reason })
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

const tableHeight = ref(500)
const calculateFirstSectionHeight = () => {
  tableHeight.value = `${window.innerHeight - 250}px`
}

function getUserSelet() {
  listSeleUser().then((response) => {
    seleuserLi.value = response.data
  })
}

function getDeptTree() {
  deptTreeSelect().then((response) => {
    deptOptions.value = response.data
  })
}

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
.mytable-scrollbar ::-webkit-scrollbar {
  width: 10px;
  height: 10px;
}
.mytable-scrollbar ::-webkit-scrollbar-track {
  background-color: #fff;
}
.mytable-scrollbar ::-webkit-scrollbar-thumb {
  background-color: #bfbfbf;
  border-radius: 5px;
  border: 1px solid #f1f1f1;
}
.mytable-scrollbar ::-webkit-scrollbar-thumb:hover {
  background-color: #a8a8a8;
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
}
.item {
  height: 23px;
}
.item:hover {
  background-color: #fdfdfd;
  cursor: move;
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
  transform: rotate(-90deg);
}
.input-with-icon {
  display: flex;
  align-items: center;
  width: 100%;
}
.input-with-icon .el-input {
  flex: 1;
}
.claimable-text {
  font-family: '微软雅黑', sans-serif;
  color: #4672c4;
  font-size: 16px;
}
</style>
