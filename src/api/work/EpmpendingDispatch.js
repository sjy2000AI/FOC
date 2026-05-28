import request from '@/utils/request'

// 查询EPM作业代办派单记录列表
export function listEpmpendingDispatch(query) {
  return request({
    url: '/work/EpmpendingDispatch/list',
    method: 'get',
    params: query
  })
}

// 查询EPM作业代办派单记录详细
export function getEpmpendingDispatch(id) {
  return request({
    url: `/work/EpmpendingDispatch/${id}`,
    method: 'get'
  })
}

// 新增EPM作业代办派单记录
export function addEpmpendingDispatch(data) {
  return request({
    url: '/work/EpmpendingDispatch',
    method: 'post',
    data
  })
}

// 修改EPM作业代办派单记录
export function updateEpmpendingDispatch(data) {
  return request({
    url: '/work/EpmpendingDispatch',
    method: 'put',
    data
  })
}

// 删除EPM作业代办派单记录
export function delEpmpendingDispatch(id) {
  return request({
    url: `/work/EpmpendingDispatch/${id}`,
    method: 'delete'
  })
}

// 初始化根据单据过滤有权限的人员
export function filterUsers(idList) {
  return request({
    url: `/work/EpmpendingDispatch/filter/user`,
    method: 'post',
    data: idList
  })
}
