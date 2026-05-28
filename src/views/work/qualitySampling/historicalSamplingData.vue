<template>
  <div class="app-container">
    <!-- 统计指标卡片区域 -->
    <div class="stats-card-row">
      <div class="stats-card" style="min-width: 160px;">
        <div class="card-title">总抽检项目</div>
        <div class="card-value">{{ totalProjects }}</div>
      </div>
      <div class="stats-card" style="min-width: 160px;">
        <div class="card-title">总抽检单据</div>
        <div class="card-value">{{ totalDocuments }}</div>
      </div>
      <div class="stats-card" style="min-width: 160px;">
        <div class="card-title">平均发现瑕疵率</div>
        <div class="card-value">{{ avgDefectRate }}</div>
      </div>
      <div class="stats-card" style="min-width: 160px;">
        <div class="card-title">平均完成率</div>
        <div class="card-value">{{ avgCompletionRate }}</div>
      </div>
      <div class="stats-card" style="min-width: 160px;">
        <div class="card-title">抽检人瑕疵率</div>
        <div class="card-value">{{ avgSamplerDefectRate }}</div>
      </div>
    </div>
    <!--查询表单-->
    <vxe-form :data="queryParams" v-show="showSearch" title-align="right" title-width="100" @submit="handleQuery" @reset="resetQuery">
            <vxe-form-item title="抽检时间范围" field="samplingCompletionDeadlineRange" :span="12" :item-render="{}">
              <template #default="{ data }">
                <el-date-picker
                        v-model="samplingCompletionDeadlineRange"
                        placeholder="请选择日期范围"
                        type="daterange"
                        @change="handleCreateTimeChange"
                        @input="handleCreateTimeChange"
                        style="width: 100%"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="业务板块" field="businessSegment" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-select
                        v-model="data.businessSegment"
                        placeholder="请选择"
                        clearable
                        @change="handleQuery"
                        filterable
                >
                  <vxe-option
                          v-for="(item, index) in quality_sampling_businessegment"
                          :key="index"
                          :value="item.value"
                          :label="item.label"
                  />
                </vxe-select>
              </template>
            </vxe-form-item>
            <vxe-form-item title="项目分类" field="projectCategory" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-select
                        v-model="data.projectCategory"
                        placeholder="请选择"
                        clearable
                        filterable
                        @change="handleQuery"
                >
                  <vxe-option
                          v-for="(item, index) in quality_sampling_projectcategory"
                          :key="index"
                          :value="item.value"
                          :label="item.label"
                  />
                </vxe-select>
              </template>
            </vxe-form-item>
            <vxe-form-item title="抽检项目名称" field="samplingProjectName" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-select
                        v-model="data.samplingProjectName"
                        placeholder="请选择"
                        clearable
                        @change="handleQuery"
                        filterable
                >
                  <vxe-option
                          v-for="(item, index) in quality_sampling_projectname"
                          :key="index"
                          :value="item.value"
                          :label="item.label"
                  />
                </vxe-select>
              </template>
            </vxe-form-item>
            <vxe-form-item title="抽检人员组别" field="userTeam" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-select
                        v-model="data.userTeam"
                        placeholder="请选择"
                        clearable
                        filterable
                        style="width: 210px"
                >
                  <vxe-option
                          v-for="item in seleuserTeam"
                          :key="item.value"
                          :value="item.value"
                          :label="item.label"
                  />
                </vxe-select>
              </template>
            </vxe-form-item>
            <vxe-form-item title="抽检人员" field="userCode" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-select
                        v-model="data.userCode"
                        placeholder="请选择"
                        clearable
                        filterable
                        style="width: 210px"
                >
                  <vxe-option
                          v-for="item in seleuserLi"
                          :key="item.userId"
                          :value="item.userCode"
                          :label="`${item.userCode}-${item.nickName}`"
                  />
                </vxe-select>
              </template>
            </vxe-form-item>
      <vxe-form-item>
        <template #default>
          <vxe-button type="submit" status="primary">搜索</vxe-button>
          <vxe-button type="reset" >重置</vxe-button>
        </template>
      </vxe-form-item>
    </vxe-form>
    <!--工具栏-->
    <vxe-toolbar ref="toolbarRef" >
      <template #buttons>
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button
              color="#7B68EE"
              plain
              icon="Comment"
              :disabled="single"
            >抽检任务列表</el-button>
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
            v-hasPermi="['work:qualitySampling:export']"
          />
        </el-tooltip>
        <!--刷新-->
        <el-tooltip effect="dark" content="刷新" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-refresh"
            @click="handleQuery()"/>
        </el-tooltip>
        <!--隐藏搜索-->
        <el-tooltip effect="dark" :content="showSearch ? '隐藏搜索' : '显示搜索'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-search"
            @click="showSearch=!showSearch"/>
        </el-tooltip>
        <!--排序-->
        <el-tooltip effect="dark" :content="'排序配置'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-sort"
            @click="onClickSort"/>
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
                  <el-row type="flex" justify="center" align="middle" >
                    <el-col :span="4" style="cursor: move">
                      <el-icon><Rank/></el-icon>
                    </el-col>
                    <el-col :span="20">
                      <vxe-checkbox
                        v-model="element.visible"
                        :content="element.label"
                        size="default"
                        :checked-value="true"
                        :unchecked-value="false">
                      </vxe-checkbox>
                    </el-col>
                  </el-row>
                </template>
              </draggable>
            </div>
            <el-row justify="end">
              <el-button type="warning" size="small"
                         @click="handleLayoutSet">配置模板</el-button>
              <el-button type="primary" size="small" @click="personalLayout">保存</el-button>
            </el-row>
            <!--触发按钮-->
            <template #reference>
              <vxe-button class="tool-item" circle icon="vxe-icon-custom-column" style="float: right;"></vxe-button>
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
      :data="qualitySamplingList"
      :sort-config="{multiple: true, trigger:'cell', chronological:true}"
      :column-config="{resizable:true, isHover:true}"
      :row-config="{isCurrent:true}"
      :scroll-y="{enabled: true}"
      @checkbox-change="checkboxChange"
      @checkbox-all="selectAllCheckboxChange"
      class="mytable-scrollbar">
      <vxe-column type="checkbox" width="50" ></vxe-column>
      <vxe-column type="seq" width="50"></vxe-column>
      <template v-for="(column,index) of columnList" :key="index">
        <vxe-column
                v-if="column.prop === 'billFlag'"
                :field="column.prop"
                :title="column.label"
                :width="column.width"
                :visible="column.visible"
                align="center"
                sortable
                filterable="false"
                :filters="null"
                :filter-method="null"
                :header-cell-class-name="() => 'hide-filter-icon'"
        >
          <!-- billFlag列的自定义展示 -->
          <template #default="{ row }">
            <dict-tag :options="quality_sampling_billflag" :value="row.billFlag" />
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
          <template #default="{ row }">
            <span
              v-if="column.prop === 'taskNo'"
              @click="goToSamplingTaskRelease(row.taskNo)"
              style="color: blue; cursor: pointer; text-decoration: underline;"
            >
              {{ row.taskNo }}
            </span>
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
    </vxe-table>
    <!--分页-->
    <vxe-pager
      background
      v-model:current-page="queryParams.pageNum"
      v-model:page-size="queryParams.pageSize"
      :total="total"
      @page-change="getList"
      :page-sizes="[20,50,100,500,1000,5000,10000]"
      :layouts="['Home', 'PrevJump', 'PrevPage', 'JumpNumber', 'NextPage', 'NextJump', 'End', 'Sizes', 'FullJump', 'Total']">
    </vxe-pager>

    <!--页面模板配置-->
    <vxe-modal v-model="showLayoutSet" title="配置页面布局模板" width="500" min-width="500"
               resize show-zoom esc-closable destroy-on-close>
      <vxe-form :data="layout" title-width="100" @submit="departmentLayout">
        <vxe-form-item field="layoutDeptId" title="模板级别" :item-render="{}" :title-prefix="{ message: '请选择 公司/部门/小组 以配置模板级别', icon: 'vxe-icon-question-circle-fill' }">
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
    <vxe-modal v-model="showSortModal" title="排序配置" width="700" min-width="700"
               resize show-zoom esc-closable destroy-on-close>
      <el-row :gutter="10" type="flex" style="flex-wrap:wrap">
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
              chosenClass="chosenClass">
              <template #item="{ element }">
                <el-row justify="space-between" type="flex" align="middle" style="cursor: move;">
                  <el-col :span="4">
                    <el-icon><Rank/></el-icon>
                  </el-col>
                  <el-col :span="14">
                    {{element.column.label}}
                  </el-col>
                  <el-col :span="6">
                    <vxe-switch
                      v-model="element.sort"
                      :open-value="true" :close-value="false"
                      open-label="升序" close-label="降序"></vxe-switch>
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
              chosenClass="chosenClass">
              <template #item="{ element }">
                <el-row justify="space-between" type="flex" align="middle" style="cursor: move;">
                  <el-col :span="4">
                    <el-icon><Rank/></el-icon>
                  </el-col>
                  <el-col :span="14">
                    {{element.column.label}}
                  </el-col>
                  <el-col :span="6">
                    <vxe-switch
                      v-model="element.sort"
                      :open-value="true" :close-value="false"
                      open-label="升序" close-label="降序"></vxe-switch>
                  </el-col>
                </el-row>
              </template>
            </draggable>
          </el-card>
        </el-col>
      </el-row>
      <el-row justify="end"><vxe-button status="primary" @click="setSort" class="mt10">设置排序</vxe-button></el-row>
    </vxe-modal>
  </div>
</template>

<script setup name="QualitySampling">
import {
  listQualitySampling,
  getQualitySampling,
  delQualitySampling,
  addQualitySampling,
  updateQualitySampling,
  listHistorySampling
} from '@/api/work/qualitySampling'
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from "vuedraggable";

import {getlayout, saveLayoutDept, saveLayoutPersonal} from "@//api/system/layout"
import {getCurrentInstance, nextTick, onMounted, onBeforeUnmount, reactive, ref, toRefs} from "vue";
import {getDept, listDept} from "@//api/system/dept";
import {getToken} from "@//utils/auth";
import { useRouter } from 'vue-router';
import DictTag from '@//components/DictTag/index.vue'
import { listQualitySamplingMdataCategory } from '@//api/work/qualitySamplingMdata'
import { listSeleUser } from '@//api/system/user'

const { proxy } = getCurrentInstance();
const tableRef = ref();
const toolbarRef = ref();
const qualitySamplingList = ref([]);
const loading = ref(true);
const showSearch = ref(false);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const seleuserLi = ref(undefined)
const seleuserTeam = ref(undefined)
const router = useRouter();
const { quality_sampling_billflag, quality_sampling_businessegment} = proxy.useDict('quality_sampling_billflag', 'quality_sampling_businessegment')
const quality_sampling_projectcategory = ref([])
const  quality_sampling_projectname = ref([])
// 存储项目分类主数据
const projectCategoryData = ref([]);
// 新增统计指标数据
const totalProjects = ref(0)
const totalDocuments = ref(400)
const avgDefectRate = ref(8.50)
const avgCompletionRate = ref(94.00)
const avgSamplerDefectRate = ref(0.50)
// 显隐列相关配置
const showLayoutSet = ref(false);
// 列信息
const columnList = ref([

    {
      label: '抽检任务单号',
      prop: "taskNo",
      width: "150",
      visible: true
    },
    {
      label: '项目级别',
      prop: "projectLevel",
      width: "120",
      visible: true
    },
    {
      label: '抽检项目名称',
      prop: "samplingProjectName",
      width: "150",
      visible: true
    },
    {
      label: '抽检完成截止时间',
      prop: "samplingCompletionDeadline",
      width: "165",
      visible: true
    },
    {
      label: '单据量',
      prop: "documentCount",
      width: "130",
      visible: true
    },
    {
      label: '已完成抽检量',
      prop: "completedSamplingCount",
      width: "150",
      visible: true
    },
    {
      label: '抽检完成率',
      prop: "samplingCompletionRate",
      width: "130",
      visible: true
    },
    {
      label: '发现瑕疵率',
      prop: "samplingDetectedDefectRate",
      width: "130",
      visible: true
    },
    {
      label: '抽检人瑕疵率',
      prop: "samplerDefectRate",
      width: "130",
      visible: true
    },
    {
      label: '任务单状态',
      prop: "billFlag",
      width: "200",
      visible: true
    },
]);
/**
 * 获取本月的起始和结束日期（格式：YYYY-MM-DD）
 * @returns {Array} [本月第一天, 本月最后一天]
 */
const getCurrentMonthRange = () => {
  const now = new Date();
  const year = now.getFullYear();
  const month = now.getMonth();

  // 本月第一天
  const startDate = new Date(year, month, 1);
  // 下月第一天减1天 = 本月最后一天
  const endDate = new Date(year, month + 1, 0);

  // 格式化日期为 YYYY-MM-DD
  const formatDate = (date) => {
    const y = date.getFullYear();
    const m = String(date.getMonth() + 1).padStart(2, '0');
    const d = String(date.getDate()).padStart(2, '0');
    return `${y}-${m}-${d}`;
  };

  return [startDate, endDate];
}
// 用户导入参数
const upload = reactive({
  // 是否显示弹出层（用户导入）
  open: false,
  // 弹出层标题（用户导入）
  title: "",
  // 是否禁用上传
  isUploading: false,
  // 是否更新已经存在的用户数据
  updateSupport: 0,
  // 设置上传的请求头部
  headers: { Authorization: "Bearer " + getToken() },
  // 上传的地址
  url: import.meta.env.VITE_APP_BASE_API + "/work/qualitySampling/importData"
});
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    taskNo: null,
    projectLevel: null,
    samplingProjectName: null,
    userTeam: null,
    userName: null,
    userCode: null,
    samplingCompletionDeadline: null,
    samplingCompletionDeadlineStartTime: `${getCurrentMonthRange()[0].getFullYear()}-${String(getCurrentMonthRange()[0].getMonth() + 1).padStart(2, '0')}-${String(getCurrentMonthRange()[0].getDate()).padStart(2, '0')} 00:00:00`,
    samplingCompletionDeadlineEndTime: `${getCurrentMonthRange()[1].getFullYear()}-${String(getCurrentMonthRange()[1].getMonth() + 1).padStart(2, '0')}-${String(getCurrentMonthRange()[1].getDate()).padStart(2, '0')} 23:59:59`,
    documentCount: null,
    completedSamplingCount: null,
    samplingCompletionRate: null,
    samplingDetectedDefectRate: null,
    samplerDefectRate: null,
    billFlag: null,
    createTimeStartTime: `${getCurrentMonthRange()[0].getFullYear()}-${String(getCurrentMonthRange()[0].getMonth() + 1).padStart(2, '0')}-${String(getCurrentMonthRange()[0].getDate()).padStart(2, '0')} 00:00:00`,
    createTimeEndTime: `${getCurrentMonthRange()[1].getFullYear()}-${String(getCurrentMonthRange()[1].getMonth() + 1).padStart(2, '0')}-${String(getCurrentMonthRange()[1].getDate()).padStart(2, '0')} 23:59:59`,
  },
  formRules: {
  }
});
const { queryParams, form, formRules } = toRefs(data);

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
  single.value = checkedRows.value.length !== 1;
  multiple.value = !checkedRows.value.length;
}
function resetSingleMultiple(){
  single.value = true
  multiple.value = true
}
function selectAllCheckboxChange(checked) {
  checkedRows.value = checked.records
  single.value = checkedRows.value.length !== 1;
  multiple.value = !checkedRows.value.length;
}
// 初始化页面布局
function initLayout() {
  getlayout("work_qualitySampling").then(res => {
    //查询到了用户自定义布局
    if (res.msg !== null && res.msg !== undefined) {
      // 将布局json赋值给checkedColumnList
      let list = JSON.parse(res.msg);
      // 检查是否有后来新加的列
      for (let i = 0; i < columnList.value.length; i += 1) {
        if (list.some((item) => item.prop === columnList.value[i].prop) === false) {
          list.push(columnList.value[i])
        }
      }
      columnList.value = list;
    }
    //未查询到用户自定义布局，用原始布局即可
    initColumnSort();
  })
}
// 个人级别布局
function personalLayout() {
  saveLayoutPersonal(JSON.stringify(columnList.value), "work_qualitySampling").then(() => {
    VXETable.modal.message({ content: '个人布局保存成功', status: 'success' })
    showLayoutSet.value = false;
  }).catch((error)=>{
    // 提交失败后，建议用confirm框提示
    VXETable.modal.confirm({ content: error, status: 'error' })
  })
  initColumnSort();

}
// 部门级别布局
const deptOptions = ref([]);
const layout = reactive({
  //布局模板对应的部门
  layoutDeptId:null
})
function handleLayoutSet() {
  showLayoutSet.value = true;
  listDept().then(response => {
    deptOptions.value = proxy.handleTree(response.data, "deptId");
  });
}
function departmentLayout() {
  getDept(layout.layoutDeptId).then(res => {
    VXETable.modal.confirm("模板配置层级为 " + res.data.deptName).then(() => {
      //发送配置到后端
      saveLayoutDept(JSON.stringify(columnList.value), "work_qualitySampling", layout.layoutDeptId).then(() => {
        VXETable.modal.message({ content: '部门布局保存成功', status: 'success' })
        showLayoutSet.value = false;
      }).catch((error)=>{
        // 提交失败后，建议用confirm框提示
        VXETable.modal.confirm({ content: error, status: 'error' })
        showLayoutSet.value = false;
      })
    })
  })
  initColumnSort();

}
// 列顺序拖拽后的事件
const getEend = () => {
  loading.value = true
  // console.log(columnList.value);
  loading.value = false
}

// 表头筛选功能
const filterOptions = ref([
  { data: '' }
])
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

const samplingCompletionDeadlineRange = ref(getCurrentMonthRange());

const clearSelected = () => {
  // 清空选择框
  tableRef.value.clearCheckboxRow()
}

// 集中排序功能
const groupA = ref({
  name:'site',
  pull:true, //可以拖入
  put:true//可以拖出
})
const groupB = ref({
  name:'site',
  pull:true,
  put:true
})
const showSortModal = ref(false)
const columnSortList = ref([])
const selectColumnSortList = ref([])
function onClickSort(){
  showSortModal.value = true;
}
function initColumnSort(){
  columnSortList.value = []
  columnList.value.forEach(item => {
    if (item.visible === true) {
      columnSortList.value.push({
        column: item,
        sort: true
      })
    }
  })
}
// 设置排序按钮
function setSort(){
  const $table = tableRef.value;
  let sortList = []
  // 清除之前排序状态
$table.clearSort()
  // 设置排序
  selectColumnSortList.value.forEach(item => {
    sortList.push({
      field: item.column.prop,
      order: item.sort?'asc':'desc'
    })
  })
  // console.log('sortList', sortList)
$table.sort(sortList)
  showSortModal.value = false
}

// 查询列表
function getList() {
  loading.value = true;
  // 重刷一遍single和multiple
  resetSingleMultiple();
  // 清空表格选择框
  clearSelected()
  listHistorySampling(queryParams.value).then(response => {
    qualitySamplingList.value = response.data.rows;
    total.value = response.data.total;
    totalProjects.value = response.data.totalProjects;
    totalDocuments.value = response.data.totalDocuments;
    avgCompletionRate.value = response.data.avgCompletionRate;
    avgDefectRate.value = response.data.avgDefectRate;
    avgSamplerDefectRate.value = response.data.avgSamplerDefectRate;
    loading.value = false;
  });
}

const handleCreateTimeChange = (dates) => {
  // 兼容 null / undefined / [] / [null, null]
  const isValidDate = (d) => d instanceof Date && !isNaN(d.getTime());

  if (!dates || dates.length !== 2 || !dates.every(isValidDate)) {
    // 清空逻辑
    // queryParams.value.createTimeStartTime = null;
    // queryParams.value.createTimeEndTime = null;
    queryParams.value.samplingCompletionDeadlineStartTime = null;
    queryParams.value.samplingCompletionDeadlineEndTime = null;
    return;
  }

  const [start, end] = dates;
  const formatDate = (date) => {
    const y = date.getFullYear();
    const m = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${y}-${m}-${day}`;
  };

  // queryParams.value.createTimeStartTime = `${formatDate(start)} 00:00:00`;
  // queryParams.value.createTimeEndTime = `${formatDate(end)} 23:59:59`;
  queryParams.value.samplingCompletionDeadlineStartTime = `${formatDate(start)} 00:00:00`;
  queryParams.value.samplingCompletionDeadlineEndTime = `${formatDate(end)} 23:59:59`;
};

// 搜索按钮操作
function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}
// 重置按钮操作
function resetQuery() {
  // 清空查询参数中的日期范围字段
  const monthRange = getCurrentMonthRange();
  samplingCompletionDeadlineRange.value = monthRange; // 选择器显示本月
  queryParams.value.samplingCompletionDeadlineStartTime = `${monthRange[0].getFullYear()}-${String(monthRange[0].getMonth() + 1).padStart(2, '0')}-${String(monthRange[0].getDate()).padStart(2, '0')} 00:00:00`;
  queryParams.value.samplingCompletionDeadlineEndTime = `${monthRange[1].getFullYear()}-${String(monthRange[1].getMonth() + 1).padStart(2, '0')}-${String(monthRange[1].getDate()).padStart(2, '0')} 23:59:59`;

  handleQuery();
}

// 导出按钮操作
function handleExport() {
  proxy.download('work/qualitySampling/export', {
    ...queryParams.value
  }, `历史抽检数据_${new Date().getTime()}.xlsx`)
}

function goToSamplingTaskRelease(taskNo) {
  router.push({
    name: 'samplingTaskRelease',
    query: { taskNo: taskNo }
  });
}

// 表格高度动态变化
const tableHeight = ref(500)
const calculateFirstSectionHeight = () => {
  // 获取当前窗口的高度
  const windowHeight = window.innerHeight;
  // 偏移量，即需要减去的像素值
  const offset = 250;
  // 转换为字符串，并添加单位 'px'，将
  tableHeight.value = `${windowHeight - offset}px`;
  // 打印高度
  // console.log(tableHeight.value);
}

// 获取抽检项目名称主数据
async function getmdataList() {
  try {
    const response = await listQualitySamplingMdataCategory(); // 调用接口
    const data = response.data;

    // 处理项目分类数据
    quality_sampling_projectcategory.value = data.map(item => ({
      value: item.project_category,
      label: item.project_category
    }));

    // 将数据存储到全局变量中
    projectCategoryData.value = data;

    // 默认初始化抽检项目名称为空数组
    quality_sampling_projectname.value = [];
  } catch (error) {
    console.error('获取项目分类主数据失败:', error);
  }
}

// 监听 projectCategory 变化
watch(
        () => queryParams.value.projectCategory,
        (newVal) => {
          if (newVal) {
            // 根据选中的项目分类，过滤出对应的抽检项目名称
            const selectedCategory = projectCategoryData.value.find(
                    item => item.project_category === newVal
            );
            if (selectedCategory) {
              quality_sampling_projectname.value = selectedCategory.sampling_projects.map(project => ({
                value: project.sampling_project_name,
                label: project.sampling_project_name
              }));
            }
          } else {
            // 如果未选择分类，则清空抽检项目名称选项
            quality_sampling_projectname.value = [];
          }
          // 清空已选的抽检项目名称（查询参数中的）
          queryParams.value.samplingProjectName = null;
        }
);

//获取用户下拉
function getUserSelet() {
  listSeleUser().then((response) => {
    seleuserLi.value = response.data
  })
}

// 获取组别
function getGroup() {
  listDept().then((response) => {
    // 筛选出 tag 为 'z' 的数据
    const filteredData = response.data.filter(item => item.tag === 'z')

    // 提取 dept_name 并构造成选项格式
    let teamOptions = filteredData.map(item => ({
      label: item.deptName,
      value: item.deptName
    }))

    // 去重逻辑：根据 value 值去重
    const uniqueTeamOptions = teamOptions.filter((item, index, self) =>
            index === self.findIndex(t => t.value === item.value)
    )

    // 赋值给响应式变量
    seleuserTeam.value = uniqueTeamOptions

  }).catch(error => {
    seleuserTeam.value = []
  })
}


onMounted(() => {
  // 初始化自定义布局
  initLayout();
  // 获取数据
  getList();
  // 获取项目名称主数据
  getmdataList()
  // 用户下拉列表
  getUserSelet()
  // 获取组别
  getGroup()
  // 调用 calculateFirstSectionHeight 函数来计算并更新第一部分的 高
  calculateFirstSectionHeight();
  // 使用 window.addEventListener 监听窗口大小变化事件，在窗口大小发生变化时自动重新计算和更新第一部分的高度。
  window.addEventListener('resize', calculateFirstSectionHeight);
})

onBeforeUnmount(() => {
  // 取消监听窗口大小变化事件，以避免出现内存泄漏。
  window.removeEventListener('resize', calculateFirstSectionHeight);
})

</script>

<style lang='scss' scoped>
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

  .tool-item{
    margin-left: 12px;
  }

  .checkbox_overflow{
    overflow: scroll;
    max-height: 200px;
    overflow-x: hidden;
    margin-bottom: 15px;
    .checkbox_item{
      margin-left: 10px;
    }
  }

  :deep(.el-descriptions__label.el-descriptions__cell.is-bordered-label) {
    width: 130px;
  }
  
  .item{
    height: 23px;
    //display: flex;
    //align-items: center;
    //justify-content: space-between;
  }
  .item:hover{
    background-color: #fdfdfd;
    cursor: move;
  }
  .item+.item{
    border-top:none ;
    //margin-top: 6px;
  }
  /*定义要拖拽元素的样式*/
  .chosenClass{
    background-color: #87CEFA !important;
    opacity: 1!important;
  }
  .sort-card{
    height:385px;
    overflow-y: auto;
  }
  .icon-mid{
    width: 3em;
    height: 3em;
    margin: 20px 0 0 5px;
    -webkit-transform:rotate(-90deg);
  }
  .stats-card-row {
    display: flex;
    gap: 16px;
    margin-bottom: 20px;
    flex-wrap: wrap;

    .stats-card {
      flex: 1;
      min-width: 160px;
      background: #fff;
      border: 1px solid #e4e7ed;
      border-radius: 8px; /* 增加圆角，提升视觉效果 */
      padding: 16px;
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15); /* 加强阴影效果 */
      display: flex;
      flex-direction: column;
      justify-content: center;
      align-items: center;
      text-align: center;
      transition: box-shadow 0.3s ease; /* 添加过渡动画 */

      &:hover {
        box-shadow: 0 6px 16px rgba(0, 0, 0, 0.2); /* 悬停时进一步加强阴影 */
      }

      .card-title {
        font-size: 14px;
        color: #606266;
        margin-bottom: 6px;
      }

      .card-value {
        font-size: 20px;
        font-weight: bold;
        color: #303133;
      }
    }
  }
</style>