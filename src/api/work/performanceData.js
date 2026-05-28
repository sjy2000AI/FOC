import request from '@/utils/request'

// 查询绩效数据列表
export function listPerformanceData(query) {
  return request({
    url: '/work/performanceData/list',
    method: 'get',
    params: query
  })
}

// 获取绩效数据全量数据
export function listAllPerformanceData() {
  return request({
    url: '/work/performanceData/listAll',
    method: 'get'
  })
}

// 查询绩效数据详细
export function getPerformanceData(id) {
  return request({
    url: '/work/performanceData/' + id,
    method: 'get'
  })
}

// 新增绩效数据
export function addPerformanceData(data) {
  return request({
    url: '/work/performanceData',
    method: 'post',
    data: data
  })
}

// 修改绩效数据
export function updatePerformanceData(data) {
  return request({
    url: '/work/performanceData',
    method: 'put',
    data: data
  })
}

// 删除绩效数据
export function delPerformanceData(id) {
  return request({
    url: '/work/performanceData/' + id,
    method: 'delete'
  })
}

// 提交绩效数据
export function submitPerformanceData(data) {
  return request({
    url: '/work/performanceData/submit',
    method: 'post',
    data: data
  })
}

// 驳回(作废)绩效数据
export function rejectPerformanceData(data) {
  return request({
    url: '/work/performanceData/reject',
    method: 'post',
    data: data
  })
}

// 同意（发布）绩效数据
export function approvePerformanceData(data) {
  return request({
    url: '/work/performanceData/approve',
    method: 'post',
    data: data
  })
}

// 取消发布绩效数据
export function cancelPublishPerformanceData(data) {
  return request({
    url: '/work/performanceData/cancelPublish',
    method: 'post',
    data: data
  })
}