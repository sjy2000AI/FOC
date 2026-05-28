<template>
  <div class="app-container">
    <!--查询表单-->
    <vxe-form :data="queryParams" v-show="showSearch" title-align="right" title-width="100" @submit="handleQuery" @reset="resetQuery">
            <vxe-form-item title="需求提出时间" field="demandTime" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.demandTime" placeholder="日期选择" type="date"></vxe-input>
              </template>
            </vxe-form-item>
            <vxe-form-item title="请求人" field="requestor" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.requestor"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="跟进人" field="demandFollow" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.demandFollow"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="业务模块" field="demandType" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-select v-model="data.demandType" placeholder="请选择" clearable>
                  <vxe-option
                    v-for="dict in rpa_vc"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.value"/>
                </vxe-select>
              </template>
            </vxe-form-item>
            <vxe-form-item title="作业环节" field="demandObjective" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.demandObjective"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="涉及卖场" field="demandScope" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.demandScope"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="关键字" field="demandKeyword" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.demandKeyword"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="影响系统" field="demandSystem" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.demandSystem"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="需求概要" field="demandName" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.demandName"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="现状描述" field="demandDesc" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.demandDesc"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="需求收益" field="demandIncome" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.demandIncome"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="建议方案" field="output" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.output"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="共享收益人天" field="incomeDays" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.incomeDays"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="业务收益人天" field="incomeDaysBussiness" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.incomeDaysBussiness"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="实际共享收益人天" field="incomeDaysFsscActual" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.incomeDaysFsscActual"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="实际业务收益人天" field="incomeDaysBussinessActual" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.incomeDaysBussinessActual"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="业务部门意见" field="department" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.department"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="提交时是否实施" field="demandLine" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.demandLine"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="需求备注" field="demandRemark" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.demandRemark"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="期望上线时间" field="expectTime" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.expectTime" placeholder="日期选择" type="date"></vxe-input>
              </template>
            </vxe-form-item>
            <vxe-form-item title="需求文档地址" field="fileUrl" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.fileUrl"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="开发对接" field="developName" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.developName"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="开发审核" field="developFollow" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.developFollow"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="评估开发人天" field="developDays" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.developDays"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="开发评估时间" field="developReviewTime" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.developReviewTime" placeholder="日期选择" type="date"></vxe-input>
              </template>
            </vxe-form-item>
            <vxe-form-item title="开发评估结果" field="developReviewFlag" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.developReviewFlag"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="需求类型" field="projectType" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-select v-model="data.projectType" placeholder="请选择" clearable>
                  <vxe-option
                    v-for="dict in rpa_event"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.value"/>
                </vxe-select>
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
            <vxe-form-item title="需求来源" field="demandSource" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.demandSource"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="优先级" field="level" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.level"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="需求状态 【0 需求中 1 评审中 2 转项目 3 需求驳回】" field="demandFlg" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-select v-model="data.demandFlg" placeholder="请选择" clearable>
                  <vxe-option
                    v-for="dict in rpa_demand"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.value"/>
                </vxe-select>
              </template>
            </vxe-form-item>
            <vxe-form-item title="输出路径" field="outputPan" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.outputPan"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="计划开始时间" field="planStart" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.planStart" placeholder="日期选择" type="date"></vxe-input>
              </template>
            </vxe-form-item>
            <vxe-form-item title="计划结束时间" field="planEnd" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.planEnd" placeholder="日期选择" type="date"></vxe-input>
              </template>
            </vxe-form-item>
            <vxe-form-item title="实际结束时间" field="actualEnd" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.actualEnd" placeholder="日期选择" type="date"></vxe-input>
              </template>
            </vxe-form-item>
            <vxe-form-item title="实际开发人天" field="actualDevelopDays" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.actualDevelopDays"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="项目code " field="projectCode" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.projectCode"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="项目历程备注" field="projectRemark" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.projectRemark"
                  placeholder="请输入"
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
              v-hasPermi="['system:projectDemand:add']"
            >新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
              type="success"
              plain
              icon="Edit"
              :disabled="single"
              @click="handleUpdate"
              v-hasPermi="['system:projectDemand:edit']"
            >修改业务</el-button>
          </el-col>
            <el-col :span="1.5">
                <el-button
                        type="success"
                        plain
                        icon="Edit"
                        :disabled="single"
                        @click="handleUpdatework"
                        v-hasPermi="['system:projectDemand:edits']"
                >修改开发</el-button>
            </el-col>
          <el-col :span="1.5">
            <el-button
              type="danger"
              plain
              icon="Delete"
              :disabled="multiple"
              @click="handleDelete"
              v-hasPermi="['system:projectDemand:remove']"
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
            v-hasPermi="['system:projectDemand:import']"
          />
        </el-tooltip>
        <!--导出-->
        <el-tooltip effect="dark" :content="'导出'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-download"
            @click="handleExport"
            v-hasPermi="['system:projectDemand:export']"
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
      :data="projectDemandList"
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
    <vxe-modal v-model="open" :title="title" width="800" min-width="800" min-height="500" :loading="submitLoading"
               resize esc-closable destroy-on-close>
      <template #default>
        <vxe-form :data="form" :rules="formRules" title-align="right" title-width="100" @submit="submitForm">
                  <vxe-form-item field="demandTime" title="需求提出时间" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.demandTime" placeholder="日期选择" type="date"></vxe-input>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="requestor" title="请求人" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.requestor" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandFollow" title="跟进人" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.demandFollow" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandType" title="业务模块" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-select v-model="data.demandType" placeholder="请选择" clearable>
                        <vxe-option
                                v-for="dict in rpa_vc"
                                :key="dict.value"
                                :label="dict.label"
                                :value="dict.value"
/>
                      </vxe-select>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandObjective" title="作业环节" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.demandObjective" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandScope" title="涉及卖场" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.demandScope" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandKeyword" title="关键字" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.demandKeyword" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandSystem" title="影响系统" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.demandSystem" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandName" title="需求概要" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.demandName" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandDesc" title="现状描述" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.demandDesc" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandIncome" title="需求收益" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.demandIncome" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="output" title="建议方案" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.output" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="incomeDays" title="共享收益人天" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.incomeDays" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="incomeDaysBussiness" title="业务收益人天" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.incomeDaysBussiness" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="incomeDaysFsscActual" title="实际共享收益人天" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.incomeDaysFsscActual" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="incomeDaysBussinessActual" title="实际业务收益人天" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.incomeDaysBussinessActual" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="department" title="业务部门意见" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.department" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandLine" title="提交时是否实施" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.demandLine" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandRemark" title="需求备注" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.demandRemark" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="expectTime" title="期望上线时间" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.expectTime" placeholder="日期选择" type="date"></vxe-input>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="fileUrl" title="需求文档地址" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.fileUrl" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="developName" title="开发对接" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.developName" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="developFollow" title="开发审核" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.developFollow" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="developDays" title="评估开发人天" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.developDays" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="developReviewTime" title="开发评估时间" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.developReviewTime" placeholder="日期选择" type="date"></vxe-input>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="developReviewFlag" title="开发评估结果" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.developReviewFlag" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="projectType" title="需求类型" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-select v-model="data.projectType" placeholder="请选择" clearable>
                        <vxe-option
                                v-for="dict in rpa_event"
                                :key="dict.value"
                                :label="dict.label"
                                :value="dict.value"
/>
                      </vxe-select>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="projectName" title="项目名称" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.projectName" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandSource" title="需求来源" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.demandSource" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="level" title="优先级" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.level" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandFlg" title="需求状态 【0 需求中 1 评审中 2 转项目 3 需求驳回】" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-select v-model="data.demandFlg" placeholder="请选择" clearable>
                        <vxe-option
                                v-for="dict in rpa_demand"
                                :key="dict.value"
                                :label="dict.label"
                                :value="parseInt(dict.value)"
/>
                      </vxe-select>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="outputPan" title="输出路径" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.outputPan" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="planStart" title="计划开始时间" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.planStart" placeholder="日期选择" type="date"></vxe-input>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="planEnd" title="计划结束时间" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.planEnd" placeholder="日期选择" type="date"></vxe-input>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="actualEnd" title="实际结束时间" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.actualEnd" placeholder="日期选择" type="date"></vxe-input>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="actualDevelopDays" title="实际开发人天" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.actualDevelopDays" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="projectCode" title="项目code " :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.projectCode" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="projectRemark" title="项目历程备注" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.projectRemark" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="isDeleted" title="是否删除【1是 0否】" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.isDeleted" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
          <vxe-form-item align="center" title-align="left" :span="24">
            <template #default>
              <vxe-button type="submit" status="primary">提交</vxe-button>
              <vxe-button type="reset">重置</vxe-button>
            </template>
          </vxe-form-item>
        </vxe-form>
      </template>
    </vxe-modal>

    <!-- 查看详细信息 -->
    <vxe-modal v-model="showDetail" title="详细信息" width="800" min-width="800"
               resize show-zoom esc-closable destroy-on-close>
      <el-descriptions :column="2" border>
        <template #title>
          <span class="drawer-title">详细信息</span>
        </template>
              <el-descriptions-item label="需求提出时间">{{form.demandTime}}</el-descriptions-item>
              <el-descriptions-item label="请求人">{{form.requestor}}</el-descriptions-item>
              <el-descriptions-item label="跟进人">{{form.demandFollow}}</el-descriptions-item>
              <el-descriptions-item label="业务模块">{{form.demandType}}</el-descriptions-item>
              <el-descriptions-item label="作业环节">{{form.demandObjective}}</el-descriptions-item>
              <el-descriptions-item label="涉及卖场">{{form.demandScope}}</el-descriptions-item>
              <el-descriptions-item label="关键字">{{form.demandKeyword}}</el-descriptions-item>
              <el-descriptions-item label="影响系统">{{form.demandSystem}}</el-descriptions-item>
              <el-descriptions-item label="需求概要">{{form.demandName}}</el-descriptions-item>
              <el-descriptions-item label="现状描述">{{form.demandDesc}}</el-descriptions-item>
              <el-descriptions-item label="需求收益">{{form.demandIncome}}</el-descriptions-item>
              <el-descriptions-item label="建议方案">{{form.output}}</el-descriptions-item>
              <el-descriptions-item label="共享收益人天">{{form.incomeDays}}</el-descriptions-item>
              <el-descriptions-item label="业务收益人天">{{form.incomeDaysBussiness}}</el-descriptions-item>
              <el-descriptions-item label="实际共享收益人天">{{form.incomeDaysFsscActual}}</el-descriptions-item>
              <el-descriptions-item label="实际业务收益人天">{{form.incomeDaysBussinessActual}}</el-descriptions-item>
              <el-descriptions-item label="业务部门意见">{{form.department}}</el-descriptions-item>
              <el-descriptions-item label="提交时是否实施">{{form.demandLine}}</el-descriptions-item>
              <el-descriptions-item label="需求备注">{{form.demandRemark}}</el-descriptions-item>
              <el-descriptions-item label="期望上线时间">{{form.expectTime}}</el-descriptions-item>
              <el-descriptions-item label="需求文档地址">{{form.fileUrl}}</el-descriptions-item>
              <el-descriptions-item label="开发对接">{{form.developName}}</el-descriptions-item>
              <el-descriptions-item label="开发审核">{{form.developFollow}}</el-descriptions-item>
              <el-descriptions-item label="评估开发人天">{{form.developDays}}</el-descriptions-item>
              <el-descriptions-item label="开发评估时间">{{form.developReviewTime}}</el-descriptions-item>
              <el-descriptions-item label="开发评估结果">{{form.developReviewFlag}}</el-descriptions-item>
              <el-descriptions-item label="需求类型">{{form.projectType}}</el-descriptions-item>
              <el-descriptions-item label="项目名称">{{form.projectName}}</el-descriptions-item>
              <el-descriptions-item label="需求来源">{{form.demandSource}}</el-descriptions-item>
              <el-descriptions-item label="优先级">{{form.level}}</el-descriptions-item>
              <el-descriptions-item label="需求状态 【0 需求中 1 评审中 2 转项目 3 需求驳回】">{{form.demandFlg}}</el-descriptions-item>
              <el-descriptions-item label="输出路径">{{form.outputPan}}</el-descriptions-item>
              <el-descriptions-item label="计划开始时间">{{form.planStart}}</el-descriptions-item>
              <el-descriptions-item label="计划结束时间">{{form.planEnd}}</el-descriptions-item>
              <el-descriptions-item label="实际结束时间">{{form.actualEnd}}</el-descriptions-item>
              <el-descriptions-item label="实际开发人天">{{form.actualDevelopDays}}</el-descriptions-item>
              <el-descriptions-item label="项目code ">{{form.projectCode}}</el-descriptions-item>
              <el-descriptions-item label="项目历程备注">{{form.projectRemark}}</el-descriptions-item>
              <el-descriptions-item label="是否删除【1是 0否】">{{form.isDeleted}}</el-descriptions-item>
      </el-descriptions>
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

<script setup name="ProjectDemand">
import {
  listProjectDemand,
  getProjectDemand,
  delProjectDemand,
  addProjectDemand,
  updateProjectDemand
} from "@/api/system/projectDemand";
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from "vuedraggable";

import {getlayout, saveLayoutDept, saveLayoutPersonal} from "@//api/system/layout"
import {getCurrentInstance, nextTick, onMounted, onBeforeUnmount, reactive, ref, toRefs} from "vue";
import {getDept, listDept} from "@//api/system/dept";
import {getToken} from "@//utils/auth";

const { proxy } = getCurrentInstance();
const tableRef = ref();
const toolbarRef = ref();
  const { rpa_vc, rpa_demand, rpa_event } = proxy.useDict('rpa_vc', 'rpa_demand', 'rpa_event');
const projectDemandList = ref([]);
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
      label: '需求提出时间',
      prop: "demandTime",
      width: "200",
      visible: true
    },
    {
      label: '请求人',
      prop: "requestor",
      width: "200",
      visible: true
    },
    {
      label: '跟进人',
      prop: "demandFollow",
      width: "200",
      visible: true
    },
    {
      label: '业务模块',
      prop: "demandType",
      width: "200",
      visible: true
    },
    {
      label: '作业环节',
      prop: "demandObjective",
      width: "200",
      visible: true
    },
    {
      label: '涉及卖场',
      prop: "demandScope",
      width: "200",
      visible: true
    },
    {
      label: '关键字',
      prop: "demandKeyword",
      width: "200",
      visible: true
    },
    {
      label: '影响系统',
      prop: "demandSystem",
      width: "200",
      visible: true
    },
    {
      label: '需求概要',
      prop: "demandName",
      width: "200",
      visible: true
    },
    {
      label: '现状描述',
      prop: "demandDesc",
      width: "200",
      visible: true
    },
    {
      label: '需求收益',
      prop: "demandIncome",
      width: "200",
      visible: true
    },
    {
      label: '建议方案',
      prop: "output",
      width: "200",
      visible: true
    },
    {
      label: '共享收益人天',
      prop: "incomeDays",
      width: "200",
      visible: true
    },
    {
      label: '业务收益人天',
      prop: "incomeDaysBussiness",
      width: "200",
      visible: true
    },
    {
      label: '实际共享收益人天',
      prop: "incomeDaysFsscActual",
      width: "200",
      visible: true
    },
    {
      label: '实际业务收益人天',
      prop: "incomeDaysBussinessActual",
      width: "200",
      visible: true
    },
    {
      label: '业务部门意见',
      prop: "department",
      width: "200",
      visible: true
    },
    {
      label: '提交时是否实施',
      prop: "demandLine",
      width: "200",
      visible: true
    },
    {
      label: '需求备注',
      prop: "demandRemark",
      width: "200",
      visible: true
    },
    {
      label: '期望上线时间',
      prop: "expectTime",
      width: "200",
      visible: true
    },
    {
      label: '需求文档地址',
      prop: "fileUrl",
      width: "200",
      visible: true
    },
    {
      label: '开发对接',
      prop: "developName",
      width: "200",
      visible: true
    },
    {
      label: '开发审核',
      prop: "developFollow",
      width: "200",
      visible: true
    },
    {
      label: '评估开发人天',
      prop: "developDays",
      width: "200",
      visible: true
    },
    {
      label: '开发评估时间',
      prop: "developReviewTime",
      width: "200",
      visible: true
    },
    {
      label: '开发评估结果',
      prop: "developReviewFlag",
      width: "200",
      visible: true
    },
    {
      label: '需求类型',
      prop: "projectType",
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
      label: '需求来源',
      prop: "demandSource",
      width: "200",
      visible: true
    },
    {
      label: '优先级',
      prop: "level",
      width: "200",
      visible: true
    },
    {
      label: '需求状态 【0 需求中 1 评审中 2 转项目 3 需求驳回】',
      prop: "demandFlg",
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
      label: '计划开始时间',
      prop: "planStart",
      width: "200",
      visible: true
    },
    {
      label: '计划结束时间',
      prop: "planEnd",
      width: "200",
      visible: true
    },
    {
      label: '实际结束时间',
      prop: "actualEnd",
      width: "200",
      visible: true
    },
    {
      label: '实际开发人天',
      prop: "actualDevelopDays",
      width: "200",
      visible: true
    },
    {
      label: '项目code ',
      prop: "projectCode",
      width: "200",
      visible: true
    },
    {
      label: '项目历程备注',
      prop: "projectRemark",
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
  url: import.meta.env.VITE_APP_BASE_API + "/system/projectDemand/importData"
});
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
          demandTime: null,
          requestor: null,
          demandFollow: null,
          demandType: null,
          demandObjective: null,
          demandScope: null,
          demandKeyword: null,
          demandSystem: null,
          demandName: null,
          demandDesc: null,
          demandIncome: null,
          output: null,
          incomeDays: null,
          incomeDaysBussiness: null,
          incomeDaysFsscActual: null,
          incomeDaysBussinessActual: null,
          department: null,
          demandLine: null,
          demandRemark: null,
          expectTime: null,
          fileUrl: null,
          developName: null,
          developFollow: null,
          developDays: null,
          developReviewTime: null,
          developReviewFlag: null,
          projectType: null,
          projectName: null,
          demandSource: null,
          level: null,
          demandFlg: null,
          outputPan: null,
          planStart: null,
          planEnd: null,
          actualEnd: null,
          actualDevelopDays: null,
          projectCode: null,
          projectRemark: null,
  },
  formRules: {
          projectCode: [
          { required: true, message: "项目code 不能为空"}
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
  getlayout("system_projectDemand").then(res => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), "system_projectDemand").then(() => {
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
      saveLayoutDept(JSON.stringify(columnList.value), "system_projectDemand", layout.layoutDeptId).then(() => {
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
  listProjectDemand(queryParams.value).then(response => {
    projectDemandList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

// 表单重置
function reset() {
  form.value = {
  id: null,
  demandTime: null,
  requestor: null,
  demandFollow: null,
  demandType: null,
  demandObjective: null,
  demandScope: null,
  demandKeyword: null,
  demandSystem: null,
  demandName: null,
  demandDesc: null,
  demandIncome: null,
  output: null,
  incomeDays: null,
  incomeDaysBussiness: null,
  incomeDaysFsscActual: null,
  incomeDaysBussinessActual: null,
  department: null,
  demandLine: null,
  demandRemark: null,
  expectTime: null,
  fileUrl: null,
  developName: null,
  developFollow: null,
  developDays: null,
  developReviewTime: null,
  developReviewFlag: null,
  projectType: null,
  projectName: null,
  demandSource: null,
  level: null,
  demandFlg: null,
  outputPan: null,
  planStart: null,
  planEnd: null,
  actualEnd: null,
  actualDevelopDays: null,
  projectCode: null,
  projectRemark: null,
  createBy: null,
  updateBy: null,
  createTime: null,
  updateTime: null,
  isDeleted: null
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
  title.value = "添加rpa业务需求";
}
// 修改按钮操作
function handleUpdate(row) {
  reset();
  const id = row.id || checkedRows.value.map(item => item.id)
  getProjectDemand(id).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "修改rpa业务需求";
  });
}
// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    updateProjectDemand(form.value).then(() => {
      VXETable.modal.message({content:"修改成功", status:'success'});
      open.value = false;
      getList();
    }).catch((error)=>{
      VXETable.modal.confirm({content:error,status:'error'});
    })
  } else {
    addProjectDemand(form.value).then(() => {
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
  VXETable.modal.confirm('是否确认删除').then(function () {
    return delProjectDemand(ids);
  }).then(() => {
    getList();
    VXETable.modal.message({content:"删除成功",status:'success'});
  }).catch((error) => {
    VXETable.modal.confirm({content:error,status:'error'});
  });
}


// 导出按钮操作
function handleExport() {
  proxy.download('system/projectDemand/export', {
    ...queryParams.value
  }, `rpa业务需求_${new Date().getTime()}.xlsx`)
}

// 查看详情
function onOpenDetail(row){
  reset();
  const id = row.id || checkedRows.value.map(item => item.id)
  getProjectDemand(id).then(response => {
    form.value = response.data;
    showDetail.value = true;
  });
}

// 导入按钮操作
function handleImport() {
  upload.title = "rpa业务需求导入";
  upload.open = true;
}
// 下载模板操作
function importTemplate() {
  proxy.download("system/projectDemand/importTemplate", {
  }, `ProjectDemand_template_${new Date().getTime()}.xlsx`);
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
</style>