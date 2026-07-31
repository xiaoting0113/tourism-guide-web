-- ============================================
-- 旅游指南网 数据库初始化脚本
-- 数据库名: tourism_db
-- ============================================

CREATE DATABASE IF NOT EXISTS tourism_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tourism_db;

-- ==================== 用户权限表 ====================

DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码(MD5加密)',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    `role_type` VARCHAR(20) NOT NULL DEFAULT 'TOURIST' COMMENT '角色: TOURIST/GUIDE/MERCHANT/ADMIN',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-待审核 1-正常 2-禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_role_type` (`role_type`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `role_name` VARCHAR(50) NOT NULL,
    `role_code` VARCHAR(50) NOT NULL,
    `description` VARCHAR(200) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `role_id` BIGINT NOT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `perm_name` VARCHAR(50) NOT NULL,
    `perm_code` VARCHAR(50) NOT NULL,
    `perm_url` VARCHAR(200) DEFAULT NULL,
    `parent_id` BIGINT DEFAULT 0,
    `sort_order` INT DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

DROP TABLE IF EXISTS `sys_role_permission`;
CREATE TABLE `sys_role_permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `role_id` BIGINT NOT NULL,
    `perm_id` BIGINT NOT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- ==================== 目的地景点表 ====================

DROP TABLE IF EXISTS `destination_category`;
CREATE TABLE `destination_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `sort_order` INT DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景点分类表';

DROP TABLE IF EXISTS `destination`;
CREATE TABLE `destination` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL COMMENT '景点名称',
    `description` TEXT COMMENT '景点描述',
    `province` VARCHAR(50) DEFAULT NULL COMMENT '省份',
    `city` VARCHAR(50) DEFAULT NULL COMMENT '城市',
    `address` VARCHAR(300) DEFAULT NULL COMMENT '详细地址',
    `longitude` DECIMAL(10,6) DEFAULT NULL COMMENT '经度',
    `latitude` DECIMAL(10,6) DEFAULT NULL COMMENT '纬度',
    `category_id` BIGINT DEFAULT NULL COMMENT '分类ID',
    `theme_ids` VARCHAR(100) DEFAULT NULL COMMENT '主题ID列表(逗号分隔)',
    `season_ids` VARCHAR(100) DEFAULT NULL COMMENT '适宜季节ID列表(逗号分隔)',
    `image_url` VARCHAR(500) DEFAULT NULL COMMENT '图片URL',
    `price_range` VARCHAR(50) DEFAULT NULL COMMENT '价格区间',
    `open_time` VARCHAR(100) DEFAULT NULL COMMENT '开放时间',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-下架 1-上架',
    `view_count` INT DEFAULT 0 COMMENT '浏览量',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_province` (`province`),
    KEY `idx_city` (`city`),
    KEY `idx_category` (`category_id`),
    FULLTEXT KEY `ft_name_desc` (`name`, `description`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景点表';

-- ==================== 攻略社区表 ====================

DROP TABLE IF EXISTS `guide`;
CREATE TABLE `guide` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '作者ID',
    `title` VARCHAR(200) NOT NULL COMMENT '标题',
    `content` TEXT COMMENT '正文',
    `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '封面图',
    `destination_id` BIGINT DEFAULT NULL COMMENT '关联景点',
    `tags` VARCHAR(200) DEFAULT NULL COMMENT '标签(逗号分隔)',
    `status` TINYINT DEFAULT 1 COMMENT '0-草稿 1-发布 2-审核中',
    `view_count` INT DEFAULT 0,
    `like_count` INT DEFAULT 0,
    `collect_count` INT DEFAULT 0,
    `comment_count` INT DEFAULT 0,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_destination` (`destination_id`),
    KEY `idx_status` (`status`),
    FULLTEXT KEY `ft_title_content` (`title`, `content`, `tags`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='攻略表';

DROP TABLE IF EXISTS `guide_comment`;
CREATE TABLE `guide_comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `guide_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `content` TEXT NOT NULL,
    `parent_id` BIGINT DEFAULT 0 COMMENT '父评论ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_guide_id` (`guide_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='攻略评论表';

DROP TABLE IF EXISTS `guide_like`;
CREATE TABLE `guide_like` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `guide_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_guide_user` (`guide_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='攻略点赞表';

DROP TABLE IF EXISTS `guide_collect`;
CREATE TABLE `guide_collect` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `guide_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_guide_user` (`guide_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='攻略收藏表';

-- ==================== 行程规划表 ====================

DROP TABLE IF EXISTS `travel_plan`;
CREATE TABLE `travel_plan` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `title` VARCHAR(200) NOT NULL,
    `days` INT DEFAULT 1 COMMENT '天数',
    `preferences` VARCHAR(100) DEFAULT NULL COMMENT '偏好: NATURE/HISTORY/FOOD/ADVENTURE/RELAX',
    `start_date` DATE DEFAULT NULL,
    `end_date` DATE DEFAULT NULL,
    `is_public` TINYINT DEFAULT 0 COMMENT '是否公开: 0-否 1-是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='行程表';

DROP TABLE IF EXISTS `plan_detail`;
CREATE TABLE `plan_detail` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `plan_id` BIGINT NOT NULL,
    `destination_id` BIGINT DEFAULT NULL,
    `day_number` INT DEFAULT 1 COMMENT '第几天',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '说明',
    `tip` VARCHAR(300) DEFAULT NULL COMMENT '小贴士',
    PRIMARY KEY (`id`),
    KEY `idx_plan_id` (`plan_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='行程详情表';

-- ==================== 订单交易表 ====================

DROP TABLE IF EXISTS `guide_service`;
CREATE TABLE `guide_service` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '向导ID',
    `destination_id` BIGINT DEFAULT NULL COMMENT '关联景点',
    `service_type` VARCHAR(50) DEFAULT NULL COMMENT '服务类型',
    `title` VARCHAR(200) NOT NULL,
    `description` TEXT,
    `price` DECIMAL(10,2) NOT NULL COMMENT '价格/人',
    `duration_hours` INT DEFAULT NULL COMMENT '时长(小时)',
    `max_people` INT DEFAULT 10 COMMENT '最大人数',
    `booked_count` INT DEFAULT 0 COMMENT '已预约数',
    `status` TINYINT DEFAULT 1 COMMENT '0-下架 1-上架',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_destination` (`destination_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='向导服务表';

DROP TABLE IF EXISTS `guide_booking`;
CREATE TABLE `guide_booking` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `service_id` BIGINT NOT NULL,
    `tourist_id` BIGINT NOT NULL COMMENT '游客ID',
    `booking_date` DATE NOT NULL,
    `people_count` INT DEFAULT 1,
    `total_price` DECIMAL(10,2) NOT NULL,
    `contact_name` VARCHAR(50) DEFAULT NULL,
    `contact_phone` VARCHAR(20) DEFAULT NULL,
    `remark` VARCHAR(500) DEFAULT NULL,
    `status` TINYINT DEFAULT 0 COMMENT '0-待支付 1-已支付 2-进行中 3-已完成 4-已取消',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_service_id` (`service_id`),
    KEY `idx_tourist_id` (`tourist_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='向导预约表';

DROP TABLE IF EXISTS `product`;
CREATE TABLE `product` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `merchant_id` BIGINT NOT NULL COMMENT '商家ID',
    `name` VARCHAR(200) NOT NULL,
    `description` TEXT,
    `price` DECIMAL(10,2) NOT NULL,
    `stock` INT DEFAULT 0,
    `image_url` VARCHAR(500) DEFAULT NULL,
    `category` VARCHAR(50) DEFAULT NULL COMMENT '商品分类',
    `status` TINYINT DEFAULT 1 COMMENT '0-下架 1-上架',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_merchant_id` (`merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

DROP TABLE IF EXISTS `product_order`;
CREATE TABLE `product_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `product_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `quantity` INT DEFAULT 1,
    `total_price` DECIMAL(10,2) NOT NULL,
    `receiver_name` VARCHAR(50) DEFAULT NULL,
    `receiver_phone` VARCHAR(20) DEFAULT NULL,
    `receiver_address` VARCHAR(300) DEFAULT NULL,
    `status` TINYINT DEFAULT 0 COMMENT '0-待支付 1-已支付 2-已发货 3-已完成 4-已取消',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品订单表';

-- ==================== 评价表 ====================

DROP TABLE IF EXISTS `review`;
CREATE TABLE `review` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `target_type` VARCHAR(30) NOT NULL COMMENT '目标类型: DESTINATION/GUIDE/GUIDE_SERVICE/PRODUCT',
    `target_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `rating` TINYINT DEFAULT 5 COMMENT '评分 1-5',
    `content` TEXT COMMENT '评价内容',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_target` (`target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- ==================== 浏览记录表 ====================

DROP TABLE IF EXISTS `browse_history`;
CREATE TABLE `browse_history` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `destination_id` BIGINT NOT NULL,
    `browse_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_destination` (`destination_id`),
    KEY `idx_user_time` (`user_id`, `browse_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='浏览记录表';

-- ==================== 消息通知表 ====================

DROP TABLE IF EXISTS `message`;
CREATE TABLE `message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `title` VARCHAR(200) NOT NULL,
    `content` TEXT,
    `is_read` TINYINT DEFAULT 0,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';

-- ==================== 日志表 ====================

DROP TABLE IF EXISTS `sms_log`;
CREATE TABLE `sms_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `phone` VARCHAR(20) DEFAULT NULL,
    `content` VARCHAR(500) DEFAULT NULL,
    `result` VARCHAR(100) DEFAULT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='短信日志表';

DROP TABLE IF EXISTS `pay_record`;
CREATE TABLE `pay_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `order_type` VARCHAR(30) NOT NULL COMMENT 'GUIDE_BOOKING / PRODUCT_ORDER',
    `order_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `amount` DECIMAL(10,2) NOT NULL,
    `pay_method` VARCHAR(20) DEFAULT 'ALIPAY',
    `trade_no` VARCHAR(100) DEFAULT NULL COMMENT '支付宝交易号',
    `status` TINYINT DEFAULT 0 COMMENT '0-待支付 1-成功 2-失败',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_order` (`order_type`, `order_id`),
    KEY `idx_trade_no` (`trade_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

-- ============================================
-- 初始化数据
-- ============================================

-- 角色数据
INSERT INTO `sys_role` (`role_name`, `role_code`, `description`) VALUES
('管理员', 'ADMIN', '系统管理员，拥有所有权限'),
('向导', 'GUIDE', '旅游向导，可发布服务和攻略'),
('商家', 'MERCHANT', '商家，可发布商品'),
('游客', 'TOURIST', '普通游客用户');

-- 权限数据
INSERT INTO `sys_permission` (`perm_name`, `perm_code`, `perm_url`, `parent_id`, `sort_order`) VALUES
('用户管理', 'user:manage', '/api/admin/users/**', 0, 1),
('内容管理', 'content:manage', '/api/admin/guides/**', 0, 2),
('订单管理', 'order:manage', '/api/admin/bookings/**', 0, 3),
('景点管理', 'destination:manage', '/api/admin/destination/**', 0, 4),
('数据面板', 'dashboard:view', '/api/admin/dashboard', 0, 5);

-- 角色-权限关联
INSERT INTO `sys_role_permission` (`role_id`, `perm_id`) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5);

-- 测试用户（密码均为 123456 的MD5: e10adc3949ba59abbe56e057f20f883e）
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `phone`, `email`, `role_type`, `status`) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', '13800000001', 'admin@test.com', 'ADMIN', 1),
('guide01', 'e10adc3949ba59abbe56e057f20f883e', '资深向导阿明', '13800000002', 'guide01@test.com', 'GUIDE', 1),
('guide02', 'e10adc3949ba59abbe56e057f20f883e', '旅行达人小红', '13800000003', 'guide02@test.com', 'GUIDE', 1),
('merchant01', 'e10adc3949ba59abbe56e057f20f883e', '旅游特产店', '13800000004', 'shop@test.com', 'MERCHANT', 1),
('tourist01', 'e10adc3949ba59abbe56e057f20f883e', '旅行者小明', '13800000005', 'user@test.com', 'TOURIST', 1);

-- 用户-角色关联
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 1), (2, 2), (3, 2), (4, 3), (5, 4);

-- 景点分类
INSERT INTO `destination_category` (`name`, `sort_order`) VALUES
('自然风光', 1),
('人文历史', 2),
('主题乐园', 3),
('美食街区', 4),
('宗教场所', 5),
('博物馆', 6),
('古镇古村', 7),
('海滩海岛', 8),
('山岳峡谷', 9);

-- 测试景点数据
INSERT INTO `destination` (`name`, `description`, `province`, `city`, `address`, `longitude`, `latitude`, `category_id`, `theme_ids`, `season_ids`, `image_url`, `price_range`, `open_time`, `view_count`) VALUES
('故宫博物院', '北京故宫是中国明清两代的皇家宫殿，旧称紫禁城，位于北京中轴线的中心。占地面积72万平方米，建筑面积约15万平方米，有大小宫殿七十多座，房屋九千余间。', '北京', '北京', '北京市东城区景山前街4号', 116.397026, 39.917838, 2, ',1,2,', ',1,2,3,4,', 'https://example.com/gugong.jpg', '旺季60元/淡季40元', '08:30-17:00(旺季);08:30-16:30(淡季)', 5800),
('西湖', '杭州西湖是中国大陆主要的观赏性淡水湖泊之一，也是现今《世界遗产名录》中少数几个湖泊类文化遗产之一。西湖三面环山，面积约6.39平方千米，有100多处公园景点。', '浙江', '杭州', '浙江省杭州市西湖区', 120.146484, 30.261776, 1, ',1,3,', ',2,3,', 'https://example.com/xihu.jpg', '免费', '全天开放', 4800),
('兵马俑博物馆', '秦始皇兵马俑博物馆位于陕西省西安市临潼区，是中国最大的古代军事博物馆。兵马俑是秦始皇陵的陪葬坑，被誉为"世界第八大奇迹"。', '陕西', '西安', '陕西省西安市临潼区秦陵北路', 109.279949, 34.385271, 6, ',2,', ',3,4,', 'https://example.com/bingmayong.jpg', '120元', '08:30-18:00', 4300),
('张家界国家森林公园', '张家界国家森林公园是中国第一个国家森林公园，以独特的石英砂岩峰林地貌著称，是电影《阿凡达》取景地。', '湖南', '张家界', '湖南省张家界市武陵源区', 110.479515, 29.345473, 9, ',1,4,', ',2,3,4,', 'https://example.com/zjj.jpg', '248元(四日有效)', '07:00-18:00', 3900),
('三亚亚龙湾', '亚龙湾位于三亚市东南28公里处，是海南最南端的一个半月形海湾，全长约7.5公里，被誉为"天下第一湾"。', '海南', '三亚', '海南省三亚市亚龙湾国家旅游度假区', 109.642297, 18.219208, 8, ',1,10,', ',1,2,3,4,', 'https://example.com/yalongwan.jpg', '免费', '全天开放', 3500),
('成都大熊猫繁育研究基地', '成都大熊猫繁育研究基地是世界著名的大熊猫迁地保护基地、科研繁育基地、公众教育基地和教育旅游基地。', '四川', '成都', '四川省成都市成华区熊猫大道1375号', 104.144638, 30.738576, 1, ',1,11,', ',1,2,3,4,', 'https://example.com/panda.jpg', '55元', '07:30-18:00', 4200),
('丽江古城', '丽江古城位于云南省丽江市，是中国以整座古城申报世界文化遗产获得成功的两座古城之一。', '云南', '丽江', '云南省丽江市古城区', 100.233016, 26.878035, 7, ',2,12,', ',1,2,3,4,', 'https://example.com/lijiang.jpg', '古城维护费50元', '全天开放', 3600),
('黄山风景区', '黄山位于安徽省南部，以奇松、怪石、云海、温泉、冬雪"五绝"著称于世，被誉为"天下第一奇山"。', '安徽', '黄山', '安徽省黄山市黄山区', 118.169998, 30.123703, 9, ',1,4,', ',2,3,4,', 'https://example.com/huangshan.jpg', '190元', '06:00-17:00', 3300),
('上海迪士尼乐园', '上海迪士尼乐园是中国大陆第一座迪士尼乐园，拥有七大主题园区，是亚洲最大的迪士尼乐园。', '上海', '上海', '上海市浦东新区川沙镇', 121.663025, 31.146130, 3, ',5,', ',1,2,3,4,', 'https://example.com/disney.jpg', '399元起', '08:30-21:00', 5000),
('厦门鼓浪屿', '鼓浪屿是厦门最大的一个卫星岛，有"海上花园"、"万国建筑博览"、"钢琴之岛"之美称。2017年被列入世界遗产名录。', '福建', '厦门', '福建省厦门市思明区鼓浪屿', 118.071781, 24.451702, 1, ',1,3,', ',1,2,3,4,', 'https://example.com/gulangyu.jpg', '船票35元', '全天开放', 3100),
('布达拉宫', '布达拉宫坐落于西藏拉萨市区西北玛布日山上，是世界上海拔最高，集宫殿、城堡和寺院于一体的宏伟建筑。', '西藏', '拉萨', '西藏自治区拉萨市城关区北京中路35号', 91.130780, 29.658448, 5, ',2,12,', ',2,3,', 'https://example.com/budalagong.jpg', '旺季200元/淡季100元', '09:00-16:00', 2800),
('长白山天池', '长白山天池是一座休眠火山，火山口积水成湖，是中国最大的火山湖，也是世界上最深的高山湖泊。', '吉林', '延边', '吉林省延边朝鲜族自治州安图县', 128.061444, 42.010995, 1, ',1,4,', ',2,4,', 'https://example.com/changbaishan.jpg', '125元', '06:30-17:00', 2500),
('桂林漓江', '漓江是桂林山水的重要组成部分，也是中国最著名的风景名胜区之一，以"山清、水秀、洞奇、石美"著称。', '广西', '桂林', '广西壮族自治区桂林市', 110.299344, 25.278827, 1, ',1,3,', ',2,3,4,', 'https://example.com/lijiang_river.jpg', '210元(游船)', '全天', 3000),
('苏州园林', '苏州园林是中国古典园林的代表，以拙政园、留园、网师园、环秀山庄为代表，1997年被列入世界遗产名录。', '江苏', '苏州', '江苏省苏州市姑苏区', 120.624016, 31.324406, 2, ',1,12,', ',2,3,', 'https://example.com/suzhou.jpg', '拙政园80元', '07:30-17:30', 2700),
('武汉黄鹤楼', '黄鹤楼位于湖北省武汉市长江南岸的武昌蛇山之巅，为国家5A级旅游景区，"江南三大名楼"之一。', '湖北', '武汉', '湖北省武汉市武昌区蛇山西坡特1号', 114.308084, 30.546049, 2, ',2,', ',1,2,3,4,', 'https://example.com/huanghelou.jpg', '70元', '08:00-18:00', 2400),
('大理洱海', '洱海是云南省第二大淡水湖，因形状像一个耳朵而得名。洱海西面有苍山横列如屏，东面有玉案山环绕衬托。', '云南', '大理', '云南省大理白族自治州大理市', 100.193348, 25.609988, 1, ',1,3,', ',1,2,3,4,', 'https://example.com/erhai.jpg', '免费', '全天开放', 2600),
('青岛崂山', '崂山是中国海岸线第一高峰，有着海上"第一名山"之称。山海相连，山光海色，正是崂山风景的特色。', '山东', '青岛', '山东省青岛市崂山区', 120.479058, 36.132158, 9, ',1,4,', ',2,3,', 'https://example.com/laoshan.jpg', '120元', '06:00-19:00', 2200),
('九寨沟', '九寨沟国家级自然保护区位于四川省阿坝藏族羌族自治州，以翠海、叠瀑、彩林、雪峰、藏情、蓝冰"六绝"著称。', '四川', '阿坝', '四川省阿坝藏族羌族自治州九寨沟县', 103.894487, 33.222772, 1, ',1,3,', ',3,4,', 'https://example.com/jiuzhaigou.jpg', '169元', '07:00-17:00', 3500),
('敦煌莫高窟', '莫高窟俗称千佛洞，坐落在河西走廊西端的敦煌。是世界上现存规模最大、内容最丰富的佛教艺术地。', '甘肃', '敦煌', '甘肃省酒泉市敦煌市', 94.805397, 40.048754, 5, ',2,', ',2,3,4,', 'https://example.com/mogao.jpg', '238元', '08:00-18:00', 2300),
('呼伦贝尔大草原', '呼伦贝尔草原是世界著名的天然牧场，总面积约10万平方千米，是世界四大草原之一，被称为世界上最好的草原。', '内蒙古', '呼伦贝尔', '内蒙古自治区呼伦贝尔市', 119.773826, 49.214448, 1, ',1,4,', ',2,3,', 'https://example.com/hulunbeier.jpg', '免费', '全天开放', 2800);

-- 测试攻略
INSERT INTO `guide` (`user_id`, `title`, `content`, `destination_id`, `tags`, `view_count`, `like_count`, `collect_count`, `comment_count`) VALUES
(2, '北京三日游深度攻略——故宫篇', '<h2>故宫游览全攻略</h2><p>故宫博物院是来北京必游的景点...</p><p>建议上午8点前到达午门排队，避开人流高峰。游览路线推荐：午门→太和门→太和殿→中和殿→保和殿→乾清宫→坤宁宫→御花园。</p><p>最佳游览时长：3-4小时。</p><p>必备物品：舒适的鞋子、遮阳帽、充足的饮用水。</p>', 1, '北京,历史文化,故宫攻略', 1200, 89, 45, 12),
(2, '西湖全攻略——骑行环湖最惬意', '<h2>西湖骑行攻略</h2><p>杭州西湖环湖骑行一圈约15公里...</p><p>推荐路线：断桥残雪→白堤→孤山→苏堤→花港观鱼→雷峰塔→南山路。</p><p>租车：湖边多处共享单车可租，押金199元。</p>', 2, '杭州,西湖骑行,自然风光', 950, 67, 38, 8),
(3, '张家界阿凡达取景地打卡指南', '<h2>张家界国家森林公园全打卡</h2><p>张家界核心景区包括袁家界、天子山、金鞭溪、十里画廊等...</p>', 4, '张家界,阿凡达,自然风光', 860, 55, 30, 6),
(3, '三亚自由行——五天四晚玩转亚龙湾', '<h2>三亚亚龙湾度假攻略</h2><p>亚龙湾被誉为天下第一湾，沙质细腻...</p>', 5, '三亚,海岛度假,亲子游', 780, 48, 28, 5),
(2, '成都熊猫基地——看滚滚卖萌的正确姿势', '<h2>大熊猫基地游览指南</h2><p>最佳时间：早上8:00-10:00是熊猫最活跃的时间...</p>', 6, '成都,大熊猫,亲子游', 900, 78, 50, 15);

-- 向导服务
INSERT INTO `guide_service` (`user_id`, `destination_id`, `service_type`, `title`, `description`, `price`, `duration_hours`, `max_people`, `booked_count`) VALUES
(2, 1, '讲解', '故宫深度讲解服务', '3小时故宫深度讲解，包含主要宫殿参观和历史典故讲解', 200.00, 3, 10, 0),
(2, 4, '向导', '张家界三日向导服务', '三天全程陪同，含袁家界、天子山、金鞭溪线路', 800.00, 24, 6, 0),
(3, 2, '向导', '杭州西湖一日游向导', '西湖环湖一日游，含游船和骑行安排', 300.00, 8, 8, 0),
(3, 5, '向导', '三亚海岛休闲向导服务', '亚龙湾一日游，含浮潜体验和海鲜午餐', 500.00, 8, 6, 0);

-- 商品
INSERT INTO `product` (`merchant_id`, `name`, `description`, `price`, `stock`, `category`) VALUES
(4, '故宫文创书签套装', '故宫博物院官方授权文创书签，精美礼盒装', 68.00, 200, '文创'),
(4, '杭州丝绸方巾', '杭州特产真丝方巾，纯手工制作', 128.00, 100, '特产'),
(4, '云南普洱茶饼', '云南普洱茶古树春茶，357g生茶饼', 258.00, 50, '特产'),
(4, '张家界土家织锦', '张家界土家族手工织锦，民族风情壁挂', 188.00, 30, '工艺品');
