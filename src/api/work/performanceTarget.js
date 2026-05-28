import request from '@/utils/request'

// 查询绩效目标管理列表
export function listPerformanceTarget(query) {
  return request({
    url: '/work/performanceTarget/list',
    method: 'get',
    params: query
  })
}

// 获取绩效目标管理全量数据
export function listAllPerformanceTarget() {
  return request({
    url: '/work/performanceTarget/listAll',
    method: 'get'
  })
}

// 查询绩效目标管理详细
export function getPerformanceTarget(id) {
  return request({
    url: '/work/performanceTarget/' + id,
    method: 'get'
  })
}

// 新增绩效目标管理
export function addPerformanceTarget(data) {
  return request({
    url: '/work/performanceTarget',
    method: 'post',
    data: data
  })
}

// 修改绩效目标管理
export function updatePerformanceTarget(data) {
  return request({
    url: '/work/performanceTarget',
    method: 'put',
    data: data
  })
}

// 删除绩效目标管理
export function delPerformanceTarget(id) {
  return request({
    url: '/work/performanceTarget/' + id,
    method: 'delete'
  })
}
