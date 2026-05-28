import request from '@/utils/request'

// 查询智能审核字段描述映射列表
export function listAuditreflect(query) {
  return request({
    url: '/work/auditreflect/list',
    method: 'get',
    params: query
  })
}

// 获取智能审核字段描述映射全量数据
export function listAllAuditreflect() {
  return request({
    url: '/work/auditreflect/listAll',
    method: 'get'
  })
}

// 查询智能审核字段描述映射详细
export function getAuditreflect(id) {
  return request({
    url: `/work/auditreflect/${id}`,
    method: 'get'
  })
}

// 新增智能审核字段描述映射
export function addAuditreflect(data) {
  return request({
    url: '/work/auditreflect',
    method: 'post',
    data
  })
}

// 修改智能审核字段描述映射
export function updateAuditreflect(data) {
  return request({
    url: '/work/auditreflect',
    method: 'put',
    data
  })
}

// 删除智能审核字段描述映射
export function delAuditreflect(id) {
  return request({
    url: `/work/auditreflect/${id}`,
    method: 'delete'
  })
}

// 清理pathvalue数据
export function clearData(data) {
  return request({
    url: `/work/auditreflect/clear`,
    method: 'post',
    data
  })
}
