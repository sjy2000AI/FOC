<template>
  <div class="app-container">
    <div class="page-header">
      <el-breadcrumb separator="/">
        <b>绩效指标管理</b>
      </el-breadcrumb>
    </div>
    <!--工具栏-->
    <vxe-toolbar ref="toolbarRef">
      <template #tools>
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button
              type="primary"
              plain
              icon="Plus"
              @click="handleAdd"
              v-hasPermi="['work:performanceMark:add']"
              >新增配置</el-button
            >
          </el-col>
          <el-col :span="1.5">
            <el-button
              plain
              icon="Download"
              @click="handleExport"
              v-hasPermi="['work:performanceMark:export']"
              >导出</el-button
            >
          </el-col>
        </el-row>
      </template>
    </vxe-toolbar>

    <!-- 描述列表展示区域 -->
    <el-collapse v-model="activeNames" class="custom-collapse">
      <!-- 生效指标面板 -->
      <el-collapse-item name="1">
        <template #title>
          <div class="custom-collapse-title active-title">
            <span class="title-text">生效指标</span>
            <span class="icon-ele"> {{ performanceMarkList.length }}项 </span>
          </div>
        </template>

        <!-- 新增滚动容器：固定高度，超出滚动 -->
        <div class="collapse-content-scroll">
          <template v-for="(item, index) in performanceMarkList" :key="index">
            <el-card class="mb-4 card-compact hover-card">
              <!-- 卡片内容保持不变 -->
              <div class="field-row first-row">
                <div class="field-item wide-item">
                  <span class="field-label"></span>
                  <span class="field-value" style="font-weight: bold">{{
                    item.evaluationIndexDesc
                  }}</span>
                  <span class="field-label">状态：</span>
                  <span class="field-value inline-value">
                    <dict-tag :options="ev_bill_flag" :value="item.billFlag" />
                  </span>
                </div>
              </div>
              <div class="field-row second-row">
                <div class="field-item small-item">
                  <span class="field-label">启用日期：</span>
                  <span class="field-value">{{ item.evaluationStartDate }}</span>
                  <span class="field-label">失效日期：</span>
                  <span class="field-value">{{ item.evaluationEndDate }}</span>
                  <span class="field-label">版本号：</span>
                  <span class="field-value">{{ item.evaluationVersion }}</span>
                </div>
              </div>
              <div class="hover-actions mt-2" style="text-align: right; margin-top: -40px">
                <el-button type="primary" size="small" plain @click="handleUpdate(item)"
                  >查看</el-button
                >
                <el-button type="info" size="small" plain @click="handleCopy(item)">复制</el-button>
                <el-button type="warning" size="small" plain @click="handleEx(item)"
                  >导出</el-button
                >
                <el-button
                  type="danger"
                  size="small"
                  plain
                  @click="handleDelete(item)"
                  style="margin-left: 8px"
                  v-if="item.billFlag === '2'"
                  >删除</el-button
                >
              </div>
            </el-card>
            <el-divider border-style="dotted"></el-divider>
          </template>
        </div>
      </el-collapse-item>
    </el-collapse>

    <!-- 失效指标展示区域 -->
    <el-collapse v-model="activeNames" class="custom-collapse">
      <el-collapse-item name="2">
        <template #title>
          <div class="custom-collapse-title">
            <span class="title-text">失效指标</span>
            <span class="icon-ele"> {{ performanceMarkListNo.length }}项 </span>
          </div>
        </template>

        <!-- 新增滚动容器：固定高度，超出滚动 -->
        <div class="collapse-content-scroll">
          <template v-for="(item, index) in performanceMarkListNo" :key="index">
            <el-card class="mb-4 card-compact hover-card">
              <!-- 卡片内容保持不变 -->
              <div class="field-row first-row">
                <div class="field-item wide-item">
                  <span class="field-label"></span>
                  <span class="field-value" style="font-weight: bold">{{
                    item.evaluationIndexDesc
                  }}</span>
                  <span class="field-label">状态：</span>
                  <span class="field-value inline-value">
                    <dict-tag :options="ev_bill_flag" :value="item.billFlag" />
                  </span>
                </div>
              </div>
              <div class="field-row second-row">
                <div class="field-item small-item">
                  <span class="field-label">启用日期：</span>
                  <span class="field-value">{{ item.evaluationStartDate }}</span>
                  <span class="field-label">失效日期：</span>
                  <span class="field-value">{{ item.evaluationEndDate }}</span>
                  <span class="field-label">版本号：</span>
                  <span class="field-value">{{ item.evaluationVersion }}</span>
                </div>
              </div>
              <div class="hover-actions mt-2" style="text-align: right; margin-top: -40px">
                <el-button type="primary" size="small" plain @click="handleUpdate(item)"
                  >查看</el-button
                >
                <el-button type="info" size="small" plain @click="handleCopy(item)">复制</el-button>
                <el-button type="warning" size="small" plain @click="handleEx(item)"
                  >导出</el-button
                >
              </div>
            </el-card>
            <el-divider border-style="dotted"></el-divider>
          </template>
        </div>
      </el-collapse-item>
    </el-collapse>
  </div>
</template>

<script setup name="PerformanceMark">
import {
  listPerformanceMark,
  listPerformanceMarkNo,
  delPerformanceMark,
  refreshPerformanceMark
} from '@/api/work/performanceMark'
import VXETable from 'vxe-table'
import { useRouter } from 'vue-router'
import { getCurrentInstance, onMounted, ref } from 'vue'

// 引入路由
const router = useRouter()
const { proxy } = getCurrentInstance()
const toolbarRef = ref()
const performanceMarkList = ref([])
const performanceMarkListNo = ref([])
const activeNames = ref(['1'])
const { ev_bill_flag } = proxy.useDict('ev_bill_flag')

/**
 * 方法
 */
// 查询列表
async function getList() {
  try {
    // 先执行第一个请求
    const res1 = await listPerformanceMark()
    performanceMarkList.value = res1.rows

    // 第一个请求完成后，再执行第二个请求
    const res2 = await listPerformanceMarkNo()
    performanceMarkListNo.value = res2.rows
  } catch (error) {
    // 统一处理错误（如提示用户）
    console.error('数据加载失败:', error)
  }
}
// 新增页跳转
function handleAdd() {
  router.push('/work/performance/performanceMarkAdd')
}

// 复制
function handleCopy(row) {
  const id = row?.id || (checkedRows.value.length ? checkedRows.value[0].id : null)
  router.push({
    path: '/work/performance/performanceMarkAdd',
    query: {
      id
    }
  })
}

// 修改页跳转（路径跳转）
function handleUpdate(row) {
  // 获取选中的记录ID（支持直接点击行修改或选中后点击修改按钮）
  const id = row?.id || (checkedRows.value.length ? checkedRows.value[0].id : null)
  const billFlag =
    row?.billFlag || (checkedRows.value?.length ? checkedRows.value[0].billFlag : null)
  if (!id) {
    VXETable.modal.message({ content: '请选择需要修改的记录', status: 'warning' })
    return
  }

  // 跳转到修改页面，传递ID参数和返回地址
  router.push({
    name: 'performanceMarkEdit', // 路由名称，与路由配置中的name一致
    params: {
      id,
      billFlag // 传递记录ID（无需encodeURIComponent，路由会自动处理）
    }
  })
}

// 删除按钮操作
function handleDelete(row) {
  const ids = row.id || checkedRows.value.map((item) => item.id)
  VXETable.modal.confirm('是否确认删除').then((type) => {
    if (type === 'confirm') {
      delPerformanceMark(ids)
        .then(() => {
          getList()
          VXETable.modal.message({ content: '删除成功', status: 'success' })
        })
        .catch((error) => {
          VXETable.modal.confirm({ content: error, status: 'error' })
        })
    }
  })
}

// 导出按钮操作
function handleExport() {
  proxy.download('work/performanceMark/export', {}, `绩效指标配置.xlsx`)
}

// 单条数据导出
function handleEx(row) {
  // 构造参数：只传递当前行的id
  const params = {
    id: row.id // 对应后端PerformanceIndex的id属性
  }
  // 调用导出接口，参数会自动映射到后端的PerformanceIndex对象
  proxy.download('work/performanceMark/export', params, `绩效指标.xlsx`)
}

onMounted(async () => {
  try {
    // 页面刷新时先调用refresh接口
    await refreshPerformanceMark()
  } catch (error) {
  } finally {
    // 无论刷新成功与否，都加载列表数据
    getList()
  }
})
</script>
<style scoped>
.el-breadcrumb {
  font-size: 18px;
}
::v-deep .el-collapse-item__arrow {
  display: none !important;
}
.custom-collapse-title {
  position: relative;
  justify-content: space-between;
  display: inline-flex;
  align-items: center;
  padding-bottom: 4px;
  font-size: 16px;
  font-weight: 700;
  width: 100%;
}

.custom-collapse-title::before {
  content: '▼';
  color: #1890ff;
  font-size: 14px;
  transform: rotate(180deg);
  margin-right: 8px;
}

.custom-collapse-title::after {
  content: '';
  position: absolute;
  left: -7px;
  right: -10px;
  bottom: 0;
  bottom: 8px; /* 上移下划线位置 */
  height: 2px; /* 加粗下划线 */
  width: 8%;
  background-color: currentColor;
}
.el-collapse {
  border: none; /* 移除默认边框 */

  /* 新增折叠面板间距 */
  .el-collapse-item {
    background: #f5f7fa;
    border-radius: 4px;
    padding: 8px;

    /* 保持标题样式统一 */
    .custom-collapse-title {
      font-size: 16px;
      font-weight: 700;
    }
  }
}
::v-deep .el-collapse-item__header {
  display: flex !important;
  justify-content: space-between !important;
  align-items: center !important;
  height: 40px; /* 标题栏高度 */
  padding-right: 16px; /* 去除箭头后，调整右侧内边距避免内容贴边 */
}
.icon-ele {
  margin-left: auto;
  /* 增大内边距，让标签更饱满 */
  padding: 7px 14px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  /* 放大标签文字 */
  font-size: 15px;
  color: #409eff;
  background-color: #f5f7fa;
  white-space: nowrap;
  line-height: 1;
}

/* 字段行容器：横向排列，压缩间距 */
/* 字段行容器：横向排列，压缩间距 */
.field-row {
  display: flex;
  width: 100%;
  margin-bottom: 12px; /* 行与行之间的距离 */
  align-items: flex-start; /* 顶部对齐，避免文字换行后错位 */
  /* 关键：设置同一行元素之间的间距，可根据需求微调 */
  gap: 20px;
}

/* 第一行两个字段的布局 */
.first-row {
  gap: 16px; /* 两个主字段之间的间距 */
}

/* 第二行三个字段的布局 */
.second-row {
  gap: 12px; /* 三个小字段之间的间距（更小） */
}

/* 第一行左侧宽字段（考核指标描述） */
.wide-item {
  flex: 2; /* 占比更大 */
}

/* 第一行右侧字段（单据流转状态） */
.field-item:not(.wide-item):not(.small-item) {
  flex: 1; /* 占比适中 */
}

/* 第二行三个小字段 */
.small-item {
  flex: 1; /* 三等分 */
}

/* 字段标题样式 */
.field-label {
  font-weight: bold;
  color: #606266;
  min-width: 90px; /* 固定标题宽度，避免参差不齐 */
  margin-right: 3px; /* 标题与内容的间距 */
  margin-left: 30px;
}

/* 字段内容样式 */
.field-value {
  color: #303133;
  word-break: break-all; /* 内容过长时自动换行 */
}

/* 单据流转状态的内容：确保状态标签紧跟标题，不换行 */
.inline-value {
  display: inline-block; /* 避免标签被挤压到下一行 */
}

.el-divider--horizontal {
  margin: 10px;
}

/* 修复hover效果：使用::v-deep穿透scoped限制 */
::v-deep .hover-card {
  transition: all 0.3s ease;
}

/* 默认隐藏操作按钮 */
::v-deep .hover-actions {
  opacity: 0;
  transition: opacity 0.3s ease;
}

/* 鼠标悬停卡片时 */
::v-deep .hover-card:hover {
  background-color: #f0f2f5 !important; /* 浅灰色背景（加!important提高优先级） */
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

/* 悬停时显示操作按钮 */
::v-deep .hover-card:hover .hover-actions {
  opacity: 1;
}

/* 折叠面板内容滚动容器 */
.collapse-content-scroll {
  max-height: 350px; /* 固定最大高度，可根据需求调整 */
  overflow-y: auto; /* 垂直方向超出时显示滚动条 */
  overflow-x: hidden; /* 强制隐藏横向滚动条，禁止横向滚动 */
  padding: 0 10px; /* 预留内边距，避免内容贴边 */
  box-sizing: border-box; /* 确保内边距不会增加容器总高度 */
}

/* 确保卡片内容不超出容器宽度（核心） */
.el-card {
  width: 100%;
  box-sizing: border-box; /* 卡片自身盒模型计算，避免内容撑宽 */
}

.field-row {
  flex-wrap: wrap; /* 当内容过长时自动换行，避免横向溢出 */
}

/* 美化滚动条（可选） */
.collapse-content-scroll::-webkit-scrollbar {
  width: 6px; /* 滚动条宽度 */
}
.collapse-content-scroll::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}
.collapse-content-scroll::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}
.collapse-content-scroll::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}
</style>
