<template>
  <div class="performance-target-container">
    <!-- 1. 标准单设置模块（弹窗编辑 + 自动初始新增一行） -->
    <div class="module-card">
      <div class="module-head">
        <h2 class="module-title">标准单设置</h2>
      </div>

      <!-- 搜索表单（可折叠） -->
      <vxe-form
        :data="stdQueryParams"
        v-show="stdShowSearch"
        title-align="right"
        title-width="100"
        @submit="handleStdQuery"
        @reset="resetStdQuery"
      >
        <vxe-form-item title="单据类型" field="applyBillType" :span="6">
          <template #default="{ data }">
            <vxe-input
              v-model="data.applyBillType"
              placeholder="请输入"
              clearable
              @keyup.enter="handleStdQuery"
            />
          </template>
        </vxe-form-item>
        <vxe-form-item title="状态" field="status" :span="6">
          <template #default="{ data }">
            <vxe-select
              v-model="data.status"
              placeholder="请选择"
              clearable
              @keyup.enter="handleStdQuery"
            >
              <vxe-option label="未生效" value="0" />
              <vxe-option label="生效中" value="1" />
              <vxe-option label="失效" value="2" />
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

      <!-- 工具栏 -->
      <vxe-toolbar ref="stdToolbarRef">
        <template #buttons>
          <div style="padding-left: 15px">
            <el-button
              type="danger"
              plain
              icon="Edit"
              size="small"
              :disabled="!canEditStdExpire"
              @click="openExpireDialog('std')"
              >编辑失效日期</el-button
            >
          </div>
        </template>
        <template #tools>
          <el-tooltip
            effect="dark"
            :content="stdShowSearch ? '隐藏搜索' : '显示搜索'"
            placement="top"
          >
            <vxe-button
              class="tool-item"
              circle
              icon="vxe-icon-search"
              @click="stdShowSearch = !stdShowSearch"
            />
          </el-tooltip>
          <el-tooltip effect="dark" content="刷新" placement="top">
            <vxe-button
              class="tool-item"
              circle
              icon="vxe-icon-refresh"
              @click="handleStdQuery()"
            />
          </el-tooltip>
          <el-tooltip effect="dark" content="排序配置" placement="top">
            <vxe-button class="tool-item" circle icon="vxe-icon-sort" @click="openStdSortModal" />
          </el-tooltip>
          <el-tooltip effect="dark" content="列配置" placement="top">
            <el-popover title="列配置" :width="220" placement="left" trigger="click">
              <div class="checkbox_overflow">
                <draggable
                  v-model="stdColumnList"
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
                        />
                      </el-col>
                    </el-row>
                  </template>
                </draggable>
              </div>
              <el-row justify="end" style="padding-right: 10px">
                <el-button type="warning" size="small" @click="handleLayoutSet">配置模板</el-button>
                <el-button type="primary" size="small" @click="personalLayout">保存</el-button>
              </el-row>
              <template #reference>
                <vxe-button class="tool-item" circle icon="vxe-icon-custom-column" />
              </template>
            </el-popover>
          </el-tooltip>
        </template>
      </vxe-toolbar>

      <!-- 标准单表格（移除表格内编辑） -->
      <vxe-table
        ref="stdTableRef"
        :data="stdList"
        class="std-table"
        border
        round
        show-overflow
        width="100%"
        size="small"
        align="center"
        :empty-text="stdList.length ? '' : '暂无数据'"
        :column-config="{ resizable: true, isHover: true }"
        :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
        :loading="stdLoading"
        @checkbox-change="handleStdSelection"
        @checkbox-all="handleStdSelection"
      >
        <vxe-column type="checkbox" width="50" align="center" />
        <template v-for="(column, index) of stdColumnList" :key="index">
          <vxe-column
            :field="column.prop"
            :title="column.label"
            :width="column.width"
            :visible="column.visible"
            align="center"
            sortable
          >
            <template #default="{ row }" v-if="column.prop === 'currentNode'">
              {{ formatCurrentNode(row.currentNode) }}
            </template>
          </vxe-column>
        </template>

        <!-- 操作列：修改按钮 + 删除按钮 -->
        <vxe-column title="操作" align="center" width="10%">
          <template #default="{ row }">
            <el-button
              v-if="String(row.status) === '0' || String(row.status) === '2'"
              type="text"
              icon="Edit"
              @click="openStdEditDialog(row)"
            />
            <el-button type="text" plain size="small" @click="openStdAddDialog">+</el-button>
            <el-button
              v-if="String(row.status) === '0'"
              type="text"
              class="del-btn"
              @click="deleteStdRow(row)"
              >-</el-button
            >
          </template>
        </vxe-column>
      </vxe-table>
    </div>

    <!-- 标准单编辑弹窗 -->
    <el-dialog v-model="stdDialogVisible" title="标准单设置" width="700px">
      <el-form ref="stdFormRef" :model="stdForm" :rules="stdRules" label-width="140px">
        <el-form-item label="标准单量目标值" prop="stdOrderQtyTarget">
          <el-input
            v-model.number="stdForm.stdOrderQtyTarget"
            placeholder="请输入"
            :disabled="stdExpireOnly"
            inputmode="numeric"
            @blur="
              () => {
                if (
                  stdForm.stdOrderQtyTarget !== null &&
                  stdForm.stdOrderQtyTarget !== '' &&
                  stdForm.stdOrderQtyTarget !== undefined
                )
                  stdForm.stdOrderQtyTarget = Math.trunc(Number(stdForm.stdOrderQtyTarget))
              }
            "
          />
        </el-form-item>
        <el-form-item label="适用单据类型" prop="applyBillTypeCode">
          <el-select
            v-model="stdForm.applyBillTypeCode"
            multiple
            filterable
            clearable
            placeholder="请选择"
            style="width: 100%"
            :disabled="stdExpireOnly"
            :filter-method="filterDocumenMdata"
            @change="handleStdApplyBillTypeCodeChange"
          >
            <el-option
              v-for="item in filteredDocumenMdataOptions"
              :key="item.documentTypeCode"
              :label="`${item.documentTypeCode}-${item.documentTypeDesc}`"
              :value="item.documentTypeCode"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="审核节点" prop="currentNode">
          <el-select
            v-model="stdForm.currentNode"
            multiple
            placeholder="请选择"
            style="width: 100%"
            :disabled="stdExpireOnly"
          >
            <el-option label="一审" value="1" />
            <el-option label="二审" value="2" />
            <el-option label="退单" value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="生效日期" prop="effectiveDate">
          <el-date-picker
            v-model="stdForm.effectiveDate"
            type="date"
            style="width: 100%"
            :disabled="stdExpireOnly"
          />
        </el-form-item>
        <el-form-item label="失效日期" prop="expireDate">
          <el-date-picker v-model="stdForm.expireDate" type="date" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer" style="display: flex; justify-content: flex-end; gap: 12px">
          <el-button @click="stdDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveStdForm">确定</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- ====================== ✅ 阶段绩效目标设置 ====================== -->
    <div class="module-card">
      <div class="module-head">
        <h2 class="module-title">阶段绩效目标设置</h2>
      </div>

      <!-- ========== 搜索表单（可折叠） ========== -->
      <vxe-form
        :data="targetQueryParams"
        v-show="targetShowSearch"
        title-align="right"
        title-width="120"
        @submit="handleTargetQuery"
        @reset="resetTargetQuery"
      >
        <vxe-form-item title="单据类型" field="documentType" :span="6">
          <vxe-input
            v-model="targetQueryParams.documentType"
            placeholder="请输入"
            clearable
            @keyup.enter="handleTargetQuery"
          />
        </vxe-form-item>
        <vxe-form-item title="状态" field="status" :span="6">
          <vxe-select
            v-model="targetQueryParams.status"
            placeholder="请选择"
            clearable
            @keyup.enter="handleTargetQuery"
          >
            <vxe-option label="未生效" value="0" />
            <vxe-option label="生效中" value="1" />
            <vxe-option label="失效" value="2" />
          </vxe-select>
        </vxe-form-item>
        <vxe-form-item>
          <vxe-button type="submit" status="primary">搜索</vxe-button>
          <vxe-button type="reset">重置</vxe-button>
        </vxe-form-item>
      </vxe-form>

      <!-- ========== 工具栏 ========== -->
      <vxe-toolbar ref="targetToolbarRef">
        <template #buttons>
          <div class="module-actions">
            <div class="btn-group-left">
              <el-button type="primary" size="small" @click="openTargetEditDialog()"
                >+ 增加</el-button
              >
              <el-button type="danger" size="small" @click="batchDeleteTarget">删除</el-button>
              <el-button type="warning" size="small" @click="handleEditTarget">修改</el-button>
              <el-button
                class="ml-10"
                type="danger"
                plain
                size="small"
                @click="openExpireDialog('target')"
                >编辑失效日期</el-button
              >
            </div>
          </div>
        </template>
        <template #tools>
          <el-tooltip effect="dark" content="导入" placement="top">
            <vxe-button
              class="tool-item"
              circle
              icon="vxe-icon-upload"
              @click="handleImportTarget"
            />
          </el-tooltip>
          <el-tooltip effect="dark" content="导出" placement="top">
            <vxe-button
              class="tool-item"
              circle
              icon="vxe-icon-download"
              @click="exportTargetData"
            />
          </el-tooltip>
          <el-tooltip effect="dark" content="刷新" placement="top">
            <vxe-button
              class="tool-item"
              circle
              icon="vxe-icon-refresh"
              @click="handleTargetQuery"
            />
          </el-tooltip>
          <el-tooltip
            effect="dark"
            :content="targetShowSearch ? '隐藏搜索' : '显示搜索'"
            placement="top"
          >
            <vxe-button
              class="tool-item"
              circle
              icon="vxe-icon-search"
              @click="targetShowSearch = !targetShowSearch"
            />
          </el-tooltip>
          <el-tooltip effect="dark" content="排序配置" placement="top">
            <vxe-button
              class="tool-item"
              circle
              icon="vxe-icon-sort"
              @click="openTargetSortModal"
            />
          </el-tooltip>
          <el-tooltip effect="dark" content="列配置" placement="top">
            <el-popover title="列配置" width="220" placement="left" trigger="click">
              <div class="checkbox_overflow">
                <draggable
                  v-model="targetColumnList"
                  item-key="prop"
                  animation="300"
                  dragClass="dragClass"
                  ghostClass="ghostClass"
                  chosenClass="chosenClass"
                >
                  <template #item="{ element }">
                    <el-row align="middle">
                      <el-col :span="4" style="cursor: move"><Rank /></el-col>
                      <el-col :span="20">
                        <vxe-checkbox v-model="element.visible" :content="element.label" />
                      </el-col>
                    </el-row>
                  </template>
                </draggable>
              </div>
              <el-row justify="end" style="padding-right: 10px">
                <el-button size="small" type="warning" @click="handleTargetLayoutSet"
                  >配置模板</el-button
                >
                <el-button size="small" type="primary" @click="saveTargetPersonalLayout"
                  >保存</el-button
                >
              </el-row>
              <template #reference>
                <vxe-button class="tool-item" circle icon="vxe-icon-custom-column" />
              </template>
            </el-popover>
          </el-tooltip>
        </template>
      </vxe-toolbar>

      <vxe-table
        ref="targetTableRef"
        :data="targetList"
        border
        class="target-table"
        width="100%"
        align="center"
        :column-config="{ resizable: true, isHover: true }"
        :sort-config="{ multiple: true }"
        :loading="targetLoading"
        @checkbox-change="handleTargetSelection"
        @checkbox-all="handleTargetSelection"
      >
        <vxe-column type="checkbox" width="50" align="center" />
        <template v-for="(col, i) of targetColumnList" :key="i">
          <vxe-column :field="col.prop" :title="col.label" :visible="col.visible" sortable>
            <template #default="{ row }" v-if="col.prop === 'documentType'">
              {{ formatDocumentTypeLabel(row) }}
            </template>
            <template #default="{ row }" v-if="col.prop === 'currentNode'">
              {{ formatCurrentNode(row.currentNode) }}
            </template>
          </vxe-column>
        </template>
      </vxe-table>

      <div class="pagination-box">
        <el-pagination
          v-model:current-page="targetPage.pageNum"
          v-model:page-size="targetPage.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="targetPage.total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="handleTargetPageSizeChange"
          @current-change="getTargetList"
        />
      </div>
    </div>

    <div class="bottom-btn-group">
      <vxe-button status="primary" @click="handleSubmit">提交</vxe-button>
    </div>
    <!-- 绩效目标弹窗 -->
    <el-dialog v-model="targetDialogVisible" title="阶段绩效目标设置" width="700px">
      <el-form :model="targetForm" label-width="140px">
        <el-form-item label="单据类型">
          <el-select
            v-model="targetForm.documentTypeCode"
            filterable
            clearable
            placeholder="请选择"
            :filter-method="filterDocumenMdata"
            style="width: 100%"
            @change="handleTargetDocumentTypeChange"
          >
            <el-option
              v-for="item in filteredDocumenMdataOptions"
              :key="item.documentTypeCode"
              :label="`${item.documentTypeCode}-${item.documentTypeDesc}`"
              :value="item.documentTypeCode"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="审核节点">
          <el-select
            v-model="targetForm.currentNode"
            multiple
            placeholder="请选择"
            style="width: 100%"
          >
            <el-option label="一审" value="1" />
            <el-option label="二审" value="2" />
            <el-option label="退单" value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="标准单系数">
          <el-input v-model="targetForm.stdSglCoef" />
        </el-form-item>
        <el-form-item label="开权限月数">
          <el-input v-model="targetForm.permOpenMonths" />
        </el-form-item>
        <el-form-item label="错误率目标">
          <el-input v-model="targetForm.errRateTarget" />
        </el-form-item>
        <el-form-item label="日处理量目标">
          <el-input v-model.number="targetForm.dailyProcessingTarget" />
        </el-form-item>
        <!-- 绩效考核处理量折算系数：系统自动计算，不在弹窗展示 -->
        <el-form-item label="生效日期">
          <el-date-picker v-model="targetForm.effectiveDate" type="date" style="width: 100%" />
        </el-form-item>
        <el-form-item label="失效日期">
          <el-date-picker v-model="targetForm.expireDate" type="date" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer" style="display: flex; justify-content: flex-end; gap: 12px">
          <el-button @click="targetDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveTargetForm">确定</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="expireDialogVisible" title="编辑失效日期" width="500px">
      <el-form :model="expireForm" label-width="120px">
        <el-form-item label="失效日期">
          <el-date-picker v-model="expireForm.expireDate" type="date" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="expireDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveExpireDate">确定</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 绩效目标导入弹窗 -->
    <el-dialog v-model="upload.open" :title="upload.title" width="600px" append-to-body>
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
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip text-center">
            <span>仅允许导入xls、xlsx格式文件。</span>
            <el-link
              type="primary"
              :underline="false"
              style="font-size: 12px; vertical-align: baseline"
              @click="importTemplate"
              >下载模板</el-link
            >
          </div>
        </template>
      </el-upload>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitFileForm">确 定</el-button>
          <el-button @click="upload.open = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 页面模板配置 -->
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

    <!-- 标准单 - 排序弹窗 -->
    <vxe-modal
      v-model="showStdSortModal"
      title="标准单 - 排序配置"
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
              v-model="stdColumnSortList"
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
              v-model="stdSelectColumnSortList"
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
        ><vxe-button status="primary" @click="setStdSort" class="mt10">设置排序</vxe-button></el-row
      >
    </vxe-modal>

    <!-- 绩效目标 - 排序弹窗 -->
    <vxe-modal
      v-model="showTargetSortModal"
      title="绩效目标 - 排序配置"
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
              v-model="targetColumnSortList"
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
              v-model="targetSelectColumnSortList"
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
        ><vxe-button status="primary" @click="setTargetSort" class="mt10"
          >设置排序</vxe-button
        ></el-row
      >
    </vxe-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, getCurrentInstance, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Rank, Sort, Edit, UploadFilled, Download } from '@element-plus/icons-vue'
import {
  listPerformanceStd,
  addPerformanceStd,
  updatePerformanceStd,
  delPerformanceStd,
  submitPerformanceData
} from '@/api/work/PerformanceStd'
import {
  listPerformanceTarget,
  addPerformanceTarget,
  updatePerformanceTarget,
  delPerformanceTarget
} from '@/api/work/performanceTarget'
import { listAllWorkDocumenMdata } from '@/api/work/WorkDocumenMdata'
import draggable from 'vuedraggable'
import { getlayout, saveLayoutDept, saveLayoutPersonal } from '@/api/system/layout'
import { listDept } from '@/api/system/dept'
import VXETable from 'vxe-table'
import { getToken } from '@/utils/auth'

const { proxy } = getCurrentInstance()

// ========== 标准单模块变量 ==========
const stdList = ref([])
const stdShowSearch = ref(false)
const stdToolbarRef = ref()
const stdTableRef = ref()
const selectedStdList = ref([])
const stdLoading = ref(false)
const canEditStdExpire = computed(() => {
  if (!selectedStdList.value.length) return false
  return selectedStdList.value.every((x) => ['0', '1'].includes(String(x?.status)))
})
const stdPage = reactive({ pageNum: 1, pageSize: 9999, total: 0 })

// 标准单弹窗
const stdDialogVisible = ref(false)
const stdFormRef = ref()
const editingStdId = ref(null)
const stdExpireOnly = ref(false)
const stdForm = reactive({
  id: null,
  stdOrderQtyTarget: null,
  applyBillType: [],
  applyBillTypeCode: [],
  currentNode: [],
  effectiveDate: '',
  expireDate: ''
})
const stdRules = reactive({
  stdOrderQtyTarget: [
    { required: true, message: '请输入标准单量目标值', trigger: 'blur' },
    { type: 'number', message: '标准单量目标值必须为数字', trigger: 'blur' },
    {
      validator: (_, value, callback) => {
        if (value === null || value === undefined || value === '') return callback()
        if (!Number.isInteger(value) || value <= 0)
          return callback(new Error('标准单量目标值必须为正整数'))
        callback()
      },
      trigger: ['blur', 'change']
    }
  ],
  applyBillTypeCode: [
    { required: true, type: 'array', message: '请选择适用单据类型', trigger: 'change' }
  ],
  currentNode: [{ required: true, type: 'array', message: '请选择审核节点', trigger: 'change' }],
  effectiveDate: [{ required: true, message: '请选择生效日期', trigger: 'change' }],
  expireDate: [{ required: true, message: '请选择失效日期', trigger: 'change' }]
})
const targetLoading = ref(false)

// 搜索参数
const stdQueryParams = reactive({
  stdOrderQtyTarget: null,
  applyBillType: null,
  currentNode: null,
  effectiveDate: null,
  expireDate: null,
  updateTime: null,
  status: '1'
})

// 列配置
const stdColumnList = ref([
  { label: '标准单量目标值', prop: 'stdOrderQtyTarget', width: '10%', visible: true },
  { label: '适用单据类型', prop: 'applyBillType', width: '40%', visible: true },
  { label: '审核节点', prop: 'currentNode', width: '10%', visible: true },
  { label: '最近更新日期', prop: 'updateTime', width: '10%', visible: true },
  { label: '生效日期', prop: 'effectiveDate', width: '10%', visible: true },
  { label: '失效日期', prop: 'expireDate', width: '10%', visible: true }
])

// 标准单排序
const showStdSortModal = ref(false)
const stdColumnSortList = ref([])
const stdSelectColumnSortList = ref([])
const groupA = ref({ name: 'sortGroup', pull: true, put: true })
const groupB = ref({ name: 'sortGroup', pull: true, put: true })

// ========== 绩效目标变量 ==========
const targetShowSearch = ref(false)
const targetToolbarRef = ref()
const targetTableRef = ref()

const targetQueryParams = reactive({
  documentType: null,
  currentNode: null,
  stdSglCoef: null,
  permOpenMonths: null,
  errRateTarget: null,
  kpiProcConvCoef: null,
  effectiveDate: null,
  expireDate: null,
  updateTime: null,
  status: '1',
  pageNum: 1,
  pageSize: 10
})

const targetColumnList = ref([
  { label: '单据类型', prop: 'documentType', width: 140, visible: true },
  { label: '审核节点', prop: 'currentNode', width: 120, visible: true },
  { label: '标准单系数', prop: 'stdSglCoef', width: 120, visible: true },
  { label: '开权限月数', prop: 'permOpenMonths', width: 120, visible: true },
  { label: '错误率目标', prop: 'errRateTarget', width: 120, visible: true },
  { label: '日处理量目标', prop: 'dailyProcessingTarget', width: 130, visible: true },
  { label: '绩效考核处理量折算系数', prop: 'kpiProcConvCoef', width: 130, visible: true },
  { label: '生效日期', prop: 'effectiveDate', width: 120, visible: true },
  { label: '失效日期', prop: 'expireDate', width: 120, visible: true },
  { label: '最近更新日期', prop: 'updateTime', width: 120, visible: true }
])

// 绩效目标排序
const showTargetSortModal = ref(false)
const targetColumnSortList = ref([])
const targetSelectColumnSortList = ref([])

const targetList = ref([])
const selectedTargets = ref([])
const targetDialogVisible = ref(false)
const editingTargetId = ref(null)
const targetForm = reactive({
  id: null,
  documentType: '',
  documentTypeCode: '',
  currentNode: [],
  stdSglCoef: '',
  permOpenMonths: '',
  errRateTarget: '',
  dailyProcessingTarget: 0,
  kpiProcConvCoef: 0,
  effectiveDate: '',
  expireDate: ''
})
const targetPage = reactive({ pageNum: 1, pageSize: 10, total: 0 })

// 失效日期弹窗
const expireDialogVisible = ref(false)
const expireForm = reactive({ expireDate: '' })
const expireTargetType = ref('')

// 单据类型主数据下拉（编码-名称 + 可搜索）
const documenMdataOptions = ref([])
const documenMdataKeyword = ref('')
const filteredDocumenMdataOptions = computed(() => {
  const kw = (documenMdataKeyword.value || '').trim().toLowerCase()
  if (!kw) return documenMdataOptions.value
  return documenMdataOptions.value.filter((x) => {
    const code = String(x?.documentTypeCode ?? '').toLowerCase()
    const desc = String(x?.documentTypeDesc ?? '').toLowerCase()
    return code.includes(kw) || desc.includes(kw) || `${code}-${desc}`.includes(kw)
  })
})

// 导入参数
const upload = reactive({
  open: false,
  title: '',
  isUploading: false,
  updateSupport: 0,
  headers: { Authorization: `Bearer ${getToken()}` },
  url: `${import.meta.env.VITE_APP_BASE_API}/work/performanceTarget/importData`
})

// 导入
const handleImportTarget = () => {
  upload.title = '绩效目标导入'
  upload.open = true
}

const importTemplate = () => {
  proxy.download('/work/performanceTarget/importTemplate', {}, `阶段绩效目标设置导入模板.xlsx`)
}

const handleFileUploadProgress = () => {
  upload.isUploading = true
}

const handleFileSuccess = (response, file) => {
  upload.open = false
  upload.isUploading = false
  proxy.$refs.uploadRef.handleRemove(file)
  proxy.$alert(
    `<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>${response.msg}</div>`,
    '导入结果',
    { dangerouslyUseHTMLString: true }
  )
  getTargetList()
}

const submitFileForm = () => {
  proxy.$refs.uploadRef.submit()
}

const exportTargetData = () => {
  proxy.download('/work/performanceTarget/export', targetQueryParams, '阶段绩效目标设置.xlsx')
}

const uploadRef = ref(null)

// 布局配置
const showLayoutSet = ref(false)
const deptOptions = ref([])
const layout = reactive({ layoutDeptId: null })

const currentNodeMap = {
  1: '一审',
  2: '二审',
  3: '退单'
}

const formatCurrentNode = (value) => {
  if (!value) return ''
  const arr = Array.isArray(value) ? value : value.split(';')
  return arr.map((item) => currentNodeMap[item] || item).join('；')
}

const formatDateWithTime = (date, type) => {
  if (!date) return ''
  if (typeof date === 'string' && date.includes(':')) return date

  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')

  if (type === 'start') {
    return `${year}-${month}-${day} 00:00:00`
  }
  return `${year}-${month}-${day} 23:59:59`
}

// ====== 阶段绩效目标：折算系数自动计算（保留2位小数） ======
const parseDateSafe = (val) => {
  if (!val) return null
  if (val instanceof Date) return Number.isNaN(val.getTime()) ? null : val
  if (typeof val === 'number') {
    const d = new Date(val)
    return Number.isNaN(d.getTime()) ? null : d
  }
  const raw = String(val).trim()
  // 兼容后端常见格式：yyyy-MM-dd HH:mm:ss / yyyy-MM-dd
  // Date('2026-04-16 00:00:00') 在部分浏览器会 Invalid Date，因此转 ISO：2026-04-16T00:00:00
  const normalized = raw.includes(' ') ? raw.replace(' ', 'T') : raw
  const d = new Date(normalized)
  return Number.isNaN(d.getTime()) ? null : d
}

const splitToArr = (raw) => {
  if (!raw) return []
  if (Array.isArray(raw)) return raw.map(String)
  return String(raw)
    .replaceAll('；', ';')
    .split(';')
    .map((s) => s.trim())
    .filter(Boolean)
}

const findStdForTarget = () => {
  const docCode = targetForm.documentTypeCode
  const nodes = splitToArr(targetForm.currentNode)
  const targetNodes = nodes.map(String)
  const now = new Date()

  const matchedList = (stdList.value || []).filter((s) => {
    if (String(s?.isDeleted ?? s?.isDeleted) === '1') return false
    // 主数据要求：status=1 且当前时间在生效区间内
    if (String(s?.status) !== '1') return false
    const stdEff = parseDateSafe(s?.effectiveDate)
    const stdExp = parseDateSafe(s?.expireDate)
    if (!stdEff || !stdExp) return false
    if (stdEff.getTime() > now.getTime() || stdExp.getTime() < now.getTime()) return false

    // 单据类型匹配：仅使用 code（不使用名称）
    if (!docCode) return false
    const stdCodes = splitToArr(s?.applyBillTypeCode || s?.apply_bill_type_code)
    const docOk = stdCodes.includes(String(docCode))
    if (!docOk) return false

    // 审核节点匹配：主数据需命中子项审核节点中的任意一条
    const stdNodes = splitToArr(s?.currentNode)
    if (!targetNodes.length) return false
    return targetNodes.some((node) => stdNodes.includes(node))
  })

  if (matchedList.length === 0) {
    return null
  }

  if (matchedList.length > 1) {
    ElMessage.error('存在审核节点主数据不一致,请确认后重试')
    throw new Error('存在审核节点主数据不一致,请确认后重试')
  }

  return matchedList[0]
}

const calcTargetKpiCoef = () => {
  const std = findStdForTarget()
  const stdQty = Number(std?.stdOrderQtyTarget)
  const daily = Number(targetForm.dailyProcessingTarget)

  console.log('计算的数据', std, stdQty, daily)
  if (!std || !Number.isFinite(stdQty) || stdQty <= 0 || !Number.isFinite(daily) || daily <= 0) {
    targetForm.kpiProcConvCoef = null
    return
  }
  targetForm.kpiProcConvCoef = Number((stdQty / daily).toFixed(2))
}

watch(
  () => [
    targetDialogVisible.value,
    targetForm.documentTypeCode,
    targetForm.documentType,
    JSON.stringify(targetForm.currentNode || []),
    targetForm.effectiveDate,
    targetForm.expireDate,
    targetForm.dailyProcessingTarget,
    // stdList 变化也会触发重新计算
    stdList.value.length
  ],
  () => {
    if (!targetDialogVisible.value) return
    calcTargetKpiCoef()
  }
)

const handleStdSelection = ({ records }) => {
  selectedStdList.value = records
}

// ========== 标准单模块方法 ==========
const getStdList = async (queryParams = {}) => {
  stdLoading.value = true
  try {
    const res = await listPerformanceStd({
      ...queryParams,
      pageNum: stdPage.pageNum,
      pageSize: stdPage.pageSize
    })
    const data = res.rows || []

    const processedData = data.map((item) => ({
      ...item,
      // 统一用 splitToArr，兼容中文分号/数组/空值
      applyBillTypeCode: splitToArr(item.applyBillTypeCode || item.apply_bill_type_code),
      applyBillType: splitToArr(item.applyBillType),
      currentNode: splitToArr(item.currentNode)
    }))

    stdList.value = processedData.length
      ? processedData
      : [
          {
            id: null,
            status: '0',
            stdOrderQtyTarget: null,
            applyBillType: [],
            applyBillTypeCode: [],
            currentNode: [],
            effectiveDate: '',
            expireDate: ''
          }
        ]
  } finally {
    stdLoading.value = false
  }
}

// 新增/编辑弹窗
const openStdAddDialog = () => {
  editingStdId.value = null
  stdExpireOnly.value = false
  Object.assign(stdForm, {
    id: null,
    stdOrderQtyTarget: null,
    applyBillType: [],
    applyBillTypeCode: [],
    currentNode: [],
    effectiveDate: '',
    expireDate: '2099-12-31'
  })
  stdDialogVisible.value = true
  nextTick(() => stdFormRef.value?.clearValidate?.())
}

const openStdEditDialog = (row) => {
  editingStdId.value = row.id
  stdExpireOnly.value = String(row.status) === '2'
  Object.assign(stdForm, row)
  stdDialogVisible.value = true
  nextTick(() => stdFormRef.value?.clearValidate?.())

  // 兼容历史数据：如果只有名称没有 code，尝试按名称反查 code
  if (
    (!stdForm.applyBillTypeCode || stdForm.applyBillTypeCode.length === 0) &&
    Array.isArray(stdForm.applyBillType) &&
    stdForm.applyBillType.length
  ) {
    const codes = stdForm.applyBillType
      .map(
        (desc) =>
          documenMdataOptions.value.find((x) => x?.documentTypeDesc === desc)?.documentTypeCode
      )
      .filter(Boolean)
    stdForm.applyBillTypeCode = codes
  }

  // 确保 name/code 同步（用于兼容后端旧字段）
  handleStdApplyBillTypeCodeChange(stdForm.applyBillTypeCode)
}

const saveStdForm = async () => {
  const valid = await stdFormRef.value?.validate?.().catch(() => false)
  if (!valid) return

  const submitData = { ...stdForm }

  // 以 code 写入新字段（后端字段：apply_bill_type_code）
  if (Array.isArray(submitData.applyBillTypeCode)) {
    submitData.applyBillTypeCode = submitData.applyBillTypeCode.join(';')
  }
  // 同时保留名称字段，兼容旧逻辑/列表展示
  if (Array.isArray(submitData.applyBillType)) {
    submitData.applyBillType = submitData.applyBillType.join(';')
  }

  if (submitData.currentNode && Array.isArray(submitData.currentNode)) {
    submitData.currentNode = submitData.currentNode.join(';')
  }

  if (submitData.effectiveDate) {
    submitData.effectiveDate = formatDateWithTime(submitData.effectiveDate, 'start')
  }

  if (submitData.expireDate) {
    submitData.expireDate = formatDateWithTime(submitData.expireDate, 'end')
  }

  if (editingStdId.value) {
    await updatePerformanceStd(submitData)
    ElMessage.success('修改成功')
  } else {
    await addPerformanceStd(submitData)
    ElMessage.success('新增成功')
  }
  stdDialogVisible.value = false
  await getStdList()
}

// 删除单条标准单
const deleteStdRow = async (row) => {
  // 有ID才走后端删除
  if (row.id) {
    await delPerformanceStd(row.id)
  }
  // 本地删除
  stdList.value = stdList.value.filter((item) => item !== row)
  ElMessage.success('删除成功')
  // 删完如果空了，再加一行空的保持体验
  if (stdList.value.length === 0) {
    stdList.value.push({
      id: null,
      status: '0',
      stdOrderQtyTarget: null,
      applyBillType: [],
      applyBillTypeCode: [],
      currentNode: [],
      effectiveDate: '',
      expireDate: ''
    })
  }
}

const handleStdQuery = () => {
  getStdList({
    applyBillType: stdQueryParams.applyBillType,
    status: stdQueryParams.status
  })
}
const resetStdQuery = () => {
  Object.keys(stdQueryParams).forEach((key) => (stdQueryParams[key] = null))
  stdQueryParams.status = '1'
  handleStdQuery()
}

const handleSubmit = async () => {
  try {
    const stdSelectedData = selectedStdList.value || []
    const targetSelectedData = selectedTargets.value || []

    if (stdSelectedData.length === 0 && targetSelectedData.length === 0) {
      ElMessage.warning('请至少选择一个标准单或绩效目标')
      return
    }

    const invalidStdItems = stdSelectedData.filter((item) => item.status !== '0')
    const invalidTargetItems = targetSelectedData.filter((item) => item.status !== '0')

    if (invalidStdItems.length > 0 || invalidTargetItems.length > 0) {
      let message = '只能提交状态为"未生效"的数据'
      const details = []

      if (invalidStdItems.length > 0) {
        details.push(`标准单中有${invalidStdItems.length}条不符合条件`)
      }
      if (invalidTargetItems.length > 0) {
        details.push(`绩效目标中有${invalidTargetItems.length}条不符合条件`)
      }

      if (details.length > 0) {
        message += `（${details.join('，')}）`
      }

      ElMessage.warning(message)
      return
    }

    const processData = (data) => {
      return data.map((item) => {
        const processed = { ...item }

        if (Array.isArray(processed.applyBillType)) {
          processed.applyBillType = processed.applyBillType.join(';')
        }
        if (Array.isArray(processed.applyBillTypeCode)) {
          processed.applyBillTypeCode = processed.applyBillTypeCode.join(';')
        }

        if (processed.currentNode && Array.isArray(processed.currentNode)) {
          processed.currentNode = processed.currentNode.join(';')
        }

        if (processed.effectiveDate) {
          processed.effectiveDate = formatDateWithTime(processed.effectiveDate, 'start')
        }

        if (processed.expireDate) {
          processed.expireDate = formatDateWithTime(processed.expireDate, 'end')
        }

        return processed
      })
    }

    const submitData = {
      stdList: processData(stdSelectedData),
      targetList: processData(targetSelectedData)
    }

    await submitPerformanceData(submitData)

    let message = '提交成功'
    if (stdSelectedData.length > 0) {
      message += `（标准单：${stdSelectedData.length}条`
      if (targetSelectedData.length > 0) {
        message += `，绩效目标：${targetSelectedData.length}条）`
      } else {
        message += '）'
      }
    } else if (targetSelectedData.length > 0) {
      message += `（绩效目标：${targetSelectedData.length}条）`
    }

    ElMessage.success(message)

    selectedStdList.value = []
    selectedTargets.value = []

    await getStdList()
    await getTargetList()
  } catch (error) {
    console.error('提交失败:', error)
    ElMessage.error(`提交失败：${error.message || '未知错误'}`)
  }
}

// 列拖拽
const getEend = () => {}

// 标准单排序
const openStdSortModal = () => {
  initStdColumnSort()
  showStdSortModal.value = true
}
const initStdColumnSort = () => {
  stdColumnSortList.value = []
  stdColumnList.value.forEach((item) => {
    if (item.visible === true) {
      stdColumnSortList.value.push({ column: item, sort: true })
    }
  })
}
const setStdSort = () => {
  const $table = stdTableRef.value
  const sortList = []
  $table.clearSort()
  stdSelectColumnSortList.value.forEach((item) => {
    sortList.push({ field: item.column.prop, order: item.sort ? 'asc' : 'desc' })
  })
  $table.sort(sortList)
  showStdSortModal.value = false
}

// 绩效目标排序
const openTargetSortModal = () => {
  initTargetColumnSort()
  showTargetSortModal.value = true
}
const initTargetColumnSort = () => {
  targetColumnSortList.value = []
  targetColumnList.value.forEach((item) => {
    if (item.visible === true) {
      targetColumnSortList.value.push({ column: item, sort: true })
    }
  })
}
const setTargetSort = () => {
  const $table = targetTableRef.value
  const sortList = []
  $table.clearSort()
  targetSelectColumnSortList.value.forEach((item) => {
    sortList.push({ field: item.column.prop, order: item.sort ? 'asc' : 'desc' })
  })
  $table.sort(sortList)
  showTargetSortModal.value = false
}

// 布局方法
const initLayout = () => {
  getlayout('work_PerformanceStd').then((res) => {
    if (res.msg) {
      const list = JSON.parse(res.msg)
      stdColumnList.value = list
    }
  })
  getlayout('work_performanceTarget').then((res) => {
    if (res.msg) {
      const list = JSON.parse(res.msg)
      targetColumnList.value = list
    }
  })
}

const personalLayout = () => {
  saveLayoutPersonal(JSON.stringify(stdColumnList.value), 'work_PerformanceStd').then(() => {
    VXETable.modal.message({ content: '保存成功', status: 'success' })
  })
}

const handleLayoutSet = () => {
  showLayoutSet.value = true
  listDept().then((res) => {
    deptOptions.value = proxy.handleTree(res.data, 'deptId')
  })
}

const departmentLayout = () => {
  saveLayoutDept(
    JSON.stringify(stdColumnList.value),
    'work_PerformanceStd',
    layout.layoutDeptId
  ).then(() => {
    VXETable.modal.message({ content: '部门布局保存成功', status: 'success' })
  })
}

// 绩效目标方法
const handleTargetQuery = () => {
  targetPage.pageNum = 1
  getTargetList()
}

const resetTargetQuery = () => {
  Object.keys(targetQueryParams).forEach((key) => (targetQueryParams[key] = null))
  targetQueryParams.status = '1'
  targetQueryParams.pageNum = 1
  targetQueryParams.pageSize = 10
  handleTargetQuery()
}

const saveTargetPersonalLayout = () => {
  saveLayoutPersonal(JSON.stringify(targetColumnList.value), 'work_PerformanceTarget').then(() => {
    ElMessage.success('个人布局保存成功')
  })
}

const handleTargetLayoutSet = () => {
  showLayoutSet.value = true
  listDept().then((res) => {
    deptOptions.value = proxy.handleTree(res.data, 'deptId')
  })
}

const handleTargetPageSizeChange = () => {
  targetPage.pageNum = 1
  getTargetList()
}

const getTargetList = async () => {
  targetLoading.value = true
  try {
    const res = await listPerformanceTarget({
      ...targetQueryParams,
      pageNum: targetPage.pageNum,
      pageSize: targetPage.pageSize
    })

    const processedData = (res.rows || []).map((item) => ({
      ...item,
      currentNode: item.currentNode ? item.currentNode.split(';') : []
    }))

    targetList.value = processedData
    targetPage.total = res.total || 0
  } finally {
    targetLoading.value = false
  }
}

const handleTargetSelection = ({ records }) => {
  selectedTargets.value = records
}

const handleEditTarget = () => {
  if (!selectedTargets.value.length) {
    return ElMessage.warning('请选择要修改的数据')
  }
  if (selectedTargets.value.length > 1) {
    return ElMessage.warning('一次只能修改一条数据')
  }
  openTargetEditDialog(selectedTargets.value[0])
}

const openTargetEditDialog = (row) => {
  editingTargetId.value = row?.id || null
  if (row) {
    Object.assign(targetForm, {
      id: row.id,
      documentType: row.documentType,
      documentTypeCode: row.documentTypeCode,
      currentNode: Array.isArray(row.currentNode)
        ? row.currentNode
        : row.currentNode
          ? row.currentNode.split(';')
          : [],
      stdSglCoef: row.stdSglCoef,
      permOpenMonths: row.permOpenMonths,
      errRateTarget: row.errRateTarget,
      dailyProcessingTarget: row.dailyProcessingTarget,
      kpiProcConvCoef: row.kpiProcConvCoef,
      effectiveDate: row.effectiveDate,
      expireDate: row.expireDate
    })
  } else {
    Object.assign(targetForm, {
      id: null,
      documentType: '',
      documentTypeCode: '',
      currentNode: [],
      stdSglCoef: '',
      permOpenMonths: '',
      errRateTarget: '',
      dailyProcessingTarget: 0,
      kpiProcConvCoef: 0,
      effectiveDate: '',
      expireDate: '2099-12-31'
    })
  }
  targetDialogVisible.value = true

  // 兼容历史数据：如果只有描述没有 code，尝试按描述反查 code
  if (!targetForm.documentTypeCode && targetForm.documentType) {
    const matched = documenMdataOptions.value.find(
      (x) => x?.documentTypeDesc === targetForm.documentType
    )
    if (matched?.documentTypeCode) {
      targetForm.documentTypeCode = matched.documentTypeCode
    }
  }

  // 确保 code/desc 同步
  handleTargetDocumentTypeChange(targetForm.documentTypeCode)

  // 自动计算折算系数
  nextTick(() => calcTargetKpiCoef())
}

const handleTargetDocumentTypeChange = (code) => {
  if (!code) {
    targetForm.documentType = ''
    return
  }
  const matched = documenMdataOptions.value.find((x) => x?.documentTypeCode === code)
  targetForm.documentType = matched?.documentTypeDesc || targetForm.documentType
}

const filterDocumenMdata = (kw) => {
  documenMdataKeyword.value = kw
}

const formatDocumentTypeLabel = (row) => {
  const code = row?.documentTypeCode
  const desc = row?.documentType
  if (code) {
    const matched = documenMdataOptions.value.find((x) => x?.documentTypeCode === code)
    const name = matched?.documentTypeDesc || desc || ''
    return name ? `${code}-${name}` : String(code)
  }
  if (desc) {
    const matched = documenMdataOptions.value.find((x) => x?.documentTypeDesc === desc)
    if (matched?.documentTypeCode) return `${matched.documentTypeCode}-${desc}`
    return String(desc)
  }
  return ''
}

const handleStdApplyBillTypeCodeChange = (codes) => {
  const list = Array.isArray(codes) ? codes : []
  stdForm.applyBillType = list
    .map(
      (code) =>
        documenMdataOptions.value.find((x) => x?.documentTypeCode === code)?.documentTypeDesc
    )
    .filter(Boolean)
}

const formatStdApplyBillTypeLabel = (row) => {
  const codes = row?.applyBillTypeCode
  const arr = Array.isArray(codes) ? codes : codes ? String(codes).split(';').filter(Boolean) : []
  if (arr.length) {
    return arr
      .map((code) => {
        const matched = documenMdataOptions.value.find((x) => x?.documentTypeCode === code)
        const name = matched?.documentTypeDesc
        return name ? `${code}-${name}` : String(code)
      })
      .join('；')
  }
  const descList = row?.applyBillType
  const descArr = Array.isArray(descList)
    ? descList
    : descList
      ? String(descList).split(';').filter(Boolean)
      : []
  return descArr.join('；')
}

const saveTargetForm = async () => {
  try {
    // 提交前确保 code/desc 同步 + 自动计算折算系数
    handleTargetDocumentTypeChange(targetForm.documentTypeCode)
    calcTargetKpiCoef()

    const submitData = {
      id: targetForm.id,
      documentType: targetForm.documentType,
      documentTypeCode: targetForm.documentTypeCode,
      currentNode: Array.isArray(targetForm.currentNode)
        ? targetForm.currentNode.join(';')
        : targetForm.currentNode,
      stdSglCoef: targetForm.stdSglCoef,
      permOpenMonths: targetForm.permOpenMonths,
      errRateTarget: targetForm.errRateTarget,
      dailyProcessingTarget: targetForm.dailyProcessingTarget,
      kpiProcConvCoef: targetForm.kpiProcConvCoef,
      effectiveDate: targetForm.effectiveDate
        ? formatDateWithTime(targetForm.effectiveDate, 'start')
        : '',
      expireDate: targetForm.expireDate ? formatDateWithTime(targetForm.expireDate, 'end') : ''
    }

    if (editingTargetId.value) {
      await updatePerformanceTarget(submitData)
      ElMessage.success('修改成功')
    } else {
      await addPerformanceTarget(submitData)
      ElMessage.success('新增成功')
    }

    targetDialogVisible.value = false
    await getTargetList()
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  }
}

const batchDeleteTarget = async () => {
  if (!selectedTargets.value.length) return ElMessage.warning('请选择要删除的数据')

  try {
    const deletePromises = selectedTargets.value.map((row) => delPerformanceTarget(row.id))
    await Promise.all(deletePromises)
    ElMessage.success(`成功删除${selectedTargets.value.length}条数据`)
    selectedTargets.value = []
    await getTargetList()
  } catch (error) {
    console.error('删除失败:', error)
    ElMessage.error('删除失败')
  }
}

const openExpireDialog = (targetType = 'std') => {
  if (targetType === 'std' && !selectedStdList.value.length) {
    return ElMessage.warning('请先选择要编辑的标准单')
  }
  if (targetType === 'std' && !canEditStdExpire.value) {
    return ElMessage.warning('仅支持对“未生效/生效中”的标准单编辑失效日期')
  }
  if (targetType === 'target' && !selectedTargets.value.length) {
    return ElMessage.warning('请先选择要编辑的绩效目标')
  }
  expireTargetType.value = targetType
  expireForm.expireDate = '2099-12-31'
  expireDialogVisible.value = true
}

// 失效日期
const saveExpireDate = async () => {
  if (!expireForm.expireDate) {
    return ElMessage.warning('请选择失效日期')
  }

  const formattedDate = formatDateWithTime(expireForm.expireDate, 'end')

  try {
    let successCount = 0
    let failCount = 0

    if (expireTargetType.value === 'std') {
      for (const row of selectedStdList.value) {
        try {
          await updatePerformanceStd({
            id: row.id,
            stdOrderQtyTarget: row.stdOrderQtyTarget,
            applyBillType: Array.isArray(row.applyBillType)
              ? row.applyBillType.join(';')
              : row.applyBillType,
            currentNode: Array.isArray(row.currentNode)
              ? row.currentNode.join(';')
              : row.currentNode,
            effectiveDate: row.effectiveDate,
            expireDate: formattedDate
          })
          successCount++
        } catch (err) {
          console.error(`更新标准单ID ${row.id} 失败:`, err)
          failCount++
        }
      }

      if (failCount === 0) {
        ElMessage.success(`成功更新${successCount}条标准单的失效日期`)
      } else {
        ElMessage.warning(`成功更新${successCount}条，失败${failCount}条`)
      }
    } else if (expireTargetType.value === 'target') {
      for (const row of selectedTargets.value) {
        try {
          await updatePerformanceTarget({
            id: row.id,
            documentType: row.documentType,
            currentNode: Array.isArray(row.currentNode)
              ? row.currentNode.join(';')
              : row.currentNode,
            stdSglCoef: row.stdSglCoef,
            permOpenMonths: row.permOpenMonths,
            errRateTarget: row.errRateTarget,
            dailyProcessingTarget: row.dailyProcessingTarget,
            kpiProcConvCoef: row.kpiProcConvCoef,
            effectiveDate: row.effectiveDate,
            expireDate: formattedDate
          })
          successCount++
        } catch (err) {
          console.error(`更新绩效目标ID ${row.id} 失败:`, err)
          failCount++
        }
      }

      if (failCount === 0) {
        ElMessage.success(`成功更新${successCount}条绩效目标的失效日期`)
      } else {
        ElMessage.warning(`成功更新${successCount}条，失败${failCount}条`)
      }
    }

    expireDialogVisible.value = false
    selectedStdList.value = []
    selectedTargets.value = []
    await getStdList()
    await getTargetList()
  } catch (error) {
    console.error('更新失效日期失败:', error)
    ElMessage.error(`更新失效日期失败: ${error.message || '未知错误'}`)
  }
}

onMounted(() => {
  initLayout()
  handleStdQuery()
  handleTargetQuery()
  // 获取单据类型主数据（过滤 is_deleted=0）
  listAllWorkDocumenMdata()
    .then((res) => {
      const rows = res?.rows || res?.data || []
      documenMdataOptions.value = (rows || []).filter(
        (x) => String(x?.isDeleted ?? x?.isDeleted) === '0'
      )
    })
    .catch(() => {
      documenMdataOptions.value = []
    })
  nextTick(() => {
    stdTableRef.value?.connect(stdToolbarRef.value)
    targetTableRef.value?.connect(targetToolbarRef.value)
  })
})
</script>

<style scoped lang="scss">
.performance-target-container {
  padding: 20px;
  background: #f5f7fa;
}

.module-card {
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  margin-bottom: 20px;

  .module-head {
    padding: 12px 16px 0;
    .module-title {
      font-size: 16px;
      font-weight: 600;
      color: #1d2129;
      margin: 0;
    }
  }

  .module-actions {
    padding: 8px 16px;
    display: flex;
    justify: space-between;
    align: center;
    margin-top: 0;
    margin-bottom: 10px;
    border-bottom: 1px solid #e4e7ed;

    .btn-group-left {
      display: flex;
      align: center;
      gap: 0;

      .ml-10 {
        margin-left: 10px;
      }
    }

    .btn-group-right {
      display: flex;
      gap: 8px;
    }
  }
}

.std-table,
.target-table {
  margin-top: 10px;
}

.tool-item {
  margin-left: 12px;
}

.checkbox_overflow {
  overflow: auto;
  max-height: 220px;
  overflow-x: hidden;
  margin-bottom: 10px;
}

.chosenClass {
  background-color: #87cefa !important;
  opacity: 1 !important;
}

.red-text {
  color: #f53f3f;
  font-weight: 600;
}

.pagination-box {
  display: flex;
  justify-content: center;
  width: 100%;
  margin: 16px 0;
}

.pagination-box :deep(.el-pagination) {
  flex-wrap: wrap;
  justify-content: center;
  row-gap: 8px;
}

.bottom-btn-group {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 16px;
  padding: 10px 0;
}

.dialog-footer {
  display: flex;
  justify: flex-end;
  gap: 12px;
}

:deep(.vxe-toolbar) {
  margin-top: 4px !important;
  margin-bottom: 0 !important;
}

.sort-card {
  height: 385px;
  overflow-y: auto;
}
.icon-mid {
  width: 3em;
  height: 3em;
  margin: 20px 0 0 5px;
  transform: rotate(-90deg);
}

/* 原有删除按钮样式 */
.del-btn {
  color: #f53f3f;
}
</style>
