<template>
  <div class="app-container">
    <div class="info-container">
      <div class="info-row">
        <span class="info-item">瑕疵单据号: {{ form.processNumber }}</span>
        <span class="info-item">
          业务单据号:
          <span class="process-number-item" @click="openCheckpointTurnover">
            {{ form.documentNumber }}
          </span>
        </span>
        <span class="info-item">
          关联分析/申诉单号:
          <template v-if="processNumbers.length > 0">
            <template v-for="(num, index) in processNumbers" :key="index">
              <span class="process-number-item" @click="handleClick(num)">
                {{ num }}
              </span>
              <span v-if="index !== processNumbers.length - 1">, </span>
            </template>
          </template>
          <span v-else class="text-gray-400">无</span>
        </span>
      </div>
    </div>

    <div class="info-row info-row-required">
      <div class="info-field-group">
        <span class="info-label"> <span class="required-mark">*</span> 是否申诉: </span>
        <vxe-select
          v-model="form.isOperationPostAppeal"
          placeholder="请选择"
          clearable
          style="flex: 0 0 60%"
          :disabled="true"
        >
          <vxe-option label="是" value="1"></vxe-option>
          <vxe-option label="否" value="0"></vxe-option>
        </vxe-select>

        <span class="info-countdown">
          申诉倒计天数：<strong style="color: red">{{ appealLeftDays }}天</strong>
        </span>
      </div>
    </div>

    <!-- 可折叠模块 -->
    <el-collapse
      v-model="activeNames"
      @change="handleCollapseChange"
      style="display: flex; gap: 16px; flex-wrap: wrap"
    >
      <el-collapse-item
        name="flawAppeal"
        style="flex: 1"
        v-if="form.appealType || form.appealReason"
      >
        <template #title>
          <div class="custom-collapse-title">
            <span class="title-icon"></span>
            <span class="title-text">瑕疵申诉</span>
          </div>
        </template>
        <div class="info-row info-row-flawAppeal">
          <div class="info-field-group">
            <!-- 申诉类型 -->
            <div class="field-row" v-if="form.appealType">
              <span class="info-label"><span class="required-mark">*</span> 申诉类型：</span>
              <vxe-select
                v-model="form.appealType"
                placeholder="请选择"
                clearable
                style="width: 80%"
                :disabled="true"
              >
                <vxe-option
                  v-for="dict in work_flaw_appeal_type"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </vxe-select>
            </div>

            <!-- 申诉原因 -->
            <div class="field-row" v-if="form.appealReason">
              <span class="info-label"><span class="required-mark">*</span> 申诉原因：</span>
              <vxe-textarea
                v-model="form.appealReason"
                placeholder="请输入申诉原因"
                style="width: 95%; resize: both; overflow: auto"
                :rows="6"
                :disabled="true"
              ></vxe-textarea>
            </div>
            <!-- 附件上传 -->
            <div class="field-row">
              <span class="info-label">
                附件上传：
                <el-button @click="openAttachmentsDialog"
                  >查看附件<span v-if="attachmentList.length > 0"
                    >({{ attachmentList.length }})</span
                  ></el-button
                ></span
              >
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
                style="flex: 1 1 60%; margin-top: 2%; width: 95%"
                :disabled="true"
                v-if="false"
              >
                <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
              </el-upload>
            </div>
          </div>
        </div>
      </el-collapse-item>

      <el-collapse-item
        name="approveResult"
        style="flex: 1"
        v-if="
          form.isOperationPostAppeal !== '0' &&
          (form.isOperationPostAppeal ||
            form.directorOpinion ||
            form.isFinalApproveAppeal ||
            form.finalOpinion ||
            form.xcNodeDesc)
        "
      >
        <template #title>
          <div class="custom-collapse-title">
            <span class="title-text">瑕疵申诉结果</span>
          </div>
        </template>
        <div class="info-row info-row-flawAppeal">
          <div class="info-field-group">
            <!-- 审核主任审批 -->
            <div class="field-row" v-if="form.isDirectorApproveAppeal">
              <span class="info-label"
                ><span class="required-mark">*</span> 审核主任审批结果：</span
              >
              <vxe-select
                v-model="form.isDirectorApproveAppeal"
                placeholder="请选择"
                style="width: 80%"
                :disabled="identity !== '审核主任'"
              >
                <vxe-option label="通过" value="1"></vxe-option>
                <vxe-option label="驳回" value="0"></vxe-option>
              </vxe-select>
            </div>

            <!-- 审批意见 -->
            <div class="field-row" v-if="form.directorOpinion">
              <span class="info-label"
                ><span class="required-mark">*</span> 审核主任审批意见：</span
              >
              <vxe-textarea
                v-model="form.directorOpinion"
                placeholder="请输入意见"
                style="width: 95%; resize: both; overflow: auto"
                :rows="6"
                :disabled="identity !== '审核主任'"
              ></vxe-textarea>
            </div>

            <!-- 稽核主任审批 -->
            <div class="field-row" v-if="form.isFinalApproveAppeal">
              <span class="info-label"><span class="required-mark">*</span>稽核主任审批结果：</span>
              <vxe-select
                v-model="form.isFinalApproveAppeal"
                placeholder="请选择"
                style="width: 60%"
                :disabled="identity !== '稽核主任'"
              >
                <vxe-option label="通过" value="1"></vxe-option>
                <vxe-option label="驳回" value="0"></vxe-option>
              </vxe-select>
            </div>

            <!-- 最终意见 -->
            <div class="field-row" v-if="form.finalOpinion">
              <span class="info-label"><span class="required-mark">*</span>稽核主任意见：</span>
              <vxe-textarea
                v-model="form.finalOpinion"
                placeholder="请输入意见"
                style="width: 95%; resize: both; overflow: auto"
                :rows="6"
                :disabled="identity !== '稽核主任'"
              ></vxe-textarea>
            </div>

            <!-- 瑕疵责任节点 -->
            <div class="field-row" v-if="form.xcNodeDesc" style="height: 200px; display: flex">
              <span class="info-label">瑕疵责任节点：</span>
              <vxe-select
                v-model="form.xcNodeDesc"
                placeholder="请选择"
                clearable
                multiple
                :disabled="identity !== '稽核主任'"
                :options="flawNodeOptions"
              >
              </vxe-select>
            </div>
          </div>
        </div>
      </el-collapse-item>
      <el-collapse-item name="flawAnalysis" style="width: 100%" v-if="showFlawAnalysis">
        <template #title>
          <div class="custom-collapse-title">
            <span class="title-text">瑕疵分析</span>
          </div>
        </template>
        <div class="info-row">
          <vxe-button
            status="primary"
            @click.stop="handleBatchFill"
            style="
              height: 28px;
              padding: 0 10px;
              border: none;
              margin-bottom: 0px;
              margin-left: auto;
            "
            :disabled="true"
          >
            批量填写
          </vxe-button>
          <vxe-table
            border
            round
            show-overflow
            align="center"
            :data="form.flawAnalysisList"
            style="margin-top: -8px; width: 100%"
            ref="tableRef2"
            @checkbox-change="checkboxChange2"
            @checkbox-all="selectAllCheckboxChange2"
            :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
            :column-config="{ resizable: true, isHover: true }"
            :row-config="{ isCurrent: true, height: 100 }"
            :scroll-y="{ enabled: false }"
          >
            <vxe-column type="checkbox" width="4%"></vxe-column>
            <vxe-column title="校验点" field="cheakPoint" width="48%">
              <template #default="{ row }">
                <vxe-input
                  v-model="row.cheakPoint"
                  placeholder="请输入校验点"
                  clearable
                  :rules="[{ required: true }]"
                  :disabled="true"
                />
              </template>
            </vxe-column>
            <!--            <vxe-column title="瑕疵大类" field="loopIssueMajorType" width="13%">-->
            <!--              <template #default="{ row }">-->
            <!--                <vxe-select-->
            <!--                  v-model="row.loopIssueMajorType"-->
            <!--                  placeholder="请选择"-->
            <!--                  clearable-->
            <!--                  filterable-->
            <!--                  :rules="[{ required: true }]"-->
            <!--                  :key="`major-${Date.now()}`"-->
            <!--                  :disabled="true"-->
            <!--                >-->
            <!--                  <vxe-option-->
            <!--                    v-for="code in Object.keys(flawTypeDict?.major || {})"-->
            <!--                    :key="code"-->
            <!--                    :label="flawTypeDict?.major[code]?.name || ''"-->
            <!--                    :value="flawTypeDict.major[code].name"-->
            <!--                  />-->
            <!--                </vxe-select>-->
            <!--              </template>-->
            <!--            </vxe-column>-->
            <!--            <vxe-column title="瑕疵中类" field="loopIssueMidType" width="13%">-->
            <!--              <template #default="{ row }">-->
            <!--                <vxe-select-->
            <!--                  v-model="row.loopIssueMidType"-->
            <!--                  placeholder="请选择"-->
            <!--                  clearable-->
            <!--                  filterable-->
            <!--                  :disabled="true"-->
            <!--                  :rules="[{ required: true }]"-->
            <!--                >-->
            <!--                  <vxe-option-->
            <!--                    v-for="code in (row.loopIssueMajorType &&-->
            <!--                      flawTypeDict?.major?.[getMajorCode(row.loopIssueMajorType)]?.children) ||-->
            <!--                    []"-->
            <!--                    :key="code"-->
            <!--                    :label="flawTypeDict.mid[code]?.name || ''"-->
            <!--                    :value="flawTypeDict.mid[code].name"-->
            <!--                  />-->
            <!--                </vxe-select>-->
            <!--              </template>-->
            <!--            </vxe-column>-->
            <!--            <vxe-column title="瑕疵小类" field="loopIssueMinorType" width="13%">-->
            <!--              <template #default="{ row }">-->
            <!--                <vxe-select-->
            <!--                  v-model="row.loopIssueMinorType"-->
            <!--                  placeholder="请选择"-->
            <!--                  clearable-->
            <!--                  filterable-->
            <!--                  :disabled="true"-->
            <!--                  :rules="[{ required: true }]"-->
            <!--                >-->
            <!--                  <vxe-option-->
            <!--                    v-for="code in (row.loopIssueMidType &&-->
            <!--                      flawTypeDict?.mid?.[getMidCode(row.loopIssueMidType)]?.children) ||-->
            <!--                    []"-->
            <!--                    :key="code"-->
            <!--                    :label="flawTypeDict.minor[code]?.name || ''"-->
            <!--                    :value="flawTypeDict.minor[code].name"-->
            <!--                  />-->
            <!--                </vxe-select>-->
            <!--              </template>-->
            <!--            </vxe-column>-->
            <vxe-column title="瑕疵原因" field="loopReason" width="48%">
              <template #default="{ row }">
                <div class="textarea-wrapper">
                  <vxe-textarea
                    v-model="row.loopReason"
                    placeholder="请输入瑕疵原因"
                    clearable
                    :rules="[{ required: true }]"
                    :disabled="true"
                    resize="vertical"
                    :autosize="{ minRows: 2, maxRows: 6 }"
                    maxlength="100"
                    show-word-count
                  />
                </div>
              </template>
            </vxe-column>
          </vxe-table>
        </div>
      </el-collapse-item>
      <!-- 新增改善措施模块 -->
      <el-collapse-item name="improveMeasures" style="width: 100%" v-if="showImproveMeasures">
        <template #title>
          <div class="custom-collapse-title">
            <span class="title-text">改善措施</span>
          </div>
        </template>
        <div class="info-row">
          <div class="section-header">
            <vxe-button
              status="primary"
              class="suggestion-btn"
              @click="addNewRow"
              style="margin-top: 16px; margin-left: 8px"
              :disabled="true"
              v-if="false"
            >
              新增
            </vxe-button>
          </div>
          <vxe-table
            border
            round
            show-overflow
            align="center"
            :data="form.improvementMeasuresList"
            style="margin-top: -8px; width: 100%"
            ref="tableRef"
            @checkbox-change="checkboxChange"
            @checkbox-all="selectAllCheckboxChange"
            :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
            :column-config="{ resizable: true, isHover: true }"
            :row-config="{ isCurrent: true }"
            :scroll-y="{ enabled: true }"
          >
            <vxe-column type="checkbox" min-width="4%"></vxe-column>
            <vxe-column title="是否需要消除影响" field="isMitigationNeeded" min-width="9%">
              <template #default="{ row }">
                <vxe-select
                  v-model="row.isMitigationNeeded"
                  placeholder="请选择"
                  clearable
                  :rules="[{ required: true }]"
                  :disabled="true"
                >
                  <vxe-option label="是" value="1"></vxe-option>
                  <vxe-option label="否" value="0"></vxe-option>
                </vxe-select>
              </template>
            </vxe-column>
            <vxe-column title="影响消除措施" field="impactElimMeasures" min-width="22%">
              <template #default="{ row }">
                <vxe-input :disabled="true" v-model="row.impactElimMeasures" placeholder="请输入" />
              </template>
            </vxe-column>
            <vxe-column title="改善类型" field="improveType" min-width="8%">
              <template #default="{ row }">
                <vxe-select
                  v-model="row.improveType"
                  placeholder="请选择"
                  clearable
                  :rules="[{ required: true }]"
                  :disabled="true"
                >
                  <vxe-option
                    v-for="dict in work_flaw_import_type"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.value"
                  />
                </vxe-select>
              </template>
            </vxe-column>
            <vxe-column title="改善措施" field="improveMeasures" min-width="13%">
              <template #default="{ row }">
                <vxe-input :disabled="true" v-model="row.improveMeasures" placeholder="请输入" />
              </template>
            </vxe-column>
            <vxe-column title="落地动作" field="implementationAction" min-width="13%">
              <template #default="{ row }">
                <vxe-input
                  :disabled="true"
                  v-model="row.implementationAction"
                  placeholder="请输入"
                />
              </template>
            </vxe-column>
            <vxe-column title="落地责任人" field="ameliorationResp" min-width="9%">
              <template #default="{ row }">
                <vxe-select
                  v-model="row.ameliorationResp"
                  placeholder="请选择"
                  filterable
                  style="width: 500px"
                  :disabled="true"
                >
                  <vxe-option
                    v-for="(item, index) in userList"
                    :key="index"
                    :label="
                      item.nickName +
                      (item.myCompany ? '   ' + item.myCompany : '') +
                      (item.myTeam ? '   ' + item.myTeam : '') +
                      (item.userCode !== '-' ? '   ' + item.userCode : '')
                    "
                    :value="item.userCode"
                  >
                    <vxe-row>
                      <vxe-col :span="3">
                        <span style="font-size: 13px">{{ item.nickName }}</span>
                      </vxe-col>
                      <vxe-col :span="16">
                        <span
                          style="
                            margin-left: 10px;
                            color: var(--el-text-color-secondary);
                            font-size: 13px;
                          "
                          >{{
                            (item.myCompany ? item.myCompany : '') +
                            (item.myTeam ? '-' + item.myTeam : '')
                          }}</span
                        >
                      </vxe-col>
                      <vxe-col :span="5">
                        <span style="color: var(--el-text-color-secondary); font-size: 13px">{{
                          item.userCode
                        }}</span>
                      </vxe-col>
                    </vxe-row>
                  </vxe-option>
                </vxe-select>
              </template>
            </vxe-column>
            <vxe-column title="落地计划时间" field="estFinishDate" min-width="14%">
              <template #default="{ row }">
                <vxe-input
                  :disabled="true"
                  v-model="row.estFinishDate"
                  type="datetime"
                  placeholder="选择日期"
                />
              </template>
            </vxe-column>
            <vxe-column title="操作" min-width="8%">
              <template #default="{ row }">
                <div class="action-buttons">
                  <el-button
                    icon="el-icon-delete"
                    size="mini"
                    type="text"
                    class="compact-btn"
                    @click="removeRow(row)"
                    :disabled="ture"
                    v-if="false"
                  >
                    删除
                  </el-button>
                </div>
              </template>
            </vxe-column>
          </vxe-table>
        </div>
      </el-collapse-item>
    </el-collapse>
    <!-- 我的建议模块 -->
    <div class="suggestion-section" v-if="suggestListLoaded && improveSuggestions.length > 0">
      <div class="section-header">
        <vxe-button status="primary" class="suggestion-btn" :disabled="true">我的建议</vxe-button>
      </div>
      <vxe-table
        border
        round
        show-overflow
        align="center"
        :data="improveSuggestions"
        style="margin-top: 16px; width: 100%"
        ref="tableRef"
        @checkbox-change="checkboxChange"
        @checkbox-all="selectAllCheckboxChange"
        :sort-config="{ multiple: true, trigger: 'cell', chronological: true }"
        :column-config="{ resizable: true, isHover: true }"
        :row-config="{ isCurrent: true }"
        :scroll-y="{ enabled: true }"
        :loading="suggestListLoading"
      >
        <vxe-column type="checkbox" min-width="4%"></vxe-column>
        <vxe-column type="seq" min-width="4%"></vxe-column>
        <vxe-column title="改善建议单号" field="suggestionNumber" min-width="16%">
          <template #default="{ row }">
            <el-button type="text" @click="handleUpdate(row)">
              {{ row.suggestionNumber }}
            </el-button>
          </template>
        </vxe-column>
        <vxe-column title="建议类型" field="proposalType" min-width="12%"></vxe-column>
        <vxe-column title="发起人" field="applicant" min-width="12%"></vxe-column>
        <vxe-column title="发起时间" field="proposalDate" min-width="20%"></vxe-column>
        <vxe-column title="评估结果" field="billFlag" min-width="12%">
          <template #default="{ row }">
            <dict-tag :options="suggest_bill" :value="row.billFlag" />
          </template>
        </vxe-column>
        <vxe-column title="JIRA单号" field="jiraNo" min-width="16%"></vxe-column>
      </vxe-table>
    </div>

    <div class="custom-second-appeal-container" v-if="form.isSecondAppeal">
      <span> <span class="required-mark">*</span> 是否二次申诉:</span>
      <vxe-select
        v-model="form.isSecondAppeal"
        placeholder="请选择"
        clearable
        style="flex: 0 0 25%"
        :disabled="true"
      >
        <vxe-option label="是" value="1"></vxe-option>
        <vxe-option label="否" value="0"></vxe-option>
      </vxe-select>
    </div>

    <!-- 二次申诉模块 -->
    <el-collapse v-model="activeNames" style="margin-top: 20px">
      <el-collapse-item
        name="secondAppeal"
        v-if="
          form.secAppealType ||
          form.appealReconResult ||
          form.secAppealReason ||
          form.appealReconComments
        "
      >
        <template #title>
          <div class="custom-collapse-title">
            <span class="title-text">二次申诉</span>
          </div>
        </template>
        <div class="info-row info-row-flawAppeal">
          <div class="info-field-group">
            <!-- 第一行 -->
            <div class="field-row" style="flex-direction: row; gap: 6px; width: 100%">
              <div
                style="width: 45%; display: flex; align-items: center; gap: 8px"
                v-if="form.secAppealType"
              >
                <span class="info-label">申诉类型：</span>
                <vxe-select
                  v-model="form.secAppealType"
                  placeholder="请选择"
                  clearable
                  style="width: 60%"
                  :disabled="true"
                >
                  <vxe-option
                    v-for="dict in work_flaw_appeal_type"
                    :key="dict.value"
                    :label="dict.label"
                    :value="dict.value"
                  />
                </vxe-select>
              </div>
              <div
                style="width: 40%; display: flex; align-items: center; gap: 8px"
                v-if="form.appealReconResult"
              >
                <span class="info-label"
                  ><span class="required-mark">*</span>二次申诉审批结果：</span
                >
                <vxe-select
                  v-model="form.appealReconResult"
                  placeholder="请选择"
                  clearable
                  style="width: 60%"
                  :disabled="true"
                >
                  <vxe-option label="通过" value="1"></vxe-option>
                  <vxe-option label="驳回" value="0"></vxe-option>
                </vxe-select>
              </div>
            </div>

            <!-- 第二行 -->
            <div
              class="field-row"
              style="flex-direction: row; gap: 6px; width: 100%; margin-top: 16px"
            >
              <div
                style="width: 40%; display: flex; align-items: center; gap: 8px"
                v-if="form.secAppealReason"
              >
                <span class="info-label">申诉原因：</span>
                <vxe-textarea
                  v-model="form.secAppealReason"
                  placeholder="请输入申诉原因"
                  :rows="6"
                  style="width: 95%; resize: both; overflow: auto"
                  :disabled="true"
                ></vxe-textarea>
              </div>
              <div
                style="width: 40%; display: flex; align-items: center; gap: 8px"
                v-if="form.appealReconComments"
              >
                <span class="info-label"
                  ><span class="required-mark">*</span> 二次申诉审批意见：</span
                >
                <vxe-textarea
                  v-model="form.appealReconComments"
                  placeholder="请输入审批意见"
                  style="width: 100%; resize: both; overflow: auto"
                  :rows="6"
                  :disabled="true"
                ></vxe-textarea>
              </div>
            </div>

            <!-- 第三行 -->
            <div class="field-row" style="margin-top: 16px">
              <span class="info-label"
                >附件上传：<el-button @click="openViewAttachmentsDialog"
                  >查看附件<span v-if="viewAttachmentList.length > 0"
                    >({{ viewAttachmentList.length }})</span
                  ></el-button
                ></span
              >
              <el-upload
                ref="viewUploadRef"
                drag
                class="upload-file"
                multiple
                action="/prop-api/file/aws-s3/foc-upload"
                :on-success="handleViewSuccess"
                :on-remove="handleViewRemove"
                :headers="headers"
                :file-list="viewFileList"
                :disabled="true"
                style="flex: 1 1 60%; margin-top: 2%; width: 95%"
                v-if="false"
              >
                <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
              </el-upload>
            </div>
          </div>
        </div>
      </el-collapse-item>
    </el-collapse>
  </div>

  <!-- 批量填写弹窗 -->
  <vxe-modal
    v-model="showBatchEditModal"
    title="批量填写 - 瑕疵分析"
    width="600"
    height="400"
    resize
    show-footer
  >
    <vxe-form :data="batchEditData" title-align="right" label-width="120px">
      <vxe-form-item title="瑕疵大类：" field="loopIssueMajorType">
        <template #default="{ data }">
          <vxe-select v-model="data.loopIssueMajorType" placeholder="请选择">
            <vxe-option
              v-for="code in Object.keys(flawTypeDict?.major || {})"
              :key="code"
              :label="flawTypeDict?.major[code]?.name || ''"
              :value="flawTypeDict.major[code].name"
            />
          </vxe-select>
        </template>
      </vxe-form-item>

      <vxe-form-item title="瑕疵中类：" field="loopIssueMidType">
        <template #default="{ data }">
          <vxe-select v-model="data.loopIssueMidType" placeholder="请选择">
            <vxe-option
              v-for="code in (batchEditData.loopIssueMajorType &&
                flawTypeDict?.major?.[getMajorCode(data.loopIssueMajorType)]?.children) ||
              []"
              :key="code"
              :label="flawTypeDict.mid[code]?.name || ''"
              :value="flawTypeDict.mid[code].name"
            />
          </vxe-select>
        </template>
      </vxe-form-item>

      <vxe-form-item title="瑕疵小类：" field="loopIssueMinorType">
        <template #default="{ data }">
          <vxe-select v-model="data.loopIssueMinorType" placeholder="请选择">
            <vxe-option
              v-for="code in (batchEditData.loopIssueMidType &&
                flawTypeDict?.mid?.[getMidCode(data.loopIssueMidType)]?.children) ||
              []"
              :key="code"
              :label="flawTypeDict.minor[code]?.name || ''"
              :value="flawTypeDict.minor[code].name"
            />
          </vxe-select>
        </template>
      </vxe-form-item>

      <vxe-form-item title="瑕疵原因：" field="loopReason">
        <template #default="{ data }">
          <vxe-input v-model="data.loopReason" placeholder="请输入瑕疵原因"></vxe-input>
        </template>
      </vxe-form-item>
    </vxe-form>

    <template #footer>
      <vxe-button @click="submitBatchEdit">提交</vxe-button>
      <vxe-button @click="showBatchEditModal = false">取消</vxe-button>
    </template>
  </vxe-modal>

  <!-- 附件查看弹窗 -->
  <el-dialog v-model="attachmentDialogVisible" title="附件管理" width="900px">
    <el-row>
      <el-descriptions title="当前附件"></el-descriptions>
      <el-table :data="attachmentList" border style="width: 100%">
        <el-table-column label="文件名" width="350">
          <template #default="scope">
            {{ getFileNameFromKey(scope.row.url) }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170"></el-table-column>
        <el-table-column prop="createBy" label="创建人"></el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button type="success" @click="filedownloads(scope.row)">下载</el-button>
            <el-button type="danger" @click="deleteAttachment(scope.row.id)" :disabled="true"
              >删除</el-button
            >
          </template>
        </el-table-column>
      </el-table>

      <el-divider></el-divider>
    </el-row>

    <template #footer>
      <span class="dialog-footer">
        <el-button @click="attachmentDialogVisible = false">关闭</el-button>
      </span>
    </template>
  </el-dialog>

  <vxe-modal v-model="viewAttachmentDialogVisible" title="查看附件" width="900px">
    <el-table :data="viewAttachmentList" border style="width: 100%">
      <el-table-column label="文件名">
        <template #default="scope">
          {{ getFileNameFromKey(scope.row.url) }}
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="170"></el-table-column>
      <el-table-column prop="createBy" label="创建人"></el-table-column>
      <el-table-column label="操作">
        <template #default="scope">
          <el-button type="success" @click="filedownloads(scope.row)">下载</el-button>
          <el-button type="danger" @click="handleRemoveAttachment(scope.row)" :disabled="true"
            >删除</el-button
          >
        </template>
      </el-table-column>
    </el-table>
  </vxe-modal>
</template>

<script setup name="FlawpendingAppeal">
import {
  getAppealLeftDays,
  getXcNodeOptions,
  getTip,
  getInfoNum,
  getNum,
  getFlawpendingPro
} from '@//api/work/flawpending'
import {
  delFirstattachments,
  getAttachments,
  delFirstattachmentsCopy
} from '@//api/work/firstattachments'
import {
  delSecondattachments,
  getSecondAttachments,
  delSecondattachmentsCopy
} from '@//api/work/secondattachments'
import VXETable from 'vxe-table'
import { listAllFlawIssueMdata } from '@//api/work/FlawIssueMdata'
import { getFlawImproveMeasureByProNumCopy } from '@//api/work/flawImproveMeasure'
import {
  getCurrentInstance,
  nextTick,
  onMounted,
  onBeforeUnmount,
  reactive,
  ref,
  toRefs,
  computed,
  watch
} from 'vue'
import { getToken } from '@//utils/auth'
import { useRouter, useRoute } from 'vue-router'
import { cloneDeep } from 'lodash'
import { filedownload, getUserProfile, seletUserCompany } from '@//api/system/user'
import { getFlawModuleVisibleByParams } from '@//api/work/flawModuleVisible'
import { getByDocumentNumberFlaw } from '@//api/work/epmpending'
import { getFlawpendingInfoByProNumCopy } from '@//api/work/flawpendingInfo'
import { listMyapplyFlaw } from '@//api/work/myapply'
const route = useRoute()
const recordId = ref(route.params.processNumber)
const identity = ref(route.params.identity)
const businessId = ref(route.params.businessId)
const { proxy } = getCurrentInstance()
const tableRef = ref()
const tableRef2 = ref()
const toolbarRef = ref()
const single = ref(true)
const multiple = ref(true)
const { work_flaw_appeal_type, work_flaw_import_type, evaluator_result, suggest_bill } = proxy.useDict(
        'work_flaw_appeal_type',
        'work_flaw_import_type',
        'evaluator_result',
        'suggest_bill'
)
const router = useRouter()
// 瑕疵责任节点动态下拉选项数组
const flawNodeOptions = ref([])
// 申诉倒时天数
const appealLeftDays = ref(null)
const activeNames = ref([
  'approveResult',
  'flawAppeal',
  'flawAnalysis',
  'secondAppeal',
  'improveMeasures'
]) // 控制折叠面板展开状态
const checkedRows2 = ref([])
const checkedRows = ref([])
const uploadRef = ref(null)
const fileList = ref([])
const headers = {
  Authorization: `Bearer ${getToken()}`
}
const attachmentDialogVisible = ref(false)
const attachmentList = ref([])
const viewFileList = ref([]) // 存储二次申诉的附件
const viewAttachmentDialogVisible = ref(false)
const viewAttachmentList = ref([])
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
  url: `${import.meta.env.VITE_APP_BASE_API}/work/FlawpendingAppeal/importData`
})
// 表单相关参数
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    ownerId: null,
    currentNodeId: null,
    xcNodeDesc: null,
    approveComment: null,
    approveRes: null,
    loopName: null,
    loopDetail: null,
    loopTime: null,
    businessSegment: null,
    myDept: null,
    loopOccurDate: null,
    loopRecorder: null,
    loopSource: null,
    documentNumber: null,
    operationDate: null,
    operationStep: null,
    operationAction: null,
    documentType: null,
    processNumber: null,
    processType: null,
    businessType: null,
    costClass: null,
    documentRisk: null,
    issueType: null,
    issueDesc: null,
    involvedAmount: null,
    payee: null,
    operationPostFirst: null,
    operationPostSecond: null,
    operationPostThird: null,
    operationPostGroupFirst: null,
    operationPostGroupSecond: null,
    operationPostGroupThird: null,
    appealId: null,
    isOperationPostAppeal: null,
    appealReason: null,
    appealType: null,
    secAppealReason: null,
    secAppealType: null,
    isDirectorApproveAppeal: null,
    directorOpinion: null,
    isFinalApproveAppeal: null,
    finalOpinion: null,
    isSecondAppeal: null,
    appealReconResult: null,
    appealReconComments: null,
    isOperationLoop: null,
    isPerfAssess: null,
    incPerfMonth: null,
    isQualityAccident: null,
    qualityAccidentReportNo: null,
    lossAmount: null,
    isFirstCorrectRecur: null,
    isMitigationNeeded: null,
    impactElimMeasures: null,
    impactElimCompleteDate: null,
    improveType: null,
    improveMeasures: null,
    implementationAction: null,
    ameliorationResp: null,
    estFinishDate: null,
    statusCategory: null,
    isTrained: null,
    trainMaterials: null,
    trainDate: null,
    trainRefPath: null,
    isOptStd: null,
    auditStdReleaseNo: null,
    stdChangeContent: null,
    stdRelTraMaterial: null,
    isSysOptim: null,
    sysOptimJiraNo: null,
    isMgtSuggestion: null,
    mgtSuggestionStatus: null,
    actualDoneDate: null,
    qualityInspector: null,
    inspectionDate: null,
    inspectionOutcome: null,
    refundCategory: null,
    refundSubtype: null,
    refundReason: null,
    version: null,
    flawAnalysisList: [],
    improvementMeasuresList: []
  },
  formRules: {
    isDeleted: [{ required: true, message: '是否删除 1表示是 0表示否不能为空' }]
  }
})
// 跳转参数
const pushTimes = ref()
const isCvm1 = ref()
const isCvm2 = ref()

const { form } = toRefs(data)

const showBatchEditModal = ref(false)
// 定义一个批量填写的模态框
const batchEditData = reactive({
  cheakPoint: null,
  loopIssueMajorType: null,
  loopIssueMidType: null,
  loopIssueMinorType: null,
  loopReason: null
})

function reset() {
  form.value = {
    id: null,
    ownerId: null,
    currentNodeId: null,
    xcNodeDesc: null,
    approveComment: null,
    approveRes: null,
    loopName: null,
    loopDetail: null,
    loopTime: null,
    businessSegment: null,
    myDept: null,
    loopOccurDate: null,
    loopRecorder: null,
    loopSource: null,
    documentNumber: null,
    operationDate: null,
    operationStep: null,
    operationAction: null,
    documentType: null,
    processNumber: null,
    processType: null,
    businessType: null,
    costClass: null,
    documentRisk: null,
    issueType: null,
    issueDesc: null,
    involvedAmount: null,
    payee: null,
    operationPostFirst: null,
    operationPostSecond: null,
    operationPostThird: null,
    operationPostGroupFirst: null,
    operationPostGroupSecond: null,
    operationPostGroupThird: null,
    appealId: null,
    isOperationPostAppeal: null,
    appealReason: null,
    appealType: null,
    secAppealReason: null,
    secAppealType: null,
    isDirectorApproveAppeal: null,
    directorOpinion: null,
    isFinalApproveAppeal: null,
    finalOpinion: null,
    isSecondAppeal: null,
    appealReconResult: null,
    appealReconComments: null,
    isOperationLoop: null,
    isPerfAssess: null,
    incPerfMonth: null,
    isQualityAccident: null,
    qualityAccidentReportNo: null,
    lossAmount: null,
    isFirstCorrectRecur: null,
    isMitigationNeeded: null,
    impactElimMeasures: null,
    impactElimCompleteDate: null,
    improveType: null,
    improveMeasures: null,
    implementationAction: null,
    ameliorationResp: null,
    estFinishDate: null,
    statusCategory: null,
    isTrained: null,
    trainMaterials: null,
    trainDate: null,
    trainRefPath: null,
    isOptStd: null,
    auditStdReleaseNo: null,
    stdChangeContent: null,
    stdRelTraMaterial: null,
    isSysOptim: null,
    sysOptimJiraNo: null,
    isMgtSuggestion: null,
    mgtSuggestionStatus: null,
    actualDoneDate: null,
    qualityInspector: null,
    inspectionDate: null,
    inspectionOutcome: null,
    refundCategory: null,
    refundSubtype: null,
    refundReason: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    remark: null,
    version: null,
    isDeleted: null,
    flawAnalysisList: [],
    improvementMeasuresList: []
  }
}

function handleBatchFill() {
  if (!checkedRows2.value.length) {
    VXETable.modal.message({ content: '请先选择至少一行数据', status: 'warning' })
    return
  }

  // 打开模态框前清空表单
  batchEditData.cheakPoint = null
  batchEditData.loopIssueMajorType = null
  batchEditData.loopIssueMidType = null
  batchEditData.loopIssueMinorType = null
  batchEditData.loopReason = null

  // 显示模态框
  showBatchEditModal.value = true
}

// 提交时更新所有选中行的数据
function submitBatchEdit() {
  const { cheakPoint, loopIssueMajorType, loopIssueMidType, loopIssueMinorType, loopReason } =
    batchEditData

  // 遍历所有选中行并更新字段
  checkedRows2.value.forEach((row) => {
    if (cheakPoint) row.cheakPoint = cheakPoint
    if (loopIssueMajorType) row.loopIssueMajorType = loopIssueMajorType
    if (loopIssueMidType) row.loopIssueMidType = loopIssueMidType
    if (loopIssueMinorType) row.loopIssueMinorType = loopIssueMinorType
    if (loopReason) row.loopReason = loopReason
  })

  // 更新 flawAnalysisList 以确保数据同步
  form.value.flawAnalysisList = [...form.value.flawAnalysisList]

  VXETable.modal.message({ content: '已批量更新选中行', status: 'success' })

  // 关闭模态框
  showBatchEditModal.value = false

  console.log(form.value.flawAnalysisList)
}

// 计算属性：判断是否显示瑕疵分析模块
const showFlawAnalysis = computed(() => {
  // 检查 flawAnalysisList 是否存在且不为空
  if (!form.value.flawAnalysisList || form.value.flawAnalysisList.length === 0) {
    return false
  }

  // 检查每一行的每一列是否都有值
  for (const row of form.value.flawAnalysisList) {
    // 检查所有必填字段是否都有值
    if (!row.loopReason) {
      return false
    }
  }

  // 如果所有检查都通过，显示模块
  return true
})

// 计算属性：判断是否显示改善措施模块
const showImproveMeasures = computed(() => {
  // 检查 improvementMeasuresList 是否存在且不为空
  if (!form.value.improvementMeasuresList || form.value.improvementMeasuresList.length === 0) {
    return false
  }

  // 检查每一行的每一列是否都有值
  for (const row of form.value.improvementMeasuresList) {
    // 检查所有必填字段是否都有值
    if (
      row.isMitigationNeeded === null ||
      row.isMitigationNeeded === undefined ||
      row.isMitigationNeeded === '' ||
      row.improveType === null ||
      row.improveType === undefined ||
      row.improveType === '' ||
      !row.impactElimMeasures ||
      !row.improveMeasures ||
      !row.implementationAction ||
      !row.ameliorationResp ||
      !row.estFinishDate
    ) {
      return false
    }
  }

  // 如果所有检查都通过，显示模块
  return true
})

// 获取我的建议
const improveSuggestions = ref([]) // 列表数据
const suggestListLoading = ref(false) // 加载状态
const suggestListLoaded = ref(false)
const getImproveSuggestionsList = async () => {
  try {
    suggestListLoading.value = true
    suggestListLoaded.value = false // 重置：开始请求时标记为“未完成”
    const params = {
      pageNum: 1,
      pageSize: 500,
      processNumber: form.value.processNumber
    }
    const response = await listMyapplyFlaw(params)
    // 接口成功：赋值数据（优先取 response.rows，无则为空数组）
    improveSuggestions.value = response.rows || []
  } catch (error) {
    VXETable.modal.message({
      content: `获取改善建议列表失败：${error.message || '网络错误'}`,
      status: 'error'
    })
    improveSuggestions.value = [] // 接口失败：强制置空数据
  } finally {
    suggestListLoading.value = false
    suggestListLoaded.value = true // 关键：请求结束（无论成败）标记为“已完成”
  }
}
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

// 按模块划分，缓存用于回滚的值
const moduleCache = reactive({
  flawAppeal: {
    appealType: null,
    appealReason: null
  },
  flawAnalysis: {
    list: []
  },
  secondAppeal: {
    secAppealType: null,
    secAppealReason: null,
    appealReconResult: null,
    appealReconComments: null
  }
})

// 瑕疵分析表表格选中事件
function checkboxChange2(checked) {
  checkedRows2.value = checked.records
}

function selectAllCheckboxChange2(checked) {
  checkedRows2.value = checked.records
  single.value = checkedRows2.value.length !== 1
  multiple.value = !checkedRows2.value.length
}

// 表格选中事件
function checkboxChange() {
  checkedRows.value = checked.records
}
function selectAllCheckboxChange(checked) {
  checkedRows.value = checked.records
  single.value = checkedRows.value.length !== 1
  multiple.value = !checkedRows.value.length
}

// 折叠面板切换时触发
function handleCollapseChange(activeNames) {
  console.log('当前展开面板:', activeNames)
}

// 瑕疵分类字典
const flawTypeDict = ref({
  major: {}, // 大类
  mid: {}, // 中类
  minor: {} // 小类
})

// code映射
const majorNameToCode = computed(() => {
  const map = {}
  if (flawTypeDict.value?.major) {
    Object.entries(flawTypeDict.value.major).forEach(([code, item]) => {
      if (item.name) {
        map[item.name] = code
      }
    })
  }
  return map
})

const midNameToCode = computed(() => {
  const map = {}
  if (flawTypeDict.value?.mid) {
    Object.entries(flawTypeDict.value.mid).forEach(([code, item]) => {
      if (item.name) {
        map[item.name] = code
      }
    })
  }
  return map
})

function getMajorCode(name) {
  return majorNameToCode.value[name] || null
}

function getMidCode(name) {
  return midNameToCode.value[name] || null
}

// 初始化获取瑕疵分析数据
function initFlawpending() {
  getFlawpendingInfoByProNumCopy(form.value.processNumber).then((response) => {
    form.value.flawAnalysisList = response.data
    // 初始化瑕疵申诉缓存
    moduleCache.flawAppeal.appealType = form.value.appealType
    moduleCache.flawAppeal.appealReason = form.value.appealReason
    // 初始化瑕疵分析缓存
    moduleCache.flawAnalysis.list = cloneDeep(form.value.flawAnalysisList || [])
    // 初始化二次申诉模块缓存
    moduleCache.secondAppeal.appealType = form.value.secAppealType
    moduleCache.secondAppeal.appealReason = form.value.secAppealReason
    moduleCache.secondAppeal.appealReconResult = form.value.appealReconResult
    moduleCache.secondAppeal.appealReconComments = form.value.appealReconComments
  })
}

// 用户列表获取
// 所有用户列表
const userList = ref()

function initAllUsers() {
  seletUserCompany().then((response) => {
    userList.value = response.data
    // console.log('userList.value', userList.value)
  })
}

// 初始化改善措施
function initImprovementMeasures() {
  getFlawImproveMeasureByProNumCopy(form.value.processNumber).then((response) => {
    form.value.improvementMeasuresList = response.data
  })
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

function addSuggestion() {
  console.log('添加建议')
}

// 获取并解析瑕疵分类数据
function parseFlawTypeData(data) {
  const majorMap = {}
  const midMap = {}
  const minorMap = {}

  data.forEach((major) => {
    majorMap[major.typeCode] = {
      name: major.typeName,
      children: []
    }

    if (major.children && major.children.length > 0) {
      major.children.forEach((mid) => {
        midMap[mid.typeCode] = {
          name: mid.typeName,
          children: []
        }

        if (mid.children && mid.children.length > 0) {
          mid.children.forEach((minor) => {
            minorMap[minor.typeCode] = {
              name: minor.typeName
            }
            midMap[mid.typeCode].children.push(minor.typeCode)
          })
        }

        majorMap[major.typeCode].children.push(mid.typeCode)
      })
    }
  })

  flawTypeDict.value = JSON.parse(
    JSON.stringify({
      major: majorMap,
      mid: midMap,
      minor: minorMap
    })
  )
}

// 打开附件弹窗并加载已有附件
function openAttachmentsDialog() {
  attachmentDialogVisible.value = true
  getAttachments(form.value.processNumber).then((res) => {
    const processedList = res.data.map((item) => {
      let parsedUrl = {}
      try {
        // 解析 item.url 字段中的 JSON 字符串
        parsedUrl = JSON.parse(item.url)
      } catch (e) {
        console.error('解析 url 字段失败', e)
        parsedUrl = { fileKey: '', fileName: '未知文件' }
      }

      return {
        ...item,

        // 构造 index.vue 兼容的 fileUrl 格式
        fileUrl: JSON.stringify({
          fileId: parsedUrl.fileId || null,
          fileName:
            parsedUrl.fileName ||
            parsedUrl.name ||
            parsedUrl.fileKey?.split('/').pop() ||
            '未知文件',
          fileKey: parsedUrl.fileKey || ''
        })
      }
    })

    attachmentList.value = processedList
  })
}

// 上传成功回调
function handleSuccess(response) {
  const file = response.data?.[0]
  if (file) {
    fileList.value.push(file)
  }
}

// 删除文件回调
function handleRemove(file, fileList) {
  fileList.value = fileList
}

// 按行下载文件
function filedownloads(f) {
  const data = JSON.parse(f.fileUrl)
  filedownload(data).then((response) => {
    const url = window.URL.createObjectURL(new Blob([response]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', data.fileName)
    document.body.appendChild(link)
    link.click()
  })
}

// 加载所有附件列表（用于页面初始化）
function loadAllAttachmentLists() {
  // 加载瑕疵申诉附件
  if (form.value.processNumber) {
    getAttachments(form.value.processNumber).then((res) => {
      const processedList = res.data.map((item) => {
        let parsedUrl = {}
        try {
          parsedUrl = JSON.parse(item.url)
        } catch (e) {
          console.error('解析 url 字段失败', e)
          parsedUrl = { fileKey: '', fileName: '未知文件' }
        }

        return {
          ...item,
          fileUrl: JSON.stringify({
            fileId: parsedUrl.fileId || null,
            fileName:
              parsedUrl.fileName ||
              parsedUrl.name ||
              parsedUrl.fileKey?.split('/').pop() ||
              '未知文件',
            fileKey: parsedUrl.fileKey || ''
          })
        }
      })

      attachmentList.value = processedList
    })

    // 加载二次申诉附件
    getSecondAttachments(form.value.processNumber).then((res) => {
      const processedList = res.data.map((item) => {
        let parsedUrl = {}
        try {
          // 解析 item.url 字段中的 JSON 字符串
          parsedUrl = JSON.parse(item.url)
        } catch (e) {
          console.error('解析 url 字段失败', e)
          parsedUrl = { fileKey: '', fileName: '未知文件' }
        }

        return {
          ...item,

          // 构造 index.vue 兼容的 fileUrl 格式
          fileUrl: JSON.stringify({
            fileId: parsedUrl.fileId || null,
            fileName:
              parsedUrl.fileName ||
              parsedUrl.name ||
              parsedUrl.fileKey?.split('/').pop() ||
              '未知文件',
            fileKey: parsedUrl.fileKey || ''
          })
        }
      })

      viewAttachmentList.value = processedList
    })
  }
}

// 删除附件
function deleteAttachment(id) {
  if (confirm('确定要删除该附件吗？')) {
    // 同时执行两个删除操作，等待都完成
    Promise.all([delFirstattachments(id), delFirstattachmentsCopy(id)])
      .then(() => {
        // 两个操作都成功才更新列表并提示
        attachmentList.value = attachmentList.value.filter((item) => item.id !== id)
        VXETable.modal.message({
          content: '附件及副本删除成功',
          status: 'success'
        })
      })
      .catch((err) => {
        // 任何一个操作失败都视为整体失败
        console.error('删除失败:', err)
        VXETable.modal.message({
          content: '附件删除失败，请重试',
          status: 'error'
        })
      })
  }
}

function getFileNameFromKey(input) {
  if (!input) return ''

  // 去除结尾可能存在的 } 和其他非法字符
  const cleanedInput = input.replace(/[}\s]+$/g, '')

  const parts = cleanedInput.split('/')
  return parts[parts.length - 1]
}

// 上传成功回调
function handleViewSuccess(response) {
  const file = response.data?.[0]
  if (file) {
    viewFileList.value.push(file)
  }
}

// 文件移除回调
function handleViewRemove(file, fileList) {
  viewFileList.value = fileList
}

// 打开附件弹窗
function openViewAttachmentsDialog() {
  viewAttachmentDialogVisible.value = true
  getSecondAttachments(form.value.processNumber).then((res) => {
    const processedList = res.data.map((item) => {
      let parsedUrl = {}
      try {
        // 解析 item.url 字段中的 JSON 字符串
        parsedUrl = JSON.parse(item.url)
      } catch (e) {
        console.error('解析 url 字段失败', e)
        parsedUrl = { fileKey: '', fileName: '未知文件' }
      }

      return {
        ...item,

        // 构造 index.vue 兼容的 fileUrl 格式
        fileUrl: JSON.stringify({
          fileId: parsedUrl.fileId || null,
          fileName:
            parsedUrl.fileName ||
            parsedUrl.name ||
            parsedUrl.fileKey?.split('/').pop() ||
            '未知文件',
          fileKey: parsedUrl.fileKey || ''
        })
      }
    })

    viewAttachmentList.value = processedList
  })
}

function handleRemoveAttachment(row) {
  if (confirm('确定要删除这个附件吗？')) {
    // 同时调用两个删除接口，等待都成功
    Promise.all([delSecondattachments(row.id), delSecondattachmentsCopy(row.id)])
      .then(() => {
        // 两个接口都成功后，再刷新列表
        return getSecondAttachments(form.value.processNumber)
      })
      .then((res) => {
        viewAttachmentList.value = res.data
        alert('删除成功') // 提示用户成功
      })
      .catch((err) => {
        // 任何一个接口失败，都会进入这里
        console.error('删除失败', err)
        alert('删除失败，请重试') // 提示用户失败
      })
  }
}

// 我的申请跳转
function handleUpdate(row) {
  reset()
  const currentUrl = window.location.href
  const suggestionNumber =
          row.suggestionNumber || checkedRows.value.map((item) => item.suggestionNumber)
  const evaluatorResult =
          row.evaluatorResult || checkedRows.value.map((item) => item.evaluatorResult)
  router.push({
    path: '/work/mysuggest/editApply',
    query: {
      suggestionNumber, // 建议单号参数
      evaluatorResult,
      currentUrl
    }
  })
}

// 新增一行
function addNewRow() {
  const newRow = {
    processNumber: form.value.processNumber,
    isMitigationNeeded: null,
    impactElimMeasures: '',
    improveType: null,
    improveMeasures: '',
    implementationAction: '',
    ameliorationResp: '',
    estFinishDate: null
  }
  form.value.improvementMeasuresList.push(newRow)
}

// 存储将要删除的改善措施ID
const idsToDelete = ref([])

// 删除指定行
function removeRow(row) {
  const index = form.value.improvementMeasuresList.findIndex((item) => item.id === row.id)
  if (index !== -1) {
    const item = form.value.improvementMeasuresList[index]
    // 如果有 id，则记录下来
    if (item.id) {
      idsToDelete.value.push(item.id)
    }
    // console.log('删除的行：', idsToDelete.value)
    // 从列表中移除该行
    form.value.improvementMeasuresList.splice(index, 1)
  }
}

/**
 * 获取完成用户
 */
const nickName = ref('')
const userName = ref('')
const user = ref({})

function getUserInfo() {
  // 获取用户信息
  getUserProfile().then((response) => {
    user.value = response.data
    nickName.value = user.value.nickName
    userName.value = user.value.userName
  })
}

// 获取关联单号
const processNumber = ref()
const documentNumber = ref()
const processNumbers = ref([])

function getTips() {
  getTip(documentNumber.value, processNumber.value)
    .then((response) => {
      processNumbers.value = response.data
    })
    .catch((error) => {})
}

const status = ref()
const idPro = ref()
const identityPro = ref()
const taskIdPro = ref()
const taskNodeIdPro = ref()
const createByOaPro = ref()
const createByTxtPro = ref()
const createTimeOaPro = ref()

// 打开智能审核流转页面（新窗口）
function openCheckpointTurnover() {
  // 构建路径参数
  const pathParams = [
    pushTimes.value,
    form.value.documentNumber,
    isCvm1.value,
    isCvm2.value,
    '1' // 固定的最后一个参数
  ].join('/')

  // 构建完整URL（包含来源页面地址）
  const currentUrl = window.location.href // 当前页面URL
  const targetUrl = `/work/checkpoint-turnover/index/${pathParams}?fromUrl=${encodeURIComponent(currentUrl)}`

  // 新窗口打开
  window.open(targetUrl, '_blank')
}

async function handleClick(num) {
  try {
    // 获取状态
    const statusResponse = await getNum(num)
    console.log('状态返回:', statusResponse.data)
    status.value = statusResponse.data

    switch (status.value) {
      case '不可跳转':
        VXETable.modal.message({
          content: '单据未提交，不可跳转',
          status: 'error'
        })
        break

      case '跳转主任待办':
        const infoResponse = await getInfoNum(num)
        console.log('详情返回:', infoResponse.data)

        // 1. 赋值ref的值（必须通过.value）
        idPro.value = infoResponse.data.id
        identityPro.value = infoResponse.data.nextNodeName
        taskIdPro.value = infoResponse.data.taskId
        taskNodeIdPro.value = infoResponse.data.taskNodeId
        createByOaPro.value = infoResponse.data.createByOa
        createByTxtPro.value = infoResponse.data.createByTxt
        createTimeOaPro.value = infoResponse.data.createTimeOa

        // 2. 拼接URL时使用ref的.value，避免连续斜杠
        const leaderAuditUrl = `/work/FlawpendingAppeal/leaderAuditFlawpendingAppeal/${idPro.value}/${identityPro.value}/${num}/${taskIdPro.value}/${taskNodeIdPro.value}/${createByOaPro.value}/${createByTxtPro.value}/${createTimeOaPro.value}`
        // 3. 优化弹窗方式，降低被拦截概率
        const link = document.createElement('a')
        link.href = leaderAuditUrl
        link.target = '_blank'
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        break

      case '仅查看':
        const onlyReadUrl = `/work/FlawpendingAppeal/onlyRead/${num}`
        // 同样使用a标签方式打开，避免拦截
        const viewLink = document.createElement('a')
        viewLink.href = onlyReadUrl
        viewLink.target = '_blank'
        document.body.appendChild(viewLink)
        viewLink.click()
        document.body.removeChild(viewLink)
        break

      default:
        console.warn('未知状态:', status.value)
        VXETable.modal.message({
          content: '未知状态，无法处理',
          status: 'warning'
        })
    }
  } catch (error) {
    console.error('操作失败:', error) // 打印错误日志，方便调试
    VXETable.modal.message({
      content: '操作失败，请稍后重试',
      status: 'error'
    })
  }
}

watch(
  () => form.value.isOperationPostAppeal,
  (newVal, oldVal) => {
    if (oldVal === '1' && newVal === '0') {
      // 切换为“否”时：将相关字段回滚到初始值
      form.value.appealType = moduleCache.flawAppeal.appealType
      form.value.appealReason = moduleCache.flawAppeal.appealReason

      form.value.flawAnalysisList = cloneDeep(moduleCache.flawAnalysis.list)
      // VXETable.modal.message({ content: '已回滚到初始数据', status: 'info' })
    }
  }
)

watch(
  () => form.value.isSecondAppeal,
  (newVal, oldVal) => {
    if (oldVal === '1' && newVal === '0') {
      // 当从“是”变为“否”时恢复缓存数据
      form.value.appealType = moduleCache.secondAppeal.secAppealType
      form.value.appealReason = moduleCache.secondAppeal.secAppealReason
      form.value.appealReconResult = moduleCache.secondAppeal.appealReconResult
      form.value.appealReconComments = moduleCache.secondAppeal.appealReconComments

      // VXETable.modal.message({ content: '已回滚到二次申诉初始数据', status: 'info' })
    }
  }
)
onMounted(() => {
  // 获取用户列表
  initAllUsers()
  // 定义一个函数来处理依赖form数据的操作
  const handleFormDependentOperations = () => {
    // 根据 documentNumber 获取推送次数等信息
    if (form.value.documentNumber) {
      getByDocumentNumberFlaw(form.value.documentNumber).then((response) => {
        pushTimes.value = response.data.pushTimes
        isCvm1.value = response.data.isCvm1
        isCvm2.value = response.data.isCvm2
      })
    }
  }
  // 根据 recordId 获取表单数据
  if (recordId.value) {
    getFlawpendingPro(recordId.value).then(async (response) => {
      console.log('获取的数据:', response.data)
      // 获取瑕疵责任节点下拉选项
      getXcNodeOptions(response.data.processNumber).then((res) => {
        // 将字符串数组转换为对象数组，每个对象包含 label 和 value
        flawNodeOptions.value = res.data.map((item) => ({
          label: item,
          value: item
        }))
      })
      // 获取申诉倒计时天数  注：此处用的是主表的倒是日期（数字上没有区别）
      getAppealLeftDays(recordId.value).then((res) => {
        appealLeftDays.value = res.data
        console.log('获取的申诉倒计时天数:', appealLeftDays.value)
      })

      // 获取瑕疵主数据
      listAllFlawIssueMdata(response.data.processTypeCode).then((res) => {
        console.log('获取到的瑕疵分类数据:', res.data)
        parseFlawTypeData(res.data)
      })
      form.value = response.data
      // 对赋完值的form的xcNodeDesc 从字符串（;隔开的）转化成数组
      if (form.value.xcNodeDesc) {
        form.value.xcNodeDesc = response.data.xcNodeDesc.split(';')
      }
      processNumber.value = response.data.processNumber
      documentNumber.value = response.data.documentNumber
      // 关键：form 赋值后，调用接口获取改善建议数据
      await getImproveSuggestionsList()
      // 获取关联单号
      getTips()
      // 初始化改善措施表
      initImprovementMeasures()
      // 初始化瑕疵分析表
      initFlawpending()
      // 获取用户初始化信息
      getUserInfo()
      // 现在form已经赋值，可以执行依赖form的操作
      handleFormDependentOperations()
      // 初始化附件表
      loadAllAttachmentLists()
    })
  } else {
    // 如果没有recordId，可能form已经有初始值，直接执行依赖操作
    handleFormDependentOperations()
  }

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

.info-container {
  margin-bottom: 16px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 4px;
}

.info-row {
  display: flex;
  align-items: center; /* 上下居中 */
  gap: 16px;
  flex-wrap: wrap;
  margin-bottom: 12px;
}

.info-item {
  flex: 0 0 23%;
  font-size: 14px;
  color: #606266;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.info-row-required {
  align-items: center;
}

.info-field-group {
  display: flex;
  align-items: center;
  gap: 20px; /* 控制下拉框与倒计天数之间的间距 */
}

.info-label {
  font-size: 14px;
  color: #606266;
  white-space: nowrap;
}

.vxe-select {
  flex: 0 0 23%;
}

.info-countdown {
  flex: 0 0 auto;
  font-size: 14px;
  color: red;
  white-space: nowrap;
}

.info-row-flawAppeal {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding-left: 20px;
}

.flaw-appeal-upload {
  flex: 0 0 60%;

  .el-upload__input {
    width: 100%;
  }
}

/* 折叠面板标题样式 */
.custom-collapse-title {
  position: relative;
  display: inline-flex;
  align-items: center;
  padding-bottom: 4px;
  font-size: 16px;
  font-weight: 700;
}

.custom-collapse-title::before {
  content: '▼';
  color: #1890ff;
  font-size: 14px;
  transform: rotate(180deg);
  margin-right: 8px;
}

.custom-collapse-title::after {
  content: '';
  position: absolute;
  left: -7px;
  right: -10px;
  bottom: 0;
  bottom: 8px; /* 上移下划线位置 */
  height: 2px; /* 加粗下划线 */
  background-color: currentColor;
}

.field-row {
  display: flex;
  flex-direction: column; /* 改为垂直布局 */
  align-items: flex-start; /* 左对齐 */
  width: 100%;
  margin-bottom: 16px;
}

.field-row .vxe-select,
.field-row .vxe-input {
  width: 100%; /* 改为全宽 */
  flex: none; /* 移除flex比例 */
}

.field-row.vertical-layout .info-label {
  width: 100%;
  margin-bottom: 4px;
}

// 仅作用于折叠面板内的字段组的排版
:deep(.el-collapse-item__content) .info-field-group {
  display: flex;
  flex-direction: column; /* 改为垂直布局 */
  align-items: flex-start; /* 左对齐 */
  gap: 16px; /* 调整垂直间距 */
  width: 100%;
}

.el-collapse {
  border: none; /* 移除默认边框 */

  /* 新增折叠面板间距 */
  .el-collapse-item {
    background: #f5f7fa;
    border-radius: 4px;
    padding: 8px;

    /* 保持标题样式统一 */
    .custom-collapse-title {
      font-size: 16px;
      font-weight: 700;
    }
  }
}

.suggestion-section {
  margin-top: 20px;
  padding: 16px;
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.section-header {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}

.suggestion-btn {
  font-size: 16px;
  font-weight: 700;
  padding: 8px 20px;
  border: none;
  background-color: #409eff;
  color: white;
}

.table-bottom-button {
  position: fixed;
  bottom: 20px;
  right: 20px;
  z-index: 999; /* 确保按钮始终在其他元素之上 */
  display: flex;
  gap: 12px;
}

.custom-second-appeal-container {
  display: flex;
  align-items: center; // 垂直居中
  justify-content: flex-start; // 水平左对齐
  padding: 16px 0; // 上下留白，与上下模块保持距离
  gap: 16px;
}

.upload-file .el-upload-dragger {
  padding: 20px 0;
}

.el-upload__text {
  font-size: 14px;
  color: #666;
}

.el-upload__text em {
  color: #409eff;
  font-style: normal;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: -25px; /* 按钮之间的间距 */
}

.compact-btn {
  min-width: 15px;
  padding: 2px 5px;
  font-size: 12px;
}

.process-number-item {
  color: #1890ff;
  cursor: pointer;
  margin-right: 4px;
}

.process-number-item:hover {
  text-decoration: underline;
}

.required-mark {
  color: red;
}
</style>
