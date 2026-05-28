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
      <vxe-form-item title="接口类型" field="jsonType" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-select v-model="data.jsonType" placeholder="请选择" clearable>
            <vxe-option label="接收EPM单据信息" :value="'10'" :key="'10'" />
            <vxe-option label="通知CVM2智能审核" :value="'4'" :key="'4'" />
            <vxe-option label="接收CVM2审核结果" :value="'5'" :key="'5'" />
            <vxe-option label="推送EPM审批结果" :value="'11'" :key="'11'" />
            <vxe-option label="EPM补数据" :value="'11-1'" :key="'11-1'" />
            <vxe-option label="EPM单据加急" :value="'12'" :key="'12'" />
            <vxe-option label="接收流程异常待办" :value="'20'" :key="'20'" />
          </vxe-select>
        </template>
      </vxe-form-item>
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
      <vxe-form-item title="推送状态" field="isSuccess" :span="6" :item-render="{}">
        <template #default="{ data }">
          <vxe-select
            v-model="data.isSuccess"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          >
            <vxe-option label="成功" :value="true" :key="0" />
            <vxe-option label="失败" :value="false" :key="0" />
          </vxe-select>
        </template>
      </vxe-form-item>
      <vxe-form-item :span="6">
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
          <!--
          <el-col :span="1.5">
            <el-button
                    type="primary"
                    plain
                    icon="Plus"
                    @click="handleAdd"
                    v-hasPermi="['work:jsonlog:add']"
            >新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
                    type="success"
                    plain
                    icon="Edit"
                    :disabled="single"
                    @click="handleUpdate"
                    v-hasPermi="['work:jsonlog:edit']"
            >修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
                    type="danger"
                    plain
                    icon="Delete"
                    :disabled="multiple"
                    @click="handleDelete"
                    v-hasPermi="['work:jsonlog:remove']"
            >删除</el-button>
          </el-col>
-->
          <!--          <el-col :span="1.5">-->
          <!--            <el-button color="#7B68EE" plain icon="Comment" :disabled="single" @click="onOpenDetail"-->
          <!--              >详情</el-button-->
          <!--            >-->
          <!--          </el-col>-->
          <el-col :span="1.5">
            <el-button
              type="primary"
              plain
              @click="onClickClear"
              v-hasPermi="['work:jsonlog:clear']"
              >清理日志</el-button
            >
          </el-col>
        </el-row>
      </template>
      <template #tools>
        <!--导入-->
        <!--
        <el-tooltip effect="dark" :content="'导入'" placement="top">
          <vxe-button
                  class="tool-item"
                  circle
                  icon="vxe-icon-upload"
                  @click="handleImport"
                  v-hasPermi="['work:jsonlog:import']"
          />
        </el-tooltip>
-->
        <!--导出-->
        <el-tooltip effect="dark" :content="'导出'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-download"
            @click="handleExport"
            v-hasPermi="['work:jsonlog:export']"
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
                    <el-row type="flex" justify="center" align="middle" class="item">
                      <el-col :span="4">
                        <el-icon><Rank /></el-icon>
                      </el-col>
                      <el-col :span="20">
                        <vxe-checkbox
                          v-model="element.visible"
                          :content="element.label"
                          size="default"
                          :checked-value="true"
                          :unchecked-value="false"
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
      show-overflow
      size="small"
      ref="tableRef"
      align="center"
      :height="tableHeight"
      :loading="loading"
      :data="jsonlogList"
      :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
      :column-config="{ resizable: true, isHover: true }"
      :row-config="{ isCurrent: true }"
      :scroll-y="{ enabled: true }"
      @checkbox-change="checkboxChange"
      @checkbox-all="selectAllCheckboxChange"
    >
      <vxe-column type="checkbox" width="50" fixed="left"></vxe-column>
      <vxe-column type="seq" width="50" fixed="left"></vxe-column>
      <template v-for="(column, index) of columnList" :key="index">
        <vxe-column
          v-if="column.prop === 'documentNumber'"
          :field="column.prop"
          :title="column.label"
          :min-width="column.width"
          :visible="column.visible"
          :filters="filterOptions"
          :filter-method="filterMethod"
          :filter-reset-method="clearSelected"
          align="center"
          sortable
        >
          <template #filter="{ $panel,column }">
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
            <el-button type="primary" link @click="onOpenDetail(row)">{{
              row.documentNumber
            }}</el-button>
          </template>
        </vxe-column>
        <vxe-column
          v-else-if="column.prop === 'jsonType'"
          :field="column.prop"
          :title="column.label"
          :min-width="column.width"
          :visible="column.visible"
          :filters="filterOptions"
          :filter-method="filterMethod"
          :filter-reset-method="clearSelected"
          align="center"
          sortable
        >
          <template #filter="{ $panel,column }">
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
            <el-tag v-if="row.jsonType === '4'" type="primary" effect="plain"
              >通知CVM2智能审核</el-tag
            >
            <el-tag v-else-if="row.jsonType === '5'" type="success" effect="plain"
              >接收CVM2审核结果</el-tag
            >
            <el-tag v-else-if="row.jsonType === '10'" type="warning" effect="plain"
              >接收EPM单据信息</el-tag
            >
            <el-tag v-else-if="row.jsonType === '11'" type="danger" effect="plain"
              >推送EPM审批结果</el-tag
            >
            <el-tag v-else-if="row.jsonType === '11-1'" type="info" effect="plain">EPM补数据</el-tag
            >
            <el-tag v-else-if="row.jsonType === '12'" type="info" effect="plain"
              >EPM单据加急</el-tag
            >
            <el-tag v-else-if="row.jsonType === '20'" type="info" effect="plain"
            >接收流程异常待办</el-tag
            >
          </template>
        </vxe-column>
        <vxe-column
          v-else-if="column.prop === 'isSuccess'"
          :field="column.prop"
          :title="column.label"
          :min-width="column.width"
          :visible="column.visible"
          :filters="filterOptions"
          :filter-method="filterMethod"
          :filter-reset-method="clearSelected"
          align="center"
          sortable
        >
          <template #filter="{ $panel,column }">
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
            <el-tag v-if="row.isSuccess === true" type="success">成功</el-tag>
            <el-tag v-if="row.isSuccess === false" type="danger">失败</el-tag>
          </template>
        </vxe-column>
        <vxe-column
          v-else-if="column.prop === 'operate'"
          :field="column.prop"
          :title="column.label"
          :min-width="column.width"
          :visible="column.visible"
          align="center"
          sortable
        >
          <template #default="{ row }">
            <el-tooltip effect="dark" content="下载报文" placement="top">
              <el-button
                :disabled="!(row.jsonType === '5')"
                type="primary"
                text
                icon="Download"
                @click="downloadJson(row.jsonInText)"
              ></el-button>
            </el-tooltip>
          </template>
        </vxe-column>
        <vxe-column
          v-else
          :field="column.prop"
          :title="column.label"
          :min-width="column.width"
          :visible="column.visible"
          :filters="filterOptions"
          :filter-method="filterMethod"
          :filter-reset-method="clearSelected"
          align="center"
          sortable
        >
          <template #filter="{ $panel,column }">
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
      :page-sizes="[10, 20, 50, 100, 500, 1000, 5000, 10000]"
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
          <vxe-form-item field="jsonType" title="json类别" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.jsonType" placeholder="请选择" clearable>
                <vxe-option label="请选择字典生成" value="" />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="jsonInText" title="收到的json文本" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-textarea v-model="data.jsonInText" placeholder="请输入"></vxe-textarea>
            </template>
          </vxe-form-item>
          <vxe-form-item field="jsonOutText" title="发出的json文本" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-textarea v-model="data.jsonOutText" placeholder="请输入"></vxe-textarea>
            </template>
          </vxe-form-item>
          <vxe-form-item field="documentNumber" title="单据号" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.documentNumber" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="remark" title="备注" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-textarea v-model="data.remark" placeholder="请输入"></vxe-textarea>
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
      width="1000"
      min-width="800"
      height="700"
      resize
      show-zoom
      esc-closable
      destroy-on-close
    >
      <vxe-form
        :data="form"
        :rules="formRules"
        title-align="right"
        title-width="150"
        @submit="submitForm"
      >
        <vxe-form-item field="documentNumber" title="单据号" :span="12" :item-render="{}">
          <template #default="{ data }">
            <vxe-input v-model="data.documentNumber" placeholder="" readonly />
          </template>
        </vxe-form-item>
        <vxe-form-item field="pushTimes" title="推送轮次" :span="12" :item-render="{}">
          <template #default="{ data }">
            <vxe-input v-model="data.pushTimes" placeholder="" readonly />
          </template>
        </vxe-form-item>
        <vxe-form-item field="jsonType" title="json类别" :span="12" :item-render="{}">
          <template #default="{ data }">
            <vxe-input v-model="data.jsonType" placeholder="" readonly />
          </template>
        </vxe-form-item>
        <vxe-form-item field="isSuccess" title="是否成功" :span="12" :item-render="{}">
          <template #default="{ data }">
            <vxe-input v-model="data.isSuccess" placeholder="" readonly />
          </template>
        </vxe-form-item>
        <vxe-form-item field="jsonInText" title="收到的json文本" :span="24" :item-render="{}">
          <template #default="{ data }">
            <json-viewer
              :value="data.jsonInText"
              :expand-depth="5"
              copyable
              boxed
              sort
            ></json-viewer>
          </template>
        </vxe-form-item>
        <vxe-form-item field="jsonOutText" title="发出的json文本" :span="24" :item-render="{}">
          <template #default="{ data }">
            <json-viewer
              :value="data.jsonOutText"
              :expand-depth="5"
              copyable
              boxed
              sort
            ></json-viewer>
          </template>
        </vxe-form-item>
      </vxe-form>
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

    <!--清理日志对话框-->
    <vxe-modal
      v-model="openClearLog"
      title="清理日志"
      width="800"
      min-width="800"
      min-height="500"
      :loading="clearLoading"
      resize
      destroy-on-close
    >
      <vxe-form :data="clearForm" title-align="right" title-width="100" @load="clearLoading">
        <vxe-form-item field="clearMode" title="清理模式" :span="24" :item-render="{}">
          <template #default="{ data }">
            <el-switch
              v-model="data.clearMode"
              :inactive-value="0"
              inactive-text="ID范围模式"
              :active-value="1"
              active-text="日期范围模式"
            />
          </template>
        </vxe-form-item>
        <vxe-form-item field="startId" title="起始ID(含)" :span="12" :item-render="{}">
          <template #default="{ data }">
            <el-input v-model="data.startId" :disabled="data.clearMode !== 0" />
          </template>
        </vxe-form-item>
        <vxe-form-item field="endId" title="结束ID(含)" :span="12" :item-render="{}">
          <template #default="{ data }">
            <el-input v-model="data.endId" :disabled="data.clearMode !== 0" />
          </template>
        </vxe-form-item>
        <vxe-form-item field="startDate" title="开始日期(含)" :span="12" :item-render="{}">
          <template #default="{ data }">
            <el-date-picker
              v-model="data.startDate"
              type="datetime"
              value-format="YYYY-MM-DD hh:mm:ss"
              :disabled="data.clearMode !== 1"
            />
          </template>
        </vxe-form-item>
        <vxe-form-item field="endDate" title="结束日期(含)" :span="12" :item-render="{}">
          <template #default="{ data }">
            <el-date-picker
              v-model="data.endDate"
              type="datetime"
              value-format="YYYY-MM-DD hh:mm:ss"
              :disabled="data.clearMode !== 1"
            />
          </template>
        </vxe-form-item>
        <vxe-form-item :span="24" align="right">
          <template #default>
            <vxe-button type="submit" status="primary" @click="submitClear">提交</vxe-button>
            <vxe-button type="reset" @click="openClearLog = false">取消</vxe-button>
          </template>
        </vxe-form-item>
      </vxe-form>
    </vxe-modal>
  </div>
</template>

<script setup name="JsonlogPage">
import {
  listJsonlog,
  getJsonlog,
  addJsonlog,
  updateJsonlog,
  clearJsonlog
} from '@//api/work/jsonlog'
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from 'vuedraggable'

import { getlayout, saveLayoutDept, saveLayoutPersonal } from '@//api/system/layout'
import { getCurrentInstance, nextTick, onBeforeUnmount, onMounted, reactive, ref, toRefs } from 'vue'
import { getDept, listDept } from '@//api/system/dept'
import { getToken } from '@//utils/auth'
import JsonViewer from 'vue-json-viewer'
import { getCvmAwsUrl } from '@//file/awsFile'

const { proxy } = getCurrentInstance()
const tableRef = ref()
const toolbarRef = ref()
const jsonlogList = ref([])
const open = ref(false)
const loading = ref(false)
const showSearch = ref(true)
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
    prop: 'documentNumber',
    width: '200',
    visible: true
  },
  {
    label: '推送轮次',
    prop: 'pushTimes',
    width: '150',
    visible: true
  },
  {
    label: '接口类型',
    prop: 'jsonType',
    width: '150',
    visible: true
  },
  {
    label: '推送状态',
    prop: 'isSuccess',
    width: '100',
    visible: true
  },
  {
    label: '推送结果',
    prop: 'jsonResultText',
    width: '300',
    visible: true
  },
  {
    label: '创建时间',
    width: '150',
    prop: 'createTime',
    visible: true
  },
  {
    label: '操作',
    width: '100',
    prop: 'operate',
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
  url: `${import.meta.env.VITE_APP_BASE_API}/work/jsonlog/importData`
})
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    jsonType: null,
    jsonInText: null,
    jsonOutText: null,
    documentNumber: null,
    isSuccess: null,
    version: null,
    isDeleted: null
  },
  formRules: {}
})
const { queryParams, form, formRules } = toRefs(data)

/*
const props = defineProps({
  // 子组件接收父组件传递过来的值
  logType: String
})
// 使用父组件传递过来的值
const { logType } = toRefs(props)
*/

/**
 * 方法
 */
onMounted(() => {
  // 初始化自定义布局
  initLayout()
  // 查询数据
  // queryParams.value.jsonType = logType
  // getList()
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
  getlayout('work_jsonlog').then((res) => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), 'work_jsonlog')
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
      saveLayoutDept(JSON.stringify(columnList.value), 'work_jsonlog', layout.layoutDeptId)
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
    return XEUtils.toValueString(row[column.field]).indexOf(option.data) > -1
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
  listJsonlog(queryParams.value).then((response) => {
    jsonlogList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    jsonType: null,
    jsonInText: null,
    jsonOutText: null,
    documentNumber: null,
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

// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    updateJsonlog(form.value)
      .then(() => {
        VXETable.modal.message({ content: '修改成功', status: 'success' })
        open.value = false
        getList()
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
  } else {
    addJsonlog(form.value)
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

// 导出按钮操作
function handleExport() {
  proxy.download(
    'work/jsonlog/export',
    {
      ...queryParams.value
    },
    `接口json日志记录_${new Date().getTime()}.xlsx`
  )
}

// 查看详情
function onOpenDetail(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getJsonlog(id).then((response) => {
    form.value = response.data
    // 将json字符串转化为json对象
    try {
      form.value.jsonOutText = JSON.parse(response.data.jsonOutText)
    } catch (error) {
      console.log('json解析出错')
      form.value.jsonOutText = response.data.jsonOutText
    }
    try {
      form.value.jsonInText = JSON.parse(response.data.jsonInText)
    } catch (error) {
      console.log('json解析出错')
      form.value.jsonInText = response.data.jsonInText
    }
    showDetail.value = true
  })
}

// 下载模板操作
function importTemplate() {
  proxy.download('work/jsonlog/importTemplate', {}, `Jsonlog_template_${new Date().getTime()}.xlsx`)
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

// 从s3下载json报文
function downloadJson(s3Path) {
  proxy.$modal.loading('下载中...')
  getCvmAwsUrl(s3Path)
    .then((response) => {
      console.log(response)
      window.open(response.data.url)
      proxy.$modal.closeLoading()
    })
    .catch(() => {
      proxy.$modal.closeLoading()
    })
}

// 清理日志
const openClearLog = ref(false)
const clearForm = reactive({
  clearMode: 0,
  startId: null,
  endId: null,
  startDate: null,
  endDate: null
})
const clearLoading = ref(false)

function resetClear() {
  clearForm.clearMode = 0
  clearForm.startId = null
  clearForm.endId = null
  clearForm.startDate = null
  clearForm.endDate = null
}
function onClickClear() {
  resetClear()
  openClearLog.value = true
}
function submitClear() {
  clearLoading.value = true
  // 提交到后端
  clearJsonlog(clearForm)
    .then((response) => {
      proxy.$modal.confirm(response.msg)
      clearLoading.value = false
    })
    .catch((error) => {
      proxy.$modal.confirm(error.message)
      clearLoading.value = false
    })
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
  //打印高度
  console.log(tableHeight.value);
}

const clearSelected = (column) => {
    // 清空选择框
    try {
        column.options[0].data = ''
    } catch (e) {
    }
    tableRef.value.clearCheckboxRow()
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

</script>

<style lang="scss" scoped>
.common-card {
  border: 0px;
  border-radius: 10px;
  padding: 10px;
  min-height: calc(100vh - 130px);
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
