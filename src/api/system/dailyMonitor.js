import request from '@/utils/request'

// 查询日检查项清单列表
export function listDailyMonitor(query) {
  return request({
    url: '/fop-system/dailyMonitor/list',
    method: 'get',
    params: query
  })
}

// 获取日检查项清单全量数据
export function listAllDailyMonitor() {
  return request({
    url: '/fop-system/dailyMonitor/listAll',
    method: 'get'
  })
}

// 查询日检查项清单详细
export function getDailyMonitor(projectId) {
  return request({
    url: '/fop-system/dailyMonitor/' + projectId,
    method: 'get'
  })
}

// 新增日检查项清单
export function addDailyMonitor(data) {
  return request({
    url: '/fop-system/dailyMonitor',
    method: 'post',
    data: data
  })
}

// 修改日检查项清单
export function updateDailyMonitor(data) {
  return request({
    url: '/fop-system/dailyMonitor',
    method: 'put',
    data: data
  })
}

// 删除日检查项清单
export function delDailyMonitor(projectId) {
  return request({
    url: '/fop-system/dailyMonitor/' + projectId,
    method: 'delete'
  })
}
