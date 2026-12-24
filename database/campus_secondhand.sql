/*
 Navicat Premium Dump SQL

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 80039 (8.0.39)
 Source Host           : localhost:3306
 Source Schema         : campus_secondhand

 Target Server Type    : MySQL
 Target Server Version : 80039 (8.0.39)
 File Encoding         : 65001

 Date: 18/12/2026 11:59:16
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for t_cart
-- ----------------------------
DROP TABLE IF EXISTS `t_cart`;
CREATE TABLE `t_cart`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '购物车ID',
  `user_id` bigint NOT NULL COMMENT '用户ID，关联t_user.id',
  `goods_id` bigint NOT NULL COMMENT '商品ID，关联t_goods.id',
  `quantity` int NOT NULL DEFAULT 1 COMMENT '数量',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_goods`(`user_id` ASC, `goods_id` ASC) USING BTREE,
  INDEX `idx_goods_id`(`goods_id` ASC) USING BTREE,
  CONSTRAINT `fk_cart_goods` FOREIGN KEY (`goods_id`) REFERENCES `t_goods` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_cart_user` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '购物车表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_cart
-- ----------------------------

-- ----------------------------
-- Table structure for t_category
-- ----------------------------
DROP TABLE IF EXISTS `t_category`;
CREATE TABLE `t_category`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类名称',
  `parent_id` bigint NOT NULL DEFAULT 0 COMMENT '父分类ID，0表示顶级分类',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序值，越小越靠前',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_parent_id`(`parent_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商品分类表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_category
-- ----------------------------
INSERT INTO `t_category` VALUES (1, '教材书籍', 0, 1);
INSERT INTO `t_category` VALUES (2, '数码产品', 0, 2);
INSERT INTO `t_category` VALUES (3, '生活用品', 0, 3);
INSERT INTO `t_category` VALUES (4, '体育器材', 0, 4);
INSERT INTO `t_category` VALUES (5, '服饰鞋包', 0, 5);
INSERT INTO `t_category` VALUES (6, '其他闲置', 0, 6);
INSERT INTO `t_category` VALUES (7, '专业教材', 1, 1);
INSERT INTO `t_category` VALUES (8, '考研资料', 1, 2);
INSERT INTO `t_category` VALUES (9, '课外读物', 1, 3);
INSERT INTO `t_category` VALUES (10, '手机平板', 2, 1);
INSERT INTO `t_category` VALUES (11, '电脑配件', 2, 2);
INSERT INTO `t_category` VALUES (12, '耳机音箱', 2, 3);
INSERT INTO `t_category` VALUES (13, '宿舍日用', 3, 1);
INSERT INTO `t_category` VALUES (14, '厨房小电', 3, 2);
INSERT INTO `t_category` VALUES (15, '球类器材', 4, 1);
INSERT INTO `t_category` VALUES (16, '健身器材', 4, 2);

-- ----------------------------
-- Table structure for t_chat
-- ----------------------------
DROP TABLE IF EXISTS `t_chat`;
CREATE TABLE `t_chat`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '留言ID',
  `from_user` bigint NOT NULL COMMENT '发送者ID，关联t_user.id',
  `to_user` bigint NOT NULL COMMENT '接收者ID，关联t_user.id',
  `goods_id` bigint NOT NULL COMMENT '关联商品ID，关联t_goods.id',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '留言内容',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '留言时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_goods_id`(`goods_id` ASC) USING BTREE,
  INDEX `idx_from_user`(`from_user` ASC) USING BTREE,
  INDEX `idx_to_user`(`to_user` ASC) USING BTREE,
  CONSTRAINT `fk_chat_from` FOREIGN KEY (`from_user`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_chat_goods` FOREIGN KEY (`goods_id`) REFERENCES `t_goods` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_chat_to` FOREIGN KEY (`to_user`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '沟通留言表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_chat
-- ----------------------------

-- ----------------------------
-- Table structure for t_comment
-- ----------------------------
DROP TABLE IF EXISTS `t_comment`;
CREATE TABLE `t_comment`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `order_id` bigint NOT NULL COMMENT '订单ID，关联t_order.id',
  `from_user` bigint NOT NULL COMMENT '评价人ID，关联t_user.id',
  `to_user` bigint NOT NULL COMMENT '被评价人ID，关联t_user.id',
  `rating` tinyint NOT NULL COMMENT '评分（1-5星）',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '评价内容',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_id`(`order_id` ASC) USING BTREE,
  INDEX `idx_from_user`(`from_user` ASC) USING BTREE,
  INDEX `idx_to_user`(`to_user` ASC) USING BTREE,
  CONSTRAINT `fk_comment_from` FOREIGN KEY (`from_user`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_comment_order` FOREIGN KEY (`order_id`) REFERENCES `t_order` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_comment_to` FOREIGN KEY (`to_user`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评价表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_comment
-- ----------------------------
INSERT INTO `t_comment` VALUES (1, 1, 5, 2, 5, '教材成色很好，卖家发货快，好评！', '2026-12-18 10:52:43');

-- ----------------------------
-- Table structure for t_goods
-- ----------------------------
DROP TABLE IF EXISTS `t_goods`;
CREATE TABLE `t_goods`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `seller_id` bigint NOT NULL COMMENT '卖家ID，关联t_user.id',
  `category_id` bigint NOT NULL COMMENT '分类ID，关联t_category.id',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '商品标题',
  `price` decimal(10, 2) NOT NULL COMMENT '商品价格',
  `condition_level` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '成色等级：全新/九成新/八成新等',
  `images` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '商品图片URL，多张用逗号分隔',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '商品描述',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '商品状态：0待审核/1在售/2已下架/3已售出/4违规下架',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_seller_id`(`seller_id` ASC) USING BTREE,
  INDEX `idx_category_id`(`category_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_title`(`title` ASC) USING BTREE,
  CONSTRAINT `fk_goods_category` FOREIGN KEY (`category_id`) REFERENCES `t_category` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_goods_seller` FOREIGN KEY (`seller_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商品表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_goods
-- ----------------------------
INSERT INTO `t_goods` VALUES (1, 2, 7, '《高等数学》同济第七版 上下册', 35.00, '九成新', '/uploads/goods/math1.jpg,/uploads/goods/math2.jpg', '大一高数教材，笔记较少，无缺页，适合新生使用。', 1, '2026-12-18 10:52:43');
INSERT INTO `t_goods` VALUES (2, 2, 10, '二手 iPad 2021 64G 深空灰', 1500.00, '八成新', '/uploads/goods/ipad1.jpg', '自用 iPad，屏幕无划痕，电池健康 90%，配原装充电器。', 1, '2026-12-18 10:52:43');
INSERT INTO `t_goods` VALUES (3, 3, 13, '宿舍小台灯 护眼可调光', 25.00, '九成新', '/uploads/goods/lamp1.jpg', 'USB 供电，三档调光，毕业出，功能正常。', 1, '2026-12-18 10:52:43');
INSERT INTO `t_goods` VALUES (4, 3, 15, '羽毛球拍 双拍套装', 60.00, '八成新', '/uploads/goods/badminton1.jpg', '体育课用过几次，拍线完好，送两个手胶。', 1, '2026-12-18 10:52:43');
INSERT INTO `t_goods` VALUES (5, 3, 12, '蓝牙耳机 降噪款', 120.00, '九五成新', '/uploads/goods/earphone1.jpg', '买来用了几次，音质不错，因换手机出售。', 0, '2026-12-18 10:52:43');
INSERT INTO `t_goods` VALUES (6, 2, 8, '考研英语全套资料（含电子版）', 80.00, '全新', '/uploads/goods/english1.jpg', '含纸质资料与电子版网盘链接。', 4, '2026-12-18 10:52:43');

-- ----------------------------
-- Table structure for t_order
-- ----------------------------
DROP TABLE IF EXISTS `t_order`;
CREATE TABLE `t_order`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '订单编号（唯一）',
  `buyer_id` bigint NOT NULL COMMENT '买家ID，关联t_user.id',
  `seller_id` bigint NOT NULL COMMENT '卖家ID，关联t_user.id',
  `goods_id` bigint NOT NULL COMMENT '商品ID，关联t_goods.id',
  `amount` decimal(10, 2) NOT NULL COMMENT '订单金额',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '订单状态：0待支付/1待发货/2待收货/3已完成/4已取消/5纠纷中',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_no`(`order_no` ASC) USING BTREE,
  INDEX `idx_buyer_id`(`buyer_id` ASC) USING BTREE,
  INDEX `idx_seller_id`(`seller_id` ASC) USING BTREE,
  INDEX `idx_goods_id`(`goods_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  CONSTRAINT `fk_order_buyer` FOREIGN KEY (`buyer_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_order_goods` FOREIGN KEY (`goods_id`) REFERENCES `t_goods` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_order_seller` FOREIGN KEY (`seller_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '订单表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_order
-- ----------------------------
INSERT INTO `t_order` VALUES (1, 'SH202612180001', 5, 2, 1, 35.00, 3, '2026-12-18 10:52:43');
INSERT INTO `t_order` VALUES (2, 'SH202612180002', 6, 3, 3, 25.00, 0, '2026-12-18 10:52:43');

-- ----------------------------
-- Table structure for t_user
-- ----------------------------
DROP TABLE IF EXISTS `t_user`;
CREATE TABLE `t_user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名（登录账号）',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码（BCrypt加密存储）',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'BUYER' COMMENT '角色：BUYER买家/SELLER卖家/ADMIN管理员',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '账号状态：1正常/0封禁/2待审核',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username` ASC) USING BTREE,
  INDEX `idx_role`(`role` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_user
-- ----------------------------
INSERT INTO `t_user` VALUES (1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'ADMIN', '13800000000', 1, '2026-12-18 10:52:43');
INSERT INTO `t_user` VALUES (2, 'seller01', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'SELLER', '13800000001', 1, '2026-12-18 10:52:43');
INSERT INTO `t_user` VALUES (3, 'seller02', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'SELLER', '13800000002', 1, '2026-12-18 10:52:43');
INSERT INTO `t_user` VALUES (4, 'seller03', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'SELLER', '13800000003', 2, '2026-12-18 10:52:43');
INSERT INTO `t_user` VALUES (5, 'buyer01', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'BUYER', '13900000001', 1, '2026-12-18 10:52:43');
INSERT INTO `t_user` VALUES (6, 'buyer02', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'BUYER', '13900000002', 1, '2026-12-18 10:52:43');
INSERT INTO `t_user` VALUES (7, 'buyer03', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'BUYER', '13900000003', 0, '2026-12-18 10:52:43');

SET FOREIGN_KEY_CHECKS = 1;
