import request from '@/utils/request'

// 查询taskPoolView列表
export function listTaskpoolview(query) {
  return request({
    url: '/fop-work/taskpoolview/list',
    method: 'get',
    params: query
  })
}

// 获取taskPoolView全量数据
export function listAllTaskpoolview() {
  return request({
    url: '/fop-work/taskpoolview/listAll',
    method: 'get'
  })
}

// 查询taskPoolView详细
export function getTaskpoolview(id) {
  return request({
    url: '/fop-work/taskpoolview/' + id,
    method: 'get'
  })
}

// 新增taskPoolView
export function addTaskpoolview(data) {
  return request({
    url: '/fop-work/taskpoolview',
    method: 'post',
    data: data
  })
}

// 修改taskPoolView
export function updateTaskpoolview(data) {
  return request({
    url: '/fop-work/taskpoolview',
    method: 'put',
    data: data
  })
}

// 删除taskPoolView
export function delTaskpoolview(id) {
  return request({
    url: '/fop-work/taskpoolview/' + id,
    method: 'delete'
  })
}
