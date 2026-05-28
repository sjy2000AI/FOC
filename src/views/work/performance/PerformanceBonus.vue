<template>
  <div class="app-container">
    <div style="margin-top: -20px" v-if="showUploadSearch">
      <el-button type="primary" plain @click="importTemplate">
        <el-icon><Download /></el-icon>
        下载模板
      </el-button>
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
        style="margin-top: 10px"
      >
        <el-icon class="el-icon--upload">
          <upload-filled />
        </el-icon>
        <div class="el-upload__text">拖拽EXCEL文件到此处，或<em>点击选择文件上传</em></div>
      </el-upload>
    </div>
    <el-tabs v-model="activeName">
      <el-tab-pane label="数据预览" name="dataPreview">
        <!--查询表单-->
        <vxe-form
          :data="queryParams"
          v-show="showSearch"
          title-align="right"
          title-width="100"
          @submit="handleQuery"
          @reset="resetQuery"
        >
          <vxe-form-item title="绩效奖金期间" field="bonusCycle" :span="6" :item-render="{}">
            <template #default="{ data }">
              <el-date-picker
                v-model="data.bonusCycle"
                type="month"
                placeholder="请选择绩效奖金期间"
                format="YYYY.MM"
                value-format="YYYY.MM"
                clearable
                @change="handleQuery"
              />
            </template>
          </vxe-form-item>
          <vxe-form-item title="状态" field="billFlag" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-select
                v-model="data.billFlag"
                placeholder="请选择"
                clearable
                @change="handleQuery"
              >
                <vxe-option label="草稿" value="1"></vxe-option>
                <vxe-option label="未发布" value="2"></vxe-option>
                <vxe-option label="已发布" value="3"></vxe-option>
                <vxe-option label="作废" value="4"></vxe-option>
                <vxe-option label="取消发布" value="5"></vxe-option>
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item title="小组" field="evaluationTeam" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input
                v-model="data.evaluationTeam"
                placeholder="请输入"
                clearable
                @keyup.enter="handleQuery"
              />
            </template>
          </vxe-form-item>
          <vxe-form-item title="姓名" field="userName" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input
                v-model="data.userName"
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
        <!--工具栏-->
        <vxe-toolbar ref="toolbarRef">
          <template #buttons>
            <el-row :gutter="10" class="mb8">
              <el-col :span="1.5">
                <el-button type="primary" plain @click="selectAllBonusCurrentCycle"
                  >全选当前绩效奖金期间</el-button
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
                v-hasPermi="['work:PerformanceBonus:export']"
              />
            </el-tooltip>
            <!--刷新-->
            <el-tooltip effect="dark" content="刷新" placement="top">
              <vxe-button class="tool-item" circle icon="vxe-icon-refresh" @click="handleQuery()" />
            </el-tooltip>
            <!--隐藏搜索-->
            <el-tooltip
              effect="dark"
              :content="showSearch ? '隐藏搜索' : '显示搜索'"
              placement="top"
            >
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
            <!--固定列控制-->
            <el-tooltip effect="dark" content="固定列设置" placement="top">
              <vxe-button
                class="tool-item"
                circle
                icon="vxe-icon-fixed-left"
                @click="openFixedColumnDialog"
              />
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
        <div style="color: red; text-align: left; margin-bottom: 10px">
          说明：同一绩效奖金期间需全部选中进行暂存、提交、作废、发布、取消发布等操作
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
          :data="PerformanceBonusList"
          :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
          :column-config="{ resizable: true, isHover: true }"
          :row-config="{ isCurrent: true }"
          :scroll-y="{ enabled: true }"
          @checkbox-change="checkboxChange"
          @checkbox-all="selectAllCheckboxChange"
          class="mytable-scrollbar"
        >
          <vxe-column
            type="checkbox"
            width="50"
            :fixed="fixedCheckboxColumn ? 'left' : ''"
          ></vxe-column>
          <vxe-column type="seq" width="50" :fixed="fixedSeqColumn ? 'left' : ''"></vxe-column>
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
              :fixed="column.fixed"
            >
              <template #default="{ row }">
                <!-- 汇总行特殊处理 -->
                <div
                  v-if="row.isSummaryRow && isSummaryColumn(column.prop)"
                  style="font-weight: bold; color: #409eff"
                >
                  {{ row[column.prop] }}
                </div>
                <div v-else-if="row.isSummaryRow && !isSummaryColumn(column.prop)"></div>
                <!-- 普通行正常显示 -->
                <div v-else>{{ row[column.prop] }}</div>
              </template>
              <template #default="{ row }" v-if="column.prop === 'billFlag'">
                <span v-if="row[column.prop] === '1'">草稿</span>
                <span v-else-if="row[column.prop] === '2'">未发布</span>
                <span v-else-if="row[column.prop] === '3'">已发布</span>
                <span v-else-if="row[column.prop] === '4'">作废</span>
                <span v-else-if="row[column.prop] === '5'">取消发布</span>
                <span v-else>{{ row[column.prop] }}</span>
              </template>
              <template #default="{ row }" v-else-if="column.prop === 'errorPercent'">
                <div>{{ formatPercentage(row[column.prop]) }}</div>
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
      </el-tab-pane>
      <el-tab-pane label="规则校验" name="ruleValidation">
        <div style="font-size: 24px; font-weight: bold; margin: 10px 0">校验规则清单</div>
        <div style="color: red; text-align: center; margin-bottom: 10px">
          校验规则数据范围是，状态为"未发布"、"已发布"
        </div>
        <!--表格-->
        <vxe-table
          border
          round
          :height="tableHeight"
          size="small"
          ref="tableRef"
          align="center"
          :loading="checkLoading"
          :data="PerformancecheckpointList"
          :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
          :column-config="{ resizable: true, isHover: true }"
          :row-config="{ isCurrent: true }"
          :scroll-y="{ enabled: true }"
          class="mytable-scrollbar"
          :edit-config="{ trigger: 'click', mode: 'cell', showStatus: true }"
          auto-resize
        >
          <template v-for="(column, index) of columnCheckList" :key="index">
            <vxe-column
              :field="column.prop"
              :title="column.label"
              :width="column.width"
              :visible="column.visible"
              align="center"
            >
              <template #default="{ row }" v-if="column.prop === 'isDisabled'">
                <div
                  :style="{
                    backgroundColor:
                      row.isDisabled === 1 || row.isDisabled === '1' ? 'red' : 'transparent',
                    padding: '5px',
                    borderRadius: '4px',
                    height: '100%',
                    boxSizing: 'border-box'
                  }"
                >
                  <vxe-select v-model="row[column.prop]" :style="{ width: '100%' }">
                    <vxe-option label="否" :value="0"></vxe-option>
                    <vxe-option label="是" :value="1"></vxe-option>
                  </vxe-select>
                </div>
              </template>
              <template #default="{ row }" v-else-if="column.prop === 'rule'">
                <div>{{ formatRule(row[column.prop]) }}</div>
              </template>
              <template #default="{ row }" v-else-if="column.prop === 'checkOutcome'">
                <div
                  v-if="row[column.prop]"
                  v-html="formatCheckOutcome(row[column.prop])"
                  class="blue-box"
                ></div>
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
      </el-tab-pane>
    </el-tabs>
    <!-- 底部按钮区域 -->
    <div class="table-bottom-button">
      <vxe-button
        status="warning"
        @click="submitFileForm"
        v-hasPermi="['work:PerformanceBonus:tempSave']"
        >暂存</vxe-button
      >
      <vxe-button
        status="primary"
        @click="handleSubmit"
        v-hasPermi="['work:PerformanceBonus:submit']"
        >提交</vxe-button
      >
      <vxe-button
        status="danger"
        @click="handleReject"
        v-hasPermi="['work:PerformanceBonus:reject']"
      >
        驳回(作废)
      </vxe-button>
      <vxe-button
        status="success"
        @click="handleApprove"
        v-hasPermi="['work:PerformanceBonus:approve']"
      >
        同意（发布）
      </vxe-button>
      <vxe-button
        status="warning"
        @click="handleCancelPublish"
        v-hasPermi="['work:PerformanceBonus:cancelPublish']"
      >
        取消发布
      </vxe-button>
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

    <!-- 固定列设置对话框 -->
    <vxe-modal
      v-model="fixedColumnDialogVisible"
      title="固定列"
      width="1500"
      min-width="1200"
      height="600"
      resize
      show-zoom
      esc-closable
      destroy-on-close
    >
      <template #default>
        <div class="fixed-column-dialog-content">
          <div class="fixed-column-hint">勾选字段在列表左侧固定</div>
          <div class="fixed-column-select-all">
            <vxe-checkbox v-model="selectAllChecked" @change="handleSelectAllChange">
              全选
            </vxe-checkbox>
          </div>
          <div class="fixed-column-list">
            <div
              v-for="(column, index) in fixedColumnOptions"
              :key="index"
              class="fixed-column-item"
            >
              <vxe-checkbox v-model="column.checked">
                {{ column.label }}
              </vxe-checkbox>
            </div>
          </div>
          <div class="fixed-column-actions">
            <vxe-button content="重置" @click="resetFixedColumns"></vxe-button>
            <vxe-button content="确定" status="primary" @click="confirmFixedColumns"></vxe-button>
          </div>
        </div>
      </template>
    </vxe-modal>
  </div>
</template>

<script setup name="PerformanceBonus">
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
import {
  approvePerformanceBonus,
  cancelPublishPerformanceBonus,
  listPerformanceBonus,
  rejectPerformanceBonus,
  submitPerformanceBonus
} from '@//api/work/PerformanceBonus'
import { filedownload, getUploadFileByType } from '@//api/work/uploadInfo'
import {
  listPerformancecheckpoint,
  updatePerformancecheckpoint
} from '@//api/work/PerformanceCheckpoint'
import { getUserProfile } from '@//api/system/user'

const { proxy } = getCurrentInstance()
const tableRef = ref()
const toolbarRef = ref()
const PerformanceBonusList = ref([])
const PerformancecheckpointList = ref([])
const open = ref(false)
const checkLoading = ref(true)
const loading = ref(true)
const showSearch = ref(false)
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const activeName = ref('dataPreview')
// 显隐列相关配置
const showLayoutSet = ref(false)
// 列信息
const columnList = ref([
  {
    label: '导入批次单号',
    prop: 'batchId',
    width: '200',
    visible: true
  },
  {
    label: '绩效奖金期间',
    prop: 'bonusCycle',
    width: '200',
    visible: true
  },
  {
    label: '部门',
    prop: 'dept',
    width: '200',
    visible: true
  },
  {
    label: '小组',
    prop: 'evaluationTeam',
    width: '200',
    visible: true
  },
  {
    label: '用工性质',
    prop: 'employmentNature',
    width: '200',
    visible: true
  },
  {
    label: '员工号',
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
    label: '月绩效奖金合计-审单',
    prop: 'monthBonusTotal',
    width: '200',
    visible: true
  },
  {
    label: '月基本绩效奖金-审单',
    prop: 'monthBonus',
    width: '200',
    visible: true
  },
  {
    label: '月标准工作日',
    prop: 'monthWorkDays',
    width: '200',
    visible: true
  },
  {
    label: '非审单天数',
    prop: 'documentExamNoDays',
    width: '200',
    visible: true
  },
  {
    label: '月处理标准单量(扣非审单)',
    prop: 'monthDocumentStandCount',
    width: '200',
    visible: true
  },
  {
    label: '月审单错误标准单量(扣非审单)',
    prop: 'monthDocumentErrorCount',
    width: '200',
    visible: true
  },
  {
    label: '月处理有效标准单量',
    prop: 'monthDocumentAvaibleCount',
    width: '200',
    visible: true
  },
  {
    label: '错误率',
    prop: 'errorPercent',
    width: '200',
    visible: true
  },
  {
    label: '标准单单价',
    prop: 'taskpoolDocumentPrice',
    width: '200',
    visible: true
  },
  {
    label: '错误率系数',
    prop: 'errorPercentParam',
    width: '200',
    visible: true
  },
  {
    label: '质量事故发生次数',
    prop: 'qualityAccidentTimes',
    width: '200',
    visible: true
  },
  {
    label: '质量事故发生期间',
    prop: 'qualityAccidentDate',
    width: '200',
    visible: true
  },
  {
    label: '质量事故扣款系数',
    prop: 'qualityAccidentParam',
    width: '200',
    visible: true
  },
  {
    label: '质量事故发生期间的月基本绩效奖金',
    prop: 'qualityAccidentDateBonus',
    width: '200',
    visible: true
  },
  {
    label: '质量事故绩效扣款',
    prop: 'qualityAccidentBonus',
    width: '200',
    visible: true
  },
  {
    label: '月绩效奖金合计-审邮件',
    prop: 'monthBonusTotalMail',
    width: '200',
    visible: true
  },
  {
    label: '月基本绩效奖金-审邮件',
    prop: 'monthBonusStandMail',
    width: '200',
    visible: true
  },
  {
    label: '邮件处理的标准工作日',
    prop: 'workDaysMail',
    width: '200',
    visible: true
  },
  {
    label: '邮件处理量',
    prop: 'workCountMail',
    width: '200',
    visible: true
  },
  {
    label: '月度审核核减金额',
    prop: 'monthAuditDeductionAmount',
    width: '200',
    visible: true
  },
  {
    label: '质量瑕疵对应的核减金额',
    prop: 'monthAccidentDeductionAmount',
    width: '200',
    visible: true
  },
  {
    label: '月度核减绩效奖金',
    prop: 'monthDeductionAmount',
    width: '200',
    visible: true
  },
  {
    label: '参与考评岗位',
    prop: 'evaluationPosition',
    width: '200',
    visible: true
  },
  {
    label: '绩效考评等级',
    prop: 'evaluationLevelMonth',
    width: '200',
    visible: true
  },
  {
    label: '月度考评绩效系数',
    prop: 'monthEvaluationParam',
    width: '200',
    visible: true
  },
  {
    label: '月度绩效考评奖金',
    prop: 'monthEvaluationBonus',
    width: '200',
    visible: true
  },
  {
    label: '实习月度补贴总额',
    prop: 'monthInternshipSubsidyAmount',
    width: '200',
    visible: true
  },
  {
    label: '实习审单金额',
    prop: 'monthInternshipWorkAmount',
    width: '200',
    visible: true
  },
  {
    label: '实习日补贴标准',
    prop: 'dayInternshipSubsidyAmount',
    width: '200',
    visible: true
  },
  {
    label: '实习非审单补贴',
    prop: 'dayInternshipSubsidyNonAmount',
    width: '200',
    visible: true
  },
  {
    label: '状态',
    prop: 'billFlag',
    width: '200',
    visible: true
  }
])
const columnCheckList = ref([
  {
    label: '是否失效',
    prop: 'isDisabled',
    width: '80',
    visible: true
  },
  {
    label: '字段',
    prop: 'columnName',
    width: '200',
    visible: true
  },
  {
    label: '规则',
    prop: 'rule',
    width: '800',
    visible: true
  },
  {
    label: '规则校验结果',
    prop: 'checkOutcome',
    width: '695',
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
  url: `${import.meta.env.VITE_APP_BASE_API}/work/PerformanceBonus/importData`
})
// 获取上个月的日期
const date = new Date()
date.setMonth(date.getMonth() - 1)
const year = date.getFullYear()
const month = String(date.getMonth() + 1).padStart(2, '0')
const lastMonth = `${year}.${month}`
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    batchId: null,
    bonusCycle: lastMonth,
    dept: null,
    evaluationTeam: null,
    employmentNature: null,
    ownerId: null,
    userName: null,
    monthBonusTotal: null,
    monthBonus: null,
    monthWorkDays: null,
    documentExamNoDays: null,
    documentExamNoTimes: null,
    monthDocumentStandCount: null,
    monthDocumentErrorCount: null,
    monthDocumentAvaibleCount: null,
    errorPercent: null,
    taskpoolDocumentPrice: null,
    errorPercentParam: null,
    qualityAccidentTimes: null,
    qualityAccidentDate: null,
    qualityAccidentParam: null,
    qualityAccidentDateBonus: null,
    qualityAccidentBonus: null,
    monthBonusTotalMail: null,
    monthBonusStandMail: null,
    workDaysMail: null,
    workCountMail: null,
    monthAuditDeductionAmount: null,
    monthAccidentDeductionAmount: null,
    monthDeductionAmount: null,
    evaluationPosition: null,
    evaluationLevelMonth: null,
    monthEvaluationParam: null,
    monthEvaluationBonus: null,
    monthInternshipSubsidyAmount: null,
    monthInternshipWorkAmount: null,
    dayInternshipSubsidyAmount: null,
    dayInternshipSubsidyNonAmount: null,
    billFlag: '1'
  },
  queryParamsCheckpoint: {
    pageNum: 1,
    pageSize: 10000,
    pageCode: 'performanceBonus'
  },
  formRules: {
    monthBonusTotal: [{ required: true, message: '月绩效奖金合计-审单不能为空' }],
    isDeleted: [{ required: true, message: '是否删除【1是 0否】不能为空' }]
  }
})
const { queryParams, form, queryParamsCheckpoint } = toRefs(data)
// 控制固定列的响应式变量
const fixedCheckboxColumn = ref(true)
const fixedSeqColumn = ref(true)
// 固定列设置对话框可见性
const fixedColumnDialogVisible = ref(false)
// 全选复选框
const selectAllChecked = ref(false)
// 固定列选项
const fixedColumnOptions = ref([])
// 保存原始固定列设置用于重置
const originalFixedSettings = ref({
  checkbox: true,
  seq: true,
  columns: {}
})

// 从本地存储加载固定列设置
function loadFixedColumnSettings() {
  try {
    const savedSettings = localStorage.getItem('performanceBonusFixedColumns')
    if (savedSettings) {
      const settings = JSON.parse(savedSettings)

      // 应用选择列和序号列的固定设置
      fixedCheckboxColumn.value = settings.checkbox !== undefined ? settings.checkbox : true
      fixedSeqColumn.value = settings.seq !== undefined ? settings.seq : true

      // 应用其他列的固定设置
      if (settings.columns) {
        columnList.value.forEach((column) => {
          if (settings.columns.hasOwnProperty(column.prop)) {
            column.fixed = settings.columns[column.prop] ? 'left' : ''
          }
        })
      }

      // 更新原始设置
      originalFixedSettings.value = {
        checkbox: fixedCheckboxColumn.value,
        seq: fixedSeqColumn.value,
        columns: { ...settings.columns }
      }
    }
  } catch (e) {
    console.error('加载固定列设置失败:', e)
  }
}

// 保存固定列设置到本地存储
function saveFixedColumnSettings() {
  try {
    const columnFixedState = {}
    columnList.value.forEach((column) => {
      columnFixedState[column.prop] = !!column.fixed
    })

    const settings = {
      checkbox: fixedCheckboxColumn.value,
      seq: fixedSeqColumn.value,
      columns: columnFixedState
    }

    localStorage.setItem('performanceBonusFixedColumns', JSON.stringify(settings))
  } catch (e) {
    console.error('保存固定列设置失败:', e)
  }
}

// 处理全选变化
function handleSelectAllChange() {
  fixedColumnOptions.value.forEach((option) => {
    option.checked = selectAllChecked.value
  })
}

// 打开固定列设置对话框
function openFixedColumnDialog() {
  // 构建固定列选项列表
  const options = []

  // 添加选择列和序号列
  options.push({
    type: 'checkbox',
    label: '选择列',
    checked: fixedCheckboxColumn.value
  })

  options.push({
    type: 'seq',
    label: '序号列',
    checked: fixedSeqColumn.value
  })

  // 添加其他列
  columnList.value.forEach((column) => {
    options.push({
      type: 'column',
      prop: column.prop,
      label: column.label,
      checked: !!column.fixed
    })
  })

  fixedColumnOptions.value = options

  // 保存当前固定列设置用于重置
  const columnFixedState = {}
  columnList.value.forEach((column) => {
    columnFixedState[column.prop] = !!column.fixed
  })

  originalFixedSettings.value = {
    checkbox: fixedCheckboxColumn.value,
    seq: fixedSeqColumn.value,
    columns: columnFixedState
  }

  fixedColumnDialogVisible.value = true
}

// 重置固定列设置
function resetFixedColumns() {
  fixedColumnOptions.value[0].checked = originalFixedSettings.value.checkbox
  fixedColumnOptions.value[1].checked = originalFixedSettings.value.seq

  // 重置列固定状态
  for (let i = 2; i < fixedColumnOptions.value.length; i++) {
    const option = fixedColumnOptions.value[i]
    if (originalFixedSettings.value.columns.hasOwnProperty(option.prop)) {
      option.checked = originalFixedSettings.value.columns[option.prop]
    }
  }
}

// 确认固定列设置
function confirmFixedColumns() {
  // 应用前两列的固定设置
  fixedCheckboxColumn.value = fixedColumnOptions.value[0].checked
  fixedSeqColumn.value = fixedColumnOptions.value[1].checked

  // 应用其他列的固定设置
  for (let i = 2; i < fixedColumnOptions.value.length; i++) {
    const option = fixedColumnOptions.value[i]
    const column = columnList.value.find((col) => col.prop === option.prop)
    if (column) {
      // 如果勾选则设置为'left'，否则设置为空字符串
      column.fixed = option.checked ? 'left' : ''
    }
  }

  fixedColumnDialogVisible.value = false

  // 保存设置到本地存储
  saveFixedColumnSettings()

  // 触发表格重新渲染
  nextTick(() => {
    tableRef.value.refreshColumn()
  })
}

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
function checkboxChange({ records }) {
  // 过滤掉汇总行
  const filteredRows = records.filter((row) => !row.isSummaryRow)
  checkedRows.value = filteredRows
  single.value = filteredRows.length !== 1
  multiple.value = !filteredRows.length
  console.log('手动选中行:', filteredRows.length)
}
function resetSingleMultiple() {
  single.value = true
  multiple.value = true
}

function selectAllCheckboxChange({ records }) {
  // 过滤掉汇总行
  const filteredRows = records.filter((row) => !row.isSummaryRow)
  checkedRows.value = filteredRows
  single.value = filteredRows.length !== 1
  multiple.value = !filteredRows.length
  console.log('全选中行:', filteredRows.length)
}
// 初始化页面布局
function initLayout() {
  getlayout('work_PerformanceBonus').then((res) => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), 'work_PerformanceBonus')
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
      saveLayoutDept(JSON.stringify(columnList.value), 'work_PerformanceBonus', layout.layoutDeptId)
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
  // 保存当前选中状态
  const currentSelectedRows = [...checkedRows.value]

  // 重刷一遍single和multiple
  resetSingleMultiple()
  // 清空表格选择框
  clearSelected()
  listPerformanceBonus(queryParams.value).then((response) => {
    PerformanceBonusList.value = response.rows
    total.value = response.total
    loading.value = false
    // 计算汇总值并在数据前插入汇总行
    calculateSummaryAndInsertRow()

    // 恢复选中状态
    if (currentSelectedRows.length > 0) {
      nextTick(() => {
        const $table = tableRef.value
        if ($table) {
          // 清除当前选中状态
          $table.clearCheckboxRow()
          // 重新选中之前选中的行
          $table.setCheckboxRow(currentSelectedRows, true)
        }
      })
    }
  })
}

// 提交按钮操作
function handleSubmit() {
  // 检查是否有选中的数据
  if (!checkedRows.value || checkedRows.value.length === 0) {
    VXETable.modal.message({
      content: '请先选择要提交的数据',
      status: 'warning'
    })
    return
  }

  // 检查是否选中了当前搜索条件下的所有数据
  // 注意：这里需要考虑汇总行，所以总数要减1
  const actualTotal = total.value > 0 ? total.value : 0
  if (checkedRows.value.length !== actualTotal) {
    VXETable.modal.message({
      content: '同一考核周期需全部选中',
      status: 'error'
    })
    return
  }

  // 检查所有数据的billFlag是否为'1'（草稿状态）
  const allDraft = checkedRows.value.every((row) => row.billFlag === '1')
  if (!allDraft) {
    VXETable.modal.message({
      content: '只能对状态为"草稿"的数据进行提交操作',
      status: 'error'
    })
    return
  }

  // 1.更新校验列表
  updatePerCheckpointList()

  setTimeout(() => {
    // 直接调用提交数据到后端的方法
    submitPerformanceBonusToBackend(checkedRows.value, () => {
      // 更新列表
      getCheckList()
      getList()
    })
  }, 100)

  activeName.value = 'ruleValidation'
}

// 提交数据到后端进行处理
function submitPerformanceBonusToBackend(data, callback) {
  // 显示加载状态
  loading.value = true
  // 调用后端API提交数据
  submitPerformanceBonus(data)
    .then((response) => {
      // 处理成功响应
      loading.value = false

      if (response.code === 200) {
        // 刷新数据列表
        getList()
        // 如果有回调函数，则执行
        if (callback && typeof callback === 'function') {
          callback()
        }
        VXETable.modal.message({
          content: '提交成功',
          status: 'success'
        })
      } else {
        VXETable.modal.message({
          content: `提交失败: ${response.msg}`,
          status: 'error'
        })
      }
    })
    .catch((error) => {
      console.log('提交失败', error)
      // 发生错误时也应隐藏加载状态
      loading.value = false

      VXETable.modal.message({
        content: `提交失败: ${error.message}`,
        status: 'error'
      })

      // 错误情况下也要执行回调函数
      if (callback && typeof callback === 'function') {
        callback()
      }
    })
}

// 驳回(作废)按钮操作
function handleReject() {
  // 检查是否选中了当前搜索条件下的所有数据
  // 注意：total.value 包含了汇总行，所以需要减去1
  const actualTotal = total.value > 0 ? total.value : 0
  if (checkedRows.value.length !== actualTotal) {
    VXETable.modal.message({
      content: '同一考核周期需全部选中',
      status: 'error'
    })
    return
  }

  // 检查所有数据的billFlag是否为'2'（未发布状态）
  const allUnpublished = checkedRows.value.every((row) => row.billFlag === '2')
  if (!allUnpublished) {
    VXETable.modal.message({
      content: '只能对状态为"未发布"的数据进行驳回操作',
      status: 'error'
    })
    return
  }

  // 调用后端驳回接口
  rejectPerformanceBonus(checkedRows.value)
    .then((response) => {
      if (response.code === 200) {
        VXETable.modal.message({
          content: '驳回(作废)成功',
          status: 'success'
        })
        // 刷新列表
        getList()
      } else {
        VXETable.modal.message({
          content: `驳回(作废)失败: ${response.msg}`,
          status: 'error'
        })
      }
    })
    .catch((error) => {
      console.error('驳回(作废)失败:', error)
      VXETable.modal.message({
        content: '驳回(作废失败',
        status: 'error'
      })
    })
}

// 同意（发布）按钮操作
function handleApprove() {
  // 检查是否选中了当前搜索条件下的所有数据
  // 注意：total.value 包含了汇总行，所以需要减去1
  const actualTotal = total.value > 0 ? total.value : 0
  if (checkedRows.value.length !== actualTotal) {
    VXETable.modal.message({
      content: '同一考核周期需全部选中',
      status: 'error'
    })
    return
  }

  // 检查所有数据的billFlag是否为'2'（未发布状态）
  const allUnpublished = checkedRows.value.every((row) => row.billFlag === '2')
  if (!allUnpublished) {
    VXETable.modal.message({
      content: '只能对状态为"未发布"的数据进行发布操作',
      status: 'error'
    })
    return
  }

  // 调用后端同意（发布）接口
  approvePerformanceBonus(checkedRows.value)
    .then((response) => {
      if (response.code === 200) {
        VXETable.modal.message({
          content: '发布成功',
          status: 'success'
        })
        // 刷新列表
        getList()
      } else {
        VXETable.modal.message({
          content: `发布失败: ${response.msg}`,
          status: 'error'
        })
      }
    })
    .catch((error) => {
      console.error('发布失败:', error)
      VXETable.modal.message({
        content: '发布失败',
        status: 'error'
      })
    })
}

// 取消发布按钮操作
function handleCancelPublish() {
  // 检查是否选中了当前搜索条件下的所有数据
  // 注意：total.value 包含了汇总行，所以需要减去1
  const actualTotal = total.value > 0 ? total.value : 0
  if (checkedRows.value.length !== actualTotal) {
    VXETable.modal.message({
      content: '同一考核周期需全部选中',
      status: 'error'
    })
    return
  }

  // 检查所有数据的billFlag是否为'3'（已发布状态）
  const allUnpublished = checkedRows.value.every((row) => row.billFlag === '3')
  if (!allUnpublished) {
    VXETable.modal.message({
      content: '只能对状态为"已发布"的数据进行驳回操作',
      status: 'error'
    })
    return
  }

  // 调用后端取消发布接口
  cancelPublishPerformanceBonus(checkedRows.value)
    .then((response) => {
      if (response.code === 200) {
        VXETable.modal.message({
          content: '取消发布成功',
          status: 'success'
        })
        // 刷新列表
        getList()
      } else {
        VXETable.modal.message({
          content: `取消发布失败: ${response.msg}`,
          status: 'error'
        })
      }
    })
    .catch((error) => {
      VXETable.modal.message({
        content: '取消发布失败',
        status: 'error'
      })
    })
}
// 表单重置
function reset() {
  form.value = {
    id: null,
    batchId: null,
    bonusCycle: null,
    evaluationTeam: null,
    dept: null,
    employmentNature: null,
    ownerId: null,
    userName: null,
    monthBonusTotal: null,
    monthBonus: null,
    monthWorkDays: null,
    documentExamNoDays: null,
    documentExamNoTimes: null,
    monthDocumentStandCount: null,
    monthDocumentErrorCount: null,
    monthDocumentAvaibleCount: null,
    errorPercent: null,
    taskpoolDocumentPrice: null,
    errorPercentParam: null,
    qualityAccidentTimes: null,
    qualityAccidentDate: null,
    qualityAccidentParam: null,
    qualityAccidentDateBonus: null,
    qualityAccidentBonus: null,
    monthBonusTotalMail: null,
    monthBonusStandMail: null,
    workDaysMail: null,
    workCountMail: null,
    monthAuditDeductionAmount: null,
    monthAccidentDeductionAmount: null,
    monthDeductionAmount: null,
    evaluationPosition: null,
    evaluationLevelMonth: null,
    monthEvaluationParam: null,
    monthEvaluationBonus: null,
    monthInternshipSubsidyAmount: null,
    monthInternshipWorkAmount: null,
    dayInternshipSubsidyAmount: null,
    dayInternshipSubsidyNonAmount: null,
    billFlag: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    remark: null,
    isDeleted: null,
    version: null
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

// 分页改变时的处理
function handlePageChange({ currentPage, pageSize }) {
  queryParams.value.pageNum = currentPage
  queryParams.value.pageSize = pageSize
  getList()
}

// 全选当前考核周期
function selectAllBonusCurrentCycle() {
  // 创建一个新的查询参数对象，用于获取所有数据
  const allQueryParams = {
    ...queryParams.value,
    pageNum: 1,
    pageSize: total.value > 0 ? total.value : 10000 // 设置页面大小为总记录数以获取所有数据
  }

  // 显示加载状态
  loading.value = true

  // 调用API获取所有匹配的数据
  listPerformanceBonus(allQueryParams)
    .then((allResponse) => {
      // 过滤掉汇总行，只处理实际的数据行
      const dataRows = allResponse.rows.filter((row) => !row.isSummaryRow)

      // 更新选中行状态（保存所有数据的引用，但排除汇总行）
      checkedRows.value = dataRows
      multiple.value = false
      single.value = dataRows.length !== 1

      // 同时更新表格的选中状态，使其与checkedRows保持一致
      nextTick(() => {
        // 获取当前表格实例
        const $table = tableRef.value
        // 选中所有数据行（排除汇总行）
        $table.setAllCheckboxRow(true)
      })

      // 恢复加载状态
      loading.value = false

      console.log('N条数据', dataRows)
      // 显示成功消息
      VXETable.modal.message({
        content: `已选中 ${dataRows.length} 条数据`,
        status: 'success'
      })
    })
    .catch((error) => {
      loading.value = false
      VXETable.modal.confirm({ content: `获取数据失败: ${error}`, status: 'error' })
    })
}

// 导出按钮操作
function handleExport() {
  proxy.download(
    'work/PerformanceBonus/export',
    {
      ...queryParams.value
    },
    `绩效奖金_${new Date().getTime()}.xlsx`
  )
}

// 获取所有数据用于汇总计算（不分页）
function getAllListForSummary() {
  const params = {
    ...queryParams.value,
    pageNum: 1,
    pageSize: 100000 // 设置一个足够大的数值以获取所有数据
  }

  return listPerformanceBonus(params).then((response) => {
    return response.rows
  })
}

// 计算汇总值并在数据前插入汇总行
async function calculateSummaryAndInsertRow() {
  try {
    const allData = await getAllListForSummary()

    // 需要汇总的字段
    const summaryFields = [
      'monthBonusTotal',
      'monthBonus',
      'qualityAccidentBonus',
      'monthBonusTotalMail',
      'monthBonusStandMail',
      'monthAuditDeductionAmount',
      'monthAccidentDeductionAmount',
      'monthDeductionAmount',
      'monthEvaluationBonus',
      'monthInternshipSubsidyAmount',
      'monthInternshipWorkAmount',
      'dayInternshipSubsidyNonAmount'
    ]

    // 初始化汇总值
    const summary = {
      isSummaryRow: true,
      id: 'summary-row' // 添加一个唯一标识
    }

    // 初始化所有汇总字段为0
    summaryFields.forEach((field) => {
      summary[field] = 0
    })

    // 计算汇总值
    allData.forEach((row) => {
      summaryFields.forEach((field) => {
        const value = parseFloat(row[field]) || 0
        summary[field] += value
      })
    })

    // 格式化汇总值，保留两位小数
    summaryFields.forEach((field) => {
      summary[field] = summary[field].toFixed(2)
    })

    // 在表格数据的首行插入汇总行
    if (PerformanceBonusList.value.length > 0) {
      // 先移除可能已存在的汇总行
      const filteredData = PerformanceBonusList.value.filter((row) => !row.isSummaryRow)
      // 在首行插入新的汇总行
      PerformanceBonusList.value = [summary, ...filteredData]
    } else {
      PerformanceBonusList.value = [summary]
    }
  } catch (error) {
    console.error('计算汇总值出错:', error)
  }
}

// 判断是否为需要汇总的列
function isSummaryColumn(prop) {
  const summaryFields = [
    'monthBonusTotal',
    'monthBonus',
    'qualityAccidentBonus',
    'monthBonusTotalMail',
    'monthBonusStandMail',
    'monthAuditDeductionAmount',
    'monthAccidentDeductionAmount',
    'monthDeductionAmount',
    'monthEvaluationBonus',
    'monthInternshipSubsidyAmount',
    'monthInternshipWorkAmount',
    'dayInternshipSubsidyNonAmount'
  ]
  return summaryFields.includes(prop)
}

// 控显隐常量
const showUploadSearch = ref(true)
function getUserInfo() {
  // 获取用户信息
  getUserProfile().then((response) => {
    const { postStr } = response.data
    if (postStr && typeof postStr === 'string') {
      if (postStr.includes('经理')) {
        queryParams.value.billFlag = '2'
        showUploadSearch.value = false
      } else if (postStr.includes('主任')) {
        queryParams.value.billFlag = '2'
        showUploadSearch.value = false
      }
    }
  })
}

// 下载模板操作
const type = ref('绩效奖金')
const urlUP = ref()
function getFiles() {
  getUploadFileByType(type.value)
    .then((response) => {
      for (let i = 0; i < response.data.length; i++) {
        urlUP.value = JSON.parse(response.data[i].url)
      }
    })
    .catch((error) => {
      console.log(error)
    })
}

function importTemplate() {
  filedownload(urlUP.value).then((response) => {
    const url = window.URL.createObjectURL(new Blob([response]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', urlUP.value.fileName)
    document.body.appendChild(link)
    link.click()
  })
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
  getCheckList()
  getList()
}
// 提交上传文件
function submitFileForm() {
  // 1.更新校验列表
  updatePerCheckpointList()
  // 2.上传文件
  proxy.$refs.uploadRef.submit()
  // 3.跳转页签
  activeName.value = 'ruleValidation'
}

// 格式化规则校验结果的显示
function formatCheckOutcome(value) {
  if (!value) return ''

  // 将分号替换为换行符
  let formatted = value.replace(/;/g, '<br>')

  // 将问号替换为绿色的感叹号
  formatted = formatted.replace(/\?/g, '<span style="color: green">！</span>')

  // 将感叹号替换为红色的感叹号
  formatted = formatted.replace(/!/g, '<span style="color: red">！</span>')

  return formatted
}

// 格式化规则显示，将HTML转义字符转换回原始符号
function formatRule(value) {
  if (value === null || value === undefined || value === '') {
    return '';
  }

  // 将 &gt;= 转换为 >=，将 &lt;= 转换为 <=
  return value.replace(/&gt;=/g, '>=').replace(/&lt;=/g, '<=');
}

// 格式化百分比显示
function formatPercentage(value) {
  if (value === null || value === undefined || value === '') {
    return ''
  }

  // 如果值已经是带%的字符串，直接返回
  if (typeof value === 'string' && value.includes('%')) {
    return value
  }

  // 尝试转换为数字
  const numValue = parseFloat(value)
  if (isNaN(numValue)) {
    return value
  }

  // 转换为百分比显示，保留两位小数
  const percentValue = numValue*100
  return `${percentValue.toFixed(2)}%`
}

function getCheckList() {
  checkLoading.value = true
  // 重刷一遍single和multiple
  resetSingleMultiple()
  // 清空表格选择框
  clearSelected()
  listPerformancecheckpoint(queryParamsCheckpoint.value).then((response) => {
    PerformancecheckpointList.value = response.rows
    checkLoading.value = false
  })
}

// 全量更新当前校验规则清单
function updatePerCheckpointList() {
  // 调用批量更新接口
  const updatePromises = PerformancecheckpointList.value.map((item) =>
    updatePerformancecheckpoint(item)
  )

  // 等待所有更新完成
  Promise.all(updatePromises)
    .then((responses) => {
      // 检查所有响应是否成功
      const allSuccessful = responses.every((response) => response.code === 200)

      if (allSuccessful) {
        // proxy.$modal.msgSuccess('更新校验规则清单成功')
        // 刷新数据
        getCheckList()
      } else {
        proxy.$modal.msgError('更新校验规则失败，请检查数据')
      }
    })
    .catch((error) => {
      console.error('更新校验规则清单失败:', error)
      proxy.$modal.msgError('更新校验规则清单失败')
    })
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
  // 获取文件
  getFiles()
  getCheckList()
  getUserInfo()
  // 加载固定列设置
  loadFixedColumnSettings()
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
.table-bottom-button {
  position: fixed;
  bottom: 20px;
  right: 20px;
  z-index: 999; /* 确保按钮始终在其他元素之上 */
  display: flex;
  gap: 12px;
}
.fixed-column-dialog-content {
  display: flex;
  flex-direction: column;
  height: 100%;
  padding: 0 20px;
  box-sizing: border-box;
}

.fixed-column-hint {
  color: #909399;
  font-size: 14px;
  margin-bottom: 15px;
  flex-shrink: 0;
}

.fixed-column-list {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 8px;
  overflow-y: auto;
  flex-grow: 1;
  margin-bottom: 20px;
}

.fixed-column-item {
  padding: 8px 0;
}

.fixed-column-actions {
  text-align: right;
  padding-bottom: 20px;
  flex-shrink: 0;
}

/* 汇总行样式 */
:deep(.summary-row) {
  background-color: #f5f7fa !important;
  font-weight: bold;
}
.blue-box {
  border: 1px solid #409eff;
  border-radius: 4px;
  padding: 8px;
  background-color: #ecf5ff;
  min-height: 20px;
  text-align: left;
  white-space: pre-wrap;
  word-break: break-word;
}
</style>
