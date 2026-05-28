import request from '@/utils/request'

// 查询退单率列表
export function listRate(query) {
  return request({
    url: '/train/rate/list',
    method: 'get',
    params: query
  })
}

// 获取退单率全量数据
export function listAllRate() {
  return request({
    url: '/train/rate/listAll',
    method: 'get'
  })
}

// 查询退单率详细
export function getRate(id) {
  return request({
    url: `/train/rate/${id}`,
    method: 'get'
  })
}

// 新增退单率
export function addRate(data) {
  return request({
    url: '/train/rate',
    method: 'post',
    data
  })
}

// 修改退单率
export function updateRate(data) {
  return request({
    url: '/train/rate',
    method: 'put',
    data
  })
}

// 删除退单率
export function delRate(id) {
  return request({
    url: `/train/rate/${id}`,
    method: 'delete'
  })
}
