<!-- eslint-disable camelcase -->
<!-- eslint-disable camelcase -->
<!-- eslint-disable vue/no-unused-vars -->
<!-- eslint-disable vue/valid-v-for -->
<template>
  <div class="app-container">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="8">
        <div class="stats-card stats-card--primary">
          <div class="stats-value">
            <span class="stats-value__main">{{ stats.validCertCount }}</span>
            <span class="stats-value__sub">/{{ stats.onJobPeopleCount }}</span>
          </div>
          <div class="stats-label">有效证书总数/在岗人数</div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="stats-card stats-card--warning">
          <div class="stats-value">
            <span class="stats-value__main">{{ stats.expiringCertCount }}</span>
          </div>
          <div class="stats-label">即将到期证书（未来90天内失效）</div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="stats-card stats-card--primary">
          <div class="stats-value">
            <span class="stats-value__main">{{ stats.expiredCertCount }}</span>
            <span class="stats-value__sub">/{{ stats.expiredPeopleCount }}</span>
          </div>
          <div class="stats-label">失效证书数/失效人数</div>
        </div>
      </el-col>
    </el-row>

    <el-card class="common-card">
      <!--查询表单-->
      <vxe-form
        :data="queryParams"
        v-show="showSearch"
        title-align="right"
        title-width="100"
        @submit="handleQuery"
        @reset="resetQuery"
        @success="sendData('sys')"
        @mail="sendDataEmail('email')"
      >
        <vxe-form-item title="姓名" field="userName" :span="6" :item-render="{}">
          <template #default="{ data }">
            <vxe-select v-model="data.userName" placeholder="请选择" clearable filterable>
              <vxe-option
                v-for="item in seleuserLi"
                :key="item.userId"
                :value="item.nickName"
                :label="item.nickName"
              />
            </vxe-select>
          </template>
        </vxe-form-item>
        <vxe-form-item title="资质名称" field="certificateName" :span="6" :item-render="{}">
          <template #default="{ data }">
            <vxe-select v-model="data.certificateName" placeholder="请选择" clearable>
              <vxe-option
                v-for="dict in train_certificate_name"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </vxe-select>
          </template>
        </vxe-form-item>
        <vxe-form-item title="资质级别" field="certificateLevel" :span="6" :item-render="{}">
          <template #default="{ data }">
            <vxe-select v-model="data.certificateLevel" placeholder="请选择" clearable>
              <vxe-option
                v-for="dict in train_certificate_level"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </vxe-select>
          </template>
        </vxe-form-item>
        <vxe-form-item title="岗位类型" field="postType" :span="6" :item-render="{}">
          <template #default="{ data }">
            <vxe-select v-model="data.postType" placeholder="请选择" clearable>
              <vxe-option
                v-for="dict in train_certificate_posttype"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </vxe-select>
          </template>
        </vxe-form-item>
        <vxe-form-item title="是否通过" field="isPassed" :span="6" :item-render="{}">
          <template #default="{ data }">
            <vxe-select v-model="data.isPassed" placeholder="请选择" clearable>
              <vxe-option
                v-for="dict in common_isnot"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </vxe-select>
          </template>
        </vxe-form-item>
        <vxe-form-item title="是否继续认证" field="isCertified" :span="6" :item-render="{}">
          <template #default="{ data }">
            <vxe-select v-model="data.isCertified" placeholder="请选择" clearable>
              <vxe-option
                v-for="dict in certified_isnot"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </vxe-select>
          </template>
        </vxe-form-item>
        <vxe-form-item title="部门组别" field="deptList"  :item-render="{}">
          <template #default="{ data }">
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
          </template>
        </vxe-form-item>
        <vxe-form-item title="考试日期" field="examDate" :item-render="{}">
          <template #default="{ data }">
            <el-date-picker
              v-model="daterangeExamDate"
              value-format="YYYY-MM-DD"
              type="daterange"
              range-separator="-"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              style="width: 210px"
            ></el-date-picker>
          </template>
        </vxe-form-item>
        <vxe-form-item title="剩余有效期"  :item-render="{}" >
          <template #default="{ data }">
            <span class="wt-700">大于&nbsp;</span>
            <el-input-number
              v-model="queryParams.numStart"
              style="width: 90px"
              :min="0"
              controls-position="right"
            />
            &nbsp;&nbsp;
            <span class="wt-700">小于&nbsp;</span>
            <el-input-number
              v-model="queryParams.numEnd"
              style="width: 90px"
              :min="0"
              controls-position="right"
            />
          </template>
        </vxe-form-item>
        <vxe-form-item>
          <template #default>
            <vxe-button type="submit" status="primary">搜索</vxe-button>
            <vxe-button type="reset">重置</vxe-button>
            <vxe-button type="success" status="success" icon="vxe-icon-send-fill" @click="sendData('sys')"  v-hasPermi="['train:certificate:sendData']">发送系统过期通知</vxe-button>
            <vxe-button type="mail" status="warning" icon="vxe-icon-envelope-fill" @click="sendDataEmail('email')"  v-hasPermi="['train:certificate:sendDataEmail']">发送邮件过期通知</vxe-button>
            <!--                        <vxe-button type="submit" status="primary" icon="vxe-icon-refresh" @click="updateData" v-hasPermi="['train:certificate:updateDataList']">更新有效剩余天数</vxe-button>-->
          </template>
        </vxe-form-item>
      </vxe-form>
      <!--工具栏-->
      <vxe-toolbar ref="toolbarRef">
        <template #buttons>
          <el-row :gutter="10" class="mb8">
            <!-- <el-col :span="1.5">
              <el-button
                type="primary"
                plain
                icon="Plus"
                @click="handleAdd"
                v-hasPermi="['train:certificate:add']"
                >新增</el-button
              >
            </el-col> -->
            <el-col :span="1.5">
              <el-button
                type="success"
                plain
                icon="Edit"
                :disabled="single"
                @click="handleUpdate"
                v-hasPermi="['train:certificate:edit']"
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
                v-hasPermi="['train:certificate:remove']"
              >删除</el-button
              >
            </el-col>
            <el-col :span="1.5">
              <el-button
                type="primary"
                plain
                icon="Brush"
                @click="editPeople"
                v-hasPermi="['train:certificate:editPeople']"
              >更新在职状态</el-button
              >
            </el-col>
            <!-- <el-col :span="1.5">
              <el-button
                color="#7B68EE"
                plain
                icon="Comment"
                :disabled="single"
                @click="onOpenDetail"
                >详情</el-button
              >
            </el-col> -->
          </el-row>
        </template>
        <template #tools>
          <!--导入-->
          <!-- <el-tooltip effect="dark" :content="'导入'" placement="top">
            <vxe-button
              class="tool-item"
              circle
              icon="vxe-icon-upload"
              @click="handleImport"
              v-hasPermi="['train:certificate:import']"
            />
          </el-tooltip> -->
          <!--导出-->
          <el-tooltip effect="dark" :content="'导出'" placement="top">
            <vxe-button
              class="tool-item"
              circle
              icon="vxe-icon-download"
              @click="handleExport"
              v-hasPermi="['train:certificate:exports']"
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
      <!--
              :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
          -->
      <vxe-table
        border
        round
        height="600"
        ref="tableRef"
        align="center"
        :loading="loading"
        :data="certificateList"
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
            v-if="column.prop === 'postType'"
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
              <dict-tag :options="train_certificate_posttype" :value="row.postType" />
            </template>
          </vxe-column>
          <vxe-column
            v-else-if="column.prop === 'certificateType'"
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
              <dict-tag :options="train_certificate_type" :value="row.certificateType" />
            </template>
          </vxe-column>
          <vxe-column
            v-else-if="column.prop === 'examDate'"
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            align="center"
            sortable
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
              <span>{{ parseTime(row.examDate, '{y}-{m}-{d}') }}</span>
            </template>
          </vxe-column>
          <vxe-column
            v-else-if="column.prop === 'effectiveStart'"
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            align="center"
            sortable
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
              <span>{{ parseTime(row.effectiveStart, '{y}-{m}-{d}') }}</span>
            </template>
          </vxe-column>
          <vxe-column
            v-else-if="column.prop === 'firstEffectiveStart'"
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            align="center"
            sortable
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
              <span>{{ parseTime(row.firstEffectiveStart, '{y}-{m}-{d}') }}</span>
            </template>
          </vxe-column>
          <vxe-column
            v-else-if="column.prop === 'effectiveEnd'"
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            align="center"
            sortable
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
              <span>{{ parseTime(row.effectiveEnd, '{y}-{m}-{d}') }}</span>
            </template>
          </vxe-column>
          <vxe-column
            v-else-if="column.prop === 'certificateName'"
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
              <dict-tag :options="train_certificate_name" :value="row.certificateName" />
            </template>
          </vxe-column>
          <vxe-column
            v-else-if="column.prop === 'certificateLevel'"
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
              <dict-tag :options="train_certificate_level" :value="row.certificateLevel" />
            </template>
          </vxe-column>
          <vxe-column
            v-else-if="column.prop === 'isPassed'"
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
              <dict-tag :options="common_isnot" :value="row.isPassed" />
            </template>
          </vxe-column>
          <vxe-column
            v-else-if="column.prop === 'isCertified'"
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
              <dict-tag :options="certified_isnot" :value="row.isCertified" />
            </template>
          </vxe-column>
          <vxe-column
            v-else-if="column.prop === 'effectiveLeft'"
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
              <div v-if="row.effectiveLeft > 0">
                <el-tag type="success">{{ row.effectiveLeft }}天</el-tag>
              </div>
              <div v-else>
                <div v-if="row.effectiveLeft == null">
                </div>
                <div v-else>
                  <el-tooltip
                    effect="dark"
                    :content="'已过期 ' + String(row.effectiveLeft).substring(1) + '天'"
                    placement="top"
                  >
                    <el-tag type="danger" effect="plain">已过期</el-tag>
                  </el-tooltip>
                </div>

              </div>
              <!-- <dict-tag :options="common_isnot" :value="row.isPassed" /> -->
            </template>
          </vxe-column>

          <!-- ====================== 状态列 ====================== -->
          <vxe-column
            v-else-if="column.prop === 'status'"
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            align="center"
          >
            <template #default="{ row }">
              <el-tag v-if="row.effectiveLeft === null || row.effectiveLeft === undefined || row.effectiveLeft === ''" type="info" effect="plain">
                未开始
              </el-tag>
              <el-tag v-else-if="Number(row.effectiveLeft) < 0" type="danger" effect="plain">
                已失效
              </el-tag>
              <el-tag v-else-if="Number(row.effectiveLeft) < 90" type="warning" effect="plain">
                即将到期
              </el-tag>
              <el-tag v-else type="success" effect="plain">
                生效中
              </el-tag>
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
    </el-card>

    <!-- 添加或修改对话框 -->
    <vxe-modal
      v-model="open"
      :title="title"
      width="650"
      height="400"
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
          <vxe-form-item field="userName" title="姓名" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.userName" placeholder="请选择" clearable filterable disabled>
                <vxe-option
                  v-for="item in seleuserLi"
                  :key="item.userId"
                  :value="item.nickName"
                  :label="item.nickName"
                />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="certificateType" title="资质类型" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.certificateType" placeholder="请选择" clearable disabled>
                <vxe-option
                  v-for="dict in train_certificate_type"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />

              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="certificateName" title="资质名称" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.certificateName" placeholder="请选择" clearable disabled>
                <vxe-option
                  v-for="dict in train_certificate_name"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="certificateLevel" title="资质级别" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.certificateLevel" placeholder="请选择" clearable disabled>
                <vxe-option
                  v-for="dict in train_certificate_level"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="postType" title="岗位类型" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.postType" placeholder="请选择" clearable >
                <vxe-option
                  v-for="dict in train_certificate_posttype"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </vxe-select>
            </template>
          </vxe-form-item>
          <vxe-form-item field="examDate" title="考试日期" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.examDate" placeholder="日期选择" type="date" disabled></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item field="effectiveStart" title="有效开始" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.effectiveStart" placeholder="日期选择" type="date" @change="pustUnDate" clearable ></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item field="effectiveEnd" title="有效截至" :item-render="{}">
            <template #default="{ data }">
              <vxe-input v-model="data.effectiveEnd" placeholder="日期选择" type="date"  clearable ></vxe-input>
            </template>
          </vxe-form-item>
          <vxe-form-item field="isCertified" title="继续认证" :item-render="{}">
            <template #default="{ data }">
              <vxe-select v-model="data.isCertified" placeholder="请选择" clearable>
                <vxe-option
                  v-for="dict in certified_isnot"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </vxe-select>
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
        <el-descriptions-item label="姓名">{{ form.userName }}</el-descriptions-item>
        <el-descriptions-item label="员工编号">{{ form.userId }}</el-descriptions-item>
        <el-descriptions-item label="员工部门编号">{{ form.deptId }}</el-descriptions-item>
        <el-descriptions-item label="资质类型">{{ form.certificateType }}</el-descriptions-item>
        <el-descriptions-item label="资质名称">{{ form.certificateName }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ form.remark }}</el-descriptions-item>
        <el-descriptions-item label="是否删除">{{ form.isDeleted }}</el-descriptions-item>
        <el-descriptions-item label="资质级别">{{ form.certificateLevel }}</el-descriptions-item>
        <el-descriptions-item label="岗位类型">{{ form.postType }}</el-descriptions-item>
        <el-descriptions-item label="考试日期">{{ form.examDate }}</el-descriptions-item>
        <el-descriptions-item label="理论成绩">{{ form.theoryScore }}</el-descriptions-item>
        <el-descriptions-item label="实操成绩">{{ form.practiceScore }}</el-descriptions-item>
        <el-descriptions-item label="综合成绩">{{ form.totalScore }}</el-descriptions-item>
        <el-descriptions-item label="有效开始">{{ form.effectiveStart }}</el-descriptions-item>
        <el-descriptions-item label="有效截至">{{ form.effectiveEnd }}</el-descriptions-item>
        <el-descriptions-item label="有效剩余天数【小于0显示 已过期】1">{{
            form.effectiveLeft
          }}</el-descriptions-item>
        <el-descriptions-item label="是否通过">{{ form.isPassed }}</el-descriptions-item>
        <el-descriptions-item label="是否发送">{{ form.isSend }}</el-descriptions-item>
        <el-descriptions-item label="正常0 关闭1">{{ form.status }}</el-descriptions-item>
        <el-descriptions-item label="${comment}">{{ form.sendDate }}</el-descriptions-item>
        <el-descriptions-item label="邮件是否发送">{{ form.isEmailSend }}</el-descriptions-item>
        <el-descriptions-item label="邮件发送日期">{{ form.sendEmailDate }}</el-descriptions-item>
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

<script setup name="Certificate">
import {
  listCertificate,
  getCertificate,
  delCertificate,
  addCertificate,
  updateDataList,
  updateCertificate,
  sendDatas, updateCertificatePeople,
  getCertificateStats
} from '@/api/train/certificate'
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import draggable from 'vuedraggable'
import { listSeleUser,deptTreeSelectMeeting } from '@/api/system/user'
import { getlayout, saveLayoutDept, saveLayoutPersonal } from '@//api/system/layout'
import { getCurrentInstance, nextTick, onMounted, reactive, ref, toRefs } from 'vue'
import { getDept, listDept } from '@//api/system/dept'
import { getToken } from '@//utils/auth'

const { proxy } = getCurrentInstance()
const tableRef = ref()
const toolbarRef = ref()
// eslint-disable-next-line camelcase
const {
  // eslint-disable-next-line camelcase
  train_certificate_level,
  // eslint-disable-next-line camelcase
  train_certificate_type,
  // eslint-disable-next-line camelcase
  train_certificate_posttype,
  // eslint-disable-next-line camelcase
  train_certificate_name,
  // eslint-disable-next-line camelcase
  common_isnot,
  certified_isnot
} = proxy.useDict(
  'train_certificate_level',
  'train_certificate_type',
  'train_certificate_posttype',
  'train_certificate_name',
  'common_isnot',
  'certified_isnot'
)
const seleuserLi = ref(undefined)
const certificateList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(true)

const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const rowIndex = ref(0)
const title = ref('')
const showDetail = ref(false)
const daterangeExamDate = ref([])
// 显隐列相关配置
const showLayoutSet = ref(false)
// 列信息
const columnList = ref([
  {
    label: '姓名',
    prop: 'userName',
    width: '200',
    visible: true
  },
  {
    label: '员工ID',
    prop: 'userCode',
    width: '150',
    visible: true
  },
  {
    label: '公司',
    prop: 'company',
    width: '180',
    visible: true
  },
  {
    label: '部门',
    prop: 'department',
    width: '180',
    visible: true
  },
  {
    label: '组别',
    prop: 'team',
    width: '180',
    visible: true
  },
  {
    label: '岗位',
    prop: 'post',
    width: '180',
    visible: true
  },
  {
    label: '资质类型',
    prop: 'certificateType',
    width: '200',
    visible: true
  },
  {
    label: '资质名称',
    prop: 'certificateName',
    width: '200',
    visible: true
  },
  {
    label: '首次获得日期',
    prop: 'firstEffectiveStart',
    width: '200',
    visible: true
  },
  {
    label: '资质级别',
    prop: 'certificateLevel',
    width: '200',
    visible: true
  },
  {
    label: '岗位类型',
    prop: 'postType',
    width: '200',
    visible: true
  },
  {
    label: '考试日期',
    prop: 'examDate',
    width: '200',
    visible: true
  },
  {
    label: '有效开始',
    prop: 'effectiveStart',
    width: '200',
    visible: true
  },
  {
    label: '有效截至',
    prop: 'effectiveEnd',
    width: '200',
    visible: true
  },
  {
    label: '有效剩余天数',
    prop: 'effectiveLeft',
    width: '200',
    visible: true
  },
  {
    label: '状态',
    prop: 'status',
    width: '150',
    visible: true
  },
  {
    label: '是否继续认证',
    prop: 'isCertified',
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
  url: `${import.meta.env.VITE_APP_BASE_API}/train/certificate/importData`
})
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    userName: null,
    certificateType: null,
    certificateName: null,
    certificateLevel: null,
    postType: null,
    examDate: null,
    effectiveLeft: null,
    isPassed: null,
    isCertified: null,
    numEnd:null,
    numStart:null,
    examDateSort: '',
    effectiveStartSort: '',
    effectiveEndSort: '',
    deptList: [],
  },
  formRules: {
    userName: [{ required: true, message: '姓名不能为空' }],
    certificateType: [{ required: true, message: '资质类型不能为空' }],
    certificateName: [{ required: true, message: '资质名称不能为空' }],
    postType: [{ required: true, message: '岗位类型不能为空' }],
    examDate: [{ required: true, message: '考试日期不能为空' }],
    theoryScore: [{ required: true, message: '理论成绩不能为空' }],
    isPassed: [{ required: true, message: '是否通过不能为空' }]
  }
})
const { queryParams, form, formRules } = toRefs(data)

const stats = reactive({
  validCertCount: 0,
  onJobPeopleCount: 0,
  expiringCertCount: 0,
  expiredCertCount: 0,
  expiredPeopleCount: 0
})

function fetchStats() {
  getCertificateStats().then((res) => {
    const d = res?.data || {}
    stats.validCertCount = d.validCertCount ?? 0
    stats.onJobPeopleCount = d.onJobPeopleCount ?? 0
    stats.expiringCertCount = d.expiringCertCount ?? 0
    stats.expiredCertCount = d.expiredCertCount ?? 0
    stats.expiredPeopleCount = d.expiredPeopleCount ?? 0
  })
}

/**
 * 方法
 */
onMounted(() => {
  // 初始化自定义布局
  initLayout()
  fetchStats()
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
  getlayout('train_certicate').then((res) => {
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
  saveLayoutPersonal(JSON.stringify(columnList.value), 'train_certicate')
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
      saveLayoutDept(JSON.stringify(columnList.value), 'train_certicate', layout.layoutDeptId)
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
  queryParams.value.params = {}
  if (daterangeExamDate.value != null && daterangeExamDate.value !== '') {
    // eslint-disable-next-line prefer-destructuring
    queryParams.value.params.beginExamDate = daterangeExamDate.value[0]
    // eslint-disable-next-line prefer-destructuring
    queryParams.value.params.endExamDate = daterangeExamDate.value[1]
  }
  listCertificate(queryParams.value).then((response) => {
    certificateList.value = response.rows
    total.value = response.total
    loading.value = false
    rowIndex.value = (queryParams.value.pageNum - 1) * queryParams.value.pageSize;
  })
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    userName: null,
    userId: null,
    deptId: null,
    certificateType: null,
    certificateName: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    remark: null,
    isDeleted: null,
    certificateLevel: null,
    postType: null,
    examDate: null,
    theoryScore: null,
    practiceScore: null,
    totalScore: null,
    effectiveStart: null,
    effectiveEnd: null,
    effectiveLeft: null,
    isPassed: null,
    isCertified: null,
    isSend: null,
    status: null,
    sendDate: null,
    isEmailSend: null,
    sendEmailDate: null
  }
}
// 搜索按钮操作
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}
// 重置按钮操作
function resetQuery() {
  queryParams.value.numEnd=null
  queryParams.value.numStart=null
  daterangeExamDate.value = []
  handleQuery()
}
// 新增按钮操作
function handleAdd() {
  reset()
  open.value = true
  title.value = '添加岗位资质'
}
// 修改按钮操作
function handleUpdate(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getCertificate(id).then((response) => {
    form.value = response.data
    open.value = true
    title.value = '修改资质管理'
  })
}
// 更新在职状态
function editPeople() {
  updateCertificatePeople().then(() =>{
    VXETable.modal.message({ content: '操作成功', status: 'success' })
    getList()
  })
}
/** 发送过期资质 */
function sendData(item){
  sendDatas(item).then(r =>{
    proxy.$modal.notifySuccess('操作成功')
  })
}

function updateData() {
  updateDataList().then(r => {
    console.log(r)
  })
}
function sendDataEmail(item){
  sendDatas(item).then(r =>{
    proxy.$modal.notifySuccess('操作成功')
  })
}
// 表单提交功能
const submitLoading = ref()
function submitForm() {
  submitLoading.value = true
  if (form.value.id != null) {
    updateCertificate(form.value)
      .then(() => {
        VXETable.modal.message({ content: '修改成功', status: 'success' })
        open.value = false
        getList()
        submitLoading.value = false
      })
      .catch((error) => {
        VXETable.modal.confirm({ content: error, status: 'error' })
      })
  } else {
    addCertificate(form.value)
      .then(() => {
        VXETable.modal.message({ content: '新增成功', status: 'success' })
        open.value = false
        getList()
        submitLoading.value = false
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
      return delCertificate(ids)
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
    'train/certificate/exports',
    {
      ...queryParams.value
    },
    `岗位资质_${new Date().getTime()}.xlsx`
  )
}

// 查看详情
function onOpenDetail(row) {
  reset()
  const id = row.id || checkedRows.value.map((item) => item.id)
  getCertificate(id).then((response) => {
    form.value = response.data
    showDetail.value = true
  })
}

// 导入按钮操作
function handleImport() {
  upload.title = '岗位资质导入'
  upload.open = true
}
// 下载模板操作
function importTemplate() {
  proxy.download(
    'train/certificate/importTemplate',
    {},
    `Certificate_template_${new Date().getTime()}.xlsx`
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

// 查询用户下拉选项
function getUserSelet() {
  listSeleUser().then((response) => {
    seleuserLi.value = response.data
  })
}


/** 排序 */
function resetOrderByParam() {
  queryParams.value.examDateSort = ''
  queryParams.value.effectiveStartSort = ''
  queryParams.value.effectiveEndSort = ''
}

function sortChange({  column, field, order }) {
  resetOrderByParam()
  if (field === 'examDate') {
    if (order === 'asc') {
      queryParams.value.examDateSort = 'asc'
    } else if (order === 'desc') {
      queryParams.value.examDateSort = 'desc'
    } else {
      queryParams.value.examDateSort = ''
    }
  } else
  if (field === 'effectiveStart') {
    if (order === 'asc') {
      queryParams.value.effectiveStartSort = 'asc'
    } else if (order === 'desc') {
      queryParams.value.effectiveStartSort = 'desc'
    } else {
      queryParams.value.effectiveStartSort = ''
    }
  } else
  if (field === 'effectiveEnd') {
    if (order === 'asc') {
      queryParams.value.effectiveEndSort = 'asc'
    } else if (order === 'desc') {
      queryParams.value.effectiveEndSort = 'desc'
    } else {
      queryParams.value.effectiveEndSort = ''
    }
  }
  getList()
}
/** 日期自动计算 */
function pustUnDate(date) {
  let endDate = new Date(date.value)
  endDate.setFullYear(endDate.getFullYear() + 1)
  let forDate = endDate.toISOString().slice(0,10)
  form.value.effectiveEnd = forDate
}

/** 查询部门下拉树结构 */
function getDeptTree() {
  deptTreeSelectMeeting().then((response) => {
    deptOptions.value = response.data
  })
}

getDeptTree()
getList()
getUserSelet()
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

.stats-row {
  margin-bottom: 14px;
}

.stats-card {
  height: 88px;
  border-radius: 12px;
  border: 1px solid #dcdfe6;
  background: #fff;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.stats-card--primary {
  border-color: #9fb6c7;
}

.stats-card--warning {
  border-color: #d4a37a;
}

.stats-value {
  line-height: 1;
  display: flex;
  align-items: baseline;
}

.stats-value__main {
  font-size: 36px;
  font-weight: 700;
  color: #1f77b4;
}

.stats-value__sub {
  margin-left: 4px;
  font-size: 14px;
  color: #606266;
}

.stats-label {
  margin-top: 8px;
  font-size: 12px;
  color: #606266;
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