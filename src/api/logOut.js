import axios from 'axios'
import { getToken } from '@/utils/auth'

// 定义API服务
// cas退出方法
export default function casLogout() {
  // 使用axios或其他HTTP库发送请求
  return axios.delete('/fop-auth/casLogout', {
    baseURL: import.meta.env.VITE_APP_BASE_API,
    headers: {
      Authorization: `Bearer ${getToken()}`
    }
  })
}
