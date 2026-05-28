<template>
    <div style="">
        <div class="iframe-container">
            <a :href="url"  target="_blank" style="font-size: 20px;margin-top: 40px;margin-left: 20px;color:blue;">点击此处跳转平台</a>
        </div>
        <el-row :gutter="10" style="margin: 15px" justify="end">
            <el-col :span="1.5">
                <el-button type="primary" plain icon="Paperclip" @click="onClickTurnOver">
                    流转记录
                </el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button
                        icon="CloseBold"
                        type="danger"
                        plain
                        @click="onClickBack"
                        :disabled="isFromPool === '1'"
                >驳回</el-button
                >
            </el-col>
            <el-col :span="10">
                <el-input
                        v-model="comment"
                        placeholder="请输入审批意见"
                        :disabled="isFromPool === '1'"
                        maxlength="500"
                        show-word-limit
                ></el-input>
            </el-col>
            <el-col :span="1.5">
                <el-button
                        icon="Select"
                        type="success"
                        plain
                        @click="onClickPass"
                        :loading="passLoading"
                        :disabled="isFromPool === '1'"
                >通过</el-button>
            </el-col>
        </el-row>

        <vxe-modal
                v-model="showBackModal"
                title="信用扣分"
                width="1200"
                height="700"
                resize
                show-zoom
                destroy-on-close
        >
            <el-row :gutter="10" type="flex" justify="center" align="middle">
                <el-col :span="11">
                    <h3>单据问题</h3>
                    <vxe-table
                            ref="tableLeftRef"
                            border
                            stripe
                            round
                            size="small"
                            height="400"
                            align="center"
                            :loading="loadingScoreLeft"
                            :column-config="{ resizable: true }"
                            :row-config="{ isCurrent: true }"
                            :data="scoreListLeft"
                            row-id="id"
                            @checkbox-change="checkboxChange"
                            @checkbox-all="selectAllCheckboxChange"
                    >
                        <vxe-column type="checkbox" width="50" fixed="left"></vxe-column>
                        <vxe-column type="seq" width="50" fixed="left"></vxe-column>
                        <vxe-column
                                field="approvalOpinionCode"
                                title="意见编码"
                                sortable
                                :filters="filterOptions"
                                :filter-method="filterMethod"
                                :filter-recover-method="filterRecoverMethod"
                        >
                            <template #filter="{ $panel, column }">
                                <el-input
                                        v-for="(option, index) in column.filters"
                                        :key="index"
                                        v-model="option.data"
                                        @input="$panel.changeOption($event, !!option.data, option)"
                                        @keyup.enter="$panel.confirmFilter()"
                                        placeholder="请输入"
                                ></el-input>
                            </template>
                        </vxe-column>
                        <vxe-column
                                field="approvalOpinionClass"
                                title="意见大类"
                                sortable
                                :filters="filterOptions"
                                :filter-method="filterMethod"
                                :filter-recover-method="filterRecoverMethod"
                        >
                            <template #filter="{ $panel, column }">
                                <el-input
                                        v-for="(option, index) in column.filters"
                                        :key="index"
                                        v-model="option.data"
                                        @input="$panel.changeOption($event, !!option.data, option)"
                                        @keyup.enter="$panel.confirmFilter()"
                                        placeholder="请输入"
                                ></el-input>
                            </template>
                        </vxe-column>
                        <vxe-column
                                field="approvalOpinionSubclass"
                                title="意见小类"
                                sortable
                                :filters="filterOptions"
                                :filter-method="filterMethod"
                                :filter-recover-method="filterRecoverMethod"
                        >
                            <template #filter="{ $panel, column }">
                                <el-input
                                        v-for="(option, index) in column.filters"
                                        :key="index"
                                        v-model="option.data"
                                        @input="$panel.changeOption($event, !!option.data, option)"
                                        @keyup.enter="$panel.confirmFilter()"
                                        placeholder="请输入"
                                ></el-input>
                            </template>
                        </vxe-column>
                        <vxe-column field="opinionScore" title="分值" width="50" sortable></vxe-column>
                    </vxe-table>
                </el-col>
                <el-col :span="1.5">
                    <vxe-button
                            status="primary"
                            icon="vxe-icon-arrow-right"
                            @click="onClickConfig"
                    ></vxe-button>
                </el-col>
                <el-col :span="11">
                    <h3>问题项</h3>
                    <vxe-table
                            ref="tableRightRef"
                            border
                            stripe
                            round
                            size="small"
                            height="400"
                            align="center"
                            :loading="loadingScoreRight"
                            :column-config="{ resizable: true }"
                            :row-config="{ isCurrent: true }"
                            :data="commitForm.scoreList"
                    >
                        <vxe-column type="checkbox" width="50" fixed="left"></vxe-column>
                        <vxe-column type="seq" width="50" fixed="left"></vxe-column>
                        <vxe-column field="approvalOpinionCode" title="意见编码"></vxe-column>
                        <vxe-column field="approvalOpinionClass" title="意见大类"></vxe-column>
                        <vxe-column field="approvalOpinionSubclass" title="意见小类"></vxe-column>
                        <vxe-column field="opinionScore" title="分值" width="50"></vxe-column>
                        <vxe-column title="操作" width="50" show-overflow>
                            <template #default="{ row }">
                                <vxe-button
                                        type="text"
                                        status="danger"
                                        icon="vxe-icon-delete"
                                        @click="removeEvent(row)"
                                ></vxe-button>
                            </template>
                        </vxe-column>
                    </vxe-table>
                </el-col>
            </el-row>
            <el-row style="margin-top: 20px">
                <el-col :span="24">
                    <vxe-form
                            :data="commitForm"
                            :rules="formRules"
                            :loading="loading"
                            @submit="submitEvent"
                            @reset="resetEvent"
                    >
                        <vxe-form-item title="审批意见" field="opinion" :item-render="{}" :span="24">
                            <template #default="{ data }">
                                <vxe-textarea
                                        v-model="data.opinion"
                                        placeholder="请输入审批意见"
                                        :rows="3"
                                        showWordCount
                                        :maxlength="500"
                                >
                                </vxe-textarea>
                            </template>
                        </vxe-form-item>
                        <vxe-form-item align="right" span="24">
                            <template #default>
                                <vxe-button type="submit" status="primary" content="提交"></vxe-button>
                                <vxe-button type="reset" content="重置"></vxe-button>
                            </template>
                        </vxe-form-item>
                    </vxe-form>
                </el-col>
            </el-row>
        </vxe-modal>

        <!--单据流转记录-->
        <vxe-modal
                v-model="showTurnover"
                title="单据流转记录"
                width="1000"
                resize
                show-zoom
                destroy-on-close
                show-overflow
                height="400"
        >
            <el-table
                    :data="turnOverList"
                    v-loading="turnOverloading"
                    border
                    size="small"
                    highlight-current-row
            >
                <el-table-column
                        label="节点名称"
                        prop="bussNodeNameDesc"
                        align="center"
                        show-overflow-tooltip
                        width="200"
                />
                <el-table-column
                        label="审批人"
                        prop="approver"
                        align="center"
                        show-overflow-tooltip
                        width="100"
                />
                <el-table-column
                        label="授权人"
                        prop="authorizer"
                        align="center"
                        show-overflow-tooltip
                        width="100"
                />
                <el-table-column
                        label="审批结果"
                        prop="approveRes"
                        align="center"
                        show-overflow-tooltip
                        width="150"
                >
                    <template #default="scope">
                        <span v-if="scope.row.approveRes === 'Y'">同意</span>
                        <span v-else-if="scope.row.approveRes === 'N'">不同意</span>
                        <span v-else-if="scope.row.approveRes === 'O'">任务被收回</span>
                        <span v-else-if="scope.row.approveRes === 'A'">选择加签</span>
                        <span v-else-if="scope.row.approveRes === 'B'">退回</span>
                        <span v-else-if="scope.row.approveRes === 'C'">作废</span>
                        <span v-else-if="scope.row.approveRes === 'S'">重新提交</span>
                    </template>
                </el-table-column>
                <el-table-column
                        label="审批意见"
                        prop="approveComment"
                        align="center"
                        show-overflow-tooltip
                        width=""
                />
                <el-table-column
                        label="审批时间"
                        prop="approveTime"
                        align="center"
                        show-overflow-tooltip
                        width=""
                />
            </el-table>
        </vxe-modal>
    </div>
</template>

<script setup>
import { getCurrentInstance, onMounted, reactive, ref } from 'vue'
import {
    commitAuditResultV1,
    getAccTreatEpmUrl,
    getCvm1ResultUrl,
     getdocumentEreUrl
} from "@//api/work/epmpending";
import { useRoute } from 'vue-router'
import { listApprovalScore } from '@//api/work/ApprovalScore'
import {getPassBack} from '@//api/work/ApprovalFlow'
import VXETable from 'vxe-table'
import XEUtils from 'xe-utils'
import { getTurnOverByDocumentNumber } from '@//api/work/EpmpendingTurnover'
import { getCheckpointCommV1 } from '@//api/work/checkpoint'
import { setStartTime } from '@//api/work/epmpendingflow'
import {getBack} from "@//api/work/turnover";

const { proxy } = getCurrentInstance()
const route = useRoute()
// 页面参数接收
const myDocumemtId = ref(null)
const url = ref(null)
// 审批意见
const comment = ref()
// 展示驳回意见弹窗
const showBackModal = ref(false)
// 回传后端的数据
const commitForm = reactive({
    // 审批结果
    isPass: null,
    // 审批意见
    opinion: null,
    // 扣分列表
    scoreList: []
})
const formRules = ref({
    opinion: [{ required: true, message: '请输入审批意见' }]
})
// table ref
const tableLeftRef = ref()
const tableRightRef = ref()
const pushTimes = ref()
const isFromPool = ref(null) // 是否从任务池跳转过来

const filterOptions = ref([{ data: '' }])
const filterMethod = ({ option, row, column }) => {
    if (option.data) {
        return XEUtils.toValueString(row[column.field]).indexOf(option.data) > -1
    }
    return true
}
const filterRecoverMethod = ({ option }) => {
    // 如果是自定义筛选模板，当为点击确认时，该选项将被恢复为默认值
    option.data = ''
}

onMounted(() => {
    // 接收路由参数
    myDocumemtId.value = route.params && route.params.documentId
    pushTimes.value = route.params && route.params.pushTimes
    isFromPool.value = route.params && route.params.isFromPool
    // 获取内嵌url
    getSsoUrl(myDocumemtId.value)
    // 获取扣分明细列表
    getScoreList()
    // 初始化意见
    initComm()
    // 设置单据开始时间
    handleSetStartTime()
})

//
const loadingScoreLeft = ref(false)
const scoreListLeft = ref([])

function getScoreList() {
    const queryParams = {
        pageNum: 1,
        pageSize: 10000,
        approvalOpinionCode: null,
        approvalOpinionType: '退单意见',
        approvalOpinion: null,
        isDeleted: null,
        approvalOpinionClass: null,
        approvalOpinionSubclass: null,
        opinionScore: null,
        isAgainApproval: null,
        opinionScoreValid: null,
        isAgainValid: null
    }
    loadingScoreLeft.value = true
    // listApprovalScore(queryParams).then((response) => {
    //   scoreListLeft.value = response.rows
    //   loadingScoreLeft.value = false
    //   console.log(scoreListLeft.value)
    // })
    getPassBack({ documentNumber: myDocumemtId.value, pushTimes: pushTimes.value,approvalOpinionType:queryParams.approvalOpinionType}).then((response) => {
        scoreListLeft.value = response.data
        loadingScoreLeft.value = false
        console.log(scoreListLeft.value)
    })
}


// 关闭当前页签
function handleCloseTab() {
    const obj = { path: '/work/mywork/myTodo/epmpending' }
    proxy.$tab.closeOpenPage(obj)
}

const loading = ref(false)
// 表单提交
const submitEvent = () => {
    if (commitForm.scoreList.length === 0) {
        VXETable.modal.message({ content: '问题项不可为空', status: 'warning' })
        return
    }
    loading.value = true
    commitForm.isPass = false
    commitAuditResultV1(commitForm, myDocumemtId.value, pushTimes.value)
            .then((response) => {
                loading.value = false
                VXETable.modal.message({ content: '提交成功', status: 'success' })
                handleCloseTab()
            })
            .catch((error) => {
                loading.value = false
                VXETable.modal.confirm({ content: error, status: 'error' })
            })
}
// 表单重置
const resetEvent = () => {
    commitForm.opinion = null
    commitForm.scoreList = []
}

// 被选中的数据行
const checkedRows = ref([])
function checkboxChange() {
    checkedRows.value = tableLeftRef.value.getCheckboxRecords()
}
function selectAllCheckboxChange(checked) {
    checkedRows.value = checked.records
}
// 左侧表格选中的数据转移到右侧
const loadingScoreRight = ref(false)
function onClickConfig() {
    loadingScoreRight.value = true
    checkedRows.value.forEach((item) => {
        const fontItem = commitForm.scoreList.find(
                e => e.approvalOpinionCode === item.approvalOpinionCode &&
                        e.approvalOpinionClass === item.approvalOpinionClass &&
                        e.approvalOpinionSubclass === item.approvalOpinionSubclass &&
                        e.opinionScore === item.opinionScore
        )
        if (!fontItem) {
            // 如果右边列表中已有该数据，则不再插入
            if (XEUtils.indexOf(commitForm.scoreList, item) === -1) {
                commitForm.scoreList.push(item)
            }
        }
    })
    loadingScoreRight.value = false
}

// 表格删除数据事件
const removeEvent = async (row) => {
    const type = await VXETable.modal.confirm('您确定要删除该数据?')
    if (type === 'confirm') {
        const i = XEUtils.indexOf(commitForm.scoreList, row)
        if (i !== -1) {
            XEUtils.remove(commitForm.scoreList, i)
        }
    }
}


// 获取单据单点到epm的url
function getSsoUrl(documentNumber) {
    const isApprove = isFromPool.value === '1' ? '2' : '1'
    getdocumentEreUrl(myDocumemtId.value, isApprove, pushTimes.value).then((response) => {
        if (response.code === 200) {
            // proxy.$modal.notifySuccess('EPM单点跳转链接获取成功')
            url.value = response.data
        } else {
            // proxy.$modal.notifyError('EPM单点跳转链接获取失败')
        }
    })
}

// 驳回
function onClickBack() {
    showBackModal.value = true
    commitForm.opinion = comment
    commitForm.scoreList = []
    getBack(myDocumemtId.value,pushTimes.value).then(r=> {
        for (let i = 0; i < r.data.length; i++) {
            const data = findLeft(scoreListLeft.value,r.data[i].backBigType,r.data[i].backSmallType)
            if (data) {
                commitForm.scoreList.push({
                    approvalOpinionCode : data.approvalOpinionCode,
                    approvalOpinionClass : r.data[i].backBigType,
                    approvalOpinionSubclass : r.data[i].backSmallType,
                    opinionScore : data.opinionScore,
                })
            }
        }
    })
}

function findLeft(list,bigType,smallType) {
    return list.find(item => item.approvalOpinionClass === bigType
            &&
            item.approvalOpinionSubclass === smallType )
}

// 通过
const passLoading = ref(false)
function onClickPass() {
    passLoading.value = true
    const data = {
        // 审批结果
        isPass: true,
        // 审批意见
        opinion: comment.value,
        // 扣分列表
        scoreList: []
    }
    commitAuditResultV1(data, myDocumemtId.value, pushTimes.value)
            .then((response) => {
                if (response.code === 200) {
                    proxy.$modal.notifySuccess(response.msg)
                    passLoading.value = false
                    handleCloseTab()
                } else {
                    passLoading.value = false
                    proxy.$modal.notifyError(response.msg)
                }
            })
            .finally(() => {
                passLoading.value = false
            })
}

// 获取流转记录列表
const turnOverList = ref()
const turnOverloading = ref(false)
const showTurnover = ref(false)
function onClickTurnOver() {
    showTurnover.value = true
    turnOverloading.value = true
    getTurnOverByDocumentNumber(myDocumemtId.value, pushTimes.value, isFromPool.value).then(
            (response) => {
                turnOverList.value = response.data
                turnOverloading.value = false
            }
    )
}

// 获取单据单点到epm的url
const loading2 = ref(false)
function getAccTreatSsoUrl() {
    loading2.value = true
    getAccTreatEpmUrl(myDocumemtId.value).then((response) => {
        if (response.code === 200) {
            // proxy.$modal.notifySuccess('EPM单点跳转链接获取成功')
            window.open(response.data)
        } else {
            proxy.$modal.notifyError('EPM单点跳转链接获取失败')
        }
        loading2.value = false
    })
}

// 初始化审批意见
function initComm() {
    getCheckpointCommV1(myDocumemtId.value, pushTimes.value).then((response) => {
        comment.value = response.data
    })
}

function getCvm1Url(documentNumber) {
    getCvm1ResultUrl(myDocumemtId.value, pushTimes.value).then((response) => {
        if (response.code === 200) {
            window.open(response.data)
        } else {
            proxy.$modal.notifyError(response.msg)
        }
    })
}

// 处理单据开始时间
function handleSetStartTime() {
    setStartTime(myDocumemtId.value, pushTimes.value).then((response) => {})
}
</script>

<style scoped lang="scss">
.iframe-container {
  margin: 20px;
  width: 98%;
  height: 80vh;
  overflow: auto; /* 隐藏超出容器的内容 */
  position: relative; /* 为绝对定位的子元素设置定位上下文 */
}
.iframe-container iframe {
  width: 100%;
  height: 100%;
  position: absolute; /* 脱离文档流，相对于最近的定位祖先元素（在此例中是.iframe-container）进行定位 */
  transform-origin: top left; /* 设置缩放的基准点 */
  transform: scale(1); /* 缩放iframe内容，这里的0.8表示缩小到原来的80% */
}
</style>
