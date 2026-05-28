<template>
  <div class="app-container">
    <el-tabs v-model="activeName">
      <!--一、绩效数据-->
      <el-tab-pane label="绩效数据" name="performanceData">
        <performance-date></performance-date>
      </el-tab-pane>
      <!--二、绩效奖金-->
      <el-tab-pane label="绩效奖金" name="PerformanceBonus">
        <performance-bonus></performance-bonus>
      </el-tab-pane>
      <!--三、绩效指标-->
      <el-tab-pane label="绩效指标管理" name="PerformanceMark">
        <performance-mark></performance-mark>
      </el-tab-pane>
      <!--四、绩效目标管理-->
      <el-tab-pane label="绩效目标管理" name="PerformanceTarget">
        <Performance-target></Performance-target>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import PerformanceDate from '@//views/work/performance/performaceDate.vue'
import PerformanceBonus from '@//views/work/performance/PerformanceBonus.vue'
import PerformanceMark from '@/views/work/performance/performanceMark.vue'
import PerformanceTarget from '@/views/work/performance/PerformanceTarget.vue'

const route = useRoute()
const activeName = ref('performanceData')
// 页面加载时，检查路由参数并激活指定页签 1
onMounted(() => {
  const targetTab = route.query.activeName
  if (targetTab && ['performanceData', 'PerformanceBonus', 'PerformanceMark'].includes(targetTab)) {
    activeName.value = targetTab // 激活参数指定的页签
  }
})
</script>
