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
      <vxe-form-item title="部门改善措施" field="improveMeasures" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.improveMeasures"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="计划完成时间" field="estFinishDate" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input v-model="data.estFinishDate" placeholder="日期选择" type="date"></vxe-input>
        </template>
      </vxe-form-item>
      <vxe-form-item title="循环名称" field="loopName" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.loopName"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="循环明细" field="loopDetail" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.loopDetail"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="发生时间" field="approveTime" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input v-model="data.approveTime" placeholder="日期选择" type="date"></vxe-input>
        </template>
      </vxe-form-item>
      <vxe-form-item title="业务单据号" field="documentNumber" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.documentNumber"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="单据金额" field="involvedAmount" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.involvedAmount"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="质量事故" field="isQualityAccident" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-select
            v-model="data.isQualityAccident"
            placeholder="请选择"
            clearable
            @keyup.enter="handleQuery"
          >
            <vxe-option label="是" value="1"></vxe-option>
            <vxe-option label="否" value="0"></vxe-option>
          </vxe-select>
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="质量事故报告编号"
        field="qualityAccidentReportNo"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.qualityAccidentReportNo"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="问题描述" field="issueDesc" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.issueDesc"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="瑕疵责任节点" field="currentNodeId" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.currentNodeId"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="公司" field="company" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.company"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="单据类型" field="documentType" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.documentType"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="流程类型" field="processTypeDesc" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.processTypeDesc"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="业务类型" field="businessType" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.businessType"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="费用(投入)小类" field="costClass" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.costClass"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="损失金额" field="lossAmount" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.lossAmount"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="风险等级" field="documentRisk" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.documentRisk"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="一审审批结果/意见" field="instanceFirstCom" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.instanceFirstCom"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="二审审批结果/意见"
        field="instanceSecondCom"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.instanceSecondCom"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="退单审批结果/意见"
        field="instanceRejectCom"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.instanceRejectCom"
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
              v-hasPermi="['work:FlawpendingInput:add']"
              >新增</el-button
            >
          </el-col>
          <el-col :span="1.5">
            <el-button
              type="danger"
              plain
              icon="Delete"
              :disabled="multiple"
              @click="handleDelete"
              v-hasPermi="['work:FlawpendingInput:remove']"
              >删除</el-button
            >
          </el-col>
          <el-col :span="1.5">
            <el-button
              type="warning"
              plain
              icon="DocumentAdd"
              @click="handleSave"
              v-hasPermi="['work:FlawpendingInput:save']"
              >保存</el-button
            >
          </el-col>
          <el-col :span="1.5">
            <el-button
              type="info"
              plain
              icon="Upload"
              @click="handleSubmit"
              v-hasPermi="['work:FlawpendingInput:submit']"
              >提交</el-button
            >
          </el-col>
          <el-col :span="1.5">
            <el-button
              type="success"
              plain
              icon="UploadFilled"
              @click="handleSubmitNew"
              v-hasPermi="['work:FlawpendingInput:submitSec']"
              >提交</el-button
            >
          </el-col>
        </el-row>
      </template>
      <template #tools>
        <el-tooltip effect="dark" content="下载模板" placement="top">
          <el-button
            class="tool-item"
            plain
            icon="Download"
            @click="importTemplate"
            v-hasPermi="['work:FlawpendingInput:import']"
          >
            导入模板下载
          </el-button>
        </el-tooltip>
        <!--导入-->
        <el-tooltip effect="dark" content="导入数据" placement="top">
          <div class="custom-import-container">
            <input
              type="file"
              accept=".xlsx, .xls"
              @change="handleFileChange"
              ref="fileInput"
              style="display: none"
            />
            <el-input
              v-model="fileName"
              placeholder="请选择文件"
              readonly
              style="width: 200px; margin-right: 10px"
            />
            <el-button plain icon="Upload" @click="$refs.fileInput.click()">浏览</el-button>
            <el-button
              type="primary"
              icon="DocumentAdd"
              :disabled="!fileName"
              @click="handleImport"
              v-hasPermi="['work:FlawpendingInput:import']"
              >导入</el-button
            >
          </div>
        </el-tooltip>
        <!--导出-->
        <el-tooltip effect="dark" :content="'导出'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-download"
            @click="handleExport"
            v-hasPermi="['work:FlawpendingInput:export']"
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
      :data="FlawpendingInputList"
      :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
      :column-config="{ resizable: true, isHover: true }"
      :row-config="{ isCurrent: true }"
      :scroll-y="{ enabled: true }"
      :edit-config="{ trigger: 'click', mode: 'cell' }"
      @checkbox-change="checkboxChange"
      @checkbox-all="selectAllCheckboxChange"
      class="mytable-scrollbar"
    >
      <vxe-column type="checkbox" width="50"></vxe-column>
      <vxe-column type="seq" width="50"></vxe-column>
      <template v-for="(column, index) of columnList" :key="index">
        <!-- 循环名称列：级联选择大类 -->
        <vxe-column
          v-if="column.prop === 'loopName'"
          :field="column.prop"
          :title="column.label"
          align="center"
          :filters="filterOptions"
          :filter-method="filterMethod"
          :width="200"
          sortable
        >
          <template #default="{ row, column }">
            <vxe-select
              v-model="row[column.field]"
              placeholder="请选择"
              @change="
                (value) => {
                  handleLoopNameChange(value, row)
                }
              "
            >
              <vxe-option
                v-for="option in loopNameOptions"
                :key="option.value"
                :label="option.title"
                :value="option.value"
              />
            </vxe-select>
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

        <!-- 循环明细列：级联选择子类 -->
        <vxe-column
          v-else-if="column.prop === 'loopDetail'"
          :field="column.prop"
          :title="column.label"
          :width="200"
          align="center"
          sortable
          :filters="filterOptions"
          :filter-method="filterMethod"
        >
          <template #default="{ row, column }">
            <vxe-select
              v-model="row[column.field]"
              placeholder="请选择"
              :disabled="!row.loopName"
              :key="row.loopName ? row.loopName + '_detail' : 'defaultKey'"
            >
              <vxe-option
                v-for="option in getLoopDetailOptions(row.loopName)"
                :key="option.value"
                :label="option.title"
                :value="option.value"
              />
            </vxe-select>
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

        <vxe-column
          v-else
          :field="column.prop"
          :title="column.label"
          :width="column.width"
          :visible="column.visible"
          :filters="filterOptions"
          :filter-method="filterMethod"
          align="center"
          sortable
        >
          <!-- 只读列 -->
          <template #default="{ row, column }">
            <!-- 质量事故列：使用下拉选择“是”或“否” -->
            <vxe-select v-if="column.field === 'isQualityAccident'" v-model="row[column.field]">
              <vxe-option label="是" value="1"></vxe-option>
              <vxe-option label="否" value="0"></vxe-option>
            </vxe-select>
            <!-- 计划完成时间、发生时间等时间字段统一处理 -->
            <vxe-input
              v-else-if="['estFinishDate', 'approveTime'].includes(column.field)"
              v-model="row[column.field]"
              type="datetime"
              :value-format="'yyyy-MM-dd HH:mm:ss'"
              clearable
            />

            <!-- 瑕疵责任节点列：下拉选择一审、二审、退单 -->
            <vxe-select
              v-else-if="column.field === 'currentNodeId'"
              v-model="row[column.field]"
              multiple
            >
              <vxe-option label="一审" value="1"></vxe-option>
              <vxe-option label="二审" value="2"></vxe-option>
              <vxe-option label="退单" value="3"></vxe-option>
            </vxe-select>

            <!-- 判断是否是只读字段 -->
            <span v-else-if="isReadOnlyColumn(column.field)">
              {{ row[column.field] }}
            </span>
            <!-- 可编辑列 -->
            <vxe-input v-else v-model="row[column.field]" clearable />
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

    <!-- 添加或修改对话框 -->
    <vxe-modal
      v-model="open"
      :title="title"
      width="800"
      min-width="800"
      min-height="500"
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
          <vxe-form-item field="improveMeasures" title="部门改善措施" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.improveMeasures" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="estFinishDate" title="计划完成时间" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input
                v-model="data.estFinishDate"
                placeholder="日期选择"
                type="datetime"
                :value-format="'yyyy-MM-dd HH:mm:ss'"
              ></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item field="loopName" title="循环名称" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.loopName" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="loopDetail" title="循环明细" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.loopDetail" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="approveTime" title="发生时间" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input
                v-model="data.approveTime"
                placeholder="日期选择"
                type="datetime"
                :value-format="'yyyy-MM-dd HH:mm:ss'"
              ></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item field="documentNumber" title="业务单据号" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.documentNumber" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="involvedAmount" title="单据金额" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.involvedAmount" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="qualityAccidentReportNo"
            title="质量事故报告编号"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.qualityAccidentReportNo" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="issueDesc" title="问题描述" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.issueDesc" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="isQualityAccident" title="质量事故" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.isQualityAccident" placeholder="请选择" clearable>
                <vxe-option label="是" value="1"></vxe-option>
                <vxe-option label="否" value="0"></vxe-option>
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="currentNodeId" title="瑕疵责任节点" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.currentNodeId" placeholder="请输入" />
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

<script setup name="FlawpendingInput">
import {
  listFlawpendingInput,
  delFlawpendingInput,
  addFlawpendingInput,
  updateFlawpendingInput,
  batchUpdateFlawpendingInput,
  submitFlawpendingInput,
  validateFlawpendingInputData,
  checkExistingFinishedFlaw,
  submitFlawpendingInputNew
} from '@//api/work/FlawpendingInput'
import { listTreeFlawpendingLoopmdata } from '@//api/work/flawpendingLoopmdata'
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
import axios from 'axios'
import { filedownload, getUploadFileByType } from '@//api/work/uploadInfo'
import { getFlawpendingCount } from '@//api/work/flawpending'

const { proxy } = getCurrentInstance()
const tableRef = ref()
const toolbarRef = ref()
const FlawpendingInputList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(false)
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref('')

const fileName = ref('')
const selectedFile = ref(null)

function handleFileChange(event) {
  const file = event.target.files[0]
  if (file) {
    fileName.value = file.name
    selectedFile.value = file
  }
  // 清空 input 的值，允许重复选择相同文件
  event.target.value = null
}

// 显隐列相关配置
const showLayoutSet = ref(false)
// 列信息
const columnList = ref([
  {
    label: '部门改善措施',
    prop: 'improveMeasures',
    width: '200',
    visible: true
  },
  {
    label: '计划完成时间',
    prop: 'estFinishDate',
    width: '200',
    visible: true
  },
  {
    label: '*循环名称',
    prop: 'loopName',
    width: '200',
    visible: true
  },
  {
    label: '*循环明细',
    prop: 'loopDetail',
    width: '200',
    visible: true
  },
  {
    label: '*发生时间',
    prop: 'approveTime',
    width: '200',
    visible: true
  },
  {
    label: '*业务单据号',
    prop: 'documentNumber',
    width: '200',
    visible: true
  },
  {
    label: '质量事故',
    prop: 'isQualityAccident',
    width: '200',
    visible: true
  },
  {
    label: '损失金额',
    prop: 'lossAmount',
    width: '200',
    visible: true
  },
  {
    label: '质量事故报告编号',
    prop: 'qualityAccidentReportNo',
    width: '200',
    visible: true
  },
  {
    label: '*问题描述',
    prop: 'issueDesc',
    width: '200',
    visible: true
  },
  {
    label: '瑕疵责任节点',
    prop: 'currentNodeId',
    width: '200',
    visible: true
  },
  {
    label: '进入共享轮次',
    prop: 'flawPushTimes',
    width: '200',
    visible: true
  },
  {
    label: '公司',
    prop: 'company',
    width: '200',
    visible: true
  },
  {
    label: '单据类型',
    prop: 'documentType',
    width: '200',
    visible: true
  },
  {
    label: '流程类型',
    prop: 'processTypeDesc',
    width: '200',
    visible: true
  },
  {
    label: '业务类型',
    prop: 'businessType',
    width: '200',
    visible: true
  },
  {
    label: '费用(投入)小类',
    prop: 'costClass',
    width: '200',
    visible: true
  },
  {
    label: '单据金额',
    prop: 'involvedAmount',
    width: '200',
    visible: true
  },
  {
    label: '风险等级',
    prop: 'documentRisk',
    width: '200',
    visible: true
  },
  {
    label: '一审审批结果/意见',
    prop: 'instanceFirstCom',
    width: '200',
    visible: true
  },
  {
    label: '二审审批结果/意见',
    prop: 'instanceSecondCom',
    width: '200',
    visible: true
  },
  {
    label: '退单审批结果/意见',
    prop: 'instanceRejectCom',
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
  url: `${import.meta.env.VITE_APP_BASE_API}/work/FlawpendingInput/importData`
})
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    improveMeasures: null,
    estFinishDate: null,
    loopName: null,
    loopDetail: null,
    approveTime: null,
    documentNumber: null,
    isQualityAccident: null,
    involvedAmount: null,
    qualityAccidentReportNo: null,
    issueDesc: null,
    currentNodeId: null,
    company: null,
    documentType: null,
    processTypeDesc: null,
    businessType: null,
    costClass: null,
    lossAmount: null,
    documentRisk: null,
    instanceFirstCom: null,
    instanceSecondCom: null,
    instanceRejectCom: null,
    flawPushTimes: null
  },
  formRules: {
    isDeleted: [{ required: true, message: '是否删除 1表示是 0表示否不能为空' }],
    loopName: [{ required: true, message: '循环名称不能为空', trigger: 'change' }],
    loopDetail: [{ required: true, message: '循环明细不能为空', trigger: 'change' }],
    approveTime: [{ required: true, message: '发生时间不能为空', trigger: 'change' }],
    documentNumber: [{ required: true, message: '业务单据号不能为空', trigger: 'blur' }],
    issueDesc: [{ required: true, message: '问题描述不能为空', trigger: 'blur' }],
    currentNodeId: [{ required: true, message: '瑕疵责任节点不能为空', trigger: 'change' }]
  }
})
const { queryParams, form, formRules } = toRefs(data)
const fieldLabels = {
  loopName: '循环名称',
  loopDetail: '循环明细',
  approveTime: '发生时间',
  documentNumber: '业务单据号',
  issueDesc: '问题描述',
  currentNodeId: '瑕疵责任节点'
}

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

/**
 * 统一处理时间字段，返回 "yyyy-MM-dd HH:mm:ss" 格式字符串
 * @param {string|Date} date - 输入的日期字符串或 Date 对象
 * @returns {string} 格式化后的字符串
 */
function formatDateTimeForBackend(date) {
  if (!date) return ''

  const d = new Date(date)

  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0') // 月份从0开始
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  const seconds = String(d.getSeconds()).padStart(2, '0')

  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 初始化页面布局
function initLayout() {
  getlayout('work_FlawpendingInput').then((res) => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), 'work_FlawpendingInput')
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
      saveLayoutDept(JSON.stringify(columnList.value), 'work_FlawpendingInput', layout.layoutDeptId)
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

// 定义只读字段列表
const readOnlyFields = new Set([
  'company',
  'documentType',
  'processTypeDesc',
  'businessType',
  'costClass',
  'involvedAmount',
  'documentRisk',
  'instanceFirstCom',
  'instanceSecondCom',
  'instanceRejectCom'
])

// 判断是否是只读列
function isReadOnlyColumn(field) {
  return readOnlyFields.has(field)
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
// 处理;,的拼接字段方法
function processCurrentNodeId(value) {
  if (Array.isArray(value)) {
    return value // 如果已经是数组，直接返回
  }

  if (typeof value === 'string' && value.trim() !== '') {
    return value
      .split(/;|,/)
      .map((v) => v.trim())
      .filter(Boolean)
  }

  return [] // 默认返回空数组
}

// 查询列表
function getList() {
  loading.value = true
  // 重刷一遍single和multiple
  resetSingleMultiple()
  // 清空表格选择框
  clearSelected()
  listFlawpendingInput(queryParams.value).then((response) => {
    console.log('线下数据导入获取的数据', response)
    FlawpendingInputList.value = response.rows.map((row) => {
      row.currentNodeId = processCurrentNodeId(row.currentNodeId)
      return row
    })
    total.value = response.total
    loading.value = false
  })
  getFlawpendingCount().then((response) => {
    console.log('获取的待处理数量', response)
  })
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    improveMeasures: null,
    estFinishDate: null,
    loopName: null,
    loopDetail: null,
    approveTime: null,
    documentNumber: null,
    isQualityAccident: null,
    involvedAmount: null,
    qualityAccidentReportNo: null,
    issueDesc: null,
    currentNodeId: null,
    company: null,
    documentType: null,
    processTypeDesc: null,
    businessType: null,
    costClass: null,
    lossAmount: null,
    documentRisk: null,
    instanceFirstCom: null,
    instanceSecondCom: null,
    instanceRejectCom: null,
    flawPushTimes: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    remark: null,
    version: null,
    isDeleted: null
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
  const newRow = {
    improveMeasures: null,
    estFinishDate: null,
    loopName: null,
    loopDetail: null,
    approveTime: null,
    documentNumber: null,
    isQualityAccident: null,
    involvedAmount: null,
    qualityAccidentReportNo: null,
    issueDesc: null,
    currentNodeId: [],
    company: null,
    documentType: null,
    processTypeDesc: null,
    businessType: null,
    costClass: null,
    lossAmount: null,
    documentRisk: null,
    instanceFirstCom: null,
    instanceSecondCom: null,
    instanceRejectCom: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    remark: null,
    version: null,
    isDeleted: null
  }

  FlawpendingInputList.value.unshift(newRow)
}
/**
 * 校验指定行中的必填字段是否完整
 * @param {Array} rows - 需要校验的行数据
 * @returns {boolean} - 是否通过校验
 */
function validateRequiredFields(rows) {
  const requiredFields = [
    'loopName',
    'loopDetail',
    'approveTime',
    'documentNumber',
    'issueDesc',
    'currentNodeId'
  ]

  for (const row of rows) {
    const missingFields = requiredFields.filter((field) => {
      const value = row[field]
      return !value && value !== 0 && value !== false
    })

    if (missingFields.length > 0) {
      const missingLabels = missingFields.map((field) => fieldLabels[field] || field)
      VXETable.modal.message({
        content: `请填写以下必填字段：${missingLabels.join('、')}`,
        status: 'error'
      })
      return false
    }
  }

  return true
}

// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    updateFlawpendingInput(form.value)
      .then(() => {
        VXETable.modal.message({ content: '修改成功', status: 'success' })
        open.value = false
        getList()
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
  } else {
    addFlawpendingInput(form.value)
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

// 删除按钮操作
function handleDelete(row) {
  const documentNumbers = row?.documentNumber
    ? [row.documentNumber]
    : checkedRows.value.map((item) => item.documentNumber).filter(Boolean)
  console.log('documentNumbers', documentNumbers)
  VXETable.modal
    .confirm('是否确认删除')
    .then(function (result) {
      if (result === 'confirm') {
        VXETable.modal.message({ content: '删除成功', status: 'success' })
        return delFlawpendingInput({ documentNumbers })
      }
      return false
    })
    .then(() => {
      getList()
    })
    .catch((error) => {
      VXETable.modal.confirm({ content: error, status: 'error' })
    })
}

// 提交按钮操作
function handleSubmit() {
  const selectedRows = tableRef.value.getCheckboxRecords()
  if (!selectedRows.length) {
    VXETable.modal.message({ content: '请至少选择一条记录进行提交', status: 'warning' })
    return
  }

  // 复用校验逻辑
  if (!validateRequiredFields(selectedRows)) {
    return
  }

  // 拆分 currentNodeId 数组为多个记录后再传到后端
  const expandedSelectedRows = []
  selectedRows.forEach((item) => {
    if (Array.isArray(item.currentNodeId) && item.currentNodeId.length > 0) {
      // 为每个 currentNodeId 值创建一条新记录
      item.currentNodeId.forEach((nodeId) => {
        const newItem = { ...item }
        newItem.currentNodeId = nodeId
        expandedSelectedRows.push(newItem)
      })
    } else {
      // 如果 currentNodeId 不是数组或为空，直接添加
      expandedSelectedRows.push(item)
    }
  })

  // 将拆分后的数据集传到后端进行校验
  validateFlawpendingInputData(expandedSelectedRows).then((validationResponse) => {
    // 如果后端校验失败，显示错误信息
    // 先检查响应数据是否存在且有valid属性
    if (validationResponse && validationResponse.data && validationResponse.data.valid === false) {
      console.log('validationResponse', validationResponse)
      const errorMsg = validationResponse.data.message || '校验失败'
      // VXETable.modal.message({
      //   content: errorMsg,
      //   status: 'error'
      // })
      // return
    }

    const ids = selectedRows.map((row) => row.id)
    console.log('ids', ids)

    // 预先进行判断处理：检查是否存在已完结的瑕疵
    // 拆分 currentNodeId 数组为多个记录
    const expandedSelectedRows2 = []
    const originalRowMap = new Map() // 用于映射展开后的记录到原始记录

    selectedRows.forEach((item, index) => {
      if (Array.isArray(item.currentNodeId) && item.currentNodeId.length > 0) {
        // 为每个 currentNodeId 值创建一条新记录
        item.currentNodeId.forEach((nodeId) => {
          const newItem = { ...item }
          newItem.currentNodeId = nodeId
          expandedSelectedRows2.push(newItem)
          originalRowMap.set(newItem, { original: item, index })
        })
      } else {
        // 如果 currentNodeId 不是数组或为空，直接添加
        expandedSelectedRows2.push(item)
        originalRowMap.set(item, { original: item, index })
      }
    })

    // 依次（一次传一条）到后端检查是否已存在完结的瑕疵
    const excludedRows = [] // 存储用户选择不生成的记录

    // 使用 reduce 确保顺序执行
    expandedSelectedRows2
      .reduce((promise, row) => {
        return promise.then(() => {
          // 检查是否已存在完结的瑕疵
          return checkExistingFinishedFlaw(row)
            .then((response) => {
              // 如果存在已完结的瑕疵，询问用户是否再次生成
              if (response.data && response.data.exists) {
                return new Promise((resolve) => {
                  VXETable.modal
                    .confirm({
                      title: '提示',
                      content: `业务单据号 ${row.documentNumber} 在节点 ${row.currentNodeId} 已存在完结的瑕疵，是否再次生成？`,
                      status: 'warning'
                    })
                    .then((type) => {
                      // 如果用户选择不生成（取消），则将该记录加入排除列表
                      if (type !== 'confirm') {
                        excludedRows.push(row)
                      }
                      resolve()
                    })
                    .catch(() => {
                      // 用户选择取消，将该记录加入排除列表
                      excludedRows.push(row)
                      resolve()
                    })
                })
              }
            })
            .catch((error) => {
              // 处理检查过程中的错误，如果后端报错则中断执行
              const errorMsg = error.message || '检查记录时出错'
              throw new Error(errorMsg)
            })
        })
      }, Promise.resolve())
      .then(() => {
        // 所有检查完成后，准备提交数据
        // 原始ids保持不变，额外传递excludedRows到后端处理
        console.log('ids', ids)
        console.log('excludedRows', excludedRows)

        // 弹出确认框
        VXETable.modal
          .confirm('确定要提交选中的记录吗？')
          .then((type) => {
            // 只有当用户点击"确定"时才继续执行提交操作
            if (type === 'confirm') {
              // 发送请求到后端
              submitFlawpendingInput({
                ids,
                excludedRows
              })
                .then(() => {
                  VXETable.modal.message({ content: '提交成功', status: 'success' })
                  handleQuery() // 刷新列表
                })
                .catch((error) => {
                  VXETable.modal.message({ content: error.message || '提交失败', status: 'error' })
                })
            }
            // 如果用户点击"取消"，则不执行任何操作
          })
          .catch(() => {
            // 用户取消提交或出现其他错误
          })
      })
      .catch((error) => {
        // 处理校验请求本身的错误
        const errorMsg = error.message || '校验请求失败'
        VXETable.modal.message({
          content: errorMsg,
          status: 'error'
        })
      })
  })
}

// 新提交按钮操作
function handleSubmitNew() {
  const selectedRows = tableRef.value.getCheckboxRecords()
  if (!selectedRows.length) {
    VXETable.modal.message({ content: '请至少选择一条记录进行提交', status: 'warning' })
    return
  }

  // 复用校验逻辑
  if (!validateRequiredFields(selectedRows)) {
    return
  }

  // 拆分 currentNodeId 数组为多个记录后再传到后端进行校验
  const expandedSelectedRows = []
  selectedRows.forEach((item) => {
    if (Array.isArray(item.currentNodeId) && item.currentNodeId.length > 0) {
      // 为每个 currentNodeId 值创建一条新记录
      item.currentNodeId.forEach((nodeId) => {
        const newItem = { ...item }
        newItem.currentNodeId = nodeId
        expandedSelectedRows.push(newItem)
      })
    } else {
      // 如果 currentNodeId 不是数组或为空，直接添加
      expandedSelectedRows.push(item)
    }
  })

  // 将拆分后的数据集传到后端进行校验
  validateFlawpendingInputData(expandedSelectedRows).then((validationResponse) => {
    // 如果后端校验失败，显示错误信息
    // 先检查响应数据是否存在且有valid属性
    if (validationResponse && validationResponse.data && validationResponse.data.valid === false) {
      console.log('validationResponse', validationResponse)
      const errorMsg = validationResponse.data.message || '校验失败'
      // VXETable.modal.message({
      //   content: errorMsg,
      //   status: 'error'
      // })
      // return
    }

    const ids = selectedRows.map((row) => row.id)
    console.log('ids', ids)

    // 预先进行判断处理：检查是否存在已完结的瑕疵
    // 拆分 currentNodeId 数组为多个记录
    const expandedSelectedRows2 = []
    const originalRowMap = new Map() // 用于映射展开后的记录到原始记录

    selectedRows.forEach((item, index) => {
      if (Array.isArray(item.currentNodeId) && item.currentNodeId.length > 0) {
        // 为每个 currentNodeId 值创建一条新记录
        item.currentNodeId.forEach((nodeId) => {
          const newItem = { ...item }
          newItem.currentNodeId = nodeId
          expandedSelectedRows2.push(newItem)
          originalRowMap.set(newItem, { original: item, index })
        })
      } else {
        // 如果 currentNodeId 不是数组或为空，直接添加
        expandedSelectedRows2.push(item)
        originalRowMap.set(item, { original: item, index })
      }
    })

    // 依次（一次传一条）到后端检查是否已存在完结的瑕疵
    const excludedRows = [] // 存储用户选择不生成的记录

    // 使用 reduce 确保顺序执行
    expandedSelectedRows2
      .reduce((promise, row) => {
        return promise.then(() => {
          // 检查是否已存在完结的瑕疵
          return checkExistingFinishedFlaw(row)
            .then((response) => {
              // 如果存在已完结的瑕疵，询问用户是否再次生成
              if (response.data && response.data.exists) {
                return new Promise((resolve) => {
                  VXETable.modal
                    .confirm({
                      title: '提示',
                      content: `业务单据号 ${row.documentNumber} 在节点 ${row.currentNodeId} 已存在完结的瑕疵，是否再次生成？`,
                      status: 'warning'
                    })
                    .then((type) => {
                      // 如果用户选择不生成（取消），则将该记录加入排除列表
                      if (type !== 'confirm') {
                        excludedRows.push(row)
                      }
                      resolve()
                    })
                    .catch(() => {
                      // 用户选择取消，将该记录加入排除列表
                      excludedRows.push(row)
                      resolve()
                    })
                })
              }
            })
            .catch((error) => {
              // 处理检查过程中的错误，如果后端报错则中断执行
              const errorMsg = error.message || '检查记录时出错'
              throw new Error(errorMsg)
            })
        })
      }, Promise.resolve())
      .then(() => {
        // 所有检查完成后，准备提交数据
        // 原始ids保持不变，额外传递excludedRows到后端处理
        console.log('ids', ids)
        console.log('excludedRows', excludedRows)

        // 弹出确认框
        VXETable.modal
          .confirm('确定要提交选中的记录吗？')
          .then((type) => {
            // 只有当用户点击"确定"时才继续执行提交操作
            if (type === 'confirm') {
              // 发送请求到后端
              submitFlawpendingInputNew({
                ids,
                excludedRows
              })
                .then(() => {
                  VXETable.modal.message({ content: '提交成功', status: 'success' })
                  handleQuery() // 刷新列表
                })
                .catch((error) => {
                  VXETable.modal.message({ content: error.message || '提交失败', status: 'error' })
                })
            }
            // 如果用户点击"取消"，则不执行任何操作
          })
          .catch(() => {
            // 用户取消提交或出现其他错误
          })
      })
      .catch((error) => {
        // 处理校验请求本身的错误
        const errorMsg = error.message || '校验请求失败'
        VXETable.modal.message({
          content: errorMsg,
          status: 'error'
        })
      })
  })
}

// 所有循环名称选项
const loopNameOptions = ref([])
// 存储每个 loopName 对应的子类选项
const loopDetailOptionsMap = ref({})
// 循环明细选项（根据循环名称动态变化）
const loopDetailOptions = ref([])

// 获取某个 loopName 对应的子类选项
function getLoopDetailOptions(loopName) {
  if (!loopName) return []
  return loopDetailOptionsMap.value[loopName] || []
}
// 初始化加载循环名称数据
function loadLoopNames() {
  listTreeFlawpendingLoopmdata().then((res) => {
    const rawData = res.data || []

    // 确保是纯数组
    const data = JSON.parse(JSON.stringify(rawData))

    loopNameOptions.value = data // 确保是普通数组

    // 构建 loopName 到子类的映射
    loopDetailOptionsMap.value = {}
    data.forEach((item) => {
      if (item.children && item.children.length > 0) {
        loopDetailOptionsMap.value[item.value] = item.children
      }
    })
  })
}

// 当选择循环名称时，更新循环明细的下拉选项
function handleLoopNameChange(value, row) {
  let selectedValue = value

  // 提取真实值
  if (value && typeof value === 'object' && 'value' in value) {
    selectedValue = value.value
  }

  selectedValue = String(selectedValue).trim()

  // 更新当前行的 loopName
  row.loopName = selectedValue

  // 清空当前行的 loopDetail
  row.loopDetail = ''
}

// 自动解包
function unwrapValue(value) {
  // 如果是响应式引用（如 .target/.property 形式）
  if (value && value.target !== undefined && value.property !== undefined) {
    return value.target[value.property]
  }

  // 如果是 Ref 类型（比如来自 vue 的 ref）
  if (typeof value === 'object' && value !== null && typeof value.value !== 'undefined') {
    return value.value
  }

  // 如果是 Proxy 类型
  if (value && typeof value === 'object' && value[Symbol.toStringTag] === 'Proxy') {
    return JSON.parse(JSON.stringify(value))
  }

  // 原始值直接返回
  return value
}

function handleSave() {
  const allRows = FlawpendingInputList.value

  if (!allRows.length) {
    VXETable.modal.message({ content: '没有需要保存的内容', status: 'info' })
    return
  }

  // 复用校验逻辑
  if (!validateRequiredFields(allRows)) {
    return
  }

  // 提取所有行数据并转换为纯对象
  const payload = {
    list: allRows.map((row) => {
      // 如果是 Proxy 或响应式对象，转为普通对象
      const cleanRow = {}
      for (const key in row) {
        cleanRow[key] = unwrapValue(row[key])
      }
      return cleanRow
    })
  }

  console.log('传给后端的数据:', payload)

  // 分离需要更新和新增的数据
  const updateList = payload.list.filter((item) => item.id)
  const insertList = payload.list.filter((item) => !item.id)

  // 执行更新操作
  if (updateList.length > 0) {
    batchUpdateFlawpendingInput({ list: updateList })
      .then(() => {
        VXETable.modal.message({ content: '批量成功', status: 'success' })
        handleQuery()
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
  }

  // 执行新增操作
  if (insertList.length > 0) {
    // 拆分 currentNodeId 数组为多个记录
    const expandedInsertList = []
    insertList.forEach((item) => {
      if (Array.isArray(item.currentNodeId) && item.currentNodeId.length > 0) {
        // 为每个 currentNodeId 值创建一条新记录
        item.currentNodeId.forEach((nodeId) => {
          const newItem = { ...item }
          newItem.currentNodeId = nodeId
          expandedInsertList.push(newItem)
        })
      } else {
        // 如果 currentNodeId 不是数组或为空，直接添加
        expandedInsertList.push(item)
      }
    })

    // 使用 Promise.all 并行处理所有新增请求
    Promise.all(expandedInsertList.map((item) => addFlawpendingInput(item)))
      .then(() => {
        VXETable.modal.message({ content: '新增成功', status: 'success' })
        handleQuery()
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
  }
}

// 导出按钮操作
function handleExport() {
  proxy.download(
    'work/FlawpendingInput/export',
    {
      ...queryParams.value
    },
    `瑕疵导入_${new Date().getTime()}.xlsx`
  )
}

// 导入按钮操作
async function handleImport() {
  if (!selectedFile.value) {
    alert('请先选择一个文件')
    return
  }

  const formData = new FormData()
  formData.append('file', selectedFile.value)

  try {
    // 使用 upload 对象中定义的 headers 和 url
    const res = await axios.post(upload.url, formData, {
      headers: {
        ...upload.headers,
        'Content-Type': 'multipart/form-data'
      }
    })

    console.log('上传结果:', res.data)
    // 显示后端返回的 msg
    if (res.data && res.data.msg) {
      alert(res.data.msg)
    } else {
      alert('导入成功！')
    }
    // 刷新数据
    handleQuery()
    // 清空导入模板
    fileName.value = null
  } catch (error) {
    console.error('导入失败:', error)
    alert('导入失败，请重新选择文件上传。')
  }
  // 关键操作：清空已上传的文件列表
  proxy.$refs.uploadRef.clearFiles()
  // 手动重置文件输入框
  if (fileInput.value) {
    fileInput.value.value = null
  }
}

// 下载模板操作
const type = ref('质量循环')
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
  // 获取loop主数据
  loadLoopNames()
  // 初始化自定义布局
  initLayout()
  // 获取数据
  getList()
  // 获取文件
  getFiles()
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
.tool-item {
  padding: 8px 16px; /* 增加内边距让按钮更宽 */
  margin-right: 8px;
}
</style>
