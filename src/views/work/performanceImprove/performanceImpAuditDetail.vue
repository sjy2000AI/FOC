<template>
  <div class="app-container">
    <!-- 顶部标题区域 -->
    <div class="top-title-wrapper">
      <div class="top-title">
        <span class="title-text"
          >您的绩效改进计划（{{ performanceImproveList.timeImproveStart }}至{{
            performanceImproveList.timeImproveEnd
          }}）</span
        >
        <el-button type="primary" size="small" @click="handleDownloadInterview" class="download-btn"
          >下载面谈记录</el-button
        >
      </div>
      <div class="status-info">
        当前状态：&nbsp;<span class="status-label">{{ getStatusText() }}</span>
      </div>
    </div>
    <!-- 核心容器 -->
    <div class="header-wrapper">
      <!-- 左上角蓝色圆角标题块（与边框融合） -->
      <div class="page-header">基本信息</div>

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
              当前值：{{ stage.phaseDocumentStandCountFinished || '暂无' }} / 目标值：{{
                stage.phaseDocumentStandCountTarget || '暂无'
              }}
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>

  <!-- 遮罩层 -->
  <div v-if="refreshing" class="loading-overlay">
    <div class="loading-spinner">
      <div class="spinner"></div>
      <p>正在刷新达成情况，请稍候...</p>
    </div>
  </div>

  <!-- 上传面谈记录模态框 -->
  <vxe-modal
    v-model="showUploadDialog"
    title="上传面谈记录"
    width="600px"
    resize
    esc-closable
    destroy-on-close
  >
    <template #default>
      <div style="padding: 20px">
        <el-upload
          ref="interviewUploadRef"
          drag
          :limit="1"
          :action="uploadUrl"
          :headers="uploadHeaders"
          :on-success="handleInterviewUploadSuccess"
          :on-exceed="handleFileExceed"
          :file-list="interviewFileList"
          style="margin-bottom: 20px"
        >
          <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
          <template #tip>
            <div class="el-upload__tip">
              仅允许上传一个面谈记录文件，重复上传将覆盖原文件,上传成功后请点击保存
            </div>
          </template>
        </el-upload>

        <div style="text-align: center">
          <el-button
            type="primary"
            @click="submitInterviewFile"
            :loading="uploadLoading"
            :disabled="isSubmitDisabled"
            >确定</el-button
          >
          <el-button @click="showUploadDialog = false">取消</el-button>
        </div>
      </div>
    </template>
  </vxe-modal>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import 'vxe-table/lib/style.css'
import { ElMessage, ElDescriptions, ElDescriptionsItem } from 'element-plus'
import { useRoute } from 'vue-router'
import { getPerformanceImprove, refreshAchievements } from '@/api/work/performanceImprove'
import { listPerformanceImproveInfo } from '@/api/work/PerformanceImproveInfo'
import { filedownload } from '@/api/work/uploadInfo'
import { getToken } from '@//utils/auth'
import VXETable from 'vxe-table'

// 表单引用
const route = useRoute()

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

const getStatusText = () => {
  switch (performanceImproveList.value.billFlag) {
    case '1':
    case '2':
    case '3':
      return '待处理'
    case '4':
      return '未启动'
    case '5':
      // 动态计算达成目标的阶段数 1
      // eslint-disable-next-line no-case-declarations
      const totalStages = performanceImproveInfoList.value.length || 0
      // eslint-disable-next-line no-case-declarations
      const currentDate = new Date()
      // 按阶段开始时间排序，确保阶段按时间顺序排列
      // eslint-disable-next-line no-case-declarations
      const sortedStages = [...performanceImproveInfoList.value].sort((a, b) => {
        return new Date(a.stageStartTime) - new Date(b.stageStartTime)
      })

      // 查找当前处于哪个阶段
      // eslint-disable-next-line no-case-declarations
      let currentStageIndex = 0
      for (let i = 0; i < sortedStages.length; i++) {
        const stage = sortedStages[i]
        const startDate = new Date(stage.stageStartTime)
        const endDate = new Date(stage.stageEndTime)

        // 检查当前日期是否在该阶段的时间范围内
        if (currentDate >= startDate && currentDate <= endDate) {
          currentStageIndex = i + 1 // 阶段从1开始计数
          break
        }
      }

      // 如果当前日期在所有阶段之前，显示阶段0
      if (currentStageIndex === 0) {
        // 检查是否在任何阶段之后
        const lastStage = sortedStages[sortedStages.length - 1]
        if (lastStage && currentDate > new Date(lastStage.stageEndTime)) {
          // 如果当前日期在最后一个阶段之后，显示已完成
          return `改进完成（${totalStages}/${totalStages}）`
        }
        // 如果当前日期在第一个阶段之前，显示阶段0
        return `改进中（0/${totalStages}）`
      }

      return `改进中（${currentStageIndex}/${totalStages}）`
    default:
      return '流程结束'
  }
}
// 上传面谈记录相关
const showUploadDialog = ref(false)
const interviewUploadRef = ref()
const interviewFileList = ref([])
const uploadUrl = ref('/prod-api/file/aws-s3/foc-upload')
const uploadHeaders = ref({ Authorization: `Bearer ${getToken()}` })
const uploadLoading = ref(false)

// 添加一个计算属性来控制按钮是否禁用
const isSubmitDisabled = computed(() => {
  return interviewFileList.value.length === 0
})

// 下载面谈记录相关
const handleDownloadInterview = async () => {
  try {
    if (!performanceImproveList.value.fileUrl) {
      ElMessage.warning('暂无面谈记录文件可下载')
      return
    }

    const fileData = JSON.parse(performanceImproveList.value.fileUrl)

    // 使用通用的 API 调用方式
    filedownload(fileData)
      .then((response) => {
        const url = window.URL.createObjectURL(new Blob([response]))
        const link = document.createElement('a')
        link.href = url
        link.setAttribute('download', fileData.fileName || 'download')
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        window.URL.revokeObjectURL(url)
        ElMessage.success('下载成功')
      })
      .catch((error) => {
        throw error
      })
  } catch (error) {
    console.error('下载失败:', error)
    ElMessage.error(`下载失败: ${error.message || '未知错误'}`)
  }
}

// 上传成功回调
const handleInterviewUploadSuccess = (response, file) => {
  if (response && response.data && response.data.length > 0) {
    // 只保留最新的一个文件，实现覆盖效果
    const uploadedFile = response.data[0]
    uploadedFile.name = uploadedFile.fileName
    // 清空之前的文件，只保留当前上传的文件
    interviewFileList.value = [
      {
        ...file,
        url: JSON.stringify(uploadedFile),
        name: uploadedFile.fileName
      }
    ]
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

// 提交面谈记录文件
const submitInterviewFile = async () => {
  if (interviewFileList.value.length === 0) {
    ElMessage.warning('请上传文件')
    return
  }

  uploadLoading.value = true
  try {
    // 保存文件URL到主数据中
    performanceImproveList.value.fileUrl = interviewFileList.value[0].url
    ElMessage.success('面谈记录上传成功')
    showUploadDialog.value = false
  } catch (error) {
    ElMessage.error(`上传失败: ${error.message || '未知错误'}`)
  } finally {
    uploadLoading.value = false
  }
}

const refreshing = ref(false)

function handleRefresh() {
  console.log('要传的值', performanceImproveList.value)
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

// 计算进度条宽度
const getProgressWidth = (stage) => {
  const { phaseDocumentStandCountFinished, phaseDocumentStandCountTarget } = stage
  if (!phaseDocumentStandCountFinished || !phaseDocumentStandCountTarget) {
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

function getList() {
  if (route.params.id) {
    getPerformanceImprove(route.params.id).then((response) => {
      performanceImproveList.value = response.data
      // 根据improveNumber获取相关的子表数据
      listPerformanceImproveInfo({
        performanceImproveNumber: response.data.improveNumber
      }).then((infoResponse) => {
        // 将子表数据直接赋值给performanceImproveInfoList
        performanceImproveInfoList.value = infoResponse.rows
      })
    })
  }
}

// 页面加载时获取数据
onMounted(() => {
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
</style>
