-- 修复系统公告 id=1 字段错位，并确保顶部滚动公告为全员可见
UPDATE `systemnotice` SET
  `title` = '系统公告',
  `content` = '欢迎使用奖助学金管理系统。请及时关注系统通知，按时提交并跟进奖助学金申请。',
  `target_role` = 'all',
  `target_user_id` = NULL,
  `publisher_id` = NULL,
  `publish_date` = `add_time`,
  `status` = 'active',
  `is_read` = 0
WHERE `id` = 1;
