import request from '../utils/request'

export function getArticleList(params) {
  return request({
    url: '/articles',
    method: 'get',
    params
  })
}

export function getArticleDetail(id) {
  return request({
    url: `/articles/${id}`,
    method: 'get'
  })
}

export function saveDraft(data) {
  return request({
    url: '/articles',
    method: 'post',
    data
  })
}

export function updateArticle(data) {
  return request({
    url: '/articles',
    method: 'put',
    data
  })
}

export function publishArticle(id) {
  return request({
    url: `/articles/${id}/publish`,
    method: 'post'
  })
}

export function offlineArticle(id) {
  return request({
    url: `/articles/${id}/offline`,
    method: 'post'
  })
}

export function incrementViewCount(id) {
  return request({
    url: `/articles/${id}/view`,
    method: 'post'
  })
}

export function deleteArticle(id) {
  return request({
    url: `/articles/${id}`,
    method: 'delete'
  })
}
