-- 聊天记忆表 - AI对话历史持久化
CREATE TABLE IF NOT EXISTS `chat_memory` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
    `session_id` varchar(64) NOT NULL COMMENT '会话ID(UUID)',
    `user_id` bigint(20) NOT NULL COMMENT '用户ID',
    `user_role` varchar(30) DEFAULT NULL COMMENT '用户角色: student/counselor/academic_affairs/admin',
    `role` varchar(20) NOT NULL COMMENT '消息角色: user/assistant/system/tool',
    `content` text NOT NULL COMMENT '消息内容',
    `tool_name` varchar(50) DEFAULT NULL COMMENT '工具名称(仅tool角色)',
    `created_at` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_session_id` (`session_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI聊天记忆';
