<template>
  <div class="app-container">
    <el-card v-show="showSearch" shadow="never" class="common-card">
      <el-form :model="queryParams" ref="queryForm" :inline="true" label-width="100px">
        <el-form-item label="项目名称" prop="projectName">
          <el-input
            v-model="queryParams.projectName"
            placeholder="请输入项目名称"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="程序名称" prop="rpaName">
          <el-input
            v-model="queryParams.rpaName"
            placeholder="请输入程序名称"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="部门" prop="department">
          <el-input
            v-model="queryParams.department"
            placeholder="请输入部门"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="search" size="small" @click="handleQuery" class="m-t-50"
            >搜索</el-button
          >
          <el-button icon="refresh" size="small" @click="resetQuery" class="m-t-50">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card v-show="showSearch" shadow="never" class="common-card">
      <el-row :gutter="10" class="mb8">
        <el-col :span="1.5">
          <el-button
            type="primary"
            plain
            icon="plus"
            @click="handleAdd"
            v-hasPermi="['monitor:RpaMonitor:add']"
            >新增</el-button
          >
        </el-col>
        <el-col :span="1.5">
          <el-button
            type="success"
            plain
            icon="edit"
            :disabled="single"
            @click="handleUpdate"
            v-hasPermi="['monitor:RpaMonitor:edit']"
            >修改</el-button
          >
        </el-col>
        <el-col :span="1.5">
          <el-button
            type="danger"
            plain
            icon="delete"
            :disabled="multiple"
            @click="handleDelete"
            v-hasPermi="['monitor:RpaMonitor:remove']"
            >删除</el-button
          >
        </el-col>
        <el-col :span="1.5">
          <el-button
            type="warning"
            plain
            icon="download"
            @click="handleExport"
            v-hasPermi="['monitor:RpaMonitor:export']"
            >导出</el-button
          >
        </el-col>
        <el-col :span="1.5">
          <el-button type="primary" plain icon="promotion" :disabled="single" @click="handleRunRpa"
            >运行</el-button
          >
        </el-col>
        <!--            <el-col :span="1.5">
            <el-button
              type="primary"
              plain
              icon="promotion"
              @click="test"
            >test</el-button>
          </el-col>-->
        <right-toolbar v-model="showSearch" @queryTable="getList"></right-toolbar>
      </el-row>

      <el-table
        v-loading="loading"
        :data="RpaMonitorList"
        stripe
        style="line-height: 20px"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="expand">
          <template #default="scope">
            <el-card class="document-card">
              <div class="title">RPA文档列表</div>
              <!-- 文件列表 -->
              <transition-group
                class="upload-file-list el-upload-list el-upload-list--text"
                name="el-fade-in-linear"
                tag="ul"
              >
                <li
                  :key="file.url"
                  class="el-upload-list__item ele-upload-list__item-content"
                  v-for="file in scope.row.fileVoList"
                >
                  <el-row :gutter="5" justify="space-between">
                    <el-link :href="file.url" :underline="false" target="_blank">
                      <span class="el-icon-document"> {{ myGetFileName(file.url) }} </span>
                    </el-link>
                    <el-button size="small" plain @click="myHandleDelete(file)" type="danger"
                      >删除</el-button
                    >
                  </el-row>
                </li>
              </transition-group>
              <el-divider></el-divider>
              <!--文件上传组件-->
              <file-upload
                :limit="5"
                :fileSize="50"
                v-model="fileList"
                ref="childData"
              ></file-upload>
              <el-button size="small" type="success" @click="submitUpload(scope.row)"
                >提交文件</el-button
              >
            </el-card>
          </template>
        </el-table-column>
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column min-width="50" align="center" label="序号" :show-overflow-tooltip="true">
          <template #default="scope">
            <span>{{ (queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="项目code " align="center" prop="projectCode" width="180">
          <template #default="scope">
            <el-tag
              v-if="scope.row.projectCode !== null && scope.row.projectCode !== ''"
              @click="handleShowDemand"
              class="cursor_point"
              >{{ scope.row.projectCode }}</el-tag
            >
          </template>
        </el-table-column>
        <el-table-column label="项目名称" align="center" prop="projectName" width="200">
          <template #default="scope">
            <a style="color: #00afff; cursor: pointer" @click="openDetails(scope.row)">{{
              scope.row.projectName
            }}</a>
          </template>
        </el-table-column>
        <el-table-column label="程序名称" align="center" prop="rpaName" />
        <el-table-column label="程序状态" align="center" prop="status" width="120">
          <template #default="scope">
            <dict-tag :options="rpa_status" :value="scope.row.status" />
          </template>
        </el-table-column>
        <el-table-column label="部门" align="center" prop="department" />
        <el-table-column label="业务" align="center" prop="business" />
        <el-table-column label="运行机器" align="center" prop="useMachine" />
        <el-table-column label="系统" align="center" prop="projectSystem" />
        <el-table-column label="处理类型" align="center" prop="dealType">
          <template #default="scope">
            <el-tag v-if="scope.row.dealType === 1" size="small" type="info">邮件处理</el-tag>
            <el-tag v-else size="small" type="info">EPM处理</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="正式运行环境标识" align="center" prop="formalFlg" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.formalFlg === 1" size="small" type="info">正式环境</el-tag>
            <el-tag v-else size="small" type="info">非正式环境</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="输出路径" align="center" prop="outputPan" show-overflow-tooltip />
        <el-table-column label="跟进事务表名称" align="center" prop="transactionDtName" />
        <el-table-column label="跟进事务表ID列名" align="center" prop="transactionIdName" />
        <el-table-column label="备注" align="center" prop="remark" />
      </el-table>
      <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </el-card>

    <!-- 添加或修改RPA机器人监控平台对话框 -->
    <el-dialog
      :title="title"
      v-model="open"
      size="30%"
      append-to-body
      :close-on-click-modal="false"
    >
      <el-form ref="form" :model="form" :rules="rules" label-width="150px">
        <el-row :gutter="10">
          <el-col :span="24">
            <el-form-item label="项目名称" prop="projectName">
              <el-input v-model="form.projectName" placeholder="请输入项目名称" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="程序名称" prop="rpaName" class="m-t-10">
              <el-input v-model="form.rpaName" placeholder="请输入程序名称" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="部门" prop="department" class="m-t-10">
              <el-input v-model="form.department" placeholder="请输入部门" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="业务" prop="business" class="m-t-10">
              <el-input v-model="form.business" placeholder="请输入业务" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="运行机器" prop="useMachine" class="m-t-10">
              <el-input v-model="form.useMachine" placeholder="请输入运行机器" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="系统" prop="projectSystem" class="m-t-10">
              <el-input v-model="form.projectSystem" placeholder="请输入系统" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="处理类型" prop="dealType" class="m-t-10">
              <el-select v-model="form.dealType" placeholder="请选择处理类型" clearable>
                <el-option
                  v-for="dict in rpa_deal_type"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="正式运行环境标识" prop="formalFlg" class="m-t-10">
              <el-select v-model="form.formalFlg" placeholder="请选择正式运行环境标识" clearable>
                <el-option
                  v-for="dict in rpa_formal_flg"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="跟进事务表名称" prop="transactionDtName" class="m-t-10">
              <el-input v-model="form.transactionDtName" placeholder="请输入DtName" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="跟进事务表ID列名" prop="transactionIdName" class="m-t-10">
              <el-input v-model="form.transactionIdName" placeholder="请输入IdName" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="输出路径" prop="outputPan" class="m-t-10">
              <el-input v-model="form.outputPan" type="textarea" placeholder="请输入输出路径" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注" prop="remark" class="m-t-10">
              <el-input v-model="form.remark" type="textarea" placeholder="请输入备注" />
            </el-form-item>
          </el-col>
        </el-row>
        <!--
            <el-divider content-position="center">项目运行记录信息</el-divider>
            <el-row :gutter="10" class="mb8">
              <el-col :span="1.5">
                <el-button type="primary" icon="plus" size="small" @click="handleAddProjectRecord">添加</el-button>
              </el-col>
              <el-col :span="1.5">
                <el-button type="danger" icon="delete" size="small" @click="handleDeleteProjectRecord">删除
                </el-button>
              </el-col>
            </el-row>
            <el-table v-if="isDetail"
                      :data="projectRecordList"
                      height="300"
                      border
                      style="line-height:20px;"
                      :row-class-name="rowProjectRecordIndex" @selection-change="handleProjectRecordSelectionChange"
                      ref="projectRecord">
              <el-table-column type="selection" width="50" align="center"/>
              <el-table-column label="序号" align="center" prop="index" width="70"/>
              <el-table-column label="项目名称" align="center" prop="projectName" width="120">
                <template #default="scope">
                  <el-input v-model="scope.row.projectName" placeholder="名称"/>
                </template>
              </el-table-column>
              <el-table-column label="运行机器" align="center" prop="runMachine"  width="120">
                <template #default="scope">
                  <el-input v-model="scope.row.runMachine" placeholder="请输入机器"/>
                </template>
              </el-table-column>
              <el-table-column label="开始时间" align="center" prop="startTime" width="150">
                <template #default="scope">
                  <el-date-picker clearable v-model="scope.row.startTime" type="date" value-format="yyyy-MM-dd"
                                  placeholder="开始时间" style="width:120px"/>
                </template>
              </el-table-column>
              <el-table-column label="结束时间" align="center" prop="endTime" width="150">
                <template #default="scope">
                  <el-date-picker clearable v-model="scope.row.endTime" type="date" value-format="yyyy-MM-dd"
                                  placeholder="结束时间" style="width:120px"/>
                </template>
              </el-table-column>
            </el-table>-->
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <!--详细数据界面-->
    <el-drawer title="项目详细信息" v-model="showDetail" size="50%" append-to-body>
      <el-card class="detail-card">
        <el-form ref="form" :model="form" :rules="rules" label-width="150px">
          <el-row :gutter="10">
            <el-col :span="11">
              <el-form-item label="项目名称" prop="projectName">
                <div>{{ form.projectName }}</div>
              </el-form-item>
            </el-col>
            <el-col :span="11">
              <el-form-item label="程序名称" prop="rpaName">
                <div>{{ form.rpaName }}</div>
              </el-form-item>
            </el-col>
            <el-col :span="11">
              <el-form-item label="部门" prop="department">
                <div>{{ form.department }}</div>
              </el-form-item>
            </el-col>
            <el-col :span="11">
              <el-form-item label="业务" prop="business">
                <div>{{ form.business }}</div>
              </el-form-item>
            </el-col>
            <el-col :span="11">
              <el-form-item label="运行机器" prop="useMachine">
                <div>{{ form.useMachine }}</div>
              </el-form-item>
            </el-col>
            <el-col :span="11">
              <el-form-item label="系统" prop="projectSystem">
                <div>{{ form.projectSystem }}</div>
              </el-form-item>
            </el-col>
            <el-col :span="11">
              <el-form-item label="处理类型" prop="dealType">
                <div>{{ selectDictLabel(rpa_deal_type, form.dealType) }}</div>
              </el-form-item>
            </el-col>
            <el-col :span="11">
              <el-form-item label="正式运行环境标识" prop="formalFlg">
                <div>{{ selectDictLabel(rpa_formal_flg, form.formalFlg) }}</div>
              </el-form-item>
            </el-col>
            <el-col :span="11">
              <el-form-item label="输出路径" prop="outputPan">
                <div>{{ form.outputPan }}</div>
              </el-form-item>
            </el-col>
            <el-col :span="11">
              <el-form-item label="跟进事务表名称" prop="transactionDtName">
                <div>{{ form.transactionDtName }}</div>
              </el-form-item>
            </el-col>
            <el-col :span="11">
              <el-form-item label="跟进事务表ID列名" prop="transactionIdName">
                <div>{{ form.transactionIdName }}</div>
              </el-form-item>
            </el-col>
            <el-col :span="11">
              <el-form-item label="备注" prop="remark">
                <div>{{ form.remark }}</div>
              </el-form-item>
            </el-col>
          </el-row>
          <el-divider content-position="center">项目运行记录信息</el-divider>
          <el-table
            :data="projectRecordList"
            height="400"
            border
            stripe
            style="line-height: 20px"
            :row-class-name="rowProjectRecordIndex"
            @selection-change="handleProjectRecordSelectionChange"
            ref="projectRecord"
          >
            <el-table-column label="序号" align="center" prop="index" width="50" />
            <el-table-column label="项目名称" prop="projectName" />
            <el-table-column label="运行机器" prop="runMachine" />
            <el-table-column label="开始时间" prop="startTime" sortable />
            <el-table-column label="结束时间" prop="endTime" sortable />
          </el-table>
        </el-form>
        <template #footer>
          <div class="dialog-footer">
            <el-button type="primary" @click="submitForm">确 定</el-button>
            <el-button @click="cancel">取 消</el-button>
          </div>
        </template>
      </el-card>
    </el-drawer>

    <el-dialog title="关联需求项" v-model="showDemand" append-to-body draggable>
      <demand></demand>
    </el-dialog>
  </div>
</template>

<script>
import {
  listRpaMonitor,
  getRpaMonitor,
  delRpaMonitor,
  addRpaMonitor,
  updateRpaMonitor,
  runRpa,
  uploadDoc,
  removeDoc
} from '@/api/RpaMonitor/RpaMonitor'
import { Message } from '@element-plus/icons-vue'
import demand from '@/views/RpaMonitor/demand/index.vue'
import MyFileUpload from '@/components/FileUpload/index'

export default {
  name: 'RpaMonitor',
  components: { MyFileUpload },
  dicts: ['rpa_deal_type', 'rpa_formal_flg', 'rpa_status'],
  data() {
    return {
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 子表选中数据
      checkedProjectRecord: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // RPA机器人监控平台表格数据
      RpaMonitorList: [],
      // 项目运行记录表格数据
      projectRecordList: [],
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        projectName: null,
        rpaName: null,
        department: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        formalFlg: [{ required: true, message: '正式运行环境标识不能为空', trigger: 'blur' }],
        delFlg: [{ required: true, message: '删除标志不能为空', trigger: 'blur' }]
      },
      // 展示详细数据
      showDetail: false,

      // 上传的文件
      fileList: [],
      imgUrl: null,
      modelValue: '',
      isDetail: false,
      showDemand: false
    }
  },
  created() {
    this.getList()
  },
  methods: {
    /** 查询RPA机器人监控平台列表 */
    getList() {
      this.loading = true
      listRpaMonitor(this.queryParams).then((response) => {
        this.RpaMonitorList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    // 取消按钮
    cancel() {
      this.open = false
      this.showDetail = false
      this.reset()
    },
    // 表单重置
    reset() {
      this.form = {
        projectId: null,
        projectName: null,
        rpaName: null,
        department: null,
        business: null,
        useMachine: null,
        projectSystem: null,
        dealType: null,
        formalFlg: null,
        outputPan: null,
        transactionDtName: null,
        transactionIdName: null,
        recordName: null,
        remark: null,
        delFlg: null,
        createPerson: null,
        updatePerson: null,
        createTime: null,
        updateTime: null
      }
      this.projectRecordList = []
      this.resetForm('form')
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm('queryForm')
      this.handleQuery()
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map((item) => item.projectId)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '添加RPA机器人监控平台'
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const projectId = row.projectId || this.ids
      getRpaMonitor(projectId).then((response) => {
        this.form = response.data
        this.projectRecordList = response.data.projectRecordList
        this.open = true
        this.title = '修改RPA机器人监控平台'
      })
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs.form.validate((valid) => {
        if (valid) {
          this.form.projectRecordList = this.projectRecordList
          if (this.form.projectId != null) {
            updateRpaMonitor(this.form).then((response) => {
              this.$modal.msgSuccess('修改成功')
              this.open = false
              this.getList()
            })
          } else {
            addRpaMonitor(this.form).then((response) => {
              this.$modal.msgSuccess('新增成功')
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const projectIds = row.projectId || this.ids
      this.$modal
        .confirm(`是否确认删除RPA机器人监控平台编号为"${projectIds}"的数据项？`)
        .then(function () {
          return delRpaMonitor(projectIds)
        })
        .then(() => {
          this.getList()
          this.$modal.msgSuccess('删除成功')
        })
        .catch(() => {})
    },
    /** 项目运行记录序号 */
    rowProjectRecordIndex({ row, rowIndex }) {
      row.index = rowIndex + 1
    },
    /** 项目运行记录添加按钮操作 */
    handleAddProjectRecord() {
      const obj = {}
      obj.projectName = ''
      obj.runMachine = ''
      obj.startTime = ''
      obj.endTime = ''
      obj.delFlg = ''
      obj.createPerson = ''
      obj.updatePerson = ''
      this.projectRecordList.push(obj)
    },
    /** 项目运行记录删除按钮操作 */
    handleDeleteProjectRecord() {
      if (this.checkedProjectRecord.length == 0) {
        this.$modal.msgError('请先选择要删除的项目运行记录数据')
      } else {
        const { projectRecordList } = this
        const { checkedProjectRecord } = this
        this.projectRecordList = projectRecordList.filter(function (item) {
          return checkedProjectRecord.indexOf(item.index) == -1
        })
      }
    },
    /** 复选框选中数据 */
    handleProjectRecordSelectionChange(selection) {
      this.checkedProjectRecord = selection.map((item) => item.index)
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download(
        'system/RpaMonitor/export',
        {
          ...this.queryParams
        },
        `RpaMonitor_${new Date().getTime()}.xlsx`
      )
    },
    /* 展示详细数据 */
    openDetails(row) {
      this.reset()
      const projectId = row.projectId || this.ids
      getRpaMonitor(projectId).then((response) => {
        this.form = response.data
        this.projectRecordList = response.data.projectRecordList
        this.showDetail = true
      })
    },
    /* 运行rpa */
    handleRunRpa(row) {
      const projectId = row.projectId || this.ids
      // console.log("projectId: "+projectId);
      runRpa(projectId).then((response) => {
        Message({ message: response.msg, type: 'success', duration: 3 * 1000 })
        // Message({ message: 'RPA机器人，启动！', type: 'success', duration: 3 * 1000 });
      })
    },
    /* 设置RPA运行状态 */
    setRunStatus(rpa) {},

    uploadFile(file) {
      this.imgUrl = file.raw // 拿到文件的信息
    },

    /**
     * 提交doc文件上传
     * @param row
     */
    submitUpload(row) {
      // console.log(this.$refs["childData"])
      // this.fileList = ;
      const dataList = []
      if (this.fileList.length > 0) {
        this.fileList.forEach((item) => {
          const { url } = item
          const projectId = row.projectId || this.ids
          dataList.push({
            id: projectId,
            url
          })
        })

        uploadDoc(dataList).then((response) => {
          if (response.code === 200) {
            this.$modal.notifySuccess(response.msg)
          } else {
            this.$modal.notifyError(response.msg)
          }
          this.getList()
          this.fileList = []
        })
      } else {
        this.$modal.notifyWarning('请先上传文件或上传文件后等待几秒')
      }
    },

    // 获取文件名称
    myGetFileName(name) {
      if (name !== null && name !== undefined) {
        if (name.lastIndexOf('/') > -1) {
          return name.slice(name.lastIndexOf('/') + 1)
        }
        return ''
      }
    },

    // 删除RPA对应的文档
    myHandleDelete(file) {
      this.$modal
        .confirm('确定删除该条记录吗?')
        .then(() => {
          return removeDoc(file.id)
        })
        .then((response) => {
          this.$modal.msgSuccess('删除成功')
          this.getList()
        })
        .catch(() => {})
    },
    test() {
      // console.log(this.fileList)
    },
    // 展示关联需求信息
    handleShowDemand(code) {
      this.showDemand = true
    }
  }
}
</script>

<script setup>
const { proxy } = getCurrentInstance()
const { rpa_deal_type, rpa_formal_flg, rpa_status } = proxy.useDict(
  'rpa_deal_type',
  'rpa_formal_flg',
  'rpa_status'
)
</script>

<style lang="scss" scoped>
.el-form-item {
  margin-bottom: 0px;
}
.title {
  font-weight: bold;
  font-size: 15px;
}
.el-icon-document {
  margin-left: 10px;
}
.cursor_point {
  cursor: pointer;
}
.common-card {
  margin-bottom: 20px;
  border: 0px;
  border-radius: 10px;
  padding: 10px;
}
.m-t-50 {
  margin-top: 20px;
}
.m-t-10 {
  margin-top: 10px;
}
.document-card {
  margin: 0px 5px 0px 5px;
  width: 1000px;
}
.detail-card {
  padding: 10px 0px 20px 0px;
  margin: 0 20px 10px 20px;
}
</style>
