import request from '@/utils/request'

// 查询rpa业务需求列表
export function listProjectDemand(query) {
  return request({
    url: '/fop-system/projectDemand/list',
    method: 'get',
    params: query
  })
}

// 获取rpa业务需求全量数据
export function listAllProjectDemand() {
  return request({
    url: '/fop-system/projectDemand/listAll',
    method: 'get'
  })
}

// 查询rpa业务需求详细
export function getProjectDemand(id) {
  return request({
    url: '/fop-system/projectDemand/' + id,
    method: 'get'
  })
}

// 新增rpa业务需求
export function addProjectDemand(data) {
  return request({
    url: '/fop-system/projectDemand',
    method: 'post',
    data: data
  })
}

// 修改rpa业务需求
export function updateProjectDemand(data) {
  return request({
    url: '/fop-system/projectDemand',
    method: 'put',
    data: data
  })
}

// 删除rpa业务需求
export function delProjectDemand(id) {
  return request({
    url: '/fop-system/projectDemand/' + id,
    method: 'delete'
  })
}
