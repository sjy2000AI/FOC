<template>
  <div class="team-task-manage-card">
    <el-table
      :data="rows"
      v-loading="loading"
      border
      size="small"
      class="team-task-manage-table"
      :header-cell-style="headerStyle"
    >
      <el-table-column prop="owner_name" :label="LABEL_MEMBER" min-width="120" fixed="left" />
      <el-table-column :prop="COL_STANDARD" :label="COL_STANDARD" min-width="90" align="center" />
      <el-table-column :prop="COL_TRAIN" :label="COL_TRAIN" min-width="90" align="center" />
      <el-table-column :prop="COL_QUALITY" :label="COL_QUALITY" min-width="90" align="center" />
      <el-table-column :prop="COL_SYSTEM" :label="COL_SYSTEM" min-width="90" align="center" />
      <el-table-column :prop="COL_SPECIAL" :label="COL_SPECIAL" min-width="90" align="center" />
      <el-table-column :prop="COL_APPROVAL" :label="COL_APPROVAL" min-width="90" align="center" />
      <el-table-column :prop="COL_WORK" :label="COL_WORK" min-width="90" align="center" />
      <el-table-column :prop="COL_STATUS" :label="COL_STATUS" min-width="80" align="center">
        <template #default="{ row }">
          <span :class="['status', normalizeStatusClass(row?.[COL_STATUS])]">
            {{ row?.[COL_STATUS] ?? '' }}
          </span>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
defineProps({
  rows: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false }
})

// Use unicode-escapes to avoid editor/encoding mojibake on Windows.
const LABEL_MEMBER = '\u6210\u5458'
const COL_STANDARD = '\u6807\u51c6\u7ba1\u7406'
const COL_TRAIN = '\u57f9\u8bad\u7ba1\u7406'
const COL_QUALITY = '\u8d28\u91cf\u7ba1\u7406'
const COL_SYSTEM = '\u4f53\u7cfb\u68c0\u6838'
const COL_SPECIAL = '\u4e13\u9879\u5f85\u529e'
const COL_APPROVAL = '\u4e1a\u52a1\u5ba1\u6279'
const COL_WORK = '\u4e1a\u52a1\u4f5c\u4e1a'
const COL_STATUS = '\u72b6\u6001'

const headerStyle = () => ({
  background: '#f3f4f6',
  color: '#111827',
  fontWeight: 600
})

const normalizeStatusClass = (raw) => {
  const s = String(raw ?? '').trim()
  if (!s) return ''
  if (s.includes('\u903e\u671f') || s.includes('\u8d85\u671f') || s.includes('\u5f02\u5e38'))
    return 'danger'
  if (s.includes('\u6b63\u5e38') || s.includes('\u5b8c\u6210')) return 'ok'
  if (s.includes('\u9884\u8b66') || s.includes('\u63d0\u9192')) return 'warn'
  return ''
}
</script>

<style scoped lang="scss">
.team-task-manage-card {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  padding: 12px;
}

.team-task-manage-table {
  width: 100%;
}

.status {
  font-weight: 600;
  &.danger {
    color: #f53f3f;
  }
  &.warn {
    color: #f59e0b;
  }
  &.ok {
    color: #00b42a;
  }
}
</style>
