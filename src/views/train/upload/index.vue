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
      <vxe-form-item title="培训编码" field="trainId" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.trainId"
            placeholder="请输入"
            clearable
            style="width: 210px"
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="培训日期" field="trainDate" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.trainDate"
            placeholder="日期选择"
            type="date"
            style="width: 210px"
          ></vxe-input>
        </template>
      </vxe-form-item>
      <vxe-form-item title="培训主题" field="subject" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.subject"
            placeholder="请输入"
            clearable
            style="width: 210px"
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="培训讲师" field="lecturer" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.lecturer"
            placeholder="请输入"
            clearable
            style="width: 210px"
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="培训公司" field="trainCompany" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.trainCompany"
            placeholder="请输入"
            clearable
            style="width: 210px"
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="培训部门" field="trainDept" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.trainDept"
            placeholder="请输入"
            clearable
            style="width: 210px"
            @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="培训组别" field="trainGroup" :item-render="{}">
        <template #default="{ data }">
          <vxe-input
            v-model="data.trainGroup"
            placeholder="请输入"
            clearable
            style="width: 210px"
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
              type="success"
              plain
              icon="Edit"
              :disabled="single"
              @click="handleUpdate"
              v-hasPermi="['train:upload:edit']"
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
              v-hasPermi="['train:upload:remove']"
              >删除</el-button
            >
          </el-col>
          <el-col :span="1.5">
            <el-button color="#7B68EE" plain icon="Pointer" @click="sendAll">记录归档</el-button>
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
            v-hasPermi="['train:upload:import']"
          />
        </el-tooltip>
        <!--导出-->
        <el-tooltip effect="dark" :content="'导出'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-download"
            @click="handleExport"
            v-hasPermi="['train:upload:export']"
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
      :data="uploadList"
      :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
      :column-config="{ resizable: true, isHover: true }"
      :row-config="{ isCurrent: true }"
      :scroll-y="{ enabled: true }"
      @checkbox-change="checkboxChange"
      @checkbox-all="selectAllCheckboxChange"
      @sort-change="sortChange"
      class="mytable-scrollbar"
      :seq-config="{ startIndex: rowIndex }"
    >
      <vxe-column type="checkbox" width="50"></vxe-column>
      <vxe-column type="seq" width="50"></vxe-column>
      <template v-for="(column, index) of columnList" :key="index">
        <vxe-column
          v-if="column.prop === 'nature'"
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
            <dict-tag :options="train_nature" :value="row.nature" />
          </template>
        </vxe-column>
        <vxe-column
          v-else-if="column.prop === 'trainId'"
          :field="column.prop"
          :title="column.label"
          :width="column.width"
          :key="column.datetime"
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
            <span style="color: #00afff" @click="handleLook(row)"> {{ row.trainId }}</span>
          </template>
        </vxe-column>
        <vxe-column
          v-else-if="column.prop === 'state'"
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
            <dict-tag :options="train_offline_state" :value="row.state" />
          </template>
        </vxe-column>
        <vxe-column
          v-else-if="column.prop === 'trainDate'"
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
              placeholder="请输入"
              clearable
              @input="$panel.changeOption($event, !!option.data, option)"
            ></vxe-input>
          </template>
          <template #default="{ row }">
            <span>{{ parseTime(row.trainDate, '{y}-{m}-{d}') }}</span>
          </template>
        </vxe-column>
        <vxe-column
          v-else-if="column.prop === 'object'"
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
            <dict-tag :options="train_object" :value="row.object" />
          </template>
        </vxe-column>
        <vxe-column
          v-else-if="column.prop === 'testForm'"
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
            <dict-tag :options="train_test_form" :value="row.testForm" />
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

    <!-- 修改对话框 -->
    <vxe-modal
      v-model="open"
      :title="title"
      width="900"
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
          <vxe-form-item field="trainId" title="培训编码" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.trainId" placeholder="请输入" disabled />
            </template>
          </vxe-form-item>
          <vxe-form-item field="subject" title="培训主题" :span="16" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.subject" placeholder="请输入" disabled />
            </template>
          </vxe-form-item>
          <vxe-form-item field="trainDate" title="培训日期" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input
                v-model="data.trainDate"
                placeholder="日期选择"
                type="date"
                disabled
              ></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item field="trainPlace" title="培训地点" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.trainPlace" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="happenTime" title="开始时间" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.happenTime" placeholder="日期选择" type="time"></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item field="endTime" title="结束时间" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.endTime" placeholder="日期选择" type="time"></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item field="trainTime" title="课程时长" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.trainTime" placeholder="请输入" disabled />
            </template>
          </vxe-form-item>
          <vxe-form-item field="object" title="培训对象" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.object" placeholder="请选择" clearable disabled>
                <vxe-option
                  v-for="dict in train_object"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="trainCompany" title="培训公司" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.trainCompany" placeholder="请输入" disabled />
            </template>
          </vxe-form-item>
          <vxe-form-item field="trainDept" title="培训部门" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.trainDept" placeholder="请输入" disabled />
            </template>
          </vxe-form-item>
          <vxe-form-item field="trainGroup" title="培训组别" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.trainGroup" placeholder="请输入" disabled />
            </template>
          </vxe-form-item>
          <vxe-form-item field="trainLevel" title="培训范围" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.trainLevel" placeholder="请选择" clearable disabled>
                <vxe-option
                  v-for="dict in train_level"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="lecturer" title="培训讲师" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.lecturer" placeholder="请输入" disabled />
            </template>
          </vxe-form-item>
          <vxe-form-item field="trainNumber" title="培训人数" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.trainNumber" placeholder="请输入" disabled />
            </template>
          </vxe-form-item>
          <vxe-form-item field="markAverage" title="满意度均分" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.markAverage" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="remark" title="培训备注" :span="16" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.remark" placeholder="请输入" />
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

    <!-- 查看对话框 -->
    <vxe-modal
      v-model="openLook"
      :title="title"
      width="900"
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
          <vxe-form-item field="trainId" title="培训编码" :span="8" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.trainId" placeholder="请输入" disabled />
            </template>
          </vxe-form-item>
          <vxe-form-item field="subject" title="培训主题" :span="16" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.subject" placeholder="请输入" disabled />
            </template>
          </vxe-form-item>
          <vxe-form-item field="trainDate" title="培训日期" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input
                v-model="data.trainDate"
                placeholder="日期选择"
                type="date"
                disabled
              ></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item field="trainPlace" title="培训地点" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.trainPlace" placeholder="请输入" disabled />
            </template>
          </vxe-form-item>
          <vxe-form-item field="happenTime" title="开始时间" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input
                v-model="data.happenTime"
                placeholder="日期选择"
                type="time"
                disabled
              ></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item field="endTime" title="结束时间" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input
                v-model="data.endTime"
                placeholder="日期选择"
                type="time"
                disabled
              ></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item field="trainTime" title="课程时长" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.trainTime" placeholder="请输入" disabled />
            </template>
          </vxe-form-item>
          <vxe-form-item field="object" title="培训对象" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.object" placeholder="请选择" clearable disabled>
                <vxe-option
                  v-for="dict in train_object"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="trainCompany" title="培训公司" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.trainCompany" placeholder="请输入" disabled />
            </template>
          </vxe-form-item>
          <vxe-form-item field="trainDept" title="培训部门" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.trainDept" placeholder="请输入" disabled />
            </template>
          </vxe-form-item>
          <vxe-form-item field="trainGroup" title="培训组别" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.trainGroup" placeholder="请输入" disabled />
            </template>
          </vxe-form-item>
          <vxe-form-item field="trainLevel" title="培训范围" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.trainLevel" placeholder="请选择" clearable disabled>
                <vxe-option
                  v-for="dict in train_level"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="lecturer" title="培训讲师" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.lecturer" placeholder="请输入" disabled />
            </template>
          </vxe-form-item>
          <vxe-form-item field="trainNumber" title="培训人数" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.trainNumber" placeholder="请输入" disabled />
            </template>
          </vxe-form-item>
          <vxe-form-item field="markAverage" title="满意度均分" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.markAverage" placeholder="请输入" disabled />
            </template>
          </vxe-form-item>
          <vxe-form-item field="remark" title="培训备注" :span="16" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.remark" placeholder="请输入" disabled />
            </template>
          </vxe-form-item>
        </vxe-form>
      </template>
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

<script setup name="Upload">
import {
  listUpload,
  getUpload,
  delUpload,
  addUpload,
  updateUpload,
  sendDate
} from '@/api/train/upload'
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from 'vuedraggable'

import { getlayout, saveLayoutDept, saveLayoutPersonal } from '@//api/system/layout'
import { getCurrentInstance, nextTick, onMounted, reactive, ref, toRefs } from 'vue'
import { getDept, listDept } from '@//api/system/dept'
import { getToken } from '@//utils/auth'

const ids = ref([])
const { proxy } = getCurrentInstance()
const tableRef = ref()
const toolbarRef = ref()
const { train_level, train_object, train_test_form, train_nature, train_offline_state } =
  proxy.useDict(
    'train_level',
    'train_object',
    'train_test_form',
    'train_nature',
    'train_offline_state'
  )
const uploadList = ref([])
const open = ref(false)
const openLook = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const rowIndex = ref(0)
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
    label: '培训编码',
    prop: 'trainId',
    width: '200',
    visible: true
  },
  {
    label: '培训日期',
    prop: 'trainDate',
    width: '200',
    visible: true
  },
  {
    label: '培训地点',
    prop: 'trainPlace',
    width: '200',
    visible: true
  },
  {
    label: '开始时间',
    prop: 'happenTime',
    width: '200',
    visible: true
  },
  {
    label: '结束时间',
    prop: 'endTime',
    width: '200',
    visible: true
  },
  {
    label: '课程时长',
    prop: 'trainTime',
    width: '200',
    visible: true
  },
  {
    label: '培训主题',
    prop: 'subject',
    width: '200',
    visible: true
  },
  {
    label: '培训性质',
    prop: 'nature',
    width: '200',
    visible: true
  },
  {
    label: '培训讲师',
    prop: 'lecturer',
    width: '200',
    visible: true
  },
  {
    label: '培训公司',
    prop: 'trainCompany',
    width: '200',
    visible: true
  },
  {
    label: '培训部门',
    prop: 'trainDept',
    width: '200',
    visible: true
  },
  {
    label: '培训组别',
    prop: 'trainGroup',
    width: '200',
    visible: true
  },
  {
    label: '培训对象',
    prop: 'object',
    width: '200',
    visible: true
  },
  {
    label: '考核形式',
    prop: 'testForm',
    width: '200',
    visible: true
  },
  {
    label: '状态',
    prop: 'state',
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
  url: `${import.meta.env.VITE_APP_BASE_API}/train/upload/importData`
})
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    trainId: null,
    trainDate: null,
    subject: null,
    lecturer: null,
    trainCompany: null,
    trainDateSort: 'desc',
    trainDept: null,
    trainGroup: null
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
  ids.value = checkedRows.value.map((item) => item.id)
  single.value = checkedRows.value.length !== 1
  multiple.value = !checkedRows.value.length
}
function resetSingleMultiple() {
  single.value = true
  multiple.value = true
}
function selectAllCheckboxChange(checked) {
  checkedRows.value = checked.records
  ids.value = checkedRows.value.map((item) => item.id)
  single.value = checkedRows.value.length !== 1
  multiple.value = !checkedRows.value.length
}
// 初始化页面布局
function initLayout() {
  getlayout('train_upload').then((res) => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), 'train_upload')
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
      saveLayoutDept(JSON.stringify(columnList.value), 'train_upload', layout.layoutDeptId)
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
  listUpload(queryParams.value).then((response) => {
    uploadList.value = response.rows
    total.value = response.total
    loading.value = false
    rowIndex.value = (queryParams.value.pageNum - 1) * queryParams.value.pageSize
  })
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    trainId: null,
    trainDate: null,
    trainPlace: null,
    happenTime: null,
    endTime: null,
    trainTime: null,
    subject: null,
    nature: null,
    lecturer: null,
    trainCompany: null,
    trainDept: null,
    trainGroup: null,
    object: null,
    testForm: null,
    state: null,
    trainRemark: null,
    trainLevel: null,
    trainNumber: null,
    markAverage: null,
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
  title.value = '添加培训记录'
}
// 修改按钮操作
function handleUpdate(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getUpload(id).then((response) => {
    form.value = response.data
    open.value = true
    title.value = '修改培训记录'
  })
}

function handleLook(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getUpload(id).then((response) => {
    form.value = response.data
    openLook.value = true
    title.value = '查看培训记录'
  })
}
// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    updateUpload(form.value)
      .then(() => {
        VXETable.modal.message({ content: '修改成功', status: 'success' })
        open.value = false
        getList()
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
  } else {
    addUpload(form.value)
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
  proxy.$modal
    .confirm('是否确认删除')
    .then(function () {
      return delUpload(ids)
    })
    .then(() => {
      getList()
      proxy.$modal.message({ content: '删除成功', status: 'success' })
    })
    .catch(() => {})
}

// 导出按钮操作
function handleExport() {
  proxy.download(
    'train/upload/export',
    {
      ...queryParams.value
    },
    `培训记录_${new Date().getTime()}.xlsx`
  )
}

// 导入按钮操作
function handleImport() {
  upload.title = '培训记录导入'
  upload.open = true
}
// 下载模板操作
function importTemplate() {
  proxy.download('train/upload/importTemplate', {}, `Upload_template_${new Date().getTime()}.xlsx`)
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

function resetOrderByParam() {
  queryParams.value.trainDateSort = ''
}

function sortChange({ column, field, order }) {
  resetOrderByParam()
  console.log(column, 'column')
  console.log(field, 'field')
  console.log(order, 'order')
  if (field === 'trainDate') {
    if (order === 'asc') {
      queryParams.value.trainDateSort = 'asc'
    } else if (order === 'desc') {
      queryParams.value.trainDateSort = 'desc'
    } else {
      queryParams.value.trainDateSort = ''
    }
  }
  getList()
}

function sendAll(row) {
  console.log(ids.value)
  sendDate({
    ids: ids.value
  }).then((r) => {
    proxy.$modal.notifySuccess('操作成功')
    getList()
  })
}

onMounted(() => {
  // 初始化自定义布局
  initLayout()
  // 获取数据
  getList()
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
<style>
.vxe-input--inner[disabled] {
  color: #3e3939;
}
</style>
