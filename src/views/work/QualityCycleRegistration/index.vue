<template>
  <div class="app-container">
    <div class="warning-banner">
      <div class="issue-scroll-container" @mouseenter="pauseScroll" @mouseleave="resumeScroll">
        <div
          class="issue-scroll-content"
          :style="{ transform: `translateY(${-currentIndex * 24}px)` }"
        >
          <div v-for="(item, index) in issueDescWithPrefix" :key="index" class="issue-item">
            {{ item }}
          </div>
        </div>
      </div>
    </div>
    <el-tabs v-model="activeName">
      <!--一、部门改善子措施-->
      <el-tab-pane label="部门改善措施" name="first">
        <department-improve></department-improve>
      </el-tab-pane>

      <!--二、瑕疵待办录入 -->
      <el-tab-pane label="线下数据导入" name="second">
        <flaw-pending-input />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, onUnmounted } from 'vue'
import DepartmentImprove from '@//views/work/QualityCycleRegistration/departmentImprove.vue'
import { getQuaCount } from '@//api/work/flawpending'
import FlawPendingInput from './flawpendingInput.vue'

const activeName = ref('first')

// 质量事故数量
const accidentCount = ref('')
// 问题描述
const issueDesc = ref([])
// 滚动暂停状态
const isPaused = ref(false)
// 当前显示的索引
const currentIndex = ref(0)
// 滚动定时器
const scrollTimer = ref(null)

// 添加前缀后的问题描述数组
const issueDescWithPrefix = computed(() => {
  return issueDesc.value.map((item) => `！ 本日新增质量事故 ${accidentCount.value} 单，${item}`)
})

// 暂停滚动
function pauseScroll() {
  isPaused.value = true
  if (scrollTimer.value) {
    clearInterval(scrollTimer.value)
    scrollTimer.value = null
  }
}

// 恢复滚动
function resumeScroll() {
  isPaused.value = false
  startAutoScroll()
}

// 开始自动滚动
function startAutoScroll() {
  if (scrollTimer.value) {
    clearInterval(scrollTimer.value)
  }

  scrollTimer.value = setInterval(() => {
    if (!isPaused.value && issueDescWithPrefix.value.length > 0) {
      currentIndex.value = (currentIndex.value + 1) % issueDescWithPrefix.value.length
    }
  }, 3000)
}

function getCount() {
  getQuaCount().then((res) => {
    console.log(res.data)
    accidentCount.value = res.data.accidentCount
    issueDesc.value = res.data.issueDesc.filter((item) => item && item.trim() !== '')
    // 数据加载完成后开始滚动
    startAutoScroll()
  })
}

onMounted(() => {
  getCount()
})

onUnmounted(() => {
  if (scrollTimer.value) {
    clearInterval(scrollTimer.value)
  }
})
</script>

<style lang="scss" scoped>
.warning-banner {
  background-color: transparent;
  color: red;
  font-weight: bold;
  font-size: 16px;
  line-height: 40px; // 与 el-tabs 高度匹配，垂直居中
  position: relative;
  left: 100px; // 距离左侧 Xpx
  margin-bottom: 12px;
}

.issue-scroll-container {
  display: inline-block;
  width: 800px;
  height: 24px; /* 只显示一行的高度 */
  overflow: hidden;
  position: relative;
  transform: translateY(10px);
  vertical-align: top;
}

.issue-scroll-content {
  transition: transform 0.3s ease;
}

.issue-item {
  padding: 2px 0;
  line-height: 1.2;
  height: 24px;
}
</style>
