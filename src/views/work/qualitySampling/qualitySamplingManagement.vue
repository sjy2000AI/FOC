<template>
  <div class="app-container">
    <el-tabs v-model="activeName">
      <!-- 抽检任务发布 -->
      <el-tab-pane label="抽检任务发布" name="samplingTaskRelease">
        <sampling-task-release v-if="activeName === 'samplingTaskRelease'"></sampling-task-release>
      </el-tab-pane>

      <!-- 历史抽检数据 -->
      <el-tab-pane label="历史抽检数据" name="historicalData">
        <historical-sampling-data v-if="activeName === 'historicalData'"></historical-sampling-data>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import SamplingTaskRelease from '@//views/work/qualitySampling/samplingTaskRelease.vue'
import HistoricalSamplingData from '@//views/work/qualitySampling/historicalSamplingData.vue'

const activeName = ref('samplingTaskRelease')
</script>

<style lang="scss" scoped>
.app-container {
  padding: 20px;
}
</style>
