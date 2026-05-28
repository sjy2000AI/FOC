import request from '@/utils/request'

// 查询卖场信息列表
export function listRpaMarketInfo(query) {
  return request({
    url: '/fop-system/rpaMarketInfo/list',
    method: 'get',
    params: query
  })
}

// 获取卖场信息全量数据
export function listAllRpaMarketInfo() {
  return request({
    url: '/fop-system/rpaMarketInfo/listAll',
    method: 'get'
  })
}

// 查询卖场信息详细
export function getRpaMarketInfo(id) {
  return request({
    url: '/fop-system/rpaMarketInfo/' + id,
    method: 'get'
  })
}

// 新增卖场信息
export function addRpaMarketInfo(data) {
  return request({
    url: '/fop-system/rpaMarketInfo',
    method: 'post',
    data: data
  })
}

// 修改卖场信息
export function updateRpaMarketInfo(data) {
  return request({
    url: '/fop-system/rpaMarketInfo',
    method: 'put',
    data: data
  })
}

// 删除卖场信息
export function delRpaMarketInfo(id) {
  return request({
    url: '/fop-system/rpaMarketInfo/' + id,
    method: 'delete'
  })
}
