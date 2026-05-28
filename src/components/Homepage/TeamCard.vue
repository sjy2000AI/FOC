<template>
  <div class="team-card-module">
    <!-- 卡片标题 + 子标题 -->
    <div class="card-header">
      <div class="title-wrap">
        <span class="main-label">{{ label }}</span>
        <span class="sub-label" v-if="subLabel">{{ subLabel }}</span>
      </div>
    </div>

    <!-- 核心数值 -->
    <div class="card-body">
      <div class="core-value" v-if="valueSegmentsToShow.length">
        <span
          v-for="(seg, idx) in valueSegmentsToShow"
          :key="idx"
          class="value-seg"
          :class="seg.className || ''"
          :style="{ color: seg.color || '' }"
          >{{ seg.text }}</span
        >
      </div>
      <div class="core-value" v-else>{{ value }}</div>
    </div>

    <!-- 底部：趋势/额外信息 -->
    <div class="card-footer">
      <template v-if="footerSegmentsToShow.length">
        <div class="footer-rich">
          <span
            v-for="(seg, idx) in footerSegmentsToShow"
            :key="idx"
            class="footer-seg"
            :class="seg.className || ''"
            :style="{ color: seg.color || '' }"
            >{{ seg.text }}</span
          >
        </div>
      </template>
      <template v-else-if="trend && trendType">
        <div class="trend-wrap">
          <span class="trend-icon" :class="trendType === 'up' ? 'trend-up' : 'trend-down'">
            {{ trendType === 'up' ? '↑' : '↓' }}
          </span>
          <span class="trend-text">{{ trend }}{{ trendValue }}</span>
        </div>
      </template>
      <template v-else-if="extra">
        <div class="extra-text">{{ extra }}</div>
      </template>
      <template v-else>
        <div class="empty-placeholder"></div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  label: { type: String, required: true },
  subLabel: { type: String, default: '' },
  value: { type: String, required: true },
  trend: { type: String, default: '' },
  trendValue: { type: String, default: '' },
  trendType: { type: String, default: '', validator: (val) => ['up', 'down', ''].includes(val) },
  extra: { type: String, default: '' },
  valueSegments: { type: Array, default: () => [] },
  footerSegments: { type: Array, default: () => [] }
})

const valueSegmentsToShow = computed(() =>
  Array.isArray(props.valueSegments) ? props.valueSegments : []
)
const footerSegmentsToShow = computed(() =>
  Array.isArray(props.footerSegments) ? props.footerSegments : []
)
</script>

<style scoped lang="scss">
/* 卡片整体样式：和你的UserCard、NoticeCard统一风格 */
.team-card-module {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  border: 1px solid #e8eef6;
  width: 100%;
  height: 100%;
  box-sizing: border-box;
  padding: 16px 18px;
  min-height: 150px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  transition: all 0.25s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);
  }
}

/* 卡片头部：标题 + 子标题 */
.card-header {
  .title-wrap {
    display: flex;
    align-items: baseline;
    gap: 4px;
  }
}
.main-label {
  font-size: 16px;
  font-weight: 600;
  color: #86909c;
  line-height: 1.2;
}
.sub-label {
  font-size: 14px;
  color: #7f7f7f;
  line-height: 1.2;
}

/* 卡片主体：核心数值 */
.card-body {
  display: flex;
  align-items: center;
  justify-content: flex-start;
  padding: 10px 0 14px;
}
.core-value {
  font-size: 26px;
  font-weight: 600;
  color: #000;
  line-height: 1.25;

  .value-seg {
    display: inline;
    white-space: pre-wrap;
    word-break: break-word;
  }

  .value-seg + .value-seg {
    margin-left: 4px;
  }

  .value-minor {
    font-size: 18px;
    font-weight: 500;
  }
}

/* 卡片底部：趋势/额外信息 */
.card-footer {
  display: flex;
  align-items: center;
  justify-content: flex-start;
  padding-top: 10px;
}

.footer-rich {
  font-size: 17px;
  font-weight: 500;
  line-height: 1.35;
}

.footer-seg {
  white-space: pre-wrap;
}

.footer-seg + .footer-seg {
  margin-left: 4px;
}

.trend-wrap {
  display: flex;
  align-items: center;
  gap: 6px;
}
.trend-icon {
  font-size: 17px;
  font-weight: 600;
}
.trend-up {
  color: #00c48c;
}
.trend-down {
  color: #f53f3f;
}
.trend-text {
  font-size: 17px;
  color: #000;
  font-weight: 500;
}

.extra-text {
  font-size: 17px;
  color: #000;
  font-weight: 500;
}

.empty-placeholder {
  height: 20px;
}
</style>
