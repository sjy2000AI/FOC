<template>
  <div class="app-container">
    <vxe-form
      :data="queryParams"
      v-show="showSearch"
      title-align="right"
      title-width="100"
      @submit="handleQuery"
      @reset="resetQuery"
    >
      <vxe-form-item title="考勤ID" field="id"  :item-render="{}">
        <template #default="{ data }">
          <vxe-input
                  v-model="data.id"
                  placeholder="请输入"
                  style="width: 150px"
                  clearable
                  @keyup.enter="handleQuery"
          />
        </template>
      </vxe-form-item>
      <vxe-form-item title="用户名" field="userName" :item-render="{}">
        <template #default="{ data }">
          <vxe-select
            v-model="data.userName"
            placeholder="请选择"
            clearable
            filterable
            style="width: 150px"
            @keyup.enter="handleQuery"
          >
            <vxe-option
              v-for="item in seleuserLi"
              :key="item.userId"
              :value="item.nickName"
              :label="`${item.userCode}-${item.nickName}-${item.myPost}`"
            />
          </vxe-select>
        </template>
      </vxe-form-item>
      <vxe-form-item title="部门组别" field="deptList" :item-render="{}">
        <el-tree-select
          v-model="queryParams.deptList"
          :data="deptOptions"
          :props="{ value: 'id', label: 'label', children: 'children' }"
          value-key="id"
          placeholder="请选择部门"
          :check-strictly="true"
          multiple
          show-checkbox
          clearable
        />
      </vxe-form-item>
      <vxe-form-item title="出勤月份" field="attendanceMonth" :item-render="{}">
        <template #default="{ data }">
          <vxe-select
            v-model="data.attendanceMonth"
            placeholder="请选择"
            clearable
            style="width: 150px"
            @keyup.enter="handleQuery"
          >
            <vxe-option
              v-for="dict in oa_month"
              :key="dict.value"
              :label="dict.label"
              :value="dict.label"
            />
          </vxe-select>
        </template>
      </vxe-form-item>
      <vxe-form-item title="是否确认" field="isRight" :item-render="{}">
        <template #default="{ data }">
          <vxe-select
            v-model="data.isRight"
            placeholder="请选择"
            clearable
            style="width: 150px"
            @keyup.enter="handleQuery"
          >
            <vxe-option
              v-for="dict in common_isnot"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </vxe-select>
        </template>
      </vxe-form-item>
      <vxe-form-item title="是否归档" field="isReportState" :item-render="{}">
        <template #default="{ data }">
          <vxe-select
            v-model="data.isReportState"
            placeholder="请选择"
            clearable
            style="width: 150px"
            @keyup.enter="handleQuery"
          >
            <vxe-option
              v-for="dict in common_isnot"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </vxe-select>
        </template>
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
        <el-button @click="getdata" type="success" v-hasPermi="['train:OaRecord:getdata']" style="margin-left: 10px"
        >获取或更新考勤数据</el-button
        >   <el-button @click="interfile" type="success" v-hasPermi="['train:OaRecord:interfile']" style="margin-left: 10px"
      >数据归档</el-button
      >
          <el-button @click="unfile" type="success" v-hasPermi="['train:OaRecord:unfile']" style="margin-left: 10px"
          >数据解档</el-button
          >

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
              v-hasPermi="['train:OaRecord:add']"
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
              v-hasPermi="['train:OaRecord:edits']"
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
              v-hasPermi="['train:OaRecord:remove']"
            >删除</el-button
            >
          </el-col>
          <el-col :span="1.5">
            <el-button
              type="info"
              plain
              icon="Pointer"
              :disabled="info"
              @click="handleWrite"
            >确认签名</el-button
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
            v-hasPermi="['train:OaRecord:export']"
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
      :data="OaRecordList"
      :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
      :column-config="{ resizable: true, isHover: true }"
      :row-config="{ isHover: true }"
      :scroll-y="{ enabled: true }"
      @checkbox-change="checkboxChange"
      @checkbox-all="selectAllCheckboxChange"
      :seq-config="{ startIndex: rowIndex }"
      class="mytable-scrollbar"
    >
      <vxe-column type="checkbox" width="50"></vxe-column>
      <vxe-column type="seq" width="50"></vxe-column>
      <template v-for="column of columnList">
        <vxe-column
          v-if="column.prop === 'isRight'"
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
            <dict-tag :options="common_isnot" :value="row.isRight" />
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
          v-else-if="column.prop === 'sign'"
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
            <el-button type="info" size="small" plain @click="views(row.sign)">查看</el-button>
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
      height="70%"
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
          <vxe-form-item field="userName" title="用户名" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.userName" placeholder="请输入" disabled/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="deptName" title="部门名" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.deptName" placeholder="请输入" disabled/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="teamName" title="组别" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.teamName" placeholder="请输入" disabled/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="attendanceMonth" title="出勤月份" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.attendanceMonth" placeholder="请输入" disabled/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="workDays" title="月工作日（天）" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.workDays" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="setteleDays" title="结薪天数（天）" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.setteleDays" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="attendanceDay" title="出勤天数（天）" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.attendanceDay" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="companyDays" title="公司假（天）" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.companyDays" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="restDays" title="调休（天）" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.restDays" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="yearDays" title="年假（天）" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.yearDays" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="otherDays" title="其他福利假（天）" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.otherDays" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="sickDays" title="病假（天）" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.sickDays" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="businessDays" title="事假（天）" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.businessDays" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="exsitDays" title="旷工（天）" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.exsitDays" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="averageTime" title="平时加班（小时）" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.averageTime" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="weekendTime" title="周末加班（小时）" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.weekendTime" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="lawTime" title="法定加班（小时）" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.lawTime" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="totalTime" title="加班合计（小时）" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.totalTime" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="unnormalTime" title="非审单时长（小时）" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.unnormalTime" placeholder="请输入" />
            </template>
          </vxe-form-item>
          <vxe-form-item field="remark" title="备注" :span="12" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.remark" ></vxe-input>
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

    <!-- 签字确认 -->
    <vxe-modal
      v-model="openWrite"
      :title="title"
      width="1000"
      min-width="800"
      height="80%"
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
          <vxe-form-item title="考勤明细" title-align="left" :title-width="200" :span="24" ></vxe-form-item>
          <vxe-form-item field="userName" title="用户名" :span="6" :item-render="{}" >
            <template #default="{ data }">
              <vxe-input v-model="data.userName" placeholder="请输入" disabled />
            </template>
          </vxe-form-item>
          <vxe-form-item field="deptName" title="部门名" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.deptName" placeholder="请输入" disabled/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="teamName" title="组别" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.teamName" placeholder="请输入" disabled/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="attendanceMonth" title="出勤月份" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.attendanceMonth" placeholder="请输入" disabled/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="workDays" title="月工作日（天）" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.workDays" placeholder="请输入" disabled/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="setteleDays" title="结薪天数（天）" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.setteleDays" placeholder="请输入" disabled/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="attendanceDay" title="出勤天数（天）" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.attendanceDay" placeholder="请输入" disabled/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="companyDays" title="公司假（天）" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.companyDays" disabled/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="restDays" title="调休（天）" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.restDays" placeholder="请输入" disabled/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="yearDays" title="年假（天）" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.yearDays" placeholder="请输入" disabled/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="otherDays" title="其他福利假（天）" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.otherDays" placeholder="请输入" disabled/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="sickDays" title="病假（天）" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.sickDays" placeholder="请输入" disabled/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="businessDays" title="事假（天）" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.businessDays" placeholder="请输入" disabled/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="exsitDays" title="旷工（天）" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.exsitDays" placeholder="请输入" disabled/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="averageTime" title="平时加班（小时）" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.averageTime" placeholder="请输入" disabled/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="weekendTime" title="周末加班（小时）" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.weekendTime" placeholder="请输入" disabled/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="lawTime" title="法定加班（小时）" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.lawTime" placeholder="请输入" disabled/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="totalTime" title="加班合计（小时）" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.totalTime" placeholder="请输入" disabled/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="unnormalTime" title="非审单时长（小时）" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.unnormalTime" placeholder="请输入" disabled/>
            </template>
          </vxe-form-item>
          <vxe-form-item field="remark" title="备注" :span="6" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.remark" placeholder="无" disabled></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item title="员工确认" title-align="left" :title-width="200" :span="24" ></vxe-form-item>
          <vxe-form-item field="sign" title="手写签名" :span="14" :item-render="{}" >
            <template #default="{ data }">
              <div  style="width: 120%">
                <div class="autograph_container" ref="autographContainer" v-show="data.sign==null">
                  <canvas ref="canvasRef"
                          @mousedown="mousedown"
                          @mousemove="mousemove"
                          @mouseup="mouseup"
                          style="height: 100px"
                  ></canvas>
                </div>
                <div class="autograph_container" v-show="data.sign!=null">
                  <div
                    style="height: 200px">
                    <img :src="data.sign" />
                  </div>
                </div>
              </div>
              <el-button @click="handleClear(data)" style="margin-top: 2px;">清空签名</el-button>
            </template>
          </vxe-form-item>
          <vxe-form-item align="center" title-align="left" :span="24">
            <template #default>
              <vxe-button type="submit" status="primary">提交</vxe-button>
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


    <vxe-modal
      v-model="signImgModal"
      title="查看签名"
      width="500"
      height="330"
      destroy-on-close
    >
      <img :src="signImg" v-if="signImg!=null"/>
      <div v-else>暂未签名</div>
    </vxe-modal>
  </div>
</template>

<script  lang="ts" setup name="OaRecord">
import {
  listOaRecord,
  getOaRecord,
  delOaRecord,
  addOaRecord,
  updateOaRecord,
  getMonthData,
  getinterfile,
  getunfile
} from '@//api/train/OaRecord'
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from 'vuedraggable'

import { getlayout, saveLayoutDept, saveLayoutPersonal } from '@//api/system/layout'
import { getCurrentInstance, nextTick, onMounted, reactive, ref, toRefs } from 'vue'
import { getDept, listDept } from '@//api/system/dept'
import { getToken } from '@//utils/auth'
import { deptTreeSelectMeeting, listSeleUser } from '@//api/system/user'

const { proxy } = getCurrentInstance()
const signImgModal = ref(false)
const signImg = ref(null)
const tableRef = ref()
const toolbarRef = ref()
const OaRecordList = ref([])
const open = ref(false)
const openWrite = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const single = ref(true)
const multiple = ref(true)
const info = ref(true)
const total = ref(0)
const title = ref('')
const showDetail = ref(false)
const rowIndex = ref(0)
const attendanceMonth = ref('')
const seleuserLi = ref(undefined)
// eslint-disable-next-line camelcase
const { oa_month, common_isnot } = proxy.useDict('oa_month', 'common_isnot')
// 显隐列相关配置
const showLayoutSet = ref(false)
const ctx = ref<CanvasRenderingContext2D | null>(null);
const isPrint = ref(false);
const strokeStyle = ref('#000');
const lineWidth = ref(2);
const startX = ref(0);
const startY = ref(0);
const points = ref([]);
const imgUrl = ref('');
const canvasRef = ref<HTMLCanvasElement | null>(null);
const autographContainer = ref<HTMLDivElement | null>(null);

const initCanvas = () => {
  const { width, height } = autographContainer.value!.getBoundingClientRect();
  const canvas = canvasRef.value!;
  canvas.width = width;
  canvas.height = height;
  ctx.value = canvas.getContext('2d')!;
};

const mousedown = (event: MouseEvent) => {
  event.preventDefault();
  startX.value = event.offsetX;
  startY.value = event.offsetY;
  isPrint.value = true;
};

const mousemove = (event: MouseEvent) => {
  event.preventDefault();
  if (!isPrint.value) return;
  const obj = { x: event.offsetX, y: event.offsetY };
  ctx.value!.strokeStyle = strokeStyle.value;
  ctx.value!.lineWidth = lineWidth.value;
  ctx.value!.beginPath();
  ctx.value!.moveTo(startX.value, startY.value);
  ctx.value!.lineTo(obj.x, obj.y);
  ctx.value!.stroke();
  ctx.value!.closePath();
  startX.value = obj.x;
  startY.value = obj.y;
  points.value.push(obj);
};

const mouseup = () => {
  isPrint.value = false;
};

const handleClear = (data) => {
  data.sign=null
  const { width, height } = canvasRef.value!;
  ctx.value!.clearRect(0, 0, width, height);
  points.value = [];
  if (data.sign==null) {
    nextTick(()=> {
      initCanvas();
    })
  }
};

const handleCommit = () => {
  if (points.value.length < 20) {
    alert("签名不能为空");
    return;
  }
  const baseFile = canvasRef.value!.toDataURL();
  const filename = Date.now().toString();
  const file = dataURLToFile(baseFile, filename);
  console.log('====>', baseFile);
  imgUrl.value = baseFile;
};

const dataURLToFile = (dataURL: string, filename: string) => {
  const arr = dataURL.split(',');
  const imgType = arr[0].match(/:(.*?);/)![1];
  const dec = atob(arr[1]);
  let n = dec.length;
  const u8arr = new Uint8Array(n);
  while (n--) {
    u8arr[n] = dec.charCodeAt(n);
  }
  return new File([u8arr], filename, { type: imgType });
};
// 获取或跟新数据
const getdata = () => {
  const dateString =data.queryParams.attendanceMonth;
  const [year, month] = dateString.split('-').map(Number);
  getMonthData(year, month,dateString).then(() => {
    VXETable.modal.message({ content: '后端自动获取，2分钟后自动刷新数据', status: 'success' })
  })
  setTimeout(() => {
    getList()
  }, 120000)
}
// 数据归档
const interfile  = () => {
  const dateString =data.queryParams.attendanceMonth;
  getinterfile(dateString).then(r => {
    //成功
    VXETable.modal.message({ content: r.data, status: 'success' })
  })
  setTimeout(() => {
    getList()
  }, 5000)
}
// 数据解档案
const unfile = () => {
  const dateString =data.queryParams.attendanceMonth;
  getunfile(dateString).then( r => {
    VXETable.modal.message({ content:  r.data, status: 'success' })
  })
  setTimeout(() => {
    getList()
  }, 5000)
}
// 列信息
const columnList = ref([
  {
    label: '用户名',
    prop: 'userName',
    width: '150',
    visible: true
  },
  {
    label: '部门名',
    prop: 'deptName',
    width: '150',
    visible: true
  },
  {
    label: '组别',
    prop: 'teamName',
    width: '150',
    visible: true
  },
  {
    label: '出勤月份',
    prop: 'attendanceMonth',
    width: '150',
    visible: true
  },
  {
    label: '月工作日（天）',
    prop: 'workDays',
    width: '150',
    visible: true
  },
  {
    label: '结薪天数（天）',
    prop: 'setteleDays',
    width: '150',
    visible: true
  },
  {
    label: '出勤天数（天）',
    prop: 'attendanceDay',
    width: '150',
    visible: true
  },
  {
    label: '公司假（天）',
    prop: 'companyDays',
    width: '150',
    visible: true
  },
  {
    label: '调休（天）',
    prop: 'restDays',
    width: '150',
    visible: true
  },
  {
    label: '年假（天）',
    prop: 'yearDays',
    width: '150',
    visible: true
  },
  {
    label: '其他福利假（天）',
    prop: 'otherDays',
    width: '150',
    visible: true
  },
  {
    label: '病假（天）',
    prop: 'sickDays',
    width: '150',
    visible: true
  },
  {
    label: '事假（天）',
    prop: 'businessDays',
    width: '150',
    visible: true
  },
  {
    label: '旷工（天）',
    prop: 'exsitDays',
    width: '150',
    visible: true
  },
  {
    label: '平时加班（小时）',
    prop: 'averageTime',
    width: '150',
    visible: true
  },
  {
    label: '周末加班（小时）',
    prop: 'weekendTime',
    width: '150',
    visible: true
  },
  {
    label: '法定加班（小时）',
    prop: 'lawTime',
    width: '150',
    visible: true
  },
  {
    label: '加班合计（小时）',
    prop: 'totalTime',
    width: '150',
    visible: true
  },
  {
    label: '非审单时长（小时）',
    prop: 'unnormalTime',
    width: '150',
    visible: true
  },
  {
    label: '备注',
    prop: 'remark',
    width: '150',
    visible: true
  },
  {
    label: '是否确认',
    prop: 'isRight',
    width: '150',
    visible: true
  }, {
    label: '签名',
    prop: 'sign',
    width: '150',
    visible: true
  },{
    label: '是否归档',
    prop: 'isReportState',
    width: '150',
    visible: true
  }
])


const views = (sign) => {
  signImgModal.value=true
  signImg.value=sign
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
  url: `${import.meta.env.VITE_APP_BASE_API}/train/OaRecord/importData`
})
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    id:null,
    userName: null,
    userPost:null,
    deptName: null,
    attendanceMonth: null,
    isRight: null,
    isReportState:null,
    deptList: []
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
  console.log(tableRef.value.getCheckboxRecords().map(item => item.isReportState))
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
  getlayout('train_OaRecord').then((res) => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), 'train_OaRecord')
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
      saveLayoutDept(JSON.stringify(columnList.value), 'train_OaRecord', layout.layoutDeptId)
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
  listOaRecord(queryParams.value).then((response) => {
    OaRecordList.value = response.rows
    total.value = response.total
    loading.value = false
    rowIndex.value = (queryParams.value.pageNum - 1) * queryParams.value.pageSize
  })
}
// 表单重置
function reset() {
  form.value = {
    id: null,
    userId: null,
    userName: null,
    systemName: null,
    deptId: null,
    deptName: null,
    userPost: null,
    teamName: null,
    attendanceMonth: null,
    workDays: null,
    setteleDays: null,
    attendanceDay: null,
    companyDays: null,
    restDays: null,
    yearDays: null,
    otherDays: null,
    sickDays: null,
    businessDays: null,
    exsitDays: null,
    averageTime: null,
    weekendTime: null,
    lawTime: null,
    totalTime: null,
    unnormalTime: null,
    remark: null,
    isRight: null,
    sign: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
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
  title.value = '添加考勤结算'


}
// 修改按钮操作
function handleUpdate(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getOaRecord(id).then((response) => {
    form.value = response.data
    open.value = true
    title.value = '修改考勤结算'

  })
}

function handleWrite(row) {
  openWrite.value = true
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getOaRecord(id).then((response) => {
    form.value = response.data
    title.value = '签字确认'
    if (row.sign==null) {
      nextTick(()=> {
        initCanvas();
      })
    }

  })
}
// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    if (points.value.length > 20) {
      if (canvasRef.value) {
        const baseFile = canvasRef.value.toDataURL();
        form.value.sign = baseFile;
        form.value.isRight = '1';
      }
    }
    updateOaRecord(form.value)
      .then(() => {
        VXETable.modal.message({ content: '修改成功', status: 'success' })
        open.value = false
        openWrite.value = false
        submitLoading.value = false
        getList()
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
  } else {
    addOaRecord(form.value)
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
      return delOaRecord(ids)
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
    'train/OaRecord/export',
    {
      ...queryParams.value
    },
    `考勤结算_${new Date().getTime()}.xlsx`
  )
}

// 导入按钮操作
function handleImport() {
  upload.title = '考勤结算导入'
  upload.open = true
}
// 下载模板操作
function importTemplate() {
  proxy.download(
    'train/OaRecord/importTemplate',
    {},
    `OaRecord_template_${new Date().getTime()}.xlsx`
  )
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

function getUserSelet() {
  listSeleUser().then((response) => {
    seleuserLi.value = response.data
  })
}

function getDeptTree() {
  deptTreeSelectMeeting().then((response) => {
    deptOptions.value = response.data
  })
}
getList()
getUserSelet()
getDeptTree()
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
.autograph_container {
  border: 2px solid blue;
  border-radius: 10px;
  width: 60%;
  height: 100px;
}

</style>
