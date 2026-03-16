# 婴幼儿疫苗接种系统

## 项目简介

本系统是一个面向婴幼儿疫苗接种管理的综合性平台，旨在为家长、医护人员和管理员提供便捷、高效、智能的疫苗接种服务。系统通过数字化手段，实现了从接种计划生成、在线预约、接种登记到数据统计的全流程管理。

## 系统架构

### 技术选型

#### 后端技术栈
- **基础框架**: Spring Boot 2.7.x
- **持久层**: MyBatis-Plus 3.5.x
- **数据库**: MySQL 8.0+
- **缓存**: Redis 7.0+
- **安全框架**: Spring Security + JWT
- **文档工具**: Knife4j (Swagger)
- **Excel导出**: EasyExcel
- **日志框架**: Logback
- **构建工具**: Maven 3.8+

#### 前端技术栈

**小程序端（家长端）**
- 微信小程序原生开发 / uni-app
- WeUI / Vant Weapp（UI组件库）
- 微信登录、微信支付、模板消息

**Web端（医护端 + 管理员端）**
- Vue 3.x
- Element Plus（UI组件库）
- Vue Router（路由管理）
- Pinia（状态管理）
- Axios（HTTP请求）
- ECharts（数据可视化）

### 系统架构图

```
┌─────────────────────────────────────────────────────────┐
│                      客户端层                            │
├─────────────┬─────────────────┬────────────────────────┤
│  微信小程序  │   医护Web端      │    管理员Web端          │
│  (家长端)   │                 │                        │
└──────┬──────┴─────────┬───────┴───────────┬────────────┘
       │                │                   │
       └────────────────┼───────────────────┘
                        │
                ┌───────▼───────┐
                │   Nginx        │ 反向代理 / 负载均衡
                └───────┬───────┘
                        │
        ┌───────────────┼───────────────┐
        │                               │
┌───────▼─────────┐           ┌─────────▼────────┐
│  Spring Boot    │           │   静态资源服务    │
│  应用服务器      │           │   (前端资源)     │
└───────┬─────────┘           └──────────────────┘
        │
        ├──────┬──────┬──────┬──────┐
        │      │      │      │      │
    ┌───▼──┐ ┌▼───┐ ┌▼───┐ ┌▼───┐ ┌▼────┐
    │ Redis│ │MySQL│ │OSS │ │SMS │ │微信API│
    │ 缓存 │ │数据库│ │存储│ │短信│ │      │
    └──────┘ └────┘ └────┘ └────┘ └──────┘
```

## 项目结构

### 后端项目结构（推荐）

```
vaccine-management-system/
├── vaccine-common/                    # 公共模块
│   ├── src/main/java/com/vaccine/common/
│   │   ├── constant/                 # 常量定义
│   │   ├── enums/                    # 枚举类
│   │   ├── exception/                # 自定义异常
│   │   ├── result/                   # 统一响应结果
│   │   └── utils/                    # 工具类
│   └── pom.xml
│
├── vaccine-model/                     # 实体模块
│   ├── src/main/java/com/vaccine/model/
│   │   ├── entity/                   # 数据库实体类
│   │   ├── dto/                      # 数据传输对象
│   │   ├── vo/                       # 视图对象
│   │   └── query/                    # 查询对象
│   └── pom.xml
│
├── vaccine-service/                   # 业务服务模块
│   ├── vaccine-service-parent/        # 服务父模块
│   ├── vaccine-service-user/          # 用户服务
│   │   ├── src/main/java/com/vaccine/user/
│   │   │   ├── controller/           # 控制器
│   │   │   ├── service/              # 业务层接口
│   │   │   │   └── impl/             # 业务层实现
│   │   │   ├── mapper/               # 数据访问层
│   │   │   └── VaccineUserApplication.java
│   │   └── src/main/resources/
│   │       ├── application.yml       # 配置文件
│   │       └── mapper/               # MyBatis XML
│   │
│   ├── vaccine-service-child/         # 儿童档案服务
│   ├── vaccine-service-vaccine/       # 疫苗管理服务
│   ├── vaccine-service-appointment/   # 预约服务
│   ├── vaccine-service-record/        # 接种记录服务
│   ├── vaccine-service-message/       # 消息通知服务
│   └── vaccine-service-admin/         # 管理后台服务
│
├── vaccine-gateway/                   # 网关模块（可选）
│   └── src/main/java/com/vaccine/gateway/
│       ├── filter/                   # 网关过滤器
│       └── VaccineGatewayApplication.java
│
├── database/                          # 数据库脚本
│   ├── vaccine_management.sql        # 建表脚本
│   ├── database_design.md            # 数据库设计文档
│   └── ER_diagram.md                 # ER关系图
│
├── docs/                              # 项目文档
│   ├── API文档.md
│   └── 部署文档.md
│
└── pom.xml                            # 父POM
```

### 前端项目结构

#### 小程序端
```
vaccine-miniprogram/
├── pages/                             # 页面
│   ├── index/                        # 首页
│   ├── child/                        # 儿童档案管理
│   │   ├── list/                     # 档案列表
│   │   ├── add/                      # 添加档案
│   │   └── detail/                   # 档案详情
│   ├── plan/                         # 接种计划
│   ├── record/                       # 接种记录
│   ├── appointment/                  # 预约管理
│   │   ├── list/                     # 门诊列表
│   │   ├── slot/                     # 选择时段
│   │   └── confirm/                  # 确认预约
│   ├── message/                      # 消息中心
│   └── profile/                      # 个人中心
├── components/                        # 组件
├── utils/                            # 工具类
│   ├── request.js                    # 请求封装
│   └── util.js                       # 工具函数
├── app.js                            # 小程序逻辑
├── app.json                          # 小程序配置
└── app.wxss                          # 全局样式
```

#### Web端（Vue3）
```
vaccine-web/
├── src/
│   ├── api/                          # API接口
│   │   ├── user.js
│   │   ├── child.js
│   │   ├── vaccine.js
│   │   └── appointment.js
│   ├── assets/                       # 静态资源
│   ├── components/                   # 公共组件
│   ├── layout/                       # 布局组件
│   ├── router/                       # 路由配置
│   ├── store/                        # 状态管理
│   ├── utils/                        # 工具类
│   │   ├── request.js                # axios封装
│   │   └── auth.js                   # 权限工具
│   ├── views/                        # 页面视图
│   │   ├── login/                    # 登录页
│   │   ├── medical/                  # 医护端页面
│   │   │   ├── dashboard/            # 工作台
│   │   │   ├── appointment/          # 预约管理
│   │   │   └── vaccination/          # 接种登记
│   │   └── admin/                    # 管理员端页面
│   │       ├── dashboard/            # 数据统计
│   │       ├── user/                 # 用户管理
│   │       ├── staff/                # 医护管理
│   │       ├── child/                # 儿童档案管理
│   │       ├── vaccine/              # 疫苗管理
│   │       ├── plan-rule/            # 接种计划规则
│   │       └── statistics/           # 统计报表
│   ├── App.vue
│   └── main.js
├── public/
├── package.json
└── vite.config.js
```

## 核心功能模块

### 1. 用户管理模块
- 家长用户注册/登录（手机号+密码/验证码）
- 微信小程序授权登录
- 医护人员账号管理
- 管理员账号管理
- 个人信息维护

### 2. 儿童档案模块
- 儿童档案增删改查
- 档案信息完善（基本信息、过敏史、病史等）
- 多孩管理与切换

### 3. 疫苗管理模块
- 疫苗信息维护（CRUD）
- 疫苗分类管理（一类/二类）
- 接种计划规则配置

### 4. 智能接种计划
- 根据出生日期自动生成接种计划
- 个性化计划展示
- 计划提醒功能

### 5. 预约管理模块
- 门诊号源发布
- 在线预约
- 预约改期/取消
- 预约列表查询

### 6. 接种记录模块
- 接种信息登记
- 接种历史查询
- 批号追溯

### 7. 消息通知模块
- 站内消息
- 短信通知
- 微信模板消息推送
- 接种提醒

### 8. 数据统计模块
- 接种率统计
- 区域统计分析
- 疫苗使用统计
- Excel报表导出

## 数据库设计

详细的数据库设计请查看：
- [数据库设计文档](database/database_design.md)
- [ER关系图说明](database/ER_diagram.md)
- [SQL建表脚本](database/vaccine_management.sql)

### 核心数据表
1. **用户相关**: parent_user, medical_staff, admin_user
2. **儿童档案**: child_profile
3. **疫苗相关**: vaccine_info, vaccination_plan_rule
4. **接种记录**: vaccination_record
5. **预约相关**: clinic_info, appointment_slot, appointment_record
6. **消息通知**: message_notification
7. **系统配置**: sys_dict

## 接口设计规范

### RESTful API规范

```
GET     /api/v1/children              # 查询儿童列表
GET     /api/v1/children/{id}         # 查询儿童详情
POST    /api/v1/children              # 添加儿童档案
PUT     /api/v1/children/{id}         # 更新儿童档案
DELETE  /api/v1/children/{id}         # 删除儿童档案

GET     /api/v1/appointments          # 查询预约列表
POST    /api/v1/appointments          # 创建预约
PUT     /api/v1/appointments/{id}     # 更新预约
DELETE  /api/v1/appointments/{id}     # 取消预约
```

### 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {
    // 业务数据
  },
  "timestamp": 1699999999999
}
```

### 错误码定义

```
200: 成功
400: 请求参数错误
401: 未授权
403: 无权限
404: 资源不存在
500: 服务器内部错误
```

## 开发规范

### 代码规范
- 遵循阿里巴巴Java开发手册
- 使用统一的代码格式化配置
- 必要的注释和文档

### 命名规范
- 类名：大驼峰命名法（PascalCase）
- 方法名/变量名：小驼峰命名法（camelCase）
- 常量：全大写+下划线（UPPER_SNAKE_CASE）
- 数据库表/字段：小写+下划线（snake_case）

### Git提交规范
```
feat: 新功能
fix: 修复bug
docs: 文档更新
style: 代码格式调整
refactor: 重构
test: 测试相关
chore: 构建/工具链相关
```

## 部署方案

### 开发环境
- JDK 1.8 / 11
- MySQL 8.0+
- Redis 7.0+
- Maven 3.8+
- Node.js 16+

### 生产环境部署
- 服务器：阿里云/腾讯云 ECS
- 数据库：RDS MySQL
- 缓存：Redis 云服务
- 对象存储：OSS
- 负载均衡：SLB
- CDN加速

### Docker部署（推荐）

```yaml
version: '3.8'
services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: vaccine_management
    ports:
      - "3306:3306"
    volumes:
      - ./database:/docker-entrypoint-initdb.d
  
  redis:
    image: redis:7.0
    ports:
      - "6379:6379"
  
  vaccine-api:
    build: .
    ports:
      - "8080:8080"
    depends_on:
      - mysql
      - redis
```

## 项目进度规划

### 第一阶段：基础框架搭建（1-2周）
- [x] 数据库设计
- [ ] 后端项目框架搭建
- [ ] 前端项目框架搭建
- [ ] 基础工具类封装

### 第二阶段：核心功能开发（4-6周）
- [ ] 用户管理模块
- [ ] 儿童档案模块
- [ ] 疫苗管理模块
- [ ] 接种计划生成

### 第三阶段：业务功能开发（4-6周）
- [ ] 预约管理模块
- [ ] 接种记录模块
- [ ] 消息通知模块

### 第四阶段：后台管理与统计（2-3周）
- [ ] 管理后台开发
- [ ] 数据统计模块
- [ ] 报表导出功能

### 第五阶段：测试与优化（2-3周）
- [ ] 功能测试
- [ ] 性能优化
- [ ] 安全测试
- [ ] 文档完善

### 第六阶段：部署上线（1周）
- [ ] 生产环境部署
- [ ] 上线验收

## 联系方式

- 项目作者：[您的姓名]
- 指导老师：[老师姓名]
- 学校：[学校名称]
- 专业：[专业名称]

## 许可证

本项目仅供学习交流使用，请勿用于商业用途。
