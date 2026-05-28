import request from '@/utils/request'

// 查询瑕疵模块显隐配置列表
export function listFlawModuleVisible(query) {
  return request({
    url: '/work/flawModuleVisible/list',
    method: 'get',
    params: query
  })
}

// 获取瑕疵模块显隐配置全量数据
export function listAllFlawModuleVisible() {
  return request({
    url: '/work/flawModuleVisible/listAll',
    method: 'get'
  })
}

// 查询瑕疵模块显隐配置详细
export function getFlawModuleVisible(id) {
  return request({
    url: '/work/flawModuleVisible/' + id,
    method: 'get'
  })
}

// 新增瑕疵模块显隐配置
export function addFlawModuleVisible(data) {
  return request({
    url: '/work/flawModuleVisible',
    method: 'post',
    data: data
  })
}

// 修改瑕疵模块显隐配置
export function updateFlawModuleVisible(data) {
  return request({
    url: '/work/flawModuleVisible',
    method: 'put',
    data: data
  })
}

// 删除瑕疵模块显隐配置
export function delFlawModuleVisible(id) {
  return request({
    url: '/work/flawModuleVisible/' + id,
    method: 'delete'
  })
}

// 根据传入的参数获取模块显隐配置
export function getFlawModuleVisibleByParams(params) {
  return request({
    url: '/work/flawModuleVisible/getVisable',
    method: 'post',
    data: params
  })
}
