<template>
  <div class="app-container">
    <!--查询表单-->
    <vxe-form :data="queryParams" v-show="showSearch" title-align="right" title-width="100" @submit="handleQuery" @reset="resetQuery">
            <vxe-form-item title="项目名称" field="projectName"  :item-render="{}">
              <template #default="{ data }">
                <vxe-input
                  v-model="data.projectName"
                  placeholder="请输入"
                  style="width: 210px"
                  clearable
                  @keyup.enter="handleQuery"
                />
              </template>
            </vxe-form-item>
            <vxe-form-item title="负责人" field="ownerId"  :item-render="{}">
              <template #default="{ data }">
                  <vxe-select
                          v-model="data.ownerId"
                          placeholder="请选择"
                          clearable
                          filterable
                          style="width: 210px"
                  >
                      <vxe-option
                              v-for="item in seleuserLi"
                              :key="item.userId"
                              :value="item.nickName"
                              :label="`${item.userCode}-${item.myDept}-${item.nickName}`"
                      />
                  </vxe-select>
              </template>
            </vxe-form-item>
            <vxe-form-item title="开始日期" field="beginDatetime" :item-render="{}">
                <vxe-input
                        v-model="queryParams.beginDatetime"
                        placeholder="日期选择"
                        type="date"
                        clearable
                        style="width: 200px"
                ></vxe-input>
            </vxe-form-item>
            <vxe-form-item title="结束日期" field="endDatetime" :item-render="{}">
                <vxe-input
                        v-model="queryParams.endDatetime"
                        placeholder="日期选择"
                        type="date"
                        clearable
                        style="width: 200px"
                ></vxe-input>
            </vxe-form-item>
<!--            <vxe-form-item title="创建时间" field="createTime"  :item-render="{}">-->
<!--              <template #default="{ data }">-->
<!--                <vxe-input v-model="data.createTime" placeholder="日期选择"  style="width: 210px" type="date"></vxe-input>-->
<!--              </template>-->
<!--            </vxe-form-item>-->
      <vxe-form-item>
        <template #default>
          <vxe-button type="submit" status="primary">搜索</vxe-button>
          <vxe-button type="reset" >重置</vxe-button>
        </template>
      </vxe-form-item>
    </vxe-form>
    <!--工具栏-->
    <vxe-toolbar ref="toolbarRef" >
      <template #tools>
        <!--导出-->
        <el-tooltip effect="dark" :content="'导出'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-download"
            @click="handleExport"
            v-hasPermi="['system:monitorRecord:export']"
          />
        </el-tooltip>
        <!--刷新-->
        <el-tooltip effect="dark" content="刷新" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-refresh"
            @click="handleQuery()"/>
        </el-tooltip>
        <!--隐藏搜索-->
        <el-tooltip effect="dark" :content="showSearch ? '隐藏搜索' : '显示搜索'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-search"
            @click="showSearch=!showSearch"/>
        </el-tooltip>
        <!--排序-->
        <el-tooltip effect="dark" :content="'排序配置'" placement="top">
          <vxe-button
            class="tool-item"
            circle
            icon="vxe-icon-sort"
            @click="onClickSort"/>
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
                  <el-row type="flex" justify="center" align="middle" >
                    <el-col :span="4" style="cursor: move">
                      <el-icon><Rank/></el-icon>
                    </el-col>
                    <el-col :span="20">
                      <vxe-checkbox
                        v-model="element.visible"
                        :content="element.label"
                        size="default"
                        :checked-value="true"
                        :unchecked-value="false">
                      </vxe-checkbox>
                    </el-col>
                  </el-row>
                </template>
              </draggable>
            </div>
            <el-row justify="end">
              <el-button type="warning" size="small"
                         @click="handleLayoutSet">配置模板</el-button>
              <el-button type="primary" size="small" @click="personalLayout">保存</el-button>
            </el-row>
            <!--触发按钮-->
            <template #reference>
              <vxe-button class="tool-item" circle icon="vxe-icon-custom-column" style="float: right;"></vxe-button>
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
      :data="monitorRecordList"
      :sort-config="{multiple: true, trigger:'cell', chronological:true}"
      :column-config="{resizable:true, isHover:true}"
      :row-config="{isCurrent:true}"
      :seq-config="{ startIndex: rowIndex }"
      :scroll-y="{enabled: true}"
      @sort-change="sortChange"
      @checkbox-change="checkboxChange"
      @checkbox-all="selectAllCheckboxChange"
      class="mytable-scrollbar">
      <vxe-column type="checkbox" width="50" ></vxe-column>
      <vxe-column type="seq" width="50"></vxe-column>
      <template v-for="(column,index) of columnList" :key="index">
          <vxe-column
                  v-if="column.prop === 'status'"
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
                  <dict-tag :options="sys_rpa_status" :value="row.status" />
              </template>
          </vxe-column>
          <vxe-column
                  v-else-if="column.prop === 'createTime'"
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
                  <span>{{ parseTime(row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
              </template>
          </vxe-column>
          <vxe-column
                  v-else-if="column.prop === 'isCheckMail'"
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
                  <dict-tag :options="common_boolean" :value="row.isCheckMail" />
              </template>
          </vxe-column>
          <vxe-column
                  v-else-if="column.prop === 'isServiceLog'"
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
                  <dict-tag :options="common_boolean" :value="row.isServiceLog" />
              </template>
          </vxe-column>
          <vxe-column
                  v-else-if="column.prop === 'isBussinessFileModify'"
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
                  <dict-tag :options="common_boolean" :value="row.isBussinessFileModify" />
              </template>
          </vxe-column>
          <vxe-column
                  v-else-if="column.prop === 'isCheckMailCurrent'"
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
                  <dict-tag :options="common_boolean" :value="row.isCheckMailCurrent" />
              </template>
          </vxe-column>
          <vxe-column
                  v-else-if="column.prop === 'isServiceLogCurrent'"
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
                  <dict-tag :options="common_boolean" :value="row.isServiceLogCurrent" />
              </template>
          </vxe-column>
          <vxe-column
                  v-else-if="column.prop === 'isDispatchRunCurrent'"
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
                  <dict-tag :options="common_boolean" :value="row.isDispatchRunCurrent" />
              </template>
          </vxe-column>
          <vxe-column
                  v-else-if="column.prop === 'isBussinessFileModifyCurrent'"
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
                  <dict-tag :options="common_boolean" :value="row.isBussinessFileModifyCurrent" />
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
      :page-sizes="[20,50,100,500,1000,5000,10000]"
      :layouts="['Home', 'PrevJump', 'PrevPage', 'JumpNumber', 'NextPage', 'NextJump', 'End', 'Sizes', 'FullJump', 'Total']">
    </vxe-pager>

    <!-- 添加或修改对话框 -->
    <vxe-modal v-model="open" :title="title" width="800" min-width="800" min-height="500" :loading="submitLoading"
               resize esc-closable destroy-on-close>
      <template #default>
        <vxe-form :data="form" :rules="formRules" title-align="right" title-width="100" @submit="submitForm">
                  <vxe-form-item field="projectName" title="项目名称" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.projectName" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="ownerId" title="负责人" :span="12" :item-render="{}">
                      <vxe-select v-model="data.ownerId" placeholder="请选择" clearable filterable>
                          <vxe-option
                                  v-for="item in seleuserLi"
                                  :key="item.userId"
                                  :value="item.userCode"
                                  :label="`${item.userCode}-${item.myDept}-${item.nickName}`"
                          />
                      </vxe-select>
                  </vxe-form-item>
                  <vxe-form-item field="checkList" title="检查项清单" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.checkList" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="isCheckMail" title="是否检查邮箱" :span="12" :item-render="{}">
                      <vxe-select v-model="data.isCheckMail" placeholder="请选择" clearable>
                          <vxe-option
                                  v-for="dict in common_boolean"
                                  :key="dict.value"
                                  :label="dict.label"
                                  :value="parseInt(dict.value)"
                          />
                      </vxe-select>
                  </vxe-form-item>
                  <vxe-form-item field="isServiceLog" title="是否检查服务器log 【1是 0否】" :span="12" :item-render="{}">
                    <template #default="{ data }">
                        <vxe-select v-model="data.isServiceLog" placeholder="请选择" clearable>
                            <vxe-option
                                    v-for="dict in common_boolean"
                                    :key="dict.value"
                                    :label="dict.label"
                                    :value="parseInt(dict.value)"
                            />
                        </vxe-select>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="isBussinessFileModify" title="是否修改业务跟进表" :span="12" :item-render="{}">
                    <template #default="{ data }">
                        <vxe-select v-model="data.isBussinessFileModify" placeholder="请选择" clearable>
                            <vxe-option
                                    v-for="dict in common_boolean"
                                    :key="dict.value"
                                    :label="dict.label"
                                    :value="parseInt(dict.value)"
                            />
                        </vxe-select>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="isCheckMailCurrent" title="当前是否检查邮箱OK【1是 0否】" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.isCheckMailCurrent" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="isServiceLogCurrent" title="当前是否检查【1是 0否】" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.isServiceLogCurrent" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="isDispatchRunCurrent" title="当前是否运行【1是 0否】" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.isDispatchRunCurrent" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="isBussinessFileModifyCurrent" title="当前是否修改业务跟进表OK【1是 0否】" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.isBussinessFileModifyCurrent" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="status" title="状态" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <el-radio-group v-model="data.status">
                        <el-radio label="1">请选择字典生成</el-radio>
                      </el-radio-group>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="isDeleted" title="删除标志" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.isDeleted" placeholder="请输入"/>
                    </template>
                  </vxe-form-item>
                  <vxe-form-item field="remark" title="备注" :span="12" :item-render="{}">
                    <template #default="{ data }">
                      <vxe-input v-model="data.remark" placeholder="请输入"/>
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
    <vxe-modal v-model="showDetail" title="详细信息" width="800" min-width="800"
               resize show-zoom esc-closable destroy-on-close>
      <el-descriptions :column="2" border>
        <template #title>
          <span class="drawer-title">详细信息</span>
        </template>
              <el-descriptions-item label="项目名称">{{form.projectName}}</el-descriptions-item>
              <el-descriptions-item label="负责人">{{form.ownerId}}</el-descriptions-item>
              <el-descriptions-item label="检查项清单">{{form.checkList}}</el-descriptions-item>
              <el-descriptions-item label="是否检查邮箱【1是 0否】">{{form.isCheckMail}}</el-descriptions-item>
              <el-descriptions-item label="是否检查服务器log 【1是 0否】">{{form.isServiceLog}}</el-descriptions-item>
              <el-descriptions-item label="是否修改业务跟进表【1是 0否】">{{form.isBussinessFileModify}}</el-descriptions-item>
              <el-descriptions-item label="当前是否检查邮箱OK【1是 0否】">{{form.isCheckMailCurrent}}</el-descriptions-item>
              <el-descriptions-item label="当前是否检查【1是 0否】">{{form.isServiceLogCurrent}}</el-descriptions-item>
              <el-descriptions-item label="当前是否运行【1是 0否】">{{form.isDispatchRunCurrent}}</el-descriptions-item>
              <el-descriptions-item label="当前是否修改业务跟进表OK【1是 0否】">{{form.isBussinessFileModifyCurrent}}</el-descriptions-item>
              <el-descriptions-item label="状态">{{form.status}}</el-descriptions-item>
              <el-descriptions-item label="删除标志">{{form.isDeleted}}</el-descriptions-item>
              <el-descriptions-item label="备注">{{form.remark}}</el-descriptions-item>
      </el-descriptions>
    </vxe-modal>

    <!--页面模板配置-->
    <vxe-modal v-model="showLayoutSet" title="配置页面布局模板" width="500" min-width="500"
               resize show-zoom esc-closable destroy-on-close>
      <vxe-form :data="layout" title-width="100" @submit="departmentLayout">
        <vxe-form-item field="layoutDeptId" title="模板级别" :item-render="{}" :title-prefix="{ message: '请选择 公司/部门/小组 以配置模板级别', icon: 'vxe-icon-question-circle-fill' }">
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
    <vxe-modal v-model="showSortModal" title="排序配置" width="700" min-width="700"
               resize show-zoom esc-closable destroy-on-close>
      <el-row :gutter="10" type="flex" style="flex-wrap:wrap">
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
              chosenClass="chosenClass">
              <template #item="{ element }">
                <el-row justify="space-between" type="flex" align="middle" style="cursor: move;">
                  <el-col :span="4">
                    <el-icon><Rank/></el-icon>
                  </el-col>
                  <el-col :span="14">
                    {{element.column.label}}
                  </el-col>
                  <el-col :span="6">
                    <vxe-switch
                      v-model="element.sort"
                      :open-value="true" :close-value="false"
                      open-label="升序" close-label="降序"></vxe-switch>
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
              chosenClass="chosenClass">
              <template #item="{ element }">
                <el-row justify="space-between" type="flex" align="middle" style="cursor: move;">
                  <el-col :span="4">
                    <el-icon><Rank/></el-icon>
                  </el-col>
                  <el-col :span="14">
                    {{element.column.label}}
                  </el-col>
                  <el-col :span="6">
                    <vxe-switch
                      v-model="element.sort"
                      :open-value="true" :close-value="false"
                      open-label="升序" close-label="降序"></vxe-switch>
                  </el-col>
                </el-row>
              </template>
            </draggable>
          </el-card>
        </el-col>
      </el-row>
      <el-row justify="end"><vxe-button status="primary" @click="setSort" class="mt10">设置排序</vxe-button></el-row>
    </vxe-modal>

    <!-- 导入对话框 -->
    <vxe-modal v-model="upload.open" :title="upload.title" width="500"
               resize show-zoom esc-closable destroy-on-close>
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
          <upload-filled/>
        </el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip text-center">
            <span>仅允许导入xls、xlsx格式文件。</span>
            <el-link type="primary" :underline="false" style="font-size:12px;vertical-align: baseline;"
                     @click="importTemplate">下载模板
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

<script setup name="MonitorRecord">
import {
  listMonitorRecord,
  getMonitorRecord,
  delMonitorRecord,
  addMonitorRecord,
  updateMonitorRecord
} from "@/api/system/monitorRecord";
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from "vuedraggable";

import {getlayout, saveLayoutDept, saveLayoutPersonal} from "@//api/system/layout"
import {getCurrentInstance, nextTick, onMounted, onBeforeUnmount, reactive, ref, toRefs} from "vue";
import {getDept, listDept} from "@//api/system/dept";
import {getToken} from "@//utils/auth";
import {listSeleUser} from "@//api/system/user";


const { proxy } = getCurrentInstance();
const tableRef = ref();
const toolbarRef = ref();
const monitorRecordList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const showDetail = ref(false);
const rowIndex = ref(0)
const seleuserLi = ref(undefined)
const { common_boolean,sys_rpa_status } = proxy.useDict('common_boolean','sys_rpa_status');
// 显隐列相关配置
const showLayoutSet = ref(false);
// 列信息
const columnList = ref([

    {
      label: '项目名称',
      prop: "projectName",
      width: "200",
      visible: true
    },
    {
      label: '负责人',
      prop: "ownerId",
      width: "200",
      visible: true
    },
    {
      label: '检查项清单',
      prop: "checkList",
      width: "200",
      visible: true
    },
    {
      label: '是否检查邮箱',
      prop: "isCheckMail",
      width: "200",
      visible: true
    },
    {
      label: '是否检查服务器log',
      prop: "isServiceLog",
      width: "200",
      visible: true
    },
    {
      label: '是否修改业务跟进表',
      prop: "isBussinessFileModify",
      width: "200",
      visible: true
    },
    {
      label: '当前是否检查邮箱OK',
      prop: "isCheckMailCurrent",
      width: "200",
      visible: true
    },
    {
      label: '当前是否检查',
      prop: "isServiceLogCurrent",
      width: "200",
      visible: true
    },
    {
      label: '当前是否运行',
      prop: "isDispatchRunCurrent",
      width: "200",
      visible: true
    },
    {
      label: '当前是否修改业务跟进表OK',
      prop: "isBussinessFileModifyCurrent",
      width: "200",
      visible: true
    },
    {
        label: '创建时间',
        prop: "createTime",
        width: "200",
        visible: true
    },
]);
// 用户导入参数
const upload = reactive({
  // 是否显示弹出层（用户导入）
  open: false,
  // 弹出层标题（用户导入）
  title: "",
  // 是否禁用上传
  isUploading: false,
  // 是否更新已经存在的用户数据
  updateSupport: 0,
  // 设置上传的请求头部
  headers: { Authorization: "Bearer " + getToken() },
  // 上传的地址
  url: import.meta.env.VITE_APP_BASE_API + "/fop-system/monitorRecord/importData"
});
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
          projectName: null,
          ownerId: null,
          status: null,
          createTime: null,
          dateTimeSort:'desc'
  },
  formRules: {
  }
});
const { queryParams, form, formRules } = toRefs(data);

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
  single.value = checkedRows.value.length !== 1;
  multiple.value = !checkedRows.value.length;
}
function resetSingleMultiple(){
  single.value = true
  multiple.value = true
}
function selectAllCheckboxChange(checked) {
  checkedRows.value = checked.records
  single.value = checkedRows.value.length !== 1;
  multiple.value = !checkedRows.value.length;
}
// 初始化页面布局
function initLayout() {
  getlayout("system_monitorRecord").then(res => {
    //查询到了用户自定义布局
    if (res.msg !== null && res.msg !== undefined) {
      // 将布局json赋值给checkedColumnList
      let list = JSON.parse(res.msg);
      // 检查是否有后来新加的列
      for (let i = 0; i < columnList.value.length; i += 1) {
        if (list.some((item) => item.prop === columnList.value[i].prop) === false) {
          list.push(columnList.value[i])
        }
      }
      columnList.value = list;
    }
    //未查询到用户自定义布局，用原始布局即可
    initColumnSort();
  })
}
// 个人级别布局
function personalLayout() {
  saveLayoutPersonal(JSON.stringify(columnList.value), "system_monitorRecord").then(() => {
    VXETable.modal.message({ content: '个人布局保存成功', status: 'success' })
    showLayoutSet.value = false;
  }).catch((error)=>{
    // 提交失败后，建议用confirm框提示
    VXETable.modal.confirm({ content: error, status: 'error' })
  })
  initColumnSort();

}
// 部门级别布局
const deptOptions = ref([]);
const layout = reactive({
  //布局模板对应的部门
  layoutDeptId:null
})
function handleLayoutSet() {
  showLayoutSet.value = true;
  listDept().then(response => {
    deptOptions.value = proxy.handleTree(response.data, "deptId");
  });
}
function departmentLayout() {
  getDept(layout.layoutDeptId).then(res => {
    VXETable.modal.confirm("模板配置层级为 " + res.data.deptName).then(() => {
      //发送配置到后端
      saveLayoutDept(JSON.stringify(columnList.value), "system_monitorRecord", layout.layoutDeptId).then(() => {
        VXETable.modal.message({ content: '部门布局保存成功', status: 'success' })
        showLayoutSet.value = false;
      }).catch((error)=>{
        // 提交失败后，建议用confirm框提示
        VXETable.modal.confirm({ content: error, status: 'error' })
        showLayoutSet.value = false;
      })
    })
  })
  initColumnSort();

}
// 列顺序拖拽后的事件
const getEend = () => {
  loading.value = true
  // console.log(columnList.value);
  loading.value = false
}

// 表头筛选功能
const filterOptions = ref([
  { data: '' }
])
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
  name:'site',
  pull:true, //可以拖入
  put:true//可以拖出
})
const groupB = ref({
  name:'site',
  pull:true,
  put:true
})
const showSortModal = ref(false)
const columnSortList = ref([])
const selectColumnSortList = ref([])
function onClickSort(){
  showSortModal.value = true;
}
function initColumnSort(){
  columnSortList.value = []
  columnList.value.forEach(item => {
    if (item.visible === true) {
      columnSortList.value.push({
        column: item,
        sort: true
      })
    }
  })
}
// 设置排序按钮
function setSort(){
  const $table = tableRef.value;
  let sortList = []
  // 清除之前排序状态
$table.clearSort()
  // 设置排序
  selectColumnSortList.value.forEach(item => {
    sortList.push({
      field: item.column.prop,
      order: item.sort?'asc':'desc'
    })
  })
  // console.log('sortList', sortList)
$table.sort(sortList)
  showSortModal.value = false
}

// 查询列表
function getList() {
  loading.value = true;
  // 重刷一遍single和multiple
  resetSingleMultiple();
  // 清空表格选择框
  clearSelected()
  listMonitorRecord(queryParams.value).then(response => {
    monitorRecordList.value = response.rows;
    total.value = response.total;
    loading.value = false;
    rowIndex.value = (queryParams.value.pageNum - 1) * queryParams.value.pageSize;
  });
}

// 表单重置
function reset() {
  form.value = {
  id: null,
  projectName: null,
  ownerId: null,
  checkList: null,
  isCheckMail: null,
  isServiceLog: null,
  isBussinessFileModify: null,
  isCheckMailCurrent: null,
  isServiceLogCurrent: null,
  isDispatchRunCurrent: null,
  isBussinessFileModifyCurrent: null,
  status: null,
  isDeleted: null,
  createBy: null,
  updateBy: null,
  createTime: null,
  updateTime: null,
  remark: null
};
}
// 搜索按钮操作
function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}
// 重置按钮操作
function resetQuery() {
  handleQuery();
}
// 新增按钮操作
function handleAdd() {
  reset();
  open.value = true;
  title.value = "添加项目监控日志";
}
// 修改按钮操作
function handleUpdate(row) {
  reset();
  const id = row.id || checkedRows.value.map(item => item.id)
  getMonitorRecord(id).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "修改项目监控日志";
  });
}
// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    updateMonitorRecord(form.value).then(() => {
      VXETable.modal.message({content:"修改成功", status:'success'});
      open.value = false;
      getList();
    }).catch((error)=>{
      VXETable.modal.confirm({content:error,status:'error'});
    })
  } else {
    addMonitorRecord(form.value).then(() => {
      VXETable.modal.message({content:"新增成功", status:'success'});
      open.value = false;
      getList();
    }).catch((error)=>{
      VXETable.modal.confirm({content:error,status:'error'});
    })
  }
}

// 删除按钮操作
function handleDelete(row) {
  const ids = row.id || checkedRows.value.map(item => item.id);
  VXETable.modal.confirm('是否确认删除').then(function () {
    return delMonitorRecord(ids);
  }).then(() => {
    getList();
    VXETable.modal.message({content:"删除成功",status:'success'});
  }).catch((error) => {
    VXETable.modal.confirm({content:error,status:'error'});
  });
}

// 导出按钮操作
function handleExport() {
  proxy.download('fop-system/monitorRecord/export', {
    ...queryParams.value
  }, `项目监控日志_${new Date().getTime()}.xlsx`)
}

// 查看详情
function onOpenDetail(row){
  reset();
  const id = row.id || checkedRows.value.map(item => item.id)
  getMonitorRecord(id).then(response => {
    form.value = response.data;
    showDetail.value = true;
  });
}

// 导入按钮操作
function handleImport() {
  upload.title = "项目监控日志导入";
  upload.open = true;
}
// 下载模板操作
function importTemplate() {
  proxy.download("fop-system/monitorRecord/importTemplate", {
  }, `MonitorRecord_template_${new Date().getTime()}.xlsx`);
}
// 文件上传中处理
const handleFileUploadProgress = () => {
  upload.isUploading = true;
}
// 文件上传成功处理
const handleFileSuccess = (response, file) => {
  upload.open = false;
  upload.isUploading = false;
  proxy.$refs["uploadRef"].handleRemove(file);
  proxy.$alert("<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" + response.msg + "</div>", "导入结果", { dangerouslyUseHTMLString: true });
  getList();
}
// 提交上传文件
function submitFileForm() {
  proxy.$refs["uploadRef"].submit();
}

//获取负责人下拉
function getUserSelet() {
    listSeleUser().then((response) => {
        seleuserLi.value = response.data
    })
}
// 表格高度动态变化
const tableHeight = ref(500)
const calculateFirstSectionHeight = () => {
  // 获取当前窗口的高度
  const windowHeight = window.innerHeight;
  // 偏移量，即需要减去的像素值
  const offset = 250;
  // 转换为字符串，并添加单位 'px'，将
  tableHeight.value = `${windowHeight - offset}px`;
  // 打印高度
  // console.log(tableHeight.value);
}

function resetOrderByParam() {
    queryParams.value.dateTimeSort = ''
}

function sortChange({ column, field, order }) {
    resetOrderByParam()
    if (field === 'createTime') {
        if (order === 'asc') {
            queryParams.value.dateTimeSort = 'asc'
        } else if (order === 'desc') {
            queryParams.value.dateTimeSort = 'desc'
        } else {
            queryParams.value.dateTimeSort = ''
        }
    }
    getList()
}

onMounted(() => {
  // 初始化自定义布局
  initLayout();
  // 获取数据
  getList();
  // 调用 calculateFirstSectionHeight 函数来计算并更新第一部分的 高
  calculateFirstSectionHeight();
  // 使用 window.addEventListener 监听窗口大小变化事件，在窗口大小发生变化时自动重新计算和更新第一部分的高度。
  window.addEventListener('resize', calculateFirstSectionHeight);
})

onBeforeUnmount(() => {
  // 取消监听窗口大小变化事件，以避免出现内存泄漏。
  window.removeEventListener('resize', calculateFirstSectionHeight);
})
getUserSelet()
</script>

<style lang='scss' scoped>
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

  .tool-item{
    margin-left: 12px;
  }

  .checkbox_overflow{
    overflow: scroll;
    max-height: 200px;
    overflow-x: hidden;
    margin-bottom: 15px;
    .checkbox_item{
      margin-left: 10px;
    }
  }

  :deep(.el-descriptions__label.el-descriptions__cell.is-bordered-label) {
    width: 130px;
  }
  
  .item{
    height: 23px;
    //display: flex;
    //align-items: center;
    //justify-content: space-between;
  }
  .item:hover{
    background-color: #fdfdfd;
    cursor: move;
  }
  .item+.item{
    border-top:none ;
    //margin-top: 6px;
  }
  /*定义要拖拽元素的样式*/
  .chosenClass{
    background-color: #87CEFA !important;
    opacity: 1!important;
  }
  .sort-card{
    height:385px;
    overflow-y: auto;
  }
  .icon-mid{
    width: 3em;
    height: 3em;
    margin: 20px 0 0 5px;
    -webkit-transform:rotate(-90deg);
  }
</style>