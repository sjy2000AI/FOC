<template>
  <div class="app-container">
    <!--查询表单-->
    <vxe-form :data="queryParams" v-show="showSearch" title-align="right" title-width="100" @submit="handleQuery" @reset="resetQuery">
      <vxe-form-item title="项目名称" field="projectName" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.projectName"
                  placeholder="请输入项目名称"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="项目code" field="projectCode" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.projectCode"
                  placeholder="请输入项目code"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="RPA名称" field="rpaName" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.rpaName"
                  placeholder="请输入RPA名称"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="部门" field="department" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-select v-model="data.department" placeholder="请选择" clearable>
            <vxe-option
                    v-for="dict in rpa_dept"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.value"/>
          </vxe-select>
        </template>
      </vxe-form-item>
      <vxe-form-item title="业务" field="business" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.business"
                  placeholder="请输入业务"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="运行机器" field="useMachine" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.useMachine"
                  placeholder="请输入运行机器"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="项目最大运行时间" field="projectHighTime" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.projectHighTime"
                  placeholder="请输入最大运行时间"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="系统" field="projectSystem" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.projectSystem"
                  placeholder="请输入系统"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="处理类型" field="dealType" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-select v-model="data.dealType" placeholder="请选择" clearable>
            <vxe-option
                    v-for="dict in rpa_deal_type"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.value"/>
          </vxe-select>
        </template>
      </vxe-form-item>
      <vxe-form-item>
        <template #default>
          <vxe-button type="submit" status="primary">搜索</vxe-button>
          <vxe-button type="reset" >重置</vxe-button>
        </template>
      </vxe-form-item>
    </vxe-form>
    <!--工具栏-->
    <vxe-toolbar ref="toolbarRef" >
      <template #buttons>
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button
                    type="primary"
                    plain
                    icon="Plus"
                    @click="handleAdd"
                    v-hasPermi="['system:proMonitor:add']"
            >新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
                    type="success"
                    plain
                    icon="Edit"
                    :disabled="single"
                    @click="handleUpdate"
                    v-hasPermi="['system:proMonitor:edit']"
            >修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
                    type="danger"
                    plain
                    icon="Delete"
                    :disabled="multiple"
                    @click="handleDelete"
                    v-hasPermi="['system:proMonitor:remove']"
            >删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
                    color="#7B68EE"
                    plain
                    icon="Comment"
                    :disabled="single"
                    @click="onOpenDetail"
            >详情</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
                    color="#964B00"
                    plain
                    icon="Comment"
                    :disabled="single"
                    @click="handleUpdateScheManage"
                    v-hasPermi="['system:proMonitor:scheManage']"
            >排班管理</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
                    color="orange"
                    plain
                    icon="Comment"
                    :disabled="single"
                    @click="updateUserMaintain"
                    v-hasPermi="['system:proMonitor:UserMaintain']"
            >用户自助运维</el-button>
          </el-col>
        </el-row>
      </template>
      <template #tools>
        <!--导入-->
        <el-tooltip effect="dark" :content="'导入'" placement="top">
          <vxe-button
                  class="tool-item"
                  circle
                  icon="vxe-icon-upload"
                  @click="handleImport"
                  v-hasPermi="['system:proMonitor:import']"
          />
        </el-tooltip>
        <!--导出-->
        <el-tooltip effect="dark" :content="'导出'" placement="top">
          <vxe-button
                  class="tool-item"
                  circle
                  icon="vxe-icon-download"
                  @click="handleExport"
                  v-hasPermi="['system:proMonitor:export']"
          />
        </el-tooltip>
        <!--刷新-->
        <el-tooltip effect="dark" content="刷新" placement="top">
          <vxe-button
                  class="tool-item"
                  circle
                  icon="vxe-icon-refresh"
                  @click="handleQuery()"/>
        </el-tooltip>
        <!--隐藏搜索-->
        <el-tooltip effect="dark" :content="showSearch ? '隐藏搜索' : '显示搜索'" placement="top">
          <vxe-button
                  class="tool-item"
                  circle
                  icon="vxe-icon-search"
                  @click="showSearch=!showSearch"/>
        </el-tooltip>
        <!--排序-->
        <el-tooltip effect="dark" :content="'排序配置'" placement="top">
          <vxe-button
                  class="tool-item"
                  circle
                  icon="vxe-icon-sort"
                  @click="onClickSort"/>
        </el-tooltip>
        <!--列显隐-->
        <el-tooltip effect="dark" content="列配置" placement="top">
          <span>
          <el-popover title="列配置" :width="200" placement="left" trigger="click">
            <div class="checkbox_overflow">
              <!-- 单列拖拽 -->
              <draggable
                      v-model="columnList"
                      item-key="prop"
                      @change="getEend"
                      chosen-class="chosen"
                      force-fallback="true"
                      animation="300"
                      dragClass="dragClass"
                      ghostClass="ghostClass"
                      chosenClass="chosenClass"
              >
                <template #item="{ element }">
                  <el-row type="flex" justify="center" align="middle" >
                    <el-col :span="4" style="cursor: move">
                      <el-icon><Rank/></el-icon>
                    </el-col>
                    <el-col :span="20">
                      <vxe-checkbox
                              v-model="element.visible"
                              :content="element.label"
                              size="default"
                              :checked-value="true"
                              :unchecked-value="false">
                      </vxe-checkbox>
                    </el-col>
                  </el-row>
                </template>
              </draggable>
            </div>
            <el-row justify="end">
              <el-button type="warning" size="small"
                         @click="handleLayoutSet">配置模板</el-button>
              <el-button type="primary" size="small" @click="personalLayout">保存</el-button>
            </el-row>
            <!--触发按钮-->
            <template #reference>
              <vxe-button class="tool-item" circle icon="vxe-icon-custom-column" style="float: right;"></vxe-button>
            </template>
          </el-popover>
          </span>
        </el-tooltip>
      </template>
    </vxe-toolbar>
    <!--表格-->
    <vxe-table
            border
            round
            show-overflow
            :height="tableHeight"
            size="small"
            ref="tableRef"
            align="center"
            :loading="loading"
            :data="proMonitorList"
            :sort-config="{multiple: true, trigger:'cell', chronological:true}"
            :column-config="{resizable:true, isHover:true}"
            :row-config="{isCurrent:true}"
            :scroll-y="{enabled: true}"
            @checkbox-change="checkboxChange"
            @checkbox-all="selectAllCheckboxChange"
            class="mytable-scrollbar">
      <vxe-column type="checkbox" width="50" ></vxe-column>
      <vxe-column type="seq" width="50"></vxe-column>
      <template v-for="(column,index) of columnList" :key="index">
        <vxe-column
                :field="column.prop"
                :title="column.label"
                :width="column.width"
                :visible="column.visible"
                :filters="filterOptions"
                :filter-method="filterMethod"
                align="center"
                sortable
        >
          <template #default="{ row }" v-if="column.prop === 'isFramework'">
            <span v-if="row[column.prop] === 0">未上框架</span>
            <span v-else-if="row[column.prop] === 1">已上框架</span>
          </template>
          <template #default="{ row }" v-if="column.prop === 'dealType'">
            <span v-if="row[column.prop] === 1">邮件处理</span>
            <span v-else-if="row[column.prop] === 2">EPM处理</span>
          </template>
          <template #default="{ row }" v-if="column.prop === 'projectCode'">
            <span style="color: #00afff" @click="handleLook(row)">{{ row[column.prop]}}</span>
          </template>
          <template #default="{ row }" v-if="column.prop === 'projectName'">
            <span style="color: #00afff" @click="handleLook(row)">{{ row[column.prop]}}</span>
          </template>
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
                    @change="clearSelected"
                    placeholder="按回车确认筛选"
            ></el-input>
          </template>
        </vxe-column>
      </template>
    </vxe-table>
    <!--分页-->
    <vxe-pager
            background
            v-model:current-page="queryParams.pageNum"
            v-model:page-size="queryParams.pageSize"
            :total="total"
            @page-change="getList"
            :page-sizes="[20,50,100,500,1000,5000,10000]"
            :layouts="['Home', 'PrevJump', 'PrevPage', 'JumpNumber', 'NextPage', 'NextJump', 'End', 'Sizes', 'FullJump', 'Total']">
    </vxe-pager>

    <!-- 添加或修改对话框 -->
    <vxe-modal v-model="open" :title="title" width="1000" height="90%"
               resize esc-closable destroy-on-close show-zoom>
      <template #default>
        <div style="max-height: 100%; overflow-y: auto;">
          <vxe-form :data="form" :rules="formRules" title-align="center" title-width="100" @submit="submitForm" title-overflow="tooltip">
            <vxe-form-item field="projectName" title="项目名称" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.projectName" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="digitalEmployees" title="电子员工" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.digitalEmployees" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="projectCode" title="项目code" :span="8" :item-render="{}" v-if="isAdd">
              <template #default="{ data }">
                <vxe-input v-model="data.projectCode" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="rpaName" title="RPA名称" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.rpaName" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="department" title="部门" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-select v-model="data.department" placeholder="请选择" clearable>
                  <vxe-option
                          v-for="dict in rpa_dept"
                          :key="dict.value"
                          :label="dict.label"
                          :value="dict.label"
                  />
                </vxe-select>
              </template>
            </vxe-form-item>
            <vxe-form-item field="business" title="业务" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.business" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="useMachine" title="运行机器" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.useMachine" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="batPath" title="bat文件路径" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.batPath" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="projectSystem" title="系统" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.projectSystem" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="projectHighTime" title="项目最大运行时长" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.projectHighTime" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="dealType" title="处理类型" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-select v-model="data.dealType" placeholder="请选择" clearable>
                  <vxe-option
                          v-for="dict in rpa_deal_type"
                          :key="dict.value"
                          :label="dict.label"
                          :value="parseInt(dict.value)"
                  />
                </vxe-select>
              </template>
            </vxe-form-item>
            <vxe-form-item field="formalFlg" title="正式运行环境标识" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-select v-model="data.formalFlg" placeholder="请选择" clearable>
                  <vxe-option
                          v-for="dict in rpa_formal_flg"
                          :key="dict.value"
                          :label="dict.label"
                          :value="parseInt(dict.value)"
                  />
                </vxe-select>
              </template>
            </vxe-form-item>
            <vxe-form-item field="outputPan" title="输出路径" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.outputPan" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="transactionDtName" title="跟进事务表名称" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.transactionDtName" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="transactionIdName" title="跟进事务表运行ID列名" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.transactionIdName" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="remark" title="备注" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.remark" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="projectDevolep" title="开发者" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.projectDevolep" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="onlineTime" title="上线时间" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.onlineTime" placeholder="日期选择" type="datetime"></vxe-input>
              </template>
            </vxe-form-item>
            <vxe-form-item field="isFramework" title="是否上框架" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-select v-model="data.isFramework" placeholder="请选择" clearable>
                  <vxe-option
                          v-for="dict in is_framework"
                          :key="dict.value"
                          :label="dict.label"
                          :value="parseInt(dict.value)"
                  />
                </vxe-select>
              </template>
            </vxe-form-item>
            <!--                  <vxe-form-item field="isDeleted" title="shifoushanchu" :span="8" :item-render="{}">111-->
            <!--                    <template #default="{ data }">-->
            <!--                      <vxe-input v-model="data.isDeleted" placeholder="请输入"/>-->
            <!--                    </template>-->
            <!--                  </vxe-form-item>-->
            <vxe-form-item :span="24" :item-render="{}" class="larger-form-item">
              <el-descriptions title="当前附件"> </el-descriptions>
              <el-table
                      :data="form.ProInfos"
                      style="width: 100%"
                      border
                      :header-cell-style="{ textAlign: 'center' }"
                      :cell-style="{ textAlign: 'center' }"
              >
                <el-table-column label="文件名" width="380%">
                  <template #default="scope">
                    {{JSON.parse(scope.row.fileUrl).fileName}}
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="580%">
                  <template #default="scope">
                    <el-button type="primary" @click="viewPdfs(scope.row)">预览</el-button>
                    <el-button type="success" @click="filedownloads(scope.row)">下载</el-button>
                    <el-button type="danger" @click="del(scope.row)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
              <el-divider></el-divider>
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
                        style="width:100%"
                >
                  <div  style="width: 100%">
                    将文件拖到此处，或<em>点击上传</em>
                  </div>
                </el-upload>
              </el-row>
            </vxe-form-item>
            <vxe-form-item align="center" title-align="left" :span="24">
              <template #default>
                <vxe-button type="submit" status="primary">提交</vxe-button>
                <vxe-button type="reset">重置</vxe-button>
              </template>
            </vxe-form-item>
          </vxe-form>
        </div>
      </template>
    </vxe-modal>

    <!-- 排班管理对话框 -->
    <vxe-modal v-model="openScheManage" :title="title" width="80%" height="90%" min-width="1000" min-height="800"
               resize esc-closable destroy-on-close show-zoom>
      <template #default>
        <div style="max-height: 100%; overflow-y: auto; padding: 20px;">
          <vxe-form :data="form" :rules="formRules" title-align="right" title-width="100" @submit="submitForm" title-overflow="tooltip">
            <vxe-form-item field="projectName" title="项目名称" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.projectName" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="projectCode" title="项目code" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.projectCode" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="dayStartTime" title="上班开始时间" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.dayStartTime" placeholder="日期选择" type="time"></vxe-input>
              </template>
            </vxe-form-item>
            <vxe-form-item field="workStartTime" title="本轮次的开始时间" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.workStartTime" placeholder="日期选择" type="datetime"></vxe-input>
              </template>
            </vxe-form-item>
            <vxe-form-item field="workEndTime" title="本轮次的结束时间" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.workEndTime" placeholder="日期选择" type="datetime"></vxe-input>
              </template>
            </vxe-form-item>
            <vxe-form-item field="classType" title="班次类型" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.classType" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="nextRunTime" title="下次运行时间" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.nextRunTime" placeholder="日期选择" type="datetime"></vxe-input>
            </template>
          </vxe-form-item>
            <vxe-form-item field="cycleTime" title="循环次数" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.cycleTime" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="currentCycle" title="当前轮次" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.currentCycle" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="cycleTimePart" title="间隔时间，单位：分钟" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.cycleTimePart" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="runBatch" title="运行批次（按周运行1_2_3）" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.runBatch" placeholder="请输入运行批次"/>
              </template>
            </vxe-form-item>
            <vxe-form-item align="center" title-align="left" :span="24">
              <template #default>
                <vxe-button type="submit" status="primary">提交</vxe-button>
                <vxe-button type="reset">重置</vxe-button>
              </template>
            </vxe-form-item>
          </vxe-form>
        </div>
      </template>
    </vxe-modal>

    <!-- 用户自助维护对话框 -->
    <vxe-modal v-model="openUserMain" :title="title" width="80%" height="90%" min-width="1000" min-height="800"
               resize esc-closable destroy-on-close show-zoom @close="closeUserMain">
      <template #default>
        <div style="max-height: 100%; overflow-y: auto; padding: 20px;">
          <vxe-form :data="form" :rules="formRules" title-align="right" title-width="100" title-overflow="tooltip">
            <vxe-form-item field="projectName" title="项目名称" :span="12" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.projectName" placeholder="项目名称必填" readonly/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="transactionDtName" title="单据表" :span="12" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.transactionDtName" placeholder="单据表必填" readonly/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="transactionIdName" title="单据类型" :span="12" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.transactionIdName" placeholder="单据类型必填" readonly/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="transactionNumber" title="单据号" :span="12" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.transactionNumber" placeholder="单据号必填"/>
              </template>
            </vxe-form-item>
            <vxe-form-item align="center" title-align="left" :span="24">
              <template #default>
                <vxe-button type="submit" @click="handleInnerTableSearch" style="width: 100%; background-color: #ADD8E6;">搜索</vxe-button>
              </template>
            </vxe-form-item>
          </vxe-form>
          <vxe-table
                  v-if="showInnerTable"
                  ref="innerTable"
                  :data="innerTableData"
                  :height="300"
                  size="small"
                  align="center"
                  :column-config="{resizable:true, isHover:true}"
                  :row-config="{isCurrent:true}"
                  :scroll-y="{enabled: true}"
                  :edit-config="{trigger: 'click', mode: 'cell'}"
                  >
            <vxe-column
                    v-for="column in columnList2"
                    :key="column.field"
                    :field="column.field"
                    :title="column.title"
                    :width="column.width"
                    :visible="column.visible"
                    :edit-render="{
                      name: 'select',
                      options: column.field === 'lock_flg'
                        ? rpa_lock_flg.map(status => ({ label: status.label, value: status.value }))
                        : rpa_node_status.map(status => ({ label: status.label, value: status.value }))
                    }">
            </vxe-column>
          </vxe-table>
          <vxe-form v-if="showInnerTable">
            <vxe-form-item align="center" title-align="left" :span="24">
              <template #default>
                <vxe-button type="submit" @click="handleUpdateUserMain" style="width: 100%; background-color: #ADD8E6;">提交</vxe-button>
              </template>
            </vxe-form-item>
          </vxe-form>
        </div>
      </template>
    </vxe-modal>

    <!-- 查看详细信息 -->
    <vxe-modal v-model="showDetail" title="详细信息" width="80%" height="90%" min-width="800" min-height="400"
               resize show-zoom esc-closable destroy-on-close>
      <div style="height: 100%; overflow-y: auto;">
        <el-descriptions :column="2" border>
          <template #title>
            <span class="drawer-title">详细信息</span>
          </template>
          <el-descriptions-item label="项目名称">{{form.projectName}}</el-descriptions-item>
          <el-descriptions-item label="数字员工">{{form.digitalEmployees}}</el-descriptions-item>
          <el-descriptions-item label="项目code">{{form.projectCode}}</el-descriptions-item>
          <el-descriptions-item label="RPA名称">{{form.rpaName}}</el-descriptions-item>
          <el-descriptions-item label="部门">{{form.department}}</el-descriptions-item>
          <el-descriptions-item label="业务">{{form.business}}</el-descriptions-item>
          <el-descriptions-item label="运行机器">{{form.useMachine}}</el-descriptions-item>
          <el-descriptions-item label="bat文件路径">{{form.batPath}}</el-descriptions-item>
          <el-descriptions-item label="系统">{{form.projectSystem}}</el-descriptions-item>
          <el-descriptions-item label="项目最大运行时间">{{form.projectHighTime}}</el-descriptions-item>
          <el-descriptions-item label="处理类型">{{ form.dealType === '1' ? '邮件处理' : 'EPM处理' }}</el-descriptions-item>
          <el-descriptions-item label="正式运行环境标识">{{ form.formalFlg === '0' ? '非正式环境' : '正式环境' }}</el-descriptions-item>
          <el-descriptions-item label="输出路径">{{form.outputPan}}</el-descriptions-item>
          <el-descriptions-item label="跟进事务表名称">{{form.transactionDtName}}</el-descriptions-item>
          <el-descriptions-item label="跟进事务表运行ID列名">{{form.transactionIdName}}</el-descriptions-item>
          <el-descriptions-item label="备注">{{form.remark}}</el-descriptions-item>
          <el-descriptions-item label="RPA文档地址">{{form.fileUrl}}</el-descriptions-item>
          <el-descriptions-item label="是否删除">{{ form.isDeleted === '0' ? '未删除' : '已删除' }}</el-descriptions-item>
          <el-descriptions-item label="开发者">{{form.projectDevolep}}</el-descriptions-item>
          <el-descriptions-item label="班次类型">{{form.classType}}</el-descriptions-item>
          <el-descriptions-item label="循环次数">{{form.cycleTime}}</el-descriptions-item>
          <el-descriptions-item label="当前轮次">{{form.currentCycle}}</el-descriptions-item>
          <el-descriptions-item label="间隔时间，单位：分钟">{{form.cycleTimePart}}</el-descriptions-item>
          <el-descriptions-item label="轮次开始时间">{{form.dayStartTime}}</el-descriptions-item>
          <el-descriptions-item label="本轮次的开始时间">{{form.workStartTime}}</el-descriptions-item>
          <el-descriptions-item label="本轮次的结束时间">{{form.workEndTime}}</el-descriptions-item>
          <el-descriptions-item label="下次运行时间">{{form.nextRunTime}}</el-descriptions-item>
          <el-descriptions-item label="是否上框架">{{ form.isFramework === '0' ? '未上框架' : '已上框架' }}</el-descriptions-item>
          <el-descriptions-item label="上线时间">{{form.onlineTime}}</el-descriptions-item>
          <el-descriptions-item label="运行批次（按周运行1_2_3）">{{form.runBatch}}</el-descriptions-item>
        </el-descriptions>
      </div>
    </vxe-modal>

    <!--页面模板配置-->
    <vxe-modal v-model="showLayoutSet" title="配置页面布局模板" width="500" min-width="500"
               resize show-zoom esc-closable destroy-on-close>
      <vxe-form :data="layout" title-width="100" @submit="departmentLayout">
        <vxe-form-item field="layoutDeptId" title="模板级别" :item-render="{}" :title-prefix="{ message: '请选择 公司/部门/小组 以配置模板级别', icon: 'vxe-icon-question-circle-fill' }">
          <template #default="{ data }">
            <!--部门树-->
            <el-tree-select
                    v-model="data.layoutDeptId"
                    :data="deptOptions"
                    :props="{ value: 'deptId', label: 'deptName', children: 'children' }"
                    value-key="deptId"
                    placeholder="选择上级部门"
                    check-strictly
            />
          </template>
        </vxe-form-item>
        <vxe-form-item align="center" title-align="left" :span="24">
          <template #default>
            <vxe-button type="submit" status="primary">提交</vxe-button>
            <vxe-button type="reset">重置</vxe-button>
          </template>
        </vxe-form-item>
      </vxe-form>
    </vxe-modal>

    <!--排序对话框-->
    <vxe-modal v-model="showSortModal" title="排序配置" width="700" min-width="700"
               resize show-zoom esc-closable destroy-on-close>
      <el-row :gutter="10" type="flex" style="flex-wrap:wrap">
        <el-col :span="11">
          <el-card class="sort-card">
            <template #header>列信息</template>
            <draggable
                    v-model="columnSortList"
                    item-key="column"
                    :group="groupA"
                    animation="300"
                    dragClass="dragClass"
                    ghostClass="ghostClass"
                    chosenClass="chosenClass">
              <template #item="{ element }">
                <el-row justify="space-between" type="flex" align="middle" style="cursor: move;">
                  <el-col :span="4">
                    <el-icon><Rank/></el-icon>
                  </el-col>
                  <el-col :span="14">
                    {{element.column.label}}
                  </el-col>
                  <el-col :span="6">
                    <vxe-switch
                            v-model="element.sort"
                            :open-value="true" :close-value="false"
                            open-label="升序" close-label="降序"></vxe-switch>
                  </el-col>
                </el-row>
              </template>
            </draggable>
          </el-card>
        </el-col>
        <el-col :span="2">
          <Sort class="icon-mid" />
        </el-col>
        <el-col :span="11">
          <el-card>
            <template #header>排序信息</template>
            <draggable
                    v-model="selectColumnSortList"
                    item-key="column"
                    :group="groupB"
                    animation="300"
                    dragClass="dragClass"
                    ghostClass="ghostClass"
                    chosenClass="chosenClass">
              <template #item="{ element }">
                <el-row justify="space-between" type="flex" align="middle" style="cursor: move;">
                  <el-col :span="4">
                    <el-icon><Rank/></el-icon>
                  </el-col>
                  <el-col :span="14">
                    {{element.column.label}}
                  </el-col>
                  <el-col :span="6">
                    <vxe-switch
                            v-model="element.sort"
                            :open-value="true" :close-value="false"
                            open-label="升序" close-label="降序"></vxe-switch>
                  </el-col>
                </el-row>
              </template>
            </draggable>
          </el-card>
        </el-col>
      </el-row>
      <el-row justify="end"><vxe-button status="primary" @click="setSort" class="mt10">设置排序</vxe-button></el-row>
    </vxe-modal>

    <!-- 导入对话框 -->
    <vxe-modal v-model="upload.open" :title="upload.title" width="500"
               resize show-zoom esc-closable destroy-on-close>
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
        <el-icon class="el-icon--upload">
          <upload-filled/>
        </el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip text-center">
            <span>仅允许导入xls、xlsx格式文件。</span>
            <el-link type="primary" :underline="false" style="font-size:12px;vertical-align: baseline;"
                     @click="importTemplate">下载模板
            </el-link>
          </div>
        </template>
      </el-upload>
      <el-row justify="end">
        <vxe-button status="primary" @click="submitFileForm">确 定</vxe-button>
        <vxe-button @click="upload.open = false">取 消</vxe-button>
      </el-row>
    </vxe-modal>

    <el-dialog class="iframe-container" v-model="showPdf" style="width: 1000px;">
      <!--(1)image-->
      <image-preview
              height="500px;" :src="viewPdf" v-if="viewPdf.includes('.png')||viewPdf.includes('.jpg')||viewPdf.includes('.jpeg')"
      />
      <!--(2)pdf-->
      <iframe id="myIframe" width="100%" allowfullscreen="true" :src="viewPdf" height="700px" v-else-if="viewPdf.includes('.pdf')"></iframe>
      <button class="fullscreen-button" @click="toggleFullScreen">全屏</button>
    </el-dialog>
  </div>
</template>

<script setup name="ProMonitor">
import {
  listProMonitor,
  getProMonitor,
  delProMonitor,
  addProMonitor,
  updateProMonitor,
  delFile,
  fileAdd,
  listSelectProInfo,
  submitUserMaintain,
  listSelectNodeDetail
} from '@//api/system/proMonitor'
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from "vuedraggable";

import {getlayout, saveLayoutDept, saveLayoutPersonal} from "@//api/system/layout"
import {getCurrentInstance, nextTick, onMounted, onBeforeUnmount, reactive, ref, toRefs} from "vue";
import {getDept, listDept} from "@//api/system/dept";
import {getToken} from "@//utils/auth";
import { getFileUrl } from "@//file/awsFile";
import { filedownload } from "@//api/system/user";

const { proxy } = getCurrentInstance();
const tableRef = ref();
const toolbarRef = ref();
const { rpa_deal_type, rpa_formal_flg, rpa_dept, is_framework,rpa_node_status,rpa_lock_flg} = proxy.useDict('rpa_deal_type', 'rpa_formal_flg', 'rpa_dept','is_framework','rpa_node_status','rpa_lock_flg');
const proMonitorList = ref([]);
const open = ref(false);
const openScheManage = ref(false);
const loading = ref(true);
const showSearch = ref(false);
const single = ref(true);
const multiple = ref(true);
const fileList = ref([]);
const total = ref(0);
const title = ref("");
const showDetail = ref(false);
const headers = ref({ Authorization: 'Bearer ' + getToken() })
const viewPdf = ref('');
const showPdf = ref(false);
const dialogVisible= ref(false);
//控制新增不需要看见项目code，而修改需要看见项目code
const isAdd = ref(false);
// 显隐列相关配置
const showLayoutSet = ref(false);
//内部表展示用
const columnList2 = ref([]);
// 列信息
const columnList = ref([

  {
    label: '项目名称',
    prop: "projectName",
    width: "200",
    visible: true
  },
  {
    label: '数字员工',
    prop: "digitalEmployees",
    width: "200",
    visible: true
  },
  {
    label: '项目code',
    prop: "projectCode",
    width: "200",
    visible: true
  },
  {
    label: 'RPA名称',
    prop: "rpaName",
    width: "200",
    visible: true
  },
  {
    label: '部门',
    prop: "department",
    width: "200",
    visible: true
  },
  {
    label: '业务',
    prop: "business",
    width: "200",
    visible: true
  },
  {
    label: '运行机器',
    prop: "useMachine",
    width: "200",
    visible: true
  },
  {
    label: 'bat文件路径',
    prop: "batPath",
    width: "200",
    visible: true
  },
  {
    label: '系统',
    prop: "projectSystem",
    width: "200",
    visible: true
  },
  {
    label: '项目最大运行时间',
    prop: "projectHighTime",
    width: "200",
    visible: true
  },
  {
    label: '处理类型',
    prop: "dealType",
    width: "200",
    visible: true
  },
  {
    label: '正式运行环境标识',
    prop: "formalFlg",
    width: "200",
    visible: true
  },
  {
    label: '输出路径',
    prop: "outputPan",
    width: "200",
    visible: true
  },
  {
    label: '跟进事务表名称',
    prop: "transactionDtName",
    width: "200",
    visible: true
  },
  {
    label: '跟进事务表运行ID列名',
    prop: "transactionIdName",
    width: "200",
    visible: true
  },
  {
    label: '备注',
    prop: "remark",
    width: "200",
    visible: true
  },
  {
    label: '删除标志',
    prop: "delFlg",
    width: "200",
    visible: true
  },
  {
    label: '是否删除',
    prop: "isDeleted",
    width: "200",
    visible: true
  },
  {
    label: '开发者',
    prop: "projectDevolep",
    width: "200",
    visible: true
  },
  {
    label: '上线时间',
    prop: "onlineTime",
    width: "200",
    visible: true
  },
  {
    label: '是否上框架',
    prop: "isFramework",
    width: "200",
    visible: true
  },
  {
    label: 'RPA文档地址',
    prop: "fileUrl",
    width: "200",
    visible: true
  },
  {
    label: '运行批次',
    prop: "runBatch",
    width: "200",
    visible: true
  },
]);
// 用户导入参数
const upload = reactive({
  // 是否显示弹出层（用户导入）
  open: false,
  // 弹出层标题（用户导入）
  title: "",
  // 是否禁用上传
  isUploading: false,
  // 是否更新已经存在的用户数据
  updateSupport: 0,
  // 设置上传的请求头部
  headers: { Authorization: "Bearer " + getToken() },
  // 上传的地址
  url: import.meta.env.VITE_APP_BASE_API + "/fop-system/proMonitor/importData"
});
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    projectName: null,
    projectCode: null,
    rpaName: null,
    department: null,
    business: null,
    useMachine: null,
    batPath: null,
    projectSystem: null,
    dealType: null,
    formalFlg: null,
    outputPan: null,
    transactionDtName: null,
    transactionIdName: null,
    transactionNumber:null,
    delFlg: null,
    fileUrl: null,
    projectDevolep:null,
    digitalEmployees:null,
    projectHighTime:null,
    classType: null,
    cycleTime: null,
    currentCycle: null,
    cycleTimePart: null,
    dayStartTime: null,
    workStartTime: null,
    workEndTime: null,
    nextRunTime: null,
    onlineTime: null,
    isFramework: null,
    runBatch: null
  },
  formRules: {
    projectName: [
      { required: true, message: "项目名称不能为空"}
    ],
    projectCode: [
      { required: true, message: "项目code不能为空"}
    ],
    department: [
      { required: true, message: "部门不能为空"}
    ],
    useMachine: [
      { required: true, message: "运行机器不能为空"}
    ],
    projectSystem: [
      { required: true, message: "系统不能为空"}
    ],
    dealType: [
      { required: true, message: "处理类型不能为空"}
    ],
    delFlg: [
      { required: true, message: "删除标志不能为空"}
    ],
  }
});
const { queryParams, form, formRules } = toRefs(data);

/**
 * 方法
 */
nextTick(() => {
  // 将表格和工具栏进行关联
  const $table = tableRef.value
  const $toolbar = toolbarRef.value
  if ($table && $toolbar) {
    $table.connect($toolbar)
  }
})

// 表格选中事件
const checkedRows = ref([])
function checkboxChange() {
  checkedRows.value = tableRef.value.getCheckboxRecords()
  single.value = checkedRows.value.length !== 1;
  multiple.value = !checkedRows.value.length;
}
function resetSingleMultiple(){
  single.value = true
  multiple.value = true
}
function selectAllCheckboxChange(checked) {
  checkedRows.value = checked.records
  single.value = checkedRows.value.length !== 1;
  multiple.value = !checkedRows.value.length;
}
// 初始化页面布局
function initLayout() {
  getlayout("system_proMonitor").then(res => {
    //查询到了用户自定义布局
    if (res.msg !== null && res.msg !== undefined) {
      // 将布局json赋值给checkedColumnList
      let list = JSON.parse(res.msg);
      // 检查是否有后来新加的列
      for (let i = 0; i < columnList.value.length; i += 1) {
        if (list.some((item) => item.prop === columnList.value[i].prop) === false) {
          list.push(columnList.value[i])
        }
      }
      columnList.value = list;
    }
    //未查询到用户自定义布局，用原始布局即可
    initColumnSort();
  })
}
// 个人级别布局
function personalLayout() {
  saveLayoutPersonal(JSON.stringify(columnList.value), "system_proMonitor").then(() => {
    VXETable.modal.message({ content: '个人布局保存成功', status: 'success' })
    showLayoutSet.value = false;
  }).catch((error)=>{
    // 提交失败后，建议用confirm框提示
    VXETable.modal.confirm({ content: error, status: 'error' })
  })
  initColumnSort();

}
// 部门级别布局
const deptOptions = ref([]);
const layout = reactive({
  //布局模板对应的部门
  layoutDeptId:null
})
function handleLayoutSet() {
  showLayoutSet.value = true;
  listDept().then(response => {
    deptOptions.value = proxy.handleTree(response.data, "deptId");
  });
}
function departmentLayout() {
  getDept(layout.layoutDeptId).then(res => {
    VXETable.modal.confirm("模板配置层级为 " + res.data.deptName).then(() => {
      //发送配置到后端
      saveLayoutDept(JSON.stringify(columnList.value), "system_proMonitor", layout.layoutDeptId).then(() => {
        VXETable.modal.message({ content: '部门布局保存成功', status: 'success' })
        showLayoutSet.value = false;
      }).catch((error)=>{
        // 提交失败后，建议用confirm框提示
        VXETable.modal.confirm({ content: error, status: 'error' })
        showLayoutSet.value = false;
      })
    })
  })
  initColumnSort();

}
// 列顺序拖拽后的事件
const getEend = () => {
  loading.value = true
  // console.log(columnList.value);
  loading.value = false
}

// 表头筛选功能
const filterOptions = ref([
  { data: '' }
])
const filterMethod = ({ option, row, column }) => {
  if (option.data) {
    return XEUtils.toValueString(row[column.field])
            .toUpperCase()
            .includes(option.data.toUpperCase())
  }
  return true
}
const confirmFilterEvent = (option) => {
  const $table = tableRef.value
  if ($table) {
    // 设置为选中状态
    // eslint-disable-next-line no-param-reassign
    option.checked = true
    // 修改条件之后，需要手动调用 updateData 处理表格数据
    $table.updateData()
  }
}

const clearSelected = () => {
  // 清空选择框
  tableRef.value.clearCheckboxRow()
}

// 集中排序功能
const groupA = ref({
  name:'site',
  pull:true, //可以拖入
  put:true//可以拖出
})
const groupB = ref({
  name:'site',
  pull:true,
  put:true
})
const showSortModal = ref(false)
const columnSortList = ref([])
const selectColumnSortList = ref([])
function onClickSort(){
  showSortModal.value = true;
}
function initColumnSort(){
  columnSortList.value = []
  columnList.value.forEach(item => {
    if (item.visible === true) {
      columnSortList.value.push({
        column: item,
        sort: true
      })
    }
  })
}
// 设置排序按钮
function setSort(){
  const $table = tableRef.value;
  let sortList = []
  // 清除之前排序状态
  $table.clearSort()
  // 设置排序
  selectColumnSortList.value.forEach(item => {
    sortList.push({
      field: item.column.prop,
      order: item.sort?'asc':'desc'
    })
  })
  // console.log('sortList', sortList)
  $table.sort(sortList)
  showSortModal.value = false
}

function end() {
  dialogVisible.value = false
}

// 查询列表
function getList() {
  loading.value = true;
  // 重刷一遍single和multiple
  resetSingleMultiple();
  // 清空表格选择框
  clearSelected()
  listProMonitor(queryParams.value).then(response => {
    proMonitorList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

// 表单重置
function reset() {
  form.value = {
    projectId: null,
    projectName: null,
    projectCode: null,
    rpaName: null,
    department: null,
    business: null,
    useMachine: null,
    batPath: null,
    projectSystem: null,
    dealType: null,
    formalFlg: null,
    outputPan: null,
    transactionDtName: null,
    transactionIdName: null,
    transactionNumber:null,
    remark: null,
    delFlg: null,
    createBy: null,
    updateBy: null,
    createTime: null,
    updateTime: null,
    isDeleted: null,
    fileUrl: null,
    projectDevolep:null,
    digitalEmployees:null,
    projectHighTime:null,
    classType: null,
    cycleTime: null,
    currentCycle: null,
    cycleTimePart: null,
    dayStartTime: null,
    workStartTime: null,
    workEndTime: null,
    nextRunTime: null,
    onlineTime: null,
    isFramework: null,
    runBatch: null
  };
}
// 搜索按钮操作
function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}
// 重置按钮操作
function resetQuery() {
  handleQuery();
}
// 新增按钮操作
function handleAdd() {
  reset();
  open.value = true;
  isAdd.value=false;
  title.value = "添加机器人监控平台";
}
// 修改按钮操作
function handleUpdate(row) {
  reset();
  const projectId = row.projectId || checkedRows.value.map(item => item.projectId)
  getProMonitor(projectId).then(response => {
    form.value = response.data;
    open.value = true;
    isAdd.value=true;
    title.value = "修改机器人监控平台";
  });
}
//排班管理操作
function handleUpdateScheManage(row) {
  reset();
  const projectId = row.projectId || checkedRows.value.map(item => item.projectId)
  getProMonitor(projectId).then(response => {
    form.value = response.data;
    openScheManage.value = true;
    title.value = "排班管理";
  });
}
//用户自助维护操作
const openUserMain= ref(false)
const showInnerTable= ref(false)
const innerTableData = ref([]);
function updateUserMaintain(row) {
  reset();
  const projectId = row.projectId || checkedRows.value.map(item => item.projectId)
  getProMonitor(projectId).then(response => {
    form.value = response.data;
    openUserMain.value=true;
  });
}

// 表单提交功能
const submitLoading = ref()
//原来的用法
function submitForm() {
  submitLoading.value = true
  if (form.value.projectId != null) {//修改用的方法
    const data = []
    for (let i = 0; i < fileList.value.length; i++) {
      data.push({
        fileUrl: JSON.stringify(fileList.value[i])
      })
    }
    form.value.ProInfos = data
    updateProMonitor(form.value).then(() => {
      VXETable.modal.message({ content: "信息修改成功", status: 'success' });
      isAdd.value = false;
      fileList.value = []
      getList();
    }).catch((error) => {
      VXETable.modal.confirm({ content: error, status: 'error' });
    })
    const dataArray = []
    for (let i = 0; i < fileList.value.length; i++) {
      dataArray.push({
        projectId: form.value.projectId,
        fileUrl: JSON.stringify(fileList.value[i]),
      })
    }
    fileAdd(dataArray).then(r => {
      open.value = false;
      openScheManage.value = false;
      VXETable.modal.message({content:"文件提交成功", status:'success'});
      getList();
    })
  } else {//新增用的方法
    const data = []
    for (let i = 0; i < fileList.value.length; i++) {
      data.push({
        fileUrl: JSON.stringify(fileList.value[i])
      })
    }
    form.value.ProInfos = data
    addProMonitor(form.value).then(() => {
      VXETable.modal.message({ content: "信息新增成功", status: 'success' });
      isAdd.value = false;
      fileList.value = []
      getList();
      open.value = false;
      openScheManage.value = false;
    }).catch((error) => {
      VXETable.modal.confirm({ content: error, status: 'error' });
    })
  }
}



// 删除按钮操作
function handleDelete(row) {
  const ids = row.id || checkedRows.value.map(item => item.projectId);
  VXETable.modal.confirm('是否确认删除').then(function (result) {
    if (result === 'confirm') {
      VXETable.modal.message({content:"删除成功",status:'success'});
      return delProMonitor(ids);
    }else {
      // 用户点击取消
      VXETable.modal.message({ content: "删除取消", status: 'warning' });
      return false; // 返回 false 表示取消
    }
  }).then(() => {
    getList();
  }).catch((error) => {
    VXETable.modal.confirm({content:error,status:'error'});
  });
}

//按行下载文件
function  filedownloads(f) {
  const data = (JSON).parse(f.fileUrl)
  filedownload(data).then((response) => {
    const url = window.URL.createObjectURL(new Blob([response]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', data.name)
    document.body.appendChild(link)
    link.click()
  })
}
// 导出按钮操作
function handleExport() {
  proxy.download('fop-system/proMonitor/export', {
    ...queryParams.value
  }, `机器人监控平台_${new Date().getTime()}.xlsx`)
}

// 查看详情
function onOpenDetail(row){
  reset();
  const id = row.id || checkedRows.value.map(item => item.projectId)
  getProMonitor(id).then(response => {
    form.value = response.data;
    showDetail.value = true;
  });
}

// 导入按钮操作
function handleImport() {
  upload.title = "机器人监控平台导入";
  upload.open = true;
}
// 下载模板操作
function importTemplate() {
  proxy.download("fop-system/proMonitor/importTemplate", {
  }, `ProMonitor_template_${new Date().getTime()}.xlsx`);
}
// 文件上传中处理
const handleFileUploadProgress = () => {
  upload.isUploading = true;
}
// 文件上传成功处理
const handleFileSuccess = (response, file) => {
  upload.open = false;
  upload.isUploading = false;
  proxy.$refs["uploadRef"].handleRemove(file);
  proxy.$alert("<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" + response.msg + "</div>", "导入结果", { dangerouslyUseHTMLString: true });
  getList();
}
// 提交上传文件
function submitFileForm() {
  proxy.$refs["uploadRef"].submit();
}

// 表格高度动态变化
const tableHeight = ref(500)
const calculateFirstSectionHeight = () => {
  // 获取当前窗口的高度
  const windowHeight = window.innerHeight;
  // 偏移量，即需要减去的像素值
  const offset = 250;
  // 转换为字符串，并添加单位 'px'，将
  tableHeight.value = `${windowHeight - offset}px`;
  // 打印高度
  // console.log(tableHeight.value);
}
//文件提交格式
function handleSuccess(response) {
  console.log('response', response.data);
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
  console.log(fileList.value)
}


function viewPdfs(data) {
  viewPdf.value = ''
  const uri = (JSON).parse(data.fileUrl)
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

function del(data) {
  if (confirm('你确定要删除这个条目吗?')) {
    form.value.ProInfos = form.value.ProInfos.filter(item => item.id !== data.id);
    delFile(data.id).then(r => {
      getProMonitor(data.projectId).then(response => {
        form.value = response.data;
      }).catch(error => {
        console.error('获取通知失败:', error);
      });
    }).catch(error => {
      console.error('删除文件失败:', error);
    });
  } else {
  }
}


const downFile = () => {
  console.log()
  const urls = checkedRows.value
  for (let i = 0; i < urls.length; i++) {
    const data = (JSON).parse(urls[i].fileUrl)
    filedownload(data).then((response) => {
      const url = window.URL.createObjectURL(new Blob([response]))
      const link = document.createElement('a')
      link.href = url
      link.setAttribute('download', urls[i].createBy +"-"+urls[i].type+"-"+data.name)
      document.body.appendChild(link)
      link.click()
    })
  }
}

//点击显示详细的超链接
function handleLook(row) {
  reset();
  const id = row.projectId || checkedRows.value.map(item => item.projectId)
  getProMonitor(id).then(response => {
    form.value = response.data;
    showDetail.value = true;
  });
}

function closeUserMain(){
  showInnerTable.value = false;
  openUserMain.value = false;
  innerTableData.value = null;
}
// 用户自主维护，点击按钮后，显示内部表格
function handleInnerTableSearch() {
  showInnerTable.value = true; // 显示内部表格

  // 获取表单中的数据
  const { transactionDtName, transactionIdName, transactionNumber, projectName } = form.value;

  // 检查必填字段是否为空
  if (!transactionDtName || !transactionIdName || !transactionNumber || !projectName) {
    VXETable.modal.message({ content: '缺少必填项', status: 'warning' });
    return;
  }

  // 调用后端 API 进行查询
  listSelectProInfo({ transactionDtName, transactionIdName, transactionNumber })
          .then(response => {
            // 将查询结果赋值给 innerTableData
            console.log('查询结果:', response.data);
            innerTableData.value = response.data;

            // 对 innerTableData 按节点编号排序
            innerTableData.value.sort((a, b) => {
              const nodeA = parseInt(a.node.split('node')[1].split('_state')[0], 10);
              const nodeB = parseInt(b.node.split('node')[1].split('_state')[0], 10);
              return nodeA - nodeB;
            });

            // 动态生成列
            if (innerTableData.value.length > 0) {
              const firstRow = innerTableData.value[0];
              const nodeStateKeys = Object.keys(firstRow)
                      .filter(key => key.startsWith('node') && key.endsWith('_state'))
                      .sort((a, b) => {
                        const nodeA = parseInt(a.split('node')[1].split('_state')[0], 10);
                        const nodeB = parseInt(b.split('node')[1].split('_state')[0], 10);
                        return nodeA - nodeB;
                      });

              // 确保 nodeStateKeys 存在
              if (!nodeStateKeys || nodeStateKeys.length === 0) {
                VXETable.modal.message({ content: '未找到有效的节点状态字段', status: 'error' });
                return;
              }

              // 获取节点详细信息
              listSelectNodeDetail({ projectName })
                      .then(nodeResponse => {
                        console.log('查询结果:', nodeResponse.data);

                        // 假设 nodeResponse.data 是一个数组，且只有一个对象
                        const nodeDetails = nodeResponse.data[0];

                        // 确保 nodeDetails 存在
                        if (!nodeDetails) {
                          VXETable.modal.message({ content: '未找到节点详细信息', status: 'error' });
                          return;
                        }

                        const columnWidth = 100 / (nodeStateKeys.length + 1); // 计算每列的宽度百分比

                        const nodeStateColumns = nodeStateKeys.map(key => ({
                          field: key,
                          title: nodeDetails[key] || nodeStateLabels[key] || key, // 使用节点详细信息生成列名，如果没有则使用预定义映射关系，再没有则使用原始键名
                          width: `${columnWidth.toFixed(2)}%`, // 设置宽度为百分比
                          visible: true
                        }));

                        // 添加 lock_flg 列
                        const lockFlgColumn = {
                          field: 'lock_flg',
                          title: '是否锁定',
                          width: `${columnWidth.toFixed(2)}%`,
                          visible: true
                        };

                        columnList2.value = [...nodeStateColumns, lockFlgColumn];

                        // 显示表格
                        showInnerTable.value = true;
                      })
                      .catch(error => {
                        VXETable.modal.confirm({ content: error, status: 'error' });
                      });
            } else {
              VXETable.modal.message({ content: '查询结果为空或格式不正确', status: 'error' });
            }
          })
          .catch(error => {
            VXETable.modal.confirm({ content: error, status: 'error' });
          });
}



// 提交按钮点击事件
function handleUpdateUserMain() {
  // 获取表单中的数据
  const { transactionDtName, transactionIdName, transactionNumber } = form.value;

  // 检查必填字段是否为空
  if (!transactionDtName || !transactionIdName || !transactionNumber) {
    VXETable.modal.message({ content: '请填写单据号', status: 'warning' });
    return;
  }

  // 获取表格中的 node0X_state 的值和名称
  const tableData = innerTableData.value;
  const nodeData = [];

  tableData.forEach(row => {
    Object.keys(row).forEach(key => {
      if ((key.startsWith('node') && key.endsWith('_state'))|| key==='lock_flg') {
        nodeData.push({ [key]: row[key] });
      }
    });
  });

  // 合并数据
  const dataToSend = {
    transactionDtName,
    transactionIdName,
    transactionNumber,
    nodeData
  };

  console.log('提交的数据:', dataToSend);
  // 调用后端 API 进行提交
  submitUserMaintain(dataToSend)
          .then(response => {
            VXETable.modal.message({ content: '提交成功', status: 'success' });
            closeUserMain();
          })
          .catch(error => {
            VXETable.modal.confirm({ content: error, status: 'error' });
          });
}


onMounted(() => {
  // 初始化自定义布局
  initLayout();
  // 获取数据
  getList();
  // 调用 calculateFirstSectionHeight 函数来计算并更新第一部分的 高
  calculateFirstSectionHeight();
  // 使用 window.addEventListener 监听窗口大小变化事件，在窗口大小发生变化时自动重新计算和更新第一部分的高度。
  window.addEventListener('resize', calculateFirstSectionHeight);
})

onBeforeUnmount(() => {
  // 取消监听窗口大小变化事件，以避免出现内存泄漏。
  window.removeEventListener('resize', calculateFirstSectionHeight);
})

</script>

<style lang='scss' scoped>
/* 滚动条样式 */
.mytable-scrollbar ::-webkit-scrollbar {
  width: 10px;
  height: 10px;
}
.mytable-scrollbar ::-webkit-scrollbar-track {
  background-color: #ffffff;
}
.mytable-scrollbar ::-webkit-scrollbar-thumb {
  background-color: #bfbfbf;
  border-radius: 5px;
  border: 1px solid #f1f1f1;
  box-shadow: inset 0 0 6px rgba(0, 0, 0, 0.3);
}
.mytable-scrollbar ::-webkit-scrollbar-thumb:hover {
  background-color: #a8a8a8;
}
.mytable-scrollbar ::-webkit-scrollbar-thumb:active {
  background-color: #787878;
}
.mytable-scrollbar ::-webkit-scrollbar-corner {
  background-color: #ffffff;
}
:deep(.vxe-toolbar .vxe-tools--wrapper) {
  flex-wrap: wrap;
  margin-right: 12px;
}

.tool-item{
  margin-left: 12px;
}

.checkbox_overflow{
  overflow: scroll;
  max-height: 200px;
  overflow-x: hidden;
  margin-bottom: 15px;
  .checkbox_item{
    margin-left: 10px;
  }
}

:deep(.el-descriptions__label.el-descriptions__cell.is-bordered-label) {
  width: 130px;
}

.item{
  height: 23px;
  //display: flex;
  //align-items: center;
  //justify-content: space-between;
}
.item:hover{
  background-color: #fdfdfd;
  cursor: move;
}
.item+.item{
  border-top:none ;
  //margin-top: 6px;
}
/*定义要拖拽元素的样式*/
.chosenClass{
  background-color: #87CEFA !important;
  opacity: 1!important;
}
.sort-card{
  height:385px;
  overflow-y: auto;
}
.icon-mid{
  width: 3em;
  height: 3em;
  margin: 20px 0 0 5px;
  -webkit-transform:rotate(-90deg);
}
.attachment-button {
  font-weight: bold; /* 加粗字体 */
  color: #ff6347; /* 设置字体颜色为番茄红 */
}
.attachment-button .vxe-button--icon {
  font-size: 1.2em; /* 放大图标 */
}
.upload-file-large {
  width: 90%;
  margin: 0 auto; /* 可选：使上传框居中 */
}
</style>