import request from '@/utils/request'

// 查询【请填写功能名称】列表
export function listOperation(query) {
  return request({
    url: '/system/operation/list',
    method: 'get',
    params: query
  })
}

// 查询【请填写功能名称】详细
export function getOperation(id) {
  return request({
    url: '/system/operation/' + id,
    method: 'get'
  })
}

// 新增【请填写功能名称】
export function addOperation(data) {
  return request({
    url: '/system/operation',
    method: 'post',
    data: data
  })
}

// 修改【请填写功能名称】
export function updateOperation(data) {
  return request({
    url: '/system/operation',
    method: 'put',
    data: data
  })
}

// 删除【请填写功能名称】
export function delOperation(id) {
  return request({
    url: '/system/operation/' + id,
    method: 'delete'
  })
}

/**
 * 查询用户使用次数统计列表（分页）
 * @param {Object} params - 查询参数
 * @param {number} params.userId - 用户ID（可选）
 * @param {string} params.startDate - 开始日期 yyyy-MM-dd（可选）
 * @param {string} params.endDate - 结束日期 yyyy-MM-dd（可选）
 * @param {number} params.pageNum - 页码
 * @param {number} params.pageSize - 每页条数
 */
export function listUserUsageStat(params) {
  return request({
    url: '/system/operation/getList',
    method: 'get',
    params: params
  })

  // return request({
  //   url: '/system/operation/list',
  //   method: 'get',
  //   params: params
  // })
}
