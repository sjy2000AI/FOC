<template>
  <div class="db-manage-page">
    <!-- 主按钮区域 -->
    <div class="btn-container">
      <el-button type="primary" size="large" @click="openColumnDialog" class="oper-btn column-btn"
        >管理表字段</el-button
      >
      <el-button type="success" size="large" @click="openRecordDialog" class="oper-btn record-btn"
        >管理表记录</el-button
      >
    </div>

    <!-- 弹窗1：管理表字段弹窗 -->
    <el-dialog
      v-model="columnDialogShow"
      title="表字段操作【ADD/MODIFY/CHANGE/DROP】"
      width="75%"
      destroy-on-close
      append-to-body
    >
      <el-form
        ref="columnFormRef"
        :model="columnForm"
        :rules="columnRules"
        label-width="110px"
        label-position="right"
      >
        <el-row :gutter="15">
          <el-col :span="12"
            ><el-form-item label="数据库名" prop="dbName"
              ><el-input
                v-model="columnForm.dbName"
                placeholder="必填，例：fop-work" /></el-form-item
          ></el-col>
          <el-col :span="12"
            ><el-form-item label="表名" prop="tableName"
              ><el-input
                v-model="columnForm.tableName"
                placeholder="必填，例：work_users" /></el-form-item
          ></el-col>
          <el-col :span="12"
            ><el-form-item label="字段名" prop="columnName"
              ><el-input
                v-model="columnForm.columnName"
                placeholder="必填，例：phone11" /></el-form-item
          ></el-col>
          <el-col :span="12"
            ><el-form-item label="字段类型" prop="columnType"
              ><el-input
                v-model="columnForm.columnType"
                placeholder="必填，例：VARCHAR(50)" /></el-form-item
          ></el-col>
          <el-col :span="12"
            ><el-form-item label="默认值"
              ><el-input v-model="columnForm.defaultValue" placeholder="无则留空" /></el-form-item
          ></el-col>
          <el-col :span="12"
            ><el-form-item label="操作类型" prop="operType"
              ><el-select v-model="columnForm.operType" placeholder="必选操作类型"
                ><el-option label="ADD(新增字段)" value="ADD" /><el-option
                  label="MODIFY(修改字段类型)"
                  value="MODIFY" /><el-option
                  label="CHANGE(修改字段名+类型)"
                  value="CHANGE" /><el-option
                  label="DROP(删除字段)"
                  value="DROP" /></el-select></el-form-item
          ></el-col>
          <el-col :span="12"
            ><el-form-item label="字段顺序"
              ><el-input
                v-model="columnForm.afterColumn"
                placeholder="默认自动表末，例如：1" /></el-form-item
          ></el-col>
          <el-col :span="12"
            ><el-form-item label="旧字段名(CHANGE)"
              ><el-input
                v-model="columnForm.oldColumnName"
                placeholder="仅CHANGE操作填写" /></el-form-item
          ></el-col>
          <el-col :span="12"
            ><el-form-item label="字段注释" prop="columnComment"
              ><el-input
                v-model="columnForm.columnComment"
                placeholder="必填，例：手机号" /></el-form-item
          ></el-col>
          <el-col :span="12"
            ><el-form-item label="是否允许NULL" prop="isNull"
              ><el-select v-model="columnForm.isNull" placeholder="必选"
                ><el-option label="允许" value="YES" /><el-option
                  label="不允许"
                  value="NO" /></el-select></el-form-item
          ></el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="columnDialogShow = false">取消</el-button>
        <el-button type="primary" @click="submitColumnOpt" :loading="columnLoading"
          >提交执行</el-button
        >
      </template>
    </el-dialog>

    <!-- 弹窗2：管理表记录弹窗 -->
    <el-dialog
      v-model="recordDialogShow"
      title="表记录操作【UPDATE】"
      width="75%"
      destroy-on-close
      append-to-body
    >
      <el-form
        ref="recordFormRef"
        :model="recordForm"
        :rules="recordRules"
        label-width="110px"
        label-position="right"
      >
        <el-row :gutter="15">
          <el-col :span="12"
            ><el-form-item label="数据库名" prop="dbName"
              ><el-input
                v-model="recordForm.dbName"
                placeholder="必填，例：fop-work-uat" /></el-form-item
          ></el-col>
          <el-col :span="12"
            ><el-form-item label="表名" prop="tableName"
              ><el-input
                v-model="recordForm.tableName"
                placeholder="必填，例：work_users" /></el-form-item
          ></el-col>
          <el-col :span="12"
            ><el-form-item label="操作类型" prop="operType"
              ><el-select v-model="recordForm.operType">
                <el-option label="UPDATE(更新记录)" value="UPDATE" />
                <el-option label="DELETE(删除记录)" value="DELETE" /></el-select></el-form-item
          ></el-col>
          <el-col :span="12"
            ><el-form-item label="WHERE条件" prop="whereCondition"
              ><el-input
                v-model="recordForm.whereCondition"
                placeholder="必填，例：cost_center = '季'" /></el-form-item
          ></el-col>
          <el-col :span="12"
            ><el-form-item label="赋值内容" prop="setValue"
              ><el-input
                v-model="recordForm.setValue"
                placeholder="必填，例：company_code = '当前年'" /></el-form-item
          ></el-col>
          <el-col :span="12"
            ><el-form-item label="限制记录数" prop="limitNum"
              ><el-input
                v-model.number="recordForm.limitNum"
                type="text"
                placeholder="必填，例：50" /></el-form-item
          ></el-col>
          <el-col :span="24"
            ><el-form-item label="操作备注" prop="remark"
              ><el-input
                v-model="recordForm.remark"
                type="textarea"
                rows="2"
                placeholder="必填，填写操作说明" /></el-form-item
          ></el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="recordDialogShow = false">取消</el-button>
        <el-button type="primary" @click="submitRecordOpt" :loading="recordLoading"
          >提交执行</el-button
        >
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
// 引入独立的请求js文件
import { manageColumn, manageRecord } from '@/api/work/dataBaseConfig'

// 弹窗显隐
const columnDialogShow = ref(false)
const recordDialogShow = ref(false)
// 加载状态
const columnLoading = ref(false)
const recordLoading = ref(false)
// 表单ref
const columnFormRef = ref(null)
const recordFormRef = ref(null)

// 表字段表单数据
const columnForm = reactive({
  dbName: 'fop-work-uat',
  tableName: 'work_users',
  columnName: '',
  columnType: '',
  defaultValue: '',
  operType: '',
  afterColumn: '',
  oldColumnName: '',
  columnComment: '',
  isNull: ''
})

// 表记录表单数据
const recordForm = reactive({
  dbName: 'fop-work-uat',
  tableName: 'work_users',
  operType: 'UPDATE',
  whereCondition: '',
  setValue: '',
  limitNum: 50,
  remark: ''
})

// 表字段表单校验规则 - 全部必填
const columnRules = reactive({
  dbName: [{ required: true, message: '数据库名为必填项', trigger: 'blur' }],
  tableName: [{ required: true, message: '表名为必填项', trigger: 'blur' }],
  columnName: [{ required: true, message: '字段名为必填项', trigger: 'blur' }],
  columnType: [{ required: true, message: '字段类型为必填项', trigger: 'blur' }],
  operType: [{ required: true, message: '请选择操作类型', trigger: 'change' }],
  columnComment: [{ required: true, message: '字段注释为必填项', trigger: 'blur' }],
  isNull: [{ required: true, message: '请选择是否允许为空', trigger: 'change' }]
})

// 表记录表单校验规则 - 全部必填
const recordRules = reactive({
  dbName: [{ required: true, message: '数据库名为必填项', trigger: 'blur' }],
  tableName: [{ required: true, message: '表名为必填项', trigger: 'blur' }],
  operType: [{ required: true, message: '请选择操作类型', trigger: 'change' }],
  setValue: [{ required: true, message: '赋值内容为必填项', trigger: 'blur' }],
  limitNum: [{ required: true, type: 'number', message: '限制记录数为必填数字', trigger: 'blur' }],
  remark: [{ required: true, message: '操作备注为必填项', trigger: 'blur' }]
})

// 打开弹窗方法
// eslint-disable-next-line no-return-assign
const openColumnDialog = () => (columnDialogShow.value = true)
// eslint-disable-next-line no-return-assign
const openRecordDialog = () => (recordDialogShow.value = true)

// 提交表字段操作
const submitColumnOpt = async () => {
  const valid = await columnFormRef.value.validate()
  if (!valid) return
  columnLoading.value = true
  try {
    // 空值转null 适配存储过程入参
    const params = { ...columnForm }
    // eslint-disable-next-line no-return-assign
    Object.keys(params).forEach((k) => params[k] === '' && (params[k] = null))
    const response = await manageColumn(params)

    // 安全地访问响应数据
    if (response && response.code === 200) {
      ElMessage.success(response.msg)
      columnDialogShow.value = false
    } else {
      ElMessage.error(response.msg || '操作失败')
    }
  } catch (err) {
    ElMessage.error(`执行失败：${err.message || '服务异常'}`)
  } finally {
    columnLoading.value = false
  }
}

// 提交表记录操作
const submitRecordOpt = async () => {
  const valid = await recordFormRef.value.validate()
  if (!valid) return
  recordLoading.value = true
  try {
    const params = { ...recordForm }
    // eslint-disable-next-line no-return-assign
    Object.keys(params).forEach((k) => params[k] === '' && (params[k] = null))
    const response = await manageRecord(params)
    if (response.code === 200) {
      ElMessage.success(response.msg)
      recordDialogShow.value = false
    } else {
      ElMessage.error(response.msg)
    }
  } catch (err) {
    ElMessage.error(`执行失败：${err.message || '服务异常'}`)
  } finally {
    recordLoading.value = false
  }
}
</script>

<style scoped>
.db-manage-page {
  width: 100%;
  min-height: calc(100vh - 20px);
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(120deg, #f0f4fc 0%, #e6edf8 100%);
}
.btn-container {
  display: flex;
  gap: 40px;
}
.oper-btn {
  width: 220px;
  height: 80px;
  font-size: 19px;
  font-weight: 600;
  border-radius: 10px;
}
.column-btn {
  background: #409eff;
  border: none;
}
.record-btn {
  background: #67c23a;
  border: none;
}
</style>
