<template>
  <div class="task-card" @click="handleClick">
    <!-- 普通模式：名称 + 数字 -->
    <div v-if="mode === 'normal'" class="normal-card">
      <div class="count red">
        <span class="number">{{ count }}</span>
      </div>
      <div class="label">{{ label }}</div>
    </div>

    <!-- 特殊模式：我的建议 → 总数(同意, 驳回) -->
    <div v-else-if="mode === 'suggest'" class="special-card">
      <div class="count black">
        <span class="number">{{ count }}</span>
        <span class="extra">(同意{{ pass }}, 驳回{{ reject }})</span>
      </div>
      <div class="label">{{ label === '' ? '' : label }}</div>
    </div>

    <!-- 特殊模式：任务 → 总数(加急, 超期) -->
    <div v-else-if="mode === 'special'" class="special-card">
      <div class="count black">
        <span class="number">{{ count }}</span>
        <span class="extra">(加急{{ urgent }}, 超期{{ overdue }})</span>
      </div>
      <div class="label">{{ label }}</div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const props = defineProps({
  label: {
    type: String,
    required: true
  },
  count: {
    type: Number,
    required: true
  },
  urgent: {
    type: Number,
    default: 0
  },
  overdue: {
    type: Number,
    default: 0
  },
  // 我的建议专用：同意数量
  pass: {
    type: Number,
    default: 0
  },
  // 我的建议专用：驳回数量
  reject: {
    type: Number,
    default: 0
  },
  mode: {
    type: String,
    default: ''
  }
})

const mode = computed(() => {
  if (props.mode) return props.mode
  // label 为空 → 我的建议模式
  if (props.label === '') return 'suggest'
  // 有加急/超期 → 任务特殊模式
  if (props.urgent || props.overdue) return 'special'
  return 'normal'
})

const emit = defineEmits(['click'])

const routeMap = {
  '瑕疵待办': '/work/mywork/myTodo/auditFlawpending',
  '作业待办': '/work/mywork/myTodo/epmpending',
  '流程异常待办': '/work/mywork/myTodo/processPending',
  '培训中心待办': '/work/mywork/myTodo/trainPending',
  '质量抽检待办': '/work/mywork/myTodo/qualitySamplingPending',
  '': '/work/mywork/myTodo/ApplyNomIndex',
  '上线企业申诉待办': '/work/mywork/myTodo/FocCompany',
  '瑕疵审批待办': '/work/mywork/myTodo/leaderflawpending',
  '专项待办': '/work/mywork/myTodo/noepmpending/worklist',
  '检核待办': 'https://bpa.wilmar.cn/#/webRoot/webPlatform/webNonePage'
}

function handleClick() {
  const targetPath = routeMap[props.label]
  if (targetPath) {
    if (targetPath.startsWith('http')) {
      window.open(targetPath, '_blank')
    } else {
      router.push({ path: targetPath })
    }
  }
  emit('click')
}
</script>

<style scoped lang="scss">
.task-card {
  width: 300px;
  height: 130px;
  background: #ffffff;
  border-radius: 20px;
  border: 1px solid #e8eef6;
  box-shadow: 0 6px 20px rgba(0, 43, 92, 0.06);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  text-align: center;
  padding: 20px;

  &:hover {
    box-shadow: 0 12px 28px rgba(22, 119, 255, 0.12);
    transform: translateY(-4px);
    border-color: #adc9ff;
  }

  .count {
    display: flex;
    align-items: baseline;
    justify-content: center;
    gap: 6px;
    margin-bottom: 8px;
    font-size: 30px;

    &.red .number {
      color: #f43f5e;
    }
    &.black .number {
      color: #1f2937;
    }

    .number {
      font-size: 28px;
      font-weight: 700;
      line-height: 1.1;
    }

    .extra {
      font-size: 16px;
      font-weight: 500;
      color: #6b7280;
      white-space: nowrap;
    }
  }

  .label {
    font-size: 19px;
    color: #374151;
    font-weight: 600;
    line-height: 1.4;
  }
}
</style>