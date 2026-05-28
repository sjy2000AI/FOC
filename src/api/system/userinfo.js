import request from '@/utils/request'

// 查询个人电子档案列表
export function listUserinfo(query) {
  return request({
    url: '/fop-system/userinfo/list',
    method: 'get',
    params: query
  })
}

// 获取个人电子档案全量数据
export function listAllUserinfo() {
  return request({
    url: '/fop-system/userinfo/listAll',
    method: 'get'
  })
}

// 查询个人电子档案详细
export function getUserinfo(id) {
  return request({
    url: `/fop-system/userinfo/${id}`,
    method: 'get'
  })
}

// 新增个人电子档案
export function addUserinfo(data) {
  return request({
    url: '/fop-system/userinfo',
    method: 'post',
    data
  })
}

// 修改个人电子档案
export function updateUserinfo(data) {
  return request({
    url: '/fop-system/userinfo',
    method: 'put',
    data
  })
}

// 删除个人电子档案
export function delUserinfo(id) {
  return request({
    url: `/fop-system/userinfo/${id}`,
    method: 'delete'
  })
}

export function fileAdd(data) {
  return request({
    url: '/fop-system/userinfo/fileAdd',
    method: 'post',
    data
  })
}
