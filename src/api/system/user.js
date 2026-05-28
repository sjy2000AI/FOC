import request from '@/utils/request'
import { parseStrEmpty } from '@/utils/ruoyi'

// 查询用户列表
export function listUser(query) {
  return request({
    url: '/fop-system/user/list',
    method: 'get',
    params: query
  })
}

// 获取所有用户
export function getYear() {
    return request({
        url: '/train/leave/getYear',
        method: 'get'
    })
}

// 获取所有用户
export function listALl() {
  return request({
    url: '/fop-system/user/allUsers',
    method: 'get'
  })
}

// 查询用户积分
export function getMark() {
  return request({
    url: '/train/mark/getMark',
    method: 'get'
  })
}

// 查询用户列表
export function listSeleUser() {
  return request({
    url: '/fop-system/user/seletUserli',
    method: 'get'
  })
}

// 查询用户列表
export function seletUserCompany() {
  return request({
    url: '/fop-system/user/seletUserCompany',
    method: 'get'
  })
}


// 查询用户详细
export function getUser(userId) {
  return request({
    url: `/fop-system/user/${parseStrEmpty(userId)}`,
    method: 'get'
  })
}

// 新增用户
export function addUser(data) {
  return request({
    url: '/fop-system/user',
    method: 'post',
    data
  })
}

// 修改用户
export function updateUser(data) {
  return request({
    url: '/fop-system/user',
    method: 'put',
    data
  })
}

// 删除用户
export function delUser(userId) {
  return request({
    url: `/fop-system/user/${userId}`,
    method: 'delete'
  })
}

// 用户密码重置
export function resetUserPwd(userId, password) {
  const data = {
    userId,
    password
  }
  return request({
    url: '/fop-system/user/resetPwd',
    method: 'put',
    data
  })
}

// 用户状态修改
export function changeUserStatus(userId, status) {
  const data = {
    userId,
    status
  }
  return request({
    url: '/fop-system/user/changeStatus',
    method: 'put',
    data
  })
}

// 查询用户个人信息
export function getUserProfile() {
  return request({
    url: '/fop-system/user/profile',
    method: 'get'
  })
}

export function birthdayClicks(birthdayFlag) {
  return request({
    url: '/fop-system/user/profile/birthdayClick?birthdayFlag='+birthdayFlag,
    method: 'get'
  })
}
export function enteryClicks(entryFlag) {
  return request({
    url: '/fop-system/user/profile/enteryClick?entryFlag=' + entryFlag,
    method: 'get'
  })
}

// 修改用户个人信息
export function updateUserProfile(data) {
  return request({
    url: '/fop-system/user/profile',
    method: 'put',
    data
  })
}

// 用户密码重置
export function updateUserPwd(oldPassword, newPassword) {
  const data = {
    oldPassword,
    newPassword
  }
  return request({
    url: '/fop-system/user/profile/updatePwd',
    method: 'put',
    params: data
  })
}

// 用户头像上传
export function uploadAvatar(data) {
  return request({
    url: '/fop-system/user/profile/avatar',
    method: 'post',
    data
  })
}
export function fileSave(data) {
  return request({
    url: '/fop-system/user/profile/fileSave',
    method: 'post',
    data
  })
}

// 查询授权角色
export function getAuthRole(userId) {
  return request({
    url: `/fop-system/user/authRole/${userId}`,
    method: 'get'
  })
}
export function getMyFiles() {
  return request({
    url: `/fop-system/user/profile/getFiles`,
    method: 'get'
  })
}

export function deletes(id) {
  return request({
    url: `/fop-system/user/profile/delFile/${id}`,
    method: 'get'
  })
}

// 保存授权角色
export function updateAuthRole(data) {
  return request({
    url: '/fop-system/user/authRole',
    method: 'put',
    params: data
  })
}

// 查询部门下拉树结构
export function deptTreeSelect() {
  return request({
    url: '/fop-system/user/deptTree',
    method: 'get'
  })
}

// 查询会议待办部门下拉树结构
export function deptTreeSelectMeeting() {
  return request({
    url: '/fop-system/user/deptTreeMeeting',
    method: 'get'
  })
}

// 获取岗位下拉信息
export function getSelect() {
  return request({
    url: '/fop-system/hr/dict',
    method: 'get'
  })
}

// 下载电子档案
export function filedownload(data) {
  return request({
    url: '/file/aws-s3/download',
    responseType: 'blob',
    method: 'post',
    data
  })
}

// 联表删除work_position_permit表权限
export function disablePermissions(userCode) {
  return request({
    url: `/fop-system/user/disablePermissions/${userCode}`,
    method: 'put',
  })
}

// 联表恢复work_position_permit表权限
export function ablePermissions(userCode) {
  return request({
    url: `/fop-system/user/ablePermissions/${userCode}`,
    method: 'put',
  })
}

export function sendCfca(data) {
  return request({
    url: '/fop-system/user/sendCfca',
    method: 'post',
    data
  })
}