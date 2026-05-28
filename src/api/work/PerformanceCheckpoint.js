import request from '@/utils/request'

// 查询绩效规则校验列表
export function listPerformancecheckpoint(query) {
  return request({
    url: '/work/Performancecheckpoint/list',
    method: 'get',
    params: query
  })
}

// 获取绩效规则校验全量数据
export function listAllPerformancecheckpoint() {
  return request({
    url: '/work/Performancecheckpoint/listAll',
    method: 'get'
  })
}

// 查询绩效规则校验详细
export function getPerformancecheckpoint(id) {
  return request({
    url: '/work/Performancecheckpoint/' + id,
    method: 'get'
  })
}

// 新增绩效规则校验
export function addPerformancecheckpoint(data) {
  return request({
    url: '/work/Performancecheckpoint',
    method: 'post',
    data: data
  })
}

// 修改绩效规则校验
export function updatePerformancecheckpoint(data) {
  return request({
    url: '/work/Performancecheckpoint',
    method: 'put',
    data: data
  })
}

// 删除绩效规则校验
export function delPerformancecheckpoint(id) {
  return request({
    url: '/work/Performancecheckpoint/' + id,
    method: 'delete'
  })
}
