-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS story_platform CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE story_platform;

-- 创建故事表
CREATE TABLE IF NOT EXISTS story (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '故事ID',
    title VARCHAR(255) NOT NULL COMMENT '故事标题',
    content TEXT NOT NULL COMMENT '故事内容',
    summary VARCHAR(500) COMMENT '故事摘要',
    cover_image VARCHAR(255) COMMENT '封面图片路径',
    audio_url VARCHAR(255) COMMENT '音频文件路径',
    created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_created_time (created_time)
17| ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='儿童故事表';

-- 如果表已存在，添加audio_url字段（兼容已有数据）
ALTER TABLE story ADD COLUMN IF NOT EXISTS audio_url VARCHAR(255) COMMENT '音频文件路径';