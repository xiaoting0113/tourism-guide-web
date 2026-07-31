-- 景点表新增字段
ALTER TABLE destination
    ADD COLUMN ticket_info VARCHAR(255) COMMENT '门票信息',
    ADD COLUMN transportation VARCHAR(500) COMMENT '交通方式',
    ADD COLUMN tips VARCHAR(500) COMMENT '游玩贴士';

-- 美食推荐表
CREATE TABLE IF NOT EXISTS food_recommend (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    destination_id BIGINT NOT NULL COMMENT '关联景点ID',
    name VARCHAR(100) NOT NULL COMMENT '名称',
    description VARCHAR(500) COMMENT '描述',
    price_range VARCHAR(50) COMMENT '人均价格',
    image_url VARCHAR(500) COMMENT '图片URL',
    address VARCHAR(200) COMMENT '地址',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_destination (destination_id)
);

-- 住宿推荐表
CREATE TABLE IF NOT EXISTS accommodation_recommend (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    destination_id BIGINT NOT NULL COMMENT '关联景点ID',
    name VARCHAR(100) NOT NULL COMMENT '名称',
    description VARCHAR(500) COMMENT '描述',
    price_range VARCHAR(50) COMMENT '价格区间',
    image_url VARCHAR(500) COMMENT '图片URL',
    address VARCHAR(200) COMMENT '地址',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_destination (destination_id)
);
