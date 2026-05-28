import request from '@/utils/request'

// 查询拆分配置列表
export function listSpilitDataConfig(query) {
  return request({
    url: '/work/SpilitDataConfig/list',
    method: 'get',
    params: query
  })
}

// 获取拆分配置全量数据
export function listAllSpilitDataConfig() {
  return request({
    url: '/work/SpilitDataConfig/listAll',
    method: 'get'
  })
}

// 查询拆分配置详细
export function getSpilitDataConfig(id) {
  return request({
    url: '/work/SpilitDataConfig/' + id,
    method: 'get'
  })
}

// 新增拆分配置
export function addSpilitDataConfig(data) {
  return request({
    url: '/work/SpilitDataConfig',
    method: 'post',
    data: data
  })
}

// 修改拆分配置
export function updateSpilitDataConfig(data) {
  return request({
    url: '/work/SpilitDataConfig',
    method: 'put',
    data: data
  })
}

// 删除拆分配置
export function delSpilitDataConfig(id) {
  return request({
    url: '/work/SpilitDataConfig/' + id,
    method: 'delete'
  })
}
