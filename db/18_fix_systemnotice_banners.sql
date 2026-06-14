-- 修复 id=1 默认公告文案，并确保其为全员滚动公告
-- 执行前必须指定 utf8mb4，否则中文会乱码：
--   mysql --default-character-set=utf8mb4 ... < db/18_fix_systemnotice_banners.sql

SET NAMES utf8mb4;

UPDATE `systemnotice` SET
  `title` = '系统公告',
  `content` = '欢迎使用奖助学金管理系统。请及时关注系统通知，按时提交并跟进奖助学金申请。',
  `target_role` = 'all',
  `target_user_id` = NULL,
  `status` = 'active'
WHERE `id` = 1;
