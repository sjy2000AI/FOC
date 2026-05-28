import request from '@/utils/request'

// 查询个人公告列表
export function listSysUserNotice(query) {
  return request({
    url: '/fop-system/SysUserNotice/list',
    method: 'get',
    params: query
  })
}

// 新增个人公告
export function addSysUserNotice(data) {
  return request({
    url: '/fop-system/SysUserNotice',
    method: 'post',
    data: data
  })
}

// 修改个人公告
export function updateSysUserNotice(data) {
  return request({
    url: '/fop-system/SysUserNotice',
    method: 'put',
    data: data
  })
}

// 删除个人公告
export function delSysUserNotice(id) {
  return request({
    url: '/fop-system/SysUserNotice/' + id,
    method: 'delete'
  })
}

// 标记公告为已读
export function markAsRead(noticeId) {
  return request({
    url: '/fop-system/SysUserNotice/markAsRead/' + noticeId,
    method: 'put'
  })
}