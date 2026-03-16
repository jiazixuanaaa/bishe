<template>
  <div class="page-container">
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <!-- Tab1: 系统公告 -->
      <el-tab-pane label="系统公告" name="announcement">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>系统公告列表</span>
              <el-button type="primary" @click="handleSendMessage">
                <el-icon><Promotion /></el-icon>
                发布公告
              </el-button>
            </div>
          </template>

          <el-table :data="announcementList" v-loading="announcementLoading" border stripe>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="title" label="公告标题" min-width="180" show-overflow-tooltip />
            <el-table-column prop="content" label="公告内容" min-width="200" show-overflow-tooltip />
            <el-table-column label="接收范围" width="120">
              <template #default="{ row }">
                <el-tag size="small">{{ row.receiverName || '全部用户' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="sendTime" label="发布时间" width="180" />
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <div class="action-buttons">
                  <el-button type="primary" size="small" @click="handleView(row)">查看</el-button>
                  <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>

          <el-pagination
            v-model:current-page="annQueryParams.pageNum"
            v-model:page-size="annQueryParams.pageSize"
            :total="announcementTotal"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="loadAnnouncements"
            @current-change="loadAnnouncements"
            class="pagination"
          />
        </el-card>
      </el-tab-pane>

      <!-- Tab2: 自动通知统计 -->
      <el-tab-pane label="自动通知统计" name="autoStats">
        <el-row :gutter="20" class="stats-row">
          <el-col :span="6">
            <el-card shadow="hover" class="stats-card">
              <div class="stats-number primary">{{ messageStats.todayCount || 0 }}</div>
              <div class="stats-label">今日发送总数</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="stats-card">
              <div class="stats-number success">{{ messageStats.todayTypeCounts?.vaccination || 0 }}</div>
              <div class="stats-label">今日接种提醒</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="stats-card">
              <div class="stats-number warning">{{ messageStats.todayTypeCounts?.appointment || 0 }}</div>
              <div class="stats-label">今日预约提醒</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="stats-card">
              <div class="stats-number danger">{{ messageStats.todayTypeCounts?.overdue || 0 }}</div>
              <div class="stats-label">今日逾期提醒</div>
            </el-card>
          </el-col>
        </el-row>

        <el-card header="累计通知统计">
          <el-row :gutter="20">
            <el-col :span="6">
              <div class="total-item">
                <div class="total-count">{{ messageStats.total || 0 }}</div>
                <div class="total-label">消息总数</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="total-item">
                <div class="total-count">{{ messageStats.readCount || 0 }}</div>
                <div class="total-label">已读</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="total-item">
                <div class="total-count">{{ messageStats.unreadCount || 0 }}</div>
                <div class="total-label">未读</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="total-item">
                <div class="total-count">{{ readRate }}</div>
                <div class="total-label">已读率</div>
              </div>
            </el-col>
          </el-row>
        </el-card>

        <el-card header="各类型累计统计" style="margin-top: 20px">
          <el-table :data="typeStatsTable" border stripe>
            <el-table-column prop="typeName" label="通知类型" width="150" />
            <el-table-column prop="count" label="累计发送" width="150" />
            <el-table-column prop="todayCount" label="今日发送" width="150" />
            <el-table-column label="占比">
              <template #default="{ row }">
                <el-progress :percentage="row.percentage" :color="row.color" />
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 发布公告对话框 -->
    <el-dialog v-model="sendDialogVisible" title="发布公告" width="600px" :close-on-click-modal="false">
      <el-form ref="sendFormRef" :model="sendForm" :rules="sendFormRules" label-width="100px">
        <el-form-item label="发送范围" prop="sendType">
          <el-radio-group v-model="sendForm.sendType">
            <el-radio value="all">全部用户</el-radio>
            <el-radio value="clinic">指定门诊</el-radio>
            <el-radio value="user">指定用户</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="sendForm.sendType === 'clinic'" label="选择门诊" prop="clinicId">
          <el-select v-model="sendForm.clinicId" placeholder="请选择门诊" style="width: 100%">
            <el-option v-for="clinic in clinicList" :key="clinic.id" :label="clinic.clinicName" :value="clinic.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="sendForm.sendType === 'user'" label="选择用户" prop="userId">
          <el-select v-model="sendForm.userId" placeholder="请输入用户姓名搜索" filterable remote :remote-method="searchUsers" :loading="userLoading" style="width: 100%">
            <el-option v-for="user in userList" :key="user.id" :label="`${user.username} (${user.phone})`" :value="user.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="sendForm.title" placeholder="请输入公告标题" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="公告内容" prop="content">
          <el-input v-model="sendForm.content" type="textarea" :rows="5" placeholder="请输入公告内容" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sendDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitSend" :loading="sendLoading">发布</el-button>
      </template>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <el-dialog v-model="detailVisible" title="公告详情" width="600px">
      <el-descriptions :column="1" border v-if="currentRow">
        <el-descriptions-item label="ID">{{ currentRow.id }}</el-descriptions-item>
        <el-descriptions-item label="标题">{{ currentRow.title }}</el-descriptions-item>
        <el-descriptions-item label="内容">
          <div class="content-preview">{{ currentRow.content }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="接收范围">{{ currentRow.receiverName || '全部用户' }}</el-descriptions-item>
        <el-descriptions-item label="发布时间">{{ currentRow.sendTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Promotion } from '@element-plus/icons-vue'
import { getMessagePage, sendMessage, sendBatchMessage, deleteMessage, getMessageStats } from '@/api/message'
import { getEnabledClinics } from '@/api/clinic'
import { getUserPage } from '@/api/user'

const activeTab = ref('announcement')

// ========== 系统公告 ==========
const annQueryParams = reactive({ pageNum: 1, pageSize: 10 })
const announcementList = ref([])
const announcementTotal = ref(0)
const announcementLoading = ref(false)

const loadAnnouncements = async () => {
  announcementLoading.value = true
  try {
    const res = await getMessagePage({ ...annQueryParams, type: 'system' })
    announcementList.value = res.data.records
    announcementTotal.value = res.data.total
  } catch (error) {
    console.error('获取公告列表失败', error)
  } finally {
    announcementLoading.value = false
  }
}

// ========== 自动通知统计 ==========
const messageStats = ref({})

const loadStats = async () => {
  try {
    const res = await getMessageStats()
    messageStats.value = res.data
  } catch (error) {
    console.error('获取消息统计失败', error)
  }
}

const readRate = computed(() => {
  const total = messageStats.value.total || 0
  if (total === 0) return '0%'
  return Math.round((messageStats.value.readCount || 0) / total * 100) + '%'
})

const typeStatsTable = computed(() => {
  const tc = messageStats.value.typeCounts || {}
  const ttc = messageStats.value.todayTypeCounts || {}
  const total = messageStats.value.total || 1
  const types = [
    { key: 'system', typeName: '系统公告', color: '#409eff' },
    { key: 'vaccination', typeName: '接种提醒', color: '#67c23a' },
    { key: 'appointment', typeName: '预约提醒', color: '#e6a23c' },
    { key: 'overdue', typeName: '逾期提醒', color: '#f56c6c' }
  ]
  return types.map(t => ({
    ...t,
    count: tc[t.key] || 0,
    todayCount: ttc[t.key] || 0,
    percentage: Math.round(((tc[t.key] || 0) / total) * 100)
  }))
})

// ========== Tab切换 ==========
const handleTabChange = (tab) => {
  if (tab === 'announcement') loadAnnouncements()
  else loadStats()
}

// ========== 发布公告 ==========
const sendDialogVisible = ref(false)
const sendLoading = ref(false)
const sendFormRef = ref()
const sendForm = reactive({ sendType: 'all', clinicId: null, userId: null, title: '', content: '' })
const sendFormRules = {
  sendType: [{ required: true, message: '请选择发送范围', trigger: 'change' }],
  clinicId: [{ required: true, message: '请选择门诊', trigger: 'change' }],
  userId: [{ required: true, message: '请选择用户', trigger: 'change' }],
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }]
}
const clinicList = ref([])
const userList = ref([])
const userLoading = ref(false)

const handleSendMessage = () => {
  sendForm.sendType = 'all'
  sendForm.clinicId = null
  sendForm.userId = null
  sendForm.title = ''
  sendForm.content = ''
  sendFormRef.value?.clearValidate()
  sendDialogVisible.value = true
}

const searchUsers = async (query) => {
  if (!query) return
  userLoading.value = true
  try {
    const res = await getUserPage({ pageNum: 1, pageSize: 20, username: query })
    userList.value = res.data.records
  } catch (error) {
    console.error('搜索用户失败', error)
  } finally {
    userLoading.value = false
  }
}

const handleSubmitSend = async () => {
  try {
    await sendFormRef.value.validate()
    sendLoading.value = true
    const dto = { type: 'system', title: sendForm.title, content: sendForm.content, sendType: sendForm.sendType }
    if (sendForm.sendType === 'user') {
      await sendMessage({ ...dto, receiverId: sendForm.userId })
    } else {
      if (sendForm.sendType === 'clinic') dto.clinicId = sendForm.clinicId
      await sendBatchMessage(dto)
    }
    ElMessage.success('发布成功')
    sendDialogVisible.value = false
    loadAnnouncements()
  } catch (error) {
    if (error !== false) ElMessage.error('发布失败')
  } finally {
    sendLoading.value = false
  }
}

// ========== 查看 / 删除 ==========
const detailVisible = ref(false)
const currentRow = ref(null)

const handleView = (row) => {
  currentRow.value = row
  detailVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此公告吗？', '删除确认', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    await deleteMessage(row.id)
    ElMessage.success('删除成功')
    loadAnnouncements()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

// ========== 初始化 ==========
onMounted(() => {
  loadAnnouncements()
  loadClinics()
})

const loadClinics = async () => {
  try {
    const res = await getEnabledClinics()
    clinicList.value = res.data
  } catch (error) {
    console.error('加载门诊列表失败', error)
  }
}
</script>

<style scoped>
.page-container { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.pagination { margin-top: 20px; justify-content: flex-end; }
.content-preview { max-height: 300px; overflow-y: auto; white-space: pre-wrap; word-break: break-word; line-height: 1.6; }
.action-buttons { display: flex; gap: 8px; }

.stats-row { margin-bottom: 20px; }
.stats-card { text-align: center; padding: 20px 0; }
.stats-number { font-size: 36px; font-weight: bold; line-height: 1; margin-bottom: 10px; }
.stats-number.primary { color: #409eff; }
.stats-number.success { color: #67c23a; }
.stats-number.warning { color: #e6a23c; }
.stats-number.danger { color: #f56c6c; }
.stats-label { font-size: 14px; color: rgba(255,255,255,0.45); }

.total-item { text-align: center; padding: 15px 0; }
.total-count { font-size: 28px; font-weight: bold; color: rgba(255,255,255,0.9); margin-bottom: 8px; }
.total-label { font-size: 14px; color: rgba(255,255,255,0.45); }
</style>
