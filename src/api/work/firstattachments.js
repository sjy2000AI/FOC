import request from '@/utils/request'

// 查询审核岗第一次申诉附件列表
export function listFirstattachments(query) {
  return request({
    url: '/work/firstattachments/list',
    method: 'get',
    params: query
  })
}

// 获取审核岗第一次申诉附件全量数据
export function listAllFirstattachments() {
  return request({
    url: '/work/firstattachments/listAll',
    method: 'get'
  })
}

// 查询审核岗第一次申诉附件详细
export function getFirstattachments(id) {
  return request({
    url: `/work/firstattachments/${id}`,
    method: 'get'
  })
}

// 新增审核岗第一次申诉附件
export function addFirstattachments(data) {
  return request({
    url: '/work/firstattachments',
    method: 'post',
    data
  })
}

// 修改审核岗第一次申诉附件
export function updateFirstattachments(data) {
  return request({
    url: '/work/firstattachments',
    method: 'put',
    data
  })
}

// 删除审核岗第一次申诉附件
export function delFirstattachments(id) {
  return request({
    url: `/work/firstattachments/${id}`,
    method: 'delete'
  })
}

// 删除审核岗第一次申诉附件（实际）
export function delFirstattachmentsCopy(id) {
  return request({
    url: `/work/flawpendingFirstCopy/${id}`,
    method: 'delete'
  })
}

// 暂存方法
export function saveFirstAttachments(data) {
  return request({
    url: '/work/firstattachments/save',
    method: 'post',
    data
  })
}

// 暂存方法（实际）
export function saveFirstAttachmentsCopy(data) {
  return request({
    url: '/work/flawpendingFirstCopy/save',
    method: 'post',
    data
  })
}

// 获取附件列表
export function getAttachments(processNumber) {
  return request({
    url: '/work/firstattachments/getAttachments',
    method: 'get',
    params: { processNumber }
  })
}

// 获取附件列表（实际）
export function getAttachmentsCopy(processNumber) {
  return request({
    url: '/work/flawpendingFirstCopy/getAttachments',
    method: 'get',
    params: { processNumber }
  })
}


