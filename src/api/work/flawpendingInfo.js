import request from '@/utils/request'

// 查询瑕疵分析信息列表
export function listFlawpendingInfo(query) {
  return request({
    url: '/work/flawpendingInfo/list',
    method: 'get',
    params: query
  })
}

// 获取瑕疵分析信息全量数据
export function listAllFlawpendingInfo() {
  return request({
    url: '/work/flawpendingInfo/listAll',
    method: 'get'
  })
}

// 查询瑕疵分析信息详细
export function getFlawpendingInfo(id) {
  return request({
    url: '/work/flawpendingInfo/' + id,
    method: 'get'
  })
}

// 新增瑕疵分析信息
export function addFlawpendingInfo(data) {
  return request({
    url: '/work/flawpendingInfo',
    method: 'post',
    data: data
  })
}

// 修改瑕疵分析信息
export function updateFlawpendingInfo(data) {
  return request({
    url: '/work/flawpendingInfo',
    method: 'put',
    data: data
  })
}

// 删除瑕疵分析信息
export function delFlawpendingInfo(id) {
  return request({
    url: '/work/flawpendingInfo/' + id,
    method: 'delete'
  })
}

// 查询瑕疵分析信息详细
export function getFlawpendingInfoByProNum(processNumber) {
  return request({
    url: '/work/flawpendingInfo/processNumber/' + processNumber,
    method: 'get'
  })
}

// 查询瑕疵分析信息详细
export function getFlawpendingInfoByProNumCopy(processNumber) {
  return request({
    url: '/work/flawpendingInfoCopy/processNumber/' + processNumber,
    method: 'get'
  })
}

// 查询质量循环高频瑕疵图表数据
export function getFlawpendingList(query) {
  return request({
    url: '/work/flawpendingInfo/getFlawList',
    method: 'get',
    params: query
  })
}

// 根据流程编号获取第一条瑕疵分析信息的单据类型
export function getFirstDocumentTypeByProcessNumber(processNumber) {
  return request({
    url: '/work/flawpendingInfo/processNumber/' + processNumber + '/firstDocumentType',
    method: 'get'
  })
}
