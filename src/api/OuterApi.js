import request from '@/utils/request'

export function getWeather() {
  return request({
    url: '/fop-system/index/weather',
    method: 'get'
  })
}
