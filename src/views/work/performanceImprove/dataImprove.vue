<template>
  <div class="app-container">
    <div style="margin-top: -20px">
      <el-button type="primary" plain @click="importTemplate">
        <el-icon><Download /></el-icon>
        下载模板
      </el-button>
      <el-upload
        ref="uploadRef"
        :limit="1"
        accept=".xlsx, .xls"
        :headers="upload.headers"
        :action="upload.url + '?updateSupport=' + upload.updateSupport"
        :disabled="upload.isUploading"
        :on-progress="handleFileUploadProgress"
        :on-success="handleFileSuccess"
        :on-change="handleFileChange"
        :auto-upload="false"
        drag
        style="margin-top: 10px"
      >
        <el-icon class="el-icon--upload">
          <upload-filled />
        </el-icon>
        <div class="el-upload__text">拖拽EXCEL文件到此处，或<em>点击选择文件上传</em></div>
      </el-upload>
    </div>
    <div style="color: #100f0f; text-align: left; margin-bottom: 10px">
      导入说明<br />
      1.线下完成绩效评估和不达标人员识别<br />
      2.按照模板格式整理数据<br />
      3.上传数据文件到系统<br />
      4.系统将自动解析并存储数据<br />
      5.<span style="color: red">注意暂存会覆盖未提交的考核周期数据</span>
    </div>
    <el-tabs v-model="activeName">
      <!--一、数据预览-->
      <el-tab-pane label="数据预览" name="dataPreview">
        <!--查询表单-->
        <vxe-form
          :data="queryParams"
          v-show="showSearch"
          title-align="right"
          title-width="100"
          @submit="handleQuery"
          @reset="resetQuery"
        >
          <vxe-form-item title="员工ID" field="ownerId" :span="6" :item-render="{}">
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
          <vxe-form-item field="evaluationCycle" title="考核周期" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input
                v-model="data.evaluationCycle"
                placeholder="请选择月份"
                type="month"
                value-format="yyyy-MM"
                clearable
                @keyup.enter="handleQuery"
              ></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item
            title="日均标准单处理量(绩效目标)"
            field="dayDocumentStandCountTarget"
            :span="6"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input
                v-model="data.dayDocumentStandCountTarget"
                placeholder="请输入"
                clearable
                @keyup.enter="handleQuery"
              />
            </template>
          </vxe-form-item>
          <vxe-form-item
            title="日均标准单处理量(绩效完成)"
            field="dayDocumentStandCountFinished"
            :span="6"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input
                v-model="data.dayDocumentStandCountFinished"
                placeholder="请输入"
                clearable
                @keyup.enter="handleQuery"
              />
            </template>
          </vxe-form-item>
          <vxe-form-item title="单据类型" field="documentTypeDesc" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input
                v-model="data.documentTypeDesc"
                placeholder="请输入"
                clearable
                @keyup.enter="handleQuery"
              />
            </template>
          </vxe-form-item>
          <vxe-form-item title="目标错误率" field="errorPercentTarget" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input
                v-model="data.errorPercentTarget"
                placeholder="请输入"
                clearable
                @keyup.enter="handleQuery"
              />
            </template>
          </vxe-form-item>
          <vxe-form-item
            title="实际错误率"
            field="errorPercentFinished"
            :span="6"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input
                v-model="data.errorPercentFinished"
                placeholder="请输入"
                clearable
                @keyup.enter="handleQuery"
              />
            </template>
          </vxe-form-item>
          <vxe-form-item title="不达标项目" field="nonCompliantItem" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input
                v-model="data.nonCompliantItem"
                placeholder="请输入"
                clearable
                @keyup.enter="handleQuery"
              />
            </template>
          </vxe-form-item>
          <vxe-form-item
            title="连续不达标月数"
            field="nonCompliantMonth"
            :span="6"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input
                v-model="data.nonCompliantMonth"
                placeholder="请输入"
                clearable
                @keyup.enter="handleQuery"
              />
            </template>
          </vxe-form-item>
          <vxe-form-item
            title="绩效表现不达标描述"
            field="nonCompliantDesc"
            :span="6"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input
                v-model="data.nonCompliantDesc"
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
                <el-button type="primary" plain @click="selectAllCurrentCycle"
                  >全选当前考核周期</el-button
                >
              </el-col>
            </el-row>
          </template>
          <template #tools>
            <!--导出-->
            <el-tooltip effect="dark" :content="'导出'" placement="top">
              <vxe-button
                class="tool-item"
                circle
                icon="vxe-icon-download"
                @click="handleExport"
                v-hasPermi="['work:performanceImprove:export']"
              />
            </el-tooltip>
            <!--刷新-->
            <el-tooltip effect="dark" content="刷新" placement="top">
              <vxe-button class="tool-item" circle icon="vxe-icon-refresh" @click="handleQuery()" />
            </el-tooltip>
            <!--隐藏搜索-->
            <el-tooltip
              effect="dark"
              :content="showSearch ? '隐藏搜索' : '显示搜索'"
              placement="top"
            >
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
            <!--固定列控制-->
            <el-tooltip effect="dark" content="固定列设置" placement="top">
              <vxe-button
                class="tool-item"
                circle
                icon="vxe-icon-fixed-left"
                @click="openFixedColumnDialog"
              />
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
                    <el-button type="warning" size="small" @click="handleLayoutSet"
                      >配置模板</el-button
                    >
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
          :data="performanceImproveList"
          :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
          :column-config="{ resizable: true, isHover: true }"
          :row-config="{ isCurrent: true }"
          :scroll-y="{ enabled: true }"
          @checkbox-change="checkboxChange"
          @checkbox-all="selectAllCheckboxChange"
          class="mytable-scrollbar"
        >
          <vxe-column
            type="checkbox"
            width="50"
            :fixed="fixedCheckboxColumn ? 'left' : ''"
          ></vxe-column>
          <vxe-column type="seq" width="50" :fixed="fixedSeqColumn ? 'left' : ''"></vxe-column>
          <template v-for="(column, index) of columnList" :key="index">
            <vxe-column
              :field="column.prop"
              :title="column.label"
              :width="column.width"
              :visible="column.visible"
              :filters="filterOptions"
              :filter-method="filterMethod"
              :fixed="column.fixed"
              align="center"
              sortable
            >
              <template
                #default="{ row }"
                v-if="['errorPercentTarget', 'errorPercentFinished'].includes(column.prop)"
              >
                {{ formatPercentage(row[column.prop]) }}
              </template>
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
      </el-tab-pane>
      <!--二、规则校验-->
      <el-tab-pane label="规则校验" name="ruleValidation">
        <div style="font-size: 24px; font-weight: bold; margin: 10px 0">校验规则清单</div>
        <!--表格-->
        <vxe-table
          border
          round
          :height="tableHeight"
          size="small"
          ref="tableRef"
          align="center"
          :loading="checkLoading"
          :data="PerformancecheckpointList"
          :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
          :column-config="{ resizable: true, isHover: true }"
          :row-config="{ isCurrent: true }"
          :scroll-y="{ enabled: true }"
          class="mytable-scrollbar"
          :edit-config="{ trigger: 'click', mode: 'cell', showStatus: true }"
          auto-resize
        >
          <template v-for="(column, index) of columnCheckList" :key="index">
            <vxe-column
              :field="column.prop"
              :title="column.label"
              :width="column.width"
              :visible="column.visible"
              align="center"
            >
              <template #default="{ row }" v-if="column.prop === 'isDisabled'">
                <div
                  :style="{
                    backgroundColor:
                      row.isDisabled === 1 || row.isDisabled === '1' ? 'red' : 'transparent',
                    padding: '5px',
                    borderRadius: '4px',
                    height: '100%',
                    boxSizing: 'border-box'
                  }"
                >
                  <vxe-select v-model="row[column.prop]" :style="{ width: '100%' }">
                    <vxe-option label="否" :value="0"></vxe-option>
                    <vxe-option label="是" :value="1"></vxe-option>
                  </vxe-select>
                </div>
              </template>
              <template #default="{ row }" v-else-if="column.prop === 'checkOutcome'">
                <div
                  v-if="row[column.prop]"
                  v-html="formatCheckOutcome(row[column.prop])"
                  class="blue-box"
                ></div>
              </template>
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
      </el-tab-pane>
    </el-tabs>
    <!-- 底部按钮区域 -->
    <div class="table-bottom-button">
      <vxe-button
        status="warning"
        @click="submitFileForm"
        v-hasPermi="['work:performanceImprove:performanceImpMgt']"
        >暂存</vxe-button
      >
      <vxe-button
        status="primary"
        @click="handleSubmit"
        v-hasPermi="['work:performanceImprove:performanceImpMgt']"
      >
        提交
      </vxe-button>
    </div>

    <!-- 全局加载遮罩 -->
    <div v-if="globalLoading" class="global-loading-overlay">
      <div class="loading-container">
        <div class="loading-spinner">
          <div class="spinner-ring"></div>
          <div class="spinner-ring"></div>
          <div class="spinner-ring"></div>
          <div class="spinner-ring"></div>
        </div>
        <div class="loading-text">数据提交中，请稍候...</div>
      </div>
    </div>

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
          <vxe-form-item field="improveNumber" title="改进计划单号" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.improveNumber" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="ownerId" title="员工ID" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.ownerId" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="userName" title="姓名" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.userName" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="evaluationTeam" title="组别" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.evaluationTeam" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="evaluationCycle" title="考核周期" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input
                v-model="data.evaluationCycle"
                placeholder="请选择月份"
                type="month"
                value-format="yyyy-MM"
              ></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="dayDocumentStandCountTarget"
            title="日均标准单处理量(绩效目标)"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.dayDocumentStandCountTarget" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="dayDocumentStandCountFinished"
            title="日均标准单处理量(绩效完成)"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.dayDocumentStandCountFinished" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="documentTypeDesc" title="单据类型" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.documentTypeDesc" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="errorPercentTarget" title="目标错误率" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.errorPercentTarget" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="errorPercentFinished"
            title="实际错误率"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.errorPercentFinished" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="nonCompliantItem" title="不达标项目" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.nonCompliantItem" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="nonCompliantMonth"
            title="连续不达标月数"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.nonCompliantMonth" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="nonCompliantDesc"
            title="绩效表现不达标描述"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.nonCompliantDesc" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="causeAnalysisDesc"
            title="原因分析补充"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.causeAnalysisDesc" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="isCreaedImprove"
            title="是否启动改进计划"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.isCreaedImprove" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="noCauseAnalysisDesc"
            title="不启动原因"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.noCauseAnalysisDesc" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="improveMethods" title="改进措施方法" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.improveMethods" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="timeImproveStart"
            title="绩效改进区间始"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input
                v-model="data.timeImproveStart"
                placeholder="日期选择"
                type="date"
              ></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item field="timeImproveEnd" title="绩效改进区间止" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input
                v-model="data.timeImproveEnd"
                placeholder="日期选择"
                type="date"
              ></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item field="billFlag" title="单据流转状态" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.billFlag" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="timeCreateImprove"
            title="触发改进计划时间"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input
                v-model="data.timeCreateImprove"
                placeholder="日期选择"
                type="date"
              ></vxe-input>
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

    <!-- 固定列设置对话框 -->
    <vxe-modal
      v-model="fixedColumnDialogVisible"
      title="固定列"
      width="1500"
      min-width="1200"
      height="600"
      resize
      show-zoom
      esc-closable
      destroy-on-close
    >
      <template #default>
        <div class="fixed-column-dialog-content">
          <div class="fixed-column-hint">勾选字段在列表左侧固定</div>
          <div class="fixed-column-select-all">
            <vxe-checkbox v-model="selectAllChecked" @change="handleSelectAllChange">
              全选
            </vxe-checkbox>
          </div>
          <div class="fixed-column-list">
            <div
              v-for="(column, index) in fixedColumnOptions"
              :key="index"
              class="fixed-column-item"
            >
              <vxe-checkbox v-model="column.checked">
                {{ column.label }}
              </vxe-checkbox>
            </div>
          </div>
          <div class="fixed-column-actions">
            <vxe-button content="重置" @click="resetFixedColumns"></vxe-button>
            <vxe-button content="确定" status="primary" @click="confirmFixedColumns"></vxe-button>
          </div>
        </div>
      </template>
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
  </div>
</template>

<script setup name="PerformanceImprove">
import {
  listPerformanceImprove,
  getPerformanceImprove,
  addPerformanceImprove,
  updatePerformanceImprove,
  submitPerformanceImport
} from '@/api/work/performanceImprove'
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from 'vuedraggable'
import { filedownload, getUploadFileByType } from '@//api/work/uploadInfo'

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
import { Download, UploadFilled } from '@element-plus/icons-vue'
import {
  listPerformancecheckpoint,
  updatePerformancecheckpoint
} from '@//api/work/PerformanceCheckpoint'

const { proxy } = getCurrentInstance()
const tableRef = ref()
const toolbarRef = ref()
const performanceImproveList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(false)
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref('')
const PerformancecheckpointList = ref([])
const checkLoading = ref(true)
const activeName = ref('dataPreview')
const globalLoading = ref(false)
// 显隐列相关配置
const showLayoutSet = ref(false)
// 列信息
const columnList = ref([
  {
    label: '员工ID',
    prop: 'ownerId',
    width: '200',
    visible: true,
    fixed: ''
  },
  {
    label: '姓名',
    prop: 'userName',
    width: '200',
    visible: true,
    fixed: ''
  },
  {
    label: '考核周期',
    prop: 'evaluationCycle',
    width: '200',
    visible: true,
    fixed: ''
  },
  {
    label: '日均标准单处理量(绩效目标)',
    prop: 'dayDocumentStandCountTarget',
    width: '250',
    visible: true,
    fixed: ''
  },
  {
    label: '日均标准单处理量(绩效完成)',
    prop: 'dayDocumentStandCountFinished',
    width: '250',
    visible: true,
    fixed: ''
  },
  {
    label: '单据类型',
    prop: 'documentTypeDesc',
    width: '200',
    visible: true,
    fixed: ''
  },
  {
    label: '目标错误率',
    prop: 'errorPercentTarget',
    width: '200',
    visible: true,
    fixed: ''
  },
  {
    label: '实际错误率',
    prop: 'errorPercentFinished',
    width: '200',
    visible: true,
    fixed: ''
  },
  {
    label: '不达标项目',
    prop: 'nonCompliantItem',
    width: '200',
    visible: true,
    fixed: ''
  },
  {
    label: '连续不达标月数',
    prop: 'nonCompliantMonth',
    width: '200',
    visible: true,
    fixed: ''
  },
  {
    label: '绩效表现不达标描述',
    prop: 'nonCompliantDesc',
    width: '200',
    visible: true,
    fixed: ''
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
  url: `${import.meta.env.VITE_APP_BASE_API}/work/performanceImprove/importData`
})
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    improveNumber: null,
    ownerId: null,
    userName: null,
    evaluationTeam: null,
    evaluationCycle: null,
    dayDocumentStandCountTarget: null,
    dayDocumentStandCountFinished: null,
    documentTypeDesc: null,
    errorPercentTarget: null,
    errorPercentFinished: null,
    nonCompliantItem: null,
    nonCompliantMonth: null,
    nonCompliantDesc: null,
    causeAnalysisDesc: null,
    isCreaedImprove: null,
    noCauseAnalysisDesc: null,
    improveMethods: null,
    timeImproveStart: null,
    timeImproveEnd: null,
    billFlag: null,
    timeCreateImprove: null
  },
  queryParamsCheckpoint: {
    pageNum: 1,
    pageSize: 10000,
    pageCode: 'performanceImprove'
  },
  formRules: {
    evaluationCycle: [{ required: true, message: '考核周期不能为空' }],
    isDeleted: [{ required: true, message: '是否删除【1是 0否】不能为空' }]
  }
})
const { queryParams, form, formRules, queryParamsCheckpoint } = toRefs(data)
const columnCheckList = ref([
  {
    label: '是否失效',
    prop: 'isDisabled',
    width: '80',
    visible: true
  },
  {
    label: '字段',
    prop: 'columnName',
    width: '200',
    visible: true
  },
  {
    label: '规则',
    prop: 'rule',
    width: '610',
    visible: true
  },
  {
    label: '规则校验结果',
    prop: 'checkOutcome',
    width: '695',
    visible: true
  }
])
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
  getlayout('work_performanceImprove').then((res) => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), 'work_performanceImprove')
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
      saveLayoutDept(
        JSON.stringify(columnList.value),
        'work_performanceImprove',
        layout.layoutDeptId
      )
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

// 固定列相关
const fixedCheckboxColumn = ref(true)
const fixedSeqColumn = ref(true)
// 固定列设置对话框可见性
const fixedColumnDialogVisible = ref(false)
// 全选复选框
const selectAllChecked = ref(false)
// 固定列选项
const fixedColumnOptions = ref([])

// 保存原始固定列设置用于重置
const originalFixedSettings = ref({
  checkbox: true,
  seq: true,
  columns: {}
})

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
  queryParams.value.billFlag = 0
  listPerformanceImprove(queryParams.value).then((response) => {
    performanceImproveList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    improveNumber: null,
    ownerId: null,
    userName: null,
    evaluationTeam: null,
    evaluationCycle: null,
    dayDocumentStandCountTarget: null,
    dayDocumentStandCountFinished: null,
    documentTypeDesc: null,
    errorPercentTarget: null,
    errorPercentFinished: null,
    nonCompliantItem: null,
    nonCompliantMonth: null,
    nonCompliantDesc: null,
    causeAnalysisDesc: null,
    isCreaedImprove: null,
    noCauseAnalysisDesc: null,
    improveMethods: null,
    timeImproveStart: null,
    timeImproveEnd: null,
    billFlag: null,
    timeCreateImprove: null,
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
// 修改按钮操作
function handleUpdate(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getPerformanceImprove(id).then((response) => {
    form.value = response.data
    open.value = true
    title.value = '修改绩效改进'
  })
}
// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    updatePerformanceImprove(form.value)
      .then(() => {
        VXETable.modal.message({ content: '修改成功', status: 'success' })
        open.value = false
        getList()
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
  } else {
    addPerformanceImprove(form.value)
      .then(() => {
        VXETable.modal.message({ content: '新增成功', status: 'success' })
        open.value = false
        getList()
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
  }
}

// 全选当前考核周期
function selectAllCurrentCycle() {
  // 创建一个新的查询参数对象，用于获取所有数据
  const allQueryParams = {
    ...queryParams.value,
    pageNum: 1,
    pageSize: total.value > 0 ? total.value : 10000 // 设置页面大小为总记录数以获取所有数据
  }

  // 显示加载状态
  loading.value = true

  // 调用API获取所有匹配的数据
  listPerformanceImprove(allQueryParams)
    .then((allResponse) => {
      // 获取当前表格实例
      const $table = tableRef.value

      // 选中当前页面的所有行
      $table.setAllCheckboxRow(true)

      // 更新选中行状态（保存所有数据的引用）
      checkedRows.value = allResponse.rows
      multiple.value = false
      single.value = allResponse.rows.length !== 1

      // 同时更新表格的选中状态，使其与checkedRows保持一致
      nextTick(() => {
        // 清除当前选中状态
        $table.clearCheckboxRow()
        // 选中所有当前页面的行
        $table.setAllCheckboxRow(true)
      })

      // 恢复加载状态
      loading.value = false

      // 显示成功消息
      VXETable.modal.message({
        content: `已选中 ${allResponse.rows.length} 条数据`,
        status: 'success'
      })
    })
    .catch((error) => {
      loading.value = false
      VXETable.modal.confirm({ content: `获取数据失败: ${error}`, status: 'error' })
    })
}

function getCheckList() {
  checkLoading.value = true
  // 重刷一遍single和multiple
  resetSingleMultiple()
  // 清空表格选择框
  clearSelected()
  listPerformancecheckpoint(queryParamsCheckpoint.value).then((response) => {
    PerformancecheckpointList.value = response.rows
    checkLoading.value = false
  })
}

// 导出按钮操作
function handleExport() {
  proxy.download(
    'work/performanceImprove/export',
    {
      ...queryParams.value
    },
    `绩效改进_${new Date().getTime()}.xlsx`
  )
}

// 下载模板操作
const type = ref('绩效改进')
const urlUP = ref()
function getFiles() {
  getUploadFileByType(type.value)
    .then((response) => {
      for (let i = 0; i < response.data.length; i++) {
        urlUP.value = JSON.parse(response.data[i].url)
      }
    })
    .catch((error) => {})
}
function importTemplate() {
  filedownload(urlUP.value).then((response) => {
    const url = window.URL.createObjectURL(new Blob([response]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', urlUP.value.fileName)
    document.body.appendChild(link)
    link.click()
  })
}
// 文件上传中处理
const handleFileUploadProgress = () => {
  // 显示全局加载遮罩
  globalLoading.value = true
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
  // 更新列表
  getCheckList()
  getList()
  // 隐藏全局加载遮罩
  globalLoading.value = false
}
// 提交上传文件
function submitFileForm() {
  // 1.更新校验列表
  updatePerCheckpointList()
  // 2.上传文件
  proxy.$refs.uploadRef.submit()
  // 3.跳转页签
  activeName.value = 'ruleValidation'
}

// 全量更新当前校验规则清单
function updatePerCheckpointList() {
  // 调用批量更新接口
  const updatePromises = PerformancecheckpointList.value.map((item) =>
    updatePerformancecheckpoint(item)
  )

  // 等待所有更新完成
  Promise.all(updatePromises)
    .then((responses) => {
      // 检查所有响应是否成功
      const allSuccessful = responses.every((response) => response.code === 200)

      if (allSuccessful) {
        // proxy.$modal.msgSuccess('更新校验规则清单成功')
        // 刷新数据
        getCheckList()
      } else {
        proxy.$modal.msgError('更新校验规则失败，请检查数据')
      }
    })
    .catch((error) => {
      console.error('更新校验规则清单失败:', error)
      proxy.$modal.msgError('更新校验规则清单失败')
    })
}

// 从本地存储加载固定列设置
function loadFixedColumnSettings() {
  try {
    const savedSettings = localStorage.getItem('performanceImproveFixedColumns')
    if (savedSettings) {
      const settings = JSON.parse(savedSettings)

      // 应用选择列和序号列的固定设置
      fixedCheckboxColumn.value = settings.checkbox !== undefined ? settings.checkbox : true
      fixedSeqColumn.value = settings.seq !== undefined ? settings.seq : true

      // 应用其他列的固定设置
      if (settings.columns) {
        columnList.value.forEach((column) => {
          if (settings.columns.hasOwnProperty(column.prop)) {
            column.fixed = settings.columns[column.prop] ? 'left' : ''
          }
        })
      }

      // 更新原始设置
      originalFixedSettings.value = {
        checkbox: fixedCheckboxColumn.value,
        seq: fixedSeqColumn.value,
        columns: { ...settings.columns }
      }
    }
  } catch (e) {
    console.error('加载固定列设置失败:', e)
  }
}

// 保存固定列设置到本地存储
function saveFixedColumnSettings() {
  try {
    const columnFixedState = {}
    columnList.value.forEach((column) => {
      columnFixedState[column.prop] = !!column.fixed
    })

    const settings = {
      checkbox: fixedCheckboxColumn.value,
      seq: fixedSeqColumn.value,
      columns: columnFixedState
    }

    localStorage.setItem('performanceImproveFixedColumns', JSON.stringify(settings))
  } catch (e) {
    console.error('保存固定列设置失败:', e)
  }
}

// 处理全选变化
function handleSelectAllChange() {
  fixedColumnOptions.value.forEach((option) => {
    option.checked = selectAllChecked.value
  })
}

// 打开固定列设置对话框
function openFixedColumnDialog() {
  // 构建固定列选项列表
  const options = []

  // 添加选择列和序号列
  options.push({
    type: 'checkbox',
    label: '选择列',
    checked: fixedCheckboxColumn.value
  })

  options.push({
    type: 'seq',
    label: '序号列',
    checked: fixedSeqColumn.value
  })

  // 添加其他列
  columnList.value.forEach((column) => {
    options.push({
      type: 'column',
      prop: column.prop,
      label: column.label,
      checked: !!column.fixed
    })
  })

  fixedColumnOptions.value = options

  // 保存当前固定列设置用于重置
  const columnFixedState = {}
  columnList.value.forEach((column) => {
    columnFixedState[column.prop] = !!column.fixed
  })

  originalFixedSettings.value = {
    checkbox: fixedCheckboxColumn.value,
    seq: fixedSeqColumn.value,
    columns: columnFixedState
  }

  fixedColumnDialogVisible.value = true
}

// 重置固定列设置
function resetFixedColumns() {
  fixedColumnOptions.value[0].checked = originalFixedSettings.value.checkbox
  fixedColumnOptions.value[1].checked = originalFixedSettings.value.seq

  // 重置列固定状态
  for (let i = 2; i < fixedColumnOptions.value.length; i++) {
    const option = fixedColumnOptions.value[i]
    if (originalFixedSettings.value.columns.hasOwnProperty(option.prop)) {
      option.checked = originalFixedSettings.value.columns[option.prop]
    }
  }
}

// 确认固定列设置
function confirmFixedColumns() {
  // 应用前两列的固定设置
  fixedCheckboxColumn.value = fixedColumnOptions.value[0].checked
  fixedSeqColumn.value = fixedColumnOptions.value[1].checked

  // 应用其他列的固定设置
  for (let i = 2; i < fixedColumnOptions.value.length; i++) {
    const option = fixedColumnOptions.value[i]
    const column = columnList.value.find((col) => col.prop === option.prop)
    if (column) {
      // 如果勾选则设置为'left'，否则设置为空字符串
      column.fixed = option.checked ? 'left' : ''
    }
  }

  fixedColumnDialogVisible.value = false

  // 保存设置到本地存储
  saveFixedColumnSettings()

  // 触发表格重新渲染
  nextTick(() => {
    tableRef.value.refreshColumn()
  })
}

// 格式化百分比显示
function formatPercentage(value) {
  if (value === null || value === undefined || value === '') {
    return ''
  }

  // 如果值已经是带%的字符串，直接返回
  if (typeof value === 'string' && value.includes('%')) {
    return value
  }

  // 尝试转换为数字
  const numValue = parseFloat(value)
  if (isNaN(numValue)) {
    return value
  }

  // 转换为百分比显示，如果是整数则不显示小数点
  const percentValue = numValue * 100
  if (Number.isInteger(percentValue)) {
    return `${percentValue}%`
  }
  return `${percentValue.toFixed(2)}%`
}

// 格式化规则校验结果的显示
function formatCheckOutcome(value) {
  if (!value) return ''

  // 将分号替换为换行符
  let formatted = value.replace(/;/g, '<br>')

  // 将问号替换为绿色的感叹号
  formatted = formatted.replace(/\?/g, '<span style="color: green">！</span>')

  // 将感叹号替换为红色的感叹号
  formatted = formatted.replace(/!/g, '<span style="color: red">！</span>')

  return formatted
}

// 提交按钮操作
function handleSubmit() {
  // 检查是否有选中的数据
  if (!checkedRows.value || checkedRows.value.length === 0) {
    VXETable.modal.message({
      content: '请先选择要提交的数据',
      status: 'warning'
    })
    return
  }

  // 检查所有选中数据是否属于同一考核周期
  const firstEvaluationCycle = checkedRows.value[0].evaluationCycle
  const allSameCycle = checkedRows.value.every(
    (row) => row.evaluationCycle === firstEvaluationCycle
  )

  if (!allSameCycle) {
    VXETable.modal.message({
      content: '请选择同一考核周期的数据进行提交',
      status: 'error'
    })
    return
  }

  // 检查所有数据的billFlag是否为'0'（草稿状态）
  const allUnpublished = checkedRows.value.every((row) => row.billFlag === '0')
  if (!allUnpublished) {
    VXETable.modal.message({
      content: '只能对状态为"草稿"的数据进行提交操作',
      status: 'error'
    })
    return
  }

  // 显示全局加载遮罩
  globalLoading.value = true

  // 1.更新校验列表
  updatePerCheckpointList()

  setTimeout(() => {
    // 直接调用提交数据到后端的方法
    submitPerformanceImportData(checkedRows.value, () => {
      // 隐藏全局加载遮罩
      globalLoading.value = false
      // 更新列表
      getCheckList()
      // 提交成功的提示信息
      VXETable.modal.message({
        content: '数据提交成功',
        status: 'success'
      })
    })
  }, 100)

  activeName.value = 'ruleValidation'
}

// 提交数据到后端进行处理
function submitPerformanceImportData(data, callback) {
  // 显示全局加载遮罩
  globalLoading.value = true
  // 显示加载状态
  loading.value = true
  // 调用后端API提交数据
  submitPerformanceImport(data)
    .then((response) => {
      // 处理成功响应
      loading.value = false

      if (response.code === 200) {
        // 刷新数据列表
        getList()
        // 如果有回调函数，则执行
        if (callback && typeof callback === 'function') {
          callback()
        }
        // 隐藏全局加载遮罩
        globalLoading.value = false
      } else {
        // 隐藏全局加载遮罩
        globalLoading.value = false
        VXETable.modal.message({
          content: `提交失败: ${response.msg}`,
          status: 'error'
        })
      }
      // 无论成功或失败都要执行回调函数
      if (callback && typeof callback === 'function') {
        callback()
      }
    })
    .catch((error) => {
      // 隐藏全局加载遮罩
      globalLoading.value = false
      console.log('强控项有误，提交失败')
      // 发生错误时也应隐藏加载状态
      loading.value = false

      // 错误情况下也要执行回调函数
      if (callback && typeof callback === 'function') {
        callback()
      }
    })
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
  // 获取文件
  getFiles()
  // 获取规则校验数据
  getCheckList()
  // 加载固定列设置
  loadFixedColumnSettings()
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
.table-bottom-button {
  position: fixed;
  bottom: 20px;
  right: 20px;
  z-index: 999; /* 确保按钮始终在其他元素之上 */
  display: flex;
  gap: 12px;
}
.fixed-column-dialog-content {
  display: flex;
  flex-direction: column;
  height: 100%;
  padding: 0 20px;
  box-sizing: border-box;
}

.fixed-column-hint {
  color: #909399;
  font-size: 14px;
  margin-bottom: 15px;
  flex-shrink: 0;
}

.fixed-column-list {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 8px;
  overflow-y: auto;
  flex-grow: 1;
  margin-bottom: 20px;
}

.fixed-column-item {
  padding: 8px 0;
}

.fixed-column-actions {
  text-align: right;
  padding-bottom: 20px;
  flex-shrink: 0;
}

@media (max-width: 1400px) {
  .fixed-column-list {
    grid-template-columns: repeat(6, 1fr);
  }
}

@media (max-width: 1200px) {
  .fixed-column-list {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 800px) {
  .fixed-column-list {
    grid-template-columns: repeat(2, 1fr);
  }
}

.blue-box {
  border: 1px solid #409eff;
  border-radius: 4px;
  padding: 8px;
  background-color: #ecf5ff;
  min-height: 20px;
  text-align: left;
  white-space: pre-wrap;
  word-break: break-word;
}

.global-loading-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(2px);
  z-index: 9999;
  display: flex;
  justify-content: center;
  align-items: center;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30px 40px;
  background-color: rgba(255, 255, 255, 0.95);
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
}

/* 动态加载动画 */
.loading-spinner {
  position: relative;
  width: 100px;
  height: 100px;
  margin-bottom: 20px;
}

.spinner-ring {
  position: absolute;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  border: 4px solid transparent;
  border-top-color: #409eff;
  animation: spinner-ring-rotate 2s linear infinite;
}

.spinner-ring:nth-child(1) {
  animation-delay: -1.5s;
  border-top-color: #409eff;
}

.spinner-ring:nth-child(2) {
  animation-delay: -1s;
  border-top-color: #67c23a;
}

.spinner-ring:nth-child(3) {
  animation-delay: -0.5s;
  border-top-color: #e6a23c;
}

.spinner-ring:nth-child(4) {
  animation-delay: 0s;
  border-top-color: #f56c6c;
}

@keyframes spinner-ring-rotate {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

.loading-text {
  font-size: 16px;
  font-weight: 500;
  color: #606266;
  text-align: center;
  letter-spacing: 1px;
}
</style>
