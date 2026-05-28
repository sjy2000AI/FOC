<template>
  <div class="app-container">
    <el-card class="common-card">
      <!-- 查询表单 -->
      <vxe-form
        :data="queryParams"
        v-show="showSearch"
        title-align="right"
        title-width="100"
        @submit="handleQuery"
        @reset="resetQuery"
      >
        <vxe-form-item title="计划完成时间" field="trainDate" :item-render="{}">
          <el-date-picker
            v-model="daterangeDatetime"
            value-format="YYYY-MM-DD"
            type="daterange"
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 210px"
          ></el-date-picker>
        </vxe-form-item>
        <vxe-form-item title="单据类型" field="documentType" :span="6" :item-render="{}">
          <template #default="{ data }">
            <vxe-select
              v-model="data.documentType"
              placeholder="请选择"
              filterable
              transfer
              clearable
            >
              <vxe-option
                v-for="(item, index) in mDataList"
                :key="index"
                :label="item.documentTypeDesc + '  ' + item.documentTypeCode"
                :value="item.documentTypeCode"
              >
                <el-row>
                  <el-col :span="16">
                    <span style="font-size: 13px">{{ item.documentTypeDesc }}</span></el-col
                  >
                  <el-col :span="8"
                    ><span style="color: var(--el-text-color-secondary); font-size: 13px">{{
                      item.documentTypeCode
                    }}</span></el-col
                  >
                </el-row>
              </vxe-option>
            </vxe-select>
          </template>
        </vxe-form-item>
        <vxe-form-item title="状态" field="state" :item-render="{}">
          <template #default="{ data }">
            <vxe-select v-model="data.state" placeholder="请选择" clearable style="width: 210px">
              <vxe-option
                v-for="dict in train_offline_status"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </vxe-select>
          </template>
        </vxe-form-item>
        <!-- 关键词搜索：主题+子标题+讲师 -->
        <vxe-form-item title="关键词" field="keyword" :item-render="{}">
          <template #default="{ data }">
            <el-input
              v-model="queryParams.keyword"
              placeholder="搜索问题描述、瑕疵小类"
              clearable
              @keyup.enter="handleQuery"
            />
          </template>
        </vxe-form-item>
        <vxe-form-item>
          <template #default>
            <vxe-button type="submit" status="primary" style="margin-left: 25px">搜索</vxe-button>
            <vxe-button type="reset">重置</vxe-button>
          </template>
        </vxe-form-item>
      </vxe-form>

      <!-- 工具栏 -->
      <vxe-toolbar ref="toolbarRef">
        <template #buttons>
          <el-row :gutter="10" class="mb8">
            <el-col :span="1.5">
              <!-- 关键修改：新建按钮改为路由跳转 -->
              <el-button
                type="primary"
                plain
                icon="Plus"
                @click="goToReleasePage"
                v-hasPermi="['train:Offlinerelease:add']"
                >新建通知</el-button
              >
            </el-col>
            <!--            <el-col :span="1.5">-->
            <!--              <el-button-->
            <!--                color="#7B68EE"-->
            <!--                plain-->
            <!--                icon="BottomLeft"-->
            <!--                :disabled="single"-->
            <!--                @click="openSends"-->
            <!--              >发布培训</el-button>-->
            <!--            </el-col>-->
          </el-row>
        </template>
        <!-- 工具栏其他内容保持不变 -->
        <template #tools>
          <!--导入-->
          <el-tooltip effect="dark" :content="'导入'" placement="top">
            <vxe-button class="tool-item" circle icon="vxe-icon-upload" @click="handleImport" />
          </el-tooltip>
          <!--导出-->
          <el-tooltip effect="dark" :content="'导出'" placement="top">
            <vxe-button
              class="tool-item"
              circle
              icon="vxe-icon-download"
              @click="handleExport"
              v-hasPermi="['train:Offlinerelease:export']"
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
          <el-tooltip effect="dark" :content="'排序配置'" placement="top">
            <vxe-button class="tool-item" circle icon="vxe-icon-sort" @click="onClickSort" />
          </el-tooltip>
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
                    icon="vxe-icon-custom-column"
                    style="float: right"
                  ></vxe-button>
                </template>
              </el-popover>
            </span>
          </el-tooltip>
        </template>
      </vxe-toolbar>

      <!-- 表格部分 -->
      <vxe-table
        border
        round
        height="600"
        ref="tableRef"
        align="center"
        :loading="loading"
        :data="OfflinereleaseList"
        :column-config="{ resizable: true, isHover: true }"
        @selection-change="handleSelectionChange"
        :row-config="{ isHover: true }"
        :scroll-y="{ enabled: true }"
        @checkbox-change="checkboxChange"
        @checkbox-all="selectAllCheckboxChange"
        @sort-change="sortChange"
        :seq-config="{ startIndex: rowIndex }"
      >
        <vxe-column type="checkbox" width="50"></vxe-column>
        <vxe-column type="seq" width="50"></vxe-column>

        <template v-for="column of columnList">
          <vxe-column
            v-if="column.prop === 'trainId'"
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            align="center"
          >
            <template #filter="{ column }">
              <vxe-input
                type="text"
                v-for="(option, index) in column.filters"
                v-model="option.data"
                @change="confirmFilterEvent(option)"
                placeholder="请输入"
                clearable
              ></vxe-input>
            </template>
            <template #default="{ row }">
              <span class="train-id-link" @click="goToEditPage(row)">{{ row.trainId }}</span>
            </template>
          </vxe-column>

          <vxe-column
            v-else-if="column.prop === 'isQualityAccident'"
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            align="center"
          >
            <template #default="{ row }">
              <span :style="row.isQualityAccident ? 'color:green' : 'color:red'">
                {{ row.isQualityAccident ? '是' : '否' }}
              </span>
            </template>
          </vxe-column>

          <vxe-column
            v-else-if="column.prop === 'nature'"
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            align="center"
          >
            <template #default="{ row }">
              <dict-tag :options="train_nature" :value="row.nature" />
            </template>
          </vxe-column>

          <vxe-column
            v-else-if="column.prop === 'trainDate'"
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :key="column.datetime"
            :visible="column.visible"
            align="center"
            sortable
          >
            <template #default="{ row }">
              <span>{{ parseTime(row.trainDate, '{y}-{m}-{d}') }}</span>
            </template>
          </vxe-column>

          <vxe-column
            v-else-if="column.prop === 'object'"
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            align="center"
          >
            <template #default="{ row }">
              <dict-tag :options="train_object" :value="row.object" />
            </template>
          </vxe-column>

          <vxe-column
            v-else-if="column.prop === 'state'"
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            align="center"
          >
            <template #default="{ row }">
              <dict-tag :options="train_offline_status" :value="row.state" />
            </template>
          </vxe-column>

          <vxe-column
            v-else-if="column.prop === 'trainLevel'"
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            align="center"
          >
            <template #default="{ row }">
              <dict-tag :options="train_level" :value="row.trainLevel" />
            </template>
          </vxe-column>

          <vxe-column
            v-else-if="column.prop === 'testForm'"
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            align="center"
          >
            <template #default="{ row }">
              <dict-tag :options="train_test_form" :value="row.testForm" />
            </template>
          </vxe-column>

          <vxe-column
            v-else
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            align="center"
          >
            <template #filter="{ column }">
              <vxe-input
                type="text"
                v-for="(option, index) in column.filters"
                v-model="option.data"
                @change="confirmFilterEvent(option)"
                placeholder="请输入"
                clearable
              ></vxe-input>
            </template>
          </vxe-column>
        </template>

        <!-- ====================== 【新增：操作列】 ====================== -->
        <vxe-column title="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <!-- 0/1/2 → 编辑 -->
            <el-button
              v-if="['0', '1', '2'].includes(row.state)"
              type="text"
              icon="Edit"
              @click="goToEditPage(row)"
              >编辑</el-button
            >

            <!-- 3 → 变更 + 终止 -->
            <template v-else-if="row.state === '3'">
              <el-button type="text" icon="Edit" @click="goToEditPage(row)">变更</el-button>
              <el-button type="text" icon="Close" style="color: #f56c6c" @click="handleStop(row)"
                >终止</el-button
              >
            </template>

            <!-- 4 → 详情 -->
            <el-button
              v-else-if="row.state === '4'"
              type="text"
              icon="View"
              @click="goToDetailPage(row)"
              >详情</el-button
            >

            <!-- 5 → 不可操作 -->
            <span v-else-if="row.state === '5'" style="color: #999">不可操作</span>
          </template>
        </vxe-column>
      </vxe-table>

      <vxe-pager
        background
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        @page-change="getList"
        :page-sizes="[20, 50, 100, 500, 1000, 5000, 10000]"
        :layouts="[
          'Home',
          'PrevJump',
          'PrevPage',
          'JumpNumber',
          'NextPage',
          'NextJump',
          'End',
          'Sizes',
          'FullJump',
          'Total'
        ]"
      >
      </vxe-pager>
    </el-card>

    <el-dialog v-model="dialogLabel" title="培训标签选择" width="620px">
      <el-form :model="query2Params" ref="queryRef2" :inline="true">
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
          <el-button type="primary" @click="labelSubmit">发送</el-button>
          <el-button @click="labelCanle">退出</el-button>
        </span>
      </template>
    </el-dialog>

    <vxe-modal
      v-model="upload.open"
      :title="upload.title"
      width="880"
      height="300"
      destroy-on-close
    >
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
        <el-icon class="el-icon--upload">
          <upload-filled />
        </el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip text-center">
            <span>仅允许导入xls、xlsx格式文件。</span>
            <el-link
              type="primary"
              :underline="false"
              style="font-size: 12px; vertical-align: baseline"
              @click="importTemplate"
              >下载模板
            </el-link>
          </div>
        </template>
      </el-upload>
      <el-row justify="end">
        <vxe-button status="primary" @click="submitFileForm">确 定</vxe-button>
        <vxe-button @click="upload.open = false">取 消</vxe-button>
      </el-row>
    </vxe-modal>
  </div>
</template>

<script setup name="Offlinerelease">
import { useRouter } from 'vue-router'
import {
  listOfflinerelease,
  getOfflinerelease,
  delOfflinerelease,
  sendAddr,
  stopOfflinerelease,
  updateDataList
} from '@/api/train/Offlinerelease'
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from 'vuedraggable'
import { getlayout, saveLayoutDept, saveLayoutPersonal } from '@//api/system/layout'
import { getCurrentInstance, nextTick, onMounted, reactive, ref, toRefs } from 'vue'
import { getDept, listDept } from '@//api/system/dept'
import { listLabel } from '@//api/train/TrainUser'
import { getToken } from '@//utils/auth'
import useUserStore from '@//store/modules/user'
import { listAllWorkDocumenMdata } from '@//api/work/WorkDocumenMdata'

const router = useRouter()
const dialogLabel = ref(false)
const multipleTableRef = ref()
const { proxy } = getCurrentInstance()
const tableRef = ref()
const toolbarRef = ref()

const {
  train_state,
  train_level,
  train_object,
  train_test_form,
  train_nature,
  train_offline_status
} = proxy.useDict(
  'train_state',
  'train_level',
  'train_object',
  'train_test_form',
  'train_nature',
  'train_offline_status'
)

const OfflinereleaseList = ref([])
const loading = ref(true)
const showSearch = ref(false)
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const loading1 = ref(true)
const total2 = ref(0)
const labelNames = ref([])
const tableLabel = ref([])
const ids = ref([])
const ids1 = ref([])
const names = ref([])
const single1 = ref(true)
const multiple1 = ref(true)
const rowIndex = ref(0)
const daterangeDatetime = ref([])
const mDataList = ref()

const columnList = ref([
  { label: '循环来源', prop: 'loopSource', width: '200', visible: true },
  { label: '计划完成时间', prop: 'estFinishDate', width: '200', visible: true },
  { label: '培训通知单号', prop: 'trainId', width: '200', visible: true },
  { label: '瑕疵单据号', prop: 'processNumber', width: '200', visible: true },
  { label: '业务风险等级', prop: 'documentRisk', width: '200', visible: true },
  { label: '单据类型', prop: 'documentType', width: '200', visible: true },
  { label: '费用小类', prop: 'costClass', width: '200', visible: true },
  { label: '问题描述', prop: 'issueDesc', width: '200', visible: true },
  { label: '校验点', prop: 'checkPoint', width: '200', visible: true },
  { label: '瑕疵大类', prop: 'loopIssueMajorType', width: '200', visible: true },
  { label: '瑕疵中类', prop: 'loopIssueMidType', width: '200', visible: true },
  { label: '瑕疵小类', prop: 'loopIssueMinorType', width: '200', visible: true },
  { label: '质量事故', prop: 'isQualityAccident', width: '200', visible: true },
  { label: '状态', prop: 'state', width: '200', visible: true }
])

const upload = reactive({
  open: false,
  title: '',
  isUploading: false,
  updateSupport: 0,
  headers: { Authorization: `Bearer ${getToken()}` },
  url: `${import.meta.env.VITE_APP_BASE_API}/train/Offlinerelease/importData`
})

const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    trainDate: null,
    keyword: null,
    subject: null,
    lecturer: null,
    trainCompany: null,
    trainDept: null,
    trainGroup: null,
    trainDateSort: 'desc',
    state: null
  },
  query2Params: {
    pageNum: 1,
    pageSize: 5,
    trainLabel: undefined
  }
})
const { queryParams, query2Params } = toRefs(data)

// ====================== 跳转方法 ======================
const goToReleasePage = () => {
  // ReleaseForm.vue 内 editable 取值：route.query.editable === 'true'
  // 新建时必须显式带 editable，否则页面默认不可编辑
  router.push({
    path: '/train/offlinerelease/ReleaseForm',
    query: { editable: 'true' }
  })
}

const goToEditPage = (row) => {
  if (!row || !row.id) {
    proxy.$modal.message({ content: 'ID不存在', status: 'warning' })
    return
  }
  const isEditable =
    row.state === '0' || row.state === '1' || row.state === '2' || row.state === '3'
  router.push({
    path: '/train/offlinerelease/ReleaseForm',
    query: { id: row.id, trainId: row.trainId, editable: isEditable ? 'true' : 'false' }
  })
}

// 详情
const goToDetailPage = (row) => {
  router.push({
    path: '/train/offlinerelease/ReleaseForm',
    query: { id: row.id, trainId: row.trainId, editable: 'false' }
  })
}

// ====================== 【新增：终止逻辑】 ======================
const handleStop = (row) => {
  proxy.$modal.confirm('确定要**终止**该培训单吗？').then(() => {
    // 调用后端终止接口
    stopOfflinerelease(row.id).then(() => {
      proxy.$modal.message({ content: '终止成功', status: 'success' })
      getList() // 刷新列表
    })
  })
}

// ====================== 以下是你原有方法，完全不变 ======================
onMounted(() => {
  initLayout()
  getList()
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
  ids.value = checkedRows.value.map((item) => item.id)
  single.value = checkedRows.value.length !== 1
  multiple.value = !checkedRows.value.length
}
function selectAllCheckboxChange(checked) {
  checkedRows.value = checked.records
  ids.value = checkedRows.value.map((item) => item.id)
  single.value = checkedRows.value.length !== 1
  multiple.value = !checkedRows.value.length
}

function initLayout() {
  getlayout('train_Offlinerelease').then((res) => {
    if (res.msg) {
      const list = JSON.parse(res.msg)
      columnList.value = list
    }
    initColumnSort()
  })
}
function personalLayout() {
  saveLayoutPersonal(JSON.stringify(columnList.value), 'train_Offlinerelease').then((res) => {
    VXETable.modal.message({ content: '保存成功', status: 'success' })
  })
}
const handleLayoutSet = () => {
  showLayoutSet.value = true
}
const getEend = () => {}
const filterOptions = ref([{ data: '' }])
const confirmFilterEvent = (option) => {
  tableRef.value.updateData()
}
const onClickSort = () => {
  showSortModal.value = true
}
const initColumnSort = () => {}

function getList() {
  updateDataList().then(() => {
    loading.value = true
    if (daterangeDatetime.value) {
      queryParams.value.beginDatetime = daterangeDatetime.value[0]
      queryParams.value.endDatetime = daterangeDatetime.value[1]
    }
    listOfflinerelease(queryParams.value).then((res) => {
      OfflinereleaseList.value = res.rows
      total.value = res.total
      loading.value = false
      rowIndex.value = (queryParams.value.pageNum - 1) * queryParams.value.pageSize
    })
  })
}
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}
function resetQuery() {
  daterangeDatetime.value = []
  queryParams.value.keyword = null
  handleQuery()
}
function handleDelete(row) {
  const ids = row.id || checkedRows.value.map((item) => item.id)
  proxy.$modal.confirm('确认删除？').then(() => {
    delOfflinerelease(ids).then(() => {
      getList()
      proxy.$modal.success('删除成功')
    })
  })
}
function handleExport() {
  proxy.download('train/Offlinerelease/export', { ...queryParams.value }, `培训_${Date.now()}.xlsx`)
}
function onOpenDetail(row) {
  router.push({ path: '/train/offlinerelease/release', query: { id: row.id } })
}
function handleImport() {
  upload.open = true
}
function importTemplate() {
  proxy.download('train/Offlinerelease/importTemplate', {}, `模板_${Date.now()}.xlsx`)
}
const handleFileUploadProgress = () => {
  upload.isUploading = true
}
const handleFileSuccess = (response) => {
  upload.open = false
  proxy.$alert(response.msg, '导入结果')
  getList()
}
function submitFileForm() {
  proxy.$refs.uploadRef.submit()
}

function openSends() {
  dialogLabel.value = true
  listLabels()
}
const listLabels = () => {
  loading1.value = true
  listLabel(query2Params.value).then((r) => {
    tableLabel.value = r.rows
    total2.value = r.total
    loading1.value = false
  })
}
function resetQuery2() {
  proxy.resetForm('queryRef2')
  handleQuery2()
}
function handleQuery2() {
  query2Params.value.pageNum = 1
  listLabels()
}
function handleSelectionChangeLabel(selection) {
  labelNames.value = selection.map((i) => i.trainLabel)
  ids1.value = selection.map((i) => i.id)
}
const labelSubmit = () => {
  sendAddr({ ids: ids.value, names: labelNames.value }).then(() => {
    proxy.$modal.success('成功')
    dialogLabel.value = false
    getList()
  })
}
const labelCanle = () => {
  dialogLabel.value = false
}
function getLabelRowKey(row) {
  return row.id
}

function handleSelectionChange(selection) {
  ids.value = selection.map((i) => i.id)
}
function sortChange({ field, order }) {
  queryParams.value.trainDateSort = ''
  if (field === 'trainDate') {
    queryParams.value.trainDateSort = order
  }
  getList()
}

initMDataList()
function initMDataList() {
  listAllWorkDocumenMdata().then((res) => {
    mDataList.value = res.data
  })
}
</script>

<style lang="scss" scoped>
.common-card {
  margin-bottom: 20px;
  border: 0;
  border-radius: 10px;
  padding: 10px;
}
.tool-item {
  margin-left: 12px;
}
.checkbox_overflow {
  max-height: 200px;
  overflow-y: auto;
  .checkbox_item {
    margin-left: 10px;
  }
}
.item {
  height: 23px;
  cursor: move;
}
.train-id-link {
  color: #409eff;
  cursor: pointer;
  &:hover {
    text-decoration: underline;
  }
}
</style>
<style>
.el-upload-dragger {
  width: 850px;
  height: 150px;
}
</style>
