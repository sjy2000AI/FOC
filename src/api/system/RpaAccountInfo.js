/*
 * @Author: shijunyi shijunyi@cn.wilmar-intl.com
 * @Date: 2024-03-21 15:22:58
 * @LastEditors: shijunyi shijunyi@cn.wilmar-intl.com
 * @LastEditTime: 2024-03-21 16:53:56
 * @FilePath: \fssc-fop-web\src\api\system\RpaAccountInfo.js
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
import request from '@/utils/request'

// 查询密钥管理列表
export function listRpaAccountInfo(query) {
  return request({
    url: '/fop-system/RpaAccountInfo/list',
    method: 'get',
    params: query
  })
}

// 获取密钥管理全量数据
export function listAllRpaAccountInfo() {
  return request({
    url: '/fop-system/RpaAccountInfo/listAll',
    method: 'get'
  })
}

// 查询密钥管理详细
export function getRpaAccountInfo(id) {
  return request({
    url: `/fop-system/RpaAccountInfo/${id}`,
    method: 'get'
  })
}

// 新增密钥管理
export function addRpaAccountInfo(data) {
  return request({
    url: '/fop-system/RpaAccountInfo',
    method: 'post',
    data
  })
}

// 修改密钥管理
export function updateRpaAccountInfo(data) {
  return request({
    url: '/fop-system/RpaAccountInfo',
    method: 'put',
    data
  })
}

// 删除密钥管理
export function delRpaAccountInfo(id) {
  return request({
    url: `/fop-system/RpaAccountInfo/${id}`,
    method: 'delete'
  })
}
