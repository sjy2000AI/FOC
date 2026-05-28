import request from '@/utils/request'

// 查询改善措施列表
export function listFlawImproveMeasure(query) {
  return request({
    url: '/work/flawImproveMeasure/list',
    method: 'get',
    params: query
  })
}

// 获取改善措施全量数据
export function listAllFlawImproveMeasure() {
  return request({
    url: '/work/flawImproveMeasure/listAll',
    method: 'get'
  })
}

// 查询改善措施详细
export function getFlawImproveMeasure(id) {
  return request({
    url: `/work/flawImproveMeasure/${id}`,
    method: 'get'
  })
}

// 新增改善措施
export function addFlawImproveMeasure(data) {
  return request({
    url: '/work/flawImproveMeasure',
    method: 'post',
    data
  })
}

// 修改改善措施
export function updateFlawImproveMeasure(data) {
  return request({
    url: '/work/flawImproveMeasure',
    method: 'put',
    data
  })
}

// 删除改善措施
export function delFlawImproveMeasure(id) {
  return request({
    url: `/work/flawImproveMeasure/${id}`,
    method: 'delete'
  })
}

// 删除改善措施
export function delFlawImproveMeasureCopy(id) {
  return request({
    url: `/work/flawpendingImproveCopy/${id}`,
    method: 'delete'
  })
}

// 查询改善措施详细通过processNumber
export function getFlawImproveMeasureByProNum(processNumber) {
  return request({
    url: `/work/flawImproveMeasure/processNumber/${processNumber}`,
    method: 'get'
  })
}

// 查询改善措施详细通过processNumber
export function getFlawImproveMeasureByProNumCopy(processNumber) {
  return request({
    url: `/work/flawpendingImproveCopy/processNumber/${processNumber}`,
    method: 'get'
  })
}

// 查询改善列表（子表）
export function getImproveList(list) {
  return request({
    url: '/work/flawImproveMeasure/getImproveList',
    method: 'post',
    data: list
  })
}
