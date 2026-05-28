<template>
  <div class="app-container">
    <div class="page-header">
      <el-page-header @back="goBack" content="上线公司退单申诉" />
    </div>

    <!-- 顶部核心信息栏 -->
    <div class="info-bar">
      <table class="info-table">
        <tr>
          <th>单号</th>
          <td>{{ form.businessId || '-' }}</td>
          <th>公司</th>
          <td>{{ form.companyTxt || '-' }}</td>
          <th>申请人</th>
          <td>{{ form.applicantTxt || '-' }}</td>
          <th>提单人联系方式</th>
          <td>{{ form.createByContact || '-' }}</td>
        </tr>
      </table>
    </div>

    <!-- 申诉信息模块（纯文本展示，不可编辑）+ 右侧附件按钮+数量角标 -->
    <div class="module">
      <div class="module-title-wrap">
        <h3 class="module-title">申诉信息</h3>
        <el-button type="primary" @click="handleAppealFileView" icon="el-icon-document">
          附件
          <el-badge :value="form.infos?.length || 0" class="badge-num" />
        </el-button>
      </div>
      <div class="show-module">
        <div class="show-item">
          <label class="show-label">申诉类型：</label>
          <span class="show-value">{{ form.appealTypeTxt || '-' }}</span>
        </div>
        <div class="show-item">
          <label class="show-label">申诉原因：</label>
          <span class="show-value show-multi">{{ form.appealReason || '-' }}</span>
        </div>
        <div class="show-item">
          <label class="show-label">业务单据号：</label>
          <span
            v-if="form.appealBusinessId"
            class="show-value business-id-link"
            @click="handleBusinessIdClick(form.appealBusinessId)"
            :class="{ 'loading': businessIdLoading }"
          >
            {{ form.appealBusinessId }}
            <i v-if="businessIdLoading" class="el-icon-loading ml-1"></i>
          </span>
          <span v-else class="show-value">-</span>
        </div>
      </div>
    </div>

    <!-- 退单信息模块（纯文本展示，不可编辑） -->
    <div class="module">
      <div class="module-title-wrap">
        <h3 class="module-title">退单信息</h3>
      </div>
      <div class="show-module">
        <div class="show-item">
          <label class="show-label">单据问题大类：</label>
          <span class="show-value">{{ form.rejectTypeTxt || '-' }}</span>
        </div>
        <div class="show-item">
          <label class="show-label">单据问题小类：</label>
          <span class="show-value">{{ form.rejectSubTypeTxt || '-' }}</span>
        </div>
        <div class="show-item">
          <label class="show-label">退单意见：</label>
          <span class="show-value show-multi">{{ form.approveComments || '-' }}</span>
        </div>
        <div class="show-item">
          <label class="show-label">稽核岗：</label>
          <span class="show-value">{{ form.rejectByTxt || '-' }}</span>
        </div>
      </div>
    </div>

    <!-- 申诉审批信息填写模块（可编辑，核心操作区） -->
    <div class="module">
      <h3 class="module-title">申诉审批信息填写</h3>
      <vxe-form
        ref="vxeFormRef"
        :data="form"
        title-width="120"
        title-align="right"
        class="module-form"
      >
        <vxe-form-item field="isAppeal" :span="24">
          <template #title>
            <span class="red-star">*</span>申诉确认结果
          </template>
          <div class="radio-group appeal-confirm-group">
            <el-button
              class="appeal-btn success-btn"
              :class="{ active: form.isAppeal === 'APPEAL_CONFIRM_01' }"
              @click="form.isAppeal = 'APPEAL_CONFIRM_01'"
            >
              同意
            </el-button>
            <el-button
              class="appeal-btn danger-btn"
              :class="{ active: form.isAppeal === 'APPEAL_CONFIRM_02' }"
              @click="form.isAppeal = 'APPEAL_CONFIRM_02'"
            >
              驳回
            </el-button>
          </div>
        </vxe-form-item>

        <vxe-form-item field="reasonType" :span="6">
          <template #title>
            <span class="red-star">*</span>原因类型
          </template>
          <vxe-select
            v-model="form.reasonType"
            placeholder="请下拉选择原因类型"
            clearable
            style="width: 100%"
          >
            <vxe-option
              v-for="dict in appeal_confirm"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </vxe-select>
        </vxe-form-item>

        <vxe-form-item field="addtion" title="补充说明" :span="24">
          <div style="position: relative">
            <vxe-textarea
              v-model="form.addtion"
              :placeholder="getAddtionPlaceholder()"
              :rows="3"
              style="width: 50%"
            />
            <span v-if="isAddtionRequired()" class="required-tip">
              *仅当原因类型为"上线公司错误"/"其他"时必填
            </span>
          </div>
        </vxe-form-item>

        <!-- 核心联动：仅reasonType为02/04时展示以下两个字段 -->
        <template
          v-if="['APPEAL_CONFIRM_TYPE_02', 'APPEAL_CONFIRM_TYPE_04'].includes(form.reasonType)"
        >
          <vxe-form-item field="pushTimes" title="进入共享轮次" :span="6">
            <vxe-select
              v-model="form.pushTimes"
              placeholder="请选择轮次"
              clearable
              style="width: 100%"
              @change="handleFlawPushTimesChange(form.pushTimes)"
            >
              <vxe-option
                v-for="batch in flawPushTimesList"
                :key="batch.value"
                :label="batch.label"
                :value="batch.value"
              />
            </vxe-select>
          </vxe-form-item>
          <vxe-form-item field="xcNodeNameDb" title="瑕疵责任节点" :span="6">
            <vxe-select
              v-model="form.xcNodeNameDb"
              multiple
              placeholder="请选择瑕疵责任节点"
              clearable
              style="width: 100%"
            >
              <vxe-option
                v-for="node in xcNodeDescOptions"
                :key="node.value"
                :label="node.label"
                :value="node.value"
              />
            </vxe-select>
          </vxe-form-item>
        </template>

        <vxe-form-item title="附件" :span="24">
          <el-button type="primary" @click="handlefileNew">上传附件</el-button>
        </vxe-form-item>

        <vxe-form-item align="right" :span="24">
          <el-button
            type="default"
            @click="submitForm"
            style="margin-right: 12px"
            :disabled="getSubmitDisabledStatus()"
            :loading="submitLoading"
          >
            暂存
          </el-button>
          <vxe-button
            type="button"
            status="primary"
            @click="submitFormDic"
            :disabled="getSubmitDisabledStatus()"
            :loading="submitLoading"
          >
            提交
          </vxe-button>
        </vxe-form-item>
      </vxe-form>
    </div>

    <!-- 申诉信息只读附件弹窗 -->
    <el-dialog v-model="appealFileVisible" title="EPM附件" width="900px" destroy-on-close>
      <el-table
        :data="form.infos || []"
        style="width: 100%"
        border
        :header-cell-style="{ textAlign: 'center' }"
        :cell-style="{ textAlign: 'center' }"
      >
        <el-table-column label="文件名" min-width="350" prop="originAttachmentName" />
        <el-table-column label="上传时间" width="170" prop="originAttachmentCreateAt" />
        <el-table-column label="上传人" width="150" prop="originAttachmentCreateByTxt" />
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button type="success" size="small" @click="handleAppealFileDownload(scope.row)">
              下载
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="!form.infos || form.infos.length === 0" class="empty-tip">暂无EPM相关附件</div>
    </el-dialog>

    <!-- 原有审批附件弹窗 -->
    <el-dialog v-model="dialogVisibleNew" title="附件清单" width="900px">
      <el-row>
        <el-descriptions title="当前附件"> </el-descriptions>
        <el-table
          :data="form.focInfos"
          style="width: 100%"
          border
          :header-cell-style="{ textAlign: 'center' }"
          :cell-style="{ textAlign: 'center' }"
        >
          <el-table-column label="文件名" width="350">
            <template #default="scope">
              {{ scope.row.originAttachmentName }}
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="170"> </el-table-column>
          <el-table-column prop="createBy" label="创建人" width="150"> </el-table-column>
          <el-table-column label="操作" width="180">
            <template #default="scope">
              <el-button type="success" @click="filedownloads(scope.row)">下载</el-button>
              <el-button type="danger" @click="del(scope.row)">删除</el-button>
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
        >
          <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        </el-upload>
      </el-row>
      <template #footer>
        <span class="dialog-footer">
          <el-button type="primary" @click="onSubNew">确定</el-button>
          <el-button type="primary" @click="endNew">取消</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="EditFocCompany">
import {
  getFocCompany,
  updateFocCompany,
  delFile,
  updateFocCompanyDic,
  getEpmUrl,
  getflawPushTimes,
  getFlawNodeOptions
} from '@/api/work/FocCompany'
import VXETable from 'vxe-table'
import { getCurrentInstance, onMounted, reactive, ref, toRefs } from 'vue'
import { getToken } from '@//utils/auth'
import { filedownload } from '@//api/system/user'
import { ElMessage, ElMessageBox, ElBadge } from 'element-plus'

const { proxy } = getCurrentInstance()
const submitLoading = ref(false)
const { appeal_confirm } = proxy.useDict('appeal_confirm')

// 业务单据号跳转相关状态
const businessIdLoading = ref(false)
// 申诉信息附件弹窗显隐控制
const appealFileVisible = ref(false)

// 轮次和瑕疵责任节点相关响应式数据
const flawPushTimesList = ref([]);
const xcNodeDescOptions = ref([]);

// 表单数据
const data = reactive({
  form: {
    isAppeal: '', // 申诉确认结果（必填）
    reasonType: '', // 原因类型（必填）
    addtion: '', // 补充说明（动态必填）
    focInfos: [], // 审批附件数组
    infos: [], // 申诉信息附件数组
    pushTimes: '', // 进入共享轮次
    xcNodeNameDb: [] // 瑕疵责任节点
  }
})
const { form } = toRefs(data)

// 获取路由参数中的数据ID
const route = proxy.$route
const { id } = route.query

// 附件相关变量
const dialogVisibleNew = ref(false)
const fileList = ref([])
const headers = ref({ Authorization: `Bearer ${getToken()}` })
const uploadRef = ref(null)

// 定义需要必填补充说明的原因类型值
const requiredReasonTypes = ['APPEAL_CONFIRM_TYPE_01', 'APPEAL_CONFIRM_TYPE_08']

// 回退到上一级页面
function goBack() {
  proxy.$router.back()
}

// 处理;,的拼接字段方法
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

// 瑕疵责任节点名称转数字编码（提交时用）
function convertNodeNameToCode(nodeNames) {
  const nodeMap = {
    '一审': 1,
    '二审': 2,
    '退单': 3,
    '客服': 4
  };
  if (Array.isArray(nodeNames)) {
    return nodeNames.map(name => nodeMap[name] || name);
  } else {
    return nodeMap[nodeNames] || nodeNames;
  }
}

// 瑕疵责任节点数字编码转名称（回显时用）
function convertNodeCodeToName(nodeCodes) {
  const codeMap = {
    1: '一审',
    2: '二审',
    3: '退单',
    4: '客服'
  };
  if (Array.isArray(nodeCodes)) {
    return nodeCodes.map(code => codeMap[code] || code);
  } else {
    return codeMap[nodeCodes] || nodeCodes;
  }
}

// 获取轮次列表方法
async function fetchFlawPushTimes() {
  try {
    const documentNumber = form.value.appealBusinessId || form.value.businessId;
    if (!documentNumber) {
      ElMessage.warning('未获取到业务单据号，无法加载轮次列表');
      return;
    }
    const response = await getflawPushTimes(documentNumber);
    flawPushTimesList.value = response.data || [];
  } catch (error) {
    console.error('获取轮次列表失败:', error);
    ElMessage.error('获取轮次列表失败，请稍后重试');
  }
}

// 轮次选择触发瑕疵责任节点更新
async function handleFlawPushTimesChange(flawPushTimes) {
  try {
    if (!flawPushTimes) {
      form.value.xcNodeNameDb = [];
      xcNodeDescOptions.value = [];
      return;
    }

    const documentNumber = form.value.appealBusinessId || form.value.businessId;
    if (!documentNumber) {
      ElMessage.warning('业务单据号未获取到，无法加载瑕疵责任节点');
      return;
    }

    const response = await getFlawNodeOptions(flawPushTimes, documentNumber);

    if (response.data && Array.isArray(response.data)) {
      xcNodeDescOptions.value = response.data.map(item => ({
        label: item.label || item,
        value: item.value || item
      }));

      if (Array.isArray(form.value.xcNodeNameDb)) {
        const validOptions = xcNodeDescOptions.value.map(opt => opt.value);
        form.value.xcNodeNameDb = form.value.xcNodeNameDb.filter(selected =>
          validOptions.includes(selected)
        );
      }
    } else {
      xcNodeDescOptions.value = [
        { label: '暂无对应瑕疵责任节点', value: '' }
      ];
    }
  } catch (error) {
    console.error('获取瑕疵责任节点失败:', error);
    ElMessage.error('获取瑕疵责任节点失败，请稍后重试');
    xcNodeDescOptions.value = [
      { label: '加载失败，请重新选择轮次', value: '' }
    ];
  }
}

// 加载详情数据
function loadData() {
  getFocCompany(id).then((response) => {
    if (response.data) {
      form.value = { ...response.data }
      // 先处理拼接字段，再转换数字编码为名称（回显）
      const nodeCodes = processCurrentNodeId(form.value.xcNodeName)
      form.value.xcNodeNameDb = convertNodeCodeToName(nodeCodes);
      form.value.isAppeal = form.value.isAppeal || ''
      form.value.reasonType = form.value.reasonType || ''
      form.value.addtion = form.value.addtion || ''
      form.value.focInfos = form.value.focInfos || []
      form.value.infos = form.value.infos || []
      form.value.pushTimes = form.value.pushTimes || ''

      // 初始化轮次列表
      fetchFlawPushTimes();
      if (form.value.pushTimes) {
        handleFlawPushTimesChange(form.value.pushTimes);
      }
    }
  })
}

// 判断补充说明是否需要必填
function isAddtionRequired() {
  return requiredReasonTypes.includes(form.value.reasonType)
}

// 获取补充说明输入框的占位符
function getAddtionPlaceholder() {
  return isAddtionRequired() ? "请输入补充说明（必填）" : "请输入补充说明（选填）"
}

// 获取提交/暂存按钮的禁用状态
function getSubmitDisabledStatus() {
  if (!form.value.isAppeal || !form.value.reasonType) {
    return true
  }
  if (isAddtionRequired() && !form.value.addtion.trim()) {
    return true
  }
  const needShowLinkage = ['APPEAL_CONFIRM_TYPE_02', 'APPEAL_CONFIRM_TYPE_04'].includes(
    form.value.reasonType
  )
  if (needShowLinkage) {
    if (!form.value.pushTimes || !form.value.xcNodeNameDb || form.value.xcNodeNameDb.length === 0) {
      return true
    }
  }
  return false
}

// 业务单据号点击跳转方法
async function handleBusinessIdClick(businessId) {
  if (!businessId) {
    ElMessage.warning('业务单据号为空，无法跳转')
    return
  }

  try {
    businessIdLoading.value = true
    const response = await getEpmUrl(businessId)
    const targetUrl = response.data

    if (!targetUrl) {
      ElMessage.warning('未获取到有效的跳转链接')
      return
    }

    window.open(targetUrl, '_blank')
  } catch (error) {
    console.error('获取业务单据跳转链接失败：', error)
    ElMessage.error(error.msg || '跳转失败，请稍后重试')
  } finally {
    businessIdLoading.value = false
  }
}

// 提交方法（正式提交）
function submitFormDic() {
  if (!form.value.isAppeal) {
    ElMessage.warning('请选择申诉确认结果（同意/驳回）')
    return
  }
  if (!form.value.reasonType) {
    ElMessage.warning('请下拉选择原因类型')
    return
  }
  if (isAddtionRequired() && !form.value.addtion.trim()) {
    ElMessage.warning('请输入补充说明（必填）')
    return
  }

  const needShowLinkage = ['APPEAL_CONFIRM_TYPE_02', 'APPEAL_CONFIRM_TYPE_04'].includes(
    form.value.reasonType
  )
  if (needShowLinkage) {
    if (!form.value.pushTimes) {
      ElMessage.warning('请选择进入共享轮次')
      return
    }
    if (!form.value.xcNodeNameDb || form.value.xcNodeNameDb.length === 0) {
      ElMessage.warning('请至少选择一个瑕疵责任节点')
      return
    }
  }

  submitLoading.value = true
  const attachData = []
  for (let i = 0; i < fileList.value.length; i++) {
    attachData.push({
      originAttachmentUrl: JSON.stringify(fileList.value[i]),
      originAttachmentName: fileList.value[i].fileName,
      originAttachmentKey: fileList.value[i].fileKey
    })
  }

  // 深拷贝表单数据，避免修改原数据
  const submitFormData = { ...form.value };
  // 转换瑕疵责任节点为数字编码
  submitFormData.xcNodeNameDb = convertNodeNameToCode(submitFormData.xcNodeNameDb);
  // 赋值附件数据
  submitFormData.focInfos = attachData;

  updateFocCompanyDic(submitFormData)
    .then(() => {
      ElMessage.success('操作成功')
      goBack()
    })
    .catch((error) => {
      ElMessage.error(error.msg || '操作失败，请重试')
    })
    .finally(() => {
      submitLoading.value = false
    })
}

// 暂存方法
function submitForm() {
  if (!form.value.isAppeal) {
    ElMessage.warning('请选择申诉确认结果（同意/驳回）')
    return
  }
  if (!form.value.reasonType) {
    ElMessage.warning('请下拉选择原因类型')
    return
  }
  if (isAddtionRequired() && !form.value.addtion.trim()) {
    ElMessage.warning('请输入补充说明（必填）')
    return
  }

  const needShowLinkage = ['APPEAL_CONFIRM_TYPE_02', 'APPEAL_CONFIRM_TYPE_04'].includes(
    form.value.reasonType
  )
  if (needShowLinkage) {
    if (!form.value.pushTimes) {
      ElMessage.warning('请选择进入共享轮次')
      return
    }
    if (!form.value.xcNodeNameDb || form.value.xcNodeNameDb.length === 0) {
      ElMessage.warning('请至少选择一个瑕疵责任节点')
      return
    }
  }

  submitLoading.value = true
  const attachData = []
  for (let i = 0; i < fileList.value.length; i++) {
    attachData.push({
      originAttachmentUrl: JSON.stringify(fileList.value[i]),
      originAttachmentName: fileList.value[i].fileName,
      originAttachmentKey: fileList.value[i].fileKey
    })
  }

  // 深拷贝表单数据，避免修改原数据
  const submitFormData = { ...form.value };
  // 转换瑕疵责任节点为数字编码
  submitFormData.xcNodeNameDb = convertNodeNameToCode(submitFormData.xcNodeNameDb);
  // 赋值附件数据
  submitFormData.focInfos = attachData;

  updateFocCompany(submitFormData)
    .then(() => {
      ElMessage.success('操作成功')
      goBack()
    })
    .catch((error) => {
      ElMessage.error(error.msg || '操作失败，请重试')
    })
    .finally(() => {
      submitLoading.value = false
    })
}

// 申诉信息附件下载
function handleAppealFileDownload(f) {
  if (!f?.originAttachmentUrl) {
    ElMessage.warning('文件链接缺失，无法下载')
    return
  }
  try {
    const downloadUrl = f.originAttachmentUrl
    const link = document.createElement('a')
    link.download = `${f.originAttachmentCreateByTxt || '未知上传人'}-${f.originAttachmentName}`
    link.href = downloadUrl
    link.target = '_blank'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    ElMessage.success('文件下载成功')
  } catch (e) {
    console.error('文件下载失败：', e)
    ElMessage.error('文件链接异常，无法下载')
  }
}

// 打开申诉附件弹窗
function handleAppealFileView() {
  appealFileVisible.value = true
}

// 附件相关方法
function handlefileNew() {
  dialogVisibleNew.value = true
}
function endNew() {
  dialogVisibleNew.value = false
}
function onSubNew() {
  dialogVisibleNew.value = false
}
function handleSuccess(response) {
  if (response.data && response.data.length > 0) {
    const file = response.data[0]
    file.name = file.fileName
    fileList.value.push(file)
    ElMessage.success('附件上传成功')
  } else {
    ElMessage.error('附件上传失败，请重试')
  }
}
function handleRemove(file, fileList) {
  fileList.value = fileList
}
function filedownloads(f) {
  if (!f?.originAttachmentUrl) {
    ElMessage.warning('文件链接缺失，无法下载')
    return
  }
  try {
    const fileData = JSON.parse(f.originAttachmentUrl)
    filedownload(fileData)
      .then((response) => {
        const ext = f.originAttachmentName.split('.').pop() || 'bin'
        const mimeTypes = {
          pdf: 'application/pdf',
          doc: 'application/msword',
          docx: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
          xls: 'application/vnd.ms-excel',
          xlsx: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
          jpg: 'image/jpeg',
          png: 'image/png',
          txt: 'text/plain'
        }
        const blob = new Blob([response], {
          type: mimeTypes[ext.toLowerCase()] || 'application/octet-stream'
        })
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = `${f.originAttachmentCreateByTxt || '未知'}-${f.originAttachmentName}`
        document.body.appendChild(link)
        link.click()
        window.URL.revokeObjectURL(url)
        document.body.removeChild(link)
        ElMessage.success('文件下载成功')
      })
      .catch(() => {
        ElMessage.error('附件下载失败')
      })
  } catch (e) {
    ElMessage.error('文件链接异常，无法下载')
  }
}
function del(data) {
  ElMessageBox.confirm('是否确认删除该附件？', '确认', {
    type: 'warning'
  })
    .then(() => delFile(data.id))
    .then(() => {
      form.value.focInfos = form.value.focInfos.filter((item) => item.id !== data.id)
      ElMessage.success('附件删除成功')
    })
    .catch((error) => {
      if (error !== 'cancel') ElMessage.error('附件删除失败')
    })
}

// 页面挂载初始化
onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.app-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  margin-bottom: 16px;
  background: #fff;
  padding: 16px;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
}

.info-bar {
  margin-bottom: 24px;
  width: 100%;
}
.info-table {
  width: 100%;
  border-collapse: collapse;
  border: 1px solid #ebeef5;
  background: #fff;
  border-radius: 4px;
  overflow: hidden;
}
.info-table th,
.info-table td {
  padding: 12px 16px;
  border: 1px solid #ebeef5;
  text-align: left;
  font-size: 14px;
}
.info-table th {
  background-color: #fafafa;
  font-weight: 500;
  color: #606266;
  width: 100px;
}

.module {
  background: #fff;
  padding: 24px;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
  margin-bottom: 24px;
}

.module-title-wrap {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 0 0 20px 0;
  padding-bottom: 12px;
  border-bottom: 1px solid #ebeef5;
}
.module-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.show-module {
  width: 100%;
  display: flex;
  flex-wrap: wrap;
  gap: 16px 0;
}
.show-item {
  width: 48%;
  display: flex;
  align-items: flex-start;
  font-size: 14px;
}
.show-label {
  width: 120px;
  font-weight: 500;
  color: #606266;
  white-space: nowrap;
  padding-top: 4px;
}
.show-value {
  flex: 1;
  color: #303133;
  line-height: 22px;
  word-break: break-all;
}
.show-multi {
  line-height: 24px;
  padding-top: 2px;
}

// 业务单据号链接样式
.business-id-link {
  color: #409eff !important;
  cursor: pointer;
  text-decoration: underline;
  transition: color 0.2s;

  &:hover {
    color: #66b1ff !important;
  }

  &.loading {
    cursor: wait;
    opacity: 0.8;
  }
}

// 空状态样式
.empty-tip {
  text-align: center;
  padding: 40px 0;
  color: #909399;
  font-size: 14px;
}

// 角标样式
.badge-num {
  margin-left: 4px;
  :deep(.el-badge__content) {
    height: 18px;
    margin-top: 2px;
    line-height: 18px;
    min-width: 18px;
    font-size: 12px;
    background-color: #909399;
  }
}

// 申诉确认按钮样式
.appeal-confirm-group {
  display: flex;
  gap: 20px;
  padding: 4px 0;

  .appeal-btn {
    width: 110px;
    height: 36px;
    font-size: 14px;
    border: 1px solid #dcdfe6;
    background: transparent;
    color: #606266;
    transition: all 0.2s;

    &:hover {
      border-color: #c0c4cc;
      color: #303133;
    }
  }

  .success-btn {
    &.active {
      background-color: #67c23a;
      border-color: #67c23a;
      color: #fff !important;
    }

    &:not(.active):hover {
      border-color: #67c23a;
      color: #67c23a;
    }
  }

  .danger-btn {
    &.active {
      background-color: #f56c6c;
      border-color: #f56c6c;
      color: #fff !important;
    }

    &:not(.active):hover {
      border-color: #f56c6c;
      color: #f56c6c;
    }
  }
}

// 补充说明必填提示
.required-tip {
  position: absolute;
  left: 0;
  bottom: -20px;
  font-size: 12px;
  color: #f56c6c;
}

// 上传区域样式
.upload-file {
  width: 100%;
  margin-top: 10px;
}

// 表单样式
:deep(.vxe-form--item) {
  margin-bottom: 20px;
}
:deep(.vxe-textarea) {
  min-height: 90px;
  resize: vertical;
}
:deep(.vxe-select--wrapper),
:deep(.vxe-input--wrapper) {
  width: 100%;
}
:deep(.vxe-form--item-title) {
  display: inline-flex;
  align-items: center;
}
.red-star {
  color: #f56c6c;
  margin-right: 4px;
}
// 响应式适配
@media (max-width: 1200px) {
  .show-item {
    width: 100%;
  }
  .appeal-confirm-group {
    flex-direction: column;
    gap: 10px;
  }
  .appeal-confirm-group .appeal-btn {
    width: 100%;
  }
}
</style>