# 婴幼儿疫苗接种系统 - Web前端

基于 Vue 3 + Element Plus 的前端项目，用于医护端和管理员端。

## 技术栈

- **框架**: Vue 3.3+
- **构建工具**: Vite 4.4+
- **UI组件库**: Element Plus 2.4+
- **路由**: Vue Router 4.2+
- **状态管理**: Pinia 2.1+
- **HTTP请求**: Axios 1.5+
- **图表**: ECharts 5.4+
- **样式**: SCSS

## 项目结构

```
vaccine-web/
├── public/                 # 静态资源
├── src/
│   ├── api/               # API接口定义
│   │   ├── auth.js        # 认证相关
│   │   ├── user.js        # 用户管理
│   │   ├── staff.js       # 医护管理
│   │   ├── vaccine.js     # 疫苗管理
│   │   ├── appointment.js # 预约管理
│   │   └── vaccination.js # 接种记录
│   ├── assets/            # 资源文件
│   ├── layout/            # 布局组件
│   │   ├── MedicalLayout.vue  # 医护端布局
│   │   └── AdminLayout.vue    # 管理员端布局
│   ├── router/            # 路由配置
│   │   └── index.js
│   ├── store/             # 状态管理
│   │   └── user.js        # 用户store
│   ├── styles/            # 全局样式
│   │   └── index.scss
│   ├── utils/             # 工具函数
│   │   └── request.js     # axios封装
│   ├── views/             # 页面组件
│   │   ├── login/         # 登录页
│   │   ├── medical/       # 医护端页面
│   │   │   ├── dashboard/     # 工作台
│   │   │   ├── appointment/   # 预约管理
│   │   │   ├── vaccination/   # 接种登记
│   │   │   └── record/        # 接种记录
│   │   ├── admin/         # 管理员端页面
│   │   │   ├── dashboard/     # 数据统计
│   │   │   ├── user/          # 用户管理
│   │   │   ├── staff/         # 医护管理
│   │   │   ├── child/         # 儿童档案
│   │   │   ├── vaccine/       # 疫苗管理
│   │   │   ├── plan-rule/     # 计划规则
│   │   │   ├── clinic/        # 门诊管理
│   │   │   └── statistics/    # 统计报表
│   │   └── error/         # 错误页面
│   │       └── 404.vue
│   ├── App.vue            # 根组件
│   └── main.js            # 入口文件
├── index.html             # HTML模板
├── package.json           # 项目配置
├── vite.config.js         # Vite配置
└── README.md              # 项目说明

```

## 开始使用

### 安装依赖

```bash
npm install
# 或
yarn install
# 或
pnpm install
```

### 启动开发服务器

```bash
npm run dev
```

访问 http://localhost:3000

### 构建生产版本

```bash
npm run build
```

### 预览生产构建

```bash
npm run preview
```

## 功能模块

### 医护端

- ✅ 工作台（数据概览、今日预约列表）
- ✅ 预约管理（查询预约列表）
- 🚧 接种登记（待开发）
- 🚧 接种记录查询（待开发）

### 管理员端

- ✅ 数据统计（概览数据展示）
- 🚧 用户管理（待开发）
- 🚧 医护管理（待开发）
- 🚧 儿童档案管理（待开发）
- 🚧 疫苗管理（待开发）
- 🚧 接种计划规则管理（待开发）
- 🚧 门诊管理（待开发）
- 🚧 统计报表（待开发）

## 默认账号

### 医护端
- 用户名：待后端提供
- 密码：待后端提供

### 管理员端
- 用户名：admin
- 密码：admin123

## API配置

后端API地址配置在 `vite.config.js` 的代理配置中：

```javascript
proxy: {
  '/api': {
    target: 'http://localhost:8080', // 后端服务地址
    changeOrigin: true,
    rewrite: (path) => path.replace(/^\/api/, '')
  }
}
```

## 注意事项

1. 确保后端服务已启动并运行在 `http://localhost:8080`
2. 本项目采用前后端分离架构，需要配合后端API使用
3. 登录功能依赖后端JWT认证
4. 部分功能模块还在开发中，标记为"开发中"的页面仅为框架

## 开发规范

### 组件命名
- 页面组件：PascalCase（如 `UserManagement.vue`）
- 通用组件：PascalCase（如 `CustomTable.vue`）

### API接口
- 所有API调用使用 `@/api` 目录下定义的函数
- 使用统一的axios实例（已封装请求/响应拦截器）

### 路由配置
- 需要登录的页面设置 `meta.requiresAuth = true`
- 需要特定角色的页面设置 `meta.role = 'admin' | 'medical'`

## 待完善功能

- [ ] 完善各业务页面的详细功能
- [ ] 集成ECharts图表展示
- [ ] 实现Excel导出功能
- [ ] 添加表单验证
- [ ] 优化用户体验
- [ ] 响应式布局优化
- [ ] 添加更多通用组件

## 联系方式

如有问题，请联系项目开发者。

