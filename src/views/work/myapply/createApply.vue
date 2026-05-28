<template>
  <div class="app-container">
    <!-- 添加或修改表单 -->
    <div class="form-container" v-loading="submitLoading">
      <!-- 新增：建议单号栏 + 参照按钮（与MyapplyEdit一致） -->
      <div class="suggestion-number-bar">
        <el-button style="margin-left: 700px; color: #4096ff" @click="openMyapplyModal = true">
          参照
        </el-button>
      </div>

      <el-form
        :model="form"
        :rules="formRules"
        ref="formRef"
        label-width="120px"
        class="form-content"
      >
        <!-- 申请内容区域（原有逻辑不变） -->
        <div class="form-section">
          <h3 class="section-title">*建议内容</h3>
          <el-row :gutter="20">
            <el-col :span="13">
              <el-form-item label="现状" prop="situationDesc">
                <el-input
                  v-model="form.situationDesc"
                  :placeholder="`请描述场景、建议变更前的内容以及影响等信息
举例：
E02，第三方服务费-团购返利，收款方为第三方时，有存在额外的服务费，需业务配合提供对应的合同或协议，共享进行复核`"
                  type="textarea"
                  rows="5"
                  clearable
                  maxlength="1000"
                  show-word-limit
                />
              </el-form-item>
            </el-col>
            <el-col :span="13">
              <el-form-item label="建议方案" prop="proposal">
                <el-input
                  v-model="form.proposal"
                  placeholder="请详细描述建议的方案
举例：
增加”附件5-合同或协议“；附件规范”若涉及第三方额外收取服务费时，需提供；服务费费率与合同或协议一致，共享中心复核计算逻辑准确；“"
                  type="textarea"
                  rows="5"
                  clearable
                  maxlength="1000"
                  show-word-limit
                />
              </el-form-item>
            </el-col>
          </el-row>
          <h3 class="section-title">参考内容</h3>
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="附件">
                <el-button type="primary" icon="Connection" @click="handlefile">上传附件</el-button>
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <el-form-item label="单据号" prop="documentNumber">
                <el-input
                  v-model="form.documentNumber"
                  placeholder="多个单号，用“；”分开"
                  clearable
                />
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <!-- 补充信息区域（原有逻辑不变） -->
        <div class="form-section">
          <h3 class="section-title">*基本信息内容</h3>
          <el-row :gutter="20">
            <el-col :span="6" v-if="user && user.myPost !== '审核员'">
              <el-form-item label="循环名称" prop="loopName">
                <el-select
                  v-model="form.loopName"
                  placeholder="输入相关循环名称 "
                  clearable
                  style="width: 100%"
                >
                  <el-option
                    v-for="dict in cycle_name"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.label"
                  ></el-option>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="6">
              <el-form-item label="建议类型" prop="proposalType">
                <el-select
                  v-model="form.proposalType"
                  placeholder="请选择建议类型 "
                  clearable
                  style="width: 100%"
                >
                  <el-option
                    v-for="dict in suggest_type"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.label"
                  ></el-option>
                </el-select>
              </el-form-item>
            </el-col>

            <el-col :span="6" v-if="['审核标准变更', '作业标准变更'].includes(form.proposalType)">
              <el-form-item label="标准文件名称" prop="stdFileNames">
                <el-select
                  v-model="form.stdFileNames"
                  placeholder="涉及的标准文件名称 "
                  clearable
                  multiple
                  style="width: 100%"
                >
                  <el-option
                    v-for="dict in form.proposalType === '审核标准变更'
                      ? oms_type
                      : jobStdFileOptions"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.label"
                  ></el-option>
                </el-select>
              </el-form-item>
            </el-col>

            <el-col :span="6" v-if="form.proposalType === '审核标准变更'">
              <el-form-item label="内部版本" prop="isInterVersion">
                <el-select
                  v-model="form.isInterVersion"
                  placeholder="请选择是否内部版本 "
                  clearable
                  style="width: 100%"
                >
                  <el-option
                    v-for="dict in common_boolean"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.value"
                  ></el-option>
                </el-select>
              </el-form-item>
            </el-col>

            <el-col :span="12" v-if="form.proposalType === '系统优化建议'">
              <el-form-item label="涉及系统" prop="systemRelated">
                <el-checkbox-group v-model="form.systemRelated" @change="handleSystemChange">
                  <el-checkbox v-for="dict in sj_sys_name" :key="dict.label" :label="dict.label">
                    {{ dict.label }}
                  </el-checkbox>
                </el-checkbox-group>
              </el-form-item>
            </el-col>

            <el-col :span="6" v-if="form.proposalType === '系统优化建议' && showOtherSysInput">
              <el-form-item label="其它系统名称" prop="exterSysname">
                <el-input
                  v-model="form.exterSysname"
                  placeholder="若选择'其他'，请补充系统名称"
                  clearable
                />
              </el-form-item>
            </el-col>

            <el-col :span="6" v-if="form.proposalType === '培训课件建议'">
              <el-form-item label="课件名称" prop="coursewareName">
                <el-select
                  v-model="form.coursewareName"
                  placeholder="课件名称"
                  clearable
                  style="width: 100%"
                >
                  <el-option
                    v-for="dict in coursewareOptions"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.label"
                  ></el-option>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="6" v-if="form.proposalType !== '管理建议'">
              <el-form-item label="变更类型" prop="changeType">
                <el-select
                  v-model="form.changeType"
                  placeholder="请选择变更类型"
                  clearable
                  style="width: 100%"
                >
                  <el-option label="新增" value="0" />
                  <el-option label="修改" value="1" />
                  <el-option label="删除" value="2" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <el-row style="justify-content: flex-end">
          <el-button type="info" plain @click="submitForm">保存</el-button>
          <!-- 控制提交按钮显示/隐藏 -->
          <el-button type="info" plain @click="submitFormTrue" v-if="!hideSubmitBtn"
            >提交</el-button
          >
          <el-button type="info" plain @click="resetForm">重置</el-button>
        </el-row>
      </el-form>
    </div>
  </div>

  <!-- 原有：附件上传弹窗（不变） -->
  <el-dialog v-model="dialogVisible" title="附件上传" width="700px">
    <el-row>
      <el-upload
        ref="uploadRef"
        drag
        class="upload-file"
        action="/prod-api/file/aws-s3/foc-upload"
        :on-success="handleSuccess"
        :on-remove="handleRemove"
        :headers="headers"
        :file-list="fileList"
        :on-preview="handleFileDownload"
      >
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em>,支持上传多个附件</div>
      </el-upload>
    </el-row>
    <template #footer>
      <span class="dialog-footer">
        <el-button type="primary" @click="onSub">确定</el-button>
        <el-button type="primary" @click="end">取消</el-button>
      </span>
    </template>
  </el-dialog>

  <!-- 新增：参照发起弹窗（与MyapplyEdit完全一致） -->
  <el-dialog v-model="openMyapplyModal" title="选择参照的申请单" width="1000px">
    <div
      class="modal-search"
      style="margin-bottom: 16px; display: flex; gap: 10px; align-items: center"
    >
      <el-input
        v-model="myapplySearchKey"
        placeholder="输入建议单号筛选"
        clearable
        style="width: 300px"
        @keyup.enter="getMyapplyList"
      />
      <el-button type="primary" @click="getMyapplyList" style="margin-left: 10px">搜索</el-button>
      <el-button type="default" @click="resetMyapplySearch">重置</el-button>
    </div>

    <el-table
      :data="myapplyList"
      border
      style="width: 100%"
      :header-cell-style="{ textAlign: 'center', backgroundColor: '#f5f7fa' }"
      :cell-style="{ textAlign: 'center' }"
      @row-click="handleMyapplyRowClick"
      :highlight-current-row="true"
      :loading="myapplyListLoading"
    >
      <el-table-column label="序号" type="index" width="60" />
      <el-table-column label="评估结果" prop="billFlag" width="120">
        <template #default="scope">
          <dict-tag :options="suggest_bill" :value="scope.row.billFlag" />
        </template>
      </el-table-column>
      <el-table-column label="提单日期" prop="proposalDate" width="150" />
      <el-table-column label="现状" prop="situationDesc" width="150" show-overflow-tooltip />
      <el-table-column label="建议方案" prop="proposal" width="150" show-overflow-tooltip />
      <el-table-column label="建议单号" prop="suggestionNumber" width="180" show-overflow-tooltip />
    </el-table>

    <el-pagination
      @size-change="handleMyapplyPageSizeChange"
      @current-change="handleMyapplyCurrentPageChange"
      :current-page="myapplyPageParams.currentPage"
      :page-sizes="[10, 20, 50]"
      :page-size="myapplyPageParams.pageSize"
      :total="myapplyTotal"
      layout="total, sizes, prev, pager, next, jumper"
      style="margin-top: 16px; text-align: right"
    />

    <template #footer>
      <span class="dialog-footer">
        <el-button
          @click="((openMyapplyModal = false), (selectedMyapply = null), (myapplySearchKey = ''))"
        >
          取消
        </el-button>
        <el-button type="primary" @click="handleMyapplyConfirm" :disabled="!selectedMyapply">
          确定
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup name="MyapplyCreate">
import { ref, reactive, onMounted, getCurrentInstance, watch, nextTick } from 'vue'
import {
  ElMessage,
  ElMessageBox,
  ElInput,
  ElForm,
  ElFormItem,
  ElRow,
  ElCol,
  ElSelect,
  ElOption,
  ElButton,
  ElLoading,
  ElTag,
  ElPagination
} from 'element-plus'
import {
  addMyapply,
  getMyapply,
  updateMyapply,
  listMyapply,
  submitMyapply,
  listMyapplyCan
} from '@/api/work/myapply'
import { useRoute, useRouter } from 'vue-router'
import { getUserProfile, filedownload } from '@/api/system/user'
import { getToken } from '@/utils/auth'
import { useSuggestSelectOptions } from '@/composables/useSuggestSelectOptions'

// 路由与组件实例
const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const uploadRef = ref(null)
const { proxy } = getCurrentInstance()
const headers = ref({ Authorization: `Bearer ${getToken()}` })

// 控制提交按钮显示/隐藏（OldId/NewId/recordId任一有值则隐藏）
const hideSubmitBtn = ref(false)

// 字典定义
const {
  suggest_type,
  oms_type,
  sj_sys_name,
  cycle_name,
  common_boolean,
  suggest_bill
} = proxy.useDict(
  'suggest_type',
  'oms_type',
  'sj_sys_name',
  'cycle_name',
  'common_boolean',
  'suggest_bill'
)

const { jobStdFileOptions, coursewareOptions, loadSuggestSelectOptions } = useSuggestSelectOptions()

// 表单基础数据
const form = reactive({
  id: null,
  suggestionNumber: null,
  ownerId: null,
  applicant: null,
  applicantDept: null,
  applicantDeptId: null,
  applicantGroup: null,
  applicantUsercode: null,
  relateSuggestionNumber: null,
  situationDesc: null,
  proposal: null,
  proposalDate: null,
  processNumber: null,
  documentNumber: null,
  samplingTaskNo: null,
  loopName: null,
  proposalType: null,
  stdFileName: null,
  stdFileNames: [],
  changeType: null,
  systemRelated: [],
  exterSysname: null,
  coursewareName: null,
  isInterVersion: null,
  jiraNo: null,
  dueDate: null,
  remark: null,
  version: 0,
  suggestions: []
})

// 表单校验规则
const formRules = ref({
  situationDesc: [{ required: true, message: '请描述当前现状', trigger: 'blur' }],
  proposal: [{ required: true, message: '请填写建议方案', trigger: 'blur' }],
  proposalType: [{ required: true, message: '请选择建议类型', trigger: 'change' }],
  changeType: [{ required: true, message: '请选择变更类型', trigger: 'change' }],
  loopName: [{ required: true, message: '请填写循环名称', trigger: 'blur' }]
})

// 基础变量
const submitLoading = ref(false)
const user = ref({})
const dialogVisible = ref(false)
const fileList = ref([])
const showOtherSysInput = ref(false)
const isInitializing = ref(false)

// 参照弹窗相关变量
const openMyapplyModal = ref(false)
const myapplyList = ref([])
const myapplyTotal = ref(0)
const myapplySearchKey = ref('')
const selectedMyapply = ref(null)
const myapplyListLoading = ref(false)
const isRefInit = ref(false)
const myapplyPageParams = reactive({
  currentPage: 1,
  pageSize: 20
})

// -------------------------- 工具函数（平级定义，无嵌套） --------------------------
// 重置表单
const resetForm = () => {
  formRef.value.resetFields()
  form.systemRelated = []
  form.suggestions = []
  fileList.value = []
  showOtherSysInput.value = false
}

// 处理系统选择变更
const handleSystemChange = (selectedValues) => {
  showOtherSysInput.value = selectedValues.includes('其他')
  if (!showOtherSysInput.value) {
    form.exterSysname = ''
  }
}

// 附件上传相关
function handlefile() {
  dialogVisible.value = true
}
function onSub() {
  dialogVisible.value = false
}
function end() {
  dialogVisible.value = false
}

// 1. 上传成功回调（核心修改点）
// 接收 response, file, fileList 三个参数
function handleSuccess(response, file, fileListArr) {
  if (response.data && response.data.length > 0) {
    const resFile = response.data[0]
    file.url = resFile.fileUrl
    file.name = resFile.fileName
    fileList.value.push(resFile)
  } else {
    console.error('No data received or data is empty')
  }
}

// 2. 文件移除回调
// 组件会返回最新的文件列表，直接覆盖即可
function handleRemove(file, fileListArr) {
  fileList.value = fileListArr
}

// 3. 点击文件下载回调（无需改动）
const handleFileDownload = (file) => {
  if (!file.url) {
    ElMessage.warning('文件下载地址不存在，无法下载')
    return
  }
  window.open(file.url, '_blank')
}

// 表单保存
function submitForm() {
  formRef.value.validate((valid) => {
    if (!valid) {
      ElMessage.error('请完整填写所有必填项后保存')
      return
    }

    const data = []
    for (let i = 0; i < fileList.value.length; i++) {
      data.push({ url: JSON.stringify(fileList.value[i]) })
    }
    form.suggestions = data

    if (Array.isArray(form.systemRelated)) {
      form.systemRelated = form.systemRelated.join(',')
    }

    addMyapply(form)
      .then((response) => {
        if (response.code === 200) {
          // 1. 从后端响应中提取生成的suggestionNumber
          const suggestionNumber = response.suggestionNumber;
          // 2. 固定设置evaluatorResult为0
          const evaluatorResult = 0;

          ElMessage.success('保存成功')
          const initProcessNumber = route.query.processNumber
          const { origin } = route.query
          const { OldId } = route.query
          const { NewId } = route.query
          const { recordId } = route.query
          const { identity } = route.query
          const { taskId } = route.query
          const { taskNodeId } = route.query
          const { createByOa } = route.query
          const { createByTxt } = route.query
          const { createTimeOa } = route.query
          setTimeout(() => {
            if (initProcessNumber) {
              if (OldId) {
                router.push({ path: `/work/FlawpendingAppeal/auditFlawpendingAppeal/${OldId}` })
              } else if (NewId) {
                router.push({ path: `/work/FlawpendingAppeal/auditSecondpendingAppeal/${NewId}` })
              } else if (recordId) {
                router.push({
                  path: `/work/FlawpendingAppeal/leaderAuditFlawpendingAppeal/${recordId}/${identity}/${initProcessNumber}/${taskId}/${taskNodeId}/${createByOa}/${createByTxt}/${createTimeOa}`
                })
              }
            } else if (origin === 'qualitySampling') {
              router.go(-1)
            } else {
              // 3. 跳转时携带后端返回的suggestionNumber和固定的evaluatorResult=0
              router.push({
                path: '/work/mysuggest/editApply',
                query: {
                  suggestionNumber: suggestionNumber, // 后端返回的编号
                  evaluatorResult: evaluatorResult    // 固定为0
                }
              })
            }
          }, 2000)
        } else {
          ElMessage.error(`保存失败：状态码${response.code}`)
        }
      })
      .catch((error) => {
        console.log('接口调用失败，错误信息：', error)
        // 优化：展示具体的错误信息（兼容后端两种失败格式）
        const errorMsg = error.response?.data?.msg || error.response?.data?.message || '保存失败';
        ElMessage.error(errorMsg)
      })
  })
}

// 表单提交
function submitFormTrue() {
  // 先进行表单校验
  formRef.value.validate((valid) => {
    if (!valid) {
      ElMessage.error('请完整填写所有必填项后提交')
      return
    }

    const data = []
    for (let i = 0; i < fileList.value.length; i++) {
      data.push({ url: JSON.stringify(fileList.value[i]) })
    }
    form.suggestions = data

    if (Array.isArray(form.systemRelated)) {
      form.systemRelated = form.systemRelated.join(',')
    }
    form.sign = '0'
    submitMyapply(form)
      .then((response) => {
        if (response.code === 200) {
          ElMessage.success('提交成功')
          setTimeout(() => {
            router.push({ path: '/work/mysuggest/myapply' })
          }, 2000)
        } else {
          ElMessage.error(`提交失败：状态码${response.code}`)
        }
      })
      .catch((error) => {
        console.log('接口调用失败，错误信息：', error)
        ElMessage.error('提交失败')
      })
  })
}

// 参照弹窗 - 获取申请单列表
const getMyapplyList = async () => {
  try {
    myapplyListLoading.value = true
    const params = {
      pageNum: myapplyPageParams.currentPage,
      pageSize: myapplyPageParams.pageSize,
      suggestionNumber: myapplySearchKey.value,
      billFlag: '1',
      evaluatorResult: '3'
    }
    const response = await listMyapplyCan(params)
    myapplyList.value = response.rows || []
    myapplyTotal.value = response.total || 0
  } catch (error) {
    ElMessage.error(`获取申请单列表失败：${error.message || '网络错误'}`)
    myapplyList.value = []
    myapplyTotal.value = 0
  } finally {
    myapplyListLoading.value = false
  }
}

// 参照弹窗 - 重置搜索
const resetMyapplySearch = () => {
  myapplySearchKey.value = ''
  myapplyPageParams.currentPage = 1
  getMyapplyList()
}

// 参照弹窗 - 点击行选中
const handleMyapplyRowClick = (row) => {
  selectedMyapply.value = row
}

// 参照弹窗 - 分页条数变更
const handleMyapplyPageSizeChange = (pageSize) => {
  myapplyPageParams.pageSize = pageSize
  myapplyPageParams.currentPage = 1
  getMyapplyList()
}

// 参照弹窗 - 当前页变更
const handleMyapplyCurrentPageChange = (currentPage) => {
  myapplyPageParams.currentPage = currentPage
  getMyapplyList()
}

// 参照弹窗 - 确认赋值
const handleMyapplyConfirm = () => {
  if (!selectedMyapply.value) return
  const selected = selectedMyapply.value
  isRefInit.value = true

  try {
    form.proposalType = selected.proposalType || null
    form.loopName = selected.loopName || null
    form.documentNumber = selected.documentNumber || null
    form.situationDesc = selected.situationDesc || null
    form.proposal = selected.proposal || null
    form.systemRelated = selected.systemRelated
      ? selected.systemRelated.split(',').filter((item) => item.trim() !== '')
      : []
    form.changeType = selected.changeType || null
    form.exterSysname = selected.exterSysname || null
    form.coursewareName = selected.coursewareName || null
    form.isInterVersion = selected.isInterVersion != null ? String(selected.isInterVersion) : ''
    form.stdFileNames = processCurrentNodeId(selected.stdFileName)
    form.relateSuggestionNumber = selected.suggestionNumber || null
  } catch (error) {
    console.error('参照赋值报错：', error)
    form.systemRelated = []
  }

  nextTick(() => {
    isRefInit.value = false
  })

  openMyapplyModal.value = false
  selectedMyapply.value = null
  myapplySearchKey.value = ''
  ElMessage.success('参照数据已加载')
}

// 获取用户信息
function getUserInfo() {
  getUserProfile().then((response) => {
    user.value = response.data
    form.applicant = user.value.userName
    form.applicantDept = user.value.myDept
    form.applicantGroup = user.value.myTeam
    form.applicantUsercode = user.value.userCode
  })
}

function processCurrentNodeId(value) {
  if (Array.isArray(value)) {
    return value
  }
  if (typeof value === 'string' && value.trim() !== '') {
    return value
      .split(/;|,/)
      .map((v) => v.trim())
      .filter(Boolean)
  }
  return []
}

// 从复制ID初始化表单
const initFromCopyData = async (id) => {
  try {
    isInitializing.value = true
    fileList.value = []
    form.suggestions = []
    showOtherSysInput.value = false
    form.stdFileName = null
    form.stdFileNames = []
    const response = await getMyapply(id)
    const originData = response.data || {}
    form.proposalType = originData.proposalType || null

    await nextTick()
    form.stdFileNames = processCurrentNodeId(originData.stdFileName)

    Object.assign(form, {
      id: null,
      suggestionNumber: null,
      relateSuggestionNumber: null,
      situationDesc: originData.situationDesc || null,
      proposal: originData.proposal || null,
      documentNumber: originData.documentNumber || null,
      loopName: originData.loopName || null,
      isInterVersion: originData.isInterVersion != null ? String(originData.isInterVersion) : '',
      changeType: originData.changeType || null,
      coursewareName: originData.coursewareName || null,
      systemRelated: originData.systemRelated
        ? originData.systemRelated.split(',').filter(Boolean)
        : [],
      exterSysname: originData.exterSysname || null,
      proposalDate: originData.proposalDate || new Date().toISOString().split('T')[0],
      version: 0
    })

    nextTick(() => {
      isInitializing.value = false
    })
    ElMessage.success('参照发起成功，已复制原数据')
  } catch (error) {
    ElMessage.error(`参照发起失败：${error.message || '未知错误'}`)
  } finally {
    isInitializing.value = false
  }
}

// 页面初始化
onMounted(async () => {
  await loadSuggestSelectOptions()
  getUserInfo()
  const copyId = route.query.id
  if (copyId) {
    await initFromCopyData(copyId)
  }
  const { processNumber } = route.query
  if (processNumber && processNumber.trim() !== '') {
    form.processNumber = processNumber
  }

  const { documentNumber } = route.query
  if (documentNumber && documentNumber.trim() !== '') {
    form.documentNumber = documentNumber
  }

  const { samplingTaskNo } = route.query
  if (samplingTaskNo && samplingTaskNo.trim() !== '') {
    form.samplingTaskNo = samplingTaskNo
  }

  // 初始化提交按钮显示状态
  const { OldId, NewId, recordId, quaId } = route.query
  hideSubmitBtn.value = !!OldId || !!NewId || !!recordId || !!quaId
})

// 监听建议类型变化
watch(
  () => form.proposalType,
  (newType) => {
    if (isInitializing.value || isRefInit.value) return
    showOtherSysInput.value = false
    form.systemRelated = []
    form.exterSysname = null
    // form.stdFileName = null
    form.stdFileNames = []
    form.isInterVersion = null
    form.coursewareName = null
    form.changeType = null
  }
)

// 监听参照弹窗打开
watch(
  () => openMyapplyModal.value,
  (isOpen) => {
    if (isOpen) {
      myapplyPageParams.currentPage = 1
      myapplySearchKey.value = ''
      selectedMyapply.value = null
      getMyapplyList()
    }
  }
)
</script>

<style lang="scss" scoped>
/* 基础样式 */
.app-container {
  padding: 20px;
  background-color: #fff;
  min-height: calc(100vh - 120px);
}

/* 建议单号栏样式 */
.suggestion-number-bar {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;

  .label {
    font-weight: 500;
    color: #333;
    margin-right: 10px;
  }

  .number {
    color: #4096ff;
    font-size: 14px;
  }

  .placeholder {
    color: #999;
  }
}

/* 表单容器样式 */
.form-container {
  background-color: #fafafa;
  padding: 24px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

/* 表单分区样式 */
.form-section {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px dashed #e5e7eb;

  &:last-child {
    border-bottom: none;
    margin-bottom: 16px;
    padding-bottom: 0;
  }
}

/* 分区标题样式 */
.section-title {
  font-size: 16px;
  font-weight: 500;
  color: #1f2937;
  margin-bottom: 16px;
  display: flex;
  align-items: center;

  &::before {
    content: '';
    display: inline-block;
    width: 4px;
    height: 16px;
    background-color: #4096ff;
    margin-right: 8px;
    border-radius: 2px;
  }
}

/* 提交按钮组样式 */
.submit-group {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
  padding-right: 16px;

  .el-button {
    margin: 0 0 0 8px;
  }
}

/* 参照弹窗样式 */
::v-deep(.el-dialog__body) {
  padding: 20px;
  max-height: 60vh;
  overflow-y: auto;
}

/* 附件上传样式 */
.upload-file {
  margin-top: 10px;
}

/* 响应式适配 */
@media (max-width: 768px) {
  .el-col {
    &:not(.el-col-24) {
      width: 100% !important;
    }
  }

  .submit-group {
    flex-direction: column;
    align-items: stretch;

    .el-button {
      width: 100%;
      margin: 8px 0 !important;
    }
  }

  .suggestion-number-bar {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  ::v-deep(.el-dialog) {
    width: 95% !important;
  }
}
</style>
