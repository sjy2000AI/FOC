import request from '@/utils/request'

// 查询审批意见-流程配置列表
export function listApprovalFlow(query) {
  return request({
    url: '/work/ApprovalFlow/list',
    method: 'get',
    params: query
  })
}

// 查询审批意见-流程配置详细
export function getApprovalFlow(id) {
  return request({
    url: `/work/ApprovalFlow/${id}`,
    method: 'get'
  })
}

// 新增审批意见-流程配置
export function addApprovalFlow(data) {
  return request({
    url: '/work/ApprovalFlow',
    method: 'post',
    data
  })
}

// 修改审批意见-流程配置
export function updateApprovalFlow(data) {
  return request({
    url: '/work/ApprovalFlow',
    method: 'put',
    data
  })
}

// 删除审批意见-流程配置
export function delApprovalFlow(id) {
  return request({
    url: `/work/ApprovalFlow/${id}`,
    method: 'delete'
  })
}

// 删除审批意见-流程配置
export function deldelApprovalFlow(approvalOpinionCode) {
    return request({
        url: `/work/ApprovalFlow/flow/${approvalOpinionCode}`,
        method: 'delete'
    })
}

// 获取下拉列表的初始化信息
export function getPassBackDrop(documentNumber) {
  return request({
    url: '/work/ApprovalFlow/passBackDrop',
    method: 'get',
    params: documentNumber
  })
}

export function getPassBack(documentNumber) {
  return request({
    url: '/work/ApprovalFlow/passBack',
    method: 'get',
    params: documentNumber
  })
}