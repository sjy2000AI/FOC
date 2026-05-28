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
      <vxe-form-item title="用户名" field="userName" :item-render="{}">
        <vxe-select
          v-model="queryParams.systemName"
          placeholder="请选择"
          clearable
          filterable
          style="width: 150px"
        >
          <vxe-option
            v-for="item in seleuserLi"
            :key="item.userId"
            :value="item.userName"
            :label="`${item.userCode}-${item.nickName}-${item.myPost}`"
          />
        </vxe-select>
      </vxe-form-item>
      <vxe-form-item title="部门名" field="deptNameList" :item-render="{}">
        <vxe-select
          v-model="queryParams.deptNameList"
          placeholder="请选择"
          multiple
          clearable
          style="width: 150px"
        >
          <vxe-option
            v-for="dict in sys_oa_dept"
            :key="dict.value"
            :label="dict.label"
            :value="dict.label"
          />
        </vxe-select>
      </vxe-form-item>
      <vxe-form-item title="上午打卡情况" field="isMorningList" :item-render="{}">
        <vxe-select
          v-model="queryParams.isMorningList"
          placeholder="请选择"
          multiple
          clearable
          style="width: 150px"
        >
          <vxe-option
            v-for="dict in oa_check"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </vxe-select>
      </vxe-form-item>
      <vxe-form-item title="下午打卡情况" field="isAfternoonList" :item-render="{}">
        <vxe-select
          v-model="queryParams.isAfternoonList"
          placeholder="请选择"
          multiple
          clearable
          style="width: 150px"
        >
          <vxe-option
            v-for="dict in oa_check"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </vxe-select>
      </vxe-form-item>
      <vxe-form-item title="考勤开始日期" field="beginDatetime" :item-render="{}">
        <vxe-input
          v-model="queryParams.beginDatetime"
          placeholder="日期选择"
          type="date"
          clearable
          style="width: 150px"
        ></vxe-input>
      </vxe-form-item>
      <vxe-form-item title="考勤结束日期" field="endDatetime" :item-render="{}">
        <vxe-input
          v-model="queryParams.endDatetime"
          placeholder="日期选择"
          type="date"
          clearable
          style="width: 150px"
        ></vxe-input>
      </vxe-form-item>
        <vxe-form-item title="员工岗位" field="userPost" :item-render="{}">
                <vxe-input
                        v-model="queryParams.userPost"
                        placeholder="按模糊查询搜索"
                        style="width: 150px"
                        clearable
                        @keyup.enter="handleQuery"
                />
        </vxe-form-item>
      <vxe-form-item>
        <template #default>
          <vxe-button type="submit" status="primary">搜索</vxe-button>
          <vxe-button type="reset">重置</vxe-button>
        </template>
      </vxe-form-item>
      <vxe-form-item>
        <template #default>
          <el-button
            type="success"
            @click="tests"
            v-hasPermi="['train:check:tests']"
            style="margin-left: 5px"
            >生成月度花名册</el-button
          >
          <el-button type="success" @click="New" v-hasPermi="['train:check:New']"
                     v-loading="updateFlag"
            >更新数据</el-button
          >
            <el-button @click="interfile" type="success" v-hasPermi="['train:check:interfile']" style="margin-left: 10px"
            >数据归档</el-button
            >
            <el-button @click="unfile" type="success" v-hasPermi="['train:check:unfile']" style="margin-left: 10px"
            >数据解档</el-button
            >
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
              v-hasPermi="['train:check:add']"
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
              v-hasPermi="['train:check:edits']"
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
              v-hasPermi="['train:check:remove']"
              >删除</el-button
            >
          </el-col>
        </el-row>
      </template>
      <template #tools>
        <!--导出-->
        <el-tooltip effect="dark" :content="'导出'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-download"
            @click="handleExport"
            v-hasPermi="['train:check:export']"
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
      height="650"
      size="small"
      ref="tableRef"
      align="center"
      :loading="loading"
      :data="checkList"
      :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
      :column-config="{ resizable: true, isHover: true }"
      :row-config="{ isHover: true }"
      :scroll-y="{ enabled: true }"
      @checkbox-change="checkboxChange"
      @checkbox-all="selectAllCheckboxChange"
      class="mytable-scrollbar"
      :seq-config="{ startIndex: rowIndex }"
      @sort-change="sortChange"
      sortable
    >
      <vxe-column type="checkbox" width="50"></vxe-column>
      <vxe-column type="seq" width="50"></vxe-column>
      <template v-for="column of columnList">
        <vxe-column
          v-if="column.prop === 'oaDate'"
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
            <span>{{ parseTime(row.oaDate, '{y}-{m}-{d}') }}</span>
          </template>
        </vxe-column>
        <vxe-column
          v-else-if="column.prop === 'isMorning'"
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
            <dict-tag :options="oa_check" :value="row.isMorning" />
          </template>
        </vxe-column>
        <vxe-column
          v-else-if="column.prop === 'isAfternoon'"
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
            <dict-tag :options="oa_check" :value="row.isAfternoon" />
          </template>
        </vxe-column>
          <vxe-column
                  v-else-if="column.prop === 'isReportState'"
                  :field="column.prop"
                  :title="column.label"
                  :width="column.width"
                  :visible="column.visible"
                  align="center"
          >
              <template #filter="{ $panel, column }">
                  <vxe-input
                          type="text"
                          v-for="(option, index) in column.filters"
                          :key="index"
                          v-model="option.data"
                          placeholder="请输入"
                          clearable
                          @input="$panel.changeOption($event, !!option.data, option)"
                  ></vxe-input>
              </template>
              <template #default="{ row }">
                  <dict-tag :options="common_isnot" :value="row.isReportState" />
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
          <template #filter="{ $panel, column }">
            <vxe-input
              type="text"
              v-for="(option, index) in column.filters"
              :key="index"
              v-model="option.data"
              placeholder="请输入"
              clearable
              @input="$panel.changeOption($event, !!option.data, option)"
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
          <vxe-form-item field="userName" title="用户名" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.userName" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="oaDate" title="考勤日期" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.oaDate" placeholder="日期选择" type="date"></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item field="morningTime" title="上班打卡" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.morningTime"></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item field="afternoonTime" title="下班打卡" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.afternoonTime"></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item field="isMorning" title="上午打卡情况" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.isMorning" placeholder="请选择" clearable>
                <vxe-option
                  v-for="dict in oa_check"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="isAfternoon" title="下午打卡情况" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.isAfternoon" placeholder="请选择" clearable>
                <vxe-option
                  v-for="dict in oa_check"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="remark" title="备注" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-textarea v-model="data.remark" placeholder="请输入"></vxe-textarea>
            </template>
          </vxe-form-item>
          <vxe-form-item title="附件上传" :span="10" :item-render="{}">
            <el-button type="primary" icon="Connection" @click="handlefile">附件</el-button>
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

    <!-- 附件上传 -->
    <el-dialog v-model="dialogVisible" title="附件清单" width="900px">
      <el-row>
        <el-descriptions title="当前附件"> </el-descriptions>
        <el-table
          :data="form.trainOaCheckInfos"
          style="width: 100%"
          border
          :header-cell-style="{ textAlign: 'center' }"
          :cell-style="{ textAlign: 'center' }"
        >
          <el-table-column label="文件名" width="350">
            <template #default="scope">
              {{ JSON.parse(scope.row.url).fileName }}
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="170"> </el-table-column>
          <el-table-column prop="createBy" label="创建人"> </el-table-column>
          <el-table-column label="操作" width="280">
            <template #default="scope">
              <el-button type="primary" @click="viewPdfs(scope.row)">预览</el-button>
              <el-button type="success" @click="filedownloads(scope.row)">下载</el-button>
              <el-button type="danger" @click="del(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-row>
      <el-divider></el-divider>
      <el-row>
        <el-descriptions title="附件上传"> </el-descriptions>
      </el-row>
      <el-row>
        <el-upload
          ref="uploadRef"
          drag
          class="upload-file"
          multiple
          action="/prod-api/file/aws-s3/foc-upload"
          :on-success="handleSuccess"
          :on-remove="handleRemove"
          :headers="headers"
          :file-list="fileList"
        >
          <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        </el-upload>
      </el-row>
      <template #footer>
        <span class="dialog-footer">
          <el-button type="primary" @click="onSub">确定</el-button>
          <el-button type="primary" @click="end">取消</el-button>
        </span>
      </template>
    </el-dialog>
    <el-dialog class="iframe-container" v-model="showPdf" style="width: 1000px">
      <!--(1)image-->
      <image-preview
        height="500px;"
        :src="viewPdf"
        v-if="viewPdf.includes('.png') || viewPdf.includes('.jpg') || viewPdf.includes('.jpeg')"
      />
      <!--(2)pdf-->
      <iframe
        width="100%"
        :src="viewPdf"
        height="500px"
        v-else-if="viewPdf.includes('.pdf')"
      ></iframe>
    </el-dialog>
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

<script setup name="Check">
import {
  listCheck,
  getCheck,
  delCheck,
  addCheck,
  updateCheck,
  getData3,
  getProc,
  delFile,
  getFlag,
  getinterfile,
  getunfile
} from '@//api/train/check'
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from 'vuedraggable'

import { getlayout, saveLayoutDept, saveLayoutPersonal } from '@//api/system/layout'
import { getCurrentInstance, nextTick, onMounted, reactive, ref, toRefs } from 'vue'
import { getDept, listDept } from '@//api/system/dept'
import { getToken } from '@//utils/auth'
import { listSeleUser, filedownload } from '@//api/system/user'

import { getFileUrl } from '@//file/awsFile'

const updateFlag = ref(false)
const showPdf = ref(false)
const viewPdf = ref('')
const seleuserLi = ref(undefined)
const { proxy } = getCurrentInstance()
const { sys_oa_dept, oa_check,common_isnot } = proxy.useDict('sys_oa_dept', 'oa_check','common_isnot')
const tableRef = ref()
const toolbarRef = ref()
const checkList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const single = ref(true)
const multiple = ref(true)
const info = ref(true)
const total = ref(0)
const title = ref('')
const startDate = ref('')
const endDate = ref('')
const userName = ref('')
const showDetail = ref(false)
const rowIndex = ref(0)
const dialogVisible = ref(false)
const headers = ref({ Authorization: `Bearer ${getToken()}` })
const fileList = ref([])
// 显隐列相关配置
const showLayoutSet = ref(false)
// 列信息
const columnList = ref([
  {
    label: '用户名',
    prop: 'userName',
    width: '200',
    visible: true
  },
  {
    label: '部门名',
    prop: 'deptName',
    width: '200',
    visible: true
  },
  {
    label: '考勤日期',
    prop: 'oaDate',
    width: '200',
    visible: true
  },
  {
    label: '上班打卡',
    prop: 'morningTime',
    width: '200',
    visible: true
  },
  {
    label: '下班打卡',
    prop: 'afternoonTime',
    width: '200',
    visible: true
  },
  {
    label: '上午打卡情况',
    prop: 'isMorning',
    width: '200',
    visible: true
  },
  {
    label: '下午打卡情况',
    prop: 'isAfternoon',
    width: '200',
    visible: true
  },
  {
    label: '备注',
    prop: 'remark',
    width: '200',
    visible: true
  },{
        label: '是否归档',
        prop: 'isReportState',
        width: '150',
        visible: true
    }
])

// 数据归档
const interfile  = () => {
    const startDate =data.queryParams.beginDatetime;
    const endDate =data.queryParams.endDatetime;
    getinterfile(startDate,endDate).then(r => {
        //成功
        VXETable.modal.message({ content: r.data, status: 'success' })
    })
    setTimeout(() => {
        getList()
    }, 5000)
}
// 数据解档案
const unfile = () => {
    const startDate =data.queryParams.beginDatetime;
    const endDate =data.queryParams.endDatetime;
    getunfile(startDate,endDate).then( r => {
        VXETable.modal.message({ content:  r.data, status: 'success' })
    })
    setTimeout(() => {
        getList()
    }, 5000)
}

const tests = () => {
  const startDate = data.queryParams.beginDatetime;
  const endDate = data.queryParams.endDatetime;

  // 验证日期是否填写
  if (!startDate || !endDate) {
    VXETable.modal.message({ content: '请填写考勤开始日期和考勤结束日期', status: 'warning' });
    return;
  }
  getData3(data.queryParams.beginDatetime, data.queryParams.endDatetime).then((r) => {
    getFlags()
  })
  VXETable.modal.message({ content: '生成考勤开始', status: 'success' })
  setTimeout(() => {
    getList()
  }, 120000)
}
const getFlags = () => {
  getFlag().then((r) => {
    console.log(r.data)
    if (r.data) {
      VXETable.modal.message({ content: '生成考勤结束', status: 'success' })
    } else {
      setTimeout(() => {
        getFlags()
      }, 3000)
    }
  })
}
const New = () => {
  const startDate = data.queryParams.beginDatetime;
  const endDate = data.queryParams.endDatetime;

  // 验证日期是否填写
  if (!startDate || !endDate) {
    VXETable.modal.message({ content: '请填写考勤开始日期和考勤结束日期', status: 'warning' });
    return;
  }
  updateFlag.value=true
  getProc(
    data.queryParams.beginDatetime,
    data.queryParams.endDatetime,
    data.queryParams.systemName
  ).then((r) => {
    VXETable.modal.message({ content: '更新成功', status: 'success' })
    updateFlag.value=false
  })

  setTimeout(() => {
    getList()
  }, 60000)
}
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
  url: `${import.meta.env.VITE_APP_BASE_API}/train/check/importData`
})
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    userName: '',
    systemName: '',
    userPost: '',
    deptName: null,
    oaDate: null,
    morningTime: null,
    afternoonTime: null,
    beginDatetime: null,
    endDatetime: null,
    isMorning: null,
    isAfternoon: null,
      isReportState:null,
    deptNameList: [],
    isMorningList: [],
    isAfternoonList: []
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
    if (checkedRows.value.length == 1) {
        single.value=tableRef.value.getCheckboxRecords().map(item => item.isReportState) ==1
        info.value=tableRef.value.getCheckboxRecords().map(item => item.isReportState) ==1
    }
  multiple.value = !checkedRows.value.length
}
function selectAllCheckboxChange(checked) {
  checkedRows.value = checked.records
  single.value = checkedRows.value.length !== 1
  multiple.value = !checkedRows.value.length
}
// 初始化页面布局
function initLayout() {
  getlayout('train_check').then((res) => {
    // 查询到了用户自定义布局
    if (res.msg !== null && res.msg !== undefined) {
      // 将布局json赋值给checkedColumnList
      const list = JSON.parse(res.msg)
      columnList.value = list
    }
    // 未查询到用户自定义布局，用原始布局即可
    initColumnSort()
  })
}
// 个人级别布局
function personalLayout() {
  saveLayoutPersonal(JSON.stringify(columnList.value), 'train_check')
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
      saveLayoutDept(JSON.stringify(columnList.value), 'train_check', layout.layoutDeptId)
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
  listCheck(queryParams.value).then((response) => {
    console.log(response)
    checkList.value = response.rows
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
    userId: null,
    userName: null,
    systemName: null,
    userPost: null,
    deptId: null,
    deptName: null,
    oaDate: null,
    morningTime: null,
    afternoonTime: null,
    isMorning: null,
    isAfternoon: null,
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
  handleQuery()
}
// 新增按钮操作
function handleAdd() {
  reset()
  open.value = true
  title.value = '添加考勤记录'
}
// 修改按钮操作
function handleUpdate(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getCheck(id).then((response) => {
    form.value = response.data
    open.value = true
    title.value = '修改考勤记录'
  })
}
// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    const data = []
    for (let i = 0; i < fileList.value.length; i++) {
      data.push({
        url: JSON.stringify(fileList.value[i])
      })
    }
    form.value.trainOaCheckInfos = data
    updateCheck(form.value)
      .then((response) => {
        VXETable.modal.message({ content: '修改成功', status: 'success' })
        open.value = false
        fileList.value = []
        getList()
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
  } else {
    const data = []
    for (let i = 0; i < fileList.value.length; i++) {
      data.push({
        url: JSON.stringify(fileList.value[i])
      })
    }
    form.value.trainOaCheckInfos = data
    addCheck(form.value)
      .then((response) => {
        VXETable.modal.message({ content: '新增成功', status: 'success' })
        open.value = false
        fileList.value = []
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
  proxy.$modal
    .confirm('是否确认删除')
    .then(function () {
      return delCheck(ids)
    })
    .then(() => {
      getList()
      proxy.$modal.message({ content: '删除成功', status: 'success' })
    })
      .catch(() => {
      });
}

// 导出按钮操作
function handleExport() {
  proxy.download(
    'train/check/export',
    {
      ...queryParams.value
    },
    `考勤记录_${new Date().getTime()}.xlsx`
  )
}

// 查看详情
function onOpenDetail(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getCheck(id).then((response) => {
    form.value = response.data
    showDetail.value = true
  })
}

// 导入按钮操作
function handleImport() {
  upload.title = '考勤记录导入'
  upload.open = true
}
// 下载模板操作
function importTemplate() {
  proxy.download('train/check/importTemplate', {}, `Check_template_${new Date().getTime()}.xlsx`)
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

function getUserSelet() {
  listSeleUser().then((response) => {
    seleuserLi.value = response.data
  })
}

function resetOrderByParam() {
  queryParams.value.oaDateSort = ''
}

function sortChange({ column, field, order }) {
  resetOrderByParam()
  console.log(column, 'column')
  console.log(field, 'field')
  console.log(order, 'order')
  if (field === 'oaDate') {
    if (order === 'asc') {
      queryParams.value.oaDateSort = 'asc'
    } else if (order === 'desc') {
      queryParams.value.oaDateSort = 'desc'
    } else {
      queryParams.value.oaDateSort = ''
    }
  }
  getList()
}

function handlefile() {
  dialogVisible.value = true
}

function filedownloads(f) {
  const data = JSON.parse(f.url)
  filedownload(data).then((response) => {
    const url = window.URL.createObjectURL(new Blob([response]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', `${f.createBy}-${data.name}`)
    document.body.appendChild(link)
    link.click()
  })
}

function del(data) {
  if (confirm('你确定要删除这个条目吗?')) {
    form.value.trainOaCheckInfos = form.value.trainOaCheckInfos.filter(
      (item) => item.id !== data.id
    )
    delFile(data.id)
      .then((r) => {
        getCheck(data.subId)
          .then((response) => {
            form.value = response.data
          })
          .catch((error) => {
            console.error('获取文件失败', error)
          })
      })
      .catch((error) => {
        console.error('删除文件失败', error)
      })
  } else {
  }
}

function handleSuccess(response) {
  const file = response.data[0]
  file.name = file.fileName
  fileList.value.push(file)
}

function handleRemove(file, fileList) {
  fileList.value = fileList
}

function onSub() {
  const files = fileList.value
  console.log(fileList.value)
  dialogVisible.value = false
}

function end() {
  dialogVisible.value = false
}

function viewPdfs(data) {
  viewPdf.value = ''
  const uri = JSON.parse(data.url)
  getFileUrl({ fileKey: uri.fileKey }).then((r) => {
    viewPdf.value = r.data
    if (
      viewPdf.value.includes('.png') ||
      viewPdf.value.includes('.jpg') ||
      viewPdf.value.includes('.jpeg') ||
      viewPdf.value.includes('.pdf')
    ) {
      console.log(r.data)
      showPdf.value = true
    } else {
      showPdf.value = false
      proxy.$modal.notifyError('该类型文件暂不支持预览')
    }
  })
}
getList()
getUserSelet()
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
<style>
.el-upload-dragger {
  width: 850px;
  height: 10px;
}
</style>
