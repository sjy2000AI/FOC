<template>
  <div class="app-container">
    <el-card v-show="showSearch" class="common-card-form">
      <el-form
        :model="queryParams"
        ref="queryRef"
        :inline="true"
        v-show="showSearch"
        label-width="110px"
        class="el-item-width"
      >
        <el-form-item label="epm单据号" prop="documentNumber">
          <el-input
            v-model="queryParams.documentNumber"
            placeholder="请输入epm单据号"
            clearable
            @keyup.enter="handleQuery"
            class="common-width"
          />
        </el-form-item>
        <el-form-item label="节点名称" prop="bussNodeName">
          <el-input
            v-model="queryParams.bussNodeName"
            placeholder="请输入节点名称"
            clearable
            @keyup.enter="handleQuery"
            class="common-width"
          />
        </el-form-item>
        <el-form-item label="审批人" prop="approver">
          <el-input
            v-model="queryParams.approver"
            placeholder="请输入审批人"
            clearable
            @keyup.enter="handleQuery"
            class="common-width"
          />
        </el-form-item>
        <el-form-item label="授权人" prop="authorizer">
          <el-input
            v-model="queryParams.authorizer"
            placeholder="请输入授权人"
            clearable
            @keyup.enter="handleQuery"
            class="common-width"
          />
        </el-form-item>
        <el-form-item label="审批结果" prop="approveRes">
          <el-input
            v-model="queryParams.approveRes"
            placeholder="请输入审批结果"
            clearable
            @keyup.enter="handleQuery"
            class="common-width"
          />
        </el-form-item>
        <el-form-item label="到达任务池时间" prop="taskDate">
          <el-date-picker
            v-model="queryParams.taskDateDaterange"
            type="datetimerange"
            range-separator="-"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DD hh:mm:ss"
          />
        </el-form-item>
        <el-form-item label="审批时间" prop="approveTime">
          <el-date-picker
            v-model="queryParams.approveTimeDaterange"
            type="datetimerange"
            range-separator="-"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DD hh:mm:ss"
          />
        </el-form-item>
        <el-form-item label="来源系统" prop="sourceSystem">
          <el-input
            v-model="queryParams.sourceSystem"
            placeholder="请输入来源系统"
            clearable
            @keyup.enter="handleQuery"
            class="common-width"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="common-card">
      <el-row :gutter="10" class="mb8">
        <el-col :span="1.5">
          <el-button
            type="warning"
            plain
            icon="Download"
            @click="handleExport"
            v-hasPermi="['work:EpmpendingTurnover:export']"
            >导出</el-button
          >
        </el-col>
        <el-col :span="1.5">
          <el-button color="#7B68EE" plain icon="Comment" :disabled="single" @click="onOpenDetail"
            >查看详情</el-button
          >
        </el-col>

        <el-row style="margin-left: auto">
          <!--列显隐-->
          <el-tooltip effect="dark" content="布局模板配置" placement="top">
            <span>
              <el-popover :width="160" placement="left" trigger="click">
                <div class="checkbox_overflow">
                  <template v-for="(item, index) in columnList">
                    <el-checkbox
                      size="small"
                      v-if="index !== 0"
                      :label="item.label"
                      v-model="item.visible"
                      @change="changeCol"
                      class="checkbox_item"
                    ></el-checkbox>
                  </template>
                </div>
                <el-row justify="end">
                  <el-button type="warning" size="small" @click="handleLayoutSet"
                    >配置模板</el-button
                  >
                  <el-button type="primary" size="small" @click="_saveLayoutPersonal"
                    >保存</el-button
                  >
                </el-row>
                <template #reference>
                  <el-button class="tool-item" circle icon="Menu" style="float: right"></el-button>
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
        :key="'table' + tableData.key"
        @header-dragend="handleHeaderDragend"
        v-loading="loading"
        :data="EpmpendingTurnoverList"
        @selection-change="handleSelectionChange"
        ref="tableRef"
        @row-click="onClickRow"
        :row-key="getRowKey"
        highlight-current-row
        border
      >
        <template v-for="item of tableData.checkedColumnList" :key="item.prop">
          <!--选择框-->
          <el-table-column
            v-if="item.prop === 'selection'"
            type="selection"
            width="55"
            align="center"
          />
          <!--序号-->
          <el-table-column
            v-else-if="item.prop === 'orderNum'"
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
          >
            <template #default="{ $index }">
              <span>{{ (queryParams.pageNum - 1) * queryParams.pageSize + $index + 1 }}</span>
            </template>
          </el-table-column>
          <el-table-column
            v-else-if="item.prop === 'approveRes'"
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
          >
            <template #default="scope">
              <dict-tag :options="work_approve_res" :value="scope.row.approveRes" />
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

    <!-- 添加或修改EPM作业代办审批记录对话框 -->
    <el-drawer v-model="open" size="50%" append-to-body>
      <el-form
        ref="EpmpendingTurnoverRef"
        class="form-mb-0"
        :model="form"
        :rules="rules"
        label-width="10px"
      >
        <el-descriptions border :column="2">
          <template #title>
            <span class="drawer-title">{{ title }}</span>
          </template>
          <el-descriptions-item label="epm单据号">
            <el-form-item label="" prop="documentNumber">
              <el-input v-model="form.documentNumber" placeholder="请输入epm单据号" />
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="节点名称">
            <el-form-item label="" prop="bussNodeName">
              <el-input v-model="form.bussNodeName" placeholder="请输入节点名称" />
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="审批人">
            <el-form-item label="" prop="approver">
              <el-input v-model="form.approver" placeholder="请输入审批人" />
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="授权人">
            <el-form-item label="" prop="authorizer">
              <el-input v-model="form.authorizer" placeholder="请输入授权人" />
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="审批结果">
            <el-form-item label="" prop="approveRes">
              <el-input v-model="form.approveRes" placeholder="请输入审批结果" />
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="审批意见">
            <el-form-item label="" prop="approveComment">
              <el-input v-model="form.approveComment" type="textarea" placeholder="请输入内容" />
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="到达任务池时间">
            <el-form-item label="" prop="taskDate">
              <el-date-picker
                clearable
                v-model="form.taskDate"
                type="date"
                value-format="YYYY-MM-DD"
                placeholder="请选择到达任务池时间"
              >
              </el-date-picker>
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="审批时间">
            <el-form-item label="" prop="approveTime">
              <el-date-picker
                clearable
                v-model="form.approveTime"
                type="date"
                value-format="YYYY-MM-DD"
                placeholder="请选择审批时间"
              >
              </el-date-picker>
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="来源系统">
            <el-form-item label="" prop="sourceSystem">
              <el-input v-model="form.sourceSystem" placeholder="请输入来源系统" />
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="备注">
            <el-form-item label="" prop="remark">
              <el-input v-model="form.remark" placeholder="请输入备注" />
            </el-form-item>
          </el-descriptions-item>
        </el-descriptions>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-drawer>

    <!-- 查看详细信息 -->
    <el-drawer v-model="showDetail" size="50%" append-to-body>
      <el-descriptions :column="2" border>
        <template #title>
          <span class="drawer-title">详细信息</span>
        </template>
        <el-descriptions-item label="epm单据号">{{ form.documentNumber }}</el-descriptions-item>
        <el-descriptions-item label="节点名称">{{ form.bussNodeName }}</el-descriptions-item>
        <el-descriptions-item label="审批人">{{ form.approver }}</el-descriptions-item>
        <el-descriptions-item label="授权人">{{ form.authorizer }}</el-descriptions-item>
        <el-descriptions-item label="审批结果">{{ form.approveRes }}</el-descriptions-item>
        <el-descriptions-item label="审批意见">{{ form.approveComment }}</el-descriptions-item>
        <el-descriptions-item label="到达任务池时间">{{ form.taskDate }}</el-descriptions-item>
        <el-descriptions-item label="审批时间">{{ form.approveTime }}</el-descriptions-item>
        <el-descriptions-item label="来源系统">{{ form.sourceSystem }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ form.remark }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="onCancelDetail">取 消</el-button>
        </div>
      </template>
    </el-drawer>

    <!--页面模板配置-->
    <el-dialog :title="'配置页面布局模板'" v-model="showLayoutSet" width="500" draggable>
      <el-form label-width="150px">
        <el-form-item>
          <template #label>
            <span>
              <el-tooltip content="请选择 公司/部门/小组 以配置布局模板" placement="top">
                <el-icon><question-filled /></el-icon>
              </el-tooltip>
              布局模板配置对象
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
            <el-link
              type="primary"
              :underline="false"
              style="font-size: 12px; vertical-align: baseline"
              @click="importTemplate"
              >下载模板</el-link
            >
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

<script setup name="EpmpendingTurnover">
/** import引入 */
/** import引入 */
import {
  listEpmpendingTurnover,
  getEpmpendingTurnover,
  delEpmpendingTurnover,
  addEpmpendingTurnover,
  updateEpmpendingTurnover
} from '@/api/work/EpmpendingTurnover'
import Sortable from 'sortablejs'
import { getlayout, saveLayoutDept, saveLayoutPersonal } from '@//api/system/layout'
import { getCurrentInstance, nextTick, onMounted, reactive, ref } from 'vue'
import { getDept, listDept } from '@//api/system/dept'
import { getToken } from '@//utils/auth'

/** 变量 */
const { proxy } = getCurrentInstance()
const { work_approve_res } = proxy.useDict('work_approve_res')

const EpmpendingTurnoverList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const ids = ref([])
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref('')
const showDetail = ref(false)
/** 显隐列相关配置 */
let sortable
const showPopover = ref(false)
const tableRef = ref()
const tableData = reactive({
  key: new Date().getTime(),
  data: [],
  checkedColumnList: [
    {
      label: '',
      prop: 'selection',
      width: '50',
      visible: true
    },
    {
      label: '序号',
      prop: 'orderNum',
      width: '60',
      visible: true
    },

    {
      label: 'epm单据号',
      prop: 'documentNumber',
      width: '200',
      visible: true
    },
    {
      label: '推送轮次',
      prop: 'pushTimes',
      width: '200',
      visible: true
    },
    {
      label: '节点名称',
      prop: 'bussNodeName',
      width: '150',
      visible: true
    },
    {
      label: '审批人',
      prop: 'approver',
      width: '150',
      visible: true
    },
    {
      label: '授权人',
      prop: 'authorizer',
      width: '150',
      visible: true
    },
    {
      label: '审批结果',
      prop: 'approveRes',
      width: '150',
      visible: true
    },
    {
      label: '审批意见',
      prop: 'approveComment',
      width: '150',
      visible: true
    },
    {
      label: '到达任务池时间',
      prop: 'taskDate',
      width: '200',
      visible: true
    },
    {
      label: '审批时间',
      prop: 'approveTime',
      width: '150',
      visible: true
    },
    {
      label: '来源系统',
      prop: 'sourceSystem',
      width: '150',
      visible: true
    },
    {
      label: '备注',
      prop: 'remark',
      width: '150',
      visible: true
    }
  ]
}) // 表格相关数据
const columnList = ref([
  {
    label: '',
    prop: 'selection',
    width: '50',
    visible: true
  },
  {
    label: '序号',
    prop: 'orderNum',
    width: '60',
    visible: true
  },

  {
    label: 'epm单据号',
    prop: 'documentNumber',
    width: '200',
    visible: true
  },
  {
    label: '推送轮次',
    prop: 'pushTimes',
    width: '200',
    visible: true
  },
  {
    label: '节点名称',
    prop: 'bussNodeName',
    width: '150',
    visible: true
  },
  {
    label: '审批人',
    prop: 'approver',
    width: '150',
    visible: true
  },
  {
    label: '授权人',
    prop: 'authorizer',
    width: '150',
    visible: true
  },
  {
    label: '审批结果',
    prop: 'approveRes',
    width: '150',
    visible: true
  },
  {
    label: '审批意见',
    prop: 'approveComment',
    width: '150',
    visible: true
  },
  {
    label: '到达任务池时间',
    prop: 'taskDate',
    width: '200',
    visible: true
  },
  {
    label: '审批时间',
    prop: 'approveTime',
    width: '150',
    visible: true
  },
  {
    label: '来源系统',
    prop: 'sourceSystem',
    width: '150',
    visible: true
  },
  {
    label: '备注',
    prop: 'remark',
    width: '150',
    visible: true
  }
])
const showLayoutSet = ref(false) // 显示布局配置dialog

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
  url: `${import.meta.env.VITE_APP_BASE_API}/work/EpmpendingTurnover/importData`
})

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    documentNumber: null,
    bussNodeName: null,
    approver: null,
    authorizer: null,
    approveRes: null,
    approveComment: null,
    taskDate: null,
    // taskDate: '2024-01-17 09:28:58',
    approveTime: null,
    sourceSystem: null,
    isDeleted: null,
    approveTimeDaterange: null,
    taskDateDaterange: null
  },
  rules: {}
})

const { queryParams, form, rules } = toRefs(data)

/** 方法 */
onMounted(() => {
  _initSetLayout()
  initTableHeaderDrag() // 初始化拖拽事件
})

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
  // console.log("curShowList",curShowList)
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
  // console.log("tableData.checkedColumnList",tableData.checkedColumnList);
  // console.log("=>",tableData.checkedColumnList);
}

function _initSetLayout() {
  // setColumn(tableData.checkedColumnList);
  getlayout('work_EpmpendingTurnover').then((res) => {
    // 查询到了用户自定义布局
    if (res.msg !== null && res.msg !== undefined) {
      // 1. 将布局json赋值给checkedColumnList
      const list = JSON.parse(res.msg)
      // console.log(typeof (list));
      // console.log(list);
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
  saveLayoutPersonal(JSON.stringify(tableData.checkedColumnList), 'work_EpmpendingTurnover').then(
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
const deptOptions = ref([])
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
    proxy.$modal.confirm(`模板配置选择的对象为 ${res.data.deptName}`).then(() => {
      // 发送配置到后端
      saveLayoutDept(
        JSON.stringify(tableData.checkedColumnList),
        'work_EpmpendingTurnover',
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
    // console.log("ok: ",row.effectiveLeft)
    return 'warning-row'
  }

  return ''
}

/** 单击选中行数据 */
function onClickRow(row) {
  proxy.$refs.tableRef.toggleRowSelection(row)
}

/** 保存选中的数据编号 */
function getRowKey(row) {
  return row.id // 真理针对具体的id字段名修改
}

/** 查询EPM作业代办审批记录列表 */
function getList() {
  loading.value = true
  listEpmpendingTurnover(queryParams.value).then((response) => {
    EpmpendingTurnoverList.value = response.rows
    total.value = response.total
    loading.value = false
  })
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
    documentNumber: null,
    bussNodeName: null,
    approver: null,
    authorizer: null,
    approveRes: null,
    approveComment: null,
    taskDate: null,
    approveTime: null,
    sourceSystem: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    remark: null,
    isDeleted: null
  }
  proxy.resetForm('EpmpendingTurnoverRef')
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm('queryRef')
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
  title.value = '添加EPM作业代办审批记录'
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset()
  const _id = row.id || ids.value
  getEpmpendingTurnover(_id).then((response) => {
    form.value = response.data
    open.value = true
    title.value = '修改EPM作业代办审批记录'
  })
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs.EpmpendingTurnoverRef.validate((valid) => {
    if (valid) {
      if (form.value.id != null) {
        updateEpmpendingTurnover(form.value).then((response) => {
          proxy.$modal.notifySuccess('修改成功')
          open.value = false
          getList()
        })
      } else {
        addEpmpendingTurnover(form.value).then((response) => {
          proxy.$modal.notifySuccess('新增成功')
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
    .confirm('是否确认删除')
    .then(function () {
      return delEpmpendingTurnover(_ids)
    })
    .then(() => {
      getList()
      proxy.$modal.notifySuccess('删除成功')
    })
    .catch(() => {})
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download(
    'work/EpmpendingTurnover/export',
    {
      ...queryParams.value
    },
    `EPM作业代办审批记录_${new Date().getTime()}.xlsx`
  )
}

/** 打开详细drawer */
function onOpenDetail(row) {
  reset()
  const _id = row.id || ids.value
  getEpmpendingTurnover(_id).then((response) => {
    form.value = response.data
    showDetail.value = true
  })
}

/** 关闭详细drawer */
function onCancelDetail() {
  showDetail.value = false
}

/** 导入按钮操作 */
function handleImport() {
  upload.title = 'EPM作业代办审批记录导入'
  upload.open = true
}

/** 下载模板操作 */
function importTemplate() {
  proxy.download(
    'work/EpmpendingTurnover/importTemplate',
    {},
    `EpmpendingTurnover_template_${new Date().getTime()}.xlsx`
  )
}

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

getList()
</script>

<style lang="scss" scoped>
.common-card {
  margin-bottom: 20px;
  border: 0px;
  border-radius: 10px;
  padding: 10px;
}

.common-card-form {
  margin-bottom: 20px;
  border: 0px;
  border-radius: 10px;
  padding: 10px;
  padding: 10px 10px 0px 10px !important;
}

.drawer-title {
  font-weight: bold;
  font-size: 16px;
  color: #000000;
}

.tip-text {
  font-size: small;
  color: #418ab3;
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

.common-width {
  width: 180px;
}

:deep(.el-descriptions__label.el-descriptions__cell.is-bordered-label) {
  width: 130px;
}

.form-mb-0 {
  :deep(.el-form-item--default) {
    margin-bottom: 0px;
  }
}

.el-item-width {
  .el-form-item {
    width: 300px;
  }
}
</style>
