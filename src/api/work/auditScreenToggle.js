import request from '@/utils/request'

// 查询审核结果界面切换列表
export function listAuditScreenToggle(query) {
  return request({
    url: '/work/auditScreenToggle/list',
    method: 'get',
    params: query
  })
}

// 查询审核结果界面切换详细
export function getAuditScreenToggle(id) {
  return request({
    url: `/work/auditScreenToggle/${id}`,
    method: 'get'
  })
}

// 新增审核结果界面切换
export function addAuditScreenToggle(data) {
  return request({
    url: '/work/auditScreenToggle',
    method: 'post',
    data
  })
}

// 修改审核结果界面切换
export function updateAuditScreenToggle(data) {
  return request({
    url: '/work/auditScreenToggle',
    method: 'put',
    data
  })
}

// 删除审核结果界面切换
export function delAuditScreenToggle(id) {
  return request({
    url: `/work/auditScreenToggle/${id}`,
    method: 'delete'
  })
}
