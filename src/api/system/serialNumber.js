import request from '@/utils/request'

// 查询流水号生成器列表
export function listSerialNumber(query) {
  return request({
    url: '/fop-system/serialNumber/list',
    method: 'get',
    params: query
  })
}

// 获取流水号生成器全量数据
export function listAllSerialNumber() {
  return request({
    url: '/fop-system/serialNumber/listAll',
    method: 'get'
  })
}

// 查询流水号生成器详细
export function getSerialNumber(id) {
  return request({
    url: `/fop-system/serialNumber/${id}`,
    method: 'get'
  })
}

// 新增流水号生成器
export function addSerialNumber(data) {
  return request({
    url: '/fop-system/serialNumber',
    method: 'post',
    data
  })
}

// 修改流水号生成器
export function updateSerialNumber(data) {
  return request({
    url: '/fop-system/serialNumber',
    method: 'put',
    data
  })
}

// 删除流水号生成器
export function delSerialNumber(id) {
  return request({
    url: `/fop-system/serialNumber/${id}`,
    method: 'delete'
  })
}
