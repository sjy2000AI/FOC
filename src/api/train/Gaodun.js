import request from '@/utils/request'

// 获取高顿sso鉴权url
export function routerToGaodun() {
  return request({
    url: '/train/gaodun/ssoUrl',
    method: 'get'
  })
}

// 获取高顿sso鉴权url
export function routerToYiXueTang() {
  return request({
    url: '/train/gaodun/yixuetang/ssoUrl',
    method: 'get'
  })
}
