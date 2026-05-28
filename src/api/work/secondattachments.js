import request from '@/utils/request'

// 查询审核岗二次申诉附件列表
export function listSecondattachments(query) {
  return request({
    url: '/work/secondattachments/list',
    method: 'get',
    params: query
  })
}

// 获取审核岗二次申诉附件全量数据
export function listAllSecondattachments() {
  return request({
    url: '/work/secondattachments/listAll',
    method: 'get'
  })
}

// 查询审核岗二次申诉附件详细
export function getSecondattachments(id) {
  return request({
    url: '/work/secondattachments/' + id,
    method: 'get'
  })
}

// 新增审核岗二次申诉附件
export function addSecondattachments(data) {
  return request({
    url: '/work/secondattachments',
    method: 'post',
    data: data
  })
}

// 修改审核岗二次申诉附件
export function updateSecondattachments(data) {
  return request({
    url: '/work/secondattachments',
    method: 'put',
    data: data
  })
}

// 删除审核岗二次申诉附件
export function delSecondattachments(id) {
  return request({
    url: '/work/secondattachments/' + id,
    method: 'delete'
  })
}

// 暂存方法
export function saveSecondAttachments(data) {
  return request({
    url: '/work/secondattachments/save',
    method: 'post',
    data
  })
}

// 获取附件列表
export function getSecondAttachments(processNumber) {
  return request({
    url: '/work/secondattachments/getAttachments',
    method: 'get',
    params: { processNumber }
  })
}

// 删除审核岗二次申诉附件
export function delSecondattachmentsCopy(id) {
  return request({
    url: '/work/flawpendingSecondCopy/' + id,
    method: 'delete'
  })
}

// 暂存方法
export function saveSecondAttachmentsCopy(data) {
  return request({
    url: '/work/flawpendingSecondCopy/save',
    method: 'post',
    data
  })
}

// 获取附件列表
export function getSecondAttachmentsCopy(processNumber) {
  return request({
    url: '/work/flawpendingSecondCopy/getAttachments',
    method: 'get',
    params: { processNumber }
  })
}