import request from '@/utils/request'

// 查询SU客服排班列表
export function listSchedule(query) {
  return request({
    url: '/fop-system/schedule/list',
    method: 'get',
    params: query
  })
}

// 获取SU客服排班全量数据
export function listAllSchedule() {
  return request({
    url: '/fop-system/schedule/listAll',
    method: 'get'
  })
}

// 查询SU客服排班详细
export function getSchedule(id) {
  return request({
    url: '/fop-system/schedule/' + id,
    method: 'get'
  })
}

// 新增SU客服排班
export function addSchedule(data) {
  return request({
    url: '/fop-system/schedule',
    method: 'post',
    data: data
  })
}

// 修改SU客服排班
export function updateSchedule(data) {
  return request({
    url: '/fop-system/schedule',
    method: 'put',
    data: data
  })
}

// 删除SU客服排班
export function delSchedule(id) {
  return request({
    url: '/fop-system/schedule/' + id,
    method: 'delete'
  })
}

// 批量排班
export function batchSchedule(data) {
  return request({
    url: '/fop-system/schedule/batch',
    method: 'post',
    data: data
  })
}