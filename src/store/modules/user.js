import { casLogout, getInfo, casLogin, iamLogin } from '@/api/login'
import { getToken, setToken, removeToken } from '@/utils/auth'
import defAva from '@//assets/images/profile.png'
import { defineStore } from 'pinia'

const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken(),
    name: '',
    avatar: '',
    roles: [],
    permissions: [],
    num: 0
  }),
  actions: {

    // cas 登录获取token
    casLogin(query) {
      console.log('casLogin 接收到的参数:', query)
      return new Promise((resolve, reject) => {
        casLogin(query)
          .then((res) => {
            // log res
            if (res.token) {
              setToken(res.token.access_token)
              this.token = res.token.access_token
              this.handleUser(res)
              resolve(res)
            }
          })
          .catch((error) => {
            reject(error)
          })
      })
    },
    // iam登录获取token
    iamLogin(query = '') {
      console.log('iamLogin 接收到的参数:', query)
      return new Promise((resolve, reject) => {
        iamLogin(query)
          .then((res) => {
            if (res.token) {
              setToken(res.token.access_token)
              this.token = res.token.access_token
              resolve(res)
            }
          })
          .catch((error) => {
            reject(error)
          })
      })
    },
    handleUser(res) {
      const { user } = res
      const avatar = user.avatar === '' || user.avatar == null ? defAva : user.avatar

      if (res.roles && res.roles.length > 0) {
        // 验证返回的roles是否是一个非空数组
        this.roles = res.roles
        this.permissions = res.permissions
        this.num = res.num
      } else {
        this.roles = ['ROLE_DEFAULT']
      }
      this.name = user.userName
      this.avatar = avatar
    },
    // 获取用户信息
    getInfo() {
      return new Promise((resolve, reject) => {
        getInfo()
          .then((res) => {
            this.handleUser(res)
            resolve(res)
          })
          .catch((error) => {
            reject(error)
          })
      })
    },
    // 退出系统
    logOut() {
      return new Promise((resolve, reject) => {
        casLogout(this.token)
          .then((res) => {
            this.token = ''
            this.roles = []
            this.permissions = []
            this.num = 0
            removeToken()
            resolve(res)
          })
          .catch((error) => {
            removeToken()
            reject(error)
          })
      })
    },
    reader() {
      this.num = 0
    }
  }
})

export default useUserStore
