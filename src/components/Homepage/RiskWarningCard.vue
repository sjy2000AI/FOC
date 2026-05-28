<template>
  <div class="warning-card">
    <div class="warning-header">
      <span class="title">{{ title }}</span>
      <span v-if="showMore" class="more-btn" @click="handleMoreClick">查看全部</span>
    </div>
    <div class="warning-list">
      <div class="warning-item" v-for="(item, index) in visibleList" :key="index">
        <span class="name">{{ index + 1 }}. {{ item.name }}</span>
        <span
          class="count"
          :class="{ clickable: enableCountClick }"
          @click="handleCountClick(item, index)"
          >{{ item.count }}单</span
        >
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'

const props = defineProps({
  title: {
    type: String,
    default: '今日预警' // 默认标题
  },
  list: {
    type: Array,
    default: () => []
  },
  showMore: {
    type: Boolean,
    default: true
  },
  moreRoute: {
    type: String,
    default: '/work/quality/QualityCycleRegistration'
  },
  enableCountClick: {
    type: Boolean,
    default: false
  }
})
const emit = defineEmits(['count-click'])
const router = useRouter()

const handleMoreClick = () => {
  if (!props.moreRoute) return
  router.push(props.moreRoute)
}

const handleCountClick = (item, index) => {
  if (!props.enableCountClick) return
  // 预留：后续按 item 跳转对应功能页
  emit('count-click', { item, index, title: props.title })
}

// 首页只展示前3条
const visibleList = computed(() => props.list.slice(0, 3))
</script>

<style scoped lang="scss">
/* 现代化企业级卡片样式 */
.warning-card {
  background: #ffffff;
  border-radius: 20px;
  border: 1px solid #e8eef6;
  box-shadow: 0 6px 20px rgba(0, 43, 92, 0.06);
  padding: 24px;
  transition: all 0.3s ease;
  width: 100%;

  &:hover {
    box-shadow: 0 12px 28px rgba(0, 43, 92, 0.09);
  }

  .warning-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    .title {
      font-weight: 600;
      font-size: 16px;
      color: #1f2937;
    }

    .more-btn {
      color: #1677ff;
      cursor: pointer;
      font-size: 14px;
      font-weight: 500;
      padding: 5px 12px;
      border-radius: 8px;
      transition: all 0.2s;

      &:hover {
        background: #e8f3ff;
        color: #0d5fcc;
      }
    }
  }

  .warning-list {
    display: flex;
    flex-direction: column;
    gap: 4px;

    .warning-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 12px 16px;
      border-radius: 10px;
      font-size: 14px;
      transition: all 0.2s ease;

      &:hover {
        background: #f9fafb;
      }

      .name {
        color: #374151;
        font-weight: 500;
      }

      .count {
        color: #f43f5e;
        font-weight: 600;

        &.clickable {
          cursor: pointer;
          text-decoration: underline;
          text-underline-offset: 2px;
        }
      }
    }
  }
}
</style>
