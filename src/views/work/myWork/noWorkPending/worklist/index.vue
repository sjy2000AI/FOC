<template>
  <div class="app-container">
    <el-card v-show="showSearch" class="common-card">
      <!-- <div>
        <el-text class="mx-2" type="primary">执行人：{{ user && user.nickName ? user.nickName :'' }}</el-text>
      </div>-->
      <el-form
        :model="queryParams"
        ref="queryRef"
        :inline="true"
        v-show="showSearch"
        label-width="68px"
      >
        <el-row>
          <el-form-item
            label="执行人："
            prop="pendingId"
            style="color: blue"
          >{{ user && user.nickName ? user.nickName : '' }}</el-form-item>
        </el-row>
        <el-form-item label="待办编号" prop="pendingId">
          <el-input
            v-model="queryParams.pendingId"
            placeholder="请输入待办编号"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>

        <el-form-item label="待办来源" prop="sourceList">
          <el-select v-model="queryParams.sourceList" multiple placeholder="请选择待办来源" clearable>
            <el-option
              v-for="dict in pending_source"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="待办属性" prop="attritube">
          <el-select v-model="queryParams.attritube" placeholder="请选择待办属性" clearable>
            <el-option
              v-for="dict in pending_attritube"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="待办分类" prop="typeList">
          <el-select v-model="queryParams.typeList" multiple placeholder="请选择待办分类" clearable>
            <el-option
              v-for="dict in pending_type"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="待办状态" prop="stateList">
          <el-select v-model="queryParams.stateList" multiple placeholder="请选择待办状态" clearable>
            <el-option
              v-for="dict in pending_state"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
              @change="change"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="责任部门" prop="deptList">
          <el-tree-select
            v-model="queryParams.deptList"
            :data="deptOptions"
            :props="{ value: 'id', label: 'label', children: 'children' }"
            value-key="id"
            placeholder="请选择责任部门"
            multiple
            :check-strictly="true"
            show-checkbox
            clearable
          />
        </el-form-item>
        <el-form-item label="责任人" prop="userName">
          <el-select
            v-model="queryParams.userName"
            placeholder="请输入关键字搜索"
            filterable
            clearable
            :suffix-icon="Search"
          >
            <el-option
              v-for="item in seleuserLi"
              :key="item.userId"
              :value="item.nickName"
              :label="item.nickName"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="计划完成时间" label-width="100px" prop="planTime">
          <el-date-picker
            v-model="planTime"
            type="daterange"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            unlink-panels
            range-separator="-"
            start-placeholder="开始 "
            end-placeholder="结束 "
          ></el-date-picker>
        </el-form-item>

        <el-form-item label="待办更新时间" label-width="100px" prop="updateTime">
          <el-date-picker
            v-model="updateTime"
            type="daterange"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            unlink-panels
            range-separator="-"
            start-placeholder="开始 "
            end-placeholder="结束 "
          ></el-date-picker>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" class="common-card">
      <el-row :gutter="10" class="mb8">
        <!-- <el-col :span="1.5">
          <el-button
            type="primary"
            plain
            icon="Plus"
            @click="handleAdd"
            v-hasPermi="['work:worklist:add']"
          >新增</el-button>
        </el-col>-->
        <!-- <el-col :span="1.5">
          <el-button
            type="success"
            plain
            icon="Edit"
            @click="handleUpdate"
            v-hasPermi="['work:worklist:edit']"
          >修改</el-button>
        </el-col> -->
        <!-- <el-col :span="1.5">
          <el-button
            type="danger"
            plain
            icon="Delete"
            @click="handleDelete"
            v-hasPermi="['work:worklist:remove']"
          >删除</el-button>
        </el-col>-->
        <el-col :span="1.5">
          <el-button
            type="warning"
            plain
            icon="Download"
            @click="handleExport"
            v-hasPermi="['work:worklist:export']"
          >导出</el-button>
        </el-col>

        <!-- <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar> -->
        <el-row style="margin-left: auto">
          <!--列显隐-->
          <el-tooltip effect="dark" content="布局模板配置" placement="top">
            <span>
              <el-popover :width="160" placement="left" trigger="click">
                <div class="checkbox_overflow">
                  <template v-for="(item,index) in columnList">
                    <el-checkbox
                      size="small"
                      v-if="index !== 0"
                      :label="item.label"
                      v-model="item.visible"
                      @change="changeCol"
                      class="checkbox_item"
                    ></el-checkbox>
                  </template>
                </div>
                <el-row justify="end">
                  <el-button type="warning" size="small" @click="handleLayoutSet">配置模板</el-button>
                  <el-button type="primary" size="small" @click="_saveLayoutPersonal">保存</el-button>
                </el-row>
                <template #reference>
                  <el-button
                    class="tool-item"
                    circle
                    icon="Menu"
                    style="float: right;margin-right: 15px"
                  ></el-button>
                </template>
              </el-popover>
            </span>
          </el-tooltip>
          <el-tooltip effect="dark" :content="showSearch ? '隐藏搜索' : '显示搜索'" placement="top">
            <el-button class="tool-item" circle icon="Search" @click="showSearch = !showSearch" />
          </el-tooltip>
          <el-tooltip effect="dark" content="刷新" placement="top">
            <el-button class="tool-item" circle icon="Refresh" @click="handleQuery()" />
          </el-tooltip>
        </el-row>
      </el-row>

      <!-- <el-table v-loading="loading" :data="worklistList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="待办编号" align="center" prop="pendingId" />
      <el-table-column label="待办事项" align="center" prop="worklist" />
      <el-table-column label="待办状态" align="center" prop="state">
              <template #default="scope">
                <dict-tag :options="pending_state" :value="scope.row.state"/>
              </template>
            </el-table-column>
      <el-table-column label="完成进度" align="center" prop="schedule" />
      <el-table-column label="责任人" align="center" prop="userName" />
      <el-table-column label="执行人" align="center" prop="executor" />
      <el-table-column label="责任部门" align="center" prop="deptName" />
      <el-table-column label="计划完成时间" align="center" prop="planTime" width="180">
              <template #default="scope">
                <span>{{ parseTime(scope.row.planTime, '{y}-{m}-{d}') }}</span>
              </template>
            </el-table-column>
      <el-table-column label="待办更新时间" align="center" prop="updateTime" width="180">
              <template #default="scope">
                <span>{{ parseTime(scope.row.updateTime, '{y}-{m}-{d}') }}</span>
              </template>
            </el-table-column>
      <el-table-column label="待办创建时间" align="center" prop="createTime" width="180">
              <template #default="scope">
                <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d}') }}</span>
              </template>
            </el-table-column>
      <el-table-column label="待办来源" align="center" prop="source">
        <template #default="scope">
          <dict-tag :options="pending_source" :value="scope.row.source"/>
        </template>
      </el-table-column>
       <el-table-column label="待办分类" align="center" prop="worktype">
              <template #default="scope">
                <dict-tag :options="pending_type" :value="scope.row.worktype"/>
              </template>
            </el-table-column>
      <el-table-column label="级别" align="center" prop="worklevel">
        <template #default="scope">
          <dict-tag :options="pending_worklevel" :value="scope.row.worklevel"/>
        </template>
      </el-table-column>
        <el-table-column label="待办属性" align="center" prop="attritube">
              <template #default="scope">
                <dict-tag :options="pending_attritube" :value="scope.row.attritube"/>
              </template>
            </el-table-column>
      <el-table-column label="待办创建者" align="center" prop="createBy" :min-width="16*('待办创建者'.length+2)"  />

      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['work:worklist:edit']">修改</el-button>
        </template>
      </el-table-column>
      </el-table>-->

      <el-table
        ref="tableRef"
        :data="worklistList"
        :key="'table' + tableData.key"
        @header-dragend="handleHeaderDragend"
        v-loading="loading"
        @selection-change="handleSelectionChange"
        @sort-change="sortChange"
        border
        :header-row-style="{ color: '#000000' }"
        :row-class-name="tableRowClassName"
      >
        <template v-for="item of tableData.checkedColumnList" :key="item">
          <el-table-column
            v-if="item.prop === 'selection'"
            type="selection"
            width="55"
            align="center"
          />
          <el-table-column
            v-else-if="item.prop === 'pendingId'"
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
          >
            <template #default="scope">
              <div
                :style="colorstyle"
                @click="handleUpdate(scope.row)"
                v-html="scope.row.pendingId"
              ></div>
            </template>
          </el-table-column>
          <el-table-column
              v-else-if="item.prop === 'worklist'"
              :prop="item.prop"
              :label="item.label"
              :width="item.width"
              show-overflow-tooltip
              align="center"
          >
            <template #default="scope">
              <span>{{ descodes(scope.row.worklist)}}</span>
            </template>
          </el-table-column>
          <el-table-column
            v-else-if="item.prop === 'state'"
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
          >
            <template #default="scope">
              <dict-tag :options="pending_state" :value="scope.row.state" />
            </template>
          </el-table-column>
          <el-table-column
            v-else-if="item.prop === 'source'"
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
          >
            <template #default="scope">
              <dict-tag :options="pending_source" :value="scope.row.source" />
            </template>
          </el-table-column>
          <el-table-column
            v-else-if="item.prop === 'worktype'"
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
          >
            <template #default="scope">
              <dict-tag :options="pending_type" :value="scope.row.worktype" />
            </template>
          </el-table-column>
          <el-table-column
            v-else-if="item.prop === 'worklevel'"
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
          >
            <template #default="scope">
              <dict-tag :options="pending_worklevel" :value="scope.row.worklevel" />
            </template>
          </el-table-column>
          <el-table-column
            v-else-if="item.prop === 'attritube'"
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
          >
            <template #default="scope">
              <dict-tag :options="pending_attritube" :value="scope.row.attritube" />
            </template>
          </el-table-column>
          <el-table-column
            v-else-if="item.prop === 'updateTime'"
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
            sortable="custom"
          >
            <template #default="scope">
              <span>{{ parseTime(scope.row.updateTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column
            v-else-if="item.prop === 'createTime'"
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
            sortable="custom"
          >
            <template #default="scope">
              <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d}') }}</span>
            </template>
          </el-table-column>
          <el-table-column
            v-else-if="item.prop === 'planTime'"
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
            sortable="custom"
          >
            <template #default="scope">
              <span>{{ parseTime(scope.row.planTime, '{y}-{m}-{d}') }}</span>
            </template>
          </el-table-column>
          <el-table-column
            v-else-if="item.prop === 'schedule'"
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
            sortable="custom"
          >
            <template #default="scope">
              <el-progress
                type="line"
                :percentage="parseInt(scope.row.schedule)"
                color="#33CCFF"
                :text-inside="false"
                :stroke-width="12"
              />
            </template>
          </el-table-column>
          <el-table-column
            v-else
            show-overflow-tooltip
            :prop="item.prop"
            :label="item.label"
            :width="item.width"
            align="center"
          ></el-table-column>
        </template>
      </el-table>

      <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </el-card>

    <!-- 添加或修改我的待办对话框 -->
    <el-drawer v-model="open" size="800px" append-to-body :show-close="false" :close-on-click-modal="false">
        <template #header="{ close, titleId, titleClass }">
            <div style="width: 100%;text-align: right">
                <el-icon class="el-icon-left" @click="handleClose" style="z-index: 9999999;cursor: pointer;font-size: 25px"><CircleCloseFilled /></el-icon>
            </div>
        </template>
      <el-form
        ref="worklistRef"
        :label-width="110"
        :label-position="right"
        :model="form"
        :rules="rules"
      >
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button type="primary" icon="Connection" @click="handlefile">附件</el-button>
            <!-- <el-upload
              ref="uploadRef"
              class="upload-file"
              multiple
              action="/dev-api/file/aws-s3/upload"
              :on-success="handleSuccess"
              :on-change="fileBeforUploadFn"
              :headers="headers"
              :file-list="fileList"
            >
            <el-button type="primary" icon="Upload">上传附件</el-button>
            </el-upload>
            <el-button type="success" icon="Download" @click="handleDownload" >查看附件</el-button>-->
            <el-button type="warning" icon="Star" @click="handleRate">待办评分</el-button>
            <!-- <el-switch
            v-model="form.status"
            size="large"
            active-text="打开本条待办"
            inactive-text="关闭本条待办"
            active-value="0"
            inactive-value="1"
            style="margin-left:250px;"
            />-->
          </el-col>
        </el-row>
        <el-divider content-position="center">修改我的待办 {{ form.pendingId }}</el-divider>
        <el-row>
          <el-form-item label="待办来源" prop="source" style="margin-left:20px;">
            <el-select v-model="form.source" placeholder="请选择待办来源">
              <el-option
                v-for="dict in pending_source"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              ></el-option>
            </el-select>
          </el-form-item>

          <el-form-item label="待办分类" prop="worktype" style="margin-left:20px;">
            <el-select v-model="form.worktype" placeholder="请选择待办分类">
              <el-option
                v-for="dict in pending_type"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              ></el-option>
            </el-select>
          </el-form-item>
        </el-row>

        <el-row>
          <el-form-item label="待办级别" prop="worklevel" style="margin-left:20px;">
            <el-select v-model="form.worklevel" placeholder="请选择待办级别">
              <el-option
                v-for="dict in pending_worklevel"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              ></el-option>
            </el-select>
          </el-form-item>

          <el-form-item label="待办属性" prop="attritube" style="margin-left:20px;">
            <el-select v-model="form.attritube" placeholder="请选择待办属性">
              <el-option
                v-for="dict in pending_attritube"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              ></el-option>
            </el-select>
          </el-form-item>
        </el-row>

        <el-row>
          <el-form-item label="发起人" prop="createBy" style="margin-left:20px;">
            <el-input v-model="form.createBy" disabled />
          </el-form-item>
          <el-form-item label="需求人" prop="demander" style="margin-left:20px;">
            <el-input
                v-model="form.demander"
                placeholder="请输入需求人"
              />
          </el-form-item>
        </el-row>

        <el-row>
          <el-form-item label="责任人" prop="userName" style="margin-left:20px;">
            <el-select
              v-model="form.userName"
              placeholder="请输入关键字搜索"
              filterable
              clearable
              :suffix-icon="Search"
            >
              <el-option
                v-for="item in seleuserLi"
                :key="item.userId"
                :value="item.nickName"
                :label="item.nickName"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="责任部门" prop="deptId" style="margin-left:20px;">
            <el-tree-select
              v-model="form.deptId"
              :data="deptOptions"
              :props="{ value: 'id', label: 'label', children: 'children' }"
              value-key="id"
              placeholder="请选择责任部门"
              check-strictly
            />
          </el-form-item>
        </el-row>

        <el-row>
          <el-form-item label="执行人" prop="executor" style="margin-left:20px;">
            <el-select
              v-model="form.executor"
              placeholder="请输入关键字搜索"
              filterable
              clearable
              :suffix-icon="Search"
            >
              <el-option
                v-for="item in seleuserLi"
                :key="item.userId"
                :value="item.nickName"
                :label="item.nickName"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="待办工时" prop="workHour" style="margin-left:20px;">
            <el-input v-model="form.workHour" placeholder="请输入工时" />
          </el-form-item>
        </el-row>

        <el-row>
          <el-form-item label="计划开始时间" prop="happenTime" style="margin-left:20px;">
            <el-date-picker
              clearable
              v-model="form.happenTime"
              type="date"
              value-format="YYYY-MM-DD"
              placeholder="计划开始时间"
            ></el-date-picker>
          </el-form-item>

          <el-form-item label="计划完成时间" prop="planTime" style="margin-left:20px;">
            <el-date-picker
              clearable
              v-model="form.planTime"
              type="date"
              value-format="YYYY-MM-DD"
              placeholder="请选择计划完成时间"
            ></el-date-picker>
          </el-form-item>
        </el-row>

        <el-row>
          <el-form-item label="待办事项" prop="worklist" style="margin-left:20px;">
            <el-input
              v-model="form.worklist"
              autosize
              type="textarea"
              placeholder="请输入待办事项"
              disabled
              style="width:570px"
            />
          </el-form-item>
        </el-row>
        <el-row>
          <el-form-item label="待办内容" prop="worklistDesc" style="margin-left:20px;">
            <el-input
              v-model="form.worklistDesc"
              autosize
              type="textarea"
              placeholder="请输入待办内容"
              style="width:570px"
            />
          </el-form-item>
        </el-row>
        <el-row>
          <el-form-item label="策略及方案" prop="strategy" style="margin-left:20px;">
            <el-input
              v-model="form.strategy"
              autosize
              type="textarea"
              placeholder="请输入策略及方案"
              style="width:570px"
            />
          </el-form-item>
        </el-row>

        <el-divider content-position="center">推进进度记录</el-divider>
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button type="primary" icon="Plus" @click="handleAddPendingPlan">添加</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" icon="Delete" @click="handleDeletePendingPlan">删除</el-button>
          </el-col>
        </el-row>

        <el-table
          :data="pendingPlanList"
          :row-class-name="rowPendingPlanIndex"
          @selection-change="handlePendingPlanSelectionChange"
          ref="pendingPlan"
        >
          <el-table-column type="selection" width="50" align="center" />
          <el-table-column label="序号" align="center" prop="index" width="70" />
          <el-table-column label="推进进度" align="center" prop="worklistAdvance" width="450">
            <template #default="scope">
              <el-input
                v-model="scope.row.worklistAdvance"
                autosize
                type="textarea"
                placeholder="请输入推进进度"
              />
            </template>
          </el-table-column>
          <el-table-column label="填写时间" align="center" prop="filldate">
            <template #default="scope">
              <el-date-picker
                clearable
                v-model="scope.row.filldate"
                type="date"
                value-format="YYYY-MM-DD"
                placeholder="请填写时间"
                style="width: 130px"
              ></el-date-picker>
            </template>
          </el-table-column>
        </el-table>
        <el-divider content-position="center"></el-divider>

        <el-row>
           <el-form-item label="待办状态" prop="state" style="margin-left:20px;">
          <el-select @change="change" v-model="form.state" placeholder="请选择待办状态">
            <el-option
              v-for="dict in pending_state"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="完成进度" prop="schedule" style="margin-left:20px;">
          <el-slider @change="sliderFn" v-model="form.schedule" :disabled="disabled" width="50px;" />
        </el-form-item>
        </el-row>

        <el-row>
          <el-form-item label="待办完结总结" prop="conclusion" style="margin-left:20px;">
          <el-input v-model="form.conclusion" autosize type="textarea" placeholder="请输入待办完结总结" style="width:570px"/>
        </el-form-item>
        </el-row>

        <el-row>
           <el-form-item label="实际开始时间" prop="realStart" style="margin-left:20px;">
          <el-date-picker
            clearable
            v-model="form.realStart"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="请选择实际开始时间"
          ></el-date-picker>
        </el-form-item>

        <el-form-item label="实际完成时间" prop="realEnd" style="margin-left:20px;">
          <el-date-picker
            clearable
            v-model="form.realEnd"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="请选择实际完成时间"
          ></el-date-picker>
        </el-form-item>
        </el-row>

      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="handleClose">取 消</el-button>
        </div>
      </template>
    </el-drawer>

    <!-- 待办-评分对话框 -->
    <el-dialog
      v-model="scoreOpen"
      title="待办评分记录"
      width="720"
      @close="scoreOpen = false; open = true"
      style="margin-right:750px;"
    >
      <el-table
        :data="pendingWorkRateList"
        :row-class-name="rowPendingPlanIndex"
        @selection-change="handleWorkRateSelectionChange"
        :show-overflow-tooltip="true"
        ref="workRate"
      >
        <el-table-column type="selection" width="60" align="center" />
        <el-table-column label="评分" align="center" prop="rate" width="200">
          <template #default="scope">
            <el-rate v-model="scope.row.rate" disabled show-score score-template="{value} points"></el-rate>
          </template>
        </el-table-column>
        <el-table-column label="评价" align="center" prop="judge" width="180" />
        <el-table-column label="操作人" align="center" prop="createBy" width="80" />
        <el-table-column label="日期" align="center" prop="fillTime" width="170"></el-table-column>
      </el-table>

      <!-- 新增评分 -->
      <el-dialog
        v-model="addRateOpen"
        title="新增评分"
        width="250"
        :before-close="handleClose"
        align-center
      >
        <el-input-number v-model="num" :min="1" :max="100" @change="handleChange" />
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="addRateOpen = false">取消</el-button>
            <el-button type="primary" @click="submitAddWorkRate">确认</el-button>
          </span>
        </template>
      </el-dialog>
    </el-dialog>

    <el-dialog v-model="dialogVisible" title="附件清单" width="35%" :before-close="handleClose1">
      <!-- <el-button type="success" icon="Download" @click="handleDownload" >查看附件</el-button> -->
      <el-upload
        ref="uploadRef"
        class="upload-file"
        multiple
        action="/prod-api/file/aws-s3/foc-upload"
        :on-success="handleSuccess"
        :on-change="fileBeforUploadFn"
        :headers="headers"
        :file-list="fileList"
      >
        <el-button type="primary" icon="Upload" style="margin-top:-20px">上传附件</el-button>
      </el-upload>

      <template #footer>
        <span class="dialog-footer">
          <el-button type="success" icon="Download" @click="handleDownload">下载所有附件</el-button>
          <el-button type="primary" @click="dialogVisible = false">确定</el-button>
        </span>
      </template>
    </el-dialog>
    <!-- 配置页面 -->
    <el-dialog :title="'配置页面布局模板'" v-model="showLayoutSet" width="500">
      <el-form label-width="150px">
        <el-form-item>
          <template #label>
            <span>
              <el-tooltip content="请选择 公司/部门/小组 以配置布局模板" placement="top">
                <el-icon>
                  <question-filled />
                </el-icon>
              </el-tooltip>布局模板配置对象
            </span>
          </template>
          <!--选择部门-->
          <el-tree-select
            v-model="layoutDeptId"
            :data="deptOptions"
            :props="{ value: 'deptId', label: 'deptName', children: 'children' }"
            value-key="deptId"
            placeholder="选择上级部门"
            check-strictly
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-row justify="end">
          <el-button type="primary" @click="setTemplate">确定</el-button>
          <el-button type="info" @click="showLayoutSet = false">取消</el-button>
        </el-row>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Worklist">
import {
  listWorklist,
  getWorklist,
  delWorklist,
  addWorklist,
  updateWorklist,
  getWorkRateList,
  addWorkRate,
  delWorkRateIds,
  filedownload
} from '@/api/work/worklist'
import Sortable from 'sortablejs'
import { getlayout, saveLayoutDept, saveLayoutPersonal } from '@//api/system/layout'
import { getCurrentInstance, nextTick, onMounted, reactive, ref, watch, watchEffect } from 'vue'
import { getUserProfile, listSeleUser, deptTreeSelectMeeting } from '@/api/system/user'
import { getDept, listDept } from '@//api/system/dept'
import { getToken } from '@/utils/auth'
import { ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
const { proxy } = getCurrentInstance()
const { pending_source, pending_type, pending_state, pending_attritube, pending_worklevel } =
  proxy.useDict(
    'pending_source',
    'pending_type',
    'pending_state',
    'pending_attritube',
    'pending_worklevel'
  )

const seleuserLi = ref(undefined)
const worklistList = ref([])
const pendingPlanList = ref([])
const ids = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const checkedPendingPlan = ref([])
const single = ref(true)
const multiple = ref(true)
const disabled = ref(false)
const total = ref(0)
const title = ref('')
const deptOptions = ref(undefined)
const headers = ref({ Authorization: 'Bearer ' + getToken() })

// 工单评分
const scoreOpen = ref(false)
const pendingWorkRateList = ref([])
const addRateOpen = ref(false)
const dialogVisible = ref(false)
const num = ref(1)
const workId = ref(1)
const fileList = ref([])

// 结束
const data = reactive({
  form: {},
  reportTime: [],
  planTime: [],
  updateTime: [],
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    pendingId: null,
    source: null,
    planTime: null,
    updateTime: null,
    worktype: null,
    state: null,
    updateTimeSort: 'desc',
    stateList: [],
    attritubeList: [],
    worktypeList: [],
    sourceList: [],
    deptList: [],
    tubeList: [],
    userName: null,
    deptName: null,
    myDept: null,
    executor: null,
    attritube: null,
    deptId: null
  },
  rules: {
    source: [
      {
        required: true,
        message: '待办来源不能为空',
        trigger: 'blur'
      }
    ],
    worklist: [
      {
        required: true,
        message: '待办事项不能为空',
        trigger: 'blur'
      }
    ],
    worktype: [
      {
        required: true,
        message: '待办分类不能为空',
        trigger: 'blur'
      }
    ],
    userName: [
      {
        required: true,
        message: '责任人不能为空',
        trigger: 'blur'
      }
    ],
    deptId: [
      {
        required: true,
        message: '责任部门不能为空',
        trigger: 'blur'
      }
    ],
    demander: [
      {
        required: true,
        message: '需求人不能为空',
        trigger: 'blur'
      }
    ],
    executor: [
      {
        required: true,
        message: '执行人不能为空',
        trigger: 'blur'
      }
    ],
    worklevel: [
      {
        required: true,
        message: '待办级别不能为空',
        trigger: 'blur'
      }
    ],
    attritube: [
      {
        required: true,
        message: '待办属性不能为空',
        trigger: 'blur'
      }
    ],
    worklistDesc: [
      {
        required: true,
        message: '待办内容不能为空',
        trigger: 'blur'
      }
    ]
  }
})
// 默认填写日期
const defaultTime = ref()
let sortable
const showPopover = ref(false)
const tableRef = ref()
// 表格相关数据
const tableData = reactive({
  key: new Date().getTime(),
  data: [],
  checkedColumnList: [
    {
      label: '',
      prop: 'selection',
      width: '180',
      visible: true
    },
    {
      label: '待办编号',
      prop: 'pendingId',
      width: '180',
      visible: true
    },
    {
      label: '待办事项',
      prop: 'worklist',
      width: '180',
      visible: true
    },
    {
      label: '待办状态',
      prop: 'state',
      width: '180',
      visible: true
    },
    {
      label: '完成进度',
      prop: 'schedule',
      width: '180',
      visible: true
    },
    {
      label: '责任人',
      prop: 'userName',
      width: '180',
      visible: true
    },
    {
      label: '执行人',
      prop: 'executor',
      width: '180',
      visible: true
    },
    {
      label: '责任部门',
      prop: 'myDept',
      width: '180',
      visible: true
    },
    {
      label: '计划完成时间',
      prop: 'planTime',
      width: '180',
      visible: true
    },
    {
      label: '待办更新时间',
      prop: 'updateTime',
      width: '180',
      visible: true
    },
    {
      label: '待办创建时间',
      prop: 'createTime',
      width: '180',
      visible: true
    },
    {
      label: '待办来源',
      prop: 'source',
      width: '180',
      visible: true
    },
    {
      label: '待办分类',
      prop: 'worktype',
      width: '180',
      visible: true
    },
    {
      label: '待办级别',
      prop: 'worklevel',
      width: '180',
      visible: true
    },
    {
      label: '待办属性',
      prop: 'attritube',
      width: '180',
      visible: true
    },
    {
      label: '待办创建者',
      prop: 'createBy',
      width: '180',
      visible: true
    },
    {
      label: '延期天数',
      prop: 'delayDays',
      width: '180',
      visible: true
    },
    {
      label: '待办工时',
      prop: 'workHour',
      width: '180',
      visible: true
    }
  ]
})

// 显隐列采用数据
const columnList = ref([
  // 第一个元素不能动
  {
    label: '',
    prop: 'selection',
    width: '180',
    visible: true
  },
  {
    label: '待办编号',
    prop: 'pendingId',
    width: '180',
    visible: true
  },
  {
    label: '待办事项',
    prop: 'worklist',
    width: '180',
    visible: true
  },
  {
    label: '待办状态',
    prop: 'state',
    width: '180',
    visible: true
  },
  {
    label: '完成进度',
    prop: 'schedule',
    width: '180',
    visible: true
  },
  {
    label: '责任人',
    prop: 'userName',
    width: '180',
    visible: true
  },
  {
    label: '执行人',
    prop: 'executor',
    width: '180',
    visible: true
  },
  {
    label: '责任部门',
    prop: 'myDept',
    width: '180',
    visible: true
  },
  {
    label: '计划完成时间',
    prop: 'planTime',
    width: '180',
    visible: true
  },
  {
    label: '待办更新时间',
    prop: 'updateTime',
    width: '180',
    visible: true
  },
  {
    label: '待办创建时间',
    prop: 'createTime',
    width: '180',
    visible: true
  },
  {
    label: '待办来源',
    prop: 'source',
    width: '180',
    visible: true
  },
  {
    label: '待办分类',
    prop: 'worktype',
    width: '180',
    visible: true
  },
  {
    label: '待办级别',
    prop: 'worklevel',
    width: '180',
    visible: true
  },
  {
    label: '待办属性',
    prop: 'attritube',
    width: '180',
    visible: true
  },
  {
    label: '待办创建者',
    prop: 'createBy',
    width: '180',
    visible: true
  },
  {
    label: '延期天数',
    prop: 'delayDays',
    width: '180',
    visible: true
  },
  {
    label: '待办工时',
    prop: 'workHour',
    width: '180',
    visible: true
  }
])
// 颜色
const colorstyle = ref({ color: '#0000FF' })

//上传定义
const uploadRef = ref()

// 显示布局配置dialog
const showLayoutSet = ref(false)

const { queryParams, form, rules, reportTime, planTime, updateTime } = toRefs(data)

// 用户信息
const user = ref({})

/** 方法 */
onMounted(() => {
  _initSetLayout()
  initTableHeaderDrag() // 初始化拖拽事件
})

function getUserInfo() {
  // 获取用户信息
  getUserProfile().then((response) => {
    user.value = response.data
  })
}

// 开始
function sliderFn(v) {
  if (v == 100) {
    data.form.state = '0'
    disabled.value= true
  }
}
function change(a) {
  if (a == 0) {
    disabled.value = true
  } else {
    disabled.value = false
  }
  console.log(a)
  if (a == 0) {
    data.form.schedule = 100
  }
  console.log(data.form.schedule)
}

// 监视form.state
//  watchEffect(()=>{
//    if(form.value.state=='0'&&form.value.schedule!=100){
//        console.log('123',form.value.schedule)
//      //alert('进度不对')
//      ElNotification({
//      title: '提示',
//      message:"进度不对",
//    })
//    }
//  })
// 初始化sortable
function initTableHeaderDrag() {
  if (sortable) {
    sortable.destroy()
  }
  const el = tableRef.value.$el.querySelector('.el-table__header-wrapper tr')
  sortable = Sortable.create(el, {
    animation: 500,
    onEnd(evt) {
      const oldItem = tableData.checkedColumnList[evt.oldIndex]
      tableData.checkedColumnList.splice(evt.oldIndex, 1)
      tableData.checkedColumnList.splice(evt.newIndex, 0, oldItem)
      tableData.key = new Date().getTime() // 变更key，强制重绘table。如果不强制变更的话，会出现一些奇奇怪怪的问题，列宽度调整也会出现问题

      nextTick(() => {
        initTableHeaderDrag() // 因为table被强制重新绘制，因此需要重新监听
      })
    }
  })
}
function handleHeaderDragend(newWidth, oldWidth, column, event) {
  for (const item of tableData.checkedColumnList) {
    if (item.label === column.label) {
      item.width = newWidth
    }
  }
  initTableHeaderDrag() // 重新注册，防止变更宽度后无法拖动
}
// 显隐列执行的操作
function changeCol() {
  const curShowList = [] // 当前visible的元素的prop列表
  for (const item of columnList.value) {
    if (item.visible == true) {
      curShowList.push({ content: item, tag: false })
    }
  }
  console.log('curShowList', curShowList)
  const tempList = []
  for (const val of tableData.checkedColumnList) {
    for (const i of curShowList) {
      if (i.content.prop === val.prop) {
        i.tag = true
        tempList.push(val)
      }
    }
  }
  // 检查没加进去的
  for (const j of curShowList) {
    if (!j.tag) {
      tempList.push(j.content)
    }
  }
  tableData.checkedColumnList = tempList
  console.log('tableData.checkedColumnList', tableData.checkedColumnList)
  // console.log("=>",tableData.checkedColumnList);
}
function _initSetLayout() {
  // setColumn(tableData.checkedColumnList);
  getlayout('work_pending_worklist').then((res) => {
    // 查询到了用户自定义布局
    if (res.msg !== null && res.msg !== undefined) {
      // 1. 将布局json赋值给checkedColumnList
      const list = JSON.parse(res.msg)
      console.log(typeof list)
      console.log(list)
      tableData.checkedColumnList = list
      // 2. 将visible信息给到columnList
      const visibleList = []
      for (const item of list) {
        if (item.visible) {
          visibleList.push(item.prop)
        }
      }
      for (const val of columnList.value) {
        if (!(visibleList.indexOf(val.prop) !== -1)) {
          val.visible = false
        }
      }
    }
    // 未查询到用户自定义布局，用原始布局即可
  })
}
// 个人保存布局
function _saveLayoutPersonal() {
  saveLayoutPersonal(JSON.stringify(tableData.checkedColumnList), 'work_pending_worklist').then(
    (res) => {
      if (res.code === 200) {
        proxy.$modal.notifySuccess(res.msg)
      } else {
        proxy.$modal.notifyError(res.msg)
      }
      showPopover.value = false
    }
  )
}

// 设置布局模板
const layoutDeptId = ref() // 布局模板对应的部门
function handleLayoutSet() {
  showLayoutSet.value = true
  listDept().then((response) => {
    deptOptions.value = proxy.handleTree(response.data, 'deptId')
  })
}
// 设置布局模板
function setTemplate() {
  getDept(layoutDeptId.value).then((res) => {
    proxy.$modal.confirm(`模板配置选择的对象为 "${res.data.deptName}"`).then(() => {
      // 发送配置到后端
      saveLayoutDept(
        JSON.stringify(tableData.checkedColumnList),
        'work_pending_worklist',
        layoutDeptId.value
      ).then((res) => {
        if (res.code === 200) {
          proxy.$modal.notifySuccess(res.msg)
        } else {
          proxy.$modal.notifyError(res.msg)
        }
        showLayoutSet.value = false
        showPopover.value = false
      })
    })
  })
}

/* 判断是否标注出警告行 */
function tableRowClassName({ row, rowIndex }) {
  if (row.effectiveLeft < 0) {
    console.log('ok: ', row.effectiveLeft)
    return 'warning-row'
  }
  return ''
}

/** 查询我的待办列表 */
function getList() {
  const planTimeStart = planTime.value[0]
  const planTimeEnd = planTime.value[1]
  const query1 = {
    planTimeStart,
    planTimeEnd
  }
  const updateTimeStart = updateTime.value[0]
  const updateTimeEnd = updateTime.value[1]
  const query2 = {
    updateTimeStart,
    updateTimeEnd
  }
  loading.value = true
  listWorklist({ ...queryParams.value, ...query1, ...query2 }).then((response) => {
    worklistList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

/** 待办排序 */
function resetOrderByParam() {
  queryParams.value.happenTimeSort = ''
  queryParams.value.scheduleSort = ''
  queryParams.value.createTimeSort = ''
  queryParams.value.updateTimeSort = ''
}

function sortChange({ column, prop, order }) {
  resetOrderByParam()
  if (prop === 'planTime') {
    if (order === 'ascending') {
      queryParams.value.happenTimeSort = 'asc'
    } else if (order === 'descending') {
      queryParams.value.happenTimeSort = 'desc'
    } else {
      queryParams.value.happenTimeSort = ''
    }
  } else if (prop === 'schedule') {
    // console.log("schedule", column, prop, order);
    if (order === 'ascending') {
      queryParams.value.scheduleSort = 'asc'
    } else if (order === 'descending') {
      queryParams.value.scheduleSort = 'desc'
    } else {
      queryParams.value.scheduleSort = ''
    }
  } else if (prop === 'createTime') {
    if (order === 'ascending') {
      queryParams.value.createTimeSort = 'asc'
    } else if (order === 'descending') {
      queryParams.value.createTimeSort = 'desc'
    } else {
      queryParams.value.createTimeSort = ''
    }
  } else if (prop === 'updateTime') {
    if (order === 'ascending') {
      queryParams.value.updateTimeSort = 'asc'
    } else if (order === 'descending') {
      queryParams.value.updateTimeSort = 'desc'
    } else {
      queryParams.value.updateTimeSort = ''
    }
  }
  getList()
}
// 取消按钮
function cancel() {
  open.value = false
  reset()
}
// 文件上传之前回调
function fileBeforUploadFn(file) {
  // uploadRef.value.clearFiles()
}
function handleSuccess(response) {
  var file = response.data[0]
  file.name = file.fileName
  fileList.value.push(file)
  console.log(fileList)
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    pendingId: null,
    source: null,
    createTime: null,
    createBy: null,
    updateTime: null,
    reportTime: null,
    updateBy: null,
    remark: null,
    isDeleted: null,
    happenTime: null,
    firstPalnTime: null,
    planTime: null,
    worklist: null,
    worklistPlan: null,
    worktype: null,
    worklistDesc: null,
    state: null,
    schedule: null,
    userId: null,
    userName: null,
    deptId: null,
    deptName: null,
    myDept: null,
    executor: null,
    delayDays: null,
    worklevel: null,
    attritube: null,
    demander: null,
    realStart: null,
    realEnd: null,
    strategy: null,
    conclusion: null,
    statement: null,
    fileName: null,
    fileUrl: null,
    workHour: null
  }
  pendingPlanList.value = []
  uploadRef.value?.clearFiles()
  fileList.value = []
  proxy.resetForm('worklistRef')
  disabled.value=false
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm('queryRef')
  reportTime.value = []
  planTime.value = []
  updateTime.value = []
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
  title.value = '添加我的待办'
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset()
  const _id = row.id || ids.value
  // console.log('row', row);
  workId.value = _id
  // console.log('workId', workId)
  getWorklist(_id).then((response) => {
      response.data.worklist = descodes(response.data.worklist)
      response.data.worklistDesc = descodes(response.data.worklistDesc)
      response.data.strategy = descodes(response.data.strategy)
      response.data.conclusion = descodes(response.data.conclusion)
      for (let i = 0; i < response.data.pendingPlanList.length; i++) {
          response.data.pendingPlanList[i].worklistAdvance = descodes(response.data.pendingPlanList[i].worklistAdvance)
      }
    form.value = response.data
    if (form.value.state == '0') {
      disabled.value = true
    }
    pendingPlanList.value = response.data.pendingPlanList
    if(pendingPlanList.value == undefined){
      pendingPlanList.value = []
    }
    open.value = true
    title.value = '修改我的待办'
    fileList.value = JSON.parse(response.data.fileUrl || '[]')
  })
}

const descodes = (data) => {
  const parser = new DOMParser();
    const doc=parser.parseFromString(data,'text/html')
    return doc.documentElement.textContent
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs.worklistRef.validate((valid) => {
    if (valid) {

      form.value.fileUrl = JSON.stringify(fileList.value)
      form.value.pendingPlanList = pendingPlanList.value
      //此时上传文件

      if (form.value.id != null) {
        updateWorklist(form.value).then((response) => {
          proxy.$modal.msgSuccess('修改成功')
          open.value = false
          getList()
        })
      } else {
        addWorklist(form.value).then((response) => {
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
    .confirm(`是否确认删除我的待办编号为"${_ids}"的数据项？`)
    .then(function () {
      return delWorklist(_ids)
    })
    .then(() => {
      getList()
      proxy.$modal.msgSuccess('删除成功')
    })
    .catch(() => {})
}

/** 推进计划子序号 */
function rowPendingPlanIndex({ row, rowIndex }) {
  row.index = rowIndex + 1
}

/** 推进计划子添加按钮操作 */
function handleAddPendingPlan() {
  const obj = {}
  obj.worklistAdvance = ''
  obj.filldate = getCurDate()
  obj.remark = ''
  obj.isDeleted = ''
  const tmp = JSON.parse(JSON.stringify(pendingPlanList.value));
  tmp.push(obj);
  pendingPlanList.value = tmp;
}

/** 推进计划子删除按钮操作 */
function handleDeletePendingPlan() {
  if (checkedPendingPlan.value.length == 0) {
    proxy.$modal.msgError('请先选择要删除的推进计划子数据')
  } else {
    const pendingPlans = pendingPlanList.value
    const checkedPendingPlans = checkedPendingPlan.value
    pendingPlanList.value = pendingPlans.filter(function (item) {
      return checkedPendingPlans.indexOf(item.index) == -1
    })
  }
}

/** 复选框选中数据 */
function handlePendingPlanSelectionChange(selection) {
  checkedPendingPlan.value = selection.map((item) => item.index)
}

/** TODO 工单评分子添加按钮操作 */
function handleAddWorkRate() {
  addRateOpen.value = true
}

/** 工单评分子添加-子确定按钮 */
function submitAddWorkRate() {
  addWorkRate(workId.value, num.value).then((response) => {
    proxy.$modal.msgSuccess('新增成功')
    addRateOpen.value = false
    getRateList()
  })
}

/** 工单评分子删除按钮操作 */
function handleDeleteWorkRate() {
  if (ids.value.length == 0) {
    proxy.$modal.msgError('请先选择要删除的待办评分子数据')
  } else {
    console.log('ids', ids.value)
    delWorkRateIds(ids.value).then((response) => {
      proxy.$modal.msgSuccess('删除成功')
      addRateOpen.value = false
      getRateList()
    })
  }
}

/** 待办评分按钮 */
function handleRate() {
  open.value = true
  scoreOpen.value = true
  getRateList()
}

function handlefile() {
  open.value = true
  dialogVisible.value = true
}
/** 获取评分列表 */
function getRateList() {
  // console.log('workId', workId)
  getWorkRateList(workId.value).then((response) => {
    pendingWorkRateList.value = response.data
  })
}

// 多选框选中数据
function handleWorkRateSelectionChange(selection) {
  ids.value = selection.map((item) => item.id)
  single.value = selection.length != 1
  multiple.value = !selection.length
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download(
    'work/worklist/export',
    {
      ...queryParams.value
    },
    `worklist_${new Date().getTime()}.xlsx`
  )
}

/**
 * 下载附件
 */
function handleDownload() {
  console.log(fileList, 'filelist---')
  fileList.value.forEach((f) => {
    filedownload(f).then((response) => {
      const url = window.URL.createObjectURL(new Blob([response]))
      const link = document.createElement('a')
      link.href = url
      link.setAttribute('download', f.fileName)
      document.body.appendChild(link)
      link.click()
    })
  })
}

/** 获取当前日期 YYYY-MM-DD 格式 */
function getCurDate() {
  // 填写时间默认值为当前时间
  return new Date().toISOString().slice(0, 10)
}

/** 查询部门下拉树结构 */
function getDeptTree() {
  deptTreeSelectMeeting().then((response) => {
    deptOptions.value = response.data
  })
}

// 查询用户下拉选项
function getUserSelet() {
  listSeleUser().then((response) => {
    seleuserLi.value = response.data
  })
}

//弹窗关闭提示
const handleClose = () => {
      open.value = false
}
const handleClose1 = () => {
  ElMessageBox.confirm('附件尚未提交，确认直接关闭？')
    .then(() => {
      dialogVisible.value = false
    })
    .catch(() => {})
}
getList()
getUserInfo()
getDeptTree()
getUserSelet()
</script>

<style lang="scss" scoped>
.common-card {
  margin-bottom: 20px;
  border: 0px;
  border-radius: 10px;
  padding: 10px;
}
.el-form-add {
  .el-form-item {
    margin: 0px !important;
  }
}
.wt-700 {
  font-weight: 700;
  color: var(--el-text-color-regular);
}
.checkbox_item {
  margin-left: 10px;
}

.checkbox_overflow {
  overflow: scroll;
  max-height: 200px;
  overflow-x: hidden;
  margin-bottom: 15px;
}

.el-select,
.el-input {
  width: 220px;
}
:deep(.el-slider__runway) {
  width: 216px;
}
:deep(.el-descriptions__label.el-descriptions__cell.is-bordered-label) {
  width: 110px;
}

:deep(.el-upload-list) {
  width: 450px;
}
</style>
