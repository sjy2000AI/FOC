import request from '@/utils/request'
import { buildSegTimeText } from '@fullcalendar/core/internal'

// 查询校验点列表
export function listCheckpoint(query) {
  return request({
    url: '/work/ResultExpenselineCheckpoint/list',
    method: 'get',
    params: query
  })
}

// 查询校验点列表
export function getFoldNum(documentNumber, pushTimes) {
  return request({
    url: '/work/ResultExpenselineCheckpoint/foldNum',
    method: 'get',
    params: {
      documentNumber,
      pushTimes
    }
  })
}

// 查询校验点列表
export function listCheckpointRecord(query) {
  return request({
    url: '/work/ResultExpenselineCheckpoint/checkpoint/list',
    method: 'get',
    params: query
  })
}

// 获取校验点全量数据
export function listAllCheckpoint() {
  return request({
    url: '/work/ResultExpenselineCheckpoint/listAll',
    method: 'get'
  })
}

// 查询校验点详细
export function getCheckpoint(id) {
  return request({
    url: `/work/ResultExpenselineCheckpoint/${id}`,
    method: 'get'
  })
}

// 新增校验点
export function addCheckpoint(data) {
  return request({
    url: '/work/ResultExpenselineCheckpoint',
    method: 'post',
    data
  })
}

// 修改校验点
export function updateCheckpoint(data) {
  return request({
    url: '/work/ResultExpenselineCheckpoint',
    method: 'put',
    data
  })
}

// 删除校验点
export function delCheckpoint(id) {
  return request({
    url: `/work/ResultExpenselineCheckpoint/${id}`,
    method: 'delete'
  })
}

// cvm1审批意见查询
export function getCheckpointCommV1(documentNumber, pushTimes) {
  return request({
    url: '/work/ResultExpenselineCheckpoint/comm/v1',
    method: 'post',
    data: {
      documentNumber,
      pushTimes
    }
  })
}
