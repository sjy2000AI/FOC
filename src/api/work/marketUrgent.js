import request from '@/utils/request'

// 查询按卖场加急流程清单列表
export function listMarketUrgent(query) {
  return request({
    url: '/work/marketUrgent/list',
    method: 'get',
    params: query
  })
}

// 获取按卖场加急流程清单全量数据
export function listAllMarketUrgent() {
  return request({
    url: '/work/marketUrgent/listAll',
    method: 'get'
  })
}

// 查询按卖场加急流程清单详细
export function getMarketUrgent(id) {
  return request({
    url: '/work/marketUrgent/' + id,
    method: 'get'
  })
}

// 新增按卖场加急流程清单
export function addMarketUrgent(data) {
  return request({
    url: '/work/marketUrgent',
    method: 'post',
    data: data
  })
}

// 修改按卖场加急流程清单
export function updateMarketUrgent(data) {
  return request({
    url: '/work/marketUrgent',
    method: 'put',
    data: data
  })
}

// 删除按卖场加急流程清单
export function delMarketUrgent(id) {
  return request({
    url: '/work/marketUrgent/' + id,
    method: 'delete'
  })
}
