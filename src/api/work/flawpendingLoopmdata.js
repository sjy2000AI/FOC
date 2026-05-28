import request from '@/utils/request'

// 查询质量循环管理-循环明细主数据列表
export function listFlawpendingLoopmdata(query) {
  return request({
    url: '/work/flawpendingLoopmdata/list',
    method: 'get',
    params: query
  })
}

// 获取质量循环管理-循环明细主数据全量数据
export function listAllFlawpendingLoopmdata() {
  return request({
    url: '/work/flawpendingLoopmdata/listAll',
    method: 'get'
  })
}

// 查询质量循环管理-循环明细主数据详细
export function getFlawpendingLoopmdata(id) {
  return request({
    url: '/work/flawpendingLoopmdata/' + id,
    method: 'get'
  })
}

// 新增质量循环管理-循环明细主数据
export function addFlawpendingLoopmdata(data) {
  return request({
    url: '/work/flawpendingLoopmdata',
    method: 'post',
    data: data
  })
}

// 修改质量循环管理-循环明细主数据
export function updateFlawpendingLoopmdata(data) {
  return request({
    url: '/work/flawpendingLoopmdata',
    method: 'put',
    data: data
  })
}

// 删除质量循环管理-循环明细主数据
export function delFlawpendingLoopmdata(id) {
  return request({
    url: '/work/flawpendingLoopmdata/' + id,
    method: 'delete'
  })
}

// 获取质量循环管理-循环明细主数据树状全量数据
export function listTreeFlawpendingLoopmdata() {
  return request({
    url: '/work/flawpendingLoopmdata/listTree',
    method: 'get'
  })
}