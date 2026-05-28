import request from '@/utils/request'

export function getQRcode(adAccountNo, userName) {
  return request({
    url: `/work/wra/getQRcode/${adAccountNo}/${userName}`,
    method: 'post'
  })
}

export function getisCfca(userCode) {
  return request({
    url: `/work/cfcaUser/getisCfca/${userCode}`,
    method: 'post'
  })
}

export function verifyQRcode(qrcode) {
  return request({
    url: `/work/wra/verifyQRcode?qrcode=${qrcode}`,
    method: 'post'
  })
}
export function cloneIe() {
  return request({
    url: `/work/wra/cloneIe`,
    method: 'get'
  })
}
export function getViews() {
  return request({
    url: `/work/wra/getViews`,
    method: 'get'
  })
}
