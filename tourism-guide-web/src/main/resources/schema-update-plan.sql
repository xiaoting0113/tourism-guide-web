-- ============================================
-- 行程规划模块升级：添加景点游玩天数
-- ============================================
USE tourism_db;

ALTER TABLE `destination` ADD COLUMN `duration_days` DECIMAL(2,1) DEFAULT 0.5 COMMENT '建议游玩天数' AFTER `tips`;

-- 30个全球景点建议游玩天数
UPDATE destination SET duration_days = 1.0 WHERE name LIKE '%八达岭长城%';
UPDATE destination SET duration_days = 1.0 WHERE name LIKE '%故宫博物院%';
UPDATE destination SET duration_days = 0.5 WHERE name LIKE '%埃菲尔铁塔%';
UPDATE destination SET duration_days = 1.0 WHERE name LIKE '%卢浮宫%';
UPDATE destination SET duration_days = 0.5 WHERE name LIKE '%罗马斗兽场%';
UPDATE destination SET duration_days = 1.0 WHERE name LIKE '%圣彼得%';
UPDATE destination SET duration_days = 0.5 WHERE name LIKE '%悉尼歌剧院%';
UPDATE destination SET duration_days = 0.5 WHERE name LIKE '%基督救世主%';
UPDATE destination SET duration_days = 1.0 WHERE name LIKE '%吉萨金字塔%';
UPDATE destination SET duration_days = 0.5 WHERE name LIKE '%泰姬陵%';
UPDATE destination SET duration_days = 0.5 WHERE name LIKE '%自由女神像%';
UPDATE destination SET duration_days = 0.5 WHERE name LIKE '%比萨斜塔%';
UPDATE destination SET duration_days = 0.5 WHERE name LIKE '%阿尔罕布拉宫%';
UPDATE destination SET duration_days = 1.0 WHERE name LIKE '%少女峰%';
UPDATE destination SET duration_days = 1.0 WHERE name LIKE '%吴哥窟%';
UPDATE destination SET duration_days = 0.5 WHERE name LIKE '%兵马俑%';
UPDATE destination SET duration_days = 0.5 WHERE name LIKE '%大本钟%';
UPDATE destination SET duration_days = 0.5 WHERE name LIKE '%雅典卫城%';
UPDATE destination SET duration_days = 0.5 WHERE name LIKE '%圣索菲亚%';
UPDATE destination SET duration_days = 1.0 WHERE name LIKE '%科罗拉多大峡谷%';
UPDATE destination SET duration_days = 0.5 WHERE name LIKE '%科隆大教堂%';
UPDATE destination SET duration_days = 0.5 WHERE name LIKE '%清水寺%';
UPDATE destination SET duration_days = 1.0 WHERE name LIKE '%张家界天门山%';
UPDATE destination SET duration_days = 0.5 WHERE name LIKE '%杰马夫纳%';
UPDATE destination SET duration_days = 1.0 WHERE name LIKE '%米尔福德峡湾%';
UPDATE destination SET duration_days = 0.5 WHERE name LIKE '%圣母百花%';
UPDATE destination SET duration_days = 0.5 WHERE name LIKE '%哈利法塔%';
UPDATE destination SET duration_days = 1.0 WHERE name LIKE '%夏威夷火山%';
UPDATE destination SET duration_days = 1.0 WHERE name LIKE '%下龙湾%';
UPDATE destination SET duration_days = 0.5 WHERE name LIKE '%红场%';

-- ============================================
-- 行程详情表增加POI数据字段
-- ============================================
ALTER TABLE `plan_detail` ADD COLUMN `poi_data` TEXT DEFAULT NULL COMMENT '周边推荐POI数据JSON' AFTER `tip`;
