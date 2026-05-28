import request from '@/utils/request'

// 查询我的待办列表
export function listWorklist(query) {
  return request({
    url: '/work/worklist/list',
    method: 'get',
    params: query
  })
}

// 查询我的待办详细
export function getWorklist(id) {
  return request({
    url: `/work/worklist/${id}`,
    method: 'get'
  })
}

// 新增我的待办
export function addWorklist(data) {
  return request({
    url: '/work/worklist',
    method: 'post',
    data
  })
}

// 修改我的待办
export function updateWorklist(data) {
  return request({
    url: '/work/worklist',
    method: 'put',
    data
  })
}

// 删除我的待办
export function delWorklist(id) {
  return request({
    url: `/work/worklist/${id}`,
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
export function addWorkRate(id, score) {
  return request({
    url: `/work/workRate/${id}/${score}`,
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
