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
      <vxe-form-item title="考核周期" field="evaluationCycle" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.evaluationCycle"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="考核周期类型" field="evaluationCycleType" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.evaluationCycleType"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="考核周期预处理" field="evaluationCyclePre" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.evaluationCyclePre"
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
        title="参与考评岗位排名"
        field="evaluationTeamRanking"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.evaluationTeamRanking"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="综合得分" field="compreScore" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.compreScore"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="任务池处理标准单量"
        field="taskpoolDocumentNormalCount"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.taskpoolDocumentNormalCount"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="线下处理量" field="outlineNormalCount" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.outlineNormalCount"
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
        title="非审单时长占比"
        field="documentExamNoPercent"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.documentExamNoPercent"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="折合考核标准单量"
        field="evaluationNormalCount"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.evaluationNormalCount"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="处理量得分" field="processingCountScore" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.processingCountScore"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="任务池错误标准单"
        field="taskpoolDocumentErrorCount"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.taskpoolDocumentErrorCount"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="任务池错误率" field="taskpoolErrorPercent" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.taskpoolErrorPercent"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="线下错误单量" field="outlineErrorCount" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.outlineErrorCount"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="折合考核标准单错误率"
        field="evaluationNormalPercent"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.evaluationNormalPercent"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="质量得分" field="qualityScore" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.qualityScore"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="质量抽检完成率" field="qualityCheckPercent" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.qualityCheckPercent"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="质量抽检得分" field="qualityCheckScore" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.qualityCheckScore"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="岗位资质数量"
        field="positionCertificateCount"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.positionCertificateCount"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="岗位资质得分"
        field="positionCertificateScore"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.positionCertificateScore"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="带教时长" field="teachingTimes" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.teachingTimes"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="带教时长得分" field="teachingTimesScore" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.teachingTimesScore"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="授课时长" field="courseTimes" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.courseTimes"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="授课时长得分" field="courseTimesScore" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.courseTimesScore"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="课程开发数量" field="courseDevelopCount" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.courseDevelopCount"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="课程开发得分" field="courseDevelopScore" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.courseDevelopScore"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="学习计划表达成得分"
        field="learningPlanAchievementScore"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.learningPlanAchievementScore"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="日周月复盘达成得分"
        field="dailyWeeklyMonthlyReviewAchievementScore"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.dailyWeeklyMonthlyReviewAchievementScore"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="协同得分" field="cooperateWithScore" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.cooperateWithScore"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="标准优化数量" field="normalOptimizeCount" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.normalOptimizeCount"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="标准优化得分" field="normalOptimizeScore" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.normalOptimizeScore"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="系统优化数量" field="systemOptimizeCount" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.systemOptimizeCount"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="系统优化得分" field="systemOptimizeScore" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.systemOptimizeScore"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="管理建议等其他优化数量"
        field="managementOptimizeCount"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.managementOptimizeCount"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="管理建议等其他优化得分"
        field="managementOptimizeScore"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.managementOptimizeScore"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="虚假发现数量" field="falseDiscoveryCount" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.falseDiscoveryCount"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="虚假发现得分" field="falseDiscoveryScore" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.falseDiscoveryScore"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="重大项目参与得分" field="projectPartScore" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.projectPartScore"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="标杆员工次数"
        field="benchmarkEmployeeTimes"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.benchmarkEmployeeTimes"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="标杆员工得分"
        field="benchmarkEmployeeScore"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.benchmarkEmployeeScore"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="优秀指导人次数"
        field="excellentMentorTimes"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.excellentMentorTimes"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="优秀指导人得分"
        field="excellentMentorScore"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.excellentMentorScore"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="质量事故次数" field="qualityAccidentTimes" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.qualityAccidentTimes"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="质量事故扣分" field="qualityAccidentScore" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.qualityAccidentScore"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="考勤迟到次数" field="lateAttendanceTimes" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.lateAttendanceTimes"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="考勤迟到扣分" field="lateAttendanceScore" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.lateAttendanceScore"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="5S扣分次数" field="fiveSTimes" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.fiveSTimes"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="5S扣分" field="fiveSScore" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.fiveSScore"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="其他事项扣分" field="otherScore" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.otherScore"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="单据流转状态  1:草稿—暂存
2:未发布—已提交未发布
3:已发布—已提交已发布
4:作废—已提交作废
5:取消发布—取消发布"
        field="billFlag"
        :span="6"
        :item-render="{}"
      >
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
              v-hasPermi="['work:performanceData:add']"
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
              v-hasPermi="['work:performanceData:edit']"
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
              v-hasPermi="['work:performanceData:remove']"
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
            v-hasPermi="['work:performanceData:import']"
          />
        </el-tooltip>
        <!--导出-->
        <el-tooltip effect="dark" :content="'导出'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-download"
            @click="handleExport"
            v-hasPermi="['work:performanceData:export']"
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
      :data="performanceDataList"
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
      show-zoom
      esc-closable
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
          <vxe-form-item field="evaluationCycle" title="考核周期" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.evaluationCycle" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="evaluationCycleType"
            title="考核周期类型"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.evaluationCycleType" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="evaluationCyclePre"
            title="考核周期预处理"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.evaluationCyclePre" placeholder="请输入" clearable />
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
            field="evaluationTeamRanking"
            title="参与考评岗位排名"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.evaluationTeamRanking" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="compreScore" title="综合得分" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.compreScore" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="taskpoolDocumentNormalCount"
            title="任务池处理标准单量"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input
                v-model="data.taskpoolDocumentNormalCount"
                placeholder="请输入"
                clearable
              />
            </template>
          </vxe-form-item>
          <vxe-form-item field="outlineNormalCount" title="线下处理量" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.outlineNormalCount" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="documentExamNoDays" title="非审单天数" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.documentExamNoDays" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="monthWorkDays" title="月标准工作日" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.monthWorkDays" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="documentExamNoTimes" title="非审单时长" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.documentExamNoTimes" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="documentExamNoPercent"
            title="非审单时长占比"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.documentExamNoPercent" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="evaluationNormalCount"
            title="折合考核标准单量"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.evaluationNormalCount" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="processingCountScore"
            title="处理量得分"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.processingCountScore" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="taskpoolDocumentErrorCount"
            title="任务池错误标准单"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.taskpoolDocumentErrorCount" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="taskpoolErrorPercent"
            title="任务池错误率"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.taskpoolErrorPercent" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="outlineErrorCount" title="线下错误单量" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.outlineErrorCount" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="evaluationNormalPercent"
            title="折合考核标准单错误率"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.evaluationNormalPercent" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="qualityScore" title="质量得分" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.qualityScore" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="qualityCheckPercent"
            title="质量抽检完成率"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.qualityCheckPercent" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="qualityCheckScore" title="质量抽检得分" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.qualityCheckScore" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="positionCertificateCount"
            title="岗位资质数量"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.positionCertificateCount" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="positionCertificateScore"
            title="岗位资质得分"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.positionCertificateScore" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="teachingTimes" title="带教时长" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.teachingTimes" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="teachingTimesScore"
            title="带教时长得分"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.teachingTimesScore" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="courseTimes" title="授课时长" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.courseTimes" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="courseTimesScore" title="授课时长得分" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.courseTimesScore" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="courseDevelopCount"
            title="课程开发数量"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.courseDevelopCount" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="courseDevelopScore"
            title="课程开发得分"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.courseDevelopScore" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="learningPlanAchievementScore"
            title="学习计划表达成得分"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input
                v-model="data.learningPlanAchievementScore"
                placeholder="请输入"
                clearable
              />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="dailyWeeklyMonthlyReviewAchievementScore"
            title="日周月复盘达成得分"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input
                v-model="data.dailyWeeklyMonthlyReviewAchievementScore"
                placeholder="请输入"
                clearable
              />
            </template>
          </vxe-form-item>
          <vxe-form-item field="cooperateWithScore" title="协同得分" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.cooperateWithScore" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="normalOptimizeCount"
            title="标准优化数量"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.normalOptimizeCount" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="normalOptimizeScore"
            title="标准优化得分"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.normalOptimizeScore" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="systemOptimizeCount"
            title="系统优化数量"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.systemOptimizeCount" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="systemOptimizeScore"
            title="系统优化得分"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.systemOptimizeScore" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="managementOptimizeCount"
            title="管理建议等其他优化数量"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.managementOptimizeCount" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="managementOptimizeScore"
            title="管理建议等其他优化得分"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.managementOptimizeScore" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="falseDiscoveryCount"
            title="虚假发现数量"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.falseDiscoveryCount" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="falseDiscoveryScore"
            title="虚假发现得分"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.falseDiscoveryScore" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="projectPartScore"
            title="重大项目参与得分"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.projectPartScore" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="benchmarkEmployeeTimes"
            title="标杆员工次数"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.benchmarkEmployeeTimes" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="benchmarkEmployeeScore"
            title="标杆员工得分"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.benchmarkEmployeeScore" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="excellentMentorTimes"
            title="优秀指导人次数"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.excellentMentorTimes" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="excellentMentorScore"
            title="优秀指导人得分"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.excellentMentorScore" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="qualityAccidentTimes"
            title="质量事故次数"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.qualityAccidentTimes" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="qualityAccidentScore"
            title="质量事故扣分"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.qualityAccidentScore" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="lateAttendanceTimes"
            title="考勤迟到次数"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.lateAttendanceTimes" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="lateAttendanceScore"
            title="考勤迟到扣分"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.lateAttendanceScore" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="fiveSTimes" title="5S扣分次数" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.fiveSTimes" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="fiveSScore" title="5S扣分" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.fiveSScore" placeholder="请输入" clearable />
            </template>
          </vxe-form-item>
          <vxe-form-item field="otherScore" title="其他事项扣分" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.otherScore" placeholder="请输入" clearable />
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
        <el-descriptions-item label="考核周期">{{ form.evaluationCycle }}</el-descriptions-item>
        <el-descriptions-item label="考核周期类型">{{
          form.evaluationCycleType
        }}</el-descriptions-item>
        <el-descriptions-item label="考核周期预处理">{{
          form.evaluationCyclePre
        }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{ form.dept }}</el-descriptions-item>
        <el-descriptions-item label="小组">{{ form.evaluationTeam }}</el-descriptions-item>
        <el-descriptions-item label="用工性质">{{ form.employmentNature }}</el-descriptions-item>
        <el-descriptions-item label="员工号">{{ form.ownerId }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ form.userName }}</el-descriptions-item>
        <el-descriptions-item label="参与考评岗位">{{
          form.evaluationPosition
        }}</el-descriptions-item>
        <el-descriptions-item label="绩效考评等级">{{
          form.evaluationLevelMonth
        }}</el-descriptions-item>
        <el-descriptions-item label="参与考评岗位排名">{{
          form.evaluationTeamRanking
        }}</el-descriptions-item>
        <el-descriptions-item label="综合得分">{{ form.compreScore }}</el-descriptions-item>
        <el-descriptions-item label="任务池处理标准单量">{{
          form.taskpoolDocumentNormalCount
        }}</el-descriptions-item>
        <el-descriptions-item label="线下处理量">{{
          form.outlineNormalCount
        }}</el-descriptions-item>
        <el-descriptions-item label="非审单天数">{{
          form.documentExamNoDays
        }}</el-descriptions-item>
        <el-descriptions-item label="月标准工作日">{{ form.monthWorkDays }}</el-descriptions-item>
        <el-descriptions-item label="非审单时长">{{
          form.documentExamNoTimes
        }}</el-descriptions-item>
        <el-descriptions-item label="非审单时长占比">{{
          form.documentExamNoPercent
        }}</el-descriptions-item>
        <el-descriptions-item label="折合考核标准单量">{{
          form.evaluationNormalCount
        }}</el-descriptions-item>
        <el-descriptions-item label="处理量得分">{{
          form.processingCountScore
        }}</el-descriptions-item>
        <el-descriptions-item label="任务池错误标准单">{{
          form.taskpoolDocumentErrorCount
        }}</el-descriptions-item>
        <el-descriptions-item label="任务池错误率">{{
          form.taskpoolErrorPercent
        }}</el-descriptions-item>
        <el-descriptions-item label="线下错误单量">{{
          form.outlineErrorCount
        }}</el-descriptions-item>
        <el-descriptions-item label="折合考核标准单错误率">{{
          form.evaluationNormalPercent
        }}</el-descriptions-item>
        <el-descriptions-item label="质量得分">{{ form.qualityScore }}</el-descriptions-item>
        <el-descriptions-item label="质量抽检完成率">{{
          form.qualityCheckPercent
        }}</el-descriptions-item>
        <el-descriptions-item label="质量抽检得分">{{
          form.qualityCheckScore
        }}</el-descriptions-item>
        <el-descriptions-item label="岗位资质数量">{{
          form.positionCertificateCount
        }}</el-descriptions-item>
        <el-descriptions-item label="岗位资质得分">{{
          form.positionCertificateScore
        }}</el-descriptions-item>
        <el-descriptions-item label="带教时长">{{ form.teachingTimes }}</el-descriptions-item>
        <el-descriptions-item label="带教时长得分">{{
          form.teachingTimesScore
        }}</el-descriptions-item>
        <el-descriptions-item label="授课时长">{{ form.courseTimes }}</el-descriptions-item>
        <el-descriptions-item label="授课时长得分">{{
          form.courseTimesScore
        }}</el-descriptions-item>
        <el-descriptions-item label="课程开发数量">{{
          form.courseDevelopCount
        }}</el-descriptions-item>
        <el-descriptions-item label="课程开发得分">{{
          form.courseDevelopScore
        }}</el-descriptions-item>
        <el-descriptions-item label="学习计划表达成得分">{{
          form.learningPlanAchievementScore
        }}</el-descriptions-item>
        <el-descriptions-item label="日周月复盘达成得分">{{
          form.dailyWeeklyMonthlyReviewAchievementScore
        }}</el-descriptions-item>
        <el-descriptions-item label="协同得分">{{ form.cooperateWithScore }}</el-descriptions-item>
        <el-descriptions-item label="标准优化数量">{{
          form.normalOptimizeCount
        }}</el-descriptions-item>
        <el-descriptions-item label="标准优化得分">{{
          form.normalOptimizeScore
        }}</el-descriptions-item>
        <el-descriptions-item label="系统优化数量">{{
          form.systemOptimizeCount
        }}</el-descriptions-item>
        <el-descriptions-item label="系统优化得分">{{
          form.systemOptimizeScore
        }}</el-descriptions-item>
        <el-descriptions-item label="管理建议等其他优化数量">{{
          form.managementOptimizeCount
        }}</el-descriptions-item>
        <el-descriptions-item label="管理建议等其他优化得分">{{
          form.managementOptimizeScore
        }}</el-descriptions-item>
        <el-descriptions-item label="虚假发现数量">{{
          form.falseDiscoveryCount
        }}</el-descriptions-item>
        <el-descriptions-item label="虚假发现得分">{{
          form.falseDiscoveryScore
        }}</el-descriptions-item>
        <el-descriptions-item label="重大项目参与得分">{{
          form.projectPartScore
        }}</el-descriptions-item>
        <el-descriptions-item label="标杆员工次数">{{
          form.benchmarkEmployeeTimes
        }}</el-descriptions-item>
        <el-descriptions-item label="标杆员工得分">{{
          form.benchmarkEmployeeScore
        }}</el-descriptions-item>
        <el-descriptions-item label="优秀指导人次数">{{
          form.excellentMentorTimes
        }}</el-descriptions-item>
        <el-descriptions-item label="优秀指导人得分">{{
          form.excellentMentorScore
        }}</el-descriptions-item>
        <el-descriptions-item label="质量事故次数">{{
          form.qualityAccidentTimes
        }}</el-descriptions-item>
        <el-descriptions-item label="质量事故扣分">{{
          form.qualityAccidentScore
        }}</el-descriptions-item>
        <el-descriptions-item label="考勤迟到次数">{{
          form.lateAttendanceTimes
        }}</el-descriptions-item>
        <el-descriptions-item label="考勤迟到扣分">{{
          form.lateAttendanceScore
        }}</el-descriptions-item>
        <el-descriptions-item label="5S扣分次数">{{ form.fiveSTimes }}</el-descriptions-item>
        <el-descriptions-item label="5S扣分">{{ form.fiveSScore }}</el-descriptions-item>
        <el-descriptions-item label="其他事项扣分">{{ form.otherScore }}</el-descriptions-item>
        <el-descriptions-item
          label="单据流转状态  1:草稿—暂存
2:未发布—已提交未发布
3:已发布—已提交已发布
4:作废—已提交作废
5:取消发布—取消发布"
          >{{ form.billFlag }}</el-descriptions-item
        >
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

<script setup name="PerformanceData">
import {
  listPerformanceData,
  getPerformanceData,
  delPerformanceData,
  addPerformanceData,
  updatePerformanceData
} from '@/api/work/performanceData'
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
const performanceDataList = ref([])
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
    label: '考核周期',
    prop: 'evaluationCycle',
    width: '200',
    visible: true
  },
  {
    label: '考核周期类型',
    prop: 'evaluationCycleType',
    width: '200',
    visible: true
  },
  {
    label: '考核周期预处理',
    prop: 'evaluationCyclePre',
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
    label: '参与考评岗位排名',
    prop: 'evaluationTeamRanking',
    width: '200',
    visible: true
  },
  {
    label: '综合得分',
    prop: 'compreScore',
    width: '200',
    visible: true
  },
  {
    label: '任务池处理标准单量',
    prop: 'taskpoolDocumentNormalCount',
    width: '200',
    visible: true
  },
  {
    label: '线下处理量',
    prop: 'outlineNormalCount',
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
    label: '月标准工作日',
    prop: 'monthWorkDays',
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
    label: '非审单时长占比',
    prop: 'documentExamNoPercent',
    width: '200',
    visible: true
  },
  {
    label: '折合考核标准单量',
    prop: 'evaluationNormalCount',
    width: '200',
    visible: true
  },
  {
    label: '处理量得分',
    prop: 'processingCountScore',
    width: '200',
    visible: true
  },
  {
    label: '任务池错误标准单',
    prop: 'taskpoolDocumentErrorCount',
    width: '200',
    visible: true
  },
  {
    label: '任务池错误率',
    prop: 'taskpoolErrorPercent',
    width: '200',
    visible: true
  },
  {
    label: '线下错误单量',
    prop: 'outlineErrorCount',
    width: '200',
    visible: true
  },
  {
    label: '折合考核标准单错误率',
    prop: 'evaluationNormalPercent',
    width: '200',
    visible: true
  },
  {
    label: '质量得分',
    prop: 'qualityScore',
    width: '200',
    visible: true
  },
  {
    label: '质量抽检完成率',
    prop: 'qualityCheckPercent',
    width: '200',
    visible: true
  },
  {
    label: '质量抽检得分',
    prop: 'qualityCheckScore',
    width: '200',
    visible: true
  },
  {
    label: '岗位资质数量',
    prop: 'positionCertificateCount',
    width: '200',
    visible: true
  },
  {
    label: '岗位资质得分',
    prop: 'positionCertificateScore',
    width: '200',
    visible: true
  },
  {
    label: '带教时长',
    prop: 'teachingTimes',
    width: '200',
    visible: true
  },
  {
    label: '带教时长得分',
    prop: 'teachingTimesScore',
    width: '200',
    visible: true
  },
  {
    label: '授课时长',
    prop: 'courseTimes',
    width: '200',
    visible: true
  },
  {
    label: '授课时长得分',
    prop: 'courseTimesScore',
    width: '200',
    visible: true
  },
  {
    label: '课程开发数量',
    prop: 'courseDevelopCount',
    width: '200',
    visible: true
  },
  {
    label: '课程开发得分',
    prop: 'courseDevelopScore',
    width: '200',
    visible: true
  },
  {
    label: '学习计划表达成得分',
    prop: 'learningPlanAchievementScore',
    width: '200',
    visible: true
  },
  {
    label: '日周月复盘达成得分',
    prop: 'dailyWeeklyMonthlyReviewAchievementScore',
    width: '200',
    visible: true
  },
  {
    label: '协同得分',
    prop: 'cooperateWithScore',
    width: '200',
    visible: true
  },
  {
    label: '标准优化数量',
    prop: 'normalOptimizeCount',
    width: '200',
    visible: true
  },
  {
    label: '标准优化得分',
    prop: 'normalOptimizeScore',
    width: '200',
    visible: true
  },
  {
    label: '系统优化数量',
    prop: 'systemOptimizeCount',
    width: '200',
    visible: true
  },
  {
    label: '系统优化得分',
    prop: 'systemOptimizeScore',
    width: '200',
    visible: true
  },
  {
    label: '管理建议等其他优化数量',
    prop: 'managementOptimizeCount',
    width: '200',
    visible: true
  },
  {
    label: '管理建议等其他优化得分',
    prop: 'managementOptimizeScore',
    width: '200',
    visible: true
  },
  {
    label: '虚假发现数量',
    prop: 'falseDiscoveryCount',
    width: '200',
    visible: true
  },
  {
    label: '虚假发现得分',
    prop: 'falseDiscoveryScore',
    width: '200',
    visible: true
  },
  {
    label: '重大项目参与得分',
    prop: 'projectPartScore',
    width: '200',
    visible: true
  },
  {
    label: '标杆员工次数',
    prop: 'benchmarkEmployeeTimes',
    width: '200',
    visible: true
  },
  {
    label: '标杆员工得分',
    prop: 'benchmarkEmployeeScore',
    width: '200',
    visible: true
  },
  {
    label: '优秀指导人次数',
    prop: 'excellentMentorTimes',
    width: '200',
    visible: true
  },
  {
    label: '优秀指导人得分',
    prop: 'excellentMentorScore',
    width: '200',
    visible: true
  },
  {
    label: '质量事故次数',
    prop: 'qualityAccidentTimes',
    width: '200',
    visible: true
  },
  {
    label: '质量事故扣分',
    prop: 'qualityAccidentScore',
    width: '200',
    visible: true
  },
  {
    label: '考勤迟到次数',
    prop: 'lateAttendanceTimes',
    width: '200',
    visible: true
  },
  {
    label: '考勤迟到扣分',
    prop: 'lateAttendanceScore',
    width: '200',
    visible: true
  },
  {
    label: '5S扣分次数',
    prop: 'fiveSTimes',
    width: '200',
    visible: true
  },
  {
    label: '5S扣分',
    prop: 'fiveSScore',
    width: '200',
    visible: true
  },
  {
    label: '其他事项扣分',
    prop: 'otherScore',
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
  url: `${import.meta.env.VITE_APP_BASE_API}/work/performanceData/importData`
})
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    batchId: null,
    evaluationCycle: null,
    evaluationCycleType: null,
    evaluationCyclePre: null,
    dept: null,
    evaluationTeam: null,
    employmentNature: null,
    ownerId: null,
    userName: null,
    evaluationPosition: null,
    evaluationLevelMonth: null,
    evaluationTeamRanking: null,
    compreScore: null,
    taskpoolDocumentNormalCount: null,
    outlineNormalCount: null,
    documentExamNoDays: null,
    monthWorkDays: null,
    documentExamNoTimes: null,
    documentExamNoPercent: null,
    evaluationNormalCount: null,
    processingCountScore: null,
    taskpoolDocumentErrorCount: null,
    taskpoolErrorPercent: null,
    outlineErrorCount: null,
    evaluationNormalPercent: null,
    qualityScore: null,
    qualityCheckPercent: null,
    qualityCheckScore: null,
    positionCertificateCount: null,
    positionCertificateScore: null,
    teachingTimes: null,
    teachingTimesScore: null,
    courseTimes: null,
    courseTimesScore: null,
    courseDevelopCount: null,
    courseDevelopScore: null,
    learningPlanAchievementScore: null,
    dailyWeeklyMonthlyReviewAchievementScore: null,
    cooperateWithScore: null,
    normalOptimizeCount: null,
    normalOptimizeScore: null,
    systemOptimizeCount: null,
    systemOptimizeScore: null,
    managementOptimizeCount: null,
    managementOptimizeScore: null,
    falseDiscoveryCount: null,
    falseDiscoveryScore: null,
    projectPartScore: null,
    benchmarkEmployeeTimes: null,
    benchmarkEmployeeScore: null,
    excellentMentorTimes: null,
    excellentMentorScore: null,
    qualityAccidentTimes: null,
    qualityAccidentScore: null,
    lateAttendanceTimes: null,
    lateAttendanceScore: null,
    fiveSTimes: null,
    fiveSScore: null,
    otherScore: null,
    billFlag: null
  },
  formRules: {
    compreScore: [{ required: true, message: '综合得分不能为空' }],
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
  getlayout('work_performanceData').then((res) => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), 'work_performanceData')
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
      saveLayoutDept(JSON.stringify(columnList.value), 'work_performanceData', layout.layoutDeptId)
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
  listPerformanceData(queryParams.value).then((response) => {
    performanceDataList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    batchId: null,
    evaluationCycle: null,
    evaluationCycleType: null,
    evaluationCyclePre: null,
    dept: null,
    evaluationTeam: null,
    employmentNature: null,
    ownerId: null,
    userName: null,
    evaluationPosition: null,
    evaluationLevelMonth: null,
    evaluationTeamRanking: null,
    compreScore: null,
    taskpoolDocumentNormalCount: null,
    outlineNormalCount: null,
    documentExamNoDays: null,
    monthWorkDays: null,
    documentExamNoTimes: null,
    documentExamNoPercent: null,
    evaluationNormalCount: null,
    processingCountScore: null,
    taskpoolDocumentErrorCount: null,
    taskpoolErrorPercent: null,
    outlineErrorCount: null,
    evaluationNormalPercent: null,
    qualityScore: null,
    qualityCheckPercent: null,
    qualityCheckScore: null,
    positionCertificateCount: null,
    positionCertificateScore: null,
    teachingTimes: null,
    teachingTimesScore: null,
    courseTimes: null,
    courseTimesScore: null,
    courseDevelopCount: null,
    courseDevelopScore: null,
    learningPlanAchievementScore: null,
    dailyWeeklyMonthlyReviewAchievementScore: null,
    cooperateWithScore: null,
    normalOptimizeCount: null,
    normalOptimizeScore: null,
    systemOptimizeCount: null,
    systemOptimizeScore: null,
    managementOptimizeCount: null,
    managementOptimizeScore: null,
    falseDiscoveryCount: null,
    falseDiscoveryScore: null,
    projectPartScore: null,
    benchmarkEmployeeTimes: null,
    benchmarkEmployeeScore: null,
    excellentMentorTimes: null,
    excellentMentorScore: null,
    qualityAccidentTimes: null,
    qualityAccidentScore: null,
    lateAttendanceTimes: null,
    lateAttendanceScore: null,
    fiveSTimes: null,
    fiveSScore: null,
    otherScore: null,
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
  title.value = '添加绩效数据'
}
// 修改按钮操作
function handleUpdate(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getPerformanceData(id).then((response) => {
    form.value = response.data
    open.value = true
    title.value = '修改绩效数据'
  })
}
// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    updatePerformanceData(form.value)
      .then(() => {
        VXETable.modal.message({ content: '修改成功', status: 'success' })
        open.value = false
        getList()
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
  } else {
    addPerformanceData(form.value)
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
        await delPerformanceData(ids)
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
    'work/performanceData/export',
    {
      ...queryParams.value
    },
    `绩效数据_${new Date().getTime()}.xlsx`
  )
}

// 查看详情
function onOpenDetail(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getPerformanceData(id).then((response) => {
    form.value = response.data
    showDetail.value = true
  })
}

// 导入按钮操作
function handleImport() {
  upload.title = '绩效数据导入'
  upload.open = true
}
// 下载模板操作
function importTemplate() {
  proxy.download(
    'work/performanceData/importTemplate',
    {},
    `PerformanceData_template_${new Date().getTime()}.xlsx`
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
