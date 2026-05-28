import request from '@/utils/request'

// 查询考勤结算列表
export function listOaRecord(query) {
  return request({
    url: '/train/OaRecord/list',
    method: 'get',
    params: query
  })
}

// 获取考勤结算全量数据
export function listAllOaRecord() {
  return request({
    url: '/train/OaRecord/listAll',
    method: 'get'
  })
}
export function getMonthData(year, month, dateString) {
  return request({
    url: `/train/OaRecord/getMonthData?year=${year}&month=${month}&dateString=${dateString}`,
    method: 'get'
  })
}

export function getinterfile(dateString) {
  return request({
    url: `/train/OaRecord/getinterfile?dateString=${dateString}`,
    method: 'get'
  })
}
export function getunfile(dateString) {
  return request({
    url: `/train/OaRecord/getunfile?dateString=${dateString}`,
    method: 'get'
  })
}
// 查询考勤结算详细
export function getOaRecord(id) {
  return request({
    url: `/train/OaRecord/${id}`,
    method: 'get'
  })
}

// 新增考勤结算
export function addOaRecord(data) {
  return request({
    url: '/train/OaRecord',
    method: 'post',
    data
  })
}

// 修改考勤结算
export function updateOaRecord(data) {
  return request({
    url: '/train/OaRecord',
    method: 'put',
    data
  })
}

// 删除考勤结算
export function delOaRecord(id) {
  return request({
    url: `/train/OaRecord/${id}`,
    method: 'delete'
  })
}

