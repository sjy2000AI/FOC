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
      <vxe-form-item title="瑕疵单据号" field="processNumber" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.processNumber"
            placeholder="请输入瑕疵单据号"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="发生时间" field="approveTime" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input v-model="data.approveTime" placeholder="日期选择" type="date"></vxe-input>
        </template>
      </vxe-form-item>
      <vxe-form-item title="循环名称" field="loopName" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.loopName"
            placeholder="请输入循环名称"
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
      <vxe-form-item title="费用(投入)小类" field="costClass" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.costClass"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="错误类型" field="issueType" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.issueType"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="退单大类" field="backBigType" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.backBigType"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="流程状态" field="statusCategory" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.statusCategory"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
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
    <div class="statistics-toolbar-container">
      <!-- 瑕疵待办统计信息 -->
      <div class="defect-statistics">
        <span style="margin-left: 20px; color: #ff2e2e; font-weight: bold"
          >瑕疵待办 {{ total }}单，</span
        >
        <span style="margin-left: 20px; color: #ff2e2e; font-weight: bold"
          >超期 {{ overdueCount }} 单</span
        >
        <span style="margin-left: 40px; color: #4672c4; letter-spacing: 1px; font-weight: bold"
          >本月瑕疵 {{ monthFlawStandard }} 标准单,</span
        >
        <span style="margin-left: 20px; color: #4672c4; letter-spacing: 1px; font-weight: bold"
          >瑕疵率 {{ defectRate }}% ,</span
        >
        <span style="margin-left: 20px; color: #4672c4; letter-spacing: 1px; font-weight: bold"
          >本日瑕疵 {{ todayFlawStandard }} 标准单</span
        >
      </div>
      <vxe-button
        type="button"
        @click="getDocumentByxc"
        style="margin-left: 20px"
        v-hasPermi="['work:flawpending:getflaw']"
        >排查瑕疵</vxe-button
      >
      <!--工具栏-->
      <vxe-toolbar ref="toolbarRef" style="flex: 1; background-color: #f9f9f9">
        <template #tools>
          <!--导出-->
          <el-tooltip effect="dark" :content="'导出'" placement="top">
            <vxe-button
              class="tool-item"
              circle
              icon="vxe-icon-download"
              @click="handleExport"
              v-hasPermi="['work:flawpending:export']"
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
      :data="flawpendingList"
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
          :field="column.prop"
          :title="column.label"
          :width="column.width"
          :visible="column.visible"
          :filters="filterOptions"
          :filter-method="filterMethod"
          align="center"
          sortable
        >
          <!-- 自定义 processNumber 单元格渲染 -->
          <template #default="{ row }" v-if="column.prop === 'processNumber'">
            <el-button type="text" @click="handleJumpToAppeal(row)">
              {{ row.processNumber }}
            </el-button>
          </template>

          <!-- 自定义 isQualityAccident 单元格渲染 -->
          <template #default="{ row }" v-else-if="column.prop === 'isQualityAccident'">
            <span>{{
              row.isQualityAccident === '1' ? '是' : row.isQualityAccident === '0' ? '否' : ''
            }}</span>
          </template>

          <!-- 默认渲染其他字段 -->
          <template #default="{ row }" v-else>
            <span>{{ row[column.prop] }}</span>
          </template>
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
      <vxe-column title="审批进度" fixed="right" width="100">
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

    <!-- 审批预览 -->
    <FlowPreviewDrawer
      :businessId="currentRow.processNumber"
      :flowInstanceId="currentRow.flowInstanceId"
      v-model="showFlowPreview"
    />
  </div>
</template>

<script setup name="Flawpending">
import { listMyFlawpending, getDocumentXcCount } from '@//api/work/flawpending'
import FlowPreviewDrawer from '@//views/work/QualityCycleRegistration/FlowPreviewDrawer.vue'
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from 'vuedraggable'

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
import { getDocumentXc } from '@//api/work/epmpendingflow'
import { useRouter } from 'vue-router'
import { getByDocumentNumberFlaw } from '@//api/work/epmpending'

const router = useRouter()
const { proxy } = getCurrentInstance()
const tableRef = ref()
const toolbarRef = ref()
const flawpendingList = ref([])
const loading = ref(true)
const showSearch = ref(false)
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
// 显隐列相关配置
const showLayoutSet = ref(false)
// 审核岗瑕疵单量
// 超期单量
const overdueCount = ref('')
// 本月瑕疵标准单
const monthFlawStandard = ref('')
// 本日瑕疵标准单
const todayFlawStandard = ref('')
// 瑕疵率
const defectRate = ref('')
// 列信息
const columnList = ref([
  {
    label: '瑕疵单据号',
    prop: 'processNumber',
    width: '200',
    visible: true
  },
  {
    label: '退单原因/问题描述',
    prop: 'backComm',
    width: '416',
    visible: true
  },
  {
    label: '质量事故',
    prop: 'isQualityAccident',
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
    label: '费用(投入)小类',
    prop: 'costClass',
    width: '200',
    visible: true
  },
  {
    label: '发生时间',
    prop: 'approveTime',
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
  url: `${import.meta.env.VITE_APP_BASE_API}/work/flawpending/importData`
})
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    ownerId: null,
    currentNodeId: null,
    approveComment: null,
    approveRes: null,
    loopName: null,
    loopDetail: null,
    loopTime: null,
    businessSegment: null,
    myDept: null,
    loopOccurDate: null,
    loopRecorder: null,
    loopSource: null,
    documentNumber: null,
    approveTime: null,
    operationStep: null,
    operationAction: null,
    documentType: null,
    processNumber: null,
    processType: null,
    businessType: null,
    costClass: null,
    documentRisk: null,
    issueType: null,
    issueDesc: null,
    involvedAmount: null,
    payee: null,
    operationPostFirst: null,
    operationPostSecond: null,
    operationPostThird: null,
    operationPostGroupFirst: null,
    operationPostGroupSecond: null,
    operationPostGroupThird: null,
    isOperationPostAppeal: null,
    appealId: null,
    appealReason: null,
    appealType: null,
    isDirectorApproveAppeal: null,
    directorOpinion: null,
    isFinalApproveAppeal: null,
    finalOpinion: null,
    isOperationLoop: null,
    loopIssueMajorType: null,
    loopIssueMidType: null,
    loopIssueMinorType: null,
    isPerfAssess: null,
    incPerfMonth: null,
    isQualityAccident: null,
    backBigType: null,
    backSmallType: null,
    backComm: null,
    qualityAccidentReportNo: null,
    lossAmount: null,
    isFirstCorrectRecur: null,
    impactElimMeasures: null,
    impactElimCompleteDate: null,
    improveMeasures: null,
    ameliorationResp: null,
    estFinishDate: null,
    statusCategory: null,
    isTrained: null,
    trainMaterials: null,
    trainDate: null,
    trainRefPath: null,
    isOptStd: null,
    auditStdReleaseNo: null,
    stdChangeContent: null,
    stdRelTraMaterial: null,
    isSysOptim: null,
    sysOptimJiraNo: null,
    isMgtSuggestion: null,
    mgtSuggestionStatus: null,
    actualDoneDate: null,
    qualityInspector: null,
    inspectionDate: null,
    inspectionOutcome: null,
    billFlag: null
  },
  formRules: {
    isDeleted: [{ required: true, message: '是否删除 1表示是 0表示否不能为空' }]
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
  getlayout('work_flawpending').then((res) => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), 'work_flawpending')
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
      saveLayoutDept(JSON.stringify(columnList.value), 'work_flawpending', layout.layoutDeptId)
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

// 瑕疵排查
function getDocumentByxc() {
  getDocumentXc().then((response) => {
    console.log('response', response)
  })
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
  listMyFlawpending(queryParams.value).then((response) => {
    console.log('response', response)
    flawpendingList.value = response.rows
    total.value = response.total
    loading.value = false
  })
  getDocumentXcCount().then((res) => {
    console.log('res', res)
    overdueCount.value = res.data.overdueCount
    monthFlawStandard.value = res.data.monthFlawStandard
    todayFlawStandard.value = res.data.todayFlawStandard
    defectRate.value = res.data.defectRate
  })
}

// 跳转参数
const pushTimes = ref()
const isCvm1 = ref()
const isCvm2 = ref()
function handleJumpToAppeal(row) {
  console.log('row', row.documentNumber)
  const { id } = row
  if (!id) {
    VXETable.modal.message({ content: 'ID为空，无法跳转', status: 'warning' })
    return
  }

  if (row.appealTime === '1') {
    // 跳转到瑕疵申诉页面（当前窗口）
    router.push({
      name: 'auditFlawpendingAppeal',
      params: { id: encodeURIComponent(id) }
    })
  } else {
    // 跳转到瑕疵二次申诉页面（当前窗口）
    router.push({
      name: 'auditSecondpendingAppeal',
      params: { id: encodeURIComponent(id) }
    })
  }
  // 异步请求获取参数
  getByDocumentNumberFlaw(row.documentNumber).then((response) => {
    // 更新状态
    pushTimes.value = response.data.pushTimes
    isCvm1.value = response.data.isCvm1
    isCvm2.value = response.data.isCvm2

    // 构建路径参数
    const pathParams = [pushTimes.value, row.documentNumber, isCvm1.value, isCvm2.value, '1'].join(
      '/'
    )

    const currentUrl = `/work/FlawpendingAppeal/auditFlawpendingAppeal/${id}` // 当前页面URL
    const targetUrl = `/work/checkpoint-turnover/index/${pathParams}?fromUrl=${encodeURIComponent(currentUrl)}`

    // 尝试在右侧屏幕打开新窗口
    openWindowOnRightScreen(targetUrl)
  })
}

// 辅助函数：尝试在右侧屏幕打开窗口
async function openWindowOnRightScreen(url) {
  const currentWindow = window
  const currentScreen = currentWindow.screen

  let displays = []
  if (window.screen.isExtended && window.getScreenDetails) {
    try {
      const screenDetails = await window.getScreenDetails()
      displays = screenDetails.screens
    } catch (error) {
      console.error('无法获取多显示器信息:', error)
    }
  }

  if (displays.length > 1) {
    const currentDisplay =
      displays.find(
        (display) =>
          currentWindow.screenX >= display.left &&
          currentWindow.screenX < display.left + display.width &&
          currentWindow.screenY >= display.top &&
          currentWindow.screenY < display.top + display.height
      ) || displays[0]

    const rightDisplay = displays.find(
      (display) => display.left === currentDisplay.left + currentDisplay.width
    )

    if (rightDisplay) {
      // 尝试在右侧屏幕打开窗口
      const { width } = rightDisplay // 使用整个屏幕宽度
      const { height } = rightDisplay // 使用整个屏幕高度
      const { left } = rightDisplay
      const { top } = rightDisplay

      const features = `width=${width},height=${height},left=${left},top=${top},toolbar=no,location=no,directories=no,status=no,menubar=no,scrollbars=yes,resizable=yes`

      const newWindow = window.open(url, '_blank', features)

      // 如果窗口成功打开，尝试使其全屏
      if (newWindow) {
        // 等待窗口加载完成
        newWindow.addEventListener('load', () => {
          try {
            // 尝试使用全屏API
            if (newWindow.document.documentElement.requestFullscreen) {
              newWindow.document.documentElement.requestFullscreen()
            } else if (newWindow.document.documentElement.mozRequestFullScreen) {
              // Firefox
              newWindow.document.documentElement.mozRequestFullScreen()
            } else if (newWindow.document.documentElement.webkitRequestFullscreen) {
              // Chrome, Safari
              newWindow.document.documentElement.webkitRequestFullscreen()
            } else if (newWindow.document.documentElement.msRequestFullscreen) {
              // IE/Edge
              newWindow.document.documentElement.msRequestFullscreen()
            }

            // 如果全屏API失败，尝试调整窗口大小
            newWindow.moveTo(left, top)
            newWindow.resizeTo(width, height)
          } catch (error) {
            console.error('无法设置全屏:', error)
            // 回退方案：调整窗口大小
            newWindow.moveTo(left, top)
            newWindow.resizeTo(width, height)
          }
        })

        return newWindow
      }
    }
  }

  // 备选方案：在当前屏幕打开并尝试全屏
  const newWindow = window.open(url, '_blank')

  if (newWindow) {
    newWindow.addEventListener('load', () => {
      try {
        if (newWindow.document.documentElement.requestFullscreen) {
          newWindow.document.documentElement.requestFullscreen()
        } else if (newWindow.document.documentElement.mozRequestFullScreen) {
          newWindow.document.documentElement.mozRequestFullScreen()
        } else if (newWindow.document.documentElement.webkitRequestFullscreen) {
          newWindow.document.documentElement.webkitRequestFullscreen()
        } else if (newWindow.document.documentElement.msRequestFullscreen) {
          newWindow.document.documentElement.msRequestFullscreen()
        }
      } catch (error) {
        console.error('无法设置全屏:', error)
      }
    })
  }

  return newWindow
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    ownerId: null,
    currentNodeId: null,
    approveComment: null,
    approveRes: null,
    loopName: null,
    loopDetail: null,
    loopTime: null,
    businessSegment: null,
    myDept: null,
    loopOccurDate: null,
    loopRecorder: null,
    loopSource: null,
    documentNumber: null,
    approveTime: null,
    operationStep: null,
    operationAction: null,
    documentType: null,
    processNumber: null,
    processType: null,
    businessType: null,
    costClass: null,
    documentRisk: null,
    issueType: null,
    issueDesc: null,
    involvedAmount: null,
    payee: null,
    operationPostFirst: null,
    operationPostSecond: null,
    operationPostThird: null,
    operationPostGroupFirst: null,
    operationPostGroupSecond: null,
    operationPostGroupThird: null,
    isOperationPostAppeal: null,
    appealId: null,
    appealReason: null,
    appealType: null,
    isDirectorApproveAppeal: null,
    directorOpinion: null,
    isFinalApproveAppeal: null,
    finalOpinion: null,
    isOperationLoop: null,
    loopIssueMajorType: null,
    loopIssueMidType: null,
    loopIssueMinorType: null,
    isPerfAssess: null,
    incPerfMonth: null,
    isQualityAccident: null,
    backBigType: null,
    backSmallType: null,
    backComm: null,
    qualityAccidentReportNo: null,
    lossAmount: null,
    isFirstCorrectRecur: null,
    impactElimMeasures: null,
    impactElimCompleteDate: null,
    improveMeasures: null,
    ameliorationResp: null,
    estFinishDate: null,
    statusCategory: null,
    isTrained: null,
    trainMaterials: null,
    trainDate: null,
    trainRefPath: null,
    isOptStd: null,
    auditStdReleaseNo: null,
    stdChangeContent: null,
    stdRelTraMaterial: null,
    isSysOptim: null,
    sysOptimJiraNo: null,
    isMgtSuggestion: null,
    mgtSuggestionStatus: null,
    actualDoneDate: null,
    qualityInspector: null,
    inspectionDate: null,
    inspectionOutcome: null,
    billFlag: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    remark: null,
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
  handleQuery()
}

// 导出按钮操作
function handleExport() {
  queryParams.value.billFlag = '0'
  proxy.download(
    'work/flawpending/flawExport',
    {
      ...queryParams.value
    },
    `瑕疵待办数据导出_${new Date().getTime()}.xlsx`
  )
}

// 导入按钮操作
function handleImport() {
  upload.title = '瑕疵代办导入'
  upload.open = true
}
// 下载模板操作
function importTemplate() {
  proxy.download(
    'work/flawpending/importTemplate',
    {},
    `Flawpending_template_${new Date().getTime()}.xlsx`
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
.statistics-toolbar-container {
  display: flex;
  align-items: center; /* 垂直居中 */
  justify-content: space-between; /* 统计信息和工具栏分开两边贴边 */
  padding: 10px 0;
  background-color: #f9f9f9;
  border-bottom: 1px solid #eee;
  flex-wrap: wrap; /* 自动换行以适配小屏幕 */
}
.defect-statistics {
  font-size: 14px;
  color: #666;
  display: flex;
  align-items: center;
  flex-wrap: wrap; /* 文字过多时自动换行 */
}
</style>
