/*
 * @Author: shijunyi shijunyi@cn.wilmar-intl.com
 * @Date: 2024-02-29 11:29:45
 * @LastEditors: shijunyi shijunyi@cn.wilmar-intl.com
 * @LastEditTime: 2024-03-18 16:14:58
 * @FilePath: \fssc-fop-web\src\api\train\certificate.js
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
import request from '@/utils/request'

// 查询岗位资质列表
export function listCertificate(query) {
  return request({
    url: '/train/certificate/list',
    method: 'get',
    params: query
  })
}

// 页面顶部统计数字
export function getCertificateStats() {
  return request({
    url: '/train/certificate/stats',
    method: 'get'
  })
}

// 查询岗位资质列表（成绩页面）
export function listCertificateNew(query) {
  return request({
    url: '/train/certificate/new',
    method: 'get',
    params: query
  })
}

// 查询岗位资质详细
export function getCertificate(id) {
  return request({
    url: `/train/certificate/${id}`,
    method: 'get'
  })
}

// 新增岗位资质
export function addCertificate(data) {
  return request({
    url: '/train/certificate',
    method: 'post',
    data
  })
}

// 修改岗位资质
export function updateCertificate(data) {
  return request({
    url: '/train/certificate',
    method: 'put',
    data
  })
}

// 修改岗位资质
export function updateCertificateNew(data) {
  return request({
    url: '/train/certificate/editNew',
    method: 'put',
    data
  })
}

// 删除岗位资质
export function delCertificate(id) {
  return request({
    url: `/train/certificate/${id}`,
    method: 'delete'
  })
}

// 发送资质过期信息
export function sendDatas(item) {
  return request({
    url: `/train/certificate/sendDatas/${item}`,
    method: 'put'
  })
}

export function updateDataList() {
  return request({
    url: `/train/certificate/updateDataList`,
    method: 'get'
  })
}

// 修改岗位资质
export function updateCertificatePeople() {
  return request({
    url: '/train/certificate/editPeople',
    method: 'get'
  })
}
