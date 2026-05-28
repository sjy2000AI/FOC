import request from '@/utils/request'

// 查询EPM作业代办审批记录列表
export function listTurnover(query) {
  return request({
    url: '/work/EpmpendingTurnover/list',
    method: 'get',
    params: query
  })
}

// 查询EPM作业代办审批记录列表
export function listTurnoverNu(query) {
  return request({
    url: '/work/EpmpendingTurnover/listNu',
    method: 'get',
    params: query
  })
}

// 获取EPM作业代办审批记录全量数据
export function listAllTurnover() {
  return request({
    url: '/work/EpmpendingTurnover/listAll',
    method: 'get'
  })
}

// 查询EPM作业代办审批记录详细
export function getTurnover(id) {
  return request({
    url: `/work/EpmpendingTurnover/${id}`,
    method: 'get'
  })
}

// 新增EPM作业代办审批记录
export function addTurnover(data) {
  return request({
    url: '/work/EpmpendingTurnover',
    method: 'post',
    data
  })
}

// 修改EPM作业代办审批记录
export function updateTurnover(data) {
  return request({
    url: '/work/EpmpendingTurnover',
    method: 'put',
    data
  })
}

// 删除EPM作业代办审批记录
export function delTurnover(id) {
  return request({
    url: `/work/EpmpendingTurnover/${id}`,
    method: 'delete'
  })
}

// 根据documentNumber和pushTimes查询单据信息
export function getBack(documentNumber, pushTimes) {
  return request({
    url: `/work/turnover/${documentNumber}/${pushTimes}`,
    method: 'get'
  })
}

// 查询我的已办
export function listTurnoverMy(query) {
  return request({
    url: '/work/EpmpendingTurnover/list/my',
    method: 'get',
    params: query
  })
}

// 根据单据号获取审批记录列表
export function listTurnoverByNumber(documentNumber) {
  return request({
    url: '/work/EpmpendingTurnover/listByNumber',
    method: 'get',
    params: { documentNumber }
  })
}
