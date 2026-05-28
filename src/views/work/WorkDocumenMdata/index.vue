<template>
  <div class="app-container">
    <el-form
      :model="queryParams"
      ref="queryRef"
      :inline="true"
      v-show="showSearch"
      label-width="100px"
    >
      <el-form-item label="单据类型编码" prop="documentTypeCode">
        <el-input
          v-model="queryParams.documentTypeCode"
          placeholder="请输入单据类型编码"
          clearable
          @keyup.enter="handleQuery"
          class="common-width"
        />
      </el-form-item>
      <el-form-item label="单据类型" prop="documentTypeDesc">
        <el-input
          v-model="queryParams.documentTypeDesc"
          placeholder="请输入单据类型"
          clearable
          @keyup.enter="handleQuery"
          class="common-width"
        />
      </el-form-item>
      <el-form-item label="组别" prop="documentTeam">
        <el-input
          v-model="queryParams.documentTeam"
          placeholder="请输入组别"
          clearable
          @keyup.enter="handleQuery"
          class="common-width"
        />
      </el-form-item>
      <el-form-item label="部门" prop="documentDept">
        <el-input
          v-model="queryParams.documentDept"
          placeholder="请输入部门"
          clearable
          @keyup.enter="handleQuery"
          class="common-width"
        />
      </el-form-item>
      <el-form-item label="循环明细" prop="loopDetail">
        <el-input
                v-model="queryParams.loopDetail"
          placeholder="请输入循环明细"
                clearable
                @keyup.enter="handleQuery"
                class="common-width"
        />
      </el-form-item>
      <el-form-item label="抓单系数" prop="fetchDocuParam">
        <el-input
          v-model="queryParams.fetchDocuParam"
          placeholder="请输入抓单系数"
          clearable
          @keyup.enter="handleQuery"
          class="common-width"
        />
      </el-form-item>
      <el-form-item label="剩余待办系数" prop="pendingParam">
        <el-input
          v-model="queryParams.pendingParam"
          placeholder="请输入剩余待办系数"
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

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="Plus"
          @click="handleAdd"
          v-hasPermi="['work:WorkDocumenMdata:add']"
          >新增</el-button
        >
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="Edit"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['work:WorkDocumenMdata:edit']"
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
          v-hasPermi="['work:WorkDocumenMdata:remove']"
          >删除</el-button
        >
      </el-col>
      <el-col :span="1.5">
        <el-button type="info" plain icon="Upload" @click="handleImport">导入</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="Download"
          @click="handleExport"
          v-hasPermi="['work:WorkDocumenMdata:export']"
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
                <template v-for="(item, index) in columnList" :key="index">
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
                <el-button type="warning" size="small" @click="handleLayoutSet">配置模板</el-button>
                <el-button type="primary" size="small" @click="onSaveLayoutPersonal"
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
      :height="tableHeight"
      v-loading="loading"
      :data="WorkDocumenMdataList"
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
          v-else
          show-overflow-tooltip
          :prop="item.prop"
          :label="item.label"
          :width="item.width"
          align="center"
        >
        </el-table-column>
      </template>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加单据类型主数据对话框 -->
    <el-drawer :title="title" v-model="open" size="40%" append-to-body>
      <el-card shadow="never" class="m-30 m-t-50 p-10">
        <el-form
          ref="WorkDocumenMdataRef"
          class="form-mb-0"
          :model="form"
          :rules="rules"
          label-width="130px"
        >
          <el-form-item label="单据类型编码" prop="documentTypeCode">
            <el-input v-model="form.documentTypeCode" placeholder="请输入单据类型编码" />
          </el-form-item>
          <el-form-item label="单据类型" prop="documentTypeDesc">
            <el-input v-model="form.documentTypeDesc" placeholder="请输入单据类型" />
          </el-form-item>
          <el-form-item label="组别" prop="documentTeam">
            <el-input v-model="form.documentTeam" placeholder="请输入组别" />
          </el-form-item>
          <el-form-item label="部门" prop="documentDept">
            <el-input v-model="form.documentDept" placeholder="请输入部门" />
          </el-form-item>
          <el-form-item label="循环明细" prop="loopDetail">
            <el-input v-model="form.loopDetail" placeholder="请输入部门" />
          </el-form-item>
          <el-form-item label="抓单系数" prop="fetchDocuParam">
            <el-input-number
              v-model="form.fetchDocuParam"
              placeholder="请输入"
              :min="0"
              :step="0.01"
              :precision="3"
            />
          </el-form-item>
          <el-form-item label="剩余待办系数" prop="pendingParam">
            <el-input-number
              v-model="form.pendingParam"
              placeholder="请输入"
              :min="0"
              :step="0.01"
              :precision="3"
            />
          </el-form-item>
          <el-form-item label="EPM单据类型编码" prop="epmTypeCode">
            <el-input v-model="form.epmTypeCode" placeholder="请输入EPM源单据编码" />
          </el-form-item>
          <el-form-item label="备注" prop="remark">
            <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" />
          </el-form-item>
            <el-form-item label="显示顺序" prop="sortKeyOne">
                <el-input v-model="form.sortKeyOne" placeholder="请输入顺序" style="width: 200px" />
            </el-form-item>
        </el-form>
      </el-card>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-drawer>

    <!-- 修改单据类型主数据对话框 -->
    <el-drawer :title="title" v-model="openUpdate" size="40%" append-to-body>
      <el-card shadow="never" class="m-30 m-t-50 p-10">
        <el-form
          ref="WorkDocumenMdataRef"
          class="form-mb-0"
          :model="form"
          :rules="rules"
          label-width="130px"
        >
          <el-form-item label="单据类型编码" prop="documentTypeCode">
            <el-input v-model="form.documentTypeCode" placeholder="请输入单据类型编码" disabled />
          </el-form-item>
          <el-form-item label="单据类型" prop="documentTypeDesc">
            <el-input v-model="form.documentTypeDesc" placeholder="请输入单据类型" />
          </el-form-item>
          <el-form-item label="组别" prop="documentTeam">
            <el-input v-model="form.documentTeam" placeholder="请输入组别" />
          </el-form-item>
          <el-form-item label="部门" prop="documentDept">
            <el-input v-model="form.documentDept" placeholder="请输入部门" />
          </el-form-item>
          <el-form-item label="循环明细" prop="loopDetail">
            <el-input v-model="form.loopDetail" placeholder="请输入部门" />
          </el-form-item>
          <el-form-item label="抓单系数" prop="fetchDocuParam">
            <el-input-number
              v-model="form.fetchDocuParam"
              placeholder="请输入"
              :min="0"
              :step="0.01"
              :precision="3"
            />
          </el-form-item>
          <el-form-item label="剩余待办系数" prop="pendingParam">
            <el-input-number
              v-model="form.pendingParam"
              placeholder="请输入"
              :min="0"
              :step="0.01"
              :precision="3"
            />
          </el-form-item>
          <el-form-item label="EPM单据类型编码" prop="epmTypeCode">
            <el-input v-model="form.epmTypeCode" placeholder="请输入EPM源单据编码" />
          </el-form-item>
          <el-form-item label="备注" prop="remark">
            <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" />
          </el-form-item>
          <el-form-item label="报表显示排序" prop="sortKeyOne">
            <el-input v-model="form.sortKeyOne" placeholder="请输入顺序" style="width: 200px"/>
          </el-form-item>
        </el-form>
      </el-card>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitFormUpdate">确 定</el-button>
          <el-button @click="cancelUpdate">取 消</el-button>
        </div>
      </template>
    </el-drawer>

    <!-- 查看详细信息 -->
    <el-drawer v-model="showDetail" size="50%" append-to-body>
      <el-descriptions :column="2" border>
        <template #title>
          <span class="drawer-title">详细信息</span>
        </template>
        <el-descriptions-item label="单据类型编码">{{
          form.documentTypeCode
        }}</el-descriptions-item>
        <el-descriptions-item label="单据类型">{{ form.documentTypeDesc }}</el-descriptions-item>
        <el-descriptions-item label="组别">{{ form.documentTeam }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{ form.documentDept }}</el-descriptions-item>
        <el-descriptions-item label="循环明细">{{ form.loopDetail }}</el-descriptions-item>
        <el-descriptions-item label="抓单系数">{{ form.fetchDocuParam }}</el-descriptions-item>
        <el-descriptions-item label="剩余待办系数">{{ form.pendingParam }}</el-descriptions-item>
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

<script setup name="WorkDocumenMdata">
/** import引入 */
import {
  listWorkDocumenMdata,
  getWorkDocumenMdata,
  delWorkDocumenMdata,
  addWorkDocumenMdata,
  updateWorkDocumenMdata
} from '@/api/work/WorkDocumenMdata'
import Sortable from 'sortablejs'
import { getlayout, saveLayoutDept, saveLayoutPersonal } from '@//api/system/layout'
import { getCurrentInstance, nextTick, onBeforeUnmount, onMounted, reactive, ref, toRefs } from 'vue'
import { getDept, listDept } from '@//api/system/dept'
import { getToken } from '@//utils/auth'

/** 变量 */
const { proxy } = getCurrentInstance()

const WorkDocumenMdataList = ref([])
const open = ref(false)
const openUpdate = ref(false)
const loading = ref(true)
const showSearch = ref(false)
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
      label: '单据类型编码',
      prop: 'documentTypeCode',
      width: '150',
      visible: true
    },
    {
      label: '单据类型',
      prop: 'documentTypeDesc',
      width: '150',
      visible: true
    },
    {
      label: '组别',
      prop: 'documentTeam',
      width: '150',
      visible: true
    },
    {
      label: '部门',
      prop: 'documentDept',
      width: '150',
      visible: true
    },
    {
      label: '循环明细',
      prop: 'loopDetail',
      width: '150',
      visible: true
    },
    {
      label: '抓单系数',
      prop: 'fetchDocuParam',
      width: '150',
      visible: true
    },
    {
      label: '剩余待办系数',
      prop: 'pendingParam',
      width: '150',
      visible: true
    },
    {
      label: 'EPM单据类型编码',
      prop: 'epmTypeCode',
      width: '150',
      visible: true
    },
    {
        label: '报表显示排序',
        prop: 'sortKeyOne',
        width: '150',
        visible: true
    },
    {
      label: '备注',
      prop: 'remark',
      width: '',
      visible: true
    }
  ]
})
// 表格相关数据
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
    label: '单据类型编码',
    prop: 'documentTypeCode',
    width: '150',
    visible: true
  },
  {
    label: '单据类型',
    prop: 'documentTypeDesc',
    width: '150',
    visible: true
  },
  {
    label: '组别',
    prop: 'documentTeam',
    width: '150',
    visible: true
  },
  {
    label: '部门',
    prop: 'documentDept',
    width: '150',
    visible: true
  },
  {
    label: '循环明细',
    prop: 'loopDetail',
    width: '150',
    visible: true
  },
  {
    label: '抓单系数',
    prop: 'fetchDocuParam',
    width: '150',
    visible: true
  },
  {
    label: '剩余待办系数',
    prop: 'pendingParam',
    width: '150',
    visible: true
  },
  {
    label: 'EPM单据类型编码',
    prop: 'epmTypeCode',
    width: '150',
    visible: true
  },
  {
    label: '报表显示排序',
    prop: 'sortKeyOne',
    width: '150',
    visible: true
  },
  {
    label: '备注',
    prop: 'remark',
    width: '',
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
  url: `${import.meta.env.VITE_APP_BASE_API}/work/WorkDocumenMdata/importData`
})

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    documentTypeCode: null,
    documentTypeDesc: null,
    epmTypeCode: null,
    documentTeam: null,
    documentDept: null,
    loopDetail: null,
    fetchDocuParam: null,
    pendingParam: null,
      sortKeyOne:null

  },
  rules: {}
})

const { queryParams, form, rules } = toRefs(data)

/** 方法 */
onMounted(() => {
  initSetLayout()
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
function handleHeaderDragend(newWidth, oldWidth, column) {
  for (let i = 0; i < tableData.checkedColumnList.length; i += 1) {
    const item = tableData.checkedColumnList[i]
    if (item.label === column.label) {
      item.width = newWidth
    }
  }
  initTableHeaderDrag() // 重新注册，防止变更宽度后无法拖动
}
// 显隐列执行的操作
function changeCol() {
  const curShowList = [] // 当前visible的元素的prop列表
  for (let i = 0; i < columnList.value.length; i += 1) {
    const item = columnList.value[i]
    if (item.visible === true) {
      curShowList.push({ content: item, tag: false })
    }
  }
  // console.log("curShowList",curShowList)
  const tempList = []
  for (let i1 = 0; i1 < tableData.checkedColumnList.length; i1 += 1) {
    const val = tableData.checkedColumnList[i1]
    for (let i2 = 0; i2 < curShowList.length; i2 += 1) {
      const i = curShowList[i2]
      if (i.content.prop === val.prop) {
        i.tag = true
        tempList.push(val)
      }
    }
  }
  // 检查没加进去的
  for (let i = 0; i < curShowList.length; i += 1) {
    const j = curShowList[i]
    if (!j.tag) {
      tempList.push(j.content)
    }
  }
  tableData.checkedColumnList = tempList
  // console.log("tableData.checkedColumnList",tableData.checkedColumnList);
  // console.log("=>",tableData.checkedColumnList);
}
function initSetLayout() {
  // setColumn(tableData.checkedColumnList);
  getlayout('work_WorkDocumenMdata').then((res) => {
    // 查询到了用户自定义布局
    if (res.msg !== null && res.msg !== undefined) {
      // 1. 将布局json赋值给checkedColumnList
      const list = JSON.parse(res.msg)
      // console.log(typeof (list));
      // console.log(list);
      tableData.checkedColumnList = list
      // 2. 将visible信息给到columnList
      const visibleList = []
      for (let i = 0; i < list.length; i += 1) {
        const item = list[i]
        if (item.visible) {
          visibleList.push(item.prop)
        }
      }
      for (let i = 0; i < columnList.value.length; i += 1) {
        const val = columnList.value[i]
        if (!(visibleList.indexOf(val.prop) !== -1)) {
          val.visible = false
        }
      }
    }
    // 未查询到用户自定义布局，用原始布局即可
  })
}
// 个人保存布局
function onSaveLayoutPersonal() {
  saveLayoutPersonal(JSON.stringify(tableData.checkedColumnList), 'work_WorkDocumenMdata').then(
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
        'work_WorkDocumenMdata',
        layoutDeptId.value
      ).then((resItem) => {
        if (resItem.code === 200) {
          proxy.$modal.notifySuccess(resItem.msg)
        } else {
          proxy.$modal.notifyError(resItem.msg)
        }
        showLayoutSet.value = false
        showPopover.value = false
      })
    })
  })
}

/** 单击选中行数据 */
function onClickRow(row) {
  proxy.$refs.tableRef.toggleRowSelection(row)
}
/** 保存选中的数据编号 */
function getRowKey(row) {
  return row.id // 真理针对具体的id字段名修改
}

/** 查询单据类型主数据列表 */
function getList() {
  loading.value = true
  listWorkDocumenMdata(queryParams.value).then((response) => {
    WorkDocumenMdataList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

// 取消按钮
function cancel() {
  open.value = false
  reset()
}

function cancelUpdate() {
  openUpdate.value = false
  reset()
}
// 表单重置
function reset() {
  form.value = {
    id: null,
    documentTypeCode: null,
    epmTypeCode: null,
    documentTypeDesc: null,
    documentTeam: null,
    documentDept: null,
    loopDetail: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    remark: null,
    isDeleted: null,
    fetchDocuParam: null,
    pendingParam: null,
    version: null
  }
  proxy.resetForm('WorkDocumenMdataRef')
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
  single.value = selection.length !== 1
  multiple.value = !selection.length
}

/** 新增按钮操作 */
function handleAdd() {
  reset()
  open.value = true
  title.value = '添加单据类型主数据'
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset()
  const idItem = row.id || ids.value
  getWorkDocumenMdata(idItem).then((response) => {
    form.value = response.data
    openUpdate.value = true
    title.value = '修改单据类型主数据'
  })
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs.WorkDocumenMdataRef.validate((valid) => {
    if (valid) {
      addWorkDocumenMdata(form.value).then(() => {
        proxy.$modal.notifySuccess('新增成功')
        open.value = false
        getList()
      })
    }
  })
}

/** 提交按钮 */
function submitFormUpdate() {
  proxy.$refs.WorkDocumenMdataRef.validate((valid) => {
    if (valid) {
      if (form.value.id != null) {
        updateWorkDocumenMdata(form.value).then(() => {
          proxy.$modal.notifySuccess('修改成功')
          openUpdate.value = false
          getList()
        })
      }
    }
  })
}
/** 删除按钮操作 */
function handleDelete(row) {
  const idItem = row.id || ids.value
  proxy.$modal
    .confirm('是否确认删除')
    .then(function () {
      return delWorkDocumenMdata(idItem)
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
    'work/WorkDocumenMdata/export',
    {
      ...queryParams.value
    },
    `单据类型主数据_${new Date().getTime()}.xlsx`
  )
}

/** 打开详细drawer */
function onOpenDetail(row) {
  reset()
  const idItem = row.id || ids.value
  getWorkDocumenMdata(idItem).then((response) => {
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
  upload.title = '单据类型主数据导入'
  upload.open = true
}
/** 下载模板操作 */
function importTemplate() {
  proxy.download(
    'work/WorkDocumenMdata/importTemplate',
    {},
    `WorkDocumenMdata_template_${new Date().getTime()}.xlsx`
  )
}
/** 文件上传中处理 */
const handleFileUploadProgress = () => {
  upload.isUploading = true
}
/** 文件上传成功处理 */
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

/** 提交上传文件 */
function submitFileForm() {
  proxy.$refs.uploadRef.submit()
}

// 表格高度动态变化
const tableHeight = ref(500)
const calculateFirstSectionHeight = () => {
  // 获取当前窗口的高度
  const windowHeight = window.innerHeight;
  // 偏移量，即需要减去的像素值
  const offset = 250;
  //转换为字符串，并添加单位 'px'，将
  tableHeight.value = `${windowHeight - offset}px`;
  //打印高度
  console.log(tableHeight.value);
}

onMounted(() => {
  // 调用 calculateFirstSectionHeight 函数来计算并更新第一部分的 高
  calculateFirstSectionHeight();
  // 使用 window.addEventListener 监听窗口大小变化事件，在窗口大小发生变化时自动重新计算和更新第一部分的高度。
  window.addEventListener('resize', calculateFirstSectionHeight);
})

onBeforeUnmount(() => {
  // 取消监听窗口大小变化事件，以避免出现内存泄漏。
  window.removeEventListener('resize', calculateFirstSectionHeight);
})

getList()
</script>

<style lang="scss" scoped>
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
.m-t-30 {
  margin-top: 30px;
}
.m-30 {
  margin: 30px;
}
.m-t-50 {
  margin-top: 50px;
}
.p-10 {
  padding: 10px;
}
.w-80p {
  width: 60%;
}
</style>
