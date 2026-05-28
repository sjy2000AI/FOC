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
      <vxe-form-item title="单据号" field="documentId" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.documentId"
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
      <vxe-form-item title="校验结果" field="checkResult" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-select
            v-model="data.checkResult"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          >
            <vxe-option :value="1" label="通过"></vxe-option>
            <vxe-option :value="0" label="驳回"></vxe-option>
          </vxe-select>
        </template>
      </vxe-form-item>
      <vxe-form-item title="交易行号" field="itemNo" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.itemNo"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="检验点" field="checkPoint" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.checkPoint"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="项目" field="checkProject" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.checkProject"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="报错内容" field="errMsg" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.errMsg"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="规则字符串" field="ruleStr" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.ruleStr"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="是否通过(人工结果)" field="isPass" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-select
            v-model="data.isPass"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          >
            <vxe-option :value="1" label="通过"></vxe-option>
            <vxe-option :value="0" label="驳回"></vxe-option>
          </vxe-select>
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
              v-hasPermi="['work:checkpoint:add']"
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
              v-hasPermi="['work:checkpoint:edit']"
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
              v-hasPermi="['work:checkpoint:remove']"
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
            v-hasPermi="['work:checkpoint:import']"
          />
        </el-tooltip>
        <!--导出-->
        <el-tooltip effect="dark" :content="'导出'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-download"
            @click="handleExport"
            v-hasPermi="['work:checkpoint:export']"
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
      size="small"
      :height="tableHeight"
      ref="tableRef"
      align="center"
      :loading="loading"
      :data="checkpointList"
      :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
      :column-config="{ resizable: true, isHover: true }"
      :row-config="{ isCurrent: true }"
      :scroll-y="{ enabled: true }"
      show-overflow
      @checkbox-change="checkboxChange"
      @checkbox-all="selectAllCheckboxChange"
      class="mytable-scrollbar"
    >
      <vxe-column type="checkbox" width="50" fixed="left"></vxe-column>
      <vxe-column type="seq" width="50" fixed="left"></vxe-column>
      <template v-for="column of columnList">
        <vxe-column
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
          <vxe-form-item field="documentId" title="单据号" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.documentId" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="pushTimes" title="推送次数" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.pushTimes" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="itemNo" title="交易行号" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.itemNo" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="checkResult"
            title="校验结果【1是 0否】"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-input v-model="data.checkResult" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="checkPoint" title="检验点" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.checkPoint" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="checkProject" title="项目" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.checkProject" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="errMsg" title="报错内容" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.errMsg" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="ruleStr" title="规则字符串" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.ruleStr" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="approvalOpinionCode" title="意见代码" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.approvalOpinionCode" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="passComm" title="过单意见" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-textarea v-model="data.passComm" placeholder="请输入"></vxe-textarea>
            </template>
          </vxe-form-item>
          <vxe-form-item field="backBigType" title="退单大类" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.backBigType" placeholder="请选择" clearable>
                <vxe-option label="请选择字典生成" value="" />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="backSmallType" title="退单小类" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.backSmallType" placeholder="请选择" clearable>
                <vxe-option label="请选择字典生成" value="" />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="backComm" title="退单意见" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-textarea v-model="data.backComm" placeholder="请输入"></vxe-textarea>
            </template>
          </vxe-form-item>
          <vxe-form-item field="busStanComm" title="业务规范意见" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-textarea v-model="data.busStanComm" placeholder="请输入"></vxe-textarea>
            </template>
          </vxe-form-item>
          <vxe-form-item field="isPass" title="是否通过(人工结果)" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.isPass" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="buttonStatus" title="按钮状态" :span="12" :item-render="{}">
            <template #default="{ data }">
              <el-radio-group v-model="data.buttonStatus">
                <el-radio label="1">请选择字典生成</el-radio>
              </el-radio-group>
            </template>
          </vxe-form-item>
          <vxe-form-item field="runstepsdata" title="runsteps的结果" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-textarea v-model="data.runstepsdata" placeholder="请输入"></vxe-textarea>
            </template>
          </vxe-form-item>
          <vxe-form-item
            field="allNodeComments"
            title="所有节点审批记录组合"
            :span="12"
            :item-render="{}"
          >
            <template #default="{ data }">
              <vxe-textarea v-model="data.allNodeComments" placeholder="请输入"></vxe-textarea>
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
        <el-descriptions-item label="单据号">{{ form.documentId }}</el-descriptions-item>
        <el-descriptions-item label="推送次数">{{ form.pushTimes }}</el-descriptions-item>
        <el-descriptions-item label="交易行号">{{ form.itemNo }}</el-descriptions-item>
        <el-descriptions-item label="校验结果【1是 0否】">{{
          form.checkResult
        }}</el-descriptions-item>
        <el-descriptions-item label="检验点">{{ form.checkPoint }}</el-descriptions-item>
        <el-descriptions-item label="项目">{{ form.checkProject }}</el-descriptions-item>
        <el-descriptions-item label="报错内容">{{ form.errMsg }}</el-descriptions-item>
        <el-descriptions-item label="规则字符串">{{ form.ruleStr }}</el-descriptions-item>
        <el-descriptions-item label="意见代码">{{ form.approvalOpinionCode }}</el-descriptions-item>
        <el-descriptions-item label="过单意见">{{ form.passComm }}</el-descriptions-item>
        <el-descriptions-item label="退单大类">{{ form.backBigType }}</el-descriptions-item>
        <el-descriptions-item label="退单小类">{{ form.backSmallType }}</el-descriptions-item>
        <el-descriptions-item label="退单意见">{{ form.backComm }}</el-descriptions-item>
        <el-descriptions-item label="业务规范意见">{{ form.busStanComm }}</el-descriptions-item>
        <el-descriptions-item label="是否通过(人工结果)">{{ form.isPass }}</el-descriptions-item>
        <el-descriptions-item label="按钮状态">{{ form.buttonStatus }}</el-descriptions-item>
        <el-descriptions-item label="runsteps的结果">{{ form.runstepsdata }}</el-descriptions-item>
        <el-descriptions-item label="所有节点审批记录组合">{{
          form.allNodeComments
        }}</el-descriptions-item>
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

<script setup name="Checkpoint">
import {
  listCheckpoint,
  getCheckpoint,
  delCheckpoint,
  addCheckpoint,
  updateCheckpoint,
  listCheckpointRecord
} from '@/api/work/checkpoint'
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from 'vuedraggable'

import { getlayout, saveLayoutDept, saveLayoutPersonal } from '@//api/system/layout'
import { getCurrentInstance, nextTick, onBeforeUnmount, onMounted, reactive, ref, toRefs } from 'vue'
import { getDept, listDept } from '@//api/system/dept'
import { getToken } from '@//utils/auth'

const { proxy } = getCurrentInstance()
const tableRef = ref()
const toolbarRef = ref()
const checkpointList = ref([])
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
    label: '单据号',
    prop: 'documentId',
    width: '200',
    visible: true
  },
  {
    label: '推送次数',
    prop: 'pushTimes',
    width: '200',
    visible: true
  },
  {
    label: '交易行号',
    prop: 'itemNo',
    width: '200',
    visible: true
  },
  {
    label: '校验结果',
    prop: 'checkResult',
    width: '200',
    visible: true
  },
  {
    label: '检验点',
    prop: 'checkPoint',
    width: '200',
    visible: true
  },
  {
    label: '项目',
    prop: 'checkProject',
    width: '200',
    visible: true
  },
  {
    label: '报错内容',
    prop: 'errMsg',
    width: '200',
    visible: true
  },
  {
    label: '规则字符串',
    prop: 'ruleStr',
    width: '200',
    visible: true
  },
  {
    label: '意见代码',
    prop: 'approvalOpinionCode',
    width: '200',
    visible: true
  },
  {
    label: '过单意见',
    prop: 'passComm',
    width: '200',
    visible: true
  },
  {
    label: '退单大类',
    prop: 'backBigType',
    width: '200',
    visible: true
  },
  {
    label: '退单小类',
    prop: 'backSmallType',
    width: '200',
    visible: true
  },
  {
    label: '退单意见',
    prop: 'backComm',
    width: '200',
    visible: true
  },
  {
    label: '业务规范意见',
    prop: 'busStanComm',
    width: '200',
    visible: true
  },
  {
    label: '是否通过(人工结果)',
    prop: 'isPass',
    width: '200',
    visible: true
  },
  {
    label: 'runsteps的结果',
    prop: 'runstepsdata',
    width: '200',
    visible: true
  },
  {
    label: '备注',
    prop: 'remark',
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
  url: `${import.meta.env.VITE_APP_BASE_API}/work/ResultExpenselineCheckpoint/importData`
})
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    documentId: null,
    pushTimes: null,
    itemNo: null,
    checkResult: null,
    checkPoint: null,
    checkProject: null,
    errMsg: null,
    ruleStr: null,
    approvalOpinionCode: null,
    passComm: null,
    backBigType: null,
    backSmallType: null,
    backComm: null,
    busStanComm: null,
    isPass: null,
    buttonStatus: null,
    runstepsdata: null,
    allNodeComments: null,
    isDeleted: null,
    version: null
  },
  formRules: {
    isDeleted: [{ required: true, message: '是否删除【1是 0否】不能为空' }]
  }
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
  getlayout('work_checkpoint').then((res) => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), 'work_checkpoint')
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
      saveLayoutDept(JSON.stringify(columnList.value), 'work_checkpoint', layout.layoutDeptId)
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

const clearSelected = (column) => {
    // 清空选择框
    try {
        column.options[0].data = ''
    } catch (e) {
    }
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
  listCheckpointRecord(queryParams.value).then((response) => {
    checkpointList.value = response.rows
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
    documentId: null,
    pushTimes: null,
    itemNo: null,
    checkResult: null,
    checkPoint: null,
    checkProject: null,
    errMsg: null,
    ruleStr: null,
    approvalOpinionCode: null,
    passComm: null,
    backBigType: null,
    backSmallType: null,
    backComm: null,
    busStanComm: null,
    isPass: null,
    buttonStatus: null,
    runstepsdata: null,
    allNodeComments: null,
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
  title.value = '添加校验点'
}
// 修改按钮操作
function handleUpdate(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getCheckpoint(id).then((response) => {
    form.value = response.data
    open.value = true
    title.value = '修改校验点'
  })
}
// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    updateCheckpoint(form.value)
      .then((response) => {
        VXETable.modal.message({ content: '修改成功', status: 'success' })
        open.value = false
        getList()
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
  } else {
    addCheckpoint(form.value)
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
      return delCheckpoint(ids)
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
    'work/ResultExpenselineCheckpoint/export',
    {
      ...queryParams.value
    },
    `校验点_${new Date().getTime()}.xlsx`
  )
}

// 查看详情
function onOpenDetail(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getCheckpoint(id).then((response) => {
    form.value = response.data
    showDetail.value = true
  })
}

// 导入按钮操作
function handleImport() {
  upload.title = '校验点导入'
  upload.open = true
}
// 下载模板操作
function importTemplate() {
  proxy.download(
    'work/ResultExpenselineCheckpoint/importTemplate',
    {},
    `Checkpoint_template_${new Date().getTime()}.xlsx`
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
</style>
