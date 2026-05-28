<template>
  <div class="release-form-container">
    <el-card class="common-card">
      <div class="page-title-wrapper">
        <div class="page-title">{{ '发布通知' }}</div>
        <div v-if="trainId" class="train-id-tag">
          培训通知单号：<span>{{ trainId }}</span>
        </div>
      </div>

      <el-form
        :model="form"
        :rules="formRules"
        label-align="right"
        label-width="100px"
        ref="formRef"
        class="form-container"
        :disabled="submitLoading"
      >
        <el-row :gutter="12" class="content-row">
          <el-col :lg="8">
            <el-form-item label="培训范围" prop="trainLevel" class="compact-item">
              <el-select
                v-model="form.trainLevel"
                placeholder="请选择"
                clearable
                style="width: 100%"
                :disabled="!editable"
              >
                <el-option
                  v-for="dict in train_level"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="12" class="content-row">
          <el-col :lg="8">
            <el-form-item label="培训主题" prop="subject" class="compact-item">
              <el-input
                v-model="form.subject"
                clearable
                placeholder="请输入"
                style="width: 100%"
                :disabled="!editable"
              />
            </el-form-item>
          </el-col>
          <el-col :lg="2">
            <el-button type="primary" icon="Connection" @click="handlefile" :loading="submitLoading"
              >附件</el-button
            >
          </el-col>
        </el-row>

        <el-row :gutter="12" class="content-row">
          <el-col :lg="8">
            <el-form-item label="考核形式" prop="testForm" class="compact-item">
              <el-select
                v-model="form.testForm"
                placeholder="请选择"
                clearable
                style="width: 100%"
                :disabled="!editable"
              >
                <el-option
                  v-for="dict in train_test_form"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider style="margin: 12px 0" />

        <template v-for="(session, sessionIndex) in trainSessionList" :key="sessionIndex">
          <el-card class="mb-4 card-compact hover-card module-card">
            <template #header>
              <div class="card-header">
                <div class="header-content">
                  <span style="font-weight: 500">场次 {{ sessionIndex + 1 }}</span>
                </div>
                <div class="session-operate-btn-group">
                  <el-button
                    type="text"
                    icon="CopyDocument"
                    @click="copySession(sessionIndex)"
                    style="color: #409eff; margin-right: 8px"
                    :disabled="!editable"
                  >
                    复制场次
                  </el-button>
                  <el-button
                    v-if="trainSessionList.length > 1"
                    type="text"
                    icon="Delete"
                    @click="removeSession(sessionIndex)"
                    style="color: #f56c6c"
                    :disabled="!editable"
                  >
                    移除场次
                  </el-button>
                </div>
              </div>
            </template>

            <div class="session-content-wrapper">
              <el-row :gutter="12" class="content-row">
                <el-col :lg="8">
                  <el-form-item label="子课题" prop="trainRemark" class="compact-item">
                    <el-input
                      v-model="session.trainRemark"
                      placeholder="请输入"
                      style="width: 100%"
                      :disabled="!editable"
                    />
                  </el-form-item>
                </el-col>
                <el-col :lg="8">
                  <el-form-item label="培训讲师" prop="lecturer" class="compact-item">
                    <el-input
                      v-model="session.lecturer"
                      clearable
                      placeholder="请输入"
                      style="width: 100%"
                      :disabled="!editable"
                    />
                  </el-form-item>
                </el-col>
                <el-col :lg="8">
                  <el-form-item label="培训对象" class="compact-item">
                    <el-button
                      type="primary"
                      plain
                      @click="openUserDrawer(sessionIndex)"
                      style="width: 100%"
                      :disabled="submitLoading"
                    >
                      选择对象
                    </el-button>
                    <div style="margin-top: 8px; font-size: 12px; color: #666">
                      必修：{{ session.requiredUsers?.length || 0 }} 人 | 选修：{{
                        session.optionalUsers?.length || 0
                      }}
                      人
                    </div>
                  </el-form-item>
                </el-col>
              </el-row>

              <el-row :gutter="12" class="content-row">
                <el-col :lg="12">
                  <el-form-item label="通知培训时间" prop="trainTime" class="compact-item">
                    <el-date-picker
                      v-model="session.trainTimeRange"
                      type="datetimerange"
                      range-separator="-"
                      start-placeholder="开始时间"
                      end-placeholder="结束时间"
                      value-format="YYYY-MM-DD HH:mm"
                      format="YYYY/MM/DD HH:mm"
                      style="width: 100%"
                      @change="(val) => handleSessionTimeChange(val, sessionIndex)"
                      :disabled="!editable"
                    />
                  </el-form-item>
                </el-col>
                <el-col :lg="8">
                  <el-form-item label="培训地址" prop="trainPlace" class="compact-item">
                    <el-input
                      v-model="session.trainPlace"
                      clearable
                      placeholder="请输入"
                      style="width: 100%"
                      :disabled="!editable"
                    />
                  </el-form-item>
                </el-col>
              </el-row>
            </div>
          </el-card>
        </template>

        <el-row class="mb-2">
          <el-col :span="24">
            <div class="add-module-btn-wrapper">
              <el-button
                icon="Plus"
                plain
                @click="addSessionCard"
                style="width: 100%"
                :disabled="!editable"
              >
                新增场次
              </el-button>
            </div>
          </el-col>
        </el-row>

        <el-divider style="margin: 12px 0" />

        <el-row class="button-row">
          <el-col :span="24">
            <div class="button-container">
              <el-form-item class="button-item">
                <el-button
                  type="primary"
                  :loading="submitLoading"
                  @click="submitForm"
                  :disabled="!editable"
                >
                  暂存
                </el-button>
                <el-button
                  type="success"
                  :loading="submitLoading"
                  @click="openNotifyDialog"
                  :disabled="!editable"
                  style="margin-left: 12px"
                >
                  发送通知
                </el-button>
              </el-form-item>
            </div>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <!-- 附件弹窗 -->
    <el-dialog v-model="dialogVisible" title="附件清单" width="900px" :close-on-click-modal="false">
      <el-row>
        <el-descriptions title="当前附件"></el-descriptions>
        <el-table
          :data="form.trainOfflineIssueInfos"
          style="width: 100%"
          border
          :header-cell-style="{ textAlign: 'center' }"
          :cell-style="{ textAlign: 'center' }"
          v-loading="fileLoading"
        >
          <el-table-column label="文件名" width="350">
            <template #default="scope">
              <span v-if="scope.row.url">
                {{
                  JSON.parse(scope.row.url).fileName || JSON.parse(scope.row.url).originalFilename
                }}
              </span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="170">
            <template #default="scope">
              {{ scope.row.createTime ? scope.row.createTime : '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="createBy" label="创建人">
            <template #default="scope">
              {{ scope.row.createBy ? scope.row.createBy : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180">
            <template #default="scope">
              <el-button
                type="success"
                size="small"
                @click="filedownloads(scope.row)"
                :disabled="!scope.row.url"
                >下载</el-button
              >
              <el-button type="danger" size="small" @click="del(scope.row)" :disabled="!editable"
                >删除</el-button
              >
            </template>
          </el-table-column>
        </el-table>
      </el-row>

      <template v-if="editable">
        <el-divider></el-divider>
        <el-row>
          <el-descriptions title="附件上传"></el-descriptions>
        </el-row>
        <el-row>
          <el-upload
            ref="uploadRef"
            drag
            class="upload-file"
            multiple
            action="/prod-api/file/aws-s3/foc-upload"
            :on-success="handleSuccess"
            :on-remove="handleRemove"
            :headers="headers"
            :file-list="fileList"
            :disabled="submitLoading"
          >
            <el-icon class="el-icon--upload">
              <upload-filled />
            </el-icon>
            <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
          </el-upload>
        </el-row>
      </template>

      <template #footer>
        <span class="dialog-footer">
          <el-button type="primary" @click="onSub" :loading="submitLoading">确定</el-button>
          <el-button @click="end" :disabled="submitLoading">取消</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 人员选择抽屉 -->
    <el-drawer
      v-model="userDrawerVisible"
      title="选择培训对象"
      size="90%"
      append-to-body
      class="user-select-drawer"
    >
      <div class="drawer-content-wrapper">
        <el-row :gutter="15" class="drawer-main-row">
          <el-col :span="6" class="drawer-col">
            <el-card shadow="never" class="drawer-card">
              <div class="card-search-wrapper">
                <el-input
                  v-model="deptName"
                  placeholder="搜索部门"
                  clearable
                  prefix-icon="Search"
                  size="small"
                  style="width: 100%"
                />
              </div>
              <div class="card-content-wrapper">
                <el-tree
                  :data="deptOptions"
                  :props="{ label: 'label', children: 'children' }"
                  :expand-on-click-node="false"
                  :filter-node-method="filterNode"
                  ref="deptTreeRef"
                  node-key="id"
                  highlight-current
                  :default-expanded-keys="getFirstLevelDeptKeys(deptOptions)"
                  @node-click="handleNodeClick"
                  class="dept-tree"
                />
              </div>
            </el-card>
          </el-col>

          <el-col :span="10" class="drawer-col">
            <el-card shadow="never" class="drawer-card">
              <div class="card-search-wrapper">
                <el-form :model="queryParams" ref="queryRef1" :inline="true" label-width="80px">
                  <el-form-item label="域账号" prop="userName">
                    <el-input
                      v-model="queryParams.userName"
                      placeholder="请输入账号"
                      clearable
                      style="width: 200px"
                    />
                  </el-form-item>
                  <el-form-item>
                    <el-button
                      type="primary"
                      icon="Search"
                      @click="handleQuery1"
                      :disabled="!editable"
                      >搜索</el-button
                    >
                    <el-button icon="Refresh" @click="resetQuery1" :disabled="!editable"
                      >重置</el-button
                    >
                  </el-form-item>
                </el-form>
              </div>
              <div class="card-content-wrapper">
                <el-table
                  v-loading="loading"
                  :data="userList"
                  @selection-change="handleSelectionUserChange"
                  :row-key="getUserRowKey"
                  ref="multipleTableRef1"
                  border
                  style="width: 100%"
                >
                  <el-table-column
                    type="selection"
                    width="50"
                    align="center"
                    :reserve-selection="true"
                    :disabled="!editable"
                  />
                  <el-table-column label="员工ID" align="center" prop="userCode" width="120" />
                  <el-table-column label="姓名" align="center" prop="nickName" width="120" />
                  <el-table-column label="域账号" align="center" prop="userName" width="120" />
                </el-table>
                <el-pagination
                  v-show="total1 > 0"
                  :current-page="queryParams.pageNum"
                  :page-size="queryParams.pageSize"
                  :total="total1"
                  @size-change="handleSizeChange"
                  @current-change="handleCurrentChange"
                  size="small"
                  style="width: 100%; margin-top: 10px"
                  layout="total, sizes, prev, pager, next, jumper"
                />
              </div>
            </el-card>
          </el-col>

          <el-col :span="8" class="drawer-col">
            <el-card shadow="never" class="drawer-card">
              <div class="card-content-wrapper user-selection-wrapper">
                <div class="selection-card required-card">
                  <div class="selection-card-header">
                    <span style="color: #f56c6c; font-weight: 500"
                      >必修对象 ({{ requiredUserList.length }})</span
                    >
                    <el-button
                      type="text"
                      size="small"
                      @click="clearRequiredUsers"
                      :disabled="!editable"
                      >清空</el-button
                    >
                  </div>
                  <div class="selection-card-body">
                    <div
                      v-for="(user, index) in requiredUserList"
                      :key="user.userId"
                      class="selected-user-item"
                    >
                      <span>{{ user.nickName }} ({{ user.userCode }})</span>
                      <el-button
                        type="text"
                        size="small"
                        @click="removeUserFromSelected('required', index)"
                        style="color: #f56c6c"
                        :disabled="!editable"
                      >
                        删除
                      </el-button>
                    </div>
                    <div v-if="!requiredUserList.length" class="empty-tip">暂无选择</div>
                  </div>
                  <div class="selection-card-footer">
                    <el-button
                      type="primary"
                      size="small"
                      @click="addSelectedToRequired"
                      icon="ArrowRight"
                      :disabled="!editable"
                    >
                      添加到必修
                    </el-button>
                  </div>
                </div>

                <div class="selection-card optional-card">
                  <div class="selection-card-header">
                    <span style="color: #409eff; font-weight: 500"
                      >选修对象 ({{ optionalUserList.length }})</span
                    >
                    <el-button
                      type="text"
                      size="small"
                      @click="clearOptionalUsers"
                      :disabled="!editable"
                      >清空</el-button
                    >
                  </div>
                  <div class="selection-card-body">
                    <div
                      v-for="(user, index) in optionalUserList"
                      :key="user.userId"
                      class="selected-user-item"
                    >
                      <span>{{ user.nickName }} ({{ user.userCode }})</span>
                      <el-button
                        type="text"
                        size="small"
                        @click="removeUserFromSelected('optional', index)"
                        style="color: #f56c6c"
                        :disabled="!editable"
                      >
                        删除
                      </el-button>
                    </div>
                    <div v-if="!optionalUserList.length" class="empty-tip">暂无选择</div>
                  </div>
                  <div class="selection-card-footer">
                    <el-button
                      type="primary"
                      size="small"
                      @click="addSelectedToOptional"
                      icon="ArrowRight"
                      :disabled="!editable"
                    >
                      添加到选修
                    </el-button>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <div class="drawer-footer">
        <el-button @click="userDrawerVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmUserSelection" :disabled="!editable"
          >确定</el-button
        >
      </div>
    </el-drawer>

    <!-- 发送通知弹窗 → 所有场次默认展开 -->
    <el-dialog
      v-model="notifyDialogVisible"
      title="培训提醒设置"
      width="900px"
      :close-on-click-modal="false"
    >
      <div class="notify-dialog-container">
        <el-descriptions title="培训基本信息" column="1" border size="small" class="mb-4">
          <el-descriptions-item label="培训主题">{{
            form.subject || '未填写'
          }}</el-descriptions-item>
          <el-descriptions-item label="培训范围">{{
            getDictLabel(train_level, form.trainLevel) || '未选择'
          }}</el-descriptions-item>
          <el-descriptions-item label="考核形式">{{
            getDictLabel(train_test_form, form.testForm) || '未选择'
          }}</el-descriptions-item>
        </el-descriptions>

        <el-divider class="my-4" />

        <div class="text-sm mb-3 font-bold">场次提醒配置（每个场次独立设置）</div>

        <!-- 去掉 accordion，v-model 绑定数组，默认全展开 -->
        <el-collapse v-model="activeCollapse" class="mb-4">
          <el-collapse-item
            v-for="(item, idx) in notifySessionList"
            :key="idx"
            :name="idx.toString()"
            :title="`场次 ${idx + 1} | ${item.lecturer || '无讲师'} | ${item.trainTimeRange?.join(' ~ ') || '未设置时间'}`"
          >
            <div class="p-2 border rounded-sm mb-2">
              <el-form :model="item" label-width="120px" size="small">
                <el-form-item label="提醒时间" required>
                  <el-radio-group v-model="item.remindTime">
                    <el-radio label="SEND">发送通知时立即提醒</el-radio>
                    <el-radio label="BEFORE_10_MIN">开课前10分钟提醒</el-radio>
                  </el-radio-group>
                </el-form-item>

                <el-form-item label="提醒渠道" required>
                  <el-checkbox-group v-model="item.channels">
                    <el-checkbox label="EMAIL">邮件提醒</el-checkbox>
                    <el-checkbox label="SYSTEM_MSG">系统消息</el-checkbox>
                  </el-checkbox-group>
                </el-form-item>

                <el-form-item label="提醒内容模板" required>
                  <el-input
                    v-model="item.content"
                    type="textarea"
                    :rows="5"
                    placeholder="请输入该场次的提醒内容"
                  />
                </el-form-item>
              </el-form>
            </div>
          </el-collapse-item>
        </el-collapse>
      </div>

      <template #footer>
        <div class="dialog-footer text-right">
          <el-button @click="notifyDialogVisible = false" :disabled="submitLoading">取消</el-button>
          <el-button
            type="primary"
            :loading="submitLoading"
            @click="handleSendNotify"
            :disabled="!editable"
          >
            确认发送通知
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {
  ref,
  reactive,
  toRefs,
  getCurrentInstance,
  onMounted,
  watch,
  onUnmounted,
  nextTick
} from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  addOfflinerelease,
  updateOfflinerelease,
  getOfflinerelease,
  delFile,
  addOfflinereleaseNew,
  addOfflinereleasesendNotice
} from '@/api/train/Offlinerelease'
import { listUser, deptTreeSelect, filedownload } from '@/api/system/user'

import { getToken } from '@/utils/auth'
import { UploadFilled } from '@element-plus/icons-vue'

const deptTreeRef = ref(null)
const multipleTableRef1 = ref(null)
const uploadRef = ref(null)
const formRef = ref(null)
const queryRef1 = ref(null)

const router = useRouter()
const route = useRoute()
const trainId = ref('')
const { proxy } = getCurrentInstance() || {}

const { train_level, train_test_form } = proxy.useDict('train_level', 'train_test_form')

const submitLoading = ref(false)
const fileLoading = ref(false)
const loading = ref(true)
const headers = ref({ Authorization: `Bearer ${getToken()}` })
const fileList = ref([])
const dialogVisible = ref(false)
const trainSessionList = ref([])
const currentSessionIndex = ref(-1)
const editable = ref(route.query.editable === 'true')

const data = reactive({
  form: {
    id: null,
    trainId: '',
    trainLevel: null,
    subject: null,
    testForm: null,
    state: '0',
    trainOfflineIssueInfos: [],
    trainSessionList: []
  },
  formRules: {
    trainLevel: [{ required: true, message: '培训范围不能为空', trigger: 'change' }],
    subject: [{ required: true, message: '培训主题不能为空', trigger: 'blur' }],
    testForm: [{ required: true, message: '考核形式不能为空', trigger: 'change' }]
  }
})
const { form, formRules } = toRefs(data)

// 用户选择相关
const userDrawerVisible = ref(false)
const deptOptions = ref([])
const deptName = ref('')
const userList = ref([])
const total1 = ref(0)
const selectedUserList = ref([])
const requiredUserList = ref([])
const optionalUserList = ref([])

// 发送通知弹窗 → 场次独立配置 + 默认全展开
const notifyDialogVisible = ref(false)
const notifySessionList = ref([])
const activeCollapse = ref([]) // 数组，保存所有展开面板 name

const queryParams = reactive({
  pageNum: 1,
  pageSize: 20,
  userName: undefined,
  myPost: undefined,
  deptId: undefined
})

// 字典翻译
const getDictLabel = (dictList, value) => {
  const item = dictList.find((i) => i.value === value)
  return item ? item.label : value
}

// 打开通知弹窗 → 初始化所有场次默认展开
const openNotifyDialog = async () => {
  try {
    await formRef.value.validate()
  } catch {
    ElMessage.error('请先完成培训必填信息')
    return
  }

  // 为每个场次生成独立的提醒配置
  notifySessionList.value = trainSessionList.value.map((s, idx) => ({
    sessionIndex: idx,
    trainRemark: s.trainRemark,
    lecturer: s.lecturer,
    trainPlace: s.trainPlace,
    trainTimeRange: s.trainTimeRange,
    happenTime: s.happenTime,
    endTime: s.endTime,
    remindTime: 'SEND',
    channels: [],
    content: `【培训通知】您参与的培训即将开始
培训主题：${form.value.subject || ''}
培训时间：${s.trainTimeRange?.join(' ~ ') || ''}
培训地点：${s.trainPlace || ''}
请您准时参加！`
  }))

  // 关键：默认展开所有场次
  activeCollapse.value = notifySessionList.value.map((_, idx) => idx.toString())
  notifyDialogVisible.value = true
}

// 发送通知（最终提交）
const handleSendNotify = async () => {
  // 校验通知配置
  for (const item of notifySessionList.value) {
    if (!item.remindTime) {
      ElMessage.warning(`请选择场次 ${item.sessionIndex + 1} 的提醒时间`)
      return
    }
    if (item.channels.length === 0) {
      ElMessage.warning(`请选择场次 ${item.sessionIndex + 1} 的提醒渠道`)
      return
    }
    if (!item.content.trim()) {
      ElMessage.warning(`场次 ${item.sessionIndex + 1} 提醒内容不能为空`)
      return
    }
  }

  submitLoading.value = true
  try {
    // ====================== 暂存逻辑（完全一样）======================
    // 注意：flattenSessionData 会把 happenTime/endTime 格式化为 yyyy-MM-dd HH:mm:ss
    // 且会把 requiredUsers/optionalUsers 裁剪为后端需要的字段，避免带整份用户对象导致后端解析压力/失败
    const flatSessions = flattenSessionData()
    form.value.trainSessionList = flatSessions
    form.value.trainId = trainId.value

    // ====================== 拼接场次提醒配置（一起传给后端）======================
    const sessionWithNotify = flatSessions.map((baseSession, idx) => {
      const notify = notifySessionList.value[idx]
      const rawSession = trainSessionList.value[idx] || {}

      return {
        ...baseSession,
        // 保留前端展示用字段（后端若不需要也不会影响反序列化）
        trainTimeRange: rawSession.trainTimeRange,

        // 通知配置
        subject: form.value.subject, // 培训主题
        content: notify.content, // 提醒内容
        remindTime: notify.remindTime, // 提醒时间
        planSendTime: baseSession.happenTime || null, // 计划发送时间 = 场次开始时间（带秒）
        channels: notify.channels.join(',') // 提醒渠道
      }
    })

    // 最终提交数据
    const submitData = {
      ...form.value,
      trainSessionList: sessionWithNotify
    }

    // 保存 + 发送通知
    await addOfflinereleasesendNotice(submitData)

    ElMessage.success('通知发送成功！')
    notifyDialogVisible.value = false
    router.back()
  } catch (err) {
    ElMessage.error(`发送失败：${err.message || '系统异常'}`)
  } finally {
    submitLoading.value = false
  }
}

// 部门树
const initDeptTree = async () => {
  try {
    const res = await deptTreeSelect()
    deptOptions.value = res?.data || []
  } catch (error) {
    ElMessage.error('加载部门数据失败')
  }
}

// 用户列表
const getList1 = () => {
  loading.value = true
  listUser(queryParams)
    .then((res) => {
      userList.value = res?.rows || []
      total1.value = res?.total || 0
    })
    .catch(() => {})
    .finally(() => {
      loading.value = false
    })
}

const filterNode = (value, dataItem) => {
  if (!value) return true
  return dataItem?.label?.indexOf(value) !== -1
}
const handleQuery1 = () => {
  queryParams.pageNum = 1
  getList1()
}
const handleSizeChange = (val) => {
  queryParams.pageSize = val
  getList1()
}
const handleCurrentChange = (val) => {
  queryParams.pageNum = val
  getList1()
}
const resetQuery1 = () => {
  queryParams.userName = undefined
  queryParams.myPost = undefined
  deptName.value = ''
  if (deptTreeRef.value) deptTreeRef.value.filter('')
  if (multipleTableRef1.value) multipleTableRef1.value.clearSelection()
  queryParams.deptId = undefined
  queryParams.pageNum = 1
  getList1()
}
const handleNodeClick = (dataItem) => {
  queryParams.deptId = dataItem.id
  queryParams.pageNum = 1
  getList1()
}
const getUserRowKey = (row) => row?.userId

watch(deptName, (val) => {
  if (deptTreeRef.value) deptTreeRef.value.filter(val)
})

// 用户选择
const handleSelectionUserChange = (val) => {
  selectedUserList.value = val || []
}
const addSelectedToRequired = () => {
  if (selectedUserList.value.length === 0) {
    ElMessage.warning('请先选择用户')
    return
  }
  selectedUserList.value.forEach((user) => {
    if (!requiredUserList.value.some((u) => u.userId === user.userId))
      requiredUserList.value.push({ ...user })
    optionalUserList.value = optionalUserList.value.filter((u) => u.userId !== user.userId)
  })
  if (multipleTableRef1.value) multipleTableRef1.value.clearSelection()
}
const addSelectedToOptional = () => {
  if (selectedUserList.value.length === 0) {
    ElMessage.warning('请先选择用户')
    return
  }
  selectedUserList.value.forEach((user) => {
    if (!optionalUserList.value.some((u) => u.userId === user.userId))
      optionalUserList.value.push({ ...user })
    requiredUserList.value = requiredUserList.value.filter((u) => u.userId !== user.userId)
  })
  if (multipleTableRef1.value) multipleTableRef1.value.clearSelection()
}
const removeUserFromSelected = (type, index) => {
  if (type === 'required') requiredUserList.value.splice(index, 1)
  else optionalUserList.value.splice(index, 1)
}
const clearRequiredUsers = () => {
  ElMessageBox.confirm('确定清空必修？', '提示').then(() => {
    requiredUserList.value = []
  })
}
const clearOptionalUsers = () => {
  ElMessageBox.confirm('确定清空选修？', '提示').then(() => {
    optionalUserList.value = []
  })
}
const openUserDrawer = (index) => {
  currentSessionIndex.value = index
  const session = trainSessionList.value[index] || {}
  requiredUserList.value = [...(session.requiredUsers || [])]
  optionalUserList.value = [...(session.optionalUsers || [])]
  initDeptTree()
  resetQuery1()
  userDrawerVisible.value = true

  nextTick(() => {
    const tree = deptTreeRef.value
    if (tree && deptOptions.value.length > 0) {
      deptOptions.value.forEach((node) => tree.expand(node.id))
    }
  })
}
const confirmUserSelection = () => {
  if (currentSessionIndex.value === -1) return
  trainSessionList.value[currentSessionIndex.value].requiredUsers = [...requiredUserList.value]
  trainSessionList.value[currentSessionIndex.value].optionalUsers = [...optionalUserList.value]
  userDrawerVisible.value = false
  requiredUserList.value = []
  optionalUserList.value = []
  selectedUserList.value = []
}

// 场次操作
const initForm = async () => {
  const { id } = route.query
  trainId.value = route.query.trainId || ''
  if (!id) {
    trainSessionList.value = [
      {
        trainRemark: '',
        lecturer: '',
        trainTimeRange: [],
        happenTime: null,
        endTime: null,
        trainPlace: '',
        requiredUsers: [],
        optionalUsers: []
      }
    ]
    return
  }
  try {
    fileLoading.value = true
    const res = await getOfflinerelease(id)
    if (res.data) {
      form.value = { ...res.data }
      form.value.trainId = res.data.trainId || trainId.value
      if (form.value.trainSessionList?.length) {
        trainSessionList.value = form.value.trainSessionList.map((s) => ({
          ...s,
          trainTimeRange: s.happenTime && s.endTime ? [s.happenTime, s.endTime] : [],
          requiredUsers: s.requiredUsers || [],
          optionalUsers: s.optionalUsers || []
        }))
      } else {
        trainSessionList.value = [
          {
            trainRemark: '',
            lecturer: '',
            trainTimeRange: [],
            happenTime: null,
            endTime: null,
            trainPlace: '',
            requiredUsers: [],
            optionalUsers: []
          }
        ]
      }
    }
  } catch (e) {
  } finally {
    fileLoading.value = false
  }
}

const addSessionCard = () => {
  trainSessionList.value.push({
    trainRemark: '',
    lecturer: '',
    trainTimeRange: [],
    happenTime: null,
    endTime: null,
    trainPlace: '',
    requiredUsers: [],
    optionalUsers: []
  })
}
const removeSession = (i) => {
  ElMessageBox.confirm('确定移除？').then(() => {
    trainSessionList.value.splice(i, 1)
    if (trainSessionList.value.length === 0) addSessionCard()
  })
}
const copySession = (i) => {
  const s = trainSessionList.value[i]
  trainSessionList.value.push({ ...s, requiredUsers: [], optionalUsers: [] })
}
const handleSessionTimeChange = (val, i) => {
  const s = trainSessionList.value[i]
  if (val?.length === 2) {
    s.happenTime = val[0]
    s.endTime = val[1]
  } else {
    s.happenTime = null
    s.endTime = null
  }
}

// 附件
const handlefile = () => {
  dialogVisible.value = true
}
const handleSuccess = (res) => {
  if (res?.data?.length) {
    const f = res.data[0]
    f.name = f.fileName || f.originalFilename
    fileList.value.push(f)
  }
}
const handleRemove = (_, f) => {
  fileList.value = f
}
const onSub = () => {
  dialogVisible.value = false
}
const end = () => {
  dialogVisible.value = false
  fileList.value = []
}
const del = async (row) => {
  await delFile(row.id)
  form.value.trainOfflineIssueInfos = form.value.trainOfflineIssueInfos.filter(
    (x) => x.id !== row.id
  )
  fileList.value = fileList.value.filter((x) => x.uid !== row.uid)
}
const filedownloads = async (row) => {
  const blob = await filedownload(row)
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = row.name
  a.click()
  URL.revokeObjectURL(url)
}

const getFirstLevelDeptKeys = (list) => list.map((i) => i.id)

// 时间格式化
const formatDateToBackend = (d) => {
  if (!d) return null
  const pad = (n) => n.toString().padStart(2, '0')
  const dt = new Date(d)
  return `${dt.getFullYear()}-${pad(dt.getMonth() + 1)}-${pad(dt.getDate())} ${pad(dt.getHours())}:${pad(dt.getMinutes())}:00`
}

// 扁平化场次数据
const flattenSessionData = () => {
  return trainSessionList.value.map((s) => ({
    trainRemark: s.trainRemark || '',
    lecturer: s.lecturer || '',
    happenTime: formatDateToBackend(s.happenTime),
    endTime: formatDateToBackend(s.endTime),
    trainPlace: s.trainPlace || '',
    requiredUsers: s.requiredUsers.map((u) => ({
      userCode: u.userCode,
      nickName: u.nickName,
      userName: u.userName
    })),
    optionalUsers: s.optionalUsers.map((u) => ({
      userCode: u.userCode,
      nickName: u.nickName,
      userName: u.userName
    }))
  }))
}

// 暂存提交
const submitForm = async () => {
  try {
    await formRef.value.validate()
  } catch {
    ElMessage.error('请完成必填项')
    return
  }
  submitLoading.value = true
  try {
    form.value.trainSessionList = flattenSessionData()
    form.value.trainId = trainId.value
    await addOfflinereleaseNew(form.value)
    ElMessage.success('保存成功')
    router.back()
  } catch {
    ElMessage.error('保存失败')
  } finally {
    submitLoading.value = false
  }
}

onMounted(async () => {
  trainId.value = route.query.trainId || ''
  await initForm()
  await nextTick()
})

onUnmounted(() => {
  fileList.value = []
  requiredUserList.value = []
  optionalUserList.value = []
})
</script>

<style lang="scss" scoped>
.release-form-container {
  padding: 20px;
  min-height: calc(100vh - 40px);
  box-sizing: border-box;
}

.common-card {
  border: 0;
  border-radius: 10px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.page-title-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 18px;
  font-weight: bold;
  color: #1989fa;
}

.train-id-tag {
  font-size: 14px;
  color: #666;
  background-color: #f5f7fa;
  padding: 4px 12px;
  border-radius: 4px;
  border: 1px solid #ebeef5;

  span {
    color: #409eff;
    font-weight: 500;
  }
}

.content-row {
  margin-top: 12px;
}

.compact-item {
  margin-bottom: 15px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 15px;
  background: #f5f7fa;
  border-bottom: 1px solid #ebeef5;
}

.module-card {
  overflow: hidden;
  box-sizing: border-box;
  transition: all 0.3s ease;

  &:hover {
    box-shadow: 0 4px 20px 0 rgba(0, 0, 0, 0.1);
  }
}

.session-content-wrapper {
  padding: 15px;
  max-height: 300px;
  overflow-y: auto;
}

.add-module-btn-wrapper .el-button {
  justify-content: center;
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

.el-upload-dragger {
  width: 100%;
  max-width: 850px;
  height: 150px;
}

.user-select-drawer {
  :deep(.el-drawer__body) {
    padding: 20px;
    display: flex;
    flex-direction: column;
    height: calc(100% - 60px);
  }
}

.drawer-content-wrapper {
  flex: 1;
  overflow: hidden;
  margin-bottom: 20px;
}

.drawer-main-row {
  height: 100%;
}

.drawer-col {
  height: 100%;
  box-sizing: border-box;
}

.drawer-card {
  height: 100%;
  display: flex;
  flex-direction: column;
  border-radius: 8px;
  overflow: hidden;
}

.card-content-wrapper {
  flex: 1;
  overflow-y: auto;
  padding: 5px;
}

.dept-tree {
  width: 100%;
  height: 100%;
}

.user-selection-wrapper {
  display: flex;
  flex-direction: column;
  gap: 15px;
  padding: 0;
}

.selection-card {
  display: flex;
  flex-direction: column;
  height: 50%;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;

  &.required-card {
    border-top: 2px solid #f56c6c;
  }

  &.optional-card {
    border-top: 2px solid #409eff;
  }
}

.selection-card-header {
  padding: 10px 15px;
  background: #f8f9fa;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-shrink: 0;
}

.selection-card-body {
  flex: 1;
  overflow-y: auto;
  padding: 10px;
  --max-rows: 20;
  --row-height: 40px;
  max-height: calc(var(--max-rows) * var(--row-height));

  &::-webkit-scrollbar {
    width: 6px;
  }
  &::-webkit-scrollbar-thumb {
    background-color: #dcdfe6;
    border-radius: 3px;
  }
  &::-webkit-scrollbar-track {
    background-color: #f5f7fa;
  }
  scrollbar-width: thin;
  scrollbar-color: #dcdfe6 #f5f7fa;
}

.selected-user-item {
  padding: 8px 12px;
  border-bottom: 1px solid #f0f2f5;
  display: flex;
  justify-content: space-between;
  align-items: center;
  transition: background-color 0.2s ease;
  height: 40px;
  box-sizing: border-box;

  &:hover {
    background-color: #f5f7fa;
    border-radius: 4px;
  }
}

.empty-tip {
  text-align: center;
  padding: 20px;
  color: #999;
  font-size: 14px;
}

.drawer-footer {
  text-align: right;
  flex-shrink: 0;
}

/* 通知弹窗 */
.notify-dialog-container {
  padding: 10px 0;
}

.dialog-footer {
  text-align: right;
}

:deep() {
  ::-webkit-scrollbar {
    width: 8px;
    height: 8px;
  }
  ::-webkit-scrollbar-thumb {
    background-color: #c0c4cc;
    border-radius: 4px;
  }
  ::-webkit-scrollbar-track {
    background-color: #f5f7fa;
  }
  .el-card {
    --el-card-padding: 0;
  }
  .el-card__body {
    padding: 0;
    height: 100%;
  }
}
</style>
