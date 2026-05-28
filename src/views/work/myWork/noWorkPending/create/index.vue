<template>
  <div class="app-container">
    <el-card v-show="showSearch" class="common-card">
      <el-form
        :model="queryParams"
        ref="queryRef"
        :inline="true"
        v-show="showSearch"
        label-width="68px"
      >
        <el-row>
          <el-form-item label="发起人：" prop="pendingId" style="color: blue">
            {{ user && user.nickName ? user.nickName : '' }}
          </el-form-item>
        </el-row>
        <el-form-item label="待办编号" prop="pendingId">
          <el-input
            v-model="queryParams.pendingId"
            placeholder="请输入待办编号"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="待办来源" prop="sourceList">
          <el-select
            v-model="queryParams.sourceList"
            multiple
            placeholder="请选择待办来源"
            clearable
          >
            <el-option
              v-for="dict in pending_source"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="待办属性" prop="attritube">
          <el-select v-model="queryParams.attritube" placeholder="请选择待办属性" clearable>
            <el-option
              v-for="dict in pending_attritube"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="待办分类" prop="typeList">
          <el-select v-model="queryParams.typeList" multiple placeholder="请选择待办分类" clearable>
            <el-option
              v-for="dict in pending_type"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="待办级别" prop="worklevel">
          <el-select v-model="queryParams.worklevel" placeholder="请选择级别" clearable>
            <el-option
              v-for="dict in pending_worklevel"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="责任人" prop="userName">
          <el-select v-model="queryParams.userName" placeholder="请输入关键字搜索" filterable clearable :suffix-icon="Search">
            <el-option
              v-for="item in seleuserLi"
              :key="item.userId"
              :value="item.nickName"
              :label="item.nickName"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="责任部门" prop="deptList">
          <el-tree-select
            v-model="queryParams.deptList"
            :data="deptOptions"
            :props="{ value: 'id', label: 'label', children: 'children' }"
            value-key="id"
            placeholder="请选择责任部门"
            :check-strictly="true"
            multiple
            show-checkbox
            clearable
          />
        </el-form-item>
        <el-form-item label="执行人" prop="executor">
          <el-select v-model="queryParams.executor" placeholder="请输入关键字搜索" filterable clearable :suffix-icon="Search">
            <el-option
              v-for="item in seleuserLi"
              :key="item.userId"
              :value="item.nickName"
              :label="item.nickName"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="待办更新时间" label-width="100px" prop="updateTime">
          <el-date-picker
            v-model="updateTime"
            type="daterange"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            unlink-panels
            range-separator="-"
            start-placeholder="开始 "
            end-placeholder="结束 "
          ></el-date-picker>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" class="common-card">
      <el-row :gutter="10" class="mb8">
        <el-col :span="1.5">
          <el-button
            type="primary"
            plain
            icon="Plus"
            @click="handleAdd"
            v-hasPermi="['work:create:add']"
            >新增</el-button
          >
        </el-col>
        <!-- <el-col :span="1.5">
          <el-button
            type="success"
            plain
            icon="Edit"
            :disabled="single"
            @click="handleUpdate"
            v-hasPermi="['work:create:edit']"
            >修改</el-button
          >
        </el-col>
        <el-col :span="1.5">
          <el-button
            type="danger"
            plain
            icon="Delete"
            :disabled="multiple"
            @click="handleDelete"
            v-hasPermi="['work:create:remove']"
            >删除</el-button
          >
        </el-col> -->
        <el-col :span="1.5">
          <el-button
            type="warning"
            plain
            icon="Download"
            @click="handleExport"
            v-hasPermi="['work:create:export']"
            >导出</el-button
          >
        </el-col>
          <el-col :span="1.5">
              <el-button
                      type="info"
                      plain
                      icon="Upload"
                      @click="handleImport"
              >导入</el-button>
          </el-col>
        <el-row style="margin-left: auto">
          <!--列显隐-->
          <el-tooltip effect="dark" content="布局模板配置" placement="top">
            <span>
              <el-popover :width="160" placement="left"  trigger="click">
                            <div class="checkbox_overflow">
                                <template v-for="(item,index) in columnList" >
                                    <el-checkbox size="small" v-if="index !== 0" :label="item.label" v-model="item.visible"
                                                 @change="changeCol" class="checkbox_item"></el-checkbox>
                                </template>
                            </div>
                            <el-row justify="end">
                                <el-button type="warning" size="small"
                                           @click="handleLayoutSet">配置模板</el-button>
                                <el-button type="primary" size="small" @click="_saveLayoutPersonal">保存</el-button>
                            </el-row>
                            <template #reference>
                                    <el-button class="tool-item" circle icon="Menu" style="float: right;margin-right: 15px"></el-button>
                            </template>
                        </el-popover>
            </span>
          </el-tooltip>
          <el-tooltip effect="dark" :content="showSearch ? '隐藏搜索' : '显示搜索'" placement="top">
            <el-button class="tool-item" circle icon="Search" @click="showSearch = !showSearch" />
          </el-tooltip>
          <el-tooltip effect="dark" content="刷新" placement="top">
            <el-button class="tool-item" circle icon="Refresh" @click="handleQuery()" />
          </el-tooltip>
        </el-row>
      </el-row>

      <el-table
        ref="tableRef"
        :data="createList"
        :key="'table' + tableData.key"
        @header-dragend="handleHeaderDragend"
        v-loading="loading"
        @selection-change="handleSelectionChange"
        @sort-change="sortChange"
        border
        :header-row-style="{ color: '#000000' }"
        :row-class-name="tableRowClassName"
      >
        <template v-for="item of tableData.checkedColumnList" :key="item">
          <el-table-column
            v-if="item.prop === 'selection'"
            type="selection"
            width="55"
            align="center"
          />
          <el-table-column
            v-else-if="item.prop === 'pendingId'"
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
          >
            <template #default="scope">
              <div
                :style="colorstyle"
                @click="handleUpdate(scope.row)"
                v-html="scope.row.pendingId"
              ></div>
            </template>
          </el-table-column>
          <el-table-column
            v-else-if="item.prop === 'state'"
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
          >
            <template #default="scope">
              <dict-tag :options="pending_state" :value="scope.row.state" />
            </template>
          </el-table-column>
          <el-table-column
              v-else-if="item.prop === 'worklist'"
              show-overflow-tooltip
              :prop="item.prop"
              :label="item.label"
              :width="item.width"
              align="center"
          >
            <template #default="scope">
              <span>{{ descodes(scope.row.worklist) }}</span>
            </template>
          </el-table-column>
          <el-table-column
            v-else-if="item.prop === 'source'"
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
          >
            <template #default="scope">
              <dict-tag :options="pending_source" :value="scope.row.source" />
            </template>
          </el-table-column>
          <el-table-column
            v-else-if="item.prop === 'worktype'"
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
          >
            <template #default="scope">
              <dict-tag :options="pending_type" :value="scope.row.worktype" />
            </template>
          </el-table-column>
          <el-table-column
            v-else-if="item.prop === 'worklevel'"
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
          >
            <template #default="scope">
              <dict-tag :options="pending_worklevel" :value="scope.row.worklevel" />
            </template>
          </el-table-column>
          <el-table-column
            v-else-if="item.prop === 'attritube'"
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
          >
            <template #default="scope">
              <dict-tag :options="pending_attritube" :value="scope.row.attritube" />
            </template>
          </el-table-column>
          <el-table-column
            v-else-if="item.prop === 'updateTime'"
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
            sortable="custom"
          >
            <template #default="scope">
              <span>{{ parseTime(scope.row.updateTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column
            v-else-if="item.prop === 'createTime'"
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
            sortable="custom"
          >
            <template #default="scope">
              <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d}') }}</span>
            </template>
          </el-table-column>
          <el-table-column
            v-else
            show-overflow-tooltip
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
          ></el-table-column>
        </template>
      </el-table>

      <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </el-card>
    <!-- 添加或修改我的发起对话框 -->
<!--    <el-drawer v-model="open" size="800px" :title="title" append-to-body :before-close="handleClose" >-->
      <el-drawer v-model="open" size="800px" append-to-body :show-close="false" :close-on-click-modal="false">
        <template #header="{ close, titleId, titleClass }">
          <div style="width: 100%;display: flex;justify-content: space-between;align-items: center">
            <h4>修改我的发起</h4>
            <el-icon class="el-icon-left" @click="handleClose" style="z-index: 9999999;cursor: pointer;font-size: 25px"><CircleCloseFilled /></el-icon>
          </div>
        </template>
      <el-form ref="createRef" :label-width="110" :label-position="right" :model="form" :rules="rules" style="margin-top: -40px;">
         <el-row>
           <el-form-item label="待办来源" prop="source" style="margin-top: 50px;margin-left:20px;">
              <el-select v-model="form.source" placeholder="请选择待办来源" clearable>
                <el-option
                  v-for="dict in pending_source"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="待办分类" prop="worktype" style="margin-top: 50px;margin-left:20px;">
              <el-select v-model="form.worktype" placeholder="请选择待办分类" clearable>
                <el-option
                  v-for="dict in pending_type"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
         </el-row>
         <el-row>
          <el-form-item label="待办级别" prop="worklevel" style="margin-top: 5px;margin-left:20px;">
              <el-select v-model="form.worklevel" placeholder="请选择待办级别" clearable>
                <el-option
                  v-for="dict in pending_worklevel"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="待办属性" prop="attritube" style="margin-left:20px;">
              <el-select v-model="form.attritube" placeholder="请选择待办属性" clearable>
                <el-option
                  v-for="dict in pending_attritube"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
         </el-row> 
          
         <el-row>
            <el-form-item label="需求人" prop="demander" style="margin-top: 5px;margin-left:20px;">
              <el-input
                v-model="form.demander"
                placeholder="请输入需求人"
              />
              </el-form-item>
              <el-form-item label="执行人" prop="executor" style="margin-left:20px;">
              <el-select v-model="form.executor" placeholder="请输入关键字搜索" filterable clearable :suffix-icon="Search">
                <el-option
                  v-for="item in seleuserLi"
                  :key="item.userId"
                  :value="item.nickName"
                  :label="item.nickName"
                />
              </el-select>
            </el-form-item>
         </el-row>
            
         <el-row>
          <el-form-item label="责任人" prop="userName" style="margin-left:20px;margin-top: 5px;">
              <el-select v-model="form.userName" placeholder="请输入关键字搜索" filterable clearable :suffix-icon="Search">
                <el-option
                  v-for="item in seleuserLi"
                  :key="item.userId"
                  :value="item.nickName"
                  :label="item.nickName"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="责任部门" prop="deptId" style="margin-left:20px;">
              <el-tree-select
                v-model="form.deptId"
                :data="deptOptions"
                :props="{ value: 'id', label: 'label', children: 'children' }"
                value-key="id"
                placeholder="请选择责任部门"
                check-strictly
                clearable
              />
            </el-form-item>
         </el-row> 
         <el-row>
          <el-form-item label="待办事项" prop="worklist" style="margin-left:20px;margin-top: 7px;">
              <el-input
                v-model="form.worklist"
                :rows="5"
                type="textarea"
                placeholder="请输入待办事项"
              />
            </el-form-item>
         </el-row> 
         <el-row>
            <el-form-item label="待办内容" prop="worklistDesc" style="margin-left:20px;margin-top: 7px;">
              <el-input
                v-model="form.worklistDesc"
                :rows="8"
                type="textarea"
                placeholder="请输入待办内容"
              />
            </el-form-item>
         </el-row>   
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="handleClose">取 消</el-button>
        </div>
      </template>
    </el-drawer>
    <!-- 配置页面 -->
    <el-dialog :title="'配置页面布局模板'" v-model="showLayoutSet" width="500">
      <el-form label-width="150px">
        <el-form-item>
          <template #label>
            <span>
              <el-tooltip content="请选择 公司/部门/小组 以配置布局模板" placement="top">
                <el-icon>
                  <question-filled />
                </el-icon> </el-tooltip
              >布局模板配置对象
            </span>
          </template>
          <!--选择部门-->
          <el-tree-select
            v-model="layoutDeptId"
            :data="deptOptions"
            :props="{ value: 'deptId', label: 'deptName', children: 'children' }"
            value-key="deptId"
            placeholder="选择上级部门"
            check-strictly
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-row justify="end">
          <el-button type="primary" @click="setTemplate">确定</el-button>
          <el-button type="info" @click="showLayoutSet = false">取消</el-button>
        </el-row>
      </template>
    </el-dialog>
      <!-- 导入对话框 -->
      <el-dialog :title="upload.title" v-model="upload.open" width="400px" append-to-body draggable>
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
              <el-icon class="el-icon--upload"><upload-filled /></el-icon>
              <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
              <template #tip>
                  <div class="el-upload__tip text-center">
                      <span>仅允许导入xls、xlsx格式文件。</span>
                      <el-link type="primary" :underline="false" style="font-size:12px;vertical-align: baseline;" @click="importTemplate">下载模板</el-link>
                  </div>
              </template>
          </el-upload>
          <template #footer>
              <div class="dialog-footer">
                  <el-button type="primary" @click="submitFileForm">确 定</el-button>
                  <el-button @click="upload.open = false">取 消</el-button>
              </div>
          </template>
      </el-dialog>
  </div>
</template>

<script setup name="Create">
import { listCreate, getCreate, delCreate, addCreate, updateCreate } from '@/api/work/create'
import Sortable from 'sortablejs'
import { getlayout, saveLayoutDept, saveLayoutPersonal } from '@//api/system/layout'
import {getDept, listDept} from "@//api/system/dept";
import { getCurrentInstance, nextTick, onMounted, reactive, ref } from 'vue'
import { getUserProfile, listSeleUser, deptTreeSelectMeeting } from '@/api/system/user'
import { ElMessageBox } from 'element-plus'
import {Search} from '@element-plus/icons-vue'
import {getToken} from "@//utils/auth";
const { proxy } = getCurrentInstance()
const { pending_source, pending_type, pending_state, pending_attritube, pending_worklevel } =
  proxy.useDict(
    'pending_source',
    'pending_type',
    'pending_state',
    'pending_attritube',
    'pending_worklevel'
  )

const seleuserLi = ref(undefined)
const createList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const ids = ref([])
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref('')
const deptOptions = ref(undefined)

/** 用户导入参数 */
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
    url: `${import.meta.env.VITE_APP_BASE_API}/work/create/importData`
})
/** 文件上传中处理 */
const handleFileUploadProgress = (event, file, fileList) => {
    upload.isUploading = true
}
/** 文件上传成功处理 */
const handleFileSuccess = (response, file, fileList) => {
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
/** 提交上传文件 */
function submitFileForm() {
    proxy.$refs.uploadRef.submit()
}

const data = reactive({
  form: {},
  updateTime:[],
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    pendingId: null,
    updateTime: null,
    source: null,
    worktype: null,
    userName: null,
    deptName: null,
    myDept: null,
    executor: null,
    worklevel: null,
    attritube: null,
    updateTimeSort: "desc",
    stateList: [],
    attritubeList: [],
    worktypeList: [],
    sourceList: [],
    deptList: [],
    tubeList: []
  },
  rules: 
  {
    source: [
      {
        required: true,
        message: '待办来源不能为空',
        trigger: 'blur'
      }
    ],
    worklist: [
      {
        required: true,
        message: '待办事项不能为空',
        trigger: 'blur'
      }
    ],
    worktype: [
      {
        required: true,
        message: '待办分类不能为空',
        trigger: 'blur'
      }
    ],
    userName: [
      {
        required: true,
        message: '责任人不能为空',
        trigger: 'blur'
      }
    ],
    deptId: [
      {
        required: true,
        message: '责任部门不能为空',
        trigger: 'blur'
      }
    ],
    demander: [
      {
        required: true,
        message: '需求人不能为空',
        trigger: 'blur'
      }
    ],
    executor: [
      {
        required: true,
        message: '执行人不能为空',
        trigger: 'blur'
      }
    ],
    worklevel: [
      {
        required: true,
        message: '待办级别不能为空',
        trigger: 'blur'
      }
    ],
    attritube: [
      {
        required: true,
        message: '待办属性不能为空',
        trigger: 'blur'
      }
    ],
    worklistDesc: [
      {
        required: true,
        message: '待办内容不能为空',
        trigger: 'blur'
      }
    ],
  }
})

let sortable
const showPopover = ref(false)
const tableRef = ref()
/** 导入按钮操作 */
function handleImport() {
    upload.title = "会议待办导入";
    upload.open = true;
}
/** 下载模板操作 */
function importTemplate() {
  proxy.download(
      'work/create/importTemplate',
      {},
      `example_template_${new Date().getTime()}.xlsx`
  )
}
// 表格相关数据
const tableData = reactive({
  key: new Date().getTime(),
  data: [],
  checkedColumnList: [
    {
      label: '',
      prop: 'selection',
      width: '180',
      visible: true
    },
    {
      label: '待办编号',
      prop: 'pendingId',
      width: '180',
      visible: true
    },
    {
      label: '待办来源',
      prop: 'source',
      width: '180',
      visible: true
    },
    {
      label: '待办分类',
      prop: 'worktype',
      width: '180',
      visible: true
    },
    {
      label: '待办事项',
      prop: 'worklist',
      width: '180',
      visible: true
    },
    {
      label: '责任人',
      prop: 'userName',
      width: '180',
      visible: true
    },
    {
      label: '执行人',
      prop: 'executor',
      width: '180',
      visible: true
    },
    {
      label: '责任部门',
      prop: 'myDept',
      width: '180',
      visible: true
    },
    {
      label: '待办级别',
      prop: 'worklevel',
      width: '180',
      visible: true
    },
    {
      label: '待办属性',
      prop: 'attritube',
      width: '180',
      visible: true
    },
    {
      label: '需求人',
      prop: 'demander',
      width: '180',
      visible: true
    },
    {
      label: '待办创建时间',
      prop: 'createTime',
      width: '180',
      visible: true
    },
    {
      label: '待办更新时间',
      prop: 'updateTime',
      width: '180',
      visible: true
    }
  ]
})
// 显隐列采用数据
const columnList = ref([
  // 第一个元素不能动
  {
    label: '',
    prop: 'selection',
    width: '180',
    visible: true
  },
  {
    label: '待办编号',
    prop: 'pendingId',
    width: '180',
    visible: true
  },
  {
    label: '待办来源',
    prop: 'source',
    width: '180',
    visible: true
  },
  {
    label: '待办分类',
    prop: 'worktype',
    width: '180',
    visible: true
  },
  {
    label: '待办事项',
    prop: 'worklist',
    width: '180',
    visible: true
  },
  {
    label: '责任人',
    prop: 'userName',
    width: '180',
    visible: true
  },
  {
    label: '执行人',
    prop: 'executor',
    width: '180',
    visible: true
  },
  {
    label: '责任部门',
    prop: 'myDept',
    width: '180',
    visible: true
  },
  {
    label: '待办级别',
    prop: 'worklevel',
    width: '180',
    visible: true
  },
  {
    label: '待办属性',
    prop: 'attritube',
    width: '180',
    visible: true
  },
  {
    label: '需求人',
    prop: 'demander',
    width: '180',
    visible: true
  },
  {
    label: '待办创建时间',
    prop: 'createTime',
    width: '180',
    visible: true
  },
  {
    label: '待办更新时间',
    prop: 'updateTime',
    width: '180',
    visible: true
  }
])
// 显示布局配置dialog
const showLayoutSet = ref(false)
// 颜色
const colorstyle = ref({ color: '#0000FF' })

const { queryParams, form, rules,updateTime } = toRefs(data)

/** 方法 */
onMounted(() => {
  _initSetLayout()
  initTableHeaderDrag() // 初始化拖拽事件
})

// 用户信息
const user = ref({})

function getUserInfo() {
  // 获取用户信息
  getUserProfile().then((response) => {
    user.value = response.data
  })
}
// 初始化sortable
function initTableHeaderDrag() {
  if (sortable) {
    sortable.destroy()
  }
  const el = tableRef.value.$el.querySelector('.el-table__header-wrapper tr')
  sortable = Sortable.create(el, {
    animation: 500,
    onEnd(evt) {
      const oldItem = tableData.checkedColumnList[evt.oldIndex]
      tableData.checkedColumnList.splice(evt.oldIndex, 1)
      tableData.checkedColumnList.splice(evt.newIndex, 0, oldItem)
      tableData.key = new Date().getTime() // 变更key，强制重绘table。如果不强制变更的话，会出现一些奇奇怪怪的问题，列宽度调整也会出现问题

      nextTick(() => {
        initTableHeaderDrag() // 因为table被强制重新绘制，因此需要重新监听
      })
    }
  })
}
function handleHeaderDragend(newWidth, oldWidth, column, event) {
  for (const item of tableData.checkedColumnList) {
    if (item.label === column.label) {
      item.width = newWidth
    }
  }
  initTableHeaderDrag() // 重新注册，防止变更宽度后无法拖动
}
// 显隐列执行的操作
function changeCol() {
  const curShowList = [] // 当前visible的元素的prop列表
  for (const item of columnList.value) {
    if (item.visible == true) {
      curShowList.push({ content: item, tag: false })
    }
  }
  console.log('curShowList', curShowList)
  const tempList = []
  for (const val of tableData.checkedColumnList) {
    for (const i of curShowList) {
      if (i.content.prop === val.prop) {
        i.tag = true
        tempList.push(val)
      }
    }
  }
  // 检查没加进去的
  for (const j of curShowList) {
    if (!j.tag) {
      tempList.push(j.content)
    }
  }
  tableData.checkedColumnList = tempList
  console.log('tableData.checkedColumnList', tableData.checkedColumnList)
  // console.log("=>",tableData.checkedColumnList);
}
function _initSetLayout() {
  // setColumn(tableData.checkedColumnList);
  getlayout('work_pending_create').then((res) => {
    // 查询到了用户自定义布局
    if (res.msg !== null && res.msg !== undefined) {
      // 1. 将布局json赋值给checkedColumnList
      const list = JSON.parse(res.msg)
      console.log(typeof list)
      console.log(list)
      tableData.checkedColumnList = list
      // 2. 将visible信息给到columnList
      const visibleList = []
      for (const item of list) {
        if (item.visible) {
          visibleList.push(item.prop)
        }
      }
      for (const val of columnList.value) {
        if (!(visibleList.indexOf(val.prop) !== -1)) {
          val.visible = false
        }
      }
    }
    // 未查询到用户自定义布局，用原始布局即可
  })
}
// 个人保存布局
function _saveLayoutPersonal() {
  saveLayoutPersonal(JSON.stringify(tableData.checkedColumnList), 'work_pending_create').then(
    (res) => {
      if (res.code === 200) {
        proxy.$modal.notifySuccess(res.msg)
      } else {
        proxy.$modal.notifyError(res.msg)
      }
      showPopover.value = false
    }
  )
}

// 设置布局模板
const layoutDeptId = ref() // 布局模板对应的部门
function handleLayoutSet() {
  showLayoutSet.value = true
  listDept().then((response) => {
    deptOptions.value = proxy.handleTree(response.data, 'deptId')
  })
}
// 设置布局模板
function setTemplate() {
  getDept(layoutDeptId.value).then((res) => {
    proxy.$modal.confirm(`模板配置选择的对象为 "${res.data.deptName}"`).then(() => {
      // 发送配置到后端
      saveLayoutDept(
        JSON.stringify(tableData.checkedColumnList),
        'work_pending_create',
        layoutDeptId.value
      ).then((res) => {
        if (res.code === 200) {
          proxy.$modal.notifySuccess(res.msg)
        } else {
          proxy.$modal.notifyError(res.msg)
        }
        showLayoutSet.value = false
        showPopover.value = false
      })
    })
  })
}

/* 判断是否标注出警告行 */
function tableRowClassName({ row, rowIndex }) {
  if (row.effectiveLeft < 0) {
    console.log('ok: ', row.effectiveLeft)
    return 'warning-row'
  }
  return ''
}

/** 查询我的发起列表 */
function getList() {
  const updateTimeStart = updateTime.value[0]
  const updateTimeEnd = updateTime.value[1]
  const query2 = {
    updateTimeStart,
    updateTimeEnd
  }
  loading.value = true
  listCreate({...queryParams.value,...query2}).then((response) => {

    createList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}
/** 待办排序 */
function resetOrderByParam() {
  queryParams.value.happenTimeSort = ''
  queryParams.value.scheduleSort = ''
  queryParams.value.createTimeSort = ''
  queryParams.value.updateTimeSort = ''
}

function sortChange({ column, prop, order }) {
  resetOrderByParam()
  console.log(column, 'column')
  console.log(prop, 'prop')
  console.log(order, 'order')
  if (prop === 'planTime') {
    if (order === 'ascending') {
      queryParams.value.happenTimeSort = 'asc'
    } else if (order === 'descending') {
      queryParams.value.happenTimeSort = 'desc'
    } else {
      queryParams.value.happenTimeSort = ''
    }
  } else if (prop === 'schedule') {
    console.log('schedule', column, prop, order)
    if (order === 'ascending') {
      queryParams.value.scheduleSort = 'asc'
    } else if (order === 'descending') {
      queryParams.value.scheduleSort = 'desc'
    } else {
      queryParams.value.scheduleSort = ''
    }
  } else if (prop === 'createTime') {
    if (order === 'ascending') {
      queryParams.value.createTimeSort = 'asc'
    } else if (order === 'descending') {
      queryParams.value.createTimeSort = 'desc'
    } else {
      queryParams.value.createTimeSort = ''
    }
  } else if (prop === 'updateTime') {
    if (order === 'ascending') {
      queryParams.value.updateTimeSort = 'asc'
    } else if (order === 'descending') {
      queryParams.value.updateTimeSort = 'desc'
    } else {
      queryParams.value.updateTimeSort = ''
    }
  }
  getList()
}
// 取消按钮
function cancel() {
  open.value = false
  reset()
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    pendingId: null,
    source: null,
    createTime: null,
    createBy: null,
    updateTime: null,
    updateBy: null,
    remark: null,
    isDeleted: null,
    happenTime: null,
    firstPalnTime: null,
    planTime: null,
    worklist: null,
    worklistPlan: null,
    worktype: null,
    worklistDesc: null,
    state: null,
    schedule: null,
    userId: null,
    userName: null,
    deptId: null,
    deptName: null,
    myDept: null,
    executor: null,
    delayDays: null,
    worklevel: null,
    attritube: null,
    demander: null,
    realStart: null,
    realEnd: null,
    strategy: null,
    conclusion: null,
    statement: null,
    fileName: null,
    fileUrl: null
  }
  proxy.resetForm('createRef')
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm('queryRef')
  updateTime.value =[]
  handleQuery()
}

// 多选框选中数据
function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.id)
  single.value = selection.length != 1
  multiple.value = !selection.length
}

/** 新增按钮操作 */
function handleAdd() {
  reset()
  open.value = true
  title.value = '添加我的发起'
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset()
  const _id = row.id || ids.value
  getCreate(_id).then((response) => {
      response.data.worklist = descodes(response.data.worklist)
      response.data.worklistDesc = descodes(response.data.worklistDesc)
    form.value = response.data
    open.value = true
    title.value = '修改我的发起'
  })
}

const descodes = (data) => {
    const parser = new DOMParser();
    const doc=parser.parseFromString(data,'text/html')
    return doc.documentElement.textContent
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs.createRef.validate((valid) => {
    if (valid) {
      if (form.value.id != null) {
        updateCreate(form.value).then((response) => {
          proxy.$modal.msgSuccess('修改成功')
          open.value = false
          getList()
        })
      } else {
        addCreate(form.value).then((response) => {
          proxy.$modal.msgSuccess('新增成功')
          open.value = false
          getList()
        })
      }
    }
  })
}

/** 删除按钮操作 */
function handleDelete(row) {
  const _ids = row.id || ids.value
  proxy.$modal
    .confirm(`是否确认删除该条数据项？`)
    .then(function () {
      return delCreate(_ids)
    })
    .then(() => {
      getList()
      proxy.$modal.msgSuccess('删除成功')
    })
    .catch(() => {})
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download(
    'work/create/export',
    {
      ...queryParams.value
    },
    `create_${new Date().getTime()}.xlsx`
  )
}

/** 查询部门下拉树结构 */
function getDeptTree() {
  deptTreeSelectMeeting().then((response) => {
    deptOptions.value = response.data
  })
}

// 查询用户下拉选项
function getUserSelet() {
  listSeleUser().then((response) => {
    seleuserLi.value = response.data
  })
}
//弹窗关闭提示
const handleClose = () => {
      open.value = false
}
getList()
getDeptTree()
getUserInfo()
getUserSelet()
</script>
<style lang="scss" scoped>
.common-card {
  margin-bottom: 20px;
  border: 0px;
  border-radius: 10px;
  padding: 10px;
}
.el-form-add {
  .el-form-item {
    margin: 0px !important;
  }
}
.wt-700 {
  font-weight: 700;
  color: var(--el-text-color-regular);
}
.checkbox_item {
  margin-left: 10px;
}

.checkbox_overflow {
  overflow: scroll;
  max-height: 200px;
  overflow-x: hidden;
  margin-bottom: 15px;
}

.el-select,
.el-input {
  width: 220px;
}

:deep(.el-textarea__inner) {
  width:570px;
}
:deep(.el-descriptions__label.el-descriptions__cell.is-bordered-label) {
    width: 110px;
}
</style>
