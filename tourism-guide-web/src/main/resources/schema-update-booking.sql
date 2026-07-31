-- ============================================
-- 向导预约模块升级
-- ============================================
USE tourism_db;

-- 向导服务表新增语言、可约日期字段
ALTER TABLE `guide_service` ADD COLUMN `languages` VARCHAR(200) DEFAULT NULL COMMENT '擅长语言' AFTER `description`;
ALTER TABLE `guide_service` ADD COLUMN `available_dates` TEXT DEFAULT NULL COMMENT '可预约日期JSON数组' AFTER `languages`;
ALTER TABLE `guide_service` MODIFY COLUMN `max_people` INT DEFAULT 3 COMMENT '最大出行人数';
ALTER TABLE `guide_service` MODIFY COLUMN `price` DECIMAL(10,2) DEFAULT NULL COMMENT '单价(元/人)';

-- 预约订单表状态更新说明:
-- 0=待确认 1=已确认 2=已完成 3=已取消
