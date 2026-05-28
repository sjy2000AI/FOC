import request from '@/utils/request'

// 登录方法
export function getJimuReport() {
  return request({
    url: '/report/jmreport/list',
    method: 'get'
  })
}

export function indexUrl(query) {
  return request({
    url: '/report/jimu/index',
    method: 'get'
  })
}
