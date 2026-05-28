<template>
  <!-- 如果单据来自fssc3，直接走fssc3的内嵌式界面 -->
  <ere-result v-if="activitySource === 'EPM_ERE'" :from-url="fromUrl"></ere-result>
  <fssc3-result v-else-if="currentSource === 'FSSC3'"></fssc3-result>
  <cvm1-result
    v-else-if="isEmbedded === 'Y' && processType !== 'R01'"
    :from-url="fromUrl"
  ></cvm1-result>
  <R01-result
    v-else-if="isEmbedded === 'Y' && processType == 'R01'"
    :from-url="fromUrl"
  ></R01-result>
  <checkpoint-turnover-v2 v-else :from-url="fromUrl"></checkpoint-turnover-v2>
</template>

<script setup>
import { ref, onMounted, defineProps } from 'vue'
import Cvm1Result from '@//views/work/DocumentAuditResultHeader/cvm1Result.vue'
import { useRoute } from 'vue-router'
import { getEpmpendingByDocumentNumber } from '@//api/work/epmpending'
import CheckpointTurnoverV2 from '@//views/work/DocumentAuditResultHeader/CheckpointTurnoverV2.vue'
import R01Result from '@//views/work/DocumentAuditResultHeader/R01Result.vue'
import { listCheckpoint } from '@//api/work/checkpoint'
import fssc3Result from './fssc3Result.vue'
import ereResult from './ereResult.vue'

const route = useRoute()
const isCvm1 = ref()
const isCvm2 = ref()
// 是否走内嵌页面
const isEmbedded = ref('N')
const documentNumber = ref()
const pushTimes = ref()
// 当前单据信息
const currentEpmpending = ref()
const currentSource = ref()
const activitySource = ref()
const processType = ref()
const fromUrl = ref(route.query.fromUrl || '')
onMounted(() => {
  // 接收路由参数
  isCvm1.value = route.params && route.params.isCvm1
  isCvm2.value = route.params && route.params.isCvm2
  documentNumber.value = route.params && route.params.documentId
  pushTimes.value = route.params && route.params.pushTimes

  // 查询该单据实体
  getEpmpendingByDocumentNumber(documentNumber.value, pushTimes.value).then((response) => {
    currentEpmpending.value = response.data
    currentSource.value = response.data.source
    activitySource.value = response.data.activitySource
    processType.value = response.data.processType
    if (response.data.isCvm2 === 0) {
      isEmbedded.value = 'Y'
    }
  })

  // 查出该单据相关的checkpointList
  const queryParams = {
    pageNum: 1,
    pageSize: 20,
    documentId: documentNumber.value,
    pushTimes: pushTimes.value,
    buttonStatus: 1
  }
  listCheckpoint(queryParams).then((response) => {
    if (response.rows) {
      if (response.rows.length > 0) {
        isEmbedded.value = 'N'
      } else {
        isEmbedded.value = 'Y'
      }
    } else {
      isEmbedded.value = 'Y'
    }
    console.log(isEmbedded.value)
  })
})
</script>
