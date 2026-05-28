<template>
  <div class="enroll-record">
    <el-form v-show="showSearch" :model="query" class="search-form" label-width="120px">
      <el-row :gutter="12">
        <el-col :span="8">
          <el-form-item label="计划考试日期">
            <el-date-picker
              v-model="daterangeExam"
              type="daterange"
              value-format="YYYY-MM-DD"
              range-separator="-"
              start-placeholder="开始"
              end-placeholder="结束"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="部门组别">
            <el-tree-select
              v-model="query.deptList"
              :data="deptOptions"
              :props="{ value: 'id', label: 'label', children: 'children' }"
              value-key="id"
              multiple
              show-checkbox
              check-strictly
              clearable
              placeholder="请选择部门组别"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="岗位资质">
            <el-select
              v-model="query.certificateNames"
              multiple
              filterable
              collapse-tags
              collapse-tags-tooltip
              placeholder="请选择"
              style="width: 100%"
            >
              <el-option
                v-for="d in certNameOptions"
                :key="d.value"
                :label="d.label"
                :value="d.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="岗位类型">
            <el-select
              v-model="query.postTypes"
              multiple
              filterable
              collapse-tags
              collapse-tags-tooltip
              placeholder="请选择"
              style="width: 100%"
            >
              <el-option
                v-for="d in postTypeOptions"
                :key="d.value"
                :label="d.label"
                :value="d.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="姓名">
            <el-input v-model="query.userName" placeholder="模糊搜索" clearable />
          </el-form-item>
        </el-col>
        <el-col :span="8" class="search-actions">
          <el-button @click="resetQuery">重置</el-button>
          <el-button type="primary" @click="handleQuery">查询</el-button>
        </el-col>
      </el-row>
    </el-form>

    <el-row justify="end" class="toolbar mb8">
      <el-tooltip content="显示/隐藏查询" placement="top">
        <el-button circle @click="showSearch = !showSearch">
          <el-icon><Search /></el-icon>
        </el-button>
      </el-tooltip>
      <el-tooltip content="导出" placement="top">
        <el-button circle @click="handleExport">
          <el-icon><Download /></el-icon>
        </el-button>
      </el-tooltip>
      <el-tooltip content="刷新" placement="top">
        <el-button circle @click="getList">
          <el-icon><Refresh /></el-icon>
        </el-button>
      </el-tooltip>
    </el-row>

    <el-table v-loading="loading" :data="list" border stripe height="520">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="userName" label="考生姓名" min-width="100" align="center" />
      <el-table-column prop="deptName" label="部门" min-width="120" align="center" />
      <el-table-column prop="teamName" label="组别" min-width="120" align="center" />
      <el-table-column label="岗位资质" min-width="140" align="center">
        <template #default="{ row }">
          <dict-tag :options="train_certificate_name" :value="row.certificateName" />
        </template>
      </el-table-column>
      <el-table-column label="岗位类型" width="100" align="center">
        <template #default="{ row }">
          <dict-tag :options="train_certificate_posttype" :value="row.postType" />
        </template>
      </el-table-column>
      <el-table-column label="计划考试日期" width="120" align="center">
        <template #default="{ row }">
          {{ formatDay(row.planExamDate) }}
        </template>
      </el-table-column>
      <el-table-column label="报名截止日期" width="120" align="center">
        <template #default="{ row }">
          {{ formatDay(row.registerDeadline) }}
        </template>
      </el-table-column>
      <el-table-column label="报名日期" width="120" align="center">
        <template #default="{ row }">
          {{ formatDay(row.registerDate || row.createTime) }}
        </template>
      </el-table-column>
    </el-table>

    <div class="table-footer">
      <div class="table-footer__left">
        <span>当前显示：{{ list.length }} 条</span>
        <span class="sep">当前筛选人次：{{ list.length }}</span>
        <span class="sep">当前筛选人数：{{ uniqueUserCount }}</span>
      </div>
      <div class="table-footer__right">共 {{ total }} 条记录</div>
    </div>

    <el-pagination
      v-model:current-page="query.pageNum"
      v-model:page-size="query.pageSize"
      :total="total"
      :page-sizes="[10, 20, 50, 100]"
      layout="sizes, prev, pager, next, jumper"
      class="pager"
      @size-change="getList"
      @current-change="getList"
    />
  </div>
</template>

<script setup>
import { computed, getCurrentInstance, onMounted, reactive, ref } from 'vue'
import { Search, Download, Refresh } from '@element-plus/icons-vue'
import { listEnrollRegister } from '@/api/train/enrollRegister'
import { deptTreeSelectMeeting } from '@/api/system/user'
import { parseTime } from '@/utils/ruoyi'

const { proxy } = getCurrentInstance()
const { train_certificate_name, train_certificate_posttype } = proxy.useDict(
  'train_certificate_name',
  'train_certificate_posttype'
)

const showSearch = ref(true)
const loading = ref(false)
const list = ref([])
const total = ref(0)
const daterangeExam = ref([])

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  userName: '',
  deptList: [],
  certificateNames: [],
  postTypes: []
})

const deptOptions = ref([])

const certNameOptions = computed(() => {
  const v = train_certificate_name?.value ?? train_certificate_name
  return Array.isArray(v) ? v : []
})

const postTypeOptions = computed(() => {
  const v = train_certificate_posttype?.value ?? train_certificate_posttype
  return Array.isArray(v) ? v : []
})

const uniqueUserCount = computed(() => {
  const names = (list.value || []).map((r) => r.userName).filter(Boolean)
  return new Set(names).size
})

function formatDay(v) {
  if (!v) return '—'
  return parseTime(v, '{y}-{m}-{d}')
}

function buildParams() {
  const p = {
    pageNum: query.pageNum,
    pageSize: query.pageSize,
    userName: query.userName || undefined
  }
  if (daterangeExam.value?.length === 2) {
    p.planExamDateStart = daterangeExam.value[0]
    p.planExamDateEnd = daterangeExam.value[1]
  }
  if (query.deptList?.length) {
    p.deptList = query.deptList.join(',')
  }
  if (query.certificateNames?.length) {
    p.certificateNames = query.certificateNames.join(',')
  }
  if (query.postTypes?.length) {
    p.postTypes = query.postTypes.join(',')
  }
  return p
}

function getList() {
  loading.value = true
  listEnrollRegister(buildParams())
    .then((res) => {
      list.value = res.rows || []
      total.value = res.total ?? 0
    })
    .finally(() => {
      loading.value = false
    })
}

function handleQuery() {
  query.pageNum = 1
  getList()
}

function resetQuery() {
  query.pageNum = 1
  query.pageSize = 10
  query.userName = ''
  query.deptList = []
  query.certificateNames = []
  query.postTypes = []
  daterangeExam.value = []
  getList()
}

function handleExport() {
  proxy.download(
    'train/enroll/register/export',
    buildParams(),
    `岗位资质报名记录_${new Date().getTime()}.xlsx`
  )
}

function normalizeDeptTree(nodes) {
  if (!Array.isArray(nodes)) return []
  return nodes.map((node) => {
    const deptId = node?.id ?? node?.deptId
    const deptName = node?.label ?? node?.deptName
    return {
      ...node,
      id: deptId,
      label: deptName,
      children: normalizeDeptTree(node?.children || [])
    }
  })
}

function loadDeptTree() {
  deptTreeSelectMeeting().then((res) => {
    deptOptions.value = normalizeDeptTree(res?.data || [])
  })
}

onMounted(() => {
  loadDeptTree()
  getList()
})
</script>

<style scoped lang="scss">
.enroll-record {
  padding-top: 4px;
}
.search-form {
  margin-bottom: 8px;
  padding: 12px;
  background: #fafafa;
  border-radius: 8px;
}
.search-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  min-height: 32px;
}
.toolbar {
  gap: 8px;
}
.mb8 {
  margin-bottom: 8px;
}
.table-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
  font-size: 13px;
  color: #606266;
}
.table-footer__left .sep {
  margin-left: 16px;
}
.pager {
  margin-top: 12px;
  justify-content: flex-end;
}
</style>
