import request from '@/utils/request'

// 查询卖场信息列表
export function listMarketinfo(query) {
  return request({
    url: '/fop-system/marketinfo/list',
    method: 'get',
    params: query
  })
}

// 获取卖场信息全量数据
export function listAllMarketinfo() {
  return request({
    url: '/fop-system/marketinfo/listAll',
    method: 'get'
  })
}

// 查询卖场信息详细
export function getMarketinfo(id) {
  return request({
    url: `/fop-system/marketinfo/${id}`,
    method: 'get'
  })
}

// 新增卖场信息
export function addMarketinfo(data) {
  return request({
    url: '/fop-system/marketinfo',
    method: 'post',
    data
  })
}

// 修改卖场信息
export function updateMarketinfo(data) {
  return request({
    url: '/fop-system/marketinfo',
    method: 'put',
    data
  })
}

// 删除卖场信息
export function delMarketinfo(id) {
  return request({
    url: `/fop-system/marketinfo/${id}`,
    method: 'delete'
  })
}

export function copy(id) {
    return request({
        url: `/fop-system/marketinfo/copy/${id}`,
        method: 'get'
    })
}