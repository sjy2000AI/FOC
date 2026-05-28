import router from './router'
// import { ElMessage } from 'element-plus'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { getToken } from '@/utils/auth'
import { isHttp } from '@/utils/validate'
import { isRelogin } from '@/utils/request'
import useUserStore from '@/store/modules/user'
import useSettingsStore from '@/store/modules/settings'
import usePermissionStore from '@/store/modules/permission'
import { casLogin, iamLogin } from '@//api/login'

NProgress.configure({ showSpinner: false })

const whiteList = ['/register', '/auto-login']

/**
 * 统一处理动态路由生成和导航
 * @param {RouteLocationNormalized} to 目标路由
 * @param next
 * @param {Array<string>} [roles=[]] 用户角色
 * @returns {Promise<void>}
 */
const handleDynamicRoutes = async (to, next, roles = []) => {
  try {
    // 获取用户信息（确保用户信息完整）
    await useUserStore().getInfo()
    isRelogin.show = false

    // 生成动态路由
    const accessRoutes = await usePermissionStore().generateRoutes(roles)
    accessRoutes.forEach((route) => {
      if (!isHttp(route.path) && !router.hasRoute(route.name)) {
        // 避免重复添加
        router.addRoute(route)
      }
    })

    // 关键：hack方式确保路由添加完成，回到原本要访问的页面（而非强制跳/）
    return next({ ...to, replace: true })
  } catch (error) {
    console.error('生成动态路由失败：', error)
    return next('/login') // 异常时跳登录页
  }
}

router.beforeEach(async (to, from, next) => {
  NProgress.start()

  // 设置页面标题
  if (to.meta.title) {
    useSettingsStore().setTitle(to.meta.title)
  }

  const hasToken = getToken()

  // 已登录用户处理
  if (hasToken) {
    // 登录页重定向到首页
    if (['/login', '/casLogin', '/iamLogin'].includes(to.path)) {
      next({ path: '/' })
      NProgress.done()
      return
    }

    const userStore = useUserStore()
    // 首次访问，获取用户信息并生成路由
    if (userStore.roles.length === 0) {
      isRelogin.show = true
      await handleDynamicRoutes(to, next)
      NProgress.done()
      return
    }

    // 已有用户信息，直接放行
    next()
    NProgress.done()
    return
  }

  // 未登录用户处理
  if (whiteList.includes(to.path)) {
    // 白名单页面直接放行
    next()
    NProgress.done()
    return
  }

  // IAM 登录回调处理
  if (to.path === '/iamLogin' && to.query.code) {
    try {
      const { roles } = await useUserStore().iamLogin(to.query)
      await handleDynamicRoutes(to, next, roles)
      NProgress.done()
      return
    } catch (error) {
      console.error('IAM登录失败：', error)
      next('/login')
      NProgress.done()
      return
    }
  }

  // CAS 登录回调处理
  if (to.path === '/casLogin' && to.query.ticket) {
    try {
      const { roles } = await useUserStore().casLogin(to.query)
      await handleDynamicRoutes(to, next, roles)
      NProgress.done()
      return
    } catch (error) {
      console.error('CAS登录失败：', error)
      next('/login')
      NProgress.done()
      return
    }
  }

  // 7. 处理CAS登出
  if (to.path === '/casLogout') {
    if (to.query.logoutUrl) {
      window.location.href = to.query.logoutUrl
    } else {
      next('/login')
    }
    NProgress.done()
    return
  }

  // 8. 其他未登录页面，默认跳IAM登录
  await casLogin()
  NProgress.done()
  next()
})

router.afterEach(() => {
  NProgress.done()
})
