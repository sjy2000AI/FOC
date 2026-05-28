<template>
  <div class="app-container">
    <!--查询表单-->
    <el-card >
      <el-text size="large">搜索条件</el-text>
      <vxe-form
          :data="queryParams1"
          title-align="right"
          title-width="120"
          @submit="handleQuery1"
          @reset="resetQuery1"
          style="z-index:1;"
      >
        <vxe-form-item title="单据号" field="documentNumber" :span="6" :item-render="{}">
          <template #default="{ data }">
            <vxe-input
                v-model="data.documentNumber"
                placeholder="请输入"
                clearable
                @keyup.enter="handleQuery1"
            />
          </template>
        </vxe-form-item>
          <vxe-form-item title="前置单据号" field="preFormNo" :span="6" :item-render="{}">
              <template #default="{ data }">
                  <vxe-input
                          v-model="data.preFormNo"
                          placeholder="请输入"
                          clearable
                          @keyup.enter="handleQuery1"
                  />
              </template>
          </vxe-form-item>
        <vxe-form-item title="单据类型" field="documentTypeCode" :span="6" :item-render="{}">
          <template #default="{ data }">
            <vxe-select
                v-model="data.documentTypeCode"
                placeholder="请选择"
                filterable
                transfer
                clearable
            >
              <vxe-option
                  v-for="(item, index) in mDataList"
                  :key="index"
                  :label="item.documentTypeDesc + '  ' + item.documentTypeCode"
                  :value="item.documentTypeCode"
              >
                <el-row>
                  <el-col :span="16">
                    <span style="font-size: 13px">{{ item.documentTypeDesc }}</span></el-col
                  >
                  <el-col :span="8"><span style="color: var(--el-text-color-secondary); font-size: 13px">{{item.documentTypeCode }}</span></el-col>
                </el-row>
              </vxe-option>
            </vxe-select>
          </template>
        </vxe-form-item>
        <vxe-form-item title="流程类型" field="processType" :span="6" :item-render="{}">
          <template #default="{ data }">
            <vxe-input
                v-model="data.processType"
                placeholder="请输入"
                clearable
                @keyup.enter="handleQuery1"
            />
          </template>
        </vxe-form-item>
        <vxe-form-item title="业务类型" field="businessType" :span="6" :item-render="{}">
          <template #default="{ data }">
            <vxe-input
                v-model="data.businessType"
                placeholder="请输入"
                clearable
                @keyup.enter="handleQuery1"
            />
          </template>
        </vxe-form-item>
        <vxe-form-item title="提单人" field="applicant" :span="6" :item-render="{}">
          <template #default="{ data }">
            <vxe-input
                v-model="data.submitterDesc"
                placeholder="请输入"
                clearable
                @keyup.enter="handleQuery1"
            />
          </template>
        </vxe-form-item>
        <vxe-form-item title="公司" field="companyCode" :span="6" :item-render="{}">
          <template #default="{ data }">
            <vxe-input
                v-model="data.companyCode"
                placeholder="请输入"
                clearable
                @keyup.enter="handleQuery1"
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

        <vxe-form-item :span="24" align="right">
          <template #default>
            <vxe-button type="submit" status="primary">搜索</vxe-button>
            <vxe-button type="reset">重置</vxe-button>
          </template>
        </vxe-form-item>
      </vxe-form>
    </el-card>

    <el-card style="margin-top: 15px;">
      单据信息
      <vxe-toolbar ref="toolbarRef" >
        <template #tools>
          <!--导出-->
          <el-tooltip effect="dark" :content="'导出'" placement="top">
            <vxe-button
                class="tool-item"
                circle
                icon="vxe-icon-download"
                @click="handleExportZhu"
                v-hasPermi="['work:epmpendingturn:export']"
            />
          </el-tooltip>
          <!--刷新-->
          <el-tooltip effect="dark" content="刷新" placement="top">
            <vxe-button class="tool-item" circle icon="vxe-icon-refresh" @click="handleQuery1()" />
          </el-tooltip>
          <!--排序-->
          <el-tooltip effect="dark" :content="'排序配置'" placement="top">
            <vxe-button class="tool-item" circle icon="vxe-icon-sort" @click="onClickSortZhu" />
          </el-tooltip>
          <!--列显隐-->
          <el-tooltip effect="dark" content="布局配置" placement="top">
          <span>
            <el-popover title="布局配置" :width="250" placement="left" trigger="click">
              <div class="checkbox_overflow">
                <!-- 单列拖拽 -->
                <draggable
                    v-model="columnList1"
                    item-key="prop"
                    @change="getEendZhu"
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
                            :checked-value="true"
                            :unchecked-value="false"
                        ></vxe-checkbox>
                      </el-col>
                    </el-row>
                  </template>
                </draggable>
              </div>
              <el-row justify="end">
                <el-button type="warning" size="small" icon="RefreshLeft" @click="resetLayoutZhu"
                >重置</el-button
                >
                <el-button type="info" size="small" icon="Star" @click="handleLayoutSetZhu"
                >配置</el-button
                >
                <el-button type="primary" size="small" icon="Download" @click="personalLayoutZhu"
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

      <vxe-table
          border
          round
          show-overflow
          size="small"
          :loading="loading1"
          ref="tableRef1"
          align="center"
          :data="epmpendingList1"
          :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
          :column-config="{ resizable: true, isHover: true }"
          :row-config="{ isCurrent: true }"
          :scroll-y="{ enabled: true }"
          @cell-click="cellClickEvent"
          @checkbox-change="checkboxChange1"
          @checkbox-all="selectAllCheckboxChange1"
          class="mytable-scrollbar"
          style="z-index: 0"
          max-height="600"
      >
        <vxe-column type="seq" width="50" fixed="left"></vxe-column>
        <template v-for="(column, index) of columnList1" :key="index">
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
                  @keyup.enter.native="$panel.confirmFilter()"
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
                  @keyup.enter.native="$panel.confirmFilter()"
                  @change="clearSelected"
                  placeholder="按回车确认筛选"
              ></el-input>
            </template>
            <template #default="{ row }">
              <el-link
                  type="primary"
                  :href="`/work/checkpoint-turnover/index/${row.pushTimes}/${row.documentNumber}/${row.isCvm1}/${row.isCvm2}/1`"
                  target="_blank">
                {{ row.documentNumber }}
              </el-link>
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
                  @keyup.enter.native="$panel.confirmFilter()"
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
                  @keyup.enter.native="$panel.confirmFilter()"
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
                  @keyup.enter.native="$panel.confirmFilter()"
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
              v-else-if="column.prop === 'currentNodeId'"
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
                  @keyup.enter.native="$panel.confirmFilter()"
                  @change="clearSelected"
                  placeholder="按回车确认筛选"
              ></el-input>
            </template>
            <template #default="{ row }">
              <el-tag type="info" v-if="row.billFlag === '9'">流转完毕</el-tag>
              <el-tag type="info" v-else-if="row.currentNodeId === '0'">自动过单</el-tag>
              <el-tag type="info" v-else-if="row.currentNodeId === '1'">一审</el-tag>
              <el-tag type="info" v-else-if="row.currentNodeId === '2'">二审</el-tag>
              <el-tag type="info" v-else-if="row.currentNodeId === '3'">退单</el-tag>
            </template>
          </vxe-column>
          <vxe-column
              v-else-if="column.prop === 'companyCode'"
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
                  @keyup.enter.native="$panel.confirmFilter()"
                  @change="clearSelected"
                  placeholder="按回车确认筛选"
              ></el-input>
            </template>
            <template #default="{ row }">
            <span v-if="row.companyDesc">{{
                row.companyCode + '-' + row.companyDesc
              }}</span>
              <span v-else>{{ row.companyCode }}</span>
            </template>
          </vxe-column>
          <vxe-column
                  v-else-if="column.prop === 'totalAmout'"
                  :field="column.prop"
                  :title="column.label"
                  :width="column.width"
                  :visible="column.visible"
                  :filters="filterOptions"
                  :filter-method="filterMethod"
                  :filter-reset-method="clearSelected"
                  header-align="center"
                  align="right"
                  sortable
                  :formatter="formatAmount"
          >
            <template #filter="{ $panel, column }">
              <el-input
                      clearable
                      v-for="(option, index) in column.filters"
                      :key="index"
                      v-model="option.data"
                      @input="$panel.changeOption($event, !!option.data, option)"
                      @keyup.enter.native="$panel.confirmFilter()"
                      @change="clearSelected"
                      placeholder="按回车确认筛选"
              ></el-input>
            </template>
          </vxe-column>
          <vxe-column
              v-else-if="column.prop === 'businessType'"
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
                  @keyup.enter.native="$panel.confirmFilter()"
                  @change="clearSelected"
                  placeholder="按回车确认筛选"
              ></el-input>
            </template>
            <template #default="{ row }">
            <span v-if="row.businessTypeDesc">{{
                row.businessType + '-' + row.businessTypeDesc
              }}</span>
              <span v-else>{{ row.businessType }}</span>
            </template>
          </vxe-column>
          <vxe-column
              v-else-if="column.prop === 'processType'"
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
                  @keyup.enter.native="$panel.confirmFilter()"
                  @change="clearSelected"
                  placeholder="按回车确认筛选"
              ></el-input>
            </template>
            <template #default="{ row }">
            <span v-if="row.peocessTypeDesc">{{
                row.processType + '-' + row.peocessTypeDesc
              }}</span>
              <span v-else>{{ row.processType }}</span>
            </template>
          </vxe-column>
          <vxe-column
              v-else-if="column.prop === 'instanceFirst'"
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
                  @keyup.enter.native="$panel.confirmFilter()"
                  @change="clearSelected"
                  placeholder="按回车确认筛选"
              ></el-input>
            </template>
            <template #default="{ row }">
            <span v-if="row.instanceFirstDesc">{{
                row.instanceFirst + '-' + row.instanceFirstDesc
              }}</span>
              <span v-else>{{ row.instanceFirst }}</span>
            </template>
          </vxe-column>
          <vxe-column
              v-else-if="column.prop === 'instanceSecond'"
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
                  @keyup.enter.native="$panel.confirmFilter()"
                  @change="clearSelected"
                  placeholder="按回车确认筛选"
              ></el-input>
            </template>
            <template #default="{ row }">
            <span v-if="row.instanceSecondDesc">{{
                row.instanceSecond + '-' + row.instanceSecondDesc
              }}</span>
              <span v-else>{{ row.instanceSecond }}</span>
            </template>
          </vxe-column>
          <vxe-column
              v-else-if="column.prop === 'instanceReject'"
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
                  @keyup.enter.native="$panel.confirmFilter()"
                  @change="clearSelected"
                  placeholder="按回车确认筛选"
              ></el-input>
            </template>
            <template #default="{ row }">
            <span v-if="row.instanceRejectDesc">{{
                row.instanceReject + '-' + row.instanceRejectDesc
              }}</span>
              <span v-else>{{ row.instanceReject }}</span>
            </template>
          </vxe-column>
          <vxe-column
              v-else-if="column.prop === 'currentNode'"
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
                  @keyup.enter.native="$panel.confirmFilter()"
                  @change="clearSelected"
                  placeholder="按回车确认筛选"
              ></el-input>
            </template>
            <template #default="{ row }">
            <span v-if="row.currentNodeDesc">{{
                row.currentNode + '-' + row.currentNodeDesc
              }}</span>
              <span v-else>{{ row.currentNode }}</span>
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
                  @keyup.enter.native="$panel.confirmFilter()"
                  @change="clearSelected"
                  placeholder="按回车确认筛选"
              ></el-input>
            </template>
          </vxe-column>
        </template>
      </vxe-table>


      <!--分页-->
<!--      <vxe-pager-->
<!--          background-->
<!--          v-model:current-page="queryParams1.pageNum"-->
<!--          v-model:page-size="queryParams1.pageSize"-->
<!--          :total="total1"-->
<!--          @page-change="getList1"-->
<!--          :page-sizes="[10, 20, 50, 100, 500]"-->
<!--          :layouts="[-->
<!--        'Home',-->
<!--        'PrevJump',-->
<!--        'PrevPage',-->
<!--        'JumpNumber',-->
<!--        'NextPage',-->
<!--        'NextJump',-->
<!--        'End',-->
<!--        'Sizes',-->
<!--        'FullJump',-->
<!--        'Total'-->
<!--      ]"-->
<!--      >-->
<!--      </vxe-pager>-->
      <!-- 分页 -->
      <div class="pagination-info">
        共 {{ total1 }} 条记录
      </div>
    </el-card>
    <!--排序对话框-->
    <vxe-modal
        v-model="showSortModalZhu"
        title="排序配置"
        width="800"
        min-width="800"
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
                v-model="columnSortListZhu"
                item-key="column"
                :group="groupAZ"
                animation="300"
                dragClass="dragClass"
                ghostClass="ghostClass"
                chosenClass="chosenClass"
            >
              <template #item="{ element }">
                <el-row justify="space-between" type="flex" align="middle">
                  <el-col :span="4" style="cursor: move">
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
                v-model="selectColumnSortListZhu"
                item-key="column"
                :group="groupBZ"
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
      ><vxe-button status="primary" @click="setSortZhu" class="mt10">设置排序</vxe-button></el-row
      >
    </vxe-modal>
  </div>


  <!--  午关-->
  <div class="app-container">
    <!--查询表单-->
    <vxe-form
        :data="queryParams"
        v-show="showSearch"
        title-align="right"
        title-width="120"
        @submit="handleQuery"
        @reset="resetQuery"
    >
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
      <vxe-form-item title="节点名称" field="bussNodeName" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
              v-model="data.bussNodeName"
              placeholder="请输入"
              clearable
              @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="审批人" field="approverDesc" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
              v-model="data.approverDesc"
              placeholder="请输入"
              clearable
              @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="授权人" field="authorizer" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
              v-model="data.authorizer"
              placeholder="请输入"
              clearable
              @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="审批结果" field="approveRes" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
              v-model="data.approveRes"
              placeholder="请输入"
              clearable
              @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="任务创建时间" field="taskDate" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input v-model="data.taskDate" placeholder="日期选择" type="date"></vxe-input>
        </template>
      </vxe-form-item>
      <vxe-form-item title="任务完成时间" field="approveTime" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input v-model="data.approveTime" placeholder="日期选择" type="date"></vxe-input>
        </template>
      </vxe-form-item>
      <vxe-form-item>
        <template #default>
          <vxe-button type="submit" status="primary">搜索</vxe-button>
          <vxe-button type="reset">重置</vxe-button>
        </template>
      </vxe-form-item>
    </vxe-form>

    <!--表格-->
    <el-card>
      审批记录
      <!--工具栏-->
      <vxe-toolbar ref="toolbarRef">
        <template #tools>
          <!--导出-->
          <el-tooltip effect="dark" :content="'导出'" placement="top">
            <vxe-button
                class="tool-item"
                circle
                icon="vxe-icon-download"
                @click="handleExport"
                v-hasPermi="['work:EpmpendingTurnover:export']"
            />
          </el-tooltip>
          <!--刷新-->
          <el-tooltip effect="dark" content="刷新" placement="top">
            <vxe-button class="tool-item" circle icon="vxe-icon-refresh" @click="handleQuery()" />
          </el-tooltip>
          <!--排序-->
          <el-tooltip effect="dark" :content="'排序配置'" placement="top">
            <vxe-button class="tool-item" circle icon="vxe-icon-sort" @click="onClickSort" />
          </el-tooltip>
          <!--列显隐-->
          <el-tooltip effect="dark" content="列布局配置" placement="top">
          <span>
            <el-popover title="列布局配置" :width="200" placement="left" trigger="click">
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
                    <el-row type="flex" justify="center" align="middle" class="item">
                      <el-col :span="2">
                        <el-icon><Rank /></el-icon>
                      </el-col>
                      <el-col :span="22">
                        <vxe-checkbox
                            v-model="element.visible"
                            :content="element.label"
                            size="default"
                            :checked-value="true"
                            :unchecked-value="false"
                            class="checkbox_item"
                        ></vxe-checkbox>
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
      <vxe-table
          border
          round
          show-overflow
          size="small"
          ref="tableRef"
          align="center"
          :loading="loading"
          :data="turnoverList"
          :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
          :column-config="{ resizable: true, isHover: true }"
          :row-config="{ isCurrent: true }"
          :scroll-y="{ enabled: true }"
          @checkbox-change="checkboxChange"
          @checkbox-all="selectAllCheckboxChange"
          class="mytable-scrollbar"
      >

        <vxe-column type="seq" width="50" fixed="left"></vxe-column>
        <template v-for="(column, index) of columnList" :key="index">
          <vxe-column
              v-if="column.prop === 'approveRes'"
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
                  @keyup.enter.native="$panel.confirmFilter()"
                  @change="clearSelected"
                  placeholder="按回车确认筛选"
              ></el-input>
            </template>
            <template #default="{ row }">
              <dict-tag :options="work_approve_res" :value="row.approveRes" />
            </template>
          </vxe-column>
          <vxe-column
              v-else-if="column.prop === 'bussNodeName'"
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
                  @keyup.enter.native="$panel.confirmFilter()"
                  @change="clearSelected"
                  placeholder="按回车确认筛选"
              ></el-input>
            </template>
            <template #default="{ row }">
            <span v-if="row.bussNodeNameDesc">{{
                row.bussNodeName + '-' + row.bussNodeNameDesc
              }}</span>
              <span v-else>{{ row.bussNodeName }}</span>
            </template>
          </vxe-column>
          <vxe-column
              v-else-if="column.prop === 'fsscType'"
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
                  @keyup.enter.native="$panel.confirmFilter()"
                  @change="clearSelected"
                  placeholder="按回车确认筛选"
              ></el-input>
            </template>
            <template #default="{ row }">
              <dict-tag :options="epmpending_turnover_fssc_type" :value="row.fsscType" />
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
                  @keyup.enter.native="$panel.confirmFilter()"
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
          :page-sizes="[10, 20, 50, 100, 500, 1000, 5000, 10000]"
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
    </el-card>


    <!-- 添加或修改对话框 -->
    <vxe-modal
        v-model="open"
        :title="title"
        width="900"
        min-width="800"
        min-height="500"
        :loading="submitLoading"
        resize
        destroy-on-close
    >
      <template #default>
        <vxe-form
            :data="form"
            :rules="formRules"
            title-align="right"
            title-width="120"
            @submit="submitForm"
        >
          <vxe-form-item field="epmpendingId" title="任务池ID" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.epmpendingId" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="documentNumber" title="单据号" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.documentNumber" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="pushTimes" title="推送轮次" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.pushTimes" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="bussNodeId" title="节点ID" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.bussNodeId" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="bussNodeName" title="节点名称" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.bussNodeName" placeholder="请输入" />
            </template>
          </vxe-form-item>

          <vxe-form-item field="userCode" title="userCode" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.userCode" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="approverDesc" title="approverDesc" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.approverDesc" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="operator" title="operator" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.operator" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="authorizer" title="authorizer" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.authorizer" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="createBy" title="createBy" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.createBy" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="approveRes" title="审批结果" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.approveRes" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="approveComment" title="审批意见" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-textarea v-model="data.approveComment" placeholder="请输入"></vxe-textarea>
            </template>
          </vxe-form-item>
          <vxe-form-item
              field="taskDate"
              title="任务创建时间"
              :span="12"
              :item-render="{}"
          >
            <template #default="{ data }">
              <el-date-picker
                  v-model="data.taskDate"
                  type="datetime"
                  format="YYYY-MM-DD HH:mm:ss"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  date-format="YYYY-MM-DD"
                  time-format="HH:mm:ss"
              />
            </template>
          </vxe-form-item>
          <vxe-form-item field="approveTime" title="审批时间" :span="12" :item-render="{}">
            <template #default="{ data }">
              <el-date-picker
                  v-model="data.approveTime"
                  type="datetime"
                  format="YYYY-MM-DD HH:mm:ss"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  date-format="YYYY-MM-DD"
                  time-format="HH:mm:ss"
              />
            </template>
          </vxe-form-item>
          <vxe-form-item field="startTime" title="打开时间" :span="12" :item-render="{}">
            <template #default="{ data }">
              <el-date-picker
                  v-model="data.startTime"
                  type="datetime"
                  format="YYYY-MM-DD HH:mm:ss"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  date-format="YYYY-MM-DD"
                  time-format="HH:mm:ss"
              />
            </template>
          </vxe-form-item>
          <vxe-form-item field="sourceSystem" title="来源系统" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.sourceSystem" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="isFoc" title="是否FOC节点" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.isFoc" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="fsscType" title="fsscType" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.fsscType" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="bussNodeDesc" title="bussNodeDesc" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.bussNodeDesc" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="remark" title="备注" :span="24" :item-render="{}">
            <template #default="{ data }">
              <vxe-textarea v-model="data.remark" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item align="right" title-align="left" :span="24">
            <template #default>
              <vxe-button type="submit" status="primary">提交</vxe-button>
              <vxe-button @click="open = false">取消</vxe-button>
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
        destroy-on-close
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="任务池ID">{{
            form.epmpendingId }}</el-descriptions-item>
        <el-descriptions-item label="单据号">
          {{ form.documentNumber }}</el-descriptions-item>
        <el-descriptions-item label="轮次">
          {{ form.pushTimes }}</el-descriptions-item>
        <el-descriptions-item label="节点ID">
          {{ form.bussNodeId }}</el-descriptions-item>
        <el-descriptions-item label="节点名称">
          {{ form.bussNodeName }}</el-descriptions-item>
        <el-descriptions-item label="userCode">{{ form.userCode }}</el-descriptions-item>
        <el-descriptions-item label="approverDesc">{{ form.approverDesc }}</el-descriptions-item>
        <el-descriptions-item label="operator">{{ form.operator }}</el-descriptions-item>
        <el-descriptions-item label="authorizer">{{ form.authorizer }}</el-descriptions-item>
        <el-descriptions-item label="authorizer">{{ form.authorizer }}</el-descriptions-item>
        <el-descriptions-item label="审批结果">{{ form.approveRes }}</el-descriptions-item>
        <el-descriptions-item label="审批意见">{{ form.approveComment }}</el-descriptions-item>
        <el-descriptions-item label="任务创建时间">{{
            form.taskDate
          }}</el-descriptions-item>
        <el-descriptions-item label="审批时间">{{ form.approveTime }}</el-descriptions-item>
        <el-descriptions-item label="来源系统">{{ form.sourceSystem }}</el-descriptions-item>
        <el-descriptions-item label="是否FOC节点">{{
            form.isFoc
          }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ form.remark }}</el-descriptions-item>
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


    <!--页面模板配置zhu-->
    <vxe-modal
        v-model="showLayoutSetZhu"
        title="配置页面布局模板"
        width="500"
        min-width="500"
        resize
        show-zoom
        esc-closable
        destroy-on-close
    >
      <vxe-form :data="layout" title-width="100" @submit="departmentLayoutZhu">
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
                :data="deptOptionsZhu"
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
        width="800"
        min-width="800"
        height="500"
        min-height="500"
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
        height="330"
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

<script setup name="Turnover">
import {
  listTurnover,
  getTurnover,
  delTurnover,
  addTurnover,
  updateTurnover,
  listTurnoverByNumber
} from '@//api/work/turnover'
import { listAllWorkDocumenMdata } from '@//api/work/WorkDocumenMdata'

import { listAllDesc } from '@/api/work/desc'
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from 'vuedraggable'

import { getlayout, saveLayoutDept, saveLayoutPersonal } from '@//api/system/layout'
import { getCurrentInstance, nextTick, onMounted, reactive, ref, toRefs } from 'vue'
import { getDept, listDept } from '@//api/system/dept'
import { getToken } from '@//utils/auth'
import {
  listEpmpending, listturnover
} from '@//api/work/epmpending'
const { proxy } = getCurrentInstance()
// eslint-disable-next-line camelcase
const { work_approve_res, epmpending_turnover_fssc_type } = proxy.useDict('work_approve_res', 'epmpending_turnover_fssc_type')
const showSearch1 = ref(false)
const tableRef = ref()
const tableRef1 = ref()
const toolbarRef = ref()
const turnoverList = ref([])
const open = ref(false)
const loading = ref(true)
const loading1 = ref(false)
const showSearch = ref(false)
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref('')
const showDetail = ref(false)
// 显隐列相关配置
const showLayoutSet = ref(false)
const showLayoutSetZhu = ref(false)
// 单据主数据列表
const mDataList = ref()
// 初始化单据主数据列表
function initMDataList() {
  listAllWorkDocumenMdata().then((response) => {
    mDataList.value = response.data
  })
}
// 列信息
const columnList = ref([
  {
    label: '单据号',
    prop: 'documentNumber',
    width: '200',
    visible: true
  },
  {
    label: '推送轮次',
    prop: 'pushTimes',
    width: '200',
    visible: true
  },
  {
    label: '节点ID',
    prop: 'bussNodeId',
    width: '100',
    visible: true
  },
  {
    label: '节点名称',
    prop: 'bussNodeName',
    width: '200',
    visible: true
  },
  {
    label: '原审批人',
    prop: 'operator',
    width: '200',
    visible: true
  },
  {
    label: '新审批人',
    prop: 'userCode',
    width: '200',
    visible: true
  },
  {
    label: '审批人',
    prop: 'approverDesc',
    width: '200',
    visible: true
  },
  {
    label: '授权人',
    prop: 'authorizer',
    width: '200',
    visible: true
  },
  {
    label: '操作人',
    prop: 'createBy',
    width: '200',
    visible: true
  },
  {
    label: '审批结果',
    prop: 'approveRes',
    width: '150',
    visible: true
  },
  {
    label: '审批意见',
    prop: 'approveComment',
    width: '200',
    visible: true
  },
  {
    label: '任务创建时间',
    prop: 'taskDate',
    width: '200',
    visible: true
  },
  {
    label: '打开时间',
    prop: 'startTime',
    width: '200',
    visible: true
  },
  {
    label: '任务完成时间',
    prop: 'approveTime',
    width: '200',
    visible: true
  },
  {
    label: '任务创建方式',
    prop: 'fsscType',
    width: '200',
    visible: true
  },
  {
    label: '来源系统',
    prop: 'sourceSystem',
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
  url: `${import.meta.env.VITE_APP_BASE_API}/work/EpmpendingTurnover/importData`
})
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    epmpendingId: null,
    documentNumber: null,
    pushTimes: null,
    bussNodeId: null,
    bussNodeName: null,
    userCode: null,
    approver: null,
    approverDesc: null,
    operator: null,
    authorizer: null,
    createBy: null,
    approveRes: null,
    approveComment: null,
    taskDate: null,
    approveTime: null,
    startTime: null,
    sourceSystem: null,
    isFoc: null,
    isDeleted: null,
    version: null,
    bussNodeList: [],
    fsscType: null,
    bussNodeDesc: null,
  },
  formRules: {}
})
const { queryParams, form, formRules } = toRefs(data)
const single1 = ref(true)
const multiple1 = ref(true)
const total1 = ref(0)
const epmpendingList1 = ref([])
const defaultColumnList1 = [
    {
        label: '公司',
        prop: 'companyCode',
        width: '200',
        visible: true
    },
    {
    label: '单据号',
    prop: 'documentNumber',
    width: '200',
    visible: true
  },
    {
        label: '前置单据号',
        prop: 'preFormNo',
        width: '200',
        visible: true
    },
  {
    label: '单据类型',
    prop: 'documentTypeCode',
    width: '150',
    visible: true
  },
  {
    label: '流程类型',
    prop: 'processType',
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
    prop: 'costTypeDesc',
    width: '200',
    visible: true
  },
  {
    label: '事由',
    prop: 'reason',
    width: '500',
    visible: true
  },
  {
    label: '提单人',
    prop: 'submitterDesc',
    width: '150',
    visible: true
  },
  {
    label: '提单时间',
    prop: 'applyDate',
    width: '200',
    visible: true
  },
  {
    label: '流入FOC时间',
    prop: 'createTime',
    width: '200',
    visible: true
  },
  {
    label: '收款方名称',
    prop: 'payee',
    width: '200',
    visible: true
  },
  {
    label: '金额',
    prop: 'totalAmout',
    width: '200',
    visible: true
  }
]
const columnList1 = ref([])
const showSortModalZhu = ref(false)
function initLayout1() {
  getlayout('work_epmpending_my_work_pending').then((res) => {
    // 查询到了用户自定义布局
    if (res.msg !== null && res.msg !== undefined) {
      // 将布局json赋值给checkedColumnList
      const list = JSON.parse(res.msg)
      // 列配置同步：新增、修改（遍历defaultColumnList）
      defaultColumnList1.forEach((value) =>{
        // 新增：不存在，则在list后面追加
        if (list.some((item) => item.label === value.label) === false) {
          // 这里用深拷贝
          list.push(JSON.parse(JSON.stringify(value)))
        }
        // 修改：存在且prop不同
        else {
          const currentList1 = list.find((item) => item.label === value.label)
          if (currentList1 && currentList1.prop !== value.prop){
            currentList1.prop = value.prop
          }
        }
      })
      // 列配置同步：删除
      list.forEach((value, index) => {
        if(defaultColumnList1.some((item) => item.label === value.label) === false){
          list.splice(index, 1)
        }
      })
      columnList1.value = list
    } else {
      // 这里用深拷贝
      columnList1.value = JSON.parse(JSON.stringify(defaultColumnList1))
    }
    // 未查询到用户自定义布局，用原始布局即可
    initColumnSortzhu()
  })
}

function onClickSortZhu() {
  showSortModalZhu.value = true
}
// 搜索按钮操作
function handleQuery1() {
  queryParams1.value.pageNum = 1
  getList1()
}
function getList1() {
  loading1.value = true
  // 重刷一遍single和multiple
  resetSingleMultiple()
  // 清空表格选择框
  clearSelected1()
  listturnover(queryParams1.value).then((response) => {
    if (response.rows.length > 0) {
      queryParams.value.documentNumber =response.rows[0].documentNumber
      getList()
    }
    epmpendingList1.value = response.rows
    loading1.value = false
    total1.value = response.total
  })
}
// 表格选中事件
const checkedRows1 = ref([])
function checkboxChange1() {
  checkedRows1.value = tableRef1.value.getCheckboxRecords()
  single1.value = checkedRows1.value.length !== 1
  multiple1.value = !checkedRows1.value.length
}
function selectAllCheckboxChange1(checked) {
  checkedRows1.value = checked.records
  single1.value = checkedRows1.value.length !== 1
  multiple1.value = !checkedRows1.value.length
}
function resetSingleMultiple() {
  single1.value = true
  multiple1.value = true
}
// 重置按钮操作
function resetQuery1() {
  queryParams1.value = {
    pageNum: 1,
    pageSize: 20,
    documentNumber: null,
    documentType: null,
    documentTypeCode: null,
    documentLevel: null,
    pushTimes: null,
    businessType: null,
    businessTypeDesc: null,
    processType: null,
    peocessTypeDesc: null,
    costType: null,
    costTypeDesc: null,
    reason: null,
    applicant: null,
    applicantDesc: null,
    submitter: null,
    submitter_desc: null,
    applyDate: null,
    taskDate: null,
    companyCode: null,
    companyDesc: null,
    totalAmout: null,
    isCvm1: null,
    isCvm2: null,
    payee: null,
    version: null,
    isDeleted: null,
    // 到达任务池时间范围查找
    taskDateRange: []
  }
  queryParams1.value.pageNum = 1
  queryParams.value.pageNum = 1
  epmpendingList1.value = []
  total1.value=0
  total.value=0
  turnoverList.value = []
}
const clearSelected1 = (column) => {
  // 清空选择框
  try {
    column.options[0].data = ''
  } catch (e) {
  }
  tableRef1.value.clearCheckboxRow()
}
const data1 = reactive({
  form1: {},
  queryParams1: {
    pageNum: 1,
    pageSize: 20,
    allPass: null,
    documentScore: null,
    documentRuleEngine: null,
    documentTypeCode: null,
    documentSpilitId: null,
    documentDocuParam: null,
    documentPendingParam: null,
    documentNumber: null,
      preFormNo:null,
    sourceDocumentNumber: null,
    documentType: null,
    pushTimes: null,
    documentLevel: null,
    documentRisk: null,
    businessType: null,
    businessTypeDesc: null,
    processType: null,
    peocessTypeDesc: null,
    costType: null,
    costTypeDesc: null,
    pendingDay: null,
    reason: null,
    applicant: null,
    applyDate: null,
    taskDate: null,
    currentNode: null,
    currentNodeId: null,
    instanceFirst: null,
    instanceSecond: null,
    instanceReject: null,
    companyCode: null,
    companyDesc: null,
    sellOrg: null,
    groupName: null,
    businessDept: null,
    clientName: null,
    systemCode: null,
    source: null,
    taskName: null,
    totalAmout: null,
    payee: null,
    taskType: null,
    ownerId: null,
    billFlag: null,
    ownerFlag: null,
    applicantLevel: null,
    isCvm1: null,
    isCvm2: null,
    resultCvm1: null,
    resultCvm2: null,
    isResubmit: null,
    isEpmTaskPool: null,
    originAttachmentUrl: null,
    originImageUrl: null,
    isAgainValid: null,
    opinionScore: null,
    opinionScoreValid: null,
    isAgainApproval: null,
    version: null,
    isDeleted: null,
    // 到达任务池时间范围查找
    taskDateRange: []
  },
  formRules1: {
    ownerFlag: [{ required: true, message: '单据状态：0是正常的，9是驳回不能为空' }]
  }
})
const { queryParams1, form1, formRules1 } = toRefs(data1)
/**
 * 方法
 */
onMounted(() => {
  // 初始化自定义布局
  initLayout()
  initLayout1()
  // 初始化岗位下拉列表
  initPostionDescList()

  initMDataList()
  loading.value = false
})

nextTick(() => {
  // 将表格和工具栏进行关联
  const $table = tableRef.value
  const $toolbar = toolbarRef.value
  if ($table && $toolbar) {
    $table.connect($toolbar)
  }
})

// 初始化下拉列表
const descList = ref()
function initPostionDescList() {
  listAllDesc().then((response) => {
    descList.value = response.data
    console.log(descList.value)
  })
}

// 表格选中事件
const checkedRows = ref([])
function checkboxChange() {
  checkedRows.value = tableRef.value.getCheckboxRecords()
  single.value = checkedRows.value.length !== 1
  multiple.value = !checkedRows.value.length
}
function selectAllCheckboxChange(checked) {
  checkedRows.value = checked.records
  single.value = checkedRows.value.length !== 1
  multiple.value = !checkedRows.value.length
}
// 初始化页面布局
function initLayout() {
  getlayout('work_turnover').then((res) => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), 'work_turnover')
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

// 格式化金额，添加千分符并保留小数点后两位
function formatAmount(row, column, cellValue) {
  if (row.cellValue !== null && row.cellValue !== undefined) {
    // 尝试将 cellValue 转换为数字
    const numericValue = parseFloat(row.cellValue);
    console.log('numericValue:', numericValue);  // 调试信息
    if (!isNaN(row.cellValue)) {
      if(Number.isInteger(row.cellValue)){
        return row.cellValue.toLocaleString('en-US');
      }
      return row.cellValue.toLocaleString('en-US', { style: 'decimal', minimumFractionDigits: 2, maximumFractionDigits: 2 });
    }
  }
  return '';
}

function personalLayoutZhu() {
  saveLayoutPersonal(JSON.stringify(columnList1.value), 'work_epmpending_my_work_pending')
      .then(() => {
        VXETable.modal.message({ content: '个人布局保存成功', status: 'success' })
        showLayoutSetZhu.value = false
      })
      .catch((error) => {
        // 提交失败后，建议用confirm框提示
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
  initColumnSortZhu()
}

// 重置页面布局
function resetLayoutZhu() {
  delLayoutPerson('work_epmpending_my_work_pending')
      .then(() => {
        VXETable.modal.message({ status: 'success', content: '重置成功' })
        initLayout1()
      })
      .catch((error) => {
        VXETable.modal.confirm({ status: 'error', error })
      })
}
// 部门级别布局
const deptOptions = ref([])
const layout = reactive({
  // 布局模板对应的部门
  layoutDeptId: null
})
const cellClickEvent = ({ row, column }) => {
  queryParams.value.documentNumber = row.documentNumber
  getTurnoverList()
}

function handleLayoutSet() {
  showLayoutSet.value = true
  listDept().then((response) => {
    deptOptions.value = proxy.handleTree(response.data, 'deptId')
  })
}

const deptOptionsZhu = ref([])
function handleLayoutSetZhu() {
  showLayoutSetZhu.value = true
  listDept().then((response) => {
    deptOptionsZhu.value = proxy.handleTree(response.data, 'deptId')
  })
}
function departmentLayout() {
  getDept(layout.layoutDeptId).then((res) => {
    VXETable.modal.confirm(`模板配置层级为 ${res.data.deptName}`).then(() => {
      // 发送配置到后端
      saveLayoutDept(JSON.stringify(columnList1.value), 'work_epmpending_my_work_pending', layout.layoutDeptId)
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
  initColumnSortZhu()
}

function departmentLayoutZhu() {
  getDept(layout.layoutDeptId).then((res) => {
    VXETable.modal.confirm(`模板配置层级为 ${res.data.deptName}`).then(() => {
      // 发送配置到后端
      saveLayoutDept(JSON.stringify(columnList.value), 'work_turnover', layout.layoutDeptId)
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

const getEendZhu = () => {
  loading1.value = true
  // console.log(columnList.value);
  loading1.value = false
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

const clearSelected = (column) => {
  // 清空选择框
  try {
    column.options[0].data = ''
  } catch (e) {
  }
  tableRef.value.clearCheckboxRow()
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
const groupAZ = ref({
  name: 'site',
  pull: true, // 可以拖入
  put: true // 可以拖出
})
const groupBZ = ref({
  name: 'site',
  pull: true,
  put: true
})
const showSortModal = ref(false)
const columnSortList = ref([])
const selectColumnSortList = ref([])
const columnSortListZhu = ref([])
const selectColumnSortListZhu = ref([])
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

function initColumnSortzhu() {
  columnSortListZhu.value = []
  columnList1.value.forEach((item) => {
    if (item.visible === true) {
      columnSortListZhu.value.push({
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

function setSortZhu() {
  const $table = tableRef.value
  const sortList = []
  // 清除之前排序状态
  $table.clearSort()
  // 设置排序
  selectColumnSortListZhu.value.forEach((item) => {
    sortList.push({
      field: item.column.prop,
      order: item.sort ? 'asc' : 'desc'
    })
  })
  // console.log('sortList', sortList)
  $table.sort(sortList)
  showSortModalZhu.value = false
}

// 查询列表
function getList() {
  loading.value = true
  listTurnover(queryParams.value).then((response) => {
    turnoverList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

// 查询审批记录列表
function getTurnoverList() {
  loading.value = true
  listTurnoverByNumber(queryParams.value.documentNumber).then((response) => {
    turnoverList.value = response.data
    total.value = response.total
    loading.value = false
  })
}
// 表单重置
function reset() {
  form.value = {
    id: null,
    epmpendingId: null,
    documentNumber: null,
    bussNodeName: null,
    approver: null,
    approverDesc: null,
    authorizer: null,
    approveRes: null,
    userCode: null,
    approveComment: null,
    taskDate: null,
    approveTime: null,
    sourceSystem: null,
    isFoc: null,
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
  title.value = '添加EPM作业代办审批记录'
}
// 修改按钮操作
function handleUpdate(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getTurnover(id).then((response) => {
    form.value = response.data
    open.value = true
    title.value = '修改EPM作业代办审批记录'
  })
}
// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    updateTurnover(form.value)
        .then(() => {
          VXETable.modal.message({ content: '修改成功', status: 'success' })
          open.value = false
          getList()
          submitLoading.value = false
        })
        .catch((error) => {
          VXETable.modal.confirm({ content: error, status: 'error' })
          submitLoading.value = false
        })
  } else {
    addTurnover(form.value)
        .then(() => {
          VXETable.modal.message({ content: '新增成功', status: 'success' })
          open.value = false
          getList()
          submitLoading.value = false
        })
        .catch((error) => {
          VXETable.modal.confirm({ content: error, status: 'error' })
          submitLoading.value = false
        })
  }
}

// 删除按钮操作
function handleDelete(row) {
  const ids = row.id || checkedRows.value.map((item) => item.id)
  VXETable.modal
      .confirm('是否确认删除')
      .then(function () {
        return delTurnover(ids)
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
      'work/EpmpendingTurnover/export',
      {
        ...queryParams.value
      },
      `审批记录_${new Date().getTime()}.xlsx`
  )
}

// 导出主表按钮操作
function handleExportZhu() {
  proxy.download(
      'work/epmpending/exportTurn',
      {
        ...queryParams1.value
      },
      `单据信息_${new Date().getTime()}.xlsx`
  )
}

// 查看详情
function onOpenDetail(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getTurnover(id).then((response) => {
    form.value = response.data
    showDetail.value = true
  })
}

// 导入按钮操作
function handleImport() {
  upload.title = 'EPM作业代办审批记录导入'
  upload.open = true
}
// 下载模板操作
function importTemplate() {
  proxy.download(
      'work/turnover/importTemplate',
      {},
      `Turnover_template_${new Date().getTime()}.xlsx`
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
  const windowHeight = window.innerHeight;
  // 偏移量，即需要减去的像素值
  const offset = 250;
  //转换为字符串，并添加单位 'px'，将
  tableHeight.value = `${windowHeight - offset}px`;
  //打印高度
  console.log(tableHeight.value);
}

onMounted(() => {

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

<style lang="scss" scoped>
.common-card {
  margin-bottom: 20px;
  border: 0px;
  border-radius: 10px;
  padding: 10px;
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
/* 滚动条样式 */

.pagination-info {
  margin-top: 10px;
  text-align: right; /* 将文本对齐方式改为右对齐 */
  font-size: 15px; /* 缩小字体 */
  color: #606266;
}
</style>
