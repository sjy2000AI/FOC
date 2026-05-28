<template>
  <div class="app-container">
    <!-- 样式条 -->
    <div class="style-bar">
      <span class="title">任务发布</span>
      <span class="task-no"> 任务单号：{{ qualitySampling?.taskNo || '暂无' }} </span>
    </div>

    <!-- 项目基础配置模块 -->
    <div class="project-config">
      <div class="config-wrapper" @click="toggleCollapse">
        <div class="config-header">
          <span class="header-title">
            <span class="folder-icon">📁</span>
            项目基础配置
            <span class="collapse-icon">
              <i v-if="!isCollapsed" class="el-icon-arrow-down"></i>
              <i v-else class="el-icon-arrow-up"></i>
            </span>
          </span>
        </div>
        <transition name="fade" @click.stop>
          <div v-show="!isCollapsed" class="config-content">
            <el-form :model="qualitySampling" label-width="100px" :rules="data.formRules" ref="baseFormRef">
              <el-row :gutter="2">
                <el-col :span="3" style="min-width: 200px">
                  <el-form-item label="项目级别" prop="projectLevel">
                    <el-select v-model="qualitySampling.projectLevel" placeholder="请选择" :disabled="taskNo">
                      <el-option
                              v-for="dict in quality_sampling_projectlevel"
                              :key="dict.value"
                              :label="dict.label"
                              :value="dict.value"
                      />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="4" style="min-width: 260px">
                  <el-form-item label="项目分类" prop="projectCategory">
                    <el-select v-model="qualitySampling.projectCategory" placeholder="请选择" :disabled="taskNo">
                      <el-option
                              v-for="dict in quality_sampling_projectcategory"
                              :key="dict.value"
                              :label="dict.label"
                              :value="dict.value"
                      />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="4" style="min-width: 260px">
                  <el-form-item label="抽检项目名称" prop="samplingProjectName"  class="nowrap-label" label-width="120px">
                    <el-select v-model="qualitySampling.samplingProjectName" placeholder="请选择" :disabled="taskNo">
                      <el-option
                              v-for="dict in quality_sampling_projectname"
                              :key="dict.value"
                              :label="dict.label"
                              :value="dict.value"
                      />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="4" style="min-width: 260px">
                  <el-form-item label="子项目名称" prop="subprojectName">
                    <el-input v-model="qualitySampling.subprojectName" placeholder="请输入" :disabled="taskNo" />
                  </el-form-item>
                </el-col>
                <el-col :span="4" style="min-width: 260px">
                  <el-form-item label="业务板块" prop="businessSegment">
                    <el-select v-model="qualitySampling.businessSegment" placeholder="请选择" :disabled="taskNo">
                      <el-option
                              v-for="dict in quality_sampling_businessegment"
                              :key="dict.value"
                              :label="dict.label"
                              :value="dict.value"
                      />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="4" style="min-width: 260px">
                  <el-form-item label="抽检频率" prop="samplingFrequency">
                    <el-select v-model="qualitySampling.samplingFrequency" placeholder="请选择" :disabled="taskNo">
                      <el-option
                              v-for="dict in quality_sampling_frequency"
                              :key="dict.value"
                              :label="dict.label"
                              :value="dict.value"
                      />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>
            </el-form>
          </div>
        </transition>
      </div>
    </div>

    <!-- 抽检样本量模块 -->
    <div class="project-config">
      <div class="config-wrapper" @click="toggleSampleCollapse">
        <div class="config-header">
          <span class="header-title">
            <span class="folder-icon">💻</span>
            <!-- 计算机图标 -->
            抽检样本量
            <span class="collapse-icon">
              <i v-if="!isSampleCollapsed" class="el-icon-arrow-down"></i>
              <i v-else class="el-icon-arrow-up"></i>
            </span>
          </span>
        </div>
        <transition name="fade" @click.stop>
          <div v-show="!isSampleCollapsed" class="config-content">
            <div>
              <el-button type="primary" plain @click="importTemplate" v-if="!taskNo">
                <el-icon><Download /></el-icon>
                下载模板
              </el-button>
              <el-upload
                      ref="uploadRef"
                      :limit="1"
                      accept=".xlsx, .xls"
                      :headers="upload.headers"
                      :action="upload.url + '?updateSupport=' + upload.updateSupport"
                      :disabled="upload.isUploading || taskNo"
                      :on-progress="handleFileUploadProgress"
                      :on-success="handleFileSuccess"
                      :on-change="handleFileChange"
                      :auto-upload="true"
                      drag
                      style="margin-top: 10px"
                      v-if="!taskNo"
              >
                <el-icon class="el-icon--upload">
                  <upload-filled />
                </el-icon>
                <div class="el-upload__text">拖拽EXCEL文件到此处，或<em>点击选择文件上传</em></div>
              </el-upload>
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
                  <vxe-form-item title="抽检人员ID" field="userCode" :span="6" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input
                              v-model="data.userCode"
                              placeholder="请输入"
                              clearable
                              @keyup.enter="handleQuery"
                      />
                    </template>
                  </vxe-form-item>
                  <vxe-form-item title="抽检人员姓名" field="userName" :span="6" :item-render="{}">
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
                          title="业务单号"
                          field="documentNumber"
                          :span="6"
                          :item-render="{}"
                  >
                    <template #default="{ data }">
                      <vxe-input
                              v-model="data.documentNumber"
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
                  <vxe-form-item
                          title="流程类型"
                          field="businessTypeDesc"
                          :span="6"
                          :item-render="{}"
                  >
                    <template #default="{ data }">
                      <vxe-input
                              v-model="data.businessTypeDesc"
                              placeholder="请输入"
                              clearable
                              @keyup.enter="handleQuery"
                      />
                    </template>
                  </vxe-form-item>
                  <vxe-form-item title="费用小类" field="costTypeDesc" :span="6" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input
                              v-model="data.costTypeDesc"
                              placeholder="请输入"
                              clearable
                              @keyup.enter="handleQuery"
                      />
                    </template>
                  </vxe-form-item>
                  <vxe-form-item title="单据金额" field="totalAmount" :span="6" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input
                              v-model="data.totalAmount"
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
                  <!--                  <template #buttons>-->
                  <!--                    <el-row :gutter="10" class="mb8">-->
                  <!--                      <el-col :span="1.5">-->
                  <!--                        <el-button type="primary" plain @click="selectAllCurrentCycle"-->
                  <!--                          >全选当前考核周期</el-button-->
                  <!--                        >-->
                  <!--                      </el-col>-->
                  <!--                    </el-row>-->
                  <!--                  </template>-->
                  <template #tools>
                    <!--刷新-->
                    <el-tooltip effect="dark" content="刷新" placement="top">
                      <vxe-button
                              class="tool-item"
                              circle
                              icon="vxe-icon-refresh"
                              @click="handleQuery()"
                      />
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
                      <vxe-button
                              class="tool-item"
                              circle
                              icon="vxe-icon-sort"
                              @click="onClickSort"
                      />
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
                            <el-button type="primary" size="small" @click="personalLayout"
                            >保存</el-button
                            >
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
                <!--                <div style="color: red; text-align: left; margin-bottom: 10px">-->
                <!--                  说明：同一考核周期需全部选中进行操作-->
                <!--                </div>-->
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
                        :data="qualitySamplingInfo"
                        :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
                        :column-config="{ resizable: true, isHover: true }"
                        :row-config="{ isCurrent: true }"
                        :scroll-y="{ enabled: true }"
                        @checkbox-change="checkboxChange"
                        @checkbox-all="selectAllCheckboxChange"
                        class="mytable-scrollbar"
                >
                  <!--                  <vxe-column-->
                  <!--                    type="checkbox"-->
                  <!--                    width="50"-->
                  <!--                    :fixed="fixedCheckboxColumn ? 'left' : ''"-->
                  <!--                  ></vxe-column>-->
                  <vxe-column
                          type="seq"
                          width="50"
                          :fixed="fixedSeqColumn ? 'left' : ''"
                  ></vxe-column>
                  <template v-for="(column, index) of columnList" :key="index">
                    <vxe-column
                            v-if="column.prop === 'ownerFlag'"
                            :field="column.prop"
                            :title="column.label"
                            :width="column.width"
                            :visible="column.visible"
                            align="center"
                            sortable
                            filterable="false"
                            :filters="null"
                            :filter-method="null"
                            :header-cell-class-name="() => 'hide-filter-icon'"
                    >
                      <template #default="{ row }">
                        <dict-tag :options="epmpending_billflag" :value="row.ownerFlag" />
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
                            :fixed="column.fixed"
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
                        @page-change="handlePageChange"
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
                <div style="color: red; text-align: center; margin-bottom: 10px">
                  校验规则数据范围是，状态为"未发布"、"已发布"
                </div>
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
                              row.isDisabled === 1 || row.isDisabled === '1'
                                ? 'red'
                                : 'transparent',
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
                        <input
                                v-for="(option, index) in column.filters"
                                :key="index"
                                v-model="option.data"
                                @input="$panel.changeOption($event, !!option.data, option)"
                                @keyup.enter="$panel.confirmFilter()"
                                @change="clearSelected"
                                placeholder="按回车确认筛选"
                        />
                      </template>
                    </vxe-column>
                  </template>
                </vxe-table>
              </el-tab-pane>
            </el-tabs>
          </div>
        </transition>
      </div>
    </div>

    <!-- 任务分配模块 -->
    <div class="project-config">
      <div class="config-wrapper" @click="toggleAssignmentCollapse">
        <div class="config-header">
          <span class="header-title">
            <span class="folder-icon">🧮</span>
            任务分配
            <span class="collapse-icon">
              <i v-if="!isAssignmentCollapsed" class="el-icon-arrow-down"></i>
              <i v-else class="el-icon-arrow-up"></i>
            </span>
          </span>
        </div>
        <transition name="fade" @click.stop>
          <div v-show="!isAssignmentCollapsed" class="config-content">
            <el-form :model="qualitySampling" label-width="140px" :rules="data.formRules" ref="assignmentFormRef">
              <!-- 任务重点检查项 - 单独占一行 -->
              <el-form-item label="任务重点检查项" prop="taskKeyCheckitem">
                <el-input
                        v-model="qualitySampling.taskKeyCheckitem"
                        placeholder="请输入"
                        type="textarea"
                        :rows="3"
                        :disabled="taskNo"
                />
              </el-form-item>

              <!-- 抽检完成截止时间 - 单独占一行 -->
              <el-form-item label="抽检完成截止时间" prop="samplingCompletionDeadline">
                <el-date-picker
                        v-model="qualitySampling.samplingCompletionDeadline"
                        type="date"
                        placeholder="选择日期"
                        value-format="YYYY-MM-DD"
                        format="YYYY-MM-DD"
                        :disabled="taskNo"
                />
              </el-form-item>

              <!-- 分配方式 - 单独占一行 -->
              <el-form-item label="分配方式">
                <el-radio-group v-model="qualitySampling.assignmentMethod" :disabled="taskNo">
                  <el-radio label="1">按导入表执行</el-radio>
                  <el-radio label="2">自由认领</el-radio>
                  <el-radio label="3">手动指定</el-radio>
                  <el-radio label="4">平均分配</el-radio>
                </el-radio-group>
              </el-form-item>

              <!-- 手动指定时的字段 -->
              <el-form-item v-if="qualitySampling.assignmentMethod === '3'" label="抽检人员">
                <el-select v-model="qualitySampling.inspector" placeholder="请选择">
                  <el-option
                          v-for="user in users"
                          :key="user.id"
                          :label="user.name"
                          :value="user.id"
                  />
                </el-select>
              </el-form-item>

              <el-form-item v-if="qualitySampling.assignmentMethod === '3'" label="分配岗位">
                <el-select v-model="qualitySampling.position" placeholder="请选择">
                  <el-option
                          v-for="pos in positions"
                          :key="pos.value"
                          :label="pos.label"
                          :value="pos.value"
                  />
                </el-select>
              </el-form-item>
            </el-form>
          </div>
        </transition>
      </div>
    </div>

    <!-- 底部按钮区域 -->
    <div class="table-bottom-button">
      <vxe-button
              status="warning"
              @click="saveDraft"
              v-if="!taskNo"
              v-hasPermi="['work:qualitySampling:saveDraft']"
      >保存草稿
      </vxe-button>
      <vxe-button
              status="primary"
              @click="publishTask"
              v-if="!taskNo"
              v-hasPermi="['work:qualitySampling:publishTask']"
      >
        发布任务
      </vxe-button>
      <vxe-button
              status="primary"
              @click="copyTask"
              v-if="taskNo"
              v-hasPermi="['work:qualitySampling:copyTask']"
      >
        复制任务
      </vxe-button>
      <vxe-button
              status="danger"
              @click="endTask"
              v-if="taskNo"
              v-hasPermi="['work:qualitySampling:endTask']"
      >
        终止任务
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

    <!-- 复制任务选择弹窗 -->
    <el-dialog
            title="复制任务 - 数据选择"
            v-model="copyTaskDialogVisible"
            width="700px"
            :close-on-click-modal="false"
            :show-close="false"
            class="copy-task-dialog"
    >
      <!-- 提示信息区域 -->
      <div class="dialog-tip">
        <el-icon class="tip-icon"><InfoFilled /></el-icon>
        <span class="tip-text">检测到您有已保存的草稿数据，请选择数据使用方式：</span>
      </div>

      <!-- 选项区域 -->
      <div class="option-container">
        <el-radio-group v-model="useCopiedValue" class="radio-group">
          <!-- 选项1：使用复制的任务值 -->
          <el-radio label="true" class="radio-item">
            <div class="radio-content">
              <div class="radio-title">使用复制的任务值</div>
              <div class="radio-desc">覆盖现有草稿，使用原任务的项目配置、分配方式等</div>
            </div>
          </el-radio>

          <!-- 选项2：使用现有草稿数据 -->
          <el-radio label="false" class="radio-item">
            <div class="radio-content">
              <div class="radio-title">使用现有草稿数据</div>
              <div class="radio-desc">保留您之前保存的草稿内容，不覆盖原有配置</div>
            </div>
          </el-radio>
        </el-radio-group>
      </div>

      <!-- 底部按钮区域 -->
      <template #footer>
        <div class="dialog-footer">
          <el-button
                  type="default"
                  @click="cancelCopyTaskSelect"
                  class="cancel-btn"
          >
            取消
          </el-button>
          <el-button
                  type="primary"
                  @click="handleCopyTaskSelect"
                  class="confirm-btn"
          >
            确认选择
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="QualitySampling">
import {
  listQualitySampling,
  getMyQuaSamDraft,
  saveQualitySamplingDraft,
  publishQualitySamplingTask, endQualitySamplingTask
} from '@/api/work/qualitySampling'
import VXETable from 'vxe-table'
import {
  getCurrentInstance,
  nextTick,
  onMounted,
  onBeforeUnmount,
  reactive,
  ref,
  toRefs,
  watch
} from 'vue'
import XEUtils from 'xe-utils'
import { getToken } from '@//utils/auth'
import {
  listPerformancecheckpoint,
  updatePerformancecheckpoint
} from '@//api/work/PerformanceCheckpoint'
import { getUploadFileByType, filedownload } from '@//api/work/uploadInfo'
import { getlayout, saveLayoutDept, saveLayoutPersonal } from '@//api/system/layout'
import { getDept, listDept } from '@//api/system/dept'
import draggable from 'vuedraggable'
import { listQualitySamplingInfo } from '@//api/work/qualitySamplingInfo'
import { getUserProfile } from '@//api/system/user'
import { useRoute,useRouter } from 'vue-router';
import { Download, Rank, UploadFilled, InfoFilled } from '@element-plus/icons-vue';
import { listQualitySamplingMdataCategory } from '@//api/work/qualitySamplingMdata'
import DictTag from '@//components/DictTag/index.vue'

const { proxy } = getCurrentInstance()
const tableRef = ref()
const toolbarRef = ref()
const route = useRoute()
const router = useRouter()
// 1. 声明表单引用（区分基础配置和任务分配两个表单）
const baseFormRef = ref(null) // 项目基础配置表单
const assignmentFormRef = ref(null) // 任务分配表单
// 主表数据
const qualitySampling = ref({
  projectLevel: null,
  projectCategory: null,
  samplingProjectName: null,
  subprojectName: null,
  businessSegment: null,
  samplingFrequency: null,
  taskKeyCheckitem: null,
  samplingCompletionDeadline: null,
  assignmentMethod: '1',
  inspector: null,
  position: null,
  taskNo: null
})

// 子表数据
const qualitySamplingInfo = ref([])
// 校验清单
const PerformancecheckpointList = ref([])
const checkLoading = ref(true)
const open = ref(false)
const loading = ref(true)
const showSearch = ref(false)
const total = ref(0)
const taskNo = ref(null)
const single = ref(true)
const multiple = ref(true)
const activeName = ref('dataPreview')
const globalLoading = ref(false)
// 显隐列相关配置
const showLayoutSet = ref(false)
const {
  quality_sampling_projectlevel,
  quality_sampling_businessegment,
  quality_sampling_frequency,
  epmpending_billflag
} = proxy.useDict(
        'quality_sampling_projectlevel',
        'quality_sampling_businessegment',
        'quality_sampling_frequency',
        'epmpending_billflag'
)
const quality_sampling_projectcategory = ref([])
const  quality_sampling_projectname = ref([])
// 存储项目分类主数据
const projectCategoryData = ref([]);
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
  url: `${import.meta.env.VITE_APP_BASE_API}/work/qualitySamplingInfo/importData`
})
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    taskNo: null,
    samplingTaskNo: null,
    userCode: null,
    userName: null,
    documentNumber: null,
    documentType: null,
    businessTypeDesc: null,
    costTypeDesc: null,
    totalAmount: null,
    ownerFlag: null,
    documentRisk: null,
    focArrTime: null,
    approveTime: null,
    taskCompletionDate: null,
    businessDocumentStatus: null,
    billFlag: null,
    isDefectFound: null,
    isDefectComfirmed: null,
    isSamplerDefect: null,
    version: null,
    isDeleted: null
  },
  queryParamsCheckpoint: {
    pageNum: 1,
    pageSize: 10000,
    pageCode: 'samplingTaskRelease'
  },
  formRules: {
    projectLevel: [{ required: true, message: '请选择项目级别', trigger: 'change' }],
    projectCategory: [{ required: true, message: '请选择项目分类', trigger: 'change' }],
    samplingProjectName: [{ required: true, message: '请选择抽检项目名称', trigger: 'change' }],
    subprojectName: [{ required: true, message: '请输入子项目名称', trigger: 'blur' }],
    businessSegment: [{ required: true, message: '请选择业务板块', trigger: 'change' }],
    samplingFrequency: [{ required: true, message: '请选择抽检频率', trigger: 'change' }],
    taskKeyCheckitem: [{ required: true, message: '请输入任务重点检查项', trigger: 'blur' }],
    samplingCompletionDeadline: [{ required: true, message: '请选择抽检完成截止时间', trigger: 'change' }]
  }
})
const { queryParams, form, queryParamsCheckpoint } = toRefs(data)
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
// 列信息
const columnList = ref([
  {
    label: '抽检人员ID',
    prop: 'userCode',
    width: '200',
    visible: true,
    fixed: ''
  },
  {
    label: '抽检人员姓名',
    prop: 'userName',
    width: '200',
    visible: true,
    fixed: ''
  },
  {
    label: '业务单号',
    prop: 'documentNumber',
    width: '200',
    visible: true,
    fixed: ''
  },
  {
    label: '单据类型',
    prop: 'documentType',
    width: '250',
    visible: true,
    fixed: ''
  },
  {
    label: '流程类型',
    prop: 'businessTypeDesc',
    width: '250',
    visible: true,
    fixed: ''
  },
  {
    label: '费用小类',
    prop: 'costTypeDesc',
    width: '200',
    visible: true,
    fixed: ''
  },
  {
    label: '单据金额',
    prop: 'totalAmount',
    width: '200',
    visible: true,
    fixed: ''
  },
  {
    label: '单据状态',
    prop: 'ownerFlag',
    width: '200',
    visible: true,
    fixed: ''
  },
  {
    label: '任务创建日期',
    prop: 'focArrTime',
    width: '200',
    visible: true,
    fixed: ''
  }
])
// 初始化页面布局
function initLayout() {
  getlayout('work_samplingTaskRelese').then((res) => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), 'work_samplingTaskRelese')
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
              'work_samplingTaskRelese',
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

// 存储复制的任务数据（非唯一字段）
const copiedQualitySampling = ref({});
// 弹窗相关配置（Element Plus 弹窗）
const copyTaskDialogVisible = ref(false);
// 标记是否使用复制的任务值（用于弹窗选择）
const useCopiedValue = ref('false');

// 复制任务专用 - 获取草稿列表（无taskNo）
function CopyQuaSamListDraft() {
  loading.value = true;
  resetSingleMultiple();

  // 先获取用户信息，确保查询参数正确
  getUserProfile().then((resp) => {
    queryParams.value.createBy = resp.data.userName;
    queryParams.value.billFlag = '0'; // 草稿状态
    queryParams.value.taskNo = null; // 清空taskNo，只查当前用户的草稿

    listQualitySamplingInfo(queryParams.value).then((res) => {
      if (res.rows) {
        qualitySamplingInfo.value = res.rows;
        total.value = res.total;
      }

      // 核心逻辑：检查是否有主表草稿数据
      getMyQuaSamDraft().then((response) => {
        loading.value = false;

        // 情况1：无现有草稿 → 直接使用复制的字段值
        if (!response.data || Object.keys(response.data).length === 0) {
          Object.assign(qualitySampling.value, copiedQualitySampling.value);
          VXETable.modal.message({
            content: '已复制任务信息，无现有草稿，直接使用复制值',
            status: 'success'
          });
        }
        // 情况2：有现有草稿 → 弹出选择弹窗
        else {
          copyTaskDialogVisible.value = true; // 打开弹窗
        }
      });
    }).catch((error) => {
      loading.value = false;
      console.error('获取子表草稿失败:', error);
    });
  }).catch((error) => {
    loading.value = false;
    console.error('获取用户信息失败:', error);
  });
}

// 复制任务核心方法
function copyTask() {
  // 1. 保存原任务的非唯一字段（排除taskNo等唯一标识）
  copiedQualitySampling.value = {
    projectLevel: qualitySampling.value.projectLevel,
    projectCategory: qualitySampling.value.projectCategory,
    samplingProjectName: qualitySampling.value.samplingProjectName,
    subprojectName: qualitySampling.value.subprojectName,
    businessSegment: qualitySampling.value.businessSegment,
    samplingFrequency: qualitySampling.value.samplingFrequency,
    taskKeyCheckitem: qualitySampling.value.taskKeyCheckitem,
    samplingCompletionDeadline: qualitySampling.value.samplingCompletionDeadline,
    assignmentMethod: qualitySampling.value.assignmentMethod,
    inspector: qualitySampling.value.inspector,
    position: qualitySampling.value.position
  };

  // 2. 清空taskNo（核心：重置为新建状态）和对应主表字段
  taskNo.value = null;
  // 清空主表数据（重置为初始空状态）
  qualitySampling.value = {
    projectLevel: null,
    projectCategory: null,
    samplingProjectName: null,
    subprojectName: null,
    businessSegment: null,
    samplingFrequency: null,
    taskKeyCheckitem: null,
    samplingCompletionDeadline: null,
    assignmentMethod: null,
    inspector: null,
    position: null,
    taskNo: null
  };
  // 清空子表数据
  qualitySamplingInfo.value = [];
  // 清空总数
  total.value = 0;

  // 3. 调用复制专用的草稿获取方法
  CopyQuaSamListDraft();
}

// 处理弹窗选择（使用复制值/现有草稿）
function handleCopyTaskSelect() {
  copyTaskDialogVisible.value = false;

  if (useCopiedValue.value === 'true') {
    // 选择使用复制的任务值：清空唯一字段，仅赋值业务字段
    const copyData = { ...copiedQualitySampling.value };
    // 强制清空唯一字段，避免携带原任务的taskNo/id
    copyData.taskNo = null;
    copyData.id = null; // 如果有id字段也需要清空
    Object.assign(qualitySampling.value, copyData);

    // 同步清空taskNo变量（确保页面状态一致）
    taskNo.value = null;

    VXETable.modal.message({
      content: '已使用复制的任务信息',
      status: 'success'
    });
  } else {
    // 选择使用现有草稿：完整保留草稿数据（包括taskNo等唯一字段）
    getMyQuaSamDraft().then((response) => {
      if (response.data) {
        // 完整赋值草稿数据，不修改任何字段（包括taskNo/id）
        qualitySampling.value = { ...response.data };
        // 同步更新taskNo变量为null
        taskNo.value = null;

        VXETable.modal.message({
          content: '已使用现有草稿数据',
          status: 'success'
        });
      }
    });
  }
}

// 关闭弹窗（取消操作）
function cancelCopyTaskSelect() {
  copyTaskDialogVisible.value = false;
  // 恢复原taskNo，回到原任务页面
  taskNo.value = route.query.taskNo;
  getTaskDetailByTaskNo(taskNo.value);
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
    // eslint-disable-next-line no-param-reassign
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

// 控制折叠状态
const isCollapsed = ref(false)
const isAssignmentCollapsed = ref(false)
const isSampleCollapsed = ref(false)

// 切换折叠状态
function toggleCollapse() {
  isCollapsed.value = !isCollapsed.value
  // 确保动画完成后再进行其他操作
  setTimeout(() => {
    // 可以在这里添加其他逻辑
  }, 300)
}

// 切换任务分配模块折叠状态
function toggleAssignmentCollapse() {
  isAssignmentCollapsed.value = !isAssignmentCollapsed.value
}

function toggleSampleCollapse() {
  isSampleCollapsed.value = !isSampleCollapsed.value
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

function handlePageChange() {
  if (taskNo.value) {
    getTaskDetailByTaskNo(taskNo.value);
  } else {
    getQuaSamListDraft();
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
  listQualitySamplingInfo(allQueryParams)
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

// 查询列表
function getQuaSamListDraft() {
  loading.value = true
  // 重刷一遍single和mult
  resetSingleMultiple()
  getMyQuaSamDraft().then((response) => {
    // 获取用户信息
    getUserProfile().then((resp) => {
      queryParams.value.createBy = resp.data.userName
      queryParams.value.billFlag = '0'
      listQualitySamplingInfo(queryParams.value).then((res) => {
        if (res.rows) {
          qualitySamplingInfo.value = res.rows
          total.value = res.total
        }
      })
    })
    if (response.data) {
      qualitySampling.value = response.data
    }
    loading.value = false
  })
}

// 根据路由传过来的 taskNo 获取任务详情
function getTaskDetailByTaskNo(taskNo) {
  loading.value = true
  // 重刷一遍single和multiple
  resetSingleMultiple()
  listQualitySampling({ taskNo: taskNo, isDeleted: 0}).then(response => {
    queryParams.value.taskNo  = taskNo
    listQualitySamplingInfo(queryParams.value).then((res) => {
      if (res.rows) {
        qualitySamplingInfo.value = res.rows
        total.value = res.total
      }
    })
    if (response.rows) {
      qualitySampling.value = response.rows[0];
    }
    loading.value = false
  }).catch(error => {
    console.error('获取任务详情失败:', error);
  });
}

// 获取校验列表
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

// 获取抽检项目名称主数据
async function getmdataList() {
  try {
    const response = await listQualitySamplingMdataCategory(); // 调用接口
    const data = response.data;

    // 处理项目分类数据
    quality_sampling_projectcategory.value = data.map(item => ({
      value: item.project_category,
      label: item.project_category
    }));

    // 将数据存储到全局变量中
    projectCategoryData.value = data;

    // 默认初始化抽检项目名称为空数组
    quality_sampling_projectname.value = [];
  } catch (error) {
    console.error('获取项目分类主数据失败:', error);
  }
}

// 搜索按钮操作
function handleQuery() {
  queryParams.value.pageNum = 1
  if (taskNo.value){
    // 主任经理打开页面
    getTaskDetailByTaskNo(taskNo.value)
  } else {
    // 主子表获取数据(导入页面功能)
    getQuaSamListDraft()
  }
}

// 导出按钮操作
function handleExport() {
  proxy.download(
          'work/qualitySamplingInfo/export',
          {
            ...queryParams.value
          },
          `质量抽检_${new Date().getTime()}.xlsx`
  )
}

// 保存草稿方法
function saveDraft() {
  // 1.更新校验列表
  updatePerCheckpointList()

  // 2.直接传递主表数据，不需要子表数据
  const draftData = qualitySampling.value

  console.log('保存草稿的数据', draftData)

  // 显示加载状态
  loading.value = true
  globalLoading.value = true

  saveQualitySamplingDraft(draftData)
          .then((response) => {
            VXETable.modal.message({
              content: '草稿保存成功',
              status: 'success'
            })

            // 如果需要，可以更新本地的 qualitySampling 数据
            if (response.data) {
              qualitySampling.value = response.data
            }
          })
          .catch((error) => {
            VXETable.modal.confirm({
              content: `保存草稿失败: ${error}`,
              status: 'error'
            })
          })
          .finally(() => {
            // 关闭加载状态
            loading.value = false
            globalLoading.value = false
          })
}

/** 按当前查询条件拉取子表全部行（表格为分页展示，避免发布/终止只提交当前页） */
async function fetchAllQualitySamplingDetailRows() {
  const allQueryParams = {
    ...queryParams.value,
    pageNum: 1,
    pageSize: total.value > 0 ? Number(total.value) : 10000
  }
  const res = await listQualitySamplingInfo(allQueryParams)
  return Array.isArray(res?.rows) ? res.rows : []
}

// 发布任务方法
const publishTask = async () => {
  try {
    // 1. 校验项目基础配置表单
    const baseValid = await new Promise((resolve) => {
      baseFormRef.value.validate((isValid) => resolve(isValid))
    })
    if (!baseValid) {
      await VXETable.modal.confirm({
        content: '请填写完整的项目基础配置信息，并检查必填项！',
        status: 'error'
      })
      return
    }

    // 2. 校验任务分配表单
    const assignmentValid = await new Promise((resolve) => {
      assignmentFormRef.value.validate((isValid) => resolve(isValid))
    })
    if (!assignmentValid) {
      await VXETable.modal.confirm({
        content: '请填写完整的任务分配信息，并检查必填项！',
        status: 'error'
      })
      return
    }

    // 3. 校验子表数据是否为空
    if (!qualitySamplingInfo.value || qualitySamplingInfo.value.length === 0) {
      await VXETable.modal.confirm({
        content: '请先导入或填写抽检样本量数据，抽检样本量不能为空！',
        status: 'warning'
      })
      return
    }

    // 4. 更新校验列表
    updatePerCheckpointList() // 加 await 确保更新完成

    // 5. 拉取子表全量（与列表 total 一致，避免只提交当前分页）
    loading.value = true
    globalLoading.value = true
    const detailAll = await fetchAllQualitySamplingDetailRows()
    if (!detailAll.length) {
      loading.value = false
      globalLoading.value = false
      await VXETable.modal.confirm({
        content: '未获取到抽检样本量数据，请刷新后重试！',
        status: 'warning'
      })
      return
    }

    // 6. 组装主表和子表数据
    const taskData = {
      main: qualitySampling.value,
      detail: detailAll
    }

    console.log('发布任务的数据', taskData)

    // 7. 调用后端接口（加载态已在步骤 5 开启）
    const response = await publishQualitySamplingTask(taskData)
    await VXETable.modal.message({
      content: '任务发布成功',
      status: 'success'
    })

    // 8. 刷新列表
    getQuaSamListDraft()
  } catch (error) {
    // 统一捕获所有异常
    await VXETable.modal.confirm({
      content: `任务发布失败：${error.message || error}`,
      status: 'error'
    })
  } finally {
    // 确保加载状态一定会关闭
    loading.value = false
    globalLoading.value = false
  }
}

// 终止任务方法
function endTask() {
  loading.value = true
  globalLoading.value = true

  fetchAllQualitySamplingDetailRows()
    .then((detailAll) =>
      endQualitySamplingTask({
        main: qualitySampling.value,
        detail: detailAll
      })
    )
    .then((response) => {
      VXETable.modal.message({
        content: '任务终止成功',
        status: 'success'
      })

      // 终止成功后跳转回上级页面
      router.go(-1)
    })
    .catch((error) => {
      VXETable.modal.confirm({
        content: `任务终止失败: ${error}`,
        status: 'error'
      })
    })
    .finally(() => {
      loading.value = false
      globalLoading.value = false
    })
}

// 下载模板操作
const type = ref('质量抽检')
const urlUP = ref()
function getFiles() {
  getUploadFileByType(type.value)
          .then((response) => {
            // eslint-disable-next-line no-plusplus
            for (let i = 0; i < response.data.length; i++) {
              urlUP.value = JSON.parse(response.data[i].url)
            }
          })
          .catch((error) => {
            throw error
          })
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

// 刷新抽检样本量列表
function refreshQualitySamplingInfo() {
  listQualitySamplingInfo(queryParams.value).then((res) => {
    if (res.rows) {
      qualitySamplingInfo.value = res.rows
      total.value = res.total
    }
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
  refreshQualitySamplingInfo()
  // if (taskNo.value){
  //   // 主任经理打开页面
  //   getTaskDetailByTaskNo(taskNo.value)
  // } else {
  //   // 主子表获取数据(导入页面功能)
  //   getQuaSamListDraft()
  // }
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

// 监听 projectCategory 变化
watch(
        () => qualitySampling.value.projectCategory,
        (newVal) => {
          if (newVal) {
            // 根据选中的项目分类，过滤出对应的抽检项目名称
            const selectedCategory = projectCategoryData.value.find(
                    item => item.project_category === newVal
            );
            if (selectedCategory) {
              quality_sampling_projectname.value = selectedCategory.sampling_projects.map(project => ({
                value: project.sampling_project_name,
                label: project.sampling_project_name
              }));
            }
          } else {
            // 如果未选择分类，则清空抽检项目名称选项
            quality_sampling_projectname.value = [];
          }
          // 清空已选的抽检项目名称
          qualitySampling.value.samplingProjectName = null;
        }
);

onMounted(() => {
  if (route.query.taskNo){
    taskNo.value = route.query.taskNo
    // 主任经理打开页面
    getTaskDetailByTaskNo(taskNo.value)
  } else {
    // 主子表获取数据(导入页面功能)
    getQuaSamListDraft()
  }
  // 初始化自定义布局
  initLayout()
  // 获取文件
  getFiles()
  // 本地固定列存储
  loadFixedColumnSettings()
  // 获取规则校验数据
  getCheckList()
  // 获取项目名称主数据
  getmdataList()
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
.style-bar {
  background-color: #f5f7fa;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 12px 20px;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
}

.title {
  color: #22a5f8;
  font-weight: bold;
}

.task-no {
  color: #909399;
}
.project-config {
  background-color: #fff;
  border: none; /* 移除外边框 */
  border-radius: 4px;
  margin-bottom: 20px;
  padding: 15px;
  position: relative;
}

.config-wrapper {
  position: relative;
  padding-left: 20px;
  margin-left: 10px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.config-wrapper::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  width: 4px;
  height: 100%;
  background-color: #22a5f8;
  z-index: 1;
  transition:
          height 0.3s ease,
          transform 0.3s ease;
}

.config-header {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
  position: relative;
}

.header-title {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  padding-left: 10px;
  position: relative;
  display: flex;
  align-items: center;
}

.folder-icon {
  margin-right: 8px;
  font-size: 14px;
  color: #303133;
}

.collapse-icon {
  margin-left: 8px;
  font-size: 12px;
  color: #909399;
  transition: transform 0.3s ease;
}

.config-content {
  padding: 0;
  overflow: hidden;
  transition: max-height 0.3s ease;
  margin-bottom: 20px;
}

.el-form-item {
  margin-bottom: 20px;
}

.el-form-item__label {
  text-align: left !important;
  padding-left: 5px !important;
  font-weight: normal;
  color: #909399;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter,
.fade-leave-to {
  opacity: 0;
}

.slide-enter-active,
.slide-leave-active {
  transition: all 0.3s ease;
}

.slide-enter,
.slide-leave-to {
  max-height: 0;
  opacity: 0;
  overflow: hidden;
}

.slide-enter-to,
.slide-leave {
  max-height: 500px; /* 设置最大高度 */
  opacity: 1;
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

.table-bottom-button {
  position: fixed;
  bottom: 20px;
  right: 20px;
  z-index: 999; /* 确保按钮始终在其他元素之上 */
  display: flex;
  gap: 12px;
}
/* 复制任务弹窗美化 - 最终版：左对齐 + 整齐 */
.copy-task-dialog {
  :deep(.el-dialog__header) {
    padding: 16px 20px;
    border-bottom: 1px solid #e8e8e8;
    .el-dialog__title {
      font-size: 16px;
      font-weight: 600;
      color: #252a35;
    }
  }

  :deep(.el-dialog__body) {
    padding: 20px;
  }

  /* 提示条 */
  .dialog-tip {
    display: flex;
    align-items: center;
    padding: 12px 16px;
    background: #f5f8ff;
    border-radius: 8px;
    margin-bottom: 24px;

    .tip-icon {
      color: #409eff;
      margin-right: 8px;
      font-size: 16px;
    }
    .tip-text {
      font-size: 14px;
      color: #515a6e;
    }
  }

  /* 选项样式 - 核心对齐修复 */
  .option-container {
    :deep(.radio-group) {
      display: flex;
      flex-direction: column;
      gap: 60px;
    }

    /* 强制所有内容左对齐 */
    :deep(.el-radio.radio-item) {
      display: flex !important;
      justify-content: flex-start !important;
      align-items: flex-start !important;
      text-align: left !important;
      width: 100%;
      padding: 14px 16px;
      border: 1px solid #e5e6eb;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.2s ease;
      margin: 0;

      &:hover {
        border-color: #409eff;
        background: #fafbfc;
      }
      &.is-checked {
        border-color: #409eff;
        background: #edf4ff;
      }

      /* 单选框圆点 左对齐 */
      :deep(.el-radio__input) {
        margin-top: 2px;
        margin-right: 10px;
      }

      /* 文字区域 左对齐 */
      .radio-content {
        flex: 1;
        text-align: left;
        margin-bottom: -10px;

        .radio-title {
          font-size: 15px;
          font-weight: 500;
          color: #252a35;
          margin-top: -10px;
          margin-bottom: 10px;
          text-align: left;
        }
        .radio-desc {
          font-size: 13px;
          color: #7c7c7c;
          line-height: 1.4;
          text-align: left;
        }
      }
    }
  }

  /* 底部按钮 */
  .dialog-footer {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    padding: 16px 20px;
    border-top: 1px solid #e8e8e8;

    .cancel-btn, .confirm-btn {
      border-radius: 6px;
      padding: 6px 20px;
    }
  }
}
/* 防止表单标签换行 */
.nowrap-label {
  :deep(.el-form-item__label) {
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }
}
</style>
