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
        <vxe-form-item title="员工账号" field="zh" :item-render="{}">
          <template #default="{ data }">
            <vxe-input
              v-model="data.zh"
              placeholder="请输入"
              style="width: 200px"
              clearable
              @keyup.enter="handleQuery"
            />
          </template>
        </vxe-form-item>
        <vxe-form-item title="加班类型" field="jblx" :item-render="{}">
          <vxe-select
            v-model="queryParams.jblx"
            placeholder="请选择"
            clearable
            style="width: 200px"
          >
            <vxe-option
              v-for="dict in oa_overtime"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </vxe-select>
        </vxe-form-item>
        <vxe-form-item title="开始日期" field="beginDatetime" :item-render="{}">
          <vxe-input
                  v-model="queryParams.beginDatetime"
                  placeholder="日期选择"
                  type="datetime"
                  clearable
                  style="width: 200px"
          ></vxe-input>
        </vxe-form-item>
        <vxe-form-item title="结束日期" field="endDatetime" :item-render="{}">
          <vxe-input
                  v-model="queryParams.endDatetime"
                  placeholder="日期选择"
                  type="datetime"
                  clearable
                  style="width: 200px"
          ></vxe-input>
        </vxe-form-item>
        <vxe-form-item>
          <template #default>
            <vxe-button type="submit" status="primary">搜索</vxe-button>
            <vxe-button type="reset">重置</vxe-button>
          </template>
        </vxe-form-item>
        <vxe-form-item>
          <template #default>
            <el-button type="success" @click="getDatas"  style="margin-left: 5px">请求信息</el-button>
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
              v-hasPermi="['train:overtime:export']"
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
                  <el-button type="warning" size="small" @click="handleLayoutSet"
                    >配置模板</el-button
                  >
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
        height="600"
        ref="tableRef"
        align="center"
        :loading="loading"
        :data="overtimeList"
        :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
        :column-config="{ resizable: true, isHover: true }"
        :row-config="{ isHover: true }"
        :scroll-y="{ enabled: true }"
        @checkbox-change="checkboxChange"
        @checkbox-all="selectAllCheckboxChange"
        @sort-change="sortChange"
        :seq-config="{ startIndex: rowIndex }"
      >
        <vxe-column type="checkbox" width="50"></vxe-column>
        <vxe-column type="seq" width="50"></vxe-column>
        <template v-for="column of columnList">
          <vxe-column
            v-if="column.prop === 'jblx'"
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            align="center"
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
            <template #default="{ row }">
              <dict-tag :options="oa_overtime" :value="row.jblx" />
            </template>
          </vxe-column>
          <vxe-column
            v-else-if="column.prop === 'sqrq'"
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :key="column.datetime"
            :visible="column.visible"
            align="center"
            sortable
          >
            <template #filter="{ $panel, column }">
              <vxe-input
                type="text"
                v-for="(option, index) in column.filters"
                :key="index"
                v-model="option.data"
                clearable
                @input="$panel.changeOption($event, !!option.data, option)"
              ></vxe-input>
            </template>
            <template #default="{ row }">
              <span>{{ parseTime(row.sqrq, '{y}-{m}-{d}') }}</span>
            </template>
          </vxe-column>
          <vxe-column
            v-else
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            align="center"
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
          <vxe-form-item field="id" title="序号" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.id" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="lcbh" title="流程编号" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.lcbh" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="jbsy" title="加班事由" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.jbsy" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="xm" title="员工姓名" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.xm" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="zh" title="员工账号" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.zh" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="rybh" title="员工编号" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.rybh" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="lsgs" title="隶属公司" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.lsgs" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="lsbm" title="隶属部门" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.lsbm" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="sqrq" title="申请日期" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.sqrq" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="sqrqxz" title="申请日期类型" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.sqrqxz" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="zsfs" title="折算方式" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.zsfs" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="yjksrq" title="预计开始日期" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.yjksrq" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="yjkssj" title="预计开始时间" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.yjkssj" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="yjjsrq" title="预计结束日期" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.yjjsrq" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="yjjssj" title="预计结束时间" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.yjjssj" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="sjksrq" title="实际开始日期" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.sjksrq" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="sjkssj" title="实际开始时间" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.sjkssj" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="sjjsrq" title="实际结束日期" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.sjjsrq" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="sjjssj" title="实际结束时间" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.sjjssj" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="jblx" title="加班类型" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.jblx" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="remark" title="备注" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-textarea v-model="data.remark" placeholder="请输入"></vxe-textarea>
            </template>
          </vxe-form-item>
          <vxe-form-item field="isDeleted" title="是否删除" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.isDeleted" placeholder="请输入" />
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
        <el-descriptions-item label="序号">{{ form.id }}</el-descriptions-item>
        <el-descriptions-item label="流程编号">{{ form.lcbh }}</el-descriptions-item>
        <el-descriptions-item label="加班事由">{{ form.jbsy }}</el-descriptions-item>
        <el-descriptions-item label="员工姓名">{{ form.xm }}</el-descriptions-item>
        <el-descriptions-item label="员工账号">{{ form.zh }}</el-descriptions-item>
        <el-descriptions-item label="员工编号">{{ form.rybh }}</el-descriptions-item>
        <el-descriptions-item label="隶属公司">{{ form.lsgs }}</el-descriptions-item>
        <el-descriptions-item label="隶属部门">{{ form.lsbm }}</el-descriptions-item>
        <el-descriptions-item label="申请日期">{{ form.sqrq }}</el-descriptions-item>
        <el-descriptions-item label="申请日期类型">{{ form.sqrqxz }}</el-descriptions-item>
        <el-descriptions-item label="折算方式">{{ form.zsfs }}</el-descriptions-item>
        <el-descriptions-item label="预计开始日期">{{ form.yjksrq }}</el-descriptions-item>
        <el-descriptions-item label="预计开始时间">{{ form.yjkssj }}</el-descriptions-item>
        <el-descriptions-item label="预计结束日期">{{ form.yjjsrq }}</el-descriptions-item>
        <el-descriptions-item label="预计结束时间">{{ form.yjjssj }}</el-descriptions-item>
        <el-descriptions-item label="实际开始日期">{{ form.sjksrq }}</el-descriptions-item>
        <el-descriptions-item label="实际开始时间">{{ form.sjkssj }}</el-descriptions-item>
        <el-descriptions-item label="实际结束日期">{{ form.sjjsrq }}</el-descriptions-item>
        <el-descriptions-item label="实际结束时间">{{ form.sjjssj }}</el-descriptions-item>
        <el-descriptions-item label="加班类型">{{ form.jblx }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ form.remark }}</el-descriptions-item>
        <el-descriptions-item label="是否删除">{{ form.isDeleted }}</el-descriptions-item>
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

<script setup name="Overtime">
import {
  listOvertime,
  getOvertime,
  delOvertime,
  addOvertime,
  updateOvertime,
  getOver
} from '@/api/train/overtime'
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
const overtimeList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref('')
const showDetail = ref(false)
const { oa_overtime } = proxy.useDict('oa_overtime')
const startdate = ref('')
const createdate = ref('')
const daterangeDatetime = ref([])
const rowIndex = ref(0)
// 显隐列相关配置
const showLayoutSet = ref(false)
// 列信息
const columnList = ref([
  {
    label: '流程编号',
    prop: 'lcbh',
    width: '200',
    visible: true
  },
  {
    label: '加班事由',
    prop: 'jbsy',
    width: '200',
    visible: true
  },
  {
    label: '员工账号',
    prop: 'zh',
    width: '200',
    visible: true
  },
  {
    label: '员工编号',
    prop: 'rybh',
    width: '200',
    visible: true
  },
  {
    label: '隶属部门',
    prop: 'lsbm',
    width: '200',
    visible: true
  },
  {
    label: '申请日期',
    prop: 'sqrq',
    width: '200',
    visible: true
  },
  {
    label: '预计开始日期',
    prop: 'yjksrq',
    width: '200',
    visible: true
  },
  {
    label: '预计开始时间',
    prop: 'yjkssj',
    width: '200',
    visible: true
  },
  {
    label: '预计结束日期',
    prop: 'yjjsrq',
    width: '200',
    visible: true
  },
  {
    label: '预计结束时间',
    prop: 'yjjssj',
    width: '200',
    visible: true
  },
  {
    label: '实际开始日期',
    prop: 'sjksrq',
    width: '200',
    visible: true
  },
  {
    label: '实际开始时间',
    prop: 'sjkssj',
    width: '200',
    visible: true
  },
  {
    label: '实际结束日期',
    prop: 'sjjsrq',
    width: '200',
    visible: true
  },
  {
    label: '实际结束时间',
    prop: 'sjjssj',
    width: '200',
    visible: true
  },
  {
    label: '加班类型',
    prop: 'jblx',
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
  url: `${import.meta.env.VITE_APP_BASE_API}/train/overtime/importData`
})
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    lcbh: null,
    jbsy: null,
    xm: null,
    zh: null,
    rybh: null,
    lsgs: null,
    lsbm: null,
    sqrq: null,
    sqrqxz: null,
    zsfs: null,
    yjksrq: null,
    yjkssj: null,
    yjjsrq: null,
    yjjssj: null,
    sjksrq: null,
    sjkssj: null,
    sjjsrq: null,
    sjjssj: null,
    jblx: null,
      sqrqSort:'desc'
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
  getlayout('train_overtime').then((res) => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), 'train_overtime')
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
      saveLayoutDept(JSON.stringify(columnList.value), 'train_overtime', layout.layoutDeptId)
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
  listOvertime(queryParams.value).then((response) => {
    overtimeList.value = response.rows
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
    ids: null,
    id: null,
    lcbh: null,
    jbsy: null,
    xm: null,
    zh: null,
    rybh: null,
    lsgs: null,
    lsbm: null,
    sqrq: null,
    sqrqxz: null,
    zsfs: null,
    yjksrq: null,
    yjkssj: null,
    yjjsrq: null,
    yjjssj: null,
    sjksrq: null,
    sjkssj: null,
    sjjsrq: null,
    sjjssj: null,
    jblx: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    remark: null,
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
    daterangeDatetime.value = []
  handleQuery()
}
// 新增按钮操作
function handleAdd() {
  reset()
  open.value = true
  title.value = '添加员工加班信息'
}
// 修改按钮操作
function handleUpdate(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getOvertime(id).then((response) => {
    form.value = response.data
    open.value = true
    title.value = '修改员工加班信息'
  })
}
// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.ids != null) {
    updateOvertime(form.value)
      .then((response) => {
        VXETable.modal.message({ content: '修改成功', status: 'success' })
        open.value = false
        getList()
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
  } else {
    addOvertime(form.value)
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
      return delOvertime(ids)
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
    'train/overtime/export',
    {
      ...queryParams.value
    },
    `员工加班信息_${new Date().getTime()}.xlsx`
  )
}

// 查看详情
function onOpenDetail(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getOvertime(id).then((response) => {
    form.value = response.data
    showDetail.value = true
  })
}

// 导入按钮操作
function handleImport() {
  upload.title = '员工加班信息导入'
  upload.open = true
}
// 下载模板操作
function importTemplate() {
  proxy.download(
    'train/overtime/importTemplate',
    {},
    `Overtime_template_${new Date().getTime()}.xlsx`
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

function getDatas() {
  getOver(data.queryParams.beginDatetime, data.queryParams.endDatetime).then((r) => {
    proxy.$modal.notifySuccess('请求成功，30s后自动刷新')
  })
    setTimeout(() => {
        getList()
    }, 30000)
}

function resetOrderByParam() {
    queryParams.value.sqrqSort = ''
}

function sortChange({ column, field, order }) {
    resetOrderByParam()
    console.log(column, 'column')
    console.log(field, 'field')
    console.log(order, 'order')
    if (field === 'sqrq') {
        if (order === 'asc') {
            queryParams.value.sqrqSort = 'asc'
        } else if (order === 'desc') {
            queryParams.value.sqrqSort = 'desc'
        } else {
            queryParams.value.sqrqSort = ''
        }
    }
    getList()
}
getList()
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
</style>
