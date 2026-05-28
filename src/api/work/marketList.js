import request from '@/utils/request'

// 查询1.0卖场清单列表
export function listMarketList(query) {
  return request({
    url: '/work/marketList/list',
    method: 'get',
    params: query
  })
}

// 获取1.0卖场清单全量数据
export function listAllMarketList() {
  return request({
    url: '/work/marketList/listAll',
    method: 'get'
  })
}

// 查询1.0卖场清单详细
export function getMarketList(id) {
  return request({
    url: '/work/marketList/' + id,
    method: 'get'
  })
}

// 新增1.0卖场清单
export function addMarketList(data) {
  return request({
    url: '/work/marketList',
    method: 'post',
    data: data
  })
}

// 修改1.0卖场清单
export function updateMarketList(data) {
  return request({
    url: '/work/marketList',
    method: 'put',
    data: data
  })
}

// 删除1.0卖场清单
export function delMarketList(id) {
  return request({
    url: '/work/marketList/' + id,
    method: 'delete'
  })
}
