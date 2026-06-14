-- MySQL dump 10.13  Distrib 5.7.31, for Linux (x86_64)
--
-- Host: localhost    Database: springboot3w7p13w26
-- ------------------------------------------------------
-- Server version	5.7.31

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `springboot3w7p13w26`
--

/*!40000 DROP DATABASE IF EXISTS `springboot3w7p13w26`*/;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `springboot3w7p13w26` /*!40100 DEFAULT CHARACTER SET utf8mb4 */;

USE `springboot3w7p13w26`;

--
-- Table structure for table `department_info` (院系信息)
--

DROP TABLE IF EXISTS `department_info`;
CREATE TABLE `department_info` (
                               `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                               `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                               `department` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '院系名称',
                               `department_code` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '院系代码',
                               `description` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '院系描述',
                               PRIMARY KEY (`id`),
                               UNIQUE KEY `uk_department` (`department`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='院系信息';

--
-- Dumping data for table `department_info`
--

LOCK TABLES `department_info` WRITE;
INSERT INTO `department_info` VALUES
                              (1,'2025-11-26 13:40:40','机械工程学院','ME','机械工程学院'),
                              (2,'2025-11-26 13:40:40','土木工程学院','CE','土木工程学院'),
                              (3,'2025-11-26 13:40:40','新闻与传播学院','JC','新闻与传播学院'),
                              (4,'2025-11-26 13:40:40','电子信息工程学院','EE','电子信息工程学院'),
                              (5,'2025-11-26 13:40:40','工学院','ENG','工学院'),
                              (6,'2025-11-26 13:40:40','文学院','LA','文学院'),
                              (7,'2025-11-26 13:40:40','艺术学院','AR','艺术学院'),
                              (8,'2025-11-26 13:40:40','理学院','SC','理学院');
UNLOCK TABLES;

--
-- Table structure for table `school_class` (班级)
--

DROP TABLE IF EXISTS `school_class`;
CREATE TABLE `school_class` (
                         `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                         `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                         `class_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '班级名称',
                         `department_id` bigint(20) DEFAULT NULL COMMENT '院系ID',
                         `counselor_account` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导员账号',
                         `student_count` int(11) DEFAULT 0 COMMENT '学生人数',
                         `grade_year` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '年级',
                         `class_code` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '班级代码',
                         `status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT 'active' COMMENT '状态',
                         PRIMARY KEY (`id`),
                         UNIQUE KEY `uk_class_name` (`class_name`),
                         KEY `fk_class_yuanxi` (`department_id`),
                         KEY `idx_class_counselor_account` (`counselor_account`),
                         CONSTRAINT `fk_class_yuanxi` FOREIGN KEY (`department_id`) REFERENCES `department_info` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='班级';

--
-- Dumping data for table `school_class`
--

LOCK TABLES `school_class` WRITE;
INSERT INTO `school_class` VALUES
                        (1,'2025-11-26 13:40:40','机械设计制造及其自动化八班',1,21,35,'2023','ME08','active'),
                        (2,'2025-11-26 13:40:40','环境工程二十二班',2,22,32,'2023','CE22','active'),
                        (3,'2025-11-26 13:40:40','金融学十班',3,23,28,'2023','JC10','active'),
                        (4,'2025-11-26 13:40:40','体育教育二十七班',4,24,40,'2023','EE27','active'),
                        (5,'2025-11-26 13:40:40','心理学二十四班',5,25,30,'2023','ENG24','active'),
                        (6,'2025-11-26 13:40:40','护理学七班',6,26,25,'2023','LA07','active'),
                        (7,'2025-11-26 13:40:40','统计学十九班',7,27,33,'2023','AR19','active'),
                        (8,'2025-11-26 13:40:40','软件工程二班',8,28,38,'2023','SC02','active');
UNLOCK TABLES;

--
-- Table structure for table `counselor` (辅导员)
--

DROP TABLE IF EXISTS `counselor`;
CREATE TABLE `counselor` (
                             `counselor_account` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '辅导账号',
                             `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                             `password` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '密码',
                             `counselor_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导姓名',
                             `gender` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '性别',
                             `age` int(11) DEFAULT NULL COMMENT '年龄',
                             `phone` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '电话',
                             `avatar` longtext COLLATE utf8mb4_unicode_ci COMMENT '头像',
                             `department` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '院系',
                             `class_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '班级',
                             `office_location` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '办公地点',
                             `email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '邮箱',
                             PRIMARY KEY (`counselor_account`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='辅导员';

--
-- Dumping data for table `counselor`
--

LOCK TABLES `counselor` WRITE;
INSERT INTO `counselor` (`counselor_account`, `add_time`, `password`, `counselor_name`, `gender`, `age`, `phone`, `avatar`, `department`, `class_name`, `office_location`, `email`) VALUES
('115','2025-11-26 13:40:40','123456','徐梦琪','男',39,'13434567890','upload/fudaoyuan_touxiang1.jpg','机械工程学院',NULL,'10教研楼503室','xumq@university.edu.cn'),
('126','2025-11-26 13:40:40','123456','罗欣怡','女',25,'13489012345','upload/fudaoyuan_touxiang2.jpg','土木工程学院',NULL,'4实训楼205室','luoxy@university.edu.cn'),
('128','2025-11-26 13:40:40','123456','韩雨桐','男',42,'13401234567','upload/fudaoyuan_touxiang3.jpg','新闻与传播学院',NULL,'3实训楼202室','hanyt@university.edu.cn'),
('116','2025-11-26 13:40:40','123456','马子轩','男',48,'13556789012','upload/fudaoyuan_touxiang4.jpg','电子信息工程学院',NULL,'5综合楼301室','mazx@university.edu.cn'),
('125','2025-11-26 13:40:40','123456','何子墨','男',38,'13589012345','upload/fudaoyuan_touxiang5.jpg','工学院',NULL,'行政楼101室','hezm@university.edu.cn'),
('121','2025-11-26 13:40:40','123456','孙雨桐','男',45,'13490123456','upload/fudaoyuan_touxiang6.jpg','文学院',NULL,'13博雅楼208室','sunyt@university.edu.cn'),
('122','2025-11-26 13:40:40','123456','朱梓涵','男',28,'13523456789','upload/fudaoyuan_touxiang7.jpg','艺术学院',NULL,'11服务楼107室','zhuzh@university.edu.cn'),
('118','2025-11-26 13:40:40','123456','周宇恒','男',29,'13534567890','upload/fudaoyuan_touxiang8.jpg','理学院',NULL,'2行政楼103室','zhouyh@university.edu.cn');
UNLOCK TABLES;

--
-- Table structure for table `student` (学生)
--

DROP TABLE IF EXISTS `student`;
CREATE TABLE `student` (
                            `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                            `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                            `student_no` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学号',
                            `password` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '密码',
                            `student_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学生姓名',
                            `gender` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '性别',
                            `department_id` bigint(20) DEFAULT NULL COMMENT '院系ID',
                            `class_id` bigint(20) DEFAULT NULL COMMENT '班级ID',
                            `avatar` longtext COLLATE utf8mb4_unicode_ci COMMENT '头像',
                            `credits` double DEFAULT NULL COMMENT '学分',
                            `mobile` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '手机号',
                            `security_question` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '密保问题',
                            `security_answer` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '密保答案',
                            `email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '邮箱',
                            `enrollment_year` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '入学年份',
                            `status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT 'active' COMMENT '状态',
                            PRIMARY KEY (`id`),
                            UNIQUE KEY `uk_student_no` (`student_no`),
                            KEY `fk_student_yuanxi` (`department_id`),
                            KEY `fk_student_banji` (`class_id`),
                            CONSTRAINT `fk_student_yuanxi` FOREIGN KEY (`department_id`) REFERENCES `department_info` (`id`) ON DELETE SET NULL,
                            CONSTRAINT `fk_student_banji` FOREIGN KEY (`class_id`) REFERENCES `school_class` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生';

--
-- Dumping data for table `student`
--

LOCK TABLES `student` WRITE;
INSERT INTO `student` VALUES
                           (11,'2025-11-26 13:40:40','004','123456','陈曦','男',1,1,'upload/xuesheng_touxiang1.jpg',28,'13823888881','密保问题1','密保答案1','chenxi@student.edu.cn','2023','active'),
                           (12,'2025-11-26 13:40:40','019','123456','谢敏','女',2,2,'upload/xuesheng_touxiang2.jpg',6,'13823888882','密保问题2','密保答案2','xiemin@student.edu.cn','2023','active'),
                           (13,'2025-11-26 13:40:40','007','123456','周凯','男',3,3,'upload/xuesheng_touxiang3.jpg',15,'13823888883','密保问题3','密保答案3','zhoukai@student.edu.cn','2023','active'),
                           (14,'2025-11-26 13:40:40','010','123456','孙悦','男',4,4,'upload/xuesheng_touxiang4.jpg',11,'13823888884','密保问题4','密保答案4','sunyue@student.edu.cn','2023','active'),
                           (15,'2025-11-26 13:40:40','013','123456','胡琳','男',5,5,'upload/xuesheng_touxiang5.jpg',17,'13823888885','密保问题5','密保答案5','hulin@student.edu.cn','2023','active'),
                           (16,'2025-11-26 13:40:40','003','123456','王浩','男',6,6,'upload/xuesheng_touxiang6.jpg',9,'13823888886','密保问题6','密保答案6','wanghao@student.edu.cn','2023','active'),
                           (17,'2025-11-26 13:40:40','020','123456','韩涛','男',7,7,'upload/xuesheng_touxiang7.jpg',2,'13823888887','密保问题7','密保答案7','hantao@student.edu.cn','2023','active'),
                           (18,'2025-11-26 13:40:40','015','123456','何婷','男',8,8,'upload/xuesheng_touxiang8.jpg',23,'13823888888','密保问题8','密保答案8','heting@student.edu.cn','2023','active');
UNLOCK TABLES;

--
-- Update student count in banji table
--

UPDATE `school_class` SET `student_count` = (SELECT COUNT(*) FROM `student` WHERE `class_id` = 1) WHERE `id` = 1;
UPDATE `school_class` SET `student_count` = (SELECT COUNT(*) FROM `student` WHERE `class_id` = 2) WHERE `id` = 2;
UPDATE `school_class` SET `student_count` = (SELECT COUNT(*) FROM `student` WHERE `class_id` = 3) WHERE `id` = 3;
UPDATE `school_class` SET `student_count` = (SELECT COUNT(*) FROM `student` WHERE `class_id` = 4) WHERE `id` = 4;
UPDATE `school_class` SET `student_count` = (SELECT COUNT(*) FROM `student` WHERE `class_id` = 5) WHERE `id` = 5;
UPDATE `school_class` SET `student_count` = (SELECT COUNT(*) FROM `student` WHERE `class_id` = 6) WHERE `id` = 6;
UPDATE `school_class` SET `student_count` = (SELECT COUNT(*) FROM `student` WHERE `class_id` = 7) WHERE `id` = 7;
UPDATE `school_class` SET `student_count` = (SELECT COUNT(*) FROM `student` WHERE `class_id` = 8) WHERE `id` = 8;

--
-- Table structure for table `exam_score` (考试成绩)
--

DROP TABLE IF EXISTS `exam_score`;
CREATE TABLE `exam_score` (
                                 `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                                 `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                 `student_no` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学号',
                                 `student_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学生姓名',
                                 `department` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '院系',
                                 `class_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '班级',
                                 `avatar` longtext COLLATE utf8mb4_unicode_ci COMMENT '头像',
                                 `score` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '成绩',
                                 `subject` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '科目',
                                 `remark` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
                                 `exam_time` datetime DEFAULT NULL COMMENT '考试时间',
                                 `counselor_account` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导账号',
                                 `counselor_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导姓名',
                                 `academic_affairs_id` bigint(20) DEFAULT NULL COMMENT '教务ID',
                                 PRIMARY KEY (`id`),
                                 KEY `idx_exam_student_no` (`student_no`),
                                 KEY `idx_exam_counselor_account` (`counselor_account`),
                                 CONSTRAINT `fk_exam_score_counselor` FOREIGN KEY (`counselor_account`) REFERENCES `counselor` (`counselor_account`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='考试成绩';

--
-- Dumping data for table `exam_score`
--

LOCK TABLES `exam_score` WRITE;
INSERT INTO `exam_score` (`id`, `add_time`, `student_no`, `student_name`, `department`, `class_name`, `avatar`, `score`, `subject`, `remark`, `exam_time`, `counselor_account`, `counselor_name`, `academic_affairs_id`) VALUES
(1,'2025-11-26 13:40:40','004','陈曦','机械工程学院','机械设计制造及其自动化八班',NULL,'85.5','高等数学','','2025-11-26 21:40:40','115','徐梦琪',NULL),
(2,'2025-11-26 13:40:40','019','谢敏','土木工程学院','环境工程二十二班',NULL,'78.2','大学英语','','2025-11-26 21:40:40','126','罗欣怡',NULL),
(3,'2025-11-26 13:40:40','007','周凯','新闻与传播学院','金融学十班',NULL,'92.3','专业基础课','','2025-11-26 21:40:40','128','韩雨桐',NULL),
(4,'2025-11-26 13:40:40','010','孙悦','电子信息工程学院','体育教育二十七班',NULL,'88.7','体育理论','','2025-11-26 21:40:40','116','马子轩',NULL),
(5,'2025-11-26 13:40:40','013','胡琳','工学院','心理学二十四班',NULL,'76.4','心理学概论','','2025-11-26 21:40:40','125','何子墨',NULL),
(6,'2025-11-26 13:40:40','003','王浩','文学院','护理学七班',NULL,'95.1','护理学基础','','2025-11-26 21:40:40','121','孙雨桐',NULL),
(7,'2025-11-26 13:40:40','020','韩涛','艺术学院','统计学十九班',NULL,'82.6','艺术概论','','2025-11-26 21:40:40','122','朱梓涵',NULL),
(8,'2025-11-26 13:40:40','015','何婷','理学院','软件工程二班',NULL,'89.9','软件工程','','2025-11-26 21:40:40','118','周宇恒',NULL);
UNLOCK TABLES;

--
-- Table structure for table `application_info` (申请信息)
--

DROP TABLE IF EXISTS `application_info`;
CREATE TABLE `application_info` (
                                 `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                                 `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                 `business_name` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '申请名称(业务名称)',
                                 `application_category` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '申请类别',
                                 `total_amount` double DEFAULT NULL COMMENT '金额',
                                 `file_type` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '文件类型',
                                 `student_no` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学号',
                                 `student_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学生姓名',
                                 `avatar` longtext COLLATE utf8mb4_unicode_ci COMMENT '头像',
                                 `department` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '院系',
                                 `class_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '班级',
                                 `uploaded_file` longtext COLLATE utf8mb4_unicode_ci COMMENT '上传文件',
                                 `application_time` datetime DEFAULT NULL COMMENT '申请时间',
                                 `audit_status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT '未审批' COMMENT '审核状态',
                                 `audit_reply` longtext COLLATE utf8mb4_unicode_ci COMMENT '审核回复',
                                 `student_email` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学生邮箱',
                                 `counselor_email` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导员邮箱',
                                 PRIMARY KEY (`id`),
                                 KEY `idx_app_student_no` (`student_no`),
                                 KEY `idx_app_audit_status` (`audit_status`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='申请信息';

--
-- Dumping data for table `application_info`
--

LOCK TABLES `application_info` WRITE;
INSERT INTO `application_info` (`id`, `add_time`, `business_name`, `total_amount`, `file_type`, `student_no`, `student_name`, `avatar`, `department`, `class_name`, `uploaded_file`, `application_time`, `audit_status`, `audit_reply`, `student_email`, `counselor_email`) VALUES
(1,'2025-11-26 13:40:40','奖学金申请',6219,'贫困证明','004','陈曦',NULL,'机械工程学院','机械设计制造及其自动化八班','','2025-11-26 21:40:40','初审','材料审核中','chenxi@student.edu.cn',NULL),
(2,'2025-11-26 13:40:40','助学金申请',9136,'贫困证明','019','谢敏',NULL,'土木工程学院','环境工程二十二班','','2025-11-26 21:40:40','初审','材料审核中','xiemin@student.edu.cn',NULL),
(3,'2025-11-26 13:40:40','奖学金申请',9457,'贫困证明','007','周凯',NULL,'新闻与传播学院','金融学十班','','2025-11-26 21:40:40','初审','材料审核中','zhoukai@student.edu.cn',NULL),
(4,'2025-11-26 13:40:40','助学金申请',8963,'贫困证明','010','孙悦',NULL,'电子信息工程学院','体育教育二十七班','','2025-11-26 21:40:40','初审','材料审核中','sunyue@student.edu.cn',NULL),
(5,'2025-11-26 13:40:40','奖学金申请',8537,'贫困证明','013','胡琳',NULL,'工学院','心理学二十四班','','2025-11-26 21:40:40','初审','材料审核中','hulin@student.edu.cn',NULL),
(6,'2025-11-26 13:40:40','助学金申请',5739,'贫困证明','003','王浩',NULL,'文学院','护理学七班','','2025-11-26 21:40:40','初审','材料审核中','wanghao@student.edu.cn',NULL),
(7,'2025-11-26 13:40:40','奖学金申请',7348,'贫困证明','020','韩涛',NULL,'艺术学院','统计学十九班','','2025-11-26 21:40:40','初审','材料审核中','hantao@student.edu.cn',NULL),
(8,'2025-11-26 13:40:40','助学金申请',8124,'贫困证明','015','何婷',NULL,'理学院','软件工程二班','','2025-11-26 21:40:40','初审','材料审核中','heting@student.edu.cn',NULL);
UNLOCK TABLES;

--
-- Table structure for table `review_vote` (评议投票)
--

DROP TABLE IF EXISTS `review_vote`;
CREATE TABLE `review_vote` (
                                 `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                                 `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                 `title` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '标题',
                                 `student_no` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学号',
                                 `student_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学生姓名',
                                 `department` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '院系',
                                 `class_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '班级',
                                 `avatar` longtext COLLATE utf8mb4_unicode_ci COMMENT '头像',
                                 `vote_count` int(11) DEFAULT 0 COMMENT '票数',
                                 `publish_time` datetime DEFAULT NULL COMMENT '发布时间',
                                 `termination_deadline` datetime DEFAULT NULL COMMENT '终止期限',
                                 `counselor_account` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导员账号',
                                 `counselor_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导姓名',
                                 `discuss_count` int(11) DEFAULT 0 COMMENT '评论数',
                                 PRIMARY KEY (`id`),
                                 KEY `idx_vote_student_no` (`student_no`),
                                 KEY `idx_vote_counselor_account` (`counselor_account`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评议投票';

--
-- Dumping data for table `review_vote`
--

LOCK TABLES `review_vote` WRITE;
INSERT INTO `review_vote` (`id`, `add_time`, `title`, `student_no`, `student_name`, `department`, `class_name`, `vote_count`, `publish_time`, `counselor_account`, `counselor_name`) VALUES
(1,'2025-11-26 13:40:40','班级服务标兵投票','004','陈曦','机械工程学院','机械设计制造及其自动化八班',1,'2025-11-26 21:40:40','115','徐梦琪'),
(2,'2025-11-26 13:40:40','互助之星投票评议','019','谢敏','土木工程学院','环境工程二十二班',2,'2025-11-26 21:40:40','126','罗欣怡'),
(3,'2025-11-26 13:40:40','文体积极分子投票','007','周凯','新闻与传播学院','金融学十班',3,'2025-11-26 21:40:40','128','韩雨桐'),
(4,'2025-11-26 13:40:40','创新实践先锋投票','010','孙悦','电子信息工程学院','体育教育二十七班',4,'2025-11-26 21:40:40','116','马子轩'),
(5,'2025-11-26 13:40:40','学风标兵评选投票','013','胡琳','工学院','心理学二十四班',5,'2025-11-26 21:40:40','125','何子墨'),
(6,'2025-11-26 13:40:40','班级骨干评议投票','003','王浩','文学院','护理学七班',6,'2025-11-26 21:40:40','121','孙雨桐'),
(7,'2025-11-26 13:40:40','志愿服务先进投票','020','韩涛','艺术学院','统计学十九班',7,'2025-11-26 21:40:40','122','朱梓涵'),
(8,'2025-11-26 13:40:40','文明守纪标兵评选','015','何婷','理学院','软件工程二班',8,'2025-11-26 21:40:40','118','周宇恒');
UNLOCK TABLES;

--
-- Table structure for table `class_announcement` (班级公告)
--

DROP TABLE IF EXISTS `class_announcement`;
CREATE TABLE `class_announcement` (
                                `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                                `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                `title` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '标题',
                                `content` longtext COLLATE utf8mb4_unicode_ci COMMENT '内容',
                                `publish_time` datetime DEFAULT NULL COMMENT '发布时间',
                                `counselor_account` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导员账号',
                                `counselor_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导姓名',
                                `department` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '院系',
                                `class_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '班级',
                                `picture` longtext COLLATE utf8mb4_unicode_ci COMMENT '图片',
                                `reverse_time` datetime DEFAULT NULL COMMENT '倒计结束时间',
                                PRIMARY KEY (`id`),
                                KEY `idx_announce_counselor_account` (`counselor_account`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='班级公告';

--
-- Dumping data for table `class_announcement`
--

LOCK TABLES `class_announcement` WRITE;
INSERT INTO `class_announcement` (`id`, `add_time`, `title`, `content`, `publish_time`, `counselor_account`, `counselor_name`, `department`, `class_name`, `picture`, `reverse_time`) VALUES
(1,'2025-11-26 13:40:40','班级篮球赛报名通知','学院即将开展新生篮球赛，现面向班级同学招募队员，要求身体健康、热爱篮球，报名截止时间为本周日24:00，报名方式私信体育委员','2025-11-26 21:40:40','115','徐梦琪','机械工程学院','机械设计制造及其自动化八班','upload/banjigonggao_tupian1.jpg','2025-11-27 00:00:00'),
(2,'2025-11-26 13:40:40','班级通讯录更新通知','为方便同学联系，现更新班级通讯录，包含姓名、学号、联系方式、宿舍号等信息，请各位同学核对个人信息，有误者于本周三前告知生活委员','2025-11-26 21:40:40','126','罗欣怡','土木工程学院','环境工程二十二班','upload/banjigonggao_tupian2.jpg','2025-11-27 00:00:00'),
(3,'2025-11-26 13:40:40','班级奖学金评定通知','2024-2025学年校级奖学金开始评定，符合条件的同学请于下周四前提交申请表及相关证明材料至辅导员办公室','2025-11-26 21:40:40','128','韩雨桐','新闻与传播学院','金融学十班','upload/banjigonggao_tupian3.jpg','2025-11-27 00:00:00'),
(4,'2025-11-26 13:40:40','班级志愿服务招募','本周六上午9:00-11:30，班级联合社区开展环保志愿服务，主要负责小区垃圾分类宣传与环境清理，限报20人','2025-11-26 21:40:40','116','马子轩','电子信息工程学院','体育教育二十七班','upload/banjigonggao_tupian4.jpg','2025-11-27 00:00:00'),
(5,'2025-11-26 13:40:40','期中复习答疑会','针对期中备考需求，班级邀请3位成绩优异的学长学姐于下周三18:30在腾讯会议（会议号：123-456-789）开展复习答疑，涵盖专业课重点难点','2025-11-26 21:40:40','125','何子墨','工学院','心理学二十四班','upload/banjigonggao_tupian5.jpg','2025-11-27 00:00:00'),
(6,'2025-11-26 13:40:40','班级读书分享会','为丰富课余生活，提升文学素养，班级将于本周五19:00在教室302举办读书分享会，鼓励大家分享近期阅读的优质书籍，交流感悟与收获，每位分享者可获定制书签1份','2025-11-26 21:40:40','121','孙雨桐','文学院','护理学七班','upload/banjigonggao_tupian6.jpg','2025-11-27 00:00:00'),
(7,'2025-11-26 13:40:40','四六级备考经验交流会','针对四六级考试，班级邀请已高分通过的学长分享备考技巧、词汇积累方法及答题策略，时间为下周二19:00，地点教室105','2025-11-26 21:40:40','122','朱梓涵','艺术学院','统计学十九班','upload/banjigonggao_tupian7.jpg','2025-11-27 00:00:00'),
(8,'2025-11-26 13:40:40','宿舍文化节作品征集','学院举办宿舍文化节，现征集班级宿舍主题照片、短视频作品，内容需展现宿舍团结氛围与独特风格，截止日期下周五17:00','2025-11-26 21:40:40','118','周宇恒','理学院','软件工程二班','upload/banjigonggao_tupian8.jpg','2025-11-27 00:00:00');
UNLOCK TABLES;

--
-- Table structure for table `comprehensive_ranking` (综合排名)
--

DROP TABLE IF EXISTS `comprehensive_ranking`;
CREATE TABLE `comprehensive_ranking` (
                                 `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                                 `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                 `student_no` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学号',
                                 `student_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学生姓名',
                                 `department` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '院系',
                                 `class_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '班级',
                                 `credit` double DEFAULT NULL COMMENT '学分',
                                 `score` double DEFAULT NULL COMMENT '成绩',
                                 `ranking` int(11) DEFAULT NULL COMMENT '排名',
                                 `avatar` longtext COLLATE utf8mb4_unicode_ci COMMENT '头像',
                                 `counselor_account` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导账号',
                                 `counselor_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导姓名',
                                 PRIMARY KEY (`id`),
                                 KEY `idx_ranking_student_no` (`student_no`),
                                 KEY `idx_ranking_counselor_account` (`counselor_account`),
                                 CONSTRAINT `fk_ranking_counselor` FOREIGN KEY (`counselor_account`) REFERENCES `counselor` (`counselor_account`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='综合排名';

--
-- Dumping data for table `comprehensive_ranking`
--

LOCK TABLES `comprehensive_ranking` WRITE;
INSERT INTO `comprehensive_ranking` (`id`, `add_time`, `student_no`, `student_name`, `department`, `class_name`, `credit`, `score`, `ranking`, `avatar`, `counselor_account`, `counselor_name`) VALUES
(1,'2025-11-26 13:40:40','004','陈曦','机械工程学院','机械设计制造及其自动化八班',28,92.5,1,NULL,'115','徐梦琪'),
(2,'2025-11-26 13:40:40','019','谢敏','土木工程学院','环境工程二十二班',6,85.3,5,NULL,'126','罗欣怡'),
(3,'2025-11-26 13:40:40','007','周凯','新闻与传播学院','金融学十班',15,88.7,3,NULL,'128','韩雨桐'),
(4,'2025-11-26 13:40:40','010','孙悦','电子信息工程学院','体育教育二十七班',11,86.4,4,NULL,'116','马子轩'),
(5,'2025-11-26 13:40:40','013','胡琳','工学院','心理学二十四班',17,89.2,2,NULL,'125','何子墨'),
(6,'2025-11-26 13:40:40','003','王浩','文学院','护理学七班',9,93.8,1,NULL,'121','孙雨桐'),
(7,'2025-11-26 13:40:40','020','韩涛','艺术学院','统计学十九班',2,84.6,6,NULL,'122','朱梓涵'),
(8,'2025-11-26 13:40:40','015','何婷','理学院','软件工程二班',23,91.3,2,NULL,'118','周宇恒');
UNLOCK TABLES;

--
-- Other tables remain similar but with improved field names and relationships
--

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
                         `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                         `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                         `username` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
                         `password` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码',
                         `role` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT '管理员' COMMENT '角色',
                         `avatar` longtext COLLATE utf8mb4_unicode_ci COMMENT '头像',
                         `email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '邮箱',
                         `phone` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '电话',
                         `status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT 'active' COMMENT '状态',
                         PRIMARY KEY (`id`),
                         UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员';

LOCK TABLES `users` WRITE;
INSERT INTO `users` VALUES (1,'2025-11-26 13:40:41','admin','admin','管理员','upload/image1.jpg','admin@university.edu.cn','13800000000','active');
UNLOCK TABLES;

--
-- Table structure for table `academic_affairs` (教务)
--

DROP TABLE IF EXISTS `academic_affairs`;
CREATE TABLE `academic_affairs` (
                          `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                          `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                          `academic_account` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '教务账号',
                          `password` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '密码',
                          `academic_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '教务姓名',
                          `gender` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '性别',
                          `age` int(11) DEFAULT NULL COMMENT '年龄',
                          `phone` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '电话',
                          `office_location` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '办公地点',
                          `avatar` longtext COLLATE utf8mb4_unicode_ci COMMENT '头像',
                          `email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '邮箱',
                          `department` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '部门',
                          `status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT 'active' COMMENT '状态',
                          PRIMARY KEY (`id`),
                          UNIQUE KEY `uk_academic_account` (`academic_account`)
) ENGINE=InnoDB AUTO_INCREMENT=39 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教务';

LOCK TABLES `academic_affairs` WRITE;
INSERT INTO `academic_affairs` VALUES
                         (31,'2025-11-26 13:40:40','1124','123456','赵雨桐','男',39,'13434567890','10教研楼503室','upload/jiaowu_touxiang1.jpg','zhaoyt@university.edu.cn','教务处','active'),
                         (32,'2025-11-26 13:40:40','1126','123456','徐皓轩','女',25,'13489012345','4实训楼205室','upload/jiaowu_touxiang2.jpg','xuhx@university.edu.cn','教务处','active'),
                         (33,'2025-11-26 13:40:40','1133','123456','朱梦琪','男',42,'13401234567','3实训楼202室','upload/jiaowu_touxiang3.jpg','zhumq@university.edu.cn','教务处','active'),
                         (34,'2025-11-26 13:40:40','1131','123456','郑雨桐','男',48,'13556789012','5综合楼301室','upload/jiaowu_touxiang4.jpg','zhengyt@university.edu.cn','教务处','active'),
                         (35,'2025-11-26 13:40:40','1130','123456','吴子墨','男',38,'13589012345','行政楼101室','upload/jiaowu_touxiang5.jpg','wuzm@university.edu.cn','教务处','active'),
                         (36,'2025-11-26 13:40:40','1129','123456','周佳怡','男',45,'13490123456','13博雅楼208室','upload/jiaowu_touxiang6.jpg','zhoujy@university.edu.cn','教务处','active'),
                         (37,'2025-11-26 13:40:40','1137','123456','罗子墨','男',28,'13523456789','11服务楼107室','upload/jiaowu_touxiang7.jpg','luozm@university.edu.cn','教务处','active'),
                         (38,'2025-11-26 13:40:40','1','1','何佳怡','男',29,'13534567890','2行政楼103室','upload/jiaowu_touxiang8.jpg','hejy@university.edu.cn','教务处','active');
UNLOCK TABLES;

--
-- Table structure for table `email_config` (邮件配置)
--

DROP TABLE IF EXISTS `email_config`;
CREATE TABLE `email_config` (
                                `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                                `smtp_host` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'SMTP服务器',
                                `smtp_port` int(11) DEFAULT 587 COMMENT 'SMTP端口',
                                `sender_email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '发件人邮箱',
                                `sender_password` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '邮箱授权码',
                                `enable_ssl` tinyint(1) DEFAULT 0 COMMENT '是否启用SSL',
                                `status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT 'active' COMMENT '状态',
                                PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='邮件配置';

LOCK TABLES `email_config` WRITE;
INSERT INTO `email_config` VALUES
    (1,'smtp.qq.com',587,'your-email@qq.com','your-auth-code',0,'active');
UNLOCK TABLES;

--
-- Other supporting tables
--

DROP TABLE IF EXISTS `config`;
CREATE TABLE `config` (
                          `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                          `name` varchar(100) NOT NULL COMMENT '配置参数名称',
                          `value` varchar(500) DEFAULT NULL COMMENT '配置参数值',
                          `url` varchar(500) DEFAULT NULL COMMENT 'url',
                          `type` int(11) DEFAULT NULL COMMENT '参数类型',
                          `description` varchar(500) DEFAULT NULL COMMENT '描述',
                          PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8 COMMENT='配置文件';

LOCK TABLES `config` WRITE;
INSERT INTO `config` VALUES
                         (1,'picture1','upload/picture1.jpg',NULL,1,'轮播图1'),
                         (2,'picture2','upload/picture2.jpg',NULL,1,'轮播图2'),
                         (3,'picture3','upload/picture3.jpg',NULL,1,'轮播图3'),
                         (11,'baidu','{"appId":"YOUR_BAIDU_APP_ID","apiKey":"YOUR_BAIDU_API_KEY","secretKey":"YOUR_BAIDU_SECRET_KEY"}',NULL,2,'百度AI配置'),
                         (13,'aliyun','{"accessKeyId":"YOUR_ALIYUN_ACCESS_KEY_ID","accessKeySecret":"YOUR_ALIYUN_ACCESS_KEY_SECRET"}',NULL,2,'阿里云配置'),
                         (21,'bLoginBackgroundImg','',NULL,3,'后台登录背景图'),
                         (22,'bRegisterBackgroundImg','',NULL,3,'后台注册背景图'),
                         (23,'bIndexBackgroundImg','',NULL,3,'后台首页背景图'),
                         (24,'bTopLogo','',NULL,3,'后台顶部Logo'),
                         (25,'bHomeLogo','',NULL,3,'后台主页Logo'),
                         (26,'fLoginBackgroundImg','',NULL,3,'前台登录背景图'),
                         (27,'fRegisterBackgroudImg','',NULL,3,'前台注册背景图'),
                         (28,'fTopLogo','',NULL,3,'前台顶部Logo');
UNLOCK TABLES;

--
-- Table structure for table `token`
--

DROP TABLE IF EXISTS `token`;
CREATE TABLE `token` (
                         `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                         `user_id` bigint(20) NOT NULL COMMENT '用户id',
                         `username` varchar(100) NOT NULL COMMENT '用户名',
                         `table_name` varchar(100) DEFAULT NULL COMMENT '表名',
                         `role` varchar(100) DEFAULT NULL COMMENT '角色',
                         `token` varchar(255) NOT NULL COMMENT '令牌',
                         `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '新增时间',
                         `expirated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '过期时间',
                         PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8 COMMENT='token表';

LOCK TABLES `token` WRITE;
INSERT INTO `token` VALUES
                        (1,1,'admin','users','管理员','68sw3xc8pr6r8jmtjot6en76iwgfsyx6','2025-11-26 13:43:47','2025-11-26 14:44:31'),
                        (2,38,'1','jiaowu','教务','8xbeil7z1q5qol4vh3xewmrkytjvc1x8','2025-11-26 13:44:17','2025-11-26 14:44:17');
UNLOCK TABLES;

--
-- Table structure for table `syslog`
--

DROP TABLE IF EXISTS `syslog`;
CREATE TABLE `syslog` (
                          `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                          `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                          `username` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户名',
                          `operation` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户操作',
                          `method` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '请求方法',
                          `params` longtext COLLATE utf8mb4_unicode_ci COMMENT '请求参数',
                          `time` bigint(20) DEFAULT NULL COMMENT '请求时长(毫秒)',
                          `ip` varchar(45) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'IP地址',
                          `user_agent` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户代理',
                          PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统日志';

--
-- Table structure for table `systemnotice`
--

DROP TABLE IF EXISTS `systemnotice`;
CREATE TABLE `systemnotice` (
                                `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                                `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                `title` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '标题',
                                `content` longtext COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '内容',
                                `target_role` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '目标角色: counselor/academic_affairs/student/all',
                                `target_user_id` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '目标用户ID(学号)',
                                `publisher_id` bigint(20) DEFAULT NULL COMMENT '发布人ID',
                                `publish_date` datetime DEFAULT NULL COMMENT '发布时间',
                                `status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT 'active' COMMENT '状态',
                                PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统公告';

LOCK TABLES `systemnotice` WRITE;
INSERT INTO `systemnotice` (`id`,`add_time`,`title`,`content`,`target_role`,`target_user_id`,`publisher_id`,`publish_date`,`status`) VALUES
(1,'2025-11-26 13:40:40','系统公告','欢迎使用奖助学金管理系统。请及时关注系统通知，按时提交并跟进奖助学金申请。','all',NULL,NULL,'2025-11-26 13:40:40','active');
UNLOCK TABLES;

--
-- Table structure for table `storeup`
--

DROP TABLE IF EXISTS `storeup`;
CREATE TABLE `storeup` (
                           `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                           `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                           `user_id` bigint(20) NOT NULL COMMENT '用户id',
                           `ref_id` bigint(20) DEFAULT NULL COMMENT '商品id',
                           `table_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '表名',
                           `name` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '名称',
                           `picture` longtext COLLATE utf8mb4_unicode_ci COMMENT '图片',
                           `type` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT '1' COMMENT '类型',
                           `intel_type` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '推荐类型',
                           `remark` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
                           PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';

--
-- Table structure for table `sms_verification_code`
--

DROP TABLE IF EXISTS `sms_verification_code`;
CREATE TABLE `sms_verification_code` (
                                   `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                                   `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                   `mobile` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '手机',
                                   `role` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色',
                                   `code` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '验证码',
                                   `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
                                   `used` tinyint(1) DEFAULT 0 COMMENT '是否已使用',
                                   PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='短信验证码';

--
-- Table structure for table `review_discussion`
--

DROP TABLE IF EXISTS `review_discussion`;
CREATE TABLE `review_discussion` (
                                        `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                                        `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                        `ref_id` bigint(20) NOT NULL COMMENT '关联表id',
                                        `user_id` bigint(20) NOT NULL COMMENT '用户id',
                                        `avatar_url` longtext COLLATE utf8mb4_unicode_ci COMMENT '头像',
                                        `nickname` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户名',
                                        `content` longtext COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '评论内容',
                                        `reply` longtext COLLATE utf8mb4_unicode_ci COMMENT '回复内容',
                                        `thumbs_up_count` int(11) DEFAULT '0' COMMENT '赞',
                                        `crazy_count` int(11) DEFAULT '0' COMMENT '踩',
                                        `is_top` int(11) DEFAULT '0' COMMENT '置顶',
                                        `t_user_ids` longtext COLLATE utf8mb4_unicode_ci COMMENT '赞用户ids',
                                        `c_user_ids` longtext COLLATE utf8mb4_unicode_ci COMMENT '踩用户ids',
                                        PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论';

--
-- Table structure for table `business_info`
--

DROP TABLE IF EXISTS `business_info`;
CREATE TABLE `business_info` (
                             `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                             `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                             `business_name` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '业务名称',
                             `project_category` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '项目类别',
                             `amount` double DEFAULT NULL COMMENT '金额',
                             `required_file` longtext COLLATE utf8mb4_unicode_ci COMMENT '所需文件',
                             `picture` longtext COLLATE utf8mb4_unicode_ci COMMENT '图片',
                             `click_time` datetime DEFAULT NULL COMMENT '最近点击时间',
                             `storeup_count` int(11) DEFAULT '0' COMMENT '收藏数',
                             PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='业务信息';

LOCK TABLES `business_info` WRITE;
INSERT INTO `business_info` (`id`, `add_time`, `business_name`, `project_category`, `amount`, `required_file`, `picture`, `click_time`, `storeup_count`) VALUES
(1,'2025-11-26 13:40:40','国家奖学金','奖学金项目',8000,'身份证、成绩单、申请表','upload/yewuxinxi_tupian1.jpg','2025-11-26 21:40:40',1),
(2,'2025-11-26 13:40:40','国家励志奖学金','助学金项目',5000,'身份证、贫困证明、成绩单','upload/yewuxinxi_tupian2.jpg','2025-11-26 21:40:40',2),
(3,'2025-11-26 13:40:40','校级一等奖学金','奖学金项目',3000,'成绩单、申请表','upload/yewuxinxi_tupian3.jpg','2025-11-26 21:40:40',3),
(4,'2025-11-26 13:40:40','校级二等奖学金','奖学金项目',2000,'成绩单、申请表','upload/yewuxinxi_tupian4.jpg','2025-11-26 21:40:40',4),
(5,'2025-11-26 13:40:40','校级三等奖学金','奖学金项目',1000,'成绩单、申请表','upload/yewuxinxi_tupian5.jpg','2025-11-26 21:40:40',5),
(6,'2025-11-26 13:40:40','社会捐赠奖学金','奖学金项目',5000,'申请表、推荐信','upload/yewuxinxi_tupian6.jpg','2025-11-26 21:40:40',6),
(7,'2025-11-26 13:40:40','专项助学金','助学金项目',2000,'贫困证明、申请表','upload/yewuxinxi_tupian7.jpg','2025-11-26 21:40:40',7),
(8,'2025-11-26 13:40:40','临时困难补助','助学金项目',1000,'困难证明、申请表','upload/yewuxinxi_tupian8.jpg','2025-11-26 21:40:40',8),
(9,'2025-11-26 13:40:40','校级优秀学生干部','优秀干部',0,'申请表、事迹材料',NULL,NULL,0),
(10,'2025-11-26 13:40:40','院级优秀学生干部','优秀干部',0,'申请表、事迹材料',NULL,NULL,0),
(11,'2025-11-26 13:40:40','三好学生','优秀干部',0,'申请表、成绩单',NULL,NULL,0),
(12,'2025-11-26 13:40:40','其他评优项目','其他',0,'按通知提交材料',NULL,NULL,0),
(13,'2025-11-26 13:40:40','特殊困难补助（其他）','其他',0,'证明材料',NULL,NULL,0);
UNLOCK TABLES;

--
-- Table structure for table `objection_info` (异议信息)
--

DROP TABLE IF EXISTS `objection_info`;
CREATE TABLE `objection_info` (
                             `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                             `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                             `title` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '标题',
                             `student_no` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学号',
                             `student_name` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学生姓名',
                             `department` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '院系',
                             `class_name` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '班级',
                             `avatar` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '头像',
                             `counselor_account` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导账号',
                             `counselor_name` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导姓名',
                             `appeal_material` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '申诉材料',
                             `appeal_time` datetime DEFAULT NULL COMMENT '申诉时间',
                             `audit_status` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '是否审核',
                             `audit_reply` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '审核回复',
                             `category` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '异议类别',
                             PRIMARY KEY (`id`),
                             KEY `idx_objection_student_no` (`student_no`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='异议信息';

--
-- Table structure for table `objection_process` (异议处理)
--

DROP TABLE IF EXISTS `objection_process`;
CREATE TABLE `objection_process` (
                             `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                             `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                             `title` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '标题',
                             `student_no` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学号',
                             `student_name` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学生姓名',
                             `department` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '院系',
                             `class_name` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '班级',
                             `avatar` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '头像',
                             `counselor_account` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导账号',
                             `counselor_name` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导姓名',
                             `appeal_material` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '申诉材料',
                             `appeal_time` datetime DEFAULT NULL COMMENT '申诉时间',
                             `audit_status` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '是否审核',
                             `audit_reply` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '审核回复',
                             PRIMARY KEY (`id`),
                             KEY `idx_objection_process_student_no` (`student_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='异议处理';

--
-- Table structure for table `bonus_distribution` (奖金发放)
--

DROP TABLE IF EXISTS `bonus_distribution`;
CREATE TABLE `bonus_distribution` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
    `application_id` bigint(20) DEFAULT NULL COMMENT '申请ID',
    `student_no` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学号',
    `student_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学生姓名',
    `bonus_name` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '奖金名称',
    `bonus_amount` double DEFAULT NULL COMMENT '奖金金额',
    `distribute_date` date DEFAULT NULL COMMENT '发放日期',
    `status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT '待发放' COMMENT '发放状态',
    `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `fk_bonus_distribution_app` (`application_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='奖金发放';
