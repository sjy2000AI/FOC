import request from '@/utils/request'

// 查询EPM作业代办派单记录列表
export function listDispatch(query) {
  return request({
    url: '/work/EpmpendingDispatch/list',
    method: 'get',
    params: query
  })
}

// 获取EPM作业代办派单记录全量数据
export function listAllDispatch() {
  return request({
    url: '/work/EpmpendingDispatch/listAll',
    method: 'get'
  })
}

// 查询EPM作业代办派单记录详细
export function getDispatch(id) {
  return request({
    url: `/work/EpmpendingDispatch/${id}`,
    method: 'get'
  })
}

// 新增EPM作业代办派单记录
export function addDispatch(data) {
  return request({
    url: '/work/EpmpendingDispatch',
    method: 'post',
    data
  })
}

// 修改EPM作业代办派单记录
export function updateDispatch(data) {
  return request({
    url: '/work/EpmpendingDispatch',
    method: 'put',
    data
  })
}

// 删除EPM作业代办派单记录
export function delDispatch(id) {
  return request({
    url: `/work/EpmpendingDispatch/${id}`,
    method: 'delete'
  })
}
