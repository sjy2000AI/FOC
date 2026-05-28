<template>
  <div class="app-container">
    <div class="page-header">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item
                :to="{ path: '/work/performance/performance', query: { activeName: 'PerformanceMark' } }"
        ><b>绩效指标管理</b></el-breadcrumb-item
        >
        <el-breadcrumb-item><b>查看</b></el-breadcrumb-item>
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
                      :readonly="!(isEditing && billFlag !== '0')"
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
                      :readonly="!(isEditing && billFlag === '2')"
                      :editable="isEditing && billFlag === '2'"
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
                      :readonly="!(isEditing && (billFlag === '2' || billFlag === '0'))"
                      :editable="isEditing && (billFlag === '2' || billFlag === '0')"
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
                      :readonly="!(isEditing && billFlag === '2')"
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
                        clearable
                        @change="handleDeptChange"
                        :disabled="!(isEditing && billFlag === '2')"
                        :style="{ backgroundColor: isEditing ? 'white' : '' }"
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
                        :disabled="!(isEditing && billFlag === '2')"
                        :style="{ backgroundColor: isEditing ? 'white' : '' }"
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
                        :disabled="!(isEditing && billFlag === '2')"
                        :style="{ backgroundColor: isEditing ? 'white' : '' }"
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
                        :disabled="!(isEditing && billFlag === '2')"
                        :style="{ backgroundColor: isEditing ? 'white' : '' }"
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
          <template v-for="(module, moduleIndex) in performanceIndexInfoList" :key="moduleIndex">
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
                            @change="
                        handleTypeChange(module, $event);
                        module.evaluationTypeScore = undefined
                      "
                            :disabled="!(isEditing && billFlag === '2')"
                            :style="{ backgroundColor: isEditing ? 'white' : '' }"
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
                            style="margin-right: 11px; width: 20%; margin-left: 5px"
                    >
                      {{ module.evaluationIndexName || '权重' }}
                    </span>

                    <!-- 权重输入框 -->
                    <el-input-number
                            v-if="module.evaluationIndexDesc && module.evaluationIndexDesc !== '减分项'"
                            v-model="module.evaluationTypeScore"
                            style="width: 100%"
                            :disabled="!(isEditing && billFlag === '2')"
                    />
                  </div>

                  <!-- 移除模块按钮：仅在编辑模式且模块数>1时显示 -->
                  <el-button
                          v-if="performanceIndexInfoList.length > 1 && isEditing && billFlag === '2'"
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
                                :disabled="!(isEditing && billFlag === '2')"
                                :style="{ backgroundColor: isEditing ? 'white' : '' }"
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
                                placeholder="分值"
                                style="width: 100%"
                                :disabled="!(isEditing && billFlag === '2')"
                        />
                      </template>
                    </el-table-column>
                    <!-- 操作列：仅在编辑模式显示操作按钮 -->
                    <el-table-column
                            label="操作"
                            min-width="80"
                            v-if="isEditing && billFlag === '2'"
                    >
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

        <!-- 新增模块按钮：仅在编辑状态且billFlag为2时显示 -->
        <el-row class="mb-2" v-if="isEditing && billFlag === '2'">
          <el-col :span="24">
            <div class="add-module-btn-wrapper">
              <el-button icon="Plus" plain @click="addModuleCard" style="width: 100%">
                新增模块
              </el-button>
            </div>
          </el-col>
        </el-row>
        <el-divider v-if="billFlag !== '0' || !isEditing"></el-divider>

        <!-- 操作按钮 -->
        <el-row class="button-row">
          <el-col :span="24">
            <div class="button-container">
              <el-form-item class="button-item">
                <!-- 编辑按钮：仅在非编辑状态且billFlag为2或0时显示 -->
                <el-button
                        v-if="!isEditing && (billFlag === '2' || billFlag === '0')"
                        @click="handleEdit"
                >
                  编辑
                </el-button>

                <!-- 暂存按钮：仅在编辑状态且billFlag为2时显示 -->
                <el-button
                        v-if="isEditing && billFlag === '2'"
                        :loading="submitLoadingNow"
                        @click="submitFormNow"
                >
                  暂存
                </el-button>

                <!-- 发布配置按钮：在编辑状态且billFlag为2或0时显示 -->
                <el-button
                        v-if="isEditing && (billFlag === '2' || billFlag === '0')"
                        :loading="submitLoading"
                        @click="submitForm"
                >
                  发布配置
                </el-button>

                <!-- 取消发布按钮：仅在 编辑状态 + billFlag为0 + 启用日期≥当月第一天 时显示 -->
                <el-button
                        v-if="isEditing && billFlag === '0' && !isEnableDateBeforeCurrentMonthFirstDay"
                        :loading="submitLoadingCancel"
                        @click="cancelForm"
                >
                  取消发布
                </el-button>

                <!-- 取消/返回按钮：始终显示 -->
                <el-button @click="handleCancel" style="margin-left: 8px">
                  {{ isEditing ? '取消编辑' : '返回' }}
                </el-button>
              </el-form-item>
            </div>
          </el-col>
        </el-row>
      </el-form>
    </el-card>
  </div>
</template>

<script setup name="PerformanceMarkEdit">
import { ref, reactive, toRefs, onMounted, getCurrentInstance, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import VXETable from 'vxe-table'
import {
  getPerformanceMark,
  addPerformanceMark,
  addPerformanceMarkNow,
  cancelPerformanceMark,
  updatePerformanceMark
} from '@/api/work/performanceMark'
import { deptTreeSelectMeeting } from '@/api/system/user'
import { listDictType, listTitle } from '@//api/work/performanceConfig'

const route = useRoute()
const router = useRouter()
const { proxy } = getCurrentInstance()
const formRef = ref(null)
const submitLoading = ref(false)
const submitLoadingCancel = ref(false)
const submitLoadingNow = ref(false)
const deptOptions = ref(undefined)
const { ev_nature, ev_position, ev_cycle } = proxy.useDict('ev_nature', 'ev_position', 'ev_cycle')
const { ev_bill_flag } = proxy.useDict('ev_bill_flag')
const evaluationIndexOptions = ref([])
const evaluationTypeOptions = ref([])

// 编辑状态标志，默认false（查看状态）
const isEditing = ref(false)

// 模块列表：用于编辑，结构与新增页面一致
const performanceIndexInfoList = ref([])

// 接收路由参数中的billFlag
const { billFlag } = route.params

// 响应式变量：标记“启用日期是否早于当月第一天”（true=早于，false=不早于）
const isEnableDateBeforeCurrentMonthFirstDay = ref(false)

// 表单数据
const data = reactive({
  form: {
    id: null,
    evaluationIndexDesc: null,
    evaluationDeptId: null, // 考核部门ID（从详情接口获取）
    evaluationDept: null,
    evaluationTeam: null,
    employmentNature: null,
    employmentPosition: null,
    evaluationCycle: null,
    evaluationStartDate: null,
    evaluationEndDate: null,
    evaluationVersion: null,
    remark: null,
    performanceIndexInfoList: [] // 展平的模块和指标项数据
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

// 工具函数：获取当前月份第一天（格式：YYYY-MM-DD）
const getCurrentMonthFirstDay = () => {
  const now = new Date()
  const year = now.getFullYear()
  const month = now.getMonth() + 1 // 月份从0开始，需+1
  const monthStr = month < 10 ? `0${month}` : month // 补零处理
  return `${year}-${monthStr}-01` // 返回当月第一天（如2024-10-01）
}

// 工具函数：比较两个日期（格式YYYY-MM-DD），判断date1是否早于date2
const isDateBefore = (date1, date2) => {
  const time1 = new Date(date1).getTime()
  const time2 = new Date(date2).getTime()
  return time1 < time2
}

// 【核心改造1】封装：根据deptId加载指标项（复用给初始化和部门变更）
const loadIndexOptionsByDeptId = async (deptId) => {
  if (!deptId) {
    evaluationIndexOptions.value = [];
    return;
  }
  try {
    // 携带deptId请求后端，获取该部门对应的指标项
    const indexRes = await listDictType(deptId);
    evaluationIndexOptions.value = indexRes.data.map(item => ({
      label: item.evaluationIndexDesc,
      value: item.evaluationIndexDesc
    }));
  } catch (error) {
    VXETable.modal.message({ content: '指标项加载失败，请重试', status: 'error' });
    evaluationIndexOptions.value = [];
  }
}

// 初始化表单数据：获取详情并处理模块结构
const initForm = async () => {
  const { id } = route.params
  const response = await getPerformanceMark(id)
  form.value = { ...response.data } // 此时form.evaluationDeptId已从详情接口获取

  // 【核心改造2】初始化时，调用封装方法加载该部门的指标项
  await loadIndexOptionsByDeptId(form.value.evaluationDeptId);

  // 处理模块数据：将展平的performanceIndexInfoList分组为模块结构
  const flatList = form.value.performanceIndexInfoList || []
  const moduleMap = new Map()

  flatList.forEach((item) => {
    // 以模块类型描述作为分组key
    const moduleKey = item.evaluationTypeDesc
    if (!moduleMap.has(moduleKey)) {
      // 新增模块（包含模块基本信息和指标项数组）
      const module = {
        evaluationTypeDesc: item.evaluationTypeDesc,
        evaluationTypeScore: item.evaluationTypeScore,
        evaluationIndexName: item.evaluationIndexName || '权重', // 确保有默认值
        evaluationIndexDesc: item.evaluationIndexDesc, // 模块类型（用于判断显示）
        indicators: []
      }
      moduleMap.set(moduleKey, module)
    }
    // 向模块的指标项数组添加当前指标
    moduleMap.get(moduleKey).indicators.push({
      evaluationIndexDesc: item.evaluationIndexDesc,
      evaluationIndexScore: item.evaluationIndexScore
    })
  })

  // 将map转为数组赋值给编辑列表
  performanceIndexInfoList.value = Array.from(moduleMap.values())

  // 如果没有模块数据，添加一个默认模块
  if (performanceIndexInfoList.value.length === 0) {
    addModuleCard()
  }

  // 初始化时对比启用日期与当月第一天（确保按钮状态正确）
  if (form.value.evaluationStartDate) {
    const currentMonthFirstDay = getCurrentMonthFirstDay()
    isEnableDateBeforeCurrentMonthFirstDay.value = isDateBefore(
      form.value.evaluationStartDate,
      currentMonthFirstDay
    )
  }
}

// 监听启用日期变化，实时更新对比结果
watch(
  () => form.value.evaluationStartDate, // 监听启用日期
  (newStartDate) => {
    if (!newStartDate) {
      // 若启用日期为空，默认视为“早于”，隐藏按钮
      isEnableDateBeforeCurrentMonthFirstDay.value = true
      return
    }
    const currentMonthFirstDay = getCurrentMonthFirstDay()
    // 对比启用日期与当月第一天
    isEnableDateBeforeCurrentMonthFirstDay.value = isDateBefore(
      newStartDate,
      currentMonthFirstDay
    )
  },
  { immediate: true } // 初始化时立即执行一次
)

// 处理编辑按钮点击
const handleEdit = () => {
  isEditing.value = true
}

// 新增模块（UI分组）
const addModuleCard = () => {
  performanceIndexInfoList.value.push({
    evaluationTypeDesc: '',
    evaluationTypeScore: undefined,
    evaluationIndexName: '',
    evaluationIndexDesc: '',
    indicators: [
      {
        evaluationIndexDesc: '',
        evaluationIndexScore: 0
      }
    ]
  })
}

// 移除模块（同时移除该模块下的所有指标项）
const removeModule = (moduleIndex) => {
  performanceIndexInfoList.value.splice(moduleIndex, 1)
  if (performanceIndexInfoList.value.length === 0) {
    addModuleCard() // 至少保留一个模块
  }
}

// 给模块新增指标项
const addIndicator = (moduleIndex) => {
  const targetModule = performanceIndexInfoList.value[moduleIndex]
  targetModule.indicators.push({
    evaluationIndexDesc: '',
    evaluationIndexScore: 0
  })
}

// 移除模块中的指标项
const removeIndicator = (moduleIndex, itemIndex) => {
  const targetModule = performanceIndexInfoList.value[moduleIndex]
  targetModule.indicators.splice(itemIndex, 1)
  if (targetModule.indicators.length === 0) {
    targetModule.indicators.push({
      // 至少保留一个指标项
      evaluationIndexDesc: '',
      evaluationIndexScore: 0
    })
  }
}

// 提交前处理：将模块数据展平为后端需要的子表结构
const flattenPerformanceData = () => {
  const flatList = []
  performanceIndexInfoList.value.forEach((module) => {
    // 遍历模块下的所有指标项，每个指标项携带模块的类型信息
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

// 禁止失效日期早于生效日期
const disableEndDate = (time) => {
  if (!form.value.evaluationStartDate) return false

  // 解析生效日期（仅保留年月日）
  const startParts = form.value.evaluationStartDate.split('-')
  const startDate = new Date(
    parseInt(startParts[0]),
    parseInt(startParts[1]) - 1, // 月份从0开始
    parseInt(startParts[2])
  )

  // 解析当前选择的日期（仅保留年月日）
  const currentDate = new Date(time.getFullYear(), time.getMonth(), time.getDate())

  // 仅禁止选择早于生效日期的日期（允许等于）
  return currentDate.getTime() < startDate.getTime()
}

// 暂存表单
const submitFormNow = async () => {
  submitLoadingNow.value = true
  try {
    // 1. 数据展平处理
    form.value.performanceIndexInfoList = flattenPerformanceData()
    // 2. 校验必填项（模块类型和指标项不能为空）
    const hasError = performanceIndexInfoList.value.some((module) => {
      if (!module.evaluationTypeDesc) return true
      return module.indicators.some((indicator) => !indicator.evaluationIndexDesc)
    })
    if (hasError) {
      VXETable.modal.message({ content: '请完善模块类型和指标项信息', status: 'warning' })
      return
    }
    // 3. 提交接口
    await addPerformanceMarkNow(form.value)
    VXETable.modal.message({ content: '暂存成功', status: 'success' })
    handleBack()
  } catch (error) {
    VXETable.modal.message({ content: error || '暂存失败', status: 'error' })
  } finally {
    submitLoadingNow.value = false
  }
}

// 提交表单（发布配置）
const submitForm = async () => {
  submitLoading.value = true
  try {
    // 同上：展平数据 + 校验
    form.value.performanceIndexInfoList = flattenPerformanceData()
    const hasError = performanceIndexInfoList.value.some((module) => {
      if (!module.evaluationTypeDesc) return true
      return module.indicators.some(
        (indicator) => !indicator.evaluationIndexDesc || !indicator.evaluationIndexScore
      )
    })
    if (hasError) {
      VXETable.modal.message({ content: '请完善模块类型、权重和指标项信息', status: 'warning' })
      return
    }
    // 提交接口
    if (billFlag === '2') {
      await addPerformanceMark(form.value)
      VXETable.modal.message({ content: '发布配置成功', status: 'success' })
    } else if (billFlag === '0') {
      await updatePerformanceMark(form.value)
      VXETable.modal.message({ content: '更新配置成功', status: 'success' })
    }
    handleBack()
  } catch (error) {
    VXETable.modal.message({ content: error || '编辑失败', status: 'error' })
  } finally {
    submitLoading.value = false
  }
}

const cancelForm = async () => {
  submitLoadingCancel.value = true
  try {
    // 提交接口
    await cancelPerformanceMark(form.value)
    VXETable.modal.message({ content: '取消发布成功', status: 'success' })
    handleBack()
  } catch (error) {
    VXETable.modal.message({ content: error || '取消失败', status: 'error' })
  } finally {
    submitLoadingCancel.value = false
  }
}

// 取消操作
const handleCancel = () => {
  if (isEditing.value) {
    // 编辑状态下的取消
    VXETable.modal.confirm('确定要取消编辑吗？').then(() => {
      isEditing.value = false
      // 重新加载数据以重置表单
      initForm()
    })
  } else {
    // 查看状态下的取消（返回）
    handleBack()
  }
}

// 返回列表页
const handleBack = () => {
  const obj = {
    path: '/work/performance/performance',
    query: { activeName: 'PerformanceMark' }
  }
  proxy.$tab.closeOpenPage(obj)
}

// 模块类型选中变化时
const handleTypeChange = (module, selectedValue) => {
  const selectedOption = evaluationTypeOptions.value.find((item) => item.value === selectedValue)
  if (selectedOption) {
    module.evaluationIndexName = selectedOption.indexName || '权重' // 确保有默认值
    module.evaluationIndexDesc = selectedOption.desc
  } else {
    module.evaluationIndexName = ''
    module.evaluationIndexDesc = ''
  }
}

// 考核部门选择变化时，加载对应部门的指标项（复用封装方法）
const handleDeptChange = async (deptId) => {
  // 直接调用封装好的方法，无需重复写逻辑
  await loadIndexOptionsByDeptId(deptId);
  // 可选：部门变更后，清空已选的指标项（避免部门不匹配）
  performanceIndexInfoList.value.forEach(module => {
    module.indicators.forEach(indicator => {
      indicator.evaluationIndexDesc = '';
      indicator.evaluationIndexScore = 0;
    });
  });
}

// 查询部门下拉树
function getDeptTree() {
  deptTreeSelectMeeting().then((response) => {
    deptOptions.value = response.data
  })
}

// 【核心改造3】移除原来无参调用listDictType的逻辑（避免初始化时重复加载）
// （删除这部分代码：原来的无参调用会导致指标项加载错误）
// listDictType().then((response) => {
//   evaluationIndexOptions.value = response.data.map((item) => ({
//     label: item.evaluationIndexDesc,
//     value: item.evaluationIndexDesc
//   }))
// })

// 获取类型选项
listTitle().then((response) => {
  evaluationTypeOptions.value = response.data.map((item) => ({
    label: item.evaluationIndexDesc, // 下拉显示文本
    value: item.evaluationIndexDesc, // 绑定值
    indexName: item.evaluationIndexName,
    desc: item.evaluationIndexDesc
  }))
})

onMounted(() => {
  getDeptTree()
  initForm() // 初始化时会自动加载部门对应的指标项
})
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
  justify-content: flex-end; /* 按钮始终靠右对齐 */
  padding-right: 15px; /* 与右侧保持一定距离 */
}

.button-item {
  margin-bottom: 0;
}

::v-deep .el-input__inner:read-only,
::v-deep .el-select__inner:disabled,
::v-deep .el-input-number__input:disabled {
  background-color: #ffffff !important;
  color: #333333 !important;
  border-color: #dcdfe6 !important;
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

/* 修复选择器不生效问题 - 使用更高优先级和更深层次的穿透 */
::v-deep .el-select .el-input.is-disabled .el-input__wrapper {
  background-color: #fff !important;
  color: #333 !important;
  border-color: #dcdfe6 !important;
}

/* 补充日期选择器的禁用样式 */
::v-deep .el-date-editor.is-disabled .el-input__wrapper {
  background-color: #fff !important;
  color: #333 !important;
  border-color: #dcdfe6 !important;
}

/* 确保下拉选择器在禁用状态下的箭头图标颜色正常 */
::v-deep .el-select .el-input.is-disabled .el-input__suffix-inner .el-select__icon {
  color: #c0c4cc !important;
}
</style>
