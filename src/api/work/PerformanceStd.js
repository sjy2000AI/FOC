import request from '@/utils/request'

// 查询标准单设置列表
export function listPerformanceStd(query) {
  return request({
    url: '/work/PerformanceStd/list',
    method: 'get',
    params: query
  })
}

// 获取标准单设置全量数据
export function listAllPerformanceStd() {
  return request({
    url: '/work/PerformanceStd/listAll',
    method: 'get'
  })
}

// 查询标准单设置详细
export function getPerformanceStd(id) {
  return request({
    url: '/work/PerformanceStd/' + id,
    method: 'get'
  })
}

// 新增标准单设置
export function addPerformanceStd(data) {
  return request({
    url: '/work/PerformanceStd',
    method: 'post',
    data: data
  })
}

// 修改标准单设置
export function updatePerformanceStd(data) {
  return request({
    url: '/work/PerformanceStd',
    method: 'put',
    data: data
  })
}

// 删除标准单设置
export function delPerformanceStd(id) {
  return request({
    url: '/work/PerformanceStd/' + id,
    method: 'delete'
  })
}

// 提交标准单和绩效目标数据
export function submitPerformanceData(data) {
  return request({
    url: '/work/PerformanceStd/submit',
    method: 'post',
    data: data
  })
}