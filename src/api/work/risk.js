import request from '@/utils/request'

// 查询单据风险等级列表
export function listRisk(query) {
  return request({
    url: '/work/risk/list',
    method: 'get',
    params: query
  })
}

// 查询单据风险等级详细
export function getRisk(id) {
  return request({
    url: `/work/risk/${id}`,
    method: 'get'
  })
}

// 新增单据风险等级
export function addRisk(data) {
  return request({
    url: '/work/risk',
    method: 'post',
    data
  })
}

// 修改单据风险等级
export function updateRisk(data) {
  return request({
    url: '/work/risk',
    method: 'put',
    data
  })
}

// 删除单据风险等级
export function delRisk(id) {
  return request({
    url: `/work/risk/${id}`,
    method: 'delete'
  })
}
