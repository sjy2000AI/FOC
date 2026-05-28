import request from '@/utils/request'

// 保存用户首页布局配置
export function saveUserLayout(data) {
  return request({
    url: '/work/firstpageLayout/save',
    method: 'post',
    data: data
  })
}

// 获取用户首页布局配置
export function getUserLayout(userCode) {
  return request({
    url: '/work/firstpageLayout/getByUserCode',
    method: 'get',
    params: { userCode }
  })
}