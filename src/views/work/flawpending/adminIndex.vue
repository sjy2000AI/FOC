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
      <vxe-form-item title="流程编号" field="processNumber" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.processNumber"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="瑕疵节点名称" field="currentNodeName" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.currentNodeName"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="瑕疵责任节点ID" field="currentNodeId" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.currentNodeId"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="瑕疵人工号" field="ownerId" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.ownerId"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="上一节点名称" field="preNodeName" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.preNodeName"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="下一节点名称" field="nextNodeName" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.nextNodeName"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="业务单号" field="documentNumber" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.documentNumber"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="推送轮次" field="pushTimes" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.pushTimes"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="申诉次数 0 是无，1是1次，2是2次,3 是3次"
        field="appealTime"
        :span="6"
        :item-render="{}"
      >
        <template #default="{ data }">
          <vxe-input
            v-model="data.appealTime"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="审核岗审核结果" field="approveRes" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.approveRes"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="发生时间" field="approveTime" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input v-model="data.approveTime" placeholder="日期选择" type="datetime"></vxe-input>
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
      <vxe-form-item title="二次申诉审批结果" field="appealReconResult" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-select v-model="data.appealReconResult" placeholder="请选择" clearable>
            <vxe-option
              v-for="dict in common_boolean"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </vxe-select>
        </template>
      </vxe-form-item>
      <vxe-form-item title="是否瑕疵 0否1是" field="isXcFlag" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.isXcFlag"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item
        title="瑕疵单据状态0未开始 1进行中 9已完成"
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
      <vxe-form-item title="流程号" field="flowInstanceId" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.flowInstanceId"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="流程类型" field="procType" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.procType"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="瑕疵提单组织" field="currentDept" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.currentDept"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="退单岗ID" field="instanceRejectId" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.instanceRejectId"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="退单岗" field="instanceRejectName" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.instanceRejectName"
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
              v-hasPermi="['work:flawpending:add']"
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
              v-hasPermi="['work:flawpending:edit']"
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
              v-hasPermi="['work:flawpending:remove']"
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
            v-hasPermi="['work:flawpending:import']"
          />
        </el-tooltip>
        <!--导出-->
        <el-tooltip effect="dark" :content="'导出'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-download"
            @click="handleExport"
            v-hasPermi="['work:flawpending:export']"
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
      :data="flawpendingList"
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
            <input
              v-for="(option, index) in column.filters"
              :key="index"
              v-model="option.data"
              @input="$panel.changeOption($event, !!option.data, option)"
              @keyup.enter="$panel.confirmFilter()"
              @change="clearSelected"
              placeholder="按回车确认筛选"
            />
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
      show-zoom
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
          <vxe-form-item field="processNumber" title="流程编号" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.processNumber" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="loopName" title="循环名称" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.loopName" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="loopDetail" title="循环明细" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.loopDetail" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="currentNodeName" title="瑕疵节点名称" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.currentNodeName" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="currentNodeId" title="瑕疵责任节点ID" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.currentNodeId" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="ownerId" title="瑕疵人工号" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.ownerId" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="preNodeName" title="上一节点名称" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.preNodeName" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="nextNodeName" title="下一节点名称" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.nextNodeName" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="documentNumber" title="业务单号" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.documentNumber" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="pushTimes" title="推送轮次" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.pushTimes" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="appealTime" title="申诉次数" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.appealTime" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="approveRes" title="审核岗审核结果" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.approveRes" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="approveTime" title="发生时间" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input
                v-model="data.approveTime"
                placeholder="日期选择"
                type="datetime"
              ></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item field="documentType" title="单据类型" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.documentType" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="processType" title="流程类型" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.processType" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="businessType" title="业务类型" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.businessType" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="documentRisk" title="风险等级" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.documentRisk" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="isOperationPostAppeal" title="作业岗是否申诉" :span="8">
            <template #default="{ data }">
              <vxe-input v-model="data.isOperationPostAppeal" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="isOperationPostAppeal" title="作业岗是否申诉" :span="8">
            <template #default="{ data }">
              <vxe-input v-model="data.isOperationPostAppeal" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="appealReason" title="申诉理由" :span="8">
            <template #default="{ data }">
              <vxe-input v-model="data.appealReason" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="appealType" title="申诉类型" :span="8">
            <template #default="{ data }">
              <vxe-input v-model="data.appealType" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="isDirectorApproveAppeal" title="审核主任是否同意申诉" :span="8">
            <template #default="{ data }">
              <vxe-input v-model="data.isDirectorApproveAppeal" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="directorOpinion" title="审核主任意见" :span="8">
            <template #default="{ data }">
              <vxe-input v-model="data.directorOpinion" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="isFinalApproveAppeal" title="稽核主任是否同意申诉" :span="8">
            <template #default="{ data }">
              <vxe-input v-model="data.isFinalApproveAppeal" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="finalOpinion" title="稽核主任意见" :span="8">
            <template #default="{ data }">
              <vxe-input v-model="data.finalOpinion" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="isSecondAppeal" title="是否二次申诉" :span="8">
            <template #default="{ data }">
              <vxe-input v-model="data.isSecondAppeal" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="appealReconComments" title="二次申诉审批意见" :span="8">
            <template #default="{ data }">
              <vxe-input v-model="data.appealReconComments" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="appealReconResult"
            title="二次申诉审批结果"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-select v-model="data.appealReconResult" placeholder="请选择" clearable>
                <vxe-option
                  v-for="dict in common_boolean"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="remark" title="备注" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-textarea v-model="data.remark" placeholder="请输入"></vxe-textarea>
            </template>
          </vxe-form-item>
          <vxe-form-item field="isXcFlag" title="是否瑕疵 0否1是" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.isXcFlag" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="billFlag" title="瑕疵单据状态" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.billFlag" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="flowInstanceId" title="流程号" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.flowInstanceId" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="procType" title="流程类型" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.procType" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="currentDept" title="瑕疵提单组织" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.currentDept" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="instanceRejectId"
            title="退单岗员工号码"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.instanceRejectId" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="instanceRejectName"
            title="退单岗员工姓名"
            :span="8"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.instanceRejectName" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="myDept" title="我的部门" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.myDept" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="myTeam" title="我的组别" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.myTeam" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="myTeamXc" title="瑕疵提交组别" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.myTeamXc" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="updateTime" title="更新时间" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input
                v-model="data.updateTime"
                placeholder="日期选择"
                type="datetime"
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
        <el-descriptions-item label="流程编号">{{ form.processNumber }}</el-descriptions-item>
        <el-descriptions-item label="瑕疵节点名称">{{ form.currentNodeName }}</el-descriptions-item>
        <el-descriptions-item label="瑕疵责任节点ID">{{ form.currentNodeId }}</el-descriptions-item>
        <el-descriptions-item label="瑕疵人工号">{{ form.ownerId }}</el-descriptions-item>
        <el-descriptions-item label="上一节点名称">{{ form.preNodeName }}</el-descriptions-item>
        <el-descriptions-item label="下一节点名称">{{ form.nextNodeName }}</el-descriptions-item>
        <el-descriptions-item label="业务单号">{{ form.documentNumber }}</el-descriptions-item>
        <el-descriptions-item label="推送轮次">{{ form.pushTimes }}</el-descriptions-item>
        <el-descriptions-item label="申诉次数">{{ form.appealTime }}</el-descriptions-item>
        <el-descriptions-item label="审核岗审核结果">{{ form.approveRes }}</el-descriptions-item>
        <el-descriptions-item label="发生时间">{{ form.approveTime }}</el-descriptions-item>
        <el-descriptions-item label="单据类型">{{ form.documentType }}</el-descriptions-item>
        <el-descriptions-item label="流程类型">{{ form.processType }}</el-descriptions-item>
        <el-descriptions-item label="业务类型">{{ form.businessType }}</el-descriptions-item>
        <el-descriptions-item label="风险等级">{{ form.documentRisk }}</el-descriptions-item>
        <el-descriptions-item label="作业岗是否申诉">{{
          form.isOperationPostAppeal
        }}</el-descriptions-item>
        <el-descriptions-item label="主任是否同意申诉">{{
          form.isDirectorApproveAppeal
        }}</el-descriptions-item>
        <el-descriptions-item label="稽核主任是否同意申诉">{{
          form.isFinalApproveAppeal
        }}</el-descriptions-item>
        <el-descriptions-item label="是否二次申诉">{{ form.isSecondAppeal }}</el-descriptions-item>
        <el-descriptions-item label="二次申诉审批结果">{{
          form.appealReconResult
        }}</el-descriptions-item>
        <el-descriptions-item label="是否为作业瑕疵">{{
          form.isOperationLoop
        }}</el-descriptions-item>
        <el-descriptions-item label="是否为质量事故">{{
          form.isQualityAccident
        }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ form.remark }}</el-descriptions-item>
        <el-descriptions-item label="是否瑕疵 0否1是">{{ form.isXcFlag }}</el-descriptions-item>
        <el-descriptions-item label="瑕疵单据状态0未开始 1进行中 9已完成">{{
          form.billFlag
        }}</el-descriptions-item>
        <el-descriptions-item label="流程号">{{ form.flowInstanceId }}</el-descriptions-item>
        <el-descriptions-item label="流程类型">{{ form.procType }}</el-descriptions-item>
        <el-descriptions-item label="瑕疵提单组织">{{ form.currentDept }}</el-descriptions-item>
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

<script setup name="Flawpending">
import {
  listFlawpending,
  getFlawpending,
  delFlawpending,
  addFlawpending,
  updateFlawpending
} from '@/api/work/flawpending'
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
const { common_boolean } = proxy.useDict('common_boolean')
const flawpendingList = ref([])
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
    label: '流程编号',
    prop: 'processNumber',
    width: '200',
    visible: true
  },
  {
    label: '瑕疵节点名称',
    prop: 'currentNodeName',
    width: '200',
    visible: true
  },
  {
    label: '瑕疵责任节点ID',
    prop: 'currentNodeId',
    width: '200',
    visible: true
  },
  {
    label: '瑕疵人工号',
    prop: 'ownerId',
    width: '200',
    visible: true
  },
  {
    label: '上一节点名称',
    prop: 'preNodeName',
    width: '200',
    visible: true
  },
  {
    label: '下一节点名称',
    prop: 'nextNodeName',
    width: '200',
    visible: true
  },
  {
    label: '业务单号',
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
    label: '申诉次数 0 是无，1是1次，2是2次,3 是3次',
    prop: 'appealTime',
    width: '200',
    visible: true
  },
  {
    label: '审核岗审核结果',
    prop: 'approveRes',
    width: '200',
    visible: true
  },
  {
    label: '发生时间',
    prop: 'approveTime',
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
    label: '风险等级',
    prop: 'documentRisk',
    width: '200',
    visible: true
  },
  {
    label: '作业岗是否申诉',
    prop: 'isOperationPostAppeal',
    width: '200',
    visible: true
  },
  {
    label: '主任是否同意申诉',
    prop: 'isDirectorApproveAppeal',
    width: '200',
    visible: true
  },
  {
    label: '稽核主任是否同意申诉',
    prop: 'isFinalApproveAppeal',
    width: '200',
    visible: true
  },
  {
    label: '是否二次申诉',
    prop: 'isSecondAppeal',
    width: '200',
    visible: true
  },
  {
    label: '二次申诉审批结果',
    prop: 'appealReconResult',
    width: '200',
    visible: true
  },
  {
    label: '是否为作业瑕疵',
    prop: 'isOperationLoop',
    width: '200',
    visible: true
  },
  {
    label: '是否为质量事故',
    prop: 'isQualityAccident',
    width: '200',
    visible: true
  },
  {
    label: '备注',
    prop: 'remark',
    width: '200',
    visible: true
  },
  {
    label: '是否瑕疵 0否1是',
    prop: 'isXcFlag',
    width: '200',
    visible: true
  },
  {
    label: '瑕疵单据状态0未开始 1进行中 9已完成',
    prop: 'billFlag',
    width: '200',
    visible: true
  },
  {
    label: '流程号',
    prop: 'flowInstanceId',
    width: '200',
    visible: true
  },
  {
    label: '流程类型',
    prop: 'procType',
    width: '200',
    visible: true
  },
  {
    label: '我的部门',
    prop: 'myDept',
    width: '200',
    visible: true
  },
  {
    label: '我的组别',
    prop: 'myTeam',
    width: '200',
    visible: true
  },
  {
    label: '瑕疵提交组别',
    prop: 'myTeamXc',
    width: '200',
    visible: true
  },
  {
    label: '瑕疵提单组织',
    prop: 'currentDept',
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
  url: `${import.meta.env.VITE_APP_BASE_API}/work/flawpending/importData`
})
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    processNumber: null,
    currentNodeName: null,
    currentNodeId: null,
    ownerId: null,
    preNodeName: null,
    nextNodeName: null,
    documentNumber: null,
    pushTimes: null,
    appealTime: null,
    approveRes: null,
    approveTime: null,
    documentType: null,
    processType: null,
    businessType: null,
    documentRisk: null,
    isOperationPostAppeal: null,
    isDirectorApproveAppeal: null,
    isFinalApproveAppeal: null,
    isSecondAppeal: null,
    appealReconResult: null,
    isOperationLoop: null,
    isQualityAccident: null,
    myTeam: null,
    myTeamXc: null,
    myDept: null,
    isXcFlag: null,
    billFlag: null,
    flowInstanceId: null,
    procType: null,
    currentDept: null
  },
  formRules: {
    isDeleted: [{ required: true, message: '是否删除 1表示是 0表示否不能为空' }],
    billFlag: [{ required: true, message: '瑕疵单据状态0未开始 1进行中 9已完成不能为空' }]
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
  getlayout('work_flawpending').then((res) => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), 'work_flawpending')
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
      saveLayoutDept(JSON.stringify(columnList.value), 'work_flawpending', layout.layoutDeptId)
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
  listFlawpending(queryParams.value).then((response) => {
    flawpendingList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    processNumber: null,
    currentNodeName: null,
    currentNodeId: null,
    ownerId: null,
    preNodeName: null,
    nextNodeName: null,
    xcNodeName: null,
    documentNumber: null,
    pushTimes: null,
    appealTime: null,
    approveRes: null,
    approveComment: null,
    loopName: null,
    loopDetail: null,
    loopTime: null,
    businessSegment: null,
    myDept: null,
    loopOccurDate: null,
    loopRecorder: null,
    loopSource: null,
    approveTime: null,
    operationStep: null,
    operationAction: null,
    documentType: null,
    processType: null,
    businessType: null,
    costClass: null,
    documentRisk: null,
    issueType: null,
    issueDesc: null,
    involvedAmount: null,
    payee: null,
    operationPostFirst: null,
    operationPostSecond: null,
    operationPostThird: null,
    operationPostGroupFirst: null,
    operationPostGroupSecond: null,
    operationPostGroupThird: null,
    appealId: null,
    isOperationPostAppeal: null,
    appealReason: null,
    appealType: null,
    isDirectorApproveAppeal: null,
    directorOpinion: null,
    isFinalApproveAppeal: null,
    finalOpinion: null,
    isSecondAppeal: null,
    appealReconResult: null,
    appealReconComments: null,
    isOperationLoop: null,
    loopIssueMajorType: null,
    loopIssueMidType: null,
    loopIssueMinorType: null,
    isPerfAssess: null,
    incPerfMonth: null,
    isQualityAccident: null,
    myTeam: null,
    myTeamXc: null,
    qualityAccidentReportNo: null,
    lossAmount: null,
    isFirstCorrectRecur: null,
    isMitigationNeeded: null,
    impactElimMeasures: null,
    impactElimCompleteDate: null,
    improveType: null,
    improveMeasures: null,
    implementationAction: null,
    ameliorationResp: null,
    estFinishDate: null,
    statusCategory: null,
    isTrained: null,
    trainMaterials: null,
    trainDate: null,
    trainRefPath: null,
    isOptStd: null,
    auditStdReleaseNo: null,
    stdChangeContent: null,
    stdRelTraMaterial: null,
    isSysOptim: null,
    sysOptimJiraNo: null,
    isMgtSuggestion: null,
    mgtSuggestionStatus: null,
    actualDoneDate: null,
    qualityInspector: null,
    inspectionDate: null,
    inspectionOutcome: null,
    backBigType: null,
    backSmallType: null,
    backComm: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    remark: null,
    version: null,
    isDeleted: null,
    isXcFlag: null,
    billFlag: null,
    flowInstanceId: null,
    procType: null,
    instanceRejectId: null,
    instanceRejectName: null,
    leaderImproveMeasures: null,
    currentDept: null,
    secAppealType: null,
    secAppealReason: null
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
  title.value = '添加瑕疵待办审批记录'
}
// 修改按钮操作
function handleUpdate(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getFlawpending(id).then((response) => {
    form.value = response.data
    open.value = true
    title.value = '修改瑕疵待办审批记录'
  })
}
// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    updateFlawpending(form.value)
      .then(() => {
        VXETable.modal.message({ content: '修改成功', status: 'success' })
        open.value = false
        getList()
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
  } else {
    addFlawpending(form.value)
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
  VXETable.modal
    .confirm('是否确认删除')
    .then(function (result) {
      if (result === 'confirm') {
        VXETable.modal.message({ content: '删除成功', status: 'success' })
        return delFlawpending(ids)
      }
      // 用户点击取消
      VXETable.modal.message({ content: '删除取消', status: 'warning' })
      return false // 返回 false 表示取消
    })
    .then(() => {
      getList()
    })
    .catch((error) => {
      VXETable.modal.confirm({ content: error, status: 'error' })
    })
}

// 导出按钮操作
function handleExport() {
  proxy.download(
    'work/flawpending/export',
    {
      ...queryParams.value
    },
    `瑕疵待办审批记录_${new Date().getTime()}.xlsx`
  )
}

// 查看详情
function onOpenDetail(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getFlawpending(id).then((response) => {
    form.value = response.data
    showDetail.value = true
  })
}

// 导入按钮操作
function handleImport() {
  upload.title = '瑕疵待办审批记录导入'
  upload.open = true
}
// 下载模板操作
function importTemplate() {
  proxy.download(
    'work/flawpending/importTemplate',
    {},
    `Flawpending_template_${new Date().getTime()}.xlsx`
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
