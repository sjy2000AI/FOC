import request from '@/utils/request'

// 查询员工非作业信息接口列表
export function listNontime(query) {
  return request({
    url: '/train/non/list',
    method: 'get',
    params: query
  })
}
export function getSUn(query) {
  return request({
    url: '/train/non/listSun',
    method: 'get',
    params: query
  })
}

// 获取员工非作业信息接口全量数据
export function listAllNontime() {
  return request({
    url: '/train/non/listAll',
    method: 'get'
  })
}

// 查询员工非作业信息接口详细
export function getNontime(ids) {
  return request({
    url: `/train/non/${ids}`,
    method: 'get'
  })
}

export function getNon(startdate, createdate) {
  return request({
    url: `/train/non/getShanghai?startdate=${startdate}&createdate=${createdate}`,
    method: 'get'
  })
}

// 新增员工非作业信息接口
export function addNontime(data) {
  return request({
    url: '/train/non',
    method: 'post',
    data
  })
}

// 修改员工非作业信息接口
export function updateNontime(data) {
  return request({
    url: '/train/non',
    method: 'put',
    data
  })
}

// 删除员工非作业信息接口
export function delNontime(ids) {
  return request({
    url: `/train/non/${ids}`,
    method: 'delete'
  })
}
