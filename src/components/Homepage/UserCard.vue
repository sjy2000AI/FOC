<template>
  <div class="user-card-module">
    <!-- 1. 普通员工：稽核员 / 审核员 -->
    <template v-if="identity === 'jiheyuan' || identity === 'shenheyuan'">
      <div class="user-header">
        <div class="avatar-wrap">
          <div class="avatar">👤</div>
          <span class="status"></span>
        </div>
        <!-- 点击姓名/角色跳转 -->
        <div class="info-wrap" @click="goProfile" style="cursor: pointer">
          <div class="username">{{ name }}</div>
          <div class="role">{{ role }}</div>
        </div>
      </div>

      <div class="stats-list">
        <div class="stat-item">
          <span class="label">上月绩效排名</span>
          <span class="value rank">{{ rank }}</span>
        </div>
        <div class="stat-item">
          <span class="label">日均处理量</span>
          <span class="value">{{ dailyCount }}</span>
        </div>
        <div class="stat-item">
          <span class="label">审核错误率</span>
          <span class="value error">{{ errorRate }}</span>
        </div>
      </div>

      <div class="cert-section">
        <span class="cert-text">日常岗位资质：{{ certExpire }}</span>
        <el-button type="primary" size="default" class="btn">立即报名</el-button>
      </div>
    </template>

    <!-- 2. 组长共用：稽核主任 / 审核主任 / 运营管理主任 -->
    <template v-else-if="['jihezhuren', 'shenhezhuren', 'zonghezuzhuren'].includes(identity)">
      <div class="leader-card">
        <div class="user-header">
          <div class="avatar-wrap">
            <svg class="avatar-svg" width="70" height="70" viewBox="0 0 24 24" fill="none">
              <path
                d="M12 12C14.2091 12 16 10.2091 16 8C16 5.79086 14.2091 4 12 4C9.79086 4 8 5.79086 8 8C8 10.2091 9.79086 12 12 12Z"
                fill="#333"
              />
              <path
                d="M20 21V19C20 17.9391 19.5786 16.9217 18.8284 16.1716C18.0783 15.4214 17.0609 15 16 15H8C6.93913 15 5.92172 15.4214 5.17157 16.1716C4.42143 16.9217 4 17.9391 4 19V21"
                stroke="#333"
                stroke-width="2"
                stroke-linecap="round"
                stroke-linejoin="round"
              />
            </svg>
          </div>
          <!-- 点击姓名/角色跳转 -->
          <div class="info-wrap" @click="goProfile" style="cursor: pointer">
            <div class="username">{{ name }}</div>
            <div class="role">{{ role }}</div>
          </div>
        </div>

        <div class="leader-footer">
          <span class="footer-label">上年绩效评级</span>
          <span class="footer-value">{{ rank }}</span>
        </div>
      </div>
    </template>

    <!-- 3. 审核部经理（单独样式） -->
    <template v-else-if="identity === 'shenhebujinli'">
      <div class="manager-card">
        <div class="manager-avatar">
          <svg class="manager-avatar-svg" width="100" height="100" viewBox="0 0 24 24" fill="none">
            <circle cx="12" cy="8" r="7" fill="#fff" stroke="#1677ff" stroke-width="2" />
            <path
              d="M20 21c0-4.418-3.582-8-8-8s-8 3.582-8 8"
              stroke="#1677ff"
              stroke-width="2"
              stroke-linecap="round"
            />
          </svg>
        </div>

        <!-- 点击姓名/角色跳转 -->
        <div class="manager-info" @click="goProfile" style="cursor: pointer">
          <div class="manager-name">{{ name }}</div>
          <div class="manager-role">{{ role }}</div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const props = defineProps({
  name: { type: String, default: '张三' },
  role: { type: String, default: '审核部-稽核岗' },
  rank: { type: String, default: 'No.1' },
  dailyCount: { type: String, default: '90 标准单/日' },
  errorRate: { type: String, default: '0.8%' },
  certExpire: { type: String, default: '有效期至2025年3月31日' },
  identity: { type: String, default: 'jiheyuan' }
})

// 跳转个人中心
const goProfile = () => {
  router.push('/user/profile')
}
</script>

<style scoped lang="scss">
.user-card-module {
  width: 100%;
  height: 100%;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  border: 1px solid #e8eef6;
  padding: 24px;
  box-sizing: border-box;
}

/* ===================================
   1. 普通员工样式（稽核员 / 审核员）
===================================== */
.user-header {
  display: flex;
  align-items: center;
  gap: 18px;
  margin-bottom: 16px;
}
.avatar-wrap {
  position: relative;
}
.avatar {
  width: 70px;
  height: 70px;
  background: linear-gradient(135deg, #409eff, #1677ff);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 30px;
}
.status {
  position: absolute;
  bottom: 2px;
  right: 2px;
  width: 14px;
  height: 14px;
  background: #00c48c;
  border-radius: 50%;
  border: 2px solid #fff;
}
.info-wrap {
  display: flex;
  flex-direction: column;
  justify-content: center;
}
.username {
  font-size: 26px;
  font-weight: 700;
  color: #1d2129;
}
.role {
  font-size: 18px;
  color: #86909c;
}

.stats-list {
  border-top: 1px solid #f2f3f5;
  border-bottom: 1px solid #f2f3f5;
  padding: 12px 0;
  margin: 12px 0;
}
.stat-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
}
.label {
  font-size: 18px;
  color: #86909c;
}
.value {
  font-size: 20px;
  font-weight: 600;
  color: #1d2129;
}
.value.rank {
  color: #ff7d00;
}
.value.error {
  color: #f53f3f;
}

.cert-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
}
.cert-text {
  font-size: 16px;
  color: #86909c;
}
.btn {
  padding: 6px 16px;
  border-radius: 6px;
}

/* ===================================
   2. 组长共用样式（3个主任共用）
===================================== */
.leader-card {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 40px;
}
.leader-card .user-header {
  margin: 0;
  gap: 20px;
}
.avatar-svg {
  width: 70px;
  height: 70px;
}
.leader-card .username {
  font-size: 28px;
}
.leader-card .role {
  font-size: 18px;
}
.leader-footer {
  display: flex;
  align-items: center;
  gap: 30px;
}
.footer-label {
  font-size: 22px;
  color: #1d2129;
}
.footer-value {
  font-size: 24px;
  font-weight: 600;
  color: #1677ff;
}

/* ===================================
   3. 审核部经理样式（单独）
===================================== */
.manager-card {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 20px;
  text-align: center;
}
.manager-avatar {
  width: 120px;
  height: 120px;
  background: #e8f3ff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}
.manager-avatar-svg {
  width: 80px;
  height: 80px;
}
.manager-name {
  font-size: 32px;
  font-weight: 700;
  color: #1d2129;
}
.manager-role {
  font-size: 20px;
  color: #86909c;
  margin-top: 4px;
}
</style>
