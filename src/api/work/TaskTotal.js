import request from '@/utils/request'

// eslint-disable-next-line import/prefer-default-export
export function getTotalList(query) {
  return request({
    url: '/work/taskTotal/getTotal',
    method: 'get',
    params: query
  })
}
