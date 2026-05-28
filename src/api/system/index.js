import request from '@/utils/request'

// 提交快捷操作的修改
export function commitFast(data) {
  return request({
    url: '/fop-system/index/fast',
    method: 'post',
    data
  })
}

// 提交快捷操作的修改
export function getFast() {
  return request({
    url: '/fop-system/index/fast',
    method: 'get'
  })
}

export function getCardNum() {
  return request({
    url: '/fop-system/index/cardNum',
    method: 'get'
  })
}
