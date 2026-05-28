import request from '@/utils/request'

// 查询RPA配置列表
export function listRpaconfig(query) {
  return request({
    url: '/fop-system/rpaconfig/list',
    method: 'get',
    params: query
  })
}

// 获取RPA配置全量数据
export function listAllRpaconfig() {
  return request({
    url: '/fop-system/rpaconfig/listAll',
    method: 'get'
  })
}

// 查询RPA配置详细
export function getRpaconfig(configId) {
  return request({
    url: '/fop-system/rpaconfig/' + configId,
    method: 'get'
  })
}

// 新增RPA配置
export function addRpaconfig(data) {
  return request({
    url: '/fop-system/rpaconfig',
    method: 'post',
    data: data
  })
}

// 修改RPA配置
export function updateRpaconfig(data) {
  return request({
    url: '/fop-system/rpaconfig',
    method: 'put',
    data: data
  })
}

// 删除RPA配置
export function delRpaconfig(configId) {
  return request({
    url: '/fop-system/rpaconfig/' + configId,
    method: 'delete'
  })
}


export function listSelect() {
  return request({
    url: '/fop-system/RpaAccountInfo/listSelect',
    method: 'get'
  })
}

