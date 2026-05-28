<template>
  <el-form :inline="true" :model="formInline" class="demo-form-inline">
    <el-card style="max-width: 1100px; margin-top: 20px; margin-left: 20px">
      <el-descriptions title="飞机票数据获取" style="margin-top: 30px; margin-left: 20px">
      </el-descriptions>
      <el-divider style="margin-top: -5px"></el-divider>
      <el-form-item label="飞机平台" style="margin-left: 20px; margin-top: 10px">
        <el-select
          v-model="codes"
          placeholder="请选择"
          clearable
          multiple
          style="width: 180px; margin-left: 10px"
        >
          <el-option
            v-for="dict in maycurfetch_code"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="开始时间">
        <el-date-picker
          v-model="formInline.startTime"
          type="datetime"
          placeholder="请选择日期"
          clearable
          format="YYYY-MM-DD HH:mm:ss"
          value-format="YYYY-MM-DD HH:mm:ss"
          style="width: 180px; margin-left: 10px"
        />
      </el-form-item>
      <el-form-item label="结束时间">
        <el-date-picker
          v-model="formInline.endTime"
          type="datetime"
          placeholder="请选择日期"
          clearable
          format="YYYY-MM-DD HH:mm:ss"
          value-format="YYYY-MM-DD HH:mm:ss"
          style="width: 180px; margin-left: 10px"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="onSubmit">获取数据</el-button>
      </el-form-item>
    </el-card>
  </el-form>
  <el-form :inline="true" :model="formCar" class="demo-form-inline">
    <el-card style="max-width: 1100px; margin-top: 20px; margin-left: 20px">
      <el-descriptions title="打车数据获取" style="margin-top: 30px; margin-left: 20px">
      </el-descriptions>
      <el-divider style="margin-top: -5px"></el-divider>
      <el-form-item label="打车平台" style="margin-left: 20px; margin-top: 10px">
        <el-select
          v-model="codesCar"
          placeholder="请选择"
          clearable
          multiple
          style="width: 180px; margin-left: 10px"
        >
          <el-option
            v-for="dict in maycurfecthcar_code"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="开始时间">
        <el-date-picker
          v-model="formCar.startTime"
          type="datetime"
          placeholder="请选择日期"
          clearable
          format="YYYY-MM-DD HH:mm:ss"
          value-format="YYYY-MM-DD HH:mm:ss"
          style="width: 180px; margin-left: 10px"
        />
      </el-form-item>
      <el-form-item label="结束时间">
        <el-date-picker
          v-model="formCar.endTime"
          type="datetime"
          placeholder="请选择日期"
          clearable
          format="YYYY-MM-DD HH:mm:ss"
          value-format="YYYY-MM-DD HH:mm:ss"
          style="width: 180px; margin-left: 10px"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="onSubmitCar">获取数据</el-button>
      </el-form-item>
    </el-card>
  </el-form>
</template>

<script setup>
import { getCurrentInstance, reactive, ref } from 'vue'
import { listNoepmpending, listCar } from '@/api/work/MaycurFetch'
import VXETable from 'vxe-table'

const { proxy } = getCurrentInstance()
// eslint-disable-next-line camelcase
const { maycurfetch_code, maycurfecthcar_code } = proxy.useDict(
  'maycurfetch_code',
  'maycurfecthcar_code'
)
const codes = ref([])
const codesCar = ref([])
const formInline = reactive({
  appCodes: '',
  startTime: '',
  endTime: ''
})

const formCar = reactive({
  appCodes: '',
  startTime: '',
  endTime: ''
})

const getTypeLabel = (value) => {
  // eslint-disable-next-line camelcase
  const options = maycurfetch_code.value
  // eslint-disable-next-line no-shadow
  const option = options.find((option) => option.value === value)
  return option ? option.value : ''
}

const getTypeLabelCar = (value) => {
  // eslint-disable-next-line camelcase
  const options = maycurfecthcar_code.value
  // eslint-disable-next-line no-shadow
  const option = options.find((option) => option.value === value)
  return option ? option.value : ''
}

const clickDateFlag = (startTime, endTime) => {
  const start = new Date(startTime)
  const end = new Date(endTime)
  const difference = Math.abs(end - start)
  const dateconst = difference / (1000 * 60 * 60 * 24)
  if (dateconst > 7) {
    return false
  }
  // 没超过7天
  return true
}

const onSubmit = () => {
  const datas = codes.value
  const dict = []
  for (let i = 0; i < datas.length; i += 1) {
    dict.push(getTypeLabel(datas[i]))
  }
  formInline.appCodes = dict.join(',')
  console.log(formInline.startTime)
  console.log(formInline.endTime)
  const clickDateFlags = clickDateFlag(formInline.startTime, formInline.endTime)
  console.log(clickDateFlags)
  if (clickDateFlags) {
    listNoepmpending(formInline).then((r) => {
      console.log(r)
      VXETable.modal.message({ content: '获取成功', status: 'success' })
    })
  } else {
    VXETable.modal.message({ content: '时间段不可超过7天', status: 'error' })
  }
}
const onSubmitCar = () => {
  const datas = codesCar.value
  const dict = []
  for (let i = 0; i < datas.length; i += 1) {
    dict.push(getTypeLabelCar(datas[i]))
  }
  formCar.appCodes = dict.join(',')
  const clickDateFlags = clickDateFlag(formCar.startTime, formCar.endTime)
  if (clickDateFlags) {
    listCar(formCar).then((r) => {
      console.log(r)
      VXETable.modal.message({ content: '获取成功', status: 'success' })
    })
  } else {
    VXETable.modal.message({ content: '时间段不可超过7天', status: 'error' })
  }
}

</script>

<style>
.demo-form-inline .el-input {
  --el-input-width: 220px;
}

.demo-form-inline .el-select {
  --el-select-width: 220px;
}
</style>
