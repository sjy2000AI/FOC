import request from '@/utils/request'

export function listSuggestJobStdFile(query) {
  return request({
    url: '/work/suggestJobStdFile/list',
    method: 'get',
    params: query
  })
}

export function getSuggestJobStdFile(id) {
  return request({
    url: `/work/suggestJobStdFile/${id}`,
    method: 'get'
  })
}

export function addSuggestJobStdFile(data) {
  return request({
    url: '/work/suggestJobStdFile',
    method: 'post',
    data
  })
}

export function updateSuggestJobStdFile(data) {
  return request({
    url: '/work/suggestJobStdFile',
    method: 'put',
    data
  })
}

export function delSuggestJobStdFile(ids) {
  return request({
    url: `/work/suggestJobStdFile/${ids}`,
    method: 'delete'
  })
}
