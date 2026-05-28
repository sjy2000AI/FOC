import request from '@/utils/request'

// 查询流程类型主数据维护列表
export function listFlowtype(query) {
  return request({
    url: '/work/flowtype/list',
    method: 'get',
    params: query
  })
}

// 获取流程类型主数据维护全量数据
export function listAllFlowtype() {
  return request({
    url: '/work/flowtype/listAll',
    method: 'get'
  })
}

// 查询流程类型主数据维护详细
export function getFlowtype(id) {
  return request({
    url: '/work/flowtype/' + id,
    method: 'get'
  })
}

// 新增流程类型主数据维护
export function addFlowtype(data) {
  return request({
    url: '/work/flowtype',
    method: 'post',
    data: data
  })
}

// 修改流程类型主数据维护
export function updateFlowtype(data) {
  return request({
    url: '/work/flowtype',
    method: 'put',
    data: data
  })
}

// 删除流程类型主数据维护
export function delFlowtype(id) {
  return request({
    url: '/work/flowtype/' + id,
    method: 'delete'
  })
}
