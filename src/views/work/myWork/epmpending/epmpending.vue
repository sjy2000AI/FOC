<template>
    <div style="width: 100%;text-align: center" v-if="!qrInfoResp">
        <div class="qr-container">
            <div class="qrcode-container">
                <div class="qrcode">
                    <img :src="qrInfoRespBase64" alt="支付安全扫码" />
                    <div class="mask" v-if="showMask">
                        <div class="refresh-text">
                            <span>{{ codemsg }}</span>
                            <el-button type="primary" @click="getUserData">请刷新二维码</el-button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
  <div v-if="qrInfoResp">
    <!--查询表单-->
    <vxe-form :data="queryParams" v-show="showSearch" title-align="right" title-width="120" @submit="handleQuery" @reset="resetQuery">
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
      <vxe-form-item title="优先级" field="documentLevel" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.documentLevel"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="单据风险等级" field="documentRisk" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.documentRisk"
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
      <vxe-form-item title="流程类型" field="processType" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.processType"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="超期天数" field="pendingDay" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.pendingDay"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="费用(投入)小类" field="costType" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.costType"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="提单人" field="applicant" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.applicant"
                  placeholder="请输入"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="提单日期" field="applyDate" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input v-model="data.applyDate" placeholder="日期选择" type="date"></vxe-input>
        </template>
      </vxe-form-item>
      <vxe-form-item title="到达任务池时间" field="taskDate" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input v-model="data.taskDate" placeholder="日期选择" type="date"></vxe-input>
        </template>
      </vxe-form-item>
      <vxe-form-item align="center" :span="24">
        <template #default>
          <vxe-button type="submit" status="primary">搜索</vxe-button>
          <vxe-button type="reset" >重置</vxe-button>
        </template>
      </vxe-form-item>
    </vxe-form>


    <div class="order-statistics">
      <div class="order-count-container">
        <div class="order-count-and-progress">
          <span class="claimable-text">
          <strong>  任务池可认领     (<strong>{{ urgentClaimableCount }}</strong>)  ,  待办任务      (<strong>{{ poolCount }}</strong>,   超期<strong>{{ overdueCount }}</strong>)</strong>
          </span>
          <div class="progress-section">
            <div class="progress-header">
              <span class="progress-header-text"><strong>本日处理量</strong></span>
              <!-- 将这两个图标+文字作为一组元素包裹起来 -->
              <div class="icon-text-group">
                <el-icon class="progress-icon-green"><Clock /></el-icon>
                <span class="progress-header-text small-text">标准单量</span>
              </div>
              <div class="icon-text-group">
                <el-icon class="progress-icon-red"><Clock /></el-icon>
                  <span class="progress-header-text small-text">时间</span>
              </div>
            </div>
            <div class="progress-container">
              <div class="custom-progress">
                <el-progress
                        :percentage="processedPercentage"
                        :show-text="false"
                        :stroke-width="10"
                        color="#4caf50"
                        class="custom-progress-bar"
                />
                <div
                        class="red-progress-bar"
                        :style="{ width: `${currentProgressPercentage}%` }"
                ></div>
                <div
                        class="progress-circle"
                        :style="{ left: `${progressCircleLeft}%` }"
                >
                  <el-icon class="progress-icon"><Clock /></el-icon>
                </div>
                <div
                        class="progress-circle red-circle"
                        :style="{ left: `${currentProgressPercentage}%` }"
                >
                  <el-icon class="progress-icon red-icon"><Clock /></el-icon>
                </div>
              </div>
              <div class="progress-text-container">
                <span class="progress-text"><strong>{{ processedCount }}</strong>/202 标准单</span>
                <span class="progress-text"><strong>{{ currentWorkHours }}</strong>/8 小时</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>



    <!--工具栏-->
    <vxe-toolbar ref="toolbarRef" >
      <template #buttons>
        <el-row :gutter="10" class="mb8" :span="24">
          <!--            <el-col :span="1.5">
                      <el-button
                              type="primary"
                              plain
                              icon="Plus"
                              @click="handleAdd"
                              v-hasPermi="['work:epmpendingflow:add']"
                      >新增</el-button>
                    </el-col>
                    <el-col :span="1.5">
                      <el-button
                              type="success"
                              plain
                              icon="Edit"
                              :disabled="single"
                              @click="handleUpdate"
                              v-hasPermi="['work:epmpendingflow:edit']"
                      >修改</el-button>
                    </el-col>
                    <el-col :span="1.5">
                      <el-button
                              type="danger"
                              plain
                              icon="Delete"
                              :disabled="multiple"
                              @click="handleDelete"
                              v-hasPermi="['work:epmpendingflow:remove']"
                      >删除</el-button>
                    </el-col>-->
          <el-col :span="1.5">
            <el-button
                    type="primary"
                    plain
                    icon="WindPower"
                    @click="onClaimDoc"
                    :loading="claimLoading"
            >认领单据</el-button>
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
        <!--          <el-tooltip effect="dark" :content="'导入'" placement="top">
                  <vxe-button
                          class="tool-item"
                          circle
                          icon="vxe-icon-upload"
                          @click="handleImport"
                          v-hasPermi="['work:epmpendingflow:import']"
                  />
                </el-tooltip>-->
        <!--导出-->
        <el-tooltip effect="dark" :content="'导出'" placement="top">
          <vxe-button
                  class="tool-item"
                  circle
                  icon="vxe-icon-download"
                  @click="handleExport"
                  v-hasPermi="['work:epmpendingflow:export']"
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
                      <el-icon><Rank/></el-icon>
                    </el-col>
                    <el-col :span="22">
                      <vxe-checkbox v-model="element.visible" :content="element.label"
                                    size="default" :checked-value="true" :unchecked-value="false"
                                    class="checkbox_item"></vxe-checkbox>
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
            border round show-overflow
            size="small"
            :height="tableHeight"
            ref="tableRef"
            align="center"
            :loading="loading"
            :data="epmpendingflowList"
            :sort-config="{multiple: true, trigger:'cell', chronological:true}"
            :column-config="{resizable:true, isHover:true}"
            :row-config="{isCurrent:true}"
            :scroll-y="{enabled: true}"
            :edit-config="{trigger: 'click', mode: 'cell', showStatus:true}"
            keep-source
            @edit-closed="editClosedEvent"
            @checkbox-change="checkboxChange"
            @checkbox-all="selectAllCheckboxChange"
            class="mytable-scrollbar">
      <vxe-column type="checkbox" width="50" fixed="left"></vxe-column>
      <vxe-column type="seq" width="50" fixed="left"></vxe-column>
      <template v-for="column of columnList">
        <vxe-column
                v-if="column.prop === 'documentNumber'"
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
          <template #default="{row}">
            <router-link :to="`/work/audit-result/index/${row.pushTimes}/${row.documentNumber}/${row.isCvm1}/${row.isCvm2}/0`" class="link-type">
              <span>{{ row.documentNumber }}</span>
            </router-link>
          </template>
        </vxe-column>
        <vxe-column
                v-else-if="column.prop === 'documentLevel'"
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
          <template #default="{row}">
            <el-rate v-model="row.documentLevel" disabled :max="5"/>
          </template>
        </vxe-column>
        <vxe-column
                v-else-if="column.prop === 'documentRisk'"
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
          <template #default="{row}">
            <vxe-icon v-if="row.documentRisk === '高'" name="dot" status="danger" roll></vxe-icon>
            <vxe-icon v-else-if="row.documentRisk === '中'" name="dot" status="warning" roll></vxe-icon>
            <vxe-icon v-else-if="row.documentRisk === '低'" name="dot" status="success" roll></vxe-icon>
            <span>{{row.documentRisk}}</span>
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
          <template #default="{row}">
            <span>{{(row.processType?row.processType:'')+'-'+(row.peocessTypeDesc?row.peocessTypeDesc:'')}}</span>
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
          <template #default="{row}">
            <span>{{(row.businessType?row.businessType:'')+'-'+(row.businessTypeDesc?row.businessTypeDesc:'')}}</span>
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
          <template #default="{row}">
            <span>{{(row.companyCode?row.companyCode:'')+'-'+(row.companyDesc?row.companyDesc:'')}}</span>
          </template>
        </vxe-column>
        <vxe-column
                v-else-if="column.prop === 'remark'"
                :field="column.prop"
                :title="column.label"
                :width="column.width"
                :visible="column.visible"
                :filters="filterOptions"
                :filter-method="filterMethod"
                :filter-reset-method="clearSelected"
                align="center"
                sortable
                :edit-render="{}"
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
          <template #edit="{ row }">
            <vxe-input v-model="row.remark" type="text"></vxe-input>
          </template>
        </vxe-column>
        <vxe-column
                v-else-if="column.prop === 'applicantDesc'"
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
            <span v-if="row.applicantDesc">{{ row.applicantDesc }}</span>
            <span v-else>{{ row.applicant }}</span>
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
            :page-sizes="[20,50,100,500,1000,5000,10000]"
            :layouts="['Home', 'PrevJump', 'PrevPage', 'JumpNumber', 'NextPage', 'NextJump', 'End', 'Sizes', 'FullJump', 'Total']">
    </vxe-pager>

    <!-- 添加或修改对话框 -->
    <vxe-modal v-model="open" :title="title" width="800" min-width="800" min-height="500"
               :loading="submitLoading" resize destroy-on-close>
      <template #default>
        <vxe-form :data="form" :rules="formRules" title-align="right" title-width="100" @submit="submitForm">
          <vxe-form-item field="biller" title="${comment}" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.biller" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="documentTypeCode" title="${comment}" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.documentTypeCode" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="documentNumber" title="单据号" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.documentNumber" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="documentDocuParam" title="${comment}" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.documentDocuParam" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="documentPendingParam" title="${comment}" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.documentPendingParam" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="documentType" title="单据类型" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.documentType" placeholder="请选择" clearable>
                <vxe-option label="请选择字典生成" value="" />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="pushTimes" title="推送次数" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.pushTimes" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="documentLevel" title="优先级" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.documentLevel" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="documentRisk" title="单据风险等级" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.documentRisk" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="businessType" title="业务类型" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.businessType" placeholder="请选择" clearable>
                <vxe-option label="请选择字典生成" value="" />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="processType" title="流程类型" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.processType" placeholder="请选择" clearable>
                <vxe-option label="请选择字典生成" value="" />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="pendingDay" title="超期天数" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.pendingDay" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="costType" title="费用【投入】小类" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.costType" placeholder="请选择" clearable>
                <vxe-option label="请选择字典生成" value="" />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="reason" title="事由" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.reason" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="applicant" title="申请人" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.applicant" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="applyDate" title="申请日期【提单】" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.applyDate" placeholder="日期选择" type="date"></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item field="taskDate" title="到达任务池时间" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.taskDate" placeholder="日期选择" type="date"></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item field="currentNode" title="当前节点" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.currentNode" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="currentNodeId" title="当前节点数字" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.currentNodeId" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="instanceFirst" title="一审" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.instanceFirst" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="instanceSecond" title="二审" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.instanceSecond" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="instanceReject" title="退单" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.instanceReject" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="companyCode" title="单据所属公司代码" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.companyCode" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="companyDesc" title="公司描述" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.companyDesc" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="groupName" title="集团" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.groupName" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="businessDept" title="事业部" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.businessDept" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="clientName" title="客户名称" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.clientName" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="systemCode" title="系统" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.systemCode" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="source" title="来源系统" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.source" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="taskName" title="任务名称" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.taskName" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="totalAmout" title="金额" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.totalAmout" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="payee" title="收款方名称" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.payee" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="taskType" title="任务类型 1 epm作业" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.taskType" placeholder="请选择" clearable>
                <vxe-option label="请选择字典生成" value="" />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="postDesc" title="认领岗位描述" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.postDesc" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="ownerId" title="认领者id" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.ownerId" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="billFlag" title="流转表 bill_flag 单据状态 0被认领进入待办流转表， 8是审核结束，9是被驳回" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.billFlag" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="ownerFlag" title="单据状态：0是正常的，9是驳回, 8是最后一个节点结束" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.ownerFlag" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="sourceDocumentNumber" title="源单据号" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.sourceDocumentNumber" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="sellOrg" title="销售组织" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.sellOrg" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="peocessTypeDesc" title="流程类型描述" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.peocessTypeDesc" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="businessTypeDesc" title="业务类型描述" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.businessTypeDesc" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="costTypeDesc" title="费用" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.costTypeDesc" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="applicantLevel" title="申请人信用等级" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.applicantLevel" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="isCvm1" title="是否走CVM1" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.isCvm1" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="isCvm2" title="是否走cvm2" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.isCvm2" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="resultCvm1" title="CVM1审核结果" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.resultCvm1" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="resultCvm2" title="CVM2审核结果" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.resultCvm2" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="isResubmit" title="是否重提" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.isResubmit" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="isEpmTaskPool" title="是否经过EPM任务池" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.isEpmTaskPool" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="originAttachmentUrl" title="原始附件下载url列表" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-textarea v-model="data.originAttachmentUrl" placeholder="请输入"></vxe-textarea>
            </template>
          </vxe-form-item>
          <vxe-form-item field="originImageUrl" title="原始影像下载url列表" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-textarea v-model="data.originImageUrl" placeholder="请输入"></vxe-textarea>
            </template>
          </vxe-form-item>
          <vxe-form-item field="isAgainValid" title="是否重新计算有效期【1 是 0 否】" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.isAgainValid" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="opinionScore" title="扣分分值" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.opinionScore" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="opinionScoreValid" title="扣分有效期" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.opinionScoreValid" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="isAgainApproval" title="强制重新审批【1 是 0 否】" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.isAgainApproval" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="remark" title="备注" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.remark" placeholder="请输入"/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="version" title="乐观锁版本号" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.version" placeholder="请输入"/>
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
    <vxe-modal v-model="showDetail" title="详细信息" width="1000" min-width="800" height="500" resize show-zoom destroy-on-close>
      <el-descriptions :column="2" border>
        <template #title>
          <span class="drawer-title">详细信息</span>
        </template>
        <el-descriptions-item label="biller">{{form.biller}}</el-descriptions-item>
        <el-descriptions-item label="documentTypeCode">{{form.documentTypeCode}}</el-descriptions-item>
        <el-descriptions-item label="单据号">{{form.documentNumber}}</el-descriptions-item>
        <el-descriptions-item label="documentDocuParam">{{form.documentDocuParam}}</el-descriptions-item>
        <el-descriptions-item label="documentPendingParam">{{form.documentPendingParam}}</el-descriptions-item>
        <el-descriptions-item label="单据类型">{{form.documentType}}</el-descriptions-item>
        <el-descriptions-item label="推送次数">{{form.pushTimes}}</el-descriptions-item>
        <el-descriptions-item label="优先级">{{form.documentLevel}}</el-descriptions-item>
        <el-descriptions-item label="单据风险等级">{{form.documentRisk}}</el-descriptions-item>
        <el-descriptions-item label="业务类型">{{form.businessType}}</el-descriptions-item>
        <el-descriptions-item label="流程类型">{{form.processType}}</el-descriptions-item>
        <el-descriptions-item label="超期天数">{{form.pendingDay}}</el-descriptions-item>
        <el-descriptions-item label="费用【投入】小类">{{form.costType}}</el-descriptions-item>
        <el-descriptions-item label="事由">{{form.reason}}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{form.applicant}}</el-descriptions-item>
        <el-descriptions-item label="申请日期【提单】">{{form.applyDate}}</el-descriptions-item>
        <el-descriptions-item label="到达任务池时间">{{form.taskDate}}</el-descriptions-item>
        <el-descriptions-item label="当前节点">{{form.currentNode}}</el-descriptions-item>
        <el-descriptions-item label="当前节点数字">{{form.currentNodeId}}</el-descriptions-item>
        <el-descriptions-item label="一审">{{form.instanceFirst}}</el-descriptions-item>
        <el-descriptions-item label="二审">{{form.instanceSecond}}</el-descriptions-item>
        <el-descriptions-item label="退单">{{form.instanceReject}}</el-descriptions-item>
        <el-descriptions-item label="单据所属公司代码">{{form.companyCode}}</el-descriptions-item>
        <el-descriptions-item label="公司描述">{{form.companyDesc}}</el-descriptions-item>
        <el-descriptions-item label="集团">{{form.groupName}}</el-descriptions-item>
        <el-descriptions-item label="事业部">{{form.businessDept}}</el-descriptions-item>
        <el-descriptions-item label="客户名称">{{form.clientName}}</el-descriptions-item>
        <el-descriptions-item label="系统">{{form.systemCode}}</el-descriptions-item>
        <el-descriptions-item label="来源系统">{{form.source}}</el-descriptions-item>
        <el-descriptions-item label="任务名称">{{form.taskName}}</el-descriptions-item>
        <el-descriptions-item label="金额">{{form.totalAmout}}</el-descriptions-item>
        <el-descriptions-item label="收款方名称">{{form.payee}}</el-descriptions-item>
        <el-descriptions-item label="任务类型 1 epm作业">{{form.taskType}}</el-descriptions-item>
        <el-descriptions-item label="认领岗位描述">{{form.postDesc}}</el-descriptions-item>
        <el-descriptions-item label="认领者id">{{form.ownerId}}</el-descriptions-item>
        <el-descriptions-item label="流转表 bill_flag ">{{form.billFlag}}</el-descriptions-item>
        <el-descriptions-item label="单据状态 ownerFlag">{{form.ownerFlag}}</el-descriptions-item>
        <el-descriptions-item label="源单据号">{{form.sourceDocumentNumber}}</el-descriptions-item>
        <el-descriptions-item label="销售组织">{{form.sellOrg}}</el-descriptions-item>
        <el-descriptions-item label="流程类型描述">{{form.peocessTypeDesc}}</el-descriptions-item>
        <el-descriptions-item label="业务类型描述">{{form.businessTypeDesc}}</el-descriptions-item>
        <el-descriptions-item label="费用">{{form.costTypeDesc}}</el-descriptions-item>
        <el-descriptions-item label="申请人信用等级">{{form.applicantLevel}}</el-descriptions-item>
        <el-descriptions-item label="是否走CVM1">{{form.isCvm1}}</el-descriptions-item>
        <el-descriptions-item label="是否走cvm2">{{form.isCvm2}}</el-descriptions-item>
        <el-descriptions-item label="CVM1审核结果">{{form.resultCvm1}}</el-descriptions-item>
        <el-descriptions-item label="CVM2审核结果">{{form.resultCvm2}}</el-descriptions-item>
        <el-descriptions-item label="是否重提">{{form.isResubmit}}</el-descriptions-item>
        <el-descriptions-item label="是否经过EPM任务池">{{form.isEpmTaskPool}}</el-descriptions-item>
        <el-descriptions-item label="原始附件下载url列表">{{form.originAttachmentUrl}}</el-descriptions-item>
        <el-descriptions-item label="原始影像下载url列表">{{form.originImageUrl}}</el-descriptions-item>
        <el-descriptions-item label="是否重新计算有效期【1 是 0 否】">{{form.isAgainValid}}</el-descriptions-item>
        <el-descriptions-item label="扣分分值">{{form.opinionScore}}</el-descriptions-item>
        <el-descriptions-item label="扣分有效期">{{form.opinionScoreValid}}</el-descriptions-item>
        <el-descriptions-item label="强制重新审批【1 是 0 否】">{{form.isAgainApproval}}</el-descriptions-item>
        <el-descriptions-item label="备注">{{form.remark}}</el-descriptions-item>
        <el-descriptions-item label="是否删除【1是 0否】">{{form.isDeleted}}</el-descriptions-item>
        <el-descriptions-item label="乐观锁版本号">{{form.version}}</el-descriptions-item>
      </el-descriptions>
    </vxe-modal>

    <!--页面模板配置-->
    <vxe-modal v-model="showLayoutSet" title="配置页面布局模板" width="500" min-width="500" resize show-zoom destroy-on-close>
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
    <vxe-modal v-model="showSortModal" title="排序配置"
               width="700" min-width="700" height="500" min-height="500" destroy-on-close>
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
                    <vxe-switch v-model="element.sort"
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
                    <vxe-switch v-model="element.sort"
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
    <vxe-modal v-model="upload.open" :title="upload.title" width="500" height="330" destroy-on-close>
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

<script setup name="Epmpendingflow">
import {
  listEpmpendingflow,
  getEpmpendingflow,
  delEpmpendingflow,
  addEpmpendingflow,
  updateEpmpendingflow,
  claimDoc,
  updateRemark,
  getCount
} from '@//api/work/epmpendingflow'
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from "vuedraggable";
import { Clock } from '@element-plus/icons-vue';


import { getlayout, saveLayoutDept, saveLayoutPersonal } from "@//api/system/layout"
import { getCurrentInstance, nextTick, onBeforeUnmount, onMounted, reactive, ref, toRefs } from 'vue'
import {getQRcode, verifyQRcode, getViews, getisCfca} from '@//api/work/wraHelper'
import { getDept, listDept } from "@//api/system/dept";
import { getToken } from "@//utils/auth";
import { getUserProfile } from '@//api/system/user'

const { proxy } = getCurrentInstance();
const tableRef = ref();
const toolbarRef = ref();
const epmpendingflowList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(false);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const showDetail = ref(false);
const claimLoading = ref(false);
const userCode=ref('');
const roleGroup=ref('');
const adAccountNo=ref('');
const userName=ref('');
const qrInfoResp=ref(false);
const codemsg=ref('');
const qrInfoRespBase64=ref('');
const qrcode=ref('');
const rcode=ref('');
const showMask = ref(false);
let timer =ref(null);
//可认领急单量
const urgentClaimableCount = ref("");
//已处理单量
const processedCount = ref("");
//可认领单量
const claimableCount = ref("");
//待办任务池X单
const poolCount=ref("");
//超期单量
const overdueCount=ref("");
//进度条百分比
const processedPercentage = ref("");
//红色闹钟应完成工作量百分比
const currentProgressPercentage = ref(0);
// 显隐列相关配置
const showLayoutSet = ref(false);
// 列信息
const columnList = ref([
  {
    label: '备注',
    prop: "remark",
    width: "200",
    visible: true
  },
  {
    label: '单据号',
    prop: "documentNumber",
    width: "200",
    visible: true
  },
  {
    label: '待办天数',
    prop: "pendingDay",
    width: "150",
    visible: true
  },
  {
    label: '超期天数',
    prop: "overdueDay",
    width: "150",
    visible: true
  },
  {
    label: '优先级',
    prop: "documentLevel",
    width: "150",
    visible: true
  },
  {
    label: '单据风险等级',
    prop: "documentRisk",
    width: "150",
    visible: true
  },
  {
    label: '流程类型',
    prop: "processType",
    width: "200",
    visible: true
  },
  {
    label: '业务类型',
    prop: "businessType",
    width: "200",
    visible: true
  },
  {
    label: '提单人',
    prop: "submitterDesc",
    width: "150",
    visible: true
  },
  {
    label: '金额',
    prop: "totalAmout",
    width: "150",
    visible: true
  },
  {
    label: '提单日期',
    prop: "applyDate",
    width: "150",
    visible: true
  },
  {
    label: '单据类型',
    prop: "documentTypeCode",
    width: "150",
    visible: true
  },
  {
    label: '来源系统',
    prop: "source",
    width: "150",
    visible: true
  },
  {
    label: '源单据号',
    prop: "sourceDocumentNumber",
    width: "150",
    visible: true
  },
  {
    label: '公司',
    prop: "companyCode",
    width: "300",
    visible: true
  },
  {
    label: '销售组织',
    prop: "sellOrg",
    width: "150",
    visible: true
  },
  {
    label: '事业部',
    prop: "businessDept",
    width: "150",
    visible: true
  },
  {
    label: '集团',
    prop: "groupName",
    width: "150",
    visible: true
  },
  {
    label: '系统',
    prop: "systemCode",
    width: "150",
    visible: true
  },
  {
    label: '客户名称',
    prop: "clientName",
    width: "150",
    visible: true
  },
  {
    label: '收款方名称',
    prop: "payee",
    width: "300",
    visible: true
  },
  {
    label: '任务创建日期',
    prop: "taskDate",
    width: "150",
    visible: true
  }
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
  url: import.meta.env.VITE_APP_BASE_API + "/work/epmpendingflow/importData"
});

// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    biller: null,
    documentTypeCode: null,
    documentNumber: null,
    documentDocuParam: null,
    documentPendingParam: null,
    documentType: null,
    pushTimes: null,
    documentLevel: null,
    documentRisk: null,
    businessType: null,
    processType: null,
    pendingDay: null,
    overdueDay: null,
    costType: null,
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
    groupName: null,
    businessDept: null,
    clientName: null,
    systemCode: null,
    source: null,
    taskName: null,
    totalAmout: null,
    payee: null,
    taskType: null,
    postDesc: null,
    ownerId: null,
    billFlag: null,
    ownerFlag: null,
    sourceDocumentNumber: null,
    sellOrg: null,
    peocessTypeDesc: null,
    businessTypeDesc: null,
    costTypeDesc: null,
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
    isDeleted: null,
    version: null
  },
  formRules: {
    ownerFlag: [
      { required: true, message: "单据状态：0是正常的，9是驳回, 8是最后一个节点结束不能为空" }
    ],
  }
});
const { queryParams, form, formRules } = toRefs(data);


nextTick(() => {
  // 将表格和工具栏进行关联
  const $table = tableRef.value
  const $toolbar = toolbarRef.value
  if ($table && $toolbar) {
    $table.connect($toolbar)
  }
})

//当前工作小时数
const currentWorkHours = computed(() => {
  const startHour = 8.5; // 8:30 上班
  const endHour = 17.5; // 17:30 下班
  const breakStartHour = 12; // 12:00 开始休息时间
  const breakEndHour = 13; // 13:00 休息结束时间

  const now = new Date();
  const currentHour = now.getHours() + now.getMinutes() / 60;

  let currentWorkHours = 0;

  if (currentHour < startHour) {
    currentWorkHours = 0;
  } else if (currentHour >= endHour) {
    currentWorkHours = endHour - startHour - (breakEndHour - breakStartHour);
  } else if (currentHour >= breakStartHour && currentHour < breakEndHour) {
    currentWorkHours = breakStartHour - startHour;
  } else {
    currentWorkHours = Math.max(0, currentHour - startHour - (currentHour > breakStartHour ? 1 : 0));
  }

  return XEUtils.toFixed(currentWorkHours, 1);
});

// 表格选中事件
const checkedRows = ref([])

function checkboxChange() {
  checkedRows.value = tableRef.value.getCheckboxRecords()
  single.value = checkedRows.value.length !== 1;
  multiple.value = !checkedRows.value.length;
}

function selectAllCheckboxChange(checked) {
  checkedRows.value = checked.records
  single.value = checkedRows.value.length !== 1;
  multiple.value = !checkedRows.value.length;
}

// 初始化页面布局
function initLayout() {
  getlayout("work_epmpending_my").then(res => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), "work_epmpending_my").then((res) => {
    VXETable.modal.message({ content: '个人布局保存成功', status: 'success' })
    showLayoutSet.value = false;
  }).catch((error) => {
    // 提交失败后，建议用confirm框提示
    VXETable.modal.confirm({ content: error, status: 'error' })
  })
  initColumnSort();

}

// 计算闹钟图标的 left 位置
const progressCircleLeft = computed(() => {
  return processedPercentage.value;
});
// 部门级别布局
const deptOptions = ref([]);
const layout = reactive({
  //布局模板对应的部门
  layoutDeptId: null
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
      saveLayoutDept(JSON.stringify(columnList.value), "work_epmpending_my", layout.layoutDeptId).then((res) => {
        VXETable.modal.message({ content: '部门布局保存成功', status: 'success' })
        showLayoutSet.value = false;
      }).catch((error) => {
        // 提交失败后，建议用confirm框提示
        VXETable.modal.confirm({ content: error, status: 'error' })
        showLayoutSet.value = false;
      })
    })
  })
  initColumnSort();

}

// 列顺序拖拽后的事件
const getEend = (e) => {
  loading.value = true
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
    option.checked = true
    // 修改条件之后，需要手动调用 updateData 处理表格数据
    $table.updateData()
  }
}

// 集中排序功能
const groupA = ref({
  name: 'site',
  pull: true, //可以拖入
  put: true//可以拖出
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
  showSortModal.value = true;
}

function initColumnSort() {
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
function setSort() {
  const $table = tableRef.value;
  let sortList = []
  // 清除之前排序状态
  $table.clearSort()
  // 设置排序
  selectColumnSortList.value.forEach(item => {
    sortList.push({
      field: item.column.prop,
      order: item.sort ? 'asc' : 'desc'
    })
  })
  $table.sort(sortList)
  showSortModal.value = false
}

// 查询列表（后端已排除流程类型 S02 的单据）
function getList() {
  loading.value = true;
  listEpmpendingflow(queryParams.value).then(response => {
    epmpendingflowList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
  //取单量
  getCount().then((response) => {
    urgentClaimableCount.value=response.data.urgentClaimableCount
    processedCount.value=response.data.processedCount
    //本日完成单量同理也保留一位小数
    processedCount.value = XEUtils.toFixed(processedCount.value, 1);
    claimableCount.value=response.data.claimableCount
    poolCount.value=response.data.poolCount
    overdueCount.value=response.data.overdueCount
    processedPercentage.value=Math.min((processedCount.value / 202) * 100, 100)
  })
}

// 取消按钮
function cancel() {
  open.value = false;
  reset();
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    billno: null,
    biller: null,
    documentTypeCode: null,
    documentNumber: null,
    documentDocuParam: null,
    documentPendingParam: null,
    documentType: null,
    pushTimes: null,
    documentLevel: null,
    documentRisk: null,
    businessType: null,
    processType: null,
    pendingDay: null,
    overdueDay: null,
    costType: null,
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
    groupName: null,
    businessDept: null,
    clientName: null,
    systemCode: null,
    source: null,
    taskName: null,
    totalAmout: null,
    payee: null,
    taskType: null,
    postDesc: null,
    ownerId: null,
    billFlag: null,
    ownerFlag: null,
    sourceDocumentNumber: null,
    sellOrg: null,
    peocessTypeDesc: null,
    businessTypeDesc: null,
    costTypeDesc: null,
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
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    remark: null,
    isDeleted: null,
    version: null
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
  title.value = "添加EPM作业待办";
}

// 修改按钮操作
function handleUpdate(row) {
  reset();
  const id = row.id || checkedRows.value.map(item => item.id)
  getEpmpendingflow(id).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "修改EPM作业待办";
  });
}

//计算应完成工作量百分比
function calculateCurrentProgress() {
  const startHour = 8.5; // 8:30 上班
  const endHour = 17.5; // 17:30 下班
  const breakStartHour = 12; // 12:00 开始休息时间
  const breakEndHour = 13; // 13:00 休息结束时间

  const now = new Date();
  const currentHour = now.getHours() + now.getMinutes() / 60;

  let totalWorkMinutes = (endHour - startHour - (breakEndHour - breakStartHour)) * 60;
  let currentWorkMinutes = 0;

  if (currentHour < startHour) {
    currentWorkMinutes = 0;
  } else if (currentHour >= endHour) {
    currentWorkMinutes = totalWorkMinutes;
  } else if (currentHour >= breakStartHour && currentHour < breakEndHour) {
    currentWorkMinutes = (breakStartHour - startHour) * 60;
  } else {
    currentWorkMinutes = Math.max(0, (currentHour - startHour - (currentHour > breakStartHour ? 1 : 0)) * 60);
  }

  currentProgressPercentage.value = (currentWorkMinutes / totalWorkMinutes) * 100;
}
// 表单提交功能
const submitLoading = ref()

function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    updateEpmpendingflow(form.value).then(response => {
      VXETable.modal.message({ content: "修改成功", status: 'success' });
      open.value = false;
      getList();
    }).catch((error) => {
      VXETable.modal.confirm({ content: error, status: 'error' });
    })
  } else {
    addEpmpendingflow(form.value).then(response => {
      VXETable.modal.message({ content: "新增成功", status: 'success' });
      open.value = false;
      getList();
    }).catch((error) => {
      VXETable.modal.confirm({ content: error, status: 'error' });
    })
  }
}

// 删除按钮操作
function handleDelete(row) {
  const ids = row.id || checkedRows.value.map(item => item.id);
  VXETable.modal.confirm('是否确认删除').then(function() {
    return delEpmpendingflow(ids);
  }).then(() => {
    getList();
    VXETable.modal.message({ content: "删除成功", status: 'success' });
  }).catch((error) => {
    VXETable.modal.confirm({ content: error, status: 'error' });
  });
}

// 导出按钮操作
function handleExport() {
  proxy.download('work/epmpendingflow/export', {
    ...queryParams.value
  }, `EPM作业待办_${new Date().getTime()}.xlsx`)
}

// 查看详情
function onOpenDetail(row) {
  reset();
  const id = row.id || checkedRows.value.map(item => item.id)
  getEpmpendingflow(id).then(response => {
    form.value = response.data;
    showDetail.value = true;
  });
}

// 获取用户信息
async function getUserData() {
  getUserProfile().then((response) => {
      showMask.value = false;
    // 取得当前用户的userCode
    userCode.value = response.data.userCode
    adAccountNo.value = response.data.userName
    userName.value= response.data.nickName
     getisCfca( userCode.value).then((response)=>{
       const isUserExists = response.data
       console.log("isUserExists",isUserExists)
       if (isUserExists>0) {
         //判断是否要去拿二维码111
         console.log("存在的")
         getQRcode(adAccountNo.value, userName.value).then((response) => {
           if(response.data == "506") {
             qrInfoResp.value=true
             return;
           }
           qrInfoRespBase64.value=response.base64
           qrInfoResp.value=false
           qrcode.value=response.data
           localStorage.setItem("qrCode",response.data)
           console.log("responseCode",response)
           // 启动定时器
           if (timer.value) {
             clearInterval(timer.value);
           }
           timer.value = setInterval(getverifyQRcodeStatus, 3000);
         })
       }else{
         qrInfoResp.value=true
       }
     })
  })
}

// 导入按钮操作
function handleImport() {
  upload.title = "EPM作业待办导入";
  upload.open = true;
}

// 下载模板操作
function importTemplate() {
  proxy.download("work/epmpendingflow/importTemplate", {}, `Epmpendingflow_template_${new Date().getTime()}.xlsx`);
}

// 文件上传中处理
const handleFileUploadProgress = (event, file, fileList) => {
  upload.isUploading = true;
}
// 文件上传成功处理
const handleFileSuccess = (response, file, fileList) => {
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

// 认领单据
function onClaimDoc() {
  claimLoading.value = true
  claimDoc({ process_type: 'S01' }).then((response) => {
    VXETable.modal.message({ content: "认领单据成功", status: "success" })
    claimLoading.value = false
    getList().then((response) => {
      $grid.reloadData(response)
    })
  }).catch(() => {
    claimLoading.value = false
  })
}

// 格式化金额，添加千分符并保留小数点后两位
function formatAmount(row, column, cellValue) {
  if (row.cellValue !== null && row.cellValue !== undefined) {
    // 尝试将 cellValue 转换为数字
    const numericValue = parseFloat(row.cellValue);
    if (!isNaN(row.cellValue)) {
      if (Number.isInteger(row.cellValue)) {
        return row.cellValue.toLocaleString('en-US');
      }
      return row.cellValue.toLocaleString('en-US', {
        style: 'decimal',
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
      });
    }
  }
  return '';
}


// 实时保存
const editClosedEvent = ({ row, column }) => {
  const $table = tableRef.value
  if ($table) {
    const field = column.field
    const cellValue = row[field]
    // 判断单元格值是否被修改
    if ($table.isUpdateByRow(row, field)) {
      // 提交修改的备注内容
      const requestBody = {
        documentNumber: row.documentNumber,
        pushTimes: row.pushTimes,
        remark: row.remark
      }
      updateRemark(requestBody).then(() => {
        VXETable.modal.message({ content: "保存成功", status: "success" })
        $table.clearEdit()
      })
    }
  }
}

// 表格高度动态变化
const tableHeight = ref(500)
const calculateFirstSectionHeight = () => {
  // 获取当前窗口的高度
  const windowHeight = window.innerHeight;
  // 偏移量，即需要减去的像素值
  const offset = 300;
  //转换为字符串，并添加单位 'px'，将
  tableHeight.value = `${windowHeight - offset}px`;
}
const getverifyQRcodeStatus = () => {
    if (qrcode.value==='') {
        return
    }
    const encodedQrcode = encodeURIComponent(qrcode.value);
    verifyQRcode(encodedQrcode).then(r=> {
        rcode.value = r.data.code
        if (r.data.code=='502') {
            codemsg.value='二维码过期'
            showMask.value = true;
            qrInfoResp.value=false
            clearInterval(timer.value);
        }
        if (r.data.code=='500') {
            codemsg.value='二维码错误，请联系管理员'
            showMask.value = true;
            qrInfoResp.value=false
            clearInterval(timer.value);
        }
        if (r.data.code=='501') {
            qrInfoResp.value=false
        }
        if (r.data.code=='200') {
            qrInfoResp.value=true
            clearInterval(timer.value);
        }
    }).catch((e)=>{
        console.log(e)
    })
}
onMounted(async () => {
    // getViews().then(async r => {
        // 调用 calculateFirstSectionHeight 函数来计算并更新第一部分的 高
        calculateFirstSectionHeight();
        //获取当前用户信息
        await getUserData();
          //计算应完成工作量
        calculateCurrentProgress();
        //当前工作小时数，保留一位小数
        currentWorkHours.value = XEUtils.toFixed(currentWorkHours.value, 1);
        // 使用 window.addEventListener 监听窗口大小变化事件，在窗口大小发生变化时自动重新计算和更新第一部分的高度。
        window.addEventListener('resize', calculateFirstSectionHeight);
        timer.value = setInterval(getverifyQRcodeStatus, 3000)
        // 初始化自定义布局
        initLayout();
        getList();

})
onBeforeUnmount(()=>{
    if (timer.value) {
        clearInterval(timer.value);
    }
})
onUnmounted(() => {
    if (timer.value) {
        clearTimeout(timer.value);
    }
});
onBeforeUnmount(() => {
  // 取消监听窗口大小变化事件，以避免出现内存泄漏。
  window.removeEventListener('resize', calculateFirstSectionHeight);

  // 清除定时器
  clearInterval(proxy.intervalId);
})
</script>

<style lang='scss' scoped>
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
  background-color: #87CEFA !important;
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
.order-statistics {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}

.order-count-container {
  display: flex;
  flex-direction: row;
  align-items: center; /* 垂直居中 */
  justify-content: center; /* 水平居中 */
  width: 100%;
}

.order-count-and-progress {
  display: flex;
  flex-direction: row;
  align-items: center; /* 垂直居中 */
  justify-content: space-between;
  width: 100%;
}

.order-count {
  margin-right: 20px; /* 调整间距 */
  font-size: 16px; /* 调整字体大小 */
  color: blue; /* 设置默认字体颜色 */
  line-height: 32px; /* 确保文本与按钮对齐 */
  display: flex;
  align-items: center; /* 垂直居中 */
}
.qr-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 50vh;
  background-color: #f5f5f5;
}

.qrcode-container {
  background-color: #fff;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  text-align: center;
}

.qrcode {
  width: 250px;
  height: 250px;
  position: relative;
  margin: 0 auto;
}

.qrcode img {
  width: 100%;
  height: 100%;
}

.mask {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(255, 255, 255, 0.9);
  display: flex;
  justify-content: center;
  align-items: center;
  border-radius: 4px;
}

.refresh-text {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  color: #333;
}

.progress-section {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.progress-header {
  display: flex;
  align-items: center;
  margin-bottom: 5px; /* 调整间距 */
}

.progress-header-text {
  margin-right: 5px; /* 调整间距 */
  font-family: "微软雅黑", sans-serif;  // 新增字体设置
}

.progress-container {
  display: flex;
  align-items: center;
}

.custom-progress {
  position: relative;
  width: 200px;
  margin-right: 10px;
}

.custom-progress-bar {
  width: 100%; // 确保进度条占满父容器宽度
  height: 10px; // 设置固定高度
  color: #808080; // 设置进度条颜色为灰色
  z-index: 1; // 确保绿色进度条在红色进度条下方
}

.progress-circle {
  position: absolute;
  left: 0; // 初始位置
  top: 50%;
  transform: translate(-50%, -50%);
  width: 20px;
  height: 20px;
  background-color: #a9d56a;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 4; // 绿色闹钟在最上方
}

.progress-icon {
  color: #ffffff;
  font-size: 12px; // 调整图标大小
}

.progress-text-container {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.progress-text {
  font-size: 14px;
  color: #606266;
  margin-bottom: 5px; // 调整间距
}

.red-circle {
  background-color: #ff5e40;
  z-index: 3; // 红色闹钟在绿色闹钟下方
}

.red-icon {
  color: white;
}

.red-progress-bar {
  position: absolute;
  top: 0;
  left: 0;
  height: 10px;
  background-color: #ff5e40;
  z-index: 2; // 红色进度条在绿色进度条上方
}

.progress-icon-green {
  color: #ffffff; /* 设置图标颜色为白色 */
  font-size: 12px; /* 调整图标大小 */
  background-color: #a9d56a; /* 设置背景颜色为绿色 */
  border-radius: 50%; /* 设置为圆形 */
  width: 10px; /* 设置宽度 */
  height: 10px; /* 设置高度 */
  display: flex; /* 使用 flex 布局 */
  align-items: center; /* 垂直居中 */
  justify-content: center; /* 水平居中 */
}

.progress-icon-red {
  color: #ffffff; /* 设置图标颜色为白色 */
  font-size: 12px; /* 调整图标大小 */
  background-color: #ff5e40; /* 设置背景颜色为绿色 */
  border-radius: 50%; /* 设置为圆形 */
  width: 10px; /* 设置宽度 */
  height: 10px; /* 设置高度 */
  display: flex; /* 使用 flex 布局 */
  align-items: center; /* 垂直居中 */
  justify-content: center; /* 水平居中 */
}

.progress-header .progress-header-text {
  margin-right: 50px;
}

.progress-header .progress-icon-green {
  margin-right: 10px;
}

.progress-header .progress-icon-red {
  margin-right: 10px;
}

.progress-header .progress-header-text:last-child {
  margin-right: 0;
}

.progress-header .progress-header-text:first-child {
  margin-right: 100px !important;
}

.small-text {
  font-size: 12px !important;
  color: #606266;
}

.claimable-text {
  font-family: "微软雅黑", sans-serif; // 设置字体为微软雅黑
  color: #4672C4; // 设置颜色
  font-size: 16px; // 可根据需要调整字体大小
}

.icon-text-group {
  display: flex;
  align-items: center;
  gap: 0px; /* 图标与文字之间的小间距 */
  margin-right: 10px; /* 控制组与组之间的距离，可调小 */
}

</style>

