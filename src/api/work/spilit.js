import request from '@/utils/request'

// 查询分单规则列表
export function listSpilit(query) {
  return request({
    url: '/work/spilit/list',
    method: 'get',
    params: query
  })
}

// 查询分单规则详细
export function getSpilit(id) {
  return request({
    url: `/work/spilit/${id}`,
    method: 'get'
  })
}

// 新增分单规则
export function addSpilit(data) {
  return request({
    url: '/work/spilit',
    method: 'post',
    data
  })
}

// 修改分单规则
export function updateSpilit(data) {
  return request({
    url: '/work/spilit',
    method: 'put',
    data
  })
}

// 删除分单规则
export function delSpilit(id) {
  return request({
    url: `/work/spilit/${id}`,
    method: 'delete'
  })
}
