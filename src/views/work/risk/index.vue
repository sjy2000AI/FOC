<template>
  <div class="app-container">
    <el-card shadow="never" class="common-card">
      <el-form
        :model="queryParams"
        ref="queryRef"
        :inline="true"
        v-show="showSearch"
        label-width="100px"
      >
        <el-form-item label="单据风险等级" prop="documentRisk">
          <el-select v-model="queryParams.documentRisk" placeholder="请选择单据风险等级" clearable>
            <el-option
              v-for="dict in documentrisk_level"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="风险点" prop="describeRisk">
          <el-input
            v-model="queryParams.describeRisk"
            placeholder="请输入风险点"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-row type="flex" justify="end">
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
            <el-button icon="Refresh" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-row>
      </el-form>
    </el-card>
    <el-card shadow="never" class="common-card">
      <el-row :gutter="10" class="mb8">
        <el-col :span="1.5">
          <el-button
            type="primary"
            plain
            icon="Plus"
            @click="handleAdd"
            v-hasPermi="['work:risk:add']"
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
            v-hasPermi="['work:risk:edit']"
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
            v-hasPermi="['work:risk:remove']"
            >删除</el-button
          >
        </el-col>
        <el-col :span="1.5">
          <el-button
            type="warning"
            plain
            icon="Download"
            @click="handleExport"
            v-hasPermi="['work:risk:export']"
            >导出</el-button
          >
        </el-col>
        <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
      </el-row>

      <el-table v-loading="loading" :data="riskList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="id" align="center" prop="id" />
        <el-table-column label="流程类型" align="center" prop="flowtype" />
        <el-table-column label="业务类型" align="center" prop="businesstype" />
        <el-table-column label="费用小类" align="center" prop="costClass" />
        <el-table-column label="单据风险等级" align="center" prop="documentRisk">
          <template #default="scope">
            <dict-tag :options="documentrisk_level" :value="scope.row.documentRisk" />
          </template>
        </el-table-column>
        <el-table-column label="风险点" align="center" prop="describeRisk" />
        <el-table-column label="更新人" align="center" prop="updateBy" />
        <el-table-column label="更新时间" align="center" prop="updateTime" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.updateTime, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
      </el-table>

      <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </el-card>
    <!-- 添加或修改单据风险等级对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body>
      <el-form ref="riskRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="单据风险等级" prop="documentRisk">
          <el-select v-model="form.documentRisk" placeholder="请选择单据风险等级">
            <el-option
              v-for="dict in documentrisk_level"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="风险点" prop="describeRisk">
          <el-input v-model="form.describeRisk" placeholder="请输入风险点" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Risk">
import { listRisk, getRisk, delRisk, addRisk, updateRisk } from '@/api/work/risk'

const { proxy } = getCurrentInstance()
const { documentrisk_level } = proxy.useDict('documentrisk_level')

const riskList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const ids = ref([])
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref('')

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    flowtype: null,
    businesstype: null,
    costClass: null,
    documentRisk: null,
    describeRisk: null
  },
  rules: {
    flowtype: [{ required: true, message: '流程类型不能为空', trigger: 'change' }],
    businesstype: [{ required: true, message: '业务类型不能为空', trigger: 'change' }],
    costClass: [{ required: true, message: '费用小类不能为空', trigger: 'change' }],
    documentRisk: [{ required: true, message: '单据风险等级不能为空', trigger: 'change' }],
    describeRisk: [{ required: true, message: '风险点不能为空', trigger: 'blur' }]
  }
})

const { queryParams, form, rules } = toRefs(data)

/** 查询单据风险等级列表 */
function getList() {
  loading.value = true
  listRisk(queryParams.value).then((response) => {
    riskList.value = response.rows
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
    flowtype: null,
    businesstype: null,
    costClass: null,
    documentRisk: null,
    describeRisk: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    remark: null,
    isDeleted: null
  }
  proxy.resetForm('riskRef')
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
  title.value = '添加单据风险等级'
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset()
  const _id = row.id || ids.value
  getRisk(_id).then((response) => {
    form.value = response.data
    open.value = true
    title.value = '修改单据风险等级'
  })
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs.riskRef.validate((valid) => {
    if (valid) {
      if (form.value.id != null) {
        updateRisk(form.value).then((response) => {
          proxy.$modal.msgSuccess('修改成功')
          open.value = false
          getList()
        })
      } else {
        addRisk(form.value).then((response) => {
          proxy.$modal.msgSuccess('新增成功')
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
    .confirm(`是否确认删除单据风险等级编号为"${_ids}"的数据项？`)
    .then(function () {
      return delRisk(_ids)
    })
    .then(() => {
      getList()
      proxy.$modal.msgSuccess('删除成功')
    })
    .catch(() => {})
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download(
    'work/risk/export',
    {
      ...queryParams.value
    },
    `risk_${new Date().getTime()}.xlsx`
  )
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
</style>
