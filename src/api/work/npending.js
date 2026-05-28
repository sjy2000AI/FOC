import request from '@/utils/request'

// 查询其他作业代办列表
export function listNpending(query) {
  return request({
    url: '/work/npending/list',
    method: 'get',
    params: query
  })
}

// 查询其他作业代办详细
export function getNpending(id) {
  return request({
    url: `/work/npending/${id}`,
    method: 'get'
  })
}

// 新增其他作业代办
export function addNpending(data) {
  return request({
    url: '/work/npending',
    method: 'post',
    data
  })
}

// 修改其他作业代办
export function updateNpending(data) {
  return request({
    url: '/work/npending',
    method: 'put',
    data
  })
}

// 删除其他作业代办
export function delNpending(id) {
  return request({
    url: `/work/npending/${id}`,
    method: 'delete'
  })
}
