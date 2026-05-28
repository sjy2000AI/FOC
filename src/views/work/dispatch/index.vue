<!-- eslint-disable camelcase -->
<!-- eslint-disable camelcase -->
<!-- eslint-disable vue/no-unused-vars -->
<!-- eslint-disable vue/valid-v-for -->
<template>
  <div class="app-container">
    <el-card class="common-card">
      <!--查询表单-->
      <vxe-form
        :data="queryParams"
        v-show="showSearch"
        title-align="right"
        title-width="100"
        @submit="handleQuery"
        @reset="resetQuery"
      >
        <vxe-form-item title="派单日期从" field="startDate" :span="8" :item-render="{}">
          <vxe-input
            v-model="queryParams.startDate"
            placeholder="日期选择"
            type="date"
            clearable
          ></vxe-input>
        </vxe-form-item>
        <vxe-form-item title="派单日期至" field="endDate" :span="8" :item-render="{}">
          <vxe-input
            v-model="queryParams.endDate"
            placeholder="日期选择"
            type="date"
            clearable
          ></vxe-input>
        </vxe-form-item>
        <vxe-form-item title="公司代码" field="companyCode" :span="8" :item-render="{}">
          <vxe-input v-model="queryParams.companyCode" placeholder="请输入" clearable></vxe-input>
        </vxe-form-item>
        <vxe-form-item title="流程类型" field="peocessTypeDesc" :span="8" :item-render="{}">
          <vxe-input
            v-model="queryParams.peocessTypeDesc"
            placeholder="请输入"
            clearable
          ></vxe-input>
        </vxe-form-item>
        <vxe-form-item title="业务单据号" field="documentNumber" :span="8" :item-render="{}">
          <vxe-input
            v-model="queryParams.documentNumber"
            placeholder="请输入"
            clearable
          ></vxe-input>
        </vxe-form-item>
        <vxe-form-item title="单据类型" field="documentTypeDesc" :span="8" :item-render="{}">
          <vxe-input
            v-model="queryParams.documentTypeDesc"
            placeholder="请输入"
            clearable
          ></vxe-input>
        </vxe-form-item>
        <vxe-form-item title="业务类型" field="businessTypeDesc" :span="8" :item-render="{}">
          <vxe-input
            v-model="queryParams.businessTypeDesc"
            placeholder="请输入"
            clearable
          ></vxe-input>
        </vxe-form-item>
        <vxe-form-item title="费用投入小类" field="costTypeDesc" :span="8" :item-render="{}">
          <vxe-input v-model="queryParams.costTypeDesc" placeholder="请输入" clearable></vxe-input>
        </vxe-form-item>
        <vxe-form-item title="申请人" field="userCode" :span="8" :item-render="{}">
          <vxe-input v-model="queryParams.userCode" placeholder="请输入" clearable></vxe-input>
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
        <template #tools>
          <!--导出-->
          <el-tooltip effect="dark" :content="'导出'" placement="top">
            <vxe-button
              class="tool-item"
              circle
              icon="vxe-icon-download"
              @click="handleExport"
              v-hasPermi="['work:dispatch:downDispatch']"
            />
          </el-tooltip>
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
          <!--                    <el-tooltip effect="dark" :content="'排序配置'" placement="top">-->
          <!--                        <vxe-button class="tool-item" circle icon="vxe-icon-sort" @click="onClickSort" />-->
          <!--                    </el-tooltip>-->
          <!--列显隐-->
          <el-tooltip effect="dark" content="列布局配置" placement="top">
            <span>
              <el-popover title="列布局配置" :width="200" placement="left" trigger="click">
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
                      <el-row type="flex" justify="center" align="middle" class="item">
                        <el-col :span="2">
                          <el-icon><Rank /></el-icon>
                        </el-col>
                        <el-col :span="22">
                          <vxe-checkbox
                            v-model="element.visible"
                            :content="element.label"
                            size="default"
                            :checked-value="true"
                            :unchecked-value="false"
                            class="checkbox_item"
                          ></vxe-checkbox>
                        </el-col>
                      </el-row>
                    </template>
                  </draggable>
                </div>
                <el-row justify="end">
                  <el-button type="warning" size="small" @click="handleLayoutSet"
                    >配置模板</el-button
                  >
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
        :height="tableHeight"
        ref="tableRef"
        align="center"
        :loading="loading"
        :data="taskList"
        :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
        :column-config="{ resizable: true, isHover: true }"
        :row-config="{ isCurrent: true }"
        :scroll-y="{ enabled: true }"
        @checkbox-change="checkboxChange"
        @checkbox-all="selectAllCheckboxChange"
        class="mytable-scrollbar"
      >
        <vxe-column type="seq" width="50"></vxe-column>
        <template v-for="(column, index) of columnList" :key="index">
          <vxe-column
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            :filters="filterOptions"
            :filter-method="filterMethod"
            :filter-reset-method="clearSelected"
            align="center"
          >
            <template #filter="{ $panel, column }">
              <el-input
                      clearable
                      v-for="(option, index) in column.filters"
                      :key="index"
                      v-model="option.data"
                      @input="$panel.changeOption($event, !!option.data, option)"
                      @keyup.enter.native="$panel.confirmFilter()"
                      @change="clearSelected"
                      placeholder="按回车确认筛选"
              ></el-input>
            </template>
          </vxe-column>
        </template>
      </vxe-table>
    </el-card>
    <!--页面模板配置-->
    <vxe-modal
      v-model="showLayoutSet"
      title="配置页面布局模板"
      width="500"
      min-width="500"
      resize
      show-zoom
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
      width="800"
      min-width="800"
      height="500"
      min-height="500"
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
  </div>
</template>

<script setup name="DispatchTotal">
import VXETable from 'vxe-table'
import draggable from 'vuedraggable'
import XEUtils from 'xe-utils'
import { getlayout, saveLayoutDept, saveLayoutPersonal } from '@//api/system/layout'
import { getCurrentInstance, nextTick, onBeforeUnmount, onMounted, reactive, ref, toRefs } from 'vue'
import { getDept, listDept } from '@//api/system/dept'
import { getDispatchList } from '@//api/work/taskDispatch'

const { proxy } = getCurrentInstance()
const tableRef = ref()
const toolbarRef = ref()

const taskList = ref([])
const loading = ref(true)
const showSearch = ref(true)
const single = ref(true)
const multiple = ref(true)
const daterangeExamDate = ref([])
// 显隐列相关配置
const showLayoutSet = ref(false)
// 列信息
const columnList = ref([
  {
    label: '单据类型',
    prop: 'document_type_desc',
    width: '200',
    visible: true
  },
  {
    label: '派单/加急时间',
    prop: 'create_time',
    width: '200',
    visible: true
  },
  {
    label: '派单人',
    prop: 'user_nickname',
    width: '200',
    visible: true
  },
  {
    label: '事由',
    prop: 'reason',
    width: '200',
    visible: true
  },
  {
    label: '公司代码',
    prop: 'company_code',
    width: '200',
    visible: true
  },
  {
    label: '公司名称',
    prop: 'company_desc',
    width: '200',
    visible: true
  },
  {
    label: '业务单号',
    prop: 'document_number',
    width: '200',
    visible: true
  },
  {
    label: '流程类型',
    prop: 'peocess_type_desc',
    width: '200',
    visible: true
  },
  {
    label: '业务类型',
    prop: 'business_type_desc',
    width: '200',
    visible: true
  },
  {
    label: '费用投入小类',
    prop: 'cost_type_desc',
    width: '200',
    visible: true
  },
  // {
  //   label: '申请人',
  //   prop: 'applicant_desc',
  //   width: '200',
  //   visible: true
  // },
  {
    label: '提单人',
    prop: 'submitter_desc',
    width: '200',
    visible: true
  },
  {
    label: '优先级',
    prop: 'document_level',
    width: '200',
    visible: true
  },
  {
    label: '急单原因',
    prop: 'urgent_reason',
    width: '200',
    visible: true
  },
  {
    label: '轮次',
    prop: 'push_times',
    width: '200',
    visible: true
  }
])

// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    userCode: '',
    companyCode: '',
    peocessTypeDesc: '',
    documentTypeDesc: '',
    costTypeDesc: '',
    businessTypeDesc: '',
    documentNumber: '',
    startDate: '',
    endDate: ''
  }
})
const { queryParams } = toRefs(data)

/**
 * 方法
 */
onMounted(() => {
  // const newDate = new Date()
  // const oneDay = new Date(newDate.getFullYear(), newDate.getMonth(), 1)
  // queryParams.value.endDate = formDate(newDate)
  // queryParams.value.startDate = formDate(oneDay)
  daterangeExamDate.value.push(queryParams.value.startDate)
  daterangeExamDate.value.push(queryParams.value.endDate)
  // 初始化自定义布局
  initLayout()
})

/* const formDate = (date) => {
  const year = date.getFullYear()
  const mo = (date.getMonth() + 1).toString().padStart(2, '0')
  const day = date.getDate().toString().padStart(2, '0')
  return `${year}-${mo}-${day}`
} */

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
function selectAllCheckboxChange(checked) {
  checkedRows.value = checked.records
  single.value = checkedRows.value.length !== 1
  multiple.value = !checkedRows.value.length
}
// 初始化页面布局
function initLayout() {
  getlayout('work_Dispatchnew').then((res) => {
    // 查询到了用户自定义布局
    if (res.msg !== null && res.msg !== undefined) {
      // 将布局json赋值给checkedColumnList
      const list = JSON.parse(res.msg)
      // 检查是否有后来新加的列
      for (let i = 0; i < columnList.value.length; i += 1) {
        if (list.some((item) => item.prop === columnList.value[i].prop) === false) {
          list.push(columnList.value[i])
        }
      }
      columnList.value = list
    }
    // 未查询到用户自定义布局，用原始布局即可
    initColumnSort()
  })
}
// 个人级别布局
function personalLayout() {
  saveLayoutPersonal(JSON.stringify(columnList.value), 'work_Dispatchnew')
    .then(() => {
      VXETable.modal.message({ content: '个人布局保存成功', status: 'success' })
      showLayoutSet.value = false
    })
    .catch((error) => {
      // 提交失败后，建议用confirm框提示
      VXETable.modal.confirm({ content: error, status: 'error' })
    })
  initColumnSort()
}
// 部门级别布局
const deptOptions = ref([])
const layout = reactive({
  // 布局模板对应的部门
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
      // 发送配置到后端
      saveLayoutDept(JSON.stringify(columnList.value), 'work_Dispatchnew', layout.layoutDeptId)
        .then(() => {
          VXETable.modal.message({ content: '部门布局保存成功', status: 'success' })
          showLayoutSet.value = false
        })
        .catch((error) => {
          // 提交失败后，建议用confirm框提示
          VXETable.modal.confirm({ content: error, status: 'error' })
          showLayoutSet.value = false
        })
    })
  })
  initColumnSort()
}
// 列顺序拖拽后的事件
const getEend = () => {
  loading.value = true
  // console.log(columnList.value);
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

const clearSelected = (column) => {
    // 清空选择框
    try {
        column.options[0].data = ''
    } catch (e) {
    }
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

// 查询列表
function getList() {
  loading.value = true
  getDispatchList(queryParams.value).then((response) => {
    taskList.value = response.data
    loading.value = false
  })
}

// 搜索按钮操作
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}
// 重置按钮操作
function resetQuery() {
  queryParams.value.startDate = []
  queryParams.value.endDate = []
  queryParams.value.companyCode = []
  queryParams.value.peocessTypeDesc = []
  queryParams.value.documentNumber = []
  queryParams.value.documentTypeDesc = []
  queryParams.value.businessTypeDesc = []
  queryParams.value.costTypeDesc = []
  queryParams.value.userCode = []
  handleQuery()
}
// 导出按钮操作
function handleExport() {
  proxy.download(
    '/work/dispatch/downDispatch',
    {
      ...queryParams.value
    },
    `急单报表_${new Date().getTime()}.xlsx`
  )
}

function getCurDate() {
  // 填写时间默认值为当前时间
  const currentDate = new Date().toISOString().slice(0, 10)
  let targetDate = new Date();
  targetDate.setMonth(targetDate.getMonth() - 1);
  if (targetDate.getDate() > new Date(targetDate.getFullYear(), targetDate.getMonth() + 1, 0).getDate()) {
    // 获取上个月最后一天的日期
    targetDate.setDate(0);
  }
  targetDate = targetDate.toISOString().slice(0, 10);
  loading.value = false
  queryParams.value.startDate = targetDate
  queryParams.value.endDate = currentDate
  getList()
}

// 表格高度动态变化
const tableHeight = ref(500)
const calculateFirstSectionHeight = () => {
  // 获取当前窗口的高度
  const windowHeight = window.innerHeight;
  // 偏移量，即需要减去的像素值
  const offset = 300;
  //转换为字符串，并添加单位 'px'，将
  tableHeight.value = `${windowHeight - offset}px`;
  //打印高度
  console.log(tableHeight.value);
}

onMounted(() => {
  // 调用 calculateFirstSectionHeight 函数来计算并更新第一部分的 高
  calculateFirstSectionHeight();
  // 使用 window.addEventListener 监听窗口大小变化事件，在窗口大小发生变化时自动重新计算和更新第一部分的高度。
  window.addEventListener('resize', calculateFirstSectionHeight);
})

onBeforeUnmount(() => {
  // 取消监听窗口大小变化事件，以避免出现内存泄漏。
  window.removeEventListener('resize', calculateFirstSectionHeight);
})

getCurDate()
</script>

<style lang="scss" scoped>
.common-card {
  margin-bottom: 20px;
  border: 0px;
  border-radius: 10px;
  padding: 10px;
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
/* 滚动条样式 */
</style>
