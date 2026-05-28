/*
 * @Author: error: error: git config user.name & please set dead value or install git && error: git config user.email & please set dead value or install git & please set dead value or install git
 * @Date: 2023-10-27 11:19:19
 * @LastEditors: error: error: git config user.name & please set dead value or install git && error: git config user.email & please set dead value or install git & please set dead value or install git
 * @LastEditTime: 2023-10-27 11:19:43
 * @FilePath: \fssc-fop-web\src\api\monitor\RpaMonitor.js
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
import request from '@//utils/request'

// 查询RPA机器人监控平台列表
export function listRpaMonitor(query) {
  return request({
    url: '/fop-system/RpaMonitor/list',
    method: 'get',
    params: query
  })
}

// 查询RPA机器人监控平台详细
export function getRpaMonitor(projectId) {
  return request({
    url: `/fop-system/RpaMonitor/${projectId}`,
    method: 'get'
  })
}

// 新增RPA机器人监控平台
export function addRpaMonitor(data) {
  return request({
    url: '/fop-system/RpaMonitor',
    method: 'post',
    data
  })
}

// 修改RPA机器人监控平台
export function updateRpaMonitor(data) {
  return request({
    url: '/fop-system/RpaMonitor',
    method: 'put',
    data
  })
}

// 删除RPA机器人监控平台
export function delRpaMonitor(projectId) {
  return request({
    url: `/fop-system/RpaMonitor/${projectId}`,
    method: 'delete'
  })
}

// 运行对应的rpa机器人
export function runRpa(projectId) {
  return request({
    url: `/fop-system/RpaMonitor/run/${projectId}`,
    method: 'get'
  })
}

// 上传RPA文档地址
export function uploadDoc(data) {
  return request({
    url: '/fop-system/RpaMonitor/uploadDoc',
    method: 'post',
    data
  })
}

// 移除一个rpa文档（根据id）
export function removeDoc(id) {
  return request({
    url: `/fop-system/RpaMonitor/delFile/${id}`,
    method: 'delete'
  })
}

// 上传文件
export function fileAdd(data) {
  return request({
    url: '/fop-system/RpaMonitor/fileAdd',
    method: 'post',
    data
  })
}
