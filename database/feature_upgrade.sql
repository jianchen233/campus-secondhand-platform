-- Campus second-hand platform feature upgrade (Navicat friendly)
-- Target database: test
USE test;
SET NAMES utf8mb4;

-- User profile columns
SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_user' AND COLUMN_NAME = 'nickname') = 0,
  'ALTER TABLE `t_user` ADD COLUMN `nickname` VARCHAR(50) NULL COMMENT ''用户昵称'' AFTER `username`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_user' AND COLUMN_NAME = 'avatar') = 0,
  'ALTER TABLE `t_user` ADD COLUMN `avatar` VARCHAR(255) NULL COMMENT ''头像地址'' AFTER `nickname`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_user' AND COLUMN_NAME = 'campus') = 0,
  'ALTER TABLE `t_user` ADD COLUMN `campus` VARCHAR(100) NULL COMMENT ''所在校区'' AFTER `phone`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_user' AND COLUMN_NAME = 'bio') = 0,
  'ALTER TABLE `t_user` ADD COLUMN `bio` VARCHAR(255) NULL COMMENT ''个人简介'' AFTER `campus`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE t_user SET nickname = username WHERE nickname IS NULL OR nickname = '';

-- Chat read state columns
SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_chat' AND COLUMN_NAME = 'is_read') = 0,
  'ALTER TABLE `t_chat` ADD COLUMN `is_read` TINYINT NOT NULL DEFAULT 0 COMMENT ''是否已读'' AFTER `content`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_chat' AND COLUMN_NAME = 'read_time') = 0,
  'ALTER TABLE `t_chat` ADD COLUMN `read_time` DATETIME NULL COMMENT ''阅读时间'' AFTER `is_read`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Query indexes
SET @sql = IF((SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_user' AND INDEX_NAME = 'idx_user_create_time') = 0,
  'ALTER TABLE `t_user` ADD INDEX `idx_user_create_time` (`create_time`)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_goods' AND INDEX_NAME = 'idx_goods_create_time') = 0,
  'ALTER TABLE `t_goods` ADD INDEX `idx_goods_create_time` (`create_time`)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_order' AND INDEX_NAME = 'idx_order_seller_status_time') = 0,
  'ALTER TABLE `t_order` ADD INDEX `idx_order_seller_status_time` (`seller_id`, `status`, `create_time`)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_comment' AND INDEX_NAME = 'idx_comment_to_time') = 0,
  'ALTER TABLE `t_comment` ADD INDEX `idx_comment_to_time` (`to_user`, `create_time`)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_chat' AND INDEX_NAME = 'idx_chat_to_read') = 0,
  'ALTER TABLE `t_chat` ADD INDEX `idx_chat_to_read` (`to_user`, `is_read`, `create_time`)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Seller statistics view
CREATE OR REPLACE VIEW v_seller_stats AS
SELECT
    seller_id,
    COUNT(*) AS total_orders,
    SUM(CASE WHEN status = 3 THEN 1 ELSE 0 END) AS completed_orders,
    SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) AS pending_ship_orders,
    SUM(CASE WHEN status = 2 THEN 1 ELSE 0 END) AS pending_receive_orders,
    SUM(CASE WHEN status = 5 THEN 1 ELSE 0 END) AS dispute_orders,
    COALESCE(SUM(CASE WHEN status = 3 THEN amount ELSE 0 END), 0.00) AS total_revenue,
    ROUND(CASE WHEN COUNT(*) = 0 THEN 0 ELSE SUM(CASE WHEN status = 3 THEN 1 ELSE 0 END) * 100.0 / COUNT(*) END, 2) AS completion_rate
FROM t_order
GROUP BY seller_id;

-- Seller credit view
CREATE OR REPLACE VIEW v_seller_credit AS
SELECT
    to_user AS seller_id,
    COUNT(*) AS review_count,
    CAST(ROUND(AVG(rating), 2) AS DECIMAL(3,2)) AS avg_rating,
    SUM(CASE WHEN rating >= 4 THEN 1 ELSE 0 END) AS good_reviews,
    ROUND(SUM(CASE WHEN rating >= 4 THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) AS good_rate
FROM t_comment
GROUP BY to_user;

-- Chat detail view
CREATE OR REPLACE VIEW v_chat_detail AS
SELECT c.id, c.from_user, fu.username AS from_username, fu.nickname AS from_nickname,
       c.to_user, tu.username AS to_username, tu.nickname AS to_nickname,
       c.goods_id, g.title AS goods_title, g.images AS goods_images,
       c.content, c.is_read, c.read_time, c.create_time
FROM t_chat c
LEFT JOIN t_user fu ON fu.id = c.from_user
LEFT JOIN t_user tu ON tu.id = c.to_user
LEFT JOIN t_goods g ON g.id = c.goods_id;

-- Last 30 daily management trend view without recursive CTE
CREATE OR REPLACE VIEW v_admin_daily_stats AS
SELECT
    d.stat_date,
    (SELECT COUNT(*) FROM t_user u WHERE DATE(u.create_time) = d.stat_date) AS new_users,
    (SELECT COUNT(*) FROM t_goods g WHERE DATE(g.create_time) = d.stat_date) AS new_goods,
    (SELECT COUNT(*) FROM t_order o WHERE DATE(o.create_time) = d.stat_date) AS new_orders,
    (SELECT COUNT(*) FROM t_order o WHERE DATE(o.create_time) = d.stat_date AND o.status = 3) AS completed_orders,
    COALESCE((SELECT SUM(o.amount) FROM t_order o WHERE DATE(o.create_time) = d.stat_date AND o.status = 3), 0.00) AS turnover,
    (SELECT COUNT(*) FROM t_order o WHERE DATE(o.create_time) = d.stat_date AND o.status = 5) AS disputes
FROM (
    SELECT DATE_SUB(CURDATE(), INTERVAL n.num DAY) AS stat_date
    FROM (
        SELECT 0 num UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
        UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9
        UNION ALL SELECT 10 UNION ALL SELECT 11 UNION ALL SELECT 12 UNION ALL SELECT 13 UNION ALL SELECT 14
        UNION ALL SELECT 15 UNION ALL SELECT 16 UNION ALL SELECT 17 UNION ALL SELECT 18 UNION ALL SELECT 19
        UNION ALL SELECT 20 UNION ALL SELECT 21 UNION ALL SELECT 22 UNION ALL SELECT 23 UNION ALL SELECT 24
        UNION ALL SELECT 25 UNION ALL SELECT 26 UNION ALL SELECT 27 UNION ALL SELECT 28 UNION ALL SELECT 29
    ) n
) d;

SELECT 'feature_upgrade_completed' AS result;

-- Public reviews and messages from buyers on goods
CREATE TABLE IF NOT EXISTS t_goods_review (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  goods_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  rating TINYINT NOT NULL DEFAULT 5,
  content VARCHAR(500) DEFAULT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_goods_review_user_goods (goods_id, user_id),
  INDEX idx_goods_review_goods_time (goods_id, create_time),
  CONSTRAINT fk_goods_review_goods FOREIGN KEY (goods_id) REFERENCES t_goods(id) ON DELETE CASCADE,
  CONSTRAINT fk_goods_review_user FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;