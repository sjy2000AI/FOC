<template>
  <div class="app-container">
    <!--查询表单-->
    <vxe-form :data="queryParams" v-show="showSearch" title-align="right" title-width="100" @submit="handleQuery" @reset="resetQuery">
      <vxe-form-item title="模块描述" field="moduleDesc" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.moduleDesc"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="登记月份" field="regMonth" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.regMonth"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="问题一类" field="reasonFirst" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-select v-model="data.reasonFirst" placeholder="请选择" clearable>
            <vxe-option
                    v-for="dict in rpa_reason_first"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.value"/>
          </vxe-select>
        </template>
      </vxe-form-item>
      <vxe-form-item title="问题二类" field="reasonSecond" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-select v-model="data.reasonSecond" placeholder="请选择" clearable>
            <vxe-option
                    v-for="dict in jira_reason_second"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.value"/>
          </vxe-select>
        </template>
      </vxe-form-item>
      <vxe-form-item title="问题小类" field="reasonThird" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.reasonThird"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="项目名称" field="projectName" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.projectName"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="原因" field="reason" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.reason"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="原因描述" field="reasonDesc" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.reasonDesc"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="解决方案" field="solutionDesc" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.solutionDesc"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="待办描述" field="pendingDesc" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.pendingDesc"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="方案分析" field="solutionAnalysis" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.solutionAnalysis"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="jira单号" field="jiraNumber" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.jiraNumber"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="jira状态" field="jiraState" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-select v-model="data.jiraState" placeholder="请选择" clearable>
            <vxe-option
                    v-for="dict in jira_state"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.value"/>
          </vxe-select>
        </template>
      </vxe-form-item>
      <vxe-form-item title="开始时间" field="jiraStartTime" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input v-model="data.jiraStartTime" placeholder="日期选择" type="datetime"></vxe-input>
        </template>
      </vxe-form-item>
      <vxe-form-item title="结束时间" field="jiraEndTime" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input v-model="data.jiraEndTime" placeholder="日期选择" type="datetime"></vxe-input>
        </template>
      </vxe-form-item>
      <vxe-form-item title="跟进人" field="followUper" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.followUper"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="系统模块" field="systemModule" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.systemModule"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="运行机器" field="runMachine" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.runMachine"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="原运行名称" field="runName" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.runName"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="是否为系统问题" field="isSystemReason" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-select v-model="data.isSystemReason" placeholder="请选择" clearable>
            <vxe-option
                    v-for="dict in common_isnot"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.value"/>
          </vxe-select>
        </template>
      </vxe-form-item>
      <vxe-form-item title="创建时间" field="jiraCreateTime" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input v-model="data.jiraCreateTime" placeholder="日期选择" type="datetime"></vxe-input>
        </template>
      </vxe-form-item>
      <vxe-form-item title="关闭时间" field="jiraCloseTime" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input v-model="data.jiraCloseTime" placeholder="日期选择" type="datetime"></vxe-input>
        </template>
      </vxe-form-item>
      <vxe-form-item title="是否优化" field="isOptimize" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-select v-model="data.isOptimize" placeholder="请选择" clearable>
            <vxe-option
                    v-for="dict in common_isnot"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.value"/>
          </vxe-select>
        </template>
      </vxe-form-item>
      <vxe-form-item title="单据状态" field="jiraFlag" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.jiraFlag"
                  placeholder="输入数字0 默认，1 是业务修改 2 是存档"
                  clearable
                  @keyup.enter="handleQuery"
          />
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
                    v-hasPermi="['system:jiralist:add']"
            >新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
                    type="success"
                    plain
                    icon="Edit"
                    :disabled="single"
                    @click="handleUpdateBussiness"
                    v-hasPermi="['system:jiralist:editBussiness']"
            >业务修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
                    type="success"
                    plain
                    icon="Edit"
                    :disabled="single"
                    @click="handleUpdate"
                    v-hasPermi="['system:jiralist:edit']"
            >开发修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
                    type="danger"
                    plain
                    icon="Delete"
                    :disabled="multiple"
                    @click="handleDelete"
                    v-hasPermi="['system:jiralist:remove']"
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
                    type="danger"
                    plain
                    icon="Edit"
                    :disabled="multiple"
                    @click="pigeonhole"
                    v-hasPermi="['system:jiralist:pigeonhole']"
            >归档</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
                    class="color-change"
                    plain
                    icon="Edit"
                    @click="openShowSearchModal"
                    v-hasPermi="['system:jiralist:pullData']"
            >拉取数据</el-button>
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
                  v-hasPermi="['system:jiralist:import']"
          />
        </el-tooltip>
        <!--导出-->
        <el-tooltip effect="dark" :content="'导出'" placement="top">
          <vxe-button
                  class="tool-item"
                  circle
                  icon="vxe-icon-download"
                  @click="handleExport"
                  v-hasPermi="['system:jiralist:export']"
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
            :data="jiralistList"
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
          <template #default="{ row }" v-if="column.prop === 'jiraFlag'">
            <span v-if="row[column.prop] === '0'" style="color: #382ec1">开发确认</span>
            <span v-else-if="row[column.prop] === '1'" style="color: #20c54f">业务确认</span>
            <span v-else-if="row[column.prop] === '2'" style="color: #ff0026">已存档</span>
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
    <vxe-modal v-model="open" :title="title" width="1000" height="80%"
               resize esc-closable destroy-on-close show-zoom>
      <template #default>
        <div style="max-height: 100%; overflow-y: auto;">
          <vxe-form :data="form" :rules="formRules" title-align="center" title-width="100" @submit="submitForm" title-overflow="tooltip">
            <vxe-form-item field="moduleDesc" title="模块描述" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.moduleDesc" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="regMonth" title="登记月份" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.regMonth" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="reasonFirst" title="问题一类" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-select v-model="data.reasonFirst" placeholder="请选择" clearable>
                  <vxe-option
                          v-for="dict in rpa_reason_first"
                          :key="dict.value"
                          :label="dict.label"
                          :value="dict.value"
                  />
                </vxe-select>
              </template>
            </vxe-form-item>
            <vxe-form-item field="reasonSecond" title="问题二类" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-select v-model="data.reasonSecond" placeholder="请选择" clearable>
                  <vxe-option
                          v-for="dict in jira_reason_second"
                          :key="dict.value"
                          :label="dict.label"
                          :value="dict.value"
                  />
                </vxe-select>
              </template>
            </vxe-form-item>
            <vxe-form-item field="reasonThird" title="问题小类" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.reasonThird" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="reasonOverview" title="问题概述" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.reasonOverview" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="projectName" title="项目名称" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.projectName" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="reason" title="原因" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.reason" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="reasonDesc" title="原因描述" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.reasonDesc" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="solutionDesc" title="解决方案" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.solutionDesc" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="pendingDesc" title="待办描述" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.pendingDesc" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="solutionAnalysis" title="方案分析" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.solutionAnalysis" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item :span="24" :item-render="{}">
              <el-divider></el-divider>
            </vxe-form-item>
            <vxe-form-item field="jiraNumber" title="jira单号" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.jiraNumber" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="jiraStartTime" title="开始时间" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.jiraStartTime" placeholder="日期选择" type="datetime"></vxe-input>
              </template>
            </vxe-form-item>
            <vxe-form-item field="jiraState" title="jira状态" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-select v-model="data.jiraState" placeholder="请选择" clearable>
                  <vxe-option
                          v-for="dict in jira_state"
                          :key="dict.value"
                          :label="dict.label"
                          :value="dict.value"
                  />
                </vxe-select>
              </template>
            </vxe-form-item>
            <vxe-form-item field="jiraEndTime" title="结束时间" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.jiraEndTime" placeholder="日期选择" type="datetime"></vxe-input>
              </template>
            </vxe-form-item>
            <vxe-form-item field="followUper" title="跟进人" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.followUper" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="systemModule" title="系统模块" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.systemModule" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="runMachine" title="运行机器" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.runMachine" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="runName" title="原运行名称" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.runName" placeholder="请输入"/>
              </template>
            </vxe-form-item>
            <vxe-form-item field="isSystemReason" title="是否为系统问题" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-select v-model="data.isSystemReason" placeholder="请选择" clearable>
                  <vxe-option
                          v-for="dict in common_isnot"
                          :key="dict.value"
                          :label="dict.label"
                          :value="dict.value"
                  />
                </vxe-select>
              </template>
            </vxe-form-item>
            <vxe-form-item field="jiraCreateTime" title="创建时间" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.jiraCreateTime" placeholder="日期选择" type="datetime"></vxe-input>
              </template>
            </vxe-form-item>
            <vxe-form-item field="jiraCloseTime" title="关闭时间" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.jiraCloseTime" placeholder="日期选择" type="datetime"></vxe-input>
              </template>
            </vxe-form-item>
            <vxe-form-item field="isOptimize" title="是否优化" :span="8" :item-render="{}">
              <template #default="{ data }">
                <vxe-select v-model="data.isOptimize" placeholder="请选择" clearable>
                  <vxe-option
                          v-for="dict in common_isnot"
                          :key="dict.value"
                          :label="dict.label"
                          :value="dict.value"
                  />
                </vxe-select>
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

    <!-- 拉取数据表格 -->
    <vxe-modal v-model="showSearchModal" title="请输入搜索语句" width="800" height="500"
               resize esc-closable destroy-on-close show-zoom>
      <template #default>
        <div style="max-height: 100%; overflow-y: auto;">
          <vxe-form :data="jql" title-align="center" title-width="100" @submit="pullData" title-overflow="tooltip">
            <vxe-form-item field="value" title="搜索语句" :span="24" :item-render="{}">
              <template #default="{ data }">
<!--                <vxe-input v-model="data.value"-->
<!--                           placeholder="project = CNEPM AND status != closed AND status != Canceled AND created >= 2025-01-01 ORDER BY summary DESC, updated DESC"-->
<!--                           clearable  style="width: 100%; height: 60px; white-space: pre-wrap; word-wrap: break-word;"/>-->
                <vxe-textarea v-model="data.value"
                              placeholder="project = CNEPM AND resolution = Unresolved  AND (assignee in (EMPTY) OR (issuetype ='Sub-task for approval'  AND  assignee in ('CN MIS Team'))) AND cf[10405] not in (OA-flow)"
                              clearable
                              resize="both"                          style="width: 100%; height: 100px;" />
              </template>
            </vxe-form-item>
            <vxe-form-item align="center" title-align="left" :span="24">
              <template #default>
                <vxe-button type="submit" status="primary">确认</vxe-button>
              </template>
            </vxe-form-item>
          </vxe-form>
        </div>
      </template>
    </vxe-modal>


    <!-- 查看详细信息 -->
    <vxe-modal v-model="showDetail" title="详细信息" width="80%" height="80%" min-width="800" min-height="400"
               resize show-zoom esc-closable destroy-on-close>
      <div style="height: 100%; overflow-y: auto;">
        <el-descriptions :column="2" border>
          <template #title>
            <span class="drawer-title">详细信息</span>
          </template>
          <el-descriptions-item label="模块描述">{{form.moduleDesc}}</el-descriptions-item>
          <el-descriptions-item label="登记月份">{{form.regMonth}}</el-descriptions-item>
          <el-descriptions-item label="问题一类">{{form.reasonFirst}}</el-descriptions-item>
          <el-descriptions-item label="问题二类">{{form.reasonSecond}}</el-descriptions-item>
          <el-descriptions-item label="问题小类">{{form.reasonThird}}</el-descriptions-item>
          <el-descriptions-item label="问题概述">{{form.reasonOverview}}</el-descriptions-item>
          <el-descriptions-item label="项目名称">{{form.projectName}}</el-descriptions-item>
          <el-descriptions-item label="原因">{{form.reason}}</el-descriptions-item>
          <el-descriptions-item label="原因描述">{{form.reasonDesc}}</el-descriptions-item>
          <el-descriptions-item label="解决方案">{{form.solutionDesc}}</el-descriptions-item>
          <el-descriptions-item label="待办描述">{{form.pendingDesc}}</el-descriptions-item>
          <el-descriptions-item label="方案分析">{{form.solutionAnalysis}}</el-descriptions-item>
          <el-descriptions-item label="jira单号">{{form.jiraNumber}}</el-descriptions-item>
          <el-descriptions-item label="jira状态">{{form.jiraState}}</el-descriptions-item>
          <el-descriptions-item label="开始时间">{{form.jiraStartTime}}</el-descriptions-item>
          <el-descriptions-item label="结束时间">{{form.jiraEndTime}}</el-descriptions-item>
          <el-descriptions-item label="跟进人">{{form.followUper}}</el-descriptions-item>
          <el-descriptions-item label="系统模块">{{form.systemModule}}</el-descriptions-item>
          <el-descriptions-item label="运行机器">{{form.runMachine}}</el-descriptions-item>
          <el-descriptions-item label="原运行名称">{{form.runName}}</el-descriptions-item>
          <el-descriptions-item label="是否为系统问题">{{form.isSystemReason}}</el-descriptions-item>
          <el-descriptions-item label="是否优化">{{ form.isOptimize === '0' ? '是' : '否' }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{form.jiraCreateTime}}</el-descriptions-item>
          <el-descriptions-item label="关闭时间">{{form.jiraCloseTime}}</el-descriptions-item>
          <el-descriptions-item label="单据状态">
            {{ form.jiraFlag === 0 ? '默认' : form.jiraFlag === 1 ? '业务修改' : '存档' }}
          </el-descriptions-item>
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
  </div>
</template>

<script setup name="Jiralist">
import {
  listJiralist,
  getJiralist,
  delJiralist,
  addJiralist,
  updateJiralist,
  pigeonholelist,
  syncJiraIssues
} from "@/api/system/jiralist";
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from "vuedraggable";

import {getlayout, saveLayoutDept, saveLayoutPersonal} from "@//api/system/layout"
import {getCurrentInstance, nextTick, onMounted, onBeforeUnmount, reactive, ref, toRefs} from "vue";
import {getDept, listDept} from "@//api/system/dept";
import {getToken} from "@//utils/auth";
import { ElMessage } from 'element-plus'; // 导入 ElMessage

const { proxy } = getCurrentInstance();
const tableRef = ref();
const toolbarRef = ref();
const { rpa_reason_first, common_isnot, jira_state, jira_reason_second } = proxy.useDict('rpa_reason_first', 'common_isnot', 'jira_state', 'jira_reason_second');
const jiralistList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(false);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const showDetail = ref(false);
// 显隐列相关配置
const showLayoutSet = ref(false);
// 列信息
const columnList = ref([

  {
    label: '模块描述',
    prop: "moduleDesc",
    width: "1000",
    visible: true
  },
  {
    label: '单据状态',
    prop: "jiraFlag",
    width: "200",
    visible: true
  },
  {
    label: '登记月份',
    prop: "regMonth",
    width: "200",
    visible: true
  },
  {
    label: '问题类型',
    prop: "issueType",
    width: "200",
    visible: true
  },
  {
    label: '问题一类',
    prop: "reasonFirst",
    width: "200",
    visible: true
  },
  {
    label: '问题二类',
    prop: "reasonSecond",
    width: "200",
    visible: true
  },
  {
    label: '问题小类',
    prop: "reasonThird",
    width: "200",
    visible: true
  },
  {
    label: '问题概述',
    prop: "reasonOverview",
    width: "200",
    visible: true
  },
  {
    label: 'EPM类型',
    prop: "epmCategory",
    width: "200",
    visible: true
  },
  {
    label: '项目名称',
    prop: "projectName",
    width: "200",
    visible: true
  },
  {
    label: '开发人',
    prop: "assignee",
    width: "200",
    visible: true
  },
  {
    label: '原因',
    prop: "reason",
    width: "200",
    visible: true
  },
  {
    label: '原因描述',
    prop: "reasonDesc",
    width: "200",
    visible: true
  },
  {
    label: '解决方案',
    prop: "solutionDesc",
    width: "200",
    visible: true
  },
  {
    label: '待办描述',
    prop: "pendingDesc",
    width: "200",
    visible: true
  },
  {
    label: '方案分析',
    prop: "solutionAnalysis",
    width: "200",
    visible: true
  },
  {
    label: 'jira单号',
    prop: "jiraNumber",
    width: "200",
    visible: true
  },
  {
    label: 'jira状态',
    prop: "jiraState",
    width: "200",
    visible: true
  },
  {
    label: '开始时间',
    prop: "jiraStartTime",
    width: "200",
    visible: true
  },
  {
    label: '结束时间',
    prop: "jiraEndTime",
    width: "200",
    visible: true
  },
  {
    label: '跟进人',
    prop: "followUper",
    width: "200",
    visible: true
  },
  {
    label: '系统模块',
    prop: "systemModule",
    width: "200",
    visible: true
  },
  {
    label: '运行机器',
    prop: "runMachine",
    width: "200",
    visible: true
  },
  {
    label: '原运行名称',
    prop: "runName",
    width: "200",
    visible: true
  },
  {
    label: '是否为系统问题',
    prop: "isSystemReason",
    width: "200",
    visible: true
  },
  {
    label: '是否优化',
    prop: "isOptimize",
    width: "200",
    visible: true
  },
  {
    label: '创建时间',
    prop: "jiraCreateTime",
    width: "200",
    visible: true
  },
  {
    label: '关闭时间',
    prop: "jiraCloseTime",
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
  url: import.meta.env.VITE_APP_BASE_API + "/fop-system/jiralist/importData"
});
// 表单相关参数
const jql = reactive({
  value: 'project = CNEPM \n' +
          'AND assignee in (currentUser(),  "wangyiting1@cn.wilmar-intl.com", "zhangchuncheng@cn.wilmar-intl.com")\n' +
          'AND (created   >= 2025-02-01 and  created  <= 2025-02-28 or (resolved >= 2025-02-01 and resolved <= 2025-02-28))\n' +
          ' ORDER BY summary ASC, updated DESC'
});
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 500,
    moduleDesc: null,
    regMonth: null,
    reasonFirst: null,
    reasonSecond: null,
    reasonThird: null,
    reasonOverview: null,
    projectName: null,
    reason: null,
    reasonDesc: null,
    solutionDesc: null,
    pendingDesc: null,
    solutionAnalysis: null,
    jiraNumber: null,
    jiraState: null,
    jiraStartTime: null,
    jiraEndTime: null,
    followUper: null,
    systemModule: null,
    runMachine: null,
    runName: null,
    isSystemReason: null,
    isOptimize: null,
    jiraCreateTime: null,
    jiraCloseTime: null,
    jiraFlag:null,
    remark:null,
    assignee: null,
    issueType: null,
    epmCategory: null,
  },
  formRules: {
  },
  issues: []//用于存放从jira取回来的数据
});
const { queryParams, form, formRules } = toRefs(data);

//拉取数据参数
const showSearchModal = ref(false);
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
  getlayout("system_jiralist").then(res => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), "system_jiralist").then(() => {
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
      saveLayoutDept(JSON.stringify(columnList.value), "system_jiralist", layout.layoutDeptId).then(() => {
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

// 查询列表
function getList() {
  loading.value = true;
  // 重刷一遍single和multiple
  resetSingleMultiple();
  // 清空表格选择框
  clearSelected()
  listJiralist(queryParams.value).then(response => {
    jiralistList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    moduleDesc: null,
    regMonth: null,
    reasonFirst: null,
    reasonSecond: null,
    reasonThird: null,
    reasonOverview: null,
    projectName: null,
    reason: null,
    reasonDesc: null,
    solutionDesc: null,
    pendingDesc: null,
    solutionAnalysis: null,
    jiraNumber: null,
    jiraState: null,
    jiraStartTime: null,
    jiraEndTime: null,
    followUper: null,
    systemModule: null,
    runMachine: null,
    runName: null,
    isSystemReason: null,
    isOptimize: null,
    jiraCreateTime: null,
    jiraCloseTime: null,
    jiraFlag:null,
    remark:null,
    assignee: null,
    issueType: null,
    epmCategory: null,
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
  title.value = "添加问题分析";
}
// 业务修改按钮操作
function handleUpdateBussiness(row) {
  reset();
  const id = row.id || checkedRows.value.map(item => item.id)
  getJiralist(id).then(response => {
    if (response.data.jiraFlag === '2') {
      alert("Ciallo～(∠・ω< )⌒★项目已归档，若要修改请联系开发组成员");
      return; // 停止后续执行
    }
    form.value = response.data;
    form.value.jiraFlag = '1';
    open.value = true;
    title.value = "修改问题分析";
  });
}

// 开发修改按钮操作
function handleUpdate(row) {
  reset();
  const id = row.id || checkedRows.value.map(item => item.id)
  getJiralist(id).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "修改问题分析";
  });
}
// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    updateJiralist(form.value).then(() => {
      VXETable.modal.message({content:"修改成功", status:'success'});
      open.value = false;
      getList();
    }).catch((error)=>{
      VXETable.modal.confirm({content:error,status:'error'});
    })
  } else {
    addJiralist(form.value).then(() => {
      VXETable.modal.message({content:"新增成功", status:'success'});
      open.value = false;
      getList();
    }).catch((error)=>{
      VXETable.modal.confirm({content:error,status:'error'});
    })
  }
}

// 删除按钮操作
function handleDelete(row) {
  const ids = row.id || checkedRows.value.map(item => item.id);
  VXETable.modal.confirm('是否确认删除').then(function (result) {
    if (result === 'confirm') {
      VXETable.modal.message({ content: "删除成功", status: 'success' });
      return delJiralist(ids);
    } else {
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

function openShowSearchModal(){
  //将页面外的jql带到页面内
  console.log('****************************');
  console.log(jql);
  showSearchModal.value = true;
}

// 提取数据按钮操作
function pullData() {
  const jqlValue = jql.value; // 使用响应式引用
  // 检查 jqlValue 是否为空
  if (!jqlValue) {
    ElMessage.error('若为空将无任何搜索结果，请输入搜索条件');
    return; // 停止进一步执行
  }
  // 显示提示信息
  ElMessage.info('正在提取数据,请耐心等待');
  showSearchModal.value = false;
  // 调用 syncJiraIssues 方法
  console.log('------------------------------');
  console.log(jqlValue);
  syncJiraIssues(jqlValue).then(response => {
    // 处理成功响应
    ElMessage.success('数据提取成功');
  }).catch(error => {
    // 处理错误
    ElMessage.error('数据提取失败: ' + error.message);
  });
}

// 归档按钮操作
function pigeonhole(row) {
  const ids = row.id || checkedRows.value.map(item => item.id);
  VXETable.modal.confirm('是否确认归档').then(function (result) {
    if (result === 'confirm') {
      VXETable.modal.message({ content: "归档成功", status: 'success' });
      return pigeonholelist(ids);
    } else {
      // 用户点击取消
      VXETable.modal.message({ content: "归档取消", status: 'warning' });
      return false; // 返回 false 表示取消
    }
  }).then(() => {
    getList();
  }).catch((error) => {
    VXETable.modal.confirm({content:error,status:'error'});
  });
}

// 导出按钮操作
function handleExport() {
  proxy.download('fop-system/jiralist/export', {
    ...queryParams.value
  }, `问题分析_${new Date().getTime()}.xlsx`)
}

// 查看详情
function onOpenDetail(row){
  reset();
  const id = row.id || checkedRows.value.map(item => item.id)
  getJiralist(id).then(response => {
    form.value = response.data;
    showDetail.value = true;
  });
}

// 导入按钮操作
function handleImport() {
  upload.title = "问题分析导入";
  upload.open = true;
}
// 下载模板操作
function importTemplate() {
  proxy.download("fop-system/jiralist/importTemplate", {
  }, `Jiralist_template_${new Date().getTime()}.xlsx`);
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
/* 添加颜色变化动画 */
.color-change {
  animation: colorChange 3s infinite alternate;
}

@keyframes colorChange {
  0% {
    background-color: #7B68EE;
  }
  50% {
    background-color: #FF69B4;
  }
  100% {
    background-color: #32CD32;
  }
}
</style>