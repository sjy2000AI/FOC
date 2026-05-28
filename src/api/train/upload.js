import request from '@/utils/request'

// 查询培训记录列表
export function listUpload(query) {
  return request({
    url: '/train/upload/list',
    method: 'get',
    params: query
  })
}

// 获取培训记录全量数据
export function listAllUpload() {
  return request({
    url: '/train/upload/listAll',
    method: 'get'
  })
}

// 查询培训记录详细
export function getUpload(id) {
  return request({
    url: '/train/upload/' + id,
    method: 'get'
  })
}

// 新增培训记录
export function addUpload(data) {
  return request({
    url: '/train/upload',
    method: 'post',
    data: data
  })
}

// 修改培训记录
export function updateUpload(data) {
  return request({
    url: '/train/upload',
    method: 'put',
    data: data
  })
}

// 删除培训记录
export function delUpload(id) {
  return request({
    url: '/train/upload/' + id,
    method: 'delete'
  })
}

export function sendDate(data) {
  return request({
    url: '/train/upload/sendDate',
    method: 'post',
    data
  })
}