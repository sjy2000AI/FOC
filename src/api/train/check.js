import request from '@/utils/request'

// 查询考勤记录列表
export function listCheck(query) {
  return request({
    url: '/train/check/list',
    method: 'get',
    params: query
  })
}

// 获取考勤记录全量数据
export function listAllCheck() {
  return request({
    url: '/train/check/listAll',
    method: 'get'
  })
}

// 查询考勤记录详细
export function getCheck(id) {
  return request({
    url: `/train/check/${id}`,
    method: 'get'
  })
}
export function getData3(startDate, endDate) {
  return request({
    url: `/train/check/getUserTime?startDate=${startDate}&endDate=${endDate}`,
    method: 'get'
  })
}

export function getProc(startDate, endDate, userName) {
  return request({
    url: `/train/check/getProc?startDate=${startDate}&endDate=${endDate}&userName=${userName}`,
    method: 'get'
  })
}

export function getMyProc(startDate, endDate) {
  return request({
    url: `/train/check/getMyProc?startDate=${startDate}&endDate=${endDate}`,
    method: 'get'
  })
}

export function getFlag() {
  return request({
    url: `/train/check/getFlag`,
    method: 'get'
  })
}

// 新增考勤记录
export function addCheck(data) {
  return request({
    url: '/train/check',
    method: 'post',
    data
  })
}

// 修改考勤记录
export function updateCheck(data) {
  return request({
    url: '/train/check',
    method: 'put',
    data
  })
}

// 删除考勤记录
export function delCheck(id) {
  return request({
    url: `/train/check/${id}`,
    method: 'delete'
  })
}

// 删除附件
export function delFile(id) {
  return request({
    url: `/train/check/delFile/${id}`,
    method: 'get'
  })
}

export function getinterfile(startDate,endDate) {
    return request({
        url: `/train/check/getinterfile?startDate=${startDate}&endDate=${endDate}`,
        method: 'get'
    })
}
export function getunfile(startDate,endDate) {
    return request({
        url: `/train/check/getunfile?startDate=${startDate}&endDate=${endDate}`,
        method: 'get'
    })
}

// 查询我的考勤记录列表
export function listMyCheck(query) {
  return request({
    url: '/train/check/mylist',
    method: 'get',
    params: query
  })
}

//生成个人考勤
export function getMyData3(startDate, endDate) {
  return request({
    url: `/train/check/generateMyCheckData?startDate=${startDate}&endDate=${endDate}`,
    method: 'get'
  })
}