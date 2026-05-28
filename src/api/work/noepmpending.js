import request from '@/utils/request'

// 查询非作业代办列表
export function listNoepmpending(query) {
  return request({
    url: '/work/noepmpending/list',
    method: 'get',
    params: query
  })
}

// 查询非作业代办详细
export function getNoepmpending(id) {
  return request({
    url: `/work/noepmpending/${id}`,
    method: 'get'
  })
}

// 新增非作业代办
export function addNoepmpending(data) {
  return request({
    url: '/work/noepmpending',
    method: 'post',
    data
  })
}

// 修改非作业代办
export function updateNoepmpending(data) {
  return request({
    url: '/work/noepmpending',
    method: 'put',
    data
  })
}

// 删除非作业代办
export function delNoepmpending(id) {
  return request({
    url: `/work/noepmpending/${id}`,
    method: 'delete'
  })
}
