<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" label-width='80px' :label-position='right' :inline="true" v-show="showSearch"  >
      <el-form-item label="标题"  prop="noticeTitle">
        <el-input
                v-model="queryParams.noticeTitle"
                placeholder="请输入标题"
                clearable
                style="width: 220px"
                @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="公告类型" prop="noticeType">
        <el-select v-model="queryParams.noticeType" placeholder="请选择类型" clearable style="width: 220px">
          <el-option
                  v-for="dict in sys_wux_notice_type"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="发布人" prop="createBy">
        <el-select v-model="queryParams.createBy" placeholder="请输入关键字搜索" filterable clearable :suffix-icon="Search" style="width: 220px">
          <el-option
                  v-for="item in seleuserLi"
                  :key="item.userId"
                  :value="item.nickName"
                  :label="item.nickName"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="发布时间"  prop="updateTime">
        <el-date-picker
                v-model="createTime"
                type="daterange"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                unlink-panels
                range-separator="-"
                start-placeholder="开始 "
                end-placeholder="结束 "
                style="width:220px;"
        ></el-date-picker>
      </el-form-item>
      <el-form-item label="公告时效" >
        <el-date-picker
                v-model="daterangeTopTime"
                value-format="YYYY-MM-DD"
                type="daterange"
                range-separator="-"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                style="width:220px;"
        ></el-date-picker>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 220px">
          <el-option
                  v-for="dict in sys_notice_status"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
                type="primary"
                plain
                icon="Plus"
                @click="handleAdd"
                v-hasPermi="['system:notice:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
                type="success"
                plain
                icon="Edit"
                :disabled="single"
                @click="handleUpdate"
                v-hasPermi="['system:notice:edits']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
                type="danger"
                plain
                icon="Delete"
                :disabled="multiple"
                @click="handleDelete"
                v-hasPermi="['system:notice:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
                type="warning"
                plain
                icon="Pointer"
                :disabled="sends"
                @click="sendAll"
                v-hasPermi="['system:notice:remove']"
        >发布</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="noticeList" @selection-change="handleSelectionChange"  @sort-change="sortChange" border>
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="流水单号" align="center" prop="number" width="200" >
        <template #default="scope">
          <span style="color: #00afff"  @click="handleLook(scope.row)"> {{scope.row.number}}</span>
        </template>
      </el-table-column>
      <el-table-column
              label="标题"
              align="center"
              prop="noticeTitle"
              width="280"
              :show-overflow-tooltip="true"
      >
        <template #default="scope">
          <span style="color: #FF0000" v-if="scope.row.topStatus == 0"> {{scope.row.noticeTitle}}</span>
          <span v-if="scope.row.topStatus == 1"> {{scope.row.noticeTitle}}</span>
        </template>
      </el-table-column>
      <el-table-column label="公告类型" align="center" prop="noticeType" width="105">
        <template #default="scope">
          <dict-tag :options="sys_wux_notice_type" :value="scope.row.noticeType" />
        </template>
      </el-table-column>
      <el-table-column label="发布人" align="center" prop="createBy" width="105" />
      <el-table-column label="发布时间" align="center" prop="createTime" width="120" sortable="custom">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="置顶时效开始" align="center" prop="topTime" width="120" >
        <template #default="scope">
          <span>{{ parseTime(scope.row.topTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="置顶时效结束" align="center" prop="topEnd" width="120" >
        <template #default="scope">
          <span>{{ parseTime(scope.row.topEnd, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>

      <el-table-column label="附件个数" align="center" prop="topEnd" width="110" >
        <template #default="scope">
          <span>{{ scope.row.nums }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" width="100">
        <template #default="scope">
          <dict-tag :options="sys_notice_status" :value="scope.row.status" />
        </template>
      </el-table-column>
    </el-table>

    <pagination
            v-show="total > 0"
            :total="total"
            v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize"
            @pagination="getList"
    />

    <!-- 添加公告对话框 -->
    <el-dialog :title="title" v-model="open" width="780px" :loading="submitLoading" append-to-body>
      <el-form ref="noticeRef" :model="form" :rules="rules" label-width="80px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="标题" prop="noticeTitle">
              <el-input v-model="form.noticeTitle" placeholder="请输入标题" style="width:210px;"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="公告对象" prop="deptId">
              <el-tree-select
                      v-model="form.deptId"
                      :data="deptOptions"
                      :props="{ value: 'id', label: 'label', children: 'children' }"
                      value-key="id"
                      placeholder="请选择责任部门"
                      :check-strictly="true"
                      show-checkbox
                      clearable
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="公告类型" prop="noticeType">
              <el-select v-model="form.noticeType" placeholder="请选择类型">
                <el-option
                        v-for="dict in sys_wux_notice_type"
                        :key="dict.value"
                        :label="dict.label"
                        :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否置顶" >
              <el-select v-model="form.top" placeholder="请选择类型" clearable>
                <el-option
                        v-for="dict in sys_notice_isnot"
                        :key="dict.value"
                        :label="dict.label"
                        :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="置顶开始" >
              <el-date-picker
                      v-model="form.topTime"
                      value-format="YYYY-MM-DD"
                      type="date"
                      placeholder="请选择"
              ></el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="置顶结束" >
              <el-date-picker
                      v-model="form.topEnd"
                      value-format="YYYY-MM-DD"
                      type="date"
                      placeholder="请选择"
              ></el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="相关附件" >
              <el-button type="primary" icon="Connection" @click="handlefileNew">附件</el-button>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="公告内容">
              <editor v-model="form.noticeContent" :min-height="192"/>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 查看公告对话框 -->
    <el-dialog :title="title" v-model="openLook" width="780px" append-to-body>
      <el-form ref="noticeRef" :model="form" :rules="rules" label-width="80px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="标题" prop="noticeTitle">
              <el-input v-model="form.noticeTitle" placeholder="请输入标题"  disabled style="width:210px;"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="公告对象" prop="deptId">
              <el-tree-select
                      v-model="form.deptId"
                      :data="deptOptions"
                      :props="{ value: 'id', label: 'label', children: 'children' }"
                      value-key="id"
                      placeholder="请选择责任部门"
                      :check-strictly="true"
                      show-checkbox
                      clearable
                      disabled
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="公告类型" prop="noticeType">
              <el-select v-model="form.noticeType" placeholder="请选择类型" disabled>
                <el-option
                        v-for="dict in sys_wux_notice_type"
                        :key="dict.value"
                        :label="dict.label"
                        :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="相关附件" >
              <el-button type="primary" icon="Connection" @click="handlefileLook">查看附件</el-button>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="公告内容">
              <editor  v-model="form.noticeContent" read-only="true" :min-height="192" disabled="true"/>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancelLook">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog :title="title" v-model="openUpdate" width="780px" append-to-body>
      <el-form ref="noticeRef" :model="form" :rules="rules" label-width="80px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="标题" prop="noticeTitle">
              <el-input v-model="form.noticeTitle" placeholder="请输入标题" style="width:210px;"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="公告对象" prop="deptId">
              <el-tree-select
                      v-model="form.deptId"
                      :data="deptOptions"
                      :props="{ value: 'id', label: 'label', children: 'children' }"
                      value-key="id"
                      placeholder="请选择责任部门"
                      :check-strictly="true"
                      show-checkbox
                      clearable
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="公告类型" prop="noticeType">
              <el-select v-model="form.noticeType" placeholder="请选择类型">
                <el-option
                        v-for="dict in sys_wux_notice_type"
                        :key="dict.value"
                        :label="dict.label"
                        :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否置顶" >
              <el-select v-model="form.top" placeholder="请选择类型">
                <el-option
                        v-for="dict in sys_notice_isnot"
                        :key="dict.value"
                        :label="dict.label"
                        :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="置顶开始" >
              <el-date-picker
                      v-model="form.topTime"
                      value-format="YYYY-MM-DD"
                      placeholder="请选择"
                      type="date"
              ></el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="置顶结束" >
              <el-date-picker
                      v-model="form.topEnd"
                      value-format="YYYY-MM-DD"
                      type="date"
                      placeholder="请选择"
              ></el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="相关附件" >
              <el-button type="primary" icon="Connection" @click="handlefile">附件</el-button>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio
                        v-for="dict in sys_notice_status"
                        :key="dict.value"
                        :label="dict.value"
                >{{ dict.label }}</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="公告内容">
              <editor v-model="form.noticeContent"   :min-height="192"/>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
      <el-dialog v-model="dialogVisibleNew" title="附件清单" width="900px" >
          <el-row>
              <el-descriptions title="当前附件(仅支持单个附件)">
              </el-descriptions>
              <el-table
                      :data="form.noticeInfos"
                      style="width: 300%"
                      border
                      :header-cell-style="{ textAlign: 'center' }"
                      :cell-style="{ textAlign: 'center' }">
                  <el-table-column
                          label="文件名"
                          width="350">
                      <template #default="scope">
                          {{JSON.parse(scope.row.url).fileName}}
                      </template>
                  </el-table-column>
                  <el-table-column
                          prop="createTime"
                          label="创建时间"
                          width="170">
                  </el-table-column>
                  <el-table-column
                          prop="createBy"
                          label="创建人">
                  </el-table-column>
                  <el-table-column
                          label="操作"
                          width="180">
                      <template #default="scope">
                          <el-button type="success" @click="filedownloads(scope.row)">下载</el-button>
                          <el-button type="danger" @click="del(scope.row)">删除</el-button>
                      </template>
                  </el-table-column>
              </el-table>
          </el-row>
          <el-divider ></el-divider>
          <el-row >
              <el-descriptions title="附件上传">
              </el-descriptions>
          </el-row>
          <el-row >
              <el-upload
                      ref="uploadRef"
                      drag
                      class="upload-file"
                      action="/prod-api/file/aws-s3/foc-upload"
                      :on-success="handleSuccess"
                      :on-remove="handleRemove"
                      :headers="headers"
                      :file-list="fileList"
                      :limit="1"
                      accept="image/jpeg,application/pdf"
              >
                  <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em>,仅支持上传单个附件,附件类型仅支持pdf或照片</div>
              </el-upload>
          </el-row>
          <template #footer>
        <span class="dialog-footer">
          <el-button type="primary" @click="onSubNew">确定</el-button>
            <el-button type="primary" @click="endNew">取消</el-button>
        </span>
          </template>
      </el-dialog>
    <el-dialog v-model="dialogVisible" title="附件清单" width="900px" >
      <el-row>
        <el-descriptions title="当前附件(仅支持单个附件)">
        </el-descriptions>
        <el-table
                :data="form.noticeInfos"
                style="width: 300%"
                border
                :header-cell-style="{ textAlign: 'center' }"
                :cell-style="{ textAlign: 'center' }">
          <el-table-column
                  label="文件名"
                  width="350">
            <template #default="scope">
              {{JSON.parse(scope.row.url).fileName}}
            </template>
          </el-table-column>
          <el-table-column
                  prop="createTime"
                  label="创建时间"
                  width="170">
          </el-table-column>
          <el-table-column
                  prop="createBy"
                  label="创建人">
          </el-table-column>
          <el-table-column
                  label="操作"
                  width="180">
            <template #default="scope">
              <el-button type="success" @click="filedownloads(scope.row)">下载</el-button>
              <el-button type="danger" @click="del(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-row>
      <el-divider ></el-divider>
      <el-row v-if="form.noticeInfos.length==0">
        <el-descriptions title="附件上传">
        </el-descriptions>
      </el-row>
      <el-row v-if="form.noticeInfos.length==0">
        <el-upload
                ref="uploadRef"
                drag
                class="upload-file"
                action="/prod-api/file/aws-s3/foc-upload"
                :on-success="handleSuccess"
                :on-remove="handleRemove"
                :headers="headers"
                :file-list="fileList"
                :limit="1"
                accept="image/jpeg,application/pdf"
        >
          <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em>,仅支持上传单个附件,附件类型仅支持pdf或照片</div>
        </el-upload>
      </el-row>
      <template #footer>
        <span class="dialog-footer">
          <el-button type="primary" @click="onSub">确定</el-button>
            <el-button type="primary" @click="end">取消</el-button>
        </span>
      </template>
    </el-dialog>
    <el-dialog v-model="dialogVisibleLook" title="附件清单" width="900px" >
      <el-row>
        <el-descriptions title="当前附件">
        </el-descriptions>
        <el-table
                :data="form.noticeInfos"
                style="width: 100%"
                border
                :header-cell-style="{ textAlign: 'center' }"
                :cell-style="{ textAlign: 'center' }">
          <el-table-column
                  label="文件名"
                  width="350">
            <template #default="scope">
              {{JSON.parse(scope.row.url).fileName}}
            </template>
          </el-table-column>
          <el-table-column
                  prop="createTime"
                  label="创建时间"
                  width="170">
          </el-table-column>
          <el-table-column
                  prop="createBy"
                  label="创建人">
          </el-table-column>
          <el-table-column
                  label="操作"
                  width="180">
            <template #default="scope">
              <el-button type="success" @click="filedownloads(scope.row)">下载</el-button>
              <el-button type="primary" @click="viewPdfs(scope.row)">预览</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-row>
      <el-divider ></el-divider>
      <template #footer>
        <span class="dialog-footer">
            <el-button type="primary" @click="endLook">取消</el-button>
        </span>
      </template>
    </el-dialog>
    <el-dialog class="iframe-container" v-model="showPdf" style="width: 1000px;">
      <!--(1)image-->
      <image-preview
              height="500px;" :src="viewPdf" v-if="viewPdf.includes('.png')||viewPdf.includes('.jpg')||viewPdf.includes('.jpeg')"
      />
      <!--(2)pdf-->
      <iframe width="100%" :src="viewPdf" height="500px" v-else-if="viewPdf.includes('.pdf')"></iframe>
    </el-dialog>
  </div>



</template>

<script setup name="Notice">
import { getFileUrl } from '@//file/awsFile'
import { listNotice, getNotice, delNotice, addNotice, updateNotice,delFile,sendAlls } from "@/api/system/notice";
import useUserStore from "@//store/modules/user";
import {ref} from "vue";
import {deptTreeSelectMeeting, filedownload, listSeleUser} from "@//api/system/user";
import {getToken} from "@//utils/auth";
import {Search} from "@element-plus/icons-vue";

const showPdf = ref(false)
const { proxy } = getCurrentInstance();
const { sys_notice_status, sys_notice_type ,sys_notice_state,sys_wux_notice_type,sys_notice_dept,sys_notice_isnot} = proxy.useDict("sys_notice_status", "sys_notice_type" ,"sys_notice_state","sys_wux_notice_type","sys_notice_dept","sys_notice_isnot");
const headers = ref({ Authorization: 'Bearer ' + getToken() })

const noticeList = ref([]);
const viewPdf = ref('');
const dialogVisible= ref(false);
const dialogVisibleLook= ref(false);
const dialogVisibleNew= ref(false);
const openUpdate = ref(false);
const openLook = ref(false);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const fileList = ref([]);
const single = ref(true);
const multiple = ref(true);
const sends = ref(true);
const total = ref(0);
const title = ref("");
const daterangeExamDate = ref([])
const deptOptions = ref(undefined)
const submitLoading = ref()
const seleuserLi = ref(undefined)
const data = reactive({
  form: {},
  createTime:[],
  daterangeTopTime:[],
  queryParams: {
    pageNum: 1,
    daterangeTopTime:null,
    pageSize: 10,
    noticeTitle: null,
    createBy: null,
    status: null,
    createTime: null,
    noticeState: null,
    createTimeSort: 'desc'
  },
  rules: {
    noticeTitle: [{ required: true, message: "标题不能为空", trigger: "blur" }],
    deptId: [{ required: true, message: "公告对象不能为空", trigger: "blur" }],
    noticeType: [{ required: true, message: "公告类型不能为空", trigger: "change" }]
  },
});

const { queryParams, form, rules, createTime ,daterangeTopTime} = toRefs(data);
function handleSuccess(response) {
  if (response.data && response.data.length > 0) {
    //取第一个整个的object
    var file = response.data[0];
    file.name = file.fileName;
    fileList.value.push(file);
  } else {
    console.error('No data received or data is empty');
  }
}

function handleRemove(file, fileList) {
  fileList.value =  fileList
}
/** 查询公告列表 */
function getList() {
  const beginCreateTime = createTime.value[0]
  const endCreateTime = createTime.value[1]
  const queryCreate = {
    beginCreateTime,
    endCreateTime
  }
  const beginTop = daterangeTopTime.value[0]
  const endTop = daterangeTopTime.value[1]
  const queryTop = {
    beginTop,
    endTop
  }
  loading.value = true;
  listNotice({...queryParams.value,...queryCreate.value,...queryTop.value}).then(response => {
    noticeList.value = response.rows;
    // 根据置顶时效进行排序
    const now = new Date();
    noticeList.value.sort((a, b) => {
      const topEndA = a.topEnd ? new Date(a.topEnd) : null;
      const topEndB = b.topEnd ? new Date(b.topEnd) : null;
      const topTimeA = a.topTime ? new Date(a.topTime) : null;
      const topTimeB = b.topTime ? new Date(b.topTime) : null;
      const createTimeA = a.createTime ? new Date(a.createTime) : null;
      const createTimeB = b.createTime ? new Date(b.createTime) : null;

      // 判断置顶结束时间是否未过期
      const isNotExpiredA = topEndA && topEndA >= now;
      const isNotExpiredB = topEndB && topEndB >= now;

      // 第一优先级：置顶结束时间未过期的数据，按置顶开始时间距离现在越近越靠前
      if (isNotExpiredA && !isNotExpiredB) {
        return -1; // A 排在 B 前面
      }
      if (!isNotExpiredA && isNotExpiredB) {
        return 1; // B 排在 A 前面
      }

      // 第二优先级：在同一优先级内部分别排序
      if (isNotExpiredA && isNotExpiredB) {
        // 两个都未过期，按置顶开始时间距离现在越近越靠前
        const diffTopTimeA = topTimeA ? Math.abs(now.getTime() - topTimeA.getTime()) : Infinity;
        const diffTopTimeB = topTimeB ? Math.abs(now.getTime() - topTimeB.getTime()) : Infinity;
        return diffTopTimeA - diffTopTimeB;
      } else {
        // 两个都已过期或为空，按发布时间距离现在越近越靠前
        const diffCreateTimeA = createTimeA ? Math.abs(now.getTime() - createTimeA.getTime()) : Infinity;
        const diffCreateTimeB = createTimeB ? Math.abs(now.getTime() - createTimeB.getTime()) : Infinity;
        return diffCreateTimeA - diffCreateTimeB;
      }
    });
    total.value = response.total;
    loading.value = false;
  });

}
/** 排序 */
function resetOrderByParam() {
  queryParams.value.createTimeSort = ''
}
function end() {
  dialogVisible.value = false
}

function endLook() {
  dialogVisibleLook.value = false
}

function endNew() {
    dialogVisibleNew.value = false
}

function onSub() {
  const files = fileList.value
  dialogVisible.value = false
}

function onSubNew() {
    const files = fileList.value
    dialogVisibleNew.value = false
}

function sortChange({ column, prop, order }) {
  resetOrderByParam()
  if (prop === 'createTime') {
    if (order === 'ascending') {
      queryParams.value.createTimeSort = 'asc'
    } else if (order === 'descending') {
      queryParams.value.createTimeSort = 'desc'
    } else {
      queryParams.value.createTimeSort = ''
    }
  }
  getList()
}
/** 取消按钮 */
function cancel() {
  open.value = false;
  openUpdate.value = false;
  reset();
}

function cancelLook() {
  open.value = false;
  openLook.value = false;
  reset();
}
/** 表单重置 */
function reset() {
  daterangeExamDate.value=[],
          form.value = {
            noticeId: undefined,
            noticeTitle: undefined,
            noticeType: undefined,
            noticeContent: undefined,
            status: "0"
          };
  proxy.resetForm("noticeRef");
}
/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}
/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm("queryRef");
  createTime.value =[]
  daterangeTopTime.value=[]
  handleQuery();
}
/** 多选框选中数据 */
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.noticeId);

  single.value = selection.length != 1;
  if (selection.length == 1) {
    single.value = selection[0].status == 1
  }
  multiple.value = !selection.length;
  for (let i = 0; i < selection.length; i++) {
    if (selection[i].status==2) {
      multiple.value = false
    }else {
      multiple.value = true
      break
    }
  }
  sends.value = !selection.length;
  for (let i = 0; i < selection.length; i++) {
    if (selection[i].status==2) {
      sends.value = false
    }else {
      sends.value = true
      break
    }
  }
}
/** 新增按钮操作 */
function handleAdd() {
  reset();
  open.value = true;
  title.value = "添加信息";
}
/**修改按钮操作 */
function handleUpdate(row) {
  if(row.status !=1){
    reset();
    const noticeId = row.noticeId || ids.value;
    getNotice(noticeId).then(response => {
      form.value = response.data;
      form.value.noticeContent = decodeURIComponent(escape(window.atob( response.data.noticeContent)))
      openUpdate.value = true;
      title.value = "修改信息";
      useUserStore().getInfo()
    });
  }else{
    proxy.$modal.msgError("公告已失效请勿修改");
  }

}

function handleLook(row) {
  reset();
  const noticeId = row.noticeId || ids.value;
  getNotice(noticeId).then(response => {
    form.value = response.data;
    form.value.noticeContent = decodeURIComponent(escape(window.atob( response.data.noticeContent)))
    openLook.value = true;
    title.value = "查看信息";
    useUserStore().getInfo()
  });
}
/** 提交按钮 */
function submitForm() {
  submitLoading.value = true
  proxy.$refs["noticeRef"].validate(valid => {
    if (valid) {
      if (form.value.noticeId != undefined) {
        const data = []
        for (let i = 0; i < fileList.value.length; i++) {
          data.push({
            url: JSON.stringify(fileList.value[i]),
          })
        }
        if(form.value.top!=1){
          if (!form.value.topTime) {
            submitLoading.value = false
            openUpdate.value = true;
            proxy.$modal.msgError("置顶时间必填");
            return
          }
        }
        form.value.noticeInfos = data
        form.value.noticeContent = window.btoa(unescape(encodeURIComponent(form.value.noticeContent)))
        updateNotice(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          openUpdate.value = false;
          fileList.value = []
          getList();
        });
      } else {
        const data = []
        for (let i = 0; i < fileList.value.length; i++) {
          data.push({
            url: JSON.stringify(fileList.value[i]),
          })
        }
        form.value.noticeInfos = data
        form.value.noticeContent = window.btoa(unescape(encodeURIComponent(form.value.noticeContent)))
        if(form.value.top!=1){
          if (!form.value.topTime) {
            submitLoading.value = false
            proxy.$modal.msgError("置顶时间必填");
            open.value = true;
            return
          }
        }
        addNotice(form.value).then(response => {
          proxy.$modal.msgSuccess("新增成功");
          open.value = false;
          fileList.value = []
          getList();
        });
      }
    }
  });
}
function sendAll(row) {
  const noticeIds = row.noticeId || ids.value
  sendAlls(noticeIds).then(r => {
    getList()
  })
}
/** 删除按钮操作 */
function handleDelete(row) {
  const noticeIds = row.noticeId || ids.value
  proxy.$modal.confirm('是否确认删除').then(function () {
    return delNotice(noticeIds);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {
  });
}

function getDeptTree() {
  deptTreeSelectMeeting().then((response) => {
    deptOptions.value = response.data
  })
}

function handlefile() {
  dialogVisible.value = true
}

function handlefileNew() {
    dialogVisibleNew.value = true
}

function handlefileLook() {
  dialogVisibleLook.value = true
}


function del(data) {
  if (confirm('你确定要删除这个条目吗?')) {
    form.value.noticeInfos = form.value.noticeInfos.filter(item => item.id !== data.id);
    delFile(data.id).then(r => {
      getNotice(data.noticeId).then(response => {
        form.value = response.data;
        form.value.noticeContent = decodeURIComponent(escape(window.atob(response.data.noticeContent)));
      }).catch(error => {
        console.error('获取通知失败:', error);
      });
    }).catch(error => {
      console.error('删除文件失败:', error);
    });
  } else {
  }
}
function viewPdfs(data) {
  viewPdf.value = ''
  const uri = (JSON).parse(data.url)
  getFileUrl({fileKey:uri.fileKey}).then(r => {
    viewPdf.value = r.data
    if( viewPdf.value.includes('.png')||viewPdf.value.includes('.jpg')||viewPdf.value.includes('.jpeg')||viewPdf.value.includes('.pdf')){
      console.log(r.data)
      showPdf.value=true
    }else{
      showPdf.value=false
      proxy.$modal.notifyError('该类型文件暂不支持预览')
    }
  })
}
function  filedownloads(f) {
  const data = (JSON).parse(f.url)
  filedownload(data).then((response) => {
    const url = window.URL.createObjectURL(new Blob([response]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', f.createBy +"-"+data.name)
    document.body.appendChild(link)
    link.click()
  })
}

// 查询用户下拉选项
function getUserSelet() {
  listSeleUser().then((response) => {
    seleuserLi.value = response.data
  })
}

getUserSelet()
getList();
getDeptTree();
</script>
<style>
.el-upload-dragger {
    width: 850px;
    height: 10px;
}

</style>