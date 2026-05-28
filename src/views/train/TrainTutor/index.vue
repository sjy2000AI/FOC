<template>
  <div class="app-container">
    <el-card v-show="showSearch" class="common-card-form">
      <el-form
        :model="queryParams"
        ref="queryRef"
        :inline="true"
        v-show="showSearch"
        label-width="80px"
      >
        <el-form-item label="员工姓名" prop="nickName">
          <el-input
            v-model="queryParams.nickName"
            placeholder="请输入员工姓名"
            clearable
            @keyup.enter="handleQuery"
            class="common-width"
          />
        </el-form-item>
        <el-form-item label="所属公司" prop="myCompany">
          <el-input
            v-model="queryParams.myCompany"
            placeholder="请输入所属公司"
            clearable
            @keyup.enter="handleQuery"
            class="common-width"
          />
        </el-form-item>
        <el-form-item label="所属部门" prop="myDept">
          <el-input
            v-model="queryParams.myDept"
            placeholder="请输入所属部门"
            clearable
            @keyup.enter="handleQuery"
            class="common-width"
          />
        </el-form-item>
        <el-form-item label="所属组别" prop="myTeam">
          <el-input
            v-model="queryParams.myTeam"
            placeholder="请输入所属组别"
            clearable
            @keyup.enter="handleQuery"
            class="common-width"
          />
        </el-form-item>
        <el-form-item label="指导人姓名" prop="mentorName">
          <el-input
            v-model="queryParams.mentorName"
            placeholder="请输入指导人姓名"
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
            type="primary"
            plain
            icon="Plus"
            @click="handleAdd"
            v-hasPermi="['train:TrainTutor:add']"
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
            v-hasPermi="['train:TrainTutor:edit']"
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
            v-hasPermi="['train:TrainTutor:remove']"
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
            v-hasPermi="['train:TrainTutor:export']"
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
        :data="TrainTutorList"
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
          <!-- 以下是一些column的模板
        //1. 时间
          <template #default="scope">
            <span>{{ parseTime(scope.row.Field, '{y}-{m}-{d}') }}</span>
          </template>
        //2. 图片展示
          <template #default="scope">
            <image-preview :src="scope.row.Field" :width="50" :height="50"/>
          </template>
        //3. el-tag字典
          <template #default="scope">
            <dict-tag :options="dictType" :value="scope.row.Field"/>
            <dict-tag :options="dictType" :value="scope.row.Field"/>
          </template>
          -->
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

    <!-- 添加或修改带教管理对话框 -->
    <el-drawer v-model="open" size="50%" append-to-body>
      <el-form
        ref="TrainTutorRef"
        class="form-mb-0"
        :model="form"
        :rules="rules"
        label-width="10px"
      >
        <el-descriptions border :column="2">
          <template #title>
            <span class="drawer-title">{{ title }}</span>
          </template>
          <el-descriptions-item label="员工姓名">
            <el-form-item label="" prop="nickName">
              <el-input v-model="form.nickName" placeholder="请输入员工姓名" />
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="员工编号">
            <el-form-item label="" prop="userCode">
              <el-input v-model="form.userCode" placeholder="请输入员工编号" />
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="所属公司">
            <el-form-item label="" prop="myCompany">
              <el-input v-model="form.myCompany" placeholder="请输入所属公司" />
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="所属部门">
            <el-form-item label="" prop="myDept">
              <el-input v-model="form.myDept" placeholder="请输入所属部门" />
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="所属组别">
            <el-form-item label="" prop="myTeam">
              <el-input v-model="form.myTeam" placeholder="请输入所属组别" />
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="所属岗位">
            <el-form-item label="" prop="myPost">
              <el-input v-model="form.myPost" placeholder="请输入所属岗位" />
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="入职日期">
            <el-form-item label="" prop="entryDay">
              <el-date-picker
                clearable
                v-model="form.entryDay"
                type="date"
                value-format="YYYY-MM-DD"
                placeholder="请选择入职日期"
              >
              </el-date-picker>
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="转正日期">
            <el-form-item label="" prop="convertionDay">
              <el-date-picker
                clearable
                v-model="form.convertionDay"
                type="date"
                value-format="YYYY-MM-DD"
                placeholder="请选择转正日期"
              >
              </el-date-picker>
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="员工状态">
            <el-form-item label="" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio v-for="dict in people_status" :key="dict.value" :label="dict.value">{{
                  dict.label
                }}</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="指导人姓名">
            <el-form-item label="" prop="mentorName">
              <el-input v-model="form.mentorName" placeholder="请输入指导人姓名" />
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="指导人部门">
            <el-form-item label="" prop="mentorDept">
              <el-input v-model="form.mentorDept" placeholder="请输入指导人部门" />
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="带教起始">
            <el-form-item label="" prop="beginTime">
              <el-date-picker
                clearable
                v-model="form.beginTime"
                type="date"
                value-format="YYYY-MM-DD"
                placeholder="请选择带教起始"
              >
              </el-date-picker>
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="带教截止">
            <el-form-item label="" prop="endTime">
              <el-date-picker
                clearable
                v-model="form.endTime"
                type="date"
                value-format="YYYY-MM-DD"
                placeholder="请选择带教截止"
              >
              </el-date-picker>
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="指导天数">
            <el-form-item label="" prop="days">
              <el-input v-model="form.days" placeholder="请输入指导天数" />
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="带教计划">
            <el-form-item label="" prop="tutorSchedule">
              <file-upload v-model="form.tutorSchedule" />
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item label="绩效跟踪">
            <el-form-item label="" prop="tutorPerformance">
              <file-upload v-model="form.tutorPerformance" />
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
        <el-descriptions-item label="备注">{{ form.remark }}</el-descriptions-item>
        <el-descriptions-item label="乐观锁版本号">{{ form.version }}</el-descriptions-item>
        <el-descriptions-item label="是否删除">{{ form.isDeleted }}</el-descriptions-item>
        <el-descriptions-item label="员工姓名">{{ form.nickName }}</el-descriptions-item>
        <el-descriptions-item label="员工编号">{{ form.userCode }}</el-descriptions-item>
        <el-descriptions-item label="所属公司">{{ form.myCompany }}</el-descriptions-item>
        <el-descriptions-item label="所属部门">{{ form.myDept }}</el-descriptions-item>
        <el-descriptions-item label="所属组别">{{ form.myTeam }}</el-descriptions-item>
        <el-descriptions-item label="所属岗位">{{ form.myPost }}</el-descriptions-item>
        <el-descriptions-item label="入职日期">{{ form.entryDay }}</el-descriptions-item>
        <el-descriptions-item label="转正日期">{{ form.convertionDay }}</el-descriptions-item>
        <el-descriptions-item label="员工状态">{{ form.status }}</el-descriptions-item>
        <el-descriptions-item label="指导人id">{{ form.mentorId }}</el-descriptions-item>
        <el-descriptions-item label="指导人姓名">{{ form.mentorName }}</el-descriptions-item>
        <el-descriptions-item label="指导人部门">{{ form.mentorDept }}</el-descriptions-item>
        <el-descriptions-item label="指导人组别">{{ form.mentorTeam }}</el-descriptions-item>
        <el-descriptions-item label="指导人是否在职">{{ form.mentorStatus }}</el-descriptions-item>
        <el-descriptions-item label="带教起始">{{ form.beginTime }}</el-descriptions-item>
        <el-descriptions-item label="带教截止">{{ form.endTime }}</el-descriptions-item>
        <el-descriptions-item label="指导天数">{{ form.days }}</el-descriptions-item>
        <el-descriptions-item label="带教计划">{{ form.tutorSchedule }}</el-descriptions-item>
        <el-descriptions-item label="绩效跟踪">{{ form.tutorPerformance }}</el-descriptions-item>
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

<script setup name="TrainTutor">
/** import引入 */
/** import引入 */
import {
  listTrainTutor,
  getTrainTutor,
  delTrainTutor,
  addTrainTutor,
  updateTrainTutor
} from '@/api/train/TrainTutor'
import Sortable from 'sortablejs'
import { getlayout, saveLayoutDept, saveLayoutPersonal } from '@//api/system/layout'
import { getCurrentInstance, nextTick, onMounted, reactive, ref } from 'vue'
import { getDept, listDept } from '@//api/system/dept'
import { getToken } from '@//utils/auth'

/** 变量 */
const { proxy } = getCurrentInstance()
const { common_isnot, people_status } = proxy.useDict('common_isnot', 'people_status')

const TrainTutorList = ref([])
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
      label: '员工姓名',
      prop: 'nickName',
      width: '150',
      visible: true
    },
    {
      label: '员工编号',
      prop: 'userCode',
      width: '150',
      visible: true
    },
    {
      label: '所属公司',
      prop: 'myCompany',
      width: '150',
      visible: true
    },
    {
      label: '所属部门',
      prop: 'myDept',
      width: '150',
      visible: true
    },
    {
      label: '所属组别',
      prop: 'myTeam',
      width: '150',
      visible: true
    },
    {
      label: '所属岗位',
      prop: 'myPost',
      width: '150',
      visible: true
    },
    {
      label: '入职日期',
      prop: 'entryDay',
      width: '150',
      visible: true
    },
    {
      label: '转正日期',
      prop: 'convertionDay',
      width: '150',
      visible: true
    },
    {
      label: '员工状态',
      prop: 'status',
      width: '150',
      visible: true
    },
    {
      label: '指导人姓名',
      prop: 'mentorName',
      width: '150',
      visible: true
    },
    {
      label: '指导人部门',
      prop: 'mentorDept',
      width: '150',
      visible: true
    },
    {
      label: '指导人组别',
      prop: 'mentorTeam',
      width: '150',
      visible: true
    },
    {
      label: '指导人是否在职',
      prop: 'mentorStatus',
      width: '150',
      visible: true
    },
    {
      label: '带教起始',
      prop: 'beginTime',
      width: '150',
      visible: true
    },
    {
      label: '带教截止',
      prop: 'endTime',
      width: '150',
      visible: true
    },
    {
      label: '指导天数',
      prop: 'days',
      width: '150',
      visible: true
    }
  ]
}) // 表格相关数据
const columnList = ref([
  // 显隐列采用数据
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
    label: '员工姓名',
    prop: 'nickName',
    width: '150',
    visible: true
  },
  {
    label: '员工编号',
    prop: 'userCode',
    width: '150',
    visible: true
  },
  {
    label: '所属公司',
    prop: 'myCompany',
    width: '150',
    visible: true
  },
  {
    label: '所属部门',
    prop: 'myDept',
    width: '150',
    visible: true
  },
  {
    label: '所属组别',
    prop: 'myTeam',
    width: '150',
    visible: true
  },
  {
    label: '所属岗位',
    prop: 'myPost',
    width: '150',
    visible: true
  },
  {
    label: '入职日期',
    prop: 'entryDay',
    width: '150',
    visible: true
  },
  {
    label: '转正日期',
    prop: 'convertionDay',
    width: '150',
    visible: true
  },
  {
    label: '员工状态',
    prop: 'status',
    width: '150',
    visible: true
  },
  {
    label: '指导人姓名',
    prop: 'mentorName',
    width: '150',
    visible: true
  },
  {
    label: '指导人部门',
    prop: 'mentorDept',
    width: '150',
    visible: true
  },
  {
    label: '指导人组别',
    prop: 'mentorTeam',
    width: '150',
    visible: true
  },
  {
    label: '指导人是否在职',
    prop: 'mentorStatus',
    width: '150',
    visible: true
  },
  {
    label: '带教起始',
    prop: 'beginTime',
    width: '150',
    visible: true
  },
  {
    label: '带教截止',
    prop: 'endTime',
    width: '150',
    visible: true
  },
  {
    label: '指导天数',
    prop: 'days',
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
  url: `${import.meta.env.VITE_APP_BASE_API}/train/TrainTutor/importData`
})

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    nickName: null,
    myCompany: null,
    myDept: null,
    myTeam: null,
    mentorName: null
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
  getlayout('train_TrainTutor').then((res) => {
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
  saveLayoutPersonal(JSON.stringify(tableData.checkedColumnList), 'train_TrainTutor').then(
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
        'train_TrainTutor',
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

/** 查询带教管理列表 */
function getList() {
  loading.value = true
  listTrainTutor(queryParams.value).then((response) => {
    TrainTutorList.value = response.rows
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
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    remark: null,
    version: null,
    isDeleted: null,
    nickName: null,
    userCode: null,
    myCompany: null,
    myDept: null,
    myTeam: null,
    myPost: null,
    entryDay: null,
    convertionDay: null,
    status: null,
    mentorId: null,
    mentorName: null,
    mentorDept: null,
    mentorTeam: null,
    mentorStatus: null,
    beginTime: null,
    endTime: null,
    days: null,
    tutorSchedule: null,
    tutorPerformance: null
  }
  proxy.resetForm('TrainTutorRef')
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
  title.value = '添加带教管理'
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset()
  const _id = row.id || ids.value
  getTrainTutor(_id).then((response) => {
    form.value = response.data
    open.value = true
    title.value = '修改带教管理'
  })
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs.TrainTutorRef.validate((valid) => {
    if (valid) {
      if (form.value.id != null) {
        updateTrainTutor(form.value).then((response) => {
          proxy.$modal.notifySuccess('修改成功')
          open.value = false
          getList()
        })
      } else {
        addTrainTutor(form.value).then((response) => {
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
      return delTrainTutor(_ids)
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
    'train/TrainTutor/export',
    {
      ...queryParams.value
    },
    `带教管理_${new Date().getTime()}.xlsx`
  )
}

/** 打开详细drawer */
function onOpenDetail(row) {
  reset()
  const _id = row.id || ids.value
  getTrainTutor(_id).then((response) => {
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
  upload.title = '带教管理导入'
  upload.open = true
}
/** 下载模板操作 */
function importTemplate() {
  proxy.download(
    'train/TrainTutor/importTemplate',
    {},
    `TrainTutor_template_${new Date().getTime()}.xlsx`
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
</style>
