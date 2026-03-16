# 婴幼儿疫苗接种管理系统毕业设计论文

# 摘要

随着“健康中国”战略以及“互联网+医疗健康”政策的持续推进，如何把婴幼儿预防接种工作的各个环节进行信息化改造，已经成为基层公共卫生服务当中一个重要的研究方向。传统接种管理模式普遍依靠纸质档案以及电话通知来开展工作，容易出现信息记录不完整、预约管理混乱以及儿童漏种、迟种等问题，难以契合当前精细化管理以及便民服务的要求。鉴于上述现实背景，本文把婴幼儿疫苗接种业务场景当作研究对象，设计并构建了一套婴幼儿疫苗接种管理系统，希望借助信息系统的建设来提升接种管理的规范性和服务质量。

在技术路线方面，系统在后端选用 Spring Boot 作为应用开发框架，运用 MyBatis Plus 来完成数据持久化操作，把 MySQL 作为业务数据的主要存储介质；在前端层面，Web 管理端选用 Vue3 搭配 Element Plus 组件库来构建业务管理界面，家长端则借助微信小程序来开展预约、查询以及消息提醒等交互功能。系统围绕家长、医护人员以及管理人员等不同角色，分别设计并实现了儿童档案管理、接种计划与预约管理、接种记录登记、消息通知推送、疫苗知识库展示以及统计分析等功能模块，从而把分散的业务流程整合到统一的平台当中进行管理。

在系统实现完成之后，本文设计并执行了多组功能测试以及部分性能测试用例，对主要业务流程进行了逐项验证。测试结果表明，系统在常规业务负载下运行稳定，能够较好地完成预约管理、接种登记以及信息查询等工作的支持。综合分析可以认为，本系统在一定程度上提高了基层接种门诊的工作效率以及服务水平，为婴幼儿预防接种领域的信息化建设提供了一种可行的实现方案和参考思路。

**关键词**：婴幼儿疫苗接种；Spring Boot；微信小程序；信息管理系统；预防接种

# Abstract

With the continuous implementation of the “Healthy China” strategy and the “Internet Plus Healthcare” initiative, how to carry out the informatization of each link in infant vaccination has become an important topic in primary public‑health services. In the traditional management mode, vaccination work mainly relies on paper records and telephone notifications. This situation easily leads to incomplete information, disordered appointment management, and problems such as missed or delayed vaccination, which can hardly meet the current requirements for refined management and convenient public services. In view of this practical background, this thesis focuses on the business scenario of infant vaccination and designs an Infant Vaccination Management System, aiming to improve the standardization and service quality of vaccination management by building an information system.

In terms of the technical route, the system adopts Spring Boot as the back‑end development framework, uses MyBatis Plus to perform data persistence operations, and selects MySQL as the primary storage for business data. On the front end, the web management side is built with Vue 3 and the Element Plus component library to provide management interfaces for medical staff and administrators, while the parent side relies on a WeChat Mini Program to support appointment booking, information querying, and message notification. Around different user roles, including parents, medical staff and administrators, the system designs and implements several functional modules, such as child profile management, vaccination schedule and appointment management, vaccination record registration, message notification, vaccine knowledge base display, and statistical analysis, thereby integrating fragmented business workflows into a unified management platform.

After system implementation, this thesis designs and executes multiple sets of functional tests and partial performance tests to verify the main business processes one by one. The test results show that the system runs stably under common workload conditions and can effectively support appointment management, vaccination registration, and information querying. Overall, the system can improve the working efficiency and service level of primary vaccination clinics to a certain extent, and it provides a feasible implementation scheme and reference idea for the informatization construction in the field of infant vaccination.

**Keywords**: infant vaccination; Spring Boot; WeChat Mini Program; information management system; immunization

## 第1章 绪论

### 1.1 课题研究背景

近年来，国家在“健康中国”战略以及“互联网+政务服务”背景下，持续地把儿童预防接种工作当作公共卫生服务体系当中的重要组成部分来推进。婴幼儿疫苗接种工作在客观上起到了有效预防传染病流行、降低婴幼儿发病率以及死亡率的关键作用。但是，在很多基层接种门诊以及社区卫生服务机构当中，仍然存在信息化水平偏低、业务流程依赖人工处理的情况，这样就会使得预约管理、接种记录管理以及随访提醒等工作比较分散，管理效率以及服务质量难以得到进一步提升。

在传统接种管理模式当中，家长往往需要通过电话咨询或者现场排队来完成预约登记，医护人员需要把预约信息以及接种信息手工登记在纸质档案或者简单的电子表格当中。要是遇到接种高峰期，那就很容易出现排队时间过长、信息登记差错率偏高、儿童漏种以及迟种等问题。同时，家长对于儿童个人接种历史、后续接种计划以及不良反应处理办法等信息，往往难以及时、完整地获取，医患之间的信息不对称现象比较突出。

随着移动互联网技术以及云计算技术的广泛普及，越来越多的公共服务系统开始借助微信小程序、移动应用以及 Web 管理平台来开展业务工作。鉴于这一大的技术发展趋势，如果能够把现代信息技术运用到婴幼儿疫苗接种管理当中，把家长端的预约、查询以及健康宣教需求，同医护端的接种登记、统计分析以及提醒管理工作有效衔接起来，那么就可以在很大程度上缓解人工管理带来的压力，提升服务体验，同时也有助于提高接种的规范性以及安全性。

基于上述行业背景，本课题选用 Spring Boot 后端技术架构，配合 MyBatis Plus、MySQL 数据库、Vue3 Web 前端以及微信小程序等技术，来构建一个面向婴幼儿的疫苗接种管理系统，希望把信息化手段真正落到具体的业务场景当中。

### 1.2 课题研究意义

从宏观层面来看，婴幼儿疫苗接种管理系统的研究与开发工作，契合了国家在公共卫生信息化建设方面的整体规划要求。借助统一的接种信息管理平台，可以把分散在不同门诊以及不同终端当中的接种数据集中起来进行管理以及分析，为上级卫生行政部门开展接种率监测、重点人群管理以及异常反应排查等工作提供数据支撑，从而在更大范围内保障儿童群体的健康安全。

从基层医疗机构以及接种门诊的角度来看，构建这样一套系统，可以把原先依赖人工填写、电话通知的工作流程，逐步地转变为依靠系统自动处理的模式。医护人员可以在系统当中开展儿童档案管理工作、预约审核工作以及接种记录登记工作，系统还可以自动生成统计报表以及提醒信息，极大程度上减轻了重复性事务性工作的负担，使得医护人员能够把更多的精力投入到专业技术服务当中。

对于家长这一用户群体而言，系统提供了微信小程序端以及其他移动访问方式，家长可以凭借自己的账号登录系统，来完成儿童档案维护、接种预约、接种记录查询以及疫苗知识学习等操作。这样一来，家长不再需要反复拨打电话或者到现场询问，就可以比较方便地获取到接种相关的信息，有利于提升家长对预防接种工作的理解程度以及配合度。

从高校毕业设计与工程实践的角度来看，本课题在技术路线方面选用了 Spring Boot、MyBatis Plus、JWT 身份认证、Vue3、Element Plus 以及微信小程序等当前主流技术栈。学生在开发过程中，需要把前后端分离架构、权限控制机制、数据库设计以及业务流程建模等多方面内容综合起来进行运用，这对于培养系统分析能力、软件设计能力以及工程实践能力具有较强的锻炼价值。

综合以上几个方面，本课题的研究不仅在实际应用层面具有较为明显的现实意义，同时在教学实践以及个人能力提升方面也具有一定的参考价值。

### 1.3 国内外研究现状分析

在国外，很多发达国家较早地开始把信息化手段引入到免疫规划管理工作当中，逐步形成了比较完善的免疫信息系统。以部分欧美国家为例，政府部门建立了覆盖全国的儿童免疫信息管理平台，把儿童的出生信息、接种信息以及后续随访信息统一纳入到系统当中进行管理。家长可以借助网站或者移动终端来查询儿童的接种记录，医疗机构也可以依靠系统来完成预约、接种登记以及统计分析等工作。这类系统在设计时，往往会更加强调数据隐私保护以及跨机构数据共享机制的构建。

在国内，随着“互联网+医疗健康”政策的大力推进，各地也陆续开展了预防接种信息系统建设。一些省市级疾控中心建设了统一的接种管理平台，把辖区内的儿童接种信息集中起来进行管理，并且开放了部分家长查询接口。但是，从实际应用情况来看，仍然存在以下几个方面的问题：

- **系统入口较为分散**：有的地区只提供 PC 端访问入口，家长使用不够便捷；
- **功能侧重点不完全一致**：部分系统更加侧重管理部门统计分析功能，而面向家长的预约、提醒以及知识宣教功能相对较弱；
- **与基层门诊业务衔接不足**：有的系统在设计时没有充分考虑接种门诊的具体工作流程，导致系统虽然上线了，但是一线医护人员在日常工作当中使用意愿不高。

此外，一些商业公司以及互联网医疗平台也开发了面向个人用户的疫苗接种小程序或者 App，为用户提供接种提醒、接种知识查询以及在线咨询等功能。此类产品在界面设计以及用户体验方面往往较为友好，但是在与基层接种门诊的业务对接、与官方免疫信息系统的数据互通等方面仍然存在一定限制。

综合现有研究与应用现状可以看出，目前在婴幼儿疫苗接种管理这一细分领域，仍然需要构建一套既能够满足基层接种门诊业务需求，又能够为家长提供便捷服务，同时在技术架构上相对先进、易于扩展的系统。本课题正是在这样一种现实需求与技术条件的基础之上来开展研究与实现工作的。

### 1.4 本课题研究的主要内容

围绕婴幼儿疫苗接种管理这一应用场景，本文的研究工作主要围绕以下几个方面来展开：

- **系统需求分析工作**  
  首先，对当前婴幼儿接种管理业务流程进行梳理，分析家长、医护人员以及管理人员等不同角色在实际工作中的具体需求。在此基础上，提炼系统应当具备的核心功能模块以及非功能性要求，为后续设计工作提供依据。

- **系统总体架构与功能模块设计工作**  
  结合前后端分离的设计思想，把系统划分为后端服务子系统、Web 管理端以及微信小程序端等部分。对各个子系统之间的调用关系、数据流向以及部署结构进行设计，并且细化出儿童档案管理、预约管理、接种记录管理、消息通知、疫苗知识库以及统计分析等功能模块。

- **数据库设计与关键数据表结构设计工作**  
  针对系统业务特点，对儿童信息、家长信息、医护人员信息、门诊信息、预约记录、接种记录、接种计划以及消息通知等实体进行分析，完成概念结构以及逻辑结构设计，把二十张左右的业务表结构进行合理划分与约束设计，以保证数据存储的完整性以及一致性。

- **系统详细设计与关键功能实现工作**  
  在技术实现层面，选用 Spring Boot 作为后端开发框架，运用 MyBatis Plus 来实现数据持久化操作，借助 JWT 身份认证机制来进行用户身份校验，把角色权限控制、业务校验逻辑以及异常处理机制嵌入到系统当中。前端方面，Web 管理端采用 Vue3 搭配 Element Plus 组件库来构建交互界面，微信小程序端则围绕家长常用功能来开展界面与交互设计。

- **系统测试与运行效果评估工作**  
  设计并执行功能测试、性能测试以及安全性相关测试用例，对系统的稳定性与可靠性进行验证。结合测试结果以及用户试用反馈，对系统运行效果进行分析，总结系统在实际应用当中的优势以及存在的不足之处。

### 1.5 本论文的结构安排

为了使读者能够较为清晰地把握本课题的研究思路以及系统实现过程，本文在整体结构上的安排如下：

第1章为绪论部分，主要交代课题的研究背景、研究意义、国内外研究现状、本课题的主要研究内容以及论文的结构安排，为全文奠定总体框架。

第2章主要对课题所涉及的关键技术以及理论基础进行介绍，包括 Spring Boot 框架、MyBatis Plus 持久层技术、MySQL 数据库、JWT 身份认证机制、Vue3 与 Element Plus 前端技术，以及微信小程序开发技术等内容，为后续系统设计与实现提供技术支撑。

第3章重点对系统的可行性、业务现状以及需求进行分析，明确系统的目标用户、功能需求以及性能需求，并在此基础上构建系统的需求模型。

第4章从总体层面对系统结构、功能模块、业务流程以及用例进行设计，给出系统的总体架构方案以及关键流程设计结果。

第5章主要围绕数据库设计以及系统各个核心模块的详细设计与实现过程展开说明，包括后端服务实现、微信小程序端实现以及 Web 管理端实现等内容。

第6章对系统进行测试与运行结果分析，给出功能测试、性能测试以及安全性测试的具体过程与结果，对系统的稳定性与实用性进行评价。

第7章对全文研究工作进行总结，分析系统目前存在的不足之处，并且对后续可能开展的扩展研究工作进行展望。
