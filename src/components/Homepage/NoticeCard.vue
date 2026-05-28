<template>
  <div class="notice-card">
    <div class="tab-header">
      <span
        class="tab"
        :class="{ active: currentTab === item.code }"
        @click="switchTab(item.code)"
        v-for="item in tabList"
        :key="item.code"
      >
        {{ item.name }}
        <sup v-if="hasUnRead(item.code)" class="new-tag">新</sup>
      </span>
      <!-- 恢复 more 按钮点击事件 -->
      <span class="more-btn" @click="toRouter('/announce/notice')">more></span>
    </div>

    <div class="notice-list" v-loading="loading">
      <div
        class="notice-item"
        v-for="(item, index) in visibleList"
        :key="index"
        @click="handleUpdate(item)"
      >
        <div class="notice-title">
          <span class="content" :title="item.noticeTitle">{{ item.noticeTitle }}</span>
          <el-badge v-if="item.isRead === '0'">
            <el-icon color="#ff4d4f" size="16"><Bell /></el-icon>
          </el-badge>
        </div>
        <span class="date">{{ dateFormat(item.createTime) }}</span>
      </div>
    </div>

    <!-- 公告详情弹窗 -->
    <el-dialog v-model="open" width="1000" append-to-body draggable>
      <template #title>
        <div class="avue-crud__dialog__header">
          <span style="font-weight: 520; color: rgba(0, 0, 0, 0.85); word-wrap: break-word">
            <span
              style="
                display: inline-block;
                background-color: #3478f5;
                width: 3px;
                height: 20px;
                margin-right: 5px;
                float: left;
                margin-top: 2px;
              "
            ></span>
            {{ form.noticeTitle }}
          </span>
        </div>
      </template>
      <el-card>
        <div
          v-html="form.noticeContent"
          style="margin-left: 0; margin-right: 76px"
          class="ql-editor"
        ></div>
        <div style="margin-top: -10px">
          <span style="margin-left: 720px">{{ form.createBy }}</span>
          <span style="margin-left: 20px">{{ form.createTime }}</span>
        </div>
      </el-card>
      <template #footer>
        <el-button type="primary" @click="closeDetail"> 关 闭 </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, toRefs, onMounted, computed } from 'vue'
import { listPersonalPage, getNotice } from '@/api/system/notice'
import { Bell } from '@element-plus/icons-vue'
import router from '@/router'
import { markAsRead } from '@//api/system/SysUserNotice'

const props = defineProps({
  type: { type: String, required: true }
})

// 数据
const data = reactive({ form: {} })
const { form } = toRefs(data)

const loading = ref(false)
const noticeList = ref([])
const currentTab = ref('')
const open = ref(false)

// 公告详情打开（原有逻辑不变）
const handleUpdate = async (row) => {
  const { noticeId } = row

  // 标记为已读
  try {
    await markAsRead(noticeId)
    // 更新本地状态
    const target = noticeList.value.find((n) => n.noticeId === noticeId)
    if (target) {
      target.isRead = 1
    }
  } catch (error) {
    console.error('标记已读失败:', error)
  }

  getNotice(noticeId).then((response) => {
    form.value = response.data
    // 解码
    form.value.noticeContent = decodeURIComponent(escape(window.atob(response.data.noticeContent)))
    open.value = true
  })
}

const closeDetail = () => {
  open.value = false
}

// 路由跳转
function toRouter(url) {
  router.push({
    path: url
  })
}

const tabList = computed(() => {
  if (props.type === 'work') {
    return [
      { name: '部门宣导', code: '16' },
      { name: '标准发布', code: '6' },
      { name: '系统发版', code: '7' }
      // { name: '质量公示', code: '8' },
      // { name: '培训公告', code: '10' },
      // { name: '招聘通知', code: '11' },
      // { name: '企业文化', code: '12' }
    ]
  }
  return [
    { name: '人事通报', code: '1' },
    { name: '制度发布', code: '2' }
    // { name: 'IT信息', code: '5' },
    // { name: '绩效公示', code: '9' },
    // { name: '福利通知', code: '13' },
    // { name: '新闻快讯', code: '15' },
    // { name: '调查问卷', code: '17' },
    // { name: '其他通知', code: '18' }
  ]
})

const hasUnRead = (tabCode) => {
  return noticeList.value.some((item) => String(item.noticeType) === tabCode && item.isRead === '0')
}

const getNoticeList = async () => {
  loading.value = true
  try {
    const res = await listPersonalPage({ page: 1, size: 999 })
    noticeList.value = res.rows || []
    // 根据置顶时效进行排序（与 index.vue 规则一致）
    const now = new Date()
    noticeList.value.sort((a, b) => {
      const topEndA = a.topEnd ? new Date(a.topEnd) : null
      const topEndB = b.topEnd ? new Date(b.topEnd) : null
      const topTimeA = a.topTime ? new Date(a.topTime) : null
      const topTimeB = b.topTime ? new Date(b.topTime) : null
      const createTimeA = a.createTime ? new Date(a.createTime) : null
      const createTimeB = b.createTime ? new Date(b.createTime) : null

      // 判断置顶结束时间是否未过期
      const isNotExpiredA = topEndA && topEndA >= now
      const isNotExpiredB = topEndB && topEndB >= now

      // 第一优先级：置顶结束时间未过期的数据，按置顶开始时间距离现在越近越靠前
      if (isNotExpiredA && !isNotExpiredB) {
        return -1 // A 排在 B 前面
      }
      if (!isNotExpiredA && isNotExpiredB) {
        return 1 // B 排在 A 前面
      }

      // 第二优先级：在同一优先级内部分别排序
      if (isNotExpiredA && isNotExpiredB) {
        // 两个都未过期，按置顶开始时间距离现在越近越靠前
        const diffTopTimeA = topTimeA ? Math.abs(now.getTime() - topTimeA.getTime()) : Infinity
        const diffTopTimeB = topTimeB ? Math.abs(now.getTime() - topTimeB.getTime()) : Infinity
        return diffTopTimeA - diffTopTimeB
      }
      // 两个都已过期或为空，按发布时间距离现在越近越靠前
      const diffCreateTimeA = createTimeA
        ? Math.abs(now.getTime() - createTimeA.getTime())
        : Infinity
      const diffCreateTimeB = createTimeB
        ? Math.abs(now.getTime() - createTimeB.getTime())
        : Infinity
      return diffCreateTimeA - diffCreateTimeB
    })
  } finally {
    loading.value = false
  }
}

const currentTypeList = computed(() => {
  return noticeList.value.filter((item) => String(item.noticeType) === currentTab.value)
})

const visibleList = computed(() => {
  return currentTypeList.value.slice(0, 4)
})

const switchTab = (code) => {
  currentTab.value = code
}
const dateFormat = (val) => (val ? val.substring(0, 10) : '')

onMounted(() => {
  getNoticeList()
  currentTab.value = tabList.value[0]?.code || ''
})
</script>

<style scoped lang="scss">
/* 原有样式 100% 保留 */
.notice-card {
  background: #ffffff;
  border-radius: 20px;
  border: 1px solid #e8eef6;
  box-shadow: 0 6px 20px rgba(0, 43, 92, 0.06);
  padding: 22px;
  width: 100%;

  .tab-header {
    display: flex;
    align-items: center;
    margin-bottom: 20px;
    flex-wrap: wrap;
    gap: 6px;
  }

  .tab {
    padding: 10px 18px;
    border-radius: 10px;
    margin-right: 8px;
    cursor: pointer;
    position: relative;
    font-weight: 500;
    font-size: 14px;
    color: #556677;
    background: #f5f7fa;

    &.active {
      background: #1677ff;
      color: #fff;
    }
  }

  .new-tag {
    position: absolute;
    top: -6px;
    right: -6px;
    background: #ff4d4f;
    color: #fff;
    font-size: 11px;
    padding: 1px 5px;
    border-radius: 6px;
  }

  .more-btn {
    margin-left: auto;
    color: #1677ff;
    cursor: pointer;
    font-size: 13px;
  }

  .notice-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 0;
    border-bottom: 1px solid #f2f5f9;
    cursor: pointer;

    &:hover {
      background: #f9fbdf;
      padding-left: 6px;
    }
  }

  .notice-title {
    display: flex;
    align-items: center;
    gap: 8px;
    flex: 1;
    overflow: hidden;
  }

  .content {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    font-size: 14px;
  }

  .date {
    color: #8b9ba8;
    font-size: 13px;
  }
}
</style>
