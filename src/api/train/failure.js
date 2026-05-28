import request from '@/utils/request'

// 查询记账失败列表
export function listFailure(query) {
  return request({
    url: '/train/failure/list',
    method: 'get',
    params: query
  })
}

// 获取记账失败全量数据
export function listAllFailure() {
  return request({
    url: '/train/failure/listAll',
    method: 'get'
  })
}

// 查询记账失败详细
export function getFailure(id) {
  return request({
    url: `/train/failure/${id}`,
    method: 'get'
  })
}

// 新增记账失败
export function addFailure(data) {
  return request({
    url: '/train/failure',
    method: 'post',
    data
  })
}

// 修改记账失败
export function updateFailure(data) {
  return request({
    url: '/train/failure',
    method: 'put',
    data
  })
}

// 删除记账失败
export function delFailure(id) {
  return request({
    url: `/train/failure/${id}`,
    method: 'delete'
  })
}
