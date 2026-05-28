<!-- eslint-disable camelcase -->
<!-- eslint-disable camelcase -->
<!-- eslint-disable vue/no-unused-vars -->
<!-- eslint-disable vue/valid-v-for -->
<template>
  <div class="app-container">
    <el-card class="common-card">
      <!--查询表单-->
      <vxe-form
              :data="queryParams"
              v-show="showSearch"
              title-align="right"
              title-width="100"
              @submit="handleQuery"
              @reset="resetQuery"
      >
        <vxe-form-item title="姓名" field="nickname" :item-render="{}" :span="6">
          <vxe-select
                  v-model="queryParams.name"
                  placeholder="请选择"
                  clearable
                  filterable
          >
            <vxe-option
                    v-for="item in seleuserLi"
                    :key="item.userId"
                    :value="item.nickName"
                    :label="`${item.userCode}-${item.nickName}`"
            />
          </vxe-select>
        </vxe-form-item>
        <vxe-form-item title="部门组别" field="deptList" :item-render="{}" :span="6">
          <el-tree-select
                  v-model="queryParams.deptList"
                  :data="deptOptions"
                  :props="{ value: 'id', label: 'label', children: 'children',emitPath:false,multiple:true }"
                  value-key="id"
                  placeholder="请选择部门"
                  multiple
                  show-checkbox
                  clearable
                  :check-strictly="true"
                  :default-expand-all="true"
                  @check-change="handleCheckChange"
                  collapse-tags
          />
        </vxe-form-item>
        <vxe-form-item title="单据类型" field="documentTypeDesc" :item-render="{}" :span="6">
          <vxe-input
                  v-model="queryParams.documentTypeDesc"
                  placeholder="请输入"
                  clearable
          />
        </vxe-form-item>
        <vxe-form-item title="开始日期" field="startDate" :item-render="{}" :span="6">
          <vxe-input
                  v-model="queryParams.startDate"
                  placeholder="日期选择"
                  type="date"
                  clearable
          />
        </vxe-form-item>
        <vxe-form-item title="结束日期" field="endDate" :item-render="{}" :span="6">
          <vxe-input
                  v-model="queryParams.endDate"
                  placeholder="日期选择"
                  type="date"
                  clearable
          />
        </vxe-form-item>
        <vxe-form-item :span="18" :align='"right"'>
          <template #default>
            <vxe-button type="submit" status="primary">搜索</vxe-button>
            <vxe-button type="reset">重置</vxe-button>
          </template>
        </vxe-form-item>
      </vxe-form>
      <!--工具栏-->
      <vxe-toolbar ref="toolbarRef">
        <template #tools>
          <!--导出-->
          <el-tooltip effect="dark" :content="'导出'" placement="top">
            <vxe-button
                    class="tool-item"
                    circle
                    icon="vxe-icon-download"
                    @click="handleExport"
                    v-hasPermi="['work:taskTotal:downTotal']"
            />
          </el-tooltip>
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
          <!--                    <el-tooltip effect="dark" :content="'排序配置'" placement="top">-->
          <!--                        <vxe-button class="tool-item" circle icon="vxe-icon-sort" @click="onClickSort" />-->
          <!--                    </el-tooltip>-->
          <!--列显隐-->
          <el-tooltip effect="dark" content="列布局配置" placement="top">
            <span>
              <el-popover title="列布局配置" :width="200" placement="left" trigger="click">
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
                      <el-row type="flex" justify="center" align="middle" class="item">
                        <el-col :span="2">
                          <el-icon><Rank /></el-icon>
                        </el-col>
                        <el-col :span="22">
                          <vxe-checkbox
                                  v-model="element.visible"
                                  :content="element.label"
                                  size="default"
                                  :checked-value="true"
                                  :unchecked-value="false"
                                  class="checkbox_item"
                          ></vxe-checkbox>
                        </el-col>
                      </el-row>
                    </template>
                  </draggable>
                </div>
                <el-row justify="end">
                  <el-button type="warning" size="small" @click="handleLayoutSet"
                  >配置模板</el-button
                  >
                  <el-button type="primary" size="small" @click="personalLayout">保存</el-button>
                </el-row>
                <!--触发按钮-->
                <template #reference>
                  <vxe-button
                          class="tool-item"
                          circle
                          icon="vxe-icon-custom-column"                    style="float: right"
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
              height="600"
              ref="tableRef"
              align="center"
              :loading="loading"
              :data="taskList"
              :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
              :column-config="{ resizable: true, isHover: true }"
              :row-config="{ isCurrent: true }"
              :scroll-y="{ enabled: true }"
              @checkbox-change="checkboxChange"
              @checkbox-all="selectAllCheckboxChange"
      >
        <vxe-column type="seq" width="50"></vxe-column>
        <template v-for="column of columnList" :key="column.prop">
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
              <el-input
                      v-for="(option, index) in column.filters"
                      :key="index"
                      v-model="option.data"
                      @input="$panel.changeOption($event, !!option.data, option)"
                      @keyup.enter="$panel.confirmFilter()"
                      @change="clearSelected"
                      placeholder="按回车确认筛选"
                      clearable
              ></el-input>
            </template>
          </vxe-column>
        </template>
      </vxe-table>
    </el-card>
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

    <!--排序对话框-->
    <vxe-modal
            v-model="showSortModal"
            title="排序配置"
            width="800"
            min-width="800"
            height="500"
            min-height="500"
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
      <el-row justify="end">
        <vxe-button status="primary" @click="setSort" class="mt10">设置排序</vxe-button>
      </el-row>
    </vxe-modal>
  </div>
</template>

<script setup name="TaskTotal">
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from 'vuedraggable'
import { getlayout, saveLayoutDept, saveLayoutPersonal } from '@//api/system/layout'
import { getCurrentInstance, nextTick, onMounted, reactive, ref, toRefs } from 'vue'
import { getDept, listDept } from '@//api/system/dept'
import { getTotalList } from '@//api/work/TaskTotal'
import { listSeleUser, deptTreeSelect, getUserProfile } from '@/api/system/user'

const { proxy } = getCurrentInstance()
const tableRef = ref()
const toolbarRef = ref()
const seleuserLi = ref(undefined)
const taskList = ref([])
const loading = ref(true)
const showSearch = ref(true)
const single = ref(true)
const multiple = ref(true)
const user = ref({
  nickName: null,
  userCode: null,
  deptId: null,
  myDept: null,
  myTeam: null,
  postStr: null,
  serviceTime: null
})
// 显隐列相关配置
const showLayoutSet = ref(false)
// 列信息
const columnList = ref([
  {
    label: '姓名',
    prop: 'nick_name',
    width: '180',
    visible: true
  },
  {
    label: '员工号',
    prop: 'user_code',
    width: '180',
    visible: true
  },
  {
    label: 'HR组别',
    prop: 'my_team',
    width: '180',
    visible: true
  },
  {
    label: '单据类型',
    prop: 'document_type_desc',
    width: '180',
    visible: true
  },
  {
    label: '审单数量',
    prop: 'toal',
    width: '180',
    visible: true
  },
  {
    label: '退单数量',
    prop: 'tui',
    width: '180',
    visible: true
  },
  {
    label: '标准单处理量',
    prop: 'suan',
    width: '180',
    visible: true
  }
])

// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    name: '',
    documentTypeDesc:'',
    startDate: '',
    endDate: '',
    deptList: []
  }
})
const { queryParams } = toRefs(data)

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


// 确认过滤事件
function confirmFilterEvent(option) {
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
  console.log('clearSelected 执行前的 deptList:', queryParams.value.deptList);
  // 清空选择框
  tableRef.value.clearCheckboxRow();
  console.log('clearSelected 执行后的 deptList:', queryParams.value.deptList);
}

// 假设在组件中定义一个变量来保存完整的树结构
const fullDeptOptions = ref([]);

const handleCheckChange = (node, checked, ...rest) => {
  if (typeof node === 'object' && node) {
    const valueKey = 'id';
    const nodeValue = node[valueKey];

    const findNodeInTree = (tree, targetId) => {
      for (let i = 0; i < tree.length; i++) {
        const currentNode = tree[i];
        if (currentNode.id === targetId) {
          return currentNode;
        }
        if (currentNode.children && currentNode.children.length > 0) {
          const found = findNodeInTree(currentNode.children, targetId);
          if (found) {
            return found;
          }
        }
      }
      return null;
    };

    const fullNode = findNodeInTree(fullDeptOptions.value, nodeValue);

    if (fullNode) {
      let newDeptList = [...queryParams.value.deptList];
      if (checked) {
        // 确保先添加自身节点
        if (!newDeptList.includes(nodeValue)) {
          newDeptList.push(nodeValue);
        }
        // 再递归添加子节点
        const addNodeAndChildren = (currentNode) => {
          if (currentNode.children && currentNode.children.length > 0) {
            currentNode.children.forEach((child) => {
              const childValue = child[valueKey];
              if (!newDeptList.includes(childValue)) {
                newDeptList.push(childValue);
              }
              addNodeAndChildren(child);
            });
          }
        };
        addNodeAndChildren(fullNode);
      } else {
        // 先移除自身节点
        const index = newDeptList.indexOf(nodeValue);
        if (index > -1) {
          newDeptList.splice(index, 1);
        }
        // 再递归移除子节点
        const removeNodeAndChildren = (currentNode) => {
          if (currentNode.children && currentNode.children.length > 0) {
            currentNode.children.forEach((child) => {
              const childValue = child[valueKey];
              const childIndex = newDeptList.indexOf(childValue);
              if (childIndex > -1) {
                newDeptList.splice(childIndex, 1);
              }
              removeNodeAndChildren(child);
            });
          }
        };
        removeNodeAndChildren(fullNode);
      }
      queryParams.value.deptList = newDeptList;
    }
  } else {
    console.error('接收到的 node 参数不是预期的节点对象:', node);
  }
};
/**
 * 方法
 */
onMounted(() => {
  // 初始化自定义布局
  initLayout()
})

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
function selectAllCheckboxChange(checked) {
  checkedRows.value = checked.records
  single.value = checkedRows.value.length !== 1
  multiple.value = !checkedRows.value.length
}
// 初始化页面布局
function initLayout() {
  getlayout('work_taskTotal').then((res) => {
    // 查询到了用户自定义布局
    if (res.msg !== null && res.msg !== undefined) {
      // 将布局json赋值给checkedColumnList
      const list = JSON.parse(res.msg)
      columnList.value = list
    }
    // 未查询到用户自定义布局，用原始布局即可
    initColumnSort()
  })
}
// 个人级别布局
function personalLayout() {
  saveLayoutPersonal(JSON.stringify(columnList.value), 'work_TaskTotal')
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
      saveLayoutDept(JSON.stringify(columnList.value), 'work_TaskTotal', layout.layoutDeptId)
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
  // 清空表格选择框
  // clearSelected()
  getTotalList(queryParams.value).then((response) => {
    taskList.value = response.data
    loading.value = false
  })
}

// 搜索按钮操作
function handleQuery() {
  console.log('handleQuery 执行前的 deptList:', queryParams.value.deptList);
  queryParams.value.pageNum = 1
  getList()
}
// 重置按钮操作
function resetQuery() {
  queryParams.value.name = []
  queryParams.value.startDate = []
  queryParams.value.endDate = []
  handleQuery()
}
// 导出按钮操作
function handleExport() {
  proxy.download(
    '/work/taskTotal/downTotal',
    {
      ...queryParams.value
    },
    `共享本日报表_${new Date().getTime()}.xlsx`
  )
}

// 查询用户下拉选项
function getUserSelet() {
  listSeleUser().then((response) => {
    seleuserLi.value = response.data
  })
}

// 查询部门下拉树结构
function getDeptTree() {
  deptTreeSelect().then((response) => {
    deptOptions.value = setParentForNodes(response.data);
    // 将 deptOptions 的值赋给 fullDeptOptions
    fullDeptOptions.value = [...deptOptions.value];
    // 打印第一个节点查看 parent 属性是否正确设置
    if (deptOptions.value.length > 0) {
      console.log('First node with parent:', deptOptions.value[0]);
    }
  });
}

// 递归设置每个节点的 parent 属性
function setParentForNodes(nodes, parent = null) {
  nodes.forEach((node) => {
    node.parent = parent;
    if (node.children && node.children.length > 0) {
      setParentForNodes(node.children, node);
    }
  });
  return nodes;
}
// 获取用户信息
function getUser() {
  getUserProfile().then((response) => {
    const { nickName } = response.data // 获取昵称
    const { deptId } = response.data
    user.value = { ...response.data, nickName, deptId }
    loading.value = false
    queryParams.value.name = response.data.nickName
    queryParams.value.deptList.push(response.data.deptId)
    getList()
  })
}

/** 获取当前日期 YYYY-MM-DD 格式 */
function getCurDate() {
  // 填写时间默认值为当前时间
  const currentDate = new Date().toISOString().slice(0, 10)
  loading.value = false
  queryParams.value.startDate = currentDate
  queryParams.value.endDate = currentDate
}

getUser()
getDeptTree()
getCurDate()
getUserSelet()
</script>

<style lang="scss" scoped>
.common-card {
  margin-bottom: 20px;
  border: 0px;
  border-radius: 10px;
  padding: 10px;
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
</style>
