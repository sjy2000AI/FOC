import request from '@/utils/request'

// 查询单据类型主数据列表
export function listWorkDocumenMdata(query) {
  return request({
    url: '/work/WorkDocumenMdata/list',
    method: 'get',
    params: query
  })
}

// 查询全量数据
export function listAllWorkDocumenMdata() {
  return request({
    url: '/work/WorkDocumenMdata/listAll',
    method: 'get'
  })
}

// 查询单据类型主数据详细
export function getWorkDocumenMdata(id) {
  return request({
    url: `/work/WorkDocumenMdata/${id}`,
    method: 'get'
  })
}

// 新增单据类型主数据
export function addWorkDocumenMdata(data) {
  return request({
    url: '/work/WorkDocumenMdata',
    method: 'post',
    data
  })
}

// 修改单据类型主数据
export function updateWorkDocumenMdata(data) {
  return request({
    url: '/work/WorkDocumenMdata',
    method: 'put',
    data
  })
}

// 删除单据类型主数据
export function delWorkDocumenMdata(id) {
  return request({
    url: `/work/WorkDocumenMdata/${id}`,
    method: 'delete'
  })
}
