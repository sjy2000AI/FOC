<template>
  <ere-result v-if="activitySource === 'EPM_ERE'"></ere-result>
  <fssc3-result
    v-else-if="
      currentSource === 'FSSC3' &&
      processType !== 'AR16' &&
      processType !== 'AR15' &&
      processType !== 'AR17'
    "
  ></fssc3-result>
  <!-- AR15 + AR17 都走 fssc3-open -->
  <fssc3-open
    v-else-if="currentSource === 'FSSC3' && (processType === 'AR17' || processType === 'AR15')"
  ></fssc3-open>
  <fssc3-right v-else-if="currentSource === 'FSSC3' && processType === 'AR16'"></fssc3-right>
  <cvm1-result v-else-if="isEmbedded === 'Y' && processType !== 'R01'"></cvm1-result>
  <R01-result v-else-if="isEmbedded === 'Y' && processType === 'R01'"></R01-result>
  <cvm2-result v-else></cvm2-result>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import Cvm1Result from '@//views/work/DocumentAuditResultHeader/cvm1Result.vue'
import Cvm2Result from '@//views/work/DocumentAuditResultHeader/cvm2Result.vue'
import { useRoute } from 'vue-router'
import { listCheckpoint } from '@//api/work/checkpoint'
import { getEpmpendingByDocumentNumber, getPiaoyitongJumpUrl } from '@//api/work/epmpending'
import R01Result from '@//views/work/DocumentAuditResultHeader/R01Result.vue'
import fssc3Result from './fssc3Result.vue'
import fssc3Open from './fssc3Open.vue'
import fssc3Right from './fssc3Right.vue'
import ereResult from './ereResult.vue'

const route = useRoute()
const isCvm1 = ref()
const isCvm2 = ref()
const isEmbedded = ref('')
const documentNumber = ref()
const pushTimes = ref()
const currentEpmpending = ref()
const currentSource = ref()
const currentInvoiceProcParam = ref()
const activitySource = ref()
const processType = ref()

onMounted(async () => {
  // 接收路由参数
  isCvm1.value = route.params && route.params.isCvm1
  isCvm2.value = route.params && route.params.isCvm2
  documentNumber.value = route.params?.documentId
  pushTimes.value = route.params?.pushTimes

  // 查询单据信息
  await getEpmpendingByDocumentNumber(documentNumber.value, pushTimes.value).then(
    async (response) => {
      currentEpmpending.value = response.data
      currentSource.value = response.data.source
      activitySource.value = response.data.activitySource
      processType.value = response.data.processType
      currentInvoiceProcParam.value = response.data.invoiceProcParam

      // ====================== 核心改动 ======================
      // AR15 / AR16 / AR17 全部跳转票易通
      if (currentSource.value === 'FSSC3' && ['AR15', 'AR16', 'AR17'].includes(processType.value)) {
        // 新增条件：AR15 并且 currentInvoiceProcParam.value === 'E' → 走新跳转
        if (processType.value === 'AR15' && currentInvoiceProcParam.value === 'E') {
          // 这里替换成你的新跳转方法名
          await handleJumpToNewMethod()
        } else {
          // 原来的逻辑：AR16、AR17、AR15非E
          await handleJumpToPiaoyitong()
        }
        return
      }

      if (response.data.isCvm2 === 0) {
        isEmbedded.value = 'Y'
      }
    }
  )

  // checkpoint 判断
  const queryParams = {
    pageNum: 1,
    pageSize: 20,
    documentId: documentNumber.value,
    pushTimes: pushTimes.value,
    buttonStatus: 1
  }
  listCheckpoint(queryParams).then((response) => {
    if (response.rows && response.rows.length > 0) {
      isEmbedded.value = 'N'
    } else {
      isEmbedded.value = 'Y'
    }
  })
})

// ====================== 统一跳转方法（AR15/16/17通用） ======================
async function handleJumpToPiaoyitong() {
  try {
    const res = await getPiaoyitongJumpUrl(documentNumber.value, pushTimes.value, 'sellerBill')
    await openWindowOnRightScreen(res.data.url)
  } catch (err) {
    console.error('跳转票易通失败', err)
  }
}

async function handleJumpToNewMethod() {
  try {
    const res = await getPiaoyitongJumpUrl(documentNumber.value, pushTimes.value, 'preinvoice')
    await openWindowOnRightScreen(res.data.url)
  } catch (err) {
    console.error('跳转票易通失败', err)
  }
}

// ====================== 辅助函数：右屏打开窗口 ======================
async function openWindowOnRightScreen(url) {
  const currentWindow = window
  let displays = []

  // 获取多显示器信息
  if (window.screen.isExtended && window.getScreenDetails) {
    try {
      const screenDetails = await window.getScreenDetails()
      displays = screenDetails.screens
    } catch (error) {
      console.error('无法获取多显示器信息:', error)
    }
  }

  // 如果有多个屏幕
  if (displays.length > 1) {
    // 找到当前窗口所在的屏幕
    const currentDisplay =
      displays.find(
        (display) =>
          currentWindow.screenX >= display.left &&
          currentWindow.screenX < display.left + display.width &&
          currentWindow.screenY >= display.top &&
          currentWindow.screenY < display.top + display.height
      ) || displays[0]

    // 找到【不是当前屏幕】的第一个屏幕（另一块屏）
    const targetDisplay = displays.find((display) => display !== currentDisplay)

    if (targetDisplay) {
      const { width } = targetDisplay
      const { height } = targetDisplay
      const { left } = targetDisplay
      const { top } = targetDisplay

      const features = `width=${width},height=${height},left=${left},top=${top},toolbar=no,location=no,directories=no,status=no,menubar=no,scrollbars=yes,resizable=yes`

      const newWindow = window.open(url, '_blank', features)

      if (newWindow) {
        newWindow.addEventListener('load', () => {
          try {
            // 全屏
            if (newWindow.document.documentElement.requestFullscreen) {
              newWindow.document.documentElement.requestFullscreen()
            } else if (newWindow.document.documentElement.mozRequestFullScreen) {
              newWindow.document.documentElement.mozRequestFullScreen()
            } else if (newWindow.document.documentElement.webkitRequestFullscreen) {
              newWindow.document.documentElement.webkitRequestFullscreen()
            } else if (newWindow.document.documentElement.msRequestFullscreen) {
              newWindow.document.documentElement.msRequestFullscreen()
            }

            // 兜底定位
            newWindow.moveTo(left, top)
            newWindow.resizeTo(width, height)
          } catch (error) {
            console.error('无法设置全屏:', error)
            newWindow.moveTo(left, top)
            newWindow.resizeTo(width, height)
          }
        })
        return newWindow
      }
    }
  }

  // 单显示器降级方案
  const newWindow = window.open(url, '_blank')
  if (newWindow) {
    newWindow.addEventListener('load', () => {
      try {
        if (newWindow.document.documentElement.requestFullscreen) {
          newWindow.document.documentElement.requestFullscreen()
        } else if (newWindow.document.documentElement.mozRequestFullScreen) {
          newWindow.document.documentElement.mozRequestFullScreen()
        } else if (newWindow.document.documentElement.webkitRequestFullscreen) {
          newWindow.document.documentElement.webkitRequestFullscreen()
        } else if (newWindow.document.documentElement.msRequestFullscreen) {
          newWindow.document.documentElement.msRequestFullscreen()
        }
      } catch (error) {
        console.error('无法设置全屏:', error)
      }
    })
  }
  return newWindow
}
</script>
