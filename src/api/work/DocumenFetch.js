import request from '@/utils/request'

// 查询分单规则列表
export function listDocumenFetch(query) {
  return request({
    url: '/work/DocumenFetch/list',
    method: 'get',
    params: query
  })
}

// 查询分单规则详细
export function getDocumenFetch(id) {
  return request({
    url: `/work/DocumenFetch/${id}`,
    method: 'get'
  })
}

// 新增分单规则
export function addDocumenFetch(data) {
  return request({
    url: '/work/DocumenFetch',
    method: 'post',
    data
  })
}

// 修改分单规则
export function updateDocumenFetch(data) {
  return request({
    url: '/work/DocumenFetch',
    method: 'put',
    data
  })
}

// 删除分单规则
export function delDocumenFetch(id) {
  return request({
    url: `/work/DocumenFetch/${id}`,
    method: 'delete'
  })
}
