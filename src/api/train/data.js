import request from '@/utils/request'

// 查询共享中心课程主数据列表
export function listData(query) {
  return request({
    url: '/train/courseMainData/list',
    method: 'get',
    params: query
  })
}

// 获取共享中心课程主数据全量数据
export function listAllData() {
  return request({
    url: '/train/courseMainData/listAll',
    method: 'get'
  })
}

// 查询共享中心课程主数据详细
export function getData(id) {
  return request({
    url: `/train/courseMainData/${id}`,
    method: 'get'
  })
}

// 新增共享中心课程主数据
export function addData(data) {
  return request({
    url: '/train/courseMainData',
    method: 'post',
    data
  })
}

// 修改共享中心课程主数据
export function updateData(data) {
  return request({
    url: '/train/courseMainData',
    method: 'put',
    data
  })
}

// 删除共享中心课程主数据
export function delData(id) {
  return request({
    url: `/train/courseMainData/${id}`,
    method: 'delete'
  })
}

// 获取课程-部门List
export function getAllCategory() {
  return request({
    url: `/train/courseMainData/allCategory`,
    method: 'get'
  })
}
