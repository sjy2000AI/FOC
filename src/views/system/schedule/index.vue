<template>
  <div class="app-container">
    <!--查询表单-->
    <vxe-form :data="queryParams" v-show="showSearch" title-align="right" title-width="100" @submit="handleQuery" @reset="resetQuery">
            <vxe-form-item title="分类" field="scheduleType" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                        v-model="data.scheduleType"
                        placeholder="请输入"
                        clearable
                        @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="姓名" field="scheduleName" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.scheduleName"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="状态" field="scheduleStates" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.scheduleStates"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="日期范围" :span="12" :item-render="{}">
              <template #default="{ data }">
                <div style="display: flex; align-items: center; gap: 10px;">
                  <vxe-input v-model="data.scheduleDateStart" placeholder="开始日期" type="datetime" style="flex: 1;"></vxe-input>
                  <span>-</span>
                  <vxe-input v-model="data.scheduleDateEnd" placeholder="结束日期" type="datetime" style="flex: 1;" @change="handleEndDateChange"></vxe-input>
                </div>
              </template>
            </vxe-form-item>
            <vxe-form-item title="岗位职责" field="scheduleDesc" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.scheduleDesc"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="当前总量" field="currentNum" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.currentNum"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="日总量" field="dayNum" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.dayNum"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="am总量" field="amNum" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.amNum"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="pm总量" field="pmNum" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.pmNum"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="乐观锁版本号" field="version" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.version"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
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
              type="primary"
              plain
              icon="Plus"
              @click="handleAdd"
              v-hasPermi="['system:schedule:add']"
            >新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
              type="success"
              plain
              icon="Edit"
              :disabled="single"
              @click="handleUpdate"
              v-hasPermi="['system:schedule:edit']"
            >修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
              type="danger"
              plain
              icon="Delete"
              :disabled="multiple"
              @click="handleDelete"
              v-hasPermi="['system:schedule:remove']"
            >删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
              color="#7B68EE"
              plain
              icon="Comment"
              :disabled="single"
              @click="onOpenDetail"
            >详情</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
                    type="warning"
                    plain
                    icon="Calendar"
                    :disabled="multiple"
                    @click="handleBatchSchedule"
                    v-hasPermi="['system:schedule:plan']"
            >批量排班</el-button>
          </el-col>
        </el-row>
      </template>
      <template #tools>
        <!--导入-->
        <el-tooltip effect="dark" :content="'导入'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-upload"
            @click="handleImport"
            v-hasPermi="['system:schedule:import']"
          />
        </el-tooltip>
        <!--导出-->
        <el-tooltip effect="dark" :content="'导出'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-download"
            @click="handleExport"
            v-hasPermi="['system:schedule:export']"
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
      :data="scheduleList"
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
      :page-sizes="[20,50,100,500,1000,5000,10000]"
      :layouts="['Home', 'PrevJump', 'PrevPage', 'JumpNumber', 'NextPage', 'NextJump', 'End', 'Sizes', 'FullJump', 'Total']">
    </vxe-pager>

    <!-- 添加或修改对话框 -->
    <vxe-modal v-model="open" :title="title" width="800" min-width="800" min-height="500" :loading="submitLoading"
               resize esc-closable destroy-on-close>
      <template #default>
        <vxe-form :data="form" :rules="formRules" title-align="right" title-width="100" @submit="submitForm">
          <vxe-form-item field="scheduleType" title="分类" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.scheduleType" placeholder="请选择分类" clearable @change="handleAutoSearch">
                <vxe-option
                        v-for="dict in rpa_schedule_type"
                        :key="dict.value"
                        :label="dict.label"
                        :value="dict.value"
                />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="scheduleName" title="姓名" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.scheduleName" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="scheduleStates" title="状态" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.scheduleStates" placeholder="请选择状态" clearable @change="handleAutoSearch">
                <vxe-option
                        v-for="dict in rpa_schedule_states"
                        :key="dict.value"
                        :label="dict.label"
                        :value="dict.value"
                />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="scheduleDate" title="日期" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.scheduleDate" placeholder="日期选择" type="date" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="scheduleDesc" title="岗位职责" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.scheduleDesc" placeholder="请选择岗位职责" clearable @change="handleAutoSearch">
                <vxe-option
                        v-for="dict in rpa_schedule_desc"
                        :key="dict.value"
                        :label="dict.label"
                        :value="dict.value"
                />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="amNum" title="am总量" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.amNum" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="pmNum" title="pm总量" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.pmNum" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="remark" title="备注" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-textarea v-model="data.remark" placeholder="请输入" ></vxe-textarea>
            </template>
          </vxe-form-item>
          <vxe-form-item align="center" title-align="left" :span="24">
            <template #default>
              <vxe-button type="submit" status="primary">提交</vxe-button>
              <vxe-button type="reset">重置</vxe-button>
            </template>
          </vxe-form-item>
        </vxe-form>
      </template>
    </vxe-modal>

    <!-- 查看详细信息 -->
    <vxe-modal v-model="showDetail" title="详细信息" width="800" min-width="800"
               resize show-zoom esc-closable destroy-on-close>
      <el-descriptions :column="2" border>
        <template #title>
          <span class="drawer-title">详细信息</span>
        </template>
              <el-descriptions-item label="分类">{{form.scheduleType}}</el-descriptions-item>
              <el-descriptions-item label="姓名">{{form.scheduleName}}</el-descriptions-item>
              <el-descriptions-item label="状态">{{form.scheduleStates}}</el-descriptions-item>
              <el-descriptions-item label="日期">{{form.scheduleDate}}</el-descriptions-item>
              <el-descriptions-item label="岗位职责">{{form.scheduleDesc}}</el-descriptions-item>
              <el-descriptions-item label="当前总量">{{form.currentNum}}</el-descriptions-item>
              <el-descriptions-item label="日总量">{{form.dayNum}}</el-descriptions-item>
              <el-descriptions-item label="am总量">{{form.amNum}}</el-descriptions-item>
              <el-descriptions-item label="pm总量">{{form.pmNum}}</el-descriptions-item>
              <el-descriptions-item label="备注">{{form.remark}}</el-descriptions-item>
              <el-descriptions-item label="乐观锁版本号">{{form.version}}</el-descriptions-item>
              <el-descriptions-item label="是否删除 1表示是 0表示否">{{form.isDeleted}}</el-descriptions-item>
      </el-descriptions>
    </vxe-modal>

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

    <!-- 导入对话框 -->
    <vxe-modal v-model="upload.open" :title="upload.title" width="500"
               resize show-zoom esc-closable destroy-on-close>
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
          <upload-filled/>
        </el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip text-center">
            <span>仅允许导入xls、xlsx格式文件。</span>
            <el-link type="primary" :underline="false" style="font-size:12px;vertical-align: baseline;"
                     @click="importTemplate">下载模板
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

<script setup name="Schedule">
import {
  listSchedule,
  getSchedule,
  delSchedule,
  addSchedule,
  updateSchedule, batchSchedule
} from '@/api/system/schedule'
// 在文件顶部导入 listMdataPost 函数
import { listMdataPost } from '@/api/system/mdataPost'

import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from "vuedraggable";

import {getlayout, saveLayoutDept, saveLayoutPersonal} from "@//api/system/layout"
import {getCurrentInstance, nextTick, onMounted, onBeforeUnmount, reactive, ref, toRefs} from "vue";
import {getDept, listDept} from "@//api/system/dept";
import {getToken} from "@//utils/auth";

const { proxy } = getCurrentInstance();
const tableRef = ref();
const toolbarRef = ref();
const scheduleList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(false);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const {rpa_schedule_type,rpa_schedule_states,rpa_schedule_desc} = proxy.useDict('rpa_schedule_type','rpa_schedule_states','rpa_schedule_desc');
const showDetail = ref(false);
// 显隐列相关配置
const showLayoutSet = ref(false);
// 列信息
const columnList = ref([

    {
      label: '分类',
      prop: "scheduleType",
      width: "200",
      visible: true
    },
    {
      label: '姓名',
      prop: "scheduleName",
      width: "200",
      visible: true
    },
    {
      label: '状态',
      prop: "scheduleStates",
      width: "200",
      visible: true
    },
    {
      label: '日期',
      prop: "scheduleDate",
      width: "200",
      visible: true
    },
    {
      label: '岗位职责',
      prop: "scheduleDesc",
      width: "200",
      visible: true
    },
    {
      label: '当前总量',
      prop: "currentNum",
      width: "200",
      visible: true
    },
    {
      label: '日总量',
      prop: "dayNum",
      width: "200",
      visible: true
    },
    {
      label: 'am总量',
      prop: "amNum",
      width: "200",
      visible: true
    },
    {
      label: 'pm总量',
      prop: "pmNum",
      width: "200",
      visible: true
    },
    {
      label: '备注',
      prop: "remark",
      width: "200",
      visible: true
    },
    {
      label: '乐观锁版本号',
      prop: "version",
      width: "200",
      visible: true
    },
    {
      label: '是否删除 1表示是 0表示否',
      prop: "isDeleted",
      width: "200",
      visible: true
    },
]);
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
  url: import.meta.env.VITE_APP_BASE_API + "/fop-system/schedule/importData"
});
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
          scheduleType: null,
          scheduleName: null,
          scheduleStates: null,
          scheduleDate: null,
          scheduleDesc: null,
          currentNum: null,
          dayNum: null,
          amNum: null,
          pmNum: null,
          version: null,
          isDeleted: null,
          scheduleDateStart: null,
          scheduleDateEnd: null,
  },
  formRules: {
          scheduleType: [
          { required: true, message: "分类不能为空"}
        ],
          scheduleStates: [
          { required: true, message: "状态不能为空"}
        ],
          isDeleted: [
          { required: true, message: "是否删除 1表示是 0表示否不能为空"}
        ],
          scheduleDate: [
          { required: true, message: "日期不能为空"}
        ]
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
  getlayout("system_schedule").then(res => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), "system_schedule").then(() => {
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
      saveLayoutDept(JSON.stringify(columnList.value), "system_schedule", layout.layoutDeptId).then(() => {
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
  listSchedule(queryParams.value).then(response => {
    scheduleList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

// 表单重置
function reset() {
  form.value = {
  id: null,
  scheduleType: null,
  scheduleName: null,
  scheduleStates: null,
  scheduleDate: null,
  scheduleDesc: null,
  currentNum: null,
  dayNum: null,
  amNum: null,
  pmNum: null,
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
  queryParams.value.pageNum = 1;
  getList();
}
// 重置按钮操作
function resetQuery() {
  queryParams.value = {
    pageNum: 1,
    pageSize: 20,
    scheduleType: null,
    scheduleName: null,
    scheduleStates: null,
    scheduleDate: null,
    scheduleDesc: null,
    currentNum: null,
    dayNum: null,
    amNum: null,
    pmNum: null,
    version: null,
    isDeleted: null,
    scheduleDateStart: null,
    scheduleDateEnd: null,
  };
  handleQuery();
}

// 自动检索方法 - 替代手动点击检索按钮
function handleAutoSearch() {
  // 只有当三个字段都有值时才自动触发检索
  if (form.value.scheduleType && form.value.scheduleStates && form.value.scheduleDesc) {
    triggerSearch();
  }
}

// 提取检索逻辑为独立方法，供自动和手动调用
function triggerSearch() {
  const query = {
    scheduleType: form.value.scheduleType,
    scheduleStates: form.value.scheduleStates,
    scheduleDesc: form.value.scheduleDesc
  }

  listMdataPost(query).then(response => {
    if (response.rows && response.rows.length > 0) {
      // 假设取第一条数据的 amNum 和 pmNum
      const data = response.rows[0]
      form.value.amNum = data.amNum
      form.value.pmNum = data.pmNum
      VXETable.modal.message({ content: '检索成功', status: 'success' })
    } else {
      // 未找到匹配的数据时，将两个字段设置为0
      form.value.amNum = 0
      form.value.pmNum = 0
      VXETable.modal.message({ content: '未找到匹配的数据，已将am总量和pm总量设为0', status: 'warning' })
    }
  }).catch(error => {
    VXETable.modal.message({ content: '检索失败: ' + error, status: 'error' })
  })
}

// 在 methods 部分添加 handleSearchMdata 方法
function handleSearchMdata() {
  if (!form.value.scheduleType || !form.value.scheduleStates || !form.value.scheduleDesc) {
    VXETable.modal.message({ content: '请先填写分类、状态和岗位职责', status: 'warning' })
    return
  }

  const query = {
    scheduleType: form.value.scheduleType,
    scheduleStates: form.value.scheduleStates,
    scheduleDesc: form.value.scheduleDesc
  }

  listMdataPost(query).then(response => {
    if (response.rows && response.rows.length > 0) {
      // 假设取第一条数据的 amNum 和 pmNum
      const data = response.rows[0]
      form.value.amNum = data.amNum
      form.value.pmNum = data.pmNum
      VXETable.modal.message({ content: '检索成功', status: 'success' })
    } else {
      VXETable.modal.message({ content: '未找到匹配的数据', status: 'warning' })
    }
  }).catch(error => {
    VXETable.modal.message({ content: '检索失败: ' + error, status: 'error' })
  })
}
// 新增按钮操作
function handleAdd() {
  reset();
  open.value = true;
  title.value = "添加SU客服排班";
}
// 修改按钮操作
function handleUpdate(row) {
  reset();
  const id = row.id || checkedRows.value.map(item => item.id)
  getSchedule(id).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "修改SU客服排班";
  });
}
// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    updateSchedule(form.value).then(() => {
      VXETable.modal.message({content:"修改成功", status:'success'});
      open.value = false;
      getList();
    }).catch((error)=>{
    })
  } else {
    addSchedule(form.value).then(() => {
      VXETable.modal.message({content:"新增成功", status:'success'});
      open.value = false;
      getList();
    }).catch((error)=>{
    })
  }
  submitLoading.value = false
}

// 删除按钮操作
function handleDelete(row) {
  const ids = row.id || checkedRows.value.map(item => item.id);
  VXETable.modal.confirm('是否确认删除').then(function (type) {
    if (type === 'confirm') {
      return delSchedule(ids);
    } else {
      return Promise.reject('取消删除');
    }
  }).then(() => {
    getList();
    VXETable.modal.message({content:"删除成功",status:'success'});
  }).catch((error) => {
    if (error !== '取消删除') {
      VXETable.modal.confirm({content:error,status:'error'});
    }
  });
}

// 批量排班按钮操作
function handleBatchSchedule() {
  const ids = checkedRows.value.map(item => item.id);
  console.log('批量ids',ids);
  VXETable.modal.confirm('是否确认对选中的数据进行批量排班？').then(function (type) {
    if (type === 'confirm') {
      return batchSchedule(ids);
    } else {
      return Promise.reject('取消排班');
    }
  }).then(() => {
    getList();
    VXETable.modal.message({content:"批量排班成功",status:'success'});
  }).catch((error) => {
    if (error !== '取消排班') {
      VXETable.modal.confirm({content:error,status:'error'});
    }
  });
}

// 导出按钮操作
function handleExport() {
  proxy.download('fop-system/schedule/export', {
    ...queryParams.value
  }, `SU客服排班_${new Date().getTime()}.xlsx`)
}

// 查看详情
function onOpenDetail(row){
  reset();
  const id = row.id || checkedRows.value.map(item => item.id)
  getSchedule(id).then(response => {
    form.value = response.data;
    showDetail.value = true;
  });
}

// 导入按钮操作
function handleImport() {
  upload.title = "SU客服排班导入";
  upload.open = true;
}
// 下载模板操作
function importTemplate() {
  proxy.download("fop-system/schedule/importTemplate", {
  }, `Schedule_template_${new Date().getTime()}.xlsx`);
}
// 文件上传中处理
const handleFileUploadProgress = () => {
  upload.isUploading = true;
}
// 文件上传成功处理
const handleFileSuccess = (response, file) => {
  upload.open = false;
  upload.isUploading = false;
  proxy.$refs["uploadRef"].handleRemove(file);
  proxy.$alert("<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" + response.msg + "</div>", "导入结果", { dangerouslyUseHTMLString: true });
  getList();
}
// 提交上传文件
function submitFileForm() {
  proxy.$refs["uploadRef"].submit();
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

function handleEndDateChange({ value }) {
  if (value && value.endsWith('00:00:00')) {
    // 将 00:00:00 替换为 23:59:59
    const newValue = value.replace('00:00:00', '23:59:59');
    data.queryParams.scheduleDateEnd = newValue;
  }
}

onMounted(() => {
  // 初始化自定义布局
  initLayout();
  // 获取数据
  getList();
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
</style>

