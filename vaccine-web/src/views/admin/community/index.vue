<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>社区帖子管理</span>
          <el-button type="primary" @click="activeTab = 'comment'">
            <el-icon><ChatDotSquare /></el-icon>
            评论管理
          </el-button>
        </div>
      </template>

      <!-- Tab切换 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="帖子管理" name="post" />
        <el-tab-pane label="评论管理" name="comment" />
      </el-tabs>

      <!-- 帖子管理 -->
      <div v-if="activeTab === 'post'">
        <!-- 搜索栏 -->
        <el-form :inline="true" :model="postQuery" class="search-form">
          <el-form-item label="标题">
            <el-input
              v-model="postQuery.title"
              placeholder="请输入标题"
              clearable
              style="width: 200px"
            />
          </el-form-item>
          <el-form-item label="作者">
            <el-input
              v-model="postQuery.authorName"
              placeholder="请输入作者姓名"
              clearable
              style="width: 150px"
            />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="postQuery.isTop" placeholder="请选择" clearable style="width: 120px">
              <el-option label="已置顶" :value="1" />
              <el-option label="未置顶" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item label="帖子状态">
            <el-select v-model="postQuery.status" placeholder="请选择" clearable style="width: 120px">
              <el-option label="正常" :value="1" />
              <el-option label="已隐藏" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handlePostQuery">查询</el-button>
            <el-button @click="handlePostReset">重置</el-button>
          </el-form-item>
        </el-form>

        <!-- 帖子表格 -->
        <el-table :data="postList" v-loading="postLoading" border stripe>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
          <el-table-column prop="authorName" label="作者" width="120" />
          <el-table-column label="图片" width="100">
            <template #default="{ row }">
              <el-image
                v-if="row.images && row.images.length > 0"
                :src="row.images[0]"
                style="width: 60px; height: 60px"
                fit="cover"
                :preview-src-list="row.images"
              />
              <span v-else class="text-muted">无</span>
            </template>
          </el-table-column>
          <el-table-column prop="likeCount" label="点赞数" width="100" />
          <el-table-column prop="commentCount" label="评论数" width="100" />
          <el-table-column label="置顶" width="100">
            <template #default="{ row }">
              <el-tag :type="row.isTop === 1 ? 'danger' : 'info'" size="small">
                {{ row.isTop === 1 ? '已置顶' : '未置顶' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="发布时间" width="180" />
          <el-table-column label="操作" width="340">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="handleViewPost(row)">查看</el-button>
              <el-button
                v-if="row.isTop === 0"
                type="warning"
                size="small"
                @click="handleTopPost(row, 1)"
              >
                置顶
              </el-button>
              <el-button
                v-else
                type="info"
                size="small"
                @click="handleTopPost(row, 0)"
              >
                取消置顶
              </el-button>
              <el-button type="danger" size="small" @click="handleDeletePost(row)">删除</el-button>
              <el-button
                v-if="row.status !== 2"
                type="info"
                size="small"
                @click="handleHidePost(row)"
              >隐藏</el-button>
              <el-button
                v-else
                type="success"
                size="small"
                @click="handleUnhidePost(row)"
              >取消隐藏</el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <el-pagination
          v-model:current-page="postQuery.pageNum"
          v-model:page-size="postQuery.pageSize"
          :total="postTotal"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handlePostQuery"
          @current-change="handlePostQuery"
          class="pagination"
        />
      </div>

      <!-- 评论管理 -->
      <div v-if="activeTab === 'comment'">
        <!-- 搜索栏 -->
        <el-form :inline="true" :model="commentQuery" class="search-form">
          <el-form-item label="评论内容">
            <el-input
              v-model="commentQuery.content"
              placeholder="请输入评论内容"
              clearable
              style="width: 200px"
            />
          </el-form-item>
          <el-form-item label="评论人">
            <el-input
              v-model="commentQuery.userName"
              placeholder="请输入评论人姓名"
              clearable
              style="width: 150px"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleCommentQuery">查询</el-button>
            <el-button @click="handleCommentReset">重置</el-button>
          </el-form-item>
        </el-form>

        <!-- 评论表格 -->
        <el-table :data="commentList" v-loading="commentLoading" border stripe>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="postTitle" label="所属帖子" min-width="180" show-overflow-tooltip />
          <el-table-column prop="content" label="评论内容" min-width="200" show-overflow-tooltip />
          <el-table-column prop="userName" label="评论人" width="120" />
          <el-table-column prop="createTime" label="评论时间" width="180" />
          <el-table-column label="操作" width="250">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="handleViewComment(row)">查看</el-button>
              <el-button type="warning" size="small" @click="handleViewCommentPost(row)">查看帖子</el-button>
              <el-button type="danger" size="small" @click="handleDeleteComment(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <el-pagination
          v-model:current-page="commentQuery.pageNum"
          v-model:page-size="commentQuery.pageSize"
          :total="commentTotal"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleCommentQuery"
          @current-change="handleCommentQuery"
          class="pagination"
        />
      </div>
    </el-card>

    <!-- 帖子详情对话框 -->
    <el-dialog
      v-model="postDetailVisible"
      title="帖子详情"
      width="700px"
    >
      <el-descriptions :column="2" border v-if="currentPost">
        <el-descriptions-item label="ID">{{ currentPost.id }}</el-descriptions-item>
        <el-descriptions-item label="作者">{{ currentPost.authorName }}</el-descriptions-item>
        <el-descriptions-item label="标题" :span="2">{{ currentPost.title }}</el-descriptions-item>
        <el-descriptions-item label="内容" :span="2">
          <div class="content-preview">{{ currentPost.content }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="图片" :span="2" v-if="currentPost.images && currentPost.images.length > 0">
          <div class="image-list">
            <el-image
              v-for="(img, index) in currentPost.images"
              :key="index"
              :src="img"
              style="width: 100px; height: 100px; margin-right: 10px"
              fit="cover"
              :preview-src-list="currentPost.images"
            />
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="点赞数">{{ currentPost.likeCount }}</el-descriptions-item>
        <el-descriptions-item label="评论数">{{ currentPost.commentCount }}</el-descriptions-item>
        <el-descriptions-item label="是否置顶">
          <el-tag :type="currentPost.isTop === 1 ? 'danger' : 'info'">
            {{ currentPost.isTop === 1 ? '已置顶' : '未置顶' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="发布时间">{{ currentPost.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 评论详情对话框 -->
    <el-dialog
      v-model="commentDetailVisible"
      title="评论详情"
      width="600px"
    >
      <el-descriptions :column="1" border v-if="currentComment">
        <el-descriptions-item label="ID">{{ currentComment.id }}</el-descriptions-item>
        <el-descriptions-item label="所属帖子">{{ currentComment.postTitle }}</el-descriptions-item>
        <el-descriptions-item label="评论人">{{ currentComment.userName }}</el-descriptions-item>
        <el-descriptions-item label="评论内容">
          <div class="content-preview">{{ currentComment.content }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="评论时间">{{ currentComment.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ChatDotSquare } from '@element-plus/icons-vue'
import {
  getCommunityPostPage,
  deleteCommunityPost,
  topCommunityPost,
  hideCommunityPost,
  unhideCommunityPost,
  getCommunityCommentPage,
  deleteCommunityComment
} from '@/api/community'

// Tab选项卡
const activeTab = ref('post')

// 帖子查询参数
const postQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  title: '',
  authorName: '',
  isTop: null
})

// 帖子数据
const postList = ref([])
const postTotal = ref(0)
const postLoading = ref(false)

// 评论查询参数
const commentQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  content: '',
  userName: ''
})

// 评论数据
const commentList = ref([])
const commentTotal = ref(0)
const commentLoading = ref(false)

// 详情对话框
const postDetailVisible = ref(false)
const commentDetailVisible = ref(false)
const currentPost = ref(null)
const currentComment = ref(null)

// 获取帖子列表
const getPostList = async () => {
  postLoading.value = true
  try {
    const res = await getCommunityPostPage(postQuery)
    postList.value = res.data.records
    postTotal.value = res.data.total
  } catch (error) {
    console.error('获取帖子列表失败', error)
    ElMessage.error('获取帖子列表失败')
  } finally {
    postLoading.value = false
  }
}

// 获取评论列表
const getCommentList = async () => {
  commentLoading.value = true
  try {
    const res = await getCommunityCommentPage(commentQuery)
    commentList.value = res.data.records
    commentTotal.value = res.data.total
  } catch (error) {
    console.error('获取评论列表失败', error)
    ElMessage.error('获取评论列表失败')
  } finally {
    commentLoading.value = false
  }
}

// Tab切换
const handleTabChange = (tab) => {
  if (tab === 'post') {
    getPostList()
  } else {
    getCommentList()
  }
}

// 帖子查询
const handlePostQuery = () => {
  postQuery.pageNum = 1
  getPostList()
}

// 帖子重置
const handlePostReset = () => {
  postQuery.title = ''
  postQuery.authorName = ''
  postQuery.isTop = null
  handlePostQuery()
}

// 评论查询
const handleCommentQuery = () => {
  commentQuery.pageNum = 1
  getCommentList()
}

// 评论重置
const handleCommentReset = () => {
  commentQuery.content = ''
  commentQuery.userName = ''
  handleCommentQuery()
}

// 查看帖子
const handleViewPost = (row) => {
  currentPost.value = row
  postDetailVisible.value = true
}

// 置顶/取消置顶帖子
const handleTopPost = async (row, isTop) => {
  const action = isTop === 1 ? '置顶' : '取消置顶'
  try {
    await ElMessageBox.confirm(
      `确定要${action}此帖子吗？`,
      `${action}确认`,
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await topCommunityPost(row.id, isTop)
    ElMessage.success(`${action}成功`)
    getPostList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(`${action}失败`, error)
      ElMessage.error(`${action}失败`)
    }
  }
}

// 删除帖子
const handleDeletePost = async (row) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除此帖子吗？删除后无法恢复！',
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await deleteCommunityPost(row.id)
    ElMessage.success('删除成功')
    getPostList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败', error)
      ElMessage.error('删除失败')
    }
  }
}

// 查看评论
const handleViewComment = (row) => {
  currentComment.value = row
  commentDetailVisible.value = true
}

// 查看评论所属帖子
const handleViewCommentPost = (row) => {
  // 切换到帖子Tab，找到对应帖子并打开详情
  const post = postList.value.find(p => p.id === row.postId)
  if (post) {
    handleViewPost(post)
  } else {
    // 帖子不在当前页，直接用评论中的信息展示
    activeTab.value = 'post'
    postQuery.title = row.postTitle
    postQuery.pageNum = 1
    getPostList()
  }
}

// 删除评论
const handleDeleteComment = async (row) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除此评论吗？删除后无法恢复！',
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await deleteCommunityComment(row.id)
    ElMessage.success('删除成功')
    getCommentList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败', error)
      ElMessage.error('删除失败')
    }
  }
}

// 隐藏帖子
const handleHidePost = async (row) => {
  try {
    await hideCommunityPost(row.id)
    ElMessage.success('已隐藏')
    getPostList()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 取消隐藏帖子
const handleUnhidePost = async (row) => {
  try {
    await unhideCommunityPost(row.id)
    ElMessage.success('已取消隐藏')
    getPostList()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 初始化
onMounted(() => {
  getPostList()
})
</script>

<style scoped>
.page-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}

.text-muted {
  color: #909399;
}

.content-preview {
  max-height: 300px;
  overflow-y: auto;
  white-space: pre-wrap;
  word-break: break-word;
  line-height: 1.6;
}

.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
</style>
