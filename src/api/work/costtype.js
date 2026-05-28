import request from '@/utils/request'

// 查询费用小类主数据维护列表
export function listCosttype(query) {
  return request({
    url: '/work/costtype/list',
    method: 'get',
    params: query
  })
}

// 获取费用小类主数据维护全量数据
export function listAllCosttype() {
  return request({
    url: '/work/costtype/listAll',
    method: 'get'
  })
}

// 查询费用小类主数据维护详细
export function getCosttype(id) {
  return request({
    url: '/work/costtype/' + id,
    method: 'get'
  })
}

// 新增费用小类主数据维护
export function addCosttype(data) {
  return request({
    url: '/work/costtype',
    method: 'post',
    data: data
  })
}

// 修改费用小类主数据维护
export function updateCosttype(data) {
  return request({
    url: '/work/costtype',
    method: 'put',
    data: data
  })
}

// 删除费用小类主数据维护
export function delCosttype(id) {
  return request({
    url: '/work/costtype/' + id,
    method: 'delete'
  })
}
