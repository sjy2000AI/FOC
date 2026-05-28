import request from '@/utils/request'

// 查询绩效指标配置列表
export function listPerformanceMark(query) {
  return request({
    url: '/work/performanceMark/list',
    method: 'get',
    params: query
  })
}
// 查询绩效指标配置列表
export function listPerformanceMarkNo(query) {
  return request({
    url: '/work/performanceMark/listNo',
    method: 'get',
    params: query
  })
}

// 获取绩效指标配置全量数据
export function listAllPerformanceMark() {
  return request({
    url: '/work/performanceMark/listAll',
    method: 'get'
  })
}

// 查询绩效指标配置详细
export function getPerformanceMark(id) {
  return request({
    url: '/work/performanceMark/' + id,
    method: 'get'
  })
}

// 暂存绩效指标配置
export function addPerformanceMarkNow(data) {
  return request({
    url: '/work/performanceMark/now',
    method: 'post',
    data: data
  })
}

// 新增绩效指标配置
export function addPerformanceMark(data) {
  return request({
    url: '/work/performanceMark',
    method: 'post',
    data: data
  })
}

// 修改绩效指标配置
export function updatePerformanceMark(data) {
  return request({
    url: '/work/performanceMark',
    method: 'put',
    data: data
  })
}

// 取消发布绩效指标配置
export function cancelPerformanceMark(data) {
  return request({
    url: '/work/performanceMark/cancel',
    method: 'put',
    data: data
  })
}


// 删除绩效指标配置
export function delPerformanceMark(id) {
  return request({
    url: '/work/performanceMark/' + id,
    method: 'delete'
  })
}

// 新增绩效指标配置
export function refreshPerformanceMark() {
  return request({
    url: '/work/performanceMark/refresh',
    method: 'post'
  })
}
