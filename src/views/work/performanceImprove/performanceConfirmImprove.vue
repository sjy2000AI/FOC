<template>
  <div class="app-container">
    <!-- 顶部标题区域 -->
    <div class="top-title-wrapper">
      <div class="top-title">
        <span class="title-text">绩效改进结果确认</span>
        <span class="range-info">
          <span class="range-start">{{ performanceImproveList.timeImproveStart }}</span>
          <span class="range-separator">至</span>
          <span class="range-end">{{ performanceImproveList.timeImproveEnd }}</span>
        </span>
      </div>
    </div>
    <!-- 核心容器 -->
    <div class="header-wrapper">
      <!-- 左上角蓝色圆角标题块（与边框融合） -->
      <div class="page-header">
        绩效改进-{{ performanceImproveList.improveNumber }}-{{ performanceImproveList.userName }}
      </div>

      <!-- 信息表格区域（el-descriptions 适配数据字段） -->
      <div class="info-table">
        <el-descriptions :column="5" border class="custom-descriptions" :span="8">
          <el-descriptions-item label="单据类型">{{
            performanceImproveList.documentTypeDesc
          }}</el-descriptions-item>
          <el-descriptions-item label="考核周期">{{
            performanceImproveList.evaluationCycle
          }}</el-descriptions-item>
          <el-descriptions-item label="不达标项目">{{
            performanceImproveList.nonCompliantItem
          }}</el-descriptions-item>
          <el-descriptions-item label="连续不达标月数">{{
            performanceImproveList.nonCompliantMonth
          }}</el-descriptions-item>
          <el-descriptions-item label="触发绩效改进计划时间">{{
            performanceImproveList.timeCreateImprove
          }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <!-- 不达标描述区域 -->
      <div class="desc-section">
        <div class="desc-title">绩效表现不达标描述：</div>
        <div class="desc-content" v-html="performanceImproveList.nonCompliantDesc"></div>
      </div>

      <!-- 原因分析补充 -->
      <div class="form-group">
        <label class="form-label">原因分析补充：</label>
        <textarea
          class="form-textarea"
          placeholder="请对绩效不达标的情况进行根本原因分析..."
          v-model="performanceImproveList.causeAnalysisDesc"
          readonly
        ></textarea>
      </div>

      <!-- 改进措施方法 -->
      <div class="form-group">
        <label class="form-label">改进措施方法：</label>
        <textarea
          class="form-textarea"
          placeholder="请输入具体的改进措施和执行方案"
          v-model="performanceImproveList.improveMethods"
          readonly
        ></textarea>
      </div>

      <!-- 绩效改进区间 -->
      <div class="form-group">
        <label class="form-label">绩效改进区间：</label>
        <div class="date-range">
          <span class="range-start">{{ performanceImproveList.timeImproveStart }}</span>
          <span class="range-separator">至</span>
          <span class="range-end">{{ performanceImproveList.timeImproveEnd }}</span>
        </div>
      </div>

      <!-- 阶段目标&成果 -->
      <div class="stage-target-section">
        <div class="section-title-wrapper">
          <div class="section-title">阶段目标&成果</div>
          <el-button type="primary" size="small" @click="handleRefresh" class="refresh-button">
            刷新情况
          </el-button>
        </div>
        <div class="stage-target-grid">
          <div
            v-for="(stage, index) in sortedPerformanceImproveInfoList"
            :key="`${stage.performanceImproveNumber}-${stage.performanceImprovePhase}`"
            :class="['stage-item', getStageStatusClass(stage)]"
          >
            <!-- 阶段考核指标标题 -->
            <div class="target-label">
              阶段考核指标：{{ stage.improveDimension }} ({{ stage.stageStartTime }} -
              {{ stage.stageEndTime }})
            </div>

            <!-- 进度条 -->
            <div class="progress-bar">
              <div class="progress-fill" :style="{ width: getProgressWidth(stage) }"></div>
            </div>

            <!-- 当前值 / 目标值 -->
            <div class="current-value">
              当前值：{{
                stage.phaseDocumentStandCountFinished !== null &&
                stage.phaseDocumentStandCountFinished !== undefined &&
                stage.phaseDocumentStandCountFinished !== ''
                  ? stage.phaseDocumentStandCountFinished
                  : '暂无'
              }}
              / 目标值：{{
                stage.phaseDocumentStandCountTarget !== null &&
                stage.phaseDocumentStandCountTarget !== undefined &&
                stage.phaseDocumentStandCountTarget !== ''
                  ? stage.phaseDocumentStandCountTarget
                  : '暂无'
              }}
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 填写确认结果模块 -->
    <div class="header-wrapper" v-if="performanceImproveList.billFlag === '5' || isReadOnly">
      <div class="page-header">填写确认结果</div>

      <div class="info-table">
        <div class="form-group">
          <!-- 是否达到改进目标 -->
          <div class="field-wrapper">
            <label class="form-label">是否达到改进目标：</label>
            <el-select
              v-model="performanceImproveList.isMeetImprovementTarget"
              placeholder="请选择"
              style="width: 100px"
              :disabled="isReadOnly"
            >
              <el-option label="是" value="1" />
              <el-option label="否" value="0" />
            </el-select>
          </div>
        </div>

        <div class="form-group" v-if="performanceImproveList.isMeetImprovementTarget === '0'">
          <!-- 差距体现 -->
          <div class="field-wrapper">
            <label class="form-label">未达改进目标，差距体现：</label>
            <textarea
              v-model="performanceImproveList.improveGap"
              placeholder="请描述未达标的具体原因或差距项..."
              class="form-textarea"
              style="height: 80px; margin-top: 8px"
              :readonly="isReadOnly"
            ></textarea>
          </div>
        </div>

        <!-- 按钮组 -->
        <div class="form-group">
          <div class="button-wrapper">
            <el-button type="warning" size="small" @click="handleUploadInterview">
              {{
                attachmentList.length > 0
                  ? `下载面谈记录(${attachmentList.length})`
                  : '下载面谈记录'
              }}
            </el-button>
            <el-button
              type="primary"
              size="small"
              @click="handleUploadConfirmationResult"
            >
              上传确认结果
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 固定在底部右侧的按钮组 -->
    <div class="fixed-button-group">
      <el-button
        type="primary"
        size="small"
        class="save-button"
        @click="handleSave"
        v-if="!isReadOnly"
        >保存</el-button
      >
      <el-button
        type="primary"
        size="small"
        class="print-button"
        @click="handlePrint"
        :loading="printLoading"
        >打印</el-button
      >
      <el-button
        type="success"
        size="small"
        class="submit-button"
        @click="handleSubmit"
        v-if="!isReadOnly"
        >✔提交</el-button
      >
    </div>
  </div>

  <!-- 遮罩层 -->
  <div v-if="refreshing" class="loading-overlay">
    <div class="loading-spinner">
      <div class="spinner"></div>
      <p>正在刷新达成情况，请稍候...</p>
    </div>
  </div>

  <!-- 下载面谈记录管理模态框 -->
  <vxe-modal
    v-model="showUploadDialog"
    title="下载面谈记录"
    width="60%"
    height="60%"
    resize
    esc-closable
    destroy-on-close
  >
    <template #default>
      <div style="padding: 20px">
        <!-- 上传头部区域 -->
        <div class="upload-header">
          <div class="upload-info">
            <span>最多上传10个文件，重复上传不会覆盖，点击文件名下载文件</span>
          </div>
          <div class="upload-actions">
            <span>附件：{{ attachmentList.length }} </span>
            <el-button
              type="primary"
              icon="Plus"
              size="small"
              @click="triggerUpload"
              class="add-attachment-btn"
              :disabled="true"
            >
            </el-button>
          </div>
        </div>

        <!-- 上传组件（初始隐藏） -->
        <el-upload
          ref="interviewUploadRef"
          drag
          :limit="10"
          :action="uploadUrl"
          :headers="uploadHeaders"
          :on-success="handleInterviewUploadSuccess"
          :on-exceed="handleFileExceed"
          :file-list="attachmentList"
          :auto-upload="true"
          style="margin-bottom: 20px; display: none"
          id="upload-component"
          :disabled="true"
        >
          <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
          <template #tip>
            <div class="el-upload__tip">
              最多上传10个文件，重复上传不会覆盖，上传成功后自动保存至数据库
            </div>
          </template>
        </el-upload>

        <!-- 已上传附件列表 -->
        <div class="attachment-list" v-if="attachmentList.length > 0">
          <div v-for="(file, index) in attachmentList" :key="index" class="attachment-item">
            <div class="file-info">
              <i class="el-icon-document"></i>
              <div
                class="file-name"
                @click="downloadAttachment(file)"
                style="cursor: pointer; color: #409eff; text-decoration: underline"
              >
                {{ file.name }}
              </div>
              <div class="file-meta">
                <span>创建人：{{ file.createBy || '系统' }}</span>
                <span>· 创建时间：{{ file.createTime || '-' }}</span>
                <span>· 文件大小：{{ formatFileSize(file.size) }}</span>
                <span>· 附件类型：{{ file.fileType || '未知' }}</span>
              </div>
            </div>
            <el-button type="text" @click="removeAttachment(file.id)" :disabled="true">
              <i class="el-icon-delete"></i> 删除
            </el-button>
          </div>
        </div>
      </div>
    </template>
  </vxe-modal>

  <!-- 上传确认结果附件管理模态框 -->
  <vxe-modal
    v-model="showConfirmationUploadDialog"
    title="上传确认结果附件"
    width="60%"
    height="60%"
    resize
    esc-closable
    destroy-on-close
  >
    <template #default>
      <div style="padding: 20px">
        <!-- 上传头部区域 -->
        <div class="upload-header">
          <div class="upload-info">
            <span>最多上传10个文件，重复上传不会覆盖，点击文件名下载文件</span>
          </div>
          <div class="upload-actions">
            <span>附件：{{ confirmationAttachmentList.length }} </span>
            <el-button
              type="primary"
              icon="Plus"
              size="small"
              @click="triggerConfirmationUpload"
              class="add-attachment-btn"
              :disabled="isReadOnly"
            >
            </el-button>
          </div>
        </div>

        <!-- 上传组件（初始隐藏） -->
        <el-upload
          ref="confirmationUploadRef"
          drag
          :limit="10"
          :action="uploadUrl"
          :headers="uploadHeaders"
          :on-success="handleConfirmationUploadSuccess"
          :on-exceed="handleFileExceed"
          :file-list="confirmationAttachmentList"
          :auto-upload="true"
          style="margin-bottom: 20px; display: none"
          id="confirmation-upload-component"
          :disabled="isReadOnly"
        >
          <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
          <template #tip>
            <div class="el-upload__tip">
              最多上传10个文件，重复上传不会覆盖，上传成功后自动保存至数据库
            </div>
          </template>
        </el-upload>

        <!-- 已上传确认结果附件列表 -->
        <div class="attachment-list" v-if="confirmationAttachmentList.length > 0">
          <div
            v-for="(file, index) in confirmationAttachmentList"
            :key="index"
            class="attachment-item"
          >
            <div class="file-info">
              <i class="el-icon-document"></i>
              <div
                class="file-name"
                @click="downloadAttachment(file)"
                style="cursor: pointer; color: #409eff; text-decoration: underline"
              >
                {{ file.name }}
              </div>
              <div class="file-meta">
                <span>创建人：{{ file.createBy || '系统' }}</span>
                <span>· 创建时间：{{ file.createTime || '-' }}</span>
                <span>· 文件大小：{{ formatFileSize(file.size) }}</span>
                <span>· 附件类型：{{ file.fileType || '未知' }}</span>
              </div>
            </div>
            <el-button type="text" @click="removeConfirmationAttachment(file.id)">
              <i class="el-icon-delete"></i> 删除
            </el-button>
          </div>
        </div>
      </div>
    </template>
  </vxe-modal>

  <div ref="printContainer" style="display: none"></div>
</template>

<script setup>
import { ref, onMounted, computed, nextTick, watch } from 'vue'
import 'vxe-table/lib/style.css'
import { ElMessage, ElDescriptions, ElDescriptionsItem } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import {
  getPerformanceImprove,
  refreshAchievements,
  updatePerformanceImprove
} from '@/api/work/performanceImprove'
import {
  listAttachment,
  addAttachment,
  delAttachment
} from '@/api/work/PerformanceImproveAttachment'
import { listPerformanceImproveInfo } from '@/api/work/PerformanceImproveInfo'
import { getToken } from '@//utils/auth'
import VXETable from 'vxe-table'
import yiHaiLogo from '@/components/PrintModel/ImageResources/yiHaiLogo.png'
// eslint-disable-next-line import/no-unresolved
import printModel from '@/components/PrintModel/perform-improve.html?raw'
// 表单引用
const route = useRoute()
const router = useRouter()
// 页面只读状态控制
const isReadOnly = ref(false)
/* performanceImproveList字段为
        id: null,
        improveNumber: null,
        ownerId: null,
        userName: null,
        evaluationTeam: null,
        evaluationCycle: null,
        dayDocumentStandCountTarget: null,
        dayDocumentStandCountFinished: null,
        documentTypeDesc: null,
        errorPercentTarget: null,
        errorPercentFinished: null,
        nonCompliantItem: null,
        nonCompliantMonth: null,
        nonCompliantDesc: null,
        causeAnalysisDesc: null,
        isCreaedImprove: null,
        noCauseAnalysisDesc: null,
        improveMethods: null,
        timeImproveStart: null,
        timeImproveEnd: null,
        histImprovement: null,
        billFlag: null,
        fileUrl: null,
        isMeetImprovementTarget: null,
        improveGap: null,
        timeCreateImprove: null,
        createBy: null,
        createTime: null,
        updateBy: null,
        updateTime: null,
        remark: null,
        isDeleted: null,
        version: null
 */
const performanceImproveList = ref([])

/* performanceImproveInfoList字段为
          performanceImproveNumber: null,
          performanceImprovePhase: null,
          phaseDocumentStandCountTarget: null,
          phaseDocumentStandCountFinished: null,
          improveDimension: null,
          phaseResult: null,
          stageStartTime: null,
          stageEndTime: null,
          billFlag: null,
 */
const performanceImproveInfoList = ref([])

// 在组件中添加原始数据存储
const originalPerformanceImproveInfoList = ref([])

// 保存按钮点击处理函数
const handleSave = async () => {
  // 只读模式，不允许保存
  if (isReadOnly.value) {
    ElMessage.warning('当前为只读模式，无法保存')
    return
  }

  try {
    // 1. 保存主表数据 (performanceImproveList)
    const mainData = { ...performanceImproveList.value }
    await updatePerformanceImprove(mainData)
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error(`保存失败: ${error.message || '未知错误'}`)
  }
}

const handleSubmit = async () => {
  // 只读模式，不允许提交
  if (isReadOnly.value) {
    ElMessage.warning('当前为只读模式，无法提交')
    return
  }

  // 校验确认结果附件是否为空
  // eslint-disable-next-line no-use-before-define
  if (confirmationAttachmentList.value.length === 0) {
    ElMessage.warning('请先上传确认结果附件，上传确认结果附件后方可提交')
    return
  }

  try {
    // 1. 设置 billFlag 为 '9' (表示已提交状态)
    performanceImproveList.value.billFlag = '9'

    // 2. 保存主表数据 (包括更新后的 billFlag)
    const mainData = { ...performanceImproveList.value }
    await updatePerformanceImprove(mainData)

    ElMessage.success('提交成功')

    // 提交成功后返回上级路由
    await router.push('/work/performance/performanceImprove')

    // 3. 提交成功后可选择性地刷新页面或返回上一页
    // 例如: router.go(-1) 或 router.push('/some/path')
  } catch (error) {
    // 如果提交失败，可以考虑恢复原来的 billFlag 值
    // 或者让后台处理回滚逻辑 1
    ElMessage.error(`提交失败: ${error.message || '未知错误'}`)
  }
}

// 确认结果附件上传相关
const showConfirmationUploadDialog = ref(false)
const confirmationUploadRef = ref()
const confirmationUploadVisible = ref(false)

// 确认结果附件列表
const confirmationAttachmentList = ref([])

// 上传面谈记录相关
const showUploadDialog = ref(false)
const interviewUploadRef = ref()
const uploadUrl = ref('/prod-api/file/aws-s3/foc-upload')
const uploadHeaders = ref({ Authorization: `Bearer ${getToken()}` })
// 附件列表（用于展示和操作）
const attachmentList = ref([])
// 是否正在加载附件
const loadingAttachments = ref(false)
const uploadVisible = ref(false)

// 触发上传功能
const triggerUpload = () => {
  uploadVisible.value = true
  nextTick(() => {
    document.getElementById('upload-component').style.display = 'block'
  })
}

// 触发确认结果附件上传功能
const triggerConfirmationUpload = () => {
  confirmationUploadVisible.value = true
  nextTick(() => {
    document.getElementById('confirmation-upload-component').style.display = 'block'
  })
}

// 下载面谈记录按钮点击事件
const handleUploadInterview = () => {
  showUploadDialog.value = true
  uploadVisible.value = false // 初始隐藏上传组件

  // 加载附件列表
  // eslint-disable-next-line no-use-before-define
  loadAttachments()
}

// 上传确认结果附件按钮点击事件
const handleUploadConfirmationResult = () => {
  showConfirmationUploadDialog.value = true
  confirmationUploadVisible.value = false // 初始隐藏上传组件

  // 加载确认结果附件列表
  // eslint-disable-next-line no-use-before-define
  loadConfirmationAttachments()
}

// 加载当前改进计划的确认结果附件
const loadConfirmationAttachments = async () => {
  if (!performanceImproveList.value.improveNumber) return

  try {
    const res = await listAttachment({
      improveNumber: performanceImproveList.value.improveNumber,
      pushTimes: '2' // 2为最终结果的阶段
    })
    if (res.code === 200) {
      // 根据后端返回的实际数据结构，使用 rows 而不是 data
      const attachmentData = res.rows || res.data || []

      // 将接口返回的附件数据格式化为 el-upload 所需结构
      confirmationAttachmentList.value = attachmentData.map((item) => {
        const fileName = item.fileUrl.split('/').pop() // 提取文件名
        const fileExtension = fileName.substring(fileName.lastIndexOf('.')) || '未知' // 提取扩展名

        return {
          id: item.id,
          name: fileName,
          url: item.fileUrl,
          size: item.size || 0,
          createBy: item.createBy,
          createTime: item.createTime,
          fileType: fileExtension || item.remark || '附件'
        }
      })
    } else {
      // 处理后端返回的错误情况
      console.error('API Error:', res)
      ElMessage.error(`加载确认结果附件失败：${res.msg || '未知错误'}`)
    }
  } catch (error) {
    console.error('Load confirmation attachments error:', error)
    ElMessage.error(`加载确认结果附件失败：${error.message || '网络请求失败'}`)
  }
}

// 加载当前改进计划的所有附件
const loadAttachments = async () => {
  if (!performanceImproveList.value.improveNumber) return

  loadingAttachments.value = true
  try {
    const res = await listAttachment({
      improveNumber: performanceImproveList.value.improveNumber,
      pushTimes: '1'
    })
    if (res.code === 200) {
      // 根据后端返回的实际数据结构，使用 rows 而不是 data
      const attachmentData = res.rows || res.data || []

      // 将接口返回的附件数据格式化为 el-upload 所需结构
      attachmentList.value = attachmentData.map((item) => {
        const fileName = item.fileUrl.split('/').pop() // 提取文件名
        const fileExtension = fileName.substring(fileName.lastIndexOf('.')) || '未知' // 提取扩展名

        return {
          id: item.id,
          name: fileName,
          url: item.fileUrl,
          size: item.size || 0,
          createBy: item.createBy,
          createTime: item.createTime,
          fileType: fileExtension || item.remark || '附件'
        }
      })
    } else {
      // 处理后端返回的错误情况
      console.error('API Error:', res)
      ElMessage.error(`加载附件失败：${res.msg || '未知错误'}`)
    }
  } catch (error) {
    console.error('Load attachments error:', error)
    ElMessage.error(`加载附件失败：${error.message || '网络请求失败'}`)
  } finally {
    loadingAttachments.value = false
  }
}

// 上传成功回调 —— 保存到数据库并刷新列表
const handleInterviewUploadSuccess = async (response) => {
  console.log('Upload success response:', response)
  if (response && response.data && response.data.length > 0) {
    const uploadedFile = response.data[0]

    // 构造附件对象
    const attachmentData = {
      improveNumber: performanceImproveList.value.improveNumber, // 关联改进计划单号
      fileUrl: uploadedFile.fileUrl, // 文件访问路径
      size: uploadedFile.fileSize,
      pushTimes: '1',
      remark: '面谈记录附件',
      version: 0
    }

    try {
      // 调用 API 保存附件到数据库
      const result = await addAttachment(attachmentData)
      if (result.code === 200) {
        ElMessage.success('附件上传并保存成功')

        // 刷新附件列表
        await loadAttachments()
      } else {
        ElMessage.error('附件保存失败，请重试')
      }
    } catch (error) {
      ElMessage.error(`附件保存异常：${error.message}`)
    }
  }
}

// 确认结果附件上传成功回调
const handleConfirmationUploadSuccess = async (response) => {
  console.log('Confirmation upload success response:', response)
  if (response && response.data && response.data.length > 0) {
    const uploadedFile = response.data[0]

    // 构造确认结果附件对象
    const attachmentData = {
      improveNumber: performanceImproveList.value.improveNumber, // 关联改进计划单号
      fileUrl: uploadedFile.fileUrl, // 文件访问路径
      size: uploadedFile.fileSize,
      pushTimes: '2', // 修改为2
      remark: '确认结果附件',
      version: 0
    }

    try {
      // 调用 API 保存附件到数据库
      const result = await addAttachment(attachmentData)
      if (result.code === 200) {
        ElMessage.success('确认结果附件上传并保存成功')

        // 刷新确认结果附件列表
        await loadConfirmationAttachments()
      } else {
        ElMessage.error('确认结果附件保存失败，请重试')
      }
    } catch (error) {
      ElMessage.error(`确认结果附件保存异常：${error.message}`)
    }
  }
}

// 删除附件
const removeAttachment = async (id) => {
  try {
    await delAttachment(id)
    ElMessage.success('附件删除成功')
    await loadAttachments() // 刷新列表
  } catch (error) {
    ElMessage.error(`删除失败：${error.message}`)
  }
}

// 删除确认结果附件
const removeConfirmationAttachment = async (id) => {
  try {
    await delAttachment(id)
    ElMessage.success('确认结果附件删除成功')
    await loadConfirmationAttachments() // 刷新列表
  } catch (error) {
    ElMessage.error(`删除确认结果附件失败：${error.message}`)
  }
}

// 文件数量超出限制时的回调
const handleFileExceed = (files) => {
  ElMessage.warning('只能上传一个文件，新文件将覆盖原文件')
  // 清空当前文件列表
  interviewUploadRef.value.clearFiles()
  // 添加新文件
  files.forEach((file) => {
    interviewUploadRef.value.handleStart(file)
    interviewUploadRef.value.submit()
  })
}

// 下载附件
const downloadAttachment = async (file) => {
  try {
    // 创建一个隐藏的下载链接
    const link = document.createElement('a')
    link.href = file.url // 使用文件的URL
    link.target = '_blank' // 在新窗口打开
    link.download = file.name // 指定下载的文件名
    link.style.display = 'none'

    // 添加到文档中并触发点击
    document.body.appendChild(link)
    link.click()

    // 清理
    document.body.removeChild(link)
  } catch (error) {
    console.error('下载附件失败:', error)
    ElMessage.error('下载附件失败')
  }
}

// 格式化文件大小（KB/MB）
const formatFileSize = (bytes) => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return `${parseFloat((bytes / k ** i).toFixed(2))} ${sizes[i]}`
}

// 计算进度条宽度
const getProgressWidth = (stage) => {
  const { phaseDocumentStandCountFinished, phaseDocumentStandCountTarget } = stage

  // 修正判断逻辑，将 null、undefined、'' 视为无效值，但 0 是有效值
  if (
    phaseDocumentStandCountFinished === null ||
    phaseDocumentStandCountFinished === undefined ||
    phaseDocumentStandCountFinished === '' ||
    phaseDocumentStandCountTarget === null ||
    phaseDocumentStandCountTarget === undefined ||
    phaseDocumentStandCountTarget === ''
  ) {
    return '0%'
  }

  const currentValue = parseFloat(phaseDocumentStandCountFinished)
  const targetValue = parseFloat(phaseDocumentStandCountTarget)

  // 默认：越高越好（适用于除“错误率”外的所有维度）
  let width = '0%'
  if (currentValue >= targetValue) {
    width = '100%'
  } else {
    const ratio = currentValue / targetValue
    width = `${Math.min(ratio * 100, 100)}%`
  }

  // 特殊情况：错误率越低越好
  if (stage.improveDimension === '高效运营-错误率') {
    if (currentValue <= targetValue) {
      width = '100%'
    } else {
      const ratio = targetValue / currentValue
      width = `${Math.min(ratio * 100, 100)}%`
    }
  }

  return width
}

// 根据阶段时间排序的列表
const sortedPerformanceImproveInfoList = computed(() => {
  if (!performanceImproveInfoList.value || performanceImproveInfoList.value.length === 0) {
    return []
  }

  // 按阶段开始时间排序
  return [...performanceImproveInfoList.value].sort((a, b) => {
    return new Date(a.stageStartTime) - new Date(b.stageStartTime)
  })
})

// 获取当前日期，用于判断阶段状态
const getCurrentDate = () => {
  return new Date()
}

// 判断阶段状态的函数
const getStageStatusClass = (stage) => {
  const currentDate = getCurrentDate()
  const startDate = new Date(stage.stageStartTime)
  const endDate = new Date(stage.stageEndTime)

  // 如果当前日期在阶段时间内，为当前阶段
  if (currentDate >= startDate && currentDate <= endDate) {
    return 'current-stage'
  }
  // 如果当前日期在阶段开始时间之前，为未来阶段
  if (currentDate < startDate) {
    return 'future-stage'
  }
  // 否则为已过去的阶段
  return 'past-stage'
}

const printLoading = ref(false)
const printContainer = ref(null)

const handlePrint = async () => {
  try {
    printLoading.value = true
    await nextTick() // 确保获取最新数据
    const mainData = performanceImproveList.value
    const tableData = performanceImproveInfoList.value

    // 1. 转换Logo路径
    const logoUrl = yiHaiLogo

    // 2. 构建要传递的完整数据，确保数据可序列化
    const printData = {
      logoUrl,
      userName: mainData.userName || '',
      nonCompliantDesc: mainData.nonCompliantDesc || '',
      causeAnalysisDesc: mainData.causeAnalysisDesc || '',
      improveMethods: mainData.improveMethods || '',
      improveTime: `${mainData.timeImproveStart || ''} 至 ${mainData.timeImproveEnd || ''}`,
      isMeetImprovementTarget: mainData.isMeetImprovementTarget || '',
      improveGap: mainData.improveGap || '',
      tableData: tableData ? JSON.parse(JSON.stringify(tableData)) : [] // 确保数据可克隆
    }

    // 3. 通过 fetch 获取 HTML 内容
    let htmlContent = printModel
    // 在写入文档前替换图片路径占位符
    htmlContent = htmlContent.replace('{{logoUrl}}', printData.logoUrl)

    // 4. 创建新窗口并写入内容
    const printWindow = window.open('', '_blank', 'width=800,height=600')
    printWindow.document.write(htmlContent)
    printWindow.document.close()

    // 5. 等待内容加载完成后传递数据
    printWindow.onload = function () {
      // 使用 JSON 序列化确保数据可传输
      printWindow.postMessage(JSON.parse(JSON.stringify(printData)), '*')

      // 确保数据渲染完成后再打印
      setTimeout(() => {
        printWindow.focus()
        printWindow.print()
        // 不自动关闭，让用户决定是否关闭
        // printWindow.close()
      }, 1000)
    }
  } catch (error) {
    ElMessage.error(`打印失败：${error.message || '系统异常'}`)
  } finally {
    printLoading.value = false
  }
}

const refreshing = ref(false)

function handleRefresh() {
  if (!performanceImproveList.value || performanceImproveList.value.length === 0) {
    VXETable.modal.message({ content: '暂无数据需要刷新', status: 'info' })
    return
  }

  // 设置刷新状态，防止重复点击
  refreshing.value = true

  VXETable.modal.message({ content: '正在刷新达成情况...', status: 'info' })
  refreshAchievements([performanceImproveList.value])
    .then(() => {
      VXETable.modal.message({ content: '刷新成功', status: 'success' })
      getList() // 刷新表格数据
    })
    .catch((error) => {
      console.error('刷新达成情况失败:', error)
      VXETable.modal.message({ content: '刷新失败', status: 'error' })
    })
    .finally(() => {
      // 操作完成后恢复状态
      refreshing.value = false
    })
}

function getList() {
  if (route.params.id) {
    getPerformanceImprove(route.params.id).then((response) => {
      performanceImproveList.value = response.data

      // 设置默认值：如果 isMeetImprovementTarget 没有值，则默认为 "1"（是）
      if (!performanceImproveList.value.isMeetImprovementTarget) {
        performanceImproveList.value.isMeetImprovementTarget = '1'
      }

      // 根据improveNumber获取相关的子表数据
      listPerformanceImproveInfo({
        performanceImproveNumber: response.data.improveNumber
      }).then((infoResponse) => {
        // 将子表数据直接赋值给performanceImproveInfoList
        performanceImproveInfoList.value = infoResponse.rows
        // 保存原始数据用于后续对比
        originalPerformanceImproveInfoList.value = [...(infoResponse.rows || [])]
      })
    })
  }
}

// 监听改进目标达成状态的变化
watch(
  () => performanceImproveList.value.isMeetImprovementTarget,
  (newValue) => {
    if (newValue === '1') {
      // 选择"是"时清空差距体现
      performanceImproveList.value.improveGap = ''
    }
  }
)

// 页面加载时获取数据
onMounted(async () => {
  // 检查路由查询参数中的 identity 是否为"综合"
  if (route.query.identity === '综合') {
    isReadOnly.value = true
  } else if (route.query.identity === '经理') {
    isReadOnly.value = true
  } else if (route.query.identity === '只读') {
    isReadOnly.value = true
  }
  // 通过路由参数中的 id 获取详细数据
  if (route.params.id) {
    getPerformanceImprove(route.params.id).then((response) => {
      performanceImproveList.value = response.data
      // 根据improveNumber获取相关的子表数据
      listPerformanceImproveInfo({
        performanceImproveNumber: response.data.improveNumber
      }).then((infoResponse) => {
        // 将子表数据直接赋值给performanceImproveInfoList
        performanceImproveInfoList.value = infoResponse.rows
        // 保存原始数据用于后续对比
        originalPerformanceImproveInfoList.value = [...(infoResponse.rows || [])]
      })
    })
  }
})
</script>

<style scoped>
.app-container {
  max-width: 95%;
  margin: 30px auto;
  padding: 0 20px;
  font-family: 'Inter', 'Microsoft YaHei', sans-serif;
}

/* 核心容器：定制边框+阴影 */
.header-wrapper {
  position: relative;
  border: 1px solid #e5e7eb;
  border-radius: 0 8px 8px 8px; /* 仅右下、左下、右上圆角 */
  overflow: hidden;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.06);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 悬浮升层效果 */
.header-wrapper:hover {
  box-shadow: 0 10px 24px rgba(64, 158, 255, 0.12);
  transform: translateY(-2px);
}

/* 调整模块间距 */
.header-wrapper + .header-wrapper {
  margin-top: 30px;
}

/* 左上角蓝色圆角标题块 */
.page-header {
  position: absolute;
  top: -1px;
  left: -1px;
  background: linear-gradient(90deg, #409eff 0%, #66b1ff 100%);
  color: #fff;
  padding: 10px 24px;
  font-size: 18px;
  font-weight: 600;
  border-radius: 8px 0 8px 0; /* 左上角+右下角小圆角，增强设计感 */
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
  z-index: 10;
}

/* 信息表格区域：适配标题块位置 */
.info-table {
  padding-top: 50px; /* 给标题块预留空间，避免遮挡 */
  background-color: #fff;
}

/* 定制 el-descriptions 样式 */
.custom-descriptions {
  --el-descriptions-border-color: #e5e7eb;
  --el-descriptions-header-bg-color: #f9fafb;
  border-top: none !important; /* 取消顶部边框，与容器边框融合 */
  --el-descriptions-column: 5;
  --el-descriptions-label-width: auto;
  --el-descriptions-content-width: auto;
}

.custom-descriptions .el-descriptions__label {
  font-weight: 500;
  color: #6b7280;
  background-color: #f9fafb;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.custom-descriptions .el-descriptions__content {
  color: #1f2937;
  line-height: 1.6;
  word-wrap: break-word;
  max-width: 100%;
}

/* 不达标描述区域 */
.desc-section {
  background-color: #f8fafc;
  padding: 20px 24px;
  margin-top: -1px; /* 抵消边框重叠 */
  border-top: 1px solid #e5e7eb;
}

.desc-title {
  font-size: 16px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 描述标题前小图标（增强视觉） */
.desc-title::before {
  content: '';
  width: 4px;
  height: 18px;
  background-color: #409eff;
  border-radius: 2px;
}

.desc-content {
  color: #4b5563;
  line-height: 1.8;
  white-space: pre-line;
}

/* 响应式适配：小屏幕自动换行 */
@media (max-width: 992px) {
  .custom-descriptions {
    --el-descriptions-column: 5;
    --el-descriptions-label-width: auto;
    --el-descriptions-content-width: auto;
  }
}

@media (max-width: 768px) {
  .custom-descriptions {
    --el-descriptions-column: 5;
    --el-descriptions-label-width: auto;
    --el-descriptions-content-width: auto;
  }

  .page-header {
    font-size: 16px;
    padding: 8px 16px;
  }

  .info-table {
    padding-top: 40px;
  }
}

/* 可拖动容器 */
.info-table-container {
  position: relative;
  min-height: 100px;
  overflow: hidden;
}

/* 拖动手柄 */
.resize-handle {
  position: absolute;
  right: -4px;
  top: 0;
  width: 8px;
  height: 100%;
  background: linear-gradient(90deg, transparent, #ccc);
  cursor: col-resize;
  z-index: 1;
}

/* 标题样式 */
.page-header,
.section-title {
  background: linear-gradient(90deg, #409eff 0%, #66b1ff 100%);
  color: white;
  padding: 8px 16px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  display: inline-block;
  z-index: 10;
}

.section-title-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

/* 表单组样式 */
.form-group {
  margin-top: 30px;
  margin-bottom: 20px;
  margin-left: 20px;
  margin-right: 20px;
}

.form-label {
  display: block;
  font-weight: 500;
  color: #374151;
  margin-bottom: 8px;
  font-size: 14px;
}

/* 输入框样式 */
.form-textarea {
  width: 100%;
  height: 80px;
  padding: 12px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
  line-height: 1.6;
  resize: vertical;
}

/* 日期选择器组 */
.date-range {
  display: flex;
  align-items: center;
  gap: 16px;
}

.range-separator {
  font-weight: 500;
  color: #6b7280;
}

/* 按钮样式 */
.add-stage-button,
.remove-button {
  border: none;
  border-radius: 4px;
  cursor: pointer;
  padding: 6px 12px;
  font-size: 12px;
  font-weight: 500;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 32px; /* 统一高度 */
}

.add-stage-button {
  background-color: #10b981;
  color: white;
  box-shadow: 0 2px 4px rgba(16, 185, 129, 0.2);
  transition: all 0.2s ease;
}

.add-stage-button:hover {
  background-color: #059669;
  transform: translateY(-1px);
}

.add-stage-button:active {
  transform: translateY(0);
}

.remove-button {
  background-color: #ef4444;
  color: white;
  box-shadow: 0 2px 4px rgba(239, 68, 68, 0.2);
  transition: all 0.2s ease;
}

.remove-button:hover {
  background-color: #dc2626;
  transform: translateY(-1px);
}

.remove-button:active {
  transform: translateY(0);
}

.button-wrapper {
  margin-left: auto; /* 将按钮推到最右边 */
  display: flex;
  align-items: center;
}

/* 阶段目标项 */
.stage-target-item {
  margin-bottom: 12px;
  padding: 12px;
  background-color: #f9fafb;
  border-radius: 4px;
  border: 1px solid #e5e7eb;
}

.target-row {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  width: 100%;
}

.form-label-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.add-button-wrapper {
  flex-shrink: 0;
}

.field-wrapper {
  flex: 1; /* 让每个字段容器平均分配剩余空间 */
  min-width: 0; /* 允许容器缩小 */
  display: flex;
  flex-direction: column;
  margin-right: 16px;
  align-items: flex-start;
}

.target-row {
  display: flex;
  align-items: center; /* 关键修改：让所有子元素垂直居中 */
  gap: 16px;
}

.field-label {
  font-size: 12px;
  font-weight: 500;
  color: #374151;
  margin-bottom: 4px;
  white-space: nowrap;
}

.upload-button-wrapper {
  margin-top: 16px;
  text-align: left;
}

.upload-button {
  background-color: #f59e0b; /* 橙色背景 */
  color: white;
  border: none;
  padding: 6px 12px;
  font-size: 12px;
  font-weight: 500;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.upload-button:hover {
  background-color: #d97706;
  transform: translateY(-1px);
}

.upload-button:active {
  transform: translateY(0);
}

/* 固定按钮组样式 */
.fixed-button-group {
  position: fixed;
  bottom: 30px;
  right: 30px;
  display: flex;
  gap: 12px;
  z-index: 999;
}

.save-button {
  background-color: #409eff;
  border-color: #409eff;
  color: white;
  padding: 6px 12px;
  font-size: 12px;
  border-radius: 4px;
}

.print-button {
  background-color: #409eff;
  border-color: #409eff;
  color: white;
  padding: 6px 12px;
  font-size: 12px;
  border-radius: 4px;
}

.start-plan-button {
  background-color: #52c41b;
  border-color: #52c41b;
  color: white;
  padding: 6px 12px;
  font-size: 12px;
  border-radius: 4px;
}

.cancel-plan-button {
  background-color: #d9d9d9;
  border-color: #d9d9d9;
  color: #333;
  padding: 6px 12px;
  font-size: 12px;
  border-radius: 4px;
}

/* 按钮悬停效果 */
.save-button:hover,
.print-button:hover,
.start-plan-button:hover,
.cancel-plan-button:hover {
  opacity: 0.8;
}

/* 不启动绩效改进模块样式 */
.no-improve-section {
  margin-top: 30px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  overflow: hidden;
  background-color: #fff;
}

/* 原因内容区域 */
.reason-content {
  padding: 20px;
}

/* 原因标签样式 */
.reason-label {
  font-weight: 500;
  color: #374151;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 原因文本样式 */
.reason-text {
  color: #4b5563;
  line-height: 1.6;
  white-space: pre-line;
  padding: 12px;
  background-color: #f9fafb;
  border-radius: 4px;
  border: 1px solid #e5e7eb;
  min-height: 40px;
}

/* 原因分析和改进措施 */
.form-group {
  margin-top: 20px;
  margin-left: 20px;
  margin-right: 20px;
}

.form-label {
  display: block;
  font-weight: 500;
  color: #374151;
  margin-bottom: 8px;
  font-size: 14px;
}

.form-textarea {
  width: 100%;
  height: 80px;
  padding: 12px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
  line-height: 1.6;
  resize: vertical;
  background-color: #f9fafb;
  color: #4b5563;
}

/* 绩效改进区间 */
.date-range {
  display: flex;
  align-items: center;
  gap: 16px;
  font-size: 14px;
  color: #1f2937;
}

.range-start,
.range-end {
  min-width: 100px;
  padding: 4px 8px;
  background-color: #f9fafb;
  border: 1px solid #e5e7eb;
  border-radius: 4px;
}

.range-separator {
  font-weight: 500;
  color: #6b7280;
}

/* 阶段目标&成果 */
.stage-target-section {
  margin-top: 30px;
  padding: 20px;
  background-color: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #ffffff;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.stage-target-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.stage-item {
  padding: 16px;
  background-color: #f9fafb;
  border-radius: 4px;
  border: 1px solid #e5e7eb;
}

.target-label {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
  margin-bottom: 8px;
}

.progress-bar {
  height: 12px;
  background-color: #e5e7eb;
  border-radius: 6px;
  overflow: hidden;
  margin-bottom: 8px;
}

.progress-fill {
  height: 100%;
  background-color: #10b981;
  border-radius: 6px;
}

.current-value {
  font-size: 12px;
  color: #6b7280;
}

.refresh-button {
  background-color: #409eff;
  border-color: #409eff;
  color: white;
  padding: 6px 12px;
  font-size: 12px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.refresh-button:hover {
  background-color: #3a86ff;
  transform: translateY(-1px);
}

/* 优化后的顶部标题样式 */
.top-title-wrapper {
  padding: 20px 0;
  margin-bottom: 20px;
}

.top-title {
  display: flex;
  align-items: center;
  gap: 16px;
  font-size: 18px;
  font-weight: 600;
  color: #374151;
  background-color: transparent;
  border: none;
  box-shadow: none;
  padding: 0;
  margin: 0;
}

.title-text {
  font-size: 18px;
  font-weight: 600;
  color: #374151;
  padding-right: 8px;
  position: relative;
  top: -1px;
}

.range-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #6b7280;
  font-weight: normal;
}

.range-start,
.range-end {
  min-width: 100px;
  padding: 4px 8px;
  background-color: #f9fafb;
  border: 1px solid #e5e7eb;
  border-radius: 4px;
  font-size: 14px;
}

.range-separator {
  font-weight: 500;
  color: #6b7280;
}

.stage-item.past-stage {
  opacity: 0.6;
  filter: grayscale(50%);
  background-color: #e5e7eb;
}

.stage-item.future-stage {
  background-color: #e0f2fe;
  border-color: #bae6fd;
}

.stage-item.current-stage {
  background-color: #ffffff;
  border: 2px solid #409eff;
  position: relative;
  box-shadow: 0 0 15px rgba(64, 158, 255, 0.4);
  animation: glow 2s infinite alternate;
}

/* 动态流光效果 */
@keyframes glow {
  from {
    box-shadow: 0 0 5px rgba(64, 158, 255, 0.4);
  }
  to {
    box-shadow: 0 0 20px rgba(64, 158, 255, 0.8);
  }
}

/* 添加更明显的流光效果 */
.stage-item.current-stage::before {
  content: '';
  position: absolute;
  top: -2px;
  left: -2px;
  right: -2px;
  bottom: -2px;
  border-radius: 6px;
  background: linear-gradient(45deg, transparent, rgba(64, 158, 255, 0.8), transparent);
  z-index: -1;
  animation: shine 3s infinite;
}

@keyframes shine {
  0% {
    transform: translateX(-100%) skewX(-25deg);
  }
  50% {
    transform: translateX(100%) skewX(-25deg);
  }
  100% {
    transform: translateX(100%) skewX(-25deg);
  }
}

/* 确保进度条和文字颜色在不同状态下保持一致 */
.stage-item.past-stage .target-label,
.stage-item.past-stage .current-value {
  color: #6b7280;
}

.stage-item.future-stage .target-label,
.stage-item.future-stage .current-value {
  color: #0369a1;
}

.stage-item.current-stage .target-label,
.stage-item.current-stage .current-value {
  color: #1e40af;
  font-weight: 500;
}

/* 进度条在不同状态下的颜色 */
.stage-item.past-stage .progress-bar {
  background-color: #d1d5db;
}

.stage-item.past-stage .progress-fill {
  background-color: #9ca3af;
}

.stage-item.future-stage .progress-bar {
  background-color: #bae6fd;
}

.stage-item.future-stage .progress-fill {
  background-color: #0ea5e9;
}

.stage-item.current-stage .progress-bar {
  background-color: #bfdbfe;
}

.stage-item.current-stage .progress-fill {
  background-color: #3b82f6;
}

.upload-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background-color: #f5f7fa;
  border-bottom: 1px solid #ebeef5;
  margin-bottom: 16px;
}

.upload-info {
  font-size: 14px;
  color: #606266;
}

.upload-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.add-attachment-btn {
  width: 36px;
  height: 36px;
  padding: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.attachment-list {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 12px 0;
  margin-top: 16px;
  background-color: #fff;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.attachment-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 16px;
  border-bottom: 1px solid #f5f7fa;
  transition: all 0.2s ease;
}

.attachment-item:last-child {
  border-bottom: none;
}

.attachment-item:hover {
  background-color: #f9fafb;
  border-radius: 4px;
}

.file-info {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
}

.file-meta {
  font-size: 12px;
  color: #6b7280;
  display: flex;
  gap: 4px;
}

.file-meta span {
  display: inline-block;
}

.file-meta span:first-child::before {
  content: '';
  width: 4px;
  height: 4px;
  background-color: #409eff;
  border-radius: 50%;
  margin-right: 4px;
}

.el-icon-document {
  color: #409eff;
  font-size: 18px;
}

.el-button--text {
  padding: 0;
  font-size: 12px;
  color: #999;
}

.el-button--text:hover {
  color: #666;
}

.el-button--text .el-icon-delete {
  color: #ff4d4f;
  font-size: 14px;
}

.file-name {
  cursor: pointer;
  color: #409eff;
  text-decoration: underline;
  transition: color 0.2s ease;
}

.file-name:hover {
  color: #66b1ff;
}
</style>
