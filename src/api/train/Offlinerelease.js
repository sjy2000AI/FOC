import request from '@/utils/request'

// 查询线下培训发布查询列表
export function listOfflinerelease(query) {
  return request({
    url: '/train/Offlinerelease/list',
    method: 'get',
    params: query
  })
}

// 查询线下培训发布查询详细
export function getOfflinerelease(id) {
  return request({
    url: `/train/Offlinerelease/${id}`,
    method: 'get'
  })
}

// 新增线下培训发布查询（暂存）
export function addOfflinereleaseNew(data) {
  return request({
    url: '/train/Offlinerelease/now',
    method: 'post',
    data
  })
}

// 新增线下培训发布查询（直接）
export function addOfflinereleasesendNotice(data) {
  return request({
    url: '/train/Offlinerelease/sendNotice',
    method: 'post',
    data
  })
}

// 新增线下培训发布查询
export function addOfflinerelease(data) {
  return request({
    url: '/train/Offlinerelease',
    method: 'post',
    data
  })
}
export function sendAddr(data) {
  return request({
    url: '/train/Offlinerelease/sendAddr',
    method: 'post',
    data
  })
}

// 修改线下培训发布查询
export function updateOfflinerelease(data) {
  return request({
    url: '/train/Offlinerelease',
    method: 'put',
    data
  })
}

// 删除线下培训发布查询
export function delOfflinerelease(id) {
  return request({
    url: `/train/Offlinerelease/${id}`,
    method: 'delete'
  })
}

export function delFile(id) {
  return request({
    url: `/train/Offlinerelease/delFile/${id}`,
    method: 'get'
  })
}

// ===================== 【你要的：终止接口】 =====================
export function stopOfflinerelease(id) {
  return request({
    url: `/train/Offlinerelease/stop/${id}`,
    method: 'post'
  })
}

// 培训场次时间状态更新
export function updateDataList() {
  return request({
    url: '/train/Offlinerelease/updateDataList',
    method: 'get'
  })
}
