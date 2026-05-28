import request from '@/utils/request'

// 查询培训签到信息列表
export function listAttendUser(query) {
  return request({
    url: '/train/attendUser/list',
    method: 'get',
    params: query
  })
}

// 获取培训签到信息全量数据
export function listAllAttendUser() {
  return request({
    url: '/train/attendUser/listAll',
    method: 'get'
  })
}

// 查询培训签到信息详细
export function getAttendUser(id) {
  return request({
    url: '/train/attendUser/' + id,
    method: 'get'
  })
}

// 新增培训签到信息
export function addAttendUser(data) {
  return request({
    url: '/train/attendUser',
    method: 'post',
    data: data
  })
}

// 修改培训签到信息
export function updateAttendUser(data) {
  return request({
    url: '/train/attendUser',
    method: 'put',
    data: data
  })
}

// 删除培训签到信息
export function delAttendUser(id) {
  return request({
    url: '/train/attendUser/' + id,
    method: 'delete'
  })
}
