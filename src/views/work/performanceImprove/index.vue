<template>
  <div class="app-container">
    <el-tabs v-model="activeName">
      <el-tab-pane v-for="tab in visibleTabs" :key="tab.name" :label="tab.label" :name="tab.name">
        <component :is="tab.component"></component>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import dataImprove from '@//views/work/performanceImprove/dataImprove.vue'
import performanceImpMgt from '@//views/work/performanceImprove/performanceImpMgt.vue'
import PerformanceImpMgtLeader from '@/views/work/performanceImprove/performanceImpMgtLeader.vue'
import performanceImpAudit from '@/views/work/performanceImprove/performanceImpAudit.vue'
import { checkPermi } from '@/utils/permission'

const route = useRoute()
const activeName = ref('dataImprove')

// 定义所有标签页配置
const allTabs = [
  {
    label: '数据导入',
    name: 'dataImprove',
    component: dataImprove,
    permission: 'work:performanceImprove:performanceImpMgt'
  },
  {
    label: '绩效改进管理',
    name: 'performanceImpMgt',
    component: performanceImpMgt,
    permission: 'work:performanceImprove:performanceImpMgt'
  },
  {
    label: '绩效改进管理',
    name: 'performanceImpMgtLeader',
    component: PerformanceImpMgtLeader,
    permission: 'work:performanceImprove:performanceImpMgtLeader'
  },
  {
    label: '绩效改进管理',
    name: 'performanceImpAudit',
    component: performanceImpAudit,
    permission: 'work:performanceImprove:performanceImpAudit'
  }
]

// 计算属性：根据权限过滤可见标签页
const visibleTabs = computed(() => {
  return allTabs.filter((tab) => checkPermi([tab.permission]))
})

// 页面加载时，检查路由参数并激活指定页签
onMounted(() => {
  const targetTab = route.query.activeName
  if (
    targetTab &&
    ['dataImprove', 'performanceImpMgt', 'performanceImpMgtLeader'].includes(targetTab)
  ) {
    activeName.value = targetTab // 激活参数指定的页签
  } else if (checkPermi(['work:performanceImprove:performanceImpMgt'])) {
    activeName.value = 'dataImprove'
  } else if (checkPermi(['work:performanceImprove:performanceImpMgtLeader'])) {
    activeName.value = 'performanceImpMgtLeader'
  } else if (checkPermi(['work:performanceImprove:performanceImpAudit'])) {
    activeName.value = 'performanceImpAudit'
  }
})
</script>
