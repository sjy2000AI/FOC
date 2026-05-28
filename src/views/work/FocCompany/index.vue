<template>
  <div class="app-container">
    <div class="orderAa">
      <span>
        <strong> 上线企业当月申诉通过率 {{ Percent }}% </strong>
      </span>
    </div>
    <!--    标识语-->
    <div class="orderCount">
      <span>
        <strong> 待办任务 ( {{ total }} )</strong>
      </span>
    </div>
    <vxe-form
      :data="queryParams"
      v-show="showSearch"
      title-align="right"
      title-width="100"
      @submit="handleQuery"
      @reset="resetQuery"
    >
      <vxe-form-item title="流程单号" field="businessId" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.businessId"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="业务单据号" field="appealBusinessId" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.appealBusinessId"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="稽核岗" field="rejectByTxt" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.rejectByTxt"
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
      <template #tools>
        <!--导出-->
        <el-tooltip effect="dark" :content="'导出'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-download"
            @click="handleExport"
            v-hasPermi="['work:company:export']"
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
      :data="FocCompanyList"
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
          v-if="column.prop === 'businessId'"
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
            <el-button type="text" @click="handleUpdate(row)">
              {{ row.businessId }}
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
          <vxe-form-item field="businessId" title="流程单号" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.businessId" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="createAt" title="发生时间" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.createAt" placeholder="日期选择" type="date"></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item field="appealBusinessId" title="业务单据号" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.appealBusinessId" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="rejectByTxt" title="稽核岗" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.rejectByTxt" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="rejectTypeTxt" title="单据问题大类" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.rejectTypeTxt" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="rejectSubTypeTxt" title="单据问题小类" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.rejectSubTypeTxt" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="approveComments" title="退单意见" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-textarea v-model="data.approveComments" placeholder="请输入"></vxe-textarea>
            </template>
          </vxe-form-item>
          <vxe-form-item field="companyTxt" title="公司" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.companyTxt" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="applicantTxt" title="申请人" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.applicantTxt" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="createByContact"
            title="提单人联系方式"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.createByContact" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="appealTypeTxt" title="申诉类型" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.appealTypeTxt" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="appealReason" title="申诉原因" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.appealReason" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="reasonType" title="原因类型" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.reasonType" placeholder="请选择" clearable>
                <vxe-option label="请选择字典生成" value="" />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="addtion" title="补充说明" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-textarea v-model="data.addtion" placeholder="请输入"></vxe-textarea>
            </template>
          </vxe-form-item>
          <vxe-form-item field="pushTimes" title="推送次数" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.pushTimes" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="xcNodeName" title="瑕疵责任节点" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.xcNodeName" placeholder="请输入" />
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
        <el-descriptions-item label="流程单号">{{ form.businessId }}</el-descriptions-item>
        <el-descriptions-item label="发生时间">{{ form.createAt }}</el-descriptions-item>
        <el-descriptions-item label="业务单据号">{{ form.appealBusinessId }}</el-descriptions-item>
        <el-descriptions-item label="稽核岗">{{ form.rejectByTxt }}</el-descriptions-item>
        <el-descriptions-item label="单据问题大类">{{ form.rejectTypeTxt }}</el-descriptions-item>
        <el-descriptions-item label="单据问题小类">{{
          form.rejectSubTypeTxt
        }}</el-descriptions-item>
        <el-descriptions-item label="退单意见">{{ form.approveComments }}</el-descriptions-item>
        <el-descriptions-item label="公司">{{ form.companyTxt }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ form.applicantTxt }}</el-descriptions-item>
        <el-descriptions-item label="提单人联系方式">{{
          form.createByContact
        }}</el-descriptions-item>
        <el-descriptions-item label="申诉类型">{{ form.appealTypeTxt }}</el-descriptions-item>
        <el-descriptions-item label="申诉原因">{{ form.appealReason }}</el-descriptions-item>
        <el-descriptions-item label="申诉确认结果">{{ form.isAppeal }}</el-descriptions-item>
        <el-descriptions-item label="原因类型">{{ form.reasonType }}</el-descriptions-item>
        <el-descriptions-item label="补充说明">{{ form.addtion }}</el-descriptions-item>
        <el-descriptions-item label="推送次数">{{ form.pushTimes }}</el-descriptions-item>
        <el-descriptions-item label="瑕疵责任节点">{{ form.xcNodeName }}</el-descriptions-item>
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

<script setup name="FocCompany">
import {
  listFocCompany,
  getFocCompany,
  delFocCompany,
  addFocCompany,
  updateFocCompany,
  getFocCompanyMonthlyPassRate,
  getEpmReUrl
} from '@/api/work/FocCompany'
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
const FocCompanyList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(false)
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const Percent = ref(0)
const title = ref('')
const showDetail = ref(false)
// 显隐列相关配置
const showLayoutSet = ref(false)
// 列信息
const columnList = ref([
  {
    label: '流程单号',
    prop: 'businessId',
    width: '200',
    visible: true
  },
  {
    label: '发生时间',
    prop: 'createAt',
    width: '200',
    visible: true
  },
  {
    label: '业务单据号',
    prop: 'appealBusinessId',
    width: '200',
    visible: true
  },
  {
    label: '稽核岗',
    prop: 'rejectByTxt',
    width: '200',
    visible: true
  },
  {
    label: '单据问题大类',
    prop: 'rejectTypeTxt',
    width: '200',
    visible: true
  },
  {
    label: '单据问题小类',
    prop: 'rejectSubTypeTxt',
    width: '200',
    visible: true
  },
  {
    label: '退单意见',
    prop: 'approveComments',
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
  url: `${import.meta.env.VITE_APP_BASE_API}/work/company/importData`
})
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    businessId: null,
    appealBusinessId: null,
    rejectByTxt: null
  },
  formRules: {}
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
  getlayout('work_FocCompany').then((res) => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), 'work_FocCompany')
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
      saveLayoutDept(JSON.stringify(columnList.value), 'work_FocCompany', layout.layoutDeptId)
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
  listFocCompany(queryParams.value).then((response) => {
    FocCompanyList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    businessId: null,
    createAt: null,
    appealBusinessId: null,
    rejectByTxt: null,
    rejectTypeTxt: null,
    rejectSubTypeTxt: null,
    approveComments: null,
    companyTxt: null,
    applicantTxt: null,
    createByContact: null,
    appealTypeTxt: null,
    appealReason: null,
    isAppeal: null,
    reasonType: null,
    addtion: null,
    pushTimes: null,
    xcNodeName: null,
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
  title.value = '添加上线企业'
}
// 修改按钮操作
async function handleUpdate(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  proxy.$router.push({
    path: '/work/FocCompany/EditFocCompany',
    query: { id }
  })
  // 校验businessId是否存在
  if (!row?.businessId) {
    ElMessage.warning('businessId为空，无法获取跳转URL')
    return
  }

  try {
    // 异步调用后端接口（await等待结果）
    const response = await getEpmReUrl(row.businessId)

    // 校验后端返回结果（适配R<String>格式）
    if (response?.code === 200 && response?.data) {
      const targetUrl = response.data
      // 打开右侧窗口（await确保多屏检测完成）
      await openWindowOnRightScreen(targetUrl)
    } else {
      // 后端业务失败提示
      ElMessage.error(response?.msg || '获取跳转URL失败')
    }
  } catch (error) {
    // 捕获网络/接口异常
    console.error('调用getEpmReUrl接口失败:', error)
    ElMessage.error('网络异常，获取跳转URL失败')
  }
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

// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    updateFocCompany(form.value)
      .then(() => {
        VXETable.modal.message({ content: '修改成功', status: 'success' })
        open.value = false
        getList()
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
  } else {
    addFocCompany(form.value)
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
      return delFocCompany(ids)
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
    'work/company/export',
    {
      ...queryParams.value
    },
    `上线企业_${new Date().getTime()}.xlsx`
  )
}

// 查看详情
function onOpenDetail(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getFocCompany(id).then((response) => {
    form.value = response.data
    showDetail.value = true
  })
}

// 导入按钮操作
function handleImport() {
  upload.title = '上线企业导入'
  upload.open = true
}
// 下载模板操作
function importTemplate() {
  proxy.download(
    'work/company/importTemplate',
    {},
    `FocCompany_template_${new Date().getTime()}.xlsx`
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

// 2. 封装通过率获取方法// 定义加载态ref
const rateLoading = ref(false)

async function getMonthlyPassRate() {
  if (rateLoading.value) return
  rateLoading.value = true
  try {
    const res = await getFocCompanyMonthlyPassRate()
    // 核心修改：通过code===200判断成功（适配实际返回格式）
    if (res.code === 200) {
      Percent.value = res.data || 0 // 此时执行赋值，data="100"会赋给Percent
    }
  } catch (error) {
    console.error('获取本月通过率失败：', error)
    Percent.value = 0
    VXETable.modal.message({ content: '获取通过率失败，请稍后重试', status: 'error' })
  } finally {
    rateLoading.value = false
  }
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
  // 计算
  getMonthlyPassRate()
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
  margin-top: 20px;
  margin-left: 20px;
  margin-right: 20px; /* 调整间距 */
  font-size: 19px; /* 调整字体大小 */
  font-family: '微软雅黑', sans-serif;
  color: #4672c4; /* 设置默认字体颜色 */
  line-height: 32px; /* 确保文本与按钮对齐 */
  display: flex;
  align-items: center; /* 垂直居中 */
  text-decoration: underline;
}
.orderAa {
  margin-right: 20px; /* 调整间距 */
  font-size: 16px; /* 调整字体大小 */
  font-family: '微软雅黑', sans-serif;
  color: #ff0000; /* 设置默认字体颜色 */
  line-height: 32px; /* 确保文本与按钮对齐 */
  display: flex;
  align-items: center; /* 垂直居中 */
}
</style>
