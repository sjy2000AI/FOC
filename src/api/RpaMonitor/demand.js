/*
 * @Author: error: error: git config user.name & please set dead value or install git && error: git config user.email & please set dead value or install git & please set dead value or install git
 * @Date: 2023-10-27 11:20:43
 * @LastEditors: error: error: git config user.name & please set dead value or install git && error: git config user.email & please set dead value or install git & please set dead value or install git
 * @LastEditTime: 2023-10-27 11:21:03
 * @FilePath: \fssc-fop-web\src\api\RpaMonitor\demand.js
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
import request from '@/utils/request'

// 查询需求信息列表
export function listDemand(query) {
  return request({
    url: '/fop-system/demand/list',
    method: 'get',
    params: query
  })
}

// 查询需求信息详细
export function getDemand(id) {
  return request({
    url: `/fop-system/demand/${id}`,
    method: 'get'
  })
}

// 新增需求信息
export function addDemand(data) {
  return request({
    url: '/fop-system/demand',
    method: 'post',
    data
  })
}

// 修改需求信息
export function updateDemand(data) {
  return request({
    url: '/fop-system/demand',
    method: 'put',
    data
  })
}

// 删除需求信息
export function delDemand(id) {
  return request({
    url: `/fop-system/demand/${id}`,
    method: 'delete'
  })
}

// 新增需求信息
export function addTrans(form, idList) {
  return request({
    url: `/fop-system/RpaMonitor/trans/${idList}`,
    method: 'post',
    data: form
  })
}
