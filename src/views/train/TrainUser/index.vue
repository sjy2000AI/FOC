<!-- eslint-disable vue/require-v-for-key -->
<!-- eslint-disable no-restricted-syntax -->
<!-- eslint-disable no-restricted-syntax -->
<!-- eslint-disable no-shadow -->
<!-- eslint-disable no-underscore-dangle -->
<!-- eslint-disable no-underscore-dangle -->
<!-- eslint-disable no-underscore-dangle -->
<!-- eslint-disable camelcase -->
<!-- eslint-disable vue/valid-v-for -->
<template>
  <div class="app-container">
    <el-card v-show="showSearch" class="common-card-form">
      <el-form
        :model="query1Params"
        ref="queryRef"
        :inline="true"
        v-show="showSearch"
        label-width="80px"
      >
        <el-form-item label="员工姓名" prop="nickName">
          <el-input
            v-model="query1Params.nickName"
            placeholder="请输入员工姓名"
            clearable
            @keyup.enter="handleQuery"
            class="common-width"
          />
        </el-form-item>
        <el-form-item label="所属公司" prop="myCompany">
          <el-input
            v-model="query1Params.myCompany"
            placeholder="请输入所属公司"
            clearable
            @keyup.enter="handleQuery"
            class="common-width"
          />
        </el-form-item>
        <el-form-item label="所属部门" prop="myDept">
          <el-input
            v-model="query1Params.myDept"
            placeholder="请输入所属部门"
            clearable
            @keyup.enter="handleQuery"
            class="common-width"
          />
        </el-form-item>
        <el-form-item label="培训标签" prop="courseLabel">
          <el-input
            v-model="query1Params.courseLabel"
            placeholder="请输入培训标签"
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
            v-hasPermi="['train:TrainUser:add']"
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
            v-hasPermi="['train:TrainUser:edit']"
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
            v-hasPermi="['train:TrainUser:remove']"
            >删除</el-button
          >
        </el-col>
        <el-col :span="1.5">
          <el-button
            type="warning"
            plain
            icon="Download"
            @click="handleExport"
            v-hasPermi="['train:TrainUser:export']"
            >导出</el-button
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
                  <el-button type="warning" size="small" @click="handleLayoutSet"
                    >配置模板</el-button
                  >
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
        v-loading="loading"
        :data="TrainUserList"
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
            :reserve-selection="true"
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
              <span>{{ (query1Params.pageNum - 1) * query1Params.pageSize + $index + 1 }}</span>
            </template>
          </el-table-column>
          <el-table-column
            v-else-if="item.prop === 'courseLabel'"
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
          >
            <template #default="scope">
              <div v-if="scope.row.courseLabel">
                <span v-for="lab in scope.row.courseLabel.split(',')">
                  <el-tag type="primary" style="margin-top: 5px">{{ lab }}</el-tag
                  >&nbsp;&nbsp;
                </span>
              </div>
            </template>
          </el-table-column>
          <el-table-column
            v-else-if="item.prop === 'status'"
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
          >
            <template #default="scope">
              <dict-tag :options="sys_normal_disable" :value="scope.row.status" />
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
        v-model:page="query1Params.pageNum"
        v-model:limit="query1Params.pageSize"
        @pagination="getList"
      />
    </el-card>

    <!-- 添加人员管理对话框 -->
    <el-drawer v-model="open" size="90%" append-to-body>
      <el-card>
        <el-button type="info" plain>培训标签</el-button>
        <el-select
          v-model="labelNames"
          multiple
          filterable
          remote
          reserve-keyword
          clearable
          placeholder=" "
          style="width: 700px"
        >
        </el-select>
        <el-button @click="labelClick" type="primary" style="margin-left: 30px">选择</el-button>
      </el-card>
      <el-card style="margin-top: 10px">
        <el-row :gutter="20">
          <!--部门数据-->
          <el-col :span="6" :xs="24">
            <div class="head-container">
              <el-input
                v-model="deptName"
                placeholder="请输入部门名称"
                clearable
                prefix-icon="Search"
                style="margin-bottom: 20px"
              />
            </div>
            <div class="head-container">
              <el-tree
                :data="deptOptions"
                :props="{ label: 'label', children: 'children' }"
                :expand-on-click-node="false"
                :filter-node-method="filterNode"
                ref="deptTreeRef"
                node-key="id"
                highlight-current
                default-expand-all
                @node-click="handleNodeClick"
              />
            </div>
          </el-col>
          <el-col :span="18" :xs="24">
            <el-form
              :model="queryParams"
              ref="queryRef1"
              :inline="true"
              v-show="showSearch"
              label-width="68px"
            >
              <el-form-item label="账号" prop="userName">
                <el-input
                  v-model="queryParams.userName"
                  placeholder="请输入账号"
                  clearable
                  style="width: 240px"
                  @keyup.enter="handleQuery1"
                />
              </el-form-item>
              <el-form-item label="岗位" prop="myPost">
                <el-input
                  v-model="queryParams.myPost"
                  placeholder="请输入岗位"
                  clearable
                  style="width: 240px"
                  @keyup.enter="handleQuery1"
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" icon="Search" @click="handleQuery1">搜索</el-button>
                <el-button icon="Refresh" @click="resetQuery1">重置</el-button>
              </el-form-item>
            </el-form>
            <el-table
              v-loading="loading"
              :data="userList"
              @selection-change="handleSelectionUserChange"
              :row-key="getUserRowKey"
              ref="multipleTableRef1"
            >
              <el-table-column
                type="selection"
                width="50"
                align="center"
                :reserve-selection="true"
              />
              <el-table-column label="员工ID" align="center" key="userCode" prop="userCode" />
              <el-table-column
                label="姓名"
                align="center"
                key="nickName"
                prop="nickName"
                :show-overflow-tooltip="true"
              />
              <el-table-column
                label="账号"
                align="center"
                key="userName"
                prop="userName"
                :show-overflow-tooltip="true"
              />
              <el-table-column
                label="部门"
                align="center"
                key="myDept"
                prop="myDept"
                :show-overflow-tooltip="true"
              />
              <el-table-column label="层级" align="center" key="postIds" prop="postIds">
                <template #default="scope">
                  <span v-for="post in scope.row.sysPostVOS" :key="post.postId">{{
                    post.postName
                  }}</span>
                </template>
              </el-table-column>
              <el-table-column label="岗位" align="center" key="myPost" prop="myPost" />
            </el-table>
            <pagination
              v-show="total1 > 0"
              :total="total1"
              v-model:page="queryParams.pageNum"
              v-model:limit="queryParams.pageSize"
              @pagination="getList1"
            />
          </el-col>
        </el-row>
      </el-card>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-drawer>
    <el-dialog v-model="dialogLabel" title="培训标签选择" width="620px">
      <el-form :model="query2Params" ref="queryRef2" :inline="true" v-show="showSearch">
        <el-form-item prop="trainLabel">
          <el-input
            v-model="query2Params.trainLabel"
            placeholder="请输入关键字搜索"
            clearable
            style="width: 240px"
            @keyup.enter="handleQuery2"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery2">搜索</el-button>
          <el-button icon="Refresh" @click="resetQuery2">重置</el-button>
          <el-button type="primary" @click="createLabel" style="margin-left: 20px">创建</el-button>
          <el-button
            type="danger"
            plain
            icon="Delete"
            :disabled="multiple1"
            @click="handleDelete1"
            v-hasPermi="['train:label:remove']"
            >删除</el-button
          >
        </el-form-item>
      </el-form>
      <el-table
        v-loading="loading1"
        ref="multipleTableRef"
        :data="tableLabel"
        style="width: 100%"
        @selection-change="handleSelectionChangeLabel"
        :header-cell-style="{ textAlign: 'center' }"
        :row-key="getLabelRowKey"
      >
        <el-table-column type="selection" width="55" align="center" :reserve-selection="true" />
        <el-table-column label="培训标签" width="230" align="center">
          <template #default="scope">{{ scope.row.trainLabel }}</template>
        </el-table-column>
      </el-table>
      <pagination
        v-show="total2 > 0"
        :total="total2"
        v-model:page="query2Params.pageNum"
        v-model:limit="query2Params.pageSize"
        @pagination="listLabels"
      />
      <template #footer>
        <span class="dialog-footer">
          <el-button type="primary" @click="labelSubmit">确定</el-button>
          <el-button @click="labelCanle">退出</el-button>
        </span>
      </template>
    </el-dialog>
    <el-dialog v-model="dialogLabelData" title="培训标签创建" width="30%">
      <div v-for="(input, index) in inputs" :key="index" class="input-container">
        <el-form-item>
          <el-input
            type="text"
            @input="updateVariable()"
            v-model="input.value"
            placeholder="请输入培训标签内容"
            style="width: 300px"
          >
            <template #prepend>培训标签</template>
          </el-input>
          <el-button @click="addInput()" style="margin-left: 10px">+</el-button>
          <el-button @click="removeInput(index)">-</el-button>
        </el-form-item>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button type="primary" @click="addLatel">确定</el-button>
          <el-button @click="dialogLabelData = false">退出</el-button>
        </span>
      </template>
    </el-dialog>
    <!-- 修改人员管理对话框 -->
    <el-dialog v-model="openUpdate" size="50%" append-to-body>
      <el-form ref="TrainUserRef" class="form-mb-0" :model="form" :rules="rules" label-width="10px">
        <el-descriptions border :column="2">
          <template #title>
            <span class="drawer-title">{{ title }}</span>
          </template>
          <el-descriptions-item label="人员状态">
            <el-form-item label prop="status">
              <el-radio-group v-model="form.status">
                <el-radio
                  v-for="dict in sys_normal_disable"
                  :key="dict.value"
                  :label="dict.value"
                  >{{ dict.label }}</el-radio
                >
              </el-radio-group>
            </el-form-item>
          </el-descriptions-item>
        </el-descriptions>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitFormUpdate">确定</el-button>
          <el-button @click="cancelUpdate">取 消</el-button>
        </div>
      </template>
    </el-dialog>
    <!--页面模板配置-->
    <el-dialog :title="'配置页面布局模板'" v-model="showLayoutSet" width="500" draggable>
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
  </div>
</template>

<script setup name="TrainUser">
/** import引入 */
/** import引入 */
import {
  listTrainUser,
  getTrainUser,
  delTrainUser,
  delLabel,
  updateTrainUser,
  insertUsers,
  addsLabel,
  listLabel
} from '@/api/train/TrainUser'
import Sortable from 'sortablejs'
import { getlayout, saveLayoutDept, saveLayoutPersonal } from '@//api/system/layout'
import { listUser, deptTreeSelect } from '@/api/system/user'
import { getCurrentInstance, nextTick, onMounted, reactive, ref, toRefs, watch } from 'vue'
import { getDept, listDept } from '@//api/system/dept'
// import { addsLabel, listLabel } from '../../../api/train/TrainUser'

/** 变量 */
const { proxy } = getCurrentInstance()
// eslint-disable-next-line camelcase
const { sys_normal_disable } = proxy.useDict('sys_normal_disable')
const userList = ref([])
const TrainUserList = ref([])
const open = ref(false)
const openUpdate = ref(false)
const loading = ref(true)
const loading1 = ref(true)
const showSearch = ref(true)
const ids = ref([])
const userDatas = ref([])
const single = ref(true)
const multiple = ref(true)
const multiple1 = ref(true)
const total = ref(0)
const total1 = ref(0)
const total2 = ref(0)
const title = ref('')
const deptName = ref('')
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
      label: '培训标签',
      prop: 'courseLabel',
      width: '250',
      visible: true
    },
    {
      label: '姓名',
      prop: 'nickName',
      width: '150',
      visible: true
    },
    {
      label: '员工ID',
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
      label: '岗位',
      prop: 'myPost',
      width: '150',
      visible: true
    },
    {
      label: '层级',
      prop: 'myLevel',
      width: '150',
      visible: true
    },
    {
      label: '状态',
      prop: 'status',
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
    label: '培训标签',
    prop: 'courseLabel',
    width: '150',
    visible: true
  },
  {
    label: '姓名',
    prop: 'nickName',
    width: '150',
    visible: true
  },
  {
    label: '员工ID',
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
    label: '岗位',
    prop: 'myPost',
    width: '150',
    visible: true
  },
  {
    label: '层级',
    prop: 'myLevel',
    width: '150',
    visible: true
  },
  {
    label: '人员状态',
    prop: 'status',
    width: '150',
    visible: true
  }
])
const showLayoutSet = ref(false) // 显示布局配置dialog
const dateRange = ref([])
const multipleTableRef = ref()
const multipleTableRef1 = ref()
const data = reactive({
  form: {},
  query1Params: {
    pageNum: 1,
    pageSize: 10,
    nickName: null,
    myCompany: null,
    myDept: null,
    courseLabel: null
  },
  queryParams: {
    pageNum: 1,
    pageSize: 30,
    userName: undefined,
    myTeam: undefined,
    myPost: undefined,
    postIds: undefined,
    deptId: undefined,
    myLevel: undefined
  },
  query2Params: {
    pageNum: 1,
    pageSize: 5,
    trainLabel: undefined
  },
  rules: {}
})
// const trainLabel = ref('')
const dialogLabel = ref(false)
const dialogLabelData = ref(false)
const inputs = ref([{ value: '' }])
const variable = ref([])
const labelIds = ref([])
const labelNames = ref([])
const tableLabel = ref([])

const listLabels = () => {
  loading1.value = true
  // eslint-disable-next-line no-use-before-define
  listLabel(query2Params.value).then((r) => {
    tableLabel.value = r.rows
    total2.value = r.total
    loading1.value = false
  })
}

const labelClick = () => {
  dialogLabel.value = true
  listLabels()
  resetQuery2()
}
const labelCanle = () => {
  dialogLabel.value = false
  labelNames.value = []
  // multipleTableRef1.value.clearSelection()
}
const labelSubmit = () => {
  dialogLabel.value = false
}
const createLabel = () => {
  dialogLabelData.value = true
}
const updateVariable = () => {
  variable.value = inputs.value.map((input) => input.value)
}
const addInput = () => {
  inputs.value.push({ value: '' })
  updateVariable()
}
const removeInput = (index) => {
  if (inputs.value.length > 1) {
    inputs.value.splice(index, 1)
    updateVariable()
  } else {
    proxy.$modal.msgWarning('最少一个')
  }
}

const addLatel = () => {
  addsLabel(variable.value).then(() => {
    dialogLabelData.value = false
    variable.value = []
    inputs.value = []
    inputs.value.push({ value: '' })
    proxy.$modal.notifySuccess('新增成功')
    listLabels()
  })
}

const { query1Params, queryParams, form, rules, query2Params } = toRefs(data)

/** 方法 */
onMounted(() => {
  onInitSetLayout()
  initTableHeaderDrag() // 初始化拖拽事件
})

/** 根据名称筛选部门树 */
watch(deptName, (val) => {
  proxy.$refs.deptTreeRef.filter(val)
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
function onInitSetLayout() {
  // setColumn(tableData.checkedColumnList);
  getlayout('train_TrainUser').then((res) => {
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
  saveLayoutPersonal(JSON.stringify(tableData.checkedColumnList), 'train_TrainUser').then((res) => {
    if (res.code === 200) {
      proxy.$modal.notifySuccess(res.msg)
    } else {
      proxy.$modal.notifyError(res.msg)
    }
    showPopover.value = false
  })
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
        'train_TrainUser',
        layoutDeptId.value
      ).then(() => {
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

/** 单击选中行数据 */
function onClickRow(row) {
  proxy.$refs.tableRef.toggleRowSelection(row)
}
/** 保存选中的数据编号 */
function getRowKey(row) {
  return row.id // 真理针对具体的id字段名修改
}

/** 保存选中的数据编号 */
function getUserRowKey(row) {
  return row.userId // 真理针对具体的id字段名修改
}
function getLabelRowKey(row) {
  return row.id // 真理针对具体的id字段名修改
}

/** 查询人员管理列表 */
function getList() {
  loading.value = true
  listTrainUser(query1Params.value).then((response) => {
    TrainUserList.value = response.rows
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
    userId: null,
    deptId: null,
    nickName: null,
    userCode: null,
    myCompany: null,
    myDept: null,
    myTeam: null,
    myPost: null,
    myLevel: null,
    status: null,
    courseLabel: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    remark: null,
    isDeleted: null
  }
  labelNames.value = ''
  deptName.value = ''
  proxy.resetForm('TrainUserRef')
}

/** 搜索按钮操作 */
function handleQuery() {
  query1Params.value.pageNum = 1
  getList()
}

/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm('queryRef')
  if (tableRef.value) {
    tableRef.value.clearSelection()
  }

  handleQuery()
}

/** 重置按钮操作 */
function resetQuery1() {
  proxy.resetForm('queryRef1')
  if (multipleTableRef1.value) {
    multipleTableRef1.value.clearSelection()
  }
  handleQuery1()
}

/** 重置按钮操作 */
function resetQuery2() {
  proxy.resetForm('queryRef2')
  if (multipleTableRef.value) {
    multipleTableRef.value.clearSelection()
  }
  handleQuery2()
}

// 多选框选中数据
function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.id)
  single.value = selection.length !== 1
  multiple.value = !selection.length
}

function handleSelectionChangeLabel(selection) {
  // labelIds.value = selection.map((item) => item.id)
  labelNames.value = selection.map((item) => item.trainLabel)
  ids.value = selection.map((item) => item.id)
  single.value = selection.length !== 1
  multiple1.value = !selection.length
}

function handleSelectionUserChange(selection) {
  // userDatas.value = selection.map((item) => item.userId) //
  userDatas.value = selection
  // console.log('赋值')
  // console.log(userDatas)
}
/** 新增按钮操作 */
function handleAdd() {
  reset()
  open.value = true
  title.value = '添加人员管理'
  deptTreeSelect().then((response) => {
    deptOptions.value = response.data
  })
  getList1()
  resetQuery1()
}

function getList1() {
  loading.value = true
  listUser(proxy.addDateRange(queryParams.value, dateRange.value)).then((res) => {
    loading.value = false
    userList.value = res.rows
    total1.value = res.total
  })
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset()
  const idItem = row.id || ids.value
  getTrainUser(idItem).then((response) => {
    form.value = response.data
    openUpdate.value = true
    title.value = '修改人员状态'
  })
}

/** 提交按钮 */
function submitForm() {
  for (let i = 0; i < userDatas.value.length; i += 1) {
    userDatas.value[i].courseLabel = labelNames.value.join(',')
    userDatas.value[i].courseLabelId = labelIds.value.join()
    const myLevels = userDatas.value[i].sysPostVOS
    const names = []
    if (myLevels != null) {
      // eslint-disable-next-line no-plusplus
      for (let j = 0; j < myLevels.length; j += 1) {
        if (myLevels[j]) {
          names.push(myLevels[j].postName)
        }
      }
    }
    if (names.length !== 0) {
      userDatas.value[i].myLevel = names.join(',')
    }
  }
  insertUsers(userDatas.value).then(() => {
    proxy.$modal.notifySuccess('新增成功')
    open.value = false
    getList()
  })
}

/** 修改按钮 */
function submitFormUpdate() {
  proxy.$refs.TrainUserRef.validate((valid) => {
    if (valid) {
      if (form.value.id != null) {
        updateTrainUser(form.value).then(() => {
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
  const idsItem = row.id || ids.value
  proxy.$modal
    .confirm('是否确认删除')
    .then(() => {
      return delTrainUser(idsItem)
    })
    .then(() => {
      getList()
      proxy.$modal.notifySuccess('删除成功')
    })
    .catch(() => {})
}

/** 删除按钮操作 */
function handleDelete1(row) {
  const idsItem = row.id || ids.value

  proxy.$modal
    .confirm('是否确认删除')
    .then(() => {
      return delLabel(idsItem)
    })
    .then(() => {
      listLabels()
      multipleTableRef.value.clearSelection()
      proxy.$modal.notifySuccess('删除成功')
    })
    .catch(() => {})
}
/** 导出按钮操作 */
function handleExport() {
  proxy.download(
    'train/TrainUser/export',
    {
      ...query1Params.value
    },
    `人员管理_${new Date().getTime()}.xlsx`
  )
}

/** 节点单击事件 */
function handleNodeClick(dataItem) {
  queryParams.value.deptId = dataItem.id
  handleQuery1()
}
/** 搜索按钮操作 */
function handleQuery1() {
  queryParams.value.pageNum = 1
  getList1()
}
function handleQuery2() {
  query2Params.value.pageNum = 1
  listLabels()
}
/** 通过条件过滤节点  */
const filterNode = (value, dataItem) => {
  if (!value) return true
  return dataItem.label.indexOf(value) !== -1
}
/** 根据名称筛选部门树 */
watch(deptName, (val) => {
  proxy.$refs.deptTreeRef.filter(val)
})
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
