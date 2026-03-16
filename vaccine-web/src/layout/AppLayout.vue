<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '200px'" class="layout-aside" :style="{ backgroundColor: sidebarBg }">
      <div class="logo">
        <el-icon v-if="isCollapse"><component :is="collapseIcon" /></el-icon>
        <span v-else>{{ logoText }}</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        :background-color="sidebarBg"
        text-color="#bfcbd9"
        active-text-color="#36d1dc"
        router
      >
        <el-menu-item v-for="item in menuList" :key="item.path" :index="item.path">
          <el-icon><component :is="item.meta.icon" /></el-icon>
          <template #title>{{ item.meta.title }}</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon class="collapse-icon" @click="isCollapse = !isCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: dashboardPath }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentRoute.meta.title">{{ currentRoute.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" icon="UserFilled" />
              <span class="username">{{ userStore.userInfo[userNameField] || defaultUserName }}</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="password">修改密码</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="layout-main">
        <canvas ref="starCanvas" class="star-canvas"></canvas>
        <div class="main-content">
          <router-view v-slot="{ Component }">
            <transition name="fade-transform" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </div>
      </el-main>
    </el-container>

    <!-- 个人中心对话框 -->
    <el-dialog v-model="profileVisible" title="个人中心" width="400px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="用户名">{{ userStore.userInfo.username }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ userStore.userInfo[userNameField] || defaultUserName }}</el-descriptions-item>
        <el-descriptions-item label="角色">{{ userStore.userInfo.role === 'admin' ? '管理员' : '医护人员' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 修改密码对话框 -->
    <el-dialog v-model="passwordVisible" title="修改密码" width="400px">
      <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="80px">
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordVisible = false">取消</el-button>
        <el-button type="primary" :loading="passwordLoading" @click="submitPassword">确定</el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { changePassword } from '@/api/auth'

const props = defineProps({
  sidebarBg: { type: String, default: '#001529' },
  logoText: { type: String, default: '系统管理' },
  collapseIcon: { type: String, default: 'Setting' },
  routeName: { type: String, default: 'Admin' },
  dashboardPath: { type: String, default: '/admin/dashboard' },
  userNameField: { type: String, default: 'adminName' },
  defaultUserName: { type: String, default: '管理员' }
})

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)
const profileVisible = ref(false)
const passwordVisible = ref(false)
const passwordLoading = ref(false)
const passwordFormRef = ref(null)

const currentRoute = computed(() => route)
const activeMenu = computed(() => route.path)
const menuList = computed(() => {
  const parentRoute = router.getRoutes().find(r => r.name === props.routeName)
  return parentRoute?.children || []
})

// Grok风格星空背景
const starCanvas = ref(null)
let starAnimId = null

const initStarfield = () => {
  const canvas = starCanvas.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  const parent = canvas.parentElement
  let w, h, stars

  const resize = () => {
    w = canvas.width = parent.clientWidth
    h = canvas.height = parent.clientHeight
  }

  const createStars = () => {
    stars = Array.from({ length: 300 }, () => ({
      x: Math.random() * w,
      y: Math.random() * h,
      r: Math.random() * 0.8 + 0.2,
      alpha: Math.random() * 0.4 + 0.08,
      speed: Math.random() * 0.003 + 0.001,
      phase: Math.random() * Math.PI * 2,
      vx: (Math.random() - 0.5) * 0.15,
      vy: (Math.random() - 0.5) * 0.15
    }))
  }

  let time = 0
  const draw = () => {
    ctx.fillStyle = '#0d1117'
    ctx.fillRect(0, 0, w, h)
    time += 0.016

    stars.forEach(s => {
      s.x += s.vx
      s.y += s.vy
      if (s.x < 0) s.x = w
      if (s.x > w) s.x = 0
      if (s.y < 0) s.y = h
      if (s.y > h) s.y = 0

      const twinkle = Math.sin(time * s.speed * 60 + s.phase) * 0.15 + 0.85
      ctx.beginPath()
      ctx.arc(s.x, s.y, s.r, 0, Math.PI * 2)
      ctx.fillStyle = `rgba(255,255,255,${s.alpha * twinkle})`
      ctx.fill()
    })

    starAnimId = requestAnimationFrame(draw)
  }

  resize()
  createStars()
  draw()

  const ro = new ResizeObserver(() => { resize(); createStars() })
  ro.observe(parent)

  return () => {
    ro.disconnect()
    if (starAnimId) cancelAnimationFrame(starAnimId)
  }
}

let cleanupStar = null
onMounted(() => {
  cleanupStar = initStarfield()
})
onBeforeUnmount(() => {
  cleanupStar?.()
})

const passwordForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })
const passwordRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.value.newPassword) {
          callback(new Error('两次密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const submitPassword = async () => {
  await passwordFormRef.value.validate()
  passwordLoading.value = true
  try {
    await changePassword({
      oldPassword: passwordForm.value.oldPassword,
      newPassword: passwordForm.value.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    passwordVisible.value = false
    await userStore.logout()
    router.push('/login')
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '修改失败')
  } finally {
    passwordLoading.value = false
  }
}

const handleCommand = async (command) => {
  switch (command) {
    case 'profile':
      profileVisible.value = true
      break
    case 'password':
      passwordForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
      passwordVisible.value = true
      break
    case 'logout':
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        await userStore.logout()
        ElMessage.success('已退出登录')
        router.push('/login')
      })
      break
  }
}
</script>

<style lang="scss" scoped>
.layout-container {
  height: 100vh;

  .layout-aside {
    transition: width 0.3s;
    border-right: 1px solid rgba(255, 255, 255, 0.08);

    .logo {
      height: 60px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      font-size: 18px;
      font-weight: bold;
      border-bottom: 1px solid rgba(255, 255, 255, 0.1);
      .el-icon { font-size: 24px; }
    }

    .el-menu { border-right: none; }
  }

  .layout-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    background-color: rgba(8, 10, 18, 0.88);
    backdrop-filter: blur(16px);
    border-bottom: 1px solid rgba(255, 255, 255, 0.05);
    padding: 0 20px;

    .header-left {
      display: flex;
      align-items: center;
      .collapse-icon {
        font-size: 20px;
        margin-right: 20px;
        cursor: pointer;
        color: rgba(255, 255, 255, 0.55);
        &:hover { color: #36d1dc; }
      }
      :deep(.el-breadcrumb__inner) { color: rgba(255, 255, 255, 0.45) !important; }
      :deep(.el-breadcrumb__inner.is-link) { color: rgba(255, 255, 255, 0.65) !important; &:hover { color: #36d1dc !important; } }
      :deep(.el-breadcrumb__separator) { color: rgba(255, 255, 255, 0.2) !important; }
    }

    .header-right {
      .user-info {
        display: flex;
        align-items: center;
        cursor: pointer;
        .username { margin-left: 10px; font-size: 14px; color: rgba(255, 255, 255, 0.75); }
      }
    }
  }

  .layout-main {
    position: relative;
    background: #0d1117;
    padding: 20px;
    overflow: auto;

    .star-canvas {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      pointer-events: none;
      z-index: 0;
    }

    .main-content {
      position: relative;
      z-index: 1;
    }
  }
}

.fade-transform-leave-active,
.fade-transform-enter-active { transition: all 0.2s; }
.fade-transform-enter-from { opacity: 0; transform: translateX(-10px); }
.fade-transform-leave-to { opacity: 0; transform: translateX(10px); }
</style>
