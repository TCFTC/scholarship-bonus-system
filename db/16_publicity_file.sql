-- 公示期：公示文件（可在线查看、下载）
USE `springboot3w7p13w26`;

ALTER TABLE `publicity_period`
  ADD COLUMN `publicity_file` varchar(500) DEFAULT NULL COMMENT '公示文件存储路径（upload/xxx）' AFTER `remark`,
  ADD COLUMN `publicity_file_name` varchar(200) DEFAULT NULL COMMENT '公示文件原始文件名' AFTER `publicity_file`;
