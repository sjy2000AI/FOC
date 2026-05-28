<template>
  <div class="group-team-card" :class="themeClass">
    <div class="card-header">
      <span class="title">{{ title }}</span>
    </div>

    <div class="card-body">
      <div class="item" v-for="(item, idx) in items" :key="idx">
        <div class="label">{{ item.label }}</div>
        <div class="value">
          <span class="value-text">{{ item.value }}</span>
        </div>
        <div v-if="item.trend" class="trend">
          <div class="trend-wrap" :class="trendWrapClass(item)">
            <span
              v-if="getArrow(item)"
              class="trend-icon"
              :class="getArrow(item) === '↑' ? 'trend-up' : 'trend-down'"
            >
              {{ getArrow(item) }}
            </span>
            <div class="trend-text" :class="{ neutral: !getArrow(item) }">
              <template v-if="item.trendMultiline">
                <div class="trend-line">{{ stripArrow(item.trend) }}</div>
                <div class="trend-line">{{ item.trendValue }}</div>
              </template>
              <template v-else>
                <span>{{ stripArrow(item.trend) }}{{ item.trendValue }}</span>
              </template>
            </div>
          </div>
        </div>
        <div v-else class="trend trend-empty"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  title: { type: String, required: true },
  items: { type: Array, required: true }
})

const themeClass = computed(() => {
  const t = String(props.title || '')
  if (t.includes('审核组')) return 'theme-audit'
  if (t.includes('稽核组')) return 'theme-inspect'
  if (t.includes('综合组')) return 'theme-general'
  return 'theme-default'
})

function getArrow(item) {
  if (item?.trendType === 'up') return '↑'
  if (item?.trendType === 'down') return '↓'
  const s = String(item?.trend ?? '')
  if (s.startsWith('↑')) return '↑'
  if (s.startsWith('↓')) return '↓'
  return ''
}

function stripArrow(s) {
  const str = String(s ?? '')
  return str.startsWith('↑') || str.startsWith('↓') ? str.slice(1) : str
}

function trendWrapClass(item) {
  const a = getArrow(item)
  if (a === '↑') return 'is-up'
  if (a === '↓') return 'is-down'
  return 'is-neutral'
}
</script>

<style scoped lang="scss">
/* 大厂高端卡片风格 */
.group-team-card {
  background: #ffffff;
  border-radius: 20px;
  border: none;
  box-shadow: 0 8px 24px rgba(149, 157, 165, 0.08);
  padding: 28px 32px;
  border-top: 5px solid;
  transition: all 0.3s cubic-bezier(0.22, 1, 0.36, 1);
  overflow: hidden;
  position: relative;

  &:hover {
    transform: translateY(-6px);
    box-shadow: 0 12px 32px rgba(0, 0, 0, 0.08);
  }
}

/* 主题色（大厂高级色系） */
.theme-audit {
  border-top-color: #00b42a;
}
.theme-inspect {
  border-top-color: #165dff;
}
.theme-general {
  border-top-color: #7b61ff;
}
.theme-default {
  border-top-color: #d0d3d9;
}

/* 头部 */
.card-header {
  margin-bottom: 24px;
}
.title {
  font-size: 19px;
  font-weight: 600;
  color: #1d2129;
  letter-spacing: 0.4px;
}

/* 内容区 */
.card-body {
  display: flex;
  flex-direction: column;
  gap: 20px;
  min-height: 140px;
}

/* 行布局 */
.item {
  display: grid;
  grid-template-columns: 90px 1fr 140px;
  column-gap: 16px;
  align-items: center;
  font-size: 15px;
}

/* 标签 */
.label {
  color: #4e5969;
  font-weight: 500;
  white-space: nowrap;
}

/* 数值 */
.value {
  min-width: 0;
}
.value-text {
  color: #1d2129;
  font-weight: 600;
  font-size: 20px;
  line-height: 1.2;
}

/* 趋势 */
.trend {
  justify-self: end;
}
.trend-wrap {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 10px;
  border-radius: 8px;
  background: rgba(245, 247, 250, 0.6);
}

.is-up {
  background: rgba(0, 196, 140, 0.08);
}
.is-down {
  background: rgba(243, 62, 61, 0.08);
}

.trend-icon {
  font-size: 14px;
  font-weight: 700;
}
.trend-up {
  color: #00a86b;
}
.trend-down {
  color: #f23130;
}

.trend-text {
  font-weight: 500;
  font-size: 14px;
  color: #1d2129;
  white-space: nowrap;
}
.trend-text.neutral {
  color: #86909c;
}
.trend-line {
  line-height: 1.2;
  text-align: right;
}
.trend-empty {
  visibility: hidden;
}
</style>
