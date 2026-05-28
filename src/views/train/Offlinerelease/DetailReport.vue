<template>
  <div class="app-container">
    <div class="title-box">培训基本情况</div>

    <el-descriptions :column="1" border label-width="130" class="mt20">
      <el-descriptions-item label="培训通知单号">{{ form.trainId || '-' }}</el-descriptions-item>
      <el-descriptions-item label="培训主题">{{ form.subject || '-' }}</el-descriptions-item>
      <el-descriptions-item label="开始时间">{{ form.happenTime || '-' }}</el-descriptions-item>
      <el-descriptions-item label="结束时间">{{ form.endTime || '-' }}</el-descriptions-item>
      <el-descriptions-item label="培训讲师">{{ form.lecturer || '-' }}</el-descriptions-item>
      <el-descriptions-item label="培训部门">{{ form.attendDept || '-' }}</el-descriptions-item>
      <el-descriptions-item label="总培训时长">{{ form.totalHours || '-' }}</el-descriptions-item>
    </el-descriptions>

    <el-descriptions :column="3" border label-width="130" class="mt20">
      <el-descriptions-item label="计划人数">{{ form.attendNumber || '-' }}</el-descriptions-item>
      <el-descriptions-item label="出勤人数">{{ form.trueNumber || '-' }}</el-descriptions-item>
      <el-descriptions-item label="出勤率%">{{ form.attendPercent || '-' }}</el-descriptions-item>
      <el-descriptions-item label="考核人数">{{ form.testNumber || '-' }}</el-descriptions-item>
      <el-descriptions-item label="合格人数">{{
        form.testRightNumber || '-'
      }}</el-descriptions-item>
      <el-descriptions-item label="合格率%">{{
        form.testRightPercent || '-'
      }}</el-descriptions-item>

      <el-descriptions-item label="现场照片">
        <el-button
          type="primary"
          icon="Picture"
          :disabled="form.state === '2'"
          @click="openPhotoModal"
        >
          上传现场照片
        </el-button>
      </el-descriptions-item>
    </el-descriptions>

    <el-divider />

    <div class="title-box">培训资料信息</div>
    <el-form :model="form" :disabled="form.state === '2'" label-width="130" class="mt20">
      <el-form-item label="培训课件">
        <el-input
          v-model="form.trainSubject"
          placeholder="请输入培训课件名称/链接"
          style="width: 200px"
          clearable
        />
        <el-button type="primary" @click="openCourseDirectoryDialog" style="margin-left: 10px">
          选择已有课程
        </el-button>
        <el-button type="primary" icon="Connection" @click="handlefile">上传课件资料</el-button>
      </el-form-item>
    </el-form>

    <!-- 附件上传弹窗 → 已加当前附件表格 + 打开为空 -->
    <el-dialog v-model="dialogVisible" title="附件上传" width="850px">
      <el-row style="margin-bottom: 15px">
        <el-descriptions title="当前附件"></el-descriptions>
        <el-table
          :data="form.lessons"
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
          <el-table-column label="创建时间" width="170" prop="createTime" />
          <el-table-column label="创建人" prop="createBy" />
          <el-table-column label="操作" width="180">
            <template #default="scope">
              <el-button type="success" @click="downloadFile(scope.row)">下载</el-button>
              <el-button type="danger" @click="deleteFile(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-row>

      <el-divider />
      <el-descriptions title="课件上传"></el-descriptions>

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

      <template #footer>
        <span class="dialog-footer">
          <el-button type="primary" @click="onSub">确定</el-button>
          <el-button @click="end">取消</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 现场照片弹窗 → 已完整加【当前附件表格】-->
    <el-dialog
      v-model="photoVisible"
      title="上传现场照片"
      width="850px"
      :close-on-click-modal="false"
    >
      <el-row style="margin-bottom: 15px">
        <el-descriptions title="当前附件"></el-descriptions>
        <el-table
          :data="form.photos"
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
          <el-table-column label="创建时间" width="170" prop="createTime" />
          <el-table-column label="创建人" prop="createBy" />
          <el-table-column label="操作" width="180">
            <template #default="scope">
              <el-button type="success" @click="downloadPhoto(scope.row)">下载</el-button>
              <el-button type="danger" @click="deletePhoto(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-row>

      <el-divider />
      <el-descriptions title="照片上传"></el-descriptions>

      <el-upload
        ref="photoUploadRef"
        drag
        action="/prod-api/file/aws-s3/foc-upload"
        :on-success="handlePhotoSuccess"
        :on-remove="handlePhotoRemove"
        :headers="photoHeaders"
        :file-list="photoFileList"
        :on-preview="handlePhotoDownload"
      >
        <div class="el-upload__text">将图片拖到此处，或<em>点击上传</em>，支持多张</div>
      </el-upload>

      <template #footer>
        <el-button @click="photoVisible = false">取消</el-button>
        <el-button type="primary" @click="handlePhotoSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 课程目录弹窗 -->
    <vxe-modal
      v-model="showCourseDirectory"
      title="选择课程目录"
      width="95%"
      height="700"
      show-zoom
      resize
      append-to-body
    >
      <el-space fill :fill-ratio="20" wrap :size="60" style="margin: 20px">
        <el-card
          shadow="never"
          class="box-card dept-card"
          v-for="(dept, index) in deptList"
          :key="index"
        >
          <template #header>
            <div class="card-header">
              <span class="dept-text">{{ dept.deptName }}</span>
            </div>
          </template>
          <el-row>
            <el-col
              v-for="(team, index) in listNotAll(dept.itemList)"
              :key="index"
              :span="24"
              style="margin-bottom: 8px"
            >
              <el-link
                class="team-text"
                @click="
                  onOpenCourseDetail(
                    team.id,
                    team.subjectId,
                    team.categoryId,
                    dept.deptName,
                    team.categoryName
                  )
                "
                >&bull; {{ team.categoryName }}</el-link
              >
            </el-col>
            <el-col
              v-for="(team, index) in listAll(dept.itemList)"
              :key="index"
              :span="24"
              style="margin-bottom: 10px"
            >
              <el-link
                class="team-text"
                @click="
                  onOpenCourseDetail(
                    team.id,
                    team.subjectId,
                    team.categoryId,
                    dept.deptName,
                    team.categoryName
                  )
                "
                >&bull; {{ team.categoryName }}</el-link
              >
            </el-col>
          </el-row>
        </el-card>
      </el-space>

      <vxe-modal
        v-model="showCourseDetail"
        :title="`《${deptModal}-${teamModal}》课程清单`"
        height="500"
        width="920"
        mask-closable
        show-zoom
        resize
      >
        <el-space wrap :size="20">
          <el-card
            v-for="(item, index) in currCourseList"
            :key="index"
            class="course-card"
            @click="selectCourse(item)"
          >
            <template #header>
              <el-image :src="item.imgUrl" fit="fill" style="height: 100px">
                <template #error>
                  <img
                    :src="gaodunDefault"
                    alt="默认图片"
                    style="height: 100px; object-fit: cover"
                  />
                </template>
              </el-image>
            </template>
            <div>{{ item.courseName }}</div>
          </el-card>
        </el-space>
      </vxe-modal>
    </vxe-modal>

    <el-divider />
    <div class="title-box">培训签到信息</div>
    <vxe-toolbar class="mb10">
      <template #tools>
        <el-tooltip effect="dark" content="导入" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-upload"
            :disabled="form.state === '2'"
            @click="handleImport"
          />
        </el-tooltip>
        <el-tooltip effect="dark" content="刷新" placement="top">
          <vxe-button class="tool-item" circle icon="vxe-icon-refresh" @click="handleQuery" />
        </el-tooltip>
      </template>
    </vxe-toolbar>

    <div class="table-box">
      <vxe-table
        border
        round
        show-overflow
        :height="tableHeight"
        size="small"
        ref="tableRef"
        align="center"
        :loading="loading"
        :data="attendUserList"
        :column-config="{ resizable: true, isHover: true }"
        :row-config="{ isCurrent: true }"
        :scroll-y="{ enabled: true }"
        class="mytable-scrollbar"
      >
        <template v-for="(column, index) of columnList" :key="index">
          <vxe-column
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            align="center"
          >
            <template #filter="{ $panel, column }">
              <input
                v-for="(option, index) in column.filters"
                :key="index"
                v-model="option.data"
                @input="$panel.changeOption($event, !!option.data, option)"
                @keyup.enter="$panel.confirmFilter()"
                @change="clearSelected"
                placeholder="按回车确认筛选"
              />
              <el-input
                clearable
                v-for="(option, index) in column.filters"
                :key="index"
                v-model="option.data"
                @input="$panel.changeOption($event, !!option.data, option)"
                @keyup.enter="$panel.confirmFilter()"
                placeholder="按回车确认筛选"
              ></el-input>
            </template>
          </vxe-column>
        </template>
      </vxe-table>
    </div>

    <vxe-pager
      background
      v-model:current-page="queryParams.pageNum"
      v-model:page-size="queryParams.pageSize"
      :total="total"
      @page-change="getList"
      :page-sizes="[20, 50, 100]"
      :layouts="[
        'Home',
        'PrevJump',
        'PrevPage',
        'JumpNumber',
        'NextPage',
        'NextJump',
        'End',
        'Sizes'
      ]"
    ></vxe-pager>

    <vxe-modal v-model="upload.open" title="培训签到导入" width="800" resize>
      <el-upload
        ref="uploadRef"
        :limit="1"
        accept=".xlsx,.xls"
        :headers="upload.headers"
        :action="upload.url + '?updateSupport=' + upload.updateSupport"
        :data="{ relatedId: route.query.id }"
        :disabled="upload.isUploading"
        :on-progress="handleFileUploadProgress"
        :on-success="handleFileSuccess"
        :auto-upload="false"
        drag
      >
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip text-center">
            <span>仅允许导入 xls、xlsx 文件</span>
            <el-link type="primary" size="small" @click="importTemplate">下载模板</el-link>
          </div>
        </template>
      </el-upload>
      <el-row justify="end" class="mt10">
        <el-button type="primary" @click="submitFileForm">确定</el-button>
        <el-button @click="upload.open = false">取消</el-button>
      </el-row>
    </vxe-modal>

    <el-divider />
    <div class="title-box">培训评估统计信息</div>
    <div style="margin: 0 0 10px 10px; font-size: 14px">
      平均分：<span style="color: #1989fa; font-weight: bold">{{ form.averScore || '-' }}</span>
    </div>
    <vxe-toolbar class="mb10">
      <template #tools>
        <el-tooltip effect="dark" content="导入" placement="top">
          <vxe-button
            class="tool-item"
            circle
            :disabled="form.state === '2'"
            icon="vxe-icon-upload"
            @click="handleImportEva"
          />
        </el-tooltip>
        <el-tooltip effect="dark" content="刷新" placement="top">
          <vxe-button class="tool-item" circle icon="vxe-icon-refresh" @click="handleQueryEva" />
        </el-tooltip>
      </template>
    </vxe-toolbar>

    <div class="table-box">
      <vxe-table
        border
        round
        show-overflow
        :height="tableHeight"
        size="small"
        ref="tableEvaRef"
        align="center"
        :loading="loadingEva"
        :data="attendInfoList"
        :column-config="{ resizable: true, isHover: true }"
        :row-config="{ isCurrent: true }"
        :scroll-y="{ enabled: true }"
        class="mytable-scrollbar"
      >
        <template v-for="(column, index) of columnEvaList" :key="index">
          <vxe-column
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            align="center"
          >
            <template #filter="{ $panel, column }">
              <input
                v-for="(option, index) in column.filters"
                :key="index"
                v-model="option.data"
                @input="$panel.changeOption($event, !!option.data, option)"
                @keyup.enter="$panel.confirmFilter()"
                @change="clearSelected"
                placeholder="按回车确认筛选"
              />
              <el-input
                clearable
                v-for="(option, index) in column.filters"
                :key="index"
                v-model="option.data"
                @input="$panel.changeOption($event, !!option.data, option)"
                @keyup.enter="$panel.confirmFilter()"
                placeholder="按回车确认筛选"
              ></el-input>
            </template>
          </vxe-column>
        </template>
      </vxe-table>
    </div>

    <vxe-pager
      background
      v-model:current-page="queryEvaParams.pageNum"
      v-model:page-size="queryEvaParams.pageSize"
      :total="totalEva"
      @page-change="getListEva"
      :page-sizes="[20, 50, 100]"
      :layouts="[
        'Home',
        'PrevJump',
        'PrevPage',
        'JumpNumber',
        'NextPage',
        'NextJump',
        'End',
        'Sizes'
      ]"
    ></vxe-pager>

    <vxe-modal v-model="uploadEva.open" title="培训评估导入" width="500" resize>
      <el-upload
        ref="uploadEvaRef"
        :limit="1"
        accept=".xlsx,.xls"
        :headers="uploadEva.headers"
        :action="uploadEva.url + '?updateSupport=' + uploadEva.updateSupport"
        :data="{ relatedId: route.query.id }"
        :disabled="uploadEva.isUploading"
        :on-progress="handleFileUploadProgressEva"
        :on-success="handleFileSuccessEva"
        :auto-upload="false"
        drag
      >
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip text-center">
            <span>仅允许导入 xls、xlsx 文件</span>
            <el-link type="primary" size="small" @click="importTemplateEva">下载模板</el-link>
          </div>
        </template>
      </el-upload>
      <el-row justify="end" class="mt10">
        <el-button type="primary" @click="submitFileFormEva">确定</el-button>
        <el-button @click="uploadEva.open = false">取消</el-button>
      </el-row>
    </vxe-modal>

    <el-divider />
    <div class="title-box">培训测试成绩</div>
    <vxe-toolbar class="mb10">
      <template #tools>
        <el-tooltip effect="dark" content="导入" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-upload"
            :disabled="form.state === '2'"
            @click="handleImportScore"
          />
        </el-tooltip>
        <el-tooltip effect="dark" content="刷新" placement="top">
          <vxe-button class="tool-item" circle icon="vxe-icon-refresh" @click="handleQueryScore" />
        </el-tooltip>
      </template>
    </vxe-toolbar>

    <div class="table-box">
      <vxe-table
        border
        round
        show-overflow
        :height="tableHeight"
        size="small"
        ref="tableScoreRef"
        align="center"
        :loading="loadingScore"
        :data="attendScoreList"
        :column-config="{ resizable: true, isHover: true }"
        :row-config="{ isCurrent: true }"
        :scroll-y="{ enabled: true }"
        class="mytable-scrollbar"
      >
        <template v-for="(column, index) of columnScoreList" :key="index">
          <vxe-column
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            align="center"
          />
        </template>
      </vxe-table>
    </div>

    <vxe-pager
      background
      v-model:current-page="queryScoreParams.pageNum"
      v-model:page-size="queryScoreParams.pageSize"
      :total="totalScore"
      @page-change="getListScore"
      :page-sizes="[20, 50, 100]"
      :layouts="[
        'Home',
        'PrevJump',
        'PrevPage',
        'JumpNumber',
        'NextPage',
        'NextJump',
        'End',
        'Sizes'
      ]"
    ></vxe-pager>

    <vxe-modal v-model="uploadScore.open" title="培训测试成绩导入" width="500" resize>
      <el-upload
        ref="uploadScoreRef"
        :limit="1"
        accept=".xlsx,.xls"
        :headers="uploadScore.headers"
        :action="uploadScore.url"
        :data="{ relatedId: route.query.id }"
        :disabled="uploadScore.isUploading"
        :on-progress="handleFileUploadProgressScore"
        :on-success="handleFileSuccessScore"
        :auto-upload="false"
        drag
      >
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip text-center">
            <span>仅允许导入 xls、xlsx 文件</span>
            <el-link type="primary" size="small" @click="importTemplateScore">下载模板</el-link>
          </div>
        </template>
      </el-upload>
      <el-row justify="end" class="mt10">
        <el-button type="primary" @click="submitFileFormScore">确定</el-button>
        <el-button @click="uploadScore.open = false">取消</el-button>
      </el-row>
    </vxe-modal>

    <el-divider />

    <!-- 导出按钮单独写在外面，不受表单禁用影响！ -->
    <div style="text-align: right; margin-top: 10px">
      <el-button v-if="form.state === '1'" type="primary" @click="submitReportRe">保存</el-button>
      <el-button v-if="form.state === '1'" type="primary" @click="submitReport">提交</el-button>
      <el-button type="success" v-if="form.state === '2'" @click="handleExport"> 导出 </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, getCurrentInstance } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTime, updateTime, delFileLes, delFilePhoto } from '@/api/train/time'
import { listAttendUser } from '@/api/train/attendUser'
import { listAttendInfo } from '@/api/train/attendInfo'
import { listAttendScore } from '@/api/train/attendScore'
import { getToken } from '@/utils/auth'
import { filedownload, getUploadFileByType } from '@/api/work/uploadInfo'
import XEUtils from 'xe-utils'
import { UploadFilled } from '@element-plus/icons-vue'
import { getAllCategory } from '@/api/train/data'
import { getCourseList } from '@/api/train/CourseDirectory'
import gaodunDefault from '@/assets/images/gaodunDefault.png'
import { delFile } from '@//api/work/myapply'

const { proxy } = getCurrentInstance()
const route = useRoute()
const router = useRouter()
const form = ref({})

// 课件附件
const dialogVisible = ref(false)
const uploadRef = ref(null)
const fileList = ref([])
const headers = ref({ Authorization: `Bearer ${getToken()}` })

// 现场照片
const photoVisible = ref(false)
const photoUploadRef = ref(null)
const photoFileList = ref([])
const photoHeaders = ref({ Authorization: `Bearer ${getToken()}` })

// 课程目录
const showCourseDirectory = ref(false)
const deptList = ref([])
const showCourseDetail = ref(false)
const currCourseList = ref([])
const subjectId = ref('')
const categoryId = ref('')
const deptModal = ref('')
const teamModal = ref('')

// 签到表格
const tableRef = ref()
const attendUserList = ref([])
const loading = ref(false)
const total = ref(0)
const checkedRows = ref([])
const tableHeight = ref(220)
const columnList = ref([
  { label: '姓名', prop: 'nickName', width: '150', visible: true },
  { label: '员工号', prop: 'userCode', width: '150', visible: true },
  { label: '部门', prop: 'myDept', width: '150', visible: true },
  { label: '签到时间', prop: 'attendTime', width: '150', visible: true },
  { label: '受训时长', prop: 'attendTotalTime', width: '150', visible: true }
])
const queryParams = reactive({ pageNum: 1, pageSize: 20, relatedId: null })

// 评估
const tableEvaRef = ref()
const attendInfoList = ref([])
const loadingEva = ref(false)
const totalEva = ref(0)
const columnEvaList = ref([
  { label: '评估维度', prop: 'evaDimension', width: '150', visible: true },
  { label: '评估细项', prop: 'evaTitle', width: '150', visible: true },
  { label: '权重', prop: 'aveQuality', width: '150', visible: true },
  { label: '平均分', prop: 'aveScore', width: '150', visible: true }
])
const queryEvaParams = reactive({ pageNum: 1, pageSize: 20, relatedId: null })

// 成绩
const tableScoreRef = ref()
const attendScoreList = ref([])
const loadingScore = ref(false)
const totalScore = ref(0)
const columnScoreList = ref([
  { label: '姓名', prop: 'nickName', width: 150, visible: true },
  { label: '员工号', prop: 'userCode', width: 150, visible: true },
  { label: '部门', prop: 'myDept', width: 150, visible: true },
  { label: '成绩', prop: 'attendScore', width: 150, visible: true },
  { label: '提交时间', prop: 'submitTime', width: 150, visible: true }
])
const queryScoreParams = reactive({ pageNum: 1, pageSize: 20, relatedId: null })

// 上传通用
const upload = reactive({
  open: false,
  isUploading: false,
  updateSupport: 0,
  headers: { Authorization: `Bearer ${getToken()}` },
  url: `${import.meta.env.VITE_APP_BASE_API}/train/attendUser/importData`
})
const uploadEva = reactive({
  open: false,
  isUploading: false,
  updateSupport: 0,
  headers: { Authorization: `Bearer ${getToken()}` },
  url: `${import.meta.env.VITE_APP_BASE_API}/train/attendInfo/importData`
})
const uploadScore = reactive({
  open: false,
  isUploading: false,
  headers: { Authorization: `Bearer ${getToken()}` },
  url: `${import.meta.env.VITE_APP_BASE_API}/train/attendScore/importData`
})

// ================== 课件附件 ==================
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
  if (response.data?.length) {
    const f = response.data[0]
    file.url = f.fileUrl
    file.name = f.fileName
    fileList.value.push(f)
  }
}
function handleRemove(file, arr) {
  fileList.value = arr
}

// 下载文件（修复版）
function downloadFile(f) {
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

// 删除文件（最终完美版）
function deleteFile(row) {
  ElMessageBox.confirm('是否确认删除该附件？', '确认操作', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(() => {
      return delFileLes(row.id)
    })
    .then((res) => {
      if (res.code === 200) {
        form.value.lessons = form.value.lessons.filter((item) => item.id !== row.id)
        ElMessage.success('附件删除成功')
      } else {
        ElMessage.error('附件删除失败')
      }
    })
    .catch((err) => {
      if (err !== 'cancel') {
        ElMessage.error('附件删除失败')
      }
    })
}

// 点击上传区预览
function handleFileDownload(file) {
  const realUrl = file?.fileUrl || file?.response?.data?.[0]
  const fileName = file?.fileUrl || file?.response?.data?.[0]?.fileName
  if (!realUrl) {
    ElMessage.warning('文件地址不存在')
    return
  }
  filedownload(realUrl)
    .then((response) => {
      const url = window.URL.createObjectURL(new Blob([response]))
      const link = document.createElement('a')
      link.href = url
      link.setAttribute('download', `${fileName}`)
      document.body.appendChild(link)
      link.click()
      window.URL.revokeObjectURL(url)
      document.body.removeChild(link)
    })
    .catch(() => {
      ElMessage.error('附件下载失败')
    })
}

// ================== 现场照片 ==================
const openPhotoModal = () => {
  photoVisible.value = true
}

function handlePhotoSubmit() {
  photoVisible.value = false
}

function handlePhotoSuccess(res, file, arr) {
  if (res.data && res.data.length > 0) {
    const f = res.data[0]
    photoFileList.value.push(f)
  }
}

function handlePhotoRemove(file, arr) {
  photoFileList.value = arr
}

// 点击上传区预览
function handlePhotoDownload(file) {
  const realUrl = file?.fileUrl || file?.response?.data?.[0]
  const fileName = file?.fileUrl || file?.response?.data?.[0]?.fileName
  if (!realUrl) {
    ElMessage.warning('文件地址不存在')
    return
  }
  filedownload(realUrl)
    .then((response) => {
      const url = window.URL.createObjectURL(new Blob([response]))
      const link = document.createElement('a')
      link.href = url
      link.setAttribute('download', `${fileName}`)
      document.body.appendChild(link)
      link.click()
      window.URL.revokeObjectURL(url)
      document.body.removeChild(link)
    })
    .catch(() => {
      ElMessage.error('附件下载失败')
    })
}

// 下载照片
function downloadPhoto(f) {
  const data = JSON.parse(f.url)
  console.log('222', data)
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

// 删除照片
function deletePhoto(data) {
  ElMessageBox.confirm('是否确认删除该附件？', '确认操作', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(() => {
      return delFilePhoto(data.id)
    })
    .then((res) => {
      if (res.code === 200) {
        form.value.photos = form.value.photos.filter((item) => item.id !== data.id)
        ElMessage.success('附件删除成功')
      } else {
        ElMessage.error('附件删除失败')
      }
    })
    .catch((error) => {
      if (error !== 'cancel') {
        ElMessage.error('附件删除失败')
      }
    })
}

// ================== 课程选择 ==================
const openCourseDirectoryDialog = () => {
  showCourseDirectory.value = true
  loadDeptList()
}
const loadDeptList = () => {
  getAllCategory().then((r) => {
    deptList.value = r.data
  })
}
function onOpenCourseDetail(id, sid, cid, dname, tname) {
  deptModal.value = dname
  teamModal.value = tname
  subjectId.value = sid
  categoryId.value = cid
  getCourseList(id).then((r) => {
    currCourseList.value = r.data
  })
  showCourseDetail.value = true
}
const selectCourse = (item) => {
  form.value.trainSubject = item.courseName
  showCourseDetail.value = false
  showCourseDirectory.value = false
  ElMessage.success(`已选择：${item.courseName}`)
}
function listNotAll(list) {
  return list.filter((i) => i.categoryName !== '全部')
}
function listAll(list) {
  return list.filter((i) => i.categoryName === '全部')
}

// ================== 暂存 + 提交（都带附件和照片） ==================
const submitReportRe = async () => {
  const files = fileList.value.map((i) => ({ url: JSON.stringify(i) }))
  const photos = photoFileList.value.map((i) => ({ url: JSON.stringify(i) }))
  form.value.lessons = files
  form.value.photos = photos
  form.value.state = '1'
  await updateTime(form.value)
  ElMessage.success('保存成功')
  // 跳转到培训报告
  router.back()
}

const submitReport = async () => {
  await ElMessageBox.confirm('确认提交报告？提交后无法修改')
  const files = fileList.value.map((i) => ({ url: JSON.stringify(i) }))
  const photos = photoFileList.value.map((i) => ({ url: JSON.stringify(i) }))
  form.value.lessons = files
  form.value.photos = photos
  form.value.state = '2'
  await updateTime(form.value)
  ElMessage.success('提交成功')
  // 跳转到培训报告
  router.back()
}

// ================== 初始化 & 回显 ==================
onMounted(() => {
  const { id } = route.query
  if (id) {
    getTime(id).then((res) => {
      form.value = res.data
      queryParams.relatedId = id
      queryEvaParams.relatedId = id
      queryScoreParams.relatedId = id

      getList()
      getListEva()
      getListScore()
    })
  }
  getFiles()
  getFilesEva()
  getFilesScore()
})

// ================== 签到列表 ==================
function getList() {
  loading.value = true
  listAttendUser(queryParams).then((r) => {
    attendUserList.value = r.rows
    total.value = r.total
    loading.value = false
  })
}
function handleQuery() {
  queryParams.pageNum = 1
  getList()
}
function clearSelected() {
  tableRef.value?.clearCheckboxRow()
}

// ================== 签到导入 ==================
function handleImport() {
  upload.open = true
}
const type = ref('培训签到信息')
const urlUP = ref()
function getFiles() {
  getUploadFileByType(type.value).then((r) => {
    if (r.data?.length) urlUP.value = JSON.parse(r.data[0].url)
  })
}
function importTemplate() {
  filedownload(urlUP.value).then((res) => {
    const url = URL.createObjectURL(new Blob([res]))
    const a = document.createElement('a')
    a.href = url
    a.download = urlUP.value.fileName
    document.body.appendChild(a)
    a.click()
    setTimeout(() => {
      document.body.removeChild(a)
      URL.revokeObjectURL(url)
    }, 100)
  })
}
const handleFileUploadProgress = () => {
  upload.isUploading = true
}
const handleFileSuccess = () => {
  upload.open = false
  upload.isUploading = false
  ElMessage.success('导入成功')
  getList()
}
function submitFileForm() {
  proxy.$refs.uploadRef.submit()
}

// ================== 评估列表 ==================
function getListEva() {
  loadingEva.value = true
  listAttendInfo(queryEvaParams).then((r) => {
    attendInfoList.value = r.rows
    totalEva.value = r.total
    loadingEva.value = false
  })
}
function handleQueryEva() {
  queryEvaParams.pageNum = 1
  getListEva()
}

// ================== 评估导入 ==================
function handleImportEva() {
  uploadEva.open = true
}
const typeEva = ref('培训评估统计信息')
const urlUPEva = ref()
function getFilesEva() {
  getUploadFileByType(typeEva.value).then((r) => {
    if (r.data?.length) urlUPEva.value = JSON.parse(r.data[0].url)
  })
}
function importTemplateEva() {
  filedownload(urlUPEva.value).then((res) => {
    const url = URL.createObjectURL(new Blob([res]))
    const a = document.createElement('a')
    a.href = url
    a.download = urlUPEva.value.fileName
    document.body.appendChild(a)
    a.click()
    setTimeout(() => {
      document.body.removeChild(a)
      URL.revokeObjectURL(url)
    }, 100)
  })
}
const handleFileUploadProgressEva = () => {
  uploadEva.isUploading = true
}
const handleFileSuccessEva = () => {
  uploadEva.open = false
  uploadEva.isUploading = false
  ElMessage.success('导入成功')
  getListEva()
}
function submitFileFormEva() {
  proxy.$refs.uploadEvaRef.submit()
}

// ================== 成绩列表 ==================
function getListScore() {
  loadingScore.value = true
  listAttendScore(queryScoreParams).then((r) => {
    attendScoreList.value = r.rows
    totalScore.value = r.total
    loadingScore.value = false
  })
}
function handleQueryScore() {
  queryScoreParams.pageNum = 1
  getListScore()
}

// ================== 成绩导入 ==================
function handleImportScore() {
  uploadScore.open = true
}
const typeScore = ref('培训测试成绩')
const urlUPScore = ref()
function getFilesScore() {
  getUploadFileByType(typeScore.value).then((r) => {
    if (r.data?.length) urlUPScore.value = JSON.parse(r.data[0].url)
  })
}
function importTemplateScore() {
  filedownload(urlUPScore.value).then((res) => {
    const url = URL.createObjectURL(new Blob([res]))
    const a = document.createElement('a')
    a.href = url
    a.download = urlUPScore.value.fileName
    document.body.appendChild(a)
    a.click()
    setTimeout(() => {
      document.body.removeChild(a)
      URL.revokeObjectURL(url)
    }, 100)
  })
}
const handleFileUploadProgressScore = () => {
  uploadScore.isUploading = true
}
const handleFileSuccessScore = () => {
  uploadScore.open = false
  uploadScore.isUploading = false
  ElMessage.success('导入成功')
  getListScore()
}
function submitFileFormScore() {
  proxy.$refs.uploadScoreRef.submit()
}
// ================== 导出培训报告 ==================
// 导出培训综合报告（4合1）
function handleExport() {
  proxy.download('train/time/export', { id: route.query.id }, `培训综合报告_${Date.now()}.xlsx`)
}
const calculateTableHeight = () => {
  tableHeight.value = 220
}
onMounted(() => {
  calculateTableHeight()
  window.addEventListener('resize', calculateTableHeight)
})
onBeforeUnmount(() => {
  window.removeEventListener('resize', calculateTableHeight)
})
</script>

<style scoped>
.title-box {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 10px;
}
.mt20 {
  margin-top: 20px;
}
.mb10 {
  margin-bottom: 10px;
}
.table-box {
  max-width: 900px;
}
.box-card {
  border: 1px solid transparent;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0);
}
.dept-card {
  width: 180px;
  height: 330px;
  overflow-y: hidden;
}
.team-text {
  color: #2f2c2c;
  font-size: 16px;
}
.dept-text {
  color: #2f2c2c;
  font-weight: bold;
  font-size: 21px;
}
.course-card {
  width: 200px;
  height: 200px;
  cursor: pointer;
  position: relative;
}
.upload-file {
  margin-top: 10px;
}
</style>
