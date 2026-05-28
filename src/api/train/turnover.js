import request from '@/utils/request'

// 查询考勤日志列表
export function listTurnover(query) {
  return request({
    url: '/train/oaRecordTurnover/list',
    method: 'get',
    params: query
  })
}
