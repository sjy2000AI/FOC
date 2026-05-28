import request from '@/utils/request'

// 查询审核结果-单据头信息列表
export function listDocumentAuditResultHeader(query) {
  return request({
    url: '/work/ResultHeader/list',
    method: 'get',
    params: query
  })
}

export function getByDocumentId(documentNumber, pushTimes) {
  return request({
    url: `/work/ResultHeader/byDocumentId/${documentNumber}/${pushTimes}`,
    method: 'get'
  })
}

// 查询审核结果-单据头信息详细
export function getDocumentAuditResultHeader(id) {
  return request({
    url: `/work/ResultHeader/${id}`,
    method: 'get'
  })
}

// 新增审核结果-单据头信息
export function addDocumentAuditResultHeader(data) {
  return request({
    url: '/work/ResultHeader',
    method: 'post',
    data
  })
}

// 修改审核结果-单据头信息
export function updateDocumentAuditResultHeader(data) {
  return request({
    url: '/work/ResultHeader',
    method: 'put',
    data
  })
}

// 删除审核结果-单据头信息
export function delDocumentAuditResultHeader(id) {
  return request({
    url: `/work/ResultHeader/${id}`,
    method: 'delete'
  })
}

// 查询审核结果2.1-校验点列表
export function listResultExpenselineCheckpoint(query, isAllQuery) {
  return request({
    url: `/work/ResultExpenselineCheckpoint/list/${isAllQuery}`,
    method: 'get',
    params: query
  })
}

// 查询审核结果2.1-校验点列表
export function listCheckpointTurnover(query) {
  return request({
    url: `/work/ResultExpenselineCheckpoint/allTurnover`,
    method: 'get',
    params: query
  })
}

// 查询审核结果2.1-校验点详细
export function getResultExpenselineCheckpoint(id) {
  return request({
    url: `/work/ResultExpenselineCheckpoint/${id}`,
    method: 'get'
  })
}

// 新增审核结果2.1-校验点
export function addResultExpenselineCheckpoint(data) {
  return request({
    url: '/work/ResultExpenselineCheckpoint',
    method: 'post',
    data
  })
}

// 修改审核结果2.1-校验点
export function updateResultExpenselineCheckpoint(data) {
  return request({
    url: '/work/ResultExpenselineCheckpoint',
    method: 'put',
    data
  })
}

// 批量保存
export function updateResultExpenselineCheckpointBatch(data) {
  return request({
    url: '/work/ResultExpenselineCheckpoint/batch',
    method: 'put',
    data
  })
}

// 批量暂存
export function updateResultExpenselineCheckpointBatchTemp(data) {
  return request({
    url: '/work/ResultExpenselineCheckpoint/batch/temp',
    method: 'put',
    data
  })
}

// 删除审核结果2.1-校验点
export function delResultExpenselineCheckpoint(id) {
  return request({
    url: `/work/ResultExpenselineCheckpoint/${id}`,
    method: 'delete'
  })
}
