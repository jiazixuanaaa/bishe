<template>
  <div class="login-container">
    <!-- 动态粒子背景 -->
    <canvas ref="canvasRef" class="particle-canvas"></canvas>
    <!-- 浮动装饰球 -->
    <div class="orb orb-1" ref="orb1Ref"></div>
    <div class="orb orb-2" ref="orb2Ref"></div>
    <div class="orb orb-3" ref="orb3Ref"></div>

    <!-- 卡片容器 -->
    <div class="card-wrapper" :class="{ 'show-register': showRegister }">
      <!-- 登录卡片 -->
      <div class="login-box" ref="boxRef" @mousemove="onBoxMove" @mouseleave="onBoxLeave">
        <div class="login-header">
          <div class="logo-icon">
            <div class="logo-ring">
              <svg viewBox="0 0 100 100" width="100" height="100">
                <defs>
                  <linearGradient id="ring-g" x1="0%" y1="0%" x2="100%" y2="100%">
                    <stop offset="0%" stop-color="#36d1dc"/>
                    <stop offset="50%" stop-color="#5b86e5"/>
                    <stop offset="100%" stop-color="#36d1dc"/>
                  </linearGradient>
                </defs>
                <circle cx="50" cy="50" r="46" stroke="url(#ring-g)" stroke-width="1.5" fill="none" stroke-dasharray="6 4" opacity="0.6"/>
                <g transform="translate(47,2)"><rect x="1.5" y="0" width="3" height="8" rx="1" fill="#5b86e5" opacity="0.8"/><rect x="0" y="2.5" width="6" height="3" rx="1" fill="#5b86e5" opacity="0.8"/></g>
                <path d="M96 50l-5-3v4c0 2.5 2 4 5 5.5 3-1.5 5-3 5-5.5v-4l-5 3z" fill="#36d1dc" opacity="0.7"/>
                <path d="M50 96c-.3-.3-2.5-2-2.5-3.8a1.5 1.5 0 0 1 2.5-.8 1.5 1.5 0 0 1 2.5.8c0 1.8-2.2 3.5-2.5 3.8z" fill="#5b86e5" opacity="0.7"/>
                <g transform="translate(1,46)"><rect x="0" y="1" width="6" height="2" rx="0.8" fill="#36d1dc" opacity="0.7"/><rect x="6" y="0" width="2" height="4" rx="0.5" fill="#36d1dc" opacity="0.7"/></g>
              </svg>
            </div>
            <div class="logo-center">
              <svg viewBox="0 0 56 56" width="56" height="56" fill="none">
                <defs>
                  <linearGradient id="yx-g" x1="0" y1="0" x2="56" y2="56">
                    <stop offset="0%" stop-color="#36d1dc"/>
                    <stop offset="100%" stop-color="#5b86e5"/>
                  </linearGradient>
                </defs>
                <line x1="16" y1="6" x2="28" y2="18" stroke="white" stroke-width="3.5" stroke-linecap="round"/>
                <line x1="40" y1="6" x2="28" y2="18" stroke="white" stroke-width="3.5" stroke-linecap="round"/>
                <rect x="25" y="18" width="6" height="24" rx="2.5" fill="white" opacity="0.9"/>
                <line x1="26.5" y1="24" x2="29.5" y2="24" stroke="url(#yx-g)" stroke-width="1" opacity="0.7"/>
                <line x1="26.5" y1="29" x2="29.5" y2="29" stroke="url(#yx-g)" stroke-width="1" opacity="0.7"/>
                <line x1="26.5" y1="34" x2="29.5" y2="34" stroke="url(#yx-g)" stroke-width="1" opacity="0.7"/>
                <path d="M26.5 42 L28 50 L29.5 42" fill="white" opacity="0.85"/>
                <path d="M8 14 Q8 36 28 48" stroke="url(#yx-g)" stroke-width="2" stroke-linecap="round" fill="none" opacity="0.6"/>
                <path d="M48 14 Q48 36 28 48" stroke="url(#yx-g)" stroke-width="2" stroke-linecap="round" fill="none" opacity="0.6"/>
                <path d="M8 14 L28 6 L48 14" stroke="url(#yx-g)" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none" opacity="0.6"/>
                <line x1="16" y1="22" x2="24" y2="36" stroke="url(#yx-g)" stroke-width="1.5" stroke-linecap="round" opacity="0.4"/>
                <line x1="40" y1="22" x2="32" y2="36" stroke="url(#yx-g)" stroke-width="1.5" stroke-linecap="round" opacity="0.4"/>
              </svg>
            </div>
          </div>
          <h2>婴幼儿疫苗接种系统</h2>
          <p>Infant Vaccination Management System</p>
        </div>

        <el-tabs v-model="activeTab" class="login-tabs">
          <el-tab-pane label="医护端登录" name="medical">
            <el-form ref="medicalFormRef" :model="medicalForm" :rules="rules" class="login-form">
              <el-form-item prop="username">
                <el-input v-model="medicalForm.username" placeholder="请输入用户名" prefix-icon="User" size="large" />
              </el-form-item>
              <el-form-item prop="password">
                <el-input v-model="medicalForm.password" type="password" placeholder="请输入密码" prefix-icon="Lock" size="large" show-password @keyup.enter="handleLogin('medical')" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" size="large" :loading="loading" class="login-btn" @click="handleLogin('medical')">登录</el-button>
              </el-form-item>
            </el-form>
            <div class="register-link">
              <span>还没有账号？</span>
              <a @click="showRegister = true">医护注册</a>
            </div>
          </el-tab-pane>

          <el-tab-pane label="管理员登录" name="admin">
            <el-form ref="adminFormRef" :model="adminForm" :rules="rules" class="login-form">
              <el-form-item prop="username">
                <el-input v-model="adminForm.username" placeholder="请输入用户名" prefix-icon="User" size="large" />
              </el-form-item>
              <el-form-item prop="password">
                <el-input v-model="adminForm.password" type="password" placeholder="请输入密码" prefix-icon="Lock" size="large" show-password @keyup.enter="handleLogin('admin')" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" size="large" :loading="loading" class="login-btn" @click="handleLogin('admin')">登录</el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </div>

      <!-- 注册卡片 -->
      <div class="register-box">
        <div class="register-header">
          <h3>医护人员注册</h3>
          <p>注册后需管理员审核通过方可登录</p>
        </div>
        <el-form ref="registerFormRef" :model="registerForm" :rules="registerRules" label-width="0" class="login-form register-form">
          <div class="form-grid">
            <el-form-item prop="username">
              <el-input v-model="registerForm.username" placeholder="登录账号" prefix-icon="User" size="large" />
            </el-form-item>
            <el-form-item prop="staffName">
              <el-input v-model="registerForm.staffName" placeholder="真实姓名" prefix-icon="UserFilled" size="large" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="registerForm.password" type="password" placeholder="设置密码" prefix-icon="Lock" size="large" show-password />
            </el-form-item>
            <el-form-item prop="confirmPassword">
              <el-input v-model="registerForm.confirmPassword" type="password" placeholder="确认密码" prefix-icon="Lock" size="large" show-password />
            </el-form-item>
            <el-form-item prop="phone">
              <el-input v-model="registerForm.phone" placeholder="手机号" prefix-icon="Phone" size="large" />
            </el-form-item>
            <el-form-item prop="idCard">
              <el-input v-model="registerForm.idCard" placeholder="身份证号" prefix-icon="Postcard" size="large" />
            </el-form-item>
            <el-form-item prop="gender">
              <el-select v-model="registerForm.gender" placeholder="性别" size="large" style="width: 100%">
                <el-option label="男" :value="1" />
                <el-option label="女" :value="0" />
              </el-select>
            </el-form-item>
            <el-form-item prop="department">
              <el-input v-model="registerForm.department" placeholder="科室" size="large" />
            </el-form-item>
            <el-form-item prop="title">
              <el-input v-model="registerForm.title" placeholder="职称" size="large" />
            </el-form-item>
            <el-form-item prop="clinicId">
              <el-select v-model="registerForm.clinicId" placeholder="所属门诊" size="large" style="width: 100%" filterable>
                <el-option v-for="c in clinicList" :key="c.id" :label="c.clinicName" :value="c.id" />
              </el-select>
            </el-form-item>
          </div>
          <el-form-item>
            <el-button type="primary" size="large" :loading="registerLoading" class="login-btn" @click="handleRegister">提交注册</el-button>
          </el-form-item>
        </el-form>
        <div class="register-link">
          <span>已有账号？</span>
          <a @click="showRegister = false">返回登录</a>
        </div>
      </div>
    </div>

    <div class="login-footer">
      <p>&copy; {{ new Date().getFullYear() }} 婴幼儿疫苗接种系统 毕业设计项目</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { registerStaff } from '@/api/staff'
import { getEnabledClinics } from '@/api/clinic'

const router = useRouter()
const userStore = useUserStore()
const canvasRef = ref(null)
const boxRef = ref(null)
const orb1Ref = ref(null)
const orb2Ref = ref(null)
const orb3Ref = ref(null)
let animId = null
let mouse = { x: 0, y: 0 }

const activeTab = ref('medical')
const loading = ref(false)
const medicalFormRef = ref(null)
const adminFormRef = ref(null)
const medicalForm = reactive({ username: '', password: '' })
const adminForm = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

// 注册相关
const showRegister = ref(false)
const registerLoading = ref(false)
const registerFormRef = ref(null)
const clinicList = ref([])
const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  staffName: '',
  phone: '',
  idCard: '',
  gender: 1,
  department: '',
  title: '',
  clinicId: null
})
const registerRules = {
  username: [{ required: true, message: '请输入登录账号', trigger: 'blur' }],
  password: [
    { required: true, message: '请设置密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== registerForm.password) {
          callback(new Error('两次密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  staffName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  department: [{ required: true, message: '请输入科室', trigger: 'blur' }],
  clinicId: [{ required: true, message: '请选择所属门诊', trigger: 'change' }]
}

const loadClinics = async () => {
  try {
    const res = await getEnabledClinics()
    clinicList.value = res.data || []
  } catch (e) {
    console.error('获取门诊列表失败', e)
  }
}

const handleRegister = async () => {
  try {
    await registerFormRef.value.validate()
    registerLoading.value = true
    await registerStaff(registerForm)
    ElMessage.success('注册成功，请等待管理员审核')
    showRegister.value = false
    // 重置表单
    registerFormRef.value.resetFields()
  } catch (error) {
    if (error !== false) {
      console.error('注册失败', error)
    }
  } finally {
    registerLoading.value = false
  }
}

// 鼠标跟踪 - 光球偏移
const onContainerMove = (e) => {
  mouse.x = e.clientX; mouse.y = e.clientY
  const cx = window.innerWidth / 2, cy = window.innerHeight / 2
  const dx = (e.clientX - cx) / cx, dy = (e.clientY - cy) / cy
  if (orb1Ref.value) orb1Ref.value.style.transform = `translate(${dx * 30}px, ${dy * 20}px)`
  if (orb2Ref.value) orb2Ref.value.style.transform = `translate(${dx * -25}px, ${dy * -15}px)`
  if (orb3Ref.value) orb3Ref.value.style.transform = `translate(${dx * 20}px, ${dy * 25}px)`
}

// 登录框3D倾斜
const onBoxMove = (e) => {
  if (showRegister.value) return
  const box = boxRef.value
  if (!box) return
  const rect = box.getBoundingClientRect()
  const x = (e.clientX - rect.left) / rect.width - 0.5
  const y = (e.clientY - rect.top) / rect.height - 0.5
  box.style.transform = `perspective(800px) rotateY(${x * 8}deg) rotateX(${-y * 8}deg)`
}
const onBoxLeave = () => {
  if (boxRef.value) boxRef.value.style.transform = 'perspective(800px) rotateY(0) rotateX(0)'
}

// 星空动画
onMounted(() => {
  loadClinics()
  const canvas = canvasRef.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  let w, h, stars

  const resize = () => {
    w = canvas.width = window.innerWidth
    h = canvas.height = window.innerHeight
  }
  const createStars = () => {
    stars = Array.from({ length: 400 }, () => ({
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

    animId = requestAnimationFrame(draw)
  }

  resize()
  createStars()
  draw()
  window.addEventListener('resize', () => { resize(); createStars() })
  document.querySelector('.login-container')?.addEventListener('mousemove', onContainerMove)
})

onBeforeUnmount(() => {
  if (animId) cancelAnimationFrame(animId)
})

const handleLogin = async (type) => {
  const formRef = type === 'medical' ? medicalFormRef.value : adminFormRef.value
  const form = type === 'medical' ? medicalForm : adminForm

  await formRef.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await userStore.login({
          username: form.username,
          password: form.password,
          userType: type
        })
        ElMessage.success('登录成功')
        if (type === 'admin') {
          router.push('/admin/dashboard')
        } else {
          router.push('/medical/dashboard')
        }
      } catch (error) {
        console.error('登录失败：', error)
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style lang="scss" scoped>
@keyframes spinRing { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }
@keyframes breathe { 0%,100% { transform: scale(1); opacity: 0.9; } 50% { transform: scale(1.05); opacity: 1; } }
@keyframes float1 { 0%,100% { transform: translate(0,0) scale(1); } 50% { transform: translate(60px,-80px) scale(1.1); } }
@keyframes float2 { 0%,100% { transform: translate(0,0) scale(1); } 50% { transform: translate(-70px,60px) scale(1.15); } }
@keyframes float3 { 0%,100% { transform: translate(0,0) scale(1); } 50% { transform: translate(40px,70px) scale(1.05); } }
@keyframes fadeUp { from { opacity: 0; transform: translateY(30px); } to { opacity: 1; transform: translateY(0); } }

.login-container {
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  min-height: 100vh; position: relative; overflow: hidden;
  background: #0d1117;

  .particle-canvas {
    position: absolute; top: 0; left: 0; width: 100%; height: 100%; z-index: 0;
  }

  .orb {
    position: absolute; border-radius: 50%; filter: blur(80px); opacity: 0.35; z-index: 0; transition: transform 0.3s ease-out;
    &.orb-1 { width: 500px; height: 500px; background: #36d1dc; top: -10%; left: -8%; animation: float1 12s ease-in-out infinite; }
    &.orb-2 { width: 400px; height: 400px; background: #5b86e5; bottom: -8%; right: -5%; animation: float2 14s ease-in-out infinite; }
    &.orb-3 { width: 300px; height: 300px; background: #48c6a9; top: 50%; left: 60%; animation: float3 10s ease-in-out infinite; }
  }

  .card-wrapper {
    position: relative; z-index: 1;
    perspective: 1200px;

    .login-box {
      width: 440px; padding: 44px 40px 30px;
      background: rgba(255,255,255,0.08);
      backdrop-filter: blur(24px); -webkit-backdrop-filter: blur(24px);
      border: 1px solid rgba(255,255,255,0.15);
      border-radius: 24px;
      box-shadow: 0 24px 80px rgba(0,0,0,0.4), inset 0 1px 0 rgba(255,255,255,0.1);
      animation: fadeUp 0.8s ease-out;
      transition: transform 0.15s ease-out, opacity 0.5s cubic-bezier(0.4, 0, 0.2, 1), visibility 0.5s;
      opacity: 1;
      visibility: visible;
    }

    .register-box {
      position: absolute; top: 0; left: 50%;
      transform: translateX(-50%) translateY(30px);
      width: 520px; padding: 36px 36px 24px;
      background: rgba(255,255,255,0.08);
      backdrop-filter: blur(24px); -webkit-backdrop-filter: blur(24px);
      border: 1px solid rgba(255,255,255,0.15);
      border-radius: 24px;
      box-shadow: 0 24px 80px rgba(0,0,0,0.4), inset 0 1px 0 rgba(255,255,255,0.1);
      opacity: 0;
      visibility: hidden;
      transition: all 0.5s cubic-bezier(0.4, 0, 0.2, 1);
    }

    &.show-register {
      .login-box {
        opacity: 0;
        visibility: hidden;
        transform: perspective(800px) scale(0.95) translateY(-20px);
      }
      .register-box {
        opacity: 1;
        visibility: visible;
        transform: translateX(-50%) translateY(0);
      }
    }
  }

  .login-header {
    text-align: center; margin-bottom: 32px;
    .logo-icon { margin-bottom: 16px; position: relative; width: 100px; height: 100px; display: inline-block; }
    .logo-ring { position: absolute; top: 0; left: 0; animation: spinRing 20s linear infinite; }
    .logo-center {
      position: absolute; top: 50%; left: 50%; transform: translate(-50%, -50%);
      animation: breathe 3s ease-in-out infinite;
    }
    h2 { font-size: 26px; color: #fff; margin-bottom: 6px; font-weight: 600; letter-spacing: 1px; }
    p { font-size: 13px; color: rgba(255,255,255,0.5); letter-spacing: 0.5px; }
  }

  .register-header {
    text-align: center; margin-bottom: 24px;
    h3 { font-size: 22px; color: #fff; font-weight: 600; margin-bottom: 6px; }
    p { font-size: 13px; color: rgba(255,255,255,0.45); }
  }

  .register-link {
    text-align: center; margin-top: 4px;
    span { color: rgba(255,255,255,0.4); font-size: 13px; }
    a {
      color: #36d1dc; font-size: 13px; cursor: pointer; margin-left: 4px;
      transition: color 0.2s;
      &:hover { color: #5be5ed; text-decoration: underline; }
    }
  }

  .login-tabs {
    :deep(.el-tabs__nav-wrap::after) { display: none; }
    :deep(.el-tabs__header) { margin-bottom: 28px; }
    :deep(.el-tabs__item) { font-size: 15px; color: rgba(255,255,255,0.5); &.is-active { color: #fff; } }
    :deep(.el-tabs__active-bar) { background: linear-gradient(90deg, #36d1dc, #5b86e5); height: 3px; border-radius: 2px; }
  }

  .login-form {
    :deep(.el-input__wrapper) {
      background: rgba(255,255,255,0.06); border: 1px solid rgba(255,255,255,0.12);
      border-radius: 10px; box-shadow: none; transition: all 0.3s;
      &:hover, &.is-focus { border-color: rgba(54,209,220,0.6); background: rgba(255,255,255,0.1); }
    }
    :deep(.el-input__inner) { color: #fff; &::placeholder { color: rgba(255,255,255,0.35); } }
    :deep(.el-input__prefix .el-icon) { color: rgba(255,255,255,0.4); }
    :deep(.el-select .el-input__wrapper) {
      background: rgba(255,255,255,0.06); border: 1px solid rgba(255,255,255,0.12);
      border-radius: 10px; box-shadow: none;
      &:hover, &.is-focus { border-color: rgba(54,209,220,0.6); background: rgba(255,255,255,0.1); }
    }
    :deep(.el-form-item__error) { color: #f56c6c; }
    .el-form-item { margin-bottom: 18px; }
  }

  .register-form {
    .form-grid {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 0 16px;
    }
    .el-form-item { margin-bottom: 16px; }
  }

  .login-btn {
    width: 100%; height: 44px; border: none; border-radius: 10px; font-size: 16px; font-weight: 500; letter-spacing: 2px;
    background: linear-gradient(135deg, #36d1dc 0%, #5b86e5 100%);
    transition: all 0.3s; box-shadow: 0 6px 20px rgba(54,209,220,0.35);
    &:hover { transform: translateY(-2px); box-shadow: 0 10px 30px rgba(54,209,220,0.45); }
    &:active { transform: translateY(0); }
  }

  .login-footer {
    position: absolute; bottom: 24px; z-index: 1;
    p { color: rgba(255,255,255,0.3); font-size: 13px; }
  }
}
</style>
