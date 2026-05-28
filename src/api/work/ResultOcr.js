import request from '@/utils/request'

// 查询审核结果3.1-ocr主数据列表
export function listResultOcr(query) {
  return request({
    url: '/work/ResultOcr/list',
    method: 'get',
    params: query
  })
}

export function getUrlByImageKey(data) {
  return request({
    url: '/work/ResultOcr/imagekey',
    method: 'post',
    data
  })
}

// 查询审核结果3.1-ocr主数据列表
export function listResultOcrByDocumentNumber(documentNumber, pushTimes) {
  return request({
    url: `/work/ResultOcr/list/${documentNumber}/${pushTimes}`,
    method: 'get'
  })
}

// 查询审核结果3.1-ocr主数据详细
export function getResultOcr(id) {
  return request({
    url: `/work/ResultOcr/${id}`,
    method: 'get'
  })
}

// 新增审核结果3.1-ocr主数据
export function addResultOcr(data) {
  return request({
    url: '/work/ResultOcr',
    method: 'post',
    data
  })
}

// 修改审核结果3.1-ocr主数据
export function updateResultOcr(data) {
  return request({
    url: '/work/ResultOcr',
    method: 'put',
    data
  })
}

// 删除审核结果3.1-ocr主数据
export function delResultOcr(id) {
  return request({
    url: `/work/ResultOcr/${id}`,
    method: 'delete'
  })
}

// 根据指定checkpoint获取与其关联的附件信息
export function getOcrLink(documentNumber, pushTimes, checkpointId) {
  return request({
    url: `/work/link/ocrLink/${documentNumber}/${pushTimes}/${checkpointId}`,
    method: 'get'
  })
}

// 保存附件关联信息
export function saveOcrLink(documentNumber, pushTimes, checkpointId, invoiceNameList) {
  return request({
    url: `/work/link/ocrLink/${documentNumber}/${pushTimes}/${checkpointId}`,
    method: 'post',
    data: invoiceNameList
  })
}
