<template>
  <div class="app-container">
    <!-- ====================== 搜索栏：仅这里用 el-form ====================== -->
    <el-form
            :inline="true"
            :model="queryParams"
            v-show="showSearch"
            label-width="100px"
            class="search-form"
            @submit.prevent="handleQuery"
    >
      <el-form-item label="集团">
        <el-select
                v-model="queryParams.groupName"
                placeholder="请选择"
                clearable
                filterable
                style="width:180px"
                @keyup.enter="handleQuery"
        >
          <el-option
                  v-for="(group, index) in groups"
                  :key="index"
                  :label="group"
                  :value="group"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="系统名称">
        <el-select
                v-model="queryParams.systemCode"
                placeholder="请选择"
                clearable
                filterable
                style="width:180px"
                @keyup.enter="handleQuery"
        >
          <el-option
                  v-for="item in sapSystems"
                  :key="item.value"
                  :label="`${item.value}-${item.label}`"
                  :value="item.value"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="客户">
        <el-select
                v-model="queryParams.client"
                placeholder="输入客户编码/名称搜索"
                remote
                reserve-keyword
                :remote-method="handleQueryClientSearch"
                :loading="customerLoading"
                clearable
                filterable
                style="width:240px"
        >
          <el-option
                  v-for="item in clientOptions"
                  :key="item.value"
                  :label="`${item.value} - ${item.label}`"
                  :value="item.value"
          />
        </el-select>
      </el-form-item>

      <el-form-item>
        <el-button type="primary" @click="handleQuery">搜索</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- ====================== 工具栏：全 vxe 原样 ====================== -->
    <vxe-toolbar ref="toolbarRef">
      <template #buttons>
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button
                    type="primary"
                    plain
                    icon="Plus"
                    @click="handleAdd"
                    v-hasPermi="['work:spilitConfigAr:add']"
            >新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
                    type="success"
                    plain
                    icon="Edit"
                    :disabled="single"
                    @click="handleUpdate"
                    v-hasPermi="['work:spilitConfigAr:edit']"
            >修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
                    type="danger"
                    plain
                    icon="Delete"
                    :disabled="multiple"
                    @click="handleDelete"
                    v-hasPermi="['work:spilitConfigAr:remove']"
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
        </el-row>
      </template>
      <template #tools>
        <el-tooltip effect="dark" content="导入" placement="top">
          <vxe-button
                  class="tool-item"
                  circle
                  icon="vxe-icon-upload"
                  @click="handleImport"
                  v-hasPermi="['work:spilitConfigAr:import']"
          />
        </el-tooltip>
        <el-tooltip effect="dark" content="导出" placement="top">
          <vxe-button
                  class="tool-item"
                  circle
                  icon="vxe-icon-download"
                  @click="handleExport"
                  v-hasPermi="['work:spilitConfigAr:export']"
          />
        </el-tooltip>
        <el-tooltip effect="dark" content="刷新" placement="top">
          <vxe-button
                  class="tool-item"
                  circle
                  icon="vxe-icon-refresh"
                  @click="handleQuery()"
          />
        </el-tooltip>
        <el-tooltip effect="dark" :content="showSearch ? '隐藏搜索' : '显示搜索'" placement="top">
          <vxe-button
                  class="tool-item"
                  circle
                  icon="vxe-icon-search"
                  @click="showSearch=!showSearch"
          />
        </el-tooltip>
        <el-tooltip effect="dark" content="排序配置" placement="top">
          <vxe-button
                  class="tool-item"
                  circle
                  icon="vxe-icon-sort"
                  @click="onClickSort"
          />
        </el-tooltip>
        <el-tooltip effect="dark" content="列配置" placement="top">
          <span>
            <el-popover title="列配置" :width="200" placement="left" trigger="click">
              <div class="checkbox_overflow">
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
                        <el-icon><Rank/></el-icon>
                      </el-col>
                      <el-col :span="20">
                        <vxe-checkbox
                                v-model="element.visible"
                                :content="element.label"
                                size="default"
                                :checked-value="true"
                                :unchecked-value="false"
                        />
                      </el-col>
                    </el-row>
                  </template>
                </draggable>
              </div>
              <el-row justify="end">
                <el-button type="warning" size="small" @click="handleLayoutSet">配置模板</el-button>
                <el-button type="primary" size="small" @click="personalLayout">保存</el-button>
              </el-row>
              <template #reference>
                <vxe-button class="tool-item" circle icon="vxe-icon-custom-column" style="float: right;"></vxe-button>
              </template>
            </el-popover>
          </span>
        </el-tooltip>
      </template>
    </vxe-toolbar>

    <!-- ====================== 表格：全 vxe 原样 ====================== -->
    <vxe-table
            border
            round
            show-overflow
            :height="tableHeight"
            size="small"
            ref="tableRef"
            align="center"
            :loading="loading"
            :data="spilitConfigArList"
            :sort-config="{multiple: true, trigger:'cell', chronological:true}"
            :column-config="{resizable:true, isHover:true}"
            :row-config="{isCurrent:true}"
            :scroll-y="{enabled: true}"
            @checkbox-change="checkboxChange"
            @checkbox-all="selectAllCheckboxChange"
            class="mytable-scrollbar"
    >
      <vxe-column type="checkbox" width="50"></vxe-column>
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
          <template #default="{ row, column: col }">
            <template v-if="col.field === 'systemCode'">
              {{ row.systemCode }}{{ row.systemName ? '-' + row.systemName : '' }}
            </template>
            <template v-else-if="col.field === 'client'">
              {{ row.client }}{{ row.clientName ? '-' + row.clientName : '' }}
            </template>
            <template v-else>
              {{ row[column.prop] }}
            </template>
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
          </template>
        </vxe-column>
      </template>
    </vxe-table>

    <!-- ====================== 分页：vxe 原样 ====================== -->
    <vxe-pager
            background
            v-model:current-page="queryParams.pageNum"
            v-model:page-size="queryParams.pageSize"
            :total="total"
            @page-change="getList"
            :page-sizes="[20,50,100,500,1000,5000,10000]"
            :layouts="['Home', 'PrevJump', 'PrevPage', 'JumpNumber', 'NextPage', 'NextJump', 'End', 'Sizes', 'FullJump', 'Total']"
    ></vxe-pager>

    <!-- ====================== 新增/编辑弹窗：仅这里用 el ====================== -->
    <el-dialog
            v-model="open"
            :title="title"
            width="600px"
            append-to-body
    >
      <el-form
              :model="form"
              :rules="formRules"
              ref="dialogFormRef"
              label-width="110px"
      >
        <el-form-item label="集团" prop="groupName">
          <el-select
                  v-model="form.groupName"
                  placeholder="请选择"
                  clearable
                  filterable
                  style="width:100%"
                  @change="handleFormGroupChange"
          >
            <el-option
                    v-for="(group, index) in groups"
                    :key="index"
                    :label="group"
                    :value="group"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="系统" prop="systemCode">
          <el-select
                  v-model="form.systemCode"
                  placeholder="请选择"
                  clearable
                  filterable
                  style="width:100%"
                  @change="handleFormSystemChange"
          >
            <el-option
                    v-for="item in sapSystems"
                    :key="item.value"
                    :label="`${item.value}-${item.label}`"
                    :value="item.value"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="客户" prop="client">
          <el-select
                  v-model="form.client"
                  placeholder="输入客户编码/名称搜索"
                  remote
                  reserve-keyword
                  :remote-method="handleFormClientSearch"
                  :loading="customerLoading"
                  clearable
                  filterable
                  style="width:100%"
                  @change="handleClientSelect"
          >
            <el-option
                    v-for="item in clientOptions"
                    :key="item.value"
                    :label="`${item.value} - ${item.label}`"
                    :value="item.value"
            />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="open = false">取消</el-button>
        <el-button type="primary" @click="submitForm">提交</el-button>
      </template>
    </el-dialog>

    <!-- ====================== 以下所有弹窗：全改回 vxe-modal ====================== -->
    <!-- 详情 -->
    <vxe-modal v-model="showDetail" title="详细信息" width="800" min-width="800"
               resize esc-closable destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="集团">{{form.groupName}}</el-descriptions-item>
        <el-descriptions-item label="系统代码">{{form.systemCode}}</el-descriptions-item>
        <el-descriptions-item label="系统名称">{{form.systemName}}</el-descriptions-item>
        <el-descriptions-item label="客户">{{form.client}}</el-descriptions-item>
        <el-descriptions-item label="客户名称">{{form.clientName}}</el-descriptions-item>
      </el-descriptions>
    </vxe-modal>

    <!-- 布局配置 -->
    <vxe-modal v-model="showLayoutSet" title="配置页面布局模板" width="500" min-width="500"
               resize show-zoom esc-closable destroy-on-close>
      <vxe-form :data="layout" title-width="100" @submit="departmentLayout">
        <vxe-form-item field="layoutDeptId" title="模板级别" :item-render="{}">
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

    <!-- 排序 -->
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
            >
              <template #item="{ element }">
                <el-row justify="space-between" align="middle" style="cursor:move">
                  <el-col :span="4"><el-icon><Rank/></el-icon></el-col>
                  <el-col :span="14">{{element.column.label}}</el-col>
                  <el-col :span="6">
                    <vxe-switch
                            v-model="element.sort"
                            :open-value="true" :close-value="false"
                            open-label="升序" close-label="降序"
                    />
                  </el-col>
                </el-row>
              </template>
            </draggable>
          </el-card>
        </el-col>
        <el-col :span="2"><Sort class="icon-mid"/></el-col>
        <el-col :span="11">
          <el-card><template #header>排序信息</template>
            <draggable v-model="selectColumnSortList" item-key="column" :group="groupB" animation="300">
              <template #item="{ element }">
                <el-row justify="space-between" align="middle" style="cursor:move">
                  <el-col :span="4"><el-icon><Rank/></el-icon></el-col>
                  <el-col :span="14">{{element.column.label}}</el-col>
                  <el-col :span="6">
                    <vxe-switch
                            v-model="element.sort"
                            :open-value="true" :close-value="false"
                            open-label="升序" close-label="降序"
                    />
                  </el-col>
                </el-row>
              </template>
            </draggable>
          </el-card>
        </el-col>
      </el-row>
      <el-row justify="end"><vxe-button status="primary" @click="setSort" class="mt10">设置排序</vxe-button></el-row>
    </vxe-modal>

    <!-- 导入 -->
    <vxe-modal v-model="upload.open" :title="upload.title" width="500"
               resize esc-closable destroy-on-close>
      <el-upload
              ref="uploadRef"
              :limit="1"
              accept=".xlsx,.xls"
              :headers="upload.headers"
              :action="upload.url + '?updateSupport=' + upload.updateSupport"
              :disabled="upload.isUploading"
              :on-progress="handleFileUploadProgress"
              :on-success="handleFileSuccess"
              :auto-upload="false"
              drag
      >
        <el-icon class="el-icon--upload"><upload-filled/></el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip text-center">
            <span>仅允许导入xls、xlsx格式文件。</span>
            <el-link type="primary" style="font-size:12px" @click="importTemplate">下载模板</el-link>
          </div>
        </template>
      </el-upload>
      <el-row justify="end">
        <vxe-button status="primary" @click="submitFileForm">确定</vxe-button>
        <vxe-button @click="upload.open = false">取消</vxe-button>
      </el-row>
    </vxe-modal>
  </div>
</template>

<script setup name="SpilitConfigAr">
import {
  listSpilitConfigAr,
  getSpilitConfigAr,
  delSpilitConfigAr,
  addSpilitConfigAr,
  updateSpilitConfigAr,
  listDropList,
  getClientListByGroupAndSystem
} from '@/api/work/spilitConfigAr'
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
const spilitConfigArList = ref([]);
const clientOptions = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(false);
const single = ref(true);
const sapSystems = ref([]);
const groups = ref([]);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const showDetail = ref(false);
const showLayoutSet = ref(false);

const columnList = ref([
  { label: '集团', prop: "groupName", width: "200", visible: true },
  { label: '系统', prop: "systemCode", width: "200", visible: true },
  { label: '客户', prop: "client", width: "200", visible: true },
  { label: '创建时间', prop: "createTime", width: "200", visible: true },
  { label: '创建人', prop: "createBy", width: "200", visible: true },
  { label: '更新时间', prop: "updateTime", width: "200", visible: true },
  { label: '更新人', prop: "updateBy", width: "200", visible: true },
]);

const upload = reactive({
  open: false,
  title: "",
  isUploading: false,
  updateSupport: 0,
  headers: { Authorization: "Bearer " + getToken() },
  url: import.meta.env.VITE_APP_BASE_API + "/work/spilitConfigAr/importData"
});

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    groupName: null,
    systemCode: null,
    systemName: null,
    client: null,
    clientName: null,
  },
  formRules: {
    groupName: [{
      validator: (rule, value) => {
        if (open.value) {
          if (!form.value.groupName && !form.value.systemCode) {
            return new Error('集团和系统代码至少填写一个！');
          }
        }
        return true;
      }
    }],
    systemCode: [{
      validator: (rule, value) => {
        if (open.value) {
          if (!form.value.groupName && !form.value.systemCode) {
            return new Error('集团和系统代码至少填写一个！');
          }
        }
        return true;
      }
    }]
  }
});
const { queryParams, form, formRules } = toRefs(data);

nextTick(() => {
  const $table = tableRef.value
  const $toolbar = toolbarRef.value
  if ($table && $toolbar) {
    $table.connect($toolbar)
  }
})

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

function initLayout() {
  getlayout("work_spilitConfigAr").then(res => {
    if (res.msg) {
      let list = JSON.parse(res.msg);
      for (let i = 0; i < columnList.value.length; i++) {
        if (!list.some(item => item.prop === columnList.value[i].prop)) {
          list.push(columnList.value[i])
        }
      }
      columnList.value = list;
    }
    initColumnSort();
  })
}

function personalLayout() {
  saveLayoutPersonal(JSON.stringify(columnList.value), "work_spilitConfigAr").then(() => {
    VXETable.modal.message({ content: '个人布局保存成功', status: 'success' })
    showLayoutSet.value = false;
  }).catch((error)=>{
    VXETable.modal.confirm({ content: error, status: 'error' })
  })
  initColumnSort();
}

const deptOptions = ref([]);
const layout = reactive({ layoutDeptId: null })
function handleLayoutSet() {
  showLayoutSet.value = true;
  listDept().then(response => {
    deptOptions.value = proxy.handleTree(response.data, "deptId");
  });
}
function departmentLayout() {
  getDept(layout.layoutDeptId).then(res => {
    VXETable.modal.confirm("模板配置层级为 " + res.data.deptName).then(() => {
      saveLayoutDept(JSON.stringify(columnList.value), "work_spilitConfigAr", layout.layoutDeptId).then(() => {
        VXETable.modal.message({ content: '部门布局保存成功', status: 'success' })
        showLayoutSet.value = false;
      }).catch((error)=>{
        VXETable.modal.confirm({ content: error, status: 'error' })
        showLayoutSet.value = false;
      })
    })
  })
  initColumnSort();
}

const getEend = () => {
  loading.value = true
  loading.value = false
}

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

const groupA = ref({ name:'site', pull:true, put:true })
const groupB = ref({ name:'site', pull:true, put:true })
const showSortModal = ref(false)
const columnSortList = ref([])
const selectColumnSortList = ref([])
function onClickSort(){
  showSortModal.value = true;
}
function initColumnSort(){
  columnSortList.value = []
  columnList.value.forEach(item => {
    if (item.visible) {
      columnSortList.value.push({ column: item, sort: true })
    }
  })
}
function setSort(){
  const $table = tableRef.value;
  let sortList = []
  $table.clearSort()
  selectColumnSortList.value.forEach(item => {
    sortList.push({ field: item.column.prop, order: item.sort?'asc':'desc' })
  })
  $table.sort(sortList)
  showSortModal.value = false
}

function getList() {
  loading.value = true;
  resetSingleMultiple();
  clearSelected()
  listSpilitConfigAr(queryParams.value).then(response => {
    spilitConfigArList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

function getDownList(){
  listDropList().then(response => {
    groups.value = response.data.groups;
    sapSystems.value = response.data.sapSystems;
  })
}

function reset() {
  form.value = {
    id: null, groupName: null, systemCode: null, systemName: null,
    client: null, clientName: null, createTime: null, createBy: null,
    updateTime: null, updateBy: null, remark: null, isDeleted: null, version: null
  };
}

function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}

function resetQuery() {
  handleQuery();
}

function handleAdd() {
  reset();
  open.value = true;
  title.value = "添加AR单据分单规则配置";
}

function handleUpdate(row) {
  reset();
  const id = row.id || checkedRows.value.map(item => item.id)
  getSpilitConfigAr(id).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "修改AR单据分单规则配置";
  });
}

const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    updateSpilitConfigAr(form.value).then(() => {
      VXETable.modal.message({content:"修改成功", status:'success'});
      open.value = false;
      getList();
    }).catch((error)=>{
      VXETable.modal.confirm({content:error,status:'error'});
    })
  } else {
    addSpilitConfigAr(form.value).then(() => {
      VXETable.modal.message({content:"新增成功", status:'success'});
      open.value = false;
      getList();
    }).catch((error)=>{
      VXETable.modal.confirm({content:error,status:'error'});
    })
  }
  submitLoading.value = false
}

function handleDelete(row) {
  const ids = row.id || checkedRows.value.map(item => item.id);
  VXETable.modal.confirm('是否确认删除').then(result => {
    if (result === 'confirm') {
      VXETable.modal.message({ content: '删除成功', status: 'success' });
      return delSpilitConfigAr(ids);
    }
    return false;
  }).then(() => {
    getList();
  }).catch((error) => {
    VXETable.modal.confirm({ content: error, status: 'error' });
  });
}

function handleExport() {
  proxy.download('work/spilitConfigAr/export', {
    ...queryParams.value
  }, `AR单据分单规则配置_${new Date().getTime()}.xlsx`)
}

function onOpenDetail(row){
  reset();
  const id = row.id || checkedRows.value.map(item => item.id)
  getSpilitConfigAr(id).then(response => {
    form.value = response.data;
    showDetail.value = true;
  });
}

function handleSystemCodeChange(event) {
  const value = event.value || event;
  if (value) {
    const selectedItem = sapSystems.value.find(item => item.value === value);
    if (selectedItem) form.value.systemName = selectedItem.label;
  } else {
    form.value.systemName = null;
  }
}

// ===================== 【核心：客户远程搜索】=====================
let searchTimer = null

// 搜索页面客户搜索
function handleQueryClientSearch(val) {
  clearTimeout(searchTimer)
  if (!val) {
    clientOptions.value = []
    return
  }
  searchTimer = setTimeout(() => {
    getClientListByGroupAndSystem({
      groupName: queryParams.value.groupName,
      systemCode: queryParams.value.systemCode,
      client: val
    }).then(res => {
      clientOptions.value = res.data || []
    })
  }, 350)
}

// 弹窗客户搜索
function handleFormClientSearch(val) {
  clearTimeout(searchTimer)
  if (!val) {
    clientOptions.value = []
    return
  }
  searchTimer = setTimeout(() => {
    getClientListByGroupAndSystem({
      groupName: form.value.groupName,
      systemCode: form.value.systemCode,
      client: val
    }).then(res => {
      clientOptions.value = res.data || []
    })
  }, 350)
}

// 选中客户自动回填名称
function handleClientSelect(val) {
  const item = clientOptions.value.find(i => i.value === val)
  if (item) {
    form.value.clientName = item.label
  } else {
    form.value.clientName = null
  }
}

// 集团/系统切换清空客户
function handleFormGroupChange() {
  clientOptions.value = []
  form.value.client = null
  form.value.clientName = null
}
function handleFormSystemChange(event) {
  handleSystemCodeChange(event)
  clientOptions.value = []
  form.value.client = null
  form.value.clientName = null
}

function handleImport() {
  upload.title = "AR单据分单规则配置导入";
  upload.open = true;
}
function importTemplate() {
  proxy.download("work/spilitConfigAr/importTemplate", {},
          `SpilitConfigAr_template_${new Date().getTime()}.xlsx`);
}
const handleFileUploadProgress = () => { upload.isUploading = true; }
const handleFileSuccess = (response, file) => {
  upload.open = false;
  upload.isUploading = false;
  proxy.$refs["uploadRef"].handleRemove(file);
  proxy.$alert("<div style='overflow: auto;max-height:70vh;padding:10px 20px 0;'>" + response.msg + "</div>", "导入结果", { dangerouslyUseHTMLString: true });
  getList();
}
function submitFileForm() { proxy.$refs["uploadRef"].submit(); }

const tableHeight = ref(500)
const calculateFirstSectionHeight = () => {
  tableHeight.value = `${window.innerHeight - 250}px`;
}

onMounted(() => {
  initLayout();
  getList();
  getDownList();
  calculateFirstSectionHeight();
  window.addEventListener('resize', calculateFirstSectionHeight);
})
onBeforeUnmount(() => {
  window.removeEventListener('resize', calculateFirstSectionHeight);
})
</script>

<style lang='scss' scoped>
.mytable-scrollbar ::-webkit-scrollbar { width: 10px; height: 10px; }
.mytable-scrollbar ::-webkit-scrollbar-track { background: #fff; }
.mytable-scrollbar ::-webkit-scrollbar-thumb { background: #bfbfbf; border-radius:5px; }
:deep(.vxe-toolbar .vxe-tools--wrapper) { flex-wrap: wrap; margin-right:12px; }
.tool-item{ margin-left:12px; }
.checkbox_overflow{ max-height:200px; overflow:auto; margin-bottom:15px; }
:deep(.el-descriptions__label.is-bordered-label) { width:130px; }
.item{ height:23px; }
.item:hover{ background:#fdfdfd; cursor:move; }
.chosenClass{ background:#87CEFA!important; }
.sort-card{ height:385px; overflow-y:auto; }
.icon-mid{ width:3em; height:3em; margin:20px 0 0 5px; transform:rotate(-90deg); }
</style>