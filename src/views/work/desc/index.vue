<template>
    <div class="app-container">
        <el-form
                :model="queryParams"
                ref="queryRef"
                :inline="true"
                v-show="showSearch"
                label-width="100px"
        >
            <el-form-item label="岗位代码" prop="postDesc">
                <el-input
                        v-model="queryParams.postDesc"
                        placeholder="请输入岗位代码"
                        clearable
                        @keyup.enter="handleQuery"
                />
            </el-form-item>
            <el-form-item label="岗位名称" prop="postName">
                <el-input
                        v-model="queryParams.postName"
                        placeholder="请输入岗位名称"
                        clearable
                        @keyup.enter="handleQuery"
                />
            </el-form-item>
            <el-form-item label="岗位节点" prop="postPosition">
                <el-input
                        v-model="queryParams.postPosition"
                        placeholder="请输入岗位节点"
                        clearable
                        @keyup.enter="handleQuery"
                />
            </el-form-item>
            <el-form-item label="岗位成熟度" prop="postMaturity">
                <el-input
                        v-model="queryParams.postMaturity"
                        placeholder="请输入岗位成熟度"
                        clearable
                        @keyup.enter="handleQuery"
                />
            </el-form-item>
            <el-form-item label="是否需要扫码" prop="isCfca">
                <el-select v-model="queryParams.isCfca" placeholder="请选择" clearable>
                    <el-option
                            v-for="dict in common_isnot"
                            :key="dict.value"
                            :label="dict.label"
                            :value="dict.value"
                            class="common-width"
                    />
                </el-select>
            </el-form-item>
            <el-form-item>
                <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
                <el-button icon="Refresh" @click="resetQuery">重置</el-button>
            </el-form-item>
        </el-form>
        <el-row :gutter="10" class="mb8">
            <el-col :span="1.5">
                <el-button
                        type="primary"
                        plain
                        icon="Plus"
                        @click="handleAdd"
                        v-hasPermi="['work:desc:add']"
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
                        v-hasPermi="['work:desc:edit']"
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
                        v-hasPermi="['work:desc:remove']"
                >删除</el-button
                >
            </el-col>
            <el-col :span="1.5">
                <el-button
                        type="warning"
                        plain
                        icon="Download"
                        @click="handleExport"
                        v-hasPermi="['work:desc:export']"
                >导出</el-button
                >
            </el-col>
            <el-col :span="1.5">
                <el-button
                        type="info"
                        plain
                        icon="Upload"
                        @click="handleImport"
                        v-hasPermi="['work:desc:import']"
                >导入</el-button
                >
            </el-col>
            <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>

        <el-table
                border
                v-loading="loading"
                :height="tableHeight"
                :data="descList"
                @selection-change="handleSelectionChange">
            <el-table-column type="selection" width="55" align="center" />
            <el-table-column label="序号" align="center">
                <template #default="{ $index }">
                    <span>{{ (queryParams.pageNum - 1) * queryParams.pageSize + $index + 1 }}</span>
                </template>
            </el-table-column>
            <el-table-column label="岗位代码" align="center" prop="postDesc" />
            <el-table-column label="岗位名称" align="center" prop="postName" />
            <el-table-column label="岗位节点" align="center" prop="postPosition" />
            <el-table-column label="是否扫码" align="center" prop="isCfca" >
                <template #default="scope">
                    <dict-tag :options="common_isnot" :value="scope.row.isCfca" />
                </template>
            </el-table-column>
            <el-table-column label="更新人" align="center" prop="updateBy" />
            <el-table-column label="更新时间" align="center" prop="updateTime" width="180">
                <template #default="scope">
                    <span>{{ parseTime(scope.row.updateTime, '{y}-{m}-{d}') }}</span>
                </template>
            </el-table-column>
        </el-table>

        <pagination
                v-show="total > 0"
                :total="total"
                v-model:page="queryParams.pageNum"
                v-model:limit="queryParams.pageSize"
                @pagination="getList"
        />

        <!-- 添加或修改岗位描述对话框 -->
        <el-drawer v-model="open" size="50%" append-to-body>
            <template #title>
                <span class="drawer-title">{{ title }}</span>
            </template>
            <el-card shadow="never" class="m-30">
                <el-form ref="descRef" :model="form" :rules="rules" label-width="80px"
                         class="m-t-50 p-10">
                    <el-form-item label="岗位代码" prop="postDesc">
                        <el-space direction="vertical" :fill="true" class="w-80p">
                            <el-input v-model="form.postDesc" placeholder="请输入岗位代码" />
                        </el-space>
                    </el-form-item>
                    <el-form-item label="岗位名称" prop="postName">
                        <el-space direction="vertical" :fill="true" class="w-80p">
                            <el-input v-model="form.postName" placeholder="请输入岗位名称" />
                        </el-space>
                    </el-form-item>
                    <el-form-item label="岗位节点" prop="postPosition" ><el-space direction="vertical" :fill="true" class="w-60p">
                        <el-select v-model="form.postPosition" placeholder="请输入岗位节点" clearable>
                            <el-option key="共享一审岗" label="共享一审岗" value="共享一审岗"></el-option>
                            <el-option key="共享二审岗" label="共享二审岗" value="共享二审岗"></el-option>
                            <el-option key="共享退单岗" label="共享退单岗" value="共享退单岗"></el-option>
                        </el-select>
                    </el-space>
                    </el-form-item>
                    <el-form-item label="是否需要扫码" prop="isCfca">
                        <el-select
                                v-model="form.isCfca"
                                placeholder="请选择是否需要扫码"
                                clearable
                        >
                            <el-option
                                    v-for="dict in common_isnot"
                                    :key="dict.value"
                                    :label="dict.label"
                                    :value="parseInt(dict.value)"
                            ></el-option>
                        </el-select>
                    </el-form-item>
                </el-form>
            </el-card>
            <template #footer>
                <div class="dialog-footer">
                    <el-button type="primary" @click="submitForm">确 定</el-button>
                    <el-button @click="cancel">取 消</el-button>
                </div>
            </template>
            <!-- 添加或修改岗位描述对话框 -->
        </el-drawer>
        <el-drawer v-model="openUpdate" size="50%" append-to-body>
            <template #title>
                <span class="drawer-title">{{ title }}</span>
            </template>
            <el-card shadow="never" class="m-30">
                <el-form ref="descRef" :model="form" :rules="rules" label-width="80px"
                         class="m-t-50 p-10">
                    <el-form-item label="岗位代码" prop="postDesc">
                        <el-space direction="vertical" :fill="true" class="w-80p">
                            <el-input v-model="form.postDesc" placeholder="请输入岗位代码" disabled/>
                        </el-space>
                    </el-form-item>
                    <el-form-item label="岗位名称" prop="postName">
                        <el-space direction="vertical" :fill="true" class="w-80p">
                            <el-input v-model="form.postName" placeholder="请输入岗位名称" />
                        </el-space>
                    </el-form-item>
                    <el-form-item label="岗位节点" prop="postPosition" ><el-space direction="vertical" :fill="true" class="w-60p">
                        <el-select v-model="form.postPosition" placeholder="请输入岗位节点" clearable>
                            <el-option key="共享一审岗" label="共享一审岗" value="共享一审岗"></el-option>
                            <el-option key="共享二审岗" label="共享二审岗" value="共享二审岗"></el-option>
                            <el-option key="共享退单岗" label="共享退单岗" value="共享退单岗"></el-option>
                        </el-select>
                    </el-space>
                    </el-form-item>
                    <el-form-item label="是否需要扫码" label-width="110" prop="isCfca">
                        <el-space direction="vertical" :fill="true" class="w-60p">
                            <el-select
                                    v-model="form.isCfca"
                                    placeholder="请选择是否需要扫码"
                                    clearable
                            >
                                <el-option key="是" label="是" value="1"></el-option>
                                <el-option key="否" label="否" value="0"></el-option>
                            </el-select>
                        </el-space>
                    </el-form-item>
                </el-form>
            </el-card>
            <template #footer>
                <div class="dialog-footer">
                    <el-button type="primary" @click="submitFormUpdate">确 定</el-button>
                    <el-button @click="cancelUpdate">取 消</el-button>
                </div>
            </template>
        </el-drawer>

        <!-- 导入对话框 -->
        <vxe-modal
                v-model="upload.open"
                :title="upload.title"
                width="520"
                height="350"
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

<script setup name="Desc">
import { listDesc, getDesc, delDesc, addDesc, updateDesc } from '@/api/work/desc'
import { onBeforeUnmount, onMounted, ref } from 'vue'
import {getToken} from "@//utils/auth";
const { proxy } = getCurrentInstance()

const descList = ref([])
const open = ref(false)
const openUpdate = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const ids = ref([])
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref('')

const {
    // eslint-disable-next-line camelcase
    common_isnot
} = proxy.useDict(
        'common_isnot'
)
//

const data = reactive({
    form: {},
    queryParams: {
        pageNum: 1,
        pageSize: 10,
        postId: null,
        postName:null,
        postDesc: null,
        postPosition: null,
        postMaturity: null,
        isCfca:null
    },
    rules: {
        postDesc: [{ required: true, message: '岗位代码不能为空', trigger: 'blur' }],
        postName: [{ required: true, message: '岗位名称不能为空', trigger: 'blur' }],
        postPosition: [{ required: true, message: '岗位节点不能为空', trigger: 'blur' }],
        isCfca: [{ required: true, message: '是否扫码不能为空', trigger: 'blur' }],
    }
})

const { queryParams, form, rules } = toRefs(data)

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
    url: `${import.meta.env.VITE_APP_BASE_API}/work/desc/importData`
})

/** 查询岗位描述列表 */
function getList() {
    loading.value = true
    listDesc(queryParams.value).then((response) => {
        descList.value = response.rows
        total.value = response.total
        loading.value = false
    })
}

// 取消按钮
function cancel() {
    open.value = false
    reset()
}

function cancelUpdate() {
    openUpdate.value = false
    reset()
}
// 表单重置
function reset() {
    form.value = {
        id: null,
        postId: null,
        postDesc: null,
        postName:null,
        postPosition: null,
        postMaturity: null,
        createBy: null,
        createTime: null,
        updateBy: null,
        updateTime: null,
        remark: null,
        isCfca:null,
        isDeleted: null
    }
    proxy.resetForm('descRef')
}

/** 搜索按钮操作 */
function handleQuery() {
    queryParams.value.pageNum = 1
    getList()
}

/** 重置按钮操作 */
function resetQuery() {
    proxy.resetForm('queryRef')
    handleQuery()
}

// 多选框选中数据
function handleSelectionChange(selection) {
    ids.value = selection.map((item) => item.id)
    single.value = selection.length != 1
    multiple.value = !selection.length
}

/** 新增按钮操作 */
function handleAdd() {
    reset()
    open.value = true
    title.value = '添加岗位描述'
}

/** 修改按钮操作 */
function handleUpdate(row) {
    reset()
    const _id = row.id || ids.value
    getDesc(_id).then((response) => {
        form.value = response.data
        openUpdate.value = true
        title.value = '修改岗位描述'
    })
}

/** 提交按钮 */
function submitForm() {
    proxy.$refs.descRef.validate((valid) => {
        if (valid) {
            addDesc(form.value).then((response) => {
                proxy.$modal.msgSuccess('新增成功')
                open.value = false
                getList()
            })
        }
    })
}

function submitFormUpdate() {
    proxy.$refs.descRef.validate((valid) => {
        if (valid) {
            if (form.value.id != null) {
                updateDesc(form.value).then((response) => {
                    proxy.$modal.msgSuccess('修改成功')
                    openUpdate.value = false
                    getList()
                })
            }
        }
    })
}
/** 删除按钮操作 */
function handleDelete(row) {
    const _ids = row.id || ids.value
    proxy.$modal
            .confirm(`是否确认删除岗位描述编号为"${_ids}"的数据项？`)
            .then(function () {
                return delDesc(_ids)
            })
            .then(() => {
                getList()
                proxy.$modal.msgSuccess('删除成功')
            })
            .catch(() => {})
}

/** 导出按钮操作 */
function handleExport() {
    proxy.download(
            'work/desc/export',
            {
                ...queryParams.value
            },
            `desc_${new Date().getTime()}.xlsx`
    )
}

function handleImport() {
    upload.title = '岗位权限导入'
    upload.open = true
}

// 表格高度动态变化
const tableHeight = ref(500)
const calculateFirstSectionHeight = () => {
    // 获取当前窗口的高度
    const windowHeight = window.innerHeight;
    // 偏移量，即需要减去的像素值
    const offset = 350;
    //转换为字符串，并添加单位 'px'，将
    tableHeight.value = `${windowHeight - offset}px`;
    //打印高度
    console.log(tableHeight.value);
}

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

function importTemplate() {
    proxy.download('work/desc/importTemplate', {}, `PermitDesc_template_${new Date().getTime()}.xlsx`)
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
.drawer-title {
  font-weight: bold;
  font-size: 16px;
  color: #000000;
}
.m-t-30 {
  margin-top: 30px;
}
.m-30 {
  margin: 30px;
}
.m-t-50 {
  margin-top: 20px;
}
.p-10 {
  padding: 10px;
}
.w-80p {
  width: 80%;
}
.w-60p {
  width: 60%;
}
</style>
