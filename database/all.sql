/*
SQLyog Ultimate v10.00 Beta1
MySQL - 8.0.44 : Database - vaccine_management
*********************************************************************
*/

/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
CREATE DATABASE /*!32312 IF NOT EXISTS*/`vaccine_management` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `vaccine_management`;

/*Table structure for table `admin_operation_log` */

DROP TABLE IF EXISTS `admin_operation_log`;

CREATE TABLE `admin_operation_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `admin_id` bigint DEFAULT NULL,
  `admin_name` varchar(50) DEFAULT NULL,
  `operation` varchar(20) DEFAULT NULL,
  `target_type` varchar(200) DEFAULT NULL,
  `target_id` bigint DEFAULT NULL,
  `detail` varchar(500) DEFAULT NULL,
  `ip` varchar(50) DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_admin_id` (`admin_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='管理员操作日志表';

/*Data for the table `admin_operation_log` */

insert  into `admin_operation_log`(`id`,`admin_id`,`admin_name`,`operation`,`target_type`,`target_id`,`detail`,`ip`,`create_time`) values (1,1,'admin','POST','/admin/message/send-batch',NULL,'POST /admin/message/send-batch','0:0:0:0:0:0:0:1','2026-02-19 14:29:23'),(2,1,'admin','POST','/admin/message/send-batch',NULL,'POST /admin/message/send-batch','0:0:0:0:0:0:0:1','2026-02-19 14:31:37'),(3,1,'admin','POST','/admin/message/send-batch',NULL,'POST /admin/message/send-batch','0:0:0:0:0:0:0:1','2026-02-19 14:41:55'),(4,1,'admin','POST','/admin/message/send-batch',NULL,'POST /admin/message/send-batch','0:0:0:0:0:0:0:1','2026-02-19 14:45:17'),(5,1,'admin','DELETE','/admin/message/22',NULL,'DELETE /admin/message/22','0:0:0:0:0:0:0:1','2026-02-19 14:45:22'),(6,1,'admin','DELETE','/admin/message/23',NULL,'DELETE /admin/message/23','0:0:0:0:0:0:0:1','2026-02-19 14:45:24'),(7,1,'admin','DELETE','/admin/message/24',NULL,'DELETE /admin/message/24','0:0:0:0:0:0:0:1','2026-02-19 14:45:26'),(8,1,'admin','DELETE','/admin/message/25',NULL,'DELETE /admin/message/25','0:0:0:0:0:0:0:1','2026-02-19 14:45:58'),(9,1,'admin','DELETE','/admin/message/26',NULL,'DELETE /admin/message/26','0:0:0:0:0:0:0:1','2026-02-19 14:46:00'),(10,1,'admin','DELETE','/admin/message/27',NULL,'DELETE /admin/message/27','0:0:0:0:0:0:0:1','2026-02-19 14:46:02'),(11,1,'admin','POST','/api/child/page',NULL,'POST /api/child/page','0:0:0:0:0:0:0:1','2026-02-19 14:47:24'),(12,1,'admin','POST','/api/child/page',NULL,'POST /api/child/page','0:0:0:0:0:0:0:1','2026-02-19 14:47:32'),(13,1,'admin','POST','/api/child/page',NULL,'POST /api/child/page','0:0:0:0:0:0:0:1','2026-02-19 14:52:18'),(14,1,'admin','POST','/api/child/page',NULL,'POST /api/child/page','0:0:0:0:0:0:0:1','2026-02-19 14:52:25'),(15,1,'admin','POST','/api/child/page',NULL,'POST /api/child/page','0:0:0:0:0:0:0:1','2026-02-19 14:54:17'),(16,1,'admin','POST','/api/child/page',NULL,'POST /api/child/page','0:0:0:0:0:0:0:1','2026-02-19 14:56:39'),(17,1,'admin','POST','/api/child/page',NULL,'POST /api/child/page','0:0:0:0:0:0:0:1','2026-02-19 14:58:46'),(18,1,'admin','POST','/api/child/page',NULL,'POST /api/child/page','0:0:0:0:0:0:0:1','2026-02-19 14:58:54'),(19,1,'admin','POST','/api/child/page',NULL,'POST /api/child/page','0:0:0:0:0:0:0:1','2026-02-19 20:31:46'),(20,1,'admin','POST','/api/child/page',NULL,'POST /api/child/page','0:0:0:0:0:0:0:1','2026-02-19 20:32:55');

/*Table structure for table `admin_user` */

DROP TABLE IF EXISTS `admin_user`;

CREATE TABLE `admin_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '登录账号',
  `password` varchar(255) NOT NULL COMMENT '登录密码（加密）',
  `admin_name` varchar(50) NOT NULL COMMENT '管理员姓名',
  `phone` varchar(11) DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `role_type` tinyint NOT NULL DEFAULT '1' COMMENT '角色类型 1-超级管理员 2-普通管理员',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态 0-禁用 1-启用',
  `last_login_time` datetime DEFAULT NULL COMMENT '最后登录时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除 0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='管理员表';

/*Data for the table `admin_user` */

insert  into `admin_user`(`id`,`username`,`password`,`admin_name`,`phone`,`email`,`role_type`,`status`,`last_login_time`,`create_time`,`update_time`,`deleted`) values (1,'admin','$2a$10$YeLN0VJyEE2mrbCMOTeJfOuBEPVr2CDKudRC7wbhEuzc7ebjce/J2','超级管理员','13800138000',NULL,1,1,'2026-02-19 20:31:37','2025-10-30 20:26:54','2025-10-30 22:19:28',0);

/*Table structure for table `appointment_record` */

DROP TABLE IF EXISTS `appointment_record`;

CREATE TABLE `appointment_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `appointment_no` varchar(32) NOT NULL COMMENT '预约单号',
  `parent_id` bigint NOT NULL COMMENT '家长ID',
  `child_id` bigint NOT NULL COMMENT '儿童ID',
  `child_name` varchar(50) NOT NULL COMMENT '儿童姓名（冗余）',
  `vaccine_id` bigint DEFAULT NULL COMMENT '疫苗ID',
  `vaccine_name` varchar(100) DEFAULT NULL COMMENT '疫苗名称（冗余）',
  `batch_number` varchar(50) DEFAULT NULL COMMENT '疫苗批次号',
  `dose_number` int DEFAULT NULL COMMENT '接种剂次',
  `clinic_id` bigint NOT NULL COMMENT '门诊ID',
  `clinic_name` varchar(100) NOT NULL COMMENT '门诊名称（冗余）',
  `slot_id` bigint DEFAULT NULL COMMENT '号源ID',
  `appointment_date` date NOT NULL COMMENT '预约日期',
  `time_slot` varchar(20) NOT NULL COMMENT '预约时段',
  `appointment_type` tinyint NOT NULL DEFAULT '1' COMMENT '预约类型 1-在线预约 2-现场预约',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态 1-待接种 2-已完成 3-已取消 4-已改期 5-已过期',
  `payment_status` tinyint DEFAULT '0' COMMENT '收费状态 0-未收费 1-已收费（线下）',
  `payment_amount` decimal(10,2) DEFAULT '0.00' COMMENT '收费金额（记录用，非实际收款）',
  `payment_time` datetime DEFAULT NULL COMMENT '收费时间（登记时间）',
  `payment_staff_id` bigint DEFAULT NULL COMMENT '收费登记人员ID',
  `payment_staff_name` varchar(50) DEFAULT NULL COMMENT '收费登记人员姓名',
  `cancel_reason` varchar(255) DEFAULT NULL COMMENT '取消原因',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除 0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_appointment_no` (`appointment_no`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_child_id` (`child_id`),
  KEY `idx_appointment_date` (`appointment_date`),
  KEY `idx_status` (`status`),
  KEY `idx_vaccine_dose` (`vaccine_id`,`dose_number`),
  KEY `idx_payment_status` (`payment_status`),
  KEY `idx_payment_time` (`payment_time`)
) ENGINE=InnoDB AUTO_INCREMENT=67 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='预约记录表';

/*Data for the table `appointment_record` */

insert  into `appointment_record`(`id`,`appointment_no`,`parent_id`,`child_id`,`child_name`,`vaccine_id`,`vaccine_name`,`batch_number`,`dose_number`,`clinic_id`,`clinic_name`,`slot_id`,`appointment_date`,`time_slot`,`appointment_type`,`status`,`payment_status`,`payment_amount`,`payment_time`,`payment_staff_id`,`payment_staff_name`,`cancel_reason`,`remark`,`create_time`,`update_time`,`deleted`) values (44,'APT202412010001',1,1,'张小宝',2,'乙肝疫苗',NULL,NULL,1,'市第一人民医院预防接种门诊',1,'2024-12-01','08:00-08:30',1,5,0,'0.00',NULL,NULL,NULL,NULL,NULL,'2025-11-23 14:41:06','2025-11-23 14:41:06',0),(45,'APT202412010002',2,3,'李小明',2,'乙肝疫苗',NULL,NULL,1,'市第一人民医院预防接种门诊',2,'2024-12-01','08:30-09:00',1,5,0,'0.00',NULL,NULL,NULL,NULL,NULL,'2025-11-23 14:41:06','2025-11-23 14:41:06',0),(46,'APT202412010003',3,4,'王小花',1,'卡介苗',NULL,NULL,1,'市第一人民医院预防接种门诊',3,'2024-12-01','09:00-09:30',1,5,0,'0.00',NULL,NULL,NULL,NULL,NULL,'2025-11-23 14:41:06','2025-11-23 14:41:06',0),(47,'APT202402160001',1,1,'张小宝',2,'乙肝疫苗',NULL,NULL,1,'市第一人民医院预防接种门诊',1,'2024-02-16','08:00-08:30',1,2,0,'0.00',NULL,NULL,NULL,NULL,'接种顺利','2025-11-23 14:41:06','2025-11-23 14:41:06',0),(48,'APT202405110001',2,3,'李小明',1,'卡介苗',NULL,NULL,1,'市第一人民医院预防接种门诊',1,'2024-05-11','09:00-09:30',1,2,0,'0.00',NULL,NULL,NULL,NULL,'接种顺利','2025-11-23 14:41:06','2025-11-23 14:41:06',0),(49,'APT202411200001',3,4,'王小花',2,'乙肝疫苗',NULL,NULL,1,'市第一人民医院预防接种门诊',1,'2024-11-20','09:00-09:30',1,3,0,'0.00',NULL,NULL,NULL,'儿童感冒推迟接种',NULL,'2025-11-23 14:41:06','2025-11-23 14:41:06',0),(50,'APT1993626612525776896',40,53,'小小张',1,'卡介苗',NULL,NULL,1,'市第一人民医院预防接种门诊',NULL,'2025-11-26','08:00-09:00',1,3,0,'0.00',NULL,NULL,NULL,'用户主动取消','','2025-11-26 18:23:19','2025-11-26 18:23:19',0),(51,'APT1993833553122373632',40,52,'小张',1,'卡介苗',NULL,NULL,1,'市第一人民医院预防接种门诊',NULL,'2025-11-27','08:00-09:00',1,5,0,'0.00',NULL,NULL,NULL,NULL,'','2025-11-27 08:05:37','2025-11-27 08:05:37',0),(52,'APT1993834143525187584',40,52,'小张',2,'乙肝疫苗',NULL,NULL,1,'市第一人民医院预防接种门诊',NULL,'2025-11-27','08:00-09:00',1,5,0,'0.00',NULL,NULL,NULL,NULL,'','2025-11-27 08:07:58','2025-11-27 08:07:58',0),(53,'APT1994224945266991104',40,55,'大张',1,'卡介苗',NULL,NULL,2,'区妇幼保健院接种中心',NULL,'2025-12-28','14:00-15:00',1,3,0,'0.00',NULL,NULL,NULL,'用户主动取消','','2025-11-28 10:00:53','2025-11-28 10:00:53',0),(54,'APT1994231530487828480',40,55,'大张',2,'乙肝疫苗',NULL,NULL,1,'市第一人民医院预防接种门诊',NULL,'2025-11-28','11:00-12:00',1,2,0,'0.00',NULL,NULL,NULL,NULL,'','2025-11-28 10:27:03','2025-11-28 10:27:03',0),(55,'APT1994232132789882880',40,55,'大张',3,'脊髓灰质炎疫苗',NULL,NULL,16,'市儿童医院接种中心',NULL,'2025-11-28','14:00-15:00',1,5,0,'0.00',NULL,NULL,NULL,NULL,'','2025-11-28 10:29:26','2025-11-28 10:29:26',0),(56,'APT1994244111776727040',40,55,'大张',6,'百白破疫苗',NULL,NULL,2,'区妇幼保健院接种中心',NULL,'2025-11-28','14:00-15:00',1,2,0,'0.00',NULL,NULL,NULL,NULL,'','2025-11-28 11:17:02','2025-12-04 10:18:04',0),(57,'APT1994293653905661952',40,55,'大张',1,'卡介苗',NULL,NULL,2,'区妇幼保健院接种中心',NULL,'2025-11-28','15:00-16:00',1,5,0,'0.00',NULL,NULL,NULL,NULL,'','2025-11-28 14:33:54','2025-11-28 14:33:54',0),(58,'APT1994309897430007808',40,55,'大张',21,'狂犬病疫苗',NULL,NULL,2,'区妇幼保健院接种中心',NULL,'2025-11-28','16:00-17:00',1,5,0,'0.00',NULL,NULL,NULL,NULL,'','2025-11-28 15:38:27','2025-12-04 10:18:04',0),(59,'APT1994318560974663680',40,55,'大张',2,'乙肝疫苗',NULL,1,2,'区妇幼保健院接种中心',NULL,'2025-11-28','15:00-16:00',1,5,0,'0.00',NULL,NULL,NULL,NULL,'','2025-11-28 16:12:52','2025-11-28 16:12:52',0),(60,'APT1995007743158460416',40,55,'大张',3,'脊髓灰质炎疫苗',NULL,1,1,'市第一人民医院预防接种门诊',NULL,'2025-11-30','14:00-15:00',1,5,0,'0.00',NULL,NULL,NULL,NULL,'','2025-11-30 13:51:26','2025-11-30 13:51:26',0),(61,'APT1996370701188870144',40,52,'小张',2,'乙肝疫苗',NULL,1,2,'区妇幼保健院接种中心',NULL,'2025-12-04','08:00-09:00',1,2,0,'0.00',NULL,NULL,NULL,NULL,'','2025-12-04 08:07:21','2025-12-04 08:07:21',0),(62,'APT1996388054987456512',40,55,'大张',3,'脊髓灰质炎疫苗',NULL,1,2,'区妇幼保健院接种中心',NULL,'2025-12-04','09:00-10:00',1,5,0,'0.00',NULL,NULL,NULL,NULL,'','2025-12-04 09:16:18','2025-12-04 09:16:18',0),(63,'APT1996401823574712320',40,55,'大张',3,'脊髓灰质炎疫苗',NULL,1,2,'区妇幼保健院接种中心',NULL,'2025-12-04','10:00-11:00',1,2,0,'0.00',NULL,NULL,NULL,NULL,'逾期重新预约','2025-12-04 10:11:01','2025-12-04 10:11:01',0),(64,'APT1998941134933291008',40,55,'大张',11,'五联疫苗',NULL,1,2,'区妇幼保健院接种中心',NULL,'2025-12-11','10:00-11:00',1,2,0,'0.00',NULL,NULL,NULL,NULL,'','2025-12-11 10:21:20','2025-12-11 10:21:20',0),(65,'APT1999045257510875136',40,55,'大张',3,'脊髓灰质炎疫苗',NULL,2,2,'区妇幼保健院接种中心',NULL,'2025-12-12','08:00-09:00',1,5,0,'0.00',NULL,NULL,NULL,NULL,'','2025-12-11 17:15:05','2025-12-11 17:15:05',0),(66,'APT2024382441876918272',40,55,'大张',10,'13价肺炎结合疫苗',NULL,1,2,'区妇幼保健院接种中心',NULL,'2026-02-19','15:00-16:00',1,2,1,'698.00','2026-02-19 15:17:06',24,'王医生',NULL,'','2026-02-19 15:16:00','2026-02-19 15:16:00',0);

/*Table structure for table `appointment_slot` */

DROP TABLE IF EXISTS `appointment_slot`;

CREATE TABLE `appointment_slot` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `clinic_id` bigint NOT NULL COMMENT '门诊ID',
  `appointment_date` date NOT NULL COMMENT '预约日期',
  `time_slot` varchar(20) NOT NULL COMMENT '时段（如：09:00-09:30）',
  `slot_type` tinyint NOT NULL DEFAULT '1' COMMENT '时段类型 1-上午 2-下午',
  `total_count` int NOT NULL DEFAULT '0' COMMENT '总号源数',
  `booked_count` int NOT NULL DEFAULT '0' COMMENT '已预约数',
  `available_count` int NOT NULL DEFAULT '0' COMMENT '剩余号源',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态 0-停用 1-可预约 2-已满',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除 0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_clinic_date` (`clinic_id`,`appointment_date`),
  KEY `idx_appointment_date` (`appointment_date`)
) ENGINE=InnoDB AUTO_INCREMENT=71 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='号源信息表';

/*Data for the table `appointment_slot` */

insert  into `appointment_slot`(`id`,`clinic_id`,`appointment_date`,`time_slot`,`slot_type`,`total_count`,`booked_count`,`available_count`,`status`,`create_time`,`update_time`,`deleted`) values (65,1,'2024-12-01','08:00-08:30',1,10,2,8,1,'2025-11-23 14:41:06','2025-11-23 14:41:06',0),(66,1,'2024-12-01','08:30-09:00',1,10,1,9,1,'2025-11-23 14:41:06','2025-11-23 14:41:06',0),(67,1,'2024-12-01','09:00-09:30',1,10,1,9,1,'2025-11-23 14:41:06','2025-11-23 14:41:06',0),(68,1,'2024-12-01','14:00-14:30',2,10,0,10,1,'2025-11-23 14:41:06','2025-11-23 14:41:06',0),(69,2,'2024-12-01','08:30-09:00',1,8,1,7,1,'2025-11-23 14:41:06','2025-11-23 14:41:06',0),(70,2,'2024-12-01','09:00-09:30',1,8,0,8,1,'2025-11-23 14:41:06','2025-11-23 14:41:06',0);

/*Table structure for table `child_profile` */

DROP TABLE IF EXISTS `child_profile`;

CREATE TABLE `child_profile` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `parent_id` bigint NOT NULL COMMENT '家长用户ID',
  `child_name` varchar(50) NOT NULL COMMENT '儿童姓名',
  `gender` tinyint NOT NULL COMMENT '性别 0-女 1-男',
  `birth_date` date NOT NULL COMMENT '出生日期',
  `id_card` varchar(18) DEFAULT NULL COMMENT '身份证号',
  `birth_certificate` varchar(50) DEFAULT NULL COMMENT '出生证明编号',
  `guardian_name` varchar(50) DEFAULT NULL COMMENT '监护人姓名',
  `guardian_phone` varchar(11) DEFAULT NULL COMMENT '监护人电话',
  `guardian_relation` varchar(20) DEFAULT NULL COMMENT '监护人关系',
  `address` varchar(255) DEFAULT NULL COMMENT '居住地址',
  `blood_type` varchar(10) DEFAULT NULL COMMENT '血型',
  `allergy_history` text COMMENT '过敏史',
  `medical_history` text COMMENT '既往病史',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态 0-停用 1-正常',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除 0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_id_card` (`id_card`),
  KEY `idx_birth_date` (`birth_date`)
) ENGINE=InnoDB AUTO_INCREMENT=56 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='儿童档案表';

/*Data for the table `child_profile` */

insert  into `child_profile`(`id`,`parent_id`,`child_name`,`gender`,`birth_date`,`id_card`,`birth_certificate`,`guardian_name`,`guardian_phone`,`guardian_relation`,`address`,`blood_type`,`allergy_history`,`medical_history`,`status`,`create_time`,`update_time`,`deleted`) values (46,1,'张小宝',1,'2024-01-15','440105202401151234','W440105202400001','张丽华','13800000001','mother','深圳市南山区科技园南路10号','A',NULL,NULL,1,'2025-11-23 14:41:06','2025-11-23 14:41:06',0),(47,1,'张小美',0,'2024-03-20','440105202403201235','W440105202400002','张丽华','13800000001','mother','深圳市南山区科技园南路10号','A',NULL,NULL,1,'2025-11-23 14:41:06','2025-11-23 14:41:06',0),(48,2,'李小明',1,'2024-05-10','440106202405105678','W440106202400003','李明','13800000002','father','深圳市福田区福华路20号','O',NULL,NULL,1,'2025-11-23 14:41:06','2025-11-23 14:41:06',0),(49,3,'王小花',0,'2024-06-25','440107202406253456','W440107202400004','王芳','13800000003','mother','深圳市罗湖区深南东路30号','B','青霉素过敏',NULL,1,'2025-11-23 14:41:06','2025-11-23 14:41:06',0),(50,4,'刘小强',1,'2023-02-14','440108202302147890','W440108202300005','刘娟','13800000004','mother','深圳市南山区后海大道40号','AB',NULL,NULL,1,'2025-11-23 14:41:06','2025-11-23 14:41:06',0),(51,5,'陈小雨',0,'2023-04-08','440109202304081122','W440109202300006','陈强','13800000005','father','深圳市福田区华强北路50号','A',NULL,NULL,1,'2025-11-23 14:41:06','2025-11-23 14:41:06',0),(52,40,'小张',0,'2025-11-26','130431202506060606',NULL,NULL,'19837043751',NULL,'邯郸市',NULL,NULL,NULL,1,'2025-11-26 15:26:55','2025-11-26 15:26:55',0),(53,40,'小小张',0,'2025-11-26','130431202606060808',NULL,NULL,'',NULL,'',NULL,NULL,NULL,1,'2025-11-26 15:29:45','2025-11-26 15:29:45',0),(54,40,'小小小张',0,'2025-11-26','130431202511262125',NULL,NULL,'',NULL,'',NULL,NULL,NULL,1,'2025-11-26 20:19:39','2025-11-26 20:19:39',0),(55,40,'大张',0,'2024-11-28','130431200206082122',NULL,NULL,'',NULL,'邯郸',NULL,NULL,NULL,1,'2025-11-28 08:19:51','2025-11-28 08:19:51',0);

/*Table structure for table `clinic_info` */

DROP TABLE IF EXISTS `clinic_info`;

CREATE TABLE `clinic_info` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `clinic_name` varchar(100) NOT NULL COMMENT '门诊名称',
  `clinic_code` varchar(50) DEFAULT NULL COMMENT '门诊编码',
  `province` varchar(50) DEFAULT NULL COMMENT '省份',
  `city` varchar(50) DEFAULT NULL COMMENT '城市',
  `district` varchar(50) DEFAULT NULL COMMENT '区县',
  `address` varchar(255) DEFAULT NULL COMMENT '详细地址',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `business_hours` varchar(100) DEFAULT NULL COMMENT '营业时间',
  `description` text COMMENT '门诊介绍',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态 0-停用 1-启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除 0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_clinic_code` (`clinic_code`)
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='门诊信息表';

/*Data for the table `clinic_info` */

insert  into `clinic_info`(`id`,`clinic_name`,`clinic_code`,`province`,`city`,`district`,`address`,`contact_phone`,`business_hours`,`description`,`status`,`create_time`,`update_time`,`deleted`) values (1,'市第一人民医院预防接种门诊','CLINIC001','广东省','深圳市','南山区','科技园南路1号','0755-12345678','周一至周五 08:00-17:00',NULL,1,'2025-10-30 20:26:54','2025-10-30 20:26:54',0),(2,'区妇幼保健院接种中心','CLINIC002','广东省','深圳市','福田区','福华路2号','0755-87654321','周一至周六 08:30-17:30',NULL,1,'2025-10-30 20:26:54','2025-10-30 20:26:54',0),(16,'市儿童医院接种中心','CLINIC003','广东省','深圳市','罗湖区','深南东路3号','0755-11112222','周一至周日 08:00-18:00',NULL,1,'2025-11-23 14:41:06','2025-11-23 14:41:06',0),(17,'龙华区妇幼保健院','CLINIC004','广东省','深圳市','龙华区','民治大道100号','0755-33334444','周一至周五 09:00-17:00',NULL,1,'2025-11-23 14:41:06','2025-11-23 14:41:06',0);

/*Table structure for table `clinic_vaccine_inventory` */

DROP TABLE IF EXISTS `clinic_vaccine_inventory`;

CREATE TABLE `clinic_vaccine_inventory` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `clinic_id` bigint NOT NULL COMMENT '门诊ID',
  `vaccine_id` bigint NOT NULL COMMENT '疫苗ID',
  `vaccine_name` varchar(100) NOT NULL COMMENT '疫苗名称（冗余）',
  `batch_number` varchar(50) DEFAULT NULL COMMENT '批次号',
  `manufacturer` varchar(200) DEFAULT NULL COMMENT '生产厂家',
  `production_date` date DEFAULT NULL COMMENT '生产日期',
  `expiry_date` date DEFAULT NULL COMMENT '有效期至',
  `total_quantity` int NOT NULL DEFAULT '0' COMMENT '总库存数量',
  `available_quantity` int NOT NULL DEFAULT '0' COMMENT '可用数量',
  `reserved_quantity` int NOT NULL DEFAULT '0' COMMENT '预约占用数量',
  `used_quantity` int NOT NULL DEFAULT '0' COMMENT '已使用数量',
  `unit_price` decimal(10,2) DEFAULT '0.00' COMMENT '单价',
  `storage_location` varchar(100) DEFAULT NULL COMMENT '存储位置',
  `storage_temperature` varchar(50) DEFAULT NULL COMMENT '存储温度要求',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态 0-停用 1-正常 2-即将过期 3-已过期',
  `low_stock_threshold` int DEFAULT '10' COMMENT '低库存阈值',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除 0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_clinic_vaccine` (`clinic_id`,`vaccine_id`),
  KEY `idx_batch_number` (`batch_number`),
  KEY `idx_expiry_date` (`expiry_date`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='门诊疫苗库存表';

/*Data for the table `clinic_vaccine_inventory` */

insert  into `clinic_vaccine_inventory`(`id`,`clinic_id`,`vaccine_id`,`vaccine_name`,`batch_number`,`manufacturer`,`production_date`,`expiry_date`,`total_quantity`,`available_quantity`,`reserved_quantity`,`used_quantity`,`unit_price`,`storage_location`,`storage_temperature`,`status`,`low_stock_threshold`,`remark`,`create_time`,`update_time`,`deleted`) values (1,1,1,'卡介苗','BCG202401001','成都生物制品研究所','2024-01-15','2025-07-15',100,85,5,10,'0.00','A区冷藏柜1','2-8℃',1,20,NULL,'2026-01-05 22:06:30','2026-01-05 22:06:30',0),(2,1,2,'乙肝疫苗','HepB202401001','深圳康泰生物','2024-02-01','2026-02-01',200,165,10,25,'0.00','A区冷藏柜2','2-8℃',1,30,NULL,'2026-01-05 22:06:30','2026-01-05 22:06:30',0),(3,1,3,'脊髓灰质炎疫苗','OPV202401001','北京科兴','2024-01-20','2025-07-20',150,120,8,22,'0.00','A区冷藏柜3','2-8℃',1,25,NULL,'2026-01-05 22:06:30','2026-01-05 22:06:30',0),(4,1,6,'百白破疫苗','DTaP202401001','武汉生物制品研究所','2024-03-01','2026-03-01',180,145,12,23,'0.00','A区冷藏柜4','2-8℃',1,30,NULL,'2026-01-05 22:06:30','2026-01-05 22:06:30',0),(5,1,10,'13价肺炎结合疫苗','PCV13202401001','辉瑞（沛儿13）','2024-01-10','2025-07-10',50,28,8,14,'698.00','B区冷藏柜1','2-8℃',2,10,NULL,'2026-01-05 22:06:30','2026-01-05 22:06:30',0),(6,1,11,'五联疫苗','Pentaxim202401001','赛诺菲（潘太欣）','2024-02-15','2025-08-15',60,42,6,12,'720.00','B区冷藏柜2','2-8℃',1,15,NULL,'2026-01-05 22:06:30','2026-01-05 22:06:30',0),(7,1,13,'轮状病毒疫苗（国产单价）','RV1202401001','兰州所（兰菌净）','2024-03-01','2025-09-01',80,65,5,10,'148.00','B区冷藏柜3','2-8℃',1,20,NULL,'2026-01-05 22:06:30','2026-01-05 22:06:30',0),(8,1,17,'手足口病疫苗','EV71202401001','科兴生物','2024-01-25','2025-07-25',70,52,7,11,'218.00','B区冷藏柜4','2-8℃',1,15,NULL,'2026-01-05 22:06:30','2026-01-05 22:06:30',0),(9,1,19,'水痘疫苗','Varicella202401001','百克生物','2024-02-20','2025-08-20',90,68,9,13,'238.00','B区冷藏柜5','2-8℃',1,20,NULL,'2026-01-05 22:06:30','2026-01-05 22:06:30',0),(10,2,1,'卡介苗','BCG202401002','成都生物制品研究所','2024-01-18','2025-07-18',80,65,4,11,'0.00','A区冷藏柜1','2-8℃',1,15,NULL,'2026-01-05 22:06:30','2026-01-05 22:06:30',0),(11,2,2,'乙肝疫苗','HepB202401002','深圳康泰生物','2024-02-05','2026-02-05',150,125,8,17,'0.00','A区冷藏柜2','2-8℃',1,25,NULL,'2026-01-05 22:06:30','2026-01-05 22:06:30',0),(12,2,10,'13价肺炎结合疫苗','PCV13202401002','辉瑞（沛儿13）','2024-01-12','2025-07-12',40,17,7,16,'698.00','B区冷藏柜1','2-8℃',2,10,NULL,'2026-01-05 22:06:30','2026-02-19 15:16:00',0),(13,2,11,'五联疫苗','Pentaxim202401002','赛诺菲（潘太欣）','2024-02-18','2025-08-18',45,32,5,8,'720.00','B区冷藏柜2','2-8℃',1,12,NULL,'2026-01-05 22:06:30','2026-01-05 22:06:30',0),(14,2,14,'轮状病毒疫苗（进口五价）','RV5202401001','默沙东（Rotateq）','2024-03-05','2025-09-05',35,22,4,9,'398.00','B区冷藏柜3','2-8℃',1,10,NULL,'2026-01-05 22:06:30','2026-01-05 22:06:30',0),(15,16,1,'卡介苗','BCG202401003','成都生物制品研究所','2024-01-20','2025-07-20',120,95,6,19,'0.00','A区冷藏柜1','2-8℃',1,25,NULL,'2026-01-05 22:06:30','2026-01-05 22:06:30',0),(16,16,2,'乙肝疫苗','HepB202401003','深圳康泰生物','2024-02-08','2026-02-08',250,205,15,30,'0.00','A区冷藏柜2','2-8℃',1,40,NULL,'2026-01-05 22:06:30','2026-01-05 22:06:30',0),(17,16,10,'13价肺炎结合疫苗','PCV13202401003','辉瑞（沛儿13）','2024-01-15','2025-07-15',80,52,10,18,'698.00','B区冷藏柜1','2-8℃',1,15,NULL,'2026-01-05 22:06:30','2026-01-05 22:06:30',0),(18,16,11,'五联疫苗','Pentaxim202401003','赛诺菲（潘太欣）','2024-02-20','2025-08-20',100,75,8,17,'720.00','B区冷藏柜2','2-8℃',1,20,NULL,'2026-01-05 22:06:30','2026-01-05 22:06:30',0),(19,16,18,'四价流感疫苗','IIV4202401001','华兰生物','2024-09-01','2025-08-31',200,165,12,23,'158.00','B区冷藏柜3','2-8℃',1,30,NULL,'2026-01-05 22:06:30','2026-01-05 22:06:30',0);

/*Table structure for table `community_comment` */

DROP TABLE IF EXISTS `community_comment`;

CREATE TABLE `community_comment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `post_id` bigint NOT NULL COMMENT '帖子ID',
  `user_id` bigint NOT NULL COMMENT '评论用户ID',
  `user_name` varchar(50) DEFAULT NULL COMMENT '用户昵称（冗余）',
  `user_avatar` varchar(255) DEFAULT NULL COMMENT '用户头像（冗余）',
  `content` varchar(500) NOT NULL COMMENT '评论内容',
  `parent_id` bigint DEFAULT NULL COMMENT '父评论ID（回复评论时使用）',
  `reply_to_user_id` bigint DEFAULT NULL COMMENT '回复的用户ID',
  `reply_to_user_name` varchar(50) DEFAULT NULL COMMENT '回复的用户昵称',
  `like_count` int DEFAULT '0' COMMENT '点赞数',
  `status` tinyint DEFAULT '1' COMMENT '状态 1-正常 2-隐藏',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT '0' COMMENT '逻辑删除 0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_post_id` (`post_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='社区评论表';

/*Data for the table `community_comment` */

insert  into `community_comment`(`id`,`post_id`,`user_id`,`user_name`,`user_avatar`,`content`,`parent_id`,`reply_to_user_id`,`reply_to_user_name`,`like_count`,`status`,`create_time`,`update_time`,`deleted`) values (1,4,40,'贾子轩',NULL,'你也好',NULL,NULL,NULL,0,1,'2025-11-28 20:39:56','2025-11-28 20:39:56',0),(2,6,40,'贾子轩',NULL,'测试2',NULL,NULL,NULL,0,1,'2026-02-18 19:49:43','2026-02-18 19:49:43',0);

/*Table structure for table `community_like` */

DROP TABLE IF EXISTS `community_like`;

CREATE TABLE `community_like` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '点赞用户ID',
  `target_type` tinyint NOT NULL COMMENT '点赞目标类型 1-帖子 2-评论',
  `target_id` bigint NOT NULL COMMENT '目标ID（帖子ID或评论ID）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_target` (`user_id`,`target_type`,`target_id`) COMMENT '用户对同一目标只能点赞一次',
  KEY `idx_target` (`target_type`,`target_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='社区点赞表';

/*Data for the table `community_like` */

insert  into `community_like`(`id`,`user_id`,`target_type`,`target_id`,`create_time`) values (1,40,1,3,'2025-11-28 19:59:51'),(3,40,1,4,'2025-11-28 20:00:10'),(4,40,1,2,'2025-11-28 20:00:18'),(5,40,1,1,'2025-11-28 20:37:26');

/*Table structure for table `community_post` */

DROP TABLE IF EXISTS `community_post`;

CREATE TABLE `community_post` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '发帖用户ID（家长ID）',
  `user_name` varchar(50) DEFAULT NULL COMMENT '用户昵称（冗余）',
  `user_avatar` varchar(255) DEFAULT NULL COMMENT '用户头像（冗余）',
  `title` varchar(200) NOT NULL COMMENT '帖子标题',
  `content` text NOT NULL COMMENT '帖子内容',
  `images` varchar(1000) DEFAULT NULL COMMENT '图片URL列表，多个用逗号分隔',
  `category` varchar(50) DEFAULT NULL COMMENT '分类：育儿经验、疫苗咨询、健康知识、其他',
  `view_count` int DEFAULT '0' COMMENT '浏览次数',
  `like_count` int DEFAULT '0' COMMENT '点赞数',
  `comment_count` int DEFAULT '0' COMMENT '评论数',
  `status` tinyint DEFAULT '1' COMMENT '状态 1-正常 2-隐藏 3-删除',
  `is_top` tinyint DEFAULT '0' COMMENT '是否置顶 0-否 1-是',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT '0' COMMENT '逻辑删除 0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_category` (`category`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='社区帖子表';

/*Data for the table `community_post` */

insert  into `community_post`(`id`,`user_id`,`user_name`,`user_avatar`,`title`,`content`,`images`,`category`,`view_count`,`like_count`,`comment_count`,`status`,`is_top`,`create_time`,`update_time`,`deleted`) values (1,1,'张妈妈',NULL,'宝宝接种疫苗后发烧怎么办？','我家宝宝今天打完疫苗后有点发烧，体温37.8度，需要去医院吗？有经验的妈妈们给点建议。',NULL,'疫苗咨询',131,16,8,1,0,'2025-11-28 09:42:18','2026-02-18 19:55:48',0),(2,2,'李妈妈',NULL,'分享一下宝宝辅食添加经验','我家宝宝6个月了，最近开始添加辅食，记录一下这段时间的经验，希望对大家有帮助。首先是米粉，然后慢慢加蔬菜泥...',NULL,'育儿经验',259,33,12,1,0,'2025-11-28 09:42:18','2025-11-28 09:42:18',0),(3,3,'王妈妈',NULL,'13价肺炎疫苗有必要打吗？','看到很多妈妈都在讨论二类疫苗，想问问13价肺炎疫苗有没有必要打？价格有点贵，但又怕不打以后后悔。',NULL,'疫苗咨询',200,25,15,1,0,'2025-11-28 09:42:18','2025-11-28 09:42:18',0),(4,40,'贾子轩',NULL,'你好','你好','','疫苗咨询',8,1,1,1,0,'2025-11-28 19:59:37','2025-11-28 19:59:37',0),(5,40,'贾子轩',NULL,'大家好 ','大家好','','疫苗咨询',0,0,0,1,1,'2025-12-11 17:12:16','2026-02-18 19:55:50',0),(6,40,'贾子轩',NULL,'Hi','测试','','疫苗咨询',1,0,1,1,0,'2026-02-18 19:49:13','2026-02-18 19:49:13',0);

/*Table structure for table `inventory_alert` */

DROP TABLE IF EXISTS `inventory_alert`;

CREATE TABLE `inventory_alert` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `clinic_id` bigint NOT NULL COMMENT '门诊ID',
  `vaccine_id` bigint NOT NULL COMMENT '疫苗ID',
  `vaccine_name` varchar(100) NOT NULL COMMENT '疫苗名称',
  `alert_type` tinyint NOT NULL COMMENT '预警类型 1-低库存 2-即将过期 3-已过期 4-缺货',
  `current_quantity` int DEFAULT NULL COMMENT '当前库存',
  `threshold_quantity` int DEFAULT NULL COMMENT '阈值数量',
  `expiry_date` date DEFAULT NULL COMMENT '过期日期',
  `alert_level` tinyint NOT NULL DEFAULT '1' COMMENT '预警级别 1-提醒 2-警告 3-严重',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '处理状态 0-未处理 1-已处理 2-已忽略',
  `handler_id` bigint DEFAULT NULL COMMENT '处理人ID',
  `handle_time` datetime DEFAULT NULL COMMENT '处理时间',
  `handle_remark` varchar(500) DEFAULT NULL COMMENT '处理备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_clinic_vaccine` (`clinic_id`,`vaccine_id`),
  KEY `idx_alert_type` (`alert_type`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='库存预警记录表';

/*Data for the table `inventory_alert` */

insert  into `inventory_alert`(`id`,`clinic_id`,`vaccine_id`,`vaccine_name`,`alert_type`,`current_quantity`,`threshold_quantity`,`expiry_date`,`alert_level`,`status`,`handler_id`,`handle_time`,`handle_remark`,`create_time`,`update_time`) values (1,1,10,'13价肺炎结合疫苗',1,28,10,NULL,2,0,NULL,NULL,NULL,'2026-01-05 22:06:30','2026-01-05 22:06:30'),(2,2,10,'13价肺炎结合疫苗',1,18,10,NULL,3,0,NULL,NULL,NULL,'2026-01-05 22:06:30','2026-01-05 22:06:30');

/*Table structure for table `inventory_transaction` */

DROP TABLE IF EXISTS `inventory_transaction`;

CREATE TABLE `inventory_transaction` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `inventory_id` bigint NOT NULL COMMENT '库存ID',
  `clinic_id` bigint NOT NULL COMMENT '门诊ID',
  `vaccine_id` bigint NOT NULL COMMENT '疫苗ID',
  `transaction_type` tinyint NOT NULL COMMENT '变动类型 1-入库 2-出库 3-预约占用 4-预约释放 5-盘点调整 6-过期报废',
  `quantity` int NOT NULL COMMENT '变动数量（正数为增加，负数为减少）',
  `before_quantity` int NOT NULL COMMENT '变动前数量',
  `after_quantity` int NOT NULL COMMENT '变动后数量',
  `related_id` bigint DEFAULT NULL COMMENT '关联ID（预约ID、接种记录ID等）',
  `operator_id` bigint DEFAULT NULL COMMENT '操作人ID',
  `operator_name` varchar(50) DEFAULT NULL COMMENT '操作人姓名',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_inventory_id` (`inventory_id`),
  KEY `idx_clinic_vaccine` (`clinic_id`,`vaccine_id`),
  KEY `idx_transaction_type` (`transaction_type`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='库存变动记录表';

/*Data for the table `inventory_transaction` */

insert  into `inventory_transaction`(`id`,`inventory_id`,`clinic_id`,`vaccine_id`,`transaction_type`,`quantity`,`before_quantity`,`after_quantity`,`related_id`,`operator_id`,`operator_name`,`remark`,`create_time`) values (1,12,2,10,3,-1,18,17,66,NULL,NULL,'预约占用库存','2026-02-19 15:16:00');

/*Table structure for table `medical_staff` */

DROP TABLE IF EXISTS `medical_staff`;

CREATE TABLE `medical_staff` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '登录账号',
  `password` varchar(255) NOT NULL COMMENT '登录密码（加密）',
  `staff_name` varchar(50) NOT NULL COMMENT '姓名',
  `phone` varchar(11) NOT NULL COMMENT '手机号',
  `id_card` varchar(18) DEFAULT NULL COMMENT '身份证号',
  `gender` tinyint DEFAULT NULL COMMENT '性别 0-女 1-男',
  `department` varchar(100) DEFAULT NULL COMMENT '科室',
  `title` varchar(50) DEFAULT NULL COMMENT '职称',
  `clinic_id` bigint DEFAULT NULL COMMENT '所属门诊ID',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态 0-禁用 1-启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除 0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_phone` (`phone`),
  KEY `idx_clinic_id` (`clinic_id`)
) ENGINE=InnoDB AUTO_INCREMENT=26 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='医护人员表';

/*Data for the table `medical_staff` */

insert  into `medical_staff`(`id`,`username`,`password`,`staff_name`,`phone`,`id_card`,`gender`,`department`,`title`,`clinic_id`,`status`,`create_time`,`update_time`,`deleted`) values (22,'doctor001','$2a$10$RAAW7bJAXKrwxhJbPnMwyOJXmj2/37uEz9SDaY3ee88cdUhig77xW','张医生','13900000001','440105198001011111',0,'预防接种科','主治医师',1,1,'2025-11-23 14:41:06','2025-11-23 15:46:46',0),(23,'doctor002','$2a$10$RAAW7bJAXKrwxhJbPnMwyOJXmj2/37uEz9SDaY3ee88cdUhig77xW','李护士','13900000002','440106198502022222',0,'预防接种科','护师',1,1,'2025-11-23 14:41:06','2025-11-28 10:34:14',0),(24,'doctor003','$2a$10$LggXrc6N0PD5B39jVuW1.OZiK0BVq3AHpW.hqxNpdGwMb44uJ1bca','王医生','13900000003','440107198203033333',1,'预防接种科','副主任医师',2,1,'2025-11-23 14:41:06','2025-11-28 10:40:37',0),(25,'doctor004','$2a$10$RAAW7bJAXKrwxhJbPnMwyOJXmj2/37uEz9SDaY3ee88cdUhig77xW','贾医生','15530034090','1265156146516',1,'急诊科','主任',1,1,'2025-11-23 19:36:12','2025-11-28 10:40:40',1);

/*Table structure for table `message_notification` */

DROP TABLE IF EXISTS `message_notification`;

CREATE TABLE `message_notification` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint DEFAULT NULL COMMENT '接收用户ID（广播消息为NULL）',
  `user_type` tinyint NOT NULL DEFAULT '1' COMMENT '用户类型 1-家长 2-医护 3-管理员',
  `message_type` tinyint NOT NULL COMMENT '消息类型 1-接种提醒 2-预约成功 3-预约取消 4-系统通知',
  `title` varchar(100) NOT NULL COMMENT '消息标题',
  `content` text NOT NULL COMMENT '消息内容',
  `related_id` bigint DEFAULT NULL COMMENT '关联业务ID',
  `related_type` varchar(50) DEFAULT NULL COMMENT '关联业务类型',
  `send_channel` tinyint NOT NULL DEFAULT '1' COMMENT '发送渠道 1-站内消息 2-短信 3-微信模板消息',
  `send_status` tinyint NOT NULL DEFAULT '0' COMMENT '发送状态 0-未发送 1-已发送 2-发送失败',
  `read_status` tinyint NOT NULL DEFAULT '0' COMMENT '阅读状态 0-未读 1-已读',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `send_time` datetime DEFAULT NULL COMMENT '发送时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除 0-未删除 1-已删除',
  `broadcast` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否广播 0-否 1-是',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_message_type` (`message_type`),
  KEY `idx_read_status` (`read_status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='消息通知表';

/*Data for the table `message_notification` */

insert  into `message_notification`(`id`,`user_id`,`user_type`,`message_type`,`title`,`content`,`related_id`,`related_type`,`send_channel`,`send_status`,`read_status`,`read_time`,`send_time`,`create_time`,`deleted`,`broadcast`) values (1,1,1,1,'接种提醒','您好！您的孩子张小宝有一针乙肝疫苗预约在2024-12-01 08:00-08:30，请准时前往市第一人民医院预防接种门诊接种。',1,'vaccination',1,1,0,NULL,'2024-11-23 10:00:00','2025-11-23 14:41:06',0,0),(2,2,1,1,'接种提醒','您好！您的孩子李小明有一针乙肝疫苗预约在2024-12-01 08:30-09:00，请准时前往市第一人民医院预防接种门诊接种。',2,'vaccination',1,1,0,NULL,'2024-11-23 10:00:00','2025-11-23 14:41:06',0,0),(3,1,1,2,'预约成功','您已成功预约市第一人民医院预防接种门诊，接种儿童：张小宝，疫苗：乙肝疫苗，时间：2024-12-01 08:00-08:30，预约单号：APT202412010001',1,'appointment',1,1,1,'2024-11-23 09:30:00','2024-11-23 09:00:00','2025-11-23 14:41:06',0,0),(4,1,1,4,'系统通知','尊敬的用户，疫苗接种系统将于本周日凌晨2:00-4:00进行系统维护，期间可能无法访问，请您提前做好安排。',NULL,NULL,1,1,0,NULL,'2024-11-22 18:00:00','2025-11-23 14:41:06',0,0),(5,1,2,4,'系统通知','2024-12-01的预约列表已生成，请及时查看并做好接种准备工作。',NULL,NULL,1,1,0,NULL,'2024-11-23 09:00:00','2025-11-23 14:41:06',0,0),(6,40,1,2,'预约成功通知','您已成功为宝贝大张预约乙肝疫苗接种。预约时间：2025-11-28 15:00-16:00，接种地点：区妇幼保健院接种中心。请按时前往接种。',59,'appointment',1,1,1,'2025-11-28 19:57:00','2025-11-28 16:12:52','2025-11-28 16:12:52',0,0),(7,40,1,1,'预约逾期提醒','您的宝贝大张在2025-11-28预约的乙肝疫苗接种已逾期，请尽快重新预约接种，以免影响宝贝的免疫保护。',59,'overdue',1,1,1,'2025-11-28 20:55:32','2025-11-28 16:13:00','2025-11-28 16:13:00',0,0),(8,40,1,1,'预约逾期提醒','您的宝贝大张在2025-11-28预约的狂犬病疫苗接种已逾期，请尽快重新预约接种，以免影响宝贝的免疫保护。',58,'overdue',1,1,0,NULL,'2025-11-28 17:37:00','2025-11-28 17:37:00',0,0),(9,40,1,2,'预约成功通知','您已成功为宝贝大张预约脊髓灰质炎疫苗接种。预约时间：2025-11-30 14:00-15:00，接种地点：市第一人民医院预防接种门诊。请按时前往接种。',60,'appointment',1,1,0,NULL,'2025-11-30 13:51:26','2025-11-30 13:51:26',0,0),(10,40,1,1,'预约逾期提醒','您的宝贝大张在2025-11-30预约的脊髓灰质炎疫苗接种已逾期，请尽快重新预约接种，以免影响宝贝的免疫保护。',60,'overdue',1,1,1,'2025-12-03 22:07:00','2025-11-30 15:06:51','2025-11-30 15:06:51',0,0),(11,40,1,3,'接种逾期提醒','尊敬的家长，您的宝贝大张的卡介苗第1针（共1针）已逾期（应接种日期：2025-11-28），请尽快重新预约接种，以免影响宝贝的免疫保护。',NULL,'overdue',1,1,0,NULL,'2025-11-30 21:20:41','2025-11-30 21:20:41',0,0),(12,40,1,3,'接种逾期提醒','尊敬的家长，您的宝贝大张的狂犬病疫苗第1针（共5针）已逾期（应接种日期：2025-11-28），请尽快重新预约接种，以免影响宝贝的免疫保护。',NULL,'overdue',1,1,0,NULL,'2025-12-04 08:06:43','2025-12-04 08:06:43',0,0),(13,40,1,3,'接种提醒','尊敬的家长，您的宝贝大张的百白破疫苗第2针（共5针）即将到期（应接种日期：2025-12-28），请及时预约接种。',NULL,'vaccination',1,1,0,NULL,'2025-12-04 08:06:45','2025-12-04 08:06:45',0,0),(14,40,1,2,'预约成功通知','您已成功为宝贝小张预约乙肝疫苗接种。预约时间：2025-12-04 08:00-09:00，接种地点：区妇幼保健院接种中心。请按时前往接种。',61,'appointment',1,1,0,NULL,'2025-12-04 08:07:21','2025-12-04 08:07:21',0,0),(15,40,1,2,'预约成功通知','您已成功为宝贝大张预约脊髓灰质炎疫苗接种。预约时间：2025-12-04 09:00-10:00，接种地点：区妇幼保健院接种中心。请按时前往接种。',62,'appointment',1,1,0,NULL,'2025-12-04 09:16:18','2025-12-04 09:16:18',0,0),(16,40,1,1,'预约逾期提醒','您的宝贝大张在2025-12-04预约的脊髓灰质炎疫苗接种已逾期，请尽快重新预约接种，以免影响宝贝的免疫保护。',62,'overdue',1,1,1,'2025-12-04 10:10:41','2025-12-04 10:00:00','2025-12-04 10:00:00',0,0),(17,40,1,2,'预约成功通知','您已成功为宝贝大张预约脊髓灰质炎疫苗接种。预约时间：2025-12-04 10:00-11:00，接种地点：区妇幼保健院接种中心。请按时前往接种。',63,'appointment',1,1,0,NULL,'2025-12-04 10:11:01','2025-12-04 10:11:01',0,0),(18,40,1,2,'预约成功通知','您已成功为宝贝大张预约五联疫苗接种。预约时间：2025-12-11 10:00-11:00，接种地点：区妇幼保健院接种中心。请按时前往接种。',64,'appointment',1,1,0,NULL,'2025-12-11 10:21:20','2025-12-11 10:21:20',0,0),(19,40,1,3,'接种提醒','尊敬的家长，您的宝贝大张的五联疫苗第2针（共4针）即将到期（应接种日期：2026-01-10），请及时预约接种。',NULL,'vaccination',1,1,0,NULL,'2025-12-11 10:23:29','2025-12-11 10:23:29',0,0),(20,40,1,2,'预约成功通知','您已成功为宝贝大张预约脊髓灰质炎疫苗接种。预约时间：2025-12-12 08:00-09:00，接种地点：区妇幼保健院接种中心。请按时前往接种。',65,'appointment',1,1,0,NULL,'2025-12-11 17:15:05','2025-12-11 17:15:05',0,0),(21,40,1,1,'预约逾期提醒','您的宝贝大张在2025-12-12预约的脊髓灰质炎疫苗接种已逾期，请尽快重新预约接种，以免影响宝贝的免疫保护。',65,'overdue',1,1,1,'2026-01-13 22:38:19','2026-01-04 20:04:01','2026-01-04 20:04:01',0,0),(22,35,1,4,'后台测试','测试\n',NULL,'system',1,1,0,NULL,'2026-02-19 14:31:37','2026-02-19 14:31:37',1,0),(23,36,1,4,'后台测试','测试\n',NULL,'system',1,1,0,NULL,'2026-02-19 14:31:37','2026-02-19 14:31:37',1,0),(24,37,1,4,'后台测试','测试\n',NULL,'system',1,1,0,NULL,'2026-02-19 14:31:37','2026-02-19 14:31:37',1,0),(25,38,1,4,'后台测试','测试\n',NULL,'system',1,1,0,NULL,'2026-02-19 14:31:37','2026-02-19 14:31:37',1,0),(26,39,1,4,'后台测试','测试\n',NULL,'system',1,1,0,NULL,'2026-02-19 14:31:37','2026-02-19 14:31:37',1,0),(27,40,1,4,'后台测试','测试\n',NULL,'system',1,1,0,NULL,'2026-02-19 14:31:37','2026-02-19 14:31:37',1,0),(28,NULL,1,4,'后台测试2','测试',NULL,'system',1,1,0,NULL,'2026-02-19 14:45:17','2026-02-19 14:45:17',0,1),(29,40,1,3,'接种逾期提醒','尊敬的家长，您的宝贝大张的卡介苗第1针（共1针）已逾期（应接种日期：2025-11-28），请尽快重新预约接种，以免影响宝贝的免疫保护。',NULL,'system',1,1,1,'2026-02-19 15:15:28','2026-02-19 15:15:20','2026-02-19 15:15:20',0,0),(30,40,1,2,'预约成功通知','您已成功为宝贝大张预约13价肺炎结合疫苗接种。预约时间：2026-02-19 15:00-16:00，接种地点：区妇幼保健院接种中心。请按时前往接种。',66,'appointment',1,1,0,NULL,'2026-02-19 15:16:00','2026-02-19 15:16:00',0,0);

/*Table structure for table `message_read_status` */

DROP TABLE IF EXISTS `message_read_status`;

CREATE TABLE `message_read_status` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `message_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `read_time` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_message_user` (`message_id`,`user_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='广播消息已读状态表';

/*Data for the table `message_read_status` */

/*Table structure for table `parent_user` */

DROP TABLE IF EXISTS `parent_user`;

CREATE TABLE `parent_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `openid` varchar(128) DEFAULT NULL COMMENT '微信小程序openid',
  `phone` varchar(11) NOT NULL COMMENT '手机号（登录账号）',
  `password` varchar(255) NOT NULL COMMENT '登录密码（加密）',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像URL',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `id_card` varchar(18) DEFAULT NULL COMMENT '身份证号',
  `gender` tinyint DEFAULT NULL COMMENT '性别 0-女 1-男',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态 0-禁用 1-启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除 0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_phone` (`phone`),
  KEY `idx_openid` (`openid`)
) ENGINE=InnoDB AUTO_INCREMENT=41 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='家长用户表';

/*Data for the table `parent_user` */

insert  into `parent_user`(`id`,`openid`,`phone`,`password`,`nickname`,`avatar`,`real_name`,`id_card`,`gender`,`status`,`create_time`,`update_time`,`deleted`) values (35,NULL,'13800000001','$2a$10$rqQEKqXExOGPJRKaHZvj7OGsluVhiN3AfQwOUr5yJF8u6fL4gNE5G','张妈妈',NULL,'张丽华','440105198501011234',0,1,'2025-11-23 14:41:06','2025-11-23 19:35:04',0),(36,NULL,'13800000002','$2a$10$rqQEKqXExOGPJRKaHZvj7OGsluVhiN3AfQwOUr5yJF8u6fL4gNE5G','李爸爸',NULL,'李明','440106198702025678',1,1,'2025-11-23 14:41:06','2025-11-23 14:41:06',0),(37,NULL,'13800000003','$2a$10$rqQEKqXExOGPJRKaHZvj7OGsluVhiN3AfQwOUr5yJF8u6fL4gNE5G','王女士',NULL,'王芳','440107199003033456',0,1,'2025-11-23 14:41:06','2025-11-23 14:41:06',0),(38,NULL,'13800000004','$2a$10$rqQEKqXExOGPJRKaHZvj7OGsluVhiN3AfQwOUr5yJF8u6fL4gNE5G','刘妈妈',NULL,'刘娟','440108198804047890',0,1,'2025-11-23 14:41:06','2025-11-23 14:41:06',0),(39,NULL,'13800000005','$2a$10$rqQEKqXExOGPJRKaHZvj7OGsluVhiN3AfQwOUr5yJF8u6fL4gNE5G','陈先生',NULL,'陈强','440109199205051122',1,1,'2025-11-23 14:41:06','2025-11-23 14:41:06',0),(40,NULL,'15530034090','$2a$10$hyqfwQClmxzYRiZZyi.8xOtGDChqI2RzUfAEm6HiKHxOiufqXv2SW','贾子轩',NULL,'','',1,1,'2025-11-26 15:02:02','2026-02-19 20:52:40',0);

/*Table structure for table `plan_template` */

DROP TABLE IF EXISTS `plan_template`;

CREATE TABLE `plan_template` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `template_code` varchar(32) NOT NULL COMMENT '方案编码',
  `template_name` varchar(100) NOT NULL COMMENT '方案名称',
  `target_audience` varchar(200) DEFAULT NULL COMMENT '目标人群',
  `description` text COMMENT '方案描述/核心特点',
  `total_shots_min` int DEFAULT '0' COMMENT '最少针次',
  `total_shots_max` int DEFAULT '0' COMMENT '最多针次',
  `price_min` decimal(10,2) DEFAULT '0.00' COMMENT '最低价格（元）',
  `price_max` decimal(10,2) DEFAULT '0.00' COMMENT '最高价格（元）',
  `recommend_level` tinyint DEFAULT '3' COMMENT '推荐指数 1-5星',
  `sort_order` int DEFAULT '0' COMMENT '排序',
  `icon` varchar(50) DEFAULT NULL COMMENT '图标名称',
  `color` varchar(20) DEFAULT NULL COMMENT '主题色',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态 0-停用 1-启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除 0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_template_code` (`template_code`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='接种方案模板表';

/*Data for the table `plan_template` */

insert  into `plan_template`(`id`,`template_code`,`template_name`,`target_audience`,`description`,`total_shots_min`,`total_shots_max`,`price_min`,`price_max`,`recommend_level`,`sort_order`,`icon`,`color`,`status`,`create_time`,`update_time`,`deleted`) values (1,'FREE_BASIC','基础免费方案','预算有限家庭','仅包含国家免疫规划的一类疫苗（免费），覆盖8种疾病，保护率达80%以上。适合预算有限但希望完成基础免疫的家庭。',18,20,'0.00','0.00',3,1,'balance-o','#52c41a',1,'2026-01-05 20:12:36','2026-01-05 20:12:36',0),(2,'ECONOMIC','经济实惠方案','工薪家庭首选','一类疫苗全覆盖 + 最必需的二类疫苗（13价肺炎、Hib、轮状病毒），性价比最高，保护率达90%以上。',22,25,'3000.00','5000.00',5,2,'gold-coin-o','#faad14',1,'2026-01-05 20:12:36','2026-01-05 20:12:36',0),(3,'MAINSTREAM','主流推荐方案','中产家庭主流选择','采用五联疫苗减少打针次数，覆盖13价肺炎、轮状病毒、手足口等常见疾病，是目前中国家庭最常选择的方案。',16,20,'8000.00','12000.00',5,3,'like-o','#1989fa',1,'2026-01-05 20:12:36','2026-01-05 20:12:36',0),(4,'COMPREHENSIVE','全面保护方案','注重全面防护的家庭','在主流方案基础上增加流感疫苗、水痘加强针、四价流脑等，覆盖更广泛的疾病谱，保护率达95%以上。',20,24,'12000.00','16000.00',4,4,'shield-o','#722ed1',1,'2026-01-05 20:12:36','2026-01-05 20:12:36',0),(5,'PREMIUM','高端进口方案','高收入家庭','全程使用进口疫苗（进口五联、进口13价肺炎、进口五价轮状等），采用最新技术，保护最全面，私立医院首选。',18,22,'18000.00','25000.00',4,5,'gem-o','#eb2f96',1,'2026-01-05 20:12:36','2026-01-05 20:12:36',0),(6,'INTERNATIONAL','国际标准方案','海外归国/国际学校家庭','参照WHO和美国CDC标准，全程进口疫苗，易于转轨海外接种记录，适合计划移民或国际学校就读的家庭。',18,22,'20000.00','28000.00',4,6,'globe-o','#2f54eb',1,'2026-01-05 20:12:36','2026-01-05 20:12:36',0);

/*Table structure for table `plan_template_item` */

DROP TABLE IF EXISTS `plan_template_item`;

CREATE TABLE `plan_template_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `template_id` bigint NOT NULL COMMENT '方案模板ID',
  `category` varchar(50) NOT NULL COMMENT '疫苗类别（如：脊灰、百白破、肺炎等）',
  `strategy` varchar(200) NOT NULL COMMENT '接种策略描述',
  `vaccine_ids` varchar(200) DEFAULT NULL COMMENT '关联的疫苗ID列表，逗号分隔',
  `is_required` tinyint DEFAULT '1' COMMENT '是否必需 0-可选 1-必需',
  `sort_order` int DEFAULT '0' COMMENT '排序',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_template_id` (`template_id`)
) ENGINE=InnoDB AUTO_INCREMENT=66 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='方案模板详情表';

/*Data for the table `plan_template_item` */

insert  into `plan_template_item`(`id`,`template_id`,`category`,`strategy`,`vaccine_ids`,`is_required`,`sort_order`,`create_time`) values (1,1,'乙肝','[免费] 国家免费：0、1、6月龄各1针','1',1,1,'2026-01-05 20:40:45'),(2,1,'卡介苗','[免费] 国家免费：出生时接种','2',1,2,'2026-01-05 20:40:45'),(3,1,'脊灰','[免费] 国家免费：IPV+OPV混合程序（2、3、4、18月龄）','3,4',1,3,'2026-01-05 20:40:45'),(4,1,'百白破','[免费] 国家免费：3、4、5、18月龄各1针，共4针','11',1,4,'2026-01-05 20:40:45'),(5,1,'麻风/麻腮风','[免费] 国家免费：8月龄、18月龄各1针','5',1,5,'2026-01-05 20:40:45'),(6,1,'乙脑','[免费] 国家免费：8月龄、2岁各1针','6',1,6,'2026-01-05 20:40:45'),(7,1,'流脑','[免费] 国家免费：A群流脑（6、9月龄）+ AC群流脑（3岁、6岁）','7,8',1,7,'2026-01-05 20:40:45'),(8,1,'甲肝','[免费] 国家免费：18月龄接种','9',1,8,'2026-01-05 20:40:45'),(9,2,'乙肝','[免费] 0、1、6月龄','1',1,1,'2026-01-05 20:40:45'),(10,2,'卡介苗','[免费] 出生时','2',1,2,'2026-01-05 20:40:45'),(11,2,'脊灰','[免费] IPV+OPV混合','3,4',1,3,'2026-01-05 20:40:45'),(12,2,'百白破','[免费] 3、4、5、18月龄','11',1,4,'2026-01-05 20:40:45'),(13,2,'Hib','[自费] Hib单价疫苗（2、3、4、18月龄）- 预防小儿肺炎脑膜炎','22',1,5,'2026-01-05 20:40:45'),(14,2,'肺炎','[自费] 13价肺炎（2、4、6、12-15月龄）- 最值得打的二类疫苗','20',1,6,'2026-01-05 20:40:45'),(15,2,'轮状病毒','[自费] 国产轮状（2月龄开始，每年1剂）- 预防秋季腹泻','23',1,7,'2026-01-05 20:40:45'),(16,2,'麻风/麻腮风','[免费] 8、18月龄','5',1,8,'2026-01-05 20:40:45'),(17,2,'乙脑','[免费] 8月龄、2岁','6',1,9,'2026-01-05 20:40:45'),(18,2,'流脑','[免费] A群流脑（6、9月龄）+ AC群流脑（3岁、6岁）','7,8',1,10,'2026-01-05 20:40:45'),(19,2,'甲肝','[免费] 18月龄','9',1,11,'2026-01-05 20:40:45'),(20,3,'乙肝','[免费] 0、1、6月龄','1',1,1,'2026-01-05 20:40:45'),(21,3,'卡介苗','[免费] 出生时','2',1,2,'2026-01-05 20:40:45'),(22,3,'五联疫苗','[推荐] 五联疫苗（2、3、4、18月龄）- 一针顶五针，替代百白破+脊灰+Hib','21',1,3,'2026-01-05 20:40:45'),(23,3,'肺炎','[推荐] 13价肺炎（2、4、6、12-15月龄）- 预防肺炎链球菌','20',1,4,'2026-01-05 20:40:45'),(24,3,'轮状病毒','[推荐] 轮状病毒疫苗（2月龄开始）- 预防秋季腹泻','23',1,5,'2026-01-05 20:40:45'),(25,3,'手足口','[推荐] 手足口疫苗（6月龄、7月龄）- 南方省份强烈推荐','27',1,6,'2026-01-05 20:40:45'),(26,3,'麻风/麻腮风','[免费] 8、18月龄','5',1,7,'2026-01-05 20:40:45'),(27,3,'乙脑','[免费] 8月龄、2岁','6',1,8,'2026-01-05 20:40:45'),(28,3,'流脑','[免费] A群流脑（6、9月龄）+ AC群流脑（3岁、6岁）','7,8',1,9,'2026-01-05 20:40:45'),(29,3,'甲肝','[免费] 18月龄','9',1,10,'2026-01-05 20:40:45'),(30,4,'乙肝','[免费] 0、1、6月龄','1',1,1,'2026-01-05 20:40:45'),(31,4,'卡介苗','[免费] 出生时','2',1,2,'2026-01-05 20:40:45'),(32,4,'五联疫苗','[推荐] 五联疫苗（2、3、4、18月龄）','21',1,3,'2026-01-05 20:40:45'),(33,4,'肺炎','[推荐] 13价肺炎（2、4、6、12-15月龄）','20',1,4,'2026-01-05 20:40:45'),(34,4,'轮状病毒','[推荐] 轮状病毒疫苗（2月龄开始）','23',1,5,'2026-01-05 20:40:45'),(35,4,'手足口','[推荐] 手足口疫苗（6月龄、7月龄）','27',1,6,'2026-01-05 20:40:45'),(36,4,'流感','[升级] 四价流感疫苗（6月龄以上，每年接种）- 预防季节性流感','28',1,7,'2026-01-05 20:40:45'),(37,4,'水痘','[升级] 水痘疫苗（12月龄、4-6岁加强）- 推荐接种2剂次','29',1,8,'2026-01-05 20:40:45'),(38,4,'流脑','[升级] 四价流脑疫苗（3、6、9、12月龄）- 保护更全面，替代免费流脑','26',1,9,'2026-01-05 20:40:45'),(39,4,'麻风/麻腮风','[免费] 8、18月龄','5',1,10,'2026-01-05 20:40:45'),(40,4,'乙脑','[免费] 8月龄、2岁','6',1,11,'2026-01-05 20:40:45'),(41,4,'甲肝','[免费] 18月龄','9',1,12,'2026-01-05 20:40:45'),(42,5,'乙肝','[进口] 进口乙肝疫苗（0、1、6月龄）','1',1,1,'2026-01-05 20:40:45'),(43,5,'卡介苗','[免费] 卡介苗（出生时）','2',1,2,'2026-01-05 20:40:45'),(44,5,'五联疫苗','[进口] 进口五联疫苗（2、3、4、18月龄）- 赛诺菲巴斯德','21',1,3,'2026-01-05 20:40:45'),(45,5,'肺炎','[进口] 进口13价肺炎（2、4、6、12-15月龄）- 辉瑞沛儿13','20',1,4,'2026-01-05 20:40:45'),(46,5,'轮状病毒','[进口] 进口五价轮状（2、4、6月龄）- 默沙东RotaTeq，保护效果更好','24',1,5,'2026-01-05 20:40:45'),(47,5,'手足口','[推荐] 手足口疫苗（6月龄、7月龄）','27',1,6,'2026-01-05 20:40:45'),(48,5,'流感','[进口] 进口四价流感疫苗（6月龄以上，每年接种）','28',1,7,'2026-01-05 20:40:45'),(49,5,'水痘','[进口] 进口水痘疫苗（12月龄、4-6岁加强）','29',1,8,'2026-01-05 20:40:45'),(50,5,'流脑','[进口] 进口四价流脑疫苗（3、6、9、12月龄）','26',1,9,'2026-01-05 20:40:45'),(51,5,'麻风/麻腮风','[免费] 麻风疫苗（8、18月龄）','5',1,10,'2026-01-05 20:40:45'),(52,5,'乙脑','[进口] 乙脑灭活疫苗（8月龄、2岁）- 进口灭活疫苗更安全','7',1,11,'2026-01-05 20:40:45'),(53,5,'甲肝','[进口] 甲肝灭活疫苗（18月龄、24月龄）- 进口灭活疫苗','9',1,12,'2026-01-05 20:40:45'),(54,6,'乙肝','[国际] 进口乙肝疫苗（0、1、6月龄）- 符合WHO标准','1',1,1,'2026-01-05 20:40:45'),(55,6,'卡介苗','[国际] 卡介苗（出生时）','2',1,2,'2026-01-05 20:40:45'),(56,6,'五联疫苗','[国际] 进口五联疫苗（2、3、4、18月龄）- 符合WHO推荐','21',1,3,'2026-01-05 20:40:45'),(57,6,'肺炎','[国际] 进口13价肺炎（2、4、6、12-15月龄）- 美国CDC推荐','20',1,4,'2026-01-05 20:40:45'),(58,6,'轮状病毒','[国际] 进口五价轮状（2、4、6月龄）- 美国CDC推荐','24',1,5,'2026-01-05 20:40:45'),(59,6,'手足口','[推荐] 手足口疫苗（6月龄、7月龄）- 中国特色疫苗','27',1,6,'2026-01-05 20:40:45'),(60,6,'流感','[国际] 四价流感疫苗（6月龄以上，每年接种）','28',1,7,'2026-01-05 20:40:45'),(61,6,'水痘','[国际] 进口水痘疫苗（12月龄、4-6岁加强）','29',1,8,'2026-01-05 20:40:45'),(62,6,'流脑','[国际] 四价流脑疫苗（3、6、9、12月龄）','26',1,9,'2026-01-05 20:40:45'),(63,6,'麻风/麻腮风','[国际] 麻风疫苗（8、18月龄）','5',1,10,'2026-01-05 20:40:45'),(64,6,'乙脑','[国际] 乙脑灭活疫苗（8月龄、2岁）','7',1,11,'2026-01-05 20:40:45'),(65,6,'甲肝','[国际] 甲肝灭活疫苗（18月龄、24月龄）','9',1,12,'2026-01-05 20:40:45');

/*Table structure for table `sys_dict` */

DROP TABLE IF EXISTS `sys_dict`;

CREATE TABLE `sys_dict` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `dict_type` varchar(50) NOT NULL COMMENT '字典类型',
  `dict_code` varchar(50) NOT NULL COMMENT '字典编码',
  `dict_name` varchar(100) NOT NULL COMMENT '字典名称',
  `dict_value` varchar(255) DEFAULT NULL COMMENT '字典值',
  `sort_order` int NOT NULL DEFAULT '0' COMMENT '排序',
  `parent_id` bigint DEFAULT '0' COMMENT '父级ID',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态 0-停用 1-启用',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_dict_type` (`dict_type`),
  KEY `idx_dict_code` (`dict_code`)
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='数据字典表';

/*Data for the table `sys_dict` */

insert  into `sys_dict`(`id`,`dict_type`,`dict_code`,`dict_name`,`dict_value`,`sort_order`,`parent_id`,`status`,`remark`,`create_time`,`update_time`) values (1,'gender','female','女','0',1,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54'),(2,'gender','male','男','1',2,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54'),(3,'user_status','disabled','禁用','0',1,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54'),(4,'user_status','enabled','启用','1',2,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54'),(5,'vaccine_type','type1','一类疫苗（免费）','1',1,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54'),(6,'vaccine_type','type2','二类疫苗（自费）','2',2,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54'),(7,'appointment_status','pending','待接种','1',1,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54'),(8,'appointment_status','completed','已完成','2',2,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54'),(9,'appointment_status','cancelled','已取消','3',3,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54'),(10,'appointment_status','rescheduled','已改期','4',4,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54'),(11,'appointment_status','expired','已过期','5',5,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54'),(12,'message_type','vaccination_reminder','接种提醒','1',1,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54'),(13,'message_type','appointment_success','预约成功','2',2,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54'),(14,'message_type','appointment_cancel','预约取消','3',3,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54'),(15,'message_type','system_notice','系统通知','4',4,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54'),(16,'blood_type','A','A型','A',1,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54'),(17,'blood_type','B','B型','B',2,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54'),(18,'blood_type','AB','AB型','AB',3,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54'),(19,'blood_type','O','O型','O',4,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54'),(20,'guardian_relation','father','父亲','father',1,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54'),(21,'guardian_relation','mother','母亲','mother',2,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54'),(22,'guardian_relation','grandfather','爷爷/外公','grandfather',3,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54'),(23,'guardian_relation','grandmother','奶奶/外婆','grandmother',4,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54'),(24,'guardian_relation','other','其他','other',5,0,1,NULL,'2025-10-30 20:26:54','2025-10-30 20:26:54');

/*Table structure for table `vaccination_plan` */

DROP TABLE IF EXISTS `vaccination_plan`;

CREATE TABLE `vaccination_plan` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `plan_no` varchar(32) NOT NULL COMMENT '方案编号',
  `child_id` bigint NOT NULL COMMENT '儿童ID',
  `parent_id` bigint NOT NULL COMMENT '家长ID',
  `plan_name` varchar(100) DEFAULT NULL COMMENT '方案名称',
  `template_code` varchar(50) DEFAULT NULL COMMENT '方案模板编码',
  `base_price` decimal(10,2) NOT NULL DEFAULT '10.00' COMMENT '基础价格（元）',
  `vaccine_price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '疫苗费用（元）',
  `total_price` decimal(10,2) NOT NULL COMMENT '方案总价（元）',
  `total_vaccines` int NOT NULL DEFAULT '0' COMMENT '疫苗总数',
  `completed_vaccines` int NOT NULL DEFAULT '0' COMMENT '已完成疫苗数',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态 0-待支付 1-已支付 2-已取消 3-已完成',
  `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  `complete_time` datetime DEFAULT NULL COMMENT '完成时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除 0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_plan_no` (`plan_no`),
  KEY `idx_child_id` (`child_id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_status` (`status`),
  KEY `idx_vaccination_plan_template_code` (`template_code`),
  KEY `idx_vaccination_plan_child_template_status` (`child_id`,`template_code`,`status`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='接种方案表';

/*Data for the table `vaccination_plan` */

insert  into `vaccination_plan`(`id`,`plan_no`,`child_id`,`parent_id`,`plan_name`,`template_code`,`base_price`,`vaccine_price`,`total_price`,`total_vaccines`,`completed_vaccines`,`status`,`pay_time`,`complete_time`,`remark`,`create_time`,`update_time`,`deleted`) values (1,'PLAN1764479128919',53,40,'极致减针方案',NULL,'0.00','6552.00','6552.00',19,0,1,'2025-11-30 13:05:32',NULL,'根据方案模板【极致减针方案】生成','2025-11-30 13:05:29','2025-11-30 12:42:45',1),(2,'PLAN1764479155838',53,40,'极致减针方案',NULL,'0.00','6552.00','6552.00',19,0,0,NULL,NULL,'根据方案模板【极致减针方案】生成','2025-11-30 13:05:56','2025-11-30 13:05:56',0),(3,'PLAN1764480287404',55,40,'极致减针方案','MINIMAL','0.00','6552.00','6552.00',19,3,1,'2025-11-30 13:24:50',NULL,'根据方案模板【极致减针方案】生成','2025-11-30 13:24:47','2026-02-19 15:17:06',0),(4,'PLAN1764505988372',54,40,'极致减针方案','MINIMAL','0.00','6552.00','6552.00',19,0,1,'2025-11-30 20:33:10',NULL,'根据方案模板【极致减针方案】生成','2025-11-30 20:33:08','2025-12-04 08:39:11',0),(5,'PLAN1764770184313',52,40,'国家免疫规划（全免费）','FREE_NIP','0.00','0.00','0.00',20,2,1,'2025-12-03 21:56:26',NULL,'根据方案模板【国家免疫规划（全免费）】生成','2025-12-03 21:56:24','2025-12-04 08:39:11',0),(6,'PLAN1765420834509',52,40,'联合疫苗优选','MINIMAL','0.00','0.00','0.00',6,0,1,'2025-12-11 10:40:37',NULL,'根据方案模板【联合疫苗优选】生成','2025-12-11 10:40:35','2026-01-05 20:32:03',0);

/*Table structure for table `vaccination_plan_item` */

DROP TABLE IF EXISTS `vaccination_plan_item`;

CREATE TABLE `vaccination_plan_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `plan_id` bigint NOT NULL COMMENT '方案ID',
  `vaccine_id` bigint NOT NULL COMMENT '疫苗ID',
  `vaccine_name` varchar(100) NOT NULL COMMENT '疫苗名称',
  `vaccine_type` tinyint DEFAULT '1' COMMENT '疫苗类型 1-一类(免费) 2-二类(收费)',
  `dose_number` int NOT NULL DEFAULT '1' COMMENT '剂次',
  `suggested_month` int DEFAULT NULL COMMENT '建议接种月龄',
  `suggested_date` date DEFAULT NULL COMMENT '建议接种日期',
  `vaccine_price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '该剂次疫苗价格（元）',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态 0-待接种 1-已接种 2-已跳过',
  `vaccinated_date` date DEFAULT NULL COMMENT '实际接种日期',
  `vaccination_record_id` bigint DEFAULT NULL COMMENT '关联的接种记录ID',
  `sort_order` int NOT NULL DEFAULT '0' COMMENT '排序（按建议接种时间）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_plan_id` (`plan_id`),
  KEY `idx_vaccine_id` (`vaccine_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=109 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='接种方案详情表';

/*Data for the table `vaccination_plan_item` */

insert  into `vaccination_plan_item`(`id`,`plan_id`,`vaccine_id`,`vaccine_name`,`vaccine_type`,`dose_number`,`suggested_month`,`suggested_date`,`vaccine_price`,`status`,`vaccinated_date`,`vaccination_record_id`,`sort_order`,`create_time`,`update_time`) values (20,2,3,'脊髓灰质炎疫苗',1,1,2,'2026-01-26','0.00',0,NULL,NULL,1,'2025-11-30 13:05:56','2025-11-30 13:05:56'),(21,2,3,'脊髓灰质炎疫苗',1,2,3,'2026-02-26','0.00',0,NULL,NULL,2,'2025-11-30 13:05:56','2025-11-30 13:05:56'),(22,2,3,'脊髓灰质炎疫苗',1,3,4,'2026-03-26','0.00',0,NULL,NULL,3,'2025-11-30 13:05:56','2025-11-30 13:05:56'),(23,2,3,'脊髓灰质炎疫苗',1,4,48,'2029-11-26','0.00',0,NULL,NULL,4,'2025-11-30 13:05:56','2025-11-30 13:05:56'),(24,2,11,'五联疫苗',2,1,2,'2026-01-26','720.00',0,NULL,NULL,5,'2025-11-30 13:05:56','2025-12-04 10:18:04'),(25,2,11,'五联疫苗',2,2,3,'2026-02-26','720.00',0,NULL,NULL,6,'2025-11-30 13:05:56','2025-12-04 10:18:04'),(26,2,11,'五联疫苗',2,3,4,'2026-03-26','720.00',0,NULL,NULL,7,'2025-11-30 13:05:56','2025-12-04 10:18:04'),(27,2,11,'五联疫苗',2,4,18,'2027-05-26','720.00',0,NULL,NULL,8,'2025-11-30 13:05:56','2025-12-04 10:18:04'),(28,2,10,'13价肺炎结合疫苗',2,1,2,'2026-01-26','698.00',0,NULL,NULL,9,'2025-11-30 13:05:56','2025-12-04 10:18:04'),(29,2,10,'13价肺炎结合疫苗',2,2,4,'2026-03-26','698.00',0,NULL,NULL,10,'2025-11-30 13:05:56','2025-12-04 10:18:04'),(30,2,10,'13价肺炎结合疫苗',2,3,6,'2026-05-26','698.00',0,NULL,NULL,11,'2025-11-30 13:05:56','2025-12-04 10:18:04'),(31,2,10,'13价肺炎结合疫苗',2,4,12,'2026-11-26','698.00',0,NULL,NULL,12,'2025-11-30 13:05:56','2025-12-04 10:18:04'),(32,2,13,'轮状病毒疫苗（国产单价）',2,1,2,'2026-01-26','148.00',0,NULL,NULL,13,'2025-11-30 13:05:56','2025-12-04 10:18:04'),(33,2,13,'轮状病毒疫苗（国产单价）',2,2,14,'2027-01-26','148.00',0,NULL,NULL,14,'2025-11-30 13:05:56','2025-12-04 10:18:04'),(34,2,13,'轮状病毒疫苗（国产单价）',2,3,26,'2028-01-26','148.00',0,NULL,NULL,15,'2025-11-30 13:05:56','2025-12-04 10:18:04'),(35,2,5,'A群流脑疫苗',1,1,6,'2026-05-26','0.00',0,NULL,NULL,16,'2025-11-30 13:05:56','2025-12-04 10:18:04'),(36,2,5,'A群流脑疫苗',1,2,9,'2026-08-26','0.00',0,NULL,NULL,17,'2025-11-30 13:05:56','2025-12-04 10:18:04'),(37,2,17,'手足口病疫苗',2,1,6,'2026-05-26','218.00',0,NULL,NULL,18,'2025-11-30 13:05:56','2025-12-04 10:18:04'),(38,2,17,'手足口病疫苗',2,2,7,'2026-06-26','218.00',0,NULL,NULL,19,'2025-11-30 13:05:56','2025-12-04 10:18:04'),(39,3,3,'脊髓灰质炎疫苗',1,1,2,'2025-01-28','0.00',1,'2025-12-04',106,1,'2025-11-30 13:24:47','2025-12-04 10:11:19'),(40,3,3,'脊髓灰质炎疫苗',1,2,3,'2025-02-28','0.00',0,NULL,NULL,2,'2025-11-30 13:24:47','2025-11-30 13:24:47'),(41,3,3,'脊髓灰质炎疫苗',1,3,4,'2025-03-28','0.00',0,NULL,NULL,3,'2025-11-30 13:24:47','2025-11-30 13:24:47'),(42,3,3,'脊髓灰质炎疫苗',1,4,48,'2028-11-28','0.00',0,NULL,NULL,4,'2025-11-30 13:24:47','2025-11-30 13:24:47'),(43,3,11,'五联疫苗',2,1,2,'2025-01-28','720.00',1,'2025-12-11',107,5,'2025-11-30 13:24:47','2025-12-11 10:21:47'),(44,3,11,'五联疫苗',2,2,3,'2025-02-28','720.00',0,NULL,NULL,6,'2025-11-30 13:24:47','2025-12-04 10:18:04'),(45,3,11,'五联疫苗',2,3,4,'2025-03-28','720.00',0,NULL,NULL,7,'2025-11-30 13:24:47','2025-12-04 10:18:04'),(46,3,11,'五联疫苗',2,4,18,'2026-05-28','720.00',0,NULL,NULL,8,'2025-11-30 13:24:47','2025-12-04 10:18:04'),(47,3,10,'13价肺炎结合疫苗',2,1,2,'2025-01-28','698.00',1,'2026-02-19',108,9,'2025-11-30 13:24:47','2026-02-19 15:17:06'),(48,3,10,'13价肺炎结合疫苗',2,2,4,'2025-03-28','698.00',0,NULL,NULL,10,'2025-11-30 13:24:47','2025-12-04 10:18:04'),(49,3,10,'13价肺炎结合疫苗',2,3,6,'2025-05-28','698.00',0,NULL,NULL,11,'2025-11-30 13:24:47','2025-12-04 10:18:04'),(50,3,10,'13价肺炎结合疫苗',2,4,12,'2025-11-28','698.00',0,NULL,NULL,12,'2025-11-30 13:24:47','2025-12-04 10:18:04'),(51,3,13,'轮状病毒疫苗（国产单价）',2,1,2,'2025-01-28','148.00',0,NULL,NULL,13,'2025-11-30 13:24:47','2025-12-04 10:18:04'),(52,3,13,'轮状病毒疫苗（国产单价）',2,2,14,'2026-01-28','148.00',0,NULL,NULL,14,'2025-11-30 13:24:47','2025-12-04 10:18:04'),(53,3,13,'轮状病毒疫苗（国产单价）',2,3,26,'2027-01-28','148.00',0,NULL,NULL,15,'2025-11-30 13:24:47','2025-12-04 10:18:04'),(54,3,5,'A群流脑疫苗',1,1,6,'2025-05-28','0.00',0,NULL,NULL,16,'2025-11-30 13:24:47','2025-12-04 10:18:04'),(55,3,5,'A群流脑疫苗',1,2,9,'2025-08-28','0.00',0,NULL,NULL,17,'2025-11-30 13:24:47','2025-12-04 10:18:04'),(56,3,17,'手足口病疫苗',2,1,6,'2025-05-28','218.00',0,NULL,NULL,18,'2025-11-30 13:24:47','2025-12-04 10:18:04'),(57,3,17,'手足口病疫苗',2,2,7,'2025-06-28','218.00',0,NULL,NULL,19,'2025-11-30 13:24:47','2025-12-04 10:18:04'),(58,4,3,'脊髓灰质炎疫苗',1,1,2,'2026-01-26','0.00',0,NULL,NULL,1,'2025-11-30 20:33:08','2025-11-30 20:33:08'),(59,4,3,'脊髓灰质炎疫苗',1,2,3,'2026-02-26','0.00',0,NULL,NULL,2,'2025-11-30 20:33:08','2025-11-30 20:33:08'),(60,4,3,'脊髓灰质炎疫苗',1,3,4,'2026-03-26','0.00',0,NULL,NULL,3,'2025-11-30 20:33:08','2025-11-30 20:33:08'),(61,4,3,'脊髓灰质炎疫苗',1,4,48,'2029-11-26','0.00',0,NULL,NULL,4,'2025-11-30 20:33:08','2025-11-30 20:33:08'),(62,4,11,'五联疫苗',2,1,2,'2026-01-26','720.00',0,NULL,NULL,5,'2025-11-30 20:33:08','2025-12-04 10:18:04'),(63,4,11,'五联疫苗',2,2,3,'2026-02-26','720.00',0,NULL,NULL,6,'2025-11-30 20:33:08','2025-12-04 10:18:04'),(64,4,11,'五联疫苗',2,3,4,'2026-03-26','720.00',0,NULL,NULL,7,'2025-11-30 20:33:08','2025-12-04 10:18:04'),(65,4,11,'五联疫苗',2,4,18,'2027-05-26','720.00',0,NULL,NULL,8,'2025-11-30 20:33:08','2025-12-04 10:18:04'),(66,4,10,'13价肺炎结合疫苗',2,1,2,'2026-01-26','698.00',0,NULL,NULL,9,'2025-11-30 20:33:08','2025-12-04 10:18:04'),(67,4,10,'13价肺炎结合疫苗',2,2,4,'2026-03-26','698.00',0,NULL,NULL,10,'2025-11-30 20:33:08','2025-12-04 10:18:04'),(68,4,10,'13价肺炎结合疫苗',2,3,6,'2026-05-26','698.00',0,NULL,NULL,11,'2025-11-30 20:33:08','2025-12-04 10:18:04'),(69,4,10,'13价肺炎结合疫苗',2,4,12,'2026-11-26','698.00',0,NULL,NULL,12,'2025-11-30 20:33:08','2025-12-04 10:18:04'),(70,4,13,'轮状病毒疫苗（国产单价）',2,1,2,'2026-01-26','148.00',0,NULL,NULL,13,'2025-11-30 20:33:08','2025-12-04 10:18:04'),(71,4,13,'轮状病毒疫苗（国产单价）',2,2,14,'2027-01-26','148.00',0,NULL,NULL,14,'2025-11-30 20:33:08','2025-12-04 10:18:04'),(72,4,13,'轮状病毒疫苗（国产单价）',2,3,26,'2028-01-26','148.00',0,NULL,NULL,15,'2025-11-30 20:33:08','2025-12-04 10:18:04'),(73,4,5,'A群流脑疫苗',1,1,6,'2026-05-26','0.00',0,NULL,NULL,16,'2025-11-30 20:33:08','2025-12-04 10:18:04'),(74,4,5,'A群流脑疫苗',1,2,9,'2026-08-26','0.00',0,NULL,NULL,17,'2025-11-30 20:33:08','2025-12-04 10:18:04'),(75,4,17,'手足口病疫苗',2,1,6,'2026-05-26','218.00',0,NULL,NULL,18,'2025-11-30 20:33:08','2025-12-04 10:18:04'),(76,4,17,'手足口病疫苗',2,2,7,'2026-06-26','218.00',0,NULL,NULL,19,'2025-11-30 20:33:08','2025-12-04 10:18:04'),(77,5,2,'乙肝疫苗',1,1,0,'2025-11-26','0.00',1,'2025-12-04',105,1,'2025-12-03 21:56:24','2025-12-04 08:39:11'),(78,5,2,'乙肝疫苗',1,2,1,'2025-12-26','0.00',0,NULL,NULL,2,'2025-12-03 21:56:24','2025-12-03 21:56:24'),(79,5,2,'乙肝疫苗',1,3,6,'2026-05-26','0.00',0,NULL,NULL,3,'2025-12-03 21:56:24','2025-12-03 21:56:24'),(80,5,1,'卡介苗',1,1,0,'2025-11-26','0.00',1,'2025-11-27',102,4,'2025-12-03 21:56:24','2025-12-04 08:39:11'),(81,5,6,'百白破疫苗',1,1,3,'2026-02-26','0.00',0,NULL,NULL,5,'2025-12-03 21:56:24','2025-12-04 10:18:04'),(82,5,6,'百白破疫苗',1,2,4,'2026-03-26','0.00',0,NULL,NULL,6,'2025-12-03 21:56:24','2025-12-04 10:18:04'),(83,5,6,'百白破疫苗',1,3,5,'2026-04-26','0.00',0,NULL,NULL,7,'2025-12-03 21:56:24','2025-12-04 10:18:04'),(84,5,6,'百白破疫苗',1,4,18,'2027-05-26','0.00',0,NULL,NULL,8,'2025-12-03 21:56:24','2025-12-04 10:18:04'),(85,5,6,'百白破疫苗',1,5,6,'2026-05-26','0.00',0,NULL,NULL,9,'2025-12-03 21:56:24','2025-12-04 10:18:04'),(86,5,3,'脊髓灰质炎疫苗',1,1,2,'2026-01-26','0.00',0,NULL,NULL,10,'2025-12-03 21:56:24','2025-12-03 21:56:24'),(87,5,3,'脊髓灰质炎疫苗',1,2,3,'2026-02-26','0.00',0,NULL,NULL,11,'2025-12-03 21:56:24','2025-12-03 21:56:24'),(88,5,3,'脊髓灰质炎疫苗',1,3,4,'2026-03-26','0.00',0,NULL,NULL,12,'2025-12-03 21:56:24','2025-12-03 21:56:24'),(89,5,3,'脊髓灰质炎疫苗',1,4,48,'2029-11-26','0.00',0,NULL,NULL,13,'2025-12-03 21:56:24','2025-12-03 21:56:24'),(90,5,7,'麻风疫苗',1,1,8,'2026-07-26','0.00',0,NULL,NULL,14,'2025-12-03 21:56:24','2025-12-04 10:18:04'),(91,5,7,'麻风疫苗',1,2,24,'2027-11-26','0.00',0,NULL,NULL,15,'2025-12-03 21:56:24','2025-12-04 10:18:04'),(92,5,8,'乙脑减毒活疫苗',1,1,8,'2026-07-26','0.00',0,NULL,NULL,16,'2025-12-03 21:56:24','2025-12-04 10:18:04'),(93,5,8,'乙脑减毒活疫苗',1,2,24,'2027-11-26','0.00',0,NULL,NULL,17,'2025-12-03 21:56:24','2025-12-04 10:18:04'),(94,5,5,'A群流脑疫苗',1,1,6,'2026-05-26','0.00',0,NULL,NULL,18,'2025-12-03 21:56:24','2025-12-04 10:18:04'),(95,5,5,'A群流脑疫苗',1,2,9,'2026-08-26','0.00',0,NULL,NULL,19,'2025-12-03 21:56:24','2025-12-04 10:18:04'),(96,5,9,'甲肝减毒活疫苗',1,1,18,'2027-05-26','0.00',0,NULL,NULL,20,'2025-12-03 21:56:24','2025-12-04 10:18:04'),(97,6,3,'脊髓灰质炎疫苗',1,1,2,'2026-01-26','0.00',0,NULL,NULL,1,'2025-12-11 10:40:35','2025-12-11 10:40:35'),(98,6,3,'脊髓灰质炎疫苗',1,2,3,'2026-02-26','0.00',0,NULL,NULL,2,'2025-12-11 10:40:35','2025-12-11 10:40:35'),(99,6,3,'脊髓灰质炎疫苗',1,3,4,'2026-03-26','0.00',0,NULL,NULL,3,'2025-12-11 10:40:35','2025-12-11 10:40:35'),(100,6,3,'脊髓灰质炎疫苗',1,4,48,'2029-11-26','0.00',0,NULL,NULL,4,'2025-12-11 10:40:35','2025-12-11 10:40:35'),(107,6,7,'麻风疫苗',1,1,8,'2026-07-26','0.00',0,NULL,NULL,11,'2025-12-11 10:40:35','2025-12-11 10:40:35'),(108,6,7,'麻风疫苗',1,2,24,'2027-11-26','0.00',0,NULL,NULL,12,'2025-12-11 10:40:35','2025-12-11 10:40:35');

/*Table structure for table `vaccination_plan_rule` */

DROP TABLE IF EXISTS `vaccination_plan_rule`;

CREATE TABLE `vaccination_plan_rule` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `vaccine_id` bigint NOT NULL COMMENT '疫苗ID',
  `dose_number` int NOT NULL COMMENT '第几剂',
  `age_type` tinyint NOT NULL DEFAULT '1' COMMENT '年龄类型 1-天 2-月 3-年',
  `age_value` int NOT NULL COMMENT '年龄值',
  `description` varchar(255) DEFAULT NULL COMMENT '规则说明',
  `priority` int NOT NULL DEFAULT '0' COMMENT '优先级（数字越小优先级越高）',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态 0-停用 1-启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除 0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_vaccine_id` (`vaccine_id`),
  KEY `idx_dose_number` (`dose_number`)
) ENGINE=InnoDB AUTO_INCREMENT=46 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='接种计划规则表';

/*Data for the table `vaccination_plan_rule` */

insert  into `vaccination_plan_rule`(`id`,`vaccine_id`,`dose_number`,`age_type`,`age_value`,`description`,`priority`,`status`,`create_time`,`update_time`,`deleted`) values (1,1,1,1,0,'出生时接种（出生后尽早）',1,1,'2025-11-28 16:28:51','2025-11-28 16:28:51',0),(2,2,1,1,0,'出生时接种第一剂（出生后24小时内）',2,1,'2025-11-28 16:28:51','2025-11-28 16:28:51',0),(3,2,2,2,1,'1月龄接种第二剂',3,1,'2025-11-28 16:28:51','2025-11-28 16:28:51',0),(4,2,3,2,6,'6月龄接种第三剂',4,1,'2025-11-28 16:28:51','2025-11-28 16:28:51',0),(5,3,1,2,2,'2月龄接种第一剂',5,1,'2025-11-28 16:28:51','2025-11-28 16:28:51',0),(6,3,2,2,3,'3月龄接种第二剂',6,1,'2025-11-28 16:28:51','2025-11-28 16:28:51',0),(7,3,3,2,4,'4月龄接种第三剂',7,1,'2025-11-28 16:28:51','2025-11-28 16:28:51',0),(8,3,4,3,4,'4周岁接种第四剂（加强）',8,1,'2025-11-28 16:28:51','2025-11-28 16:28:51',0),(9,6,1,2,3,'3月龄接种第一剂',9,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(10,6,2,2,4,'4月龄接种第二剂',10,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(11,6,3,2,5,'5月龄接种第三剂',11,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(12,6,4,2,18,'18月龄接种第四剂（加强）',12,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(13,4,1,2,8,'8月龄接种第一剂',13,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(14,4,2,2,18,'18月龄接种第二剂',14,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(15,5,1,2,6,'6月龄接种第一剂',15,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(16,5,2,2,9,'9月龄接种第二剂',16,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(17,7,1,2,8,'8月龄接种（先于麻腮风）',17,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(18,8,1,2,8,'8月龄接种第一剂',18,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(19,8,2,2,24,'2岁接种第二剂',19,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(20,9,1,2,18,'18月龄接种',20,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(21,10,1,2,2,'2月龄接种第一剂',100,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(22,10,2,2,4,'4月龄接种第二剂',101,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(23,10,3,2,6,'6月龄接种第三剂',102,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(24,10,4,2,12,'12-15月龄接种加强剂',103,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(25,11,1,2,2,'2月龄接种第一剂',104,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(26,11,2,2,3,'3月龄接种第二剂',105,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(27,11,3,2,4,'4月龄接种第三剂',106,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(28,11,4,2,18,'18月龄接种加强剂',107,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(29,12,1,2,2,'2月龄接种第一剂',108,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(30,12,2,2,4,'4月龄接种第二剂',109,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(31,12,3,2,6,'6月龄接种第三剂',110,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(32,12,4,2,18,'18月龄接种加强剂',111,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(33,13,1,2,2,'2月龄口服第一剂',112,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(34,13,2,2,14,'第二年口服第二剂',113,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(35,13,3,2,26,'第三年口服第三剂',114,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(36,14,1,2,2,'2月龄口服第一剂',115,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(37,14,2,2,3,'3月龄口服第二剂',116,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(38,14,3,2,4,'4月龄口服第三剂',117,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(39,16,1,2,36,'3岁接种第一剂',118,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(40,16,2,2,72,'6岁接种第二剂',119,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(41,17,1,2,6,'6月龄接种第一剂',120,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(42,17,2,2,7,'7月龄接种第二剂（间隔1月）',121,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(43,18,1,2,6,'6月龄以上每年接种',122,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(44,19,1,2,12,'12月龄接种第一剂',123,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0),(45,19,2,2,48,'4岁接种第二剂',124,1,'2025-11-28 16:28:51','2025-12-04 10:18:04',0);

/*Table structure for table `vaccination_record` */

DROP TABLE IF EXISTS `vaccination_record`;

CREATE TABLE `vaccination_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `child_id` bigint NOT NULL COMMENT '儿童ID',
  `vaccine_id` bigint NOT NULL COMMENT '疫苗ID',
  `dose_number` int NOT NULL COMMENT '接种剂次',
  `batch_number` varchar(50) DEFAULT NULL COMMENT '疫苗批号',
  `vaccination_date` date NOT NULL COMMENT '接种日期',
  `vaccination_time` time DEFAULT NULL COMMENT '接种时间',
  `clinic_id` bigint DEFAULT NULL COMMENT '接种门诊ID',
  `clinic_name` varchar(100) DEFAULT NULL COMMENT '接种门诊名称',
  `staff_id` bigint DEFAULT NULL COMMENT '接种医护ID',
  `staff_name` varchar(50) DEFAULT NULL COMMENT '接种医护姓名',
  `injection_site` varchar(50) DEFAULT NULL COMMENT '接种部位',
  `reaction` text COMMENT '不良反应',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `next_dose_date` date DEFAULT NULL COMMENT '下一针提醒日期',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态 1-正常 2-补种 3-加强',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除 0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_child_id` (`child_id`),
  KEY `idx_vaccine_id` (`vaccine_id`),
  KEY `idx_vaccination_date` (`vaccination_date`),
  KEY `idx_staff_id` (`staff_id`),
  KEY `idx_next_dose_date` (`next_dose_date`)
) ENGINE=InnoDB AUTO_INCREMENT=109 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='接种记录表';

/*Data for the table `vaccination_record` */

insert  into `vaccination_record`(`id`,`child_id`,`vaccine_id`,`dose_number`,`batch_number`,`vaccination_date`,`vaccination_time`,`clinic_id`,`clinic_name`,`staff_id`,`staff_name`,`injection_site`,`reaction`,`remark`,`next_dose_date`,`status`,`create_time`,`update_time`,`deleted`) values (93,1,1,1,'BCG20240115001','2024-01-16','09:00:00',1,'市第一人民医院预防接种门诊',1,'张医生','左上臂三角肌',NULL,NULL,NULL,1,'2025-11-23 14:41:06','2025-11-23 14:41:06',0),(94,1,2,1,'HEPB20240115001','2024-01-16','09:10:00',1,'市第一人民医院预防接种门诊',1,'张医生','右大腿前外侧',NULL,NULL,'2024-02-15',1,'2025-11-23 14:41:06','2025-12-04 08:33:36',0),(95,1,2,2,'HEPB20240215001','2024-02-16','08:15:00',1,'市第一人民医院预防接种门诊',2,'李护士','右大腿前外侧',NULL,NULL,'2024-03-17',1,'2025-11-23 14:41:06','2025-12-04 08:33:36',0),(96,3,1,1,'BCG20240510001','2024-05-11','08:30:00',1,'市第一人民医院预防接种门诊',2,'李护士','左上臂三角肌',NULL,NULL,NULL,1,'2025-11-23 14:41:06','2025-11-23 14:41:06',0),(97,3,2,1,'HEPB20240510001','2024-05-11','08:40:00',1,'市第一人民医院预防接种门诊',2,'李护士','右大腿前外侧',NULL,NULL,'2024-06-10',1,'2025-11-23 14:41:06','2025-12-04 08:33:36',0),(98,5,1,1,'BCG20230214001','2023-02-15','09:00:00',2,'区妇幼保健院接种中心',3,'王医生','左上臂三角肌',NULL,NULL,NULL,1,'2025-11-23 14:41:06','2025-11-23 14:41:06',0),(99,5,2,1,'HEPB20230214001','2023-02-15','09:10:00',2,'区妇幼保健院接种中心',3,'王医生','右大腿前外侧',NULL,NULL,NULL,1,'2025-11-23 14:41:06','2025-12-04 09:11:06',0),(100,5,2,2,'HEPB20230315001','2023-03-15','14:00:00',2,'区妇幼保健院接种中心',3,'王医生','右大腿前外侧',NULL,NULL,NULL,1,'2025-11-23 14:41:06','2025-12-04 10:11:27',0),(101,46,2,1,'HEPB20240215001','2024-12-01','08:07:24',1,'市第一人民医院预防接种门诊',22,'张医生','左上臂三角肌','','','2024-12-31',1,'2025-11-24 20:07:03','2025-12-04 08:33:36',0),(102,52,1,1,' APT1993833553122373632','2025-11-27','08:19:08',1,'市第一人民医院预防接种门诊',22,'张医生','左上臂三角肌','','',NULL,1,'2025-11-27 08:21:51','2025-11-27 08:21:51',0),(103,55,1,1,'APT1994293653905661952','2025-11-28','14:35:29',2,'区妇幼保健院接种中心',24,'王医生','左上臂三角肌','','',NULL,1,'2025-11-28 14:35:46','2025-11-28 14:35:46',0),(104,55,6,1,'APT1994244111776727040','2025-11-28','14:54:35',2,'区妇幼保健院接种中心',24,'王医生','左上臂三角区','','','2025-12-28',1,'2025-11-28 14:54:46','2025-12-04 10:18:04',0),(105,52,2,1,'HEPB20240510001','2025-12-04','08:08:38',2,'区妇幼保健院接种中心',24,'王医生','左上臂三角区','','','2026-01-03',1,'2025-12-04 08:09:00','2025-12-04 08:33:36',0),(106,55,3,1,'OPV202401001','2025-12-04','10:11:10',2,'区妇幼保健院接种中心',24,'王医生','左上臂三角区','','','2026-01-03',1,'2025-12-04 10:11:19','2025-12-04 10:11:19',0),(107,55,11,1,'Pentaxim202401001','2025-12-11','10:21:30',2,'区妇幼保健院接种中心',24,'王医生','左上臂三角区','','','2026-01-10',1,'2025-12-11 10:21:47','2025-12-11 10:21:47',0),(108,55,10,1,'PCV13202401001','2026-02-19','15:16:35',2,'区妇幼保健院接种中心',24,'王医生','左上臂三角区','','','2026-04-20',1,'2026-02-19 15:17:06','2026-02-19 15:17:06',0);

/*Table structure for table `vaccine_info` */

DROP TABLE IF EXISTS `vaccine_info`;

CREATE TABLE `vaccine_info` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `vaccine_code` varchar(50) NOT NULL COMMENT '疫苗编码',
  `vaccine_name` varchar(100) NOT NULL COMMENT '疫苗名称',
  `vaccine_type` tinyint NOT NULL COMMENT '疫苗类型 1-一类疫苗 2-二类疫苗',
  `manufacturer` varchar(200) DEFAULT NULL COMMENT '生产厂家',
  `specification` varchar(50) DEFAULT NULL COMMENT '规格',
  `dose_count` int NOT NULL DEFAULT '1' COMMENT '接种剂次',
  `interval_days` int DEFAULT NULL COMMENT '剂次间隔天数',
  `suitable_age_start` int DEFAULT NULL COMMENT '适用起始月龄',
  `suitable_age_end` int DEFAULT NULL COMMENT '适用结束月龄',
  `price` decimal(10,2) DEFAULT '0.00' COMMENT '疫苗价格（元），一类疫苗为0',
  `recommend_level` tinyint DEFAULT '0' COMMENT '推荐指数 0-不推荐 1-5星推荐',
  `description` text COMMENT '疫苗说明',
  `contraindication` text COMMENT '禁忌症',
  `precautions` text COMMENT '注意事项',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态 0-停用 1-启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除 0-未删除 1-已删除',
  `batch_numbers` json DEFAULT NULL COMMENT '各剂次批次号，格式：{"1":"批次号1","2":"批次号2",...}',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_vaccine_code` (`vaccine_code`),
  KEY `idx_vaccine_type` (`vaccine_type`)
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='疫苗信息表';

/*Data for the table `vaccine_info` */

insert  into `vaccine_info`(`id`,`vaccine_code`,`vaccine_name`,`vaccine_type`,`manufacturer`,`specification`,`dose_count`,`interval_days`,`suitable_age_start`,`suitable_age_end`,`price`,`recommend_level`,`description`,`contraindication`,`precautions`,`status`,`create_time`,`update_time`,`deleted`,`batch_numbers`) values (1,'BCG','卡介苗',1,NULL,NULL,1,NULL,0,1,'0.00',0,'【作用】预防结核病，特别是预防儿童结核性脑膜炎和粟粒性结核病。接种后可使人体产生对结核杆菌的免疫力。\n【适用人群】新生儿出生后24小时内接种，体重≥2500g的健康新生儿。','1. 早产儿、低出生体重儿（<2500g）\n2. 患有严重急性疾病、免疫缺陷病\n3. 患有皮肤病、湿疹等皮肤疾患\n4. 有结核病接触史或结核菌素试验阳性者','【接种后注意事项】\n1. 接种部位会出现红肿硬结，2-3周后化脓形成小溃疡，属正常反应，不需处理\n2. 保持接种部位清洁干燥，避免抓挠\n3. 溃疡一般8-12周自行愈合，愈合后留下圆形瘢痕\n4. 如出现腋下淋巴结肿大、高热等异常情况，及时就医\n5. 接种后3个月内避免接种其他活疫苗',1,'2025-10-30 20:26:54','2026-01-05 21:35:23',0,'{\"1\": \"BCG202401001\"}'),(2,'HepB','乙肝疫苗',1,NULL,NULL,3,30,0,12,'0.00',0,'【作用】预防乙型肝炎病毒感染，保护肝脏健康。乙肝是一种严重的传染病，可导致肝硬化和肝癌。\n【适用人群】所有新生儿和未接种过乙肝疫苗的儿童、成人。\n【接种程序】0-1-6月龄程序，即出生后24小时内、1月龄、6月龄各接种1剂。','1. 对酵母或疫苗任何成分过敏者\n2. 患有急性严重疾病或慢性疾病急性发作期\n3. 有严重过敏史或惊厥史者慎用\n4. 发热、腹泻等急性疾病期暂缓接种','【接种后注意事项】\n1. 接种后留观30分钟，观察有无过敏反应\n2. 接种部位可能出现红肿、疼痛，一般2-3天自行消退\n3. 少数人可能出现低热、乏力等症状，通常1-2天缓解\n4. 接种后24小时内避免接种部位沾水\n5. 多喝水，注意休息，避免剧烈运动\n6. 完成全程接种后建议检测抗体水平',1,'2025-10-30 20:26:54','2026-01-05 21:35:23',0,'{\"1\": \"HepB202401001\", \"2\": \"HepB202401002\", \"3\": \"HepB202401003\"}'),(3,'OPV','脊髓灰质炎疫苗',1,NULL,NULL,4,30,2,48,'0.00',0,'【作用】预防脊髓灰质炎（小儿麻痹症），这是一种可导致肢体瘫痪的严重传染病。\n【适用人群】2月龄以上婴幼儿。\n【接种程序】2、3、4月龄各接种1剂灭活疫苗（IPV），4岁加强1剂口服减毒活疫苗（OPV）。','1. 免疫缺陷、免疫功能低下者禁用口服减毒活疫苗\n2. 正在接受免疫抑制剂治疗者\n3. 患有急性疾病、发热者暂缓接种\n4. 对疫苗成分过敏者\n5. 严重腹泻者暂缓口服疫苗','【接种后注意事项】\n1. 口服疫苗后30分钟内不要进食、饮水\n2. 接种后可能出现轻微发热、腹泻，一般1-2天自行缓解\n3. 注射部位可能出现红肿、硬结\n4. 保持良好的个人卫生习惯\n5. 口服疫苗后粪便中可能排出疫苗病毒，注意洗手\n6. 如出现持续高热、严重过敏反应，立即就医',1,'2025-10-30 20:26:54','2026-01-05 21:35:23',0,'{\"1\": \"OPV202401001\", \"2\": \"OPV202401002\", \"3\": \"OPV202401003\", \"4\": \"OPV202401004\"}'),(4,'MMR','麻腮风疫苗',1,NULL,NULL,2,300,8,24,'0.00',0,'【作用】预防麻疹、腮腺炎、风疹三种疾病。麻疹可引起肺炎、脑炎；腮腺炎可导致睾丸炎、卵巢炎；风疹对孕妇危害大。\n【适用人群】8月龄以上儿童。\n【接种程序】8月龄和18月龄各接种1剂。','1. 对鸡蛋、新霉素过敏者\n2. 免疫缺陷、免疫功能低下者\n3. 正在接受免疫抑制治疗者\n4. 孕妇禁用\n5. 患有急性疾病、发热者暂缓接种\n6. 近期接受过免疫球蛋白或血液制品者','【接种后注意事项】\n1. 接种后留观30分钟\n2. 接种后5-12天可能出现一过性发热、皮疹，属正常反应\n3. 少数儿童可能出现腮腺肿大、关节痛\n4. 接种后24小时内避免洗澡\n5. 多喝水，注意休息\n6. 接种后3个月内避免怀孕（育龄女性）\n7. 如出现高热不退、严重皮疹、呼吸困难等，立即就医',1,'2025-10-30 20:26:54','2026-01-05 21:35:23',0,'{\"1\": \"MMR202401001\", \"2\": \"MMR202401002\"}'),(5,'MenA','A群流脑疫苗',1,NULL,NULL,2,90,6,24,'0.00',0,'【作用】预防A群脑膜炎球菌引起的流行性脑脊髓膜炎（流脑），这是一种严重的中枢神经系统感染性疾病。\n【适用人群】6月龄以上儿童。\n【接种程序】6月龄和9月龄各接种1剂。','1. 对疫苗成分过敏者\n2. 患有癫痫、惊厥等神经系统疾病者\n3. 患有急性疾病、发热者暂缓接种\n4. 严重慢性疾病、过敏体质者慎用','【接种后注意事项】\n1. 接种后留观30分钟\n2. 接种部位可能出现红肿、疼痛、硬结\n3. 少数人可能出现发热、头痛、乏力等症状\n4. 一般反应1-2天自行消退\n5. 接种后24小时内避免剧烈运动\n6. 多喝水，注意休息\n7. 如出现高热、抽搐、严重过敏反应，立即就医',1,'2025-10-30 20:26:54','2026-01-05 21:35:23',0,'{\"1\": \"MenA202401001\", \"2\": \"MenA202401002\"}'),(6,'DTaP','百白破疫苗',1,'武汉生物制品研究所','0.5ml',5,30,2,72,'0.00',5,'【作用】预防百日咳、白喉、破伤风三种疾病。百日咳可引起严重咳嗽和肺炎；白喉可导致呼吸道梗阻；破伤风致死率高。\n【适用人群】2月龄以上婴幼儿。\n【接种程序】2、3、4月龄基础免疫3针，18月龄加强1针，6岁再加强1针。','1. 患有癫痫、未控制的神经系统疾病者\n2. 既往接种后出现严重过敏反应者\n3. 患有急性疾病、发热者暂缓接种\n4. 有惊厥史或脑病史者慎用\n5. 对疫苗成分过敏者','【接种后注意事项】\n1. 接种后留观30分钟\n2. 接种部位可能出现红肿、硬结、疼痛，可持续数天\n3. 可能出现发热、烦躁、嗜睡、食欲不振等症状\n4. 发热一般不超过38.5℃，1-2天自行缓解\n5. 局部红肿可用干净毛巾冷敷\n6. 多喝水，注意休息，避免剧烈运动\n7. 如出现持续高热、抽搐、严重过敏反应，立即就医\n8. 极少数可能出现过敏性休克，需紧急处理',1,'2025-11-28 08:04:23','2026-01-05 21:35:23',0,'{\"1\": \"DTaP202401001\", \"2\": \"DTaP202401002\", \"3\": \"DTaP202401003\", \"4\": \"DTaP202401004\", \"5\": \"DTaP202401005\"}'),(7,'MR','麻风疫苗',1,'上海生物制品研究所','0.5ml',2,180,18,72,'0.00',5,'预防麻疹和风疹','对鸡蛋过敏者禁用','接种后可能出现低热',1,'2025-11-28 08:04:23','2025-12-04 10:18:04',0,'{\"1\": \"MR202401001\", \"2\": \"MR202401002\"}'),(8,'JE-Live','乙脑减毒活疫苗',1,'成都生物制品研究所','0.5ml',2,60,6,18,'0.00',4,'预防流行性乙型脑炎','急性疾病期禁用','接种后注意观察',1,'2025-11-28 08:04:23','2025-12-04 10:18:04',0,'{\"1\": \"JELive202401001\", \"2\": \"JELive202401002\"}'),(9,'HepA-Live','甲肝减毒活疫苗',1,'北京科兴','0.5ml',1,0,18,72,'0.00',4,'预防甲型肝炎','免疫缺陷者禁用','接种后注意休息',1,'2025-11-28 08:04:24','2025-12-04 10:18:04',0,'{\"1\": \"HepALive202401001\"}'),(10,'PCV13','13价肺炎结合疫苗',2,'辉瑞（沛儿13）','0.5ml',4,60,2,15,'698.00',5,'【作用】预防由13种血清型肺炎链球菌引起的侵袭性疾病，包括肺炎、脑膜炎、菌血症、中耳炎等。肺炎链球菌是儿童肺炎、脑膜炎的主要病原体。\n【适用人群】2月龄-15月龄婴幼儿，是最值得接种的二类疫苗之一。\n【接种程序】2、4、6月龄基础免疫3针，12-15月龄加强1针。最晚6月龄前开始接种效果最佳。','1. 对疫苗成分或白喉类毒素过敏者\n2. 患有急性疾病、发热者暂缓接种\n3. 有严重过敏史者慎用\n4. 血小板减少症或凝血功能障碍者慎用','【接种后注意事项】\n1. 接种后留观30分钟，观察有无过敏反应\n2. 接种部位可能出现红肿、疼痛、硬结，一般2-3天消退\n3. 可能出现发热、烦躁、嗜睡、食欲下降等症状\n4. 发热一般不超过38.5℃，24-48小时内缓解\n5. 接种后24小时内避免接种部位沾水\n6. 多喝水，注意休息，避免剧烈运动\n7. 如出现持续高热（>38.5℃）、严重过敏反应、呼吸困难等，立即就医\n8. 按时完成全程接种，保证最佳保护效果',1,'2025-11-28 08:04:24','2026-01-05 21:35:23',0,'{\"1\": \"PCV13202401001\", \"2\": \"PCV13202401002\", \"3\": \"PCV13202401003\", \"4\": \"PCV13202401004\"}'),(11,'Pentaxim','五联疫苗',2,'赛诺菲（潘太欣）','0.5ml',4,30,2,18,'720.00',5,'【作用】一针预防五种疾病：百日咳、白喉、破伤风、脊髓灰质炎、b型流感嗜血杆菌感染。减少接种次数，降低不良反应发生率。\n【适用人群】2月龄-18月龄婴幼儿。\n【接种程序】2、3、4月龄基础免疫3针，18月龄加强1针。可替代百白破、脊灰、Hib疫苗，从12针减少到4针。','1. 对疫苗成分过敏者\n2. 患有未控制的癫痫或进行性神经系统疾病者\n3. 既往接种后出现严重过敏反应者\n4. 患有急性疾病、发热者暂缓接种\n5. 有惊厥史或脑病史者慎用','【接种后注意事项】\n1. 接种后留观30分钟\n2. 接种部位可能出现红肿、硬结、疼痛\n3. 可能出现发热、烦躁、嗜睡、食欲不振\n4. 发热一般不超过38.5℃，1-2天自行缓解\n5. 局部红肿可用干净毛巾冷敷\n6. 多喝水，注意休息\n7. 接种后24小时内避免洗澡\n8. 如出现持续高热、抽搐、严重过敏反应，立即就医\n9. 按时完成全程接种，确保免疫效果',1,'2025-11-28 08:04:24','2026-01-05 21:35:23',0,'{\"1\": \"Pentaxim202401001\", \"2\": \"Pentaxim202401002\", \"3\": \"Pentaxim202401003\", \"4\": \"Pentaxim202401004\"}'),(12,'Hib','b型流感嗜血杆菌疫苗',2,'赛诺菲/欣海瑞','0.5ml',4,60,2,18,'180.00',4,'【作用】预防b型流感嗜血杆菌（Hib）引起的侵袭性疾病，包括脑膜炎、肺炎、会厌炎、败血症等。Hib是5岁以下儿童严重细菌感染的主要病原体。\n【适用人群】2月龄-5岁儿童，如果没打五联疫苗则必须接种。\n【接种程序】2、4、6月龄基础免疫3针，18月龄加强1针。','1. 对疫苗成分或破伤风类毒素过敏者\n2. 患有急性疾病、发热者暂缓接种\n3. 有严重过敏史者慎用','【接种后注意事项】\n1. 接种后留观30分钟\n2. 接种部位可能出现红肿、疼痛、硬结\n3. 少数人可能出现发热、烦躁、嗜睡\n4. 一般反应1-2天自行消退\n5. 多喝水，注意休息\n6. 接种后24小时内避免剧烈运动\n7. 如出现高热、严重过敏反应，立即就医\n8. 如已接种五联疫苗，则不需要单独接种Hib疫苗',1,'2025-11-28 08:04:24','2026-01-05 21:35:23',0,'{\"1\": \"Hib202401001\", \"2\": \"Hib202401002\", \"3\": \"Hib202401003\", \"4\": \"Hib202401004\"}'),(13,'RV1','轮状病毒疫苗（国产单价）',2,'兰州所（兰菌净）','口服3ml',3,365,2,35,'148.00',5,'【作用】预防轮状病毒引起的婴幼儿秋季腹泻。轮状病毒是导致婴幼儿严重腹泻的主要病原体，可引起脱水、电解质紊乱，严重时危及生命。\n【适用人群】2月龄-3岁婴幼儿。\n【接种程序】2月龄开始，每年口服1剂，连服3年。','1. 免疫缺陷、免疫功能低下者\n2. 患有急性胃肠炎、发热、腹泻者暂缓接种\n3. 对疫苗成分过敏者\n4. 有肠套叠病史者\n5. 未纠正的先天性消化道畸形者','【接种后注意事项】\n1. 口服后30分钟内不要进食、饮水\n2. 少数儿童可能出现轻微腹泻、呕吐、发热\n3. 一般反应1-2天自行缓解\n4. 保持良好的饮食卫生习惯\n5. 注意观察大便性状\n6. 如出现持续腹泻、呕吐、高热、血便等，立即就医\n7. 疫苗不能治疗已发生的腹泻\n8. 每年秋季腹泻高发期前接种效果最佳',1,'2025-11-28 08:04:24','2026-01-05 21:35:23',0,'{\"1\": \"RV1202401001\", \"2\": \"RV1202401002\", \"3\": \"RV1202401003\"}'),(14,'RV5','轮状病毒疫苗（进口五价）',2,'默沙东（Rotateq）','口服2ml',3,30,2,8,'398.00',5,'【作用】预防由5种血清型轮状病毒引起的婴幼儿腹泻，保护范围更广，保护效果更好。可预防90%以上的重症轮状病毒腹泻。\n【适用人群】2月龄-8月龄婴儿，必须在8月龄前完成全程接种。\n【接种程序】2、4、6月龄口服3剂，每剂间隔4-10周。','1. 免疫缺陷、免疫功能低下者\n2. 患有急性胃肠炎、发热、腹泻者暂缓接种\n3. 对疫苗成分过敏者\n4. 有肠套叠病史者\n5. 未纠正的先天性消化道畸形者\n6. 超过8月龄不能开始接种','【接种后注意事项】\n1. 口服后1小时内不要进食、饮水\n2. 少数儿童可能出现轻微腹泻、呕吐、烦躁\n3. 一般反应1-2天自行缓解\n4. 接种后1周内注意观察有无肠套叠症状（阵发性哭闹、呕吐、血便）\n5. 保持良好的饮食卫生习惯\n6. 如出现持续腹泻、呕吐、高热、血便、腹部包块等，立即就医\n7. 必须按时完成3剂接种，确保最佳保护效果\n8. 接种后仍需注意手卫生和饮食卫生',1,'2025-11-28 08:04:24','2026-01-05 21:35:23',0,'{\"1\": \"RV5202401001\", \"2\": \"RV5202401002\", \"3\": \"RV5202401003\"}'),(15,'PPV23','23价肺炎多糖疫苗',2,'默沙东','0.5ml',1,0,24,72,'268.00',2,'预防肺炎链球菌（仅适用于2岁以上儿童，作为13价肺炎的补充）','对疫苗成分过敏者禁用','仅适用于2岁以上儿童，13价肺炎后可选',1,'2025-11-28 08:04:24','2026-01-05 20:12:36',0,'{\"1\": \"PPV23202401001\"}'),(16,'MenACYW','四联流脑疫苗',2,'康希诺（蔓儿苗佳）','0.5ml',5,30,3,72,'528.00',4,'预防A+C+Y+W135群流脑，保护更全面','急性疾病期禁用','3、6、9、12月龄各1针，大城市推荐接种',1,'2025-11-28 08:04:24','2026-01-05 20:12:36',0,'{\"1\": \"MenACYW202401001\", \"2\": \"MenACYW202401002\", \"3\": \"MenACYW202401003\", \"4\": \"MenACYW202401004\", \"5\": \"MenACYW202401005\"}'),(17,'EV71','手足口病疫苗',2,'科兴生物','0.5ml',2,30,6,60,'218.00',4,'【作用】预防由肠道病毒71型（EV71）引起的手足口病重症和死亡病例。EV71是导致手足口病重症的主要病原体，可引起脑炎、肺水肿等严重并发症。\n【适用人群】6月龄-5岁儿童，南方省份强烈推荐接种。\n【接种程序】6月龄以上接种2剂，间隔1个月。建议在12月龄前完成接种。','1. 对疫苗成分过敏者\n2. 患有急性疾病、发热者暂缓接种\n3. 有严重过敏史、惊厥史者慎用\n4. 免疫缺陷、免疫功能低下者慎用\n5. 患有未控制的癫痫或神经系统疾病者','【接种后注意事项】\n1. 接种后留观30分钟\n2. 接种部位可能出现红肿、疼痛、硬结\n3. 可能出现发热、烦躁、嗜睡、食欲不振\n4. 发热一般不超过38.5℃，1-2天自行缓解\n5. 多喝水，注意休息\n6. 接种后24小时内避免洗澡\n7. 如出现持续高热、严重过敏反应，立即就医\n8. 疫苗仅预防EV71引起的手足口病，不能预防其他病原体引起的手足口病\n9. 接种后仍需注意手卫生，避免接触患者',1,'2025-11-28 08:04:24','2026-01-05 21:35:23',0,'{\"1\": \"EV71202401001\", \"2\": \"EV71202401002\"}'),(18,'IIV4','四价流感疫苗',2,'华兰生物','0.5ml',1,365,6,72,'158.00',4,'【作用】预防季节性流感，包括甲型H1N1、H3N2和乙型流感病毒。流感可引起高热、肺炎等严重并发症，6月龄以上儿童每年都应接种。\n【适用人群】6月龄以上儿童和成人。\n【接种程序】6月龄-3岁儿童首次接种需接种2剂（间隔4周），之后每年1剂；3岁以上每年1剂。','1. 对鸡蛋或疫苗成分严重过敏者\n2. 患有急性疾病、发热者暂缓接种\n3. 既往接种流感疫苗后出现严重过敏反应者\n4. 有格林-巴利综合征病史者慎用','【接种后注意事项】\n1. 接种后留观30分钟\n2. 接种部位可能出现红肿、疼痛\n3. 可能出现发热、头痛、乏力、肌肉酸痛等症状\n4. 一般反应1-2天自行消退\n5. 多喝水，注意休息\n6. 接种后24小时内避免剧烈运动\n7. 如出现高热、严重过敏反应、呼吸困难等，立即就医\n8. 流感疫苗需每年接种，因为流感病毒会变异\n9. 建议在流感高发季节（10-11月）前接种\n10. 接种后2周产生保护性抗体',1,'2025-11-28 08:04:24','2026-01-05 21:35:23',0,'{\"1\": \"IIV4202401001\"}'),(19,'Varicella','水痘疫苗',2,'百克生物','0.5ml',2,1080,12,72,'238.00',4,'【作用】预防水痘，这是一种高度传染性疾病，可引起全身性疱疹、发热，严重时可并发肺炎、脑炎。接种2剂次可获得95%以上的保护效果。\n【适用人群】12月龄以上儿童和成人。\n【接种程序】12月龄接种第1剂，4-6岁接种第2剂。推荐接种2剂次以获得更好的保护效果。','1. 对疫苗成分或新霉素过敏者\n2. 免疫缺陷、免疫功能低下者\n3. 正在接受免疫抑制治疗者\n4. 孕妇禁用\n5. 患有急性疾病、发热者暂缓接种\n6. 近期接受过免疫球蛋白或血液制品者\n7. 有严重过敏史、惊厥史者慎用','【接种后注意事项】\n1. 接种后留观30分钟\n2. 接种部位可能出现红肿、疼痛\n3. 接种后5-26天可能出现水痘样皮疹（一般少于10个）\n4. 可能出现发热、头痛、乏力等症状\n5. 一般反应1-3天自行消退\n6. 接种后24小时内避免洗澡\n7. 多喝水，注意休息\n8. 接种后3个月内避免怀孕（育龄女性）\n9. 如出现大量皮疹、高热不退、严重过敏反应，立即就医\n10. 接种后仍有5%左右的突破感染可能，但症状较轻',1,'2025-11-28 08:04:24','2026-01-05 21:35:23',0,'{\"1\": \"Varicella202401001\", \"2\": \"Varicella202401002\"}'),(20,'LAIV','鼻喷流感减毒活疫苗',2,'长春百克','鼻喷0.2ml',1,365,24,204,'268.00',3,'预防季节性流感（仅适用于2-17岁儿童，无需打针）','免疫缺陷者禁用','仅适用于2岁以上儿童，每年1剂',1,'2025-11-28 08:04:24','2026-01-05 20:12:36',0,'{\"1\": \"LAIV202401001\"}');

/*Table structure for table `vaccine_knowledge` */

DROP TABLE IF EXISTS `vaccine_knowledge`;

CREATE TABLE `vaccine_knowledge` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '标题',
  `summary` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '摘要',
  `content` text COLLATE utf8mb4_unicode_ci COMMENT '内容（富文本）',
  `cover_image` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '封面图片URL',
  `category` tinyint DEFAULT '1' COMMENT '分类：1-疫苗科普 2-接种须知 3-常见问题 4-不良反应 5-育儿知识',
  `vaccine_id` bigint DEFAULT NULL COMMENT '关联疫苗ID',
  `view_count` int DEFAULT '0' COMMENT '阅读量',
  `sort_order` int DEFAULT '0' COMMENT '排序',
  `status` tinyint DEFAULT '1' COMMENT '状态：0-下架 1-上架',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category`),
  KEY `idx_status` (`status`),
  KEY `idx_vaccine_id` (`vaccine_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='疫苗知识库';

/*Data for the table `vaccine_knowledge` */

insert  into `vaccine_knowledge`(`id`,`title`,`summary`,`content`,`cover_image`,`category`,`vaccine_id`,`view_count`,`sort_order`,`status`,`create_time`,`update_time`,`deleted`) values (1,'什么是疫苗？疫苗的工作原理','疫苗是一种生物制品，通过刺激人体免疫系统产生抗体，从而预防特定的传染病。','<h2>什么是疫苗？</h2>\n<p>疫苗是一种生物制品，含有经过处理的病原体（如细菌或病毒）或其部分成分。当疫苗进入人体后，会刺激免疫系统产生针对该病原体的抗体，而不会引起疾病。</p>\n<h2>疫苗的工作原理</h2>\n<p>1. <strong>识别</strong>：疫苗中的抗原（病原体的特征性成分）被免疫系统识别为\"外来物质\"。</p>\n<p>2. <strong>反应</strong>：免疫系统开始产生针对这些抗原的特异性抗体。</p>\n<p>3. <strong>记忆</strong>：免疫系统会\"记住\"这些病原体，产生免疫记忆细胞。</p>\n<p>4. <strong>保护</strong>：当真正的病原体入侵时，免疫系统能够快速识别并消灭它们。</p>\n<h2>疫苗的类型</h2>\n<p>• <strong>减毒活疫苗</strong>：如麻疹、腮腺炎、风疹疫苗</p>\n<p>• <strong>灭活疫苗</strong>：如流感疫苗、脊髓灰质炎灭活疫苗</p>\n<p>• <strong>亚单位疫苗</strong>：如乙肝疫苗、百日咳疫苗</p>\n<p>• <strong>结合疫苗</strong>：如Hib疫苗、肺炎球菌疫苗</p>',NULL,1,NULL,105,1,1,'2025-11-30 21:19:27','2025-11-30 21:19:27',0),(2,'宝宝接种疫苗前的准备工作','接种疫苗前，家长需要做好充分准备，确保宝宝处于最佳状态接种。','<h2>接种前的准备</h2>\n<h3>1. 了解接种信息</h3>\n<p>• 确认接种的疫苗种类和作用</p>\n<p>• 了解可能的不良反应</p>\n<p>• 准备好预防接种证</p>\n<h3>2. 观察宝宝健康状况</h3>\n<p>• 确保宝宝没有发热（体温≤37.3°C）</p>\n<p>• 没有急性疾病症状</p>\n<p>• 没有严重腹泻</p>\n<p>• 近期没有使用免疫抑制剂</p>\n<h3>3. 接种当天</h3>\n<p>• 给宝宝穿宽松、方便脱穿的衣服</p>\n<p>• 保证宝宝充足睡眠</p>\n<p>• 适当进食，不要空腹</p>\n<p>• 携带预防接种证和相关证件</p>\n<h3>4. 告知医生</h3>\n<p>• 宝宝的过敏史</p>\n<p>• 上次接种后的反应</p>\n<p>• 目前的用药情况</p>\n<p>• 家族病史</p>',NULL,2,NULL,88,2,1,'2025-11-30 21:19:27','2025-11-30 21:19:27',0),(3,'接种后注意事项及护理','疫苗接种后需要注意观察和护理，确保宝宝安全度过接种后的反应期。','<h2>接种后注意事项</h2>\n<h3>1. 留观30分钟</h3>\n<p>接种后必须在接种点留观至少30分钟，观察是否有急性过敏反应。</p>\n<h3>2. 接种部位护理</h3>\n<p>• 24小时内不要弄湿接种部位</p>\n<p>• 不要按压、揉搓接种部位</p>\n<p>• 保持接种部位清洁干燥</p>\n<h3>3. 日常护理</h3>\n<p>• 多喝水，保证充足休息</p>\n<p>• 饮食清淡，避免海鲜、辛辣食物</p>\n<p>• 避免剧烈运动</p>\n<p>• 注意保暖，预防感冒</p>\n<h3>4. 观察反应</h3>\n<p>正常反应（一般1-3天消失）：</p>\n<p>• 接种部位红肿、硬结</p>\n<p>• 轻微发热（<38.5°C）</p>\n<p>• 轻度烦躁、食欲下降</p>\n<h3>5. 需要就医的情况</h3>\n<p>• 高热不退（>39°C）</p>\n<p>• 接种部位严重红肿、化脓</p>\n<p>• 持续哭闹、抽搐</p>\n<p>• 出现皮疹、呼吸困难</p>',NULL,2,NULL,76,3,1,'2025-11-30 21:19:27','2025-11-30 21:19:27',0),(4,'疫苗接种常见问题解答','解答家长们关于疫苗接种最常见的疑问和困惑。','<h2>常见问题解答</h2>\n<h3>Q1: 打疫苗后发烧怎么办？</h3>\n<p>A: 接种后轻度发热（<38.5°C）是正常反应，多喝水、休息即可。如果体温超过38.5°C，可以使用退热药，持续高热需就医。</p>\n<h3>Q2: 疫苗可以推迟接种吗？</h3>\n<p>A: 可以适当推迟，但不建议长期推迟。推迟接种会延长宝宝的疾病易感期，增加感染风险。</p>\n<h3>Q3: 感冒可以打疫苗吗？</h3>\n<p>A: 轻微感冒（无发热）一般可以接种，但建议咨询接种医生。有发热或急性疾病时应暂缓接种。</p>\n<h3>Q4: 自费疫苗有必要打吗？</h3>\n<p>A: 自费疫苗同样重要，可以预防更多疾病。家长可以根据经济情况和疾病流行情况选择接种。</p>\n<h3>Q5: 不同疫苗可以同时接种吗？</h3>\n<p>A: 大多数疫苗可以同时接种不同部位，但需遵医嘱。某些疫苗需要间隔一定时间。</p>\n<h3>Q6: 过敏体质能打疫苗吗？</h3>\n<p>A: 需要根据具体过敏情况判断。对疫苗成分过敏不能接种，其他过敏可咨询医生后决定。</p>',NULL,3,NULL,65,4,1,'2025-11-30 21:19:27','2025-11-30 21:19:27',0),(5,'疫苗接种后的不良反应及处理','了解疫苗接种后可能出现的不良反应以及正确的处理方法。','<h2>疫苗不良反应</h2>\n<h3>一般反应（常见，无需担心）</h3>\n<p><strong>局部反应：</strong></p>\n<p>• 红肿：可冷敷缓解，通常2-3天消退</p>\n<p>• 硬结：热敷促进吸收，可能持续1-2周</p>\n<p>• 疼痛：一般1-2天缓解</p>\n<p><strong>全身反应：</strong></p>\n<p>• 发热：多数低于38.5°C，1-2天恢复</p>\n<p>• 乏力：多休息即可</p>\n<p>• 食欲下降：正常现象，注意补充水分</p>\n<h3>异常反应（少见，需及时处理）</h3>\n<p><strong>需要就医的情况：</strong></p>\n<p>• 过敏反应：皮疹、呼吸困难、面部肿胀</p>\n<p>• 高热惊厥：体温>39°C伴抽搐</p>\n<p>• 无菌性脓肿：接种部位持续红肿、化脓</p>\n<p>• 脑炎/脑病：意识障碍、持续尖叫</p>\n<h3>处理原则</h3>\n<p>1. 一般反应：对症处理，观察等待</p>\n<p>2. 异常反应：立即就医，报告接种点</p>\n<p>3. 保存接种记录，以便医生参考</p>',NULL,4,NULL,54,5,1,'2025-11-30 21:19:27','2025-11-30 21:19:27',0),(6,'0-6岁儿童免疫规划疫苗接种程序','详细介绍我国0-6岁儿童必须接种的国家免疫规划疫苗时间表。','<h2>国家免疫规划疫苗接种程序</h2>\n<h3>出生时</h3>\n<p>• 乙肝疫苗（第1剂）</p>\n<p>• 卡介苗</p>\n<h3>1月龄</h3>\n<p>• 乙肝疫苗（第2剂）</p>\n<h3>2月龄</h3>\n<p>• 脊灰疫苗（第1剂）</p>\n<h3>3月龄</h3>\n<p>• 脊灰疫苗（第2剂）</p>\n<p>• 百白破疫苗（第1剂）</p>\n<h3>4月龄</h3>\n<p>• 脊灰疫苗（第3剂）</p>\n<p>• 百白破疫苗（第2剂）</p>\n<h3>5月龄</h3>\n<p>• 百白破疫苗（第3剂）</p>\n<h3>6月龄</h3>\n<p>• 乙肝疫苗（第3剂）</p>\n<p>• A群流脑疫苗（第1剂）</p>\n<h3>8月龄</h3>\n<p>• 麻风疫苗</p>\n<p>• 乙脑减毒疫苗（第1剂）</p>\n<h3>9月龄</h3>\n<p>• A群流脑疫苗（第2剂）</p>\n<h3>18月龄</h3>\n<p>• 百白破疫苗（第4剂）</p>\n<p>• 麻腮风疫苗</p>\n<h3>2岁</h3>\n<p>• 乙脑减毒疫苗（第2剂）</p>\n<h3>3岁</h3>\n<p>• A+C群流脑疫苗（第1剂）</p>\n<h3>4岁</h3>\n<p>• 脊灰疫苗（第4剂）</p>\n<h3>6岁</h3>\n<p>• 白破疫苗</p>\n<p>• A+C群流脑疫苗（第2剂）</p>',NULL,1,NULL,122,0,1,'2025-11-30 21:19:27','2025-11-30 21:19:27',0);

/*Table structure for table `v_clinic_vaccine_stock` */

DROP TABLE IF EXISTS `v_clinic_vaccine_stock`;

/*!50001 DROP VIEW IF EXISTS `v_clinic_vaccine_stock` */;
/*!50001 DROP TABLE IF EXISTS `v_clinic_vaccine_stock` */;

/*!50001 CREATE TABLE  `v_clinic_vaccine_stock`(
 `clinic_id` bigint ,
 `clinic_name` varchar(100) ,
 `vaccine_id` bigint ,
 `vaccine_name` varchar(100) ,
 `vaccine_type` tinyint ,
 `total_available` decimal(32,0) ,
 `total_reserved` decimal(32,0) ,
 `nearest_expiry_date` date ,
 `stock_status` int ,
 `min_price` decimal(10,2) ,
 `max_price` decimal(10,2) 
)*/;

/*View structure for view v_clinic_vaccine_stock */

/*!50001 DROP TABLE IF EXISTS `v_clinic_vaccine_stock` */;
/*!50001 DROP VIEW IF EXISTS `v_clinic_vaccine_stock` */;

/*!50001 CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`%` SQL SECURITY DEFINER VIEW `v_clinic_vaccine_stock` AS select `cvi`.`clinic_id` AS `clinic_id`,`c`.`clinic_name` AS `clinic_name`,`cvi`.`vaccine_id` AS `vaccine_id`,`cvi`.`vaccine_name` AS `vaccine_name`,`vi`.`vaccine_type` AS `vaccine_type`,sum(`cvi`.`available_quantity`) AS `total_available`,sum(`cvi`.`reserved_quantity`) AS `total_reserved`,min(`cvi`.`expiry_date`) AS `nearest_expiry_date`,(case when (sum(`cvi`.`available_quantity`) = 0) then 0 when (sum(`cvi`.`available_quantity`) <= min(`cvi`.`low_stock_threshold`)) then 1 when (min(`cvi`.`expiry_date`) <= (curdate() + interval 30 day)) then 2 else 3 end) AS `stock_status`,min(`cvi`.`unit_price`) AS `min_price`,max(`cvi`.`unit_price`) AS `max_price` from ((`clinic_vaccine_inventory` `cvi` left join `clinic_info` `c` on((`cvi`.`clinic_id` = `c`.`id`))) left join `vaccine_info` `vi` on((`cvi`.`vaccine_id` = `vi`.`id`))) where ((`cvi`.`deleted` = 0) and (`cvi`.`status` in (1,2))) group by `cvi`.`clinic_id`,`c`.`clinic_name`,`cvi`.`vaccine_id`,`cvi`.`vaccine_name`,`vi`.`vaccine_type` */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
