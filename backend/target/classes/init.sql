-- MySQL建表脚本 - meotask项目

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS meotask DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE meotask;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 目标表
CREATE TABLE IF NOT EXISTS goals (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    description VARCHAR(1000) DEFAULT '',
    start_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    end_date DATETIME DEFAULT NULL,
    user_id BIGINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 任务表
CREATE TABLE IF NOT EXISTS tasks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    description VARCHAR(500) DEFAULT '',
    scheduled_time DATETIME DEFAULT NULL,
    completed_time DATETIME DEFAULT NULL,
    deadline DATETIME DEFAULT NULL,
    status ENUM('PENDING', 'COMPLETED') NOT NULL DEFAULT 'PENDING',
    user_id BIGINT NOT NULL DEFAULT 0,
    goal_id BIGINT DEFAULT NULL,
    parent_task_id BIGINT DEFAULT NULL,
    -- 多父任务依赖，逗号分隔存储父任务ID，例如 "1,3,5"
    parent_task_ids VARCHAR(255) DEFAULT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_goal_id (goal_id),
    INDEX idx_status (status),
    INDEX idx_scheduled_time (scheduled_time),
    INDEX idx_deadline (deadline),
    INDEX idx_parent_task_id (parent_task_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 文章表
CREATE TABLE IF NOT EXISTS articles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    content LONGTEXT DEFAULT '',
    task_id BIGINT DEFAULT NULL,
    user_id BIGINT DEFAULT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_task_id (task_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 文章分块表
CREATE TABLE IF NOT EXISTS chunks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    chunk_index INT NOT NULL DEFAULT 0,
    content LONGTEXT NOT NULL,
    chunk_hash VARCHAR(255) DEFAULT '',
    total_chunks INT NOT NULL DEFAULT 0,
    article_id BIGINT NOT NULL DEFAULT 0,
    segment_status VARCHAR(20) NOT NULL DEFAULT 'COMPLETED', -- 预留分割状态
    vector_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',    -- 向量化状态：PENDING/PROCESSING/COMPLETED/FAILED
    keywords VARCHAR(512) DEFAULT '',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT NULL,
    INDEX idx_article_id (article_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 文章模型配置表（文章级分块与模型绑定配置）
CREATE TABLE IF NOT EXISTS article_model_configs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    article_id BIGINT NOT NULL,
    segment_strategy VARCHAR(32) NOT NULL DEFAULT 'SEMANTIC',
    fixed_token_size INT NOT NULL DEFAULT 512,
    semantic_model_id BIGINT DEFAULT NULL COMMENT '用于语义分割的模型ID，关联 semantic_models.id',
    embedding_model_id BIGINT DEFAULT NULL COMMENT '用于向量化的模型ID，关联 semantic_models.id',
    meta_json JSON DEFAULT NULL COMMENT '额外元信息（可选）',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_article_id (article_id),
    INDEX idx_article_id (article_id),
    INDEX idx_semantic_model_id (semantic_model_id),
    INDEX idx_embedding_model_id (embedding_model_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 上传文件表
CREATE TABLE IF NOT EXISTS upload_files (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_id BIGINT DEFAULT NULL,
    article_id BIGINT DEFAULT NULL,
    file_identifier VARCHAR(100) NOT NULL UNIQUE,
    file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(100) DEFAULT '',
    file_size BIGINT NOT NULL DEFAULT 0,
    file_hash VARCHAR(255) DEFAULT '',
    total_chunks INT NOT NULL DEFAULT 0,
    uploaded_chunks INT NOT NULL DEFAULT 0,
    is_completed BOOLEAN NOT NULL DEFAULT FALSE,
    storage_path VARCHAR(255) NOT NULL DEFAULT '',
    status VARCHAR(20) DEFAULT 'uploaded',
    vectorization_status VARCHAR(20) DEFAULT 'pending',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_file_identifier (file_identifier)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 向量化本地消息表（用于记录MQ发送与重试状态）
CREATE TABLE IF NOT EXISTS vectorization_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    upload_file_id BIGINT NOT NULL,
    article_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SENT', -- SENT / RETRYING / SUCCESS / FAILED
    retry_count INT NOT NULL DEFAULT 0,
    last_retry_time DATETIME DEFAULT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_article_id (article_id),
    INDEX idx_upload_file_id (upload_file_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 中间件配置表（统一管理 Milvus / Nacos / RabbitMQ / Elasticsearch 等配置）
CREATE TABLE IF NOT EXISTS middleware_configs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(100) NOT NULL,
    config_value VARCHAR(255) NOT NULL,
    category VARCHAR(50) NOT NULL,
    description VARCHAR(255) DEFAULT '',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 预置默认中间件配置（localhost）
INSERT IGNORE INTO middleware_configs (config_key, config_value, category, description) VALUES
('milvus.uri', 'http://localhost:19530', 'milvus', 'Milvus 连接 URI'),
('nacos.server-addr', 'localhost:8848', 'nacos', 'Nacos 服务地址'),
('rabbitmq.host', 'localhost', 'rabbitmq', 'RabbitMQ 主机名'),
('rabbitmq.port', '5672', 'rabbitmq', 'RabbitMQ 端口'),
('rabbitmq.username', 'guest', 'rabbitmq', 'RabbitMQ 用户名'),
('rabbitmq.password', 'guest', 'rabbitmq', 'RabbitMQ 密码'),
('rabbitmq.virtual-host', '/', 'rabbitmq', 'RabbitMQ 虚拟主机'),
('elasticsearch.host', 'http://localhost:9200', 'elasticsearch', 'Elasticsearch 地址');

-- 语义模型表
CREATE TABLE IF NOT EXISTS semantic_models (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE,
    model_type VARCHAR(50) NOT NULL COMMENT '模型类型: sentence-transformers, openai, huggingface等',
    model_name VARCHAR(200) NOT NULL COMMENT '具体模型名称',
    endpoint_url VARCHAR(500) COMMENT 'API端点URL',
    api_key VARCHAR(1000) COMMENT 'API密钥（加密存储）',
    dimensions INT COMMENT '向量维度',
    status ENUM('active', 'inactive', 'error') NOT NULL DEFAULT 'inactive',
    description VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_used_at DATETIME,
    INDEX idx_status (status),
    INDEX idx_model_type (model_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 插入默认语义模型
INSERT IGNORE INTO semantic_models (name, model_type, model_name, dimensions, status, description) VALUES
('默认本地语义模型', 'sentence-transformers', 'all-MiniLM-L6-v2', 384, 'active', '默认本地语义分割与嵌入模型，基于sentence-transformers'),
('OpenAI Ada 嵌入', 'openai', 'text-embedding-ada-002', 1536, 'inactive', 'OpenAI Ada嵌入模型，需要配置API密钥');

-- 示例：为文章ID=1 配置默认模型（若后续存在该文章）
INSERT IGNORE INTO article_model_configs (
    article_id, segment_strategy, fixed_token_size,
    semantic_model_id, embedding_model_id, meta_json
) VALUES (
    1, 'SEMANTIC', 512,
    (SELECT id FROM semantic_models WHERE name = '默认本地语义模型' LIMIT 1),
    (SELECT id FROM semantic_models WHERE name = '默认本地语义模型' LIMIT 1),
    JSON_OBJECT('note', '示例文章配置')
);

-- 插入示例数据（可选）
-- INSERT INTO users (username, email, password) VALUES
-- ('admin', 'admin@example.com', '$2a$10$e6eBm4F1I7e6eBm4F1I7e6eBm4F1I7e6eBm4F1I7e6eBm4F1I7e6eBm4F1I7');