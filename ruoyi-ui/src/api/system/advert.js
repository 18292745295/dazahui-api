import request from '@/utils/request'

// 查询微信广告类型配置列表
export function listConfig(query) {
  return request({
    url: '/system/toolAdvertisementConfig/list',
    method: 'get',
    params: query
  })
}

// 查询微信广告类型配置详细
export function getConfig(id) {
  return request({
    url: '/system/toolAdvertisementConfig/' + id,
    method: 'get'
  })
}

// 新增微信广告类型配置
export function addConfig(data) {
  return request({
    url: '/system/toolAdvertisementConfig',
    method: 'post',
    data: data
  })
}

// 修改微信广告类型配置
export function updateConfig(data) {
  return request({
    url: '/system/toolAdvertisementConfig',
    method: 'put',
    data: data
  })
}

// 删除微信广告类型配置
export function delConfig(id) {
  return request({
    url: '/system/toolAdvertisementConfig/' + id,
    method: 'delete'
  })
}
