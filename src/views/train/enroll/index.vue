<template>
  <div class="app-container">
    <el-card class="common-card">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="岗位资质配置" name="certConfig">
          <el-row :gutter="10" class="mb8">
            <el-col :span="1.5">
              <el-button
                type="primary"
                plain
                icon="Plus"
                @click="handleAdd"
                v-hasPermi="['train:enroll:certDeptConfig:add']"
                >新增</el-button
              >
            </el-col>
            <el-col :span="1.5">
              <el-button
                type="danger"
                plain
                icon="Delete"
                :disabled="multiple"
                @click="handleDelete"
                v-hasPermi="['train:enroll:certDeptConfig:remove']"
                >删除</el-button
              >
            </el-col>
            <el-col :span="1.5">
              <el-button
                type="primary"
                plain
                icon="Refresh"
                @click="handleSyncCertName"
                v-hasPermi="['train:enroll:certName:sync']"
                >同步字典</el-button
              >
            </el-col>
            <el-col :span="1.5">
              <el-button type="primary" plain icon="Download" @click="handleExport">导出</el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button type="primary" plain icon="Refresh" @click="handleRefresh">刷新</el-button>
            </el-col>
          </el-row>

          <vxe-table
            border
            round
            height="600"
            ref="tableRef"
            align="center"
            :loading="loading"
            :data="list"
            :column-config="{ resizable: true, isHover: true }"
            :row-config="{ isHover: true }"
            :scroll-y="{ enabled: true }"
            @checkbox-change="checkboxChange"
            @checkbox-all="selectAllCheckboxChange"
            :seq-config="{ startIndex: rowIndex }"
          >
            <vxe-column type="checkbox" width="50"></vxe-column>
            <vxe-column type="seq" width="50"></vxe-column>
            <vxe-column field="certificateValue" title="资质名称" width="200" align="center">
              <template #default="{ row }">
                <dict-tag
                  v-if="canRenderDictTag(row)"
                  :options="certNameDictOptions"
                  :value="row.certificateValue"
                />
                <span v-else-if="row?.certificateLabel">{{ row.certificateLabel }}</span>
                <span v-else>-</span>
              </template>
            </vxe-column>
            <vxe-column field="deptName" title="部门" width="200" align="center" />
            <vxe-column field="teamName" title="组别" width="200" align="center" />
            <vxe-column field="effectiveStart" title="生效日期" width="140" align="center" />
            <vxe-column field="effectiveEnd" title="失效日期" width="140" align="center" />
            <vxe-column field="updateTime" title="最近更新日期" width="160" align="center" />
            <vxe-column field="updateBy" title="更新人员" width="120" align="center" />
            <vxe-column field="status" title="状态" width="120" align="center">
              <template #default="{ row }">
                <el-tag v-if="statusKey(row) === 'not_started'" type="info" effect="plain">
                  未开始
                </el-tag>
                <el-tag v-else-if="statusKey(row) === 'expired'" type="danger" effect="plain">
                  已失效
                </el-tag>
                <el-tag v-else-if="statusKey(row) === 'expiring'" type="warning" effect="plain">
                  即将到期
                </el-tag>
                <el-tag v-else type="success" effect="plain"> 生效中 </el-tag>
              </template>
            </vxe-column>
            <vxe-column title="操作" width="120" align="center" fixed="right">
              <template #default="{ row }">
                <el-button
                  link
                  type="primary"
                  @click="handleEditRow(row)"
                  v-hasPermi="['train:enroll:certDeptConfig:edit']"
                  >编辑</el-button
                >
              </template>
            </vxe-column>
          </vxe-table>

          <vxe-pager
            background
            v-model:current-page="query.pageNum"
            v-model:page-size="query.pageSize"
            :total="total"
            @page-change="getList"
            :page-sizes="[10, 20, 50, 100]"
          />
        </el-tab-pane>

        <el-tab-pane label="考试日期配置" name="examDateConfig">
          <ExamDateConfig />
        </el-tab-pane>

        <el-tab-pane label="报名记录" name="enrollRecord">
          <EnrollRecordTab />
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <vxe-modal v-model="open" :title="title" width="640" height="420" destroy-on-close>
      <template #default>
        <vxe-form :data="form" title-align="right" title-width="120" @submit="submitForm">
          <vxe-form-item field="deptName" title="部门" :item-render="{}">
            <template #default>
              <vxe-input v-model="form.deptName" placeholder="请输入部门" clearable />
            </template>
          </vxe-form-item>

          <vxe-form-item field="teamName" title="组别" :item-render="{}">
            <template #default>
              <vxe-input v-model="form.teamName" placeholder="请输入组别" clearable />
            </template>
          </vxe-form-item>

          <vxe-form-item field="effectiveStart" title="生效日期" :item-render="{}">
            <template #default>
              <vxe-input
                v-model="form.effectiveStart"
                type="date"
                placeholder="日期选择"
                clearable
              />
            </template>
          </vxe-form-item>

          <vxe-form-item field="effectiveEnd" title="失效日期" :item-render="{}">
            <template #default>
              <vxe-input v-model="form.effectiveEnd" type="date" placeholder="日期选择" clearable />
            </template>
          </vxe-form-item>

          <vxe-form-item field="certificateLabel" title="资质名称" :item-render="{}">
            <template #default>
              <vxe-input
                v-model="form.certificateLabel"
                placeholder="可直接输入新资质名称（将按有效期规则同步字典）"
                clearable
              />
            </template>
          </vxe-form-item>

          <vxe-form-item align="center" title-align="left" :span="24">
            <template #default>
              <vxe-button type="submit" status="primary">提交</vxe-button>
              <vxe-button type="reset" @click="open = false">取消</vxe-button>
            </template>
          </vxe-form-item>
        </vxe-form>
      </template>
    </vxe-modal>
  </div>
</template>

<script setup name="TrainEnroll">
import { computed, onMounted, reactive, ref, getCurrentInstance } from 'vue'
import VXETable from 'vxe-table'
import { syncCertName } from '@/api/train/enrollCertName'
import {
  listCertDeptConfig,
  addCertDeptConfig,
  updateCertDeptConfig,
  delCertDeptConfig,
  getCertDeptConfig,
  syncFromDictToConfig
} from '@/api/train/enrollCertDeptConfig'
import EnrollRecordTab from './EnrollRecordTab.vue'
import ExamDateConfig from './ExamDateConfig.vue'

const { proxy } = getCurrentInstance()
// eslint-disable-next-line camelcase
const { train_certificate_name } = proxy.useDict('train_certificate_name')
const certNameDictOptions = computed(() => {
  // useDict 在 template 会自动解包；在 script 里需兼容 ref/array 两种形态
  const v = train_certificate_name?.value ?? train_certificate_name
  return Array.isArray(v) ? v : []
})

const activeTab = ref('certConfig')

const loading = ref(false)
const total = ref(0)
const rowIndex = ref(0)
const tableRef = ref()

const list = ref([])

const query = reactive({
  pageNum: 1,
  pageSize: 10
})

const checkedRows = ref([])
const single = ref(true)
const multiple = ref(true)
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

function getList() {
  loading.value = true
  listCertDeptConfig(query)
    .then((res) => {
      list.value = res.rows || []
      total.value = res.total || 0
      rowIndex.value = (query.pageNum - 1) * query.pageSize
    })
    .finally(() => {
      loading.value = false
    })
}

function handleSyncCertName() {
  // 1) 把字典 train_certificate_name 灌入配置表（不重复）
  // 2) 刷新字典缓存（供下拉/展示）
  syncFromDictToConfig()
    .then(() => syncCertName())
    .then(() => {
      VXETable.modal.message({ content: '同步完成', status: 'success' })
      query.pageNum = 1
      getList()
    })
}

function certLabelOf(row) {
  const v = row?.certificateValue
  if (v) {
    const hit = certNameDictOptions.value.find((d) => d.value === v)
    return hit?.label || row?.certificateLabel || v
  }
  return row?.certificateLabel || ''
}

function canRenderDictTag(row) {
  const v = row?.certificateValue
  if (!v) return false
  return certNameDictOptions.value.some((d) => d.value === v)
}

function statusOf(row) {
  const now = new Date()
  const start = row?.effectiveStart ? new Date(String(row.effectiveStart).slice(0, 10)) : null
  const end = row?.effectiveEnd ? new Date(String(row.effectiveEnd).slice(0, 10)) : null
  if (start && now < start) return 'not_started'
  if (end && now > end) return 'expired'
  if (end) {
    const diff = Math.ceil((end.getTime() - now.getTime()) / (24 * 3600 * 1000))
    if (diff < 90) return 'expiring'
  }
  return 'active'
}

function statusKey(row) {
  return row?.status || statusOf(row)
}

const open = ref(false)
const title = ref('')
const form = reactive({
  id: null,
  deptName: null,
  teamName: '',
  effectiveStart: null,
  effectiveEnd: null,
  certificateValue: null,
  certificateLabel: ''
})

function resetForm() {
  form.id = null
  form.deptName = null
  form.teamName = ''
  form.effectiveStart = null
  form.effectiveEnd = null
  form.certificateValue = null
  form.certificateLabel = ''
}

function handleAdd() {
  resetForm()
  title.value = '新增岗位资质配置'
  open.value = true
}

function handleEditRow(row) {
  if (!row?.id) return
  checkedRows.value = [row]
  single.value = false
  handleEdit()
}

function handleEdit() {
  const id = checkedRows.value?.[0]?.id
  if (!id) return
  resetForm()
  getCertDeptConfig(id).then((res) => {
    Object.assign(form, res.data || {})
    title.value = '修改岗位资质配置'
    open.value = true
  })
}

function handleDelete() {
  const ids = checkedRows.value.map((r) => r.id).join(',')
  if (!ids) return
  proxy.$modal
    .confirm('是否确认删除？')
    .then(() => delCertDeptConfig(ids))
    .then(() => {
      VXETable.modal.message({ content: '删除成功', status: 'success' })
      getList()
    })
}

function submitForm() {
  const payload = { ...form }
  const req = payload.id ? updateCertDeptConfig(payload) : addCertDeptConfig(payload)
  req.then(() => {
    VXETable.modal.message({ content: '保存成功', status: 'success' })
    open.value = false
    // 提交后立刻刷新列表，确保页面展示最新数据
    getList()
  })
}

function handleRefresh() {
  getList()
}

function handleExport() {
  proxy.download(
    'train/enroll/certDeptConfig/export',
    {
      ...query
    },
    `岗位资质配置_${new Date().getTime()}.xlsx`
  )
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.common-card {
  margin-bottom: 20px;
  border: 0px;
  border-radius: 10px;
  padding: 10px;
}
</style>
