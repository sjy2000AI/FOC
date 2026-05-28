import request from '@/utils/request'

// 查询业务类型主数据维护列表
export function listBusinesstype(query) {
  return request({
    url: '/work/businesstype/list',
    method: 'get',
    params: query
  })
}

// 获取业务类型主数据维护全量数据
export function listAllBusinesstype() {
  return request({
    url: '/work/businesstype/listAll',
    method: 'get'
  })
}

// 查询业务类型主数据维护详细
export function getBusinesstype(id) {
  return request({
    url: '/work/businesstype/' + id,
    method: 'get'
  })
}

// 新增业务类型主数据维护
export function addBusinesstype(data) {
  return request({
    url: '/work/businesstype',
    method: 'post',
    data: data
  })
}

// 修改业务类型主数据维护
export function updateBusinesstype(data) {
  return request({
    url: '/work/businesstype',
    method: 'put',
    data: data
  })
}

// 删除业务类型主数据维护
export function delBusinesstype(id) {
  return request({
    url: `/work/businesstype/${id}`,
    method: 'delete'
  })
}
