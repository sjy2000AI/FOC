<template>
  <div class="app-container">
    <div class="form-container" v-loading="submitLoading">
      <div class="suggestion-number-bar">
        <span class="label">建议单号：</span>
        <span class="number" v-if="form.suggestionNumber">{{ form.suggestionNumber }}</span>
        <span class="number placeholder" v-else>暂无建议单号</span>
        <el-button
          style="margin-left: 700px; color: #4096ff"
          @click="openMyapplyModal = true"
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
        <div class="form-section">
          <h3 class="section-title">*建议内容</h3>
          <el-row :gutter="20">
            <el-col :span="13">
              <el-form-item label="现状" prop="situationDesc">
                <el-input
                  v-model="form.situationDesc"
                  placeholder="请描述场景、建议变更前的内容以及影响等信息
                               举例：
                               E02，第三方服务费-团购返利，收款方为第三方时，有存在额外的服务费，需业务配合提供对应的合同或协议，共享进行复核"
                  type="textarea"
                  rows="5"
                  clearable
                  maxlength="1000"
                  show-word-limit
                  :disabled="isViewOnly"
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
                  maxlength="1000"
                  show-word-limit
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
                <el-button type="primary" icon="Connection" @click="handlefile">
                  附件查看
                </el-button>
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <el-form-item label="单据号" prop="documentNumber">
                <el-input
                  v-model="form.documentNumber"
                  placeholder="多个单号，用“；”分开"
                  clearable
                  :disabled="isViewOnly"
                />
              </el-form-item>
            </el-col>
          </el-row>
        </div>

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
                  :disabled="isViewOnly"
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

            <el-col :span="6" v-if="['审核标准变更', '作业标准变更'].includes(form.proposalType)">
              <el-form-item label="标准文件名称" prop="stdFileNames">
                <el-select
                  v-model="form.stdFileNames"
                  placeholder="涉及的标准文件名称 "
                  clearable
                  filterable
                  multiple
                  style="width: 100%"
                  :disabled="isViewOnly"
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
                  :disabled="isViewOnly"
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

          <el-row :gutter="20">
            <el-col :span="6" v-if="form.proposalType !== '管理建议'">
              <el-form-item label="变更类型" prop="changeType">
                <el-select
                  v-model="form.changeType"
                  placeholder="请选择变更类型"
                  clearable
                  style="width: 100%"
                  :disabled="isViewOnly"
                >
                  <el-option label="新增" value="0" />
                  <el-option label="修改" value="1" />
                  <el-option label="删除" value="2" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <!-- 标准变更评审内容区域（仅查看模式且有值时展示） -->
        <div class="form-section review-section" v-if="isViewOnly && (form.background || form.requireSummary || form.profitType || form.focDays || form.companyDays || form.expectProfit || form.jiraNo)">
          <h3 class="section-title">*系统优化评审内容</h3>
          <!-- 现状背景 -->
          <el-row :gutter="22" v-if="form.background">
            <el-col :span="24">
              <el-form-item label="背景" prop="background">
                <el-card style="min-width:700px;min-height:200px;">
                  <div v-html="form.background"></div>
                </el-card>
              </el-form-item>
            </el-col>
          </el-row>
          <!-- 变更内容总结 -->
          <el-row :gutter="20" v-if="form.requireSummary">
            <el-col :span="24">
              <el-form-item label="需求方案总结" prop="requireSummary">
                <el-card style="min-width:700px;min-height:200px;">
                  <div v-html="form.requireSummary"></div>
                </el-card>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20" v-if="form.profitType || form.focDays || form.companyDays">
            <el-col :span="6" v-if="form.profitType">
              <el-form-item label="收益类型" prop="profitType">
                <el-select
                        v-model="form.profitType"
                        placeholder="请选择收益类型"
                        clearable
                        disabled                  style="width: 200px;"
                >
                  <el-option
                          v-for="dict in profit_type"
                          :key="dict.value"
                          :label="dict.label"
                          :value="dict.label"
                  ></el-option>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="6" v-if="form.focDays">
              <el-form-item label="共享节约人天" prop="focDays">
                <el-input v-model="form.focDays" clearable disabled/>
              </el-form-item>
            </el-col>
            <el-col :span="6" v-if="form.companyDays">
              <el-form-item label="企业节约人天" prop="companyDays">
                <el-input v-model="form.companyDays" clearable disabled/>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20" v-if="form.expectProfit">
            <el-col :span="12">
              <el-form-item label="预期收益" prop="expectProfit">
                <el-input v-model="form.expectProfit" type="textarea" :rows="5" disabled/>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20" v-if="form.jiraNo">
            <el-col :span="12">
              <el-form-item label="jira 单号" prop="jiraNo">
                <el-input v-model="form.jiraNo" style="width: 200px;" disabled/>
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <!-- 驳回原因填写区域（仅查看模式且有值时展示） -->
        <div class="form-section reject-section" v-if="isViewOnly && form.rejectionReason">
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
                        disabled
                />
              </el-form-item>
            </el-col>
          </el-row>
        </div>
        <el-row style="justify-content: flex-end">
          <el-button type="info" plain @click="delForm" v-if="!isViewOnly"> 作废 </el-button>
          <el-button type="info" plain @click="submitForm" v-if="!isViewOnly"> 保存 </el-button>

          <!-- 提交按钮：初始化时 documentNumber 有值则不显示 -->
          <el-button
            type="info"
            plain
            @click="submitFormDiec"
            v-if="!isViewOnly && !hasCurrentUrl && showSubmitBtn"
          >
            提交
          </el-button>

          <el-button type="info" plain @click="resetForm" v-if="!isViewOnly"> 重置 </el-button>
          <el-button
            type="info"
            plain
            @click="router.push('/work/mysuggest/myapply')"
            v-if="!hasCurrentUrl"
          >
            返回列表
          </el-button>
        </el-row>
      </el-form>
    </div>
  </div>

  <el-dialog
    v-model="dialogVisible"
    title="附件上传"
    width="800px"
    :close-on-click-modal="false"
    :disabled="isViewOnly"
  >
    <el-row>
      <el-descriptions title="当前附件"> </el-descriptions>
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
    <el-divider></el-divider>
    <el-row>
      <el-descriptions title="附件上传"> </el-descriptions>
    </el-row>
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
        :disabled="isViewOnly"
      >
        <div class="el-upload__text">
          将文件拖到此处，或<em>点击上传</em>,支持上传多个附件
        </div>
      </el-upload>
    </el-row>
    <template #footer>
      <span class="dialog-footer">
        <el-button type="primary" @click="onSub" :disabled="isViewOnly"> 确定 </el-button>
        <el-button type="primary" @click="end" :disabled="isViewOnly"> 取消 </el-button>
      </span>
    </template>
  </el-dialog>

  <el-dialog
    v-model="openMyapplyModal"
    title="选择参照的申请单"
    width="1000px"
    :disabled="isViewOnly"
  >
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
            openMyapplyModal = false;
            selectedMyapply = null;
            myapplySearchKey = '';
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

<script setup name="MyapplyEdit">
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
import {
  addMyapply,
  getMyapply,
  updateMyapply,
  getMyapplySuggestion,
  delFile,
  delMyapply,
  listMyapply,
  updateMyapplyDiec
} from '@/api/work/myapply'
import { useRoute, useRouter } from 'vue-router'
import { filedownload, getUserProfile } from '@/api/system/user'
import { getToken } from '@/utils/auth'
import DictTag from '@/components/DictTag/index.vue'
import { useSuggestSelectOptions } from '@/composables/useSuggestSelectOptions'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const uploadRef = ref(null)
const { proxy } = getCurrentInstance()

const headers = ref({ Authorization: `Bearer ${getToken()}` })
const isViewOnly = ref(false)
const hasCurrentUrl = ref(!!route.query.currentUrl)
const {
  suggest_type,
  oms_type,
  profit_type,
  sj_sys_name,
  cycle_name,
  common_boolean,
  evaluator_result,
  suggest_bill
} = proxy.useDict(
  'suggest_type',
  'oms_type',
  'profit_type',
  'sj_sys_name',
  'cycle_name',
  'common_boolean',
  'evaluator_result',
  'suggest_bill'
)

const { jobStdFileOptions, coursewareOptions, loadSuggestSelectOptions } = useSuggestSelectOptions()
const user = ref({})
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
  changeType: null,
  profitType: null,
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
  requireSummary: '', // 评审-变更内容总结
  expectProfit: '',
  rejectionReason: '', // 驳回原因
  createBy: null,
  flowInstanceId: null,
  evaluator: null,
  evaluatorDate: null,
  focDays: '',
  companyDays: ''
})
const formRules = ref({
  loopName: [{ required: true, message: '请输入循环名称', trigger: 'blur' }],
  applicant: [{ required: true, message: '请输入申请人姓名', trigger: 'blur' }],
  applicantDept: [{ required: true, message: '请输入申请人部门', trigger: 'blur' }],
  situationDesc: [{ required: true, message: '请描述当前现状', trigger: 'blur' }],
  proposal: [{ required: true, message: '请填写建议方案', trigger: 'blur' }],
  proposalDate: [{ required: true, message: '请选择提单日期', trigger: 'change' }],
  proposalType: [{ required: true, message: '请选择建议类型', trigger: 'change' }]
})
const submitLoading = ref(false)
const dialogVisible = ref(false)
const fileList = ref([])
const showOtherSysInput = ref(false)
const isInitializing = ref(false)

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

const deleteReasonModal = ref(false)

// 新增：控制提交按钮显示
const showSubmitBtn = ref(true)

onMounted(async () => {
  await loadSuggestSelectOptions()
  getUserInfo()
  const { suggestionNumber, evaluatorResult: rawEvaluatorResult } = route.query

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

  if (suggestionNumber) {
    await initFromCopyData(suggestionNumber)
  }

  watch(
    () => route.query.currentUrl,
    (newVal) => {
      hasCurrentUrl.value = !!newVal
    },
    { immediate: true }
  )
})

// 3. 点击文件下载回调（无需改动）
const handleFileDownload = (file) => {
  if (!file.url) {
    ElMessage.warning('文件下载地址不存在，无法下载');
    return;
  }
  window.open(file.url, '_blank');
}

/**
 * 安全的 Base64+URI 解码函数（替代废弃的 escape/unescape）
 * @param {string} base64Str - 待解码的 Base64 字符串
 * @returns {string} 解码后的字符串（兜底空值/错误）
 */
const safeDecodeBase64Uri = (base64Str) => {
  if (!base64Str) return '';
  try {
    // 补全 Base64 填充符，避免 atob 解码失败
    const paddedBase64 = base64Str.padEnd((base64Str.length + 3) & ~3, '=');
    // Base64 解码
    const decodedStr = window.atob(paddedBase64);
    // 标准 URI 解码（二进制转 UTF-8，避免非法字符）
    return decodeURIComponent(
            Array.prototype.map.call(decodedStr, (c) => {
              return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2);
            }).join('')
    );
  } catch (error) {
    console.warn('Base64 解码失败：', error, '原始数据：', base64Str);
    return base64Str; // 兜底返回原始值，避免页面崩溃
  }
};

function getUserInfo() {
  getUserProfile().then((response) => {
    user.value = response.data
    // form.applicant = user.value.nickName
    // form.applicantDept = user.value.myDept
    // form.applicantGroup = user.value.myTeam
    // form.applicantUsercode = user.value.userCode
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

const initFromCopyData = async (suggestionNumber) => {
  try {
    isInitializing.value = true
    fileList.value = []
    form.suggestions = []
    showOtherSysInput.value = false
    form.stdFileName = null
    form.stdFileNames = []
    const response = await getMyapplySuggestion(suggestionNumber)
    console.log('response', response)
    const originData = response.data || {}
    form.proposalType = originData.proposalType || ''

    await nextTick()
    form.stdFileNames = processCurrentNodeId(originData.stdFileName)

    Object.assign(form, {
      id: originData.id,
      suggestionNumber: originData.suggestionNumber,
      relateSuggestionNumber: originData.relateSuggestionNumber || null,
      situationDesc: originData.situationDesc || '',
      proposal: originData.proposal || '',
      documentNumber: originData.documentNumber || '',
      processNumber: originData.processNumber || '',
      loopName: originData.loopName || '',
      isInterVersion:
        originData.isInterVersion !== null && originData.isInterVersion !== undefined
          ? String(originData.isInterVersion)
          : '',
      changeType: originData.changeType || '',
      coursewareName: originData.coursewareName || '',
      systemRelated: originData.systemRelated
        ? originData.systemRelated.split(',').filter(Boolean)
        : [],
      exterSysname: originData.exterSysname || '',
      proposalDate: originData.proposalDate || new Date().toISOString().split('T')[0],
      version: 0,
      suggestions: originData.suggestions || [],
      evaluatorResult: originData.evaluatorResult || 0,
      proposalTypeCode: originData.proposalTypeCode,
      createBy: originData.createBy || '',
      demandCode: originData.demandCode || '',
      background: safeDecodeBase64Uri(originData.background),
      requireSummary: safeDecodeBase64Uri(originData.requireSummary),
      profitType: originData.profitType || '',
      focDays: originData.focDays || '',
      companyDays: originData.companyDays || '',
      expectProfit: originData.expectProfit || '',
      jiraNo: originData.jiraNo || '',
      rejectionReason: originData.rejectionReason || '',
    })

    // 新增：初始化时如果 documentNumber 有值，则不显示提交按钮
    if (form.processNumber && form.processNumber.trim() !== '') {
      showSubmitBtn.value = false
    } else {
      showSubmitBtn.value = true
    }

  } catch (error) {
    ElMessage.error(`跳转失败：${error.message || '未知错误'}`)
  } finally {
    isInitializing.value = false
  }
}

function submitForm() {
  const data = []
  for (let i = 0; i < fileList.value.length; i++) {
    data.push({ url: JSON.stringify(fileList.value[i]) })
  }
  form.suggestions = data

  if (Array.isArray(form.systemRelated)) {
    form.systemRelated = form.systemRelated.join(',')
  }

  updateMyapply(form)
    .then((response) => {
      if (response.code === 200) {
        // const currentUrl = route.query.currentUrl
        ElMessage.success('保存成功')
        // setTimeout(() => {
        //   if (currentUrl) {
        //     window.location.href = currentUrl
        //   } else {
        //     router.push({ path: '/work/mysuggest/myapply' })
        //   }
        // }, 2000)
      } else {
        ElMessage.error(`保存失败：状态码${response.code}`)
      }
    })
    .catch((error) => {
      console.error('保存错误：', error)
      ElMessage.error('保存失败，请重试')
    })
}

function submitFormDiec() {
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
    form.sign='0'
    if (Array.isArray(form.systemRelated)) {
      form.systemRelated = form.systemRelated.join(',')
    }

    updateMyapplyDiec(form)
            .then((response) => {
              if (response.code === 200) {
                const currentUrl = route.query.currentUrl
                ElMessage.success('提交成功')
                setTimeout(() => {
                  if (currentUrl) {
                    window.location.href = currentUrl
                  } else {
                    router.push({ path: '/work/mysuggest/myapply' })
                  }
                }, 2000)
              } else {
                ElMessage.error(`提交失败：状态码${response.code}`)
              }
            })
            .catch((error) => {
              console.error('提交错误：', error)
              ElMessage.error('提交失败，请重试')
            })
  })
}

function delForm() {
  let evaluatorResult = form.evaluatorResult
  let isAlreadyDeleted = false
  if (Array.isArray(evaluatorResult)) {
    isAlreadyDeleted = evaluatorResult.some((res) => Number(res) === 1)
  } else {
    isAlreadyDeleted = Number(evaluatorResult) === 1
  }

  if (isAlreadyDeleted) {
    ElMessage.warning('该申请已作废，不可重复作废')
    return
  }

  form.deletedReason = ''
  deleteReasonModal.value = true
}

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
        ElMessage.error('作废失败：' + response.msg)
      }
    })
    .catch((error) => {
      ElMessage.error(`作废失败：${error.message || '未知错误'}`)
    })
}

const resetForm = () => {
  formRef.value?.resetFields()
  form.systemRelated = []
  form.suggestions = []
  fileList.value = []
  showOtherSysInput.value = false
  form.deletedReason = ''
}

const handleSystemChange = (selectedValues) => {
  showOtherSysInput.value = selectedValues.includes('其他')
  if (!showOtherSysInput.value) {
    form.exterSysname = ''
  }
}

function handlefile() {
  dialogVisible.value = true
}
function onSub() {
  dialogVisible.value = false
}
function end() {
  dialogVisible.value = false
}
function handleSuccess(response, file, fileListArr) {
  if (response.data && response.data.length > 0) {
    const resFile = response.data[0];
    file.url = resFile.fileUrl;
    file.name = resFile.fileName;
    fileList.value.push(resFile);
  } else {
    console.error('No data received or data is empty');
  }
}
// 2. 文件移除回调
// 组件会返回最新的文件列表，直接覆盖即可
function handleRemove(file, fileListArr) {
  fileList.value = fileListArr;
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

watch(
  () => form.proposalType,
  (newType) => {
    if (isInitializing.value) {
      return
    }
    showOtherSysInput.value = false
    form.systemRelated = []
    form.exterSysname = null
    form.stdFileNames = []
    form.isInterVersion = null
    form.coursewareName = null
    form.changeType = null
  }
)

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

const getMyapplyList = async () => {
  try {
    myapplyListLoading.value = true
    let params = {}
    if (isViewOnly){
      params = {
        pageNum: myapplyPageParams.currentPage,
        pageSize: myapplyPageParams.pageSize,
        suggestionNumber: form.relateSuggestionNumber || ' ',
        billFlag: '1',
        evaluatorResult: '3'
      }
    }else {
      params = {
        pageNum: myapplyPageParams.currentPage,
        pageSize: myapplyPageParams.pageSize,
        suggestionNumber: myapplySearchKey.value,
        billFlag: '1',
        evaluatorResult: '3'
      }
    }
    console.log('params', params)
    const response = await listMyapply(params)
    myapplyList.value = response.rows || []
    myapplyTotal.value = response.total || 0
  } catch (error) {
    ElMessage.error('获取申请单列表失败：' + (error.message || '网络错误'))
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

  if (selected && typeof selected.systemRelated === 'string') {
    form.systemRelated = selected.systemRelated.split(',').filter((item) => item.trim() !== '')
  } else {
    form.systemRelated = []
  }

  form.changeType = selected.changeType || ''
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

.upload-file {
  margin-top: 10px;
}

::v-deep(.el-dialog__body) {
  padding: 20px;
  max-height: 60vh;
  overflow-y: auto;
}

::v-deep(.el-textarea__inner) {
  resize: none;
}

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