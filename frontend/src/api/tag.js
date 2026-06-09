import request from '../utils/request'

export function getTagList() {
  return request({
    url: '/tags',
    method: 'get'
  })
}

export function getTagsByArticleId(articleId) {
  return request({
    url: `/tags/article/${articleId}`,
    method: 'get'
  })
}

export function addTag(data) {
  return request({
    url: '/tags',
    method: 'post',
    data
  })
}

export function deleteTag(id) {
  return request({
    url: `/tags/${id}`,
    method: 'delete'
  })
}
