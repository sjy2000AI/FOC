import request from '@/utils/request'

// eslint-disable-next-line import/prefer-default-export
export function getDispatchList(query) {
  return request({
    url: '/work/dispatch/getDispatch',
    method: 'get',
    params: query
  })
}
