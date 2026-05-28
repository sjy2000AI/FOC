<template>
  <div class="app-container">
    <!--查询表单-->
    <vxe-form :data="queryParams" v-show="showSearch" title-align="right" title-width="100" @submit="handleQuery" @reset="resetQuery">
            <vxe-form-item title="需求提出时间" field="demandTime" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.demandTime" placeholder="日期选择" type="date"></vxe-input>
              </template>
            </vxe-form-item>
            <vxe-form-item title="项目编号" field="projectCode" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.projectCode"
                  placeholder="请输入项目编号"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="请求人/提出人" field="requestor" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.requestor"
                  placeholder="请输入请求人"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="登记/跟进人" field="demandFollow" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.demandFollow"
                  placeholder="请输入跟进人"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <!-- <vxe-form-item title="提出公司" field="demandRequestCompany" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.demandRequestCompany"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item> -->
            <vxe-form-item title="提交部门" field="demandDepartment" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-select v-model="data.demandDepartment" placeholder="请选择提交部门" clearable>
                  <vxe-option
                    v-for="dict in rpa_dept"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.value"/>
                </vxe-select>
              </template>
            </vxe-form-item>
            <!-- <vxe-form-item title="组别" field="demandConstituencies" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.demandConstituencies"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item> -->
            <vxe-form-item title="业务模块" field="demandType" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-select v-model="data.demandType" placeholder="请选择业务模块" clearable>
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
                  placeholder="请输入作业环节"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="涉及卖场" field="demandScope" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.demandScope"
                  placeholder="请输入涉及卖场"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="影响系统" field="demandSystem" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.demandSystem"
                  placeholder="请输入影响系统"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <!-- <vxe-form-item title="现状描述" field="demandDesc" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.demandDesc"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="建议方案" field="suggestedScenary" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.suggestedScenary"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="需求/预期收益" field="demandIncome" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.demandIncome"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item> -->
            <vxe-form-item title="优化类型" field="optimizationType" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-select v-model="data.optimizationType" placeholder="请选择优化类型" clearable>
                  <vxe-option
                    v-for="dict in optimization_type"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.value"/>
                </vxe-select>
              </template>
            </vxe-form-item>
            <!-- <vxe-form-item title="共享预期节约人天/年" field="incomeDays" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.incomeDays"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="业务预期节约人天/年" field="incomeDaysBussiness" :span="6" :item-render="{}">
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
            <vxe-form-item title="部门负责人" field="departmentLeader" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.departmentLeader"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="业务部门意见" field="departmentRecommend" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.departmentRecommend"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item> -->
            <vxe-form-item title="提交时是否实施" field="demandLine" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-select v-model="data.demandLine" placeholder="是/否" clearable>
                  <vxe-option
                    v-for="dict in common_isnot"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.value"/>
                </vxe-select>
              </template>
            </vxe-form-item>
            <vxe-form-item title="流程与系统管理部评估人" field="departmentalEvaluators" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.departmentalEvaluators"
                  placeholder="请输入评估人"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="审核人" field="developReviewers" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.developReviewers"
                  placeholder="请输入审核人"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <!-- <vxe-form-item title="开发评估时间" field="developReviewTime" :span="6" :item-render="{}">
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
            <vxe-form-item title="评估开发人天" field="developDays" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.developDays"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item> -->
            <vxe-form-item title="评估意见" field="developAppraisalOpinion" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.developAppraisalOpinion"
                  placeholder="请输入评估意见"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="需求类型" field="projectType" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-select v-model="data.projectType" placeholder="请选择需求类型" clearable>
                  <vxe-option
                    v-for="dict in project_type"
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
                  placeholder="请输入项目名称"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="优先级" field="level" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-select v-model="data.level" placeholder="请选择优先级" clearable>
                  <vxe-option
                    v-for="dict in rpa_level"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.value"/>
                </vxe-select>
              </template>
            </vxe-form-item>
            <vxe-form-item title="需求来源" field="demandSource" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-select v-model="data.demandSource" placeholder="请选择需求来源" clearable>
                  <vxe-option
                    v-for="dict in rpa_source"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.value"/>
                </vxe-select>
              </template>
            </vxe-form-item>
            <!-- <vxe-form-item title="需求概要" field="demandSummary" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.demandSummary"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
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
            <vxe-form-item title="修改蓝图" field="developBlueprint" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.developBlueprint"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="修改操作手册" field="developOperationManual" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.developOperationManual"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="方案是否需细化" field="planRefined" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.planRefined"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item> -->
            <vxe-form-item title="需求状态 【0 排期 1 开发 2 试运行 3 需求驳回】" field="demandFlg" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.demandFlg"
                  placeholder="0 排期 1 开发 2 试运行 3 需求驳回"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <!-- <vxe-form-item title="排期时间" field="expectTime" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.expectTime" placeholder="日期选择" type="date"></vxe-input>
              </template>
            </vxe-form-item> -->
            <vxe-form-item title="开发人" field="developName" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.developName"
                  placeholder="请输入开发人"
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
            <vxe-form-item title="实际开始时间" field="actualStart" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.actualStart" placeholder="日期选择" type="date"></vxe-input>
              </template>
            </vxe-form-item>
            <!-- <vxe-form-item title="实际开发人天" field="actualDevelopDays" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.actualDevelopDays"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item> -->
            <vxe-form-item title="实际结束时间" field="actualEnd" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.actualEnd" placeholder="日期选择" type="date"></vxe-input>
              </template>
            </vxe-form-item>
            <vxe-form-item title="实际上线时间" field="actualOnlineTime" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input v-model="data.actualOnlineTime" placeholder="日期选择" type="date"></vxe-input>
              </template>
            </vxe-form-item>
            <!-- <vxe-form-item title="项目历程备注" field="projectRemark" :span="6" :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.projectRemark"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item> -->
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
              v-hasPermi="['system:proDemand:add']"
            >添加业务需求</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
              type="success"
              plain
              icon="Edit"
              :disabled="single"
              @click="handleUpdate"
              v-hasPermi="['system:proDemand:edit']"
            >业务需求评审</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
              type="success"
              plain
              icon="Edit"
              :disabled="single"
              @click="handleUpdateBusiness"
              v-hasPermi="['system:proDemand:Bussedit']"
            >修改业务需求</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
              type="danger"
              plain
              icon="Delete"
              :disabled="multiple"
              @click="handleDelete"
              v-hasPermi="['system:proDemand:remove']"
            >删除业务需求</el-button>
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
              color="#7B68EE"
              plain
              icon="Filter"
              :disabled="single"
              @click="genProject"
            >生成项目</el-button>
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
            v-hasPermi="['system:proDemand:import']"
          />
        </el-tooltip>
        <!--导出-->
        <el-tooltip effect="dark" :content="'导出'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-download"
            @click="handleExport"
            v-hasPermi="['system:proDemand:export']"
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
  :data="proDemandList"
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
    <template #default="{ row }" v-if="column.prop === 'projectName'">
      <span style="color: #00afff" @click="handleLook(row)">{{ row[column.prop]}}</span>
    </template>
    <template #default="{ row }" v-if="column.prop === 'projectCode'">
      <el-tag>{{ row[column.prop] || '暂无项目' }}</el-tag>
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
<!--    <vxe-modal v-model="open" :title="title" width="80%" height="80%" min-width="800" min-height="400"-->
<!--               resize esc-closable destroy-on-close>-->
    <vxe-modal v-model="open" :title="title" width="1000" height="90%"
               resize esc-closable destroy-on-close show-zoom>
      <template #default>
        <div style="max-height: 100%; overflow-y: auto;">
        <vxe-form :data="form" :rules="formRules" title-align="center" title-width="100" @submit="submitForm" title-overflow="tooltip" >
                  <vxe-form-item field="projectCode" title="项目名称" :span="8" :item-render="{}" >
                    <template #default="{ data }">
                      <vxe-select v-model="data.projectCode" placeholder="请选择项目名称">
                        <vxe-option
                                v-for="project in projects"
                                :key="project.projectCode"
                                :label="project.projectName"
                                :value="project.projectCode"
                        />
                      </vxe-select>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="projectName" title="需求名称" :span="8" :item-render="{}" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.projectName" placeholder="请输入需求名称"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandTime" title="需求编码" :span="8" :item-render="{}" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.demandCoding" placeholder="请输入需求编码"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandTime" title="日期" :span="8" :item-render="{}" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.demandTime" placeholder="日期选择" type="date"></vxe-input>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="requestor" title="需求提出人" :span="8" :item-render="{}" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.requestor" placeholder="请输入需求提出人"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandFollow" title="需求登记/跟进人" :span="8" :item-render="{}" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.demandFollow" placeholder="请输入跟进人"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandRequestCompany" title="提出公司" :span="8" :item-render="{}" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.demandRequestCompany" placeholder="请输入提出公司" />
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandDepartment" title="提交部门" :span="8" :item-render="{}" >
                    <template #default="{ data }">
                      <vxe-select v-model="data.demandDepartment" placeholder="请选择提交部门" clearable>
                        <vxe-option
                                v-for="dict in rpa_dept"
                                :key="dict.value"
                                :label="dict.label"
                                :value="dict.value"
/>
                      </vxe-select>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandConstituencies" title="组别" :span="8" :item-render="{}" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.demandConstituencies" placeholder="请输入组别"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item title="是否为系统问题" field="isProject" :span="8" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-select v-model="data.isProject" placeholder="请选择" clearable>
                        <vxe-option
                                v-for="dict in common_isnot"
                                :key="dict.value"
                                :label="dict.label"
                                :value="dict.value"/>
                      </vxe-select>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandType" title="业务模块" :span="8" :item-render="{}" >
                    <template #default="{ data }">
                      <vxe-select v-model="data.demandType" placeholder="请选择业务模块" clearable>
                        <vxe-option
                                v-for="dict in rpa_vc"
                                :key="dict.value"
                                :label="dict.label"
                                :value="dict.value"
/>
                      </vxe-select>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandObjective" title="作业环节" :span="8" :item-render="{}" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.demandObjective" placeholder="请输入例如对账批次生成，对账-量差，开票的作业环节"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandScope" title="涉及卖场" :span="8" :item-render="{}" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.demandScope" placeholder="请输入涉及卖场"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandSystem" title="影响系统" :span="8" :item-render="{}" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.demandSystem" placeholder="请输入影响系统"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandDesc" title="现状" :span="8" :item-render="{}" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.demandDesc" placeholder="请输入现状描述"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="suggestedScenary" title="建议方案" :span="8" :item-render="{}" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.suggestedScenary" placeholder="请输入建议方案"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandIncome" title="需求/预期收益" :span="8" :item-render="{}" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.demandIncome" placeholder="请输入预期收益"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="optimizationType" title="优化类型" :span="8" :item-render="{}" >
                    <template #default="{ data }">
                      <vxe-select v-model="data.optimizationType" placeholder="请选择优化类型" clearable>
                        <vxe-option
                                v-for="dict in optimization_type"
                                :key="dict.value"
                                :label="dict.label"
                                :value="dict.value"
/>
                      </vxe-select>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item :span="24" :item-render="{}">
                    <el-divider></el-divider>
                  </vxe-form-item>
                  <vxe-form-item field="incomeDays" title="预期收益（文字描述）" :span="8" :item-render="{}">
                    <template #default="{ data }">
                      <div style="display: flex; align-items: center; white-space: nowrap;">
                        <vxe-input v-model="data.incomeDays" placeholder="请输入" />
                      </div>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandIncome" title="优化类型" :span="8" :item-render="{}" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.optimizationType" placeholder="请输入优化类型"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="incomeDaysBussiness" title="预期节约人天/年（共享）" :span="8" :item-render="{}">
                    <template #default="{ data }">
                      <div style="display: flex; align-items: center; white-space: nowrap;">
                        <vxe-input v-model="data.incomeDaysBussiness" placeholder="请输入" />
                      </div>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="incomeDaysFsscActual" title="预期节约人天/年（前端业务）" :span="8" :item-render="{}">
                    <template #default="{ data }">
                      <div style="display: flex; align-items: center; white-space: nowrap;">
                        <vxe-input v-model="data.incomeDaysFsscActual" placeholder="请输入" />
                      </div>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="incomeDaysBussinessActual" title="实际节约人天/年（共享）" :span="8" :item-render="{}">
                    <template #default="{ data }">
                      <div style="display: flex; align-items: center; white-space: nowrap;">
                        <vxe-input v-model="data.incomeDaysBussinessActual" placeholder="请输入" />
                      </div>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="incomeDaysFrontBussiness" title="实际节约人天/年（前端业务）" :span="8" :item-render="{}" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.incomeDaysFrontBussiness" placeholder="请输入部门负责人"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="departmentLeader" title="部门负责人" :span="8" :item-render="{}" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.departmentLeader" placeholder="请输入部门负责人"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="departmentRecommend" title="部门初审意见" :span="8" :item-render="{}" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.departmentRecommend" placeholder="请输入部门初审意见"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandLine" title="提交时是否实施" :span="8" :item-render="{}" >
                    <template #default="{ data }">
                      <vxe-select v-model="data.demandLine" placeholder="请选择" clearable>
                        <vxe-option
                                v-for="dict in common_isnot"
                                :key="dict.value"
                                :label="dict.label"
                                :value="dict.value"
/>
                      </vxe-select>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="departmentalEvaluators" title="流程与系统管理部评估人" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.departmentalEvaluators" placeholder="请输入评估人"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="developReviewers" title="审核人" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.developReviewers" placeholder="请输入审核人"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="developReviewTime" title="开发评估时间" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.developReviewTime" placeholder="日期选择" type="date"></vxe-input>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="developReviewFlag" title="开发评估结果" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.developReviewFlag" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="developDays" title="评估开发" :span="8" :item-render="{}" v-if="!isBusiness">
                    <template #default="{ data }">
                      <div style="display: flex; align-items: center; white-space: nowrap;">
                        <vxe-input v-model="data.developDays" placeholder="请输入" />
                        <span style="margin-left: 5px;">人天</span>
                      </div>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="developAppraisalOpinion" title="评估意见" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.developAppraisalOpinion" placeholder="请输入评估意见"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="projectType" title="需求类型" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-select v-model="data.projectType" placeholder="请选择需求类型" clearable>
                        <vxe-option
                                v-for="dict in project_type"
                                :key="dict.value"
                                :label="dict.label"
                                :value="dict.value"
/>
                      </vxe-select>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="level" title="优先级" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-select v-model="data.level" placeholder="请选择优先级" clearable>
                        <vxe-option
                                v-for="dict in rpa_level"
                                :key="dict.value"
                                :label="dict.label"
                                :value="dict.value"
/>
                      </vxe-select>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandSource" title="需求来源" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-select v-model="data.demandSource" placeholder="请选择需求来源" clearable>
                        <vxe-option
                                v-for="dict in rpa_source"
                                :key="dict.value"
                                :label="dict.label"
                                :value="dict.value"
/>
                      </vxe-select>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="demandSummary" title="需求概要" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.demandSummary" placeholder="请输入需求概要"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="fileUrl" title="需求文档地址" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.fileUrl" placeholder="请输入需求文档地址"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="developBlueprint" title="修改蓝图" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.developBlueprint" placeholder="请输入修改蓝图"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="developOperationManual" title="修改操作手册" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.developOperationManual" placeholder="请输入修改操作手册"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="planRefined" title="方案是否需细化" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.planRefined" placeholder="是/否"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item :span="24" :item-render="{}">
                    <el-divider></el-divider>
                  </vxe-form-item>
                  <vxe-form-item field="demandFlg" title="需求状态 【0 排期 1 试运行 2 开发 3 需求驳回】" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-select v-model="data.demandFlg" placeholder="0 排期 1 试运行 2 开发 3 需求驳回" clearable>
                        <vxe-option
                                v-for="dict in demand_flg"
                                :key="dict.value"
                                :label="dict.label"
                                :value="parseInt(dict.value)"
/>
                      </vxe-select>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="expectTime" title="排期时间" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.expectTime" placeholder="日期选择" type="date"></vxe-input>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="developName" title="开发人" :span="8" :item-render="{}" v-if="!isBusiness">
                    <template #default="{ data }">
                      <vxe-input v-model="data.developName" placeholder="请输入开发人"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="planStart" title="计划开始时间" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.planStart" placeholder="日期选择" type="date"></vxe-input>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="planEnd" title="计划结束时间" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.planEnd" placeholder="日期选择" type="date"></vxe-input>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="actualStart" title="实际开始时间" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.actualStart" placeholder="日期选择" type="date"></vxe-input>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="developDays" title="实际开发" :span="8" :item-render="{}" v-if="!isBusiness">
                    <template #default="{ data }">
                      <div style="display: flex; align-items: center; white-space: nowrap;">
                        <vxe-input v-model="data.actualDevelopDays" placeholder="请输入实际开发人天" />
                        <span style="margin-left: 5px;">人天</span>
                      </div>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="actualEnd" title="实际结束时间" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.actualEnd" placeholder="日期选择" type="date"></vxe-input>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="actualOnlineTime" title="实际上线时间" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.actualOnlineTime" placeholder="日期选择" type="date"></vxe-input>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="projectRemark" title="项目历程备注" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.projectRemark" placeholder="请输入项目备注"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="remark" title="备注" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-textarea v-model="data.remark" placeholder="请输入备注"></vxe-textarea>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="version" title="乐观锁版本号" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.version" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="isDeleted" title="是否删除 1表示是 0表示否" :span="8" :item-render="{}" v-if="!isBusiness" >
                    <template #default="{ data }">
                      <vxe-input v-model="data.isDeleted" placeholder="0/1 1表示是 0表示否"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item :span="24" :item-render="{}" >
                    <el-descriptions title="当前附件"> </el-descriptions>
                    <el-table
                            :data="form.ProDemandInfos"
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
                              style="width: 100%"
                      >
                        <div style="width: 100%">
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

    <!--需求转化为项目的弹窗-->
    <el-dialog title="需求转化为项目" v-model="showTransfer" width="80%" append-to-body>
        <el-form ref="form" :model="transform" :rules="transRules" label-width="150px" style="max-height: 80vh; overflow-y: auto;">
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
          </div>
        </template>
      </el-dialog>


    <!-- 查看详细信息 -->
    <vxe-modal v-model="showDetail" title="详细信息" width="80%" height="80%" min-width="800" min-height="400"
               resize show-zoom esc-closable destroy-on-close>
      <div style="height: 100%; overflow-y: auto;">
        <el-descriptions :column="2" border>
        <template #title>
          <span class="drawer-title">详细信息</span>
        </template>
              <el-descriptions-item label="项目名称">{{form.projectName}}</el-descriptions-item>
              <el-descriptions-item label="需求提出时间">{{form.demandTime}}</el-descriptions-item>
              <el-descriptions-item label="项目编号">{{form.projectCode}}</el-descriptions-item>
              <el-descriptions-item label="请求人/提出人">{{form.requestor}}</el-descriptions-item>
              <el-descriptions-item label="登记/跟进人">{{form.demandFollow}}</el-descriptions-item>
              <el-descriptions-item label="提出公司">{{form.demandRequestCompany}}</el-descriptions-item>
              <el-descriptions-item label="提交部门">{{form.demandDepartment}}</el-descriptions-item>
              <el-descriptions-item label="组别">{{form.demandConstituencies}}</el-descriptions-item>
              <el-descriptions-item label="业务模块">{{form.demandType}}</el-descriptions-item>
              <el-descriptions-item label="作业环节">{{form.demandObjective}}</el-descriptions-item>
              <el-descriptions-item label="涉及卖场">{{form.demandScope}}</el-descriptions-item>
              <el-descriptions-item label="影响系统">{{form.demandSystem}}</el-descriptions-item>
              <el-descriptions-item label="现状描述">{{form.demandDesc}}</el-descriptions-item>
              <el-descriptions-item label="建议方案">{{form.suggestedScenary}}</el-descriptions-item>
              <el-descriptions-item label="需求/预期收益">{{form.demandIncome}}</el-descriptions-item>
              <el-descriptions-item label="优化类型">{{form.optimizationType}}</el-descriptions-item>
              <el-descriptions-item label="共享预期节约人天/年">{{form.incomeDays}}</el-descriptions-item>
              <el-descriptions-item label="业务预期节约人天/年">{{form.incomeDaysBussiness}}</el-descriptions-item>
              <el-descriptions-item label="实际共享收益人天">{{form.incomeDaysFsscActual}}</el-descriptions-item>
              <el-descriptions-item label="实际业务收益人天">{{form.incomeDaysBussinessActual}}</el-descriptions-item>
              <el-descriptions-item label="部门负责人">{{form.departmentLeader}}</el-descriptions-item>
              <el-descriptions-item label="业务部门意见">{{form.departmentRecommend}}</el-descriptions-item>
              <el-descriptions-item label="提交时是否实施">{{form.demandLine}}</el-descriptions-item>
              <el-descriptions-item label="流程与系统管理部评估人">{{form.departmentalEvaluators}}</el-descriptions-item>
              <el-descriptions-item label="审核人">{{form.developReviewers}}</el-descriptions-item>
              <el-descriptions-item label="开发评估时间">{{form.developReviewTime}}</el-descriptions-item>
              <el-descriptions-item label="开发评估结果">{{form.developReviewFlag}}</el-descriptions-item>
              <el-descriptions-item label="评估开发人天">{{form.developDays}}</el-descriptions-item>
              <el-descriptions-item label="评估意见">{{form.developAppraisalOpinion}}</el-descriptions-item>
              <el-descriptions-item label="需求类型">{{form.projectType}}</el-descriptions-item>
              <el-descriptions-item label="优先级">{{form.level}}</el-descriptions-item>
              <el-descriptions-item label="需求来源">{{form.demandSource}}</el-descriptions-item>
              <el-descriptions-item label="需求概要">{{form.demandSummary}}</el-descriptions-item>
              <el-descriptions-item label="需求文档地址">{{form.fileUrl}}</el-descriptions-item>
              <el-descriptions-item label="修改蓝图">{{form.developBlueprint}}</el-descriptions-item>
              <el-descriptions-item label="修改操作手册">{{form.developOperationManual}}</el-descriptions-item>
              <el-descriptions-item label="方案是否需细化">{{form.planRefined}}</el-descriptions-item>
              <el-descriptions-item label="需求状态 【0 排期 1 开发 2 试运行 3 需求驳回】">{{form.demandFlg}}</el-descriptions-item>
              <el-descriptions-item label="排期时间">{{form.expectTime}}</el-descriptions-item>
              <el-descriptions-item label="开发人">{{form.developName}}</el-descriptions-item>
              <el-descriptions-item label="计划开始时间">{{form.planStart}}</el-descriptions-item>
              <el-descriptions-item label="计划结束时间">{{form.planEnd}}</el-descriptions-item>
              <el-descriptions-item label="实际开始时间">{{form.actualStart}}</el-descriptions-item>
              <el-descriptions-item label="实际开发人天">{{form.actualDevelopDays}}</el-descriptions-item>
              <el-descriptions-item label="实际结束时间">{{form.actualEnd}}</el-descriptions-item>
              <el-descriptions-item label="实际上线时间">{{form.actualOnlineTime}}</el-descriptions-item>
              <el-descriptions-item label="项目历程备注">{{form.projectRemark}}</el-descriptions-item>
              <el-descriptions-item label="备注">{{form.remark}}</el-descriptions-item>
<!--              <el-descriptions-item label="乐观锁版本号">{{form.version}}</el-descriptions-item>-->
<!--              <el-descriptions-item label="是否删除 1表示是 0表示否">{{form.isDeleted}}</el-descriptions-item>-->
              <!-- <el-descriptions-item label="关键词">{{form.demandKeyword}}</el-descriptions-item>
              <el-descriptions-item label="需求名">{{form.demandName}}</el-descriptions-item>
              <el-descriptions-item label="部门">{{form.department}}</el-descriptions-item> -->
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

<script setup name="ProDemand">
import {
  listProDemand,
  getProDemand,
  delProDemand,
  addProDemand,
  updateProDemand,
  addTrans,
  delFile,
  fileAdd,
} from "@/api/system/proDemand";
import { getprojects } from "@/api/system/proMonitor";
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from "vuedraggable";

import {getlayout, saveLayoutDept, saveLayoutPersonal} from "@//api/system/layout"
import {getCurrentInstance, nextTick, onMounted, onBeforeUnmount, reactive, ref, toRefs} from "vue";
import {getDept, listDept} from "@//api/system/dept";
import {getToken} from "@//utils/auth";
import {getUserProfile,getUser,filedownload,listSeleUser} from '@/api/system/user'
import { getFileUrl } from "@//file/awsFile";

const { proxy } = getCurrentInstance();
const tableRef = ref();
const toolbarRef = ref();
const { rpa_vc, demand_flg, common_isnot, optimization_type, project_type, rpa_level, rpa_source,rpa_deal_type,rpa_formal_flg,sys_dept_tag,rpa_dept } = proxy.useDict('rpa_vc', 'demand_flg', 'common_isnot', 'optimization_type', 'project_type', 'rpa_level', 'rpa_source','rpa_deal_type','rpa_formal_flg','sys_dept_tag','rpa_dept');
const proDemandList = ref([]);
const nickName=ref('');
const Company = ref('');
const demandCon=ref('');
const open = ref(false);
const loading = ref(true);
const showSearch = ref(false);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const showDetail = ref(false);
const fileList = ref([]);
const headers = ref({ Authorization: 'Bearer ' + getToken() })
const viewPdf = ref('');
const showPdf = ref(false);
//用于存储取回的项目code和项目名称
const projects = ref([]);

// 显隐列相关配置
const showLayoutSet = ref(false);
//业务修改界面展示不同表项
const isBusiness = ref(false);
// 列信息
const columnList = ref([

    {
      label: '项目名称',
      prop: "projectName",
      width: "200",
      visible: true
    },
    {
      label: '需求编码',
      prop: "demandCoding",
      width: "200",
      visible: true
    },
    {
      label: '日期',
      prop: "demandTime",
      width: "200",
      visible: true
    },
    {
      label: '需求提出人',
      prop: "requestor",
      width: "200",
      visible: true
    },
    {
      label: '项目登记/跟进人',
      prop: "demandFollow",
      width: "200",
      visible: true
    },
    {
      label: '提出公司',
      prop: "demandRequestCompany",
      width: "200",
      visible: true
    },
    {
      label: '提交部门',
      prop: "demandDepartment",
      width: "200",
      visible: true
    },
    {
      label: '组别',
      prop: "demandConstituencies",
      width: "200",
      visible: true
    },
    {
      label: '是否项目',
      prop: "isProject",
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
      label: '影响系统',
      prop: "demandSystem",
      width: "200",
      visible: true
    },
    {
      label: '现状',
      prop: "demandDesc",
      width: "200",
      visible: true
    },
    {
      label: '建议方案',
      prop: "suggestedScenary",
      width: "200",
      visible: true
    },
    {
      label: '需求/预期收益',
      prop: "demandIncome",
      width: "200",
      visible: true
    },
    {
      label: '优化类型',
      prop: "optimizationType",
      width: "200",
      visible: true
    },
    {
      label: '预期收益（文字描述）',
      prop: "incomeDays",
      width: "200",
      visible: true
    },
    {
      label: '优化类型',
      prop: "optimizationType",
      width: "200",
      visible: true
    },
    {
      label: '预期节约人天/年\n' +
              '（共享）',
      prop: "incomeDaysBussiness",
      width: "200",
      visible: true
    },
    {
      label: '预期节约人天/年\n' +
              '（前端业务）',
      prop: "incomeDaysFsscActual",
      width: "200",
      visible: true
    },
    {
      label: '实际节约人天/年（共享）',
      prop: "incomeDaysBussinessActual",
      width: "200",
      visible: true
    },
    {
      label: '实际节约人天/年（前端业务）',
      prop: "incomeDaysFrontBussiness",
      width: "200",
      visible: true
    },
    {
      label: '部门负责人',
      prop: "departmentLeader",
      width: "200",
      visible: true
    },
    {
      label: '部门初审意见',
      prop: "departmentRecommend",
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
      label: '需求来源(JIRA单号)',
      prop: "demandSource",
      width: "200",
      visible: true
    },
    {
      label: '流程与系统管理部评估人',
      prop: "departmentalEvaluators",
      width: "200",
      visible: true
    },
    {
      label: '审核人',
      prop: "developReviewers",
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
      label: '评估开发人天',
      prop: "developDays",
      width: "200",
      visible: true
    },
    {
      label: '评估意见',
      prop: "developAppraisalOpinion",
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
      label: '优先级',
      prop: "level",
      width: "200",
      visible: true
    },
    {
      label: '需求概要',
      prop: "demandSummary",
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
      label: '修改蓝图',
      prop: "developBlueprint",
      width: "200",
      visible: true
    },
    {
      label: '修改操作手册',
      prop: "developOperationManual",
      width: "200",
      visible: true
    },
    {
      label: '方案是否需细化',
      prop: "planRefined",
      width: "200",
      visible: true
    },
    {
      label: '需求状态 【0 排期 1 开发 2 试运行 3 需求驳回】',
      prop: "demandFlg",
      width: "200",
      visible: true
    },
    {
      label: '排期时间',
      prop: "expectTime",
      width: "200",
      visible: true
    },
    {
      label: '开发人',
      prop: "developName",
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
      label: '实际开始时间',
      prop: "actualStart",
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
      label: '实际结束时间',
      prop: "actualEnd",
      width: "200",
      visible: true
    },
    {
      label: '实际上线时间',
      prop: "actualOnlineTime",
      width: "200",
      visible: true
    },
    {
      label: '项目历程备注',
      prop: "projectRemark",
      width: "200",
      visible: true
    },
    {
      label: '项目编号',
      prop: "projectCode",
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
  url: import.meta.env.VITE_APP_BASE_API + "/fop-system/proDemand/importData"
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
          demandRequestCompany: null,
          demandDepartment: null,
          demandConstituencies: null,
          demandType: null,
          demandObjective: null,
          demandScope: null,
          demandSystem: null,
          demandDesc: null,
          suggestedScenary: null,
          demandIncome: null,
          optimizationType: null,
          incomeDays: null,
          incomeDaysBussiness: null,
          incomeDaysFsscActual: null,
          incomeDaysBussinessActual: null,
          departmentLeader: null,
          departmentRecommend: null,
          demandLine: null,
          departmentalEvaluators: null,
          developReviewers: null,
          developReviewTime: null,
          developReviewFlag: null,
          developDays: null,
          developAppraisalOpinion: null,
          projectType: null,
          projectName: null,
          level: null,
          demandSource: null,
          demandSummary: null,
          fileUrl: null,
          developBlueprint: null,
          developOperationManual: null,
          planRefined: null,
          demandFlg: null,
          expectTime: null,
          developName: null,
          planStart: null,
          planEnd: null,
          actualStart: null,
          actualDevelopDays: null,
          actualEnd: null,
          actualOnlineTime: null,
          projectRemark: null,
          projectCode:null,
          incomeDaysFrontBussiness:null,
          demandCoding:null,
          isProject:null,
  },
  user: {
    //用于自显示信息
    nickName: null,//用户昵称
    userCode: null,//员工编号
    myDept: null,//所属部门
    myTeam: null,//所属组别
    myCompany: null,//所属公司
    serviceTime: null,//服务时长
    directBossId: null,//直接领导id
  },
  formRules: {
          demandTime: [
          { required: true, message: "需求提出时间不能为空"}
        ],
          requestor: [
          { required: true, message: "请求人/提出人不能为空"}
        ],
          demandDepartment: [
          { required: true, message: "提交部门不能为空"}
        ],
          demandConstituencies: [
          { required: true, message: "组别不能为空"}
        ],
          demandObjective: [
          { required: true, message: "作业环节不能为空"}
        ],
          demandScope: [
          { required: true, message: "涉及卖场不能为空"}
        ],
          demandSystem: [
          { required: true, message: "影响系统不能为空"}
        ],
          demandDesc: [
          { required: true, message: "现状描述不能为空"}
        ],
          demandIncome: [
          { required: true, message: "需求/预期收益不能为空"}
        ],
          optimizationType: [
          { required: true, message: "优化类型不能为空"}
        ],
          demandLine: [
          { required: true, message: "提交时是否实施不能为空"}
        ],
          projectName: [
            { required: true, message: "提交时是否实施不能为空"}
          ],
  }
});
const { queryParams, form, formRules,user} = toRefs(data);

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
  getlayout("system_proDemand").then(res => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), "system_proDemand").then(() => {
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
      saveLayoutDept(JSON.stringify(columnList.value), "system_proDemand", layout.layoutDeptId).then(() => {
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
  listProDemand(queryParams.value).then(response => {
    proDemandList.value = response.rows;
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
  demandRequestCompany: null,
  demandDepartment: null,
  demandConstituencies: null,
  demandType: null,
  demandObjective: null,
  demandScope: null,
  demandSystem: null,
  demandDesc: null,
  suggestedScenary: null,
  demandIncome: null,
  optimizationType: null,
  incomeDays: null,
  incomeDaysBussiness: null,
  incomeDaysFsscActual: null,
  incomeDaysBussinessActual: null,
  departmentLeader: null,
  departmentRecommend: null,
  demandLine: null,
  departmentalEvaluators: null,
  developReviewers: null,
  developReviewTime: null,
  developReviewFlag: null,
  developDays: null,
  developAppraisalOpinion: null,
  projectType: null,
  projectName: null,
  level: null,
  demandSource: null,
  demandSummary: null,
  fileUrl: null,
  developBlueprint: null,
  developOperationManual: null,
  planRefined: null,
  demandFlg: null,
  expectTime: null,
  developName: null,
  planStart: null,
  planEnd: null,
  actualStart: null,
  actualDevelopDays: null,
  actualEnd: null,
  actualOnlineTime: null,
  projectRemark: null,
  updateTime: null,
  createBy: null,
  createTime: null,
  updateBy: null,
  remark: null,
  version: null,
  isDeleted: null,
  demandKeyword: null,
  demandName: null,
  department: null,
  demandRemark: null,
  output: null,
  outputPan: null,
  projectCode: null,
  incomeDaysFrontBussiness:null,
  demandCoding:null,
  isProject:null,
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
  isBusiness.value = true;
  title.value = "添加业务需求";
  form.value.demandFollow = nickName.value
  form.value.demandConstituencies=demandCon.value
  form.value.demandRequestCompany=Company.value
  form.value.demandTime=new Date()
}   
// 开发修改按钮操作
function handleUpdate(row) {
  reset();
  const id = row.id || checkedRows.value.map(item => item.id)
  getProDemand(id).then(response => {
    form.value = response.data;
    open.value = true;
    isBusiness.value = false;
    title.value = "调整业务需求";
  });
}
// 业务修改按钮操作
function handleUpdateBusiness(row) {
  reset();
  const id = row.id || checkedRows.value.map(item => item.id)
  getProDemand(id).then(response => {
    form.value = response.data;
    open.value = true;
    isBusiness.value = true;
    title.value = "修改业务需求";
  });
}
// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    const data = []
    for (let i = 0; i < fileList.value.length; i++) {
      data.push({
        fileUrl: JSON.stringify(fileList.value[i])
      })
    }
    form.value.ProDemandInfos = data
    updateProDemand(form.value).then(() => {
      VXETable.modal.message({content:"修改成功", status:'success'});
      open.value = false;
      isBusiness.value = false;
      getList();
    }).catch((error)=>{
      VXETable.modal.confirm({content:error,status:'error'});
    })
    const dataArray = []
    for (let i = 0; i < fileList.value.length; i++) {
      dataArray.push({
        id: form.value.id,
        fileUrl: JSON.stringify(fileList.value[i]),
      })
    }
    fileAdd(dataArray).then(r => {
      open.value = false;
      VXETable.modal.message({content:"文件提交成功", status:'success'});
      getList();
    })
  } else {
    const data = []
    for (let i = 0; i < fileList.value.length; i++) {
      data.push({
        fileUrl: JSON.stringify(fileList.value[i])
      })
    }
    form.value.ProDemandInfos = data
    addProDemand(form.value).then(() => {
      VXETable.modal.message({content:"新增成功", status:'success'});
      open.value = false;
      isBusiness.value = false;
      getList();
      open.value = false;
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
    return delProDemand(ids);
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


// 导出按钮操作
function handleExport() {
  proxy.download('fop-system/proDemand/export', {
    ...queryParams.value
  }, `业务需求_${new Date().getTime()}.xlsx`)
}

// 查看详情
function onOpenDetail(row){
  reset();
  const id = row.id || checkedRows.value.map(item => item.id)
  getProDemand(id).then(response => {
    form.value = response.data;
    showDetail.value = true;
  });
}

// 导入按钮操作
function handleImport() {
  upload.title = "业务需求导入";
  upload.open = true;
}
// 下载模板操作
function importTemplate() {
  proxy.download("fop-system/proDemand/importTemplate", {
  }, `ProDemand_template_${new Date().getTime()}.xlsx`);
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

/**
 * 需求转化为项目
 */
 const transform = ref()
const showTransfer = ref(false)
const transIds = ref()
function genProject(row) {
  const ids = row.id || checkedRows.value.map(item => item.id); // 当前选中的项目数量
  transIds.value = ids
  transReset()
  //根据ids（即id）给新页面中的projectName赋值
  getProDemand(ids).then(response => {
    transform.value.projectName = response.data.projectName;
  });
  console.log(ids)
  console.log('-----------------')
  console.log(row.projectName)
  showTransfer.value = true
}
// trans表单重置
function transReset() {
  transform.value = {
    // projectName: null,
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

// 获取用户信息
function getUserData() {
  getUserProfile().then((response) => {
    // 将 response.data 的所有属性解构并赋值给 data.user
    data.queryParams = {
      ...response.data,
      nickName: response.data.nickName,
      userCode: response.data.userCode,
      myDept: response.data.myDept,
      myTeam: response.data.myTeam,
      myCompany: response.data.myCompany,
      serviceTime: response.data.serviceTime,
      directBossId: response.data.directBossId
    };
    nickName.value = response.data.nickName
    Company.value = response.data.myCompany
    demandCon.value= response.data.myTeam
    getList()
  })
}
//获取用户领导
function getLeader(){
  getUser(userId).then((response) => {
    // 将 response.data 的所有属性解构并赋值给 data.user
    data.queryParams = {
      ...response.data,
      nickName: response.data.nickName,
      userCode: response.data.userCode,
      myDept: response.data.myDept,
      myTeam: response.data.myTeam,
      myCompany: response.data.myCompany,
      serviceTime: response.data.serviceTime,
      directBossId: response.data.directBossId
    };
    nickName.value = response.data.nickName
    Company.value = response.data.myCompany
    demandCon.value= response.data.myTeam
    getList()
  })
}

//文件上传相关方法

//预览方法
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

//删除方法
function del(data) {
  if (confirm('你确定要删除这个条目吗?')) {
    form.value.ProDemandInfos = form.value.ProDemandInfos.filter(item => item.id !== data.id);
    delFile(data.id).then(r => {
      getProDemand(data.id).then(response => {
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

//点击显示详细的超链接
function handleLook(row) {
  reset();
  const id = row.id || checkedRows.value.map(item => item.id)
  getProDemand(id).then(response => {
    form.value = response.data;
    showDetail.value = true;
  });
}

//获取全量项目名称
function getAllProMonitor() {
  getprojects().then(response => {
    projects.value = response.data;
    console.log(projects.value)
  });
}
onMounted(() => {
  // 获取数据(用于初始化数据)
  getUserData()
  // 初始化自定义布局
  initLayout();
  // 获取数据
  getList();
  getAllProMonitor();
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
  .form-item-with-unit {
    display: flex;
    align-items: center;
    margin-bottom: 16px; /* 增加表单项之间的间距 */
  }
  .unit {
    margin-left: 8px; /* 确保单位提示与输入框之间有一定的间距 */
    white-space: nowrap; /* 防止文本换行 */
    overflow: hidden; /* 隐藏溢出的文本 */
    text-overflow: ellipsis; /* 使用省略号表示被隐藏的文本 */
  }
</style>