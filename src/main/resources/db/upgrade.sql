
CREATE TABLE IF NOT EXISTS t_favorite (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  goods_id BIGINT NOT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_favorite_user_goods (user_id, goods_id),
  CONSTRAINT fk_favorite_user FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE,
  CONSTRAINT fk_favorite_goods FOREIGN KEY (goods_id) REFERENCES t_goods(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS t_announcement (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(100) NOT NULL,
  content VARCHAR(1000) NOT NULL,
  publisher_id BIGINT NOT NULL,
  status TINYINT NOT NULL DEFAULT 1,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_announcement_user FOREIGN KEY (publisher_id) REFERENCES t_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
INSERT INTO t_announcement(title, content, publisher_id)
SELECT '骞冲彴浣跨敤鎻愮ず', '璇蜂紭鍏堥€夋嫨鏍″唴鍏叡鍦烘墍杩涜绾夸笅楠岃揣鍜屼氦鏄擄紝鍒囧嬁鑴辩骞冲彴鎴栨彁鍓嶆敮浠樺ぇ棰濇椤广€?, 1
WHERE NOT EXISTS (SELECT 1 FROM t_announcement LIMIT 1);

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