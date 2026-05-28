import request from '@/utils/request'

// 查询高顿映射列表
export function listGaodunAccount(query) {
  return request({
    url: '/train/GaodunAccount/list',
    method: 'get',
    params: query
  })
}

// 获取高顿映射全量数据
export function listAllGaodunAccount() {
  return request({
    url: '/train/GaodunAccount/list',
    method: 'get'
  })
}

// 查询高顿映射详细
export function getGaodunAccount(id) {
  return request({
    url: `/train/GaodunAccount/${id}`,
    method: 'get'
  })
}

// 新增高顿映射
export function addGaodunAccount(data) {
  return request({
    url: '/train/GaodunAccount',
    method: 'post',
    data
  })
}

// 修改高顿映射
export function updateGaodunAccount(data) {
  return request({
    url: '/train/GaodunAccount',
    method: 'put',
    data
  })
}

// 删除高顿映射
export function delGaodunAccount(id) {
  return request({
    url: `/train/GaodunAccount/${id}`,
    method: 'delete'
  })
}
