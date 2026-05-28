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
      <vxe-form-item title="报销单号" field="documentNumber" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.documentNumber"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="公司" field="companyCode" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.companyCode"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="申请日期" field="applyDate" :span="8" :item-render="{}">
        <template #default="{ data }">
          <el-date-picker
            v-model="daterangeExamDate"
            value-format="YYYY-MM-DD HH:mm:ss"
            type="datetimerange"
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 320px"
          ></el-date-picker>
        </template>
      </vxe-form-item>
      <vxe-form-item>
        <template #default>
          <vxe-button type="submit" status="primary">搜索</vxe-button>
          <vxe-button type="reset">重置</vxe-button>
        </template>
      </vxe-form-item>
    </vxe-form>
    <!--    标识语-->
    <div class="orderCount">
      <span>
        <strong> 待办任务 ( {{ total }} )</strong>
      </span>
    </div>
    <!--工具栏-->
    <vxe-toolbar ref="toolbarRef">
      <template #buttons>
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button
              type="warning"
              plain
              icon="Share"
              :disabled="multiple"
              @click="onClickTrans"
              v-hasPermi="['work:processPending:trans']"
              >转单</el-button
            >
          </el-col>
        </el-row>
      </template>
      <template #tools>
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
      :data="processPendingList"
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
              @keyup.enter="$panel.confirmFilter()"
              @change="clearSelected"
              placeholder="按回车确认筛选"
            ></el-input>
          </template>
          <template #default="{ row }">
            <el-button type="text" @click="handleTiao(row)">
              {{ row.documentNumber }}
            </el-button>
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
      <!-- 异常处理列 -->
      <vxe-column title="异常处理" fixed="right" width="120">
        <template #default="{ row }">
          <el-button
            type="primary"
            size="small"
            @click="handleException(row)"
            style="
              background: linear-gradient(135deg, #409eff, #1a73e8);
              border: none;
              border-radius: 20px;
              padding: 8px 16px;
              font-weight: bold;
              box-shadow: 0 2px 4px rgba(64, 158, 255, 0.3);
              transition: all 0.3s ease;
            "
            @mouseenter="
              $event.target.style.boxShadow = '0 4px 8px rgba(64, 158, 255, 0.4)';
              $event.target.style.transform = 'translateY(-2px)'
            "
            @mouseleave="
              $event.target.style.boxShadow = '0 2px 4px rgba(64, 158, 255, 0.3)';
              $event.target.style.transform = 'translateY(0)'
            "
          >
            异常处理
          </el-button>
        </template>
      </vxe-column>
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
          <vxe-form-item
            field="processExceptionType"
            title="流程异常类型"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-select v-model="data.processExceptionType" placeholder="请选择" clearable>
                <vxe-option label="请选择字典生成" value="" />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="documentNumber" title="报销单号" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.documentNumber" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="applyDate" title="申请日期" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.applyDate" placeholder="日期选择" type="date"></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item field="applyNumber" title="申请单号" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.applyNumber" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="companyCode" title="公司" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.companyCode" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="failureReason" title="失败原因" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.failureReason" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="creditOrderLine" title="贷项订单产线" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.creditOrderLine" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="loanItemOrderno"
            title="借贷项订单号码"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.loanItemOrderno" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="materialNumber" title="物料号" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.materialNumber" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="materialDesc" title="物料描述" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.materialDesc" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="client" title="客户代码" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.client" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="clientName" title="客户名称" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.clientName" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="ownerId" title="当前认领者ID" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.ownerId" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="billFlag" title="单据流转状态" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.billFlag" placeholder="请输入" />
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
      esc-closable
      destroy-on-close
    >
      <el-descriptions :column="2" border>
        <template #title>
          <span class="drawer-title">详细信息</span>
        </template>
        <el-descriptions-item label="流程异常类型">{{
          form.processExceptionType
        }}</el-descriptions-item>
        <el-descriptions-item label="报销单号">{{ form.documentNumber }}</el-descriptions-item>
        <el-descriptions-item label="申请日期">{{ form.applyDate }}</el-descriptions-item>
        <el-descriptions-item label="申请单号">{{ form.applyNumber }}</el-descriptions-item>
        <el-descriptions-item label="公司">{{ form.companyCode }}</el-descriptions-item>
        <el-descriptions-item label="失败原因">{{ form.failureReason }}</el-descriptions-item>
        <el-descriptions-item label="贷项订单产线">{{ form.creditOrderLine }}</el-descriptions-item>
        <el-descriptions-item label="借贷项订单号码">{{
          form.loanItemOrderno
        }}</el-descriptions-item>
        <el-descriptions-item label="物料号">{{ form.materialNumber }}</el-descriptions-item>
        <el-descriptions-item label="物料描述">{{ form.materialDesc }}</el-descriptions-item>
        <el-descriptions-item label="客户代码">{{ form.client }}</el-descriptions-item>
        <el-descriptions-item label="客户名称">{{ form.clientName }}</el-descriptions-item>
        <el-descriptions-item label="当前认领者ID">{{ form.ownerId }}</el-descriptions-item>
        <el-descriptions-item label="单据流转状态">{{ form.billFlag }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ form.remark }}</el-descriptions-item>
        <el-descriptions-item label="是否删除【1是 0否】">{{
          form.isDeleted
        }}</el-descriptions-item>
        <el-descriptions-item label="乐观锁版本号">{{ form.version }}</el-descriptions-item>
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
  </div>
</template>

<script setup name="ProcessPending">
import {
  listProcessPending,
  getProcessPending,
  delProcessPending,
  addProcessPending,
  updateProcessPending,
  getEpmUrl,
  getDocuEpmUrl,
  filterUsers,
  transDocument
} from '@/api/work/processPending'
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
import { getCvm1ResultUrl } from '@//api/work/epmpending'
import { listALl } from '@//api/system/user'

const { proxy } = getCurrentInstance()
const tableRef = ref()
const toolbarRef = ref()
const processPendingList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(false)
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref('')
const showDetail = ref(false)
const daterangeExamDate = ref([])
// 显隐列相关配置
const showLayoutSet = ref(false)
// 列信息
const columnList = ref([
  {
    label: '流程异常类型',
    prop: 'processExceptionType',
    width: '200',
    visible: true
  },
  {
    label: '申请日期',
    prop: 'applyDate',
    width: '200',
    visible: true
  },
  {
    label: '报销单号',
    prop: 'documentNumber',
    width: '200',
    visible: true
  },
  {
    label: '公司',
    prop: 'companyCode',
    width: '200',
    visible: true
  },
  {
    label: '失败原因',
    prop: 'failureReason',
    width: '680',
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
  url: `${import.meta.env.VITE_APP_BASE_API}/work/processPending/importData`
})
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    documentNumber: null
  },
  formRules: {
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
  getlayout('work_processPending').then((res) => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), 'work_processPending')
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
      saveLayoutDept(JSON.stringify(columnList.value), 'work_processPending', layout.layoutDeptId)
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
  queryParams.value.params = {}
  if (daterangeExamDate.value != null && daterangeExamDate.value !== '') {
    // eslint-disable-next-line prefer-destructuring
    queryParams.value.params.beginExamDate = daterangeExamDate.value[0]
    // eslint-disable-next-line prefer-destructuring
    queryParams.value.params.endExamDate = daterangeExamDate.value[1]
  }
  listProcessPending(queryParams.value).then((response) => {
    processPendingList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    processExceptionType: null,
    documentNumber: null,
    applyDate: null,
    applyNumber: null,
    companyCode: null,
    failureReason: null,
    creditOrderLine: null,
    loanItemOrderno: null,
    materialNumber: null,
    materialDesc: null,
    client: null,
    clientName: null,
    ownerId: null,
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
  daterangeExamDate.value = []
  handleQuery()
}
// 新增按钮操作
function handleAdd() {
  reset()
  open.value = true
  title.value = '添加流程异常待办'
}
// 修改按钮操作
function handleUpdate(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getProcessPending(id).then((response) => {
    form.value = response.data
    open.value = true
    title.value = '修改流程异常待办'
  })
}
// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    updateProcessPending(form.value)
      .then(() => {
        VXETable.modal.message({ content: '修改成功', status: 'success' })
        open.value = false
        getList()
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
  } else {
    addProcessPending(form.value)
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
      return delProcessPending(ids)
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
    'work/processPending/export',
    {
      ...queryParams.value
    },
    `流程异常待办_${new Date().getTime()}.xlsx`
  )
}

// 查看详情
function onOpenDetail(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getProcessPending(id).then((response) => {
    form.value = response.data
    showDetail.value = true
  })
}

// 导入按钮操作
function handleImport() {
  upload.title = '流程异常待办导入'
  upload.open = true
}
// 下载模板操作
function importTemplate() {
  proxy.download(
    'work/processPending/importTemplate',
    {},
    `ProcessPending_template_${new Date().getTime()}.xlsx`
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

// 异常处理按钮点击事件
const exceptionLoading = ref(false)

// 异常处理按钮点击事件（仅单条数据场景）
function handleException(row) {
  // 2. 关键：优先取单条row的参数，若row无值（极端情况），再取checkedRows的第一条（仅单条）
  const target = row || (checkedRows.value.length > 0 ? checkedRows.value[0] : null)

  // 3. 校验：确保有有效数据（防止极端情况下target为null）
  if (!target) {
    proxy.$modal.notifyWarning('请选择需要处理的异常数据')
    return
  }

  // 4. 提取参数：直接取单条数据的字段，避免数组格式
  const ownerId = target.ownerId
  const applyNumber = target.applyNumber
  const processExceptionType = target.processExceptionType

  // 5. 校验核心参数是否存在（防止字段缺失导致接口报错）
  if (!ownerId || !applyNumber || !processExceptionType) {
    proxy.$modal.notifyError('数据不完整（缺少ownerId/单据号/异常类型），无法处理')
    return
  }

  // 6. 开启加载状态
  exceptionLoading.value = true

  // 7. 接口请求：补充完整异常捕获 + 加载状态收尾
  getEpmUrl(ownerId, applyNumber, processExceptionType)
    .then((response) => {
      if (response.code === 200) {
        openWindowOnRightScreen(response.data) // 跳转URL
      } else {
        proxy.$modal.notifyError(`处理失败：${response.msg}`)
      }
    })
    .catch((error) => {
      // 捕获网络错误、接口超时等异常
      proxy.$modal.notifyError(`请求异常：${error.message || '网络波动，请重试'}`)
    })
    .finally(() => {
      // 无论成功/失败，都关闭加载状态
      exceptionLoading.value = false
    })
}

// 辅助函数：尝试在右侧屏幕打开窗口
async function openWindowOnRightScreen(url) {
  const currentWindow = window
  const currentScreen = currentWindow.screen

  let displays = []
  if (window.screen.isExtended && window.getScreenDetails) {
    try {
      const screenDetails = await window.getScreenDetails()
      displays = screenDetails.screens
    } catch (error) {
      console.error('无法获取多显示器信息:', error)
    }
  }

  if (displays.length > 1) {
    const currentDisplay =
      displays.find(
        (display) =>
          currentWindow.screenX >= display.left &&
          currentWindow.screenX < display.left + display.width &&
          currentWindow.screenY >= display.top &&
          currentWindow.screenY < display.top + display.height
      ) || displays[0]

    const rightDisplay = displays.find(
      (display) => display.left === currentDisplay.left + currentDisplay.width
    )

    if (rightDisplay) {
      // 尝试在右侧屏幕打开窗口
      const { width } = rightDisplay // 使用整个屏幕宽度
      const { height } = rightDisplay // 使用整个屏幕高度
      const { left } = rightDisplay
      const { top } = rightDisplay

      const features = `width=${width},height=${height},left=${left},top=${top},toolbar=no,location=no,directories=no,status=no,menubar=no,scrollbars=yes,resizable=yes`

      const newWindow = window.open(url, '_blank', features)

      // 如果窗口成功打开，尝试使其全屏
      if (newWindow) {
        // 等待窗口加载完成
        newWindow.addEventListener('load', () => {
          try {
            // 尝试使用全屏API
            if (newWindow.document.documentElement.requestFullscreen) {
              newWindow.document.documentElement.requestFullscreen()
            } else if (newWindow.document.documentElement.mozRequestFullScreen) {
              // Firefox
              newWindow.document.documentElement.mozRequestFullScreen()
            } else if (newWindow.document.documentElement.webkitRequestFullscreen) {
              // Chrome, Safari
              newWindow.document.documentElement.webkitRequestFullscreen()
            } else if (newWindow.document.documentElement.msRequestFullscreen) {
              // IE/Edge
              newWindow.document.documentElement.msRequestFullscreen()
            }

            // 如果全屏API失败，尝试调整窗口大小
            newWindow.moveTo(left, top)
            newWindow.resizeTo(width, height)
          } catch (error) {
            console.error('无法设置全屏:', error)
            // 回退方案：调整窗口大小
            newWindow.moveTo(left, top)
            newWindow.resizeTo(width, height)
          }
        })

        return newWindow
      }
    }
  }

  // 备选方案：在当前屏幕打开并尝试全屏
  const newWindow = window.open(url, '_blank')

  if (newWindow) {
    newWindow.addEventListener('load', () => {
      try {
        if (newWindow.document.documentElement.requestFullscreen) {
          newWindow.document.documentElement.requestFullscreen()
        } else if (newWindow.document.documentElement.mozRequestFullScreen) {
          newWindow.document.documentElement.mozRequestFullScreen()
        } else if (newWindow.document.documentElement.webkitRequestFullscreen) {
          newWindow.document.documentElement.webkitRequestFullscreen()
        } else if (newWindow.document.documentElement.msRequestFullscreen) {
          newWindow.document.documentElement.msRequestFullscreen()
        }
      } catch (error) {
        console.error('无法设置全屏:', error)
      }
    })
  }

  return newWindow
}

// 跳转按钮操作
function handleTiao(row) {
  const documentNumber = row.documentNumber || checkedRows.value.map((item) => item.documentNumber)
  getDocuEpmUrl(documentNumber).then((response) => {
    if (response.code === 200) {
      window.open(response.data)
    }
  })
}

//转单操作
const showTrans = ref(false)
const userList = ref([])
const transLoading = ref(false)
const transForm = reactive({
  userCode: null,
  documentNumber: null,
  userNameOwner: null,
  transDocumentList: []
})
function onClickTrans() {
  // 新增：判断选中单据数量，仅允许单条操作
  if (checkedRows.value.length !== 1) {
    VXETable.modal.message({
      content: '请选择一条单据进行操作', // 明确提示用户只能选1条
      status: 'warning'
    })
    return // 终止函数，不执行后续逻辑
  }

  // 原有：单据状态校验（仅校验选中的那1条）
  const item = checkedRows.value[0] // 直接取第1条（无需循环）
  if (item.billFlag !== '1') {
    VXETable.modal.message({
      content: `单据${item.documentNumber}不可操作`,
      status: 'warning'
    })
    return
  }
  transForm.transDocumentList = checkedRows.value
  filterUsers(item.ownerId).then((response) => {
    userList.value = response.data
  })
  showTrans.value = true
}

// 转单提交
function submitTrans() {
  transLoading.value = true
  proxy.$modal.loading('提交中,请稍后...')
  transDocument(transForm)
    .then((response) => {
      proxy.$modal.closeLoading()
      transLoading.value = false
      if (response.data) {
        VXETable.modal.message({ content: response.data, status: 'success' })
      }
      getList()
      transForm.userCode = null
      transForm.documentNumber = null
      transForm.userNameOwner = null
      transForm.transDocumentList = []
      showTrans.value = false
    })
    .catch(() => {
      transLoading.value = false
      showTrans.value = false
    })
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
.orderCount {
  margin-left: 20px;
  margin-right: 20px; /* 调整间距 */
  font-size: 16px; /* 调整字体大小 */
  font-family: "微软雅黑", sans-serif;
  color: #4672C4;; /* 设置默认字体颜色 */
  line-height: 32px; /* 确保文本与按钮对齐 */
  display: flex;
  align-items: center; /* 垂直居中 */
}
</style>
