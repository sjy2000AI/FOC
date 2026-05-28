<template>
  <div>
    <el-drawer v-model="showFlowDialog" :show-close="false" destroy-on-close>
      <template #header="{ close }">
        <div class="title-content">
          <span class="title">审批流程</span>
          <el-icon @click="close" class="close-icon"><Close /></el-icon>
        </div>
      </template>
      <div ref="loadingContainer" style="min-height: 200px">
        <ProcessFlow ref="processFlow" :flow-items="flowPrevieInfo" />
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { nextTick, ref, watch } from 'vue'
import ProcessFlow from '@//views/work/QualityCycleRegistration/processFlow.vue'
import { processDetail, flowPreview } from '@//api/work/flawpending'
import { formatTimeBetween } from '@//utils/index'
import { ElLoading } from 'element-plus'

const props = defineProps({
  modelValue: {
    type: Boolean,
    require: false
  },
  businessId: {
    type: String,
    require: true
  },
  flowInstanceId: {
    type: String,
    require: false
  }
})

const emit = defineEmits(['update:modelValue'])

const showFlowDialog = ref(false)
const flowPrevieInfo = ref([])
const processFlow = ref()
const loadingContainer = ref()

const initData = async () => {
  let loading
  nextTick(() => {
    loading = ElLoading.service({ target: loadingContainer.value, fullscreen: false })
  })

  try {
    let { flowInstanceId } = props
    if (!props.flowInstanceId) {
      const res = await processDetail(props.businessId)
      flowInstanceId = res.data.flowInstanceId
    }
    const flowRes = await flowPreview(flowInstanceId)
    const response = { data: [] }
    if (flowRes.data) {
      response.data = flowRes.data
    }
    flowPrevieInfo.value = (response.data || []).map((v, index, array) => {
      const currentV = { ...v }
      if (currentV.createdA && currentV.completedAt) {
        currentV.costTime = formatTimeBetween(currentV.createdAt, currentV.completedAt)
      }
      // 如果是最后一个节点，不显示审批人姓名
      if (index === array.length - 1) {
        currentV.completedByTxt = ''
      }
      return currentV
    })
    loading && loading.close()
  } catch (error) {
    loading && loading.close()
  }
}

watch(
  () => props.modelValue,
  (val) => {
    showFlowDialog.value = val
    if (val) {
      // eslint-disable-next-line no-use-before-define
      showFlowProcess()
    }
  },
  { deep: true, immediate: true }
)

watch(
  () => showFlowDialog.value,
  (val) => {
    if (!val) {
      emit('update:modelValue', val)
    }
  }
)

const showFlowProcess = () => {
  flowPrevieInfo.value = []
  initData()
  nextTick(() => {
    processFlow.value.scllToBottom()
  })
}
</script>

<style scoped lang="scss">
:deep(.el-drawer__header) {
  padding-top: 0px;
  margin-bottom: 0px;
}

.title-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 44px;
  border-bottom: 1px solid #eeeeee;

  .title {
    font-weight: 500;
    color: #333333;
  }

  .close-icon {
    font-size: 18px;
  }
}
</style>
