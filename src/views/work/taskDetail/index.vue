<template>
  <div class="app-container" @touchmove.prevent>
    <el-card class="common-card">
      <div class="table-toolbar">
        <!-- 左侧 导出 -->
        <el-tooltip effect="dark" content="导出" placement="top">
          <vxe-button
            circle
            icon="vxe-icon-download"
            @click="handleExport"
            v-hasPermi="['work:task:down']"
          />
        </el-tooltip>

        <!-- 右侧 刷新 -->
        <el-tooltip effect="dark" content="刷新" placement="top">
          <vxe-button circle icon="vxe-icon-refresh" @click="handleQuery" />
        </el-tooltip>
      </div>
      <!--表格-->
      <vxe-table
        border
        round
        :height="height"
        ref="tableRef"
        align="center"
        stripe
        :loading="loading"
        :merge-cells="mergeCells"
        :data="showData"
        :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
        :column-config="{ resizable: true }"
        :row-config="{ isCurrent: true, height: 'auto' }"
        :scroll-y="{ enabled: true }"
        @checkbox-change="checkboxChange"
        @checkbox-all="selectAllCheckboxChange"
      >
        <vxe-column field="document_team" title="组别名称" align="left">
          <template #default="{ row }">
            <span
              v-if="row.isDept"
              class="dept-header"
              @click="toggleDept(row.document_dept)"
              style="cursor: pointer"
            >
              <span style="margin-right: 8px">{{
                collapsedDepts.has(row.document_dept) ? '▶' : '▼'
              }}</span>
              {{ row.document_dept }}
            </span>
            <span v-else>{{ row.document_team }}</span>
          </template>
        </vxe-column>
        <vxe-column field="document_type_desc" title="单据类型" align="left"></vxe-column>
        <vxe-column field="current_node" title="单据节点" align="left"></vxe-column>

        <vxe-colgroup title="任务池">
          <vxe-column field="tone" title="一天" align="right">
            <template #default="{ row }">
              <router-link
                :to="`/work/taskpool/taskfrom/index/${row.document_dept}/${row.document_type_desc}/${row.current_node}/1/t/${row.document_team}`"
                class="link-type"
              >
                <span>{{ row.tone }}</span>
              </router-link>
            </template>
          </vxe-column>
          <vxe-column field="ttwo" title="二天" align="right">
            <template #default="{ row }">
              <router-link
                :to="`/work/taskpool/taskfrom/index/${row.document_dept}/${row.document_type_desc}/${row.current_node}/2/t/${row.document_team}`"
                class="link-type"
              >
                <span>{{ row.ttwo }}</span>
              </router-link>
            </template>
          </vxe-column>
          <vxe-column field="tthress" title="三天(含以上)" align="right">
            <template #default="{ row }">
              <router-link
                :to="`/work/taskpool/taskfrom/index/${row.document_dept}/${row.document_type_desc}/${row.current_node}/3/t/${row.document_team}`"
                class="link-type"
              >
                <span>{{ row.tthress }}</span>
              </router-link>
            </template>
          </vxe-column>
          <vxe-column field="ttoal" title="合计" align="right">
            <template #default="{ row }">
              <router-link
                :to="`/work/taskpool/taskfrom/index/${row.document_dept}/${row.document_type_desc}/${row.current_node}/7/t/${row.document_team}`"
                class="link-type"
              >
                <span>{{ row.ttoal }}</span>
              </router-link>
            </template>
          </vxe-column>
        </vxe-colgroup>
        <vxe-colgroup title="待办">
          <vxe-column field="pone" title="一天" align="right">
            <template #default="{ row }">
              <router-link
                :to="`/work/taskpool/taskfrom/index/${row.document_dept}/${row.document_type_desc}/${row.current_node}/8/p/${row.document_team}`"
                class="link-type"
              >
                <span>{{ row.pone }}</span>
              </router-link>
            </template>
          </vxe-column>
          <vxe-column field="ptwo" title="二天" align="right">
            <template #default="{ row }">
              <router-link
                :to="`/work/taskpool/taskfrom/index/${row.document_dept}/${row.document_type_desc}/${row.current_node}/9/p/${row.document_team}`"
                class="link-type"
              >
                <span>{{ row.ptwo }}</span>
              </router-link>
            </template>
          </vxe-column>
          <vxe-column field="pthree" title="两天以上" align="right">
            <template #default="{ row }">
              <router-link
                :to="`/work/taskpool/taskfrom/index/${row.document_dept}/${row.document_type_desc}/${row.current_node}/10/p/${row.document_team}`"
                class="link-type"
              >
                <span>{{ row.pthree }}</span>
              </router-link>
            </template>
          </vxe-column>
          <vxe-column field="ptoal" title="合计" align="right">
            <template #default="{ row }">
              <router-link
                :to="`/work/taskpool/taskfrom/index/${row.document_dept}/${row.document_type_desc}/${row.current_node}/11/p/${row.document_team}`"
                class="link-type"
              >
                <span>{{ row.ptoal }}</span>
              </router-link>
            </template>
          </vxe-column>
        </vxe-colgroup>
      </vxe-table>
    </el-card>
  </div>
</template>

<script setup name="Certificate">
import { getTaskList } from '@/api/work/taskDetail'
import { getlayout } from '@//api/system/layout'
import {
  getCurrentInstance,
  nextTick,
  onMounted,
  reactive,
  ref,
  toRefs,
  onBeforeUnmount
} from 'vue'

const { proxy } = getCurrentInstance()
const tableRef = ref()
const toolbarRef = ref()
const taskList = ref([])
const showData = ref([])
const mergeCells = ref([])
const loading = ref(true)
const single = ref(true)
const multiple = ref(true)
const height = ref(800)

const collapsedDepts = ref(new Set())

const updateTableHeight = () => {
  height.value = window.innerHeight * 0.8 - 40
}

const columnList = ref([
  { label: '组别名称', prop: 'document_team', width: '150', visible: true },
  { label: '单据类型', prop: 'document_type_desc', width: '180', visible: true },
  { label: '单据节点', prop: 'current_node', width: '180', visible: true },
  { label: '一天', prop: 'tone', width: '180', visible: true },
  { label: '二天', prop: 'ttwo', width: '180', visible: true },
  { label: '三天', prop: 'tthress', width: '200', visible: true },
  { label: '三天以上', prop: 'tfour', width: '200', visible: true },
  { label: '合计', prop: 'ttoal', width: '200', visible: true },
  { label: '一天', prop: 'pone', width: '200', visible: true },
  { label: '二天', prop: 'ptwo', width: '200', visible: true },
  { label: '两天以上', prop: 'pthree', width: '200', visible: true },
  { label: '合计', prop: 'ptoal', width: '200', visible: true }
])

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    userName: null,
    certificateName: null,
    certificateLevel: null,
    postType: null,
    examDate: null,
    isPassed: null
  }
})
const { queryParams } = toRefs(data)

onMounted(() => {
  updateTableHeight()
  window.addEventListener('resize', updateTableHeight)
  initLayout()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', updateTableHeight)
})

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
  single.value = checkedRows.value.length !== 1
  multiple.value = !checkedRows.value.length
}
function selectAllCheckboxChange(checked) {
  checkedRows.value = checked.records
  single.value = checkedRows.value.length !== 1
  multiple.value = !checkedRows.value.length
}

function initLayout() {
  getlayout('train_certificate').then((res) => {
    if (res.msg) {
      const list = JSON.parse(res.msg)
      columnList.value.forEach((item) => {
        if (!list.some((i) => i.prop === item.prop)) list.push(item)
      })
      columnList.value = list
    }
    initColumnSort()
  })
}

const columnSortList = ref([])
function initColumnSort() {
  columnSortList.value = []
  columnList.value.forEach((item) => {
    if (item.visible) columnSortList.value.push({ column: item, sort: true })
  })
}

function toggleDept(deptName) {
  if (collapsedDepts.value.has(deptName)) {
    collapsedDepts.value.delete(deptName)
  } else {
    collapsedDepts.value.add(deptName)
  }
  refreshFilterData()
}

function refreshFilterData() {
  const list = taskList.value
  const res = []
  let currentDept = null
  let hide = false

  list.forEach((row) => {
    if (row.isDept) {
      currentDept = row.document_dept
      hide = collapsedDepts.value.has(currentDept)
      res.push(row)
    } else if (!hide) res.push(row)
  })

  showData.value = res
  nextTick(() => calculateMergeCells())
}

function getList() {
  loading.value = true
  getTaskList(queryParams.value).then((response) => {
    const { data } = response
    const departmentMap = {}

    data.forEach((item) => {
      const dk = item.document_dept
      const tk = item.document_team
      const tyk = item.document_type_desc
      const nk = item.current_node

      if (!departmentMap[dk]) departmentMap[dk] = {}
      if (!departmentMap[dk][tk]) departmentMap[dk][tk] = {}
      if (!departmentMap[dk][tk][tyk]) departmentMap[dk][tk][tyk] = {}
      if (!departmentMap[dk][tk][tyk][nk]) {
        departmentMap[dk][tk][tyk][nk] = {
          tone: 0,
          ttwo: 0,
          tthress: 0,
          tfour: 0,
          ttoal: 0,
          pone: 0,
          ptwo: 0,
          pthree: 0,
          ptoal: 0
        }
      }
      const tar = departmentMap[dk][tk][tyk][nk]
      tar.tone += parseFloat(item.tone) || 0
      tar.ttwo += parseFloat(item.ttwo) || 0
      tar.tthress += parseFloat(item.tthress) || 0
      tar.tfour += parseFloat(item.tfour) || 0
      tar.pone += parseFloat(item.pone) || 0
      tar.ptwo += parseFloat(item.ptwo) || 0
      tar.pthree += parseFloat(item.pthree) || 0
    })

    for (const dk in departmentMap) {
      for (const tk in departmentMap[dk]) {
        for (const tyk in departmentMap[dk][tk]) {
          for (const nk in departmentMap[dk][tk][tyk]) {
            const it = departmentMap[dk][tk][tyk][nk]
            it.ttoal = it.tone + it.ttwo + it.tthress + it.tfour
            it.ptoal = it.pone + it.ptwo + it.pthree
          }
        }
      }
    }

    const result = []
    for (const dk in departmentMap) {
      result.push({
        document_dept: dk,
        document_team: '',
        document_type_desc: '',
        current_node: '',
        tone: '',
        ttwo: '',
        tthress: '',
        tfour: '',
        ttoal: '',
        pone: '',
        ptwo: '',
        pthree: '',
        ptoal: '',
        isDept: true
      })
      for (const tk in departmentMap[dk]) {
        for (const tyk in departmentMap[dk][tk]) {
          for (const nk in departmentMap[dk][tk][tyk]) {
            result.push({
              document_dept: dk,
              document_team: tk,
              document_type_desc: tyk,
              current_node: nk,
              ...departmentMap[dk][tk][tyk][nk]
            })
          }
        }
      }
    }

    taskList.value = result
    showData.value = result
    loading.value = false
    calculateMergeCells()
  })
}

const calculateMergeCells = () => {
  const data = showData.value
  const cells = []
  let i = 0
  while (i < data.length) {
    const row = data[i]
    // 1. 只处理真正的部门标题行（isDept=true）
    if (row.isDept) {
      cells.push({ row: i, col: 0, rowspan: 1, colspan: 12 })
      i++
    }
    // 2. 部门小计、公司合计 → 只合并前三列，保留后面的数字
    else if (row.document_team === '部门小计' || row.document_team === '公司合计') {
      cells.push({ row: i, col: 0, rowspan: 1, colspan: 3 })
      i++
    }
    // 3. 正常数据合并
    else {
      let teamEnd = i
      while (
        teamEnd < data.length &&
        data[teamEnd].document_team === row.document_team &&
        !data[teamEnd].isDept
      )
        teamEnd++
      if (teamEnd - i > 1) cells.push({ row: i, col: 0, rowspan: teamEnd - i, colspan: 1 })

      let t = i
      while (t < teamEnd) {
        let typeEnd = t
        while (typeEnd < teamEnd && data[typeEnd].document_type_desc === data[t].document_type_desc)
          typeEnd++
        if (typeEnd - t > 1) cells.push({ row: t, col: 1, rowspan: typeEnd - t, colspan: 1 })

        let n = t
        while (n < typeEnd) {
          let nodeEnd = n
          while (nodeEnd < typeEnd && data[nodeEnd].current_node === data[n].current_node) nodeEnd++
          if (nodeEnd - n > 1) cells.push({ row: n, col: 2, rowspan: nodeEnd - n, colspan: 1 })
          n = nodeEnd
        }
        t = typeEnd
      }
      i = teamEnd
    }
  }
  mergeCells.value = cells
}

function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

function handleExport() {
  proxy.download(
    '/work/task/down',
    { ...queryParams.value },
    `任务池报表_${new Date().getTime()}.xlsx`
  )
}

getList()
</script>

<style lang="scss" scoped>
.common-card {
  margin-bottom: 0px;
  border: 0;
  border-radius: 10px;
  padding: 0 0 4px 0;
  overflow: hidden;
  box-shadow: none;
}

.table-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.dept-header {
  display: block;
  text-align: left;
  font-weight: bold;
  background-color: #f0f0f0;
  padding: 8px 12px;
  color: #606266;
  font-size: 14px;
}

.link-type {
  color: #409eff;
  text-decoration: none;
  &:hover {
    color: #66b1ff;
    text-decoration: underline;
  }
}

.app-container {
  margin-top: -20px;
}

:deep(.vxe-table--header) {
  background-color: #f8f9fa;
}
:deep(.vxe-table--body) {
  font-size: 14px;
}

:deep(.vxe-table--body .vxe-cell) {
  padding-top: 10px !important;
  padding-bottom: 10px !important;
}
:deep(.vxe-table .vxe-table--body-wrapper) {
  overflow-x: auto;
}
</style>
