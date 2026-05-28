import request from '@/utils/request'

// eslint-disable-next-line import/prefer-default-export
export function getTaskList(query) {
  return request({
    url: '/work/task/getTask',
    method: 'get',
    params: query
  })
}
