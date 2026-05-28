<template>
  <div class="exam-config">
    <div class="mode-tabs">
      <div
        class="mode-tabs__item"
        :class="{ 'is-active': form.mode === 'MONTHLY' }"
        @click="form.mode = 'MONTHLY'"
      >
        固定每月
      </div>
      <div
        class="mode-tabs__item"
        :class="{ 'is-active': form.mode === 'CUSTOM' }"
        @click="form.mode = 'CUSTOM'"
      >
        自定义日期
      </div>
    </div>

    <div class="panel">
      <div v-if="form.mode === 'MONTHLY'" class="row">
        <div class="label">考试日</div>
        <div class="value">
          <span class="muted">每月</span>
          <el-input-number v-model="form.monthlyDay" :min="1" :max="31" controls-position="right" />
          <span class="muted">日</span>
        </div>
      </div>

      <div v-else class="row">
        <div class="label">考试日</div>
        <div class="value">
          <el-date-picker
            v-model="form.customDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择日期"
            style="width: 240px"
          />
        </div>
      </div>

      <div class="row">
        <div class="label">最近考试</div>
        <div class="value">{{ meta.lastExamDate || '-' }}</div>
      </div>

      <div class="divider" />

      <div class="row">
        <div class="label">报名截止</div>
        <div class="value">
          <span class="muted">考前</span>
          <el-input-number
            v-model="form.signupDeadlineDays"
            :min="0"
            :max="60"
            controls-position="right"
          />
          <span class="muted">天</span>
        </div>
      </div>

      <div class="row">
        <div class="label">遇节假日顺延</div>
        <div class="value">
          <el-switch v-model="form.holidayDelay" />
        </div>
      </div>

      <div class="footer">
        <el-button @click="resetToLoaded">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存配置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { getExamDateConfig, saveExamDateConfig } from '@/api/train/examDateConfig'
import VXETable from 'vxe-table'

const saving = ref(false)
const loaded = ref(null)

const form = reactive({
  mode: 'MONTHLY', // MONTHLY | CUSTOM
  monthlyDay: 15,
  customDate: '',
  signupDeadlineDays: 5,
  holidayDelay: true
})

const meta = reactive({
  lastExamDate: ''
})

function toSingleDate(d) {
  if (typeof d === 'string') return d
  if (Array.isArray(d) && d.length) return String(d[0] || '')
  return ''
}

function applyLoaded(data) {
  const d = data || {}
  form.mode = d.mode || 'MONTHLY'
  form.monthlyDay = Number(d.monthlyDay || 15)
  form.customDate = toSingleDate(d.customDate || d.customDates)
  form.signupDeadlineDays = Number(d.signupDeadlineDays ?? 5)
  form.holidayDelay = Boolean(d.holidayDelay ?? true)
  meta.lastExamDate = d.lastExamDate || ''
}

function resetToLoaded() {
  applyLoaded(loaded.value)
}

async function fetchConfig() {
  const res = await getExamDateConfig()
  loaded.value = res?.data || {}
  applyLoaded(loaded.value)
}

async function save() {
  saving.value = true
  try {
    const payload = {
      mode: form.mode,
      monthlyDay: form.monthlyDay,
      customDate: form.customDate,
      signupDeadlineDays: form.signupDeadlineDays,
      holidayDelay: form.holidayDelay
    }
    await saveExamDateConfig(payload)
    VXETable.modal.message({ content: '保存成功', status: 'success' })
    await fetchConfig()
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  fetchConfig()
})
</script>

<style scoped lang="scss">
.exam-config {
  padding: 6px 6px 0;
}

.mode-tabs {
  display: inline-flex;
  gap: 10px;
  margin-bottom: 14px;
}

.mode-tabs__item {
  padding: 6px 14px;
  border: 1px solid #dcdfe6;
  border-radius: 18px;
  cursor: pointer;
  background: #fff;
  color: #606266;
}

.mode-tabs__item.is-active {
  border-color: #409eff;
  color: #409eff;
  font-weight: 600;
}

.panel {
  background: #f9fbff;
  border: 1px solid #e5eaf3;
  border-radius: 12px;
  padding: 18px 18px 12px;
}

.row {
  display: flex;
  align-items: center;
  padding: 10px 0;
}

.label {
  width: 110px;
  color: #606266;
}

.value {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 10px;
}

.divider {
  height: 1px;
  background: #eef2f8;
  margin: 10px 0;
}

.muted {
  color: #909399;
}

.custom-list {
  padding: 6px 0 12px 110px;
}

.custom-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  max-width: 360px;
  padding: 6px 0;
}

.footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 8px;
}
</style>
