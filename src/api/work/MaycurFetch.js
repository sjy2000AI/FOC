import request from '@/utils/request'

// 查询飞机列表
export function listNoepmpending(query) {
  return request({
    url: '/train/maycur/maycurOrderFlight',
    method: 'get',
    params: query
  })
}

// 查询用车列表
export function listCar(query) {
  return request({
    url: '/train/maycur/maycurOrderCar',
    method: 'get',
    params: query
  })
}
