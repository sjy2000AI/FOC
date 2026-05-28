<template>
  <el-card shadow="never" class="common-card" style="margin-top: -40px;">
    <el-form
            :model="queryParams"
            label-position="right"
            label-width="100px"
            @submit.prevent="handleQuery"
            @reset.prevent="resetQuery"
            inline
    >
      <el-form-item label="岗位" prop="postDesc">
        <vxe-select
                v-model="selectedValues"
                placeholder="请选择"
                multiple
                filterable
                clearable
                style="width: 390px;z-index:999;"
                :filter-method="customFilterMethod"
        >
          <template #header>
            <vxe-checkbox
                    v-model="checkAll"
                    @change="handleCheckAll"
            >
              选择所有
            </vxe-checkbox>
          </template>
          <vxe-option
                  v-for="item in descLi"
                  :key="item.postId"
                  :value="item.postDesc"
                  :label="`${item.postDesc}-${item.postName}-${item.postPosition}`"
          />
        </vxe-select>
      </el-form-item>

      <el-form-item>
        <el-button type="primary" native-type="submit">搜索</el-button>
        <el-button native-type="reset">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table
      v-loading="loading"
      ref="tableRef"
      :data="descList"
      size="small"
      style="margin-top: 10px;"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="岗位代码" align="center" prop="postDesc" />
        <el-table-column label="岗位名称" align="center" prop="postName" />
      <el-table-column label="岗位节点" align="center" prop="postPosition" />
      <el-table-column label="岗位成熟度" align="center" prop="postMaturity">
        <template #default="scope">
          <el-select
            v-model="scope.row.postMaturity"
            placeholder="岗位成熟度"
            clearable
            size="small"
          >
            <el-option
              v-for="dict in documentrisk_maturity"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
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
  </el-card>
</template>

<script setup name="AllPosts">
import {listDesc, getDesc, delDesc, addDesc, updateDesc, permitli} from '@/api/work/desc'
import {ref, toRefs, watch} from 'vue'


const { proxy } = getCurrentInstance()
const { documentrisk_maturity } = proxy.useDict('documentrisk_maturity')


const descList = ref([])
const descLi = ref(undefined)
const open = ref(false)
const loading = ref(true)
const showSearch = ref(true)

const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref('')
const selectedValues = ref([]);
const checkAll = ref(false)
const filteredOptions = ref([]);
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
      postDescList:[]
  },
  rules: {}
})

const { queryParams, form, rules } = toRefs(data)
const handleCheckAll = (val) => {
  const filteredValues = filteredOptions.value.map((item) => item.value);
  if (val.value) {
    selectedValues.value = Array.from(new Set([...selectedValues.value, ...filteredValues]));
  } else {
    selectedValues.value = selectedValues.value.filter((value) => !filteredValues.includes(value));
  }
};

const customFilterMethod = ({ searchValue, option }) => {
  const itemLabel = `${option.label}`;
  const matches = itemLabel.toLowerCase().includes(searchValue.toLowerCase());
  if (matches) {
    const exists = filteredOptions.value.find((o) => o.value === option.value);
    if (!exists) {
      filteredOptions.value.push(option);
    }
  } else {
    filteredOptions.value = filteredOptions.value.filter((o) => o.value !== option.value);
  }
  return matches;
};
/**
 * 以下为父组件调用新增的
 */
const selectList = ref([])
defineExpose({
  selectList
})
// 接收父组件传来的数据
const props = defineProps({
  curIds: Array
})
const { curIds } = toRefs(props) // 直接使用props中的sonData
const ids = ref(props.curIds)
watch(
  () => curIds.value.data, // 监听
  () => {
    // console.log(`子组件接收父组件传入的数据`, curIds.data)
  }
)

/** 查询岗位描述列表 */
function getList() {
  loading.value = true
  listDesc(queryParams.value).then((response) => {
    descList.value = response.rows
    total.value = response.total
    loading.value = false
    handleDefaultSelected()
  })
}

// 取消按钮
function cancel() {
  open.value = false
  reset()
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    postId: null,
    postDesc: null,
    postPosition: null,
    postMaturity: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    remark: null,
    isDeleted: null
  }
  proxy.resetForm('descRef')
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1
  queryParams.value.postDescList=selectedValues.value
  getList()
}

/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm('queryRef')
  selectedValues.value=[]
  checkAll.value=false
  handleQuery()
}

// 多选框选中数据
function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.id)
  single.value = selection.length != 1
  multiple.value = !selection.length
  // 将数据存储到selectList中
  selectList.value = selection.map((item) => item)
  // console.log(selectList.value);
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
    open.value = true
    title.value = '修改岗位描述'
  })
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs.descRef.validate((valid) => {
    if (valid) {
      if (form.value.id != null) {
        updateDesc(form.value).then((response) => {
          proxy.$modal.msgSuccess('修改成功')
          open.value = false
          getList()
        })
      } else {
        addDesc(form.value).then((response) => {
          proxy.$modal.msgSuccess('新增成功')
          open.value = false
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

/**
 * 处理表格默认选中行
 */
const tableRef = ref()
function handleDefaultSelected() {
  nextTick(() => {
    descList.value.forEach((item) => {
      if (curIds.value.includes(item.postId)) {
        // console.log("item ",item);
        tableRef.value.toggleRowSelection(item, undefined)
      }
    })
    // console.log("当前选中的行：", ids);
  })
}

function getDescSelect() {
    permitli().then((response) => {
        descLi.value=response.data
    })

}
getList()
getDescSelect()
</script>
<style>
.vxe-form--item-inner {
    margin-left: -50px;
}
button.vxe-button.type--button.theme--primary {
  margin-left: 50px;
}
</style>