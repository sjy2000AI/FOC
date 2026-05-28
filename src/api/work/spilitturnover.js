import request from '@/utils/request'

// 查询分单日志列表
export function listSpilitturnover(query) {
  return request({
    url: '/work/spilitturnover/list',
    method: 'get',
    params: query
  })
}

// 获取分单日志全量数据
export function listAllSpilitturnover() {
  return request({
    url: '/work/spilitturnover/listAll',
    method: 'get'
  })
}

// 查询分单日志详细
export function getSpilitturnover(id) {
  return request({
    url: '/work/spilitturnover/' + id,
    method: 'get'
  })
}

// 新增分单日志
export function addSpilitturnover(data) {
  return request({
    url: '/work/spilitturnover',
    method: 'post',
    data: data
  })
}

// 修改分单日志
export function updateSpilitturnover(data) {
  return request({
    url: '/work/spilitturnover',
    method: 'put',
    data: data
  })
}

// 删除分单日志
export function delSpilitturnover(id) {
  return request({
    url: '/work/spilitturnover/' + id,
    method: 'delete'
  })
}
