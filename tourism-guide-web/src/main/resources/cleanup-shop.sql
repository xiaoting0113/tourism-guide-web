-- ============================================
-- 清理旅游商城模块数据
-- ============================================
USE tourism_db;

-- 删除商家用户角色关联
DELETE FROM sys_user_role WHERE user_id IN (SELECT id FROM sys_user WHERE role_type = 'MERCHANT');

-- 删除商家用户
DELETE FROM sys_user WHERE role_type = 'MERCHANT';

-- 清空商品订单和商品表
DELETE FROM product_order;
DELETE FROM product;
