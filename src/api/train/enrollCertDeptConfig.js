import request from '@/utils/request'

export function listCertDeptConfig(query) {
  return request({
    url: '/train/enroll/certDeptConfig/list',
    method: 'get',
    params: query
  })
}

export function getCertDeptConfig(id) {
  return request({
    url: `/train/enroll/certDeptConfig/${id}`,
    method: 'get'
  })
}

export function addCertDeptConfig(data) {
  return request({
    url: '/train/enroll/certDeptConfig',
    method: 'post',
    data
  })
}

export function updateCertDeptConfig(data) {
  return request({
    url: '/train/enroll/certDeptConfig',
    method: 'put',
    data
  })
}

export function delCertDeptConfig(ids) {
  return request({
    url: `/train/enroll/certDeptConfig/${ids}`,
    method: 'delete'
  })
}

export function syncFromDictToConfig() {
  return request({
    url: '/train/enroll/certDeptConfig/syncFromDict',
    method: 'post'
  })
}
