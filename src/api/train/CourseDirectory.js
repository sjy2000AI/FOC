import request from '@/utils/request'

// 查询共享中心课程列表
export function listCourseDirectory(query) {
  return request({
    url: '/train/CourseDirectory/list',
    method: 'get',
    params: query
  })
}

// 查询共享中心课程列表
export function listAllCourseDirectory() {
  return request({
    url: '/train/CourseDirectory/listAll',
    method: 'get'
  })
}

// 查询共享中心课程详细
export function getCourseDirectory(id) {
  return request({
    url: `/train/CourseDirectory/${id}`,
    method: 'get'
  })
}

// 新增共享中心课程
export function addCourseDirectory(data) {
  return request({
    url: '/train/CourseDirectory',
    method: 'post',
    data
  })
}

// 修改共享中心课程
export function updateCourseDirectory(data) {
  return request({
    url: '/train/CourseDirectory',
    method: 'put',
    data
  })
}

// 删除共享中心课程
export function delCourseDirectory(id) {
  return request({
    url: `/train/CourseDirectory/${id}`,
    method: 'delete'
  })
}

// 根据maindataId获取课程详细清单
export function getCourseList(mainDataId) {
  return request({
    url: `/train/CourseDirectory/courseList/${mainDataId}`,
    method: 'get'
  })
}

// 更新课程详细清单
export function updateCourseList(data) {
  return request({
    url: `/train/CourseDirectory/courseList`,
    method: 'put',
    data
  })
}
