import request from '@/utils/request'

// 查询结果区域汇总列表
export function listSummary(query) {
  return request({
    url: '/train/summary/list',
    method: 'get',
    params: query
  })
}

// 获取结果区域汇总全量数据
export function listAllSummary() {
  return request({
    url: '/train/summary/listAll',
    method: 'get'
  })
}

// 查询结果区域汇总详细
export function getSummary(id) {
  return request({
    url: `/train/summary/${id}`,
    method: 'get'
  })
}

// 新增结果区域汇总
export function addSummary(data) {
  return request({
    url: '/train/summary',
    method: 'post',
    data
  })
}

// 修改结果区域汇总
export function updateSummary(data) {
  return request({
    url: '/train/summary',
    method: 'put',
    data
  })
}

// 删除结果区域汇总
export function delSummary(id) {
  return request({
    url: `/train/summary/${id}`,
    method: 'delete'
  })
}
