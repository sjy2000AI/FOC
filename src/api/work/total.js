import request from '@/utils/request'

// 查询待办汇总列表
export function listTotal(query) {
  return request({
    url: '/work/total/list',
    method: 'get',
    params: query
  })
}

// 查询待办汇总详细
export function getTotal(id) {
  return request({
    url: `/work/total/${id}`,
    method: 'get'
  })
}

// 新增待办汇总
export function addTotal(data) {
  return request({
    url: '/work/total',
    method: 'post',
    data
  })
}

// 修改待办汇总
export function updateTotal(data) {
  return request({
    url: '/work/total',
    method: 'put',
    data
  })
}

// 删除待办汇总
export function delTotal(id) {
  return request({
    url: `/work/total/${id}`,
    method: 'delete'
  })
}

// 查询待办工单-评分
export function getWorkRateList(id) {
  return request({
    url: `/work/workRate/${id}`,
    method: 'get'
  })
}

// 增加待办工单-评分
export function addWorkRate(id, score, judge) {
  return request({
    url: `/work/workRate/${id}/${score}/${judge}`,
    method: 'post'
  })
}

// 批量删除待办工单-评分
export function delWorkRateIds(id) {
  return request({
    url: `/work/workRate/${id}`,
    method: 'delete'
  })
}

// 一键汇报待办
export function oneClickReportingTotal() {
  return request({
    url: '/work/total/report',
    method: 'post'
  })
}

export function filedownload(data) {
  return request({
    url: '/file/aws-s3/download',
    responseType: 'blob',
    method: 'post',
    data
  })
}
