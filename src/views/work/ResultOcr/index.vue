<template>
    <div class="app-container">
        <el-row :gutter="20" type="flex">
            <el-col :span="8">
                <el-card class="common-card" style="overflow-y: auto; height: 705px">
                    <template #header>
                        <span><b>单号 ({{documentNumber}})</b></span><br>
                        <span><b>校验信息</b></span>
                    </template>
                    <el-row :gutter="20">
                        <el-col v-for="(pathvalue, index) in pathvalueList" :span="24" :key="index">
                            <el-card style="height: 300px; margin-bottom: 10px">
                                <el-tabs class="demo-tabs" @tab-click="(tab) => handleTabClick(tab, pathvalue)">
                                    <el-tab-pane v-for="(value, index) in pathvalue.value" :key="index">
                                        <template #label>
                                            {{ `校验信息-${pathvalue.itemKey}.${value.times}` }}
                                        </template>
                                        <vxe-table
                                                size="small"
                                                show-overflow
                                                round
                                                resizable
                                                :data="value.list.filter((item) => item.pathField !== 'imagekey')"
                                                height="220"
                                                style="margin-top: 5px; z-index: 0"
                                        >
                                            <vxe-column field="pathField" title="字段名">
                                                <template #default="{ row }">
                          <span
                                  v-if="row.pathField !== 'imagekey' && row.isMarked"
                                  style="color: #f56c6c"
                          >{{ row.pathField }}</span
                          >
                                                    <span v-if="row.pathField !== 'imagekey' && !row.isMarked">{{
                                                        row.pathField
                                                        }}</span>
                                                </template>
                                            </vxe-column>
                                            <vxe-column field="pathValue" title="字段值" min-width="150">
                                                <template #default="{ row }">
                          <span
                                  v-if="row.pathField !== 'imagekey' && row.isMarked"
                                  style="color: #f56c6c"
                          >{{ row.pathValue }}</span
                          >
                                                    <span v-if="row.pathField !== 'imagekey' && !row.isMarked">{{
                                                        row.pathValue
                                                        }}</span>
                                                </template>
                                            </vxe-column>
                                        </vxe-table>
                                    </el-tab-pane>
                                </el-tabs>
                            </el-card>
                        </el-col>
                    </el-row>
                </el-card>
            </el-col>
            <el-col :span="16">
                <el-card class="common-card" v-loading="ocrLoading" element-loading-text="附件加载中...">
                    <template #header>
            <span
            ><b>附件预览 - {{ pdfTitle }}</b></span
            >
                    </template>
                    <div class="iframe-container" v-if="showPdf">
<!--                                          <iframe :src="ocrInfo.fileUrl"  width="100%"-->
<!--                                                  height="100%;" z-index="1" v-if="ocrInfo.fileType === 'iframe'"></iframe>-->
                        <div style="width: 922px; height: 591px;z-index: 1" v-show="ocrInfo.fileType == 'pdf'">
                            <PDFViewer
                                    page-scale="page-fit"
                                    width="100%"
                                    height="100%"
                                    theme="light"
                                    :src="ocrInfo.fileUrl"
                            />
                        </div>
                        <!--(2)图片-->
                        <image-preview
                                v-if="
                ocrInfo.fileType === 'jpg' ||
                ocrInfo.fileType === 'png' ||
                ocrInfo.fileType === 'jpeg'
              "
                                :src="ocrInfo.fileUrl"
                                width="100%"
                                height="100%"
                        />
                        <!--其他附件类型-->
                        <div
                                v-if="ocrInfo.fileType === 'kong'"
                                style="height: 100%; width: 100%; display: grid; place-items: center"
                        >
                            <el-row>
                                <el-col :span="24">
<!--                                    <h1>暂无附件 / 附件类型不支持</h1>-->
                                  <h1>该校验点未匹配到附件</h1>
                                </el-col>
                            </el-row>
                        </div>
                    </div>
                    <div style="margin-top: 10px; height: 20px">
                        <el-row v-if="false" :gutter="10" justify="center">
                            <el-col :span="2.5">
                                <el-button type="info" icon="ArrowLeftBold" @click="ocrSelectLeft">向前</el-button>
                            </el-col>
                            <el-col :span="2.5">
                                <el-button type="info" icon="ArrowRightBold" @click="ocrSelectRight"
                                >向后</el-button
                                >
                            </el-col>
                        </el-row>
                    </div>
                </el-card>
            </el-col>
        </el-row>

        <vxe-modal v-model="showAllPath" show-zoom resize width="1200" destroy-on-close height="700">
            <el-row :gutter="20" style="width: 100%">
                <el-col :span="8" v-for="(table, index) in showAllPathList.value" :key="index">
                    <vxe-table
                            size="small"
                            show-overflow
                            round
                            border
                            resizable
                            :data="table.list"
                            style="margin-top: 5px"
                    >
                        <vxe-column field="pathField" title="字段名" :min-width="50">
                            <template #default="{ row }">
                                <span v-if="row.isMarked" style="color: #f56c6c">{{ row.pathField }}</span>
                                <span v-else>{{ row.pathField }}</span>
                            </template>
                        </vxe-column>
                        <vxe-column field="pathValue" title="字段值">
                            <template #default="{ row }">
                                <span v-if="row.isMarked" style="color: #f56c6c">{{ row.pathValue }}</span>
                                <span v-else>{{ row.pathValue }}</span>
                            </template>
                        </vxe-column>
                    </vxe-table>
                </el-col>
            </el-row>
        </vxe-modal>

        <el-card class="common-card">
            <template #header>
                <el-row :gutter="18.5" justify="space-between">
                    <el-col :span="1.5">
                        <span><b>全部附件信息</b></span>
                    </el-col>
                    <el-col :span="18.5">
                        <el-row :gutter="10">
                            <el-col :span="6">
                              <el-badge :value="focNum" class="item" style="width: 100%">
                                <el-button style="width: 100%" @click="handlefile">FOC上传附件</el-button>
                              </el-badge>
                            </el-col>
                            <el-col :span="6" v-if="new Date(time) > new Date(times)">
                                <el-badge :value="epmNum" class="item" style="width: 100%">
                                    <el-button style="width: 100%" @click="epmfile">EPM原始附件</el-button>
                                </el-badge>
                            </el-col>
                            <el-col :span="6"  v-if="new Date(time) < new Date(times)">
                                <el-popover
                                        ref="popover"
                                        placement="top"
                                        title="原始附件列表"
                                        :width="600"
                                        trigger="hover"
                                >
                                    <template #reference>
                                        <el-badge :value="originAttachmentNum" class="item" style="width: 100%">
                                            <el-button style="width: 100%">EPM原始附件</el-button>
                                        </el-badge>
                                    </template>
                                    <el-table
                                            ref="fileTableRef"
                                            :data="originUrls.originAttachmentUrl"
                                            :width="450"
                                            border
                                            stripe
                                    >
                                        <el-table-column label="地址" prop="url" align="center" show-overflow-tooltip>
                                            <template #default="scope">
                                                <el-link type="primary" :href="scope.row.url" target="blank">{{
                                                    scope.row.url
                                                    }}</el-link>
                                            </template>
                                        </el-table-column>
                                    </el-table>
                                    <div></div>
                                </el-popover>
                            </el-col>
                          <el-col :span="6">
                                <el-badge :value="originImageNum" style="width: 100%">
                                    <el-button
                                            style="width: 100%"
                                            @click="windowOpen(originUrls.originImageUrl[0].url)"
                                    >EPM原始影像</el-button
                                    >
                                </el-badge>
                            </el-col>
                          <el-col :span="6">
                            <el-badge :value="epmContractNum" class="item" style="width: 100%">
                              <el-button style="width: 100%" @click="epmContractFile">EPM原始合同</el-button>
                            </el-badge>
                          </el-col>
                        </el-row>
                    </el-col>
                </el-row>
            </template>

            <el-tabs>
                <el-tab-pane
                        v-for="(fileItem, index1) in fileCollectList"
                        :key="index1"
                        :label="fileTypeNameReflect(fileItem.type)"
                >
                    <el-table
                            :key="'table' + tableData.key"
                            ref="tableRef"
                            v-loading="loading"
                            highlight-current-row
                            border
                            height="300"
                            :data="fileItem.value"
                            @header-dragend="handleHeaderDragend"
                            @selection-change="handleSelectionChange"
                            @current-change="onClickRow"
                            :row-key="getRowKey"
                            :default-sort="{ prop: 'isRelated', order: 'descending' }"
                    >
                        <template v-for="(item, index2) of getFileColumnSetting(fileItem.type)" :key="index2">
                            <!--选择框-->
                            <el-table-column
                                    v-if="item.prop === 'selection'"
                                    type="selection"
                                    width="55"
                                    align="center"
                            />
                            <!--序号-->
                            <el-table-column
                                    v-else-if="item.prop === 'orderNum'"
                                    :prop="item.prop"
                                    :label="item.label"
                                    :width="item.width"
                                    align="center"
                            >
                                <template #default="{ $index }">
                                    <span>{{ (queryParams.pageNum - 1) * queryParams.pageSize + $index + 1 }}</span>
                                </template>
                            </el-table-column>
                            <el-table-column
                                    v-else-if="item.prop === 'fileUrl'"
                                    :prop="item.prop"
                                    :label="item.label"
                                    :width="item.width"
                                    align="center"
                            >
                                <template #default="scope">
                                    <image-preview :src="scope.row.fileUrl" :height="40" />
                                </template>
                            </el-table-column>
                          <el-table-column
                                  v-else-if="item.prop === 'amountWithTax'"
                                  :prop="item.prop"
                                  :label="item.label"
                                  :width="item.width"
                                  header-align="center"
                                  align="right"
                          >
                            <template #default="scope">
                              {{ formatAmount(scope.row.amountWithTax) }}
                            </template>
                          </el-table-column>
                          <el-table-column
                                  v-else-if="item.prop === 'insureVehicletaxamount'"
                                  :prop="item.prop"
                                  :label="item.label"
                                  :width="item.width"
                                  header-align="center"
                                  align="right"
                          >
                            <template #default="scope">
                              {{
                                !isNaN(Number(scope.row.insureVehicletaxamount))
                                        ? formatAmount(Number(scope.row.insureVehicletaxamount))
                                        : scope.row.insureVehicletaxamount
                              }}
                            </template>
                          </el-table-column>
                          <el-table-column
                                  v-else-if="item.prop === 'insureInsurancepremium'"
                                  :prop="item.prop"
                                  :label="item.label"
                                  :width="item.width"
                                  header-align="center"
                                  align="right"
                          >
                            <template #default="scope">
                              {{
                                !isNaN(Number(scope.row.insureInsurancepremium))
                                        ? formatAmount(Number(scope.row.insureInsurancepremium))
                                        : scope.row.insureInsurancepremium
                              }}
                            </template>
                          </el-table-column>
                          <el-table-column
                                  v-else-if="item.prop === 'repairTotacarservicefee'"
                                  :prop="item.prop"
                                  :label="item.label"
                                  :width="item.width"
                                  header-align="center"
                                  align="right"
                          >
                            <template #default="scope">
                              {{
                                !isNaN(Number(scope.row.repairTotacarservicefee))
                                        ? formatAmount(Number(scope.row.repairTotacarservicefee))
                                        : scope.row.repairTotacarservicefee
                              }}
                            </template>
                          </el-table-column>
                          <el-table-column
                                  v-else-if="item.prop === 'receiptTotalprice'"
                                  :prop="item.prop"
                                  :label="item.label"
                                  :width="item.width"
                                  header-align="center"
                                  align="right"
                          >
                            <template #default="scope">
                              {{
                                !isNaN(Number(scope.row.receiptTotalprice))
                                        ? formatAmount(Number(scope.row.receiptTotalprice))
                                        : scope.row.receiptTotalprice
                              }}
                            </template>
                          </el-table-column>
                          <el-table-column
                                  v-else-if="item.prop === 'travelTotalcarfee'"
                                  :prop="item.prop"
                                  :label="item.label"
                                  :width="item.width"
                                  header-align="center"
                                  align="right"
                          >
                            <template #default="scope">
                              {{
                                !isNaN(Number(scope.row.travelTotalcarfee))
                                        ? formatAmount(Number(scope.row.travelTotalcarfee))
                                        : scope.row.travelTotalcarfee
                              }}
                            </template>
                          </el-table-column>
                          <el-table-column
                                  v-else-if="item.prop === 'hotelRoomamount'"
                                  :prop="item.prop"
                                  :label="item.label"
                                  :width="item.width"
                                  header-align="center"
                                  align="right"
                          >
                            <template #default="scope">
                              {{
                                !isNaN(Number(scope.row.hotelRoomamount))
                                        ? formatAmount(Number(scope.row.hotelRoomamount))
                                        : scope.row.hotelRoomamount
                              }}
                            </template>
                          </el-table-column>
                          <el-table-column
                                  v-else-if="item.prop === 'hotelAmount'"
                                  :prop="item.prop"
                                  :label="item.label"
                                  :width="item.width"
                                  header-align="center"
                                  align="right"
                          >
                            <template #default="scope">
                              {{
                                !isNaN(Number(scope.row.hotelAmount))
                                        ? formatAmount(Number(scope.row.hotelAmount))
                                        : scope.row.hotelAmount
                              }}
                            </template>
                          </el-table-column>
                          <el-table-column
                                  v-else-if="item.prop === 'driveTotalparkfee'"
                                  :prop="item.prop"
                                  :label="item.label"
                                  :width="item.width"
                                  header-align="center"
                                  align="right"
                          >
                            <template #default="scope">
                              {{
                                !isNaN(Number(scope.row.driveTotalparkfee))
                                        ? formatAmount(Number(scope.row.driveTotalparkfee))
                                        : scope.row.driveTotalparkfee
                              }}
                            </template>
                          </el-table-column>
                          <el-table-column
                                  v-else-if="item.prop === 'driveTotaltollfee'"
                                  :prop="item.prop"
                                  :label="item.label"
                                  :width="item.width"
                                  header-align="center"
                                  align="right"
                          >
                            <template #default="scope">
                              {{
                                !isNaN(Number(scope.row.driveTotaltollfee))
                                        ? formatAmount(Number(scope.row.driveTotaltollfee))
                                        : scope.row.driveTotaltollfee
                              }}
                            </template>
                          </el-table-column>
                          <el-table-column
                                  v-else-if="item.prop === 'driveTotalfuelfee'"
                                  :prop="item.prop"
                                  :label="item.label"
                                  :width="item.width"
                                  header-align="center"
                                  align="right"
                          >
                            <template #default="scope">
                              {{
                                !isNaN(Number(scope.row.driveTotalfuelfee))
                                        ? formatAmount(Number(scope.row.driveTotalfuelfee))
                                        : scope.row.driveTotalfuelfee
                              }}
                            </template>
                          </el-table-column>
                          <el-table-column
                                  v-else-if="item.prop === 'driveTotalrentfee'"
                                  :prop="item.prop"
                                  :label="item.label"
                                  :width="item.width"
                                  header-align="center"
                                  align="right"
                          >
                            <template #default="scope">
                              {{
                                !isNaN(Number(scope.row.driveTotalrentfee))
                                        ? formatAmount(Number(scope.row.driveTotalrentfee))
                                        : scope.row.driveTotalrentfee
                              }}
                            </template>
                          </el-table-column>
                          <el-table-column
                                  v-else-if="item.prop === 'chargeTotalfeenoteprice'"
                                  :prop="item.prop"
                                  :label="item.label"
                                  :width="item.width"
                                  header-align="center"
                                  align="right"
                          >
                            <template #default="scope">
                              {{
                                !isNaN(Number(scope.row.chargeTotalfeenoteprice))
                                        ? formatAmount(Number(scope.row.chargeTotalfeenoteprice))
                                        : scope.row.chargeTotalfeenoteprice
                              }}
                            </template>
                          </el-table-column>
                          <el-table-column
                                  v-else-if="item.prop === 'tollTotalfee'"
                                  :prop="item.prop"
                                  :label="item.label"
                                  :width="item.width"
                                  header-align="center"
                                  align="right"
                          >
                            <template #default="scope">
                              {{
                                !isNaN(Number(scope.row.tollTotalfee))
                                        ? formatAmount(Number(scope.row.tollTotalfee))
                                        : scope.row.tollTotalfee
                              }}
                            </template>
                          </el-table-column>
                          <el-table-column
                                  v-else-if="item.prop === 'reFundRmbB'"
                                  :prop="item.prop"
                                  :label="item.label"
                                  :width="item.width"
                                  header-align="center"
                                  align="right"
                          >
                            <template #default="scope">
                              {{
                                !isNaN(Number(scope.row.reFundRmbB))
                                        ? formatAmount(Number(scope.row.reFundRmbB))
                                        : scope.row.reFundRmbB
                              }}
                            </template>
                          </el-table-column>
                          <el-table-column
                                  v-else-if="item.prop === 'reFundRmbS'"
                                  :prop="item.prop"
                                  :label="item.label"
                                  :width="item.width"
                                  header-align="center"
                                  align="right"
                          >
                            <template #default="scope">
                              {{
                                formatAmount(scope.row.reFundRmbS)
                              }}
                            </template>
                          </el-table-column>
                          <el-table-column
                                  v-else-if="item.prop === 'taxTotalAmount'"
                                  :prop="item.prop"
                                  :label="item.label"
                                  :width="item.width"
                                  header-align="center"
                                  align="right"
                          >
                            <template #default="scope">
                              {{
                                !isNaN(Number(scope.row.taxTotalAmount))
                                        ? formatAmount(Number(scope.row.taxTotalAmount))
                                        : scope.row.taxTotalAmount
                              }}
                            </template>
                          </el-table-column>
                            <el-table-column
                                    v-else-if="item.prop === 'isRelated'"
                                    :prop="item.prop"
                                    :label="item.label"
                                    :width="item.width"
                                    align="center"
                                    sortable
                                    :filters="[
                  { text: '关联', value: true },
                  { text: '未关联', value: false }
                ]"
                                    :filter-method="filterHandler"
                            >
                                <template #default="scope">
                                    <vxe-switch
                                            v-model="scope.row.isRelated"
                                            open-label="是"
                                            :open-value="true"
                                            :close-value="false"
                                            close-label="否"
                                            @change="switchIsRelated(scope.row.invoiceName, scope.row.isRelated)"
                                    ></vxe-switch>
                                </template>
                            </el-table-column>
                            <el-table-column
                                    v-else-if="item.prop === 'operate'"
                                    :prop="item.prop"
                                    :label="item.label"
                                    :width="item.width"
                                    align="center"
                            >
                                <template #default="scope">
                                    <el-button
                                            type="primary"
                                            plain
                                            icon="Download"
                                            text
                                            @click="downloadAttach(scope.row)"
                                    >下载</el-button
                                    >
                                </template>
                            </el-table-column>
                            <el-table-column
                                    v-else
                                    :prop="item.prop"
                                    :label="item.label"
                                    :width="item.width"
                                    align="center"
                                    show-overflow-tooltip
                            >
                            </el-table-column>
                            <!-- 以下是一些column的模板
                      //1. 时间
                        <template #default="scope">
                          <span>{{ parseTime(scope.row.Field, '{y}-{m}-{d}') }}</span>
                        </template>
                      //2. 图片展示
                        <template #default="scope">
                          <image-preview :src="scope.row.Field" :width="50" :height="50"/>
                        </template>
                      //3. el-tag字典
                        <template #default="scope">
                          <dict-tag :options="dictType" :value="scope.row.Field"/>
                          <dict-tag :options="dictType" :value="scope.row.Field"/>
                        </template>
                        -->
                        </template>
                    </el-table>
                </el-tab-pane>
            </el-tabs>
        </el-card>

        <el-dialog v-model="dialogVisible" title="附件清单" width="900px">
            <el-row>
                <el-descriptions title="当前附件"> </el-descriptions>
                <el-table
                        :data="tableDatafoc"
                        style="width: 100%"
                        border
                        :header-cell-style="{ textAlign: 'center' }"
                        :cell-style="{ textAlign: 'center' }"
                >
                    <el-table-column label="文件名" width="350">
                        <template #default="scope">
              <span style="color: #00afff" @click="viewPdfs(scope.row)">
                {{ JSON.parse(scope.row.url).fileName }}</span
              >
                        </template>
                    </el-table-column>
                    <el-table-column prop="createTime" label="上传时间" width="170"> </el-table-column>
                    <el-table-column prop="createBy" label="上传人"> </el-table-column>
                    <el-table-column label="操作" width="180">
                        <template #default="scope">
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
                        style="width: 900px"
                        action="/prod-api/file/aws-s3/foc-upload"
                        :on-success="handleSuccess"
                        :on-remove="handleRemove"
                        :headers="headers"
                        :file-list="fileList"
                >
                    <el-icon class="el-icon--upload"><upload-filled /></el-icon>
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

        <el-dialog v-model="dialogVisiblePool" title="附件清单" width="900px">
            <el-row>
                <el-descriptions title="当前附件"> </el-descriptions>
                <el-table
                        :data="tableDatafoc"
                        style="width: 100%"
                        border
                        :header-cell-style="{ textAlign: 'center' }"
                        :cell-style="{ textAlign: 'center' }"
                >
                    <el-table-column label="文件名" width="350">
                        <template #default="scope">
              <span style="color: #00afff" @click="viewPdfs(scope.row)">
                {{ JSON.parse(scope.row.url).fileName }}</span
              >
                        </template>
                    </el-table-column>
                    <el-table-column prop="createTime" label="上传时间" width="170"> </el-table-column>
                    <el-table-column prop="createBy" label="上传人"> </el-table-column>
                    <el-table-column label="操作" width="180">
                        <template #default="scope">
                            <el-button type="success" @click="filedownloads(scope.row)">下载</el-button>
                        </template>
                    </el-table-column>
                </el-table>
            </el-row>
            <template #footer>
        <span class="dialog-footer">
          <el-button type="primary" @click="end">取消</el-button>
        </span>
            </template>
        </el-dialog>

        <el-dialog v-model="dialogVisibleEpmContract" title="附件清单"  width="500px">
          <el-row>
            <el-descriptions title="当前附件"> </el-descriptions>
            <el-table
                    :data="tableDataEpmContract"
                    style="width: 100%"
                    border
                    :header-cell-style="{ textAlign: 'center' }"
                    :cell-style="{ textAlign: 'center' }"
            >
              <el-table-column prop="originContractCode" label="合同编号" width="458">
                <template #default="scope">
<!--                  <el-link type="primary" :href="scope.row.originContractUrl" target="_blank">{{ scope.row.originContractCode}}</el-link>-->
                  <el-link
                          type="primary"
                          @click="handleContractLinkClick(scope.row.originContractUrl)"
                          target="_blank"
                  >
                    {{ scope.row.originContractCode }}
                  </el-link>
                </template>
              </el-table-column>
            </el-table>
          </el-row>
        </el-dialog>

        <el-dialog v-model="dialogVisibleEpm" title="附件清单" width="900px"  >
            <el-row>
                <el-descriptions title="当前附件"> </el-descriptions>
                <el-table
                        :data="tableDataEpm"
                        style="width: 100%"
                        border
                        :header-cell-style="{ textAlign: 'center' }"
                        :cell-style="{ textAlign: 'center' }"
                >
                    <el-table-column prop="originAttachmentName" label="文件名" width="350">
                        <template #default="scope">
                            <el-link type="primary" :href="scope.row.originAttachmentUrl" target="_blank">{{ scope.row.originAttachmentName }}</el-link>
                        </template>
                    </el-table-column>
                    <el-table-column prop="originAttachmentCreateAt" label="上传时间" width="170"> </el-table-column>
                    <el-table-column prop="originAttachmentCreateByTxt" label="上传人"> </el-table-column>
                </el-table>
            </el-row>
        </el-dialog>
        <el-dialog class="iframe-container" v-model="showPdf1" style="width: 1000px; height: 800px">
            <!--(1)image-->
            <image-preview
                    height="500px;"
                    :src="viewPdf"
                    v-if="viewPdf.includes('.png') || viewPdf.includes('.jpg') || viewPdf.includes('.jpeg')"
            />
            <!--(2)pdf-->
            <iframe
                    id="myIframe"
                    width="100%"
                    allowfullscreen="true"
                    :src="viewPdf"
                    height="700px"
                    v-else-if="viewPdf.includes('.pdf')"
            ></iframe>
            <button
                    class="fullscreen-button"
                    @click="toggleFullScreen"
                    v-if="!viewPdf.includes('.jpg') && !viewPdf.includes('.png') && !viewPdf.includes('.jpeg')"
            >
                全屏
            </button>
        </el-dialog>
    </div>
</template>

<script setup>
import {
    listResultOcrByDocumentNumber,
    getOcrLink,
    saveOcrLink,
    getUrlByImageKey
} from '@//api/work/ResultOcr'
import Sortable from 'sortablejs'
import { getlayout } from '@//api/system/layout'
import { getCurrentInstance, nextTick, onMounted, onUnmounted, reactive, ref, toRefs } from 'vue'
import { useRoute } from 'vue-router'
import XEUtils from 'xe-utils'
import {
    getOriginUrls,
    getFocFileByDocumentNumber,
    fileSave,
    delFile,
    getEpmFileByDocumentNumber,
    getEpmContractFileByDocumentNumber,
    getTime,
    getEpmNumber,
    getEpmContractNumber,
    getContactUrl
} from '@//api/work/epmpending'
import { getPathValueByCheckpointId } from '@//api/work/DocumentAudit'
import { getCvmAwsUrl, getFileUrl, filedownload } from '@//file/awsFile'
import { getToken } from '@//utils/auth'
import PDFViewer from '@//components/PDFViewer/PDFViewer.vue'
import VXETable from 'vxe-table'
import { getUserProfile } from '@//api/system/user'
import { decryptData } from '@//utils/cryptoUtils';


/** 变量 */
const { proxy } = getCurrentInstance()

const resultOcrList = ref([])
const loading = ref(true)
const ids = ref([])
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const pane = ref('pane-1.0')
const fileTableRef = ref()
const contractTableRef=ref()
const time =ref("")
const times = ref("2024-12-04 22:05:59")
const windowOpen = (url) => {
    window.open(url, '_blank')
}
// 单据号
const documentNumber = ref()

// pushTimes
const pushTimes = ref()
// 费用行号
const itemNo = ref()
// 校验点号
const checkpointId = ref()

// 是否从任务池跳转过来
const isFromPool = ref(null)

// 附件展示区域加载
const ocrLoading = ref(false)
const pdfTitle = ref('未知')

// 附件信息
const ocrInfo = ref({
    id: null,
    invoiceCode: null,
    invoiceNo: null,
    sellerName: null,
    sellerTaxNumber: null,
    purchaserName: null,
    invoiceDate: null,
    invoiceAccDate: null,
    fileUrl: null,
    type: null
})

function resetInvoInfo() {
    ocrInfo.value = {
        id: null,
        invoiceCode: null,
        invoiceNo: null,
        sellerName: null,
        sellerTaxNumber: null,
        purchaserName: null,
        invoiceDate: null,
        invoiceAccDate: null,
        fileUrl: null,
        type: null
    }
}

const currInfo = reactive({
    documentId: null,
    itemNo: null,
    checkpointId: null
})
// 原始合同数量
const originContractNum = ref(0)
// 原始附件数量
const originAttachmentNum = ref(0)
// 原始影像数量
const originImageNum = ref(0)

const originUrls = ref({
    originContractUrl: [],
    originAttachmentUrl: [],
    originImageUrl: []
})

// foc附件弹窗
const dialogVisible = ref(false)
const dialogVisibleEpm = ref(false)
const dialogVisibleEpmContract = ref(false)
const dialogVisiblePool = ref(false)
const fileList = ref([])
const epmList = ref([])
const epmContractFileList = ref([])
const headers = ref({ Authorization: `Bearer ${getToken()}` })
const tableDatafoc = ref([])
const tableDataEpm = ref([])
const tableDataEpmContract = ref([])
const viewPdf = ref('')

// 用户信息
const user = ref({})

function resetOriginUrls() {
    originUrls.value = {
        originContractUrl: [],
        originAttachmentUrl: [],
        originImageUrl: []
    }
    // 原始合同数量
    epmContractNum.value=0
    // 原始附件数量
    originAttachmentNum.value = 0
    // 原始影像数量
    originImageNum.value = 0
}

/** 显隐列相关配置 */
let sortable
const tableRef = ref()
const route = useRoute()

const tableData = reactive({
    key: new Date().getTime(),
    data: [],
    // 列信息
    checkedColumnList: [
        {
            label: '序号',
            prop: 'orderNum',
            width: '60',
            visible: true
        },
        {
            label: '附件来源',
            prop: 'invoiceSource',
            width: '150',
            visible: true
        },
        {
            label: '附件类型',
            prop: 'type',
            width: '150',
            visible: true
        },
        {
            label: '发票号码',
            prop: 'invoiceCode',
            width: '150',
            visible: true
        },
        {
            label: '发票代码',
            prop: 'invoiceNo',
            width: '150',
            visible: true
        },
        {
            label: '销方名称',
            prop: 'sellerName',
            width: '200',
            visible: true
        },
        {
            label: '购方名称',
            prop: 'purchaserName',
            width: '200',
            visible: true
        },
        {
            label: '开票日期',
            prop: 'invoiceDate',
            width: '150',
            visible: true
        },
        {
            label: '发票账期',
            prop: 'invoiceAccDate',
            width: '150',
            visible: true
        },
        {
            label: '发票含税金额',
            prop: 'amountWithTax',
            width: '150',
            visible: true
        },
        {
            label: '是否关联',
            prop: 'isRelated',
            width: '150',
            visible: true
        },
        {
            label: '影像',
            prop: 'fileUrl',
            width: '150',
            visible: true
        },
        {
            label: '操作',
            prop: 'operate',
            width: '150',
            visible: true
        }
    ]
})

// 各种附件的列信息
const fileTypeColumn = ref({
    保单: [
        { label: '序号', prop: 'orderNum', width: '60', visible: true },
        { label: '险种', prop: 'insureInsuretype', width: '150', visible: true },
        { label: '车牌号码', prop: 'insureCarno', width: '150', visible: true },
        { label: '代收车船税合计金额', prop: 'insureVehicletaxamount', width: '150', visible: true },
        { label: '是否为英文保单', prop: 'insureIsenglish', width: '150', visible: true },
        { label: '被保险人', prop: 'insureInsured', width: '150', visible: true },
        { label: '保险公司', prop: 'insureInsurer', width: '150', visible: true },
        { label: '保险费合计', prop: 'insureInsurancepremium', width: '150', visible: true },
        { label: '是否有盖章', prop: 'insureIsseal', width: '150', visible: true },
        { label: '盖章的单位名称', prop: 'insureSealname', width: '150', visible: true },
        // { label: '原始文本', prop: 'insureContent', width: '150', visible: true },
        { label: '是否关联', prop: 'isRelated', width: '150', visible: true },
        { label: '影像', prop: 'fileUrl', width: '150', visible: true },
        { label: '操作', prop: 'operate', width: '150', visible: true }
    ],
    收费通知: [
        { label: '序号', prop: 'orderNum', width: '60', visible: true },
        { label: '合计金额', prop: 'chargeTotalfeenoteprice', width: '150', visible: true },
        { label: '付款单位', prop: 'chargePayer', width: '150', visible: true },
        { label: '是否有盖章', prop: 'chargeIsseal', width: '150', visible: true },
        { label: '盖章的单位名称', prop: 'chargeSealname', width: '150', visible: true },
        // { label: '原始文本', prop: 'chargeContent', width: '150', visible: true },
        { label: '是否关联', prop: 'isRelated', width: '150', visible: true },
        { label: '影像', prop: 'fileUrl', width: '150', visible: true },
        { label: '操作', prop: 'operate', width: '150', visible: true }
    ],
    检测报告: [
        { label: '序号', prop: 'orderNum', width: '60', visible: true },
        { label: '委托单位名称', prop: 'detectionPrincipal', width: '150', visible: true },
        { label: '项目名称', prop: 'detectionItem', width: '150', visible: true },
        { label: '是否有盖章', prop: 'detectionIsseal', width: '150', visible: true },
        { label: '盖章的单位名称', prop: 'detectionSealname', width: '150', visible: true },
        // { label: '原始文本', prop: 'detectionContent', width: '150', visible: true },
        { label: '是否关联', prop: 'isRelated', width: '150', visible: true },
        { label: '影像', prop: 'fileUrl', width: '150', visible: true },
        { label: '操作', prop: 'operate', width: '150', visible: true }
    ],
    行程单: [
        { label: '序号', prop: 'orderNum', width: '60', visible: true },
        { label: '合计金额', prop: 'travelTotalcarfee', width: '150', visible: true },
        { label: '行程开始日期', prop: 'travelStartdate', width: '150', visible: true },
        { label: '行程结束日期', prop: 'travelEnddate', width: '150', visible: true },
        { label: '车型是否全部为经济型或快车', prop: 'travelCartype', width: '150', visible: true },
        { label: '是否关联', prop: 'isRelated', width: '150', visible: true },
        { label: '影像', prop: 'fileUrl', width: '150', visible: true },
        { label: '操作', prop: 'operate', width: '150', visible: true }
    ],
    车辆维修清单: [
        { label: '序号', prop: 'orderNum', width: '60', visible: true },
        { label: '车牌号码', prop: 'repairCarnoservice', width: '150', visible: true },
        { label: '总金额', prop: 'repairTotacarservicefee', width: '150', visible: true },
        // { label: '原始文本', prop: 'repairContent', width: '150', visible: true },
        { label: '是否关联', prop: 'isRelated', width: '150', visible: true },
        { label: '影像', prop: 'fileUrl', width: '150', visible: true },
        { label: '操作', prop: 'operate', width: '150', visible: true }
    ],
    车辆行驶记录单: [
        { label: '序号', prop: 'orderNum', width: '60', visible: true },
        { label: '使用人', prop: 'driveUser', width: '150', visible: true },
        {
            label: '行车日期中包含几个不同的月份',
            prop: 'driveNoofcartripmonth',
            width: '150',
            visible: true
        },
        {
            label: '行车记录月份/行车日期所在月份',
            prop: 'driveCartripmonth',
            width: '150',
            visible: true
        },
        { label: '是否只有一个相同的车牌号', prop: 'driveIssamecarno', width: '150', visible: true },
        { label: '车牌号码', prop: 'driveCarno', width: '150', visible: true },
        { label: '停车费合计', prop: 'driveTotalparkfee', width: '150', visible: true },
        { label: '过路费/路桥费合计', prop: 'driveTotaltollfee', width: '150', visible: true },
        { label: '油电费合计', prop: 'driveTotalfuelfee', width: '150', visible: true },
        { label: '租车费合计', prop: 'driveTotalrentfee', width: '150', visible: true },
        {
            label: '是否有经理/部门经理审核人签字',
            prop: 'driveIsmanagersignature',
            width: '150',
            visible: true
        },
        { label: '是否有行政/人事审核人签字', prop: 'driveIshrsignature', width: '150', visible: true },
        { label: '是否有总经理签字', prop: 'driveIsheadsignature', width: '150', visible: true },
        {
            label: '附件标题是否含“补”关键字',
            prop: 'driveIstypeallowance',
            width: '150',
            visible: true
        },
        {
            label: '附件内容是否含“补”关键字',
            prop: 'driveIscontentallowance',
            width: '150',
            visible: true
        },
        // { label: '原始文本', prop: 'driveContent', width: '150', visible: true },
        { label: '是否关联', prop: 'isRelated', width: '150', visible: true },
        { label: '影像', prop: 'fileUrl', width: '150', visible: true },
        { label: '操作', prop: 'operate', width: '150', visible: true }
    ],
    通行费电子票据汇总单: [
        { label: '序号', prop: 'orderNum', width: '60', visible: true },
        { label: '车牌号码', prop: 'tollCarno', width: '150', visible: true },
        { label: '总金额', prop: 'tollTotalfee', width: '150', visible: true },
        { label: '通行日期（年月）', prop: 'tollCartripmonth', width: '150', visible: true },
        { label: '购买方名称', prop: 'tollUser', width: '150', visible: true },
        { label: '是否关联', prop: 'isRelated', width: '150', visible: true },
        { label: '影像', prop: 'fileUrl', width: '150', visible: true },
        { label: '操作', prop: 'operate', width: '150', visible: true }
    ],
    酒店住宿水单: [
        { label: '序号', prop: 'orderNum', width: '60', visible: true },
        { label: '抵店日期', prop: 'hotelCheckindate', width: '150', visible: true },
        { label: '离店日期', prop: 'hotelCheckoutdate', width: '150', visible: true },
        { label: '入住人1', prop: 'hotelCustomernameone', width: '150', visible: true },
        { label: '入住人2', prop: 'hotelCustomernametwo', width: '150', visible: true },
        { label: '消费合计金额', prop: 'hotelAmount', width: '150', visible: true },
        { label: '房费合计金额（仅针对住宿费）', prop: 'hotelRoomamount', width: '150', visible: true },
        { label: '是否含早餐', prop: 'hotelIsbreakfast', width: '150', visible: true },
        { label: '是否关联', prop: 'isRelated', width: '150', visible: true },
        { label: '影像', prop: 'fileUrl', width: '150', visible: true },
        { label: '操作', prop: 'operate', width: '150', visible: true }
    ],
    验收单: [
        { label: '序号', prop: 'orderNum', width: '60', visible: true },
        { label: '合计金额', prop: 'receiptTotalprice', width: '150', visible: true },
        { label: '是否有验收签字或审批流程', prop: 'receiptIssignature', width: '150', visible: true },
        { label: '是否有盖章', prop: 'receiptIsseal', width: '150', visible: true },
        { label: '盖章的单位名称', prop: 'receiptSealname', width: '150', visible: true },
        { label: '是否关联', prop: 'isRelated', width: '150', visible: true },
        { label: '影像', prop: 'fileUrl', width: '150', visible: true },
        { label: '操作', prop: 'operate', width: '150', visible: true }
    ],
    税费单详细信息: [
        { label: '序号', prop: 'orderNum', width: '60', visible: true },
        { label: '税种', prop: 'taxType', width: '150', visible: true },
        { label: '监管方式', prop: 'taxSupervision', width: '150', visible: true },
        { label: '税款金额', prop: 'taxTotalAmount', width: '150', visible: true },
        { label: '消费使用单位', prop: 'taxUnit', width: '150', visible: true },
        { label: '收款国库', prop: 'taxTreasury', width: '150', visible: true },
        { label: '是否关联', prop: 'isRelated', width: '150', visible: true },
        { label: '影像', prop: 'fileUrl', width: '150', visible: true },
        { label: '操作', prop: 'operate', width: '150', visible: true }
    ],
    退款申请书: [
        { label: '我司企业名称', prop: 'reFundMyCompany', width: '60', visible: true },
        { label: '付款公司名称', prop: 'reFundPayCompany', width: '150', visible: true },
        { label: '人民币(大写金额)', prop: 'reFundRmbB', width: '150', visible: true },
        { label: '人民币(小写金额)', prop: 'reFundRmbS', width: '150', visible: true },
        { label: '收款人名称', prop: 'reFundPayee', width: '150', visible: true },
        { label: '银行账号', prop: 'reFundBankAccount', width: '150', visible: true },
        { label: '开户银行', prop: 'reFundBankDeposit', width: '150', visible: true },
        { label: '联行号', prop: 'reFundJoint', width: '150', visible: true },
        { label: '是否关联', prop: 'isRelated', width: '150', visible: true },
        { label: '影像', prop: 'fileUrl', width: '150', visible: true },
        { label: '操作', prop: 'operate', width: '150', visible: true }
    ],
    其他: [
        { label: '序号', prop: 'orderNum', width: '60', visible: true },
        { label: '附件类型', prop: 'otherAppendixtype', width: '150', visible: true },
        { label: '是否关联', prop: 'isRelated', width: '150', visible: true },
        { label: '影像', prop: 'fileUrl', width: '150', visible: true },
        { label: '操作', prop: 'operate', width: '150', visible: true }
    ]
})

// 附件名称转换
const fileTypeNameReflectMap = {
    收费通知: '收费证明',
    通行费电子票据汇总单: 'ETC通行明细清单',
    行程单: '网约车行程单'
}

const columnList = ref([
    {
        label: '序号',
        prop: 'orderNum',
        width: '60',
        visible: true
    },
    {
        label: '附件来源',
        prop: 'invoiceSource',
        width: '100',
        visible: true
    },
    {
        label: '附件类型',
        prop: 'type',
        width: '100',
        visible: true
    },
    {
        label: '发票号码',
        prop: 'invoiceCode',
        width: '150',
        visible: true
    },
    {
        label: '发票代码',
        prop: 'invoiceNo',
        width: '100',
        visible: true
    },
    {
        label: '销方名称',
        prop: 'sellerName',
        width: '200',
        visible: true
    },
    {
        label: '购方名称',
        prop: 'purchaserName',
        width: '200',
        visible: true
    },
    {
        label: '开票日期',
        prop: 'invoiceDate',
        width: '200',
        visible: true
    },
    {
        label: '发票账期',
        prop: 'invoiceAccDate',
        width: '150',
        visible: true
    },
    {
        label: '发票含税金额',
        prop: 'amountWithTax',
        width: '150',
        visible: true
    },
    {
        label: '是否关联',
        prop: '',
        width: '100',
        visible: true
    },
    {
        label: '影像',
        prop: '',
        width: '100',
        visible: true
    }
])
const showPdf = ref(true)
const showPdf1 = ref(false)

const data = reactive({
    queryParams: {
        pageNum: 1,
        pageSize: 10,
        businessId: null,
        invoiceName: null,
        invoiceType: null,
        invoiceSource: null,
        invoiceCode: null,
        invoiceNo: null,
        invoiceSheet: null,
        invoiceUrl: null,
        invoiceDate: null,
        invoiceAccDate: null,
        sellerName: null,
        sellerTaxNumber: null,
        sellerContactInfo: null,
        sellerBankAccountInfo: null,
        purchaserName: null,
        purchaserTaxNumber: null,
        purchaserContactInfo: null,
        purchaserBankAccountInfo: null,
        amountWithTax: null,
        amountWithoutTax: null,
        taxRate: null,
        taxAmount: null,
        kdsAmount: null,
        paymentAmount: null,
        taxAllAmount: null,
        checkStatus: null,
        description: null,
        dqCode: null,
        dqName: null,
        cropFileUrl: null,
        isDeleted: null,
        checkpointId: null,
        pushTimes: null
    }
})

const { queryParams } = toRefs(data)

// 初始化sortable
function initTableHeaderDrag() {
    if (sortable) {
        sortable.destroy()
    }
    const el = tableRef.value.$el.querySelector('.el-table__header-wrapper tr')
    sortable = Sortable.create(el, {
        animation: 500,
        onEnd(evt) {
            const oldItem = tableData.checkedColumnList[evt.oldIndex]
            tableData.checkedColumnList.splice(evt.oldIndex, 1)
            tableData.checkedColumnList.splice(evt.newIndex, 0, oldItem)
            tableData.key = new Date().getTime() // 变更key，强制重绘table。如果不强制变更的话，会出现一些奇奇怪怪的问题，列宽度调整也会出现问题

            nextTick(() => {
                initTableHeaderDrag() // 因为table被强制重新绘制，因此需要重新监听
            })
        }
    })
}
function handleHeaderDragend(newWidth, oldWidth, column) {
    for (let i = 0; i < tableData.checkedColumnList.length; i += 1) {
        const item = tableData.checkedColumnList[i]
        if (item.label === column.label) {
            item.width = newWidth
        }
    }
    initTableHeaderDrag() // 重新注册，防止变更宽度后无法拖动
}
function onInitSetLayout() {
    // setColumn(tableData.checkedColumnList);
    getlayout('work_ResultOcr').then((res) => {
        // 查询到了用户自定义布局
        if (res.msg !== null && res.msg !== undefined) {
            // 1. 将布局json赋值给checkedColumnList
            const list = JSON.parse(res.msg)
            tableData.checkedColumnList = list
            // 2. 将visible信息给到columnList
            const visibleList = []
            for (let i = 0; i < list.length; i += 1) {
                const item = list[i]
                if (item.visible) {
                    visibleList.push(item.prop)
                }
            }
            for (let i = 0; i < columnList.value.length; i += 1) {
                const val = columnList.value[i]
                if (!(visibleList.indexOf(val.prop) !== -1)) {
                    val.visible = false
                }
            }
        }
        // 未查询到用户自定义布局，用原始布局即可
    })
}

/** 单击选中行数据 附件数据行 */
function onClickRow(row) {
    // 附件信息绑定
    ocrInfo.value.id = row.id
    ocrInfo.value.fileUrl = row.fileUrl
    ocrInfo.value.fileType = row.fileType
    pdfTitle.value = '全部附件信息'
}

const getOcrIndex = () => {
    // 找到当前ocrInfo在列表中的索引
    for (let i = 0; i < resultOcrList.value.length; i++) {
        if (resultOcrList.value[i].id === ocrInfo.value.id) {
            return i
        }
    }
}

// 附件向后
const ocrSelectRight = () => {
    const { length } = resultOcrList.value
    const index = getOcrIndex()
    const ocr = resultOcrList.value[(index + 1) % length]
    ocrInfo.value.id = ocr.id
    ocrInfo.value.fileUrl = ocr.fileUrl
    ocrInfo.value.fileType = ocr.fileType
}

// 附件向前
const ocrSelectLeft = () => {
    const { length } = resultOcrList.value
    const index = getOcrIndex()
    const ocr = resultOcrList.value[(index - 1 + length) % length]
    ocrInfo.value.id = ocr.id
    ocrInfo.value.fileUrl = ocr.fileUrl
    ocrInfo.value.fileType = ocr.fileType
}

/** 保存选中的数据编号 */
function getRowKey(row) {
    return row.id // 真理针对具体的id字段名修改
}

// 分类列表
const fileCollectList = ref([])
// 目前已关联的ocr name列表
const relatedList = ref([])

/** 查询ocr附件列表 */
async function getList(flag) {
    getEpmContractNumbers()
    getEpmNumbers()
    getFiles()
    // 附件展示组件加载
    ocrLoading.value = true

    currInfo.documentId = documentNumber.value
    currInfo.itemNo = itemNo.value
    currInfo.checkpointId = checkpointId.value



    const categorizedObjects = {}
    loading.value = true
    relatedList.value = []
    // 分类列表初始化
    fileCollectList.value = []
    // 初始化是否关联
    getOcrLink(documentNumber.value, pushTimes.value, checkpointId.value).then((response) => {
        if (response.data) {
            for (let i = 0; i < response.data.length; i += 1) {
                const item = response.data[i]
                relatedList.value.push(item.invoiceName)
            }
        }
        listResultOcrByDocumentNumber(documentNumber.value, pushTimes.value).then(async (resItem) => {
            // 对isRelated字段进行处理
            if (resItem.rows) {
                for (let i = 0; i < resItem.rows.length; i += 1) {
                    const item = resItem.rows[i]
                    // 将被关联上的数据置选中
                    if (relatedList.value.indexOf(item.invoiceName) !== -1) {
                        item.isRelated = true
                    } else {
                        item.isRelated = false
                    }
                    resultOcrList.value.push(item)
                    // 分类
                    if (!categorizedObjects[item.type]) {
                        categorizedObjects[item.type] = []
                    }
                    categorizedObjects[item.type].push(item)
                }
                for (let i = 0; i < Object.keys(categorizedObjects).length; i += 1) {
                    const item = Object.keys(categorizedObjects)[i]
                    fileCollectList.value.push({
                        type: item,
                        value: categorizedObjects[item]
                    })
                }
            }
            loading.value = false
            // 处理每个单据的url
            for (let i = 0; i < resultOcrList.value.length; i += 1) {
                const item = resultOcrList.value[i]
                if (item.fileUrl) {
                    if (item.fileUrl.startsWith('Attachments') || item.fileUrl.startsWith('https')) {
                        await getCvmAwsUrl(item.fileUrl).then((responseItem) => {
                            item.fileUrl = responseItem.data.url
                            item.link = responseItem.data.link
                            item.fileType = responseItem.data.fileType
                        })
                    }
                }
            }

            // 附件展示组件取消加载
            ocrLoading.value = false

            total.value = resItem.total
            await nextTick()
            // if (tableRef.value) {
            //     tableRef.value.sort('isRelated', 'descending')
            // }
        })
    })
}

// 多选框选中数据
function handleSelectionChange(selection) {
    ids.value = selection.map((item) => item.id)
    single.value = selection.length !== 1
    multiple.value = !selection.length
}

// 下载附件
function downloadAttach(row) {
    if (XEUtils.isEmpty(row.link) || row.link === '') {
        proxy.$modal.notifyWarning('该附件无下载链接')
        return
    }
    window.open(row.link)
}

// 关联/取消关联附件
function switchIsRelated(invoiceName, isRelated) {
    // 关联
    if (isRelated) {
        relatedList.value.push(invoiceName)
    }
    // 取消关联
    else {
        relatedList.value = relatedList.value.filter(function (item) {
            return item !== invoiceName
        })
    }
    // 将relatedList数据持久化到后端
    saveOcrLink(documentNumber.value, pushTimes.value, checkpointId.value, relatedList.value).then(
            () => {
                getList()
            }
    )
}

// 过滤方法
const filterHandler = (value, row, column) => {
    const { property } = column
    return row[property] === value
}

/**
 * 根据imageKey获取附件详细信息
 * @param imageKey
 */
const getCurrentPathValueOcr = (imageKey, i) => {
    // ocrLoading.value = true
    getUrlByImageKey({
        documentNumber: documentNumber.value,
        pushTimes: pushTimes.value,
        imageKey: imageKey.pathValue
    }).then((res) => {
        ocrInfo.value.id = res.data.id
        ocrInfo.value.fileUrl = res.data.fileUrl
        ocrInfo.value.fileType = res.data.fileType
        // document.getElementById('pdfView').style.display='block'
        pdfTitle.value = `校验信息${imageKey.itemKey}.${i}`
        // ocrLoading.value = false
    })
}

// 获取pathvalue
const pathvalueList = ref([])
function initGetPathValue() {
    pathvalueList.value = []
    getPathValueByCheckpointId(
      {
            documentNumber: documentNumber.value,
            pushTimes: pushTimes.value,
            checkpointId: checkpointId.value
      }
    ).then((response) => {
        pathvalueList.value = response.data
        const list = pathvalueList.value
        let isEnd = false
        for (let i = 0; i < list.length; i++) {
            for (let j = 0; j < list[i].value.length; j++) {
                const item = list[i].value[j]
                for (let k = 0; k < item.list.length; k++) {
                    // 找到了第一个关联附件imagekey后，就不再继续
                    if (!isEnd && item.list[k].pathField === 'imagekey') {
                        getCurrentPathValueOcr(item.list[k], k)
                        isEnd = true
                    }
                }
            }
        }
    })
}

// 定义获取合同url点击事件处理方法
async function handleContractLinkClick(originContractUrl) {
  try {
    const response = await getContactUrl(originContractUrl);
    if (response && response.data) {
      console.log("-----------------")
      console.log(response.data)
      window.open(response.data, '_blank');
    } else {
      console.error('Invalid response from getContactUrl:', response);
    }
  } catch (error) {
    console.error('Error fetching contract URL:', error);
  }
}


// 全部path-value弹窗
const showAllPath = ref(false)
const showAllPathList = ref([])

// 初始化获取单据原始附件地址
function initOriginUrls() {
    getOriginUrls(documentNumber.value, pushTimes.value).then((response) => {
        if (response.code === 200) {
            const originContractUrlList= []
            const originAttachmentUrlList = []
            const originImageUrlList = []
            // 原始附件
            if (
                    'originAttachmentUrl' in response.data &&
                    !XEUtils.isEmpty(response.data.originAttachmentUrl)
            ) {
                originAttachmentNum.value = response.data.originAttachmentUrl.length
                for (let i = 0; i < response.data.originAttachmentUrl.length; i += 1) {
                    const item = response.data.originAttachmentUrl[i]
                    originAttachmentUrlList.push({
                        url: item
                    })
                }
                originUrls.value.originAttachmentUrl = originAttachmentUrlList
            }
            // 原始合同
            if (
                    'originContractUrl' in response.data &&
                    !XEUtils.isEmpty(response.data.originContractUrl)
            ) {
              originContractNum.value = response.data.originContractUrl.length
              for (let i = 0; i < response.data.originContractUrl.length; i += 1) {
                const item = response.data.originContractUrl[i]
                originContractUrlList.push({
                  url: item
                })
              }
              originUrls.value.originContractUrl = originContractUrlList
            }
            // 原始影像
            if ('originImageUrl' in response.data && !XEUtils.isEmpty(response.data.originImageUrl)) {
                originImageNum.value = response.data.originImageUrl.length
                for (let i = 0; i < response.data.originImageUrl.length; i += 1) {
                    const item = response.data.originImageUrl[i]
                    originImageUrlList.push({
                        url: item
                    })
                }
                originUrls.value.originImageUrl = originImageUrlList
            }
            // 强制刷新附件展示组件
            refreshPdf()
        }
    })
}

// 刷新附件展示框
function refreshPdf() {
    showPdf.value = false
    setTimeout(function () {
        showPdf.value = true
    }, 500)
}

// 根据附件类别返回列配置信息
function getFileColumnSetting(fileType) {
    // 存在该类型则返回
    if (fileTypeColumn.value[fileType] !== undefined) {
        return fileTypeColumn.value[fileType]
    }
    // 不存在则使用默认（发票类）

    return tableData.checkedColumnList
}

// 附件页签名映射
function fileTypeNameReflect(rawName) {
    // 存在该类型则返回
    if (fileTypeNameReflectMap[rawName] !== undefined) {
        return fileTypeNameReflectMap[rawName]
    }
    // 不存在则使用原始
    return rawName
}

/**
 * 监听器：单据信息变化
 */
const onDocumentChange = (event) => {
    if (event.key === 'rowData') {
        if (localStorage.getItem('isSubOpened') && localStorage.getItem('isSubOpened') === 'true') {
            const rowData = JSON.parse(localStorage.getItem('rowData'))
            documentNumber.value = rowData.documentId
            itemNo.value = rowData.itemNo
            checkpointId.value = rowData.checkpointId
            pushTimes.value = rowData.pushTimes
            dialogVisibleEpmContract.value = false
            dialogVisibleEpm.value = false
            dialogVisiblePool.value =false
            dialogVisible.value=false

            onInitSetLayout()

            // 重置invoInfo
            resetInvoInfo()

            // 重置原始影像
            resetOriginUrls()

            getList(false)

            // 获取pathvalue
            initGetPathValue()

            // 初始化单据原始附件地址
            initOriginUrls()
        }
    }
}

// 页面关闭前提醒
const handleBeforeUnload = (event) => {
    event.returnValue = '当前页面填写的数据尚未保存，确认离开吗?'
    localStorage.removeItem('isSubOpened')
    localStorage.removeItem('rowData')
}

// 页签附件
const handleTabClick = (tab, item) => {
    const { list } = item.value[tab.index]
    for (let i = 0; i < list.length; i++) {
        if (list[i].pathField === 'imagekey') {
            getCurrentPathValueOcr(list[i], tab.index)
        } else {
            ocrInfo.value.fileType = 'kong'
            pdfTitle.value = `校验信息${list[i].itemKey}.${tab.index}`
        }
    }
}

// foc附件有关
function handlefile() {
    fileList.value = []
    if (isFromPool.value === '1') {
        dialogVisiblePool.value = true
    } else if (isFromPool.value === '0') {
        dialogVisible.value = true
    }
    getFiles()
}

function epmfile() {
    epmList.value = []
    dialogVisibleEpm.value = true
    getEpmFiles()
}
function epmContractFile() {
  epmContractFileList.value = []
  dialogVisibleEpmContract.value = true
  getEpmContractFiles()
}
function handleSuccess(response) {
    const file = response.data[0]
    file.name = file.fileName
    fileList.value.push(file)
}

function handleRemove(file, fileList) {
    fileList.value = fileList
}

function end() {
  dialogVisiblePool.value = false
  dialogVisible.value = false
}

function onSub() {
    const files = fileList.value
    if (files.length === 0) {
        alert('没有文件请选择')
    } else {
        const data = []
        for (let i = 0; i < files.length; i++) {
            data.push({
                documentNumber: documentNumber.value,
                url: JSON.stringify(files[i])
            })
        }
        fileSave(data, documentNumber.value, pushTimes.value)
                .then((r) => {
                    dialogVisible.value = false
                    proxy.$modal.msgSuccess('操作成功')
                })
                .catch((error) => {
                    proxy.$modal.msgError('操作失败')
                })
    }
}
const focNum= ref(0)

function getFiles() {
    getFocFileByDocumentNumber(documentNumber.value)
            .then((response) => {
                for (let i = 0; i < response.data.length; i++) {
                    const url = JSON.parse(response.data[i].url)
                    response.data[i].filename = url.name
                }
                tableDatafoc.value = response.data
              //focNum赋值为文件数
                focNum.value = response.data.length
            })
            .catch((error) => {})
}

function getEpmFiles() {
    getEpmFileByDocumentNumber(documentNumber.value, pushTimes.value)
            .then((response) => {
                tableDataEpm.value = response.data
                console.log(tableDataEpm.value)
            })
            .catch((error) => {})
}
function getEpmContractFiles() {
  getEpmContractFileByDocumentNumber(documentNumber.value, pushTimes.value)
          .then((response) => {
            tableDataEpmContract.value = response.data
            console.log(tableDataEpmContract.value)
          })
          .catch((error) => {})
}
const epmContractNum= ref(0)
function getEpmContractNumbers(){
  getEpmContractNumber(documentNumber.value, pushTimes.value)
          .then((response) =>{
            epmContractNum.value=response.data
            console.log(epmContractNum.value)
          })
          .catch((error) => {})
}

const epmNum = ref(0)
function getEpmNumbers(){
    getEpmNumber(documentNumber.value, pushTimes.value)
            .then((response) =>{
                epmNum.value=response.data
                console.log(epmNum.value)
            })
            .catch((error) => {})
}

function getTimes(){
    getTime(documentNumber.value, pushTimes.value)
            .then((response) =>{
                time.value=response.data
                console.log(time.value)
            })
            .catch((error) => {})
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

function formatAmount(value) {
  // 检查是否为带“元”字的字符串，并去掉“元”字
  if (typeof value === 'string' && value.endsWith('元')) {
    value = value.slice(0, -1).trim();
  }

  // 检查是否包含千分符
  if (typeof value === 'string' && value.includes(',')) {
    return value;
  }

  // 尝试将值转换为数字
  const numValue = parseFloat(value);
  // 检查转换后的值是否为有效的数字
  if (!isNaN(numValue)) {
    // 检查是否为整数
    if (Number.isInteger(numValue)) {
      return numValue.toLocaleString('en-US');
    }
    return numValue.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
  }

  // 如果不是有效的数字，返回原始值
  return value;
}

function del(f) {
    // 判断当前用户的 nickname 是否等于文件的创建者 createBy
    if (nickname.value === f.createBy) {
        if (confirm('你确定要删除这个文件吗?')) {
            delFile(f.id)
                    .then((r) => {
                        getFocFileByDocumentNumber(f.documentNumber)
                                .then((response) => {
                                    for (let i = 0; i < response.data.length; i++) {
                                        const url = JSON.parse(response.data[i].url)
                                        response.data[i].filename = url.name
                                    }
                                    tableDatafoc.value = response.data
                                })
                                .catch((error) => {})
                    })
                    .catch((error) => {})
        }
    } else {
        alert('你不是该文件的创建者，无权删除！')
    }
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
            showPdf1.value = true
        } else {
            showPdf1.value = false
            proxy.$modal.notifyError('该类型文件暂不支持预览')
        }
    })
}

function toggleFullScreen() {
    const iframe = document.getElementById('myIframe')
    if (iframe.requestFullscreen) {
        iframe.requestFullscreen()
    } else if (iframe.mozRequestFullScreen) {
        iframe.mozRequestFullScreen()
    } else if (iframe.webkitRequestFullscreen) {
        iframe.webkitRequestFullscreen()
    } else if (iframe.msRequestFullscreen) {
        iframe.msRequestFullscreen()
    }
}

const nickname = ref('')
function getUserInfo() {
    // 获取用户信息
    getUserProfile().then((response) => {
        user.value = response.data
        nickname.value = user.value.nickName
    })
}

onMounted(() => {
    const { encryptedData } = route.query;
    const correctedEncryptedData = encryptedData.replace(/ /g, '+');
    if (correctedEncryptedData) {
        try {
            // 解密参数
            const decryptedData = decryptData(correctedEncryptedData);
            console.log("解密",decryptedData)
            // 将解密后的数据赋值给对应的响应式数据
            documentNumber.value = decryptedData.documentId;
            itemNo.value = decryptedData.itemNo;
            checkpointId.value = decryptedData.checkpointId;
            pushTimes.value = decryptedData.pushTimes;
            isFromPool.value = decryptedData.isFromPool;
        } catch (error) {
            console.error('解密参数出错:', error);
        }
    }
    // documentNumber.value = route.params && route.params.documentId
    // itemNo.value = route.params && route.params.itemNo
    // checkpointId.value = route.params && route.params.checkpointId
    // pushTimes.value = route.params && route.params.pushTimes
    // isFromPool.value = route.params && route.params.isFromPool
    getList(true)

    // 获取pathvalue
    initGetPathValue()

    // 初始化单据原始附件地址
    initOriginUrls()

    // 获取用户初始化信息
    getUserInfo()

    // 获取附件数量
    getEpmNumbers()

    // 获取合同附件数量
    getEpmContractNumbers()

    //获取生成时间
    getTimes()

    // 监听localstorage校验点信息的变化：自动更新二级审核界面内容
    window.addEventListener('storage', onDocumentChange, false)

    // 关闭或刷新页面前操作 window监听器
    window.addEventListener('beforeunload', handleBeforeUnload, false)
})

onUnmounted(() => {
    // 删除监听器
    window.removeEventListener('storage', onDocumentChange, false)
    window.removeEventListener('beforeunload', handleBeforeUnload, false)
    // 重置localStorage中的 isSubOpened
})
</script>

<style lang="scss" scoped>
.common-card {
  margin-bottom: 20px;
  border: 0px;
  border-radius: 10px;
  padding: 10px;
}
.common-card-form {
  margin-bottom: 20px;
  border: 0px;
  border-radius: 10px;
  padding: 10px 20px 10px 20px !important;
}
.drawer-title {
  font-weight: bold;
  font-size: 16px;
  color: #000000;
}
.tip-text {
  font-size: small;
  color: #418ab3;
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
.common-width {
  width: 180px;
}
:deep(.el-descriptions__label.el-descriptions__cell.is-bordered-label) {
  width: 130px;
}
.form-mb-0 {
  :deep(.el-form-item--default) {
    margin-bottom: 0px;
  }
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.card-title {
  font-weight: bold;
  font-size: 15px;
}
.m-b-20 {
  margin-bottom: 20px;
}
:deep(.el-descriptions__label) {
  font-weight: 1000;
  text-align: right;
}
.box {
  .iframe {
    width: 0.7 * 2000px;
    height: 0.8 * 1500px;
    transform-origin: left top;
    transform: scale(0.5, 0.5);
  }
}
.row-flex {
  display: flex;
  flex-wrap: wrap;
}
.demo-tabs > .el-tabs__content {
  padding: 32px;
  color: #6b778c;
  font-size: 32px;
  font-weight: 600;
}
.custom-tabs-label .el-icon {
  vertical-align: middle;
}
.custom-tabs-label span {
  vertical-align: middle;
  margin-left: 4px;
}
:deep(.el-tabs__header) {
  /* padding: 0; */
  /* position: relative; */
  /* margin: 0 0 15px; */
  width: 80%;
}
.iframe-container {
  width: 100%;
  height: 592px;
  overflow: auto; /* 隐藏超出容器的内容 */
  position: relative; /* 为绝对定位的子元素设置定位上下文 */
  display: flex;
  justify-content: center;
  align-items: center;
}
.iframe-container iframe {
  width: 100%;
  position: absolute; /* 脱离文档流，相对于最近的定位祖先元素（在此例中是.iframe-container）进行定位 */
  transform-origin: top left; /* 设置缩放的基准点 */
  transform: scale(0.8); /* 缩放iframe内容，这里的0.8表示缩小到原来的80% */
}
:deep(.el-tabs__header) {
  width: 100%;
}

.fullscreen-button {
  position: absolute;
  top: 20px;
  right: 50px;
}

</style>