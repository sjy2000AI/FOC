<template>
  <div class="app-container">
    <el-form
      :model="queryParams"
      v-show="showSearch"
      ref="queryRef"
      :inline="true"
      label-width="120px"
      class="el-item-width"
    >
      <el-form-item label="流程类型" prop="flowtype">
        <el-input
          v-model="queryParams.flowtype"
          placeholder="请输入流程类型"
          clearable
          @keyup.enter="handleQuery"
          class="common-width"
        />
      </el-form-item>
      <el-form-item label="业务类型" prop="businesstype">
        <el-input
          v-model="queryParams.businesstype"
          placeholder="请输入业务类型"
          clearable
          @keyup.enter="handleQuery"
          class="common-width"
        />
      </el-form-item>
      <el-form-item label="费用小类" prop="costClass">
        <el-input
          v-model="queryParams.costClass"
          placeholder="请输入费用小类"
          clearable
          @keyup.enter="handleQuery"
          class="common-width"
        />
      </el-form-item>
      <el-form-item label="销售组织" prop="sellOrg">
        <el-input
          v-model="queryParams.sellOrg"
          placeholder="请输入销售组织"
          clearable
          @keyup.enter="handleQuery"
          class="common-width"
        />
      </el-form-item>
      <el-form-item label="集团" prop="groupName">
        <el-input
          v-model="queryParams.groupName"
          placeholder="请输入集团"
          clearable
          @keyup.enter="handleQuery"
          class="common-width"
        />
      </el-form-item>
      <el-form-item label="系统" prop="systemCode">
        <el-input
          v-model="queryParams.systemCode"
          placeholder="请输入系统"
          clearable
          @keyup.enter="handleQuery"
          class="common-width"
        />
      </el-form-item>
      <el-form-item label="客户" prop="client">
        <el-input
          v-model="queryParams.client"
          placeholder="请输入客户"
          clearable
          @keyup.enter="handleQuery"
          class="common-width"
        />
      </el-form-item>
      <el-form-item label="开票方式" prop="invoiceMethodTxt">
        <el-input
          v-model="queryParams.invoiceMethodTxt"
          placeholder="请输入开票方式"
          clearable
          @keyup.enter="handleQuery"
          class="common-width"
        />
      </el-form-item>
      <el-form-item label="单据风险等级" prop="documentRisk">
        <el-select v-model="queryParams.documentRisk" placeholder="请选择单据风险等级" clearable>
          <el-option
            v-for="dict in documentrisk_level"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
            class="common-width"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="申请人信用等级" prop="applicantCredit">
        <el-select
          v-model="queryParams.applicantCredit"
          placeholder="请选择申请人信用等级"
          clearable
        >
          <el-option
            v-for="dict in documentrisk_credit"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
            class="common-width"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="智能审核结果" prop="auditResultCvm">
        <el-select v-model="queryParams.auditResultCvm" placeholder="请选择智能审核结果" clearable>
          <el-option
            v-for="dict in documentrisk_result"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
            class="common-width"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="是否人工审核" prop="auditIsPerson">
        <el-select v-model="queryParams.auditIsPerson" placeholder="请选择是否人工审核" clearable>
          <el-option
            v-for="dict in documentrisk_people"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
            class="common-width"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="优先级" prop="documentLevel">
        <el-input
          v-model="queryParams.documentLevel"
          placeholder="请输入优先级"
          clearable
          @keyup.enter="handleQuery"
          class="common-width"
        />
      </el-form-item>
      <el-form-item label="单据类型编码" prop="documentTypeCode">
        <el-input
          v-model="queryParams.documentTypeCode"
          placeholder="请输入单据类型编码"
          clearable
          @keyup.enter="handleQuery"
          class="common-width"
        />
      </el-form-item>
      <el-form-item label="单据类型" prop="documentTypeDesc">
        <el-input
          v-model="queryParams.documentTypeDesc"
          placeholder="请输入单据类型"
          clearable
          @keyup.enter="handleQuery"
          class="common-width"
        />
      </el-form-item>
      <el-form-item label="一审" prop="auditPostFirst">
        <el-input
          v-model="queryParams.auditPostFirst"
          placeholder="请输入一审"
          clearable
          @keyup.enter="handleQuery"
          class="common-width"
        />
      </el-form-item>
      <el-form-item label="二审" prop="auditPostSecond">
        <el-input
          v-model="queryParams.auditPostSecond"
          placeholder="请输入二审"
          clearable
          @keyup.enter="handleQuery"
          class="common-width"
        />
      </el-form-item>
      <el-form-item label="退单" prop="auditPostReject">
        <el-input
          v-model="queryParams.auditPostReject"
          placeholder="请输入退单"
          clearable
          @keyup.enter="handleQuery"
          class="common-width"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="Plus"
          @click="handleAdd"
          v-hasPermi="['work:DocumenSpilit:add']"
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
          v-hasPermi="['work:DocumenSpilit:edit']"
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
          v-hasPermi="['work:DocumenSpilit:remove']"
          >删除</el-button
        >
      </el-col>
      <el-row style="margin-left: auto">
        <el-tooltip effect="dark" content="导入" placement="top">
          <el-button
            circle
            icon="Upload"
            @click="handleImport"
            v-hasPermi="['work:DocumenSpilit:import']"
          ></el-button>
        </el-tooltip>
        <el-tooltip effect="dark" content="导出" placement="top">
          <el-button
            circle
            icon="Download"
            @click="handleExport"
            v-hasPermi="['work:DocumenSpilit:export']"
          ></el-button>
        </el-tooltip>
        <!--列显隐-->
        <el-tooltip effect="dark" content="布局模板配置" placement="top">
          <span>
            <el-popover :width="160" placement="left" trigger="click">
              <div class="checkbox_overflow">
                <template v-for="(item, index) in columnList">
                  <el-checkbox
                    size="small"
                    v-if="index !== 0"
                    :label="item.label"
                    v-model="item.visible"
                    @change="changeCol"
                    class="checkbox_item"
                  ></el-checkbox>
                </template>
              </div>
              <el-row justify="end">
                <el-button type="warning" size="small" @click="handleLayoutSet">配置模板</el-button>
                <el-button type="primary" size="small" @click="_saveLayoutPersonal">保存</el-button>
              </el-row>
              <template #reference>
                <el-button class="tool-item" circle icon="Menu" style="float: right"></el-button>
              </template>
            </el-popover>
          </span>
        </el-tooltip>
        <el-tooltip effect="dark" :content="showSearch ? '隐藏搜索' : '显示搜索'" placement="top">
          <el-button class="tool-item" circle icon="Search" @click="showSearch = !showSearch" />
        </el-tooltip>
        <el-tooltip effect="dark" content="刷新" placement="top">
          <el-button class="tool-item" circle icon="Refresh" @click="handleQuery()" />
        </el-tooltip>
      </el-row>
    </el-row>

    <el-table
      :key="'table' + tableData.key"
      :height="tableHeight"
      @header-dragend="handleHeaderDragend"
      v-loading="loading"
      :data="DocumenSpilitList"
      @selection-change="handleSelectionChange"
      ref="tableRef"
      @row-click="onClickRow"
      :row-key="getRowKey"
      highlight-current-row
      border
    >
      <template v-for="item of tableData.checkedColumnList" :key="item.prop">
        <!--选择框-->
        <el-table-column
          v-if="item.prop === 'selection'"
          type="selection"
          width="55"
          align="center"
        />
        <!--序号-->
        <el-table-column
          v-else-if="item.prop === 'orderNum'"
          :prop="item.prop"
          :label="item.label"
          :width="item.width"
          align="center"
        >
          <template #default="{ $index }">
            <span>{{ (queryParams.pageNum - 1) * queryParams.pageSize + $index + 1 }}</span>
          </template>
        </el-table-column>
        <el-table-column
          v-else-if="item.prop === 'flowtype'"
          :prop="item.prop"
          :width="item.width"
          :label="item.label"
          align="center"
        >
          <template #header>
            <span v-if="item.prop === 'flowtype'">
              流程类型<el-tag type="info" style="margin-left: 10px; font-size: 12px; color: black; font-weight: bold; border-color: white; background-color: white;font-color:blcak;">100</el-tag>
            </span>
          </template>
          <template #default="scope">
            <span>{{ scope.row.flowtype }}</span>
<!--            <el-tag type="info" style="margin-left: 10px">{{ scope.row.flowtypeParam }}</el-tag>-->
          </template>
        </el-table-column>
        <el-table-column
          v-else-if="item.prop === 'businesstype'"
          :prop="item.prop"
          :label="item.label"
          :width="item.width"
          align="center"
        >
          <template #header>
            <span v-if="item.prop === 'businesstype'">
              业务类型<el-tag type="info" style="margin-left: 10px; font-size: 12px; color: black; font-weight: bold; border-color: white; background-color: white;font-color:blcak;">1000</el-tag>
            </span>
          </template>
          <template #default="scope">
            <span>{{ scope.row.businesstype }}</span>
<!--            <el-tag type="info" style="margin-left: 10px">{{ scope.row.businesstypeParam }}</el-tag>-->
          </template>
        </el-table-column>
        <el-table-column
          v-else-if="item.prop === 'costClass'"
          :prop="item.prop"
          :label="item.label"
          :width="item.width"
          align="center"
        >
          <template #header>
            <span v-if="item.prop === 'costClass'">
              费用小类<el-tag type="info" style="margin-left: 10px; font-size: 12px; color: black; font-weight: bold; border-color: white; background-color: white;font-color:blcak;">10000</el-tag>
            </span>
          </template>
          <template #default="scope">
            <span>{{ scope.row.costClass }}</span>
<!--            <el-tag type="info" style="margin-left: 10px">{{ scope.row.costClassParam }}</el-tag>-->
          </template>
        </el-table-column>
        <el-table-column
          v-else-if="item.prop === 'sellOrg'"
          :prop="item.prop"
          :label="item.label"
          :width="item.width"
          align="center"
        >
          <template #header>
            <span v-if="item.prop === 'sellOrg'">
              销售组织<el-tag type="info" style="margin-left: 10px; font-size: 12px; color: black; font-weight: bold; border-color: white; background-color: white;font-color:blcak;">1300</el-tag>
            </span>
          </template>
          <template #default="scope">
            <span>{{ scope.row.sellOrg }}</span>
<!--            <el-tag type="info" style="margin-left: 10px">{{ scope.row.sellOrgParam }}</el-tag>-->
          </template>
        </el-table-column>
        <el-table-column
          v-else-if="item.prop === 'groupName'"
          :prop="item.prop"
          :label="item.label"
          :width="item.width"
          align="center"
        >
          <template #header>
            <span v-if="item.prop === 'groupName'">
              集团<el-tag type="info" style="margin-left: 10px; font-size: 12px; color: black; font-weight: bold; border-color: white; background-color: white;font-color:blcak;">1500</el-tag>
            </span>
          </template>
          <template #default="scope">
            <span>{{ scope.row.groupName }}</span>
<!--            <el-tag type="info" style="margin-left: 10px">{{ scope.row.groupNameParam }}</el-tag>-->
          </template>
        </el-table-column>
        <el-table-column
          v-else-if="item.prop === 'systemCode'"
          :prop="item.prop"
          :label="item.label"
          :width="item.width"
          align="center"
        >
          <template #header>
            <span v-if="item.prop === 'systemCode'">
              系统<el-tag type="info" style="margin-left: 10px; font-size: 12px; color: black; font-weight: bold; border-color: white; background-color: white;font-color:blcak;">3000</el-tag>
            </span>
          </template>
          <template #default="scope">
            <span>{{ scope.row.systemCode }}</span>
<!--            <el-tag type="info" style="margin-left: 10px">{{ scope.row.systemCodeParam }}</el-tag>-->
          </template>
        </el-table-column>
        <el-table-column
          v-else-if="item.prop === 'client'"
          :prop="item.prop"
          :label="item.label"
          :width="item.width"
          align="center"
        >
          <template #header>
            <span v-if="item.prop === 'client'">
              客户<el-tag type="info" style="margin-left: 10px; font-size: 12px; color: black; font-weight: bold; border-color: white; background-color: white;font-color:blcak;">5000</el-tag>
            </span>
          </template>
          <template #default="scope">
            <span>{{ scope.row.client }}</span>
<!--            <el-tag type="info" style="margin-left: 10px">{{ scope.row.clientParam }}</el-tag>-->
          </template>
        </el-table-column>
        <el-table-column
          v-else-if="item.prop === 'levelMinScore'"
          :prop="item.prop"
          :label="item.label"
          :width="item.width"
          align="center"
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
             [{{ row.levelMinScore }},{{ row.levelMaxScore }})
          </template>
        </el-table-column>
        <el-table-column
          v-else-if="item.prop === 'invoiceMethodTxt'"
          :prop="item.prop"
          :label="item.label"
          :width="item.width"
          align="center"
        >
          <template #header>
            <span v-if="item.prop === 'invoiceMethodTxt'">
              开票方式<el-tag type="info" style="margin-left: 10px; font-size: 12px; color: black; font-weight: bold; border-color: white; background-color: white;font-color:blcak;">5</el-tag>
            </span>
          </template>
          <template #default="scope">
            <span>{{ scope.row.invoiceMethodTxt }}</span>
<!--            <el-tag type="info" style="margin-left: 10px">{{-->
<!--              scope.row.invoiceMethodTxtParam-->
<!--            }}</el-tag>-->
          </template>
        </el-table-column>
        <el-table-column
          v-else-if="item.prop === 'documentRisk'"
          :prop="item.prop"
          :label="item.label"
          :width="item.width"
          align="center"
        >
          <template #header>
            <span v-if="item.prop === 'documentRisk'">
              风险等级<el-tag type="info" style="margin-left: 10px; font-size: 12px; color: black; font-weight: bold; border-color: white; background-color: white;font-color:blcak;">0</el-tag>
            </span>
          </template>
          <template #default="scope">
            <span>{{ scope.row.documentRisk }}</span>
<!--            <el-tag type="info" style="margin-left: 10px">{{ scope.row.documentRiskParam }}</el-tag>-->
          </template>
        </el-table-column>
        <el-table-column
          v-else-if="item.prop === 'applicantCredit'"
          :prop="item.prop"
          :label="item.label"
          :width="item.width"
          align="center"
        >
          <template #header>
            <span v-if="item.prop === 'applicantCredit'">
              信用等级<el-tag type="info" style="margin-left: 10px; font-size: 12px; color: black; font-weight: bold; border-color: white; background-color: white;font-color:blcak;">1</el-tag>
            </span>
          </template>
          <template #default="scope">
            <span>{{ scope.row.applicantCredit }}</span>
<!--            <el-tag type="info" style="margin-left: 10px">{{-->
<!--              scope.row.applicantCreditParam-->
<!--            }}</el-tag>-->
          </template>
        </el-table-column>
        <el-table-column
          v-else-if="item.prop === 'auditResultCvm'"
          :prop="item.prop"
          :label="item.label"
          :width="item.width"
          align="center"
        >
          <template #header>
            <span v-if="item.prop === 'auditResultCvm'">
              智能审核结果<el-tag type="info" style="margin-left: 10px; font-size: 12px; color: black; font-weight: bold; border-color: white; background-color: white;font-color:blcak;">10</el-tag>
            </span>
          </template>
          <template #default="scope">
            <span>{{ scope.row.auditResultCvm }}</span>
<!--            <el-tag type="info" style="margin-left: 10px">{{-->
<!--              scope.row.auditResultCvmParam-->
<!--            }}</el-tag>-->
          </template>
        </el-table-column>
        <el-table-column
          v-else-if="item.prop === 'auditIsPerson'"
          :prop="item.prop"
          :label="item.label"
          :width="item.width"
          align="center"
        >
          <template #default="scope">
            <dict-tag :options="documentrisk_people" :value="scope.row.auditIsPerson" />
          </template>
        </el-table-column>
        <el-table-column
          v-else-if="item.prop === 'auditPostFirst'"
          :prop="item.prop"
          :label="item.label"
          :width="item.width"
          align="center"
        >
          <template #default="scope">
            <span v-if="scope.row.auditPostFirstDesc">{{ scope.row.auditPostFirstDesc }}</span>
            <span v-else>{{ scope.row.auditPostFirst }}</span>
          </template>
        </el-table-column>
        <el-table-column
          v-else-if="item.prop === 'auditPostReject'"
          :prop="item.prop"
          :label="item.label"
          :width="item.width"
          align="center"
        >
          <template #default="scope">
            <span v-if="scope.row.auditPostRejectDesc">{{ scope.row.auditPostRejectDesc }}</span>
            <span v-else>{{ scope.row.auditPostReject }}</span>
          </template>
        </el-table-column>
        <el-table-column
          v-else-if="item.prop === 'auditPostSecond'"
          :prop="item.prop"
          :label="item.label"
          :width="item.width"
          align="center"
        >
          <template #default="scope">
            <span v-if="scope.row.auditPostSecondDesc">{{ scope.row.auditPostSecondDesc }}</span>
            <span v-else>{{ scope.row.auditPostSecond }}</span>
          </template>
        </el-table-column>
        <el-table-column
          v-else-if="item.prop === 'isPostSecondActive'"
          :prop="item.prop"
          :label="item.label"
          :width="item.width"
          align="center"
        >
          <template #default="scope">
            <el-tag v-if="scope.row.isPostSecondActive === true" type="primary">是</el-tag>
            <el-tag v-else-if="scope.row.isPostSecondActive === false" type="danger">否</el-tag>
          </template>
        </el-table-column>
        <el-table-column
          v-else-if="item.prop === 'postSecondActiveCondition'"
          :prop="item.prop"
          :label="item.label"
          :width="item.width"
          align="center"
        >
          <template #default="scope">
            <dict-tag
              :options="split_post_second_condition"
              :value="scope.row.postSecondActiveCondition"
            />
          </template>
        </el-table-column>
        <el-table-column
          v-else
          show-overflow-tooltip
          :prop="item.prop"
          :label="item.label"
          :width="item.width"
          align="center"
        >
        </el-table-column>
      </template>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改分单规则对话框 -->
    <vxe-modal
      v-model="open"
      :title="title"
      width="850"
      min-width="850"
      height="700"
      resize
      esc-closable
      destroy-on-close
    >
      <el-form ref="DocumenSpilitRef" :model="form" :rules="rules" label-width="130px">
        <el-form-item label="流程类型" prop="flowtype">
          <el-row :gutter="10" class="w-100p">
            <el-col :span="12">
              <vxe-select
                v-model="form.flowtype"
                placeholder="请选择"
                clearable
                filterable
                style="width: 325px"
                :disabled="flowtypeBool"
              >
                <vxe-option
                  v-for="item in flowOptions"
                  :key="item.flowtype"
                  :value="item.flowtype"
                  :label="`${item.flowtype}-${item.flowtypeName}`"
                />
              </vxe-select>
            </el-col>
            <el-col :span="5">
              <el-switch
                v-model="flowtypeBool"
                active-text="通配"
                @change="onSwitchflowtypeBool()"
              />
            </el-col>
          </el-row>
        </el-form-item>
        <el-form-item label="业务类型" prop="businesstype">
          <el-row :gutter="10" class="w-100p">
            <el-col :span="12">
              <vxe-select
                v-model="form.businesstype"
                placeholder="请选择"
                clearable
                filterable
                style="width: 325px"
                :disabled="businesstypeBool"
              >
                <vxe-option
                  v-for="item in businessOptions"
                  :key="item.businesstype"
                  :value="item.businesstype"
                  :label="`${item.businesstype}-${item.businesstypeName}`"
                />
              </vxe-select>
            </el-col>
            <el-col :span="5">
              <el-switch
                v-model="businesstypeBool"
                active-text="通配"
                @change="onSwitchbusinesstypeBool()"
              />
            </el-col>
          </el-row>
        </el-form-item>
        <el-form-item label="费用小类" prop="costClass">
          <el-row :gutter="10" class="w-100p">
            <el-col :span="12">
              <vxe-select
                v-model="form.costClass"
                placeholder="请选择"
                clearable
                multiple
                filterable
                style="width: 325px"
                :disabled="costClassBool"
              >
                <vxe-option
                  v-for="item in costOptions"
                  :key="item.costtype"
                  :value="item.costtype"
                  :label="`${item.costtype}-${item.costtypeName}`"
                />
              </vxe-select>
            </el-col>
            <el-col :span="5">
              <el-switch
                v-model="costClassBool"
                active-text="通配"
                @change="onSwitchcostClassBool()"
              />
            </el-col>
            <!--            <el-col :span="1.5"><b>系数</b></el-col>-->
            <!--            <el-col :span="4">-->
            <!--              <el-input-number-->
            <!--                v-model="form.costClassParam"-->
            <!--                class="w-100p"-->
            <!--                placeholder="请输入"-->
            <!--                controls-position="right"-->
            <!--              />-->
            <!--            </el-col>-->
          </el-row>
        </el-form-item>
        <el-form-item label="销售组织" prop="sellOrg">
          <el-row :gutter="10" class="w-100p">
            <el-col :span="12">
              <el-input
                v-model="form.sellOrg"
                style="width: 325px"
                placeholder="请输入"
                :disabled="sellOrgBool"
              />
            </el-col>
            <el-col :span="5">
              <el-switch v-model="sellOrgBool" active-text="通配" @change="onSwitchsellOrgBool()" />
            </el-col>
            <!--            <el-col :span="1.5"><b>系数</b></el-col>-->
            <!--            <el-col :span="4">-->
            <!--              <el-input-number-->
            <!--                v-model="form.sellOrgParam"-->
            <!--                class="w-100p"-->
            <!--                placeholder="请输入"-->
            <!--                controls-position="right"-->
            <!--              />-->
            <!--            </el-col>-->
          </el-row>
        </el-form-item>
        <el-form-item label="集团" prop="groupName">
          <el-row :gutter="10" class="w-100p">
            <el-col :span="12">
              <el-input
                v-model="form.groupName"
                style="width: 325px"
                placeholder="请输入"
                :disabled="groupNameBool"
              />
            </el-col>
            <el-col :span="5">
              <el-switch
                v-model="groupNameBool"
                active-text="通配"
                @change="onSwitchgroupNameBool()"
              />
            </el-col>
            <!--            <el-col :span="1.5"><b>系数</b></el-col>-->
            <!--            <el-col :span="4">-->
            <!--              <el-input-number-->
            <!--                v-model="form.groupNameParam"-->
            <!--                class="w-100p"-->
            <!--                placeholder="请输入"-->
            <!--                controls-position="right"-->
            <!--              />-->
            <!--            </el-col>-->
          </el-row>
        </el-form-item>
        <el-form-item label="系统" prop="systemCode">
          <el-row :gutter="10" class="w-100p">
            <el-col :span="12">
              <el-input
                v-model="form.systemCode"
                style="width: 325px"
                placeholder="请输入"
                :disabled="systemCodeBool"
              />
            </el-col>
            <el-col :span="5">
              <el-switch
                v-model="systemCodeBool"
                active-text="通配"
                @change="onSwitchsystemCodeBool()"
              />
            </el-col>
            <!--            <el-col :span="1.5"><b>系数</b></el-col>-->
            <!--            <el-col :span="4">-->
            <!--              <el-input-number-->
            <!--                v-model="form.systemCodeParam"-->
            <!--                class="w-100p"-->
            <!--                placeholder="请输入"-->
            <!--                controls-position="right"-->
            <!--              />-->
            <!--            </el-col>-->
          </el-row>
        </el-form-item>
        <el-form-item label="客户" prop="client">
          <el-row :gutter="10" class="w-100p">
            <el-col :span="12">
              <el-input
                v-model="form.client"
                style="width: 325px"
                placeholder="请输入"
                :disabled="clientBool"
              />
            </el-col>
            <el-col :span="5">
              <el-switch v-model="clientBool" active-text="通配" @change="onSwitchclientBool()" />
            </el-col>
            <!--            <el-col :span="1.5"><b>系数</b></el-col>-->
            <!--            <el-col :span="4">-->
            <!--              <el-input-number-->
            <!--                v-model="form.clientParam"-->
            <!--                class="w-100p"-->
            <!--                placeholder="请输入"-->
            <!--                controls-position="right"-->
            <!--              />-->
            <!--            </el-col>-->
          </el-row>
        </el-form-item>
        <el-form-item label="开票方式" prop="invoiceMethodTxt">
          <el-row :gutter="10" class="w-100p">
            <el-col :span="12">
              <el-select
                v-model="form.invoiceMethodTxt"
                placeholder="请选择开票方式"
                :disabled="invoiceMethodBool"
                clearable
                class="w-100p"
              >
                <!--                <el-option key="贸易勾选" label="贸易勾选" value="贸易勾选"></el-option>-->
                <!--                <el-option key="直接开票" label="直接开票" value="直接开票"></el-option>-->
                <!--                <el-option key="对账前开票" label="对账前开票" value="对账前开票"></el-option>-->
                <el-option
                  v-for="item in invoice_method_txt"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                >
                </el-option>
              </el-select>
            </el-col>
            <el-col :span="5">
              <el-switch
                v-model="invoiceMethodBool"
                active-text="通配"
                @change="onSwitchinvoiceMethodBool()"
              />
            </el-col>
            <!--            <el-col :span="1.5"><b>系数</b></el-col>-->
            <!--            <el-col :span="4">-->
            <!--              <el-input-number-->
            <!--                v-model="form.invoiceMethodTxtParam"-->
            <!--                class="w-100p"-->
            <!--                placeholder="请输入"-->
            <!--                controls-position="right"-->
            <!--              />-->
            <!--            </el-col>-->
          </el-row>
        </el-form-item>
        <el-form-item label="单据风险等级" prop="documentRisk">
          <el-row :gutter="10" class="w-100p">
            <el-col :span="12">
              <el-select
                v-model="form.documentRisk"
                placeholder="请选择单据风险等级"
                :disabled="documentRiskBool"
                clearable
                class="w-100p"
              >
                <el-option key="低" label="低" value="低"></el-option>
                <el-option key="中" label="中" value="中"></el-option>
                <el-option key="高" label="高" value="高"></el-option>
              </el-select>
            </el-col>
            <el-col :span="5">
              <el-switch
                v-model="documentRiskBool"
                active-text="通配"
                @change="onSwitchdocumentRiskBool()"
              />
            </el-col>
            <!--            <el-col :span="1.5"><b>系数</b></el-col>-->
            <!--            <el-col :span="4">-->
            <!--              <el-input-number-->
            <!--                v-model="form.documentRiskParam"-->
            <!--                class="w-100p"-->
            <!--                placeholder="请输入"-->
            <!--                controls-position="right"-->
            <!--              />-->
            <!--            </el-col>-->
          </el-row>
        </el-form-item>
        <el-form-item label="申请人信用等级" prop="applicantCredit">
          <el-row :gutter="10" class="w-100p">
            <el-col :span="12">
              <el-select
                v-model="form.applicantCredit"
                class="w-100p"
                placeholder="请选择申请人信用等级"
                :disabled="applicantCreditBool"
                clearable
              >
                <el-option key="A" label="A" value="A"></el-option>
                <el-option key="B" label="B" value="B"></el-option>
                <el-option key="C" label="C" value="C"></el-option>
              </el-select>
            </el-col>
            <el-col :span="5">
              <el-switch
                v-model="applicantCreditBool"
                active-text="通配"
                @change="onSwitchapplicantCreditBool()"
              />
            </el-col>
            <!--            <el-col :span="1.5"><b>系数</b></el-col>-->
            <!--            <el-col :span="4">-->
            <!--              <el-input-number-->
            <!--                v-model="form.applicantCreditParam"-->
            <!--                class="w-100p"-->
            <!--                placeholder="请输入"-->
            <!--                controls-position="right"-->
            <!--              />-->
            <!--            </el-col>-->
          </el-row>
        </el-form-item>
        <el-form-item label="智能审核结果" class="w-100p" prop="auditResultCvm" style="">
          <el-row :gutter="10" class="w-100p">
            <el-col :span="12">
              <el-select
                v-model="form.auditResultCvm"
                class="w-100p"
                placeholder="请选择智能审核结果"
                clearable
                :disabled="auditResultCvmBool"
              >
                <el-option key="通过" label="通过" value="通过"></el-option>
                <el-option key="不通过" label="不通过" value="不通过"></el-option>
              </el-select>
            </el-col>
            <el-col :span="5">
              <el-switch
                v-model="auditResultCvmBool"
                active-text="通配"
                @change="onSwitchauditResultCvmBool()"
              />
            </el-col>
          </el-row>
        </el-form-item>
        <el-form-item label="是否人工审核" prop="auditIsPerson">
          <el-row :gutter="10" class="w-100p">
            <el-col :span="12">
              <el-select
                v-model="form.auditIsPerson"
                class="w-100p"
                placeholder="请选择是否人工审核"
                clearable
              >
                <el-option
                  v-for="dict in documentrisk_people"
                  :key="dict.value"
                  :label="dict.label"
                  :value="parseInt(dict.value)"
                ></el-option>
              </el-select>
            </el-col>
          </el-row>
        </el-form-item>
        <el-form-item label="优先级" prop="documentLevel">
          <el-row :gutter="10" class="w-100p">
            <el-col :span="12">
              <el-input-number
                v-model="form.documentLevel"
                class="w-100p"
                :min="0"
                :max="5"
                placeholder="请输入优先级"
                controls-position="right"
              />
            </el-col>
          </el-row>
        </el-form-item>
        <el-form-item label="单据类型" prop="documentTypeCode">
          <el-row :gutter="10" class="w-100p">
            <el-col :span="12">
              <el-select
                v-model="form.documentTypeCode"
                filterable
                class="w-100p"
                placeholder="请输入单据类型"
                @change="onChangeDocumentType"
                clearable
              >
                <el-option
                  v-for="item in documentTypeList"
                  :key="item.documentTypeCode"
                  :label="item.documentTypeDesc"
                  :value="item.documentTypeCode"
                ></el-option>
              </el-select>
            </el-col>
          </el-row>
        </el-form-item>
        <el-form-item label="一审" prop="auditPostFirst">
          <el-row :gutter="10" class="w-100p">
            <el-col :span="12">
              <el-select v-model="form.auditPostFirst" filterable class="w-100p" placeholder="请选择一审岗">
                <el-option :key="'-'" :label="'-'" :value="'-'"></el-option>
                <el-option
                  v-for="item in postJson.共享一审岗"
                  :key="item.postDesc"
                  :label="item.postName"
                  :value="item.postDesc"
                >
                  <el-row>
                    <el-col :span="16">
                      <span style="font-size: 13px">{{ item.postName }}</span></el-col
                    >
                    <el-col :span="8"
                      ><span style="color: var(--el-text-color-secondary); font-size: 13px">{{
                        item.postDesc
                      }}</span></el-col
                    >
                  </el-row>
                </el-option>
              </el-select>
            </el-col>
          </el-row>
        </el-form-item>
        <el-form-item label="二审" prop="auditPostSecond">
          <el-row :gutter="10" class="w-100p">
            <el-col :span="12">
              <el-select v-model="form.auditPostSecond" filterable class="w-100p" placeholder="请选择二审岗">
                <el-option :key="'-'" :label="'-'" :value="'-'"></el-option>
                <el-option
                  v-for="item in postJson.共享二审岗"
                  :key="item.postDesc"
                  :label="item.postName"
                  :value="item.postDesc"
                >
                  <el-row>
                    <el-col :span="16">
                      <span style="font-size: 13px">{{ item.postName }}</span></el-col
                    >
                    <el-col :span="8"
                      ><span style="color: var(--el-text-color-secondary); font-size: 13px">{{
                        item.postDesc
                      }}</span></el-col
                    >
                  </el-row>
                </el-option>
              </el-select>
            </el-col>
            <el-col :span="1.5"><b>生效条件</b></el-col>
            <el-col :span="4.5">
              <el-select
                v-model="form.postSecondActiveCondition"
                class="w-100p"
                placeholder="请选择"
                clearable
              >
                <el-option
                  v-for="dict in split_post_second_condition"
                  :key="dict.value"
                  :value="dict.value"
                  :label="dict.label"
                ></el-option>
              </el-select>
            </el-col>
          </el-row>
        </el-form-item>
        <el-form-item label="退单" prop="auditPostReject">
          <el-row :gutter="10" class="w-100p">
            <el-col :span="12">
              <el-select v-model="form.auditPostReject" filterable class="w-100p" placeholder="请选择退单岗">
                <el-option :key="'-'" :label="'-'" :value="'-'"></el-option>
                <el-option
                  v-for="item in postJson.共享退单岗"
                  :key="item.postDesc"
                  :label="item.postName"
                  :value="item.postDesc"
                >
                  <el-row>
                    <el-col :span="16">
                      <span style="font-size: 13px">{{ item.postName }}</span></el-col
                    >
                    <el-col :span="8"
                      ><span style="color: var(--el-text-color-secondary); font-size: 13px">{{
                        item.postDesc
                      }}</span></el-col
                    >
                  </el-row>
                </el-option>
              </el-select>
            </el-col>
          </el-row>
        </el-form-item>
        <el-form-item label="特定岗位条件指标" prop="levelMinScore">
          <el-row :gutter="9" class="w-100p">
            <el-col :span="2.5"><b>最小</b></el-col>
            <el-col :span="7">
              <el-input-number
                      v-model="form.levelMinScore"
                      class="w-100p"
                      placeholder=""
                      controls-position="right"
              />
            </el-col>
            <el-col :span="2.5"><b>最大</b></el-col>
            <el-col :span="7">
              <el-input-number
                v-model="form.levelMaxScore"
                class="w-100p"
                placeholder=""
                controls-position="right"
              />
            </el-col>
<!--            <el-col :span="1.5"><b>系数</b></el-col>-->
<!--            <el-col :span="4">-->
<!--              <el-input-number-->
<!--                v-model="form.levelScoreParam"-->
<!--                class="w-100p"-->
<!--                placeholder=""-->
<!--                controls-position="right"-->
<!--              />-->
<!--            </el-col>-->
          </el-row>
        </el-form-item>

        <el-form-item label="备注" prop="remark">
          <el-row :gutter="10" class="w-100p">
            <el-col :span="24">
              <el-input v-model="form.remark" :rows="3" type="textarea" placeholder="请输入内容" />
            </el-col>
          </el-row>
        </el-form-item>
        <el-form-item>
          <el-row justify="end" class="w-100p">
            <el-col :span="6">
              <el-button type="primary" @click="submitForm">确 定</el-button>
              <el-button @click="cancel">取 消</el-button>
            </el-col>
          </el-row>
        </el-form-item>
      </el-form>
    </vxe-modal>

    <!--页面模板配置-->
    <el-dialog :title="'配置页面布局模板'" v-model="showLayoutSet" width="500" draggable>
      <el-form label-width="150px">
        <el-form-item>
          <template #label>
            <span>
              <el-tooltip content="请选择 公司/部门/小组 以配置布局模板" placement="top">
                <el-icon><question-filled /></el-icon>
              </el-tooltip>
              布局模板配置对象
            </span>
          </template>
          <!--选择部门-->
          <el-tree-select
            v-model="layoutDeptId"
            :data="deptOptions"
            :props="{ value: 'deptId', label: 'deptName', children: 'children' }"
            value-key="deptId"
            placeholder="选择上级部门"
            check-strictly
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-row justify="end">
          <el-button type="primary" @click="setTemplate">确定</el-button>
          <el-button type="info" @click="showLayoutSet = false">取消</el-button>
        </el-row>
      </template>
    </el-dialog>

    <!-- 导入对话框 -->
    <el-dialog :title="upload.title" v-model="upload.open" width="400px" append-to-body draggable>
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
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip text-center">
            <span>仅允许导入xls、xlsx格式文件。</span>
            <el-link
              type="primary"
              :underline="false"
              style="font-size: 12px; vertical-align: baseline"
              @click="importTemplate"
              >下载模板</el-link
            >
          </div>
        </template>
      </el-upload>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitFileForm">确 定</el-button>
          <el-button @click="upload.open = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="DocumenSpilit">
/** import引入 */
import {
    listDocumenSpilit,
    getDocumenSpilit,
    delDocumenSpilit,
    addDocumenSpilit,
    updateDocumenSpilit,
    splitSelect,
    doSplit
} from '@//api/work/DocumenSpilit'
import Sortable from 'sortablejs'
import { getlayout, saveLayoutDept, saveLayoutPersonal } from '@//api/system/layout'
import { getCurrentInstance, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { getDept, listDept } from '@//api/system/dept'
import { getToken } from '@//utils/auth'
import { listAllWorkDocumenMdata } from '@//api/work/WorkDocumenMdata'

/** 变量 */
const { proxy } = getCurrentInstance()
const {
    documentrisk_people,
    documentrisk_credit,
    documentrisk_result,
    documentrisk_level,
    split_post_second_condition,
    common_boolean,
    invoice_method_txt
} = proxy.useDict(
        'documentrisk_people',
        'documentrisk_credit',
        'documentrisk_result',
        'documentrisk_level',
        'split_post_second_condition',
        'common_boolean',
        'invoice_method_txt'
)

const DocumenSpilitList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(false)
const ids = ref([])
const secondIds = ref([])
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref('')
const showDetail = ref(false)
const postJson = ref()
// 几个字段是否通配
const flowtypeBool = ref(false)
const businesstypeBool = ref(false)
const costClassBool = ref(false)
const sellOrgBool = ref(false)
const groupNameBool = ref(false)
const systemCodeBool = ref(false)
const clientBool = ref(false)
const invoiceMethodBool = ref(false)
const documentRiskBool = ref(false)
const applicantCreditBool = ref(false)
const auditResultCvmBool = ref(false)

// 主数据
const businessOptions = ref([])
const costOptions = ref([])
const flowOptions = ref([])
// 单据类型主数据
const documentTypeList = ref()

/** 显隐列相关配置 */
let sortable
const showPopover = ref(false)
const tableRef = ref()
const tableData = reactive({
    key: new Date().getTime(),
    data: [],
    checkedColumnList: [
        {
            label: '',
            prop: 'selection',
            width: '50',
            visible: true
        },
        {
            label: '序号',
            prop: 'orderNum',
            width: '60',
            visible: true
        },

      {
        label: '流程类型 100',
        prop: 'flowtype',
        width: '200',
        visible: true
      },
      {
        label: '业务类型 1000',
            prop: 'businesstype',
            width: '200',
            visible: true
        },
        {
            label: '费用小类 10000',
            prop: 'costClass',
            width: '200',
            visible: true
        },
        {
            label: '销售组织 1300',
            prop: 'sellOrg',
            width: '200',
            visible: true
        },
        {
            label: '集团 1500',
            prop: 'groupName',
            width: '200',
            visible: true
        },
        {
            label: '系统 3000',
            prop: 'systemCode',
            width: '200',
            visible: true
        },
        {
            label: '客户',
            prop: 'client',
            width: '200',
            visible: true
        },
        {
            label: '开票方式',
            prop: 'invoiceMethodTxt',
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
            label: '信用等级',
            prop: 'applicantCredit',
            width: '200',
            visible: true
        },
        {
            label: '智能审核结果',
            prop: 'auditResultCvm',
            width: '200',
            visible: true
        },
        {
            label: '是否人工审核',
            prop: 'auditIsPerson',
            width: '150',
            visible: true
        },
        {
            label: '优先级',
            prop: 'documentLevel',
            width: '150',
            visible: true
        },
        {
            label: '单据类型编码',
            prop: 'documentTypeCode',
            width: '150',
            visible: true
        },
        {
            label: '单据类型',
            prop: 'documentTypeDesc',
            width: '150',
            visible: true
        },
        {
            label: '一审',
            prop: 'auditPostFirst',
            width: '300',
            visible: true
        },
        {
            label: '二审',
            prop: 'auditPostSecond',
            width: '300',
            visible: true
        },
        {
            label: '二审生效条件',
            prop: 'postSecondActiveCondition',
            width: '200',
            visible: false
        },
        {
            label: '退单',
            prop: 'auditPostReject',
            width: '300',
            visible: true
        },
      {
        label: '特定岗位条件指标',
        prop: 'levelMinScore',
        width: '300',
        visible: true
      },
        {
            label: '最新修改时间',
            prop: 'updateTime',
            width: '150',
            visible: true
        },
        {
            label: '最新修改人',
            prop: 'updateBy',
            width: '150',
            visible: true
        },
        {
            label: '备注',
            prop: 'remark',
            width: '300',
            visible: true
        }
    ]
})
// 表格相关数据
const columnList = ref([
    {
        label: '',
        prop: 'selection',
        width: '50',
        visible: true
    },
    {
        label: '序号',
        prop: 'orderNum',
        width: '60',
        visible: true
    },

    {
        label: '流程类型',
        prop: 'flowtype',
        width: '200',
        visible: true
    },
    {
        label: '业务类型',
        prop: 'businesstype',
        width: '200',
        visible: true
    },
    {
        label: '费用小类',
        prop: 'costClass',
        width: '200',
        visible: true
    },
    {
        label: '销售组织',
        prop: 'sellOrg',
        width: '200',
        visible: true
    },
    {
        label: '集团',
        prop: 'groupName',
        width: '200',
        visible: true
    },
    {
        label: '系统',
        prop: 'systemCode',
        width: '200',
        visible: true
    },
    {
        label: '客户',
        prop: 'client',
        width: '200',
        visible: true
    },
    {
        label: '开票方式',
        prop: 'invoiceMethodTxt',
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
        label: '信用等级',
        prop: 'applicantCredit',
        width: '200',
        visible: true
    },
    {
        label: '智能审核结果',
        prop: 'auditResultCvm',
        width: '200',
        visible: true
    },
    {
        label: '是否人工审核',
        prop: 'auditIsPerson',
        width: '150',
        visible: true
    },
    {
        label: '优先级',
        prop: 'documentLevel',
        width: '150',
        visible: true
    },
    {
        label: '单据类型编码',
        prop: 'documentTypeCode',
        width: '150',
        visible: true
    },
    {
        label: '单据类型',
        prop: 'documentTypeDesc',
        width: '150',
        visible: true
    },
    {
        label: '一审',
        prop: 'auditPostFirst',
        width: '300',
        visible: true
    },
    {
        label: '二审',
        prop: 'auditPostSecond',
        width: '300',
        visible: true
    },
    {
        label: '二审生效条件',
        prop: 'postSecondActiveCondition',
        width: '200',
        visible: false
    },
    {
        label: '退单',
        prop: 'auditPostReject',
        width: '300',
        visible: true
    },
  {
    label: '特定岗位条件指标',
    prop: 'levelMinScore',
    width: '300',
    visible: true
  },
    {
        label: '最新修改时间',
        prop: 'updateTime',
        width: '150',
        visible: true
    },
    {
        label: '最新修改人',
        prop: 'updateBy',
        width: '150',
        visible: true
    },
    {
        label: '备注',
        prop: 'remark',
        width: '300',
        visible: true
    }
])
const showLayoutSet = ref(false) // 显示布局配置dialog

/** 用户导入参数 */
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
    url: `${import.meta.env.VITE_APP_BASE_API}/work/DocumenSpilit/importData`
})

const data = reactive({
    form: {},
    queryParams: {
        pageNum: 1,
        pageSize: 10,
        flowtype: null,
        businesstype: null,
        costClass: null,
        sellOrg: null,
        groupName: null,
        systemCode: null,
        client: null,
        invoiceMethod: null,
        invoiceMethodTxt: null,
        documentRisk: null,
        applicantCredit: null,
        auditResultCvm: null,
        auditIsPerson: null,
        auditPostFirst: null,
        auditPostSecond: null,
        auditPostReject: null,
        documentLevel: null,
        fetchDocuParam: null,
        pendingParam: null
    },
    rules: {
        flowtype: [{ required: true, message: '流程类型不能为空', trigger: 'blur' }],
        businesstype: [{ required: true, message: '业务类型不能为空', trigger: 'blur' }],
        costClass: [{ required: true, message: '费用小类不能为空', trigger: 'blur' }],
        sellOrg: [{ required: true, message: '销售组织不能为空', trigger: 'blur' }],
        groupName: [{ required: true, message: '集团不能为空', trigger: 'blur' }],
        systemCode: [{ required: true, message: '系统不能为空', trigger: 'blur' }],
        client: [{ required: true, message: '客户不能为空', trigger: 'blur' }],
        invoiceMethodTxt: [{ required: true, message: '开票方式不能为空', trigger: 'blur' }],
        documentRisk: [{ required: true, message: '单据风险等级不能为空', trigger: 'blur' }],
        applicantCredit: [{ required: true, message: '申请人信用等级不能为空', trigger: 'blur' }],
        auditResultCvm: [{ required: true, message: '智能审核结果不能为空', trigger: 'blur' }],
        auditIsPerson: [{ required: true, message: '是否人工审核不能为空', trigger: 'blur' }],
        documentLevel: [{ required: true, message: '优先级不能为空', trigger: 'blur' }],
        documentTypeCode: [{ required: true, message: '单据类型不能为空', trigger: 'blur' }]
    }
})

const { queryParams, form, rules } = toRefs(data)

/** 方法 */
onMounted(() => {
    _initSetLayout()
    initTableHeaderDrag() // 初始化拖拽事件
    initSplitSelect()
})

// 初始化sortable
function initTableHeaderDrag() {
    if (sortable) {
        sortable.destroy()
    }
    const el = tableRef.value.$el.querySelector('.el-table__header-wrapper tr')
    sortable = Sortable.create(el, {
        animation: 500,
        onEnd(evt) {
            const oldItem = tableData.checkedColumnList[evt.oldIndex]
            tableData.checkedColumnList.splice(evt.oldIndex, 1)
            tableData.checkedColumnList.splice(evt.newIndex, 0, oldItem)
            tableData.key = new Date().getTime() // 变更key，强制重绘table。如果不强制变更的话，会出现一些奇奇怪怪的问题，列宽度调整也会出现问题

            nextTick(() => {
                initTableHeaderDrag() // 因为table被强制重新绘制，因此需要重新监听
            })
        }
    })
}
function handleHeaderDragend(newWidth, oldWidth, column, event) {
    for (const item of tableData.checkedColumnList) {
        if (item.label === column.label) {
            item.width = newWidth
        }
    }
    initTableHeaderDrag() // 重新注册，防止变更宽度后无法拖动
}
// 显隐列执行的操作
function changeCol() {
    const curShowList = [] // 当前visible的元素的prop列表
    for (const item of columnList.value) {
        if (item.visible === true) {
            curShowList.push({ content: item, tag: false })
        }
    }
    // console.log("curShowList",curShowList)
    const tempList = []
    for (const val of tableData.checkedColumnList) {
        for (const i of curShowList) {
            if (i.content.prop === val.prop) {
                i.tag = true
                tempList.push(val)
            }
        }
    }
    // 检查没加进去的
    for (const j of curShowList) {
        if (!j.tag) {
            tempList.push(j.content)
        }
    }
    tableData.checkedColumnList = tempList
    // console.log("tableData.checkedColumnList",tableData.checkedColumnList);
    // console.log("=>",tableData.checkedColumnList);
}
function _initSetLayout() {
    // setColumn(tableData.checkedColumnList);
    getlayout('work_DocumenSpilit').then((res) => {
        // 查询到了用户自定义布局
        if (res.msg !== null && res.msg !== undefined) {
            // 1. 将布局json赋值给checkedColumnList
            const list = JSON.parse(res.msg)
            // console.log(typeof (list));
            // console.log(list);
            tableData.checkedColumnList = list
            // 2. 将visible信息给到columnList
            const visibleList = []
            for (const item of list) {
                if (item.visible) {
                    visibleList.push(item.prop)
                }
            }
            for (const val of columnList.value) {
                if (!(visibleList.indexOf(val.prop) !== -1)) {
                    val.visible = false
                }
            }
        }
        // 未查询到用户自定义布局，用原始布局即可
    })
}
// 个人保存布局
function _saveLayoutPersonal() {
    saveLayoutPersonal(JSON.stringify(tableData.checkedColumnList), 'work_DocumenSpilit').then(
            (res) => {
                if (res.code === 200) {
                    proxy.$modal.notifySuccess(res.msg)
                } else {
                    proxy.$modal.notifyError(res.msg)
                }
                showPopover.value = false
            }
    )
}

// 设置布局模板
const deptOptions = ref([])
const layoutDeptId = ref() // 布局模板对应的部门
function handleLayoutSet() {
    showLayoutSet.value = true
    listDept().then((response) => {
        deptOptions.value = proxy.handleTree(response.data, 'deptId')
    })
}
// 设置布局模板
function setTemplate() {
    getDept(layoutDeptId.value).then((res) => {
        proxy.$modal.confirm(`模板配置选择的对象为 ${res.data.deptName}`).then(() => {
            // 发送配置到后端
            saveLayoutDept(
                    JSON.stringify(tableData.checkedColumnList),
                    'work_DocumenSpilit',
                    layoutDeptId.value
            ).then((res) => {
                if (res.code === 200) {
                    proxy.$modal.notifySuccess(res.msg)
                } else {
                    proxy.$modal.notifyError(res.msg)
                }
                showLayoutSet.value = false
                showPopover.value = false
            })
        })
    })
}

/* 判断是否标注出警告行 */
function tableRowClassName({ row, rowIndex }) {
    if (row.effectiveLeft < 0) {
        // console.log("ok: ",row.effectiveLeft)
        return 'warning-row'
    }

    return ''
}

/** 单击选中行数据 */
function onClickRow(row) {
    proxy.$refs.tableRef.toggleRowSelection(row)
}
/** 保存选中的数据编号 */
function getRowKey(row) {
    return row.id // 真理针对具体的id字段名修改
}

/** 查询分单规则列表 */
function getList() {
    loading.value = true
    listDocumenSpilit(queryParams.value).then((response) => {
        DocumenSpilitList.value = response.rows
        total.value = response.total
        loading.value = false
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
        flowtype: null,
        businesstype: null,
        costClass: null,
        sellOrg: null,
        groupName: null,
        systemCode: null,
        client: null,
        invoiceMethod: null,
        invoiceMethodTxt: null,
        documentRisk: null,
        applicantCredit: null,
        auditResultCvm: null,
        auditIsPerson: null,
        auditPostFirst: null,
        auditPostSecond: null,
        isPostSecondActive: null,
        // 二审生效条件
        postSecondActiveCondition: '0',
        auditPostReject: null,
        createBy: null,
        createTime: null,
        updateBy: null,
        updateTime: null,
        remark: null,
        isDeleted: null,
        documentLevel: null,
        fetchDocuParam: null,
        pendingParam: null,
        version: null,
        flowtypeParam: null,
        businesstypeParam: null,
        costClassParam: null,
        sellOrgParam: null,
        groupNameParam: null,
        systemCodeParam: null,
        clientParam: null,
        invoiceMethodTxtParam: null,
        documentRiskParam: null,
        applicantCreditParam: null,
        auditResultCvmParam: null,
      levelMinScore: null,
      levelMaxScore: null,
      levelScoreParam: null
    }
    proxy.resetForm('DocumenSpilitRef')
    flowtypeBool.value = false
    businesstypeBool.value = false
    costClassBool.value = false
    sellOrgBool.value = false
    groupNameBool.value = false
    systemCodeBool.value = false
    clientBool.value = false
    invoiceMethodBool.value = false
    documentRiskBool.value = false
    applicantCreditBool.value = false
    auditResultCvmBool.value = false
}

/** 搜索按钮操作 */
function handleQuery() {
    queryParams.value.pageNum = 1
    getList()
}

/** 重置按钮操作 */
function resetQuery() {
    proxy.resetForm('queryRef')
    handleQuery()
}

// 多选框选中数据
function handleSelectionChange(selection) {
    ids.value = selection.map((item) => item.id)
    secondIds.value = selection.map((item) => item.secondId)
    single.value = selection.length != 1
    multiple.value = !selection.length
}

/** 获取一审、二审、三审 */
function initSplitSelect() {
    splitSelect().then((res) => {
        // let resJson = JSON.parse(res.data);
        postJson.value = res.data
        console.log(postJson.value)
    })
}

/** 新增按钮操作 */
function handleAdd() {
    reset()
    getDocumenSpilit().then((response) => {
        businessOptions.value = response.businesstypes
        costOptions.value = response.costtypes
        flowOptions.value = response.flowtypes
        open.value = true
        title.value = '添加分单规则'
    })
}

function handleCost() {}
/** 修改按钮操作 */
function handleUpdate(row) {
    reset()
    const _id = row.id || ids.value
    getDocumenSpilit(_id).then((response) => {
        form.value = response.data
        form.value.costClass = response.costClassList
        businessOptions.value = response.businesstypes
        costOptions.value = response.costtypes
        flowOptions.value = response.flowtypes
        open.value = true
        title.value = '修改分单规则'
        // 设定几个switch的boolean值
        if (form.value.flowtype === '通配') {
            flowtypeBool.value = true
        }
        if (form.value.businesstype === '通配') {
            businesstypeBool.value = true
        }
        if (form.value.costClass && form.value.costClass[0] === '通配') {
            costClassBool.value = true
        }
        if (form.value.sellOrg === '通配') {
            sellOrgBool.value = true
        }
        if (form.value.groupName === '通配') {
            groupNameBool.value = true
        }
        if (form.value.systemCode === '通配') {
            systemCodeBool.value = true
        }
        if (form.value.client === '通配') {
            clientBool.value = true
        }
        if (form.value.invoiceMethodTxt === '通配') {
            invoiceMethodBool.value = true
        }
        if (form.value.documentRisk === '通配') {
            documentRiskBool.value = true
        }
        if (form.value.applicantCredit === '通配') {
            applicantCreditBool.value = true
        }
        if (form.value.auditResultCvm === '通配') {
            auditResultCvmBool.value = true
        }
    })
}
/** 提交按钮 */
function submitForm() {
    proxy.$refs.DocumenSpilitRef.validate((valid) => {
        if (valid) {
            if (form.value.id != null) {
                updateDocumenSpilit(form.value).then(() => {
                    proxy.$modal.notifySuccess('修改成功')
                    open.value = false
                    getList()
                })
            } else {
                addDocumenSpilit(form.value).then(() => {
                    proxy.$modal.notifySuccess('新增成功')
                    open.value = false
                    getList()
                })
            }
        }
    })
}

/** 删除按钮操作 */
function handleDelete(row) {
    const _secondIds = row.id || secondIds.value
    console.log(_secondIds)
    proxy.$modal
            .confirm('是否确认删除')
            .then(function () {
                return delDocumenSpilit(_secondIds)
            })
            .then(() => {
                getList()
                proxy.$modal.notifySuccess('删除成功')
            })
            .catch(() => {})
}

/** 导出按钮操作 */
function handleExport() {
    proxy.download(
            'work/DocumenSpilit/export',
            {
                ...queryParams.value
            },
            `分单规则_${new Date().getTime()}.xlsx`
    )
}

/** 打开详细drawer */
function onOpenDetail(row) {
    reset()
    const _id = row.id || ids.value
    getDocumenSpilit(_id).then((response) => {
        form.value = response.data
        showDetail.value = true
    })
}
/** 关闭详细drawer */
function onCancelDetail() {
    showDetail.value = false
}

/** 导入按钮操作 */
function handleImport() {
    upload.title = '分单规则导入'
    upload.open = true
}
/** 下载模板操作 */
function importTemplate() {
    proxy.download(
            'work/DocumenSpilit/importTemplate',
            {},
            `DocumenSpilit_template_${new Date().getTime()}.xlsx`
    )
}
/** 文件上传中处理 */
const handleFileUploadProgress = (event, file, fileList) => {
    upload.isUploading = true
}
/** 文件上传成功处理 */
const handleFileSuccess = (response, file, fileList) => {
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
/** 提交上传文件 */
function submitFileForm() {
    proxy.$refs.uploadRef.submit()
}
// 通配的转换
function onSwitchflowtypeBool() {
    if (flowtypeBool.value) {
        form.value.flowtype = '通配'
    } else {
        form.value.flowtype = null
    }
}
function onSwitchbusinesstypeBool() {
    if (businesstypeBool.value) {
        form.value.businesstype = '通配'
    } else {
        form.value.businesstype = null
    }
}
function onSwitchcostClassBool() {
    if (costClassBool.value) {
        form.value.costClass = ['通配']
    } else {
        form.value.costClass = []
    }
}
function onSwitchsellOrgBool() {
    if (sellOrgBool.value) {
        form.value.sellOrg = '通配'
    } else {
        form.value.sellOrg = null
    }
}
function onSwitchgroupNameBool() {
    if (groupNameBool.value) {
        form.value.groupName = '通配'
    } else {
        form.value.groupName = null
    }
}
function onSwitchsystemCodeBool() {
    if (systemCodeBool.value) {
        form.value.systemCode = '通配'
    } else {
        form.value.systemCode = null
    }
}
function onSwitchclientBool() {
    if (clientBool.value) {
        form.value.client = '通配'
    } else {
        form.value.client = null
    }
}
function onSwitchinvoiceMethodBool() {
    if (invoiceMethodBool.value) {
        form.value.invoiceMethodTxt = '通配'
    } else {
        form.value.invoiceMethodTxt = null
    }
}
function onSwitchdocumentRiskBool() {
    if (documentRiskBool.value) {
        form.value.documentRisk = '通配'
    } else {
        form.value.documentRisk = null
    }
}
function onSwitchapplicantCreditBool() {
    if (applicantCreditBool.value) {
        form.value.applicantCredit = '通配'
    } else {
        form.value.applicantCredit = null
    }
}
function onSwitchauditResultCvmBool() {
    if (auditResultCvmBool.value) {
        form.value.auditResultCvm = '通配'
    } else {
        form.value.auditResultCvm = null
    }
}

// 单据类型编码发生改变后，级联修改到单据类型上
function onChangeDocumentType() {
    documentTypeList.value.forEach(function (item) {
        if (item.documentTypeCode === form.value.documentTypeCode) {
            form.value.documentTypeDesc = item.documentTypeDesc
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
    console.log(tableHeight.value)
}

onMounted(() => {
    // 调用 calculateFirstSectionHeight 函数来计算并更新第一部分的 高
    calculateFirstSectionHeight()
    // 使用 window.addEventListener 监听窗口大小变化事件，在窗口大小发生变化时自动重新计算和更新第一部分的高度。
    window.addEventListener('resize', calculateFirstSectionHeight)
})

onBeforeUnmount(() => {
    // 取消监听窗口大小变化事件，以避免出现内存泄漏。
    window.removeEventListener('resize', calculateFirstSectionHeight)
})

onMounted(() => {
    getList()
    // 获取单据类型主数据
    listAllWorkDocumenMdata().then((response) => {
        documentTypeList.value = response.data
    })
})
</script>

<style lang="scss" scoped>
.common-card {
  margin-bottom: 20px;
  border: 0px;
  border-radius: 10px;
  padding: 10px;
}
.common-card-form {
  margin-bottom: 20px;
  border: 0px;
  border-radius: 10px;
  padding: 10px;
  padding: 10px 10px 0px 10px !important;
}
.drawer-title {
  font-weight: bold;
  font-size: 16px;
  color: #000000;
}
.tip-text {
  font-size: small;
  color: #418ab3;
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
.common-width {
  width: 180px;
}
:deep(.el-descriptions__label.el-descriptions__cell.is-bordered-label) {
  width: 130px;
}
.form-mb-0 {
  :deep(.el-form-item--default) {
    margin-bottom: 0px;
  }
}
.el-item-width {
  .el-form-item {
    width: 300px;
  }
}
.m-t-30 {
  margin-top: 30px;
}
.m-30 {
  margin: 30px;
}
.m-t-50 {
  margin-top: 20px;
}
.p-10 {
  padding: 10px;
}
.w-100p {
  width: 100%;
}
</style>
