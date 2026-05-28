<template>
  <div class="app-container">
    <el-card class="common-card">
      <!-- 刷新之后的拖拽效果失效？可以将选中的和拖拽后的结果返回给后端然后进行展示-->
      <vxe-grid
        ref="xGrid"
        v-bind="gridOptions"
        v-on="gridEvents"
        @custom="customEvent"
        :custom-config="{ storage: true }"
        id="toolbar"
        class="mytable-scrollbar"
      >
      </vxe-grid>
    </el-card>

    <!-- 查看详细信息 -->
    <el-drawer v-model="showDetail" size="50%" append-to-body>
      <el-descriptions :column="2" border>
        <template #title>
          <span class="drawer-title">详细信息</span>
        </template>
        <el-descriptions-item label="一级分类id">{{ form.subjectId }}</el-descriptions-item>
        <el-descriptions-item label="一级分类名称">{{ form.subjectName }}</el-descriptions-item>
        <el-descriptions-item label="二级分类id">{{ form.categoryId }}</el-descriptions-item>
        <el-descriptions-item label="二级分类名称">{{ form.categoryName }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ form.remark }}</el-descriptions-item>
        <el-descriptions-item label="乐观锁版本号">{{ form.version }}</el-descriptions-item>
        <el-descriptions-item label="是否删除 1表示是 0表示否">{{
          form.isDeleted
        }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="onCancelDetail">取 消</el-button>
        </div>
      </template>
    </el-drawer>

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

    <vxe-modal v-model="showFetching" title="课程清单更新">
      <vxe-form>
        <vxe-form-item title="高顿token" span="24">
          <vxe-textarea v-model="gaodunSsoToken" clearable :rows="5"></vxe-textarea>
        </vxe-form-item>
        <vxe-form-item align="center" span="24">
          <template #default>
            <vxe-button
              type="submit"
              status="primary"
              content="提交"
              @click="fetchCourse()"
            ></vxe-button>
          </template>
        </vxe-form-item>
      </vxe-form>
    </vxe-modal>
  </div>
</template>

<script setup name="Data">
import Sortable from 'sortablejs'
import { VxeButton } from 'vxe-pc-ui'
import VXETable from 'vxe-table'
import XEClipboard from 'xe-clipboard'
import { getToken } from '@//utils/auth'
import {
  getCurrentInstance,
  nextTick,
  onBeforeUnmount,
  onMounted,
  reactive,
  ref,
  toRefs
} from 'vue'

import { listData, getData, delData, addData, updateData, getAllCategory } from '@/api/train/data'
import axios from 'axios'
import { updateCourseList } from '@//api/train/CourseDirectory'

const { proxy } = getCurrentInstance()

const dataList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const ids = ref([])
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref('')
const showDetail = ref(false)
// fetchCourse使用
const subjectId = ref()
const categoryId = ref()
const isFetching = ref(false)
const showFetching = ref(false)
// 高顿ssoToken
const gaodunSsoToken = ref()
//
const resCourseList = ref([])
const deptList = ref([])

// 导入参数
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
  url: `${import.meta.env.VITE_APP_BASE_API}/train/data/importData`
})
// 查询参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    subjectId: null,
    subjectName: null,
    categoryId: null,
    categoryName: null,
    version: null,
    isDeleted: null
  },
  rules: {
    isDeleted: [{ required: true, message: '是否删除 1表示是 0表示否不能为空', trigger: 'blur' }]
  }
})
const { queryParams, form, rules } = toRefs(data)

// vxe-grid的ref
const xGrid = ref()
const sortable = ref()
// 表格配置项
const gridOptions = reactive({
  border: true, // 是否带边框
  stripe: false, // 是否带斑马纹
  round: true, // 边框是否圆角
  showHeaderOverflow: true, // 表头内容过长时是否显示省略号
  showOverflow: true, // 所有内容过长时是否显示省略号
  keepSource: true, // 是否保持原始值状态
  showFooter: true,
  height: 800,
  loading: false,
  class: 'sortable-column-demo',
  rowConfig: {
    // 行配置信息
    isHover: true,
    isCurrent: true
  },
  columnConfig: {
    // 列配置信息
    useKey: true,
    minWidth: 200,
    resizable: true,
    isHover: true
  },
  printConfig: {
    // 打印配置项，具体的看文档吧，很详细了，注意columns里的field要和实际数据的key对应上
    mode: 'current',
    modes: ['current', 'selected', 'all']
  },
  sortConfig: {
    // 排序配置项
    multiple: true,
    chronological: true,
    trigger: 'cell'
  },
  filterConfig: {
    // 筛选配置项
    remote: true
  },
  pagerConfig: {
    // 配置分页
    pageSize: 15,
    pageSizes: [5, 10, 15, 20, 50, 100, 200, 500, 1000, 3000, 5000, 10000],
    layouts: [
      'Sizes',
      'PrevJump',
      'PrevPage',
      'Number',
      'NextPage',
      'NextJump',
      'FullJump',
      'Total'
    ]
  },
  formConfig: {
    // 表单配置项：就是查询条件，items中的field一定要和实体类名称对应上，方便管理。这里只放一个input框和下拉框了，其他的自己探索吧，API里都有
    titleWidth: 150,
    titleAlign: 'right',
    items: [
      {
        title: '课程分类id',
        field: 'subjectId',
        span: 8,
        folding: true,
        itemRender: {
          // 直接在此渲染
          name: '$input',
          props: { placeholder: '请输入一级分类id' }
        },
        titlePrefix: { message: '请输入一级分类id', icon: 'vxe-icon-question-circle-fill' }
      },
      {
        title: '课程分类名称',
        field: 'subjectId',
        span: 8,
        folding: true,
        itemRender: {
          // 直接在此渲染
          name: '$input',
          props: { placeholder: '请输入一级分类id' }
        },
        titlePrefix: { message: '请输入一级分类id', icon: 'vxe-icon-question-circle-fill' }
      },
      {
        title: '课程编号',
        field: 'categoryId',
        span: 8,
        folding: true,
        itemRender: {
          // 直接在此渲染
          name: '$input',
          props: { placeholder: '请输入二级分类id' }
        },
        titlePrefix: { message: '请输入二级分类id', icon: 'vxe-icon-question-circle-fill' }
      },
      {
        title: '一级分类名称',
        field: 'subjectName',
        span: 8,
        folding: false,
        itemRender: {
          // 直接在此渲染
          name: '$input',
          props: { placeholder: '请输入一级分类名称' }
        },
        titlePrefix: { message: '请输入一级分类名称', icon: 'vxe-icon-question-circle-fill' }
      },
      {
        title: '二级分类名称',
        field: 'categoryName',
        span: 8,
        folding: false,
        itemRender: {
          // 直接在此渲染
          name: '$input',
          props: { placeholder: '请输入二级分类名称' }
        },
        titlePrefix: { message: '请输入二级分类名称', icon: 'vxe-icon-question-circle-fill' }
      },
      {
        title: '备注',
        field: 'remark',
        span: 8,
        folding: true,
        itemRender: {
          // 直接在此渲染
          name: '$input',
          props: { placeholder: '请输入备注' }
        },
        titlePrefix: { message: '请输入备注', icon: 'vxe-icon-question-circle-fill' }
      },
      {
        span: 24,
        align: 'center',
        collapseNode: true,
        itemRender: {
          name: '$buttons',
          children: [
            { props: { type: 'submit', content: '搜索', status: 'primary' } },
            { props: { type: 'reset', content: '重置' } }
          ]
        }
      }
    ]
  },
  toolbarConfig: {
    // 工具栏配置项
    /*    这种写法是官方文档写法，只会执行API中对应的方法
    buttons: [
      { code: 'delete', status: 'danger', name: '直接删除', icon: 'vxe-icon-delete' },
    ],
    若想自己实现按钮功能需要自定义插槽，如下
    自定义插槽
    slots: {
      buttons: ({ row }) => {
        return <el-button-group>
          <el-button icon="el-icon-plus" type="primary" onClick={() => XXXXXX}>新建工单</el-button>
          <el-button icon="el-icon-delete" type="danger" onClick={() => XXXXXX style="margin-left: 10px;">直接删除</el-button>
        </el-button-group>
      }
    }, */
    perfect: false,
    buttons: [
      {
        code: 'insert_actived',
        name: '新增',
        icon: 'vxe-icon-square-plus',
        status: 'success',
        disabled: false
      },
      {
        code: 'mark_cancel',
        name: '标记删除/取消',
        icon: 'vxe-icon-square-minus',
        status: 'warning',
        disabled: false
      },
      {
        code: 'delete',
        name: '直接删除',
        icon: 'vxe-icon-delete',
        status: 'danger',
        disabled: false
      },
      {
        code: 'save',
        name: '保存',
        icon: 'vxe-icon-save',
        status: 'primary',
        disabled: false
      },
      {
        code: 'fetchCourseData',
        name: '更新课程清单',
        icon: 'vxe-icon-save',
        disabled: false
      }
    ],
    tools: [{ code: 'myImport', icon: 'vxe-icon-upload', circle: true, disabled: false }],
    export: true,
    zoom: true,
    refresh: true,
    print: true,
    custom: {
      trigger: 'click',
      immediate: 'immediate'
    }
  },
  proxyConfig: {
    // 数据代理配置项、
    seq: true, // 启用动态序号代理，每一页的序号会根据当前页数变化
    sort: true, // 启用排序代理，当点击排序时会自动触发 query 行为
    filter: true, // 启用筛选代理，当点击筛选时会自动触发 query 行为
    form: true, // 启用表单代理，当点击表单提交按钮时会自动触发 reload 行为
    // 对应响应结果 { result: [], page: { total: 100 } }
    props: {
      list: 'result',
      result: 'result',
      total: 'page.total',
      message: 'message'
    },
    // 只接收Promise
    ajax: {
      // 当点击工具栏查询按钮或者手动提交指令 query或reload 时会被触发
      query: ({ page, sorts, filters, form }) => {
        // 查询表单
        queryParams.value = { ...form }
        queryParams.value.pageNum = page.currentPage
        queryParams.value.pageSize = page.pageSize
        return getList()
      },
      /*
        全量查询方法，和 query 同样属于查询方法，区别是 queryAll 只会被特殊行为触发，
        例如导出模式 export-config.mode=all 时会触发该方法并将返回值进行导出
       */
      queryAll: () => {
        return getListAll()
      },
      // 删除方法，提交的参数 { removeRecords }
      delete: ({ body }) => {
        return deleteBatch(body.removeRecords)
      },
      // 保存方法，body 参数 { insertRecords, updateRecords, removeRecords, pendingRecords }
      save: ({ body }) => {
        return saveBatch(body)
      }
    }
  },
  scrollX: {
    enabled: false
  },
  'header-align': 'center',
  footerMethod: null,
  align: 'center',
  'keep-source': true,
  editConfig: {
    trigger: 'click',
    mode: 'row',
    showStatus: true
  },
  'filter-config': {
    showIcon: true
  },
  exportConfig: {
    // 开启服务端导出
    remote: false,
    // 默认选中类型
    type: 'xlsx',
    // 局部自定义类型
    types: ['xlsx', 'csv', 'html', 'xml', 'txt'],
    // 自定义数据量列表
    modes: ['current', 'all'],
    useStyle: true,
    // checkbox不导出
    columnFilterMethod(column) {
      return !(column.$columnIndex === 0)
    }
  },
  // 列配置
  columns: [
    { type: 'checkbox', width: 50, fixed: 'left' },
    { type: 'seq', title: '序号', width: 60, fixed: 'left' },
    {
      title: '课程分类id',
      field: 'subjectId',
      sortable: true,
      width: 200,
      editRender: { name: '$input', props: { type: 'text', placeholder: '请输入一级分类id' } }
    },
    {
      title: '课程分类名称',
      field: 'courseName',
      sortable: true,
      width: 200,
      editRender: { name: '$input', props: { type: 'text', placeholder: '请输入一级分类id' } }
    },
    {
      title: '课程编号',
      field: 'categoryId',
      sortable: true,
      width: 200,
      editRender: { name: '$input', props: { type: 'text', placeholder: '请输入二级分类id' } }
    },
    {
      title: '一级分类名称',
      field: 'subjectName',
      sortable: true,
      width: 200,
      editRender: { name: '$input', props: { type: 'text', placeholder: '请输入一级分类名称' } }
    },
    {
      title: '二级分类名称',
      field: 'categoryName',
      sortable: true,
      width: 200,
      editRender: { name: '$input', props: { type: 'text', placeholder: '请输入二级分类名称' } }
    },
    {
      title: '备注',
      field: 'remark',
      sortable: true,
      editRender: { name: '$input', props: { type: 'text', placeholder: '请输入备注' } }
    }
    /*
      // slots的另一种写法
        slots: {   //该处展示自定义插槽，可以将数据封装到想用的组件里，视觉效果更佳
        default: ({row}) => {
          if (row.status == '待处理') {
            return <el-tag type="danger">{row.status}</el-tag>;
          }
          if (row.status == '处理中') {
            return <el-tag type="warning">{row.status}</el-tag>;
          }
          if (row.status == '已计划') {
            return <el-tag type="info">{row.status}</el-tag>;
          }
          if (row.status == '已完成') {
            return <el-tag>{row.status}</el-tag>;
          }
          if (row.status == '已关闭') {
            return <el-tag type="success">{row.status}</el-tag>;
          }
        }
*/
  ],
  menuConfig: {
    header: {
      options: [
        [
          {
            code: 'exportAll',
            name: '导出所有.csv',
            prefixIcon: 'vxe-icon-download',
            visible: true,
            disabled: false
          }
        ]
      ]
    },
    body: {
      options: [
        [
          {
            code: 'copy',
            name: '复制内容',
            prefixIcon: 'vxe-icon-copy',
            visible: true,
            disabled: false
          },
          { code: 'clear', name: '清除内容', visible: true, disabled: false }
          // { code: 'reload', name: '刷新表格', visible: true, disabled: false }
        ],
        [
          {
            code: 'myPrint',
            name: '打印本页.pdf',
            prefixIcon: 'vxe-icon-print',
            visible: true,
            disabled: false
          },
          {
            code: 'myExport',
            name: '导出本页.xlsx',
            prefixIcon: 'vxe-icon-download',
            visible: true,
            disabled: false
          }
        ]
      ]
    },
    footer: {
      options: [
        [
          {
            code: 'exportAll',
            name: '导出所有.csv',
            prefixIcon: 'vxe-icon-download',
            visible: true,
            disabled: false
          }
        ]
      ]
    }
  }
})
// 表格事件
const gridEvents = {
  headerCellClick(params) {
    const { column } = params
    // console.log(`表头单元格点击${column.title}`)
  },
  headerCellDblclick(params) {
    const { column } = params
    // console.log(`表头单元格双击${column.title}`)
  },
  headerCellMenu(params) {
    const { column } = params
    // console.log(`表头右键单元格 ${column.title}`)
  },
  cellClick(params) {
    const { column } = params
    // console.log(`单元格点击${column.title}`)
  },
  cellDblclick(params) {
    const { column } = params
    // console.log(`单元格双击${column.title}`)
  },
  cellMenu(params) {
    const { row } = params
    // console.log(`单元格右键行 ${row.name}`)
  },
  footerCellClick(params) {
    const { column } = params
    // console.log(`表尾单元格点击${column.title}`)
  },
  footerCellDblclick(params) {
    const { column } = params
    // console.log(`表尾单元格双击${column.title}`)
  },
  footerCellMenu(params) {
    const { column } = params
    // (`表尾右键单元格 ${column.title}`)
  },
  checkboxChange(params) {
    // console.log(`复选框切换 ${params.checked}`)
  },
  checkboxAll(params) {
    // console.log(`复选框全选切换 ${params.checked}`)
  },
  scroll(params) {
    // console.log(`滚动事件scrollTop=${params.scrollTop} scrollLeft=${params.scrollLeft}`)
  },
  zoom(params) {
    // console.log(`表格全屏 type=${params.type}`)
  },
  custom(params) {
    // console.log(`表格自定义列 type=${params.type}`)
  },
  // 自定义按钮点击事件
  toolbarButtonClick({ code }) {
    const $grid = xGrid.value
    if ($grid) {
      switch (code) {
        // 自定义导入
        case 'fetchCourseData': {
          showFetching.value = true
          break
        }
      }
    }
  },
  // 右边的tool点击事件
  toolbarToolClick({ code }) {
    const $grid = xGrid.value
    if ($grid) {
      switch (code) {
        // 自定义导入
        case 'myImport': {
          upload.title = '共享中心课程主数据导入'
          upload.open = true
          break
        }
      }
    }
  },
  // 右键菜单点击
  menuClick({ menu, row, column }) {
    const $grid = xGrid.value
    if ($grid) {
      switch (menu.code) {
        case 'copy':
          if (row && column) {
            if (XEClipboard.copy(row[column.field])) {
              VXETable.modal.message({ content: '已复制到剪贴板！', status: 'success' })
            }
          }
          break
        case 'clear':
          $grid.clearData(row, column.field)
          break
        case 'myPrint':
          $grid.print()
          break
        case 'myExport':
          $grid.exportData()
          break
        case 'myRefresh':
          $grid.reload()
          break
      }
    }
  }
}

onMounted(() => {
  // 接收路由参数
  // myDocumemtId.value = route.params && route.params.documentId
  getAllCategory().then((response) => {
    deptList.value = response.data
  })
  // 初始化列拖拽
  columnDrop()
})

onBeforeUnmount(() => {
  if (sortable.value) {
    sortable.value.destroy()
  }
})

// 可以将选中的返回给后端(customDataList)
function customEvent() {
  const customDataList = []
  proxy.$refs.xGrid.getColumns().forEach((item) => {
    if (item.type != 'seq') {
      customDataList.push(item.property)
    }
  })
  // console.log(customDataList)
}

// 列拖拽设置
function columnDrop() {
  nextTick(() => {
    const $table = proxy.$refs.xGrid
    sortable.value = Sortable.create(
      $table.$el.querySelector('.body--wrapper>.vxe-table--header .vxe-header--row'),
      {
        handle: '.vxe-header--column',
        onEnd: ({ item, newIndex, oldIndex }) => {
          const { fullColumn, tableColumn } = $table.getTableColumn() // 获取当前表格的列,全量表头列和当前渲染中的表头列
          const targetThElem = item
          const wrapperElem = targetThElem.parentNode
          // console.log('wrapperElem', wrapperElem)
          const newColumn = fullColumn[newIndex] // newComn是目标的位置
          if (newColumn.fixed != undefined) {
            // console.log('错误的移动')
            const oldThElem = wrapperElem.children[oldIndex]
            if (newIndex > oldIndex) {
              wrapperElem.insertBefore(targetThElem, oldThElem)
            } else {
              wrapperElem.insertBefore(
                targetThElem,
                oldThElem ? oldThElem.nextElementSibling : oldThElem
              )
            }
            VXETable.modal.message({
              content: '固定列不允许拖动，即将还原操作！',
              status: 'error'
            })
            return
          }
          // 获取列索引 columnIndex > fullColumn
          const oldColumnIndex = $table.getColumnIndex(tableColumn[oldIndex])
          const newColumnIndex = $table.getColumnIndex(tableColumn[newIndex])
          // 移动到目标列
          const currRow = fullColumn.splice(oldColumnIndex, 1)[0]
          fullColumn.splice(newColumnIndex, 0, currRow)
          $table.loadColumn(fullColumn) // 列重载
          // 存到需要展示的地方
          gridOptions.columns_data = []
          for (let j = 0; j < fullColumn.length; j++) {
            // 每次拖拽后保存的值和顺序
            if (fullColumn[j].visible) {
              // console.log(fullColumn[j].field)
              const obj = { field: '', title: '', fixed: '', showOverflow: '' }
              obj.field = fullColumn[j].field
              obj.title = fullColumn[j].title
              obj.fixed = fullColumn[j].fixed
              obj.showOverflow = fullColumn[j].showOverflow
              gridOptions.columns_data.push(obj)
            }
          }
        }
      }
    )
  })
}

// 查询列表List
function getList() {
  return new Promise((resolve) => {
    listData(queryParams.value).then((response) => {
      resolve({
        page: {
          total: response.total
        },
        result: response.rows,
        message: response.msg
      })
    })
  })
}

// 获取所有数据
function getListAll() {
  return new Promise((resolve) => {
    listAllData().then((response) => {
      resolve({
        page: {
          total: response.total
        },
        result: response.rows,
        message: response.msg
      })
    })
  })
}

// 批量保存数据
function saveBatch(body) {
  return new Promise((resolve, reject) => {
    const $grid = xGrid.value
    const updateRecords = $grid.getUpdateRecords()
    const insertRecords = $grid.getInsertRecords()
    const removeRecords = $grid.getRemoveRecords()
    // 标记删除的记录
    const pendingRecords = $grid.getPendingRecords()
    // 等待插入、更新、删除ajax都完成后，再进行下一步
    Promise.all([
      handleInsertUpdate(updateRecords, insertRecords),
      handleRemove(pendingRecords)
    ]).then((values) => {
      // console.log('values',values)
      resolve({
        message: `插入/更新结果: ${values[0]};\n 删除结果: ${values[1]}`
      })
    })
  })
}
// (1)处理插入/更新
function handleInsertUpdate(updateRecords, insertRecords) {
  return new Promise((resolve) => {
    // 插入与更新组合数组
    const insertUpdateList = updateRecords.concat(insertRecords)
    if (insertUpdateList.length !== 0) {
      updateData(insertUpdateList).then((response) => {
        resolve(response.msg)
      })
    } else {
      resolve('无插入/修改记录')
    }
  })
}
// (2)处理标记删除
function handleRemove(pendingRecords) {
  return new Promise((resolve) => {
    if (pendingRecords.length !== 0) {
      const idList = []
      for (const item of pendingRecords) {
        idList.push(item.id)
      }
      delData(idList.join(',')).then((response) => {
        resolve(response.msg)
      })
    } else {
      resolve('无删除记录')
    }
  })
}

// 直接删除选中记录
function deleteBatch(removeRecords) {
  return new Promise((resolve, reject) => {
    if (removeRecords.length > 0) {
      const idList = []
      for (const item of removeRecords) {
        idList.push(item.id)
      }
      delData(idList.join(',')).then((response) => {
        resolve(response.msg)
      })
    } else {
      reject('删除记录数不能为0')
    }
  })
}

// 导出按钮操作
function handleExport() {
  proxy.download(
    'train/data/export',
    {
      ...queryParams.value
    },
    `共享中心课程主数据_${new Date().getTime()}.xlsx`
  )
}

// 打开详细drawer
function onOpenDetail(row) {
  reset()
  const _id = row.id || ids.value
  getData(_id).then((response) => {
    form.value = response.data
    showDetail.value = true
  })
}
// 关闭详细drawer
function onCancelDetail() {
  showDetail.value = false
}

// 导入按钮操作
function handleImport() {
  upload.title = '共享中心课程主数据导入'
  upload.open = true
}
// 下载模板操作
function importTemplate() {
  proxy.download(
    'train/data/importTemplate',
    {},
    `共享中心课程主数据_模板_${new Date().getTime()}.xlsx`
  )
}
// 文件上传中处理
const handleFileUploadProgress = (event, file, fileList) => {
  upload.isUploading = true
}
// 文件上传成功处理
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
// 提交上传文件
function submitFileForm() {
  proxy.$refs.uploadRef.submit()
}

function doFetchAxios(team) {
  return new Promise((resolve) => {
    axios({
      method: 'post',
      url: 'https://mgateway.gaodunwangxiao.com/mcourse/web/index/courseCenter',
      headers: {
        Authorization: gaodunSsoToken.value
      },
      data: {
        pageIndex: 1,
        pageSize: 500,
        where: {
          resourceType: 'course',
          subjectId: team.subjectId,
          categoryId: team.categoryId,
          sortType: 0
        }
      }
    }).then((response) => {
      resCourseList.value.push({
        maindataId: team.id,
        courseDetailList: response.data.result.data
      })
      resolve({ maindataId: team.id, courseDetailList: response.data.result.data })
    })
  })
}

// 更新所有课程列表
function fetchCourse() {
  proxy.$modal.loading('正在更新课程清单，请稍后...')

  resCourseList.value = []
  // 将所有要做的Promise序列化为数组
  // 注意：map嵌套形成的是二维数组
  const promises = deptList.value.map((dept) =>
    dept.itemList.map((team) => {
      return doFetchAxios(team)
    })
  )
  // 将二维数组转化为一维数组
  const flatPromises = promises.reduce((acc, val) => acc.concat(val), [])

  console.log('flatPromises', flatPromises)
  // 循环获取课程明细信息
  Promise.all(flatPromises).then((response) => {
    console.log('response', response)
    console.log('resCourseList', resCourseList.value)
    updateCourseList(response).then((response) => {
      showFetching.value = false
      proxy.$modal.closeLoading()
      proxy.$modal.confirm('课程清单更新成功')
    })
  })
}
</script>

<style lang="scss" scoped>
.sortable-column-demo .vxe-header--row .vxe-header--column.sortable-ghost,
.sortable-column-demo .vxe-header--row .vxe-header--column.sortable-chosen {
  background-color: #dfecfb;
}

.sortable-column-demo .vxe-header--row .vxe-header--column.col--fixed {
  cursor: no-drop;
}

.common-card {
  margin-bottom: 20px;
  border: 0px;
  border-radius: 10px;
  padding: 10px;
}

:deep(.el-descriptions__label.el-descriptions__cell.is-bordered-label) {
  width: 180px;
}

.mytable-scrollbar ::-webkit-scrollbar {
  width: 10px;
  height: 10px;
}

/* 滚动条样式 */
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
</style>
