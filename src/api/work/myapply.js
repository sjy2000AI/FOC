import request from '@/utils/request'

// 查询我的申请列表
export function listMyapply(query) {
  return request({
    url: '/work/myapply/list',
    method: 'get',
    params: query
  })
}

// 查询参考申请列表
export function listMyapplyCan(query) {
  return request({
    url: '/work/myapply/listCan',
    method: 'get',
    params: query
  })
}


// 查询建设待办列表
export function listNonApply(query) {
  return request({
    url: '/work/myapply/SuggestNonList',
    method: 'get',
    params: query
  })
}

// 查询建设待办列表
export function listDeptApply(query) {
  return request({
    url: '/work/myapply/SuggestList',
    method: 'get',
    params: query
  })
}

// 查询我的申请列表(瑕疵）
export function listMyapplyFlaw(query) {
  return request({
    url: '/work/myapply/flawList',
    method: 'get',
    params: query
  })
}

// 查询我的申请列表(质量抽检）
export function listMyapplyQua(query) {
  return request({
    url: '/work/myapply/quaList',
    method: 'get',
    params: query
  })
}

// 查询我的申请列表(改善建议报表)
export function listMyapplySuggest(query) {
  return request({
    url: '/work/myapply/suggestReportList',
    method: 'get',
    params: query
  })
}

// 获取我的申请全量数据
export function listAllMyapply() {
  return request({
    url: '/work/myapply/listAll',
    method: 'get'
  })
}

// 查询我的申请详细
export function getMyapply(id) {
  return request({
    url: '/work/myapply/' + id,
    method: 'get'
  })
}

/** 作业标准变更-标准文件名称下拉（原字典 work_event_type） */
export function listJobStdFileOptions() {
  return request({
    url: '/work/myapply/jobStdFileOptions',
    method: 'get'
  })
}

/** 培训课件建议-课件名称下拉（原字典 px_kj） */
export function listCoursewareOptions() {
  return request({
    url: '/work/myapply/coursewareOptions',
    method: 'get'
  })
}


export function getMyapplySuggestion(suggestionNumber) {
  return request({
    url: `/work/myapply/su/${suggestionNumber}`,
    method: 'get'
  })
}


// 新增我的申请
export function addMyapply(data) {
  return request({
    url: '/work/myapply',
    method: 'post',
    data: data
  })
}

// 新增我的申请（直接发起流程）
export function submitMyapply(data) {
  return request({
    url: '/work/myapply/submit',
    method: 'post',
    data: data
  })
}

// 修改我的申请
export function updateMyapply(data) {
  return request({
    url: '/work/myapply',
    method: 'put',
    data: data
  })
}

// 修改我的申请
export function updateMyapplyDiec(data) {
  return request({
    url: '/work/myapply/editDirect',
    method: 'post',
    data: data
  })
}

// 删除我的申请
export function delMyapply(params) {
  // 从对象中提取 id 和 deletedReason（必须解构，否则变量未定义）
  const { id, deletedReason } = params;

  // 处理 id：防止是对象，避免 URL 出现 [object Object]
  const validId = typeof id === 'object'
    ? (id?.id ? String(id.id) : '')
    : String(id || '');

  // 校验必填项
  if (!validId) return Promise.reject(new Error('无效的申请ID'));
  if (!deletedReason?.trim()) return Promise.reject(new Error('请填写作废原因'));

  return request({
    url: '/work/myapply/' + validId, // 路径传处理后的 id
    method: 'delete',
    data: { deletedReason: deletedReason.trim() }, // 传递作废原因（已定义）
    headers: { 'Content-Type': 'application/json' }
  });
}

export function delFile(id) {
  return request({
    url: `/work/myapply/delFile/${id}`,
    method: 'get'
  })
}

export function updateRemarkApi(data) {
  return request({
    url: '/work/myapply/remark',
    method: 'put',
    data: data
  });
}

// 根据请求ID获取待办信息
export function getTodoByRequestId(targetRequestId) {
  return request({
    url: '/work/myapply/by-request-id',
    method: 'post',
    params: {
      targetRequestId: targetRequestId
    }
  })
}

export function updateAction9(documentNumber) {
  return request({
    url: '/work/EpmpendingFlow/action9',
    method: 'post',
    params: {
      documentNumber: documentNumber
    }
  })
}

export function updateAction8(documentNumber) {
  return request({
    url: '/work/EpmpendingFlow/action8',
    method: 'post',
    params: {
      documentNumber: documentNumber
    }
  })
}


//作业代办获取已完成单量等
export function getCount() {
  return request({
    url: '/work/myapply/getCount',
    method: 'get',
  });
}

// 保存或更新流转节点（根据 documentNumber）
export function saveOrUpdateTurnoverNode(documentNumber) {
  return request({
    url: '/work/myapply/saveOrUpdate',
    method: 'post',
    params: {
      documentNumber: documentNumber
    }
  })
}