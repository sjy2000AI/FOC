import request from '@/utils/request'

// 查询培训测试成绩列表
export function listAttendScore(query) {
  return request({
    url: '/train/attendScore/list',
    method: 'get',
    params: query
  })
}

// 获取培训测试成绩全量数据
export function listAllAttendScore() {
  return request({
    url: '/train/attendScore/listAll',
    method: 'get'
  })
}

// 查询培训测试成绩详细
export function getAttendScore(id) {
  return request({
    url: '/train/attendScore/' + id,
    method: 'get'
  })
}

// 新增培训测试成绩
export function addAttendScore(data) {
  return request({
    url: '/train/attendScore',
    method: 'post',
    data: data
  })
}

// 修改培训测试成绩
export function updateAttendScore(data) {
  return request({
    url: '/train/attendScore',
    method: 'put',
    data: data
  })
}

// 删除培训测试成绩
export function delAttendScore(id) {
  return request({
    url: '/train/attendScore/' + id,
    method: 'delete'
  })
}
