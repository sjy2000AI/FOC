import request from '@/utils/request'

// 查询接口json日志记录列表
export function listJsonlog(query) {
  return request({
    url: '/work/jsonlog/list',
    method: 'get',
    params: query
  })
}

// 获取接口json日志记录全量数据
export function listAllJsonlog() {
  return request({
    url: '/work/jsonlog/listAll',
    method: 'get'
  })
}

// 查询接口json日志记录详细
export function getJsonlog(id) {
  return request({
    url: `/work/jsonlog/${id}`,
    method: 'get'
  })
}

// 新增接口json日志记录
export function addJsonlog(data) {
  return request({
    url: '/work/jsonlog',
    method: 'post',
    data
  })
}

// 修改接口json日志记录
export function updateJsonlog(data) {
  return request({
    url: '/work/jsonlog',
    method: 'put',
    data
  })
}

// 删除接口json日志记录
export function delJsonlog(id) {
  return request({
    url: `/work/jsonlog/${id}`,
    method: 'delete'
  })
}

// 清理日志
export function clearJsonlog(data) {
  return request({
    url: `/work/jsonlog/clear`,
    method: 'post',
    data
  })
}
