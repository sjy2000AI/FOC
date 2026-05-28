<template>
  <div class="app-container">
    <!-- 图表区域 -->
    <div class="chart-container">
      <div class="issue-scroll-container">
        <div class="issue-scroll-content">{{ myNotice || '暂无公告信息' }}</div>
      </div>
      <!--      &lt;!&ndash; 原始图表头部 &ndash;&gt;-->
      <!--      <div class="chart-header">-->
      <!--        &lt;!&ndash; 时间范围选择 &ndash;&gt;-->
      <!--        <vxe-select-->
      <!--          v-model="timeRange"-->
      <!--          placeholder="请选择时间范围"-->
      <!--          @change="handleTimeRangeChange"-->
      <!--        >-->
      <!--          <vxe-option label="本日" value="today"></vxe-option>-->
      <!--          <vxe-option label="昨日" value="yesterday"></vxe-option>-->
      <!--          <vxe-option label="本周" value="thisWeek"></vxe-option>-->
      <!--          <vxe-option label="上周" value="lastWeek"></vxe-option>-->
      <!--          <vxe-option label="本月" value="thisMonth"></vxe-option>-->
      <!--          <vxe-option label="上月" value="lastMonth"></vxe-option>-->
      <!--          <vxe-option label="自定义时间" value="custom"></vxe-option>-->
      <!--        </vxe-select>-->

      <!--        &lt;!&ndash; 自定义时间选择（仅当 timeRange === 'custom' 时显示） &ndash;&gt;-->
      <!--        <div v-show="timeRange === 'custom'" class="date-range-picker">-->
      <!--          <el-date-picker-->
      <!--            v-model="select.startDate"-->
      <!--            type="date"-->
      <!--            placeholder="开始日期"-->
      <!--            format="YYYY-MM-DD"-->
      <!--            value-format="YYYY-MM-DD"-->
      <!--            @change="fetchChartData"-->
      <!--          />-->
      <!--          - -->
      <!--          <el-date-picker-->
      <!--            v-model="select.endDate"-->
      <!--            type="date"-->
      <!--            placeholder="结束日期"-->
      <!--            format="YYYY-MM-DD"-->
      <!--            value-format="YYYY-MM-DD"-->
      <!--            @change="fetchChartData"-->
      <!--          />-->
      <!--        </div>-->
      <!--      </div>-->
      <!--      &lt;!&ndash; 图表容器 &ndash;&gt;-->
      <!--      <div class="charts-row">-->
      <!--        <div id="barChart2" class="bar-chart"></div>-->
      <!--        <div id="barChart1" class="bar-chart"></div>-->
      <!--      </div>-->
      <!--      &lt;!&ndash; 描述文字区域 &ndash;&gt;-->
      <!--      <div class="chart-description-row">-->
      <!--        <div class="chart-description-container">-->
      <!--          瑕疵率：-->
      <!--          <span v-if="chartDescription.totalDefectRate > 0"-->
      <!--            >{{ chartDescription.totalDefectRate }}%</span-->
      <!--          >-->
      <!--          <span v-else>0%</span>-->
      <!--          (-->
      <!--          {{ chartDescription.totalXcCount }}-->
      <!--          /-->
      <!--          {{ chartDescription.totalCount }}-->
      <!--          )-->
      <!--          <span v-if="chartDescription.totalGrowthRate !== null">-->
      <!--            <span v-if="chartDescription.totalGrowthRate >= 0" class="icon-up">&#9650;</span>-->
      <!--            <span v-else class="icon-down">&#9660;</span>-->
      <!--            {{ Math.abs(chartDescription.totalGrowthRate) }}%-->
      <!--          </span>-->
      <!--        </div>-->
      <!--        <div class="chart-description-container">-->
      <!--          高频瑕疵TOP5， ({{ chartDescriptionTop.topTotal }}单， 占总瑕疵-->
      <!--          {{ chartDescriptionTop.percentage }}%)-->
      <!--        </div>-->
      <!--      </div>-->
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
      <vxe-form-item title="瑕疵单据号" field="processNumber" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.processNumber"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="发生时间" field="approveTime" :span="12" :item-render="{}">
        <template #default="{ data }">
          <div style="display: flex; flex-direction: row; gap: 10px; align-items: center">
            <vxe-input
              v-model="data.startDate"
              placeholder="开始时间"
              type="date"
              style="flex: 1"
            ></vxe-input>
            <span>-</span>
            <vxe-input
              v-model="data.endDate"
              placeholder="结束时间"
              type="date"
              style="flex: 1"
            ></vxe-input>
          </div>
        </template>
      </vxe-form-item>
      <vxe-form-item title="风险等级" field="documentRisk" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-select v-model="data.documentRisk" placeholder="请选择风险等级" clearable>
            <vxe-option label="高" value="高"></vxe-option>
            <vxe-option label="中" value="中"></vxe-option>
            <vxe-option label="低" value="低"></vxe-option>
          </vxe-select>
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
      <vxe-form-item title="退单小类" field="backSmallType" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.backSmallType"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="是否申诉" field="isOperationPostAppeal" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-select
            v-model="data.isOperationPostAppeal"
            placeholder="请选择"
            clearable
            @keyup.enter="handleQuery"
          >
            <vxe-option label="是" value="1"></vxe-option>
            <vxe-option label="否" value="0"></vxe-option>
          </vxe-select>
        </template>
      </vxe-form-item>
      <vxe-form-item title="申诉结果" field="appealOutcome" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-select
            v-model="data.appealOutcome"
            placeholder="请选择"
            clearable
            @keyup.enter="handleQuery"
          >
            <vxe-option label="通过" value="通过"></vxe-option>
            <vxe-option label="驳回" value="驳回"></vxe-option>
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
      :data="myFlawList"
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
      <vxe-column field="appealResult" title="申诉结果" width="120" align="center">
        <template #default="{ row }">
          <el-button v-if="row.isXcFlag === '1' && row.billFlag === '9'" type="danger" size="small">
            驳回
          </el-button>
          <el-button
            v-else-if="row.isXcFlag === '0' && row.billFlag === '9'"
            type="success"
            size="small"
          >
            通过
          </el-button>
          <el-button v-else type="info" size="small"> 未完结 </el-button>
        </template>
      </vxe-column>
      <template v-for="(column, index) of columnList" :key="index">
        <vxe-column
          :field="column.prop"
          :title="column.label"
          :width="column.width"
          :visible="column.visible"
          align="center"
          :filters="filterOptions"
          :filter-method="filterMethod"
          sortable
        >
          <!-- 单元格内容 -->
          <template #default="{ row, column }">
            <!-- 新增：是否申诉 -->
            <span v-if="column.field === 'isOperationPostAppeal'">
              {{ row[column.field] === '1' ? '是' : row[column.field] === '0' ? '否' : '' }}
            </span>
            <!-- 单据跳转 -->
            <span v-else-if="column.field === 'processNumber'">
              <el-button type="text" @click="handleJumpToAppeal(row)">
                {{ row.processNumber }}
              </el-button>
            </span>
            <!-- 新增：是否需要消除影响 -->
            <span v-else-if="column.field === 'isMitigationNeeded'">
              {{ row[column.field] === '1' ? '是' : row[column.field] === '0' ? '否' : '' }}
            </span>
            <!-- 判断是否是 isQualityAccident 字段 -->
            <span v-else-if="column.field === 'isQualityAccident'">
              {{ row[column.field] === '1' ? '是' : row[column.field] === '0' ? '否' : '' }}
            </span>
            <span v-else-if="column.field === 'billFlag'">
              {{
                row[column.field] === '0'
                  ? '未开始'
                  : row[column.field] === '1'
                    ? '处理中'
                    : row[column.field] === '9'
                      ? '已完成'
                      : row[column.field]
              }}
            </span>
            <!-- 判断是否是可编辑字段 -->
            <span v-else-if="!isEditableColumn(column.field)">
              {{ row[column.field] }}
            </span>
            <vxe-input
              v-else
              v-model="row[column.field]"
              :type="column.field === 'estFinishDate' ? 'datetime' : 'text'"
              placeholder="请填写"
              :value-format="'yyyy-MM-dd HH:mm:ss'"
              clearable
              @input="
                (value) => {
                  handleCellEdit(row, column.field, value)
                }
              "
              :class="{ 'modified-cell': isModified(row, column.field) || row._updateKey }"
            />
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
    <span style="font-size: 14px; color: red"
      >本年质量事故{{ quaYearCount }}起，涉及金额{{ totalInvolvedAmount }}元</span
    >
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

    <!-- 批量填写对话框 -->
    <vxe-modal
      v-model="batchEditOpen"
      :title="'批量填写'"
      width="600"
      min-width="500"
      min-height="400"
      :loading="submitLoading"
      resize
      esc-closable
      destroy-on-close
    >
      <template #default>
        <vxe-form
          ref="batchEditFormRef"
          :data="batchEditFormData"
          title-align="right"
          title-width="140"
          @submit="submitBatchEditForm"
        >
          <!-- 部门改善措施 -->
          <vxe-form-item field="improveMeasures" title="部门改善措施" :span="24" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.improveMeasures" placeholder="请输入改善措施" clearable />
            </template>
          </vxe-form-item>

          <!-- 计划完成时间 -->
          <vxe-form-item field="estFinishDate" title="计划完成时间" :span="24" :item-render="{}">
            <template #default="{ data }">
              <vxe-input
                v-model="data.estFinishDate"
                type="datetime"
                placeholder="请选择日期和时间"
              />
            </template>
          </vxe-form-item>

          <vxe-form-item align="center" title-align="left" :span="24">
            <template #default>
              <vxe-button type="submit" status="primary">确 定</vxe-button>
              <vxe-button @click="batchEditOpen = false">取 消</vxe-button>
            </template>
          </vxe-form-item>
        </vxe-form>
      </template>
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

<script setup name="myFlaw">
import {
  listFlawpending,
  listQuaFlawpending,
  getMyChartData,
  getMyNotice,
  getMyQuaCount
} from '@//api/work/flawpending'
import FlowPreviewDrawer from '@//views/work/QualityCycleRegistration/FlowPreviewDrawer.vue'
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from 'vuedraggable'
import * as echarts from 'echarts'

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
import { getUserProfile } from '@//api/system/user'
import { getImproveList } from '@//api/work/flawImproveMeasure'

const { proxy } = getCurrentInstance()
const tableRef = ref()
const toolbarRef = ref()
const myFlawList = ref([])
const loading = ref(true)
const showSearch = ref(false)
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const userCode = ref('')
const batchEditOpen = ref(false)
const myDept = ref('')
const myNotice = ref('')
const batchEditFormData = ref({
  improveMeasures: '',
  estFinishDate: ''
})
const selectedRows = ref([])

// 图表数据
const chartData1 = ref({
  xAxisData: [],
  seriesData: []
})

const chartData2 = ref({
  xAxisData: [],
  seriesData: []
})

let chart1 = null
let chart2 = null
// 显隐列相关配置
const showLayoutSet = ref(false)
// 列信息
const columnList = ref([
  {
    label: '瑕疵单据号',
    prop: 'processNumber',
    width: '200',
    visible: true
  },
  {
    label: '发生时间',
    prop: 'approveTime',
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
    label: '风险等级',
    prop: 'documentRisk',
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
    label: '错误类型',
    prop: 'issueType',
    width: '200',
    visible: true
  },
  {
    label: '质量事故',
    prop: 'isQualityAccident',
    width: '200',
    visible: true
  },
  {
    label: '退单大类',
    prop: 'backBigType',
    width: '200',
    visible: true
  },
  {
    label: '退单小类',
    prop: 'backSmallType',
    width: '200',
    visible: true
  },
  {
    label: '退单原因/问题描述',
    prop: 'backComm',
    width: '200',
    visible: true
  },
  {
    label: '是否申诉',
    prop: 'isOperationPostAppeal',
    width: '200',
    visible: true
  },
  {
    label: '是否需要消除影响',
    prop: 'isMitigationNeeded',
    width: '200',
    visible: true
  },
  {
    label: '影响消除措施',
    prop: 'impactElimMeasures',
    width: '200',
    visible: true
  },
  {
    label: '落地责任人',
    prop: 'ameliorationResp',
    width: '200',
    visible: true
  },
  {
    label: '瑕疵原因',
    prop: 'loopReason',
    width: '200',
    visible: true
  },
  {
    label: '是否需要改善',
    prop: 'isImproveNeeded',
    width: '200',
    visible: true
  },
  {
    label: '改善措施',
    prop: 'improveMeasures',
    width: '200',
    visible: true
  },
  {
    label: '计划完成时间',
    prop: 'estFinishDate',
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
  url: `${import.meta.env.VITE_APP_BASE_API}/work/myFlaw/importData`
})
// 定义可编辑字段列表
const editableFields = new Set([
  'qualityAccidentReportNo', // 质量事故编号
  'improveMeasures', // 部分改善措施
  'estFinishDate' // 计划完成时间
])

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

// 判断是否是可编辑列
function isEditableColumn(field) {
  return editableFields.has(field)
}

// 追踪修改的行与单元格样式
const modifiedRows = ref(new Map())
const modifiedCells = ref(new Map())

function isModified(row, field) {
  return modifiedCells.value.has(`${row.id}-${field}`)
}

function handleCellEdit(row, field, value) {
  // const originalRow = QualityCycleRegistrationList.value.find((r) => r.id === row.id)

  if (!modifiedRows.value.has(row.id)) {
    modifiedRows.value.set(row.id, {})
  }

  const changes = modifiedRows.value.get(row.id)

  changes[field] = value
  const key = `${row.id}-${field}`
  modifiedCells.value.set(key, true)

  if (Object.keys(changes).length === 0) {
    modifiedRows.value.delete(row.id)
  }
}

// 提交批量填写表单
function submitBatchEditForm() {
  const { improveMeasures } = batchEditFormData.value
  const { estFinishDate } = batchEditFormData.value

  if (!improveMeasures && !estFinishDate) {
    VXETable.modal.message({ content: '改善措施或计划完成时间至少填写一项', status: 'warning' })
    return
  }

  // 更新所有选中行
  for (const row of selectedRows.value) {
    if (improveMeasures) {
      row.improveMeasures = improveMeasures
      handleCellEdit(row, 'improveMeasures', improveMeasures)
    }

    if (estFinishDate) {
      const formattedDate = formatDateTime(estFinishDate)
      row.estFinishDate = formattedDate
      handleCellEdit(row, 'estFinishDate', formattedDate)
    }

    // 强制触发 Vue 响应式更新
    row._updateKey = Math.random()
  }

  // 关闭对话框
  batchEditOpen.value = false

  VXETable.modal.message({ content: '已批量填写选中行', status: 'success' })
}

// 表单相关参数
const data = reactive({
  select: {
    startDate: null,
    endDate: null,
    risk: null
  },
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    currentNodeId: null,
    approveRes: null,
    approveComment: null,
    ownerId: null,
    loopName: null,
    loopDetail: null,
    loopTime: null,
    businessSegment: null,
    myDept: null,
    loopOccurDate: null,
    loopRecorder: null,
    loopReason: null,
    loopSource: null,
    documentNumber: null,
    approveTime: null,
    startDate: null,
    endDate: null,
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
    cheakPoint: null,
    involvedAmount: null,
    payee: null,
    operationPostFirst: null,
    operationPostSecond: null,
    operationPostThird: null,
    operationPostGroupFirst: null,
    operationPostGroupSecond: null,
    operationPostGroupThird: null,
    appealId: null,
    isOperationPostAppeal: null,
    appealOutcome: null,
    appealReason: null,
    appealType: null,
    isDirectorApproveAppeal: null,
    directorOpinion: null,
    isFinalApproveAppeal: null,
    finalOpinion: null,
    appealReconResult: null,
    appealReconComments: null,
    isOperationLoop: null,
    loopIssueMajorType: null,
    loopIssueMidType: null,
    loopIssueMinorType: null,
    isPerfAssess: null,
    incPerfMonth: null,
    isQualityAccident: null,
    qualityAccidentReportNo: null,
    lossAmount: null,
    isFirstCorrectRecur: null,
    isMitigationNeeded: null,
    impactElimMeasures: null,
    impactElimCompleteDate: null,
    improveType: null,
    leaderImproveMeasures: null,
    improveMeasures: null,
    implementationAction: null,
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
    backBigType: null,
    backSmallType: null,
    backComm: null,
    billFlag: null
  },
  formRules: {
    isDeleted: [{ required: true, message: '是否删除 1表示是 0表示否不能为空' }],
    billFlag: [{ required: true, message: '瑕疵单据状态不能为空' }]
  }
})
const { queryParams, form, formRules, select } = toRefs(data)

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
  getlayout('work_myFlaw').then((res) => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), 'work_myFlaw')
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

// 定义单据类型表总环比
const chartDescription = ref({
  totalCount: '',
  totalXcCount: '',
  totalDefectRate: '',
  totalGrowthRate: ''
})

// top5高频瑕疵
const chartDescriptionTop = ref({
  currentPeriod: '',
  percentage: 0,
  topTotal: 0,
  totalFlaws: 0
})

// 日期选择框的内容
const timeRange = ref('today') // 默认值为 'today'

function initTime() {
  // 初始化风险等级
  select.value.risk = '高'
  // 初始化时间范围
  const now = new Date()
  select.value.startDate = formatDate(now)
  select.value.endDate = formatDate(now)
}

function handleTimeRangeChange(event) {
  // 提取真实 value 值，兼容事件对象和字符串两种情况
  const value = typeof event === 'object' ? (event?.value ?? '') : event

  // 防御性编程：仅允许预期的时间范围值
  const validRanges = [
    'today',
    'yesterday',
    'thisWeek',
    'lastWeek',
    'thisMonth',
    'lastMonth',
    'custom'
  ]
  if (!validRanges.includes(value)) {
    console.warn('无效时间范围:', value)
    return
  }

  // 打印当前选择的时间范围
  console.log('当前选择的时间范围:', value)

  const today = new Date()
  let startDate
  let endDate

  switch (value) {
    case 'today':
      startDate = endDate = formatDate(today)
      break
    case 'yesterday':
      const yesterday = new Date(today)
      yesterday.setDate(today.getDate() - 1)
      startDate = endDate = formatDate(yesterday)
      break
    case 'thisWeek':
      const firstDay = new Date(today)
      firstDay.setDate(today.getDate() - today.getDay() + 1) // 周一
      const lastDay = new Date(today)
      lastDay.setDate(today.getDate() + (7 - today.getDay())) // 周日
      startDate = formatDate(firstDay)
      endDate = formatDate(lastDay)
      break
    case 'lastWeek':
      const lastMonday = new Date(today)
      lastMonday.setDate(today.getDate() - today.getDay() - 6) // 上周一
      const lastSunday = new Date(today)
      lastSunday.setDate(today.getDate() - today.getDay()) // 上周日
      startDate = formatDate(lastMonday)
      endDate = formatDate(lastSunday)
      break
    case 'thisMonth':
      startDate = formatDate(new Date(today.getFullYear(), today.getMonth(), 1)) // 本月第一天
      endDate = formatDate(today)
      break
    case 'lastMonth':
      const lastMonthFirstDay = new Date(today.getFullYear(), today.getMonth() - 1, 1)
      const lastMonthLastDay = new Date(today.getFullYear(), today.getMonth(), 0)
      startDate = formatDate(lastMonthFirstDay)
      endDate = formatDate(lastMonthLastDay)
      break
    case 'custom':
      // 不做处理，等待用户手动选择日期
      return
    default:
      return
  }

  // 更新查询参数
  select.value.startDate = startDate
  select.value.endDate = endDate

  console.log('***************')
  console.log(select.value.startDate)
  console.log(select.value.endDate)

  // 主动刷新数据
  fetchChartData()
}

// 格式化日期函数
function formatDate(date) {
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

function updateChart() {
  // 处理第一个图表：单据类型分析（改为横向柱状图）
  if (chart1 && chartData1.value) {
    const xAxisData = chartData1.value.xAxisData || []
    const seriesData = chartData1.value.seriesData || {}
    const growthRateData = chartData1.value.growthRateData || []

    // 构建系列数据

    // 添加总量文本标签
    const totalLabelSeries = {
      name: '环比',
      type: 'bar',
      stack: '环比',
      itemStyle: {
        color: '#f1d13e'
      }, // 柱子颜色
      label: {
        margin: 40,
        show: true,
        position: 'right',
        formatter(params) {
          const growthRate = growthRateData[params.dataIndex] ?? 0
          const arrow = growthRate >= 0 ? '▲' : '▼'
          const rateText = `${Math.round(Math.abs(growthRate))}%`

          return `{${growthRate >= 0 ? 'up' : 'down'}|${arrow}}{rate|${rateText}}环比`
        },
        rich: {
          total: {
            fontSize: 12,
            fontWeight: 'bold'
          },
          up: {
            color: '#ff0000'
          },
          down: {
            color: '#008000'
          }
        }
      },
      data: seriesData,
      z: 9999
    }

    // 将总量系列加入到 barSeries 最后
    const series = [totalLabelSeries]

    chart1.setOption({
      title: { text: '单据类型分析' },
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' },
        formatter(items) {
          return items
            .map((item) => {
              const growthRate = item.value ?? 0
              const arrow = growthRate >= 0 ? '▲' : '▼'
              const rateText = `${Math.round(Math.abs(growthRate))}%`

              // 获取 seriesDetail 中的 xcCount 和 standardCount
              const detail = chartData1.value.seriesDetail?.find((d) => d.type === item.name)
              const xcCount = detail?.xcCount ?? 0
              const standardCount = detail?.standardCount ?? 0
              const color = '#f1d13e'
              // 返回三行结构：
              // 第一行：X轴名称
              // 第二行：(颜色标识) 环比 + 数值%
              // 第三行：xcCount / standardCount
              return `          ${item.name}<br/>
          <span style="display:inline-block;margin:2px 0;border-radius:50%;width:6px;height:6px;background:${color}"></span> 环比: ${rateText}<br/>
          ${xcCount} / ${standardCount}        `
            })
            .join('<br>')
        }
      },
      legend: {
        data: ['环比'],
        orient: 'vertical',
        right: 0,
        top: 'center',
        type: 'scroll',
        textStyle: {
          fontSize: 10
        },
        padding: [20, 10]
      },
      grid: {
        right: 120,
        left: 60,
        bottom: 30,
        top: 30
      },
      xAxis: {
        type: 'value',
        boundaryGap: false,
        axisLabel: {
          formatter(value) {
            return `${value}%` // 在 X 轴上添加 %
          }
        },
        max: calculateSuitableMax(seriesData)
      },
      yAxis: {
        type: 'category',
        data: xAxisData.map((item) => `${item}`), // 在每个分类名称后添加 %
        axisLabel: {
          rotate: 0,
          margin: 5,
          fontSize: 12,
          color: 'black',
          formatter(value) {
            const maxLength = 5
            return value.length > maxLength ? `${value.slice(0, maxLength)}...` : value
          }
        }
      },
      series
    })
  }

  // 处理第二个图表：高频瑕疵
  if (chart2 && chartData2.value) {
    const xAxisData = chartData2.value.xAxisData || []
    const seriesData = chartData2.value.seriesData || {}

    // 获取所有单据类型（如：差旅费用等）
    const documentTypes = [
      ...new Set(
        Object.values(seriesData).flatMap((typeData) =>
          Array.isArray(typeData) ? typeData.map((item) => item.documentType) : []
        )
      )
    ]

    // 构建 ECharts 系列数据
    const barSeries = documentTypes.map((documentType) => ({
      name: documentType,
      type: 'bar',
      stack: '总量',
      label: {
        show: false,
        position: 'right',
        formatter(params) {
          return params.value > 0 ? params.value : ''
        }
      },
      data: xAxisData.map((defectType) => {
        const typeData = seriesData[defectType]
        if (typeData && Array.isArray(typeData)) {
          const item = typeData.find((d) => d && d.documentType === documentType)
          return item ? item.total : 0
        }
        return 0
      }),
      // 添加鼠标悬停提示
      tooltip: {
        trigger: 'item',
        formatter: (params) => {
          const defectType = params.name
          const documentType = params.seriesName

          const typeData = seriesData[defectType]
          if (typeData && Array.isArray(typeData)) {
            const item = typeData.find((d) => d && d.documentType === documentType)
            if (item) {
              const businessTypes = item.businessTypes || {}
              const total = item.total || 0

              // 构建详细信息字符串
              let detailStr = ''
              for (const [key, value] of Object.entries(businessTypes)) {
                detailStr += `${key}: ${value}<br/>`
              }

              return `${detailStr}`
            }
          }

          return `${defectType}<br/>${documentType}: ${params.value}`
        },
        // 添加以下配置以解决内容被挡住的问题
        confine: true, // 是否将 tooltip 框限制在图表的区域内
        enterable: true, // 鼠标是否可进入提示框浮层中
        extraCssText: 'max-width: 400px; white-space: normal; word-break: break-all;' // 添加最大宽度和换行
      }
    }))

    // 计算每个分类的总量
    const totalValues = xAxisData.map((defectType) => {
      return documentTypes.reduce((sum, documentType) => {
        const typeData = seriesData[defectType]
        if (typeData && Array.isArray(typeData)) {
          const item = typeData.find((d) => d && d.documentType === documentType)
          return sum + (item ? item.total : 0)
        }
        return sum
      }, 0)
    })

    // 添加总量文本标签系列
    const totalLabelSeries = {
      name: '总量',
      type: 'bar',
      stack: '总量',
      itemStyle: { color: 'transparent' }, // 隐藏柱子
      label: {
        show: true,
        position: 'right',
        formatter(params) {
          const total = totalValues[params.dataIndex] ?? 0
          const growthRate = chartData2.value.growthRateData?.[params.dataIndex] ?? 0
          const arrow = growthRate >= 0 ? '▲' : '▼'
          const rateText = `${Math.round(Math.abs(growthRate))}%`

          // 使用 up/down 标签包裹箭头，数字用 rate 标签包裹
          return `{total|${total}单}({${growthRate >= 0 ? 'up' : 'down'}|${arrow}}{rate|${rateText}})`
        },
        rich: {
          total: {
            fontSize: 12,
            fontWeight: 'bold'
          },
          up: {
            color: '#ff0000'
          },
          down: {
            color: '#008000'
          }
        }
      },
      data: totalValues,
      z: 9999
    }

    // 将总量系列加入到 barSeries 最后
    const series = [...barSeries, totalLabelSeries]

    chart2.setOption({
      title: { text: '高频瑕疵（TOP5）' },
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      legend: {
        data: [...documentTypes, '总量'],
        orient: 'vertical', // 垂直排列
        right: 0, // 距离右边距
        top: 'center', // 垂直居中
        type: 'scroll', // 启用滚动
        textStyle: {
          fontSize: 10
        },
        padding: [20, 10] // 可选：内边距调整
      },
      grid: {
        right: 155,
        left: 60,
        bottom: 30,
        top: 30
      },
      xAxis: {
        type: 'value',
        boundaryGap: false,
        max: calculateSuitableMax(totalValues)
      },
      yAxis: {
        type: 'category',
        data: xAxisData,
        axisLabel: {
          rotate: 0, // 旋转角度
          margin: 5, // 与柱子的距离
          fontSize: 12, // 字号
          color: '#333', // 文字颜色
          // 启用富文本（rich）支持 HTML 标签
          formatter(value) {
            const maxLength = 5
            return value.length > maxLength ? `${value.slice(0, maxLength)}...` : value
          }
        }
      },
      series
    })
  }
}
// 用于将原始数据结构转换成 ECharts 可用的扁平结构
function transformSeriesData(originalData) {
  const result = []
  Object.keys(originalData).forEach((typeName) => {
    const items = originalData[typeName]
    Object.keys(items).forEach((subType) => {
      const value = items[subType]
      if (value > 0) {
        // 只保留大于 0 的子柱
        result.push({
          name: `${typeName}_${subType}`,
          value,
          typeName,
          subType
        })
      }
    })
  })
  return result
}

function calculateSuitableMax(totalValues) {
  const maxValue = Math.max(...totalValues)
  // 取比最大值大一些的整十数
  let suitableMax = Math.ceil(maxValue / 10) * 10
  // 如果最大值本身很小，则增加一点空间
  if (maxValue < 5) suitableMax = 5
  return suitableMax
}

// 初始化表格
function initCharts() {
  chart1 = echarts.init(document.getElementById('barChart1'))
  chart1.setOption({
    title: { text: '单据类型分析' },
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    legend: {
      data: []
    },
    xAxis: {
      type: 'category',
      data: []
    },
    yAxis: {
      type: 'value'
    },
    series: []
  })

  // 添加点击事件
  chart1.on('click', function (params) {
    // 改为使用 params.name 和 params.seriesType 判断是否是行点击
    if (params && params.name && params.seriesType === 'bar') {
      const typeName = params.name
      // 调用listFlawpending方法
      queryParams.value = {}
      queryParams.value.documentType = typeName
      listFlawpending(queryParams.value).then((res) => {
        myFlawList.value = res.rows.map((row) => reactive(row))
        total.value = res.total
        loading.value = false
      })
    } else if (params.componentType === 'xAxis' || params.componentType === 'yAxis') {
      handleQuery()
    }
  })

  chart2 = echarts.init(document.getElementById('barChart2'))
  chart2.setOption({
    title: { text: '高频瑕疵（TOP5）' },
    tooltip: {},
    xAxis: {
      type: 'value',
      boundaryGap: false,
      max: 100
    },
    yAxis: {
      type: 'category',
      data: [],
      axisLabel: {
        rotate: 45,
        margin: 30
      }
    },
    series: [
      {
        type: 'bar',
        data: [],
        itemStyle: { color: '#67C23A' },
        label: { show: true, position: 'right' }
      }
    ]
  })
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
      saveLayoutDept(JSON.stringify(columnList.value), 'work_myFlaw', layout.layoutDeptId)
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
  // 重刷一遍single和multiple
  resetSingleMultiple()
  // 清空表格选择框
  clearSelected()
  queryParams.value.ownerId = userCode.value
  console.log('当前查询列表', queryParams.value.ownerId)
  listFlawpending(queryParams.value).then((response) => {
    myFlawList.value = response.rows.map((row) => reactive(row))
    getImproveList(myFlawList.value).then((res) => {
      myFlawList.value = res.data
    })
    total.value = response.total
    loading.value = false
  })
  getMyNotice(myDept.value).then((res) => {
    console.log('获取我的通知', res)
    myNotice.value = res.msg
  })
}

// 获取当前用户usercode,之后初始化
function getUsercodeAndGetlist() {
  getUserProfile().then((response) => {
    userCode.value = response.data.userCode
    myDept.value = response.data.myDept
    console.log(myDept.value)
    getList()
  })
}
// 本年质量事故数量
const quaYearCount = ref('0')
// 本年质量事故损失总金额
const totalInvolvedAmount = ref('0')
// 获取今年质量事故数量和损失总金额
function getMyCount() {
  getMyQuaCount().then((res) => {
    if (res) {
      quaYearCount.value = res.quaYearCount
      totalInvolvedAmount.value = res.totalInvolvedAmount
    }
  })
}
function fetchChartData() {
  const params = {
    startDate: select.value.startDate,
    endDate: select.value.endDate
  }
  //  第一步：清空数据源
  chartData1.value = { xAxisData: [], seriesData: {} }
  chartData2.value = { xAxisData: [], seriesData: {} }

  // 第二步：重置图表（不等待响应）
  clearChart(chart1, '单据类型分析')
  clearChart(chart2, '高频瑕疵（TOP5）')

  // 第三步：获取新数据并更新图表
  getMyChartData(params).then((response) => {
    console.log('获取新数据并更新图表', response.data)
    chartData1.value = response.data.chart1
    chartData2.value = response.data.chart2
    if (response.data.chart1?.description) {
      chartDescription.value.totalCount = response.data.chart1.description.totalCount
      chartDescription.value.totalDefectRate = response.data.chart1.description.totalDefectRate
      chartDescription.value.totalXcCount = response.data.chart1.description.totalXcCount
      chartDescription.value.totalGrowthRate = response.data.chart1.description.totalGrowthRate
    }
    if (response.data.chart2?.description) {
      chartDescriptionTop.value = {
        ...chartDescriptionTop.value,
        ...response.data.chart2.description
      }
    }
    updateChart()
  })

  // 第四步: 获取表格的对应数据

  const tableParams = {
    pageNum: 1,
    pageSize: 20,
    ownerId: userCode.value,
    documentRisk: queryParams.value.documentRisk,
    loopName: queryParams.value.loopName,
    loopDetail: queryParams.value.loopDetail,
    processNumber: queryParams.value.processNumber,
    qualityAccidentReportNo: queryParams.value.qualityAccidentReportNo,
    issueDesc: queryParams.value.issueDesc,
    documentType: queryParams.value.documentType,
    businessType: queryParams.value.businessType,
    involvedAmount: queryParams.value.involvedAmount,
    loopIssueMajorType: queryParams.value.loopIssueMajorType,
    loopIssueMinorType: queryParams.value.loopIssueMinorType,
    loopIssueMidType: queryParams.value.loopIssueMidType,
    leaderImproveMeasures: queryParams.value.leaderImproveMeasures,
    processType: queryParams.value.processType,
    costClass: queryParams.value.costClass,
    billflag: queryParams.value.billflag,
    improveMeasures: queryParams.value.improveMeasures,
    estFinishDate: queryParams.value.estFinishDate,
    startDate: select.value.startDate,
    endDate: select.value.endDate
  }

  listQuaFlawpending(tableParams).then((response) => {
    console.log('表格的对应数据', response)
    myFlawList.value = response.rows.map((row) => reactive(row))
    total.value = response.total
    loading.value = false
  })
}

/**
 * 清空指定 ECharts 实例的图表内容，并显示“暂无数据”提示
 * @param {Object} chart - ECharts 实例
 * @param {string} chartName - 图表标题
 */
function clearChart(chart, chartName) {
  if (!chart) return

  chart.clear()
  chart.setOption({
    title: {
      text: `${chartName}\n(暂无数据)`,
      textAlign: 'center',
      left: '50%'
    },
    tooltip: null,
    legend: {
      data: []
    },
    xAxis: {
      data: [],
      axisLabel: { show: true },
      axisLine: { show: true },
      axisTick: { show: true }
    },
    yAxis: {
      data: [],
      axisLabel: { show: true },
      axisLine: { show: true },
      axisTick: { show: true }
    },
    series: []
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

function resizeCharts() {
  if (chart1) chart1.resize()
  if (chart2) chart2.resize()
}

// 下载模板操作
function importTemplate() {
  proxy.download('work/myFlaw/importTemplate', {}, `myFlaw_template_${new Date().getTime()}.xlsx`)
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

function formatDateTime(date) {
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0') // 月份从0开始
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  const seconds = String(d.getSeconds()).padStart(2, '0')

  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 瑕疵单号跳转
function handleJumpToAppeal(row) {
  const openUrlInNewTab = (url) => {
    const link = document.createElement('a')
    link.href = url
    link.target = '_blank'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
  }
  let url
  if (row.billFlag === '0') {
    url =
      row.appealTime === '1'
        ? `/work/FlawpendingAppeal/auditFlawpendingAppeal/${row.id}`
        : `/work/FlawpendingAppeal/auditSecondpendingAppeal/${row.id}`
  } else {
    url = `/work/FlawpendingAppeal/onlyRead/${row.processNumber}`
  }
  // 统一调用打开链接的方法
  openUrlInNewTab(url)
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
  // 获取对应今年单量
  getMyCount()
  // 初始化列表
  getUsercodeAndGetlist()
  //  初始化时间范围
  // initTime()
  // // 初始化图表 1111
  // initCharts()
  // // 加载一次初始数据
  // fetchChartData()
  // 开启定时刷新
  // startAutoRefresh()
  // 初始化自定义布局
  initLayout()
  // 调用 calculateFirstSectionHeight 函数来计算并更新第一部分的 高
  calculateFirstSectionHeight()
  // 使用 window.addEventListener 监听窗口大小变化事件，在窗口大小发生变化时自动重新计算和更新第一部分的高度。
  window.addEventListener('resize', calculateFirstSectionHeight)
})

onBeforeUnmount(() => {
  // 取消监听窗口大小变化事件，以避免出现内存泄漏。
  window.removeEventListener('resize', calculateFirstSectionHeight)
  window.removeEventListener('resize', resizeCharts)
  // stopAutoRefresh()
  if (chart1) chart1.dispose()
  if (chart2) chart2.dispose()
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
.chart-container {
  display: flex;
  justify-content: space-between; /* 左右分布 */
  margin-bottom: 20px;
}

.bar-chart {
  width: 49%; /* 留一点间距 */
  height: 300px;
  background-color: #fff;
  border: 1px solid #ebeef5;
  padding: 10px;
  box-sizing: border-box;
}
.chart-container {
  display: flex;
  flex-direction: column; /* 纵向排列 */
  gap: 20px; /* 上下控件之间留点间距 */
  margin-bottom: 20px;
}

.chart-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background-color: #f9f9f9;
  border-radius: 4px;
}

.date-range-picker {
  display: flex;
  align-items: center;
  gap: 5px;
}

.charts-row {
  display: flex;
  justify-content: space-between; /* 横向分布 */
  gap: 10px; /* 图表之间留点空隙 */
}

.bar-chart {
  width: 49%; /* 并排显示 */
  height: 300px;
  background-color: #fff;
  border: 1px solid #ebeef5;
  padding: 10px;
  box-sizing: border-box;
}
.chart-description-inline {
  margin-top: 8px;
  margin-left: 10px;
  font-size: 13px;
  color: #666;
  width: 48%; /* 约占半行 */
  float: left; /* 左对齐 */
  clear: both; /* 清除浮动影响 */
}
.icon-up {
  color: red;
  font-size: 18px;
  margin: 0 4px;
}
.icon-down {
  color: green;
  font-size: 18px;
  margin: 0 4px;
}
.chart-description-row {
  display: flex;
  justify-content: space-between; /* 或 center、space-around 等 */
  gap: 16px; /* 可选：两段之间的间距 */
}

.chart-description-container {
  flex: 1 1 48%; /* 每个元素各占约 48%，加上 gap 的空间 */
  min-width: 300px; /* 可选：防止过小屏幕下挤压 */
}

:deep(.modified-cell .vxe-input--inner) {
  background-color: #88e34c !important;
}

.issue-scroll-container {
  white-space: nowrap;
  overflow: hidden;
  width: 100%;
  position: relative;
}

.issue-scroll-content {
  display: inline-block;
  animation: scrollLeft 75s linear infinite;
  transform: translateY(-2px); /* 视觉微调对齐 */
  color: red;
}

@keyframes scrollLeft {
  0% {
    transform: translateX(100%);
  }
  100% {
    transform: translateX(-100%);
  }
}
/* 确保 ECharts tooltip 能正确显示长内容 */
.echarts-tooltip {
  max-width: 400px !important;
  white-space: normal !important;
  word-break: break-all !important;
}

/* 为图表容器添加溢出可见属性，防止 tooltip 被裁剪 */
.bar-chart {
  width: 49%; /* 并排显示 */
  height: 300px;
  background-color: #fff;
  border: 1px solid #ebeef5;
  padding: 10px;
  box-sizing: border-box;
  overflow: visible; /* 允许内容溢出 */
}
</style>
