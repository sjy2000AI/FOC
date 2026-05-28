<template>
  <div class="auditor-home-page">
    <div class="row-top">
      <div class="left-top">
        <section class="section">
          <div class="section-header">
            <h2 class="section-title">任务管理</h2>
            <el-button type="text" class="manage-btn" @click="openTaskDialog"> 管理 </el-button>
          </div>

          <div
            class="task-grid"
            :class="
              ['jihezhuren', 'shenhezhuren', 'zonghezuzhuren'].includes(identity)
                ? 'grid-3'
                : 'grid-3'
            "
          >
            <TaskCard
              v-for="(item, idx) in userTaskList"
              :key="idx"
              :label="item.name"
              :count="item.count || 0"
              :urgent="item.urgent || 0"
              :overdue="item.overdue || 0"
            />
          </div>
        </section>

        <section class="section">
          <h2 class="section-title">我的建议</h2>
          <div class="task-grid">
            <TaskCard
              label=""
              :count="homeData[''] || 0"
              :pass-count="homeData['通过（\'\'）'] || 0"
              :reject-count="homeData['未通过（\'\'）'] || 0"
            />
          </div>
        </section>
      </div>

      <div
        class="right-col"
        :class="{
          'leader-card-wrap': ['jihezhuren', 'shenhezhuren', 'zonghezuzhuren'].includes(identity),
          'manager-card-wrap': identity === 'shenhebujinli'
        }"
      >
        <UserCard
          :name="user.nickName"
          :role="user.myDept + '-' + user.myPost"
          :rank="
            ['jihezhuren', 'shenhezhuren', 'zonghezuzhuren'].includes(identity) ? '优秀' : 'No.1'
          "
          :daily-count="['jiheyuan', 'shenheyuan'].includes(identity) ? '90 标准单/日' : ''"
          :error-rate="['jiheyuan', 'shenheyuan'].includes(identity) ? '0.8%' : ''"
          cert-expire="有效期至2025年3月31日"
          :identity="identity"
        />
      </div>
    </div>

    <!-- 团队表现（含组级卡片，经理也能看到） -->
    <section class="section" v-if="isLeaderOrManager">
      <h2 class="section-title">团队表现</h2>
      <div class="team-grid">
        <TeamCard
          v-for="(card, idx) in dynamicTeamCards"
          :key="`${card.label}-${card.subLabel}-${idx}`"
          :label="card.label"
          :sub-label="card.subLabel"
          :value="card.value || ''"
          :value-segments="card.valueSegments || []"
          :footer-segments="card.footerSegments || []"
        />
      </div>
      <div v-if="dynamicGroupCards.length" class="group-grid group-grid-below">
        <GroupTeamCard
          v-for="(card, idx) in dynamicGroupCards"
          :key="`${card.title}-${idx}`"
          :title="card.title"
          :items="card.items"
        />
      </div>

      <!-- 团队任务管理（表格） -->
      <div class="team-task-manage-wrap" v-if="showTeamTaskManageModule">
        <h2 class="section-title section-title-sub">团队任务管理</h2>
        <TeamTaskManageTable :rows="teamTaskManageRows" :loading="teamTaskManageLoading" />
      </div>
    </section>

    <!-- 今日预警（经理也能看到双卡片） -->
    <div class="row-warning" :class="isLeaderOrManager ? 'full-width' : ''">
      <section class="section">
        <h2 class="section-title">今日预警</h2>
        <div v-if="isLeaderOrManager" class="warning-grid">
          <RiskWarningCard title="今日高风险项" :list="highRiskList" />
          <RiskWarningCard
            title="团队任务预警"
            :list="teamTaskList"
            :show-more="false"
            :enable-count-click="true"
            @count-click="handleTeamTaskCountClick"
          />
        </div>
        <RiskWarningCard :list="riskList" v-else />
      </section>
    </div>

    <div class="row-middle">
      <section class="section left-middle">
        <h2 class="section-title">工作公告</h2>
        <NoticeCard type="work" />
      </section>
      <div class="right-middle link-card">
        <LinkSystem />
      </div>
    </div>

    <div class="row-bottom">
      <section class="section left-bottom">
        <h2 class="section-title">公司通知</h2>
        <NoticeCard type="company" />
      </section>
      <div class="right-bottom news-card">
        <h3 class="link-title">最新动态</h3>
        <NewsScroll />
      </div>
    </div>

    <el-dialog v-model="taskDialogVisible" width="900px" draggable class="task-manage-dialog">
      <template #title>
        <span class="dialog-title">任务管理配置</span>
      </template>

      <div class="dialog-body">
        <div class="panel left">
          <div class="panel-header">可选模块</div>
          <div class="panel-content">
            <el-checkbox-group v-model="leftChecked">
              <el-checkbox
                v-for="item in leftList"
                :key="item.code"
                :label="item.code"
                class="checkbox-item"
              >
                {{ item.name }}
              </el-checkbox>
            </el-checkbox-group>
          </div>
          <div class="panel-footer">
            <el-button type="primary" plain size="small" @click="addSelected">
              添加选中 →
            </el-button>
          </div>
        </div>

        <div class="panel right">
          <div class="panel-header">已选模块（可拖拽排序）</div>
          <div class="panel-content">
            <draggable v-model="rightList" :animation="150" item-key="code" :delay="0">
              <template #item="{ element, index }">
                <div class="right-item">
                  <span class="drag">☰</span>
                  <span>{{ element.name }}</span>
                  <el-icon class="del" @click="delItem(index)"><Delete /></el-icon>
                </div>
              </template>
            </draggable>
          </div>
          <div class="panel-footer">
            <el-button type="success" size="small" @click="saveConfig"> 保存配置 </el-button>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, watch, computed } from 'vue'
import draggable from 'vuedraggable'
import { ElMessage } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import { useRouter } from 'vue-router'

import { getUserProfile } from '@//api/system/user'
import {
  getUserHomeData,
  getUserTaskList,
  getTeamPerList,
  getTeamTaskWarnRisk,
  getTeamTaskManageConfig,
  getTeamTaskManageData
} from '@//api/work/firstpageConfig'
import { getUserLayout, saveUserLayout } from '@//api/work/firstpageLayout'
import { listFlawpending } from '@/api/work/flawpending'

import TaskCard from '@/components/Homepage/TaskManage.vue'
import RiskWarningCard from '@/components/Homepage/RiskWarningCard.vue'
import NoticeCard from '@/components/Homepage/NoticeCard.vue'
import NewsScroll from '@/components/Homepage/NewsScroll.vue'
import UserCard from '@/components/Homepage/UserCard.vue'
import LinkSystem from '@/components/Homepage/LinkSystem.vue'
import TeamCard from '@/components/Homepage/TeamCard.vue'
import GroupTeamCard from '@/components/Homepage/GroupTeamCard.vue' // 组级卡片组件
import TeamTaskManageTable from '@/components/Homepage/TeamTaskManageTable.vue'

const router = useRouter()

const identity = ref('')
const user = ref({})
const taskDialogVisible = ref(false)
const userTaskList = ref([])
const leftChecked = ref([])
const rightList = ref([])
const leftList = ref([])

// 首页接口返回的数据（全部数字存在这里）
const homeData = ref({})
const teamPerNameList = ref([]) // 4张 TeamCard 用
const groupPerNameList = ref([]) // 组级卡片用

// 新增：判断是否为组长或经理
const isLeaderOrManager = computed(() => {
  return ['jihezhuren', 'shenhezhuren', 'zonghezuzhuren', 'shenhebujinli'].includes(identity.value)
})

const defaultTeamPerNameList = [
  '团队质量-上一工作日',
  '团队效率-上一工作日',
  '团队建议-本月',
  '学习成长-本月'
]

const riskList = ref([
  { name: '预付账款', count: 12 },
  { name: '集团内赠品-销量相关/报销金额小于发票金额', count: 5 },
  { name: '单据类型/校验点', count: 1 },
  { name: '费用超标', count: 3 },
  { name: '未及时归档', count: 8 }
])
const highRiskList = ref([
  // 动态从瑕疵代办接口拉取（今日 + 高风险）
])
const teamTaskList = ref([
  // 动态从存储过程 getFirstpage_Task_Dept_Warn_risk 拉取
])

const FIRSTPAGE_USER_CTX_KEY = 'firstpage_user_ctx'

const teamTaskManageConfig = ref([])
const teamTaskManageRows = ref([])
const teamTaskManageLoading = ref(false)

const showTeamTaskManageModule = computed(() => {
  const list = Array.isArray(teamTaskManageConfig.value) ? teamTaskManageConfig.value : []
  return list.some((r) => {
    const dim = String(
      r?.current_dimension ??
        r?.currentDimension ??
        r?.currentDimensionName ??
        r?.currentDimension ??
        ''
    ).trim()
    return dim.includes('团队任务管理')
  })
})

// 获取用户信息
function getUserInfo() {
  getUserProfile().then((response) => {
    user.value = response.data
    const post = response.data.myPost
    if (post === '稽核员') identity.value = 'jiheyuan'
    else if (post === '审核员') identity.value = 'shenheyuan'
    else if (post === '稽核主任') identity.value = 'jihezhuren'
    else if (post === '审核主任') identity.value = 'shenhezhuren'
    else if (post === '运营管理主任（审核）') identity.value = 'zonghezuzhuren'
    else if (post === '审核部经理') identity.value = 'shenhebujinli'
    else identity.value = 'jiheyuan'

    // 先拿数字 → 再渲染布局
    loadUserHomeData()
  })
}

// 获取首页数字（核心）
async function loadUserHomeData() {
  try {
    // 存储（部门,组别,岗位,用户代码,用户名称）给首页其它卡片复用
    try {
      const ctx = {
        myDept: user.value.myDept,
        myTeam: user.value.myTeam,
        myPost: user.value.myPost,
        userCode: user.value.userCode,
        userName: user.value.userName
      }
      localStorage.setItem(FIRSTPAGE_USER_CTX_KEY, JSON.stringify(ctx))
    } catch (e) {
      // ignore storage failures
    }

    const res = await getUserHomeData({
      myDept: user.value.myDept,
      myTeam: user.value.myTeam,
      myPost: user.value.myPost,
      userCode: user.value.userCode,
      userName: user.value.userName
    })
    homeData.value = res.data || {}
    console.log('首页所有数字:', homeData.value)

    // 数字拿到后，再加载布局并自动赋值
    await loadUserLayout()
    await loadTeamPerConfig()
    await loadTodayHighRiskList()
    await loadTeamTaskWarnRiskList()
    await loadTeamTaskManageConfig()
    await loadTeamTaskManageRows()
  } catch (err) {
    console.error('获取首页数据失败', err)
  }
}

async function loadTeamTaskManageConfig() {
  if (!isLeaderOrManager.value) {
    teamTaskManageConfig.value = []
    return
  }
  try {
    const res = await getTeamTaskManageConfig(user.value.myPost)
    teamTaskManageConfig.value = Array.isArray(res?.rows) ? res.rows : []
  } catch (e) {
    console.error('获取团队任务管理配置失败', e)
    teamTaskManageConfig.value = []
  }
}

async function loadTeamTaskManageRows() {
  if (!isLeaderOrManager.value) {
    teamTaskManageRows.value = []
    return
  }
  if (!showTeamTaskManageModule.value) {
    teamTaskManageRows.value = []
    return
  }

  let ctx = null
  try {
    ctx = JSON.parse(localStorage.getItem(FIRSTPAGE_USER_CTX_KEY) || 'null')
  } catch (e) {
    ctx = null
  }
  const payload = {
    myDept: ctx?.myDept ?? user.value.myDept,
    myTeam: ctx?.myTeam ?? user.value.myTeam,
    myPost: ctx?.myPost ?? user.value.myPost,
    userCode: ctx?.userCode ?? user.value.userCode,
    userName: ctx?.userName ?? user.value.userName
  }

  teamTaskManageLoading.value = true
  try {
    const res = await getTeamTaskManageData(payload)
    const rows = Array.isArray(res?.data) ? res.data : []
    // 兼容 owner_name 字段：存储过程是 owner_name，但也可能返回 index_name 等
    teamTaskManageRows.value = rows.map((r) => ({
      ...r,
      owner_name: r?.owner_name ?? r?.OWNER_NAME ?? r?.成员 ?? r?.index_name ?? ''
    }))
  } catch (e) {
    console.error('获取团队任务管理数据失败', e)
    teamTaskManageRows.value = []
  } finally {
    teamTaskManageLoading.value = false
  }
}

async function loadTeamTaskWarnRiskList() {
  // “团队任务预警”只在组长/经理出现
  if (!isLeaderOrManager.value) {
    teamTaskList.value = []
    return
  }

  // 优先使用缓存；没有就回落到当前 user
  let ctx = null
  try {
    ctx = JSON.parse(localStorage.getItem(FIRSTPAGE_USER_CTX_KEY) || 'null')
  } catch (e) {
    ctx = null
  }
  const payload = {
    myDept: ctx?.myDept ?? user.value.myDept,
    myTeam: ctx?.myTeam ?? user.value.myTeam,
    myPost: ctx?.myPost ?? user.value.myPost,
    userCode: ctx?.userCode ?? user.value.userCode,
    userName: ctx?.userName ?? user.value.userName
  }

  try {
    const res = await getTeamTaskWarnRisk(payload)
    const list = Array.isArray(res?.data) ? res.data : []
    teamTaskList.value = list
      .map((r) => ({
        name: String(r?.name ?? '').trim(),
        count: Number(r?.count ?? 0) || 0
      }))
      .filter((x) => x.name)
  } catch (e) {
    console.error('获取团队任务预警失败', e)
    teamTaskList.value = []
  }
}

async function loadTeamPerConfig() {
  try {
    const res = await getTeamPerList(user.value.myPost)
    console.log('teamPerList', res)
    const rows = res?.rows || res?.data || []
    // 只认 work_firstpage_config：current_dimension 精准展示名 + current_visible=1 + current_post 匹配当前岗位
    const filteredRows = rows.filter((r) => {
      const visible = String(
        r?.current_visible ?? r?.currentVisible ?? r?.currentVisibleFlag ?? '1'
      ).trim()
      if (visible && visible !== '1') return false
      const post = String(r?.current_post ?? r?.currentPost ?? '').trim()
      if (!post) return true
      const myPost = String(user.value.myPost ?? '').trim()
      if (!myPost) return true
      return post === myPost || post.includes(myPost)
    })
    const names = filteredRows
      .map(
        (item) =>
          item?.current_dimension ||
          item?.currentDimension ||
          item?.name ||
          item?.dimensionName ||
          ''
      )
      .filter(Boolean)
    // TeamCard：仍然只展示前4个（保持原体验）
    teamPerNameList.value = names.length ? names.slice(0, 4) : defaultTeamPerNameList.slice(0, 4)
    // GroupTeamCard：从配置中额外筛出组级维度名（后端会下发“审核组-本月/稽核组-本月/综合组-本月”）
    const groupNames = names.filter((n) => String(n).includes('组-本月'))
    groupPerNameList.value = groupNames
  } catch (e) {
    teamPerNameList.value = defaultTeamPerNameList.slice(0, 4)
    groupPerNameList.value = []
  }
}

function buildTodayDateTimeRange() {
  const begin = dayjs().startOf('day').format('YYYY-MM-DD HH:mm:ss')
  const end = dayjs().endOf('day').format('YYYY-MM-DD HH:mm:ss')
  return { begin, end }
}

async function loadTodayHighRiskList() {
  // 只有“今日高风险项”卡片展示时才需要拉取
  if (!isLeaderOrManager.value) {
    highRiskList.value = []
    return
  }

  try {
    const { begin, end } = buildTodayDateTimeRange()
    const query = {
      pageNum: 1,
      pageSize: 9999,
      isDeleted: 0,
      documentRisk: '高',
      // 项目内已有页面在用这套字段（departmentImprove.vue）
      startDate: begin,
      endDate: end,
      // 兼容不同后端参数命名（部分页面使用 EndTime 结尾）
      approveTimeBeginTime: begin,
      approveTimeEndTime: end
    }

    const res = await listFlawpending(query)
    const rows = Array.isArray(res?.rows) ? res.rows : []

    // 兜底过滤：只保留今日且高风险的数据
    const beginTs = dayjs(begin).valueOf()
    const endTs = dayjs(end).valueOf()
    const filtered = rows.filter((r) => {
      const riskOk = String(r?.documentRisk ?? '').trim() === '高'
      const t = r?.approveTime ? dayjs(r.approveTime) : null
      const timeOk = t && t.isValid() && t.valueOf() >= beginTs && t.valueOf() <= endTs
      return riskOk && timeOk
    })

    // 按“费用(投入)小类 costClass”聚合显示（卡片需要 name/count）
    const counter = new Map()
    for (const r of filtered) {
      const key =
        String(r?.costClass ?? r?.documentType ?? r?.processType ?? r?.loopName ?? '其他').trim() ||
        '其他'
      counter.set(key, (counter.get(key) || 0) + 1)
    }

    highRiskList.value = Array.from(counter.entries())
      .map(([name, count]) => ({ name, count }))
      .sort((a, b) => (b.count || 0) - (a.count || 0))
  } catch (e) {
    console.error('获取今日高风险项失败', e)
    highRiskList.value = []
  }
}

const getMetricValue = (keys, defaultValue = 0) => {
  const keyList = Array.isArray(keys) ? keys : [keys]
  for (const key of keyList) {
    const value = homeData.value?.[key]
    if (value !== undefined && value !== null && value !== '') return value
  }
  return defaultValue
}

const resolveTrend = (trendRaw) => {
  const raw = String(trendRaw ?? '').trim()
  if (raw.includes('↑') || ['up', 'increase', '1', 'true', '上升'].includes(raw.toLowerCase())) {
    return { arrow: '↑', color: '#00b42a' }
  }
  if (
    raw.includes('↓') ||
    ['down', 'decrease', '-1', 'false', '下降'].includes(raw.toLowerCase())
  ) {
    return { arrow: '↓', color: '#f53f3f' }
  }
  return { arrow: '', color: '#6b7280' }
}

const buildTrendDisplay = (trendRaw, label) => {
  const t = resolveTrend(trendRaw)
  const trendType = t.arrow === '↑' ? 'up' : t.arrow === '↓' ? 'down' : ''
  // 右侧展示：↑月环比 / ↓月环比 / 月环比
  const trendLabel = `${t.arrow || ''}${label}`
  return { trendLabel, trendType }
}

const formatPercent = (value) => {
  const raw = String(value ?? '').trim()
  if (!raw) return '0%'
  return raw.includes('%') ? raw : `${raw}%`
}

const formatMaybePercentOrNumber = (value) => {
  const raw = String(value ?? '').trim()
  if (!raw) return '0'
  return raw
}

const normalizeTeamPerName = (name) => {
  const normalized = String(name || '').replace(/\s+/g, '')
  if (normalized === '团队质量-上一个工作日') return '团队质量-上一工作日'
  if (normalized === '团队效率-上一个工作日') return '团队效率-上一工作日'
  return normalized
}

const buildGroupCardByName = (name) => {
  const n = String(name || '').trim()
  if (!n) return null

  // 审核组-本月
  if (n === '审核组-本月') {
    const rate = getMetricValue('审核组-错误率')
    const momP = getMetricValue('审核组-错误率-月环比变化率')
    const momT = getMetricValue('审核组-错误率-月环比变化趋势')
    const momTrend = buildTrendDisplay(momT, '月环比')

    const ap = getMetricValue('审核组-处理量')
    const apMomP = getMetricValue('审核组-处理量-月环比变化率')
    const apMomT = getMetricValue('审核组-处理量-月环比变化趋势')
    const apTrend = buildTrendDisplay(apMomT, '月环比')

    const sg = getMetricValue('审核组-改善建议')

    return {
      title: '审核组-本月',
      items: [
        {
          label: '错误率',
          value: formatPercent(rate),
          trend: momTrend.trendLabel,
          trendValue: formatPercent(momP),
          trendType: momTrend.trendType
        },
        {
          label: '处理量',
          value: `${formatMaybePercentOrNumber(ap)}标准单/日`,
          trend: apTrend.trendLabel,
          trendValue: formatPercent(apMomP),
          trendType: apTrend.trendType
        },
        { label: '改善建议', value: `新增${formatMaybePercentOrNumber(sg)}个` }
      ]
    }
  }

  // 稽核组-本月
  if (n === '稽核组-本月') {
    const rate = getMetricValue('稽核组-错误率')
    const momP = getMetricValue('稽核组-错误率-月环比变化率')
    const momT = getMetricValue('稽核组-错误率-月环比变化趋势')
    const momTrend = buildTrendDisplay(momT, '月环比')

    const ap = getMetricValue('稽核组-处理量')
    const apMomP = getMetricValue('稽核组-处理量-月环比变化率')
    const apMomT = getMetricValue('稽核组-处理量-月环比变化趋势')
    const apTrend = buildTrendDisplay(apMomT, '月环比')

    const qcrate = getMetricValue('稽核组-质量抽检完成率')

    return {
      title: '稽核组-本月',
      items: [
        {
          label: '错误率',
          value: formatPercent(rate),
          trend: momTrend.trendLabel,
          trendValue: formatPercent(momP),
          trendType: momTrend.trendType
        },
        {
          label: '处理量',
          value: `${formatMaybePercentOrNumber(ap)}标准单/日`,
          trend: apTrend.trendLabel,
          trendValue: formatPercent(apMomP),
          trendType: apTrend.trendType
        },
        { label: '质量抽检完成率', value: formatPercent(qcrate) }
      ]
    }
  }

  // 综合组-本月
  if (n === '综合组-本月') {
    const evalIncomplete = getMetricValue('综合组-标准评估未完成')
    const evalTotal = getMetricValue('综合组-标准评估全部')
    const momP = getMetricValue('综合组-标准评估-月环比变化率')
    const momT = getMetricValue('综合组-标准评估-月环比变化趋势')
    const momTrend = buildTrendDisplay(momT, '日均月环比')

    // 后端已补齐（按 WorkFirstpageConfigServiceImpl 的 fieldMapping）
    const trainIncomplete = getMetricValue('综合组-培训管理未完成')
    const trainTotal = getMetricValue('综合组-培训管理全部')
    const qcRate = getMetricValue('综合组-质量抽检完成率')
    const systemInspectRate = getMetricValue('综合组-体系检核完成率')

    const items = [
      {
        label: '标准评估',
        value: `未完成${formatMaybePercentOrNumber(evalIncomplete)}条/共${formatMaybePercentOrNumber(evalTotal)}条`,
        trend: momTrend.trendLabel,
        trendValue: formatPercent(momP),
        trendType: momTrend.trendType,
        // 综合组第一行：趋势两行展示更贴近图片
        trendMultiline: true
      }
    ]
    items.push({
      label: '培训管理',
      value: `未完成${formatMaybePercentOrNumber(trainIncomplete)}场/共${formatMaybePercentOrNumber(trainTotal)}场`
    })
    items.push({
      label: '质量抽检完成率',
      value: formatPercent(qcRate)
    })
    items.push({
      label: '体系检核完成率',
      value: formatPercent(systemInspectRate)
    })

    return {
      title: '综合组-本月',
      items
    }
  }

  return null
}

const buildTeamCardByName = (name) => {
  const normalizedName = normalizeTeamPerName(name)
  switch (normalizedName) {
    case '团队质量-上一工作日': {
      const rate = getMetricValue('团队本周-质量瑕疵率')
      const mom = getMetricValue('团队本周-周环比变化率')
      const trend = resolveTrend(getMetricValue('团队本周-周环比变化趋势'))
      return {
        label: '团队质量',
        subLabel: '上一工作日',
        value: '',
        valueSegments: [{ text: `错误率 ${formatPercent(rate)}` }],
        footerSegments: [{ text: `${trend.arrow}周环比${formatPercent(mom)}`, color: trend.color }]
      }
    }
    case '团队效率-上一工作日': {
      const avg = getMetricValue('团队效率-上日人均单量')
      const mom = getMetricValue('团队效率-周环比')
      const trend = resolveTrend(getMetricValue('团队效率-周环比趋势'))
      return {
        label: '团队效率',
        subLabel: '上一工作日',
        value: '',
        valueSegments: [{ text: `人均 ${avg}标准单/日` }],
        footerSegments: [{ text: `${trend.arrow}周环比${formatPercent(mom)}`, color: trend.color }]
      }
    }
    case '团队建议-本月': {
      const pass = getMetricValue('团队本月-通过')
      const pending = getMetricValue('团队本月-评估中')
      const rate = getMetricValue('团队本月-采纳率')
      const mom = getMetricValue('团队本月-月环比')
      const trend = resolveTrend(getMetricValue('团队本月-月变化趋势'))
      return {
        label: '团队建议',
        subLabel: '本月',
        value: '',
        valueSegments: [{ text: `采纳率${formatPercent(rate)}` }],
        footerSegments: [
          { text: `通过${pass}，评估中${pending}，`, color: '#00b42a' },
          {
            text: `${trend.arrow}${trend.arrow === '↑' ? '月采纳率提升' : trend.arrow === '↓' ? '月采纳率降低' : '月采纳率变化'}${formatPercent(mom)}`,
            color: trend.color
          }
        ]
      }
    }
    case '学习成长-本月': {
      const overdue = getMetricValue('学习成长-资质逾期')
      const expire90 = getMetricValue('学习成长-90天内到期')
      const passRate = getMetricValue('学习成长-学习达标率')
      return {
        label: '学习成长',
        subLabel: '本月',
        value: '',
        valueSegments: [{ text: `资质逾期${overdue}人，90天到期${expire90}人` }],
        footerSegments: [{ text: `学习达标率${formatPercent(passRate)}`, color: '#6b7280' }]
      }
    }
    case '团队质量-本月': {
      const rate = getMetricValue('团队本月-质量瑕疵率')
      const accident = getMetricValue('团队本月-质量事故')
      const highRisk = getMetricValue('团队本月-高风险')
      const mom = getMetricValue('团队本月-月环比变化率')
      const trend = resolveTrend(getMetricValue('团队本月-月环比变化趋势'))
      return {
        label: '团队质量',
        subLabel: '本月',
        value: '',
        valueSegments: [
          { text: formatPercent(rate) },
          {
            text: `（质量事故${accident}单，高风险${highRisk}单）`,
            color: '#f53f3f',
            className: 'value-minor'
          }
        ],
        footerSegments: [{ text: `${trend.arrow}月环比${formatPercent(mom)}`, color: trend.color }]
      }
    }
    case '处理效率-本月': {
      const total = getMetricValue('处理效率-全部单据时长')
      const urgent = getMetricValue('处理效率-加急单据时长')
      const mom = getMetricValue('处理效率-月环比')
      const trend = resolveTrend(getMetricValue('处理效率-月环比变化趋势'))
      return {
        label: '处理效率',
        subLabel: '本月',
        value: '',
        valueSegments: [{ text: `${total}H(加急单据${urgent}H)` }],
        footerSegments: [{ text: `${trend.arrow}月环比${formatPercent(mom)}`, color: trend.color }]
      }
    }
    case '团队建议-本年': {
      const total = getMetricValue('团队本年-总数量')
      const current = getMetricValue('团队本年-本月新增')
      const mom = getMetricValue('团队本年-月环比')
      const trend = resolveTrend(getMetricValue('团队本年-月变化趋势'))
      return {
        label: '团队建议',
        subLabel: '本年',
        value: '',
        valueSegments: [{ text: `${total}个` }],
        footerSegments: [
          { text: `本月新增${current}个，`, color: '#1d2129' },
          { text: `${trend.arrow}月环比${formatPercent(mom)}`, color: trend.color }
        ]
      }
    }
    case '学习成长-四证以上': {
      const summary = getMetricValue(['学习成长-四证以上', '学习成长-4证以上'], '63%（25人/40人）')
      const mom = getMetricValue(['学习成长-四证以上-月环比', '学习成长-4证以上-月环比'], 5)
      const trend = resolveTrend(
        getMetricValue(['学习成长-四证以上-月环比趋势', '学习成长-4证以上-月环比趋势'], '↑')
      )
      return {
        label: '学习成长',
        subLabel: '4证以上',
        value: '',
        valueSegments: [{ text: String(summary) }],
        footerSegments: [{ text: `${trend.arrow}月环比${formatPercent(mom)}`, color: trend.color }]
      }
    }
    default:
      return null
  }
}

const dynamicTeamCards = computed(() => {
  const cards = (teamPerNameList.value || [])
    .map((name) => buildTeamCardByName(name))
    .filter(Boolean)
  if (cards.length) return cards.slice(0, 4)
  return defaultTeamPerNameList
    .map((name) => buildTeamCardByName(name))
    .filter(Boolean)
    .slice(0, 4)
})

const dynamicGroupCards = computed(() => {
  const list = (groupPerNameList.value || []).map((n) => buildGroupCardByName(n)).filter(Boolean)

  // 组级卡片仅由 current_dimension 配置控制；未配置则不展示
  if (list.length) return list.slice(0, 3)
  return []
})

// 加载布局 + 自动匹配数字（核心逻辑）
async function loadUserLayout() {
  try {
    const res = await getUserTaskList(user.value.myPost)
    const fullList = res.rows.map((item) => {
      const name = item.currentDimension
      return {
        code: name,
        name,
        count: homeData.value[name] || 0,
        urgent: homeData.value[`加急（${name}）`] || 0,
        overdue: homeData.value[`超期（${name}）`] || 0
      }
    })

    const layout = await getUserLayout(user.value.userCode)
    if (layout?.data?.layoutColumn) {
      const layoutList = JSON.parse(layout.data.layoutColumn)
      userTaskList.value = layoutList.map((item) => {
        const { name } = item
        return {
          ...item,
          count: homeData.value[name] || 0,
          urgent: homeData.value[`加急（${name}）`] || 0,
          overdue: homeData.value[`超期（${name}）`] || 0
        }
      })
    } else {
      userTaskList.value = fullList
    }
  } catch (e) {
    ElMessage.warning('加载布局失败')
  }
}

// 打开弹窗
async function openTaskDialog() {
  taskDialogVisible.value = true
  await nextTick()

  const res = await getUserTaskList(user.value.myPost)
  leftList.value = res.rows.map((item) => ({
    code: item.currentDimension,
    name: item.currentDimension
  }))

  const layout = await getUserLayout(user.value.userCode)
  if (layout?.data?.layoutColumn) {
    rightList.value = JSON.parse(layout.data.layoutColumn)
  } else {
    rightList.value = []
  }

  leftChecked.value = rightList.value.map((item) => item.code)
}

// 添加
function addSelected() {
  const selected = leftList.value.filter((i) => leftChecked.value.includes(i.code))
  selected.forEach((item) => {
    if (!rightList.value.find((x) => x.code === item.code)) {
      rightList.value.push({ ...item })
    }
  })
  leftChecked.value = []
}

// 删除
function delItem(idx) {
  rightList.value.splice(idx, 1)
}

// 保存
async function saveConfig() {
  try {
    const params = {
      userCode: user.value.userCode,
      model: '任务管理',
      layoutColumn: JSON.stringify(rightList.value)
    }
    await saveUserLayout(params)
    ElMessage.success('保存成功')
    await loadUserLayout()
    taskDialogVisible.value = false
  } catch (err) {
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  getUserInfo()
})

const handleTeamTaskCountClick = ({ item }) => {
  const name = String(item?.name ?? '').trim()
  if (!name) return

  // 按“团队任务预警”行名称跳转
  if (name.includes('瑕疵待办逾期')) {
    router.push('/work/mywork/myTodo/leaderflawpending')
    return
  }
  // 兼容文案：逾期/预期（你提到的是“流程异常待办预期”）
  if (name.includes('流程异常待办') && (name.includes('逾期') || name.includes('预期'))) {
    router.push('/work/mywork/myTodo/processPending')
    return
  }
  if (name.includes('质量抽检待办') && name.includes('5天') && name.includes('预期')) {
    router.push('/work/quality/QualityCycleRegistration')
    return
  }

  // 未配置映射时不跳转（保留日志便于补齐）
  console.log('团队任务预警未配置跳转:', item)
}
</script>

<style scoped lang="scss">
.auditor-home-page {
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.row-top,
.row-middle,
.row-bottom {
  display: flex;
  gap: 24px;
  align-items: stretch;
}

.left-top,
.left-middle,
.left-bottom {
  width: 65%;
}

.right-top,
.right-middle,
.right-bottom {
  width: 35%;
}

.row-warning {
  width: 65%;
}
.full-width {
  width: 100% !important;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.manage-btn {
  font-size: 14px;
  color: #409eff;
  font-weight: 500;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 12px;
  padding-bottom: 6px;
  border-bottom: 2px solid #eee;
}

.task-grid {
  display: grid;
  gap: 16px;
}
.grid-3 {
  grid-template-columns: repeat(3, 1fr);
}
.grid-4 {
  grid-template-columns: repeat(4, 1fr);
}

.team-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}
/* 新增：组级卡片布局 */
.group-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}
.group-grid-below {
  margin-top: 16px;
}
.warning-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.team-task-manage-wrap {
  margin-top: 16px;
}

.section-title-sub {
  font-size: 16px;
  margin-top: 8px;
  margin-bottom: 12px;
}

.link-card,
.news-card {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  padding: 20px;
  height: 100%;
}

.right-col {
  width: 100% !important;
  max-width: 35%;
  height: 500px !important;
  display: flex;
}
.right-col :deep(.user-card-module) {
  width: 100% !important;
  height: 100% !important;
}
.leader-card-wrap {
  height: 220px !important;
  margin-top: 35px !important;
}
.leader-card-wrap :deep(.user-card-module) {
  height: 220px !important;
}

.manager-card-wrap {
  height: 220px !important;
  margin-top: 35px !important;
}
.manager-card-wrap :deep(.user-card-module) {
  height: 220px !important;
  padding: 16px !important;
}
:deep(.task-manage-dialog) {
  .el-dialog__header {
    border-bottom: 1px solid #eee;
    padding: 16px 24px;
  }
  .el-dialog__body {
    padding: 20px 0 10px;
  }
}
.dialog-title {
  font-size: 16px;
  font-weight: 600;
  color: #1d2129;
}

.dialog-body {
  display: flex;
  gap: 20px;
  height: 460px;
}
.panel {
  flex: 1;
  border: 1px solid #e5e6eb;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.panel-header {
  padding: 12px 16px;
  background: #f7f8fa;
  font-weight: 500;
  border-bottom: 1px solid #e5e6eb;
}
.panel-content {
  flex: 1;
  padding: 16px;
  overflow-y: auto;
}
.panel-footer {
  padding: 12px;
  text-align: center;
  border-top: 1px solid #e5e6eb;
}
.checkbox-item {
  display: block;
  margin-bottom: 12px;
}

.right-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  background: #fff;
  border: 1px solid #e5e6eb;
  border-radius: 6px;
  margin-bottom: 8px;
  cursor: move;
  user-select: none;
}
.drag {
  color: #c9cdd4;
  margin-right: 8px;
}
.del {
  color: #f53f3f;
  cursor: pointer;
}
</style>
