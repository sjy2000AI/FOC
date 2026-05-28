<template>
  <div class="app-container">
    <!-- 添加或修改表单 -->
    <div class="form-container" v-loading="submitLoading">
      <div class="suggestion-number-bar">
        <!-- 信息容器：用 Flex 包裹所有信息项 -->
        <div class="info-group">
          <span class="label">建议单号：</span>
          <span class="number" v-if="form.suggestionNumber">{{ form.suggestionNumber }}</span>
          <span class="number placeholder" v-else>暂无建议单号</span>

          <span class="label">申请人：</span>
          <span class="number" v-if="form.applicant">{{ form.applicant }}</span>
          <span class="number placeholder" v-else>暂无申请人</span>

          <span class="label">申请人部门：</span>
          <span class="number" v-if="form.applicantDept">{{ form.applicantDept }}</span>
          <span class="number placeholder" v-else>暂无申请人部门</span>

          <span class="label">申请人组别：</span>
          <span class="number" v-if="form.applicantGroup">{{ form.applicantGroup }}</span>
          <span class="number placeholder" v-else>暂无申请人组别</span>
        </div>

        <!-- 参照按钮：用 margin-left: auto 推到最右侧 -->
        <el-button
          class="refer-btn"
          @click="
            openMyapplyModal = true
            getMyapplyList()
          "
          :disabled="isViewOnly"
        >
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
        <!-- 基本信息区域 -->
        <div class="form-section">
          <h3 class="section-title">*基本信息内容</h3>
          <el-row :gutter="20">
            <el-col :span="6">
              <el-form-item label="建议类型" prop="proposalType">
                <el-select
                  v-model="form.proposalType"
                  placeholder="请选择建议类型 "
                  clearable
                  disabled
                  style="width: 100%"
                  :disabled="isViewOnly"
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
            <el-col :span="6">
              <el-form-item label="业务板块" prop="demandCode">
                <el-select
                  v-model="form.demandCode"
                  placeholder="请选择业务板块 "
                  clearable
                  style="width: 100%"
                >
                  <el-option
                    v-for="dict in demand_code"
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
                  disabled
                  style="width: 100%"
                  :disabled="isViewOnly"
                >
                  <el-option label="新增" value="0" />
                  <el-option label="修改" value="1" />
                  <el-option label="删除" value="2" />
                </el-select>
              </el-form-item>
            </el-col>
            <!-- 标准文件名称 -->
            <el-col :span="6" v-if="['审核标准变更', '作业标准变更'].includes(form.proposalType)">
              <el-form-item label="标准文件名称" prop="stdFileNames">
                <el-select
                  v-model="form.stdFileNames"
                  placeholder="涉及的标准文件名称 "
                  clearable
                  filterable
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
            <!-- 内部版本 -->
            <el-col :span="6" v-if="form.proposalType === '审核标准变更'">
              <el-form-item label="内部版本" prop="isInterVersion">
                <el-select
                  v-model="form.isInterVersion"
                  placeholder="请选择是否内部版本 "
                  clearable
                  disabled
                  style="width: 100%"
                  :disabled="isViewOnly"
                >
                  <el-option
                    v-for="dict in isInterVersionOptions"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.value"
                  ></el-option>
                </el-select>
              </el-form-item>
            </el-col>
            <!-- 涉及系统 -->
            <el-col :span="12" v-if="form.proposalType === '系统优化建议'">
              <el-form-item label="涉及系统" prop="systemRelated">
                <el-checkbox-group
                  v-model="form.systemRelated"
                  @change="handleSystemChange"
                  :disabled="isViewOnly"
                >
                  <el-checkbox v-for="dict in sj_sys_name" :key="dict.label" :label="dict.label">
                    {{ dict.label }}
                  </el-checkbox>
                </el-checkbox-group>
              </el-form-item>
            </el-col>
            <!-- 其它系统名称 -->
            <el-col :span="6" v-if="form.proposalType === '系统优化建议' && showOtherSysInput">
              <el-form-item label="其它系统名称" prop="exterSysname">
                <el-input
                  v-model="form.exterSysname"
                  placeholder="若选择'其他'，请补充系统名称"
                  clearable
                  :disabled="isViewOnly"
                />
              </el-form-item>
            </el-col>
            <!-- 课件名称 -->
            <el-col :span="6" v-if="form.proposalType === '培训课件建议'">
              <el-form-item label="课件名称" prop="coursewareName">
                <el-select
                  v-model="form.coursewareName"
                  placeholder="课件名称"
                  clearable
                  filterable
                  style="width: 100%"
                  :disabled="isViewOnly"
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
        </div>

        <!-- 建议内容区域 -->
        <div class="form-section">
          <h3 class="section-title">*建议内容</h3>
          <el-row :gutter="20">
            <el-col :span="13">
              <el-form-item label="现状" prop="situationDesc">
                <el-input
                  v-model="form.situationDesc"
                  disabled
                  placeholder="请描述场景、建议变更前的内容以及影响等信息"
                  type="textarea"
                  rows="5"
                  clearable
                  :disabled="isViewOnly"
                />
              </el-form-item>
            </el-col>
            <el-col :span="13">
              <el-form-item label="建议方案" prop="proposal">
                <el-input
                  v-model="form.proposal"
                  disabled
                  placeholder="请详细描述建议的方案"
                  type="textarea"
                  rows="5"
                  clearable
                  :disabled="isViewOnly"
                />
              </el-form-item>
            </el-col>
          </el-row>
          <h3 class="section-title">参考内容</h3>
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="附件">
                <el-button
                  type="primary"
                  icon="Connection"
                  @click="handlefile"
                  :disabled="isViewOnly"
                >
                  查看附件
                </el-button>
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <el-form-item label="单据号" prop="documentNumber">
                <el-input
                  v-model="form.documentNumber"
                  placeholder="多个单号，用“；”分开"
                  clearable
                  disabled
                  :disabled="isViewOnly"
                />
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <!-- 驳回原因展示模块 -->
        <div class="form-section" v-if="form.rejectionReasonSecond">
          <h3 class="section-title">第二节点驳回原因</h3>
          <el-row :gutter="20">
            <el-col :span="13">
              <el-form-item label="驳回原因">
                <el-input
                  v-model="form.rejectionReasonSecond"
                  type="textarea"
                  rows="5"
                  disabled
                  placeholder="无驳回原因"
                />
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <!-- 操作按钮区域 -->
        <el-row style="justify-content: flex-end; margin-bottom: 20px">
          <!-- 同意按钮：仅负责展开评审区域 -->
          <el-button
            type="success"
            plain
            @click="
              showReviewSection = true
              showRejectSection = false
            "
            v-if="!isViewOnly && !hasCurrentUrl && !showReviewSection"
          >
            同意
          </el-button>
          <!-- 驳回按钮：仅负责展开驳回区域 -->
          <el-button
            type="danger"
            plain
            @click="
              showRejectSection = true
              showReviewSection = false
            "
            v-if="!isViewOnly && !showRejectSection"
          >
            驳回
          </el-button>
        </el-row>

        <!-- 标准变更评审内容区域（默认隐藏，点击同意后展开） -->
        <div class="form-section review-section" v-if="showReviewSection">
          <h3 class="section-title">*标准变更评审内容</h3>
          <!-- 现状背景 -->
          <el-row :gutter="22">
            <el-col :span="24">
              <el-form-item label="背景" prop="background">
                <editor v-model="form.background" :min-height="192" :disabled="isViewOnly" />
              </el-form-item>
            </el-col>
          </el-row>
          <!-- 变更内容总结 -->
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="变更内容总结" prop="changeSummary">
                <editor v-model="form.changeSummary" :min-height="192" :disabled="isViewOnly" />
              </el-form-item>
            </el-col>
          </el-row>
          <!-- 相关评估结果 -->
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="相关评估结果" prop="relatedResult">
                <editor v-model="form.relatedResult" :min-height="192" :disabled="isViewOnly" />
              </el-form-item>
            </el-col>
          </el-row>

          <!-- 确认提交按钮：仅负责执行表单提交逻辑 -->
          <el-row style="justify-content: flex-end; margin-top: 10px">
            <el-button
              type="default"
              plain
              @click="showReviewSection = false"
              style="margin-right: 10px"
              v-if="!isViewOnly"
            >
              收起
            </el-button>
            <el-button
              type="success"
              plain
              @click="submitRealForm"
              :loading="submitLoading"
              v-if="!isViewOnly"
            >
              提交
            </el-button>
          </el-row>
        </div>

        <!-- 驳回原因填写区域（默认隐藏，点击驳回后展开） -->
        <div class="form-section reject-section" v-if="showRejectSection">
          <h3 class="section-title">*评估驳回原因</h3>
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="驳回原因" prop="rejectionReason">
                <el-input
                  v-model="form.rejectionReason"
                  placeholder="请详细描述驳回的原因及依据"
                  type="textarea"
                  rows="6"
                  clearable
                  :disabled="isViewOnly"
                />
              </el-form-item>
            </el-col>
          </el-row>

          <!-- 驳回操作按钮 -->
          <el-row style="justify-content: flex-end; margin-top: 10px">
            <el-button
              type="default"
              plain
              @click="showRejectSection = false"
              style="margin-right: 10px"
              v-if="!isViewOnly"
            >
              收起
            </el-button>
            <el-button
              type="danger"
              plain
              @click="submitRejectForm"
              :loading="submitLoading"
              v-if="!isViewOnly"
            >
              提交
            </el-button>
          </el-row>
        </div>
      </el-form>
    </div>
  </div>

  <!-- 附件上传弹窗 -->
  <el-dialog
    v-model="dialogVisible"
    title="查看附件"
    width="800px"
    :close-on-click-modal="false"
    :disabled="isViewOnly"
  >
    <el-row>
      <div style="margin-bottom: 16px; font-weight: bold; font-size: 14px">当前附件</div>
      <el-table
        :data="form.suggestions"
        style="width: 100%"
        border
        :header-cell-style="{ textAlign: 'center' }"
        :cell-style="{ textAlign: 'center' }"
      >
        <el-table-column label="文件名" width="350">
          <template #default="scope">
            {{ JSON.parse(scope.row.url).fileName }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170"> </el-table-column>
        <el-table-column prop="createBy" label="创建人"> </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button type="success" @click="filedownloads(scope.row)">下载</el-button>
            <el-button type="danger" @click="del(scope.row)" :disabled="isViewOnly">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-row>
    <template #footer>
      <span class="dialog-footer">
        <el-button type="primary" @click="end" :disabled="isViewOnly"> 取消 </el-button>
      </span>
    </template>
  </el-dialog>

  <!-- 参照发起弹窗 -->
  <el-dialog v-model="openMyapplyModal" width="1000px" :disabled="isViewOnly">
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
        :disabled="isViewOnly"
      />
      <el-button
        type="primary"
        @click="getMyapplyList"
        style="margin-left: 10px"
        :disabled="isViewOnly"
      >
        搜索
      </el-button>
      <el-button type="default" @click="resetMyapplySearch" :disabled="isViewOnly">
        重置
      </el-button>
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
      :disabled="isViewOnly"
    />
    <template #footer>
      <span class="dialog-footer">
        <el-button
          @click="
            openMyapplyModal = false
            selectedMyapply = null
            myapplySearchKey = ''
          "
          :disabled="isViewOnly"
        >
          取消
        </el-button>
        <el-button
          type="primary"
          @click="handleMyapplyConfirm"
          :disabled="!selectedMyapply || isViewOnly"
        >
          确定
        </el-button>
      </span>
    </template>
  </el-dialog>

  <!-- 作废原因弹窗 -->
  <el-dialog v-model="deleteReasonModal" title="填写作废原因" width="500px">
    <el-input
      v-model="form.deletedReason"
      type="textarea"
      :rows="5"
      placeholder="请详细填写作废原因"
      style="width: 100%; margin-bottom: 16px"
    ></el-input>
    <template #footer>
      <el-button @click="deleteReasonModal = false">取消</el-button>
      <el-button type="primary" @click="confirmDelete">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup name="MyapplyAudit">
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
  ElPagination,
  ElDialog,
  ElUpload,
  ElDescriptions,
  ElTable,
  ElTableColumn,
  ElCheckbox,
  ElCheckboxGroup
} from 'element-plus'
import { agreeAutoProcess } from '@//api/work/flawpending'
import VXETable from 'vxe-table'
import {
  updateMyapply,
  getMyapplySuggestion,
  delFile,
  delMyapply,
  listMyapply,
  getTodoByRequestId,
  updateAction9,
  saveOrUpdateTurnoverNode
} from '@/api/work/myapply'
import { useRoute, useRouter } from 'vue-router'
import { filedownload, getUserProfile } from '@/api/system/user'
import { getToken } from '@/utils/auth'
import DictTag from '@/components/DictTag/index.vue'
import { useSuggestSelectOptions } from '@/composables/useSuggestSelectOptions'

// 路由与组件实例
const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const uploadRef = ref(null)
const { proxy } = getCurrentInstance()

// 基础变量
const isInterVersionOptions = ref([
  { value: 0, label: '否' },
  { value: 1, label: '是' }
])
const headers = ref({ Authorization: `Bearer ${getToken()}` })
const isViewOnly = ref(false)
const hasCurrentUrl = ref(!!route.query.currentUrl)
const {
  demand_code,
  suggest_type,
  oms_type,
  sj_sys_name,
  cycle_name,
  common_isnot,
  evaluator_result,
  suggest_bill
} = proxy.useDict(
  'demand_code',
  'suggest_type',
  'oms_type',
  'sj_sys_name',
  'cycle_name',
  'common_isnot',
  'evaluator_result',
  'suggest_bill'
)

const { jobStdFileOptions, coursewareOptions, loadSuggestSelectOptions } = useSuggestSelectOptions()
const user = ref({})

const nickName = ref('')
const userName = ref('')
// 表单数据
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
  loopName: null,
  proposalType: null,
  proposalTypeCode: null,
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
  demandCode: null,
  version: 0,
  suggestions: [],
  deletedReason: '',
  background: '', // 评审-现状背景
  changeSummary: '', // 评审-变更内容总结
  relatedResult: '', // 评审-相关评估结果
  rejectionReason: '', // 驳回原因
  createBy: null,
  flowInstanceId: null,
  evaluator: null,
  evaluatorDate: null,
  billFlag: null
})

// 表单验证规则（新增驳回原因必填规则）
const formRules = ref({
  applicant: [{ required: true, message: '请输入申请人姓名', trigger: 'blur' }],
  applicantDept: [{ required: true, message: '请输入申请人部门', trigger: 'blur' }],
  situationDesc: [{ required: true, message: '请描述当前现状', trigger: 'blur' }],
  proposal: [{ required: true, message: '请填写建议方案', trigger: 'blur' }],
  proposalDate: [{ required: true, message: '请选择提单日期', trigger: 'change' }],
  proposalType: [{ required: true, message: '请选择建议类型', trigger: 'change' }],
  background: [{ required: true, message: '请填写现状背景', trigger: 'blur' }],
  changeSummary: [{ required: true, message: '请填写变更内容总结', trigger: 'blur' }],
  relatedResult: [{ required: true, message: '请填写相关评估结果', trigger: 'blur' }],
  rejectionReason: [{ required: true, message: '请填写驳回原因', trigger: 'blur' }],
  demandCode: [{ required: true, message: '请选择业务板块', trigger: 'change' }]
})

// 状态变量
const submitLoading = ref(false)
const dialogVisible = ref(false)
const fileList = ref([])
const showOtherSysInput = ref(false)
const isInitializing = ref(false)
const showReviewSection = ref(false) // 控制评审区域显示/隐藏
const showRejectSection = ref(false) // 控制驳回区域显示/隐藏

// 参照发起相关变量
const openMyapplyModal = ref(false)
const myapplyList = ref([])
const myapplyTotal = ref(0)
const myapplySearchKey = ref('')
const selectedMyapply = ref(null)
const myapplyListLoading = ref(false)
const myapplyPageParams = reactive({
  currentPage: 1,
  pageSize: 20
})

// 作废相关变量
const deleteReasonModal = ref(false)

// 新增：存储待办信息的响应式变量
const flowTodoInfo = ref({
  taskId: '',
  nodeId: '',
  nodeName: ''
})

/**
 * 安全的 Base64+URI 解码函数（替代废弃的 escape/unescape）
 * @param {string} base64Str - 待解码的 Base64 字符串
 * @returns {string} 解码后的字符串（兜底空值/错误）
 */
const safeDecodeBase64Uri = (base64Str) => {
  if (!base64Str) return ''
  try {
    // 补全 Base64 填充符，避免 atob 解码失败
    const paddedBase64 = base64Str.padEnd((base64Str.length + 3) & ~3, '=')
    // Base64 解码
    const decodedStr = window.atob(paddedBase64)
    // 标准 URI 解码（二进制转 UTF-8，避免非法字符）
    return decodeURIComponent(
      Array.prototype.map
        .call(decodedStr, (c) => {
          return `%${`00${c.charCodeAt(0).toString(16)}`.slice(-2)}`
        })
        .join('')
    )
  } catch (error) {
    console.warn('Base64解码失败：', error, '原始数据：', base64Str)
    return base64Str // 兜底返回原始值，避免页面崩溃
  }
}
/**
 * 安全的 Base64+URI 编码函数（替代废弃的 unescape）
 * @param {string} str - 待编码的字符串
 * @returns {string} 编码后的 Base64 字符串（兜底空值/错误）
 */
const safeEncodeBase64Uri = (str) => {
  if (!str) return ''
  try {
    // 标准编码流程：UTF-8 → Base64
    return window.btoa(unescape(encodeURIComponent(str)))
  } catch (error) {
    console.warn('Base64编码失败：', error, '原始数据：', str)
    return ''
  }
}
// 页面初始化
onMounted(async () => {
  await loadSuggestSelectOptions()
  const { suggestionNumber, evaluatorResult: rawEvaluatorResult } = route.query

  // 处理仅查看模式
  let isView = false
  if (rawEvaluatorResult !== undefined && rawEvaluatorResult !== null) {
    const resultArray = Array.isArray(rawEvaluatorResult)
      ? rawEvaluatorResult
      : [rawEvaluatorResult]
    const parsedResults = resultArray.map((item) => {
      if (item === '' || item === null || isNaN(Number(item))) return 0
      return Number(item)
    })
    isView = parsedResults.some((result) => result !== 0)
  }

  await nextTick()
  isViewOnly.value = isView

  // 加载表单数据
  if (suggestionNumber) {
    await initFromCopyData(suggestionNumber)
  }

  // 监听currentUrl变化
  watch(
    () => route.query.currentUrl,
    (newVal) => {
      hasCurrentUrl.value = !!newVal
    },
    { immediate: true }
  )
})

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
const initFromCopyData = async (suggestionNumber) => {
  try {
    isInitializing.value = true
    fileList.value = []
    form.suggestions = []
    showOtherSysInput.value = false
    form.stdFileName = null
    form.stdFileNames = []
    const response = await getMyapplySuggestion(suggestionNumber)
    const originData = response.data || {}
    form.proposalType = originData.proposalType || ''

    await nextTick()
    form.stdFileNames = processCurrentNodeId(originData.stdFileName)

    Object.assign(form, {
      id: originData.id,
      suggestionNumber: originData.suggestionNumber,
      applicant: originData.applicant,
      applicantDept: originData.applicantDept,
      applicantGroup: originData.applicantGroup,
      relateSuggestionNumber: originData.relateSuggestionNumber || null,
      situationDesc: originData.situationDesc || '',
      proposal: originData.proposal || '',
      documentNumber: originData.documentNumber || '',
      processNumber: originData.processNumber || '',
      loopName: originData.loopName || '',
      isInterVersion: originData.isInterVersion ?? '',
      changeType: originData.changeType || '',
      demandCode: originData.demandCode || '',
      coursewareName: originData.coursewareName || '',
      systemRelated: originData.systemRelated
        ? originData.systemRelated.split(',').filter(Boolean)
        : [],
      exterSysname: originData.exterSysname || '',
      proposalDate: originData.proposalDate || new Date().toISOString().split('T')[0],
      version: 0,
      createBy: originData.createBy || '',
      flowInstanceId: originData.flowInstanceId || '',
      rejectionReasonSecond: originData.rejectionReasonSecond || '',
      suggestions: originData.suggestions || [],
      evaluatorResult: originData.evaluatorResult || 0,
      proposalTypeCode: originData.proposalTypeCode
    })

    form.background = safeDecodeBase64Uri(originData.background)
    form.changeSummary = safeDecodeBase64Uri(originData.changeSummary)
    form.relatedResult = safeDecodeBase64Uri(originData.relatedResult)
    // 3. 调用待办查询接口（判断createBy和flowInstanceId是否存在）
    const { flowInstanceId } = form
    if (flowInstanceId) {
      try {
        // 调用接口，传入createBy(adAccount)和flowInstanceId(targetRequestId)
        const todoResponse = await getTodoByRequestId(flowInstanceId)
        console.log('111', todoResponse)
        // 从响应中获取待办数据（根据后端返回结构调整，通常在data中）
        const todoData = todoResponse || {}
        // 提取rows数组的第一个元素，若无则设为空对象
        const firstRow = todoData.rows && todoData.rows.length > 0 ? todoData.rows[0] : {}
        console.log('2222', firstRow)
        // 提取并存储三个关键值
        flowTodoInfo.value = {
          taskId: firstRow.taskId || '',
          nodeId: firstRow.nodeId || '',
          nodeName: firstRow.nodeName || ''
        }
        console.log('获取到的待办信息：', flowTodoInfo.value)
      } catch (todoError) {
        ElMessage.warning(`获取待办信息失败：${todoError.message || '未知错误'}`)
        // 待办查询失败不阻断主流程，仅提示
        flowTodoInfo.value = { taskId: '', nodeId: '', nodeName: '' }
      }
    } else {
      ElMessage.warning('创建人或流程实例ID为空，无法查询待办信息')
    }
  } catch (error) {
    ElMessage.error(`跳转失败：${error.message || '未知错误'}`)
  } finally {
    isInitializing.value = false
  }

  // 获取用户初始化信息
  getUserInfo()
}

const formatCurrentTime = () => {
  const date = new Date()
  // 补零：当数字小于10时，前面加0（如 9 → "09"）
  const padZero = (num) => num.toString().padStart(2, '0')

  const year = date.getFullYear() // 年（4位）
  const month = padZero(date.getMonth() + 1) // 月（1-12，需+1，补零）
  const day = padZero(date.getDate()) // 日（1-31，补零）
  const hours = padZero(date.getHours()) // 时（0-23，补零）
  const minutes = padZero(date.getMinutes()) // 分（0-59，补零）
  const seconds = padZero(date.getSeconds()) // 秒（0-59，补零）

  // 拼接为 yyyy-MM-dd HH:mm:ss 格式
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 核心：同意后的表单提交逻辑
async function submitRealForm() {
  if (!formRef.value) return

  try {
    // 1. 验证整个表单（包含评审字段）
    await formRef.value.validate()

    // 2. 处理系统相关字段（数组转字符串）
    if (Array.isArray(form.systemRelated)) {
      form.systemRelated = form.systemRelated.join(',')
    }

    form.sign = '0'
    form.billFlag = 0
    form.evaluator = nickName.value
    form.evaluatorDate = formatCurrentTime()
    // 修复：去掉 .value，直接访问 form 的属性，同时增加空值判断
    form.background = safeEncodeBase64Uri(form.background)
    form.changeSummary = safeEncodeBase64Uri(form.changeSummary)
    form.relatedResult = safeEncodeBase64Uri(form.relatedResult)

    // 3. 执行表单更新提交请求
    submitLoading.value = true
    const response = await updateMyapply(form)

    if (response.code === 200) {
      ElMessage.success('表单提交成功')

      // 4. 构造OA流程提交的参数
      const params = {
        action: '2',
        flowDefId: '29',
        flowInstanceId: form.flowInstanceId,
        taskId: flowTodoInfo.value.taskId,
        taskNodeId: flowTodoInfo.value.nodeId, // 替换为从接口获取的nodeId
        taskNodeName: flowTodoInfo.value.nodeName,
        createBy: userName.value,
        createByTxt: nickName.value,
        createTime: formatCurrentTime()
      }

      // 5. 调用OA流程接口（根据action判断是否调用）
      try {
        await agreeAutoProcess(params)
        VXETable.modal.message({ content: '流程提交成功', status: 'success' })

        try {
          // 1. 调用 updateAction9（你原来的）
          const updateRes = await updateAction9(form.suggestionNumber)
          if (updateRes.code === 200) {
            VXETable.modal.message({ content: '待办标志更新成功', status: 'success' })
            try {
              const saveTurnoverRes = await saveOrUpdateTurnoverNode(form.suggestionNumber)
              if (saveTurnoverRes.code === 200) {
                VXETable.modal.message({ content: '流转节点保存成功', status: 'success' })
              } else {
                VXETable.modal.message({
                  content: `流转节点保存失败：${saveTurnoverRes.msg}`,
                  status: 'warning'
                })
              }
            } catch (turnoverError) {
              VXETable.modal.message({
                content: `流转节点保存异常：${turnoverError.message || '未知错误'}`,
                status: 'error'
              })
            }
          } else {
            VXETable.modal.message({
              content: `待办标志更新失败：${updateRes.msg}`,
              status: 'warning'
            })
          }
        } catch (updateError) {
          VXETable.modal.message({
            content: `待办标志更新异常：${updateError.message || '未知错误'}`,
            status: 'error'
          })
        }
      } catch (oaError) {
        VXETable.modal.message({
          content: `流程提交失败：${oaError.message || '未知错误'}`,
          status: 'error'
        })
      }

      // 6. 延迟跳转页面
      setTimeout(() => {
        const { currentUrl } = route.query
        if (currentUrl) {
          window.location.href = currentUrl
        } else {
          router.push({ path: '/work/mywork/myTodo/ApplyNomIndex' })
        }
      }, 2000)
    } else {
      ElMessage.error(`表单提交失败：${response.msg || `状态码${response.code}`}`)
    }
  } catch (error) {
    console.error('提交错误：', error)
    ElMessage.error('请完整填写所有必填项后提交')
  } finally {
    submitLoading.value = false
  }
}

// 核心：驳回后的表单提交逻辑
async function submitRejectForm() {
  if (!formRef.value) return

  try {
    // 1. 验证驳回原因字段
    await formRef.value.validateField('rejectionReason')

    // 2. 处理系统相关字段（数组转字符串）
    if (Array.isArray(form.systemRelated)) {
      form.systemRelated = form.systemRelated.join(',')
    }

    form.billFlag = 1
    form.evaluator = nickName.value
    form.evaluatorDate = formatCurrentTime()
    form.background = safeEncodeBase64Uri(form.background)
    form.changeSummary = safeEncodeBase64Uri(form.changeSummary)
    form.relatedResult = safeEncodeBase64Uri(form.relatedResult)
    // 3. 执行驳回提交请求
    submitLoading.value = true
    const response = await updateMyapply(form)

    if (response.code === 200) {
      ElMessage.success('驳回提交成功')

      // 4. 构造OA流程提交的参数（驳回操作）
      const params = {
        action: '2', // 关键：驳回操作的action值，与同意（2）区分，需和后端约定
        flowDefId: '29',
        flowInstanceId: form.flowInstanceId, // 使用form中的流程实例ID
        taskId: flowTodoInfo.value.taskId,
        taskNodeId: flowTodoInfo.value.nodeId,
        taskNodeName: flowTodoInfo.value.nodeName,
        createBy: userName.value,
        createByTxt: nickName.value,
        createTime: formatCurrentTime()
      }

      // 5. 调用OA流程接口（驳回操作）
      try {
        // 若后端有单独的驳回接口，可替换为 rejectProcess(params)
        await agreeAutoProcess(params)
        VXETable.modal.message({ content: '驳回流程提交成功', status: 'success' })

        try {
          // 1. 调用 updateAction9（你原来的）
          const updateRes = await updateAction9(form.suggestionNumber)
          if (updateRes.code === 200) {
            VXETable.modal.message({ content: '待办标志更新成功', status: 'success' })
            try {
              const saveTurnoverRes = await saveOrUpdateTurnoverNode(form.suggestionNumber)
              if (saveTurnoverRes.code === 200) {
                VXETable.modal.message({ content: '流转节点保存成功', status: 'success' })
              } else {
                VXETable.modal.message({
                  content: `流转节点保存失败：${saveTurnoverRes.msg}`,
                  status: 'warning'
                })
              }
            } catch (turnoverError) {
              VXETable.modal.message({
                content: `流转节点保存异常：${turnoverError.message || '未知错误'}`,
                status: 'error'
              })
            }
          } else {
            VXETable.modal.message({
              content: `待办标志更新失败：${updateRes.msg}`,
              status: 'warning'
            })
          }
        } catch (updateError) {
          VXETable.modal.message({
            content: `待办标志更新异常：${updateError.message || '未知错误'}`,
            status: 'error'
          })
        }
      } catch (oaError) {
        VXETable.modal.message({
          content: `驳回流程提交失败：${oaError.message || '未知错误'}`,
          status: 'error'
        })
      }

      // 6. 延迟跳转页面
      setTimeout(() => {
        const { currentUrl } = route.query
        if (currentUrl) {
          window.location.href = currentUrl
        } else {
          router.push({ path: '/work/mywork/myTodo/ApplyNomIndex' })
        }
      }, 1500)
    } else {
      ElMessage.error(`驳回提交失败：${response.msg || `状态码${response.code}`}`)
    }
  } catch (error) {
    console.error('驳回提交错误：', error)
    ElMessage.error('请完整填写驳回原因后提交')
  } finally {
    submitLoading.value = false
  }
}

// 打开作废弹窗
function delForm() {}

// 确认作废
function confirmDelete() {
  const reason = form.deletedReason?.trim()
  if (!reason) {
    ElMessage.warning('请填写作废原因')
    return
  }

  const deleteParams = {
    id: form.id,
    deletedReason: reason
  }

  delMyapply(deleteParams)
    .then((response) => {
      if (response.code === 200) {
        ElMessage.success('作废成功')
        deleteReasonModal.value = false
        form.deletedReason = ''
        router.push({ path: '/work/mysuggest/myapply' })
      } else {
        ElMessage.error(`作废失败：${response.msg}`)
      }
    })
    .catch((error) => {
      ElMessage.error(`作废失败：${error.message || '未知错误'}`)
    })
}

// 处理系统选择变更
const handleSystemChange = (selectedValues) => {
  showOtherSysInput.value = selectedValues.includes('其他')
  if (!showOtherSysInput.value) {
    form.exterSysname = ''
  }
}

// 附件相关方法
function handlefile() {
  dialogVisible.value = true
}
function end() {
  dialogVisible.value = false
}
function filedownloads(f) {
  const data = JSON.parse(f.url)
  filedownload(data)
    .then((response) => {
      const url = window.URL.createObjectURL(new Blob([response]))
      const link = document.createElement('a')
      link.href = url
      link.setAttribute('download', `${f.createBy}-${data.fileName}`)
      document.body.appendChild(link)
      link.click()
      window.URL.revokeObjectURL(url)
      document.body.removeChild(link)
    })
    .catch(() => {
      ElMessage.error('附件下载失败')
    })
}

function del(data) {
  ElMessageBox.confirm('是否确认删除该附件？', '确认操作', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(() => delFile(data.id))
    .then(() => {
      form.suggestions = form.suggestions.filter((item) => item.id !== data.id)
      ElMessage.success('附件删除成功')
    })
    .catch((error) => {
      if (error !== 'cancel') {
        ElMessage.error('附件删除失败')
      }
    })
}

function getUserInfo() {
  // 获取用户信息
  getUserProfile().then((response) => {
    user.value = response.data
    nickName.value = user.value.nickName
    userName.value = user.value.userName
  })
}

// 监听建议类型变化
watch(
  () => form.proposalType,
  (newType) => {
    if (isInitializing.value) return
    showOtherSysInput.value = false
    form.systemRelated = []
    form.exterSysname = null
    form.stdFileNames = []
    form.isInterVersion = null
    form.coursewareName = null
    form.changeType = null
  }
)

// 参照列表相关方法
const getMyapplyList = async () => {
  try {
    myapplyListLoading.value = true
    const params = {
      pageNum: myapplyPageParams.currentPage,
      pageSize: myapplyPageParams.pageSize,
      suggestionNumber: form.relateSuggestionNumber || '',
      billFlag: '1',
      evaluatorResult: '3'
    }
    const response = await listMyapply(params)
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

const resetMyapplySearch = () => {
  myapplySearchKey.value = ''
  myapplyPageParams.currentPage = 1
  getMyapplyList()
}

const handleMyapplyRowClick = (row) => {
  selectedMyapply.value = row
}

const handleMyapplyPageSizeChange = (pageSize) => {
  myapplyPageParams.pageSize = pageSize
  myapplyPageParams.currentPage = 1
  getMyapplyList()
}

const handleMyapplyCurrentPageChange = (currentPage) => {
  myapplyPageParams.currentPage = currentPage
  getMyapplyList()
}

const handleMyapplyConfirm = () => {
  if (!selectedMyapply.value) return
  const selected = selectedMyapply.value

  form.proposalType = selected.proposalType || ''
  form.loopName = selected.loopName || ''
  form.documentNumber = selected.documentNumber || ''
  form.situationDesc = selected.situationDesc || ''
  form.proposal = selected.proposal || ''
  form.systemRelated = selected.systemRelated
    ? selected.systemRelated.split(',').filter((item) => item.trim() !== '')
    : []
  form.changeType = selected.changeType || ''
  form.demandCode = selected.demandCode || ''
  form.exterSysname = selected.exterSysname || ''
  form.coursewareName = selected.coursewareName || ''
  form.isInterVersion = selected.isInterVersion != null ? String(selected.isInterVersion) : ''
  form.stdFileNames = processCurrentNodeId(selected.stdFileName)
  form.relateSuggestionNumber = selected.suggestionNumber || ''

  openMyapplyModal.value = false
  selectedMyapply.value = null
  myapplySearchKey.value = ''
  ElMessage.success('参照数据已加载')
}
</script>

<style lang="scss" scoped>
.app-container {
  padding: 20px;
  background-color: #fff;
  min-height: calc(100vh - 120px);
}

.form-container {
  background-color: #fafafa;
  padding: 24px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

/* 顶部信息栏样式（合并后无冲突） */
.suggestion-number-bar {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
  white-space: nowrap; /* 强制不换行 */
  overflow-x: auto; /* 内容超出时显示横向滚动条 */
  -ms-overflow-style: none; /* 隐藏 IE 滚动条 */
  scrollbar-width: none; /* 隐藏 Firefox 滚动条 */

  /* 隐藏 Chrome 滚动条（可选） */
  &::-webkit-scrollbar {
    display: none;
  }

  .label {
    font-weight: 550;
    color: #333;
  }

  .number {
    font-weight: 450;
  }

  .placeholder {
    color: #999;
  }
}

/* 信息组：Flex 分配空间，元素间自动留白 */
.info-group {
  display: flex;
  align-items: center;
  gap: 10px; /* 替代固定 margin-left，元素间统一间距 */
  flex: 1; /* 占满剩余空间 */
  font-weight: bold;
}

/* 参照按钮：自动推到最右侧 */
.refer-btn {
  margin-left: auto; /* 关键：将按钮推到 Flex 容器的最右侧 */
  color: #4096ff;
  white-space: nowrap; /* 按钮文本不换行 */
}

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

/* 评审区域样式 */
.review-section {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  margin-top: 10px;
}

/* 驳回区域样式 */
.reject-section {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  margin-top: 10px;
}

/* 适配小屏幕 */
@media (max-width: 768px) {
  .el-col {
    &:not(.el-col-24) {
      width: 100% !important;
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
