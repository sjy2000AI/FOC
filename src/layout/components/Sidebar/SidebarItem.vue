<template>
  <div v-if="!item.hidden">
    <template v-if="hasOneShowingChild(item.children, item) && (!onlyOneChild.children || onlyOneChild.noShowingChildren) && !item.alwaysShow">
      <app-link v-if="onlyOneChild.meta" :to="resolvePath(onlyOneChild.path, onlyOneChild.query)">
        <el-menu-item :index="resolvePath(onlyOneChild.path)" :class="{ 'submenu-title-noDropdown': !isNest }">
          <svg-icon :icon-class="onlyOneChild.meta.icon || (item.meta && item.meta.icon)"/>
          <template #title>
            <div class="title-with-badge">
                <span class="titles" :title="hasTitle(onlyOneChild.meta.title)">
                  {{ onlyOneChild.meta.title }}
                </span>
              <el-badge
                      :value="getBadgeValue(onlyOneChild.meta.title)"
                      class="ml-2"
                      :hidden="!(getBadgeValue(onlyOneChild.meta.title) > 0)"
              />
            </div>
          </template>
        </el-menu-item>
      </app-link>
    </template>

    <el-sub-menu v-else ref="subMenu" :index="resolvePath(item.path)" popper-append-to-body>
      <template v-if="item.meta" #title>
        <svg-icon :icon-class="item.meta && item.meta.icon" />
        <span class="menu-title" :title="hasTitle(item.meta.title)">{{ item.meta.title }}</span>
      </template>

      <sidebar-item
              v-for="child in item.children"
              :key="child.path"
              :is-nest="true"
              :item="child"
              :base-path="resolvePath(child.path)"
              class="nest-menu"
      />
    </el-sub-menu>
  </div>
</template>

<script setup>
import { isExternal } from '@/utils/validate'
import AppLink from './Link'
import { getNormalPath } from '@/utils/ruoyi'
import { ref, watch } from 'vue'
import {
  getFlawpendingCount,
  listDeptFlawpending,
  listMyFlawpending
} from '@//api/work/flawpending'
import { listProcessPending } from '@//api/work/processPending'
import { listDeptApply, listNonApply } from '@//api/work/myapply'
import { listPerformanceImprove, deptlistPerformanceImprove } from '@/api/work/performanceImprove'
import useUserStore from '@//store/modules/user'
import { getUserProfile } from '@//api/system/user'
import { listQualitySamplingPendingInfo } from '@//api/work/qualitySamplingInfo'
import { listFocCompany } from '@//api/work/FocCompany'

const props = defineProps({
  // route object
  item: {
    type: Object,
    required: true
  },
  isNest: {
    type: Boolean,
    default: false
  },
  basePath: {
    type: String,
    default: ''
  }
})

const total = ref(0)
const totalDept = ref(0)
const totalQua = ref(0)
const totalPer = ref(0)
const onlyOneChild = ref({});
const totalProcess = ref(0)
const totalSuDept = ref(0)
const totalSu = ref(0)
const totalQS = ref(0)
const totalCo = ref(0)
function getBadgeValue(title) {
  // 当标题是'瑕疵代办'时，返回 total.value 的最新值，否则返回 0
  if (title === '瑕疵待办') {
    return total.value;
  }
  if (title === '瑕疵审批待办') {
    return totalDept.value;
  }
  if (title === '质量循环登记') {
    return totalQua.value;
  }
  if (title === '绩效改进管理') {
    return totalPer.value;
  }
  if (title === '流程异常待办') {
    return totalProcess.value
  }
  if (title === '改善建议审批待办') {
    return totalSuDept.value
  }
  if (title === '改善建议待办') {
    return totalSu.value
  }
  if (title === '质量抽检待办') {
    return totalQS.value
  }
  if (title === '上线企业申诉待办') {
    return totalCo.value
  }

  return 0 // 其他标题默认 0
}

function hasOneShowingChild(children = [], parent) {
  if (!children) {
    children = [];
  }
  const showingChildren = children.filter(item => {
    if (item.hidden) {
      return false
    } else {
      // Temp set(will be used if only has one showing child)
      onlyOneChild.value = item
      return true
    }
  })

  // When there is only one child router, the child router is displayed by default
  if (showingChildren.length === 1) {
    return true
  }

  // Show parent if there are no child router to display
  if (showingChildren.length === 0) {
    onlyOneChild.value = { ...parent, path: '', noShowingChildren: true }
    return true
  }

  return false
};

function resolvePath(routePath, routeQuery) {
  if (isExternal(routePath)) {
    return routePath
  }
  if (isExternal(props.basePath)) {
    return props.basePath
  }
  if (routeQuery) {
    let query = JSON.parse(routeQuery);
    return { path: getNormalPath(props.basePath + '/' + routePath), query: query }
  }
  return getNormalPath(props.basePath + '/' + routePath)
}

function hasTitle(title){
  if (title.length > 5) {
    return title;
  } else {
    return "";
  }
}

function getMyFlawpending() {
  listMyFlawpending().then((response) => {
    total.value = response.total
  })
}

function getDeptFlawpending() {
  listDeptFlawpending().then((response) => {
    totalDept.value = response.total
  })
}

// 查询列表
function getFlawpending() {
  getFlawpendingCount().then((response) => {
    totalQua.value = response.data
  })
}

// 查询列表
function getProcesspending() {
  listProcessPending().then((response) => {
    totalProcess.value = response.total
  })
}

// 查询列表
function getSuDept() {
  listDeptApply().then((response) => {
    totalSuDept.value = response.total
  })
}

// 查询列表
function getSu() {
  listNonApply().then((response) => {
    totalSu.value = response.total
  })
}

// 查询列表
function getCo() {
  listFocCompany().then((response) => {
    totalCo.value = response.total
    console.log("1111")
  })
}


function getPermanceImprove() {
  const userStore = useUserStore();

  // 权限检查函数
  const hasPermission = (permission) => {
    return userStore.permissions.includes(permission);
  };

  // 获取待办数量
  const fetchTotalPer = async () => {
    try {
      // 按照权限优先级从高到低检查
      if (hasPermission('work:performanceImprove:performanceImpMgtLeader')) {
        // 调用 deptlistPerformanceImprove 接口
        const response = await deptlistPerformanceImprove({});
        totalPer.value = response.total || 0;
      } else if (hasPermission('work:performanceImprove:performanceImpMgt')) {

        // 调用 listPerformanceImprove 接口，查询 billFlag=0 的数据
        const response = await listPerformanceImprove({ billFlag: '0' });
        totalPer.value = response.total || 0;
      } else if (hasPermission('work:performanceImprove:performanceImpAudit')) {
        // 获取当前用户信息并查询 billFlag=5 的数据
        try {
          const userResponse = await getUserProfile();
          const userCode = userResponse.data.userCode;

          // 查询当前用户 billFlag=5 的数据数量
          const response = await listPerformanceImprove({
            ownerId: userCode,
            billFlags: ['5']
          });
          totalPer.value = response.total || 0;
        } catch (error) {
          console.error('获取用户信息或查询数据失败:', error);
          totalPer.value = 0;
        }
      }
    } catch (error) {
      console.error('获取待办数量失败:', error);
      totalPer.value = 0;
    }
  };

  fetchTotalPer();
}

function getQualitySampling() {
  listQualitySamplingPendingInfo({ pageNum: 1, pageSize: 1 }).then(response => {
    totalQS.value = response.total;
  });
}
// 监听 onlyOneChild 的变化，确保它被赋值后再判断
watch(
  () => onlyOneChild.value,
  (newVal) => {
    // 新值存在且有 meta.title 时才判断
    if (newVal && newVal.meta?.title) {
      if (newVal.meta.title === '瑕疵待办') {
        getMyFlawpending() // 标题匹配，调用接口
      }
      if (newVal.meta.title === '瑕疵审批待办') {
        getDeptFlawpending()
      }
      if (newVal.meta.title === '质量循环登记') {
        getFlawpending()
      }
      if (newVal.meta.title === '流程异常待办') {
        getProcesspending()
      }
      if (newVal.meta.title === '改善建议审批待办') {
        getSuDept()
      }
      if (newVal.meta.title === '改善建议待办') {
        getSu()
      }
      if (newVal.meta.title === '绩效改进管理') {
        getPermanceImprove();
      }
      if (newVal.meta.title === '质量抽检待办') {
        getQualitySampling()
      }
      if (newVal.meta.title === '上线企业申诉待办') {
        getCo();
      }
    }
  },
  { immediate: true } // 初始化时立即执行一次（处理初始状态）
)
</script>
<style scoped>
/* 父容器使用弹性布局，让子元素横向排列 */
.title-with-badge {
    display: inline-flex; /*  inline-flex 确保容器宽度自适应内容，不占满整行 */
    align-items: center;
    justify-content: space-between;
    width: 100%;            /* 占满父容器宽度（关键） */
    padding-right: 16px;    /* 右侧预留空间，避免徽章贴边 */
    box-sizing: border-box; /*
}

.titles {
    white-space: nowrap; /* 标题过长时不换行（显示省略号需额外设置） */
    overflow: hidden;
    text-overflow: ellipsis;
    flex: 1; /* 占据剩余空间，确保徽章靠右 */
}

/* 保持原有的间距样式 */
.ml-2 {
    margin-left: 0.5rem;
    margin-top: -1.7rem;
}

.el-badge {
    vertical-align: middle;
}
</style>