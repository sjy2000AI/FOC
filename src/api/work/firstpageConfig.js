import request from '@/utils/request'

// 获取用户任务列表
export function getUserTaskList(userMypost) {
  return request({
    url: '/work/firstpageConfig/userTasks',
    method: 'get',
    params: { userMypost }
  })
}

// 获取用户团队表现列表
export function getTeamPerList(userMypost) {
  return request({
    url: '/work/firstpageConfig/teamPer',
    method: 'get',
    params: { userMypost }
  })
}

// 获取团队任务管理配置列表
export function getTeamTaskManageConfig(userMypost) {
  return request({
    url: '/work/firstpageConfig/teamTaskManage',
    method: 'get',
    params: { userMypost }
  })
}

// 获取用户首页展示数据
export function getUserHomeData(data) {
  return request({
    url: '/work/firstpageConfig/getHomeData',
    method: 'post',
    data: data
  })
}

// 获取团队任务预警数据列表
export function getTeamTaskWarnRisk(data) {
  return request({
    url: '/work/firstpageConfig/getTeamTaskWarnRisk',
    method: 'post',
    data
  })
}

// 获取团队任务管理数据列表
export function getTeamTaskManageData(data) {
  return request({
    url: '/work/firstpageConfig/getTeamTaskManageData',
    method: 'post',
    data
  })
}