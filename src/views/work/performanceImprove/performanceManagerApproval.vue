<template>
  <div class="app-container">
    <!-- 核心容器 -->
    <div class="header-wrapper">
      <!-- 左上角蓝色圆角标题块（与边框融合） -->
      <div class="page-header">
        绩效改进-{{ performanceImproveList.ownerId }}-{{ performanceImproveList.userName }}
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
    </div>

    <!-- 改进计划容器 -->
    <div
      class="header-wrapper improvement-plan-wrapper"
      v-if="performanceImproveList.isCreaedImprove === 1"
    >
      <div>
        <span class="section-title">制定改进计划</span>
      </div>

      <div class="form-group">
        <label class="form-label">原因分析补充：</label>
        <textarea
          class="form-textarea"
          placeholder="请对绩效不达标的情况进行根本原因分析..."
          v-model="performanceImproveList.causeAnalysisDesc"
          :disabled="true"
        ></textarea>
      </div>

      <div class="form-group">
        <label class="form-label">改进措施方法：</label>
        <textarea
          class="form-textarea"
          placeholder="请输入具体的改进措施和执行方案"
          v-model="performanceImproveList.improveMethods"
          :disabled="true"
        ></textarea>
      </div>

      <div class="form-group">
        <label class="form-label">绩效改进区间：</label>
        <div class="date-range">
          <el-date-picker
            v-model="performanceImproveList.timeImproveStart"
            type="date"
            placeholder="年/月/日"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 180px"
            :disabled="true"
          />
          <span class="range-separator">至</span>
          <el-date-picker
            v-model="performanceImproveList.timeImproveEnd"
            type="date"
            placeholder="年/月/日"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 180px"
            :disabled="true"
          />
        </div>
      </div>

      <div class="form-group">
        <div class="form-label-wrapper">
          <label class="form-label">阶段考核指标：</label>
          <div class="add-button-wrapper" v-if="!true">
            <el-button type="success" size="small" @click="addStageTarget" class="add-stage-button">
              +添加阶段
            </el-button>
          </div>
        </div>

        <div
          v-for="(stage, index) in performanceImproveInfoList"
          :key="index"
          class="stage-target-item"
        >
          <div class="target-row">
            <div class="field-wrapper">
              <label class="field-label">开始时间</label>
              <el-date-picker
                v-model="stage.stageStartTime"
                type="date"
                placeholder="年/月/日"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                style="width: 100%"
                :disabled="true"
              />
            </div>

            <div class="field-wrapper">
              <label class="field-label">结束时间</label>
              <el-date-picker
                v-model="stage.stageEndTime"
                type="date"
                placeholder="年/月/日"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                style="width: 100%"
                :disabled="true"
              />
            </div>

            <div class="field-wrapper">
              <label class="field-label">改进维度</label>
              <el-select
                v-model="stage.improveDimension"
                placeholder="请选择改进维度"
                style="width: 100%"
                :disabled="true"
              >
                <el-option label="高效运营-错误率" value="高效运营-错误率" />
                <el-option label="高效运营-处理量" value="高效运营-处理量" />
              </el-select>
            </div>

            <div class="field-wrapper">
              <label class="field-label">考核目标值</label>
              <el-input
                v-model="stage.phaseDocumentStandCountTarget"
                :placeholder="getTargetPlaceholder(stage.improveDimension)"
                style="width: 100%"
                :disabled="true"
              >
                <template #append v-if="stage.improveDimension === '高效运营-错误率'">%</template>
              </el-input>
            </div>

            <div class="button-wrapper" v-if="!true">
              <el-button
                type="danger"
                size="small"
                @click="removeStageTarget(index)"
                class="remove-button"
              >
                删除
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 不启动绩效改进模块 -->
    <div class="no-improve-section" v-if="performanceImproveList.isCreaedImprove === 0">
      <div>
        <span class="section-title">不启动绩效改进</span>
      </div>

      <div class="reason-content">
        <div class="reason-label">不启动原因：</div>
        <div
          class="reason-text"
          v-html="performanceImproveList.noCauseAnalysisDesc || '暂无原因信息'"
        ></div>
      </div>
    </div>

    <!-- 下载面谈记录按钮 -->
    <!--    <div class="upload-button-wrapper">-->
    <!--      <el-button type="warning" size="small" class="upload-button" @click="handleDownloadInterview">-->
    <!--        {{ performanceImproveList.fileUrl ? '下载面谈记录(1)' : '下载面谈记录' }}-->
    <!--      </el-button>-->
    <!--    </div>-->
    <!-- 下载面谈记录按钮 -->
    <div class="upload-button-wrapper">
      <el-button type="warning" size="small" class="upload-button" @click="handleUploadInterview">
        {{ attachmentList.length > 0 ? `下载面谈记录(${attachmentList.length})` : '下载面谈记录' }}
      </el-button>
    </div>
    <!-- 固定在底部右侧的按钮组 -->
    <div class="fixed-button-group" v-if="!isReadOnly">
      <el-button type="success" size="small" class="agree-button" @click="handleAgree">
        <i class="el-icon-check"></i> ✔同意
      </el-button>
      <el-button type="danger" size="small" class="reject-button" @click="handleReject">
        <i class="el-icon-close"></i> 驳回
      </el-button>
    </div>
  </div>

  <!-- 取消计划弹窗 -->
  <vxe-modal
    v-model="showCancelDialog"
    title="驳回原因"
    width="500px"
    esc-closable
    destroy-on-close
  >
    <template #default>
      <div style="padding: 20px">
        <div style="margin-bottom: 20px">
          <textarea
            v-model="cancelReason"
            placeholder="请填写驳回原因描述..."
            style="
              width: 100%;
              height: 120px;
              padding: 12px;
              border: 1px solid #dcdfe6;
              border-radius: 4px;
              resize: vertical;
            "
          ></textarea>
        </div>
        <div style="text-align: right">
          <el-button @click="showCancelDialog = false">取消</el-button>
          <el-button type="primary" @click="submitCancelReason">提交</el-button>
        </div>
      </div>
    </template>
  </vxe-modal>

  <!-- 全局加载遮罩 -->
  <div v-if="globalLoading" class="global-loading-overlay">
    <div class="loading-container">
      <div class="loading-spinner">
        <div class="spinner-ring"></div>
        <div class="spinner-ring"></div>
        <div class="spinner-ring"></div>
        <div class="spinner-ring"></div>
      </div>
      <div class="loading-text">数据提交中，请稍候...</div>
    </div>
  </div>

  <!-- 下载面谈记录模态框 -->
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
</template>

<script setup>
import { ref, onMounted, watch, nextTick } from 'vue'
import 'vxe-table/lib/style.css'
import { ElMessage, ElDescriptions, ElDescriptionsItem } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import {
  getPerformanceImprove,
  processDetail,
  updateOaPublicTable,
  updatePerformanceImprove,
  agreeProcess,
  rejectProcess
} from '@/api/work/performanceImprove'
import {
  addPerformanceImproveInfo,
  delPerformanceImproveInfo,
  listPerformanceImproveInfo,
  updatePerformanceImproveInfo
} from '@/api/work/PerformanceImproveInfo'
import {
  listAttachment,
  addAttachment,
  delAttachment
} from '@/api/work/PerformanceImproveAttachment'
import { filedownload } from '@/api/work/uploadInfo'
import { getToken } from '@//utils/auth'
import VXETable from 'vxe-table'

// 表单引用
const route = useRoute()
const router = useRouter()
// OA流程表单参数
const processInfo = ref({})

const globalLoading = ref(false)

// 响应式变量控制只读状态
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
// OA提交表单参数（由路由获取）
const taskId = ref(route.query.taskId)
const taskNodeId = ref(route.query.taskNodeId)
const createByOa = ref(route.query.createByOa)
const identity = ref(route.query.identity)
const createByTxt = ref(route.query.createByTxt)
// 获取目标值输入框的提示文本
const getTargetPlaceholder = (dimension) => {
  if (dimension === '高效运营-错误率') {
    return '请输入0-100之间的数值'
  }
  return '输入目标值'
}

// 校验目标值
const validateTargetValue = (dimension, value) => {
  if (dimension === '高效运营-错误率') {
    const numValue = parseFloat(value)
    return !isNaN(numValue) && numValue >= 0 && numValue <= 100
  }
  const numValue = parseFloat(value)
  return !isNaN(numValue) && numValue > 0
}

// 在组件中添加原始数据存储
const originalPerformanceImproveInfoList = ref([])

// 保存按钮点击处理函数
const handleSave = async () => {
  try {
    // 校验所有阶段的目标值
    for (let i = 0; i < performanceImproveInfoList.value.length; i++) {
      const stage = performanceImproveInfoList.value[i]
      if (!validateTargetValue(stage.improveDimension, stage.phaseDocumentStandCountTarget)) {
        if (stage.improveDimension === '高效运营-错误率') {
          ElMessage.error(`第${i + 1}行：错误率目标值必须是0-100之间的数值`)
          return
        }
        ElMessage.error(`第${i + 1}行：处理量目标值必须大于0`)
        return
      }
    }

    // 校验时间范围：主表的时间范围必须包含所有子表的时间范围
    const mainStartTime = performanceImproveList.value.timeImproveStart
    const mainEndTime = performanceImproveList.value.timeImproveEnd

    if (mainStartTime && mainEndTime) {
      for (let i = 0; i < performanceImproveInfoList.value.length; i++) {
        const stage = performanceImproveInfoList.value[i]
        const { stageStartTime } = stage
        const { stageEndTime } = stage

        // 校验阶段开始时间
        if (stageStartTime && new Date(stageStartTime) < new Date(mainStartTime)) {
          ElMessage.error(`第${i + 1}行：阶段开始时间不能早于绩效改进区间开始时间`)
          return
        }

        // 校验阶段结束时间
        if (stageEndTime && new Date(stageEndTime) > new Date(mainEndTime)) {
          ElMessage.error(`第${i + 1}行：阶段结束时间不能晚于绩效改进区间结束时间`)
          return
        }

        // 校验阶段时间顺序
        if (stageStartTime && stageEndTime && new Date(stageStartTime) > new Date(stageEndTime)) {
          ElMessage.error(`第${i + 1}行：阶段开始时间不能晚于结束时间`)
          return
        }
      }
    }

    // 1. 保存主表数据 (performanceImproveList)
    const mainData = { ...performanceImproveList.value }
    await updatePerformanceImprove(mainData)

    // 2. 获取当前页面中的子表数据ID列表
    const currentPageIds = performanceImproveInfoList.value
      .map((item) => item.id)
      .filter((id) => id) // 过滤掉空ID（新增项）

    // 3. 获取原始数据ID列表
    const originalIds = originalPerformanceImproveInfoList.value
      .map((item) => item.id)
      .filter((id) => id)

    // 4. 分别处理新增、更新和删除
    const addPromises = []
    const updatePromises = []
    const deletePromises = []

    // 处理新增和更新
    performanceImproveInfoList.value.forEach((item) => {
      if (item.id) {
        // 有ID的项目进行更新
        updatePromises.push(updatePerformanceImproveInfo(item))
      } else {
        // 没有ID的项目进行新增
        const newItem = {
          ...item,
          performanceImproveNumber: performanceImproveList.value.improveNumber
        }
        addPromises.push(addPerformanceImproveInfo(newItem))
      }
    })

    // 处理删除（原来有但现在没有的项目）
    originalIds.forEach((originalId) => {
      if (!currentPageIds.includes(originalId)) {
        deletePromises.push(delPerformanceImproveInfo(originalId))
      }
    })

    // 执行所有操作
    await Promise.all([...addPromises, ...updatePromises, ...deletePromises])

    // 保存成功后更新原始数据列表
    originalPerformanceImproveInfoList.value = [...performanceImproveInfoList.value]
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error(`保存失败: ${error.message || '未知错误'}`)
  }
}

// 弹窗控制
const showCancelDialog = ref(false)
const cancelReason = ref('')

// 提交取消原因
const submitCancelReason = async () => {
  if (!cancelReason.value.trim()) {
    ElMessage.error('请输入不启动原因')
    return
  }

  try {
    // 设置 noCauseAnalysisDesc 字段
    performanceImproveList.value.noCauseAnalysisDesc = cancelReason.value

    // 执行保存操作
    await handleSave()

    // 关闭弹窗
    showCancelDialog.value = false
  } catch (error) {
    console.error('取消计划失败:', error)
    ElMessage.error(`取消计划失败: ${error.message || '未知错误'}`)
  }
}

// 显示取消弹窗并等待用户提交
const showCancelDialogAndWait = () => {
  return new Promise((resolve) => {
    // 隐藏全局加载遮罩，让用户可以填写原因
    globalLoading.value = false

    // 清空之前的原因
    cancelReason.value = ''

    // 监听弹窗关闭事件
    const unwatch = watch(showCancelDialog, (newVal) => {
      if (!newVal) {
        // 弹窗关闭时清理监听器
        unwatch()
        // 如果原因是空的，说明是取消操作，否则是提交操作
        if (cancelReason.value.trim()) {
          resolve()
        }
      }
    })

    // 显示弹窗
    showCancelDialog.value = true
  })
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

// 同意按钮点击处理函数
const handleAgree = async () => {
  try {
    // 显示加载遮罩
    globalLoading.value = true

    // 先执行保存功能
    await handleSave()

    // 再更新OA公共表
    const oaPublicData = { ...performanceImproveList.value }
    await updateOaPublicTable(oaPublicData)

    // 调取OA接口执行主任审批操作
    // 1.提交流程 主任无论启动还是不启动计划都是同意
    const params = {
      action: '2',
      flowDefId: processInfo.value.flowDefId,
      flowInstanceId: processInfo.value.flowInstanceId,
      taskId: taskId.value,
      taskNodeId: taskNodeId.value,
      taskNodeName: '经理',
      createBy: createByOa.value,
      createByTxt: createByTxt.value,
      createTime: formatCurrentTime()
    }
    try {
      console.log('提交流程参数：', params)
      // 等待流程提交完成  OA经理通过流程
      await agreeProcess(params)
      await VXETable.modal.message({ content: '流程提交成功', status: 'success' })
      const { billFlag, isDirApproved } = performanceImproveList.value

      if (billFlag === '3' && isDirApproved === '1') {
        // 主任同意启动计划的情况，设置 billFlag 为 '5'（改进中）
        performanceImproveList.value.billFlag = '5'
      } else if (billFlag === '3' && isDirApproved === '0') {
        // 主任选择不启动计划，同意则保持 billFlag 为 '4'（未启动）
        performanceImproveList.value.billFlag = '4'
      }

      // 更新主表数据
      const mainData = { ...performanceImproveList.value }
      await updatePerformanceImprove(mainData)

      ElMessage.success('已同意')

      // 跳转回指定路由页面
      router.push({
        path: '/work/performance/performanceImprove',
        query: { activeName: 'performanceImpMgtLeader' }
      })
    } catch (error) {
      await VXETable.modal.message({ content: `流程提交失败：${error}`, status: 'error' })
    }
  } catch (error) {
    console.error('同意失败:', error)
    ElMessage.error(`同意失败: ${error.message || '未知错误'}`)
  }
}

// 驳回按钮点击处理函数
const handleReject = async () => {
  try {
    // 显示加载遮罩
    globalLoading.value = true

    // 先执行保存功能
    await handleSave()

    // 再更新OA公共表
    const oaPublicData = { ...performanceImproveList.value }
    await updateOaPublicTable(oaPublicData)

    // 调取OA接口执行主任审批操作
    // 1.提交流程 主任无论启动还是不启动计划都是同意
    const params = {
      action: '3',
      flowDefId: processInfo.value.flowDefId,
      flowInstanceId: processInfo.value.flowInstanceId,
      taskId: taskId.value,
      taskNodeId: taskNodeId.value,
      taskNodeName: '经理',
      createBy: createByOa.value,
      createByTxt: createByTxt.value,
      createTime: formatCurrentTime()
    }
    try {
      console.log('提交流程参数：', params)
      // 等待流程提交完成  OA经理通过流程
      await rejectProcess(params)
      await VXETable.modal.message({ content: '流程提交成功', status: 'success' })
      const { billFlag, isDirApproved } = performanceImproveList.value

      if (billFlag === '3' && isDirApproved === '1') {
        // 主任同意启动计划的情况，驳回则将 billFlag 改成 '2' 驳回给主任审批
        performanceImproveList.value.billFlag = '2'
        globalLoading.value = false
        // 显示取消弹窗并等待用户填写原因
        await showCancelDialogAndWait()
        performanceImproveList.value.isMgrApproved = 0
      }

      if (billFlag === '3' && isDirApproved === '0') {
        // 主任选择不启动计划，驳回则要求填写驳回原因
        performanceImproveList.value.billFlag = '2'
        cancelReason.value = '' // 清空原因
        // 显示取消弹窗并等待用户填写原因
        globalLoading.value = false
        await showCancelDialogAndWait()
        performanceImproveList.value.isMgrApproved = 0
      }

      // 更新主表数据
      const mainData = { ...performanceImproveList.value }
      await updatePerformanceImprove(mainData)

      ElMessage.success('已驳回')

      // 跳转回指定路由页面
      router.push({
        path: '/work/performance/performanceImprove',
        query: { activeName: 'performanceImpMgtLeader' }
      })
    } catch (error) {
      await VXETable.modal.message({ content: `流程提交失败：${error}`, status: 'error' })
    }
  } catch (error) {
    console.error('驳回失败:', error)
    ElMessage.error(`驳回失败: ${error.message || '未知错误'}`)
  }
}

// 添加阶段
const addStageTarget = () => {
  performanceImproveInfoList.value.push({
    id: '',
    stageStartTime: '',
    stageEndTime: '',
    improveDimension: '',
    phaseDocumentStandCountTarget: '',
    performanceImproveNumber: performanceImproveList.value.improveNumber
  })
}

// 删除阶段
const removeStageTarget = (index) => {
  performanceImproveInfoList.value.splice(index, 1)
}

// 下载面谈记录相关
const showUploadDialog = ref(false)
const interviewUploadRef = ref()
const interviewFileList = ref([])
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

// 上传面谈记录按钮点击事件
const handleUploadInterview = () => {
  showUploadDialog.value = true
  uploadVisible.value = false // 初始隐藏上传组件

  // 加载附件列表
  // eslint-disable-next-line no-use-before-define
  loadAttachments()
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
// 页面加载时获取数据
onMounted(() => {
  // 检查路由查询参数中的 identity 是否为"综合"
  if (route.query.identity === '综合') {
    isReadOnly.value = true
  } else if (route.query.identity === '只读') {
    isReadOnly.value = true
  }

  // 通过路由参数中的 id 获取详细数据
  if (route.params.id) {
    getPerformanceImprove(route.params.id).then(async (response) => {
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
      // 获取OA表单参数
      const res = await processDetail(response.data.improveNumber)
      processInfo.value = res.data
      console.log('OA获取的processInfo数据:', res.data)
    })
  }
  // 初始化时添加一个空的阶段
  if (
    !performanceImproveInfoList.value ||
    !Array.isArray(performanceImproveInfoList.value) ||
    performanceImproveInfoList.value.length === 0
  ) {
    addStageTarget()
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

/* 全局加载遮罩样式 */
.global-loading-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(2px);
  z-index: 9999;
  display: flex;
  justify-content: center;
  align-items: center;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30px 40px;
  background-color: rgba(255, 255, 255, 0.95);
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
}

/* 动态加载动画 */
.loading-spinner {
  position: relative;
  width: 100px;
  height: 100px;
  margin-bottom: 20px;
}

.spinner-ring {
  position: absolute;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  border: 4px solid transparent;
  border-top-color: #409eff;
  animation: spinner-ring-rotate 2s linear infinite;
}

.spinner-ring:nth-child(1) {
  animation-delay: -1.5s;
  border-top-color: #409eff;
}

.spinner-ring:nth-child(2) {
  animation-delay: -1s;
  border-top-color: #67c23a;
}

.spinner-ring:nth-child(3) {
  animation-delay: -0.5s;
  border-top-color: #e6a23c;
}

.spinner-ring:nth-child(4) {
  animation-delay: 0s;
  border-top-color: #f56c6c;
}

@keyframes spinner-ring-rotate {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

.loading-text {
  font-size: 16px;
  font-weight: 500;
  color: #606266;
  text-align: center;
  letter-spacing: 1px;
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
