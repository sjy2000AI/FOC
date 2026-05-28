import request from '@/utils/request'

// 查询异常流转节点列表
export function listExcptionTurnoverNode(query) {
  return request({
    url: '/work/ExcptionTurnoverNode/list',
    method: 'get',
    params: query
  })
}

// 获取异常流转节点全量数据
export function listAllExcptionTurnoverNode() {
  return request({
    url: '/work/ExcptionTurnoverNode/listAll',
    method: 'get'
  })
}

// 查询异常流转节点详细
export function getExcptionTurnoverNode(id) {
  return request({
    url: `/work/ExcptionTurnoverNode/${id}`,
    method: 'get'
  })
}

// 新增异常流转节点
export function addExcptionTurnoverNode(data) {
  return request({
    url: '/work/ExcptionTurnoverNode',
    method: 'post',
    data
  })
}

// 修改异常流转节点
export function updateExcptionTurnoverNode(data) {
  return request({
    url: '/work/ExcptionTurnoverNode',
    method: 'put',
    data
  })
}

// 删除异常流转节点
export function delExcptionTurnoverNode(id) {
  return request({
    url: `/work/ExcptionTurnoverNode/${id}`,
    method: 'delete'
  })
}

// 刷新异常流转节点
export function fetchException(data) {
  return request({
    url: '/work/ExcptionTurnoverNode/fetchException',
    method: 'post',
    data
  })
}
