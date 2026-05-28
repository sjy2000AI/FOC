import request from '@/utils/request'

// 查询审批意见-扣分配置列表
export function listApprovalScore(query) {
  return request({
    url: '/work/approvalscore/list',
    method: 'get',
    params: query
  })
}

// 获取全量数据列表
export function listAllApprovalScore() {
  return request({
    url: '/work/approvalscore/listAll',
    method: 'get'
  })
}

// 查询审批意见-扣分配置详细
export function getApprovalScore(id) {
  return request({
    url: `/work/approvalscore/${id}`,
    method: 'get'
  })
}

// 新增审批意见-扣分配置
export function addApprovalScore(data) {
  return request({
    url: '/work/approvalscore',
    method: 'post',
    data
  })
}

// 修改审批意见-扣分配置
export function updateApprovalScore(data) {
  return request({
    url: '/work/approvalscore',
    method: 'put',
    data
  })
}

// 删除审批意见-扣分配置
export function delApprovalScore(id) {
  return request({
    url: `/work/approvalscore/${id}`,
    method: 'delete'
  })
}

export function getBackBigType(backBigType) {
  return request({
    url: '/work/approvalscore/backBigType',
    method: 'get',
    params: backBigType
  })
}
