import request from '@/utils/request'

// 查询公告列表
export function listNotice(query) {
  return request({
    url: '/fop-system/notice/list',
    method: 'get',
    params: query
  })
}

// 查询消息列表
export function listMessage(query) {
  return request({
    url: '/fop-system/notice/message',
    method: 'get',
    params: query
  })
}

// 查询首页
export function listPage(query) {
  return request({
    url: '/fop-system/notice/listPage',
    method: 'get',
    params: query
  })
}

// 查询首页
export function listPersonalPage(query) {
  return request({
    url: '/fop-system/notice/listPersonalPage',
    method: 'get',
    params: query
  })
}

// 查询公告详细
export function getNotice(noticeId) {
  return request({
    url: `/fop-system/notice/${noticeId}`,
    method: 'get'
  })
}

// 新增公告
export function addNotice(data) {
  return request({
    url: '/fop-system/notice',
    method: 'post',
    data
  })
}

// 修改公告
export function updateNotice(data) {
  return request({
    url: '/fop-system/notice',
    method: 'put',
    data
  })
}

// 删除公告
export function delNotice(noticeId) {
  return request({
    url: `/fop-system/notice/${noticeId}`,
    method: 'delete'
  })
}
export function delFile(id) {
  return request({
    url: `/fop-system/notice/delFile/${id}`,
    method: 'get'
  })
}

export function sendAlls(noticeId) {
  return request({
    url: `/fop-system/notice/sendAlls/${noticeId}`,
    method: 'get'
  })
}
