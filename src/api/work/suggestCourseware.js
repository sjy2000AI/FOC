import request from '@/utils/request'

export function listSuggestCourseware(query) {
  return request({
    url: '/work/suggestCourseware/list',
    method: 'get',
    params: query
  })
}

export function getSuggestCourseware(id) {
  return request({
    url: '/work/suggestCourseware/' + id,
    method: 'get'
  })
}

export function addSuggestCourseware(data) {
  return request({
    url: '/work/suggestCourseware',
    method: 'post',
    data
  })
}

export function updateSuggestCourseware(data) {
  return request({
    url: '/work/suggestCourseware',
    method: 'put',
    data
  })
}

export function delSuggestCourseware(ids) {
  return request({
    url: '/work/suggestCourseware/' + ids,
    method: 'delete'
  })
}
