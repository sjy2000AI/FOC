<template>
  <div class="app-container">
    <el-tabs v-model="activeName">
      <!--一、培训通知-->
      <!-- 一、培训通知 -->
      <el-tab-pane
        :label="`培训通知 (${total || 0})`"
      name="first"
      >
        <Offline></Offline>
      </el-tab-pane>
      <el-tab-pane
        :label="`培训报告`"
        name="second"
      >
        <Time></Time>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, onUnmounted } from 'vue'
import Offline from '@//views/train/Offlinerelease/offline.vue'
import Time from '@//views/train/Offlinerelease/time.vue'
import { listOfflinerelease } from '@//api/train/Offlinerelease'


const activeName = ref('first')


const total = ref(0);
// 查询列表
function getList() {
  listOfflinerelease().then(response => {
    total.value = response.total;
  });
}
onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>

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
