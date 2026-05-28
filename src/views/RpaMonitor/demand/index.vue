<template>
  <div class="app-container">
    <el-card v-show="showSearch" shadow="never" class="common-card">
      <el-form
        :model="queryParams"
        ref="queryRef"
        :inline="true"
        v-show="showSearch"
        label-width="100px"
      >
        <el-form-item label="需求来源" prop="demandSource">
          <el-select
            v-model="queryParams.demandSource"
            placeholder="请选择需求来源"
            clearable
            class="w-140"
          >
            <el-option
              v-for="dict in rpa_source"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="业务分类" prop="demandType">
          <el-select
            v-model="queryParams.demandType"
            placeholder="请选择业务分类"
            clearable
            class="w-140"
          >
            <el-option
              v-for="dict in rpa_vc"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="关键字" prop="demandKeyword">
          <el-input
            v-model="queryParams.demandKeyword"
            placeholder="请输入关键字"
            clearable
            @keyup.enter="handleQuery"
            class="w-140"
          />
        </el-form-item>
        <el-form-item label="需求描述" prop="demandDesc" class="m-t-5">
          <el-input
            v-model="queryParams.demandDesc"
            placeholder="请输入描述"
            clearable
            @keyup.enter="handleQuery"
            class="w-140"
          />
        </el-form-item>
        <el-form-item label="业务部门" prop="department" class="m-t-5">
          <el-select
            v-model="queryParams.department"
            placeholder="请选择业务部门"
            clearable
            class="w-140"
          >
            <el-option
              v-for="dict in rpa_dept"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="请求人" prop="requestor" class="m-t-5">
          <el-input
            v-model="queryParams.requestor"
            placeholder="请输入请求人"
            clearable
            @keyup.enter="handleQuery"
            class="w-140"
          />
        </el-form-item>

        <el-form-item label="需求状态 " prop="demandFlg" class="m-t-5">
          <el-select
            v-model="queryParams.demandFlg"
            placeholder="请选择需求状态 "
            clearable
            class="w-140"
          >
            <el-option
              v-for="dict in rpa_demand"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="开发对接" prop="developName" class="m-t-5">
          <el-input
            v-model="queryParams.developName"
            placeholder="请输入开发对接"
            clearable
            @keyup.enter="handleQuery"
            class="w-140"
          />
        </el-form-item>
        <el-form-item label="优先级" prop="level" class="m-t-5">
          <el-select v-model="queryParams.level" placeholder="请选择优先级" clearable class="w-140">
            <el-option
              v-for="dict in rpa_level"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="项目类型" prop="projectType" class="m-t-5">
          <el-select
            v-model="queryParams.projectType"
            placeholder="请选择项目类型"
            clearable
            class="w-140"
          >
            <el-option
              v-for="dict in rpa_event"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="需求提出时间" prop="demandTime" class="m-t-5">
          <el-date-picker
            clearable
            v-model="queryParams.demandTime"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="请选择提出时间"
            class="w-140"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="期望上线时间" prop="expectTime" class="m-t-5">
          <el-date-picker
            clearable
            v-model="queryParams.expectTime"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="请选择上线时间"
            class="w-140"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="计划开始时间" prop="planStart" class="m-t-5">
          <el-date-picker
            clearable
            v-model="queryParams.planStart"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="请选择开始时间"
            class="w-140"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="计划结束时间" prop="planEnd" class="m-t-5">
          <el-date-picker
            clearable
            v-model="queryParams.planEnd"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="请选择结束时间"
            class="w-140"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="实际结束时间" prop="actualEnd" class="m-t-5">
          <el-date-picker
            clearable
            v-model="queryParams.actualEnd"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="请选择结束时间"
            class="w-140"
          >
          </el-date-picker>
        </el-form-item>
        <el-row type="flex" justify="end">
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
            <el-button icon="Refresh" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-row>
      </el-form>
    </el-card>

    <el-card shadow="never" class="common-card">
      <el-row :gutter="10" class="mb8">
        <el-col :span="1.5">
          <el-button
            type="primary"
            plain
            icon="Plus"
            @click="handleAdd"
            v-hasPermi="['system:demand:add']"
            >新增</el-button
          >
        </el-col>
        <el-col :span="1.5">
          <el-button
            type="success"
            plain
            icon="Edit"
            :disabled="single"
            @click="handleUpdate"
            v-hasPermi="['system:demand:edit']"
            >修改</el-button
          >
        </el-col>
        <el-col :span="1.5">
          <el-button
            type="danger"
            plain
            icon="Delete"
            :disabled="multiple"
            @click="handleDelete"
            v-hasPermi="['system:demand:remove']"
            >删除</el-button
          >
        </el-col>
        <el-col :span="1.5">
          <el-button
            type="warning"
            plain
            icon="Download"
            @click="handleExport"
            v-hasPermi="['system:demand:export']"
            >导出</el-button
          >
        </el-col>
        <el-col :span="1.5">
          <el-button
            type="info"
            plain
            icon="Upload"
            @click="handleImport"
            v-hasPermi="['system:demand:import']"
            >导入</el-button
          >
        </el-col>
        <el-col :span="1.5">
          <el-button color="#626aef" plain icon="Filter" :disabled="multiple" @click="genProject"
            >生成项目</el-button
          >
        </el-col>

        <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
      </el-row>
      <el-table v-loading="loading" :data="demandList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column min-width="60" align="center" label="序号" :show-overflow-tooltip="true">
          <template #default="scope">
            <span>{{ (queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="项目code " align="center" prop="projectCode" width="180">
          <template #default="scope">
            <el-tag v-if="scope.row.projectCode !== null && scope.row.projectCode !== ''">{{
              scope.row.projectCode
            }}</el-tag>
            <el-tag v-else type="warning">暂未关联项目！</el-tag>
          </template>
        </el-table-column>
        <!-- <el-table-column label="项目信息ID" align="center" prop="id" width="100"/> -->
        <el-table-column label="需求来源" align="center" prop="demandSource">
          <template #default="scope">
            <dict-tag :options="rpa_source" :value="scope.row.demandSource" />
          </template>
        </el-table-column>
        <el-table-column label="关键字" align="center" prop="demandKeyword" width="130" />
        <el-table-column label="业务分类" align="center" prop="demandType" width="100">
          <template #default="scope">
            <dict-tag :options="rpa_vc" :value="scope.row.demandType" />
          </template>
        </el-table-column>
        <el-table-column label="需求概要" align="center" prop="demandName" width="200">
          <template #default="scope">
            <a style="color: #00afff; cursor: pointer" @click="clickRow(scope.row)">{{
              scope.row.demandName
            }}</a>
          </template>
        </el-table-column>
        <el-table-column
          label="需求描述"
          align="center"
          prop="demandDesc"
          show-overflow-tooltip
          width="200"
        />
        <el-table-column label="请求人" align="center" prop="requestor" />
        <el-table-column label="业务部门" align="center" prop="department" width="120">
          <template #default="scope">
            <dict-tag :options="rpa_dept" :value="scope.row.department" />
          </template>
        </el-table-column>
        <el-table-column label="目的" align="center" prop="demandObjective" />
        <el-table-column label="范围" align="center" prop="demandScope" />
        <el-table-column
          label="需求备注"
          align="center"
          prop="demandRemark"
          show-overflow-tooltip
          width="200"
        />
        <el-table-column label="需求提出时间" align="center" prop="demandTime" sortable width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.demandTime, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="期望上线时间" align="center" prop="expectTime" sortable width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.expectTime, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column
          label="解决方案"
          align="center"
          prop="output"
          show-overflow-tooltip
          width="200"
        />
        <el-table-column
          label="需求文档地址"
          align="center"
          prop="fileUrl"
          show-overflow-tooltip
          width="180"
        />
        <el-table-column label="需求状态 " align="center" prop="demandFlg">
          <template #default="scope">
            <dict-tag :options="rpa_demand" :value="scope.row.demandFlg" />
          </template>
        </el-table-column>
        <el-table-column label="收益人天" align="center" sortable prop="incomeDays" width="110" />
        <el-table-column
          label="输出路径"
          align="center"
          prop="outputPan"
          show-overflow-tooltip
          width="150"
        />
        <el-table-column label="开发人天" align="center" sortable prop="developDays" width="105" />
        <el-table-column label="开发对接" align="center" prop="developName" />
        <el-table-column label="优先级" align="center" sortable prop="level" width="100">
          <template #default="scope">
            <dict-tag :options="rpa_level" :value="scope.row.level" />
          </template>
        </el-table-column>
        <el-table-column label="项目类型" align="center" prop="projectType">
          <template #default="scope">
            <dict-tag :options="rpa_event" :value="scope.row.projectType" />
          </template>
        </el-table-column>
        <el-table-column label="计划开始时间" align="center" sortable prop="planStart" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.planStart, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="计划结束时间" align="center" sortable prop="planEnd" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.planEnd, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="实际结束时间" align="center" sortable prop="actualEnd" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.actualEnd, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="项目备注" align="center" prop="projectRemark" width="200" />
      </el-table>

      <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </el-card>
    <!-- 用户导入对话框 -->
    <el-dialog :title="upload.title" v-model="upload.open" width="400px" append-to-body>
      <el-upload
        ref="uploadRef"
        :limit="1"
        accept=".xlsx, .xls"
        :headers="upload.headers"
        :action="upload.url + '?updateSupport=' + upload.updateSupport"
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
            <div class="el-upload__tip">
              <el-checkbox v-model="upload.updateSupport" />是否更新已经存在的用户数据
            </div>
            <span>仅允许导入xls、xlsx格式文件。</span>
            <el-link
              type="primary"
              :underline="false"
              style="font-size: 12px; vertical-align: baseline"
              @click="importTemplate"
              >下载模板</el-link
            >
          </div>
        </template>
      </el-upload>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitFileForm">确 定</el-button>
          <el-button @click="upload.open = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 添加或修改rpa业务需求平台对话框 -->
    <el-dialog
      :title="title"
      v-model="open"
      width="1000px"
      append-to-body
      :close-on-click-modal="false"
    >
      <el-form ref="demandRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="5">
          <el-col :span="8">
            <el-form-item label="需求来源" prop="demandSource">
              <el-select v-model="form.demandSource" placeholder="请选择需求来源" clearable>
                <el-option
                  v-for="dict in rpa_source"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="关键字" prop="demandKeyword" >
              <el-input v-model="form.demandKeyword" placeholder="请输入关键字" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="业务分类" prop="demandType" >
              <el-select v-model="form.demandType" placeholder="请选择业务分类" clearable>
                <el-option
                  v-for="dict in rpa_vc"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="请求人" prop="requestor" class="m-l-20 m-t-5">
              <el-input v-model="form.requestor" placeholder="请输入请求人" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="业务部门" prop="department" class="m-t-5">
              <el-select v-model="form.department" placeholder="请选择业务部门" clearable>
                <el-option
                  v-for="dict in rpa_dept"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="目的" prop="demandObjective" class="m-l-20 m-t-5">
              <el-input v-model="form.demandObjective" placeholder="请输入目的" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="范围" prop="demandScope" class="m-t-5">
              <el-input v-model="form.demandScope" placeholder="请输入范围" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="需求状态 " prop="demandFlg" class="m-l-20 m-t-5">
              <el-select v-model="form.demandFlg" placeholder="请选择需求状态 " clearable>
                <el-option
                  v-for="dict in rpa_demand"
                  :key="dict.value"
                  :label="dict.label"
                  :value="parseInt(dict.value)"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="需求提出时间" prop="demandTime" class="m-t-5">
              <el-date-picker
                clearable
                v-model="form.demandTime"
                type="date"
                value-format="YYYY-MM-DD"
                style="width: 200px;"
                placeholder="请选择需求提出时间"
              >
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="期望上线时间" prop="expectTime" class="m-t-5">
              <el-date-picker
                clearable
                v-model="form.expectTime"
                type="date"
                style="width: 200px;"
                value-format="YYYY-MM-DD"
                placeholder="请选择期望上线时间"
              >
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="收益人天" prop="incomeDays" class="m-t-5">
              <el-input v-model="form.incomeDays" placeholder="请输入收益人天" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="输出路径" prop="outputPan" class="m-t-5">
              <el-input v-model="form.outputPan" placeholder="请输入输出路径" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="开发人天" prop="developDays" class="m-t-5">
              <el-input v-model="form.developDays" placeholder="请输入开发人天" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="开发对接" prop="developName" class="m-t-5">
              <el-input v-model="form.developName" placeholder="请输入开发对接" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="优先级" prop="level" class="m-t-5">
              <el-select v-model="form.level" placeholder="请选择优先级" clearable>
                <el-option
                  v-for="dict in rpa_level"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="项目类型" prop="projectType" class="m-t-5">
              <el-select v-model="form.projectType" placeholder="请选择项目类型" clearable>
                <el-option
                  v-for="dict in rpa_event"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="计划开始时间" prop="planStart" class="m-t-5">
              <el-date-picker
                clearable
                v-model="form.planStart"
                type="date"
                value-format="YYYY-MM-DD"
                style="width: 200px;"
                placeholder="请选择计划开始时间"
              >
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="计划结束时间" prop="planEnd" class="m-t-5">
              <el-date-picker
                clearable
                v-model="form.planEnd"
                type="date"
                style="width: 200px;"
                value-format="YYYY-MM-DD"
                placeholder="请选择计划结束时间"
              >
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="实际结束时间" prop="actualEnd" class="m-t-5">
              <el-date-picker
                clearable
                v-model="form.actualEnd"
                type="date"
                style="width: 200px;"
                value-format="YYYY-MM-DD"
                placeholder="请选择实际结束时间"
              >
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="项目code " prop="projectCode" class="m-t-5">
              <el-input v-model="form.projectCode" placeholder="请输入项目code " />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-form-item label="需求概要" prop="demandName" class="m-t-5">
            <el-input
              v-model="form.demandName"
              :rows="2"
              type="textarea"
              placeholder="请输入需求概要"
              class="w-420"
            />
          </el-form-item>
          <el-form-item label="需求描述" prop="demandDesc" class="m-t-5">
            <el-input
              v-model="form.demandDesc"
              :rows="3"
              type="textarea"
              placeholder="请输入需求描述"
              class="w-420"
            />
          </el-form-item>
        </el-row>
        <el-row>
          <el-form-item label="解决方案" prop="output" class="m-t-5">
            <el-input
              v-model="form.output"
              :rows="2"
              type="textarea"
              placeholder="请输入解决方案"
              class="w-420"
            />
          </el-form-item>
          <el-form-item label="需求备注" prop="demandRemark" class="m-t-5">
            <el-input
              v-model="form.demandRemark"
              :rows="3"
              type="textarea"
              placeholder="请输入需求备注"
              class="w-420"
            />
          </el-form-item>
        </el-row>
        <el-row>
          <el-form-item label="需求文档地址" prop="fileUrl" class="m-t-5">
            <el-input
              v-model="form.fileUrl"
              :rows="2"
              type="textarea"
              placeholder="请输入需求文档地址"
              class="w-420"
            />
          </el-form-item>
          <el-form-item label="项目备注" prop="projectRemark" class="m-t-5">
            <el-input
              v-model="form.projectRemark"
              :rows="2"
              type="textarea"
              placeholder="请输入项目备注"
              class="w-420"
            />
          </el-form-item>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <el-drawer :title="detailTitle" v-model="showDetail" size="50%">
      <el-descriptions size="small" border :column="2">
        <el-descriptions-item label="需求来源" label-class-name="my-label"
          ><dict-tag :options="rpa_source" :value="curRow.demandSource"
        /></el-descriptions-item>
        <el-descriptions-item label="关键字" label-class-name="my-label">{{
          curRow.demandKeyword
        }}</el-descriptions-item>
        <el-descriptions-item label="业务分类"
          ><dict-tag :options="rpa_vc" :value="curRow.demandType"
        /></el-descriptions-item>
        <el-descriptions-item label="需求概要">{{ curRow.demandName }}</el-descriptions-item>
        <el-descriptions-item label="需求描述">{{ curRow.demandDesc }}</el-descriptions-item>
        <el-descriptions-item label="需求备注">{{ curRow.demandRemark }}</el-descriptions-item>
        <el-descriptions-item label="请求人">{{ curRow.requestor }}</el-descriptions-item>
        <el-descriptions-item label="业务部门"
          ><dict-tag :options="rpa_dept" :value="curRow.department"
        /></el-descriptions-item>
        <el-descriptions-item label="目的">{{ curRow.demandObjective }}</el-descriptions-item>
        <el-descriptions-item label="范围">{{ curRow.demandScope }}</el-descriptions-item>
        <el-descriptions-item label="需求提出时间">{{
          parseTime(curRow.demandTime, '{y}-{m}-{d}')
        }}</el-descriptions-item>
        <el-descriptions-item label="期望上线时间">{{
          parseTime(curRow.expectTime, '{y}-{m}-{d}')
        }}</el-descriptions-item>
        <el-descriptions-item label="解决方案">{{ curRow.output }}</el-descriptions-item>
        <el-descriptions-item label="需求文档地址">{{ curRow.fileUrl }}</el-descriptions-item>
        <el-descriptions-item label="需求状态"
          ><dict-tag :options="rpa_demand" :value="curRow.demandFlg"
        /></el-descriptions-item>
        <el-descriptions-item label="收益人天">{{ curRow.incomeDays }}</el-descriptions-item>
        <el-descriptions-item label="输出路径">{{ curRow.outputPan }}</el-descriptions-item>
        <el-descriptions-item label="开发人天">{{ curRow.developDays }}</el-descriptions-item>
        <el-descriptions-item label="开发对接">{{ curRow.developName }}</el-descriptions-item>
        <el-descriptions-item label="优先级"
          ><dict-tag :options="rpa_level" :value="curRow.level"
        /></el-descriptions-item>
        <el-descriptions-item label="项目类型"
          ><dict-tag :options="rpa_event" :value="curRow.projectType"
        /></el-descriptions-item>
        <el-descriptions-item label="计划开始时间">{{
          parseTime(curRow.planStart, '{y}-{m}-{d}')
        }}</el-descriptions-item>
        <el-descriptions-item label="计划结束时间">{{
          parseTime(curRow.planEnd, '{y}-{m}-{d}')
        }}</el-descriptions-item>
        <el-descriptions-item label="实际结束时间">{{
          parseTime(curRow.actualEnd, '{y}-{m}-{d}')
        }}</el-descriptions-item>
        <el-descriptions-item label="项目code">{{ curRow.projectCode }}</el-descriptions-item>
        <el-descriptions-item label="项目备注">{{ curRow.projectRemark }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>

    <el-drawer title="需求转化为项目" v-model="showTransfer" append-to-body>
      <el-form ref="form" :model="transform" :rules="transRules" label-width="150px">
        <el-row :gutter="10">
          <el-col :span="24">
            <el-form-item label="项目名称" prop="projectName">
              <el-input v-model="transform.projectName" placeholder="请输入项目名称" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="程序名称" prop="rpaName" class="m-t-10">
              <el-input v-model="transform.rpaName" placeholder="请输入程序名称" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="部门" prop="department" class="m-t-10">
              <el-input v-model="transform.department" placeholder="请输入部门" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="业务" prop="business" class="m-t-10">
              <el-input v-model="transform.business" placeholder="请输入业务" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="运行机器" prop="useMachine" class="m-t-10">
              <el-input v-model="transform.useMachine" placeholder="请输入运行机器" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="系统" prop="projectSystem" class="m-t-10">
              <el-input v-model="transform.projectSystem" placeholder="请输入系统" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="处理类型" prop="dealType" class="m-t-10">
              <el-select v-model="transform.dealType" placeholder="请选择处理类型" clearable>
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
              <el-select
                v-model="transform.formalFlg"
                placeholder="请选择正式运行环境标识"
                clearable
              >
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
              <el-input v-model="transform.transactionDtName" placeholder="请输入DtName" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="跟进事务表ID列名" prop="transactionIdName" class="m-t-10">
              <el-input v-model="transform.transactionIdName" placeholder="请输入IdName" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="输出路径" prop="outputPan" class="m-t-10">
              <el-input
                v-model="transform.outputPan"
                type="textarea"
                placeholder="请输入输出路径"
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注" prop="remark" class="m-t-10">
              <el-input v-model="transform.remark" type="textarea" placeholder="请输入备注" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitTransForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup name="Demand">
import {
  listDemand,
  getDemand,
  delDemand,
  addDemand,
  updateDemand,
  addTrans
} from '@/api/RpaMonitor/demand'
import { getToken } from '@/utils/auth'
import { addRpaMonitor, updateRpaMonitor } from '@//api/RpaMonitor/RpaMonitor'

const { proxy } = getCurrentInstance()
const {
  rpa_vc,
  rpa_demand,
  rpa_event,
  rpa_dept,
  rpa_level,
  rpa_source,
  rpa_deal_type,
  rpa_formal_flg,
  rpa_status
} = proxy.useDict(
  'rpa_vc',
  'rpa_demand',
  'rpa_event',
  'rpa_dept',
  'rpa_level',
  'rpa_source',
  'rpa_deal_type',
  'rpa_formal_flg',
  'rpa_status'
)

const demandList = ref(props.demandList)
const open = ref(false)
const loading = ref(true)
const showSearch = ref(false)
const ids = ref([])
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref('')
const showDetail = ref(false)

const transform = ref()

const props = defineProps({
  // 子组件接收父组件传递过来的值
  demandList: Array
})
// 使用父组件传递过来的值
// const {demandList} = toRefs(props)

/** * 用户导入参数 */
const upload = reactive({
  // 是否显示弹出层（用户导入）
  open: false,
  // 弹出层标题（用户导入）
  title: '',
  // 是否禁用上传
  isUploading: false,
  // 是否更新已经存在的用户数据
  updateSupport: 0,
  // 设置上传的请求头部
  headers: { Authorization: `Bearer ${getToken()}` },
  // 上传的地址
  url: `${import.meta.env.VITE_APP_BASE_API}/system/demand/importData`
})
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    demandSource: null,
    demandKeyword: null,
    demandType: null,
    demandDesc: null,
    requestor: null,
    department: null,
    demandTime: null,
    expectTime: null,
    demandFlg: null,
    developName: null,
    level: null,
    projectType: null,
    planStart: null,
    planEnd: null,
    actualEnd: null
  },

  rules: {},
  showTransfer: {
    formalFlg: [{ required: true, message: '正式运行环境标识不能为空', trigger: 'blur' }],
    delFlg: [{ required: true, message: '删除标志不能为空', trigger: 'blur' }]
  }
})

const { queryParams, form, rules } = toRefs(data)

/** 查询rpa业务需求平台列表 */
function getList() {
  loading.value = true
  listDemand(queryParams.value).then((response) => {
    demandList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

// 取消按钮
function cancel() {
  open.value = false
  showTransfer.value = false
  reset()
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    demandSource: null,
    demandKeyword: null,
    demandType: null,
    demandName: null,
    demandDesc: null,
    requestor: null,
    department: null,
    demandObjective: null,
    demandScope: null,
    demandRemark: null,
    demandTime: null,
    expectTime: null,
    output: null,
    fileUrl: null,
    demandFlg: null,
    incomeDays: null,
    outputPan: null,
    developDays: null,
    developName: null,
    level: null,
    projectType: null,
    planStart: null,
    planEnd: null,
    actualEnd: null,
    projectCode: null,
    projectRemark: null,
    createBy: null,
    updateBy: null,
    createTime: null,
    updateTime: null,
    isDeleted: null
  }
  proxy.resetForm('demandRef')
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm('queryRef')
  handleQuery()
}

// 多选框选中数据
function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.id)
  single.value = selection.length != 1
  multiple.value = !selection.length
}

/** 新增按钮操作 */
function handleAdd() {
  reset()
  open.value = true
  title.value = '添加rpa业务需求'
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset()
  const _id = row.id || ids.value
  getDemand(_id).then((response) => {
    form.value = response.data
    open.value = true
    title.value = '修改rpa业务需求'
  })
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs.demandRef.validate((valid) => {
    if (valid) {
      if (form.value.id != null) {
        updateDemand(form.value).then((response) => {
          proxy.$modal.msgSuccess('修改成功')
          open.value = false
          getList()
        })
      } else {
        addDemand(form.value).then((response) => {
          proxy.$modal.msgSuccess('新增成功')
          open.value = false
          getList()
        })
      }
    }
  })
}

/** 删除按钮操作 */
function handleDelete(row) {
  const _ids = row.id || ids.value
  proxy.$modal
    .confirm('是否确认删除')
    .then(function () {
      return delDemand(_ids)
    })
    .then(() => {
      getList()
      proxy.$modal.msgSuccess('删除成功')
    })
    .catch(() => {})
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download(
    'system/demand/export',
    {
      ...queryParams.value
    },
    `demand_${new Date().getTime()}.xlsx`
  )
}

/** 导入按钮操作 */
function handleImport() {
  upload.title = '用户导入'
  upload.open = true
}
/** 下载模板操作 */
function importTemplate() {
  proxy.download('system/demand/importTemplate', {}, `user_template_${new Date().getTime()}.xlsx`)
}
/** 文件上传中处理 */
const handleFileUploadProgress = (event, file, fileList) => {
  upload.isUploading = true
}
/** 文件上传成功处理 */
const handleFileSuccess = (response, file, fileList) => {
  upload.open = false
  upload.isUploading = false
  proxy.$refs.uploadRef.handleRemove(file)
  proxy.$alert(
    `<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>${response.msg}</div>`,
    '导入结果',
    { dangerouslyUseHTMLString: true }
  )
  getList()
}
/** 提交上传文件 */
function submitFileForm() {
  proxy.$refs.uploadRef.submit()
}

/**
 * 单击行数据事件
 */
const curRow = ref()
const detailTitle = ref()
function clickRow(row) {
  curRow.value = row
  // proxy.$modal.alert(curRow.value);
  showDetail.value = true
  detailTitle.value = '详细信息'
}

/**
 * 需求转化为项目
 */
const showTransfer = ref(false)
const transIds = ref()
function genProject(row) {
  const _ids = row.id || ids.value // 当前选中的项目数量
  transIds.value = _ids
  transReset()
  showTransfer.value = true
}
// trans表单重置
function transReset() {
  transform.value = {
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
}
// 提交transform
function submitTransForm() {
  addTrans(transform.value, transIds.value).then((response) => {
    proxy.$modal.notifySuccess('新增成功')
    showTransfer.value = false
    getList()
  })
}

getList()
</script>

<style lang="scss" scoped>
.common-card {
  margin-bottom: 20px;
  border: 0px;
  border-radius: 10px;
  padding: 10px;
}
</style>
<style lang="scss" scoped>
:deep(.my-label) {
  width: 100px !important;
}
:deep(.my-content) {
  background: var(--el-color-danger-light-9);
}
.el-form-item--default {
  /* --font-size: 14px; */
  /* --el-form-label-font-size: var(--font-size); */
  margin-bottom: 5px;
}
.el-input,.el-select{
  width: 200px;
}
.w-140 {
  width: 140px;
}
.m-t-5 {
  margin-top: 5px;
}
.m-t-5 {
  margin-top: 10px;
}
.m-t-10 {
  margin-top: 10px;
}
.w-420 {
  width: 320px;
}
</style>
