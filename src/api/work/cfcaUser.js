import request from '@/utils/request'

// 查询支付安全用户列表
export function listCfcaUser(query) {
  return request({
    url: '/work/cfcaUser/list',
    method: 'get',
    params: query
  })
}

// 获取支付安全用户全量数据
export function listAllCfcaUser() {
  return request({
    url: '/work/cfcaUser/listAll',
    method: 'get'
  })
}

// 查询支付安全用户详细
export function getCfcaUser(id) {
  return request({
    url: '/work/cfcaUser/' + id,
    method: 'get'
  })
}

// 新增支付安全用户
export function addCfcaUser(data) {
  return request({
    url: '/work/cfcaUser',
    method: 'post',
    data: data
  })
}

// 修改支付安全用户
export function updateCfcaUser(data) {
  return request({
    url: '/work/cfcaUser',
    method: 'put',
    data: data
  })
}

// 删除支付安全用户
export function delCfcaUser(id) {
  return request({
    url: '/work/cfcaUser/' + id,
    method: 'delete'
  })
}
