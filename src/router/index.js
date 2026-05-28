import { createWebHistory, createRouter } from 'vue-router'

/* Layout */
import Layout from '@/layout'

/**
 * Note: 路由配置项
 *
 * hidden: true                     // 当设置 true 的时候该路由不会再侧边栏出现 如401，login等页面，或者如一些编辑页面/edit/1
 * alwaysShow: true                 // 当你一个路由下面的 children 声明的路由大于1个时，自动会变成嵌套的模式--如组件页面
 *                                  // 只有一个时，会将那个子路由当做根路由显示在侧边栏--如引导页面
 *                                  // 若你想不管路由下面的 children 声明的个数都显示你的根路由
 *                                  // 你可以设置 alwaysShow: true，这样它就会忽略之前定义的规则，一直显示根路由
 * redirect: noRedirect             // 当设置 noRedirect 的时候该路由在面包屑导航中不可被点击
 * name:'router-name'               // 设定路由的名字，一定要填写不然使用<keep-alive>时会出现各种问题
 * query: '{"id": 1, "name": "ry"}' // 访问路由的默认传递参数
 * roles: ['admin', 'common']       // 访问路由的角色权限
 * permissions: ['a:a:a', 'b:b:b']  // 访问路由的菜单权限
 * meta : {
 noCache: true                   // 如果设置为true，则不会被 <keep-alive> 缓存(默认 false)
 title: 'title'                  // 设置该路由在侧边栏和面包屑中展示的名字
 icon: 'svg-name'                // 设置该路由的图标，对应路径src/assets/icons/svg
 breadcrumb: false               // 如果设置为false，则不会在breadcrumb面包屑中显示
 activeMenu: '/system/user'      // 当路由设置了该属性，则会高亮相对应的侧边栏。
 }
 */

// 公共路由
export const constantRoutes = [
    {
        path: '/redirect',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '/redirect/:path(.*)',
                component: () => import('@/views/redirect/index.vue')
            }
        ]
    },
    {
        path: '/login',
        component: () => import('@/views/login'),
        hidden: true
    },
    {
        path: '/register',
        component: () => import('@/views/register'),
        hidden: true
    },
    {
        path: "/:pathMatch(.*)*",
        component: () => import('@/views/error/404'),
        hidden: true
    },
    {
        path: '/401',
        component: () => import('@/views/error/401'),
        hidden: true
    },
    {
        path: '',
        component: Layout,
        redirect: '/index',
        children: [
            {
                path: '/index',
                component: () => import('@/views/index'),
                name: 'Index',
                meta: { title: '首页', icon: 'dashboard', affix: true }
            }
        ]
    },
    {
      path: '/work',
      component: Layout,
      hidden: true,
      redirect: '/home',
      meta: { title: '作业中心', icon: 'work' },
      children: [
        {
          path: 'home',
          component: () => import('@/views/Homepage/HomePage.vue'),
          name: 'Home',
          meta: { title: '作业中心首页', icon: 'dashboard' }
        }
      ]
    },
    {
        path: '/user',
        component: Layout,
        hidden: true,
        redirect: 'noredirect',
        children: [
            {
                path: 'profile',
                component: () => import('@/views/system/user/profile/index'),
                name: 'Profile',
                meta: { title: '个人中心', icon: 'user' }
            }
        ]
    },
  {
    path: '/work/performance/',
    component: Layout,
    hidden: true,
    children: [
      {
        path: 'performance',
        component: () => import('@//views/work/performance/index'),
        name: 'performanceMarkAdd',
        meta: { title: '新增绩效指标配置' }
      }
    ]
  },
  {
    path: '/work/performance/',
    component: Layout,
    hidden: true,
    children: [
      {
        path: 'performanceMarkAdd',
        component: () => import('@//views/work/performance/performanceMarkAdd'),
        name: 'performanceMarkAdd',
        meta: { title: '新增绩效指标配置' }
      }
    ]
  },
  {
    path: '/work/performance/',
    component: Layout,
    hidden: true,
    children: [
      {
        path: 'performanceMarkEdit/:id/:billFlag', // 包含动态参数:id
        component: () => import('@//views/work/performance/performanceMarkEdit'), // 确保路径正确
        name: 'performanceMarkEdit',
        meta: { title: '修改绩效指标配置' }
      },
    ]
  },
  // 修改 constantRoutes 中的 /work/myApplyList/ 相关配置
  {
    path: '/work/myApplyList', // 移除末尾斜杠，统一父路径
    component: Layout,
    hidden: true,
    children: [
      {
        path: 'workApply',
        component: () => import('@//views/work/myApplyList/workApply'),
        name: 'workApply',
        meta: { title: '作业标准变更' }
      },
      {
        path: 'auditApply',
        component: () => import('@//views/work/myApplyList/auditApply'),
        name: 'auditApply',
        meta: { title: '审核标准变更' }
      },
      {
        path: 'manageApply',
        component: () => import('@//views/work/myApplyList/manageApply'),
        name: 'manageApply',
        meta: { title: '管理建议' }
      },
      {
        path: 'sysApply',
        component: () => import('@//views/work/myApplyList/sysApply'),
        name: 'sysApply',
        meta: { title: '系统优化建议' }
      },
      {
        path: 'trainApply',
        component: () => import('@//views/work/myApplyList/trainApply'),
        name: 'trainApply',
        meta: { title: '培训课件建议' }
      },
      {
        path: 'auditDeptApply',
        component: () => import('@//views/work/myApplyList/auditDeptApply'),
        name: 'auditDeptApply',
        meta: { title: '标准审核变更经理' }
      },
      {
        path: 'sysDeptApply',
        component: () => import('@//views/work/myApplyList/sysDeptApply'),
        name: 'sysDeptApply',
        meta: { title: '系统优化建议经理' }
      },
      {
        path: 'sysReApply',
        component: () => import('@//views/work/myApplyList/sysReApply'),
        name: 'sysReApply',
        meta: { title: '系统优化回填' }
      }
    ]
  },
  {
    path: '/work/FocCompany', // 移除末尾斜杠，统一父路径
    component: Layout,
    hidden: true,
    children: [
      {
        path: 'EditFocCompany',
        component: () => import('@//views/work/FocCompany/EditFocCompany'),
        name: 'EditFocCompany',
        meta: { title: '上线企业申诉待办' }
      }
    ]
  },
  {
    path: '/train/offlinerelease',
    component: Layout,
    children: [
      {
        path: 'ReleaseForm',
        name: 'ReleaseForm',
        component: () => import('@//views/train/Offlinerelease/ReleaseForm'),
        meta: { title: '发布培训通知'},
        hidden: true // 不在侧边栏显示，仅通过跳转访问
      },
      {
        path: '/train/time',
        name: 'TrainTime',
        component: () => import('@//views/train/Offlinerelease/time.vue'),
        meta: { title: '培训报告' },
        hidden: true // 不在侧边栏显示，仅通过跳转访问
      },
      {
        path: '/train/detailReport',
        name: 'DetailReport',
        component: () => import('@//views/train/Offlinerelease/DetailReport.vue'),
        meta: { title: '培训详情/报告' },
        hidden: true // 不在侧边栏显示，仅通过跳转访问
      }
    ]
  }
]

// 动态路由，基于用户权限动态去加载
export const dynamicRoutes = [
    {
        path: '/system/user-auth',
        component: Layout,
        hidden: true,
        permissions: ['system:user:edit'],
        children: [
            {
                path: 'role/:userId(\\d+)',
                component: () => import('@/views/system/user/authRole'),
                name: 'AuthRole',
                meta: { title: '分配角色', activeMenu: '/system/user' }
            }
        ]
    },
    {
        path: '/system/role-auth',
        component: Layout,
        hidden: true,
        permissions: ['system:role:edit'],
        children: [
            {
                path: 'user/:roleId(\\d+)',
                component: () => import('@/views/system/role/authUser'),
                name: 'AuthUser',
                meta: { title: '分配用户', activeMenu: '/system/role' }
            }
        ]
    },
    {
        path: '/system/dict-data',
        component: Layout,
        hidden: true,
        permissions: ['system:dict:list'],
        children: [
            {
                path: 'index/:dictId(\\d+)',
                component: () => import('@/views/system/dict/data'),
                name: 'DictData',
                meta: { title: '字典数据', activeMenu: '/system/dict' }
            }
        ]
    },
    //智能审核结果
    {
        path: '/work/audit-result/',
        component: Layout,
        hidden: true,
        permissions: ['work:EpmpendingFlow:list'],
        children: [
            {
                path: 'index/:pushTimes()/:documentId()/:isCvm1()/:isCvm2()/:isFromPool()',
                component: () => import('@/views/work/DocumentAuditResultHeader/index'),
                name: 'DocumentAuditResultHeader',
                meta: { title: '智能审核结果', activeMenu: '/work/mywork/myTodo/epmpending' }
            }
        ]
    },
// 审核岗跳转瑕疵申诉页面(一诉的页面)
  {
    path: '/work/FlawpendingAppeal/',
    component: Layout,
    hidden: true,
    permissions: ['work:flawpending:list'],
    children: [
      {
        path: 'auditFlawpendingAppeal/:id',
        component: () => import('@/views/work/FlawpendingAppeal/auditFlawpendingAppeal'),
        name: 'auditFlawpendingAppeal',
        meta: { title: '瑕疵申诉' }
      }
    ]
  },
  // 审核岗跳转瑕疵申诉页面(二诉的页面)
  {
    path: '/work/FlawpendingAppeal/',
    component: Layout,
    hidden: true,
    permissions: ['work:flawpending:list'],
    children: [
      {
        path: 'auditSecondpendingAppeal/:id',
        component: () => import('@/views/work/FlawpendingAppeal/auditSecondpendingAppeal'),
        name: 'auditSecondpendingAppeal',
        meta: { title: '瑕疵申诉' }
      }
    ]
  },
  // 主任，经理跳转瑕疵申诉页面
  {
    path: '/work/FlawpendingAppeal/',
    component: Layout,
    hidden: true,
    permissions: ['work:flawpending:list'],
    children: [
      {
        path: 'leaderAuditFlawpendingAppeal/:id/:identity/:businessId/:taskId/:taskNodeId/:createByOa/:createByTxt/:createTimeOa',
        component: () => import('@/views/work/FlawpendingAppeal/leaderAuditFlawpendingAppeal'),
        name: 'leaderAuditFlawpendingAppeal',
        meta: { title: '瑕疵申诉' }
      }
    ]
  },
  // 跳转仅查看页面
  {
    path: '/work/FlawpendingAppeal/',
    component: Layout,
    hidden: true,
    permissions: ['work:flawpending:list'],
    children: [
      {
        path: 'onlyRead/:processNumber',
        component: () => import('@/views/work/FlawpendingAppeal/onlyRead'),
        name: 'onlyRead',
        meta: { title: '瑕疵申诉' }
      }
    ]
  },
  // 绩效改进计划主任审批页面
  {
    path: '/work/performanceImprove/',
    component: Layout,
    hidden: true,
    permissions: ['work:performanceImprove:list'],
    children: [
      {
        path: 'approval/:id',
        component: () => import('@/views/work/performanceImprove/performanceLeaderApproval'),
        name: 'PerformanceLeaderApproval',
        meta: { title: '绩效改进计划主任审批' }
      }
    ]
  },
// 绩效改进计划经理审批页面
  {
    path: '/work/performanceImprove/',
    component: Layout,
    hidden: true,
    permissions: ['work:performanceImprove:list'],
    children: [
      {
        path: 'managerApproval/:id',
        component: () => import('@/views/work/performanceImprove/performanceManagerApproval'),
        name: 'PerformanceManagerApproval',
        meta: { title: '绩效改进计划经理审批' }
      }
    ]
  },
  // 绩效改进结果确认
  {
    path: '/work/performanceImprove/',
    component: Layout,
    hidden: true,
    permissions: ['work:performanceImprove:list'],
    children: [
      {
        path: 'ConfirmImprove/:id',
        component: () => import('@/views/work/performanceImprove/performanceConfirmImprove'),
        name: 'performanceConfirmImprove',
        meta: { title: '绩效改进结果确认' }
      }
    ]
  },
  // 绩效改进计划详情页
  {
    path: '/work/performanceImprove/',
    component: Layout,
    hidden: true,
    permissions: ['work:performanceImprove:list'],
    children: [
      {
        path: 'performanceImpAuditDetail/:id',
        component: () => import('@/views/work/performanceImprove/performanceImpAuditDetail.vue'),
        name: 'performanceImpAuditDetail',
        meta: { title: '绩效改进计划详情' }
      }
    ]
  },
  // 质量抽检审批详细页
  {
    path: '/work/qualitySampling',
    component: Layout,
    hidden: true,
    permissions: ['work:qualitySamplingInfo:list'],
    children: [
      {
        path: 'approval/:samplingTaskNo',
        component: () => import('@/views/work/qualitySampling/qualitySamplingApproval.vue'),
        name: 'QualitySamplingApproval',
        meta: { title: '质量抽检审批' }
      }
    ]
  },
  //质量抽检任务发布
  {
    path: '/work/qualitySampling',
    component: Layout,
    hidden: true,
    permissions: ['work:qualitySamplingInfo:list'],
    children: [
      {
        path: 'samplingTaskRelease',
        component: () => import('@/views/work/qualitySampling/samplingTaskRelease.vue'),
        name: 'samplingTaskRelease',
        meta: { title: '质量抽检任务发布' }
      }
    ]
  },
  //智能审核结果
    {
        path: '/work/checkpoint-turnover/',
        component: Layout,
        hidden: true,
        permissions: ['work:EpmpendingFlow:list'],
        children: [
            {
                path: 'index/:pushTimes()/:documentId()/:isCvm1()/:isCvm2()/:isFromPool()',
                component: () => import('@/views/work/DocumentAuditResultHeader/CheckpointTurnover.vue'),
                name: 'CheckpointTurnover',
                meta: { title: '智能审核流转', activeMenu: '/work/mywork/myturnover' }
            }
        ]
    },
    //智能审核-ocr数据
    {
        path: '/work/audit-ocr/',
        component: Layout,
        hidden: true,
        permissions: ['work:EpmpendingFlow:list'],
        //   permissions: ['work:EpmpendingFlow:list'],
        children: [
            {
                path: 'index/',
                component: () => import('@/views/work/ResultOcr/index'),
                //   component: () => import('@/views/work/DocumentAuditResultHeader/index'),
                name: 'ResultOcr',
                // name: 'DocumentAuditResultHeader',
                meta: { title: '附件信息', activeMenu: '/work/mywork/myTodo/epmpending' }
            }
        ]
    },
    // 作业
    {
        path: '/work/taskpool/taskfrom/',
        component: Layout,
        hidden: true,
        permissions: ['work:epmpending:list'],
        children: [
            {
                path: 'index/:param1()/:param2()/:param3()/:param4()/:param5()/:param6()',
                component: () => import('@//views/work/taskPool/epmTaskPool/epmpending1.vue'),
                //   component: () => import('@/views/work/DocumentAuditResultHeader/index'),
                name: 'Epmpending1',
                // name: 'DocumentAuditResultHeader',
                meta: { title: '作业监控', activeMenu: '/work/taskpool/epmTaskPool' }
            }
        ]
    },
    {
        path: '/monitor/job-log',
        component: Layout,
        hidden: true,
        permissions: ['monitor:job:list'],
        children: [
            {
                path: 'index/:jobId(\\d+)',
                component: () => import('@/views/monitor/job/log'),
                name: 'JobLog',
                meta: { title: '调度日志', activeMenu: '/monitor/job' }
            }
        ]
    },
    {
        path: '/tool/gen-edit',
        component: Layout,
        hidden: true,
        permissions: ['tool:gen:edit'],
        children: [
            {
                path: 'index/:tableId(\\d+)',
                component: () => import('@/views/tool/gen/editTable'),
                name: 'GenEdit',
                meta: { title: '修改生成配置', activeMenu: '/tool/gen' }
            }
        ]
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes: constantRoutes,
    scrollBehavior(to, from, savedPosition) {
        if (savedPosition) {
            return savedPosition
        } else {
            return { top: 0 }
        }
    },
});

// 添加导航守卫，当路由跳转时触发
router.beforeEach((to, from, next) => {
  console.log('当前跳转的路由名称是：', to.name,from.name);
  // 判断即将跳转的路由名称是否为'performanceMarkEdit'
  if (to.name === 'performanceMarkEdit') {
    console.log('当前跳转的路由名称是：', to.name);
  }
  // 继续执行路由跳转
  next();
});


export default router;
