-- 为用户表添加 settings JSON 字段，用于存储用户配置
-- 包括：主题色、精简模式、深色模式、通知设置等

ALTER TABLE `im_user`
ADD COLUMN `settings` JSON DEFAULT NULL COMMENT '用户配置(JSON格式)' AFTER `last_login_ip`;

-- 设置默认值示例（可选）
-- UPDATE `im_user` SET `settings` = '{"theme":"blue","darkMode":false,"compactMode":false,"notification":true}' WHERE `settings` IS NULL;
