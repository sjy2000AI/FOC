<template>
  <div class="app-container">
    <!-- 统计卡片：质量抽检可认领 & 待办任务 -->
    <div class="stat-card mb10" @click="handleGoToTaskList">
      <span class="stat-label">质量抽检可认领</span>
      <span class="stat-value">(0)</span>
      <span class="stat-separator">，</span>
      <span class="stat-label">待办任务</span>
      <span class="stat-value">({{ total }})</span>
      <a href="javascript:" class="stat-link">
        <el-icon><ArrowRight /></el-icon>
      </a>
    </div>
    <!--查询表单-->
    <vxe-form
      :data="queryParams"
      v-show="showSearch"
      title-align="right"
      title-width="100"
      @submit="handleQuery"
      @reset="resetQuery"
    >
      <vxe-form-item title="抽检单据号" field="samplingTaskNo" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.samplingTaskNo"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="业务单号" field="documentNumber" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.documentNumber"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="单据类型" field="documentType" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.documentType"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="流程类型" field="businessTypeDesc" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.businessTypeDesc"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="单据金额" field="totalAmount" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.totalAmount"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="单据风险等级" field="documentRisk" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.documentRisk"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="费用小类" field="costTypeDesc" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.costTypeDesc"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="业务单据审批日期" field="approveTimeRange" :span="12" :item-render="{}">
        <template #default="{ data }">
          <el-date-picker
            v-model="data.approveTimeRange"
            placeholder="请选择日期范围"
            type="daterange"
            @change="handleApproveTimeChange"
            @input="handleApproveTimeChange"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="任务创建日期" field="createTimeRange" :span="12" :item-render="{}">
        <template #default="{ data }">
          <el-date-picker
            v-model="data.createTimeRange"
            placeholder="请选择日期范围"
            type="daterange"
            @change="handleCreateTimeChange"
            @input="handleCreateTimeChange"
          />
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
          <el-col :span="1.5">
            <el-button
              type="primary"
              plain
              icon="WindPower"
              @click="onClaimDoc"
              :loading="claimLoading"
              v-hasPermi="['work:qualitySamplingApproval:claimDocument']"
              >认领单据</el-button
            >
          </el-col>
        </el-row>
      </template>
      <template #tools>
        <!--导出-->
        <el-tooltip effect="dark" :content="'导出'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-download"
            @click="handleExport"
            v-hasPermi="['work:qualitySamplingApproval:export']"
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
      :data="qualitySamplingInfoList"
      :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
      :column-config="{ resizable: true, isHover: true }"
      :row-config="{ isCurrent: true }"
      :scroll-y="{ enabled: true }"
      :edit-config="{ trigger: 'click', mode: 'cell', showStatus: true }"
      keep-source
      @edit-closed="editClosedEvent"
      @checkbox-change="checkboxChange"
      @checkbox-all="selectAllCheckboxChange"
      class="mytable-scrollbar"
    >
      <vxe-column type="checkbox" width="50"></vxe-column>
      <vxe-column type="seq" width="50"></vxe-column>
      <template v-for="(column, index) of columnList" :key="index">
        <vxe-column
          v-if="column.prop === 'businessRemark'"
          :field="column.prop"
          :title="column.label"
          :width="column.width"
          :visible="column.visible"
          :filters="filterOptions"
          :filter-method="filterMethod"
          :filter-reset-method="clearSelected"
          align="center"
          sortable
          :edit-render="{}"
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
          <template #edit="{ row }">
            <vxe-input v-model="row.businessRemark" type="text"></vxe-input>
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
          <!-- 定义抽检单据号为可点击链接 -->
          <template #default="{ row }" v-if="column.prop === 'samplingTaskNo'">
            <el-link type="primary" @click="handleJumpToApproval(row.samplingTaskNo, row)">
              {{ row.samplingTaskNo }}
            </el-link>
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
  </div>
</template>

<script setup name="QualitySamplingInfo">
import {
  listQualitySamplingInfo,
  getQualitySamplingInfo,
  delQualitySamplingInfo,
  addQualitySamplingInfo,
  updateQualitySamplingInfo,
  listQualitySamplingPendingInfo
} from '@/api/work/qualitySamplingInfo'
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from 'vuedraggable'
import { ArrowRight } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'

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
import { getByDocumentNumberFlaw } from '@//api/work/epmpending'
import {
  updateBusinessRemark,
  updatePerformanceImproveInfo
} from '@//api/work/PerformanceImproveInfo'

const { proxy } = getCurrentInstance()
const tableRef = ref()
const toolbarRef = ref()
const qualitySamplingInfoList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(false)
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref('')
const showDetail = ref(false)
// 智能审核流转所需参数（全局定义）
const pushTimes = ref()
const isCvm1 = ref()
const isCvm2 = ref()
// 加载状态（用于接口请求时的loading提示）
const jumpLoading = ref(false)
const router = useRouter()
// 显隐列相关配置
const showLayoutSet = ref(false)
// 列信息
const columnList = ref([
  {
    label: '备注',
    prop: 'businessRemark',
    width: '200',
    visible: true,
    editRender: {
      name: '$input',
      attrs: {
        type: 'text',
        placeholder: '请输入备注内容'
      }
    }
  },
  {
    label: '抽检单据号',
    prop: 'samplingTaskNo',
    width: '200',
    visible: true
  },
  {
    label: '抽检项目名称',
    prop: 'samplingProjectName',
    width: '200',
    visible: true
  },
  {
    label: '任务重点检查项',
    prop: 'taskKeyCheckitem',
    width: '200',
    visible: true
  },
  {
    label: '单据风险等级',
    prop: 'documentRisk',
    width: '200',
    visible: true
  },
  {
    label: '业务单据审批日期',
    prop: 'approveTime',
    width: '200',
    visible: true
  },
  {
    label: '业务单号',
    prop: 'documentNumber',
    width: '200',
    visible: true
  },
  {
    label: '单据类型',
    prop: 'documentType',
    width: '200',
    visible: true
  },
  {
    label: '流程类型',
    prop: 'businessTypeDesc',
    width: '200',
    visible: true
  },
  {
    label: '费用小类',
    prop: 'costTypeDesc',
    width: '200',
    visible: true
  },
  {
    label: '单据金额',
    prop: 'totalAmount',
    width: '200',
    visible: true
  },
  {
    label: '任务创建日期',
    prop: 'createTime',
    width: '200',
    visible: true
  },
  {
    label: '任务完成截止日期',
    prop: 'samplingCompletionDeadline',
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
  url: `${import.meta.env.VITE_APP_BASE_API}/work/qualitySamplingInfo/importData`
})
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
    approveTimeStartTime: null,
    approveTimeEndTime: null,
    taskCompletionDate: null,
    samplingCompletionDeadline: null,
    businessDocumentStatus: null,
    billFlag: null,
    createTime: null,
    createTimeStartTime: null,
    createTimeEndTime: null,
    remark: null,
    businessRemark: null,
    focArrTime: null,
    samplingProjectName: null,
    taskKeyCheckitem: null
  },
  formRules: {
    isDeleted: [{ required: true, message: '是否删除 1表示是 0表示否不能为空' }]
  }
})
const { queryParams, form, formRules } = toRefs(data)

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

// 编辑关闭事件处理函数 - 实现实时保存备注功能
const editClosedEvent = ({ row, column }) => {
  const $table = tableRef.value
  if ($table) {
    const { field } = column
    const cellValue = row[field]
    // 判断单元格值是否被修改
    if ($table.isUpdateByRow(row, field)) {
      // 提交修改的备注内容
      const requestBody = {
        id: row.id,
        businessRemark: row.businessRemark,
        version: row.version
      }
      updateBusinessRemark(requestBody)
        .then(() => {
          console.log('保存成功{}', requestBody)
          VXETable.modal.message({ content: '保存成功', status: 'success' })
          getList()
          $table.clearEdit()
        })
        .catch((error) => {
          VXETable.modal.message({ content: `保存失败: ${error.message}`, status: 'error' })
          $table.revertData(row) // 保存失败时回滚数据
        })
    }
  }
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
// 初始化页面布局
function initLayout() {
  getlayout('qualitySamplingApproval').then((res) => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), 'qualitySamplingApproval')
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
      saveLayoutDept(
        JSON.stringify(columnList.value),
        'qualitySamplingApproval',
        layout.layoutDeptId
      )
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

// 点击跳转到任务列表（示例：可跳转到当前页或指定路由）
function handleGoToTaskList() {
  console.log('跳转到任务列表')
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
  // 重刷一遍single和multiple
  resetSingleMultiple()
  // 清空表格选择框
  clearSelected()
  listQualitySamplingPendingInfo(queryParams.value).then((response) => {
    console.log('查询成功{}', response)
    qualitySamplingInfoList.value = response.rows
    total.value = response.total
    loading.value = false
  })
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
    samplingCompletionDeadline: null,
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
    businessRemark: null,
    version: null,
    isDeleted: null
  }
}
// 搜索按钮操作
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}
// 重置按钮操作
function resetQuery() {
  // 清空查询参数中的日期范围字段
  queryParams.value.approveTimeRange = null
  queryParams.value.createTimeRange = null

  // 清空具体的起始和结束时间字段
  queryParams.value.approveTimeStartTime = null
  queryParams.value.approveTimeEndTime = null
  queryParams.value.createTimeStartTime = null
  queryParams.value.createTimeEndTime = null
  handleQuery()
}
// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    updateQualitySamplingInfo(form.value)
      .then(() => {
        VXETable.modal.message({ content: '修改成功', status: 'success' })
        open.value = false
        getList()
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
  } else {
    addQualitySamplingInfo(form.value)
      .then(() => {
        VXETable.modal.message({ content: '新增成功', status: 'success' })
        open.value = false
        getList()
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
  }
}

// 导出按钮操作
function handleExport() {
  proxy.download(
    'work/qualitySamplingInfo/quaSamApproveExport',
    {
      ...queryParams.value
    },
    `质量抽检待办_${new Date().getTime()}.xlsx`
  )
}

const handleApproveTimeChange = (dates) => {
  if (!dates || dates.some((d) => !d)) {
    // 清空
    queryParams.value.approveTime = null
    queryParams.value.approveTimeStartTime = null
    queryParams.value.approveTimeEndTime = null
    return
  }

  const [start, end] = dates
  const formatDate = (date) => {
    const d = new Date(date)
    const y = d.getFullYear()
    const m = String(d.getMonth() + 1).padStart(2, '0')
    const day = String(d.getDate()).padStart(2, '0')
    return `${y}-${m}-${day}`
  }

  queryParams.value.approveTimeStartTime = `${formatDate(start)} 00:00:00`
  queryParams.value.approveTimeEndTime = `${formatDate(end)} 23:59:59`
}

const handleCreateTimeChange = (dates) => {
  // 兼容 null / undefined / [] / [null, null]
  const isValidDate = (d) => d instanceof Date && !isNaN(d.getTime())

  if (!dates || dates.length !== 2 || !dates.every(isValidDate)) {
    // 清空逻辑
    queryParams.value.createTimeStartTime = null
    queryParams.value.createTimeEndTime = null
    return
  }

  const [start, end] = dates
  const formatDate = (date) => {
    const y = date.getFullYear()
    const m = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return `${y}-${m}-${day}`
  }

  queryParams.value.createTimeStartTime = `${formatDate(start)} 00:00:00`
  queryParams.value.createTimeEndTime = `${formatDate(end)} 23:59:59`
}

// 点击抽检单据号，双屏打开两个页面（左屏：抽检审批页；右屏：智能审核流转页）
const handleJumpToApproval = (samplingTaskNo, row) => {
  // 基础校验
  if (!samplingTaskNo) {
    VXETable.modal.message({ content: '抽检单据号不能为空', status: 'error' })
    return
  }

  // 获取行数据中的documentNumber（业务单号）
  const documentNumber = row.documentNumber || ''
  if (!documentNumber) {
    VXETable.modal.message({ content: '业务单号不能为空，无法获取跳转参数', status: 'error' })
    return
  }

  // 显示加载状态
  jumpLoading.value = true

  // 1. 异步调用接口获取pushTimes/isCvm1/isCvm2参数
  getByDocumentNumberFlaw(documentNumber)
    .then((response) => {
      // 赋值参数
      pushTimes.value = response.data.pushTimes
      isCvm1.value = response.data.isCvm1
      isCvm2.value = response.data.isCvm2

      // 2. 左屏：当前标签页跳转到QualitySamplingApproval页面
      router.push({
        name: 'QualitySamplingApproval',
        params: { samplingTaskNo }
      })

      // 3. 右屏：打开智能审核流转页面（新窗口，定位到第二屏）
      // 构建路径参数
      const pathParams = [
        pushTimes.value,
        documentNumber, // 用行数据中的documentNumber
        isCvm1.value,
        isCvm2.value,
        '1' // 固定的最后一个参数
      ].join('/')

      // 构建完整URL（包含来源页面地址）
      const currentUrl = router.resolve({
        name: 'QualitySamplingApproval',
        params: { samplingTaskNo }
      }).href // 解析获得跳转后的路由
      const targetUrl = `/work/checkpoint-turnover/index/${pathParams}?fromUrl=${encodeURIComponent(currentUrl)}`

      openWindowOnRightScreen(targetUrl)
    })
    .catch((error) => {
      // 接口请求失败提示
      VXETable.modal.message({
        content: `获取跳转参数失败：${error.message || '接口请求异常'}`,
        status: 'error'
      })
    })
    .finally(() => {
      // 关闭加载状态
      jumpLoading.value = false
    })
}

/**
 * 尝试在右侧物理显示器打开新窗口（兼容 Chrome ≥105）
 * @param {string} url - 目标 URL
 */
async function openWindowOnRightScreen(url) {
  try {
    // 1. 检查是否支持多屏 API
    if (typeof window.getScreenDetails === 'function') {
      const screenDetails = await window.getScreenDetails()
      const displays = screenDetails.screens

      if (displays.length < 2) throw new Error('仅单屏，无法定位右侧屏幕')

      // 2. 获取当前窗口所在屏幕
      const currentWin = window
      const currentDisplay =
        displays.find(
          (d) =>
            currentWin.screenX >= d.left &&
            currentWin.screenX < d.left + d.width &&
            currentWin.screenY >= d.top &&
            currentWin.screenY < d.top + d.height
        ) || displays[0]

      // 3. 查找紧邻右侧的屏幕（left = current.left + current.width）
      const rightDisplay = displays.find(
        (d) => d.left === currentDisplay.left + currentDisplay.width
      )

      if (rightDisplay) {
        // 4. 构造窗口参数（使用物理坐标）
        const features = `width=${rightDisplay.width},height=${rightDisplay.height},
                          left=${rightDisplay.left},top=${rightDisplay.top},
                          resizable=yes,menubar=no,toolbar=no,location=no`

        const win = window.open(url, '_blank', features)
        if (win) {
          // 可选：加载后尝试全屏（需用户交互触发，此处安全）
          win.addEventListener('load', () => {
            try {
              if (win.document.documentElement.requestFullscreen) {
                win.document.documentElement.requestFullscreen()
              }
            } catch (e) {
              /* 忽略全屏失败 */
            }
          })
        } else {
          throw new Error('弹窗被拦截')
        }
        return
      }
    }

    // 5. 降级方案：在屏幕右侧区域打开（非物理右屏，但视觉上靠右）
    const w = screen.availWidth * 0.8
    const h = screen.availHeight * 0.8
    const left = screen.availLeft + screen.availWidth - w
    const top = screen.availTop

    const win = window.open(
      url,
      '_blank',
      `width=${w},height=${h},left=${left},top=${top},resizable=yes`
    )
    if (!win) throw new Error('弹窗被拦截')
  } catch (err) {
    VXETable.modal.message({
      content: `右屏打开失败：${err.message || '请检查弹窗权限'}`,
      status: 'error'
    })
  }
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
  // 初始化自定义布局
  initLayout()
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
.stat-card {
  display: flex;
  align-items: center;
  padding: 8px 16px;
  background-color: #f5f7fa;
  border-radius: 4px;
  font-size: 14px;
  color: #333;

  .stat-label {
    font-weight: 600;
    margin-right: 4px;
  }

  .stat-value {
    color: #409eff;
    font-weight: 500;
    margin: 0 4px;
  }

  .stat-separator {
    margin: 0 2px;
  }

  .stat-link {
    margin-left: auto;
    color: #409eff;
    text-decoration: none;
    cursor: pointer;
    display: inline-flex;
    align-items: center;

    &:hover {
      color: #66b1ff;
    }
  }
}
</style>
