<template>
  <div class="app-container">
    <div class="page-header">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/work/performance/performance', query: { activeName: 'PerformanceMark' } }"><b>绩效指标管理</b></el-breadcrumb-item>
        <el-breadcrumb-item><b>新增</b></el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <el-card class="mt20 form-card">
      <el-form
        :model="form"
        :rules="formRules"
        label-align="right"
        label-width="120px"
        ref="formRef"
        class="form-container"
      >
        <!-- 第一行：考核指标描述 -->
        <el-row :gutter="10" class="first-row">
          <el-col :xs="24" :sm="24" :md="18" :lg="10">
            <el-form-item prop="evaluationIndexDesc" class="no-label-item">
              <el-input
                v-model="form.evaluationIndexDesc"
                clearable
                style="width: 100%; margin-left: -110px"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 分隔线 -->
        <el-divider style="margin: 12px 0" />

        <!-- 第二行：启用日期 + 失效日期 + 版本号 -->
        <el-row :gutter="12" class="content-row">
          <el-col :lg="6">
            <el-form-item label="启用日期" prop="evaluationStartDate" class="compact-item">
              <el-date-picker
                v-model="form.evaluationStartDate"
                type="date"
                clearable
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
          <el-col :lg="6">
            <el-form-item label="失效日期" prop="evaluationEndDate" class="compact-item">
              <el-date-picker
                v-model="form.evaluationEndDate"
                type="date"
                clearable
                style="width: 100%"
                value-format="YYYY-MM-DD"
                :disabled-date="disableEndDate"
              />
            </el-form-item>
          </el-col>
          <el-col :lg="6">
            <el-form-item label="版本号" prop="evaluationVersion" class="compact-item">
              <el-input
                v-model="form.evaluationVersion"
                clearable
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 第三行：配置维度卡片 -->
        <el-card class="config-dimension-card content-row">
          <template #header>
            <div class="card-header">配置维度</div>
          </template>
          <el-row :gutter="12">
            <el-col :lg="6">
              <el-form-item label="考核部门" prop="evaluationDeptId" class="compact-item">
                <el-tree-select
                  v-model="form.evaluationDeptId"
                  :data="deptOptions"
                  :props="{ value: 'id', label: 'label', children: 'children' }"
                  value-key="id"
                  check-strictly
                  placeholder=" "
                  @change="handleDeptChange"
                  clearable
                />
              </el-form-item>
            </el-col>
            <el-col :lg="6">
              <el-form-item label="用工性质" prop="employmentNature" class="compact-item">
                <el-select
                  v-model="form.employmentNature"
                  placeholder=" "
                  clearable
                  style="width: 100%"
                >
                  <el-option
                    v-for="dict in ev_nature"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.label"
                  ></el-option>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :lg="6">
              <el-form-item label="参与考评岗位" prop="employmentPosition" class="compact-item">
                <el-select
                  v-model="form.employmentPosition"
                  clearable
                  placeholder=" "
                  style="width: 100%"
                >
                  <el-option
                    v-for="dict in ev_position"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.label"
                  ></el-option>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :lg="6">
              <el-form-item label="考核周期" prop="evaluationCycle" class="compact-item">
                <el-select
                  v-model="form.evaluationCycle"
                  clearable
                  placeholder=" "
                  style="width: 100%"
                >
                  <el-option
                    v-for="dict in ev_cycle"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.label"
                  ></el-option>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
        </el-card>
        <el-divider></el-divider>

        <!-- 模块卡片容器：一行两列 -->
        <div class="module-card-container">
          <!-- 模块卡片列表：每个模块包含多个指标项 -->
          <template v-for="(module, moduleIndex) in performanceIndexInfoAddList" :key="moduleIndex">
            <el-card class="mb-4 card-compact hover-card module-card">
              <!-- 卡片头部：模块类型信息 -->
              <template v-slot:header>
                <div class="card-header">
                  <div class="header-content">
                    <!-- 模块类型下拉选择器 -->
                    <el-select
                      v-model="module.evaluationTypeDesc"
                      placeholder=" "
                      clearable
                      style="width: 100%; margin-right: 10px"
                      @change="handleTypeChange(module, $event);module.evaluationTypeScore = undefined"
                    >
                      <el-option
                        v-for="item in evaluationTypeOptions"
                        :key="item.value"
                        :label="item.label"
                        :value="item.value"
                      ></el-option>
                    </el-select>

                    <!-- 动态权重标签 -->
                    <span
                      v-if="module.evaluationIndexDesc && module.evaluationIndexDesc !== '减分项'"
                      style="margin-right: 11px; width: 20%; margin-left: 5px;"
                    >
                      {{ module.evaluationIndexName }}
                    </span>

                    <!-- 权重输入框 -->
                    <el-input-number
                      v-if="module.evaluationIndexDesc && module.evaluationIndexDesc !== '减分项'"
                      v-model="module.evaluationTypeScore"
                      style="width: 100%"
                    />
                  </div>

                  <!-- 移除模块按钮：仅当模块数量 > 1 时显示 -->
                  <el-button
                    v-if="performanceIndexInfoAddList.length > 1"
                    type="text"
                    icon="Delete"
                    @click="removeModule(moduleIndex)"
                    style="color: #f56c6c"
                  >
                    移除模块
                  </el-button>
                </div>
              </template>

              <!-- 卡片内容：指标项表格 -->
              <div class="field-row first-row">
                <div class="field-item wide-item">
                  <el-table
                    :data="module.indicators"
                    border
                    style="width: 100%; margin-bottom: 10px"
                  >
                    <el-table-column
                      prop="evaluationIndexDesc"
                      label="考核指标名称"
                      min-width="140"
                    >
                      <template #default="scope">
                        <el-select
                          v-model="scope.row.evaluationIndexDesc"
                          placeholder=" "
                          clearable
                          style="width: 100%"
                          @change="scope.row.evaluationIndexScore = 0"
                        >
                          <el-option
                            v-for="item in evaluationIndexOptions"
                            :key="item.value"
                            :label="item.label"
                            :value="item.value"
                          ></el-option>
                        </el-select>
                      </template>
                    </el-table-column>
                    <el-table-column prop="evaluationIndexScore" label="分值" min-width="100">
                      <template #default="scope">
                        <el-input-number
                          v-model="scope.row.evaluationIndexScore"
                          style="width: 100%"
                        />
                      </template>
                    </el-table-column>
                    <el-table-column label="操作" min-width="80">
                      <template #default="scope">
                        <el-button
                          type="text"
                          icon="Minus"
                          @click="removeIndicator(moduleIndex, scope.$index)"
                          style="color: #f56c6c"
                        />
                        <el-button
                          type="text"
                          icon="Plus"
                          @click="addIndicator(moduleIndex)"
                          style="color: #67c23a"
                        />
                      </template>
                    </el-table-column>
                  </el-table>
                </div>
              </div>
            </el-card>
          </template>
        </div>

        <!-- 新增模块按钮 -->
        <el-row class="mb-2">
          <el-col :span="24">
            <div class="add-module-btn-wrapper">
              <el-button icon="Plus" plain @click="addModuleCard" style="width: 100%">
                新增模块
              </el-button>
            </div>
          </el-col>
        </el-row>
        <el-divider></el-divider>

        <!-- 操作按钮 -->
        <el-row class="button-row">
          <el-col :span="24">
            <div class="button-container">
              <el-form-item class="button-item">
                <el-button :loading="submitLoadingNow" @click="submitFormNow"> 暂存 </el-button>
                <el-button :loading="submitLoading" @click="submitForm"> 发布配置 </el-button>
                <el-button @click="handleCancel" style="margin-left: 8px"> 返回 </el-button>
              </el-form-item>
            </div>
          </el-col>
        </el-row>
      </el-form>
    </el-card>
  </div>
</template>

<script setup name="PerformanceMarkAdd">
import { ref, reactive, toRefs, getCurrentInstance, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import VXETable from 'vxe-table'
import { addPerformanceMark, addPerformanceMarkNow, getPerformanceMark } from '@/api/work/performanceMark'
import { deptTreeSelectMeeting } from '@/api/system/user'
import { listDictType, listTitle } from '@//api/work/performanceConfig'

// 路由与实例
const route = useRoute()
const router = useRouter()
const { proxy } = getCurrentInstance()

// 表单与状态
const formRef = ref(null)
const submitLoading = ref(false)
const submitLoadingNow = ref(false)
const deptOptions = ref(undefined)
const { ev_nature, ev_position, ev_cycle } = proxy.useDict('ev_nature', 'ev_position', 'ev_cycle')
const evaluationIndexOptions = ref([])
const evaluationTypeOptions = ref([])

// 模块列表（用于UI展示和编辑）
const performanceIndexInfoAddList = ref([
  {
    evaluationTypeDesc: '',
    evaluationTypeScore: undefined,
    evaluationIndexName: '',
    evaluationIndexDesc: '',
    indicators: [
      { evaluationIndexDesc: '', evaluationIndexScore: undefined }
    ]
  }
])

// 表单数据与规则
const data = reactive({
  form: {
    evaluationIndexDesc: '月度考核指标',
    evaluationDeptId: null,
    evaluationDept: null,
    evaluationTeam: null,
    employmentNature: null,
    employmentPosition: null,
    evaluationCycle: null,
    evaluationStartDate: new Date().toISOString().split('T')[0],
    evaluationEndDate: '2099-12-31',
    evaluationVersion: null,
    remark: null,
    performanceIndexInfoList: [] // 提交给后端的扁平化数据
  },
  formRules: {
    evaluationDeptId: [{ required: true, message: '请选择考核部门', trigger: 'blur' }],
    employmentNature: [{ required: true, message: '请选择用工性质', trigger: 'change' }],
    employmentPosition: [{ required: true, message: '请选择参与考评岗位', trigger: 'blur' }],
    evaluationCycle: [{ required: true, message: '请选择考核周期', trigger: 'change' }],
    evaluationStartDate: [{ required: true, message: '请选择启用日期', trigger: 'change' }],
    evaluationEndDate: [{ required: true, message: '请选择失效日期', trigger: 'change' }],
    evaluationVersion: [{ required: true, message: '请输入版本号', trigger: 'blur' }]
  }
})
const { form, formRules } = toRefs(data)

// 初始化逻辑（页面加载时执行）
onMounted(async () => {
  // 加载基础数据
  getDeptTree()
  await loadDictOptions()

  // 检查是否有复制参数（从列表页传递的id）
  const copyId = route.query.id
  if (copyId) {
    await initFromCopyData(copyId)
  }
})

// 考核部门选择变化时，加载对应部门的指标项
const handleDeptChange = async (deptId) => {
  if (!deptId) {
    evaluationIndexOptions.value = [];
    return;
  }

  try {
    // 携带部门ID请求后端，获取该部门对应的指标项
    const indexRes = await listDictType(deptId);
    // 格式化指标项选项（与原逻辑一致）
    evaluationIndexOptions.value = indexRes.data.map(item => ({
      label: item.evaluationIndexDesc,
      value: item.evaluationIndexDesc
    }));
  } catch (error) {
    console.error('根据部门加载指标项失败:', error);
    VXETable.modal.message({ content: '指标项加载失败，请重试', status: 'error' });
    // 加载失败时清空选项，避免展示旧数据
    evaluationIndexOptions.value = [];
  }
}

// 加载字典选项
const loadDictOptions = async () => {
  // 模块类型选项
  const typeRes = await listTitle()
  evaluationTypeOptions.value = typeRes.data.map(item => ({
    label: item.evaluationIndexDesc,
    value: item.evaluationIndexDesc,
    indexName: item.evaluationIndexName,
    desc: item.evaluationIndexDesc
  }))
}

// 从复制的ID初始化表单
const initFromCopyData = async (id) => {
  try {
    // 获取原数据详情
    const response = await getPerformanceMark(id)
    const originData = response.data

    // 1. 填充基础表单
    form.value = {
      ...form.value,
      evaluationIndexDesc: originData.evaluationIndexDesc || form.value.evaluationIndexDesc,
      evaluationDeptId: originData.evaluationDeptId,
      employmentNature: originData.employmentNature,
      employmentPosition: originData.employmentPosition,
      evaluationCycle: originData.evaluationCycle,
      evaluationStartDate: originData.evaluationStartDate,
      evaluationEndDate: originData.evaluationEndDate,
      // 版本号自动加1（避免重复）
      evaluationVersion: originData.evaluationVersion
        ? `${parseInt(originData.evaluationVersion) + 1}`
        : form.value.evaluationVersion
    }

    // 2. 处理模块和指标项
    const flatList = originData.performanceIndexInfoList || []
    const moduleMap = new Map()

    flatList.forEach(item => {
      const moduleKey = item.evaluationTypeDesc
      if (!moduleMap.has(moduleKey)) {
        // 新建模块
        moduleMap.set(moduleKey, {
          evaluationTypeDesc: item.evaluationTypeDesc,
          evaluationTypeScore: item.evaluationTypeScore,
          evaluationIndexName: item.evaluationIndexName || '',
          evaluationIndexDesc: item.evaluationIndexDesc || '',
          indicators: []
        })
      }
      // 添加指标项
      moduleMap.get(moduleKey).indicators.push({
        evaluationIndexDesc: item.evaluationIndexDesc,
        evaluationIndexScore: item.evaluationIndexScore || 0
      })
    })

    // 更新模块列表
    performanceIndexInfoAddList.value = Array.from(moduleMap.values())

    // 触发类型变更事件，补充显示字段
    performanceIndexInfoAddList.value.forEach(module => {
      if (module.evaluationTypeDesc) {
        handleTypeChange(module, module.evaluationTypeDesc)
      }
    })

  } catch (error) {
    console.error('复制数据初始化失败:', error)
    VXETable.modal.message({ content: '复制数据加载失败', status: 'error' })
  }
}

// 模块操作
const addModuleCard = () => {
  performanceIndexInfoAddList.value.push({
    evaluationTypeDesc: '',
    evaluationTypeScore: undefined,
    evaluationIndexName: '',
    evaluationIndexDesc: '',
    indicators: [
      { evaluationIndexDesc: '', evaluationIndexScore: undefined }
    ]
  })
}

const removeModule = (moduleIndex) => {
  performanceIndexInfoAddList.value.splice(moduleIndex, 1)
  if (performanceIndexInfoAddList.value.length === 0) {
    addModuleCard() // 至少保留一个模块
  }
}

// 指标项操作
const addIndicator = (moduleIndex) => {
  const targetModule = performanceIndexInfoAddList.value[moduleIndex]
  targetModule.indicators.push({
    evaluationIndexDesc: '',
    evaluationIndexScore: undefined
  })
}

const removeIndicator = (moduleIndex, itemIndex) => {
  const targetModule = performanceIndexInfoAddList.value[moduleIndex]
  targetModule.indicators.splice(itemIndex, 1)
  if (targetModule.indicators.length === 0) {
    targetModule.indicators.push({
      evaluationIndexDesc: '',
      evaluationIndexScore: undefined
    })
  }
}

// 数据处理
const flattenPerformanceData = () => {
  const flatList = []
  performanceIndexInfoAddList.value.forEach((module) => {
    module.indicators.forEach((indicator) => {
      flatList.push({
        evaluationTypeDesc: module.evaluationTypeDesc,
        evaluationTypeScore: module.evaluationTypeScore,
        evaluationIndexName: module.evaluationIndexName,
        evaluationIndexDesc: indicator.evaluationIndexDesc,
        evaluationIndexScore: indicator.evaluationIndexScore
      })
    })
  })
  return flatList
}

// 日期限制
const disableEndDate = (time) => {
  if (!form.value.evaluationStartDate || typeof form.value.evaluationStartDate !== 'string') {
    return false;
  }

  const startParts = form.value.evaluationStartDate.split('-');
  const startDate = new Date(
    parseInt(startParts[0]),
    parseInt(startParts[1]) - 1,
    parseInt(startParts[2])
  );

  const currentDate = new Date(
    time.getFullYear(),
    time.getMonth(),
    time.getDate()
  );

  return currentDate.getTime() < startDate.getTime();
};

// 提交操作
const submitFormNow = async () => {
  submitLoadingNow.value = true
  try {
    form.value.performanceIndexInfoList = flattenPerformanceData()

    const hasError = performanceIndexInfoAddList.value.some((module) => {
      if (!module.evaluationTypeDesc) return true
      return module.indicators.some((indicator) => !indicator.evaluationIndexDesc)
    })

    if (hasError) {
      VXETable.modal.message({ content: '请完善模块类型和指标项信息', status: 'warning' })
      return
    }

    await addPerformanceMarkNow(form.value)
    VXETable.modal.message({ content: '暂存成功', status: 'success' })
    handleBack()
  } catch (error) {
  } finally {
    submitLoadingNow.value = false
  }
}

const submitForm = async () => {
  submitLoading.value = true
  try {
    form.value.performanceIndexInfoList = flattenPerformanceData()

    const hasError = performanceIndexInfoAddList.value.some((module) => {
      if (!module.evaluationTypeDesc) return true
      return module.indicators.some(
        (indicator) => !indicator.evaluationIndexDesc || !indicator.evaluationIndexScore
      )
    })

    if (hasError) {
      VXETable.modal.message({ content: '请完善模块类型、权重和指标项信息', status: 'warning' })
      return
    }

    await addPerformanceMark(form.value)
    VXETable.modal.message({ content: '发布配置成功', status: 'success' })
    handleBack()
  } catch (error) {
  } finally {
    submitLoading.value = false
  }
}

// 取消与返回
const handleCancel = () => {
  VXETable.modal.confirm('确定要取消吗？未保存的数据将丢失。').then(() => {
    handleBack()
  })
}

const handleBack = () => {
  const obj = {
    path: '/work/performance/performance',
    query: { activeName: 'PerformanceMark' }
  }
  proxy.$tab.closeOpenPage(obj)
}

// 模块类型变更处理
const handleTypeChange = (module, selectedValue) => {
  const selectedOption = evaluationTypeOptions.value.find(
    item => item.value === selectedValue
  )
  if (selectedOption) {
    module.evaluationIndexName = selectedOption.indexName
    module.evaluationIndexDesc = selectedOption.desc
  } else {
    module.evaluationIndexName = ''
    module.evaluationIndexDesc = ''
  }
}

// 部门树加载
function getDeptTree() {
  deptTreeSelectMeeting().then((response) => {
    deptOptions.value = response.data
  })
}
</script>

<style scoped>
.page-header {
  padding: 10px 0;
}
.form-card {
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  border-radius: 6px;
  margin-top: 16px;
  border: 2px solid #e5e7eb;
}

.form-container {
  padding: 0;
}

.first-row {
  margin-bottom: 8px;
}

.no-label-item {
  margin-bottom: 0;
}

.content-row {
  margin-top: 12px;
}

.compact-item {
  margin-bottom: 15px;
}

.compact-item .el-form-item__label {
  padding-right: 12px;
}

.compact-item .el-form-item__content {
  padding-left: 0;
}

.config-dimension-card {
  padding: 16px 18px;
  margin-top: 12px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
  border-radius: 4px;
  border: 2px solid #e5e7eb;
}

.card-header {
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 8px;
  position: relative;
  padding-left: 10px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 15px;
  background: #f5f7fa;
  border-bottom: 1px solid #ebeef5;
}

.card-header::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 16px;
  background: #409eff;
  border-radius: 2px;
}

/* 模块卡片容器：一行两列布局 */
.module-card-container {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  padding: 10px 0;
}

.module-card {
  flex: 1;
  min-width: calc(40% - 20px);
  max-width: calc(40% - 20px);
  box-sizing: border-box;
}

@media (max-width: 768px) {
  .module-card {
    min-width: 100%;
    max-width: 100%;
  }
}

.header-content {
  display: flex;
  align-items: center;
}

.el-table {
  --el-table-row-height: 40px;
}

.button-row {
  margin-top: 16px;
  width: 100%;
}

.button-container {
  display: flex;
  justify-content: flex-end;
  padding-right: 15px;
}

.button-item {
  margin-bottom: 0;
}

::v-deep .el-input__placeholder,
::v-deep .el-select__placeholder,
::v-deep .el-date-picker__placeholder {
  font-size: 12px;
}

.d-flex {
  display: flex;
}

.align-items-center {
  align-items: center;
}

.mb-2 {
  margin-bottom: 8px;
}

.mb-4 {
  margin-bottom: 16px !important;
}

.add-module-btn-wrapper .el-button {
  justify-content: center;
}

::v-deep .el-select__placeholder {
  display: none !important;
}
</style>
