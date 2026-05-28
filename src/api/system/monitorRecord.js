import request from '@/utils/request'

// 查询项目监控日志列表
export function listMonitorRecord(query) {
  return request({
    url: '/fop-system/monitorRecord/list',
    method: 'get',
    params: query
  })
}

// 获取项目监控日志全量数据
export function listAllMonitorRecord() {
  return request({
    url: '/fop-system/monitorRecord/listAll',
    method: 'get'
  })
}

// 查询项目监控日志详细
export function getMonitorRecord(id) {
  return request({
    url: '/fop-system/monitorRecord/' + id,
    method: 'get'
  })
}

// 新增项目监控日志
export function addMonitorRecord(data) {
  return request({
    url: '/fop-system/monitorRecord',
    method: 'post',
    data: data
  })
}

// 修改项目监控日志
export function updateMonitorRecord(data) {
  return request({
    url: '/fop-system/monitorRecord',
    method: 'put',
    data: data
  })
}

// 删除项目监控日志
export function delMonitorRecord(id) {
  return request({
    url: '/fop-system/monitorRecord/' + id,
    method: 'delete'
  })
}
