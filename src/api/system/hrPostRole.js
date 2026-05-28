import request from '@/utils/request'

// 查询岗位角色映射列表
export function listHrPostRole(query) {
  return request({
    url: '/fop-system/hrPostRole/list',
    method: 'get',
    params: query
  })
}

// 获取岗位角色映射全量数据
export function listAllHrPostRole() {
  return request({
    url: '/fop-system/hrPostRole/listAll',
    method: 'get'
  })
}

// 查询岗位角色映射详细
export function getHrPostRole(id) {
  return request({
    url: '/fop-system/hrPostRole/' + id,
    method: 'get'
  })
}

// 新增岗位角色映射
export function addHrPostRole(data) {
  return request({
    url: '/fop-system/hrPostRole',
    method: 'post',
    data: data
  })
}

// 修改岗位角色映射
export function updateHrPostRole(data) {
  return request({
    url: '/fop-system/hrPostRole',
    method: 'put',
    data: data
  })
}

// 删除岗位角色映射
export function delHrPostRole(id) {
  return request({
    url: '/fop-system/hrPostRole/' + id,
    method: 'delete'
  })
}
