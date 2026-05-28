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
      <vxe-form-item title="提单日期" :span="12" :item-render="{}">
        <template #default="{ data }">
          <div style="display: flex; align-items: center; gap: 10px">
            <vxe-input
              v-model="data.proposalDateStart"
              placeholder="开始日期"
              type="date"
              style="flex: 1"
              clearable
            ></vxe-input>
            <span>-</span>
            <vxe-input
              v-model="data.proposalDateEnd"
              placeholder="结束日期"
              type="date"
              style="flex: 1"
              clearable
            ></vxe-input>
          </div>
        </template>
      </vxe-form-item>
      <vxe-form-item title="单据类型" field="documentTypeList" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-select
            v-model="data.documentTypeList"
            placeholder="请选择"
            filterable
            transfer
            clearable
            multiple
          >
            <vxe-option
              v-for="(item, index) in mDataList"
              :key="index"
              :label="item.documentTypeDesc + '  ' + item.documentTypeCode"
              :value="item.documentTypeDesc"
            >
              <el-row>
                <el-col :span="16">
                  <span style="font-size: 13px">{{ item.documentTypeDesc }}</span></el-col
                >
                <el-col :span="8"
                  ><span style="color: var(--el-text-color-secondary); font-size: 13px">{{
                    item.documentTypeCode
                  }}</span></el-col
                >
              </el-row>
            </vxe-option>
          </vxe-select>
        </template>
      </vxe-form-item>
      <vxe-form-item title="业务类型" field="proposalTypeList" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-select
            v-model="data.proposalTypeList"
            placeholder="请选择"
            filterable
            transfer
            clearable
            multiple
          >
            <vxe-option
              v-for="(item, index) in businessTypeList"
              :key="index"
              :label="item.businesstypeName + '  ' + item.businesstype"
              :value="item.businesstype"
            >
              <el-row>
                <el-col :span="16">
                  <span style="font-size: 13px">{{ item.businesstypeName }}</span></el-col
                >
                <el-col :span="8"
                  ><span style="color: var(--el-text-color-secondary); font-size: 13px">{{
                    item.businesstype
                  }}</span></el-col
                >
              </el-row>
            </vxe-option>
          </vxe-select>
        </template>
      </vxe-form-item>
      <vxe-form-item title="建议单号" field="suggestionNumber" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.suggestionNumber"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="评估日期" :span="12" :item-render="{}">
        <template #default="{ data }">
          <div style="display: flex; align-items: center; gap: 10px">
            <vxe-input
              v-model="data.evaluateDateStart"
              placeholder="开始日期"
              type="date"
              style="flex: 1"
              clearable
            ></vxe-input>
            <span>-</span>
            <vxe-input
              v-model="data.evaluateDateEnd"
              placeholder="结束日期"
              type="date"
              style="flex: 1"
              clearable
            ></vxe-input>
          </div>
        </template>
      </vxe-form-item>
      <vxe-form-item title="评估结果" field="billFlagList" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-select v-model="data.billFlagList" placeholder="请选择" clearable multiple>
            <vxe-option
              v-for="dict in suggest_bill"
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
      <template #tools>
        <!--导出-->
        <el-tooltip effect="dark" :content="'导出'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-download"
            @click="handleExport"
            v-hasPermi="['work:improvementSuggestionReport:export']"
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
      :data="improvementSuggestionReportList"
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
          <template #default="{ row }">
            <dict-tag
              v-if="column.prop === 'evaluatorResult'"
              :options="evaluator_result"
              :value="row.evaluatorResult"
            />
            <dict-tag
              v-else-if="column.prop === 'billFlag'"
              :options="suggest_bill"
              :value="
                row.evaluatorResult === '3' || row.evaluatorResult === 3 ? row.billFlag : null
              "
            />
            <span v-else-if="column.prop === 'documentType'">{{
              getDocumentTypeName(row.documentType)
            }}</span>
            <span v-else-if="column.prop === 'proposalTypeCode'">{{
              getBusinessTypeName(row.proposalTypeCode)
            }}</span>
            <span v-else-if="column.prop === 'changeType'">{{
              getChangeTypeName(row.changeType)
            }}</span>
            <span v-else-if="column.prop === 'isInterVersion'">{{
              getIsInterVersionName(row.isInterVersion)
            }}</span>
            <span v-else-if="column.prop === 'background'">{{
              stripHtmlAndImages(row.background)
            }}</span>
            <span v-else-if="column.prop === 'changeSummary'">{{
              stripHtmlAndImages(row.changeSummary)
            }}</span>
            <span v-else-if="column.prop === 'relatedResult'">{{
              stripHtmlAndImages(row.relatedResult)
            }}</span>
            <span v-else-if="column.prop === 'requireSummary'">{{
              stripHtmlAndImages(row.requireSummary)
            }}</span>
            <span v-else>{{ row[column.prop] }}</span>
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

    <!-- 审批预览 -->
    <FlowPreviewDrawer
      :businessId="currentRow.processNumber"
      :flowInstanceId="currentRow.flowInstanceId"
      v-model="showFlowPreview"
    />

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
  </div>
</template>

<script setup name="ImprovementSuggestionReport">
import { listMyapplySuggest } from '@/api/work/myapply'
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
import { listAllWorkDocumenMdata } from '@//api/work/WorkDocumenMdata'
import { listAllBusinesstype } from '@/api/work/businesstype'
import FlowPreviewDrawer from '@//views/work/QualityCycleRegistration/FlowPreviewDrawer.vue'

const { proxy } = getCurrentInstance()
const tableRef = ref()
const toolbarRef = ref()
const { evaluator_result, suggest_bill } = proxy.useDict('evaluator_result', 'suggest_bill')
const improvementSuggestionReportList = ref([])
const loading = ref(true)
const showSearch = ref(false)
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
// 显隐列相关配置
const showLayoutSet = ref(false)
// 列信息
const columnList = ref([
  {
    label: '建议单号',
    prop: 'suggestionNumber',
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
    label: '关联建议单号',
    prop: 'relateSuggestionNumber',
    width: '200',
    visible: true
  },
  {
    label: '循环名称',
    prop: 'loopName',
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
    label: '标准文件名称',
    prop: 'stdFileName',
    width: '200',
    visible: true
  },
  {
    label: '内部版本',
    prop: 'isInterVersion',
    width: '200',
    visible: true
  },
  {
    label: '涉及系统',
    prop: 'systemRelated',
    width: '200',
    visible: true
  },
  {
    label: '其它系统名称',
    prop: 'exterSysname',
    width: '200',
    visible: true
  },
  {
    label: '课件名称',
    prop: 'coursewareName',
    width: '200',
    visible: true
  },
  {
    label: '变更类型',
    prop: 'changeType',
    width: '200',
    visible: true
  },
  {
    label: '单据号',
    prop: 'documentNumber',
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
    label: '单据类型',
    prop: 'documentType',
    width: '200',
    visible: true
  },
  {
    label: '流程类型',
    prop: 'processTypeDesc',
    width: '200',
    visible: true
  },
  {
    label: '业务类型',
    prop: 'proposalTypeCode',
    width: '200',
    visible: true
  },
  {
    label: '任务主题',
    prop: 'taskTitle',
    width: '200',
    visible: true
  },
  {
    label: '业务板块',
    prop: 'demandCode',
    width: '200',
    visible: true
  },
  {
    label: '背景',
    prop: 'background',
    width: '200',
    visible: true
  },
  {
    label: '变更内容总结',
    prop: 'changeSummary',
    width: '200',
    visible: true
  },
  {
    label: '相关评估结果',
    prop: 'relatedResult',
    width: '200',
    visible: true
  },
  {
    label: '需求方案总结',
    prop: 'requireSummary',
    width: '200',
    visible: true
  },
  {
    label: '收益类型',
    prop: 'profitType',
    width: '200',
    visible: true
  },
  {
    label: '共享节约人天',
    prop: 'focDays',
    width: '200',
    visible: true
  },
  {
    label: '企业节约人天',
    prop: 'companyDays',
    width: '200',
    visible: true
  },
  {
    label: '预期收益',
    prop: 'expectProfit',
    width: '200',
    visible: true
  },
  {
    label: '驳回原因',
    prop: 'rejectionReason',
    width: '200',
    visible: true
  },
  {
    label: '申请人',
    prop: 'applicant',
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
  },
  {
    label: '评估结果',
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
    suggestionNumber: null,
    billFlag: null,
    relateSuggestionNumber: null,
    loopName: null,
    proposalType: null,
    stdFileName: null,
    isInterVersion: null,
    systemRelated: null,
    exterSysname: null,
    coursewareName: null,
    changeType: null,
    documentNumber: null,
    situationDesc: null,
    proposal: null,
    documentType: null,
    documentTypeList: [],
    processTypeDesc: null,
    proposalTypeCode: null,
    proposalTypeList: [],
    taskTitle: null,
    demandCode: null,
    background: null,
    changeSummary: null,
    relatedResult: null,
    requireSummary: null,
    profitType: null,
    focDays: null,
    companyDays: null,
    expectProfit: null,
    rejectionReason: null,
    applicant: null,
    dueDate: null,
    evaluator: null,
    proposalDate: null,
    proposalDateStart: null,
    proposalDateEnd: null,
    evaluatorResult: null,
    evaluatorResultList: [],
    billFlagList: [],
    evaluateDate: null,
    evaluateDateStart: null,
    evaluateDateEnd: null
  },
  formRules: {}
})
const { queryParams, form, formRules } = toRefs(data)

// 单据主数据列表
const mDataList = ref()
// 业务类型列表
const businessTypeList = ref()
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
// 初始化页面布局
function initLayout() {
  getlayout('work_improvementSuggestionReport').then((res) => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), 'work_improvementSuggestionReport')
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
        'work_improvementSuggestionReport',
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

// 根据单据类型代码获取名称
function getDocumentTypeName(code) {
  if (!code) return ''
  const item = mDataList.value?.find((m) => m.documentTypeCode === code)
  return item ? item.documentTypeDesc : code
}

// 根据业务类型代码获取名称
function getBusinessTypeName(code) {
  if (!code) return ''
  const item = businessTypeList.value?.find((b) => b.businesstype === code)
  return item ? item.businesstypeName : code
}

// 根据变更类型代码获取名称
function getChangeTypeName(code) {
  if (code === null || code === undefined || code === '') return ''
  const typeMap = {
    0: '新增',
    1: '修改',
    2: '删除'
  }
  return typeMap[String(code)] || code
}

// 根据内部版本代码获取名称
function getIsInterVersionName(code) {
  if (code === null || code === undefined || code === '') return ''
  return code === '0' || code === 0 ? '否' : code === '1' || code === 1 ? '是' : code
}

// 去除 HTML 标签和图片，返回纯文本
function stripHtmlAndImages(html) {
  if (!html) return ''

  let decodedText = html

  // 步骤 1: Base64 解码
  try {
    // 判断是否是 Base64 编码（只包含 Base64 字符且长度大于 0）
    const trimmedHtml = html.trim()
    if (trimmedHtml.length > 0 && /^[A-Za-z0-9+/=]+$/.test(trimmedHtml)) {
      // 补全 Base64 填充符，避免 atob 解码失败
      const paddedBase64 = trimmedHtml.padEnd((trimmedHtml.length + 3) & ~3, '=')
      // Base64 解码
      const decodedStr = window.atob(paddedBase64)
      // 标准 URI 解码（二进制转 UTF-8，避免中文乱码）
      decodedText = decodeURIComponent(
        Array.prototype.map
          .call(decodedStr, (c) => {
            return `%${`00${c.charCodeAt(0).toString(16)}`.slice(-2)}`
          })
          .join('')
      )
    }
  } catch (e) {
    // 如果不是有效的 Base64，直接使用原始值
    decodedText = html
  }

  // 步骤 2: 移除所有 img 标签（包括 base64 编码的图片）
  let text = decodedText.replace(/<img[^>]*>/gi, '')

  // 步骤 3: 移除其他 HTML 标签，保留标签内的文本
  text = text.replace(/<[^>]+>/g, '')

  // 步骤 4: 移除可能残留的 Base64 图片数据
  text = text.replace(/data:image\/[^;]+;base64,[A-Za-z0-9+/=]+/g, '')

  // 步骤 5: 处理换行符，将多个连续换行符替换为单个空格
  text = text.replace(/\n/g, ' ')

  // 步骤 6: 移除多余的空白字符
  text = text.replace(/\s+/g, ' ').trim()

  return text
}

// 初始化单据主数据列表
function initMDataList() {
  listAllWorkDocumenMdata().then((response) => {
    mDataList.value = response.data
  })
  // 加载业务类型数据
  listAllBusinesstype().then((res) => {
    businessTypeList.value = res.rows
  })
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

// 查询列表
function getList() {
  loading.value = true
  // 重刷一遍single和multiple
  resetSingleMultiple()
  // 清空表格选择框
  clearSelected()
  listMyapplySuggest(queryParams.value).then((response) => {
    console.log('res的值', response)
    improvementSuggestionReportList.value = response.rows
    total.value = response.total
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
  // 重置表单数据
  data.queryParams = {
    pageNum: 1,
    pageSize: 20,
    suggestionNumber: null,
    billFlag: null,
    relateSuggestionNumber: null,
    loopName: null,
    proposalType: null,
    stdFileName: null,
    isInterVersion: null,
    systemRelated: null,
    exterSysname: null,
    coursewareName: null,
    changeType: null,
    documentNumber: null,
    situationDesc: null,
    proposal: null,
    documentType: null,
    documentTypeList: [],
    processTypeDesc: null,
    proposalTypeCode: null,
    proposalTypeList: [],
    taskTitle: null,
    demandCode: null,
    background: null,
    changeSummary: null,
    relatedResult: null,
    requireSummary: null,
    profitType: null,
    focDays: null,
    companyDays: null,
    expectProfit: null,
    rejectionReason: null,
    applicant: null,
    dueDate: null,
    evaluator: null,
    proposalDate: null,
    proposalDateStart: null,
    proposalDateEnd: null,
    evaluatorResult: null,
    evaluatorResultList: [],
    evaluateDate: null,
    evaluateDateStart: null,
    evaluateDateEnd: null
  }
  handleQuery()
}

// 导出按钮操作
function handleExport() {
  proxy.download(
    'work/myapply/suggestExport',
    {
      ...queryParams.value
    },
    `改善建议报表_${new Date().getTime()}.xlsx`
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
  // 初始化自定义布局
  initLayout()
  // 获取数据
  getList()
  // 初始化单据类型主数据
  initMDataList()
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
</style>
