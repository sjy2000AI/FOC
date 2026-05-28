import request from '@/utils/request'

// 查询绩效奖金列表
export function listPerformanceBonus(query) {
  return request({
    url: '/work/PerformanceBonus/list',
    method: 'get',
    params: query
  })
}

// 获取绩效奖金全量数据
export function listAllPerformanceBonus() {
  return request({
    url: '/work/PerformanceBonus/listAll',
    method: 'get'
  })
}

// 查询绩效奖金详细
export function getPerformanceBonus(id) {
  return request({
    url: '/work/PerformanceBonus/' + id,
    method: 'get'
  })
}

// 新增绩效奖金
export function addPerformanceBonus(data) {
  return request({
    url: '/work/PerformanceBonus',
    method: 'post',
    data: data
  })
}

// 修改绩效奖金
export function updatePerformanceBonus(data) {
  return request({
    url: '/work/PerformanceBonus',
    method: 'put',
    data: data
  })
}

// 删除绩效奖金
export function delPerformanceBonus(id) {
  return request({
    url: '/work/PerformanceBonus/' + id,
    method: 'delete'
  })
}

// 提交绩效奖金
export function submitPerformanceBonus(dataList) {
  return request({
    url: '/work/PerformanceBonus/submit',
    method: 'post',
    data: dataList
  })
}

// 驳回绩效奖金
export function rejectPerformanceBonus(dataList) {
  return request({
    url: '/work/PerformanceBonus/reject',
    method: 'post',
    data: dataList
  })
}

// 同意（发布）绩效奖金
export function approvePerformanceBonus(dataList) {
  return request({
    url: '/work/PerformanceBonus/approve',
    method: 'post',
    data: dataList
  })
}

// 取消发布绩效奖金
export function cancelPublishPerformanceBonus(dataList) {
  return request({
    url: '/work/PerformanceBonus/cancelPublish',
    method: 'post',
    data: dataList
  })
}