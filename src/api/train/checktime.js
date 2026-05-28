import request from '@/utils/request'

// 查询checktime列表
export function listChecktime(query) {
  return request({
    url: '/train/trainChecktime/list',
    method: 'get',
    params: query
  })
}

// 获取checktime全量数据
export function listAllChecktime() {
  return request({
    url: '/train/trainChecktime/listAll',
    method: 'get'
  })
}

// 查询checktime详细
export function getChecktime(id) {
  return request({
    url: `/train/trainChecktime/${id}`,
    method: 'get'
  })
}

// 新增checktime
export function addChecktime(data) {
  return request({
    url: '/train/trainChecktime',
    method: 'post',
    data
  })
}

// 修改checktime
export function updateChecktime(data) {
  return request({
    url: '/train/trainChecktime',
    method: 'put',
    data
  })
}

// 删除checktime
export function delChecktime(id) {
  return request({
    url: `/train/trainChecktime/${id}`,
    method: 'delete'
  })
}

export function getDataDate(startDate, endDate) {
  return request({
    url: `/train/trainChecktime/getDateData?startDate=${startDate}&endDate=${endDate}`,
    method: 'get'
  })
}

// 查询checktime列表
export function listMyChecktime(query) {
  return request({
    url: '/train/trainChecktime/mylist',
    method: 'get',
    params: query
  })
}
