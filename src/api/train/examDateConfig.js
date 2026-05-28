import request from '@/utils/request'

export function getExamDateConfig() {
  return request({
    url: '/train/enroll/examDateConfig',
    method: 'get'
  })
}

export function saveExamDateConfig(data) {
  return request({
    url: '/train/enroll/examDateConfig',
    method: 'post',
    data
  })
}
