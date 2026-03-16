import request from '@/utils/request'

/**
 * 分页查询社区帖子
 */
export function getCommunityPostPage(params) {
  return request({
    url: '/admin/community/post/page',
    method: 'get',
    params
  })
}

/**
 * 删除社区帖子
 */
export function deleteCommunityPost(id) {
  return request({
    url: `/admin/community/post/${id}`,
    method: 'delete'
  })
}

/**
 * 置顶/取消置顶帖子
 */
export function topCommunityPost(id, isTop) {
  return request({
    url: `/admin/community/post/${id}/top`,
    method: 'put',
    params: { isTop }
  })
}

/**
 * 分页查询社区评论
 */
export function getCommunityCommentPage(params) {
  return request({
    url: '/admin/community/comment/page',
    method: 'get',
    params
  })
}

/**
 * 删除社区评论
 */
export function deleteCommunityComment(id) {
  return request({
    url: `/admin/community/comment/${id}`,
    method: 'delete'
  })
}

/**
 * 获取帖子详情
 */
export function getCommunityPostDetail(id) {
  return request({
    url: `/admin/community/post/${id}`,
    method: 'get'
  })
}

export function hideCommunityPost(id) {
  return request({ url: `/admin/community/post/${id}/hide`, method: 'put' })
}

export function unhideCommunityPost(id) {
  return request({ url: `/admin/community/post/${id}/unhide`, method: 'put' })
}
