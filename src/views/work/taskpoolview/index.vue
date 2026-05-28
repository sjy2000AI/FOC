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
      <vxe-form-item title="优先级" field="documentLevel" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-select
                  v-model="data.documentLevel"
                  placeholder="请选择"
                  clearable
                  @keyup.enter="handleQuery"
          >
            <vxe-option label="1星" :value="1" />
            <vxe-option label="2星" :value="2" />
            <vxe-option label="3星" :value="3" />
            <vxe-option label="4星" :value="4" />
            <vxe-option label="5星" :value="5" />
          </vxe-select>
        </template>
      </vxe-form-item>
      <vxe-form-item title="单据号" field="documentNumber" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.documentNumber"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="推送次数" field="pushTimes" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.pushTimes"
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
      <vxe-form-item title="提单人" field="submitterDesc" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.submitterDesc"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="提单时间" field="applyDate" :span="12" :item-render="{}">
        <template #default="{ data }">
          <el-date-picker
            v-model="data.applyDateRange"
            type="datetimerange"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            date-format="YYYY-MM-DD"
            time-format="HH:mm:ss"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="一审处理人" field="firstOwner" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.firstOwner"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="二审处理人" field="secondOwner" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.secondOwner"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="退单处理人" field="refuseOwner" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.refuseOwner"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="到达任务池时间" field="taskDate" :span="12" :item-render="{}">
        <template #default="{ data }">
          <el-date-picker
                  v-model="data.taskDateRange"
                  type="datetimerange"
                  start-placeholder="开始时间"
                  end-placeholder="结束时间"
                  format="YYYY-MM-DD HH:mm:ss"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  date-format="YYYY-MM-DD"
                  time-format="HH:mm:ss"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="节点状态" field="billFlag" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-select
                  v-model="data.billFlag"
                  placeholder="请选择"
                  clearable
                  filterable
                  @keyup.enter="handleQuery"
          >
            <vxe-option
                    v-for="(option, index) in billFlagOptions"
                    :key="index"
                    :label="option.label"
                    :value="option.value"
            />
          </vxe-select>
        </template>
      </vxe-form-item>
      <vxe-form-item :span="16" align="right">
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
            <el-button color="#7B68EE" plain icon="Comment" :disabled="single" @click="onOpenDetail"
              >详情</el-button
            >
          </el-col>
          <el-col :span="1.5">
            <el-button
              type="success"
              plain
              icon="Promotion"
              :disabled="multiple"
              @click="handleDispatch"
              v-hasPermi="['work:epmpending:dispatch']"
              >派单</el-button
            >
          </el-col>
          <el-col :span="1.5">
            <el-button
              type="warning"
              plain
              icon="Share"
              :disabled="multiple"
              @click="onClickTrans"
              v-hasPermi="['work:epmpending:tradispatch']"
              >转单</el-button
            >
          </el-col>
          <el-col :span="1.5">
            <el-button
                    type="danger"
                    plain
                    icon="Setting"
                    :disabled="multiple"
                    @click="onDoSplit"
                    v-hasPermi="['work:epmpending:hawb']"
            >分单</el-button
            >
          </el-col>
          <el-col :span="1.5">
            <el-button
                    type="info"
                    plain
                    icon="Phone"
                    :disabled="single"
                    @click="onDoConfirmAuditSingle"
                    v-hasPermi="['work:epmpending:notify']"
            >单个通知</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-dropdown>
              <el-button type="primary" text
              >更多按钮<el-icon class="el-icon--right"><arrow-down /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item>
                    <el-button
                            type="primary"
                            icon="Phone"
                            @click="onDoConfirmAudit"
                            text
                            v-hasPermi="['work:epmpending:batchnotify']"
                    >批量通知</el-button
                    >
                  </el-dropdown-item>
                  <el-dropdown-item>
                    <el-button
                            type="success"
                            icon="Select"
                            @click="onDoCommitEpmJob"
                            text
                            v-hasPermi="['work:epmpending:epmnotify']"
                    >批量推送EPM</el-button
                    >
                  </el-dropdown-item>
                  <el-dropdown-item>
                    <el-button
                            type="warning"
                            icon="EditPen"
                            :disabled="single"
                            @click="onConfigFlag"
                            v-hasPermi="['work:epmpending:configBillFlag']"
                            text
                    >处理单据状态</el-button
                    >
                  </el-dropdown-item>
                  <el-dropdown-item>
                    <el-button
                            type="danger"
                            icon="Warning"
                            :disabled="single"
                            @click="documentToManual"
                            text
                            v-hasPermi="['work:epmpending:tranToLabor']"
                    >异常单据转人工</el-button
                    >
                  </el-dropdown-item>
                  <el-dropdown-item>
                    <el-button
                            type="info"
                            icon="Connection"
                            @click="onClockRepush"
                            text
                            v-hasPermi="['work:epmpending:suppleResult']"
                    >补推审批结果</el-button
                    >
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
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
            v-hasPermi="['work:taskpoolview:import']"
          />
        </el-tooltip>
        <!--导出-->
        <el-tooltip effect="dark" :content="'导出'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-download"
            @click="handleExport"
            v-hasPermi="['work:taskpoolview:export']"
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
      :data="taskpoolviewList"
      :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
      :column-config="{ resizable: true, isHover: true }"
      :row-config="{ isCurrent: true }"
      :scroll-y="{ enabled: true }"
      @checkbox-change="checkboxChange"
      @checkbox-all="selectAllCheckboxChange"
      class="mytable-scrollbar"
      style="z-index: 0"
    >
      <vxe-column type="checkbox" width="50"></vxe-column>
      <vxe-column type="seq" width="50"></vxe-column>
      <template v-for="(column, index) of columnList" :key="index">
        <vxe-column
          v-if="column.prop === 'documentLevel'"
          :field="column.prop"
          :title="column.label"
          :width="column.width"
          :visible="column.visible"
          :filters="filterOptions"
          :filter-method="filterMethod"
          :filter-reset-method="clearSelected"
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
          <template #default="{ row }">
            <el-rate v-model="row.documentLevel" disabled :max="5" />
          </template>
        </vxe-column>
        <vxe-column
          v-else-if="column.prop === 'documentNumber'"
          :field="column.prop"
          :title="column.label"
          :width="column.width"
          :visible="column.visible"
          :filters="filterOptions"
          :filter-method="filterMethod"
          :filter-reset-method="clearSelected"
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
          <template #default="{ row }">
            <el-link
              type="primary"
              :href="`/work/checkpoint-turnover/index/${row.pushTimes}/${row.documentNumber}/${row.isCvm1}/${row.isCvm2}/1`"
              target="_blank"
            >
              {{ row.documentNumber }}
            </el-link>
          </template>
        </vxe-column>
        <vxe-column
                v-else-if="column.prop === 'documentSpilitId'"
                :field="column.prop"
                :title="column.label"
                :width="column.width"
                :visible="column.visible"
                :filters="filterOptions"
                :filter-method="filterMethod"
                :filter-reset-method="clearSelected"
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
          <template #default="{ row }">
            <el-button
                    type="primary"
                    icon="Search"
                    text
                    size="small"
                    @click="getDocumentSplit(row.documentSpilitId, row.documentRuleEngine)"
            >分单规则</el-button>
          </template>
        </vxe-column>
        <vxe-column
                v-else-if="column.prop === 'billFlag'"
                :field="column.prop"
                :title="column.label"
                :width="column.width"
                :visible="column.visible"
                :filters="filterOptions"
                :filter-method="filterMethod"
                :filter-reset-method="clearSelected"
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
          <template #default="{ row }">
            <el-tag v-if="row.billFlag === '0'" type="warning">0:通知审核失败</el-tag>
            <el-tag v-else-if="row.billFlag === '1'">1:已通知智能审核，待接收</el-tag>
            <el-tag v-else-if="row.billFlag === '2'">2:已接收审核结果，待分单</el-tag>
            <el-tag v-else-if="row.billFlag === '3'">3:已匹配分单规则</el-tag>
            <el-tag v-else-if="row.billFlag === '4'">4:已被认领至待办</el-tag>
            <el-tag v-else-if="row.billFlag === '8'">8:foc流转结束，待推送EPM</el-tag>
            <el-tag v-else-if="row.billFlag === '9'">9:审批结果已推送EPM</el-tag>
            <el-tag v-else type="error">单据状态异常</el-tag>
          </template>
        </vxe-column>
        <vxe-column
                v-else-if="column.prop === 'ownerName'"
                :field="column.prop"
                :title="column.label"
                :width="column.width"
                :visible="column.visible"
                :filters="filterOptions"
                :filter-method="filterMethod"
                :filter-reset-method="clearSelected"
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
          <template #default="{ row }">
            <el-tag
                    type="info"
                    v-if="row.billFlag === '1' || row.billFlag === '2' || row.billFlag === '3'"
            >未认领</el-tag
            >
            <span v-if="row.billFlag === '4' || row.billFlag === '8'">{{ row.ownerName }}</span>
            <el-tag type="info" v-if="row.billFlag === '9'">流转完毕</el-tag>
          </template>
        </vxe-column>
        <vxe-column
                v-else-if="column.prop === 'currentNodeIdDesc'"
                :field="column.prop"
                :title="column.label"
                :width="column.width"
                :visible="column.visible"
                :filters="filterOptions"
                :filter-method="filterMethod"
                :filter-reset-method="clearSelected"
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
          <template #default="{ row }">
            <el-tag type="info">{{row.currentNodeIdDesc}}</el-tag>
          </template>
        </vxe-column>
        <vxe-column
          v-if="
            column.prop !== 'documentLevel' &&
            column.prop !== 'billFlag' &&
            column.prop !== 'documentNumber' &&
            column.prop !== 'ownerName' &&
            column.prop !== 'currentNodeIdDesc' &&
            column.prop !== 'documentSpilitId'
          "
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
          <vxe-form-item field="documentLevel" title="优先级" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.documentLevel" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="documentNumber" title="单据号" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.documentNumber" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="pushTimes" title="推送次数" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.pushTimes" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="documentTypeDesc" title="单据类型" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.documentTypeDesc" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="peocessTypeDesc" title="流程类型描述" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-textarea v-model="data.peocessTypeDesc" placeholder="请输入"></vxe-textarea>
            </template>
          </vxe-form-item>
          <vxe-form-item field="businessTypeDesc" title="业务类型描述" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-textarea v-model="data.businessTypeDesc" placeholder="请输入"></vxe-textarea>
            </template>
          </vxe-form-item>
          <vxe-form-item field="costTypeDesc" title="费用" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-textarea v-model="data.costTypeDesc" placeholder="请输入"></vxe-textarea>
            </template>
          </vxe-form-item>
          <vxe-form-item field="reason" title="事由" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-textarea v-model="data.reason" placeholder="请输入"></vxe-textarea>
            </template>
          </vxe-form-item>
          <vxe-form-item field="submitterDesc" title="提单人" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.submitterDesc" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="applyDate" title="提单时间" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.applyDate" placeholder="日期选择" type="date"></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item field="ownerId" title="认领者id" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.ownerId" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="currentNodeId" title="当前节点" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.currentNodeId" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="firstOwner" title="一审处理人" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.firstOwner" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="secondOwner" title="二审处理人" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.secondOwner" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="refuseOwner" title="退单处理人" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.refuseOwner" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="billFlag" title="节点状态" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.billFlag" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="documentSpilitId" title="分单规则" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.documentSpilitId" placeholder="请输入" />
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
      show-zoom
      resize
      esc-closable
      destroy-on-close
    >
      <el-descriptions :column="2" border>
        <template #title>
          <span class="drawer-title">详细信息</span>
        </template>
        <el-descriptions-item label="id">{{ form.id }}</el-descriptions-item>
        <el-descriptions-item label="优先级">{{ form.documentLevel }}</el-descriptions-item>
        <el-descriptions-item label="单据号">{{ form.documentNumber }}</el-descriptions-item>
        <el-descriptions-item label="推送次数">{{ form.pushTimes }}</el-descriptions-item>
        <el-descriptions-item label="单据类型">{{ form.documentTypeDesc }}</el-descriptions-item>
        <el-descriptions-item label="流程类型描述">{{ form.peocessTypeDesc }}</el-descriptions-item>
        <el-descriptions-item label="业务类型描述">{{
          form.businessTypeDesc
        }}</el-descriptions-item>
        <el-descriptions-item label="费用">{{ form.costTypeDesc }}</el-descriptions-item>
        <el-descriptions-item label="事由">{{ form.reason }}</el-descriptions-item>
        <el-descriptions-item label="提单人">{{ form.submitterDesc }}</el-descriptions-item>
        <el-descriptions-item label="提单时间">{{ form.applyDate }}</el-descriptions-item>
        <el-descriptions-item label="到达FOC时间">{{ form.createTime }}</el-descriptions-item>
        <el-descriptions-item label="到达任务池时间">{{ form.taskDate }}</el-descriptions-item>
        <el-descriptions-item label="认领者id">{{ form.ownerId }}</el-descriptions-item>
        <el-descriptions-item label="当前节点">{{ form.currentNodeIdDesc }}</el-descriptions-item>
        <el-descriptions-item label="一审处理人">{{ form.firstOwner }}</el-descriptions-item>
        <el-descriptions-item label="二审处理人">{{ form.secondOwner }}</el-descriptions-item>
        <el-descriptions-item label="退单处理人">{{ form.refuseOwner }}</el-descriptions-item>
        <el-descriptions-item label="节点状态">{{ form.billFlagDesc }}</el-descriptions-item>
        <el-descriptions-item label="分单规则">{{ form.documentSpilitId }}</el-descriptions-item>
        <el-descriptions-item label="是否删除【1是 0否】">{{
          form.isDeleted
        }}</el-descriptions-item>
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

    <!--分派单据-->
    <vxe-modal
      v-model="showDispatch"
      title="派单"
      width="700"
      min-width="700"
      resize
      show-zoom
      esc-closable
      destroy-on-close
    >
      <vxe-form
        :data="dispatchForm"
        title-align="right"
        label-width="200px"
        :rules="dispatchFormRules"
        :loading="dispatchLoading"
        @submit="submitDispatch"
      >
        <vxe-form-item field="userNameOwner" title="派给人员" :span="24">
          <template #default="{ data }">
            <vxe-select v-model="data.userNameOwner" placeholder="请选择" filterable transfer>
              <vxe-option
                v-for="(item, index) in userList"
                :key="index"
                :label="
                  item.nickName +
                  (item.myCompany ? '   ' + item.myCompany : '') +
                  (item.myTeam ? '   ' + item.myTeam : '') +
                  (item.userCode !== '-' ? '   ' + item.userCode : '')
                "
                :value="item.userCode"
              >
                <span style="width: 50px" class="text-ellipsis">{{ item.nickName }}</span>
                <span
                  style="margin-left: 10px; color: var(--el-text-color-secondary); width: 300px"
                  class="text-ellipsis"
                >
                  {{
                    (item.myCompany ? item.myCompany : '') + (item.myTeam ? '-' + item.myTeam : '')
                  }}</span
                >
                <span
                  style="margin-left: 10px; color: var(--el-text-color-secondary); min-width: 50px"
                  class="text-ellipsis"
                  >{{ item.userCode }}</span
                >
              </vxe-option>
            </vxe-select>
          </template>
        </vxe-form-item>
        <vxe-form-item title="是否加急" field="isUrgent" :span="24">
          <template #default="{ data }">
            <vxe-switch
              v-model="data.isUrgent"
              open-label="是"
              close-label="否"
              :open-value="1"
              :close-value="0"
              @change="onChangeIsUrgent"
              transfer
            ></vxe-switch>
          </template>
        </vxe-form-item>
        <vxe-form-item field="remark" title="加急原因" :span="24" v-if="showRemark">
          <template #default="{ data }">
            <vxe-select
              v-model="data.remarkPlus"
              placeholder="请选择加急原因"
              @change="onChangeRemarkPlus"
              transfer
            >
              <vxe-option
                :key="'单据超2个工作日未处理完'"
                :label="'单据超2个工作日未处理完'"
                :value="'单据超2个工作日未处理完'"
              ></vxe-option>
              <vxe-option
                :key="'超过/即将超过约定的付款期限'"
                :label="'超过/即将超过约定的付款期限'"
                :value="'超过/即将超过约定的付款期限'"
              ></vxe-option>
              <vxe-option
                :key="'其他（手工输入加急原因）'"
                :label="'其他（手工输入加急原因）'"
                :value="'0'"
              ></vxe-option>
            </vxe-select>
          </template>
        </vxe-form-item>
        <vxe-form-item field="urgentReason" title="自定义原因" :span="24" v-if="showUrgentText">
          <template #default="{}">
            <vxe-textarea v-model="dispatchForm.urgentReason" placeholder="请输入加急原因" />
          </template>
        </vxe-form-item>
        <vxe-form-item align="right" :span="24">
          <template #default>
            <vxe-button type="submit" status="primary">分 派</vxe-button>
            <vxe-button type="reset" @click="showDispatch = false">取 消</vxe-button>
          </template>
        </vxe-form-item>
      </vxe-form>
    </vxe-modal>

    <!--转单-->
    <vxe-modal
      v-model="showTrans"
      title="转单"
      width="700"
      min-width="700"
      resize
      show-zoom
      esc-closable
      destroy-on-close
    >
      <vxe-form
        :data="transForm"
        title-align="right"
        title-width="100px"
        :rules="transFormRules"
        :loading="transLoading"
        @submit="submitTrans"
      >
        <vxe-form-item field="userCode" title="转给人员" :span="24">
          <template #default="{ data }">
            <vxe-select v-model="data.userCode" placeholder="请选择" filterable transfer>
              <vxe-option
                v-for="(item, index) in userList"
                :key="index"
                :label="
                  item.nickName +
                  (item.myCompany ? '   ' + item.myCompany : '') +
                  (item.myTeam ? '   ' + item.myTeam : '') +
                  (item.userCode !== '-' ? '   ' + item.userCode : '')
                "
                :value="item.userCode"
              >
                <span style="width: 50px" class="text-ellipsis">{{ item.nickName }}</span>
                <span
                  style="margin-left: 10px; color: var(--el-text-color-secondary); width: 300px"
                  class="text-ellipsis"
                >
                  {{
                    (item.myCompany ? item.myCompany : '') + (item.myTeam ? '-' + item.myTeam : '')
                  }}</span
                >
                <span
                  style="margin-left: 10px; color: var(--el-text-color-secondary); min-width: 50px"
                  class="text-ellipsis"
                  >{{ item.userCode }}</span
                >
              </vxe-option>
            </vxe-select>
          </template>
        </vxe-form-item>
        <vxe-form-item align="right" :span="24">
          <template #default>
            <vxe-button type="submit" status="primary">转 单</vxe-button>
            <vxe-button type="reset" @click="showTrans = false">取 消</vxe-button>
          </template>
        </vxe-form-item>
      </vxe-form>
    </vxe-modal>

    <!--处理bill_flag-->
    <vxe-modal
            v-model="showBillFlag"
            title="处理单据状态"
            width="800"
            resize
            show-zoom
            esc-closable
            destroy-on-close
    >
      <vxe-form
              title-colon
              size="small"
              :span="12"
              title-align="right"
              title-width="200"
              :data="billForm"
              :rules="billFormRules"
              :loading="formLoading"
              @submit="submitEvent"
              @reset="resetEvent"
      >
        <vxe-form-item title="单据号" field="documentNumber" :item-render="{}"> </vxe-form-item>
        <vxe-form-item title="推送轮次" field="pushTimes" :item-render="{}"> </vxe-form-item>
        <vxe-form-item
                title="待办表单据状态"
                title-width="120"
                :item-render="{}"
                :span="24"
        ></vxe-form-item>
        <vxe-form-item title="待办表BillFlag" field="flowBillFlag" :item-render="{}">
          <template #default="{ data }">
            <vxe-input
                    v-model="data.flowBillFlag"
                    type="number"
                    :disabled="flowBillFlagDisbled"
            ></vxe-input>
          </template>
        </vxe-form-item>
        <vxe-form-item title="待办表OwnerFlag" field="flowOwnerFlag" :item-render="{}">
          <template #default="{ data }">
            <vxe-input
                    v-model="data.flowOwnerFlag"
                    type="number"
                    :disabled="flowOwnerFlagDisbled"
            ></vxe-input>
          </template>
        </vxe-form-item>
        <vxe-form-item title="待办表BussNodeId" field="flowBussNodeId" :item-render="{}">
          <template #default="{ data }">
            <vxe-input v-model="data.flowBussNodeId" :disabled="flowOwnerFlagDisbled"></vxe-input>
          </template>
        </vxe-form-item>
        <vxe-form-item title="待办表BussNodeName" field="flowBussNodeName" :item-render="{}">
          <template #default="{ data }">
            <vxe-input v-model="data.flowBussNodeName" :disabled="flowOwnerFlagDisbled"></vxe-input>
          </template>
        </vxe-form-item>
        <vxe-form-item title="待办表OwnerId" field="flowOwnerId" :item-render="{}">
          <template #default="{ data }">
            <vxe-input v-model="data.flowOwnerId" :disabled="flowOwnerFlagDisbled"></vxe-input>
          </template>
        </vxe-form-item>
        <vxe-form-item
                title="任务池单据状态"
                title-width="120"
                :item-render="{}"
                :span="24"
        ></vxe-form-item>
        <vxe-form-item title="任务池BillFlag" field="pendingBillFlag" :item-render="{}">
          <template #default="{ data }">
            <vxe-input v-model="data.pendingBillFlag" type="number"></vxe-input>
          </template>
        </vxe-form-item>
        <vxe-form-item title="任务池OwnerFlag" field="pendingOwnerFlag" :item-render="{}">
          <template #default="{ data }">
            <vxe-input v-model="data.pendingOwnerFlag" type="number"></vxe-input>
          </template>
        </vxe-form-item>
        <vxe-form-item title="任务池BussNodeId" field="pendingBussNodeId" :item-render="{}">
          <template #default="{ data }">
            <vxe-input v-model="data.pendingBussNodeId"></vxe-input>
          </template>
        </vxe-form-item>
        <vxe-form-item title="任务池BussNodeName" field="pendingBussNodeName" :item-render="{}">
          <template #default="{ data }">
            <vxe-input v-model="data.pendingBussNodeName"></vxe-input>
          </template>
        </vxe-form-item>
        <vxe-form-item title="任务池OwnerId" field="pendingOwnerId" :item-render="{}">
          <template #default="{ data }">
            <vxe-input v-model="data.pendingOwnerId"></vxe-input>
          </template>
        </vxe-form-item>

        <vxe-form-item title="单据逻辑状态" title-width="100" :item-render="{}" :span="24">
        </vxe-form-item>
        <vxe-form-item title="待办表逻辑删除" field="flowIsDeleted" :item-render="{}">
          <template #default="{ data }">
            <vxe-switch
                    v-model="data.flowIsDeleted"
                    open-label="是"
                    close-label="否"
                    :open-value="1"
                    :close-value="0"
                    :disabled="flowIsDeletedDisbled"
            ></vxe-switch>
          </template>
        </vxe-form-item>
        <vxe-form-item title="任务池表逻辑删除" field="pendingIsDeleted" :item-render="{}">
          <template #default="{ data }">
            <vxe-switch
                    v-model="data.pendingIsDeleted"
                    open-label="是"
                    close-label="否"
                    :open-value="1"
                    :close-value="0"
            ></vxe-switch>
          </template>
        </vxe-form-item>
        <vxe-form-item align="right" span="24">
          <template #default>
            <vxe-button type="submit" status="primary" content="提交"></vxe-button>
          </template>
        </vxe-form-item>
      </vxe-form>
    </vxe-modal>

    <!--补推审批结果-->
    <vxe-modal
            v-model="showRepush"
            title="补推审批结果"
            width="800"
            resize
            show-zoom
            esc-closable
            destroy-on-close
    >
      <vxe-form
              title-colon
              size="small"
              :span="12"
              title-align="right"
              title-width="100"
              :data="repushForm"
              :rules="repushFormRules"
              :loading="repushLoading"
              @submit="submitRepush"
              @reset="resetRepush"
      >
        <vxe-form-item title="开始时间" field="startDate" :item-render="{}">
          <template #default="{ data }">
            <vxe-input v-model="data.startDate" placeholder="请选择日期" type="datetime" transfer>
            </vxe-input>
          </template>
        </vxe-form-item>
        <vxe-form-item title="结束时间" field="endDate" :item-render="{}">
          <template #default="{ data }">
            <vxe-input v-model="data.endDate" placeholder="请选择日期" type="datetime" transfer>
            </vxe-input>
          </template>
        </vxe-form-item>
        <vxe-form-item align="right" span="24">
          <template #default>
            <vxe-button type="submit" status="primary" content="提交"></vxe-button>
          </template>
        </vxe-form-item>
      </vxe-form>
    </vxe-modal>

    <!--分单规则展示-->
    <vxe-modal
            v-model="showSplit"
            title="分单规则"
            width="800"
            resize
            show-zoom
            esc-closable
            destroy-on-close
    >
      <el-card>
        <el-descriptions border column="2">
          <el-descriptions-item label="规则匹配情况:" :span="2">{{
              currentRuleEngine
            }}</el-descriptions-item>
          <el-descriptions-item label="流程类型:">{{ currentSplit.flowtype }}</el-descriptions-item>
          <el-descriptions-item label="业务类型:">{{
              currentSplit.businesstype
            }}</el-descriptions-item>
          <el-descriptions-item label="费用小类:">{{
              currentSplit.costClass
            }}</el-descriptions-item>
          <el-descriptions-item label="销售组织:">{{ currentSplit.sellOrg }}</el-descriptions-item>
          <el-descriptions-item label="集团:">{{ currentSplit.groupName }}</el-descriptions-item>
          <el-descriptions-item label="系统:">{{ currentSplit.systemCode }}</el-descriptions-item>
          <el-descriptions-item label="客户:">{{ currentSplit.client }}</el-descriptions-item>
          <el-descriptions-item label="开票方式:">{{
              currentSplit.invoiceMethodTxt
            }}</el-descriptions-item>
          <el-descriptions-item label="风险等级:">{{
              currentSplit.documentRisk
            }}</el-descriptions-item>
          <el-descriptions-item label="信用等级:">{{
              currentSplit.applicantCredit
            }}</el-descriptions-item>
          <el-descriptions-item label="智能审核结果:">{{
              currentSplit.auditResultCvm
            }}</el-descriptions-item>
          <el-descriptions-item label="是否人工审核:">{{
              currentSplit.auditIsPerson
            }}</el-descriptions-item>
          <el-descriptions-item label="优先级:">{{
              currentSplit.documentLevel
            }}</el-descriptions-item>
          <el-descriptions-item label="单据类型编码:">{{
              currentSplit.documentTypeCode
            }}</el-descriptions-item>
          <el-descriptions-item label="单据类型:">{{
              currentSplit.documentTypeDesc
            }}</el-descriptions-item>
          <el-descriptions-item label="一审:">{{
              currentSplit.auditPostFirst
            }}</el-descriptions-item>
          <el-descriptions-item label="二审:">{{
              currentSplit.auditPostSecond
            }}</el-descriptions-item>
          <el-descriptions-item label="退单:">{{
              currentSplit.auditPostReject
            }}</el-descriptions-item>
        </el-descriptions>
      </el-card>
    </vxe-modal>

  </div>
</template>

<script setup name="Taskpoolview">
import {
  listTaskpoolview,
  getTaskpoolview,
  delTaskpoolview,
  addTaskpoolview,
  updateTaskpoolview
} from '@/api/work/taskpoolview'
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
import { addEpmpendingDispatch, filterUsers } from '@//api/work/EpmpendingDispatch'
import { listALl } from '@//api/system/user'
import { transDocument, confirmAuditSingle, doAudit, commitEpmJob, handleDocumentToManual, repushDocument, getEpmpending, commitBillFlag} from '@/api/work/epmpending'
import { doSplit, getDocumenSpilit } from '@//api/work/DocumenSpilit'
import { getEpmpendingflow } from '@/api/work/epmpendingflow'

const { proxy } = getCurrentInstance()
const tableRef = ref()
const toolbarRef = ref()
const taskpoolviewList = ref([])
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
    label: '优先级',
    prop: 'documentLevel',
    width: '150',
    visible: true
  },
  {
    label: '单据号',
    prop: 'documentNumber',
    width: '200',
    visible: true
  },
  {
    label: '推送次数',
    prop: 'pushTimes',
    width: '150',
    visible: true
  },
  {
    label: '单据类型',
    prop: 'documentTypeDesc',
    width: '200',
    visible: true
  },
  {
    label: '流程类型描述',
    prop: 'peocessTypeDesc',
    width: '200',
    visible: true
  },
  {
    label: '业务类型描述',
    prop: 'businessTypeDesc',
    width: '200',
    visible: true
  },
  {
    label: '费用',
    prop: 'costTypeDesc',
    width: '200',
    visible: true
  },
  {
    label: '事由',
    prop: 'reason',
    width: '700',
    visible: true
  },
  {
    label: '提单人',
    prop: 'submitterDesc',
    width: '200',
    visible: true
  },
  {
    label: '提单时间',
    prop: 'applyDate',
    width: '200',
    visible: true
  },
  {
    label: '到达FOC时间',
    prop: 'createTime',
    width: '200',
    visible: true
  },
  {
    label: '到达任务池时间',
    prop: 'taskDate',
    width: '200',
    visible: true
  },
  {
    label: '认领者id',
    prop: 'ownerId',
    width: '200',
    visible: true
  },
  {
    label: '认领人',
    prop: 'ownerName',
    width: '150',
    visible: true
  },

  {
    label: '当前节点',
    prop: 'currentNodeIdDesc',
    width: '200',
    visible: true
  },
  {
    label: '一审处理人',
    prop: 'firstOwner',
    width: '200',
    visible: true
  },
  {
    label: '二审处理人',
    prop: 'secondOwner',
    width: '200',
    visible: true
  },
  {
    label: '退单处理人',
    prop: 'refuseOwner',
    width: '200',
    visible: true
  },
  {
    label: '节点状态',
    prop: 'billFlag',
    width: '200',
    visible: true
  },
  {
    label: '分单规则',
    prop: 'documentSpilitId',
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
  url: `${import.meta.env.VITE_APP_BASE_API}/work/taskpoolview/importData`
})
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 500,
    documentLevel: null,
    documentNumber: null,
    pushTimes: null,
    documentTypeDesc: null,
    peocessTypeDesc: null,
    businessTypeDesc: null,
    costTypeDesc: null,
    reason: null,
    submitterDesc: null,
    applyDate: null,
    taskDate: null,
    createTime: null,
    ownerId: null,
    currentNodeId: null,
    currentNodeIdDesc: null,
    firstOwner: null,
    secondOwner: null,
    refuseOwner: null,
    billFlag: null,
    billFlagDesc: null,
    documentSpilitId: null,
    documentRuleEngine: null,
    isCvm1: null,
    isCvm2: null,
    applyDateRange:[],
    taskDateRange: []
  },
  formRules: {
    currentNodeId: [{ required: true, message: '当前节点不能为空' }],
    billFlag: [
      {
        required: true,
        message: '节点状态不能为空'
      }
    ]
  }
})
const { queryParams, form, formRules } = toRefs(data)

// 查看分单规则
const currentSplit = ref({
  flowtype: null,
  businesstype: null,
  costClass: null,
  sellOrg: null,
  groupName: null,
  systemCode: null,
  client: null,
  invoiceMethodTxt: null,
  documentRisk: null,
  applicantCredit: null,
  auditResultCvm: null,
  auditIsPerson: null,
  documentLevel: null,
  documentTypeCode: null,
  documentTypeDesc: null,
  auditPostFirst: null,
  auditPostSecond: null,
  auditPostReject: null
})
const currentRuleEngine = ref()
const showSplit = ref(false)
function getDocumentSplit(documentSpilitId, ruleEngine) {
  getDocumenSpilit(documentSpilitId).then((response) => {
    currentSplit.value = response.data
    showSplit.value = true
    currentRuleEngine.value = ruleEngine
  })
}


const billFlagOptions = ref([
  { label: '1:已通知智能审核，待接收', value: '1' },
  { label: '2:已接收审核结果，待分单', value: '2' },
  { label: '3:已匹配分单规则', value: '3' },
  { label: '4:已被认领至待办', value: '4' },
  { label: '8:foc流转结束，待推送EPM', value: '8' },
  { label: '9:审批结果已推送EPM', value: '9' }
]);

// 处理单据的flag
const showBillFlag = ref(false)
const flowBillFlagDisbled = ref(false)
const flowOwnerFlagDisbled = ref(false)
const flowIsDeletedDisbled = ref(false)

// 表单数据
const billForm = reactive({
  pendingId: null,
  flowId: null,
  documentNumber: null,
  pushTimes: null,
  flowBillFlag: null,
  flowOwnerFlag: null,
  flowIsDeleted: null,
  flowBussNodeId: null,
  flowBussNodeName: null,
  flowOwnerId: null,

  pendingBillFlag: null,
  pendingOwnerFlag: null,
  pendingIsDeleted: null,
  pendingBussNodeId: null,
  pendingBussNodeName: null,
  pendingOwnerId: null
})
// 表单校验规则
const billFormRules = ref({
  documentNumber: [{ required: true, message: '请输入documentNumber' }]
})
// 表单加载
const formLoading = ref(false)
// 表单提交
const submitEvent = () => {
  formLoading.value = true
  if (billForm.flowIsDeleted === 1 || billForm.pendingIsDeleted === 1) {
    proxy.$modal
            .confirm('确认删除单据?')
            .then(() => {
              commitBillFlag(billForm)
                      .then(() => {
                        formLoading.value = false
                        VXETable.modal.message({ content: '提交成功', status: 'success' })
                        showBillFlag.value = false
                        getList()
                      })
                      .catch((error) => {
                        formLoading.value = false
                        VXETable.modal.confirm({ content: error, status: 'error' })
                      })
            })
            .catch(() => {
              formLoading.value = false
              showBillFlag.value = false
            })
  } else {
    commitBillFlag(billForm)
            .then(() => {
              formLoading.value = false
              VXETable.modal.message({ content: '提交成功', status: 'success' })
              showBillFlag.value = false
              getList()
            })
            .catch((error) => {
              formLoading.value = false
              VXETable.modal.confirm({ content: error, status: 'error' })
            })
  }
}
// 表单重置
const resetEvent = () => {}
function onConfigFlag() {
  flowBillFlagDisbled.value = false
  flowOwnerFlagDisbled.value = false
  flowIsDeletedDisbled.value = false
  // 当前选中的单据id
  const { id } = checkedRows.value[0]
  console.log(checkedRows.value)
  billForm.pendingId = id
  billForm.flowId = checkedRows.value[0].flowId
  getEpmpendingflow(checkedRows.value[0].flowId).then((flow) => {
    getEpmpending(id).then((pending) => {
      if (pending.data) {
        billForm.documentNumber = pending.data.documentNumber
        billForm.pushTimes = pending.data.pushTimes
        billForm.pendingBillFlag = pending.data.billFlag
        billForm.pendingOwnerFlag = pending.data.ownerFlag
        billForm.pendingIsDeleted = pending.data.isDeleted
        billForm.pendingBussNodeId = pending.data.currentNodeId
        billForm.pendingBussNodeName = pending.data.currentNode
        billForm.pendingOwnerId = pending.data.ownerId
      }
      if (flow.data) {
        billForm.flowBillFlag = flow.data.billFlag
        billForm.flowOwnerFlag = flow.data.ownerFlag
        billForm.flowIsDeleted = flow.data.isDeleted
        billForm.flowBussNodeId = flow.data.currentNodeId
        billForm.flowBussNodeName = flow.data.currentNode
        billForm.flowOwnerId = flow.data.ownerId
      } else {
        flowBillFlagDisbled.value = true
        flowOwnerFlagDisbled.value = true
        flowIsDeletedDisbled.value = true
      }
      showBillFlag.value = true
    })
  })
}

// 表单rules
const dispatchFormRules = ref({
  userNameOwner: [{ required: true, message: '请选择人员' }]
})
const transFormRules = ref({
  userNameOwner: [{ required: true, message: '请选择人员' }]
})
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
  getlayout('work_taskpoolview').then((res) => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), 'work_taskpoolview')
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
      saveLayoutDept(JSON.stringify(columnList.value), 'work_taskpoolview', layout.layoutDeptId)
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
  listTaskpoolview(queryParams.value).then((response) => {
    taskpoolviewList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    documentLevel: null,
    documentNumber: null,
    pushTimes: null,
    documentTypeDesc: null,
    peocessTypeDesc: null,
    businessTypeDesc: null,
    costTypeDesc: null,
    reason: null,
    submitterDesc: null,
    applyDate: null,
    taskDate: null,
    createTime: null,
    ownerId: null,
    currentNodeId: null,
    currentNodeIdDesc: null,
    firstOwner: null,
    secondOwner: null,
    refuseOwner: null,
    billFlag: null,
    billFlagDesc: null,
    documentSpilitId: null,
    documentRuleEngine: null,
    isDeleted: null,
    isCvm1: null,
    isCvm2: null,
    applyDateRange:[],
    taskDateRange: []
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
  title.value = '添加taskPoolView'
}
// 修改按钮操作
function handleUpdate(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getTaskpoolview(id).then((response) => {
    form.value = response.data
    open.value = true
    title.value = '修改taskPoolView'
  })
}
// 派单
const dispatchForm = ref()
const showRemark = ref(false)
const showUrgentText = ref(false)
function resetDispatch() {
  dispatchForm.value = {
    documentNumber: null,
    userNameDispatch: null,
    isUrgent: null,
    userNameOwner: null,
    remark: null,
    remarkTemp: null, // 后端不需要
    urgentReason: null
  }
  showRemark.value = false
  showUrgentText.value = false
}
const userList = ref([])
function initAllUsers() {
  listALl().then((response) => {
    userList.value = response.data
    // console.log('userList.value', userList.value)
  })
}
const showDispatch = ref(false)
function handleDispatch(row) {
  for (let i = 0; i < checkedRows.value.length; i += 1) {
    const item = checkedRows.value[i]
    if (item.billFlag !== '3') {
      VXETable.modal.confirm({
        content: `单据${item.documentNumber}不可操作`,
        status: 'warning'
      })
      return
    }
  }
  resetDispatch()
  const id = row.id || checkedRows.value.map((item) => item.id)
  // 将选中的单据都传入docuNumberList
  const docuNumberList = []
  for (let i1 = 0; i1 < taskpoolviewList.value.length; i1 += 1) {
    const item = taskpoolviewList.value[i1]
    for (let i2 = 0; i2 < id.length; i2 += 1) {
      const i = id[i2]
      if (item.id === i) {
        docuNumberList.push(item.id)
      }
    }
  }
  dispatchForm.value.docuMentList = docuNumberList
  // 根据单据号筛选有权限的用户
  filterUsers(docuNumberList).then((response) => {
    userList.value = response.data
  })
  showDispatch.value = true
}

function onChangeRemarkPlus() {
  if (dispatchForm.value.remarkPlus === '0') {
    dispatchForm.value.urgentReason = null
    showUrgentText.value = true
  } else {
    showUrgentText.value = false
    dispatchForm.value.urgentReason = dispatchForm.value.remarkPlus
  }
}

const dispatchLoading = ref(false)
// 派单提交
function submitDispatch() {
  // 加急，必填加急原因
  if (dispatchForm.value.isUrgent === 1) {
    if (!dispatchForm.value.remarkPlus || dispatchForm.value.remarkPlus === '') {
      VXETable.modal.confirm({ content: '请填写加急原因', status: 'error' })
      return
    }
    if (showUrgentText.value === true) {
      if (!dispatchForm.value.urgentReason || dispatchForm.value.urgentReason === '') {
        VXETable.modal.confirm({ content: '请填写自定义加急原因', status: 'error' })
        return
      }
    }
  }
  dispatchLoading.value = true
  proxy.$modal.loading('提交中,请稍后...')
  addEpmpendingDispatch(dispatchForm.value)
    .then((response) => {
      VXETable.modal.confirm({ content: response.data, status: 'info' })
      dispatchLoading.value = false
      showDispatch.value = false
      proxy.$modal.closeLoading()
      getList()
    })
    .catch((error) => {
      proxy.$modal.closeLoading()
      dispatchLoading.value = false
      VXETable.modal.confirm({ content: error, status: 'error' })
    })
}

function onChangeIsUrgent() {
  showRemark.value = dispatchForm.value.isUrgent === 1
  if (dispatchForm.value.isUrgent === 0) {
    dispatchForm.value.remarkPlus = null
    dispatchForm.value.urgentReason = null
    showUrgentText.value = false
  }
}

// 转单
const showTrans = ref(false)
const transForm = reactive({
  userCode: null,
  documentNumber: null,
  pushTimes: null,
  userNameOwner: null,
  transDocumentList: []
})
const transLoading = ref(false)
function onClickTrans() {
  for (let i = 0; i < checkedRows.value.length; i += 1) {
    const item = checkedRows.value[i]
    if (item.billFlag !== '4') {
      VXETable.modal.confirm({
        content: `单据${item.documentNumber}不可操作`,
        status: 'warning'
      })
      return
    }
  }
  transForm.transDocumentList = checkedRows.value
  listALl().then((response) => {
    userList.value = response.data
    // console.log('userList.value', userList.value)
    showTrans.value = true
  })
}

// 转单提交
function submitTrans() {
  transLoading.value = true
  // console.log('submitTrans:', transForm)
  proxy.$modal.loading('提交中,请稍后...')
  transDocument(transForm)
    .then((response) => {
      proxy.$modal.closeLoading()
      transLoading.value = false
      if (response.data) {
        VXETable.modal.confirm({ content: response.data, status: 'success' })
      }
      getList()
      transForm.userCode = null
      transForm.documentNumber = null
      transForm.pushTimes = null
      transForm.userNameOwner = null
      transForm.transDocumentList = []
      showTrans.value = false
    })
    .catch(() => {
      transLoading.value = false
      showTrans.value = false
    })
}

// 执行分单逻辑
function onDoSplit(row) {
  for (let i = 0; i < checkedRows.value.length; i += 1) {
    const item = checkedRows.value[i]
    if (!(item.billFlag === '2' || item.billFlag === '3')) {
      VXETable.modal.confirm({
        content: `单据${item.documentNumber}不可操作`,
        status: 'warning'
      })
      return
    }
  }
  // 选中的id
  const id = row.id || checkedRows.value.map((item) => item.id)
  doSplit(id)
          .then((response) => {
            VXETable.modal.confirm({ status: 'success', content: response.msg })
            getList()
          })
          .catch((error) => {
            VXETable.modal.confirm({ status: 'error', content: error })
          })
}

//单个通知按钮操作
function onDoConfirmAuditSingle(row) {
  for (let i = 0; i < checkedRows.value.length; i += 1) {
    const item = checkedRows.value[i]
    if (!(item.billFlag === '1' || item.billFlag === '0')) {
      VXETable.modal.confirm({
        content: `单据${item.documentNumber}不可操作`,
        status: 'warning'
      })
      return
    }
  }
  // 选中的id
  const id = row.id || checkedRows.value.map((item) => item.id)
  // console.log('_id', _id)
  confirmAuditSingle(id).then((response) => {
    if (response.code === 200) {
      VXETable.modal.message({ content: response.data, status: 'success' })
    } else {
      VXETable.modal.message({ content: response.msg, status: 'error' })
    }
  })
}

// 通知智能审核
function onDoConfirmAudit() {
  proxy.$modal.loading('提交中,请稍后...')
  doAudit().then((response) => {
    if (response.code === 200) {
      proxy.$modal.notifySuccess(response.msg)
    } else {
      proxy.$modal.notifyError(response.msg)
    }
    proxy.$modal.closeLoading()
  })
}

// 模拟定时任务（推送结果给epm）
function onDoCommitEpmJob() {
  proxy.$modal.loading('处理中,请稍后...')
  commitEpmJob().then((response) => {
    proxy.$modal.closeLoading()
    VXETable.modal.confirm({ content: response.data, status: 'success' })
  })
}

// 单据强制转人工
function documentToManual(row) {
  for (let i = 0; i < checkedRows.value.length; i += 1) {
    const item = checkedRows.value[i]
    if (!(item.billFlag === '1')) {
      VXETable.modal.confirm({
        content: `单据${item.documentNumber}不可操作`,
        status: 'warning'
      })
      return
    }
  }
  // 选中的id
  const id = row.id || checkedRows.value.map((item) => item.id)
  // console.log('_id', _id)
  proxy.$modal.loading('提交中,请稍后...')
  handleDocumentToManual(id).then((response) => {
    if (response.code === 200) {
      VXETable.modal.message({ content: response.data, status: 'success' })
    } else {
      VXETable.modal.message({ content: response.msg, status: 'error' })
    }
    proxy.$modal.closeLoading()
    getList()
  })
}

/**
 * 补推审批结果
 */
const showRepush = ref(false)
const repushForm = reactive({
  startDate: null,
  endDate: null
})
const repushFormRules = ref({
  startDate: [{ required: true, message: '请输入开始日期' }],
  endDate: [{ required: true, message: '请输入结束日期' }]
})
function onClockRepush() {
  resetRepush()
  showRepush.value = true
}
const repushLoading = ref(false)
function submitRepush() {
  repushLoading.value = true
  repushDocument(repushForm)
          .then((response) => {
            if (response.code === 200) {
              VXETable.modal.message({ content: response.data, status: 'success' })
              repushLoading.value = false
              showRepush.value = false
            }
          })
          .catch(() => {
            repushLoading.value = false
          })
}
function resetRepush() {
  repushForm.startDate = null
  repushForm.endDate = null
}

// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    updateTaskpoolview(form.value)
      .then(() => {
        VXETable.modal.message({ content: '修改成功', status: 'success' })
        open.value = false
        getList()
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
  } else {
    addTaskpoolview(form.value)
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
  const ids = row.id || checkedRows.value.map((item) => item.id)
  VXETable.modal
    .confirm('是否确认删除')
    .then(function () {
      return delTaskpoolview(ids)
    })
    .then(() => {
      getList()
      VXETable.modal.message({ content: '删除成功', status: 'success' })
    })
    .catch((error) => {
      VXETable.modal.confirm({ content: error, status: 'error' })
    })
}

// 导出按钮操作
function handleExport() {
  proxy.download(
    'work/taskpoolview/export',
    {
      ...queryParams.value
    },
    `taskPoolView_${new Date().getTime()}.xlsx`
  )
}

// 查看详情
function onOpenDetail(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getTaskpoolview(id).then((response) => {
    form.value = response.data
    showDetail.value = true
  })
}

// 导入按钮操作
function handleImport() {
  upload.title = 'taskPoolView导入'
  upload.open = true
}
// 下载模板操作
function importTemplate() {
  proxy.download(
    'work/taskpoolview/importTemplate',
    {},
    `Taskpoolview_template_${new Date().getTime()}.xlsx`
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
  // 获取所有用户列表
  initAllUsers()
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
