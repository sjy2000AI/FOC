<template>
  <div class="link-system-card">
    <!-- 标题 -->
    <div class="card-header">
      <span class="card-title">外链系统</span>
    </div>

    <!-- 系统列表 + 末尾加号 -->
    <div class="card-body">
      <el-row :gutter="15" type="flex" justify="start" align="middle">
        <template v-for="(item, index) in links.slice(0, 11)" :key="index">
          <el-col :span="6">
            <div class="system-item" @click="goTarget(item.url)">
              <div class="system-icon" :style="{ background: randomBgColor() }">
                <span class="icon-text">{{ getIconText(item.name) }}</span>
              </div>
              <div class="system-name">{{ item.name }}</div>
            </div>
          </el-col>
        </template>

        <!-- 末尾加号按钮：和系统项样式一致 -->
        <el-col :span="6">
          <div class="system-item add-item" @click="handleClickWaiLian">
            <div class="system-icon add-icon">
              <span class="plus-text">+</span>
            </div>
            <div class="system-name">添加</div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 管理弹窗 -->
    <el-dialog v-model="showWaiLian" width="800" draggable destroy-on-close>
      <template #title>
        <span class="drawer-title">外链系统管理台</span>
      </template>
      <wai-lian-transfer @is-commit="handleIsCommit" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import WaiLianTransfer from '@/components/TreeTransfer/WaiLianTransfer.vue'
import { getOut } from '@/api/system/systemInfo'

const links = ref([])
const showWaiLian = ref(false)

// 随机背景色
function randomBgColor() {
  const colors = [
    '#e8f4fd',
    '#fff1e8',
    '#e8faf2',
    '#f0e8ff',
    '#fff4e8',
    '#e8f7ff',
    '#fce8ff',
    '#e8fffb',
    '#ffeee8',
    '#f2f4f7'
  ]
  return colors[Math.floor(Math.random() * colors.length)]
}

// 取第一个字作为图标
function getIconText(name) {
  if (!name) return '系'
  return name.substring(0, 1)
}

function goTarget(href) {
  window.open(href, '_blank')
}
function handleClickWaiLian() {
  showWaiLian.value = true
}
function handleIsCommit() {
  initGetOut()
  showWaiLian.value = false
}

function initGetOut() {
  links.value = []
  getOut().then((response) => {
    const outList = response.data
    outList.forEach((item) => {
      links.value.push({
        name: item.sysName,
        url: item.systemUrl,
        img: item.remark
      })
    })
  })
}

onMounted(() => {
  initGetOut()
})
</script>

<style scoped lang="scss">
.link-system-card {
  width: 100%;
  height: 100%;
  background: #ffffff;
  border-radius: 20px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
  border: 1px solid rgba(0, 0, 0, 0.05);
  box-sizing: border-box;
  padding: 24px;
  display: flex;
  flex-direction: column;
}

/* 标题 */
.card-header {
  margin-bottom: 24px;
}
.card-title {
  font-size: 17px;
  font-weight: 600;
  color: #1d2129;
}

.card-body {
  flex: 1;
}

/* 系统项：和截图一致的浅色方框 */
.system-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 16px 10px;
  border-radius: 12px;
  background: #fafbfc;
  border: 1px solid rgba(0, 0, 0, 0.04);
  cursor: pointer;
  transition: all 0.25s ease;
  gap: 8px;
}
.system-item:hover {
  background: #edf4ff;
  border-color: rgba(64, 158, 255, 0.2);
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.06);
}

.system-icon {
  width: 50px;
  height: 50px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: 600;
  color: #333;
}
.system-name {
  font-size: 14px;
  color: #333;
  font-weight: 500;
  text-align: center;
}

/* 末尾加号按钮：和系统项完全同构 */
.add-item .add-icon {
  background: #fafbfc;
  border: 1px solid rgba(0, 0, 0, 0.08);
  color: #409eff;
  font-size: 20px;
}

/* 行间距加大 */
:deep(.el-row) {
  row-gap: 24px;
}

.drawer-title {
  font-weight: 600;
  font-size: 16px;
  color: #1d2129;
}
</style>
