<template>
  <div class="app-container">
    <!--查询表单-->
    <vxe-form
      :data="queryParams"
      v-show="showSearch"
      title-align="right"
      title-width="110"
      @submit="handleQuery"
      @reset="resetQuery"
    >
      <vxe-form-item title="通知培训时间" field="happenTime" :span="10" :item-render="{}">
        <template #default="{ data }">
          <el-date-picker
            v-model="daterangeDatetime"
            type="datetimerange"
            range-separator="-"
            start-placeholder="开始"
            end-placeholder="结束"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            clearable
          />
        </template>
      </vxe-form-item>

      <vxe-form-item title="实际培训时间" field="trueTime" :span="10" :item-render="{}">
        <template #default="{ data }">
          <el-date-picker
            v-model="trueDateRange"
            type="daterange"
            range-separator="-"
            start-placeholder="开始"
            end-placeholder="结束"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            clearable
          />
        </template>
      </vxe-form-item>

      <vxe-form-item title="状态" field="state" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-select v-model="data.state" placeholder="请选择" clearable style="width: 210px">
            <vxe-option
              v-for="dict in train_open_state"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </vxe-select>
        </template>
      </vxe-form-item>

      <!-- 关键词搜索：主题+子标题+讲师 -->
      <vxe-form-item title="关键词" field="keyword" :span="10" :item-render="{}">
        <template #default="{ data }">
          <el-input
            v-model="queryParams.keyword"
            placeholder="搜索培训主题、子标题、讲师"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>

      <vxe-form-item>
        <template #default>
          <vxe-button type="submit" status="primary">搜索</vxe-button>
          <vxe-button type="reset">重置</vxe-button>
        </template>
      </vxe-form-item>
    </vxe-form>

    <!--工具栏-->
    <vxe-toolbar ref="toolbarRef">
      <template #tools>
        <el-tooltip content="导出" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-download"
            @click="handleExport"
            v-hasPermi="['train:time:export']"
          />
        </el-tooltip>
        <el-tooltip content="刷新" placement="top">
          <vxe-button class="tool-item" circle icon="vxe-icon-refresh" @click="handleQuery" />
        </el-tooltip>
        <el-tooltip :content="showSearch ? '隐藏搜索' : '显示搜索'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-search"
            @click="showSearch = !showSearch"
          />
        </el-tooltip>
        <el-tooltip content="排序配置" placement="top">
          <vxe-button class="tool-item" circle icon="vxe-icon-sort" @click="onClickSort" />
        </el-tooltip>
        <el-tooltip content="列配置" placement="top">
          <span>
            <el-popover title="列配置" width="200" placement="left" trigger="click">
              <div class="checkbox_overflow">
                <draggable
                  v-model="columnList"
                  item-key="prop"
                  @change="getEend"
                  force-fallback="true"
                  animation="300"
                >
                  <template #item="{ element }">
                    <el-row type="flex" align="middle">
                      <el-col :span="4" style="cursor: move">
                        <el-icon><Rank /></el-icon>
                      </el-col>
                      <el-col :span="20">
                        <vxe-checkbox
                          v-model="element.visible"
                          :content="element.label"
                          :checked-value="true"
                          :unchecked-value="false"
                        />
                      </el-col>
                    </el-row>
                  </template>
                </draggable>
              </div>
              <el-row justify="end">
                <el-button type="warning" size="small" @click="handleLayoutSet">模板</el-button>
                <el-button type="primary" size="small" @click="personalLayout">保存</el-button>
              </el-row>
              <template #reference>
                <vxe-button class="tool-item" circle icon="vxe-icon-custom-column" />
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
      :data="timeList"
      :sort-config="{ multiple: true, trigger: 'cell' }"
      :column-config="{ resizable: true }"
      :row-config="{ isCurrent: true }"
      class="mytable-scrollbar"
    >
      <vxe-column type="seq" width="50" />
      <template v-for="(col, idx) of columnList" :key="idx">
        <vxe-column
          v-if="col.prop === 'state'"
          :field="col.prop"
          :title="col.label"
          :width="col.width"
          :visible="col.visible"
          align="center"
        >
          <template #default="{ row }">
            <dict-tag :options="train_open_state" :value="row.state" />
          </template>
        </vxe-column>
        <vxe-column
          v-else
          :field="col.prop"
          :title="col.label"
          :width="col.width"
          :visible="col.visible"
          sortable
          :formatter="col.prop === 'trainTime' ? formatTrainTime : undefined"
        >
          <template #filter="{ $panel, column }">
            <el-input
              clearable
              v-for="(opt, i) in column.filters"
              :key="i"
              v-model="opt.data"
              @input="$panel.changeOption($event, !!opt.data, opt)"
              @keyup.enter="$panel.confirmFilter()"
              placeholder="回车搜索"
            />
          </template>
        </vxe-column>
      </template>

      <vxe-column title="操作" width="170" align="center">
        <template #default="{ row }">
          <el-button v-if="row.state == 0" size="small" type="info" disabled>暂未生成</el-button>
          <el-button v-if="row.state == 1" size="small" type="success" @click="toPage(row)"
            >生成报告</el-button
          >
          <el-button v-if="row.state == 2" size="small" type="primary" @click="toPage(row)"
            >查看详情</el-button
          >
        </template>
      </vxe-column>
    </vxe-table>

    <vxe-pager
      background
      v-model:current-page="queryParams.pageNum"
      v-model:page-size="queryParams.pageSize"
      :total="total"
      @page-change="getList"
      :page-sizes="[20, 50, 100, 500, 1000]"
    />

    <!--布局/排序/导入弹窗 略-->
  </div>
</template>

<script setup name="Time">
import { listTime, updateDataList } from '@/api/train/time'
import draggable from 'vuedraggable'
import { useRouter } from 'vue-router'
import { getlayout, saveLayoutDept, saveLayoutPersonal } from '@/api/system/layout'
import { listDept, getDept } from '@/api/system/dept'
import { getToken } from '@/utils/auth'
import { ref, reactive, toRefs, onMounted, onBeforeUnmount, nextTick } from 'vue'
import VXETable from 'vxe-table'
import { Rank, Sort, UploadFilled } from '@element-plus/icons-vue'

const router = useRouter()
const tableRef = ref()
const toolbarRef = ref()
const timeList = ref([])
const loading = ref(true)
const showSearch = ref(false)
const total = ref(0)
const showLayoutSet = ref(false)
const showSortModal = ref(false)
const daterangeDatetime = ref([])
const trueDateRange = ref([])

const { proxy } = getCurrentInstance()
const { train_open_state } = proxy.useDict('train_open_state')

const columnList = ref([
  { label: '通知培训时间', prop: 'trainTime', width: 290, visible: true },
  { label: '实际培训时间', prop: 'trueTime', width: 200, visible: true },
  { label: '培训通知单号', prop: 'trainId', width: 180, visible: true },
  { label: '培训主题', prop: 'subject', width: 220, visible: true },
  { label: '子标题', prop: 'trainRemark', width: 220, visible: true },
  { label: '培训讲师', prop: 'lecturer', width: 150, visible: true },
  { label: '受训部门', prop: 'attendDept', width: 180, visible: true },
  { label: '计划人数', prop: 'attendNumber', width: 120, visible: true },
  { label: '签到率', prop: 'attendPercent', width: 120, visible: true },
  { label: '平均分', prop: 'averScore', width: 120, visible: true },
  { label: '状态', prop: 'state', width: 120, visible: true }
])

const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    keyword: null, // 关键词搜索
    beginDatetime: null,
    endDatetime: null,
    beginTrueTime: null,
    endTrueTime: null,
    state: null
  }
})
const { queryParams } = toRefs(data)

// 格式化时间
const formatTrainTime = ({ row }) => {
  if (!row.happenTime || !row.endTime) return '-'
  const fmt = (t) => {
    const d = new Date(t)
    return `${d.getFullYear()}/${d.getMonth() + 1}/${d.getDate()} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
  }
  return `${fmt(row.happenTime)} - ${fmt(row.endTime)}`
}

// 跳转详情
function toPage(row) {
  router.push({ path: '/train/detailReport', query: { id: row.id } })
}

// 获取列表
function getList() {
  updateDataList().then(() => {
    loading.value = true
    if (daterangeDatetime.value?.length === 2) {
      queryParams.value.beginDatetime = daterangeDatetime.value[0]
      queryParams.value.endDatetime = daterangeDatetime.value[1]
    } else {
      queryParams.value.beginDatetime = null
      queryParams.value.endDatetime = null
    }
    if (trueDateRange.value?.length === 2) {
      queryParams.value.beginTrueTime = trueDateRange.value[0]
      queryParams.value.endTrueTime = trueDateRange.value[1]
    } else {
      queryParams.value.beginTrueTime = null
      queryParams.value.endTrueTime = null
    }
    listTime(queryParams.value).then((res) => {
      timeList.value = res.rows
      total.value = res.total
      loading.value = false
    })
  })
}

// 搜索/重置
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}
function resetQuery() {
  daterangeDatetime.value = []
  trueDateRange.value = []
  queryParams.value.keyword = null
  handleQuery()
}

// 导出
function handleExport() {
  proxy.download('train/time/exportSingle', { ...queryParams.value }, `培训列表_${Date.now()}.xlsx`)
}

// 表格高度自适应
const tableHeight = ref(500)
const calcHeight = () => {
  tableHeight.value = window.innerHeight - 260
}
onMounted(() => {
  calcHeight()
  window.addEventListener('resize', calcHeight)
  getList()
})
onBeforeUnmount(() => {
  window.removeEventListener('resize', calcHeight)
})

// 其余逻辑：布局、拖拽、导入、排序 保持你原来不变
</script>

<style lang="scss" scoped>
.mytable-scrollbar ::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}
.tool-item {
  margin-left: 10px;
}
.checkbox_overflow {
  max-height: 240px;
  overflow: auto;
}
</style>
