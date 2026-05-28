import request from '@/utils/request'

// 查询模块上线时间配置列表
export function listModuleconfig(query) {
  return request({
    url: '/work/moduleconfig/list',
    method: 'get',
    params: query
  })
}

// 获取模块上线时间配置全量数据
export function listAllModuleconfig() {
  return request({
    url: '/work/moduleconfig/listAll',
    method: 'get'
  })
}

// 查询模块上线时间配置详细
export function getModuleconfig(id) {
  return request({
    url: '/work/moduleconfig/' + id,
    method: 'get'
  })
}

// 新增模块上线时间配置
export function addModuleconfig(data) {
  return request({
    url: '/work/moduleconfig',
    method: 'post',
    data: data
  })
}

// 修改模块上线时间配置
export function updateModuleconfig(data) {
  return request({
    url: '/work/moduleconfig',
    method: 'put',
    data: data
  })
}

// 删除模块上线时间配置
export function delModuleconfig(id) {
  return request({
    url: '/work/moduleconfig/' + id,
    method: 'delete'
  })
}
