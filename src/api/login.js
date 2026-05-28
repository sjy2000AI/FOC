import request from '@/utils/request'

// 登录方法
// export function login(username, password, code, uuid) {
//   return request({
//     url: '/fop-auth/login',
//     headers: {
//       isToken: false
//     },
//     method: 'post',
//     data: { username, password, code, uuid }
//   })
// }

// cas登录方法
export function casLogin(query) {
  return request({
    url: '/fop-auth/casLogin',
    headers: {
      isToken: false
    },
    method: 'get',
    params: query
  })
}

// iam登录方法
export function iamLogin(query) {
  return request({
    url: '/fop-auth/iamLogin',
    headers: {
      isToken: false
    },
    method: 'get',
    params: query
  })
}

// 注册方法
export function register(data) {
  return request({
    url: '/fop-auth/register',
    headers: {
      isToken: false
    },
    method: 'post',
    data
  })
}

// 刷新方法
export function refreshToken() {
  return request({
    url: '/fop-auth/refresh',
    method: 'post'
  })
}

// 获取用户详细信息
export function getInfo() {
  return request({
    url: '/fop-system/user/getInfo',
    method: 'get'
  })
}

// 退出方法
export function logout() {
  return request({
    url: '/fop-auth/logout',
    method: 'delete'
  })
}

// cas退出方法
export function casLogout() {
  return request({
    url: '/fop-auth/casLogout',
    method: 'delete'
  })
}

// 获取验证码
export function getCodeImg() {
  return request({
    url: '/code',
    headers: {
      isToken: false
    },
    method: 'get',
    timeout: 20000
  })
}
