<template>
  <div class="flow-container" ref="flowContainer">
    <FlowItem v-for="item in flowItems" :key="item.taskNodeId" :flowItemInfo="item"></FlowItem>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import FlowItem from './FlowItem.vue'

/**
 *  approveResulT: 'wait',
      approveResultTxt: '审批同意',
      completedByTxt: '张三',
      taskNodeName: '组织负责人审批',
      delegatedByTxt: '王五',
      approveComments: '这里显示审批意见，有则显示',
      completedAt: '2024-03-07 09:12:45',
      costTime: '耗时3分24秒'
 */
defineProps({
  flowItems: {
    type: Array,
    default: () => [],
    require: true
  }
})

const flowContainer = ref()

const scllToBottom = () => {
  nextTick(() => {
    flowContainer.value.scrollTo({
      top: flowContainer.value.scrollHeight,
      behavior: 'smooth'
    })
  })
}

defineExpose({
  scllToBottom
})
</script>

<style scoped lang="scss">
.flow-container {
  overflow-y: auto;
  padding-top: 40px;
}
</style>
