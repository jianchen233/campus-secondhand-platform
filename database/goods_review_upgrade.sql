USE test;
SET NAMES utf8mb4;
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
SELECT 'goods_review_upgrade_completed' AS result;
