import request from '@/utils/request'

// 查询我的发起列表
export function listCreate(query) {
  return request({
    url: '/work/create/list',
    method: 'get',
    params: query
  })
}

// 查询我的发起详细
export function getCreate(id) {
  return request({
    url: `/work/create/${id}`,
    method: 'get'
  })
}

// 新增我的发起
export function addCreate(data) {
  return request({
    url: '/work/create',
    method: 'post',
    data
  })
}

// 修改我的发起
export function updateCreate(data) {
  return request({
    url: '/work/create',
    method: 'put',
    data
  })
}

// 删除我的发起
export function delCreate(id) {
  return request({
    url: `/work/create/${id}`,
    method: 'delete'
  })
}
