<template>
  <div class="app-container">
    <!--工具栏-->
    <vxe-toolbar ref="toolbarRef">
      <template #tools>
        <!--导入-->
        <el-tooltip effect="dark" :content="'导入'" placement="top">
          <vxe-button class="tool-item" circle icon="vxe-icon-upload" @click="handleImport" />
        </el-tooltip>
        <!--导出-->
        <el-tooltip effect="dark" :content="'导出'" placement="top">
          <vxe-button class="tool-item" circle icon="vxe-icon-download" @click="handleExport" />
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
      height="650"
      size="small"
      ref="tableRef"
      align="center"
      :loading="loading"
      :data="summaryList"
      :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
      :column-config="{ resizable: true, isHover: true }"
      :row-config="{ isHover: true }"
      :scroll-y="{ enabled: true }"
      @checkbox-change="checkboxChange"
      @checkbox-all="selectAllCheckboxChange"
      :seq-config="{ startIndex: rowIndex }"
      class="mytable-scrollbar"
    >
      <vxe-column type="checkbox" width="50"></vxe-column>
      <vxe-column type="seq" width="50"></vxe-column>
      <template v-for="column of columnList">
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
          <template #filter="{ column }">
            <vxe-input
              type="text"
              v-for="(option, index) in column.filters"
              v-model="option.data"
              @change="confirmFilterEvent(option)"
              placeholder="请输入"
              clearable
            ></vxe-input>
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
          <vxe-form-item field="FiscalMonth" title="${comment}" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.FiscalMonth" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="SAPCode" title="SAP代码" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.SAPCode" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="Region" title="区域" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.Region" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="NoMasterDataCount"
            title="长期合作客户未建主数据次数；三流不一致次数"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.NoMasterDataCount" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="OverdueRate" title="理货超期比率" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.OverdueRate" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="LastDayCCPImpact"
            title="未及时维护CCP对账开票规则，月末最后一天影响出票的客户数"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.LastDayCCPImpact" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="UnissuedInvoices"
            title="月末应开未开的发票张数"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.UnissuedInvoices" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="UnshippedOrdersCount"
            title="提单有效期内未发货也未关闭提单，导致月末未生成系统发票；未拓展物料导致公司间发票月底未生成系统发票"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.UnshippedOrdersCount" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="Last3DaysOrderRatio"
            title="月底最后三个工作日集中上单占比"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.Last3DaysOrderRatio" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="LastDayUrgentOrders"
            title="月底最后一天加急单量"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.LastDayUrgentOrders" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="StartMonthOrdersCount"
            title="月初上单要求清到上月的单量"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.StartMonthOrdersCount" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="ReturnRate" title="退单率" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.ReturnRate" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="MaterialErrorCount"
            title="物料扣点维护有误，影响对账次数；或 业务未及时告知营运变更结算户头，导致销售订单做在原户头下，产生退票；虚拟退时，分公司营运未清晰填写“采购订单号”和“文本”，影响对账次数"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.MaterialErrorCount" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="NetBankingUnconfirmed"
            title="关联方网银已到款未在1个工作日内确认信贷或排除的次数"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.NetBankingUnconfirmed" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="ReverseOrders" title="反审关单次数" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.ReverseOrders" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="DelayedClosing" title="延期月结" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.DelayedClosing" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="AVNonReceipts"
            title="货款类AV未创建或非货款类收款未入账笔数"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.AVNonReceipts" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="RelatedPartyDiscrepancies"
            title="关联方购销对账差异的采购订单数"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.RelatedPartyDiscrepancies" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="RankNoMasterDataCount"
            title="本月排名-长期合作客户未建主数据次数；三流不一致次数"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.RankNoMasterDataCount" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="RankOverdueRate"
            title="本月排名-理货超期比率"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.RankOverdueRate" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="RankLastDayCCPImpact"
            title="本月排名-未及时维护CCP对账开票规则，月末最后一天影响出票的客户数"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.RankLastDayCCPImpact" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="RankUnissuedInvoices"
            title="本月排名-月末应开未开的发票张数"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.RankUnissuedInvoices" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="RankUnshippedOrdersCount"
            title="本月排名-提单创建后超3天未发货也未关闭提单，导致月末未生成系统发票；未拓展物料导致公司间发票月底未生成系统发票"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.RankUnshippedOrdersCount" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="RankLast3DaysOrderRatio"
            title="本月排名-月底最后三个工作日集中上单占比"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.RankLast3DaysOrderRatio" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="RankLastDayUrgentOrders"
            title="本月排名-月底最后一天加急单量"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.RankLastDayUrgentOrders" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="RankStartMonthOrdersCount"
            title="本月排名-月初上单要求清到上月的单量"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.RankStartMonthOrdersCount" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="RankReturnRate"
            title="本月排名-退单率"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.RankReturnRate" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="RankMaterialErrorCount"
            title="本月排名-物料扣点维护有误，影响对账次数；或 业务未及时告知营运变更结算户头，导致销售订单做在原户头下，产生退票；虚拟退时，分公司营运未清晰填写“采购订单号”和“文本”，影响对账次数"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.RankMaterialErrorCount" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="RankNetBankingUnconfirmed"
            title="本月排名-关联方网银已到款未在1个工作日内确认信贷或排除的次数"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.RankNetBankingUnconfirmed" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="RankReverseOrders"
            title="本月排名-反审关单次数"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.RankReverseOrders" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="RankDelayedClosing"
            title="本月排名-延期月结"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.RankDelayedClosing" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="RankAVNonReceipts"
            title="本月排名-未达项笔数"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.RankAVNonReceipts" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="RankRelatedPartyDiscrepancies"
            title="本月排名-关联方购销对账差异的采购订单数"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.RankRelatedPartyDiscrepancies" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="RankIssuesDescendingScore"
            title="本月排名-各事项降序得分"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.RankIssuesDescendingScore" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="OverallRank" title="总排名" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.OverallRank" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="remark" title="备注" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-textarea v-model="data.remark" placeholder="请输入"></vxe-textarea>
            </template>
          </vxe-form-item>
          <vxe-form-item field="version" title="乐观锁版本号" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.version" placeholder="请输入" />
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
      destroy-on-close
    >
      <el-descriptions :column="2" border>
        <template #title>
          <span class="drawer-title">详细信息</span>
        </template>
        <el-descriptions-item label="${comment}">{{ form.FiscalMonth }}</el-descriptions-item>
        <el-descriptions-item label="SAP代码">{{ form.SAPCode }}</el-descriptions-item>
        <el-descriptions-item label="区域">{{ form.Region }}</el-descriptions-item>
        <el-descriptions-item label="长期合作客户未建主数据次数；三流不一致次数">{{
          form.NoMasterDataCount
        }}</el-descriptions-item>
        <el-descriptions-item label="理货超期比率">{{ form.OverdueRate }}</el-descriptions-item>
        <el-descriptions-item label="未及时维护CCP对账开票规则，月末最后一天影响出票的客户数">{{
          form.LastDayCCPImpact
        }}</el-descriptions-item>
        <el-descriptions-item label="月末应开未开的发票张数">{{
          form.UnissuedInvoices
        }}</el-descriptions-item>
        <el-descriptions-item
          label="提单有效期内未发货也未关闭提单，导致月末未生成系统发票；未拓展物料导致公司间发票月底未生成系统发票"
          >{{ form.UnshippedOrdersCount }}</el-descriptions-item
        >
        <el-descriptions-item label="月底最后三个工作日集中上单占比">{{
          form.Last3DaysOrderRatio
        }}</el-descriptions-item>
        <el-descriptions-item label="月底最后一天加急单量">{{
          form.LastDayUrgentOrders
        }}</el-descriptions-item>
        <el-descriptions-item label="月初上单要求清到上月的单量">{{
          form.StartMonthOrdersCount
        }}</el-descriptions-item>
        <el-descriptions-item label="退单率">{{ form.ReturnRate }}</el-descriptions-item>
        <el-descriptions-item
          label="物料扣点维护有误，影响对账次数；或 业务未及时告知营运变更结算户头，导致销售订单做在原户头下，产生退票；虚拟退时，分公司营运未清晰填写“采购订单号”和“文本”，影响对账次数"
          >{{ form.MaterialErrorCount }}</el-descriptions-item
        >
        <el-descriptions-item label="关联方网银已到款未在1个工作日内确认信贷或排除的次数">{{
          form.NetBankingUnconfirmed
        }}</el-descriptions-item>
        <el-descriptions-item label="反审关单次数">{{ form.ReverseOrders }}</el-descriptions-item>
        <el-descriptions-item label="延期月结">{{ form.DelayedClosing }}</el-descriptions-item>
        <el-descriptions-item label="货款类AV未创建或非货款类收款未入账笔数">{{
          form.AVNonReceipts
        }}</el-descriptions-item>
        <el-descriptions-item label="关联方购销对账差异的采购订单数">{{
          form.RelatedPartyDiscrepancies
        }}</el-descriptions-item>
        <el-descriptions-item label="本月排名-长期合作客户未建主数据次数；三流不一致次数">{{
          form.RankNoMasterDataCount
        }}</el-descriptions-item>
        <el-descriptions-item label="本月排名-理货超期比率">{{
          form.RankOverdueRate
        }}</el-descriptions-item>
        <el-descriptions-item
          label="本月排名-未及时维护CCP对账开票规则，月末最后一天影响出票的客户数"
          >{{ form.RankLastDayCCPImpact }}</el-descriptions-item
        >
        <el-descriptions-item label="本月排名-月末应开未开的发票张数">{{
          form.RankUnissuedInvoices
        }}</el-descriptions-item>
        <el-descriptions-item
          label="本月排名-提单创建后超3天未发货也未关闭提单，导致月末未生成系统发票；未拓展物料导致公司间发票月底未生成系统发票"
          >{{ form.RankUnshippedOrdersCount }}</el-descriptions-item
        >
        <el-descriptions-item label="本月排名-月底最后三个工作日集中上单占比">{{
          form.RankLast3DaysOrderRatio
        }}</el-descriptions-item>
        <el-descriptions-item label="本月排名-月底最后一天加急单量">{{
          form.RankLastDayUrgentOrders
        }}</el-descriptions-item>
        <el-descriptions-item label="本月排名-月初上单要求清到上月的单量">{{
          form.RankStartMonthOrdersCount
        }}</el-descriptions-item>
        <el-descriptions-item label="本月排名-退单率">{{
          form.RankReturnRate
        }}</el-descriptions-item>
        <el-descriptions-item
          label="本月排名-物料扣点维护有误，影响对账次数；或 业务未及时告知营运变更结算户头，导致销售订单做在原户头下，产生退票；虚拟退时，分公司营运未清晰填写“采购订单号”和“文本”，影响对账次数"
          >{{ form.RankMaterialErrorCount }}</el-descriptions-item
        >
        <el-descriptions-item
          label="本月排名-关联方网银已到款未在1个工作日内确认信贷或排除的次数"
          >{{ form.RankNetBankingUnconfirmed }}</el-descriptions-item
        >
        <el-descriptions-item label="本月排名-反审关单次数">{{
          form.RankReverseOrders
        }}</el-descriptions-item>
        <el-descriptions-item label="本月排名-延期月结">{{
          form.RankDelayedClosing
        }}</el-descriptions-item>
        <el-descriptions-item label="本月排名-未达项笔数">{{
          form.RankAVNonReceipts
        }}</el-descriptions-item>
        <el-descriptions-item label="本月排名-关联方购销对账差异的采购订单数">{{
          form.RankRelatedPartyDiscrepancies
        }}</el-descriptions-item>
        <el-descriptions-item label="本月排名-各事项降序得分">{{
          form.RankIssuesDescendingScore
        }}</el-descriptions-item>
        <el-descriptions-item label="总排名">{{ form.OverallRank }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ form.remark }}</el-descriptions-item>
        <el-descriptions-item label="乐观锁版本号">{{ form.version }}</el-descriptions-item>
        <el-descriptions-item label="是否删除 1表示是 0表示否">{{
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

<script setup name="Summary">
import { listSummary, getSummary, delSummary, addSummary, updateSummary } from '@/api/train/summary'
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from 'vuedraggable'

import { getlayout, saveLayoutDept, saveLayoutPersonal } from '@//api/system/layout'
import { getCurrentInstance, nextTick, onMounted, reactive, ref, toRefs } from 'vue'
import { getDept, listDept } from '@//api/system/dept'
import { getToken } from '@//utils/auth'

const { proxy } = getCurrentInstance()
const tableRef = ref()
const toolbarRef = ref()
const summaryList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(false)
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref('')
const showDetail = ref(false)
const rowIndex = ref(0)
// 显隐列相关配置
const showLayoutSet = ref(false)
// 列信息
const columnList = ref([
  {
    label: '年度月份',
    prop: 'fiscalMonth',
    width: '200',
    visible: true
  },
  {
    label: 'SAP代码',
    prop: 'sapcode',
    width: '200',
    visible: true
  },
  {
    label: '区域',
    prop: 'region',
    width: '200',
    visible: true
  },
  {
    label: '长期合作客户未建主数据次数；三流不一致次数',
    prop: 'noMasterDataCount',
    width: '200',
    visible: true
  },
  {
    label: '理货超期比率',
    prop: 'overdueRate',
    width: '200',
    visible: true
  },
  {
    label: '未及时维护CCP对账开票规则，月末最后一天影响出票的客户数',
    prop: 'lastDayCCPImpact',
    width: '200',
    visible: true
  },
  {
    label: '月末应开未开的发票张数',
    prop: 'unissuedInvoices',
    width: '200',
    visible: true
  },
  {
    label:
      '提单有效期内未发货也未关闭提单，导致月末未生成系统发票；未拓展物料导致公司间发票月底未生成系统发票',
    prop: 'unshippedOrdersCount',
    width: '200',
    visible: true
  },
  {
    label: '月底最后三个工作日集中上单占比',
    prop: 'last3DaysOrderRatio',
    width: '200',
    visible: true
  },
  {
    label: '月底最后一天加急单量',
    prop: 'lastDayUrgentOrders',
    width: '200',
    visible: true
  },
  {
    label: '月初上单要求清到上月的单量',
    prop: 'startMonthOrdersCount',
    width: '200',
    visible: true
  },
  {
    label: '退单率',
    prop: 'returnRate',
    width: '200',
    visible: true
  },
  {
    label:
      '物料扣点维护有误，影响对账次数；或 业务未及时告知营运变更结算户头，导致销售订单做在原户头下，产生退票；虚拟退时，分公司营运未清晰填写“采购订单号”和“文本”，影响对账次数',
    prop: 'materialErrorCount',
    width: '200',
    visible: true
  },
  {
    label: '关联方网银已到款未在1个工作日内确认信贷或排除的次数',
    prop: 'netBankingUnconfirmed',
    width: '200',
    visible: true
  },
  {
    label: '反审关单次数',
    prop: 'reverseOrders',
    width: '200',
    visible: true
  },
  {
    label: '延期月结',
    prop: 'delayedClosing',
    width: '200',
    visible: true
  },
  {
    label: '货款类AV未创建或非货款类收款未入账笔数',
    prop: 'avnonReceipts',
    width: '200',
    visible: true
  },
  {
    label: '关联方购销对账差异的采购订单数',
    prop: 'relatedPartyDiscrepancies',
    width: '200',
    visible: true
  },
  {
    label: '本月排名-长期合作客户未建主数据次数；三流不一致次数',
    prop: 'rankNoMasterDataCount',
    width: '200',
    visible: true
  },
  {
    label: '本月排名-理货超期比率',
    prop: 'rankOverdueRate',
    width: '200',
    visible: true
  },
  {
    label: '本月排名-未及时维护CCP对账开票规则，月末最后一天影响出票的客户数',
    prop: 'rankLastDayCCPImpact',
    width: '200',
    visible: true
  },
  {
    label: '本月排名-月末应开未开的发票张数',
    prop: 'rankUnissuedInvoices',
    width: '200',
    visible: true
  },
  {
    label:
      '本月排名-提单创建后超3天未发货也未关闭提单，导致月末未生成系统发票；未拓展物料导致公司间发票月底未生成系统发票',
    prop: 'rankUnshippedOrdersCount',
    width: '200',
    visible: true
  },
  {
    label: '本月排名-月底最后三个工作日集中上单占比',
    prop: 'rankLast3DaysOrderRatio',
    width: '200',
    visible: true
  },
  {
    label: '本月排名-月底最后一天加急单量',
    prop: 'rankLastDayUrgentOrders',
    width: '200',
    visible: true
  },
  {
    label: '本月排名-月初上单要求清到上月的单量',
    prop: 'rankStartMonthOrdersCount',
    width: '200',
    visible: true
  },
  {
    label: '本月排名-退单率',
    prop: 'rankReturnRate',
    width: '200',
    visible: true
  },
  {
    label:
      '本月排名-物料扣点维护有误，影响对账次数；或 业务未及时告知营运变更结算户头，导致销售订单做在原户头下，产生退票；虚拟退时，分公司营运未清晰填写“采购订单号”和“文本”，影响对账次数',
    prop: 'rankMaterialErrorCount',
    width: '200',
    visible: true
  },
  {
    label: '本月排名-关联方网银已到款未在1个工作日内确认信贷或排除的次数',
    prop: 'rankNetBankingUnconfirmed',
    width: '200',
    visible: true
  },
  {
    label: '本月排名-反审关单次数',
    prop: 'rankReverseOrders',
    width: '200',
    visible: true
  },
  {
    label: '本月排名-延期月结',
    prop: 'rankDelayedClosing',
    width: '200',
    visible: true
  },
  {
    label: '本月排名-未达项笔数',
    prop: 'rankAVNonReceipts',
    width: '200',
    visible: true
  },
  {
    label: '本月排名-关联方购销对账差异的采购订单数',
    prop: 'rankRelatedPartyDiscrepancies',
    width: '200',
    visible: true
  },
  {
    label: '本月排名-各事项降序得分',
    prop: 'rankIssuesDescendingScore',
    width: '200',
    visible: true
  },
  {
    label: '总排名',
    prop: 'overallRank',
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
  url: `${import.meta.env.VITE_APP_BASE_API}/train/summary/importData`
})
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20
  },
  formRules: {}
})
const { queryParams, form, formRules } = toRefs(data)

/**
 * 方法
 */
onMounted(() => {
  // 初始化自定义布局
  initLayout()
})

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
function selectAllCheckboxChange(checked) {
  checkedRows.value = checked.records
  single.value = checkedRows.value.length !== 1
  multiple.value = !checkedRows.value.length
}
// 初始化页面布局
function initLayout() {
  getlayout('train_summary').then((res) => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), 'train_summary')
    .then((res) => {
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
      saveLayoutDept(JSON.stringify(columnList.value), 'train_summary', layout.layoutDeptId)
        .then((res) => {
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
const getEend = (e) => {
  loading.value = true
  // console.log(columnList.value);
  loading.value = false
}

// 表头筛选功能
const filterOptions = ref([{ data: '' }])
const filterMethod = ({ option, row, column }) => {
  if (option.data) {
    return XEUtils.toValueString(row[column.field]).indexOf(option.data) > -1
  }
  return true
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
  listSummary(queryParams.value).then((response) => {
    summaryList.value = response.rows
    total.value = response.total
    loading.value = false
    rowIndex.value = (queryParams.value.pageNum - 1) * queryParams.value.pageSize
  })
}
// 取消按钮
function cancel() {
  open.value = false
  reset()
}
// 表单重置
function reset() {
  form.value = {
    id: null,
    FiscalMonth: null,
    SAPCode: null,
    Region: null,
    NoMasterDataCount: null,
    OverdueRate: null,
    LastDayCCPImpact: null,
    UnissuedInvoices: null,
    UnshippedOrdersCount: null,
    Last3DaysOrderRatio: null,
    LastDayUrgentOrders: null,
    StartMonthOrdersCount: null,
    ReturnRate: null,
    MaterialErrorCount: null,
    NetBankingUnconfirmed: null,
    ReverseOrders: null,
    DelayedClosing: null,
    AVNonReceipts: null,
    RelatedPartyDiscrepancies: null,
    RankNoMasterDataCount: null,
    RankOverdueRate: null,
    RankLastDayCCPImpact: null,
    RankUnissuedInvoices: null,
    RankUnshippedOrdersCount: null,
    RankLast3DaysOrderRatio: null,
    RankLastDayUrgentOrders: null,
    RankStartMonthOrdersCount: null,
    RankReturnRate: null,
    RankMaterialErrorCount: null,
    RankNetBankingUnconfirmed: null,
    RankReverseOrders: null,
    RankDelayedClosing: null,
    RankAVNonReceipts: null,
    RankRelatedPartyDiscrepancies: null,
    RankIssuesDescendingScore: null,
    OverallRank: null,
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
  open.value = true
  title.value = '添加结果区域汇总'
}
// 修改按钮操作
function handleUpdate(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getSummary(id).then((response) => {
    form.value = response.data
    open.value = true
    title.value = '修改结果区域汇总'
  })
}
// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    updateSummary(form.value)
      .then((response) => {
        VXETable.modal.message({ content: '修改成功', status: 'success' })
        open.value = false
        getList()
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
  } else {
    addSummary(form.value)
      .then((response) => {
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
      return delSummary(ids)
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
    'train/summary/export',
    {
      ...queryParams.value
    },
    `结果区域汇总_${new Date().getTime()}.xlsx`
  )
}

// 查看详情
function onOpenDetail(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getSummary(id).then((response) => {
    form.value = response.data
    showDetail.value = true
  })
}

// 导入按钮操作
function handleImport() {
  upload.title = '结果区域汇总导入'
  upload.open = true
}
// 下载模板操作
function importTemplate() {
  proxy.download(
    'train/summary/importTemplate',
    {},
    `Summary_template_${new Date().getTime()}.xlsx`
  )
}
// 文件上传中处理
const handleFileUploadProgress = (event, file, fileList) => {
  upload.isUploading = true
}
// 文件上传成功处理
const handleFileSuccess = (response, file, fileList) => {
  upload.open = false
  upload.isUploading = false
  proxy.$refs.uploadRef.handleRemove(file)
  proxy.$alert(
    `<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>${
      response.msg
    }</div>`,
    '导入结果',
    { dangerouslyUseHTMLString: true }
  )
  getList()
}
// 提交上传文件
function submitFileForm() {
  proxy.$refs.uploadRef.submit()
}

getList()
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
