import request from '@/utils/request'

// 查询岗位描述列表
export function listDesc(query) {
  return request({
    url: '/work/desc/list',
    method: 'get',
    params: query
  })
}

// 查询岗位描述列表
export function permitli() {
    return request({
        url: '/work/desc/permitli',
        method: 'get',
    })
}
// 获取全量
export function listAllDesc() {
  return request({
    url: '/work/desc/listAll',
    method: 'get'
  })
}

// 查询岗位描述详细
export function getDesc(id) {
  return request({
    url: `/work/desc/${id}`,
    method: 'get'
  })
}

// 新增岗位描述
export function addDesc(data) {
  return request({
    url: '/work/desc',
    method: 'post',
    data
  })
}

// 修改岗位描述
export function updateDesc(data) {
  return request({
    url: '/work/desc',
    method: 'put',
    data
  })
}

// 删除岗位描述
export function delDesc(id) {
  return request({
    url: `/work/desc/${id}`,
    method: 'delete'
  })
}
