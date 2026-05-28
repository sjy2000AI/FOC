import request from '@/utils/request'

// 查询EPM作业代办审批记录列表
export function listEpmpendingTurnover(query) {
  return request({
    url: '/work/EpmpendingTurnover/list',
    method: 'get',
    params: query
  })
}

// 查询EPM作业代办审批记录详细
export function getEpmpendingTurnover(id) {
  return request({
    url: `/work/EpmpendingTurnover/${id}`,
    method: 'get'
  })
}

// 新增EPM作业代办审批记录
export function addEpmpendingTurnover(data) {
  return request({
    url: '/work/EpmpendingTurnover',
    method: 'post',
    data
  })
}

// 修改EPM作业代办审批记录
export function updateEpmpendingTurnover(data) {
  return request({
    url: '/work/EpmpendingTurnover',
    method: 'put',
    data
  })
}

// 删除EPM作业代办审批记录
export function delEpmpendingTurnover(id) {
  return request({
    url: `/work/EpmpendingTurnover/${id}`,
    method: 'delete'
  })
}

// 根据documentNumber查询流转记录
export function getTurnOverByDocumentNumber(documentNumber, pushTimes, isFomPool) {
  return request({
    url: `/work/EpmpendingTurnover/documentNumber/${documentNumber}/${pushTimes}/${isFomPool}`,
    method: 'get'
  })
}
