-- 故事平台数据库脚本

-- 创建用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码（加密存储）',
  `email` varchar(100) NOT NULL COMMENT '邮箱',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_email` (`email`),
  INDEX `idx_created_time` (`created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 修改故事表，添加user_id字段
ALTER TABLE `story`
ADD COLUMN `user_id` bigint(20) DEFAULT NULL COMMENT '用户ID',
ADD CONSTRAINT `fk_story_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
ADD INDEX `idx_user_id` (`user_id`);

-- 插入测试用户数据（密码为123456的MD5加密）
INSERT INTO `user` (`username`, `password`, `email`, `created_time`) VALUES
('testuser', 'e10adc3949ba59abbe56e057f20f883e', 'test@example.com', CURRENT_TIMESTAMP);

-- 查询用户表数据
SELECT * FROM `user`;

-- 查询故事表数据，包含用户关联信息
SELECT s.*, u.username FROM `story` s LEFT JOIN `user` u ON s.user_id = u.id;