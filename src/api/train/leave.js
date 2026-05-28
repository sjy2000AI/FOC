import request from '@/utils/request'

// 查询员工请休假信息列表
export function listLeave(query) {
  return request({
    url: '/train/leave/list',
    method: 'get',
    params: query
  })
}

// 获取员工请休假信息全量数据
export function listAllLeave() {
  return request({
    url: '/train/leave/listAll',
    method: 'get'
  })
}

// 查询员工请休假信息详细
export function getLeave(id) {
  return request({
    url: `/train/leave/${id}`,
    method: 'get'
  })
}

export function getData(startdate, createdate) {
  return request({
    url: `/train/leave/getData?startdate=${startdate}&createdate=${createdate}`,
    method: 'get'
  })
}

// 新增员工请休假信息
export function addLeave(data) {
  return request({
    url: '/train/leave',
    method: 'post',
    data
  })
}

// 修改员工请休假信息
export function updateLeave(data) {
  return request({
    url: '/train/leave',
    method: 'put',
    data
  })
}

// 删除员工请休假信息
export function delLeave(id) {
  return request({
    url: `/train/leave/${id}`,
    method: 'delete'
  })
}
