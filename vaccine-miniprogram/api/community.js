const { get, post } = require('../utils/request')

// 获取帖子列表
const getPostList = (params) => {
  return get('/community/post/list', params)
}

// 获取帖子详情
const getPostDetail = (postId, incrementView = true) => {
  return get(`/community/post/${postId}`, { incrementView })
}

// 发布帖子
const createPost = (data) => {
  return post('/community/post', data)
}

// 点赞/取消点赞帖子
const togglePostLike = (postId) => {
  return post(`/community/post/${postId}/like`)
}

// 获取评论列表
const getCommentList = (postId) => {
  return get(`/community/comment/list/${postId}`)
}

// 发表评论
const createComment = (data) => {
  return post('/community/comment', data)
}

// 点赞/取消点赞评论
const toggleCommentLike = (commentId) => {
  return post(`/community/comment/${commentId}/like`)
}

module.exports = {
  getPostList,
  getPostDetail,
  createPost,
  togglePostLike,
  getCommentList,
  createComment,
  toggleCommentLike
}
