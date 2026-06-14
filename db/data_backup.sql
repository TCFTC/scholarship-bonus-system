-- MySQL dump 10.13  Distrib 8.0.45, for Win64 (x86_64)
--
-- Host: localhost    Database: springboot3w7p13w26
-- ------------------------------------------------------
-- Server version	8.0.45

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Dumping data for table `banji`
--

LOCK TABLES `banji` WRITE;
/*!40000 ALTER TABLE `banji` DISABLE KEYS */;
INSERT INTO `banji` (`id`, `addtime`, `banji`) VALUES (1,'2025-11-26 13:40:40','机械设计制造及其自动化八班'),(2,'2025-11-26 13:40:40','环境工程二十二班'),(3,'2025-11-26 13:40:40','金融学十班'),(4,'2025-11-26 13:40:40','体育教育二十七班'),(5,'2025-11-26 13:40:40','心理学二十四班'),(6,'2025-11-26 13:40:40','护理学七班'),(7,'2025-11-26 13:40:40','统计学十九班'),(8,'2025-11-26 13:40:40','软件工程二班');
/*!40000 ALTER TABLE `banji` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `banjigonggao`
--

LOCK TABLES `banjigonggao` WRITE;
/*!40000 ALTER TABLE `banjigonggao` DISABLE KEYS */;
INSERT INTO `banjigonggao` (`id`, `addtime`, `biaoti`, `neirong`, `fabushijian`, `tupian`, `fudaozhanghao`, `fudaoxingming`, `yuanxi`, `banji`, `reversetime`) VALUES (1,'2025-11-26 13:40:40','班级篮球赛报名通知','学院即将开展新生篮球赛，现面向班级同学招募队员，要求身体健康、热爱篮球，报名截止时间为本周日24:00，报名方式私信体育委员','2025-11-26 21:40:40','upload/banjigonggao_tupian1.jpg,upload/banjigonggao_tupian2.jpg,upload/banjigonggao_tupian3.jpg','115','徐梦琪','机械工程学院','机械设计制造及其自动化八班','2025-11-27 00:00:00'),(2,'2025-11-26 13:40:40','班级通讯录更新通知','为方便同学联系，现更新班级通讯录，包含姓名、学号、联系方式、宿舍号等信息，请各位同学核对个人信息，有误者于本周三前告知生活委员','2025-11-26 21:40:40','upload/banjigonggao_tupian2.jpg,upload/banjigonggao_tupian3.jpg,upload/banjigonggao_tupian4.jpg','126','罗欣怡','土木工程学院','环境工程二十二班','2025-11-27 00:00:00'),(3,'2025-11-26 13:40:40','班级奖学金评定通知','2024-2025学年校级奖学金开始评定，符合条件的同学请于下周四前提交申请表及相关证明材料至辅导员办公室','2025-11-26 21:40:40','upload/banjigonggao_tupian3.jpg,upload/banjigonggao_tupian4.jpg,upload/banjigonggao_tupian5.jpg','128','韩雨桐','新闻与传播学院','金融学十班','2025-11-27 00:00:00'),(4,'2025-11-26 13:40:40','班级志愿服务招募','本周六上午9:00-11:30，班级联合社区开展环保志愿服务，主要负责小区垃圾分类宣传与环境清理，限报20人','2025-11-26 21:40:40','upload/banjigonggao_tupian4.jpg,upload/banjigonggao_tupian5.jpg,upload/banjigonggao_tupian6.jpg','116','马子轩','电子信息工程学院','体育教育二十七班','2025-11-27 00:00:00'),(5,'2025-11-26 13:40:40','期中复习答疑会','针对期中备考需求，班级邀请3位成绩优异的学长学姐于下周三18:30在腾讯会议（会议号：123-456-789）开展复习答疑，涵盖专业课重点难点','2025-11-26 21:40:40','upload/banjigonggao_tupian5.jpg,upload/banjigonggao_tupian6.jpg,upload/banjigonggao_tupian7.jpg','125','何子墨','工学院','心理学二十四班','2025-11-27 00:00:00'),(6,'2025-11-26 13:40:40','班级读书分享会','为丰富课余生活，提升文学素养，班级将于本周五19:00在教室302举办读书分享会，鼓励大家分享近期阅读的优质书籍，交流感悟与收获，每位分享者可获定制书签1份','2025-11-26 21:40:40','upload/banjigonggao_tupian6.jpg,upload/banjigonggao_tupian7.jpg,upload/banjigonggao_tupian8.jpg','121','孙雨桐','文学院','护理学七班','2025-11-27 00:00:00'),(7,'2025-11-26 13:40:40','四六级备考经验交流会','针对四六级考试，班级邀请已高分通过的学长分享备考技巧、词汇积累方法及答题策略，时间为下周二19:00，地点教室105','2025-11-26 21:40:40','upload/banjigonggao_tupian7.jpg,upload/banjigonggao_tupian8.jpg,upload/banjigonggao_tupian1.jpg','122','朱梓涵','艺术学院','统计学十九班','2025-11-27 00:00:00'),(8,'2025-11-26 13:40:40','宿舍文化节作品征集','学院举办宿舍文化节，现征集班级宿舍主题照片、短视频作品，内容需展现宿舍团结氛围与独特风格，截止日期下周五17:00','2025-11-26 21:40:40','upload/banjigonggao_tupian8.jpg,upload/banjigonggao_tupian1.jpg,upload/banjigonggao_tupian2.jpg','118','周宇恒','理学院','软件工程二班','2025-11-27 00:00:00');
/*!40000 ALTER TABLE `banjigonggao` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `config`
--

LOCK TABLES `config` WRITE;
/*!40000 ALTER TABLE `config` DISABLE KEYS */;
INSERT INTO `config` (`id`, `name`, `value`, `url`, `type`) VALUES (1,'picture1','upload/picture1.jpg',NULL,1),(2,'picture2','upload/picture2.jpg',NULL,1),(3,'picture3','upload/picture3.jpg',NULL,1),(11,'baidu','{\"appId\":\"YOUR_BAIDU_APP_ID\",\"apiKey\":\"YOUR_BAIDU_API_KEY\",\"secretKey\":\"YOUR_BAIDU_SECRET_KEY\"}',NULL,2),(13,'aliyun','{\"accessKeyId\":\"YOUR_ALIYUN_ACCESS_KEY_ID\",\"accessKeySecret\":\"YOUR_ALIYUN_ACCESS_KEY_SECRET\"}',NULL,2),(21,'bLoginBackgroundImg','',NULL,3),(22,'bRegisterBackgroundImg','',NULL,3),(23,'bIndexBackgroundImg','',NULL,3),(24,'bTopLogo','',NULL,3),(25,'bHomeLogo','',NULL,3),(26,'fLoginBackgroundImg','',NULL,3),(27,'fRegisterBackgroudImg','',NULL,3),(28,'fTopLogo','',NULL,3);
/*!40000 ALTER TABLE `config` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `discusspingyitoupiao`
--

LOCK TABLES `discusspingyitoupiao` WRITE;
/*!40000 ALTER TABLE `discusspingyitoupiao` DISABLE KEYS */;
INSERT INTO `discusspingyitoupiao` (`id`, `addtime`, `refid`, `userid`, `avatarurl`, `nickname`, `content`, `reply`, `thumbsupnum`, `crazilynum`, `istop`, `tuserids`, `cuserids`) VALUES (1,'2026-04-30 02:38:45',1,11,'upload/xuesheng_touxiang1.jpg','004','<p>1</p>',NULL,0,0,0,NULL,NULL);
/*!40000 ALTER TABLE `discusspingyitoupiao` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `fudaoyuan`
--

LOCK TABLES `fudaoyuan` WRITE;
/*!40000 ALTER TABLE `fudaoyuan` DISABLE KEYS */;
INSERT INTO `fudaoyuan` (`id`, `addtime`, `fudaozhanghao`, `mima`, `fudaoxingming`, `xingbie`, `nianling`, `dianhua`, `touxiang`, `yuanxi`, `banji`, `bangongdidian`) VALUES (21,'2025-11-26 13:40:40','115','123456','徐梦琪','男','39','13434567890','upload/fudaoyuan_touxiang1.jpg','机械工程学院','机械设计制造及其自动化八班','10教研楼503室'),(22,'2025-11-26 13:40:40','126','123456','罗欣怡','女','25','13489012345','upload/fudaoyuan_touxiang2.jpg','土木工程学院','环境工程二十二班','4实训楼205室'),(23,'2025-11-26 13:40:40','128','123456','韩雨桐','男','42','13401234567','upload/fudaoyuan_touxiang3.jpg','新闻与传播学院','金融学十班','3实训楼202室'),(24,'2025-11-26 13:40:40','116','123456','马子轩','男','48','13556789012','upload/fudaoyuan_touxiang4.jpg','电子信息工程学院','体育教育二十七班','5综合楼301室'),(25,'2025-11-26 13:40:40','125','123456','何子墨','男','38','13589012345','upload/fudaoyuan_touxiang5.jpg','工学院','心理学二十四班','行政楼101室'),(26,'2025-11-26 13:40:40','121','123456','孙雨桐','男','45','13490123456','upload/fudaoyuan_touxiang6.jpg','文学院','护理学七班','13博雅楼208室'),(27,'2025-11-26 13:40:40','122','123456','朱梓涵','男','28','13523456789','upload/fudaoyuan_touxiang7.jpg','艺术学院','统计学十九班','11服务楼107室'),(28,'2025-11-26 13:40:40','118','123456','周宇恒','男','29','13534567890','upload/fudaoyuan_touxiang8.jpg','理学院','软件工程二班','2行政楼103室');
/*!40000 ALTER TABLE `fudaoyuan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `jiaowu`
--

LOCK TABLES `jiaowu` WRITE;
/*!40000 ALTER TABLE `jiaowu` DISABLE KEYS */;
INSERT INTO `jiaowu` (`id`, `addtime`, `jiaowuzhanghao`, `mima`, `jiaowuxingming`, `xingbie`, `nianling`, `dianhua`, `bangongdidian`, `touxiang`) VALUES (31,'2025-11-26 13:40:40','1124','123456','赵雨桐','男',39,'13434567890','10教研楼503室','upload/jiaowu_touxiang1.jpg'),(32,'2025-11-26 13:40:40','1126','123456','徐皓轩','女',25,'13489012345','4实训楼205室','upload/jiaowu_touxiang2.jpg'),(33,'2025-11-26 13:40:40','1133','123456','朱梦琪','男',42,'13401234567','3实训楼202室','upload/jiaowu_touxiang3.jpg'),(34,'2025-11-26 13:40:40','1131','123456','郑雨桐','男',48,'13556789012','5综合楼301室','upload/jiaowu_touxiang4.jpg'),(35,'2025-11-26 13:40:40','1130','123456','吴子墨','男',38,'13589012345','行政楼101室','upload/jiaowu_touxiang5.jpg'),(36,'2025-11-26 13:40:40','1129','123456','周佳怡','男',45,'13490123456','13博雅楼208室','upload/jiaowu_touxiang6.jpg'),(37,'2025-11-26 13:40:40','1137','123456','罗子墨','男',28,'13523456789','11服务楼107室','upload/jiaowu_touxiang7.jpg');
/*!40000 ALTER TABLE `jiaowu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `kaoshichengji`
--

LOCK TABLES `kaoshichengji` WRITE;
/*!40000 ALTER TABLE `kaoshichengji` DISABLE KEYS */;
INSERT INTO `kaoshichengji` (`id`, `addtime`, `xuehao`, `xueshengxingming`, `yuanxi`, `banji`, `touxiang`, `chengji`, `kaoshishijian`, `fudaozhanghao`, `fudaoxingming`) VALUES (1,'2025-11-26 13:40:40','004','陈曦','机械工程学院','机械设计制造及其自动化八班','upload/kaoshichengji_touxiang1.jpg,upload/kaoshichengji_touxiang2.jpg,upload/kaoshichengji_touxiang3.jpg','28','2025-11-26 21:40:40','115','徐梦琪'),(2,'2025-11-26 13:40:40','019','谢敏','土木工程学院','环境工程二十二班','upload/kaoshichengji_touxiang2.jpg,upload/kaoshichengji_touxiang3.jpg,upload/kaoshichengji_touxiang4.jpg','6','2025-11-26 21:40:40','126','罗欣怡'),(3,'2025-11-26 13:40:40','007','周凯','新闻与传播学院','金融学十班','upload/kaoshichengji_touxiang3.jpg,upload/kaoshichengji_touxiang4.jpg,upload/kaoshichengji_touxiang5.jpg','15','2025-11-26 21:40:40','128','韩雨桐'),(4,'2025-11-26 13:40:40','010','孙悦','电子信息工程学院','体育教育二十七班','upload/kaoshichengji_touxiang4.jpg,upload/kaoshichengji_touxiang5.jpg,upload/kaoshichengji_touxiang6.jpg','11','2025-11-26 21:40:40','116','马子轩'),(5,'2025-11-26 13:40:40','013','胡琳','工学院','心理学二十四班','upload/kaoshichengji_touxiang5.jpg,upload/kaoshichengji_touxiang6.jpg,upload/kaoshichengji_touxiang7.jpg','17','2025-11-26 21:40:40','125','何子墨'),(6,'2025-11-26 13:40:40','003','王浩','文学院','护理学七班','upload/kaoshichengji_touxiang6.jpg,upload/kaoshichengji_touxiang7.jpg,upload/kaoshichengji_touxiang8.jpg','9','2025-11-26 21:40:40','121','孙雨桐');
/*!40000 ALTER TABLE `kaoshichengji` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pingdingjieguo`
--

LOCK TABLES `pingdingjieguo` WRITE;
/*!40000 ALTER TABLE `pingdingjieguo` DISABLE KEYS */;
INSERT INTO `pingdingjieguo` (`id`, `addtime`, `biaoti`, `xuehao`, `xueshengxingming`, `yuanxi`, `banji`, `touxiang`, `piaoshu`, `tijiaoshijian`, `fudaozhanghao`, `fudaoxingming`, `crossuserid`, `crossrefid`, `sfsh`, `shhf`) VALUES (1,'2025-11-26 13:40:40','班级服务标兵投票','004','陈曦','机械工程学院','机械设计制造及其自动化八班','upload/pingdingjieguo_touxiang1.jpg,upload/pingdingjieguo_touxiang2.jpg,upload/pingdingjieguo_touxiang3.jpg',1,'2025-11-26 21:40:40','115','徐梦琪',1,1,'是',''),(2,'2025-11-26 13:40:40','互助之星投票评议','019','谢敏','土木工程学院','环境工程二十二班','upload/pingdingjieguo_touxiang2.jpg,upload/pingdingjieguo_touxiang3.jpg,upload/pingdingjieguo_touxiang4.jpg',2,'2025-11-26 21:40:40','126','罗欣怡',2,2,'是',''),(3,'2025-11-26 13:40:40','文体积极分子投票','007','周凯','新闻与传播学院','金融学十班','upload/pingdingjieguo_touxiang3.jpg,upload/pingdingjieguo_touxiang4.jpg,upload/pingdingjieguo_touxiang5.jpg',3,'2025-11-26 21:40:40','128','韩雨桐',3,3,'是',''),(4,'2025-11-26 13:40:40','创新实践先锋投票','010','孙悦','电子信息工程学院','体育教育二十七班','upload/pingdingjieguo_touxiang4.jpg,upload/pingdingjieguo_touxiang5.jpg,upload/pingdingjieguo_touxiang6.jpg',4,'2025-11-26 21:40:40','116','马子轩',4,4,'是',''),(5,'2025-11-26 13:40:40','学风标兵评选投票','013','胡琳','工学院','心理学二十四班','upload/pingdingjieguo_touxiang5.jpg,upload/pingdingjieguo_touxiang6.jpg,upload/pingdingjieguo_touxiang7.jpg',5,'2025-11-26 21:40:40','125','何子墨',5,5,'是',''),(6,'2025-11-26 13:40:40','班级骨干评议投票','003','王浩','文学院','护理学七班','upload/pingdingjieguo_touxiang6.jpg,upload/pingdingjieguo_touxiang7.jpg,upload/pingdingjieguo_touxiang8.jpg',6,'2025-11-26 21:40:40','121','孙雨桐',6,6,'是',''),(7,'2025-11-26 13:40:40','志愿服务先进投票','020','韩涛','艺术学院','统计学十九班','upload/pingdingjieguo_touxiang7.jpg,upload/pingdingjieguo_touxiang8.jpg,upload/pingdingjieguo_touxiang1.jpg',7,'2025-11-26 21:40:40','122','朱梓涵',7,7,'是',''),(8,'2025-11-26 13:40:40','文明守纪标兵评选','015','何婷','理学院','软件工程二班','upload/pingdingjieguo_touxiang8.jpg,upload/pingdingjieguo_touxiang1.jpg,upload/pingdingjieguo_touxiang2.jpg',8,'2025-11-26 21:40:40','118','周宇恒',8,8,'是',''),(9,'2026-04-27 12:58:13','1','1','1','机械工程学院','机械设计制造及其自动化八班','',0,'2026-04-27 20:58:06','115','徐梦琪',21,9,'是','1');
/*!40000 ALTER TABLE `pingdingjieguo` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pingyitoupiao`
--

LOCK TABLES `pingyitoupiao` WRITE;
/*!40000 ALTER TABLE `pingyitoupiao` DISABLE KEYS */;
INSERT INTO `pingyitoupiao` (`id`, `addtime`, `biaoti`, `xuehao`, `xueshengxingming`, `yuanxi`, `banji`, `touxiang`, `piaoshu`, `fabushijian`, `fudaozhanghao`, `fudaoxingming`, `discussnum`) VALUES (1,'2025-11-26 13:40:40','班级服务标兵投票','004','陈曦','机械工程学院','机械设计制造及其自动化八班','upload/pingyitoupiao_touxiang1.jpg,upload/pingyitoupiao_touxiang2.jpg,upload/pingyitoupiao_touxiang3.jpg',2,'2025-11-26 21:40:40','115','徐梦琪',1),(2,'2025-11-26 13:40:40','互助之星投票评议','019','谢敏','土木工程学院','环境工程二十二班','upload/pingyitoupiao_touxiang2.jpg,upload/pingyitoupiao_touxiang3.jpg,upload/pingyitoupiao_touxiang4.jpg',2,'2025-11-26 21:40:40','126','罗欣怡',0),(3,'2025-11-26 13:40:40','文体积极分子投票','007','周凯','新闻与传播学院','金融学十班','upload/pingyitoupiao_touxiang3.jpg,upload/pingyitoupiao_touxiang4.jpg,upload/pingyitoupiao_touxiang5.jpg',3,'2025-11-26 21:40:40','128','韩雨桐',0),(4,'2025-11-26 13:40:40','创新实践先锋投票','010','孙悦','电子信息工程学院','体育教育二十七班','upload/pingyitoupiao_touxiang4.jpg,upload/pingyitoupiao_touxiang5.jpg,upload/pingyitoupiao_touxiang6.jpg',4,'2025-11-26 21:40:40','116','马子轩',0),(5,'2025-11-26 13:40:40','学风标兵评选投票','013','胡琳','工学院','心理学二十四班','upload/pingyitoupiao_touxiang5.jpg,upload/pingyitoupiao_touxiang6.jpg,upload/pingyitoupiao_touxiang7.jpg',5,'2025-11-26 21:40:40','125','何子墨',0),(6,'2025-11-26 13:40:40','班级骨干评议投票','003','王浩','文学院','护理学七班','upload/pingyitoupiao_touxiang6.jpg,upload/pingyitoupiao_touxiang7.jpg,upload/pingyitoupiao_touxiang8.jpg',6,'2025-11-26 21:40:40','121','孙雨桐',0),(7,'2025-11-26 13:40:40','志愿服务先进投票','020','韩涛','艺术学院','统计学十九班','upload/pingyitoupiao_touxiang7.jpg,upload/pingyitoupiao_touxiang8.jpg,upload/pingyitoupiao_touxiang1.jpg',7,'2025-11-26 21:40:40','122','朱梓涵',0),(8,'2025-11-26 13:40:40','文明守纪标兵评选','015','何婷','理学院','软件工程二班','upload/pingyitoupiao_touxiang8.jpg,upload/pingyitoupiao_touxiang1.jpg,upload/pingyitoupiao_touxiang2.jpg',8,'2025-11-26 21:40:40','118','周宇恒',0),(9,'2026-04-27 12:57:30','1','1','1','机械工程学院','机械设计制造及其自动化八班','',0,'2026-04-27 20:57:17','115','徐梦琪',0);
/*!40000 ALTER TABLE `pingyitoupiao` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `shenqingxinxi`
--

LOCK TABLES `shenqingxinxi` WRITE;
/*!40000 ALTER TABLE `shenqingxinxi` DISABLE KEYS */;
INSERT INTO `shenqingxinxi` (`id`, `addtime`, `yewumingcheng`, `alljine`, `wenjianleixing`, `xuehao`, `xueshengxingming`, `touxiang`, `yuanxi`, `banji`, `shangchuanwenjian`, `shenqingshijian`, `sfsh`, `shhf`) VALUES (1,'2025-11-26 13:40:40','申请名称1',1,'贫困证明','004','陈曦','upload/shenqingxinxi_touxiang1.jpg,upload/shenqingxinxi_touxiang2.jpg,upload/shenqingxinxi_touxiang3.jpg','机械工程学院','机械设计制造及其自动化八班','','2025-11-26 21:40:40','是',''),(2,'2025-11-26 13:40:40','申请名称2',2,'贫困证明','019','谢敏','upload/shenqingxinxi_touxiang2.jpg,upload/shenqingxinxi_touxiang3.jpg,upload/shenqingxinxi_touxiang4.jpg','土木工程学院','环境工程二十二班','','2025-11-26 21:40:40','是',''),(3,'2025-11-26 13:40:40','申请名称3',3,'贫困证明','007','周凯','upload/shenqingxinxi_touxiang3.jpg,upload/shenqingxinxi_touxiang4.jpg,upload/shenqingxinxi_touxiang5.jpg','新闻与传播学院','金融学十班','','2025-11-26 21:40:40','是',''),(4,'2025-11-26 13:40:40','申请名称4',4,'贫困证明','010','孙悦','upload/shenqingxinxi_touxiang4.jpg,upload/shenqingxinxi_touxiang5.jpg,upload/shenqingxinxi_touxiang6.jpg','电子信息工程学院','体育教育二十七班','','2025-11-26 21:40:40','是',''),(5,'2025-11-26 13:40:40','申请名称5',5,'贫困证明','013','胡琳','upload/shenqingxinxi_touxiang5.jpg,upload/shenqingxinxi_touxiang6.jpg,upload/shenqingxinxi_touxiang7.jpg','工学院','心理学二十四班','','2025-11-26 21:40:40','是',''),(6,'2025-11-26 13:40:40','申请名称6',6,'贫困证明','003','王浩','upload/shenqingxinxi_touxiang6.jpg,upload/shenqingxinxi_touxiang7.jpg,upload/shenqingxinxi_touxiang8.jpg','文学院','护理学七班','','2025-11-26 21:40:40','是',''),(7,'2025-11-26 13:40:40','申请名称7',7,'贫困证明','020','韩涛','upload/shenqingxinxi_touxiang7.jpg,upload/shenqingxinxi_touxiang8.jpg,upload/shenqingxinxi_touxiang1.jpg','艺术学院','统计学十九班','','2025-11-26 21:40:40','是',''),(8,'2025-11-26 13:40:40','申请名称8',8,'贫困证明','015','何婷','upload/shenqingxinxi_touxiang8.jpg,upload/shenqingxinxi_touxiang1.jpg,upload/shenqingxinxi_touxiang2.jpg','理学院','软件工程二班','','2025-11-26 21:40:40','是',''),(9,'2026-04-27 09:31:52','奖学金',0,'贫困证明','004','陈曦','upload/xuesheng_touxiang1.jpg','机械工程学院','机械设计制造及其自动化八班','','2026-04-27 17:31:06','待审核',''),(10,'2026-04-27 09:33:14','助学金',5,'成绩单','004','陈曦','upload/xuesheng_touxiang1.jpg','机械工程学院','机械设计制造及其自动化八班','','2026-04-27 17:33:08','待审核',''),(11,'2026-04-30 07:24:55','奖学金',0,'贫困证明','004','陈曦','upload/xuesheng_touxiang1.jpg','机械工程学院','机械设计制造及其自动化八班','','2026-04-30 15:24:45','是','1'),(12,'2026-05-12 15:48:11','奖学金',0,'贫困证明','003','王浩','upload/xuesheng_touxiang6.jpg','文学院','护理学七班','upload/1778600889839_885.docx','2026-05-12 23:47:56','待审核','');
/*!40000 ALTER TABLE `shenqingxinxi` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `smsregistercode`
--

LOCK TABLES `smsregistercode` WRITE;
/*!40000 ALTER TABLE `smsregistercode` DISABLE KEYS */;
INSERT INTO `smsregistercode` (`id`, `addtime`, `mobile`, `role`, `code`) VALUES (1,'2025-11-26 13:40:40','手机1','角色1','验证码1'),(2,'2025-11-26 13:40:40','手机2','角色2','验证码2'),(3,'2025-11-26 13:40:40','手机3','角色3','验证码3'),(4,'2025-11-26 13:40:40','手机4','角色4','验证码4'),(5,'2025-11-26 13:40:40','手机5','角色5','验证码5'),(6,'2025-11-26 13:40:40','手机6','角色6','验证码6'),(7,'2025-11-26 13:40:40','手机7','角色7','验证码7'),(8,'2025-11-26 13:40:40','手机8','角色8','验证码8'),(9,'2026-04-23 09:52:51','13333333333','学生','865221'),(10,'2026-04-23 09:52:53','13333333333','学生','968639');
/*!40000 ALTER TABLE `smsregistercode` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `storeup`
--

LOCK TABLES `storeup` WRITE;
/*!40000 ALTER TABLE `storeup` DISABLE KEYS */;
INSERT INTO `storeup` (`id`, `addtime`, `userid`, `refid`, `tablename`, `name`, `picture`, `type`, `inteltype`, `remark`) VALUES (1,'2026-04-30 07:53:46',11,2,'yewuxinxi','奖学金','upload/yewuxinxi_tupian2.jpg,upload/yewuxinxi_tupian3.jpg,upload/yewuxinxi_tupian4.jpg','1','奖学金',NULL),(2,'2026-05-13 08:32:00',16,2,'yewuxinxi','奖学金','upload/yewuxinxi_tupian2.jpg,upload/yewuxinxi_tupian3.jpg,upload/yewuxinxi_tupian4.jpg','1','奖学金',NULL);
/*!40000 ALTER TABLE `storeup` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `syslog`
--

LOCK TABLES `syslog` WRITE;
/*!40000 ALTER TABLE `syslog` DISABLE KEYS */;
INSERT INTO `syslog` (`id`, `addtime`, `username`, `operation`, `method`, `params`, `time`, `ip`) VALUES (2,'2026-03-29 09:27:31','admin','删除教务','com.yb.controller.JiaowuController.delete()','[38]',96,'0:0:0:0:0:0:0:1'),(3,'2026-04-27 05:09:19','115','新增异议信息','com.yb.controller.YiyixinxiController.save()','{\"id\":9,\"biaoti\":\"班级篮球赛报名通知\",\"xuehao\":\"004\",\"xueshengxingming\":\"陈曦\",\"yuanxi\":\"机械工程学院\",\"banji\":\"机械设计制造及其自动化八班\",\"touxiang\":\"upload/yiyichuli_touxiang1.jpg,upload/yiyichuli_touxiang2.jpg,upload/yiyichuli_touxiang3.jpg\",\"fudaozhanghao\":\"115\",\"fudaoxingming\":\"徐梦琪\",\"shensucailiao\":\"\",\"shensushijian\":\"Nov 26, 2025, 9:40:40 PM\",\"shhf\":\"\"}',103,'0:0:0:0:0:0:0:1'),(4,'2026-04-27 09:31:53','004','新增申请信息','com.yb.controller.ShenqingxinxiController.save()','{\"id\":9,\"yewumingcheng\":\"奖学金\",\"alljine\":0.0,\"wenjianleixing\":\"贫困证明\",\"xuehao\":\"004\",\"xueshengxingming\":\"陈曦\",\"touxiang\":\"upload/xuesheng_touxiang1.jpg\",\"yuanxi\":\"机械工程学院\",\"banji\":\"机械设计制造及其自动化八班\",\"shangchuanwenjian\":\"\",\"shenqingshijian\":\"Apr 27, 2026, 5:31:06 PM\",\"shhf\":\"\"}',89,'0:0:0:0:0:0:0:1'),(5,'2026-04-27 09:32:47','004','新增业务信息','com.yb.controller.YewuxinxiController.save()','{\"id\":9,\"yewumingcheng\":\"助学金\",\"jine\":5.0,\"suoxuwenjian\":\"\",\"tupian\":\"\"}',29,'0:0:0:0:0:0:0:1'),(6,'2026-04-27 09:33:15','004','新增申请信息','com.yb.controller.ShenqingxinxiController.save()','{\"id\":10,\"yewumingcheng\":\"助学金\",\"alljine\":5.0,\"wenjianleixing\":\"成绩单\",\"xuehao\":\"004\",\"xueshengxingming\":\"陈曦\",\"touxiang\":\"upload/xuesheng_touxiang1.jpg\",\"yuanxi\":\"机械工程学院\",\"banji\":\"机械设计制造及其自动化八班\",\"shangchuanwenjian\":\"\",\"shenqingshijian\":\"Apr 27, 2026, 5:33:08 PM\",\"shhf\":\"\"}',19,'0:0:0:0:0:0:0:1'),(7,'2026-04-27 09:33:55','004','删除业务信息','com.yb.controller.YewuxinxiController.delete()','[9]',469,'0:0:0:0:0:0:0:1'),(8,'2026-04-27 09:45:02','1124','审核异议信息','com.yb.controller.YiyixinxiController.update()','[9]',109,'0:0:0:0:0:0:0:1'),(9,'2026-04-27 12:57:30','115','新增评议投票','com.yb.controller.PingyitoupiaoController.save()','{\"id\":9,\"biaoti\":\"1\",\"xuehao\":\"1\",\"xueshengxingming\":\"1\",\"yuanxi\":\"机械工程学院\",\"banji\":\"机械设计制造及其自动化八班\",\"touxiang\":\"\",\"piaoshu\":0,\"fabushijian\":\"Apr 27, 2026, 8:57:17 PM\",\"fudaozhanghao\":\"115\",\"fudaoxingming\":\"徐梦琪\"}',90,'0:0:0:0:0:0:0:1'),(10,'2026-04-27 12:58:13','115','新增评定结果','com.yb.controller.PingdingjieguoController.save()','{\"id\":9,\"biaoti\":\"1\",\"xuehao\":\"1\",\"xueshengxingming\":\"1\",\"yuanxi\":\"机械工程学院\",\"banji\":\"机械设计制造及其自动化八班\",\"touxiang\":\"\",\"piaoshu\":0,\"tijiaoshijian\":\"Apr 27, 2026, 8:58:06 PM\",\"fudaozhanghao\":\"115\",\"fudaoxingming\":\"徐梦琪\",\"crossuserid\":21,\"crossrefid\":9,\"shhf\":\"\"}',29,'0:0:0:0:0:0:0:1'),(11,'2026-04-27 13:00:07','1124','审核评定结果','com.yb.controller.PingdingjieguoController.update()','[9]',33,'0:0:0:0:0:0:0:1'),(12,'2026-04-30 02:38:40','004','新增投票信息','com.yb.controller.ToupiaoxinxiController.save()','{\"id\":9,\"biaoti\":\"班级服务标兵投票\",\"xuehao\":\"004\",\"xueshengxingming\":\"陈曦\",\"yuanxi\":\"机械工程学院\",\"banji\":\"机械设计制造及其自动化八班\",\"touxiang\":\"upload/pingyitoupiao_touxiang1.jpg,upload/pingyitoupiao_touxiang2.jpg,upload/pingyitoupiao_touxiang3.jpg\",\"piaoshu\":1,\"toupiaoshijian\":\"Apr 30, 2026, 10:38:34 AM\",\"fudaozhanghao\":\"115\",\"fudaoxingming\":\"徐梦琪\",\"crossuserid\":11,\"crossrefid\":1}',52,'0:0:0:0:0:0:0:1'),(13,'2026-04-30 02:38:40','004','修改评议投票','com.yb.controller.PingyitoupiaoController.update()','{\"id\":1,\"biaoti\":\"班级服务标兵投票\",\"xuehao\":\"004\",\"xueshengxingming\":\"陈曦\",\"yuanxi\":\"机械工程学院\",\"banji\":\"机械设计制造及其自动化八班\",\"touxiang\":\"upload/pingyitoupiao_touxiang1.jpg,upload/pingyitoupiao_touxiang2.jpg,upload/pingyitoupiao_touxiang3.jpg\",\"piaoshu\":2,\"fabushijian\":\"Nov 26, 2025, 9:40:40 PM\",\"fudaozhanghao\":\"115\",\"fudaoxingming\":\"徐梦琪\",\"discussnum\":0,\"addtime\":\"Nov 26, 2025, 9:40:40 PM\"}',48,'0:0:0:0:0:0:0:1'),(14,'2026-04-30 02:38:46','004','新增评论','com.yb.controller.DiscusspingyitoupiaoController.add()','{\"id\":1,\"refid\":1,\"userid\":11,\"avatarurl\":\"upload/xuesheng_touxiang1.jpg\",\"nickname\":\"004\",\"content\":\"\\u003cp\\u003e1\\u003c/p\\u003e\"}',31,'0:0:0:0:0:0:0:1'),(15,'2026-04-30 02:38:46','004','修改评议投票','com.yb.controller.PingyitoupiaoController.update()','{\"id\":1,\"biaoti\":\"班级服务标兵投票\",\"xuehao\":\"004\",\"xueshengxingming\":\"陈曦\",\"yuanxi\":\"机械工程学院\",\"banji\":\"机械设计制造及其自动化八班\",\"touxiang\":\"upload/pingyitoupiao_touxiang1.jpg,upload/pingyitoupiao_touxiang2.jpg,upload/pingyitoupiao_touxiang3.jpg\",\"piaoshu\":2,\"fabushijian\":\"Nov 26, 2025, 9:40:40 PM\",\"fudaozhanghao\":\"115\",\"fudaoxingming\":\"徐梦琪\",\"discussnum\":1,\"addtime\":\"Nov 26, 2025, 9:40:40 PM\"}',6,'0:0:0:0:0:0:0:1'),(16,'2026-04-30 02:42:29','004','新增异议处理','com.yb.controller.YiyichuliController.save()','{\"id\":9,\"biaoti\":\"班级服务标兵投票\",\"xuehao\":\"004\",\"xueshengxingming\":\"陈曦\",\"yuanxi\":\"机械工程学院\",\"banji\":\"机械设计制造及其自动化八班\",\"touxiang\":\"upload/pingyitoupiao_touxiang1.jpg,upload/pingyitoupiao_touxiang2.jpg,upload/pingyitoupiao_touxiang3.jpg\",\"fudaozhanghao\":\"115\",\"fudaoxingming\":\"徐梦琪\",\"shensucailiao\":\"\",\"shensushijian\":\"Apr 30, 2026, 10:42:24 AM\",\"shhf\":\"\"}',22,'0:0:0:0:0:0:0:1'),(17,'2026-04-30 07:24:55','004','新增申请信息','com.yb.controller.ShenqingxinxiController.save()','{\"id\":11,\"yewumingcheng\":\"奖学金\",\"alljine\":0.0,\"wenjianleixing\":\"贫困证明\",\"xuehao\":\"004\",\"xueshengxingming\":\"陈曦\",\"touxiang\":\"upload/xuesheng_touxiang1.jpg\",\"yuanxi\":\"机械工程学院\",\"banji\":\"机械设计制造及其自动化八班\",\"shangchuanwenjian\":\"\",\"shenqingshijian\":\"Apr 30, 2026, 3:24:45 PM\",\"shhf\":\"\"}',20,'0:0:0:0:0:0:0:1'),(18,'2026-04-30 07:42:06','004','新增异议处理','com.yb.controller.YiyichuliController.save()','{\"id\":10,\"biaoti\":\"班级服务标兵投票\",\"xuehao\":\"004\",\"xueshengxingming\":\"陈曦\",\"yuanxi\":\"机械工程学院\",\"banji\":\"机械设计制造及其自动化八班\",\"touxiang\":\"upload/pingyitoupiao_touxiang1.jpg,upload/pingyitoupiao_touxiang2.jpg,upload/pingyitoupiao_touxiang3.jpg\",\"fudaozhanghao\":\"115\",\"fudaoxingming\":\"徐梦琪\",\"shensucailiao\":\"\",\"shensushijian\":\"Apr 30, 2026, 3:42:00 PM\",\"shhf\":\"\"}',107,'0:0:0:0:0:0:0:1'),(19,'2026-04-30 07:53:47','004','新增收藏表','com.yb.controller.StoreupController.add()','{\"id\":1,\"userid\":11,\"refid\":2,\"tablename\":\"yewuxinxi\",\"name\":\"奖学金\",\"picture\":\"upload/yewuxinxi_tupian2.jpg,upload/yewuxinxi_tupian3.jpg,upload/yewuxinxi_tupian4.jpg\",\"type\":\"1\",\"inteltype\":\"奖学金\"}',28,'0:0:0:0:0:0:0:1'),(20,'2026-04-30 07:53:47','004','修改业务信息','com.yb.controller.YewuxinxiController.update()','{\"id\":2,\"yewumingcheng\":\"奖学金\",\"jine\":9136.0,\"suoxuwenjian\":\"\",\"tupian\":\"upload/yewuxinxi_tupian2.jpg,upload/yewuxinxi_tupian3.jpg,upload/yewuxinxi_tupian4.jpg\",\"clicktime\":\"Apr 30, 2026, 3:53:38 PM\",\"storeupnum\":3,\"addtime\":\"Nov 26, 2025, 9:40:40 PM\"}',14,'0:0:0:0:0:0:0:1'),(21,'2026-04-30 07:55:38','004','新增异议处理','com.yb.controller.YiyichuliController.save()','{\"id\":11,\"biaoti\":\"班级服务标兵投票\",\"xuehao\":\"004\",\"xueshengxingming\":\"陈曦\",\"yuanxi\":\"机械工程学院\",\"banji\":\"机械设计制造及其自动化八班\",\"touxiang\":\"upload/pingyitoupiao_touxiang1.jpg,upload/pingyitoupiao_touxiang2.jpg,upload/pingyitoupiao_touxiang3.jpg\",\"fudaozhanghao\":\"115\",\"fudaoxingming\":\"徐梦琪\",\"shensucailiao\":\"\",\"shensushijian\":\"Apr 30, 2026, 3:55:36 PM\",\"shhf\":\"\"}',32,'0:0:0:0:0:0:0:1'),(22,'2026-04-30 07:56:00','115','审核异议处理','com.yb.controller.YiyichuliController.update()','[11]',29,'0:0:0:0:0:0:0:1'),(23,'2026-05-11 00:04:33','admin','删除考试成绩','com.yb.controller.KaoshichengjiController.delete()','[8]',308,'0:0:0:0:0:0:0:1'),(24,'2026-05-12 15:48:11','003','新增申请信息','com.yb.controller.ShenqingxinxiController.save()','{\"id\":12,\"yewumingcheng\":\"奖学金\",\"alljine\":0.0,\"wenjianleixing\":\"贫困证明\",\"xuehao\":\"003\",\"xueshengxingming\":\"王浩\",\"touxiang\":\"upload/xuesheng_touxiang6.jpg\",\"yuanxi\":\"文学院\",\"banji\":\"护理学七班\",\"shangchuanwenjian\":\"upload/1778600889839_885.docx\",\"shenqingshijian\":\"May 12, 2026, 11:47:56 PM\",\"shhf\":\"\"}',34,'0:0:0:0:0:0:0:1'),(25,'2026-05-13 00:16:49','115','审核申请信息','com.yb.controller.ShenqingxinxiController.update()','[11]',32,'0:0:0:0:0:0:0:1'),(26,'2026-05-13 00:32:01','003','新增收藏表','com.yb.controller.StoreupController.add()','{\"id\":2,\"userid\":16,\"refid\":2,\"tablename\":\"yewuxinxi\",\"name\":\"奖学金\",\"picture\":\"upload/yewuxinxi_tupian2.jpg,upload/yewuxinxi_tupian3.jpg,upload/yewuxinxi_tupian4.jpg\",\"type\":\"1\",\"inteltype\":\"奖学金\"}',23,'0:0:0:0:0:0:0:1'),(27,'2026-05-13 00:32:01','003','修改业务信息','com.yb.controller.YewuxinxiController.update()','{\"id\":2,\"yewumingcheng\":\"奖学金\",\"jine\":9136.0,\"suoxuwenjian\":\"\",\"tupian\":\"upload/yewuxinxi_tupian2.jpg,upload/yewuxinxi_tupian3.jpg,upload/yewuxinxi_tupian4.jpg\",\"clicktime\":\"May 13, 2026, 4:31:52 PM\",\"storeupnum\":4,\"addtime\":\"Nov 27, 2025, 5:40:40 AM\"}',18,'0:0:0:0:0:0:0:1'),(28,'2026-05-15 18:14:22','003','修改业务信息','com.yb.controller.YewuxinxiController.update()','{\"id\":2,\"yewumingcheng\":\"助学金\",\"jine\":9136.0,\"suoxuwenjian\":\"upload/1778897660545_958.jpg\",\"tupian\":\"upload/yewuxinxi_tupian2.jpg,upload/yewuxinxi_tupian3.jpg,upload/yewuxinxi_tupian4.jpg\",\"clicktime\":\"May 16, 2026, 10:13:59 AM\",\"storeupnum\":4,\"addtime\":\"Nov 27, 2025, 5:40:40 AM\"}',10,'0:0:0:0:0:0:0:1'),(29,'2026-05-15 18:17:51','003','修改业务信息','com.yb.controller.YewuxinxiController.update()','{\"id\":8,\"yewumingcheng\":\"贫困\",\"jine\":8124.0,\"suoxuwenjian\":\"\",\"tupian\":\"upload/yewuxinxi_tupian8.jpg,upload/yewuxinxi_tupian1.jpg,upload/yewuxinxi_tupian2.jpg\",\"clicktime\":\"May 16, 2026, 10:14:51 AM\",\"storeupnum\":8,\"addtime\":\"Nov 27, 2025, 5:40:40 AM\"}',6,'0:0:0:0:0:0:0:1'),(30,'2026-05-15 18:24:25','admin','删除考试成绩','com.yb.controller.KaoshichengjiController.delete()','[7]',319,'0:0:0:0:0:0:0:1'),(31,'2026-05-15 19:49:17','115','审核异议处理','com.yb.controller.YiyichuliController.update()','[10]',41,'0:0:0:0:0:0:0:1');
/*!40000 ALTER TABLE `syslog` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `systemnotice`
--

LOCK TABLES `systemnotice` WRITE;
/*!40000 ALTER TABLE `systemnotice` DISABLE KEYS */;
INSERT INTO `systemnotice` (`id`, `addtime`, `content`) VALUES (1,'2025-11-26 13:40:40','这是系统公告');
/*!40000 ALTER TABLE `systemnotice` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `token`
--

LOCK TABLES `token` WRITE;
/*!40000 ALTER TABLE `token` DISABLE KEYS */;
INSERT INTO `token` (`id`, `userid`, `username`, `tablename`, `role`, `token`, `addtime`, `expiratedtime`) VALUES (1,1,'admin','users','管理员','w99ajrm0x6lpxhi7c4y845wlv9pbhdrg','2025-11-26 13:43:47','2026-05-15 20:39:18'),(2,38,'1','jiaowu','教务','8xbeil7z1q5qol4vh3xewmrkytjvc1x8','2025-11-26 13:44:17','2025-11-26 14:44:17'),(3,11,'004','xuesheng','学生','qfd2tmdsb7eqdtgra56u9e8g3n9dvon0','2026-04-23 09:55:13','2026-05-01 22:55:16'),(4,21,'115','fudaoyuan','辅导员','0eg0v68wvkcj81834z145h7a41mwbqep','2026-04-23 09:57:05','2026-05-15 20:49:50'),(5,31,'1124','jiaowu','教务','smmi9htqsphwbhd8gnogvbeyr80v4t7u','2026-04-23 09:58:57','2026-05-15 20:49:29'),(6,16,'003','xuesheng','学生','jz1fvzf88ai1sgtd1g288ec7w6mb5ozg','2026-05-02 06:01:11','2026-05-15 20:46:58');
/*!40000 ALTER TABLE `token` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `toupiaoxinxi`
--

LOCK TABLES `toupiaoxinxi` WRITE;
/*!40000 ALTER TABLE `toupiaoxinxi` DISABLE KEYS */;
INSERT INTO `toupiaoxinxi` (`id`, `addtime`, `biaoti`, `xuehao`, `xueshengxingming`, `yuanxi`, `banji`, `touxiang`, `piaoshu`, `toupiaoshijian`, `fudaozhanghao`, `fudaoxingming`, `crossuserid`, `crossrefid`) VALUES (1,'2025-11-26 13:40:40','班级服务标兵投票','004','陈曦','机械工程学院','机械设计制造及其自动化八班','upload/toupiaoxinxi_touxiang1.jpg,upload/toupiaoxinxi_touxiang2.jpg,upload/toupiaoxinxi_touxiang3.jpg',1,'2025-11-26 21:40:40','115','徐梦琪',1,1),(2,'2025-11-26 13:40:40','互助之星投票评议','019','谢敏','土木工程学院','环境工程二十二班','upload/toupiaoxinxi_touxiang2.jpg,upload/toupiaoxinxi_touxiang3.jpg,upload/toupiaoxinxi_touxiang4.jpg',1,'2025-11-26 21:40:40','126','罗欣怡',2,2),(3,'2025-11-26 13:40:40','文体积极分子投票','007','周凯','新闻与传播学院','金融学十班','upload/toupiaoxinxi_touxiang3.jpg,upload/toupiaoxinxi_touxiang4.jpg,upload/toupiaoxinxi_touxiang5.jpg',1,'2025-11-26 21:40:40','128','韩雨桐',3,3),(4,'2025-11-26 13:40:40','创新实践先锋投票','010','孙悦','电子信息工程学院','体育教育二十七班','upload/toupiaoxinxi_touxiang4.jpg,upload/toupiaoxinxi_touxiang5.jpg,upload/toupiaoxinxi_touxiang6.jpg',1,'2025-11-26 21:40:40','116','马子轩',4,4),(5,'2025-11-26 13:40:40','学风标兵评选投票','013','胡琳','工学院','心理学二十四班','upload/toupiaoxinxi_touxiang5.jpg,upload/toupiaoxinxi_touxiang6.jpg,upload/toupiaoxinxi_touxiang7.jpg',1,'2025-11-26 21:40:40','125','何子墨',5,5),(6,'2025-11-26 13:40:40','班级骨干评议投票','003','王浩','文学院','护理学七班','upload/toupiaoxinxi_touxiang6.jpg,upload/toupiaoxinxi_touxiang7.jpg,upload/toupiaoxinxi_touxiang8.jpg',1,'2025-11-26 21:40:40','121','孙雨桐',6,6),(7,'2025-11-26 13:40:40','志愿服务先进投票','020','韩涛','艺术学院','统计学十九班','upload/toupiaoxinxi_touxiang7.jpg,upload/toupiaoxinxi_touxiang8.jpg,upload/toupiaoxinxi_touxiang1.jpg',1,'2025-11-26 21:40:40','122','朱梓涵',7,7),(8,'2025-11-26 13:40:40','文明守纪标兵评选','015','何婷','理学院','软件工程二班','upload/toupiaoxinxi_touxiang8.jpg,upload/toupiaoxinxi_touxiang1.jpg,upload/toupiaoxinxi_touxiang2.jpg',1,'2025-11-26 21:40:40','118','周宇恒',8,8),(9,'2026-04-30 02:38:39','班级服务标兵投票','004','陈曦','机械工程学院','机械设计制造及其自动化八班','upload/pingyitoupiao_touxiang1.jpg,upload/pingyitoupiao_touxiang2.jpg,upload/pingyitoupiao_touxiang3.jpg',1,'2026-04-30 10:38:34','115','徐梦琪',11,1);
/*!40000 ALTER TABLE `toupiaoxinxi` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` (`id`, `add_time`, `username`, `password`, `role`, `image`) VALUES (1,'2025-11-26 13:40:41','admin','admin','管理员','upload/image1.jpg');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `xuesheng`
--

LOCK TABLES `xuesheng` WRITE;
/*!40000 ALTER TABLE `xuesheng` DISABLE KEYS */;
INSERT INTO `xuesheng` (`id`, `addtime`, `xuehao`, `mima`, `xueshengxingming`, `xingbie`, `yuanxi`, `banji`, `touxiang`, `xuefen`, `mobile`, `pquestion`, `panswer`) VALUES (11,'2025-11-26 13:40:40','004','123456','陈曦','男','机械工程学院','机械设计制造及其自动化八班','upload/xuesheng_touxiang1.jpg',28,'13823888881','密保问题1','密保答案1'),(12,'2025-11-26 13:40:40','019','123456','谢敏','女','土木工程学院','环境工程二十二班','upload/xuesheng_touxiang2.jpg',6,'13823888882','密保问题2','密保答案2'),(13,'2025-11-26 13:40:40','007','123456','周凯','男','新闻与传播学院','金融学十班','upload/xuesheng_touxiang3.jpg',15,'13823888883','密保问题3','密保答案3'),(14,'2025-11-26 13:40:40','010','123456','孙悦','男','电子信息工程学院','体育教育二十七班','upload/xuesheng_touxiang4.jpg',11,'13823888884','密保问题4','密保答案4'),(15,'2025-11-26 13:40:40','013','123456','胡琳','男','工学院','心理学二十四班','upload/xuesheng_touxiang5.jpg',17,'13823888885','密保问题5','密保答案5'),(16,'2025-11-26 13:40:40','003','123456','王浩','男','文学院','护理学七班','upload/xuesheng_touxiang6.jpg',9,'13823888886','密保问题6','密保答案6'),(17,'2025-11-26 13:40:40','020','123456','韩涛','男','艺术学院','统计学十九班','upload/xuesheng_touxiang7.jpg',2,'13823888887','密保问题7','密保答案7'),(18,'2025-11-26 13:40:40','015','123456','何婷','男','理学院','软件工程二班','upload/xuesheng_touxiang8.jpg',23,'13823888888','密保问题8','密保答案8');
/*!40000 ALTER TABLE `xuesheng` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `yewuxinxi`
--

LOCK TABLES `yewuxinxi` WRITE;
/*!40000 ALTER TABLE `yewuxinxi` DISABLE KEYS */;
INSERT INTO `yewuxinxi` (`id`, `addtime`, `yewumingcheng`, `jine`, `suoxuwenjian`, `tupian`, `clicktime`, `storeupnum`) VALUES (1,'2025-11-26 13:40:40','奖学金',6219,'','upload/yewuxinxi_tupian1.jpg,upload/yewuxinxi_tupian2.jpg,upload/yewuxinxi_tupian3.jpg','2025-11-26 21:40:40',1),(2,'2025-11-26 13:40:40','助学金',9136,'upload/1778897660545_958.jpg','upload/yewuxinxi_tupian2.jpg,upload/yewuxinxi_tupian3.jpg,upload/yewuxinxi_tupian4.jpg','2026-05-16 03:47:51',4),(3,'2025-11-26 13:40:40','奖学金',9457,'','upload/yewuxinxi_tupian3.jpg,upload/yewuxinxi_tupian4.jpg,upload/yewuxinxi_tupian5.jpg','2025-11-26 21:40:40',3),(4,'2025-11-26 13:40:40','奖学金',8963,'','upload/yewuxinxi_tupian4.jpg,upload/yewuxinxi_tupian5.jpg,upload/yewuxinxi_tupian6.jpg','2025-11-26 21:40:40',4),(5,'2025-11-26 13:40:40','奖学金',8537,'','upload/yewuxinxi_tupian5.jpg,upload/yewuxinxi_tupian6.jpg,upload/yewuxinxi_tupian7.jpg','2025-11-26 21:40:40',5),(6,'2025-11-26 13:40:40','奖学金',5739,'','upload/yewuxinxi_tupian6.jpg,upload/yewuxinxi_tupian7.jpg,upload/yewuxinxi_tupian8.jpg','2025-11-26 21:40:40',6),(7,'2025-11-26 13:40:40','奖学金',7348,'','upload/yewuxinxi_tupian7.jpg,upload/yewuxinxi_tupian8.jpg,upload/yewuxinxi_tupian1.jpg','2026-05-11 07:52:10',7),(8,'2025-11-26 13:40:40','贫困',8124,'','upload/yewuxinxi_tupian8.jpg,upload/yewuxinxi_tupian1.jpg,upload/yewuxinxi_tupian2.jpg','2026-05-16 03:46:58',8);
/*!40000 ALTER TABLE `yewuxinxi` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `yiyichuli`
--

LOCK TABLES `yiyichuli` WRITE;
/*!40000 ALTER TABLE `yiyichuli` DISABLE KEYS */;
INSERT INTO `yiyichuli` (`id`, `addtime`, `biaoti`, `xuehao`, `xueshengxingming`, `yuanxi`, `banji`, `touxiang`, `fudaozhanghao`, `fudaoxingming`, `shensucailiao`, `shensushijian`, `sfsh`, `shhf`) VALUES (1,'2025-11-26 13:40:40','班级篮球赛报名通知','004','陈曦','机械工程学院','机械设计制造及其自动化八班','upload/yiyichuli_touxiang1.jpg,upload/yiyichuli_touxiang2.jpg,upload/yiyichuli_touxiang3.jpg','115','徐梦琪','','2025-11-26 21:40:40','是',''),(2,'2025-11-26 13:40:40','班级通讯录更新通知','019','谢敏','土木工程学院','环境工程二十二班','upload/yiyichuli_touxiang2.jpg,upload/yiyichuli_touxiang3.jpg,upload/yiyichuli_touxiang4.jpg','126','罗欣怡','','2025-11-26 21:40:40','是',''),(3,'2025-11-26 13:40:40','班级奖学金评定通知','007','周凯','新闻与传播学院','金融学十班','upload/yiyichuli_touxiang3.jpg,upload/yiyichuli_touxiang4.jpg,upload/yiyichuli_touxiang5.jpg','128','韩雨桐','','2025-11-26 21:40:40','是',''),(4,'2025-11-26 13:40:40','班级志愿服务招募','010','孙悦','电子信息工程学院','体育教育二十七班','upload/yiyichuli_touxiang4.jpg,upload/yiyichuli_touxiang5.jpg,upload/yiyichuli_touxiang6.jpg','116','马子轩','','2025-11-26 21:40:40','是',''),(5,'2025-11-26 13:40:40','期中复习答疑会','013','胡琳','工学院','心理学二十四班','upload/yiyichuli_touxiang5.jpg,upload/yiyichuli_touxiang6.jpg,upload/yiyichuli_touxiang7.jpg','125','何子墨','','2025-11-26 21:40:40','是',''),(6,'2025-11-26 13:40:40','班级读书分享会','003','王浩','文学院','护理学七班','upload/yiyichuli_touxiang6.jpg,upload/yiyichuli_touxiang7.jpg,upload/yiyichuli_touxiang8.jpg','121','孙雨桐','','2025-11-26 21:40:40','是',''),(7,'2025-11-26 13:40:40','四六级备考经验交流会','020','韩涛','艺术学院','统计学十九班','upload/yiyichuli_touxiang7.jpg,upload/yiyichuli_touxiang8.jpg,upload/yiyichuli_touxiang1.jpg','122','朱梓涵','','2025-11-26 21:40:40','是',''),(8,'2025-11-26 13:40:40','宿舍文化节作品征集','015','何婷','理学院','软件工程二班','upload/yiyichuli_touxiang8.jpg,upload/yiyichuli_touxiang1.jpg,upload/yiyichuli_touxiang2.jpg','118','周宇恒','','2025-11-26 21:40:40','是',''),(9,'2026-04-30 02:42:28','班级服务标兵投票','004','陈曦','机械工程学院','机械设计制造及其自动化八班','upload/pingyitoupiao_touxiang1.jpg,upload/pingyitoupiao_touxiang2.jpg,upload/pingyitoupiao_touxiang3.jpg','115','徐梦琪','','2026-04-30 10:42:24','待审核',''),(10,'2026-04-30 07:42:05','班级服务标兵投票','004','陈曦','机械工程学院','机械设计制造及其自动化八班','upload/pingyitoupiao_touxiang1.jpg,upload/pingyitoupiao_touxiang2.jpg,upload/pingyitoupiao_touxiang3.jpg','115','徐梦琪','','2026-04-30 15:42:00','是','1'),(11,'2026-04-30 07:55:38','班级服务标兵投票','004','陈曦','机械工程学院','机械设计制造及其自动化八班','upload/pingyitoupiao_touxiang1.jpg,upload/pingyitoupiao_touxiang2.jpg,upload/pingyitoupiao_touxiang3.jpg','115','徐梦琪','','2026-04-30 15:55:36','是','1');
/*!40000 ALTER TABLE `yiyichuli` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `yiyixinxi`
--

LOCK TABLES `yiyixinxi` WRITE;
/*!40000 ALTER TABLE `yiyixinxi` DISABLE KEYS */;
INSERT INTO `yiyixinxi` (`id`, `addtime`, `biaoti`, `xuehao`, `xueshengxingming`, `yuanxi`, `banji`, `touxiang`, `fudaozhanghao`, `fudaoxingming`, `shensucailiao`, `shensushijian`, `sfsh`, `shhf`) VALUES (1,'2025-11-26 13:40:40','班级篮球赛报名通知','004','陈曦','机械工程学院','机械设计制造及其自动化八班','upload/yiyixinxi_touxiang1.jpg,upload/yiyixinxi_touxiang2.jpg,upload/yiyixinxi_touxiang3.jpg','115','徐梦琪','','2025-11-26 21:40:40','是',''),(2,'2025-11-26 13:40:40','班级通讯录更新通知','019','谢敏','土木工程学院','环境工程二十二班','upload/yiyixinxi_touxiang2.jpg,upload/yiyixinxi_touxiang3.jpg,upload/yiyixinxi_touxiang4.jpg','126','罗欣怡','','2025-11-26 21:40:40','是',''),(3,'2025-11-26 13:40:40','班级奖学金评定通知','007','周凯','新闻与传播学院','金融学十班','upload/yiyixinxi_touxiang3.jpg,upload/yiyixinxi_touxiang4.jpg,upload/yiyixinxi_touxiang5.jpg','128','韩雨桐','','2025-11-26 21:40:40','是',''),(4,'2025-11-26 13:40:40','班级志愿服务招募','010','孙悦','电子信息工程学院','体育教育二十七班','upload/yiyixinxi_touxiang4.jpg,upload/yiyixinxi_touxiang5.jpg,upload/yiyixinxi_touxiang6.jpg','116','马子轩','','2025-11-26 21:40:40','是',''),(5,'2025-11-26 13:40:40','期中复习答疑会','013','胡琳','工学院','心理学二十四班','upload/yiyixinxi_touxiang5.jpg,upload/yiyixinxi_touxiang6.jpg,upload/yiyixinxi_touxiang7.jpg','125','何子墨','','2025-11-26 21:40:40','是',''),(6,'2025-11-26 13:40:40','班级读书分享会','003','王浩','文学院','护理学七班','upload/yiyixinxi_touxiang6.jpg,upload/yiyixinxi_touxiang7.jpg,upload/yiyixinxi_touxiang8.jpg','121','孙雨桐','','2025-11-26 21:40:40','是',''),(7,'2025-11-26 13:40:40','四六级备考经验交流会','020','韩涛','艺术学院','统计学十九班','upload/yiyixinxi_touxiang7.jpg,upload/yiyixinxi_touxiang8.jpg,upload/yiyixinxi_touxiang1.jpg','122','朱梓涵','','2025-11-26 21:40:40','是',''),(8,'2025-11-26 13:40:40','宿舍文化节作品征集','015','何婷','理学院','软件工程二班','upload/yiyixinxi_touxiang8.jpg,upload/yiyixinxi_touxiang1.jpg,upload/yiyixinxi_touxiang2.jpg','118','周宇恒','','2025-11-26 21:40:40','是',''),(9,'2026-04-27 05:09:19','班级篮球赛报名通知','004','陈曦','机械工程学院','机械设计制造及其自动化八班','upload/yiyichuli_touxiang1.jpg,upload/yiyichuli_touxiang2.jpg,upload/yiyichuli_touxiang3.jpg','115','徐梦琪','','2025-11-26 21:40:40','是','1');
/*!40000 ALTER TABLE `yiyixinxi` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `yuanxixinxi`
--

LOCK TABLES `yuanxixinxi` WRITE;
/*!40000 ALTER TABLE `yuanxixinxi` DISABLE KEYS */;
INSERT INTO `yuanxixinxi` (`id`, `addtime`, `yuanxi`) VALUES (1,'2025-11-26 13:40:40','机械工程学院'),(2,'2025-11-26 13:40:40','土木工程学院'),(3,'2025-11-26 13:40:40','新闻与传播学院'),(4,'2025-11-26 13:40:40','电子信息工程学院'),(5,'2025-11-26 13:40:40','工学院'),(6,'2025-11-26 13:40:40','文学院'),(7,'2025-11-26 13:40:40','艺术学院'),(8,'2025-11-26 13:40:40','理学院');
/*!40000 ALTER TABLE `yuanxixinxi` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `zonghepaiming`
--

LOCK TABLES `zonghepaiming` WRITE;
/*!40000 ALTER TABLE `zonghepaiming` DISABLE KEYS */;
INSERT INTO `zonghepaiming` (`id`, `addtime`, `xuehao`, `xueshengxingming`, `yuanxi`, `banji`, `xuefen`, `chengji`, `paiming`, `touxiang`, `fudaozhanghao`, `fudaoxingming`) VALUES (1,'2025-11-26 13:40:40','004','陈曦','机械工程学院','机械设计制造及其自动化八班',28,28,28,'upload/zonghepaiming_touxiang1.jpg,upload/zonghepaiming_touxiang2.jpg,upload/zonghepaiming_touxiang3.jpg','115','徐梦琪'),(2,'2025-11-26 13:40:40','019','谢敏','土木工程学院','环境工程二十二班',6,6,6,'upload/zonghepaiming_touxiang2.jpg,upload/zonghepaiming_touxiang3.jpg,upload/zonghepaiming_touxiang4.jpg','126','罗欣怡'),(3,'2025-11-26 13:40:40','007','周凯','新闻与传播学院','金融学十班',15,15,15,'upload/zonghepaiming_touxiang3.jpg,upload/zonghepaiming_touxiang4.jpg,upload/zonghepaiming_touxiang5.jpg','128','韩雨桐'),(4,'2025-11-26 13:40:40','010','孙悦','电子信息工程学院','体育教育二十七班',11,11,11,'upload/zonghepaiming_touxiang4.jpg,upload/zonghepaiming_touxiang5.jpg,upload/zonghepaiming_touxiang6.jpg','116','马子轩'),(5,'2025-11-26 13:40:40','013','胡琳','工学院','心理学二十四班',17,17,17,'upload/zonghepaiming_touxiang5.jpg,upload/zonghepaiming_touxiang6.jpg,upload/zonghepaiming_touxiang7.jpg','125','何子墨'),(6,'2025-11-26 13:40:40','003','王浩','文学院','护理学七班',9,9,9,'upload/zonghepaiming_touxiang6.jpg,upload/zonghepaiming_touxiang7.jpg,upload/zonghepaiming_touxiang8.jpg','121','孙雨桐'),(7,'2025-11-26 13:40:40','020','韩涛','艺术学院','统计学十九班',2,2,2,'upload/zonghepaiming_touxiang7.jpg,upload/zonghepaiming_touxiang8.jpg,upload/zonghepaiming_touxiang1.jpg','122','朱梓涵'),(8,'2025-11-26 13:40:40','015','何婷','理学院','软件工程二班',23,23,23,'upload/zonghepaiming_touxiang8.jpg,upload/zonghepaiming_touxiang1.jpg,upload/zonghepaiming_touxiang2.jpg','118','周宇恒');
/*!40000 ALTER TABLE `zonghepaiming` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-05-16 15:20:38
