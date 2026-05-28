import request from '@/utils/request'

// 查询培训评估统计信息列表
export function listAttendInfo(query) {
  return request({
    url: '/train/attendInfo/list',
    method: 'get',
    params: query
  })
}

// 获取培训评估统计信息全量数据
export function listAllAttendInfo() {
  return request({
    url: '/train/attendInfo/listAll',
    method: 'get'
  })
}

// 查询培训评估统计信息详细
export function getAttendInfo(id) {
  return request({
    url: '/train/attendInfo/' + id,
    method: 'get'
  })
}

// 新增培训评估统计信息
export function addAttendInfo(data) {
  return request({
    url: '/train/attendInfo',
    method: 'post',
    data: data
  })
}

// 修改培训评估统计信息
export function updateAttendInfo(data) {
  return request({
    url: '/train/attendInfo',
    method: 'put',
    data: data
  })
}

// 删除培训评估统计信息
export function delAttendInfo(id) {
  return request({
    url: '/train/attendInfo/' + id,
    method: 'delete'
  })
}
