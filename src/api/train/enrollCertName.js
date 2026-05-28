import request from '@/utils/request'

export function listCertName(query) {
  return request({
    url: '/train/enroll/certName/list',
    method: 'get',
    params: query
  })
}

export function syncCertName() {
  return request({
    url: '/train/enroll/certName/sync',
    method: 'post'
  })
}

export function addCertName(data) {
  return request({
    url: '/train/enroll/certName',
    method: 'post',
    data
  })
}

export function updateCertName(data) {
  return request({
    url: '/train/enroll/certName',
    method: 'put',
    data
  })
}
