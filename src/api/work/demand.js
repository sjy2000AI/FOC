import request from '@/utils/request'

// 查询我的需求列表
export function listDemand(query) {
  return request({
    url: '/work/demand/list',
    method: 'get',
    params: query
  })
}

// 查询我的需求详细
export function getDemand(id) {
  return request({
    url: `/work/demand/${id}`,
    method: 'get'
  })
}

// 新增我的需求
export function addDemand(data) {
  return request({
    url: '/work/demand',
    method: 'post',
    data
  })
}

// 修改我的需求
export function updateDemand(data) {
  return request({
    url: '/work/demand',
    method: 'put',
    data
  })
}

// 删除我的需求
export function delDemand(id) {
  return request({
    url: `/work/demand/${id}`,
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

export function filedownload(data) {
  return request({
    url: '/file/aws-s3/download',
    responseType: 'blob',
    method: 'post',
    data
  })
}
