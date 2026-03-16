const fs = require('fs');
const path = require('path');
const filePath = path.join(__dirname, '毕业设计报告_新版.md');

const content = [];

// ========== 摘要 ==========
content.push(`# 基于微信小程序的儿童疫苗接种管理系统的设计与实现

---

## 摘 要

随着我国公共卫生事业的快速发展和国家免疫规划政策的深入推进，儿童疫苗接种工作受到社会各界的广泛关注。传统的疫苗接种管理模式存在信息记录分散、预约排队时间长、接种时间容易遗忘等问题，给家长和医护人员都带来了诸多不便。针对上述问题，本文设计并实现了一套基于微信小程序的儿童疫苗接种管理系统。

本系统面向家长、医护人员和管理员三类用户群体。家长可以通过微信小程序为孩子建立电子健康档案，在线预约疫苗接种时间和门诊，查看孩子的历史接种记录，并能及时收到下一针疫苗的接种提醒通知；同时还可以浏览疫苗知识科普文章，选购适合孩子的疫苗接种方案，在社区中与其他家长交流育儿经验。医护人员通过网页端管理每日预约信息，完成接种登记，系统会自动计算并生成下一针的提醒时间。管理员负责维护疫苗信息、门诊号源、用户账号等基础数据，并可查看系统整体运营统计。

系统后端采用Spring Boot 2.7.18框架构建RESTful API服务，使用MyBatis Plus 3.5.5作为持久层框架操作MySQL 8.0数据库，通过JWT技术实现用户身份认证。前端管理系统采用Vue.js 3.3.4框架配合Element Plus 2.4.1组件库构建，家长端采用微信小程序原生框架配合Vant Weapp组件库开发。系统的核心功能包括：在线预约接种、智能接种提醒、儿童档案管理、接种记录查询、疫苗方案定制、知识科普宣传、社区交流互动等。经测试，系统运行稳定，操作简便，能够切实提高疫苗接种的管理效率和服务体验。

**关键词**：微信小程序；疫苗预约；接种提醒；儿童健康档案；疫苗管理

---

## ABSTRACT

With the rapid development of public health in China and the implementation of the national immunization program, childhood vaccination has received widespread attention from all sectors of society. The traditional vaccine management model has problems such as scattered information records, long queuing time for appointments, and easy-to-forget vaccination schedules, which brings inconvenience to both parents and medical staff. To address these issues, this paper designs and implements a childhood vaccine management system based on WeChat Mini Program.

The system serves three types of users: parents, medical staff, and administrators. Parents can use the WeChat Mini Program to create electronic health records for their children, make online appointments for vaccination time and clinics, view their children\u2019s vaccination history, and receive timely reminders for the next vaccine dose. They can also browse vaccine knowledge articles, purchase suitable vaccination plans for their children, and communicate with other parents in the community forum. Medical staff can manage daily appointment information through the web portal, complete vaccination registration, and the system will automatically calculate and generate reminder times for the next dose. Administrators are responsible for maintaining basic data such as vaccine information, clinic resources, and user accounts, and can view overall system operation statistics.

The backend of the system is built with Spring Boot 2.7.18 framework to provide RESTful API services, using MyBatis Plus 3.5.5 as the persistence layer framework to operate MySQL 8.0 database, and JWT technology for user authentication. The frontend management system is built with Vue.js 3.3.4 framework and Element Plus 2.4.1 component library, while the parent-side is developed using WeChat Mini Program native framework with Vant Weapp component library. The core functions of the system include: online vaccination appointment, intelligent vaccination reminders, child health record management, vaccination history inquiry, vaccine plan customization, health knowledge promotion, and community interaction. After testing, the system runs stably and is easy to operate, which can effectively improve the management efficiency and service experience of vaccination.

**Keywords**: WeChat Mini Program; Vaccine Appointment; Vaccination Reminder; Child Health Record; Vaccine Management

---

## 目 录

- [第1章 引言](#第1章-引言)
  - [1.1 研究背景及其意义](#11-研究背景及其意义)
  - [1.2 国内外研究现状](#12-国内外研究现状)
    - [1.2.1 国外研究和发展现状](#121-国外研究和发展现状)
    - [1.2.2 国内研究和发展现状](#122-国内研究和发展现状)
  - [1.3 研究内容与论文结构](#13-研究内容与论文结构)
- [第2章 系统关键技术介绍](#第2章-系统关键技术介绍)
  - [2.1 Spring Boot框架](#21-spring-boot框架)
  - [2.2 MyBatis Plus框架](#22-mybatis-plus框架)
  - [2.3 Vue.js框架](#23-vuejs框架)
  - [2.4 微信小程序](#24-微信小程序)
  - [2.5 JWT技术](#25-jwt技术)
  - [2.6 B/S架构](#26-bs架构)
- [第3章 系统分析](#第3章-系统分析)
  - [3.1 系统可行性分析](#31-系统可行性分析)
  - [3.2 系统功能分析](#32-系统功能分析)
  - [3.3 非功能需求分析](#33-非功能需求分析)
- [第4章 系统设计](#第4章-系统设计)
  - [4.1 系统架构设计](#41-系统架构设计)
  - [4.2 系统总体设计](#42-系统总体设计)
  - [4.3 系统功能设计](#43-系统功能设计)
  - [4.4 数据库设计](#44-数据库设计)
- [第5章 系统实现](#第5章-系统实现)
  - [5.1 开发环境](#51-开发环境)
  - [5.2 家长端小程序实现](#52-家长端小程序实现)
  - [5.3 医护端Web系统实现](#53-医护端web系统实现)
  - [5.4 管理员端后台实现](#54-管理员端后台实现)
- [第6章 系统测试](#第6章-系统测试)
  - [6.1 测试目的](#61-测试目的)
  - [6.2 测试方法](#62-测试方法)
  - [6.3 测试用例](#63-测试用例)
  - [6.4 测试结果](#64-测试结果)
- [结论](#结论)
- [参考文献](#参考文献)
- [致谢](#致谢)
`);

// ========== 第1章 引言 ==========
content.push(`
---

## 第1章 引言

### 1.1 研究背景及其意义

疫苗接种是预防和控制传染病最经济、最有效的手段，对于保障儿童健康成长具有重要意义。根据国家卫生健康委员会的数据，我国每年有超过1500万新生儿出生，每个儿童在6岁前需要完成多达20余剂次的疫苗接种。如何科学、规范、高效地管理儿童疫苗接种工作，是公共卫生领域面临的重要课题。

传统的疫苗接种管理模式主要依赖纸质记录和人工管理，存在以下问题：第一，接种信息记录分散，家长需要保管纸质接种本，容易丢失或损坏；第二，预约流程繁琐，家长需要到现场排队或电话预约，效率较低；第三，接种提醒不及时，家长容易遗忘接种时间，导致延误接种；第四，接种数据难以统计分析，不利于疫苗管理决策。

随着移动互联网技术的快速发展，特别是微信小程序的广泛普及，为解决上述问题提供了新的技术途径。微信小程序具有无需安装、即用即走、触手可及的特点，非常适合开发面向家长的疫苗接种服务应用。基于此背景，本文设计并实现了一套基于微信小程序的儿童疫苗接种管理系统，旨在通过信息化手段提高疫苗接种管理的效率和服务质量。

本系统的研究意义主要体现在以下几个方面：

（1）提高接种效率：通过在线预约、智能提醒等功能，减少家长排队等待时间，提高接种效率。

（2）保障接种安全：通过电子化档案管理，完整记录儿童接种信息，避免重复接种或漏种。

（3）优化管理流程：为医护人员提供便捷的工作平台，简化接种登记流程，提高工作效率。

（4）支持科学决策：通过数据统计分析功能，为疫苗管理部门提供决策支持。

### 1.2 国内外研究现状

#### 1.2.1 国外研究和发展现状

在国外，疫苗接种管理信息化起步较早，发展相对成熟。美国自1990年代开始建设免疫信息系统（Immunization Information Systems，IIS），目前已覆盖全国50个州，实现了疫苗接种信息的电子化记录和跨区域共享。欧洲各国也建立了各自的疫苗登记系统，如英国的Child Health Information System、德国的STIKO疫苗推荐系统等。

近年来，随着移动互联网的发展，国外也出现了一些面向用户的疫苗管理应用。如美国的Vaccines.gov提供疫苗接种点查询服务，澳大利亚的Medicare App支持查看接种记录等。这些应用在提高公众疫苗接种意识、便利接种服务方面发挥了积极作用。

#### 1.2.2 国内研究和发展现状

我国疫苗接种信息化建设近年来取得了显著进展。2019年，国家药品监督管理局建成了疫苗追溯协同服务平台，实现了疫苗全程可追溯。各地疾控中心也建立了区域性的免疫规划信息管理系统，实现了接种数据的电子化管理。

在移动应用领域，腾讯健康、支付宝等平台推出了疫苗预约服务，部分城市开发了本地化的疫苗接种小程序。如深圳市的"深圳疾控"小程序、杭州市的"浙里办"疫苗预约服务等，为市民提供了便捷的疫苗接种服务。

然而，现有系统仍存在一些不足：一是功能相对单一，多数仅提供预约功能，缺乏完整的接种管理闭环；二是系统之间数据不互通，难以实现跨区域的信息共享；三是智能化程度不高，缺乏个性化的接种方案推荐等功能。本系统针对这些不足进行了改进和完善。

### 1.3 研究内容与论文结构

本文的主要研究内容包括：

（1）分析儿童疫苗接种管理的业务流程和功能需求，设计系统的总体架构和功能模块。

（2）采用Spring Boot + Vue.js + 微信小程序技术栈，实现系统的前后端开发。

（3）设计并实现儿童档案管理、疫苗预约、接种登记、知识科普、社区交流等核心功能。

（4）对系统进行功能测试和性能测试，验证系统的可用性和稳定性。

本文的组织结构如下：

第1章引言，介绍研究背景、意义和国内外研究现状。第2章系统关键技术介绍，介绍系统开发所使用的关键技术。第3章系统分析，进行可行性分析和需求分析。第4章系统设计，进行系统架构设计、功能设计和数据库设计。第5章系统实现，详细介绍各功能模块的实现过程。第6章系统测试，对系统进行功能测试并分析测试结果。结论部分总结全文工作，指出不足之处和未来改进方向。
`);

// ========== 第2章 系统关键技术介绍 ==========
content.push(`
---

## 第2章 系统关键技术介绍

### 2.1 Spring Boot框架

Spring Boot是由Pivotal团队开发的基于Spring框架的快速开发框架，它简化了Spring应用的初始化配置和开发过程。Spring Boot遵循"约定优于配置"的原则，通过自动配置机制减少了大量的样板代码和XML配置文件。

本系统后端采用Spring Boot 2.7.18版本进行开发，主要利用了以下特性：

（1）自动配置：Spring Boot能够根据项目依赖自动配置Spring应用，无需手动编写繁琐的配置文件。

（2）起步依赖：通过spring-boot-starter系列依赖，可以快速引入所需的功能模块。

（3）内嵌服务器：Spring Boot内嵌了Tomcat服务器，无需额外部署即可运行Web应用。

（4）Actuator监控：提供了应用运行状态监控和管理功能。

### 2.2 MyBatis Plus框架

MyBatis Plus是MyBatis的增强工具，在MyBatis的基础上只做增强不做改变，为简化开发、提高效率而生。它提供了强大的CRUD操作、条件构造器、代码生成器等功能。

本系统使用MyBatis Plus 3.5.5作为持久层框架，主要利用了以下功能：

（1）通用CRUD：继承BaseMapper接口即可获得常用的增删改查方法，无需编写SQL语句。

（2）条件构造器：通过LambdaQueryWrapper等条件构造器，可以用链式调用的方式构建复杂查询条件。

（3）分页插件：内置分页插件，支持多种数据库的物理分页。

（4）逻辑删除：支持逻辑删除功能，通过注解配置即可实现软删除。

### 2.3 Vue.js框架

Vue.js是一套用于构建用户界面的渐进式JavaScript框架。它的核心库只关注视图层，易于上手，同时便于与第三方库或既有项目整合。Vue.js采用MVVM（Model-View-ViewModel）架构模式，通过双向数据绑定实现视图和数据的自动同步。

本系统管理端采用Vue.js 3.3.4版本进行开发，配合以下技术：

（1）Composition API：Vue 3新增的组合式API，提供了更灵活的代码组织方式。

（2）Element Plus 2.4.1：基于Vue 3的桌面端组件库，提供了丰富的UI组件。

（3）Vue Router 4.2.4：Vue.js官方路由管理器，用于构建单页面应用。

（4）Pinia 2.1.6：Vue 3推荐的状态管理库，用于管理应用的全局状态。

（5）ECharts 5.4.3：百度开源的数据可视化图表库，用于展示统计图表。

### 2.4 微信小程序

微信小程序是腾讯公司推出的一种不需要下载安装即可使用的应用，用户通过微信扫一扫或搜索即可打开应用。小程序具有触手可及、用完即走的特点，非常适合开发轻量级的服务应用。

本系统用户端采用微信小程序原生框架开发，配合Vant Weapp组件库，主要特点包括：

（1）组件化开发：小程序提供了丰富的基础组件和API，支持自定义组件开发。

（2）WXML模板：类似HTML的模板语言，用于描述页面结构。

（3）WXSS样式：类似CSS的样式语言，支持样式导入和选择器。

（4）WXS脚本：小程序的脚本语言，用于处理页面逻辑。

### 2.5 JWT技术

JWT（JSON Web Token）是一种开放标准（RFC 7519），用于在各方之间安全地传输信息。JWT由三部分组成：Header（头部）、Payload（载荷）和Signature（签名）。

本系统采用jjwt 0.11.5库实现JWT用户身份认证，主要流程如下：

（1）用户登录时，服务器验证用户凭证，生成包含用户ID、用户名和用户类型的JWT令牌。

（2）客户端将令牌存储在本地，后续请求在Header中携带Bearer令牌。

（3）服务器通过JwtAuthInterceptor拦截器验证令牌的有效性，提取用户信息进行权限判断。

（4）令牌设置7天有效期，过期后用户需要重新登录获取新令牌。

### 2.6 B/S架构

B/S（Browser/Server）架构即浏览器/服务器架构，是一种基于Web的三层架构模式。用户通过浏览器访问Web服务器，Web服务器处理业务逻辑并访问数据库服务器获取数据。

本系统采用前后端分离的B/S架构，具有以下优点：

（1）易于维护：前后端代码分离，可以独立开发和部署。

（2）跨平台：用户只需浏览器即可访问系统，无需安装客户端。

（3）可扩展性：通过负载均衡等技术可以方便地进行横向扩展。

（4）统一接口：前后端通过RESTful API进行通信，接口规范统一。
`);

fs.writeFileSync(filePath, content.join('\n'), 'utf8');
console.log('Part 1 done, size:', fs.statSync(filePath).size);
