import request from '@/utils/request'

// 查询绩效指模块主数据配置列表
export function listPerformanceConfig(query) {
  return request({
    url: '/work/performanceConfig/list',
    method: 'get',
    params: query
  })
}

// 获取绩效指模块主数据配置全量数据
export function listAllPerformanceConfig() {
  return request({
    url: '/work/performanceConfig/listAll',
    method: 'get'
  })
}

// 获取绩效指模块主数据配置全量数据
export function listDictType(deptId) {
  return request({
    url: '/work/performanceConfig/type',
    method: 'get',
    params: { deptId }
  })
}

// 获取绩效指模块主数据配置全量数据
export function listTitle() {
  return request({
    url: '/work/performanceConfig/title',
    method: 'get'
  })
}

// 查询绩效指模块主数据配置详细
export function getPerformanceConfig(id) {
  return request({
    url: '/work/performanceConfig/' + id,
    method: 'get'
  })
}

// 新增绩效指模块主数据配置
export function addPerformanceConfig(data) {
  return request({
    url: '/work/performanceConfig',
    method: 'post',
    data: data
  })
}

// 修改绩效指模块主数据配置
export function updatePerformanceConfig(data) {
  return request({
    url: '/work/performanceConfig',
    method: 'put',
    data: data
  })
}

// 删除绩效指模块主数据配置
export function delPerformanceConfig(id) {
  return request({
    url: '/work/performanceConfig/' + id,
    method: 'delete'
  })
}
