<template>
  <div class="app-container" style="background-color:#FFFFFF;">
    <el-table v-loading="loading" :data="noticeList" @selection-change="handleSelectionChange"  height="250" :show-header="false" size="small" @sort-change="sortChange">
      <el-table-column label="公告类型" align="center" prop="noticeType" width="100">
        <template #default="scope">
          <dict-tag :options="sys_wux_notice_type" :value="scope.row.noticeType" />
        </template>
      </el-table-column>
      <el-table-column
              label="公告标题"
              align="center"
              prop="noticeTitle"
              min-width="180"
              :show-overflow-tooltip="true"
      />
      <el-table-column label="创建时间" align="center" prop="createTime" width="150">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="发布人" align="center" prop="createBy" width="150">
        <template #default="scope">
          <span>{{scope.row.createBy }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="ZoomIn" @click="handleUpdate(scope.row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog  v-model="open" width="1000" append-to-body draggable  >
        <template #title>
            <div class="avue-crud__dialog__header">
            <span style="font-weight: 520;color: rgba(0,0,0,.85);word-wrap: break-word;">
            <span style="display:inline-block;background-color: #3478f5;
            width:3px;height:20px;margin-right:5px;
            float: left;margin-top:2px"></span>
              {{ form.noticeTitle }}
            </span>
            </div>
        </template>
            <el-card>
                <div v-html="form.noticeContent" style="margin-left:0px;margin-right:76px" class="ql-editor"></div>
                <div style="margin-top:-10px;">
                    <span style="margin-left:720px;">{{form.createBy}}</span>
                    <span style="margin-left:20px;">{{form.createTime}}</span>
                </div>
            </el-card>
        <template #footer>
            <el-button type="primary" @click="closeDetail"> 关 闭 </el-button>
          </template>

    </el-dialog>

    <el-dialog v-model="dialogVisibleLook"  width="900px" >
      <el-row>
        <el-descriptions title="当前附件">
        </el-descriptions>
        <el-table
                :data="form.noticeInfos"
                style="width: 100%"
                border
                :header-cell-style="{ textAlign: 'center' }"
                :cell-style="{ textAlign: 'left' }">
          <el-table-column
                  label="文件名"
                  width="400">
            <template #default="scope">
              <span style="color: #00afff"  @click="viewPdfs(scope.row)"> {{JSON.parse(scope.row.url).fileName}}</span>
            </template>
          </el-table-column>
          <el-table-column
                  prop="createTime"
                  label="创建时间"
                  width="170">
          </el-table-column>
          <el-table-column
                  prop="createBy"
                  width="170"
                  label="创建人">
          </el-table-column>
          <el-table-column
                  label="操作"
                  width="90">
            <template #default="scope">
              <!--                            <el-button type="primary" @click="viewPdfs(scope.row)">预览</el-button>-->
              <el-button type="success" @click="filedownloads(scope.row)">下载</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-row>
      <el-divider ></el-divider>
      <template #footer>
        <span class="dialog-footer">
            <el-button type="primary" @click="endLook" >取消</el-button>
        </span>
      </template>
    </el-dialog>
    <el-dialog class="iframe-container" v-model="showPdf" style="width: 1000px;">
      <!--(1)image-->
      <image-preview
              height="500px;" :src="viewPdf" v-if="viewPdf.includes('.png')||viewPdf.includes('.jpg')||viewPdf.includes('.jpeg')"
      />
      <!--(2)pdf-->
      <iframe id="myIframe" width="100%" allowfullscreen="true" :src="viewPdf" height="700px" v-else-if="viewPdf.includes('.pdf')"></iframe>
      <button   class="fullscreen-button" @click="toggleFullScreen">全屏</button>
    </el-dialog>
  </div>
</template>

<script setup name="SubdNotice">
import {listNotice, getNotice, delNotice, addNotice, updateNotice, listPage} from "@/api/system/notice";
import {ref} from "vue";
import {filedownload} from "@//api/system/user";
import {getFileUrl} from "@//file/awsFile";
import { QuillEditor } from '@vueup/vue-quill';
import '@vueup/vue-quill/dist/vue-quill.snow.css';


const { proxy } = getCurrentInstance();
const { sys_notice_status, sys_notice_type,sys_wux_notice_type } = proxy.useDict("sys_notice_status", "sys_notice_type","sys_wux_notice_type");
const showPdf = ref(false)
const noticeList = ref([]);
const open = ref(false);
const dialogVisibleLook= ref(false);
const dialogFull=ref(false)
const viewPdf = ref('');
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
// 定义 editorOption
const editorOption = ref({
  theme: 'snow',
  readOnly: true,
  modules: {
    toolbar: false // 如果是只读模式，可以禁用工具栏
  }
});

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    noticeTitle: undefined,
    createBy: undefined,
    status: undefined,
    createTimeSort: 'desc'
  },
  rules: {
  },
});

const { queryParams, form, rules } = toRefs(data);

function toggleFullScreen() {
  const iframe = document.getElementById('myIframe');
  if (iframe.requestFullscreen) {
    iframe.requestFullscreen();
  } else if (iframe.mozRequestFullScreen) {
    iframe.mozRequestFullScreen();
  } else if (iframe.webkitRequestFullscreen) {
    iframe.webkitRequestFullscreen();
  } else if (iframe.msRequestFullscreen) {
    iframe.msRequestFullscreen();
  }
}

/** 查询公告列表 */
function getList() {
  loading.value = true;
  listPage(queryParams.value).then(response => {
    console.log(response.rows)
    const data = response.rows
    if (data.length>8) {
      const item = data.slice(0,8)
      noticeList.value = item
      total.value = item.length;
    }else {
      noticeList.value = response.rows;
      total.value = response.total;
    }

    // 根据置顶时效进行排序（与 index.vue 规则一致）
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

    loading.value = false;
  });
}

/** 取消按钮 */
function cancel() {
  open.value = false;
  reset();
}
/** 表单重置 */
function reset() {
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
  handleQuery();
}
/** 多选框选中数据 */
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.noticeId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}
/** 新增按钮操作 */
function handleAdd() {
  reset();
  open.value = true;
  title.value = "添加公告";
}
/**修改按钮操作 */
function handleUpdate(row) {
  reset();
  const noticeId = row.noticeId || ids.value;
  getNotice(noticeId).then(response => {
    form.value = response.data;
    console.log("aaaa",form.value.noticeInfos)
    form.value.noticeContent = decodeURIComponent(escape(window.atob( response.data.noticeContent)))
      if (!form.value.noticeInfos || form.value.noticeInfos.length === 0) {
          open.value = true;
      }else{
          viewPdfs(form.value.noticeInfos);
      }
    title.value = "修改公告";
  });
}
/** 提交按钮 */
function submitForm() {
  proxy.$refs["noticeRef"].validate(valid => {
    if (valid) {
      if (form.value.noticeId != undefined) {
        updateNotice(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addNotice(form.value).then(response => {
          proxy.$modal.msgSuccess("新增成功");
          open.value = false;
          getList();
        });
      }
    }
  });
}
/** 删除按钮操作 */
function handleDelete(row) {
  const noticeIds = row.noticeId || ids.value
  proxy.$modal.confirm('是否确认删除公告编号为"' + noticeIds + '"的数据项？').then(function() {
    return delNotice(noticeIds);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {});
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
function closeDetail(){
    open.value=false;
}
function resetOrderByParam() {
  queryParams.value.createTimeSort = ''
}

function handlefileLookPage(row) {
  const noticeId = row.noticeId || ids.value;
  getNotice(noticeId).then(response => {
    form.value = response.data;
    form.value.noticeContent = decodeURIComponent(escape(window.atob( response.data.noticeContent)))
    title.value = "修改公告";
  });
  dialogVisibleLook.value = true
}

function handlefileLook() {
  dialogVisibleLook.value = true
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
function endLook() {
  dialogVisibleLook.value = false
}

function viewPdfs(data) {
    console.log("data",data)
  viewPdf.value = ''
  const uri = JSON.parse(data[0].url)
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
getList();
</script>

<style lang='scss' scoped>
.desc_label{
    width: 100px;
}
.fullscreen-button {
    position: absolute;
    top: 20px;
    right: 50px;
}
.drawer-title {
    font-weight: bold;
    font-size: 16px;
    color: #000000;
}
.desc_label {
  width: 100px;
}
.fullscreen-button {
  position: absolute;
  top: 20px;
  right: 50px;
}
.drawer-title {
  font-weight: bold;
  font-size: 16px;
  color: #000000;
}
.vue3-quill {
  height: auto;
  max-height: 500px;
  overflow-y: auto;
}
.vue3-quill img {
  max-width: 100%;
  height: auto;
}
.avue-crud__dialog__header {
    display: -webkit-box;
    display: -ms-flexbox;
    display: flex;
    -webkit-box-align: center;
    -ms-flex-align: center;
    align-items: center;
    -webkit-box-pack: justify;
    -ms-flex-pack: justify;
    justify-content: space-between;
}



 .avue-crud__dialog__menu {
    padding-right: 25px;
    float: left;
}
.avue-crud__dialog__menu i {
    color: #909399;
    font-size: 15px;
}
.el-icon-full-screen{
    cursor: pointer;
}
.el-icon-full-screen:before {
    content: "\e719";
}
.el-dialog__headerbtn{
    width:40px;
}


</style>
<style>
.el-dialog.is-draggable .el-dialog__header{
    background: #e3eaed;
    margin-right: 0px;
}
</style>