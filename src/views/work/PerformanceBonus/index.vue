<template>
  <div class="app-container">
    <!--查询表单-->
    <vxe-form
      :data="queryParams"
      v-show="showSearch"
      title-align="right"
      title-width="100"
      @submit="handleQuery"
      @reset="resetQuery"
    >
      <vxe-form-item title="导入批次单号" field="batchId" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.batchId"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="绩效奖金期间" field="bonusCycle" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.bonusCycle"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="部门" field="dept" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.dept"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="小组" field="evaluationTeam" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.evaluationTeam"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="用工性质" field="employmentNature" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.employmentNature"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="员工号" field="ownerId" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.ownerId"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="姓名" field="userName" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.userName"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="月绩效奖金合计-审单"
        field="monthBonusTotal"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.monthBonusTotal"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="月基本绩效奖金-审单" field="monthBonus" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.monthBonus"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="月标准工作日" field="monthWorkDays" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.monthWorkDays"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="非审单天数" field="documentExamNoDays" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.documentExamNoDays"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="非审单时长" field="documentExamNoTimes" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.documentExamNoTimes"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="月处理标准单量"
        field="monthDocumentStandCount"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.monthDocumentStandCount"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="月审单错误标准单量(扣非审单)"
        field="monthDocumentErrorCount"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.monthDocumentErrorCount"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="月处理有效标准单量"
        field="monthDocumentAvaibleCount"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.monthDocumentAvaibleCount"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="错误率" field="errorPercent" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.errorPercent"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="标准单单价" field="taskpoolDocumentPrice" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.taskpoolDocumentPrice"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="错误率系数" field="errorPercentParam" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.errorPercentParam"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="质量事故发生次数"
        field="qualityAccidentTimes"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.qualityAccidentTimes"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="质量事故发生期间"
        field="qualityAccidentDate"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.qualityAccidentDate"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="质量事故扣款系数"
        field="qualityAccidentParam"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.qualityAccidentParam"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="质量事故发生期间的月基本绩效奖金"
        field="qualityAccidentDateBonus"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.qualityAccidentDateBonus"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="质量事故绩效扣款"
        field="qualityAccidentBonus"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.qualityAccidentBonus"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="月绩效奖金合计-审邮件"
        field="monthBonusTotalMail"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.monthBonusTotalMail"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="月基本绩效奖金-审邮件"
        field="monthBonusStandMail"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.monthBonusStandMail"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="邮件处理的标准工作日" field="workDaysMail" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.workDaysMail"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="邮件处理量" field="workCountMail" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.workCountMail"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="月度审核核减金额"
        field="monthAuditDeductionAmount"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.monthAuditDeductionAmount"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="质量瑕疵对应的核减金额"
        field="monthAccidentDeductionAmount"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.monthAccidentDeductionAmount"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="月度核减绩效奖金"
        field="monthDeductionAmount"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.monthDeductionAmount"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="参与考评岗位" field="evaluationPosition" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.evaluationPosition"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="绩效考评等级" field="evaluationLevelMonth" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.evaluationLevelMonth"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="月度考评绩效系数"
        field="monthEvaluationParam"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.monthEvaluationParam"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="月度绩效考评奖金"
        field="monthEvaluationBonus"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.monthEvaluationBonus"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="实习月度补贴总额"
        field="monthInternshipSubsidyAmount"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.monthInternshipSubsidyAmount"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="实习审单金额"
        field="monthInternshipWorkAmount"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.monthInternshipWorkAmount"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="实习日补贴标准"
        field="dayInternshipSubsidyAmount"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.dayInternshipSubsidyAmount"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="实习非审单补贴"
        field="dayInternshipSubsidyNonAmount"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.dayInternshipSubsidyNonAmount"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="单据流转状态" field="billFlag" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.billFlag"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item>
        <template #default>
          <vxe-button type="submit" status="primary">搜索</vxe-button>
          <vxe-button type="reset">重置</vxe-button>
        </template>
      </vxe-form-item>
    </vxe-form>
    <!--工具栏-->
    <vxe-toolbar ref="toolbarRef">
      <template #buttons>
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button
              type="primary"
              plain
              icon="Plus"
              @click="handleAdd"
              v-hasPermi="['work:PerformanceBonus:add']"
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
              v-hasPermi="['work:PerformanceBonus:edit']"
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
              v-hasPermi="['work:PerformanceBonus:remove']"
              >删除</el-button
            >
          </el-col>
          <el-col :span="1.5">
            <el-button color="#7B68EE" plain icon="Comment" :disabled="single" @click="onOpenDetail"
              >详情</el-button
            >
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
            v-hasPermi="['work:PerformanceBonus:import']"
          />
        </el-tooltip>
        <!--导出-->
        <el-tooltip effect="dark" :content="'导出'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-download"
            @click="handleExport"
            v-hasPermi="['work:PerformanceBonus:export']"
          />
        </el-tooltip>
        <!--刷新-->
        <el-tooltip effect="dark" content="刷新" placement="top">
          <vxe-button class="tool-item" circle icon="vxe-icon-refresh" @click="handleQuery()" />
        </el-tooltip>
        <!--隐藏搜索-->
        <el-tooltip effect="dark" :content="showSearch ? '隐藏搜索' : '显示搜索'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-search"
            @click="showSearch = !showSearch"
          />
        </el-tooltip>
        <!--排序-->
        <el-tooltip effect="dark" :content="'排序配置'" placement="top">
          <vxe-button class="tool-item" circle icon="vxe-icon-sort" @click="onClickSort" />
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
                    <el-row type="flex" justify="center" align="middle">
                      <el-col :span="4" style="cursor: move">
                        <el-icon><Rank /></el-icon>
                      </el-col>
                      <el-col :span="20">
                        <vxe-checkbox
                          v-model="element.visible"
                          :content="element.label"
                          size="default"
                          :checked-value="true"
                          :unchecked-value="false"
                        >
                        </vxe-checkbox>
                      </el-col>
                    </el-row>
                  </template>
                </draggable>
              </div>
              <el-row justify="end">
                <el-button type="warning" size="small" @click="handleLayoutSet">配置模板</el-button>
                <el-button type="primary" size="small" @click="personalLayout">保存</el-button>
              </el-row>
              <!--触发按钮-->
              <template #reference>
                <vxe-button
                  class="tool-item"
                  circle
                  icon="vxe-icon-custom-column"
                  style="float: right"
                ></vxe-button>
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
      :data="PerformanceBonusList"
      :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
      :column-config="{ resizable: true, isHover: true }"
      :row-config="{ isCurrent: true }"
      :scroll-y="{ enabled: true }"
      @checkbox-change="checkboxChange"
      @checkbox-all="selectAllCheckboxChange"
      class="mytable-scrollbar"
    >
      <vxe-column type="checkbox" width="50"></vxe-column>
      <vxe-column type="seq" width="50"></vxe-column>
      <template v-for="(column, index) of columnList" :key="index">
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
      :page-sizes="[20, 50, 100, 500, 1000, 5000, 10000]"
      :layouts="[
        'Home',
        'PrevJump',
        'PrevPage',
        'JumpNumber',
        'NextPage',
        'NextJump',
        'End',
        'Sizes',
        'FullJump',
        'Total'
      ]"
    >
    </vxe-pager>

    <!-- 添加或修改对话框 -->
    <vxe-modal
      v-model="open"
      :title="title"
      width="800"
      min-width="800"
      min-height="500"
      :loading="submitLoading"
      resize
      esc-closable
      show-zoom
      destroy-on-close
    >
      <template #default>
        <vxe-form
          :data="form"
          :rules="formRules"
          title-align="right"
          title-width="100"
          @submit="submitForm"
        >
          <vxe-form-item field="batchId" title="导入批次单号" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.batchId" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="bonusCycle" title="绩效奖金期间" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.bonusCycle" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="dept" title="部门" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.dept" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="evaluationTeam" title="小组" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.evaluationTeam" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="employmentNature" title="用工性质" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.employmentNature" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="ownerId" title="员工号" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.ownerId" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="userName" title="姓名" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.userName" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="monthBonusTotal"
            title="月绩效奖金合计-审单"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.monthBonusTotal" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="monthBonus" title="月基本绩效奖金-审单" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.monthBonus" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="monthWorkDays" title="月标准工作日" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.monthWorkDays" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="documentExamNoDays" title="非审单天数" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.documentExamNoDays" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="documentExamNoTimes" title="非审单时长" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.documentExamNoTimes" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="monthDocumentStandCount"
            title="月处理标准单量"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.monthDocumentStandCount" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="monthDocumentErrorCount"
            title="月审单错误标准单量(扣非审单)"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.monthDocumentErrorCount" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="monthDocumentAvaibleCount"
            title="月处理有效标准单量"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.monthDocumentAvaibleCount" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="errorPercent" title="错误率" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.errorPercent" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="taskpoolDocumentPrice"
            title="标准单单价"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.taskpoolDocumentPrice" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="errorPercentParam" title="错误率系数" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.errorPercentParam" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="qualityAccidentTimes"
            title="质量事故发生次数"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.qualityAccidentTimes" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="qualityAccidentDate"
            title="质量事故发生期间"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.qualityAccidentDate" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="qualityAccidentParam"
            title="质量事故扣款系数"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.qualityAccidentParam" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="qualityAccidentDateBonus"
            title="质量事故发生期间的月基本绩效奖金"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.qualityAccidentDateBonus" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="qualityAccidentBonus"
            title="质量事故绩效扣款"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.qualityAccidentBonus" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="monthBonusTotalMail"
            title="月绩效奖金合计-审邮件"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.monthBonusTotalMail" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="monthBonusStandMail"
            title="月基本绩效奖金-审邮件"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.monthBonusStandMail" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="workDaysMail"
            title="邮件处理的标准工作日"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.workDaysMail" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="workCountMail" title="邮件处理量" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.workCountMail" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="monthAuditDeductionAmount"
            title="月度审核核减金额"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.monthAuditDeductionAmount" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="monthAccidentDeductionAmount"
            title="质量瑕疵对应的核减金额"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input
                v-model="data.monthAccidentDeductionAmount"
                placeholder="请输入"
                clearable
              />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="monthDeductionAmount"
            title="月度核减绩效奖金"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.monthDeductionAmount" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="evaluationPosition"
            title="参与考评岗位"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.evaluationPosition" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="evaluationLevelMonth"
            title="绩效考评等级"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.evaluationLevelMonth" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="monthEvaluationParam"
            title="月度考评绩效系数"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.monthEvaluationParam" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="monthEvaluationBonus"
            title="月度绩效考评奖金"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.monthEvaluationBonus" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="monthInternshipSubsidyAmount"
            title="实习月度补贴总额"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input
                v-model="data.monthInternshipSubsidyAmount"
                placeholder="请输入"
                clearable
              />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="monthInternshipWorkAmount"
            title="实习审单金额"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.monthInternshipWorkAmount" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="dayInternshipSubsidyAmount"
            title="实习日补贴标准"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.dayInternshipSubsidyAmount" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="dayInternshipSubsidyNonAmount"
            title="实习非审单补贴"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input
                v-model="data.dayInternshipSubsidyNonAmount"
                placeholder="请输入"
                clearable
              />
            </template>
          </vxe-form-item>
          <vxe-form-item field="billFlag" title="单据流转状态" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.billFlag" placeholder="请输入" clearable />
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
    <vxe-modal
      v-model="showDetail"
      title="详细信息"
      width="800"
      min-width="800"
      resize
      show-zoom
      esc-closable
      destroy-on-close
    >
      <el-descriptions :column="2" border>
        <template #title>
          <span class="drawer-title">详细信息</span>
        </template>
        <el-descriptions-item label="导入批次单号">{{ form.batchId }}</el-descriptions-item>
        <el-descriptions-item label="绩效奖金期间">{{ form.bonusCycle }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{ form.dept }}</el-descriptions-item>
        <el-descriptions-item label="小组">{{ form.evaluationTeam }}</el-descriptions-item>
        <el-descriptions-item label="用工性质">{{ form.employmentNature }}</el-descriptions-item>
        <el-descriptions-item label="员工号">{{ form.ownerId }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ form.userName }}</el-descriptions-item>
        <el-descriptions-item label="月绩效奖金合计-审单">{{
          form.monthBonusTotal
        }}</el-descriptions-item>
        <el-descriptions-item label="月基本绩效奖金-审单">{{
          form.monthBonus
        }}</el-descriptions-item>
        <el-descriptions-item label="月标准工作日">{{ form.monthWorkDays }}</el-descriptions-item>
        <el-descriptions-item label="非审单天数">{{
          form.documentExamNoDays
        }}</el-descriptions-item>
        <el-descriptions-item label="非审单时长">{{
          form.documentExamNoTimes
        }}</el-descriptions-item>
        <el-descriptions-item label="月处理标准单量">{{
          form.monthDocumentStandCount
        }}</el-descriptions-item>
        <el-descriptions-item label="月审单错误标准单量(扣非审单)">{{
          form.monthDocumentErrorCount
        }}</el-descriptions-item>
        <el-descriptions-item label="月处理有效标准单量">{{
          form.monthDocumentAvaibleCount
        }}</el-descriptions-item>
        <el-descriptions-item label="错误率">{{ form.errorPercent }}</el-descriptions-item>
        <el-descriptions-item label="标准单单价">{{
          form.taskpoolDocumentPrice
        }}</el-descriptions-item>
        <el-descriptions-item label="错误率系数">{{ form.errorPercentParam }}</el-descriptions-item>
        <el-descriptions-item label="质量事故发生次数">{{
          form.qualityAccidentTimes
        }}</el-descriptions-item>
        <el-descriptions-item label="质量事故发生期间">{{
          form.qualityAccidentDate
        }}</el-descriptions-item>
        <el-descriptions-item label="质量事故扣款系数">{{
          form.qualityAccidentParam
        }}</el-descriptions-item>
        <el-descriptions-item label="质量事故发生期间的月基本绩效奖金">{{
          form.qualityAccidentDateBonus
        }}</el-descriptions-item>
        <el-descriptions-item label="质量事故绩效扣款">{{
          form.qualityAccidentBonus
        }}</el-descriptions-item>
        <el-descriptions-item label="月绩效奖金合计-审邮件">{{
          form.monthBonusTotalMail
        }}</el-descriptions-item>
        <el-descriptions-item label="月基本绩效奖金-审邮件">{{
          form.monthBonusStandMail
        }}</el-descriptions-item>
        <el-descriptions-item label="邮件处理的标准工作日">{{
          form.workDaysMail
        }}</el-descriptions-item>
        <el-descriptions-item label="邮件处理量">{{ form.workCountMail }}</el-descriptions-item>
        <el-descriptions-item label="月度审核核减金额">{{
          form.monthAuditDeductionAmount
        }}</el-descriptions-item>
        <el-descriptions-item label="质量瑕疵对应的核减金额">{{
          form.monthAccidentDeductionAmount
        }}</el-descriptions-item>
        <el-descriptions-item label="月度核减绩效奖金">{{
          form.monthDeductionAmount
        }}</el-descriptions-item>
        <el-descriptions-item label="参与考评岗位">{{
          form.evaluationPosition
        }}</el-descriptions-item>
        <el-descriptions-item label="绩效考评等级">{{
          form.evaluationLevelMonth
        }}</el-descriptions-item>
        <el-descriptions-item label="月度考评绩效系数">{{
          form.monthEvaluationParam
        }}</el-descriptions-item>
        <el-descriptions-item label="月度绩效考评奖金">{{
          form.monthEvaluationBonus
        }}</el-descriptions-item>
        <el-descriptions-item label="实习月度补贴总额">{{
          form.monthInternshipSubsidyAmount
        }}</el-descriptions-item>
        <el-descriptions-item label="实习审单金额">{{
          form.monthInternshipWorkAmount
        }}</el-descriptions-item>
        <el-descriptions-item label="实习日补贴标准">{{
          form.dayInternshipSubsidyAmount
        }}</el-descriptions-item>
        <el-descriptions-item label="实习非审单补贴">{{
          form.dayInternshipSubsidyNonAmount
        }}</el-descriptions-item>
        <el-descriptions-item label="单据流转状态">{{ form.billFlag }}</el-descriptions-item>
      </el-descriptions>
    </vxe-modal>

    <!--页面模板配置-->
    <vxe-modal
      v-model="showLayoutSet"
      title="配置页面布局模板"
      width="500"
      min-width="500"
      resize
      show-zoom
      esc-closable
      destroy-on-close
    >
      <vxe-form :data="layout" title-width="100" @submit="departmentLayout">
        <vxe-form-item
          field="layoutDeptId"
          title="模板级别"
          :item-render="{}"
          :title-prefix="{
            message: '请选择 公司/部门/小组 以配置模板级别',
            icon: 'vxe-icon-question-circle-fill'
          }"
        >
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
    <vxe-modal
      v-model="showSortModal"
      title="排序配置"
      width="700"
      min-width="700"
      resize
      show-zoom
      esc-closable
      destroy-on-close
    >
      <el-row :gutter="10" type="flex" style="flex-wrap: wrap">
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
              chosenClass="chosenClass"
            >
              <template #item="{ element }">
                <el-row justify="space-between" type="flex" align="middle" style="cursor: move">
                  <el-col :span="4">
                    <el-icon><Rank /></el-icon>
                  </el-col>
                  <el-col :span="14">
                    {{ element.column.label }}
                  </el-col>
                  <el-col :span="6">
                    <vxe-switch
                      v-model="element.sort"
                      :open-value="true"
                      :close-value="false"
                      open-label="升序"
                      close-label="降序"
                    ></vxe-switch>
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
              chosenClass="chosenClass"
            >
              <template #item="{ element }">
                <el-row justify="space-between" type="flex" align="middle" style="cursor: move">
                  <el-col :span="4">
                    <el-icon><Rank /></el-icon>
                  </el-col>
                  <el-col :span="14">
                    {{ element.column.label }}
                  </el-col>
                  <el-col :span="6">
                    <vxe-switch
                      v-model="element.sort"
                      :open-value="true"
                      :close-value="false"
                      open-label="升序"
                      close-label="降序"
                    ></vxe-switch>
                  </el-col>
                </el-row>
              </template>
            </draggable>
          </el-card>
        </el-col>
      </el-row>
      <el-row justify="end"
        ><vxe-button status="primary" @click="setSort" class="mt10">设置排序</vxe-button></el-row
      >
    </vxe-modal>

    <!-- 导入对话框 -->
    <vxe-modal
      v-model="upload.open"
      :title="upload.title"
      width="500"
      resize
      show-zoom
      esc-closable
      destroy-on-close
    >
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
          <upload-filled />
        </el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip text-center">
            <span>仅允许导入xls、xlsx格式文件。</span>
            <el-link
              type="primary"
              :underline="false"
              style="font-size: 12px; vertical-align: baseline"
              @click="importTemplate"
              >下载模板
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

<script setup name="PerformanceBonus">
import {
  listPerformanceBonus,
  getPerformanceBonus,
  delPerformanceBonus,
  addPerformanceBonus,
  updatePerformanceBonus
} from '@/api/work/PerformanceBonus'
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from 'vuedraggable'

import { getlayout, saveLayoutDept, saveLayoutPersonal } from '@//api/system/layout'
import {
  getCurrentInstance,
  nextTick,
  onMounted,
  onBeforeUnmount,
  reactive,
  ref,
  toRefs
} from 'vue'
import { getDept, listDept } from '@//api/system/dept'
import { getToken } from '@//utils/auth'

const { proxy } = getCurrentInstance()
const tableRef = ref()
const toolbarRef = ref()
const PerformanceBonusList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(false)
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref('')
const showDetail = ref(false)
// 显隐列相关配置
const showLayoutSet = ref(false)
// 列信息
const columnList = ref([
  {
    label: '导入批次单号',
    prop: 'batchId',
    width: '200',
    visible: true
  },
  {
    label: '绩效奖金期间',
    prop: 'bonusCycle',
    width: '200',
    visible: true
  },
  {
    label: '部门',
    prop: 'dept',
    width: '200',
    visible: true
  },
  {
    label: '小组',
    prop: 'evaluationTeam',
    width: '200',
    visible: true
  },
  {
    label: '用工性质',
    prop: 'employmentNature',
    width: '200',
    visible: true
  },
  {
    label: '员工号',
    prop: 'ownerId',
    width: '200',
    visible: true
  },
  {
    label: '姓名',
    prop: 'userName',
    width: '200',
    visible: true
  },
  {
    label: '月绩效奖金合计-审单',
    prop: 'monthBonusTotal',
    width: '200',
    visible: true
  },
  {
    label: '月基本绩效奖金-审单',
    prop: 'monthBonus',
    width: '200',
    visible: true
  },
  {
    label: '月标准工作日',
    prop: 'monthWorkDays',
    width: '200',
    visible: true
  },
  {
    label: '非审单天数',
    prop: 'documentExamNoDays',
    width: '200',
    visible: true
  },
  {
    label: '非审单时长',
    prop: 'documentExamNoTimes',
    width: '200',
    visible: true
  },
  {
    label: '月处理标准单量',
    prop: 'monthDocumentStandCount',
    width: '200',
    visible: true
  },
  {
    label: '月审单错误标准单量(扣非审单)',
    prop: 'monthDocumentErrorCount',
    width: '200',
    visible: true
  },
  {
    label: '月处理有效标准单量',
    prop: 'monthDocumentAvaibleCount',
    width: '200',
    visible: true
  },
  {
    label: '错误率',
    prop: 'errorPercent',
    width: '200',
    visible: true
  },
  {
    label: '标准单单价',
    prop: 'taskpoolDocumentPrice',
    width: '200',
    visible: true
  },
  {
    label: '错误率系数',
    prop: 'errorPercentParam',
    width: '200',
    visible: true
  },
  {
    label: '质量事故发生次数',
    prop: 'qualityAccidentTimes',
    width: '200',
    visible: true
  },
  {
    label: '质量事故发生期间',
    prop: 'qualityAccidentDate',
    width: '200',
    visible: true
  },
  {
    label: '质量事故扣款系数',
    prop: 'qualityAccidentParam',
    width: '200',
    visible: true
  },
  {
    label: '质量事故发生期间的月基本绩效奖金',
    prop: 'qualityAccidentDateBonus',
    width: '200',
    visible: true
  },
  {
    label: '质量事故绩效扣款',
    prop: 'qualityAccidentBonus',
    width: '200',
    visible: true
  },
  {
    label: '月绩效奖金合计-审邮件',
    prop: 'monthBonusTotalMail',
    width: '200',
    visible: true
  },
  {
    label: '月基本绩效奖金-审邮件',
    prop: 'monthBonusStandMail',
    width: '200',
    visible: true
  },
  {
    label: '邮件处理的标准工作日',
    prop: 'workDaysMail',
    width: '200',
    visible: true
  },
  {
    label: '邮件处理量',
    prop: 'workCountMail',
    width: '200',
    visible: true
  },
  {
    label: '月度审核核减金额',
    prop: 'monthAuditDeductionAmount',
    width: '200',
    visible: true
  },
  {
    label: '质量瑕疵对应的核减金额',
    prop: 'monthAccidentDeductionAmount',
    width: '200',
    visible: true
  },
  {
    label: '月度核减绩效奖金',
    prop: 'monthDeductionAmount',
    width: '200',
    visible: true
  },
  {
    label: '参与考评岗位',
    prop: 'evaluationPosition',
    width: '200',
    visible: true
  },
  {
    label: '绩效考评等级',
    prop: 'evaluationLevelMonth',
    width: '200',
    visible: true
  },
  {
    label: '月度考评绩效系数',
    prop: 'monthEvaluationParam',
    width: '200',
    visible: true
  },
  {
    label: '月度绩效考评奖金',
    prop: 'monthEvaluationBonus',
    width: '200',
    visible: true
  },
  {
    label: '实习月度补贴总额',
    prop: 'monthInternshipSubsidyAmount',
    width: '200',
    visible: true
  },
  {
    label: '实习审单金额',
    prop: 'monthInternshipWorkAmount',
    width: '200',
    visible: true
  },
  {
    label: '实习日补贴标准',
    prop: 'dayInternshipSubsidyAmount',
    width: '200',
    visible: true
  },
  {
    label: '实习非审单补贴',
    prop: 'dayInternshipSubsidyNonAmount',
    width: '200',
    visible: true
  },
  {
    label: '单据流转状态',
    prop: 'billFlag',
    width: '200',
    visible: true
  }
])
// 用户导入参数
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
  url: `${import.meta.env.VITE_APP_BASE_API}/work/PerformanceBonus/importData`
})
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    batchId: null,
    bonusCycle: null,
    dept: null,
    evaluationTeam: null,
    employmentNature: null,
    ownerId: null,
    userName: null,
    monthBonusTotal: null,
    monthBonus: null,
    monthWorkDays: null,
    documentExamNoDays: null,
    documentExamNoTimes: null,
    monthDocumentStandCount: null,
    monthDocumentErrorCount: null,
    monthDocumentAvaibleCount: null,
    errorPercent: null,
    taskpoolDocumentPrice: null,
    errorPercentParam: null,
    qualityAccidentTimes: null,
    qualityAccidentDate: null,
    qualityAccidentParam: null,
    qualityAccidentDateBonus: null,
    qualityAccidentBonus: null,
    monthBonusTotalMail: null,
    monthBonusStandMail: null,
    workDaysMail: null,
    workCountMail: null,
    monthAuditDeductionAmount: null,
    monthAccidentDeductionAmount: null,
    monthDeductionAmount: null,
    evaluationPosition: null,
    evaluationLevelMonth: null,
    monthEvaluationParam: null,
    monthEvaluationBonus: null,
    monthInternshipSubsidyAmount: null,
    monthInternshipWorkAmount: null,
    dayInternshipSubsidyAmount: null,
    dayInternshipSubsidyNonAmount: null,
    billFlag: null
  },
  formRules: {
    monthBonusTotal: [{ required: true, message: '月绩效奖金合计-审单不能为空' }],
    isDeleted: [{ required: true, message: '是否删除【1是 0否】不能为空' }]
  }
})
const { queryParams, form, formRules } = toRefs(data)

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
  single.value = checkedRows.value.length !== 1
  multiple.value = !checkedRows.value.length
}
function resetSingleMultiple() {
  single.value = true
  multiple.value = true
}
function selectAllCheckboxChange(checked) {
  checkedRows.value = checked.records
  single.value = checkedRows.value.length !== 1
  multiple.value = !checkedRows.value.length
}
// 初始化页面布局
function initLayout() {
  getlayout('work_PerformanceBonus').then((res) => {
    // 查询到了用户自定义布局
    if (res.msg !== null && res.msg !== undefined) {
      // 将布局json赋值给checkedColumnList
      const list = JSON.parse(res.msg)
      // 检查是否有后来新加的列
      for (let i = 0; i < columnList.value.length; i += 1) {
        if (list.some((item) => item.prop === columnList.value[i].prop) === false) {
          list.push(columnList.value[i])
        }
      }
      columnList.value = list
    }
    // 未查询到用户自定义布局，用原始布局即可
    initColumnSort()
  })
}
// 个人级别布局
function personalLayout() {
  saveLayoutPersonal(JSON.stringify(columnList.value), 'work_PerformanceBonus')
    .then(() => {
      VXETable.modal.message({ content: '个人布局保存成功', status: 'success' })
      showLayoutSet.value = false
    })
    .catch((error) => {
      // 提交失败后，建议用confirm框提示
      VXETable.modal.confirm({ content: error, status: 'error' })
    })
  initColumnSort()
}
// 部门级别布局
const deptOptions = ref([])
const layout = reactive({
  // 布局模板对应的部门
  layoutDeptId: null
})
function handleLayoutSet() {
  showLayoutSet.value = true
  listDept().then((response) => {
    deptOptions.value = proxy.handleTree(response.data, 'deptId')
  })
}
function departmentLayout() {
  getDept(layout.layoutDeptId).then((res) => {
    VXETable.modal.confirm(`模板配置层级为 ${res.data.deptName}`).then(() => {
      // 发送配置到后端
      saveLayoutDept(JSON.stringify(columnList.value), 'work_PerformanceBonus', layout.layoutDeptId)
        .then(() => {
          VXETable.modal.message({ content: '部门布局保存成功', status: 'success' })
          showLayoutSet.value = false
        })
        .catch((error) => {
          // 提交失败后，建议用confirm框提示
          VXETable.modal.confirm({ content: error, status: 'error' })
          showLayoutSet.value = false
        })
    })
  })
  initColumnSort()
}
// 列顺序拖拽后的事件
const getEend = () => {
  loading.value = true
  // console.log(columnList.value);
  loading.value = false
}

// 表头筛选功能
const filterOptions = ref([{ data: '' }])
const filterMethod = ({ option, row, column }) => {
  if (option.data) {
    return XEUtils.toValueString(row[column.field])
      .toUpperCase()
      .includes(option.data.toUpperCase())
  }
  return true
}

const clearSelected = () => {
  // 清空选择框
  tableRef.value.clearCheckboxRow()
}

// 集中排序功能
const groupA = ref({
  name: 'site',
  pull: true, // 可以拖入
  put: true // 可以拖出
})
const groupB = ref({
  name: 'site',
  pull: true,
  put: true
})
const showSortModal = ref(false)
const columnSortList = ref([])
const selectColumnSortList = ref([])
function onClickSort() {
  showSortModal.value = true
}
function initColumnSort() {
  columnSortList.value = []
  columnList.value.forEach((item) => {
    if (item.visible === true) {
      columnSortList.value.push({
        column: item,
        sort: true
      })
    }
  })
}
// 设置排序按钮
function setSort() {
  const $table = tableRef.value
  const sortList = []
  // 清除之前排序状态
  $table.clearSort()
  // 设置排序
  selectColumnSortList.value.forEach((item) => {
    sortList.push({
      field: item.column.prop,
      order: item.sort ? 'asc' : 'desc'
    })
  })
  // console.log('sortList', sortList)
  $table.sort(sortList)
  showSortModal.value = false
}

// 查询列表
function getList() {
  loading.value = true
  // 重刷一遍single和multiple
  resetSingleMultiple()
  // 清空表格选择框
  clearSelected()
  listPerformanceBonus(queryParams.value).then((response) => {
    PerformanceBonusList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    batchId: null,
    bonusCycle: null,
    dept: null,
    evaluationTeam: null,
    employmentNature: null,
    ownerId: null,
    userName: null,
    monthBonusTotal: null,
    monthBonus: null,
    monthWorkDays: null,
    documentExamNoDays: null,
    documentExamNoTimes: null,
    monthDocumentStandCount: null,
    monthDocumentErrorCount: null,
    monthDocumentAvaibleCount: null,
    errorPercent: null,
    taskpoolDocumentPrice: null,
    errorPercentParam: null,
    qualityAccidentTimes: null,
    qualityAccidentDate: null,
    qualityAccidentParam: null,
    qualityAccidentDateBonus: null,
    qualityAccidentBonus: null,
    monthBonusTotalMail: null,
    monthBonusStandMail: null,
    workDaysMail: null,
    workCountMail: null,
    monthAuditDeductionAmount: null,
    monthAccidentDeductionAmount: null,
    monthDeductionAmount: null,
    evaluationPosition: null,
    evaluationLevelMonth: null,
    monthEvaluationParam: null,
    monthEvaluationBonus: null,
    monthInternshipSubsidyAmount: null,
    monthInternshipWorkAmount: null,
    dayInternshipSubsidyAmount: null,
    dayInternshipSubsidyNonAmount: null,
    billFlag: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    remark: null,
    isDeleted: null,
    version: null
  }
}
// 搜索按钮操作
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}
// 重置按钮操作
function resetQuery() {
  handleQuery()
}
// 新增按钮操作
function handleAdd() {
  reset()
  open.value = true
  title.value = '添加绩效奖金'
}
// 修改按钮操作
function handleUpdate(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getPerformanceBonus(id).then((response) => {
    form.value = response.data
    open.value = true
    title.value = '修改绩效奖金'
  })
}
// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    updatePerformanceBonus(form.value)
      .then(() => {
        VXETable.modal.message({ content: '修改成功', status: 'success' })
        open.value = false
        getList()
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
  } else {
    addPerformanceBonus(form.value)
      .then(() => {
        VXETable.modal.message({ content: '新增成功', status: 'success' })
        open.value = false
        getList()
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
  }
  submitLoading.value = false
}

// 删除按钮操作
function handleDelete(row) {
  const ids = row.id || checkedRows.value.map((item) => item.id)
  VXETable.modal.confirm('是否确认删除').then(async (type) => {
    if (type === 'confirm') {
      try {
        await delPerformanceBonus(ids)
        getList()
        VXETable.modal.message({ content: '删除成功', status: 'success' })
      } catch (error) {
        VXETable.modal.confirm({ content: error, status: 'error' })
      }
    }
  })
}

// 导出按钮操作
function handleExport() {
  proxy.download(
    'work/PerformanceBonus/export',
    {
      ...queryParams.value
    },
    `绩效奖金_${new Date().getTime()}.xlsx`
  )
}

// 查看详情
function onOpenDetail(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getPerformanceBonus(id).then((response) => {
    form.value = response.data
    showDetail.value = true
  })
}

// 导入按钮操作
function handleImport() {
  upload.title = '绩效奖金导入'
  upload.open = true
}
// 下载模板操作
function importTemplate() {
  proxy.download(
    'work/PerformanceBonus/importTemplate',
    {},
    `PerformanceBonus_template_${new Date().getTime()}.xlsx`
  )
}
// 文件上传中处理
const handleFileUploadProgress = () => {
  upload.isUploading = true
}
// 文件上传成功处理
const handleFileSuccess = (response, file) => {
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
// 提交上传文件
function submitFileForm() {
  proxy.$refs.uploadRef.submit()
}

// 表格高度动态变化
const tableHeight = ref(500)
const calculateFirstSectionHeight = () => {
  // 获取当前窗口的高度
  const windowHeight = window.innerHeight
  // 偏移量，即需要减去的像素值
  const offset = 250
  // 转换为字符串，并添加单位 'px'，将
  tableHeight.value = `${windowHeight - offset}px`
  // 打印高度
  // console.log(tableHeight.value);
}

onMounted(() => {
  // 初始化自定义布局
  initLayout()
  // 获取数据
  getList()
  // 调用 calculateFirstSectionHeight 函数来计算并更新第一部分的 高
  calculateFirstSectionHeight()
  // 使用 window.addEventListener 监听窗口大小变化事件，在窗口大小发生变化时自动重新计算和更新第一部分的高度。
  window.addEventListener('resize', calculateFirstSectionHeight)
})

onBeforeUnmount(() => {
  // 取消监听窗口大小变化事件，以避免出现内存泄漏。
  window.removeEventListener('resize', calculateFirstSectionHeight)
})
</script>

<style lang="scss" scoped>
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

.tool-item {
  margin-left: 12px;
}

.checkbox_overflow {
  overflow: scroll;
  max-height: 200px;
  overflow-x: hidden;
  margin-bottom: 15px;
  .checkbox_item {
    margin-left: 10px;
  }
}

:deep(.el-descriptions__label.el-descriptions__cell.is-bordered-label) {
  width: 130px;
}

.item {
  height: 23px;
  //display: flex;
  //align-items: center;
  //justify-content: space-between;
}
.item:hover {
  background-color: #fdfdfd;
  cursor: move;
}
.item + .item {
  border-top: none;
  //margin-top: 6px;
}
/*定义要拖拽元素的样式*/
.chosenClass {
  background-color: #87cefa !important;
  opacity: 1 !important;
}
.sort-card {
  height: 385px;
  overflow-y: auto;
}
.icon-mid {
  width: 3em;
  height: 3em;
  margin: 20px 0 0 5px;
  -webkit-transform: rotate(-90deg);
}
</style>
