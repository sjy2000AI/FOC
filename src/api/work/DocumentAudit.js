import request from '@/utils/request'

// eslint-disable-next-line import/prefer-default-export
export function getPathValueByCheckpointId(data) {
  return request({
    url: '/work/DocumentAuditResult/pathvalue',
    method: 'post',
    data
  })
}
