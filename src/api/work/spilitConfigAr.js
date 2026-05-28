import request from '@/utils/request'

// 查询AR单据分单规则配置列表
export function listSpilitConfigAr(query) {
  return request({
    url: '/work/spilitConfigAr/list',
    method: 'get',
    params: query
  })
}

// 获取AR单据分单规则配置全量数据
export function listAllSpilitConfigAr() {
  return request({
    url: '/work/spilitConfigAr/listAll',
    method: 'get'
  })
}

// 查询AR单据分单规则配置详细
export function getSpilitConfigAr(id) {
  return request({
    url: '/work/spilitConfigAr/' + id,
    method: 'get'
  })
}

// 新增AR单据分单规则配置
export function addSpilitConfigAr(data) {
  return request({
    url: '/work/spilitConfigAr',
    method: 'post',
    data: data
  })
}

// 修改AR单据分单规则配置
export function updateSpilitConfigAr(data) {
  return request({
    url: '/work/spilitConfigAr',
    method: 'put',
    data: data
  })
}

// 删除AR单据分单规则配置
export function delSpilitConfigAr(id) {
  return request({
    url: '/work/spilitConfigAr/' + id,
    method: 'delete'
  })
}

// 获取AR单据分单规则配置全量数据
export function listDropList() {
  return request({
    url: '/work/spilitConfigAr/listDropList',
    method: 'get'
  })
}

// 根据集团和系统代码获取客户列表
export function getClientListByGroupAndSystem(query) {
  return request({
    url: '/work/spilitConfigAr/getClientList',
    method: 'get',
    params: query
  })
}