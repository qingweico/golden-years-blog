SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for gy_article
-- ----------------------------
DROP TABLE IF EXISTS `gy_article`;
CREATE TABLE `gy_article`  (
  `id` varchar(24) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '主键',
  `title` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '内容',
  `category_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类 ID',
  `type` int NOT NULL COMMENT '类型',
  `cover` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '封面',
  `status` int NOT NULL COMMENT '状态',
  `is_appoint` int NOT NULL COMMENT '1 定时发布 0 立即发布',
  `author_id` varchar(24) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '作者',
  `summary` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '概要',
  `read_counts` int NULL DEFAULT 0 COMMENT '访问量',
  `collect_counts` int NULL DEFAULT NULL COMMENT '收藏量',
  `star_counts` int NULL DEFAULT 0 COMMENT '点赞量',
  `comment_counts` int NULL DEFAULT 0 COMMENT '评论数',
  `is_delete` int NOT NULL DEFAULT 0 COMMENT '1 已删除 0 未删除',
  `influence` int NOT NULL COMMENT '影响力',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_time` datetime NOT NULL COMMENT '更新时间',
  `tags` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标签',
  `publish_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of gy_article
-- ----------------------------
INSERT INTO `gy_article` VALUES ('2129113946777587714', '2312', '<p>2312</p>', '2129088166957936642', 2, '', 2, 0, 'U00000000000000001', '2312', 0, 0, 0, 0, 0, 0, '2026-12-05 15:21:36', '2026-12-05 16:20:13', '[\"2129113946593038338\",\"gytest-java\",\"2129109044659634178\"]', NULL);
INSERT INTO `gy_article` VALUES ('gytest-post-1', '【测试】Java 接口分页笔记', '<p>本篇用于验证关键词搜索、分页和评论。搜索关键词：分页。</p>', '910001', 2, NULL, 2, 0, 'gytest-author', 'Java 接口分页示例。', 28, 1, 3, 2, 0, 0, '2026-12-04 10:51:29', '2026-12-05 10:51:29', '[\"gytest-java\"]', NULL);
INSERT INTO `gy_article` VALUES ('gytest-post-2', '【测试】Vue 分类与标签筛选', '<p>同时包含 Java 和 Vue 标签，用于验证多标签展示。</p>', '910001', 2, NULL, 2, 0, 'gytest-author', 'Vue 列表与标签筛选示例。', 16, 1, 2, 1, 0, 0, '2026-12-03 10:51:29', '2026-12-05 10:51:29', '[\"gytest-java\", \"gytest-vue\"]', NULL);
INSERT INTO `gy_article` VALUES ('gytest-post-3', '【测试】周末读书随笔', '<p>记录周末读书所得，用于验证生活分类和另一位作者。</p>', '910002', 2, NULL, 2, 0, 'gytest-reader', '周末读书笔记。', 11, 0, 1, 0, 0, 0, '2026-12-02 10:51:29', '2026-12-05 10:51:29', '[\"gytest-notes\"]', NULL);
INSERT INTO `gy_article` VALUES ('gytest-post-4', '【测试】待审核的接口设计草稿', '<p>供后台审核流程使用。</p>', '910001', 2, NULL, 2, 0, 'gytest-author', '待审核文章示例。', 0, 0, 0, 0, 0, 0, '2026-12-01 10:51:29', '2026-12-05 10:51:29', '[\"gytest-java\"]', NULL);
INSERT INTO `gy_article` VALUES ('gytest-post-5', '【测试】审核未通过的随笔', '<p>供后台重新审核流程使用。</p>', '910002', 2, NULL, 2, 0, 'gytest-reader', '审核未通过的文章示例。', 0, 0, 0, 0, 0, 0, '2026-11-30 10:51:29', '2026-12-05 10:51:29', '[\"gytest-notes\"]', NULL);

-- ----------------------------
-- Table structure for gy_category
-- ----------------------------
DROP TABLE IF EXISTS `gy_category`;
CREATE TABLE `gy_category`  (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类主键',
  `name` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '名称',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '描述',
  `status` tinyint(1) NOT NULL COMMENT '状态 1 可用 0 禁用',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_time` datetime NOT NULL COMMENT '更新时间',
  `create_by` varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '创建者',
  `update_by` varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '更新者',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `name`(`name` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of gy_category
-- ----------------------------
INSERT INTO `gy_category` VALUES ('2129088166957936642', '12312', '312321', 0, '2026-12-05 13:39:10', '2026-12-05 13:39:44', '123', '123');
INSERT INTO `gy_category` VALUES ('2129094041646821378', '1231', '23', 1, '2026-12-05 14:02:31', '2026-12-05 14:02:31', '123', '123');
INSERT INTO `gy_category` VALUES ('910001', '测试技术', '技术分类测试', 1, '2026-12-05 10:51:29', '2026-12-05 10:51:29', 'gytest', 'gytest');
INSERT INTO `gy_category` VALUES ('910002', '测试生活', '生活分类测试', 1, '2026-12-05 10:51:29', '2026-12-05 10:51:29', 'gytest', 'gytest');

-- ----------------------------
-- Table structure for gy_collect
-- ----------------------------
DROP TABLE IF EXISTS `gy_collect`;
CREATE TABLE `gy_collect`  (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '主键',
  `name` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '名称',
  `user_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户id',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '描述',
  `articles` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '文章\r\n文章',
  `open` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '1' COMMENT '1 公开 0 私密',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of gy_collect
-- ----------------------------
INSERT INTO `gy_collect` VALUES ('2129114221978456065', '123', 'U00000000000000001', '123123', '[]', '1', '2026-12-05 15:22:42', '2026-12-05 19:34:22');
INSERT INTO `gy_collect` VALUES ('2129114448084996097', '12', 'U00000000000000001', '1212', '[\"2129113946777587714\"]', '1', '2026-12-05 15:23:36', '2026-12-05 19:34:15');
INSERT INTO `gy_collect` VALUES ('gytest-folder-1', '测试技术收藏', 'gytest-reader', '包含两篇已发布的技术文章', '[\"gytest-post-1\", \"gytest-post-2\"]', '1', '2026-12-05 10:51:29', '2026-12-05 10:51:29');
INSERT INTO `gy_collect` VALUES ('gytest-folder-2', '测试空收藏', 'gytest-author', '用于验证空收藏夹', '[]', '0', '2026-12-05 10:51:29', '2026-12-05 10:51:29');

-- ----------------------------
-- Table structure for gy_comment
-- ----------------------------
DROP TABLE IF EXISTS `gy_comment`;
CREATE TABLE `gy_comment`  (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '主键',
  `user_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '评论者',
  `pid` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '父id',
  `article_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '文章id',
  `content` varchar(10000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '内容',
  `likes` int NULL DEFAULT 0 COMMENT '点赞数',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_time` datetime NOT NULL COMMENT '更新时间',
  `author_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `img_src` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of gy_comment
-- ----------------------------
INSERT INTO `gy_comment` VALUES ('2129181397963931649', 'U00000000000000001', '0', '2129113946777587714', '121', 0, '2026-12-05 19:49:38', '2026-12-05 19:49:38', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129184296605458433', 'U00000000000000001', '2129181397963931649', '2129113946777587714', '123', 0, '2026-12-05 20:01:09', '2026-12-05 20:01:09', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129184305933590530', 'U00000000000000001', '2129181397963931649', '2129113946777587714', '123', 0, '2026-12-05 20:01:11', '2026-12-05 20:01:12', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129184311759478785', 'U00000000000000001', '2129181397963931649', '2129113946777587714', '123', 0, '2026-12-05 20:01:12', '2026-12-05 20:01:13', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129184665611935745', 'U00000000000000002', '2129181397963931649', '2129113946777587714', '21321', 0, '2026-12-05 20:02:37', '2026-12-05 20:02:37', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129184933661515778', 'U00000000000000002', '2129181397963931649', '2129113946777587714', '好的', 0, '2026-12-05 20:03:41', '2026-12-05 20:03:41', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129185055665430530', 'U00000000000000002', '0', '2129113946777587714', '😃', 0, '2026-12-05 20:04:10', '2026-12-05 20:04:10', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129185085352714241', 'U00000000000000002', '0', '2129113946777587714', '😡', 0, '2026-12-05 20:04:17', '2026-12-05 20:04:17', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129185170119598081', 'U00000000000000002', '0', '2129113946777587714', '1', 0, '2026-12-05 20:04:37', '2026-12-05 20:04:38', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129185175987429377', 'U00000000000000002', '0', '2129113946777587714', '2', 0, '2026-12-05 20:04:38', '2026-12-05 20:04:39', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129185184296345602', 'U00000000000000002', '0', '2129113946777587714', '4', 0, '2026-12-05 20:04:40', '2026-12-05 20:04:41', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129185193695780866', 'U00000000000000002', '0', '2129113946777587714', '5', 0, '2026-12-05 20:04:43', '2026-12-05 20:04:43', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129185203904716802', 'U00000000000000002', '0', '2129113946777587714', '5555', 0, '2026-12-05 20:04:45', '2026-12-05 20:04:46', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129185213287374849', 'U00000000000000002', '0', '2129113946777587714', '555', 0, '2026-12-05 20:04:47', '2026-12-05 20:04:48', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129185223982850050', 'U00000000000000002', '0', '2129113946777587714', '1', 0, '2026-12-05 20:04:50', '2026-12-05 20:04:50', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129185235693346818', 'U00000000000000002', '0', '2129113946777587714', '223213123', 0, '2026-12-05 20:04:53', '2026-12-05 20:04:53', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129185247139602433', 'U00000000000000002', '0', '2129113946777587714', '445', 0, '2026-12-05 20:04:55', '2026-12-05 20:04:56', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129187717031010305', 'U00000000000000002', '0', '2129113946777587714', '', 0, '2026-12-05 20:14:44', '2026-12-05 20:14:45', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129188515714572289', 'U00000000000000003', '2129181397963931649', '2129113946777587714', '哈哈哈', 0, '2026-12-05 20:17:55', '2026-12-05 20:17:55', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129192408762687489', 'U00000000000000003', '0', '2129113946777587714', '123😂1', 0, '2026-12-05 20:33:23', '2026-12-05 20:33:23', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129192482595020802', 'U00000000000000003', '2129187717031010305', '2129113946777587714', 'https://waline.js.org/guide/get-started/client.htmlhttps://waline.js.org/guide/get-started/client.htmlhttps://waline.js.org/guide/get-started/client.htmlhttps://waline.js.org/guide/get-started/client.htmlhttps://waline.js.org/guide/get-started/client.htmlhttps://waline.js.org/guide/get-started/client.htmlhttps://waline.js.org/guide/get-started/client.htmlhttps://waline.js.org/guide/get-started/client.htmlhttps://waline.js.org/guide/get-started/client.htmlhttps://waline.js.org/guide/get-started/client.htmlhttps://waline.js.org/guide/get-started/client.htmlhttps://waline.js.org/guide/get-started/client.htmlhttps://waline.js.org/guide/get-started/client.html', 0, '2026-12-05 20:33:41', '2026-12-05 20:33:41', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129196771379912706', 'U00000000000000003', '0', '2129113946777587714', '🚀🚀', 0, '2026-12-05 20:50:43', '2026-12-05 20:50:44', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129198224093880322', 'U00000000000000003', '0', '2129113946777587714', '1', 0, '2026-12-05 20:56:29', '2026-12-05 20:56:30', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129198250081787906', 'U00000000000000003', '0', '2129113946777587714', '1211', 0, '2026-12-05 20:56:36', '2026-12-05 20:56:36', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129198262056525825', 'U00000000000000003', '0', '2129113946777587714', '121', 0, '2026-12-05 20:56:38', '2026-12-05 20:56:39', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129198271904751617', 'U00000000000000003', '0', '2129113946777587714', '121', 0, '2026-12-05 20:56:41', '2026-12-05 20:56:41', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('2129198302724497410', 'U00000000000000003', '2129192482595020802', '2129113946777587714', '121', 0, '2026-12-05 20:56:48', '2026-12-05 20:56:49', 'U00000000000000001', NULL);
INSERT INTO `gy_comment` VALUES ('gytest-comment-1', 'gytest-reader', NULL, 'gytest-post-1', '这个分页示例很清楚。', 1, '2026-12-05 10:51:29', '2026-12-05 10:51:29', 'gytest-author', NULL);
INSERT INTO `gy_comment` VALUES ('gytest-comment-2', 'gytest-author', 'gytest-comment-1', 'gytest-post-1', '谢谢，空结果也使用相同的分页结构。', 0, '2026-12-05 10:51:29', '2026-12-05 10:51:29', 'gytest-author', NULL);
INSERT INTO `gy_comment` VALUES ('gytest-comment-3', 'gytest-reader', NULL, 'gytest-post-2', '我分别试了两个标签的筛选。', 0, '2026-12-05 10:51:29', '2026-12-05 10:51:29', 'gytest-author', NULL);

-- ----------------------------
-- Table structure for gy_comment_like
-- ----------------------------
DROP TABLE IF EXISTS `gy_comment_like`;
CREATE TABLE `gy_comment_like`  (
  `comment_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `user_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  PRIMARY KEY (`comment_id`, `user_id`) USING BTREE,
  CONSTRAINT `fk_comment_like_comment` FOREIGN KEY (`comment_id`) REFERENCES `gy_comment` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of gy_comment_like
-- ----------------------------

-- ----------------------------
-- Table structure for gy_fans
-- ----------------------------
DROP TABLE IF EXISTS `gy_fans`;
CREATE TABLE `gy_fans`  (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '主键',
  `followed_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '被关注者',
  `fan_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '粉丝id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `writer_id`(`followed_id` ASC, `fan_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '\r\n' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of gy_fans
-- ----------------------------

-- ----------------------------
-- Table structure for gy_friend_link
-- ----------------------------
DROP TABLE IF EXISTS `gy_friend_link`;
CREATE TABLE `gy_friend_link`  (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `link_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `link_url` varchar(2048) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `delete_flag` tinyint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of gy_friend_link
-- ----------------------------
INSERT INTO `gy_friend_link` VALUES ('2129118917166362625', '1231', 'https://example.com/', 1);
INSERT INTO `gy_friend_link` VALUES ('gytest-link-1', '测试示例站点', 'https://example.org/', 0);
INSERT INTO `gy_friend_link` VALUES ('gytest-link-2', '测试备用站点', 'https://example.com/', 1);

-- ----------------------------
-- Table structure for gy_history
-- ----------------------------
DROP TABLE IF EXISTS `gy_history`;
CREATE TABLE `gy_history`  (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '主键',
  `user_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户id',
  `article_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '文章id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_history_user_article`(`user_id` ASC, `article_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of gy_history
-- ----------------------------
INSERT INTO `gy_history` VALUES ('2129167658753716226', 'U00000000000000001', '2129113946777587714', '2026-12-05 20:01:22');
INSERT INTO `gy_history` VALUES ('2129184605138460674', 'U00000000000000002', '2129113946777587714', '2026-12-05 20:15:15');
INSERT INTO `gy_history` VALUES ('2129188440221294594', 'U00000000000000003', '2129113946777587714', '2026-12-05 20:56:23');

-- ----------------------------
-- Table structure for gy_sys_config
-- ----------------------------
DROP TABLE IF EXISTS `gy_sys_config`;
CREATE TABLE `gy_sys_config`  (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `upload_method` tinyint NULL DEFAULT 0,
  `editor_model` tinyint NULL DEFAULT 0,
  `theme_color` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '#6E6EFE',
  `local_pic_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT NULL,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of gy_sys_config
-- ----------------------------
INSERT INTO `gy_sys_config` VALUES ('1', 0, 0, '#6E6EFE', NULL, '2026-12-05 09:49:33', '2026-12-05 15:19:42', NULL, 'admin');

-- ----------------------------
-- Table structure for gy_tag
-- ----------------------------
DROP TABLE IF EXISTS `gy_tag`;
CREATE TABLE `gy_tag`  (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '主键',
  `name` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标签名称',
  `available` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '可用状态 1 可用 0 禁用',
  `user_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '所属用户id',
  `sys` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT ' 1 系统标签 0 用户标签',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '创建者',
  `update_by` varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '更新者',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of gy_tag
-- ----------------------------
INSERT INTO `gy_tag` VALUES ('2129093913154310145', '123123', '0', NULL, '1', '2026-12-05 14:02:00', '2026-12-05 14:02:00', 'system', 'system');
INSERT INTO `gy_tag` VALUES ('2129109044659634178', 'ggg', '1', NULL, '1', '2026-12-05 15:02:07', '2026-12-05 15:02:07', 'system', 'system');
INSERT INTO `gy_tag` VALUES ('2129113946593038338', '1232132', '1', 'U00000000000000001', '0', '2026-12-05 15:21:36', '2026-12-05 15:21:36', 'system', 'system');
INSERT INTO `gy_tag` VALUES ('gytest-java', '测试 Java', '1', NULL, '1', '2026-12-05 10:51:29', '2026-12-05 12:30:51', 'gytest', 'gytest');
INSERT INTO `gy_tag` VALUES ('gytest-notes', '测试随笔', '1', NULL, '1', '2026-12-05 10:51:29', '2026-12-05 10:51:29', 'gytest', 'gytest');
INSERT INTO `gy_tag` VALUES ('gytest-vue', '测试 Vue', '1', NULL, '1', '2026-12-05 10:51:29', '2026-12-05 12:31:00', 'gytest', 'gytest');

-- ----------------------------
-- Table structure for gy_user
-- ----------------------------
DROP TABLE IF EXISTS `gy_user`;
CREATE TABLE `gy_user`  (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '主键',
  `username` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `mobile` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机',
  `nickname` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '昵称',
  `password` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码',
  `face` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像',
  `email` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
  `sex` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '性别',
  `birthday` date NULL DEFAULT NULL COMMENT '生日',
  `province` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '省份',
  `available` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '可用状态',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '创建者',
  `update_by` varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '更新者',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `mobile`(`mobile` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of gy_user
-- ----------------------------
INSERT INTO `gy_user` VALUES ('gytest-author', 'gytest-author', NULL, '测试作者', 'GyTest!0eced2d660', NULL, 'gytest-author@example.test', NULL, NULL, NULL, '1', '2026-12-05 10:51:29', '2026-12-05 10:51:29', 'gytest', 'gytest');
INSERT INTO `gy_user` VALUES ('gytest-reader', 'gytest-reader', NULL, '测试读者', 'GyTest!0eced2d660', NULL, 'gytest-reader@example.test', NULL, NULL, NULL, '1', '2026-12-05 10:51:29', '2026-12-05 10:51:29', 'gytest', 'gytest');
INSERT INTO `gy_user` VALUES ('U00000000000000001', 'user01', '13800000001', '17796706221', '123456', NULL, 'user01@example.com', '1', '1990-01-01', 'Beijing', '1', '2024-11-23 22:55:09', '2024-11-23 22:55:09', '', '');
INSERT INTO `gy_user` VALUES ('U00000000000000002', 'user02', '13800000002', 'nickname2', 'password2', NULL, 'user02@example.com', '1', '1992-02-02', 'Shanghai', '1', '2024-11-23 22:55:09', '2024-11-23 22:55:09', '', '');
INSERT INTO `gy_user` VALUES ('U00000000000000003', 'user03', '13800000003', 'nickname3', 'password3', NULL, 'user03@example.com', '1', '1993-03-03', 'Guangdong', '1', '2024-11-23 22:55:09', '2024-11-23 22:55:09', '', '');
INSERT INTO `gy_user` VALUES ('U00000000000000004', 'user04', '13800000004', 'nickname4', 'password4', NULL, 'user04@example.com', '1', '1994-04-04', 'Zhejiang', '0', '2024-11-23 22:55:09', '2024-11-23 22:55:09', '', '');
INSERT INTO `gy_user` VALUES ('U00000000000000005', 'user05', '13800000005', 'nickname5', 'password5', NULL, 'user05@example.com', '1', '1995-05-05', 'Jiangsu', '1', '2024-11-23 22:55:09', '2024-11-23 22:55:09', '', '');
INSERT INTO `gy_user` VALUES ('U00000000000000006', 'user06', '13800000006', 'nickname6', 'password6', NULL, 'user06@example.com', '1', '1996-06-06', 'Fujian', '1', '2024-11-23 22:55:09', '2024-11-23 22:55:09', '', '');
INSERT INTO `gy_user` VALUES ('U00000000000000007', 'user07', '13800000007', 'nickname7', 'password7', NULL, 'user07@example.com', '1', '1997-07-07', 'Hunan', '0', '2024-11-23 22:55:09', '2024-11-23 22:55:09', '', '');
INSERT INTO `gy_user` VALUES ('U00000000000000008', 'user08', '13800000008', 'nickname8', 'password8', NULL, 'user08@example.com', '1', '1998-08-08', 'Hubei', '1', '2024-11-23 22:55:09', '2024-11-23 22:55:09', '', '');
INSERT INTO `gy_user` VALUES ('U00000000000000009', 'user09', '13800000009', 'nickname9', 'password9', NULL, 'user09@example.com', '1', '1999-09-09', 'Chongqing', '1', '2024-11-23 22:55:09', '2024-11-23 22:55:09', '', '');
INSERT INTO `gy_user` VALUES ('U00000000000000010', 'user10', '13800000010', 'nickname10', 'password10', NULL, 'user10@example.com', '1', '2000-10-10', 'Sichuan', '1', '2024-11-23 22:55:09', '2024-11-23 22:55:09', '', '');
INSERT INTO `gy_user` VALUES ('U00000000000000011', 'user11', '13800000011', 'nickname11', 'password11', NULL, 'user11@example.com', '1', '1991-01-11', 'Henan', '1', '2024-11-23 22:55:09', '2024-11-23 22:55:09', '', '');
INSERT INTO `gy_user` VALUES ('U00000000000000012', 'user12', '13800000012', 'nickname12', 'password12', NULL, 'user12@example.com', '1', '1992-02-12', 'Hebei', '1', '2024-11-23 22:55:09', '2024-11-23 22:55:09', '', '');
INSERT INTO `gy_user` VALUES ('U00000000000000013', 'user13', '13800000013', 'nickname13', 'password13', NULL, 'user13@example.com', '1', '1993-03-13', 'Shandong', '0', '2024-11-23 22:55:09', '2024-11-23 22:55:09', '', '');
INSERT INTO `gy_user` VALUES ('U00000000000000014', 'user14', '13800000014', 'nickname14', 'password14', NULL, 'user14@example.com', '1', '1994-04-14', 'Anhui', '1', '2024-11-23 22:55:09', '2024-11-23 22:55:09', '', '');
INSERT INTO `gy_user` VALUES ('U00000000000000015', 'user15', '13800000015', 'nickname15', 'password15', NULL, 'user15@example.com', '1', '1995-05-15', 'Jiangxi', '1', '2024-11-23 22:55:09', '2024-11-23 22:55:09', '', '');
INSERT INTO `gy_user` VALUES ('U00000000000000016', 'user16', '13800000016', 'nickname16', 'password16', NULL, 'user16@example.com', '1', '1996-06-16', 'Guangxi', '1', '2024-11-23 22:55:09', '2024-11-23 22:55:09', '', '');
INSERT INTO `gy_user` VALUES ('U00000000000000017', 'user17', '13800000017', 'nickname17', 'password17', NULL, 'user17@example.com', '1', '1997-07-17', 'Hainan', '0', '2024-11-23 22:55:09', '2024-11-23 22:55:09', '', '');
INSERT INTO `gy_user` VALUES ('U00000000000000018', 'user18', '13800000018', 'nickname18', 'password18', NULL, 'user18@example.com', '1', '1998-08-18', 'Tianjin', '1', '2024-11-23 22:55:09', '2024-11-23 22:55:09', '', '');
INSERT INTO `gy_user` VALUES ('U00000000000000019', 'user19', '13800000019', 'nickname19', 'password19', NULL, 'user19@example.com', '1', '1999-09-19', 'Guizhou', '1', '2024-11-23 22:55:09', '2024-11-23 22:55:09', '', '');
INSERT INTO `gy_user` VALUES ('U00000000000000020', 'user20', '13800000020', 'nickname20', 'password20', NULL, 'user20@example.com', '1', '2000-10-20', 'Yunnan', '1', '2024-11-23 22:55:09', '2024-11-23 22:55:09', '', '');

-- ----------------------------
-- Table structure for gy_user_login_log
-- ----------------------------
DROP TABLE IF EXISTS `gy_user_login_log`;
CREATE TABLE `gy_user_login_log`  (
  `id` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '主键',
  `user_id` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '用户id',
  `login_location` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '登录位置',
  `ipaddr` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '登录ip',
  `browser` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '登录浏览器',
  `os` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '登录操作系统',
  `login_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of gy_user_login_log
-- ----------------------------
INSERT INTO `gy_user_login_log` VALUES ('2129109357613498370', 'U00000000000000001', '内网IP', '127.0.0.1', 'Chrome 15', 'Windows 10', '2026-12-05 15:03:22');
INSERT INTO `gy_user_login_log` VALUES ('2129120236090376194', 'U00000000000000001', '内网IP', '127.0.0.1', 'Chrome 15', 'Windows 10', '2026-12-05 15:46:36');
INSERT INTO `gy_user_login_log` VALUES ('2129167309309460481', 'U00000000000000001', '内网IP', '127.0.0.1', 'Chrome 15', 'Windows 10', '2026-12-05 18:53:39');
INSERT INTO `gy_user_login_log` VALUES ('2129167418512359426', 'U00000000000000001', '内网IP', '127.0.0.1', 'Chrome 15', 'Windows 10', '2026-12-05 18:54:05');
INSERT INTO `gy_user_login_log` VALUES ('2129184603972550657', 'U00000000000000002', '内网IP', '127.0.0.1', 'Chrome 15', 'Windows 10', '2026-12-05 20:02:23');
INSERT INTO `gy_user_login_log` VALUES ('2129188439365763073', 'U00000000000000003', '内网IP', '127.0.0.1', 'Chrome 15', 'Windows 10', '2026-12-05 20:17:37');
INSERT INTO `gy_user_login_log` VALUES ('7534811743424499712', 'gytest-reader', '内网IP', '127.0.0.1', 'Mozilla', 'Windows 10', '2026-12-05 10:51:50');
INSERT INTO `gy_user_login_log` VALUES ('7534813305425252352', 'U00000000000000001', '内网IP', '127.0.0.1', 'Chrome 15', 'Windows 10', '2026-12-05 10:58:02');

-- ----------------------------
-- Table structure for gy_web_visit
-- ----------------------------
DROP TABLE IF EXISTS `gy_web_visit`;
CREATE TABLE `gy_web_visit`  (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `ip` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT NULL,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `user_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `ip_source` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `os` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `browser` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_gy_web_visit_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of gy_web_visit
-- ----------------------------

-- ----------------------------
-- Table structure for gy_website_config
-- ----------------------------
DROP TABLE IF EXISTS `gy_website_config`;
CREATE TABLE `gy_website_config`  (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '主键',
  `logo` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '网站logo',
  `name` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '网站名称',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '描述',
  `author` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '网站作者',
  `record_num` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备案记录号',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '网站标题',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of gy_website_config
-- ----------------------------
INSERT INTO `gy_website_config` VALUES ('1', NULL, 'Golden Years', NULL, NULL, NULL, '2026-12-05 09:55:13', '2026-12-05 14:01:43', 'Golden Years');

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`  (
  `config_id` int NOT NULL AUTO_INCREMENT COMMENT '参数主键',
  `config_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '参数名称',
  `config_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '参数键名',
  `config_value` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '参数键值',
  `config_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'N' COMMENT '系统内置（Y是 N否）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`config_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 101 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '参数配置表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_config
-- ----------------------------
INSERT INTO `sys_config` VALUES (100, '123', '123', '1123', 'Y', 'admin', '2026-12-05 16:24:42', '', NULL, NULL);

-- ----------------------------
-- Table structure for sys_dept
-- ----------------------------
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept`  (
  `dept_id` bigint NOT NULL AUTO_INCREMENT COMMENT '部门id',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父部门id',
  `ancestors` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '祖级列表',
  `dept_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '部门名称',
  `order_num` int NULL DEFAULT 0 COMMENT '显示顺序',
  `leader` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '负责人',
  `phone` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系电话',
  `email` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '邮箱',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '0' COMMENT '部门状态（0正常 1停用）',
  `del_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`dept_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 201 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '部门表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_dept
-- ----------------------------
INSERT INTO `sys_dept` VALUES (100, 0, '0', 'Golden Years', 0, NULL, NULL, NULL, '0', '0', '', NULL, '', NULL);
INSERT INTO `sys_dept` VALUES (200, 100, '0,100', '123', 1, '132', '17796706221', '17796706221@163.com', '0', '0', 'admin', '2026-12-05 16:23:39', 'admin', '2026-12-05 16:23:46');

-- ----------------------------
-- Table structure for sys_dict_data
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_data`;
CREATE TABLE `sys_dict_data`  (
  `dict_code` bigint NOT NULL AUTO_INCREMENT COMMENT '字典编码',
  `dict_sort` int NULL DEFAULT 0 COMMENT '字典排序',
  `dict_label` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '字典标签',
  `dict_value` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '字典键值',
  `dict_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '字典类型',
  `css_class` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '样式属性（其他样式扩展）',
  `list_class` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '表格回显样式',
  `is_default` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'N' COMMENT '是否默认（Y是 N否）',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`dict_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 100 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '字典数据表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_dict_data
-- ----------------------------
INSERT INTO `sys_dict_data` VALUES (1, 1, '男', '0', 'sys_user_sex', '', '', 'Y', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '性别男');
INSERT INTO `sys_dict_data` VALUES (2, 2, '女', '1', 'sys_user_sex', '', '', 'N', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '性别女');
INSERT INTO `sys_dict_data` VALUES (3, 3, '未知', '2', 'sys_user_sex', '', '', 'N', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '性别未知');
INSERT INTO `sys_dict_data` VALUES (4, 1, '显示', '0', 'sys_show_hide', '', 'primary', 'Y', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '显示菜单');
INSERT INTO `sys_dict_data` VALUES (5, 2, '隐藏', '1', 'sys_show_hide', '', 'danger', 'N', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '隐藏菜单');
INSERT INTO `sys_dict_data` VALUES (6, 1, '正常', '0', 'sys_normal_disable', '', 'primary', 'Y', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '正常状态');
INSERT INTO `sys_dict_data` VALUES (7, 2, '停用', '1', 'sys_normal_disable', '', 'danger', 'N', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '停用状态');
INSERT INTO `sys_dict_data` VALUES (8, 1, '正常', '0', 'sys_job_status', '', 'primary', 'Y', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '正常状态');
INSERT INTO `sys_dict_data` VALUES (9, 2, '暂停', '1', 'sys_job_status', '', 'danger', 'N', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '停用状态');
INSERT INTO `sys_dict_data` VALUES (10, 1, '默认', 'DEFAULT', 'sys_job_group', '', '', 'Y', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '默认分组');
INSERT INTO `sys_dict_data` VALUES (11, 2, '系统', 'SYSTEM', 'sys_job_group', '', '', 'N', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '系统分组');
INSERT INTO `sys_dict_data` VALUES (12, 1, '是', 'Y', 'sys_yes_no', '', 'primary', 'Y', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '系统默认是');
INSERT INTO `sys_dict_data` VALUES (13, 2, '否', 'N', 'sys_yes_no', '', 'danger', 'N', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '系统默认否');
INSERT INTO `sys_dict_data` VALUES (14, 1, '通知', '1', 'sys_notice_type', '', 'warning', 'Y', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '通知');
INSERT INTO `sys_dict_data` VALUES (15, 2, '公告', '2', 'sys_notice_type', '', 'success', 'N', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '公告');
INSERT INTO `sys_dict_data` VALUES (16, 1, '正常', '0', 'sys_notice_status', '', 'primary', 'Y', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '正常状态');
INSERT INTO `sys_dict_data` VALUES (17, 2, '关闭', '1', 'sys_notice_status', '', 'danger', 'N', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '关闭状态');
INSERT INTO `sys_dict_data` VALUES (18, 99, '其他', '0', 'sys_oper_type', '', 'info', 'N', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '其他操作');
INSERT INTO `sys_dict_data` VALUES (19, 1, '新增', '1', 'sys_oper_type', '', 'info', 'N', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '新增操作');
INSERT INTO `sys_dict_data` VALUES (20, 2, '修改', '2', 'sys_oper_type', '', 'info', 'N', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '修改操作');
INSERT INTO `sys_dict_data` VALUES (21, 3, '删除', '3', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '删除操作');
INSERT INTO `sys_dict_data` VALUES (22, 4, '授权', '4', 'sys_oper_type', '', 'primary', 'N', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '授权操作');
INSERT INTO `sys_dict_data` VALUES (23, 5, '导出', '5', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '导出操作');
INSERT INTO `sys_dict_data` VALUES (24, 6, '导入', '6', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '导入操作');
INSERT INTO `sys_dict_data` VALUES (25, 7, '强退', '7', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '强退操作');
INSERT INTO `sys_dict_data` VALUES (26, 8, '生成代码', '8', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '生成操作');
INSERT INTO `sys_dict_data` VALUES (27, 9, '清空数据', '9', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '清空操作');
INSERT INTO `sys_dict_data` VALUES (28, 1, '成功', '0', 'sys_common_status', '', 'primary', 'N', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '正常状态');
INSERT INTO `sys_dict_data` VALUES (29, 2, '失败', '1', 'sys_common_status', '', 'danger', 'N', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '停用状态');

-- ----------------------------
-- Table structure for sys_dict_type
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_type`;
CREATE TABLE `sys_dict_type`  (
  `dict_id` bigint NOT NULL AUTO_INCREMENT COMMENT '字典主键',
  `dict_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '字典名称',
  `dict_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '字典类型',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`dict_id`) USING BTREE,
  UNIQUE INDEX `dict_type`(`dict_type` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 100 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '字典类型表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_dict_type
-- ----------------------------
INSERT INTO `sys_dict_type` VALUES (1, '用户性别', 'sys_user_sex', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '用户性别列表');
INSERT INTO `sys_dict_type` VALUES (2, '菜单状态', 'sys_show_hide', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '菜单状态列表');
INSERT INTO `sys_dict_type` VALUES (3, '系统开关', 'sys_normal_disable', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '系统开关列表');
INSERT INTO `sys_dict_type` VALUES (4, '任务状态', 'sys_job_status', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '任务状态列表');
INSERT INTO `sys_dict_type` VALUES (5, '任务分组', 'sys_job_group', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '任务分组列表');
INSERT INTO `sys_dict_type` VALUES (6, '系统是否', 'sys_yes_no', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '系统是否列表');
INSERT INTO `sys_dict_type` VALUES (7, '通知类型', 'sys_notice_type', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '通知类型列表');
INSERT INTO `sys_dict_type` VALUES (8, '通知状态', 'sys_notice_status', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '通知状态列表');
INSERT INTO `sys_dict_type` VALUES (9, '操作类型', 'sys_oper_type', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '操作类型列表');
INSERT INTO `sys_dict_type` VALUES (10, '系统状态', 'sys_common_status', '0', 'admin', '2026-12-05 09:44:19', '', NULL, '登录状态列表');

-- ----------------------------
-- Table structure for sys_job
-- ----------------------------
DROP TABLE IF EXISTS `sys_job`;
CREATE TABLE `sys_job`  (
  `job_id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `job_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '任务名称',
  `job_group` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'DEFAULT' COMMENT '任务组名',
  `invoke_target` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '调用目标字符串',
  `cron_expression` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT 'cron执行表达式',
  `misfire_policy` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '3' COMMENT '计划执行错误策略（1立即执行 2执行一次 3放弃执行）',
  `concurrent` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '1' COMMENT '是否并发执行（0允许 1禁止）',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '0' COMMENT '状态（0正常 1暂停）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '备注信息',
  PRIMARY KEY (`job_id`, `job_name`, `job_group`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 101 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '定时任务调度表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_job
-- ----------------------------

-- ----------------------------
-- Table structure for sys_job_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_job_log`;
CREATE TABLE `sys_job_log`  (
  `job_log_id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务日志ID',
  `job_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '任务名称',
  `job_group` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '任务组名',
  `invoke_target` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '调用目标字符串',
  `job_message` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '日志信息',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '0' COMMENT '执行状态（0正常 1失败）',
  `exception_info` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '异常信息',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`job_log_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '定时任务调度日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_job_log
-- ----------------------------
INSERT INTO `sys_job_log` VALUES (1, 'GY smoke 099c9bfd66f9', 'DEFAULT', 'adminCacheTask.refresh()', 'GY smoke 099c9bfd66f9 总共耗时：11毫秒', '0', '', '2026-12-05 10:05:57');

-- ----------------------------
-- Table structure for sys_logininfor
-- ----------------------------
DROP TABLE IF EXISTS `sys_logininfor`;
CREATE TABLE `sys_logininfor`  (
  `info_id` bigint NOT NULL AUTO_INCREMENT COMMENT '访问ID',
  `user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '用户账号',
  `ipaddr` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '登录IP地址',
  `login_location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '登录地点',
  `browser` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '浏览器类型',
  `os` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '操作系统',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '0' COMMENT '登录状态（0成功 1失败）',
  `msg` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '提示消息',
  `login_time` datetime NULL DEFAULT NULL COMMENT '访问时间',
  PRIMARY KEY (`info_id`) USING BTREE,
  INDEX `idx_sys_logininfor_s`(`status` ASC) USING BTREE,
  INDEX `idx_sys_logininfor_lt`(`login_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 131 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统访问记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_logininfor
-- ----------------------------
INSERT INTO `sys_logininfor` VALUES (100, '123', '127.0.0.1', '内网IP', 'Mozilla', 'Windows 10', '1', '后台认证失败', '2026-12-05 10:00:14');
INSERT INTO `sys_logininfor` VALUES (101, '123', '127.0.0.1', '内网IP', 'Mozilla', 'Windows 10', '0', '后台登录成功', '2026-12-05 10:03:15');
INSERT INTO `sys_logininfor` VALUES (102, '123', '127.0.0.1', '内网IP', 'Mozilla', 'Windows 10', '0', '后台登录成功', '2026-12-05 10:05:53');
INSERT INTO `sys_logininfor` VALUES (103, '123', '127.0.0.1', '内网IP', 'Mozilla', 'Windows 10', '0', '后台登录成功', '2026-12-05 10:09:27');
INSERT INTO `sys_logininfor` VALUES (104, 'admin', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '1', '后台认证失败', '2026-12-05 10:14:36');
INSERT INTO `sys_logininfor` VALUES (105, 'admin', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '1', '后台认证失败', '2026-12-05 10:14:37');
INSERT INTO `sys_logininfor` VALUES (106, 'admin', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '1', '后台认证失败', '2026-12-05 10:14:38');
INSERT INTO `sys_logininfor` VALUES (107, '123', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '0', '后台登录成功', '2026-12-05 12:24:30');
INSERT INTO `sys_logininfor` VALUES (108, 'admin', '127.0.0.1', '内网IP', 'Mozilla', 'Windows 10', '1', '后台认证失败', '2026-12-05 13:02:11');
INSERT INTO `sys_logininfor` VALUES (109, '123', '127.0.0.1', '内网IP', 'Mozilla', 'Windows 10', '0', '后台登录成功', '2026-12-05 13:05:46');
INSERT INTO `sys_logininfor` VALUES (110, '123', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '0', '后台登录成功', '2026-12-05 13:16:19');
INSERT INTO `sys_logininfor` VALUES (111, '123', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '0', '后台登录成功', '2026-12-05 13:16:21');
INSERT INTO `sys_logininfor` VALUES (112, 'admin', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '1', '后台认证失败', '2026-12-05 13:19:40');
INSERT INTO `sys_logininfor` VALUES (113, 'admin', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '1', '后台认证失败', '2026-12-05 13:19:48');
INSERT INTO `sys_logininfor` VALUES (114, 'codex-invalid-diagnostic-user', '127.0.0.1', '内网IP', 'Mozilla', 'Windows 10', '1', '后台认证失败', '2026-12-05 13:20:50');
INSERT INTO `sys_logininfor` VALUES (115, 'admin', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '1', '后台认证失败', '2026-12-05 13:21:38');
INSERT INTO `sys_logininfor` VALUES (116, 'admin', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '1', '后台认证失败', '2026-12-05 13:21:39');
INSERT INTO `sys_logininfor` VALUES (117, 'admin', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '1', '后台认证失败', '2026-12-05 13:21:40');
INSERT INTO `sys_logininfor` VALUES (118, 'admin', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '1', '后台认证失败', '2026-12-05 13:21:42');
INSERT INTO `sys_logininfor` VALUES (119, 'admin', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '1', '后台认证失败', '2026-12-05 13:21:43');
INSERT INTO `sys_logininfor` VALUES (120, '123', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '0', '后台登录成功', '2026-12-05 13:21:54');
INSERT INTO `sys_logininfor` VALUES (121, 'admin', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '1', '后台认证失败', '2026-12-05 14:49:10');
INSERT INTO `sys_logininfor` VALUES (122, 'admin', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '1', '后台认证失败', '2026-12-05 14:49:19');
INSERT INTO `sys_logininfor` VALUES (123, 'admin', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '1', '后台认证失败', '2026-12-05 14:49:29');
INSERT INTO `sys_logininfor` VALUES (124, 'admin', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '1', '后台认证失败', '2026-12-05 14:51:10');
INSERT INTO `sys_logininfor` VALUES (125, 'admin', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '1', '后台认证失败', '2026-12-05 14:52:13');
INSERT INTO `sys_logininfor` VALUES (126, 'admin', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '1', '后台认证失败', '2026-12-05 14:52:31');
INSERT INTO `sys_logininfor` VALUES (127, 'admin', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '0', '后台登录成功', '2026-12-05 14:53:38');
INSERT INTO `sys_logininfor` VALUES (128, 'admin', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '0', '后台登录成功', '2026-12-05 14:56:48');
INSERT INTO `sys_logininfor` VALUES (129, 'admin', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '0', '后台登录成功', '2026-12-05 15:36:20');
INSERT INTO `sys_logininfor` VALUES (130, 'admin', '127.0.0.1', '内网IP', 'Chrome 15', 'Windows 10', '0', '后台登录成功', '2026-12-05 16:23:04');

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu`  (
  `menu_id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `menu_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '菜单名称',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父菜单ID',
  `order_num` int NULL DEFAULT 0 COMMENT '显示顺序',
  `path` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '路由地址',
  `component` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '组件路径',
  `query` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '路由参数',
  `is_frame` int NULL DEFAULT 1 COMMENT '是否为外链（0是 1否）',
  `is_cache` int NULL DEFAULT 0 COMMENT '是否缓存（0缓存 1不缓存）',
  `menu_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '菜单类型（M目录 C菜单 F按钮）',
  `visible` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '0' COMMENT '菜单状态（0显示 1隐藏）',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '0' COMMENT '菜单状态（0正常 1停用）',
  `perms` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '权限标识',
  `icon` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '#' COMMENT '菜单图标',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '备注',
  PRIMARY KEY (`menu_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2009 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '菜单权限表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_menu
-- ----------------------------
INSERT INTO `sys_menu` VALUES (1, '系统管理', 0, 1, 'system', NULL, '', 1, 0, 'M', '0', '0', '', 'system', 'admin', '2026-12-05 09:44:19', '', NULL, '系统管理目录');
INSERT INTO `sys_menu` VALUES (2, '系统监控', 0, 2, 'monitor', NULL, '', 1, 0, 'M', '0', '0', '', 'monitor', 'admin', '2026-12-05 09:44:19', '', NULL, '系统监控目录');
INSERT INTO `sys_menu` VALUES (100, '用户管理', 1, 1, 'user', 'system/user/index', '', 1, 0, 'C', '0', '0', 'system:user:list', 'user', 'admin', '2026-12-05 09:44:19', '', NULL, '用户管理菜单');
INSERT INTO `sys_menu` VALUES (101, '角色管理', 1, 2, 'role', 'system/role/index', '', 1, 0, 'C', '0', '0', 'system:role:list', 'peoples', 'admin', '2026-12-05 09:44:19', '', NULL, '角色管理菜单');
INSERT INTO `sys_menu` VALUES (102, '菜单管理', 1, 3, 'menu', 'system/menu/index', '', 1, 0, 'C', '0', '0', 'system:menu:list', 'tree-table', 'admin', '2026-12-05 09:44:19', '', NULL, '菜单管理菜单');
INSERT INTO `sys_menu` VALUES (103, '部门管理', 1, 4, 'dept', 'system/dept/index', '', 1, 0, 'C', '0', '0', 'system:dept:list', 'tree', 'admin', '2026-12-05 09:44:19', '', NULL, '部门管理菜单');
INSERT INTO `sys_menu` VALUES (104, '岗位管理', 1, 5, 'post', 'system/post/index', '', 1, 0, 'C', '0', '0', 'system:post:list', 'post', 'admin', '2026-12-05 09:44:19', '', NULL, '岗位管理菜单');
INSERT INTO `sys_menu` VALUES (105, '字典管理', 1, 6, 'dict', 'system/dict/index', '', 1, 0, 'C', '0', '0', 'system:dict:list', 'dict', 'admin', '2026-12-05 09:44:19', '', NULL, '字典管理菜单');
INSERT INTO `sys_menu` VALUES (106, '参数设置', 1, 7, 'config', 'system/config/index', '', 1, 0, 'C', '0', '0', 'system:config:list', 'edit', 'admin', '2026-12-05 09:44:19', '', NULL, '参数设置菜单');
INSERT INTO `sys_menu` VALUES (107, '通知公告', 1, 8, 'notice', 'system/notice/index', '', 1, 0, 'C', '0', '0', 'system:notice:list', 'message', 'admin', '2026-12-05 09:44:19', '', NULL, '通知公告菜单');
INSERT INTO `sys_menu` VALUES (108, '日志管理', 1, 9, 'log', '', '', 1, 0, 'M', '0', '0', '', 'log', 'admin', '2026-12-05 09:44:19', '', NULL, '日志管理菜单');
INSERT INTO `sys_menu` VALUES (109, '在线用户', 2, 1, 'online', 'monitor/online/index', '', 1, 0, 'C', '0', '0', 'monitor:online:list', 'online', 'admin', '2026-12-05 09:44:19', '', NULL, '在线用户菜单');
INSERT INTO `sys_menu` VALUES (110, '定时任务', 2, 2, 'job', 'monitor/job/index', '', 1, 0, 'C', '0', '0', 'monitor:job:list', 'job', 'admin', '2026-12-05 09:44:19', '', NULL, '定时任务菜单');
INSERT INTO `sys_menu` VALUES (111, '数据监控', 2, 3, 'druid', 'monitor/druid/index', '', 1, 0, 'C', '0', '0', 'monitor:druid:list', 'druid', 'admin', '2026-12-05 09:44:19', '', NULL, '数据监控菜单');
INSERT INTO `sys_menu` VALUES (112, '服务监控', 2, 4, 'server', 'monitor/server/index', '', 1, 0, 'C', '0', '0', 'monitor:server:list', 'server', 'admin', '2026-12-05 09:44:19', '', NULL, '服务监控菜单');
INSERT INTO `sys_menu` VALUES (113, '缓存监控', 2, 5, 'cache', 'monitor/cache/index', '', 1, 0, 'C', '0', '0', 'monitor:cache:list', 'redis', 'admin', '2026-12-05 09:44:19', '', NULL, '缓存监控菜单');
INSERT INTO `sys_menu` VALUES (114, '缓存列表', 2, 6, 'cacheList', 'monitor/cache/list', '', 1, 0, 'C', '0', '0', 'monitor:cache:list', 'redis-list', 'admin', '2026-12-05 09:44:19', '', NULL, '缓存列表菜单');
INSERT INTO `sys_menu` VALUES (500, '操作日志', 108, 1, 'operlog', 'monitor/operlog/index', '', 1, 0, 'C', '0', '0', 'monitor:operlog:list', 'form', 'admin', '2026-12-05 09:44:19', '', NULL, '操作日志菜单');
INSERT INTO `sys_menu` VALUES (501, '登录日志', 108, 2, 'logininfor', 'monitor/logininfor/index', '', 1, 0, 'C', '0', '0', 'monitor:logininfor:list', 'logininfor', 'admin', '2026-12-05 09:44:19', '', NULL, '登录日志菜单');
INSERT INTO `sys_menu` VALUES (1000, '用户查询', 100, 1, '', '', '', 1, 0, 'F', '0', '0', 'system:user:query', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1001, '用户新增', 100, 2, '', '', '', 1, 0, 'F', '0', '0', 'system:user:add', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1002, '用户修改', 100, 3, '', '', '', 1, 0, 'F', '0', '0', 'system:user:edit', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1003, '用户删除', 100, 4, '', '', '', 1, 0, 'F', '0', '0', 'system:user:remove', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1004, '用户导出', 100, 5, '', '', '', 1, 0, 'F', '0', '0', 'system:user:export', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1005, '用户导入', 100, 6, '', '', '', 1, 0, 'F', '0', '0', 'system:user:import', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1006, '重置密码', 100, 7, '', '', '', 1, 0, 'F', '0', '0', 'system:user:resetPwd', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1007, '角色查询', 101, 1, '', '', '', 1, 0, 'F', '0', '0', 'system:role:query', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1008, '角色新增', 101, 2, '', '', '', 1, 0, 'F', '0', '0', 'system:role:add', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1009, '角色修改', 101, 3, '', '', '', 1, 0, 'F', '0', '0', 'system:role:edit', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1010, '角色删除', 101, 4, '', '', '', 1, 0, 'F', '0', '0', 'system:role:remove', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1011, '角色导出', 101, 5, '', '', '', 1, 0, 'F', '0', '0', 'system:role:export', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1012, '菜单查询', 102, 1, '', '', '', 1, 0, 'F', '0', '0', 'system:menu:query', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1013, '菜单新增', 102, 2, '', '', '', 1, 0, 'F', '0', '0', 'system:menu:add', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1014, '菜单修改', 102, 3, '', '', '', 1, 0, 'F', '0', '0', 'system:menu:edit', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1015, '菜单删除', 102, 4, '', '', '', 1, 0, 'F', '0', '0', 'system:menu:remove', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1016, '部门查询', 103, 1, '', '', '', 1, 0, 'F', '0', '0', 'system:dept:query', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1017, '部门新增', 103, 2, '', '', '', 1, 0, 'F', '0', '0', 'system:dept:add', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1018, '部门修改', 103, 3, '', '', '', 1, 0, 'F', '0', '0', 'system:dept:edit', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1019, '部门删除', 103, 4, '', '', '', 1, 0, 'F', '0', '0', 'system:dept:remove', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1020, '岗位查询', 104, 1, '', '', '', 1, 0, 'F', '0', '0', 'system:post:query', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1021, '岗位新增', 104, 2, '', '', '', 1, 0, 'F', '0', '0', 'system:post:add', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1022, '岗位修改', 104, 3, '', '', '', 1, 0, 'F', '0', '0', 'system:post:edit', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1023, '岗位删除', 104, 4, '', '', '', 1, 0, 'F', '0', '0', 'system:post:remove', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1024, '岗位导出', 104, 5, '', '', '', 1, 0, 'F', '0', '0', 'system:post:export', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1025, '字典查询', 105, 1, '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:query', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1026, '字典新增', 105, 2, '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:add', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1027, '字典修改', 105, 3, '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:edit', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1028, '字典删除', 105, 4, '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:remove', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1029, '字典导出', 105, 5, '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:export', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1030, '参数查询', 106, 1, '#', '', '', 1, 0, 'F', '0', '0', 'system:config:query', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1031, '参数新增', 106, 2, '#', '', '', 1, 0, 'F', '0', '0', 'system:config:add', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1032, '参数修改', 106, 3, '#', '', '', 1, 0, 'F', '0', '0', 'system:config:edit', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1033, '参数删除', 106, 4, '#', '', '', 1, 0, 'F', '0', '0', 'system:config:remove', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1034, '参数导出', 106, 5, '#', '', '', 1, 0, 'F', '0', '0', 'system:config:export', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1035, '公告查询', 107, 1, '#', '', '', 1, 0, 'F', '0', '0', 'system:notice:query', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1036, '公告新增', 107, 2, '#', '', '', 1, 0, 'F', '0', '0', 'system:notice:add', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1037, '公告修改', 107, 3, '#', '', '', 1, 0, 'F', '0', '0', 'system:notice:edit', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1038, '公告删除', 107, 4, '#', '', '', 1, 0, 'F', '0', '0', 'system:notice:remove', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1039, '操作查询', 500, 1, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:query', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1040, '操作删除', 500, 2, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:remove', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1041, '日志导出', 500, 3, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:export', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1042, '登录查询', 501, 1, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:query', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1043, '登录删除', 501, 2, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:remove', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1044, '日志导出', 501, 3, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:export', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1045, '账户解锁', 501, 4, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:unlock', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1046, '在线查询', 109, 1, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:online:query', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1047, '批量强退', 109, 2, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:online:batchLogout', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1048, '单条强退', 109, 3, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:online:forceLogout', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1049, '任务查询', 110, 1, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:job:query', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1050, '任务新增', 110, 2, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:job:add', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1051, '任务修改', 110, 3, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:job:edit', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1052, '任务删除', 110, 4, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:job:remove', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1053, '状态修改', 110, 5, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:job:changeStatus', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1054, '任务导出', 110, 6, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:job:export', '#', 'admin', '2026-12-05 09:44:19', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2000, '内容管理', 0, 3, 'blog', NULL, NULL, 1, 0, 'M', '0', '0', '', 'tool', '', NULL, '123', '2026-12-05 12:30:41', '');
INSERT INTO `sys_menu` VALUES (2001, '文章管理', 2000, 1, 'article', 'blog/article', NULL, 1, 0, 'C', '0', '0', 'blog:article:list', 'edit', '', NULL, '', NULL, '');
INSERT INTO `sys_menu` VALUES (2002, '评论管理', 2000, 2, 'comment', 'message/comment', NULL, 1, 0, 'C', '0', '0', 'blog:comment:list', 'message', '', NULL, 'admin', '2026-12-05 14:56:04', '');
INSERT INTO `sys_menu` VALUES (2003, '分类管理', 2000, 3, 'category', 'blog/category', NULL, 1, 0, 'C', '0', '0', 'blog:category:list', 'tree', '', NULL, '', NULL, '');
INSERT INTO `sys_menu` VALUES (2004, '标签管理', 2000, 4, 'tag', 'blog/tag', NULL, 1, 0, 'C', '0', '0', 'blog:tag:list', 'dict', '', NULL, '123', '2026-12-05 13:56:47', '');
INSERT INTO `sys_menu` VALUES (2005, '网站设置', 2000, 5, 'webConfig', 'system/WebConfig/index', NULL, 1, 0, 'C', '0', '0', 'blog:website:list', 'international', '', NULL, '123', '2026-12-05 13:57:02', '');
INSERT INTO `sys_menu` VALUES (2006, '博客设置', 2000, 6, 'systemConfig', 'system/SystemConfig/index', NULL, 1, 0, 'C', '0', '0', 'blog:config:list', 'switch', '', NULL, '', NULL, '');
INSERT INTO `sys_menu` VALUES (2007, '博客用户', 2000, 7, 'users', 'user/user', NULL, 1, 0, 'C', '0', '0', 'blog:user:list', 'user', '', NULL, '', NULL, '');
INSERT INTO `sys_menu` VALUES (2008, '友链管理', 2000, 8, 'friendLink', 'blog/friendLink', NULL, 1, 0, 'C', '0', '0', 'blog:friendLink:list', 'link', '', NULL, 'admin', '2026-12-05 15:40:49', '');

-- ----------------------------
-- Table structure for sys_notice
-- ----------------------------
DROP TABLE IF EXISTS `sys_notice`;
CREATE TABLE `sys_notice`  (
  `notice_id` int NOT NULL AUTO_INCREMENT COMMENT '公告ID',
  `notice_title` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '公告标题',
  `notice_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '公告类型（1通知 2公告）',
  `notice_content` longblob NULL COMMENT '公告内容',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '0' COMMENT '公告状态（0正常 1关闭）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`notice_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '通知公告表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_notice
-- ----------------------------

-- ----------------------------
-- Table structure for sys_oper_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_oper_log`;
CREATE TABLE `sys_oper_log`  (
  `oper_id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志主键',
  `title` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '模块标题',
  `business_type` int NULL DEFAULT 0 COMMENT '业务类型（0其它 1新增 2修改 3删除）',
  `method` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '方法名称',
  `request_method` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '请求方式',
  `operator_type` int NULL DEFAULT 0 COMMENT '操作类别（0其它 1后台用户 2手机端用户）',
  `oper_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '操作人员',
  `dept_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '部门名称',
  `oper_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '请求URL',
  `oper_ip` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '主机地址',
  `oper_location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '操作地点',
  `oper_param` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '请求参数',
  `json_result` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '返回参数',
  `status` int NULL DEFAULT 0 COMMENT '操作状态（0正常 1异常）',
  `error_msg` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '错误消息',
  `oper_time` datetime NULL DEFAULT NULL COMMENT '操作时间',
  `cost_time` bigint NULL DEFAULT 0 COMMENT '消耗时间',
  PRIMARY KEY (`oper_id`) USING BTREE,
  INDEX `idx_sys_oper_log_bt`(`business_type` ASC) USING BTREE,
  INDEX `idx_sys_oper_log_s`(`status` ASC) USING BTREE,
  INDEX `idx_sys_oper_log_ot`(`oper_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 119 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '操作日志记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_oper_log
-- ----------------------------
INSERT INTO `sys_oper_log` VALUES (100, '定时任务', 1, 'cn.qingweico.admin.ruoyi.quartz.controller.SysJobController.add()', 'POST', 1, '123', NULL, '/monitor/job', '127.0.0.1', '内网IP', '{\"concurrent\":\"1\",\"createBy\":\"123\",\"cronExpression\":\"0 0 3 * * ?\",\"invokeTarget\":\"adminCacheTask.refresh()\",\"jobGroup\":\"DEFAULT\",\"jobId\":100,\"jobName\":\"GY smoke 099c9bfd66f9\",\"misfirePolicy\":\"3\",\"nextValidTime\":\"2026-12-06 03:00:00\",\"params\":{},\"status\":\"1\"}', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-12-05 10:05:56', 37);
INSERT INTO `sys_oper_log` VALUES (101, '定时任务', 2, 'cn.qingweico.admin.ruoyi.quartz.controller.SysJobController.run()', 'PUT', 1, '123', NULL, '/monitor/job/run', '127.0.0.1', '内网IP', '{\"jobGroup\":\"DEFAULT\",\"jobId\":100,\"misfirePolicy\":\"0\",\"params\":{}}', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-12-05 10:05:57', 6);
INSERT INTO `sys_oper_log` VALUES (102, '定时任务', 3, 'cn.qingweico.admin.ruoyi.quartz.controller.SysJobController.remove()', 'DELETE', 1, '123', NULL, '/monitor/job/100', '127.0.0.1', '内网IP', '{}', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-12-05 10:05:57', 11);
INSERT INTO `sys_oper_log` VALUES (103, '用户头像', 2, 'cn.qingweico.admin.ruoyi.web.controller.system.SysProfileController.avatar()', 'POST', 1, '123', NULL, '/system/user/profile/avatar', '127.0.0.1', '内网IP', '', '{\"msg\":\"操作成功\",\"imgUrl\":\"/profile/avatar/2026/12/05/blob_20261205122543A001.png\",\"code\":200}', 0, NULL, '2026-12-05 12:25:43', 146);
INSERT INTO `sys_oper_log` VALUES (104, '用户头像', 2, 'cn.qingweico.admin.ruoyi.web.controller.system.SysProfileController.avatar()', 'POST', 1, '123', NULL, '/system/user/profile/avatar', '127.0.0.1', '内网IP', '', '{\"msg\":\"操作成功\",\"imgUrl\":\"/profile/avatar/2026/12/05/blob_20261205122549A002.png\",\"code\":200}', 0, NULL, '2026-12-05 12:25:49', 14);
INSERT INTO `sys_oper_log` VALUES (105, '菜单管理', 2, 'cn.qingweico.admin.ruoyi.web.controller.system.SysMenuController.edit()', 'PUT', 1, '123', NULL, '/system/menu', '127.0.0.1', '内网IP', '{\"children\":[],\"icon\":\"tool\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2000,\"menuName\":\"内容管理\",\"menuType\":\"M\",\"orderNum\":3,\"params\":{},\"parentId\":0,\"path\":\"blog\",\"perms\":\"\",\"status\":\"0\",\"updateBy\":\"123\",\"visible\":\"0\"}', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-12-05 12:30:41', 54);
INSERT INTO `sys_oper_log` VALUES (106, '岗位管理', 5, 'cn.qingweico.admin.ruoyi.web.controller.system.SysPostController.export()', 'POST', 1, '123', NULL, '/system/post/export', '127.0.0.1', '内网IP', '{\"pageSize\":\"10\",\"pageNum\":\"1\"}', NULL, 0, NULL, '2026-12-05 13:55:48', 375);
INSERT INTO `sys_oper_log` VALUES (107, '菜单管理', 2, 'cn.qingweico.admin.ruoyi.web.controller.system.SysMenuController.edit()', 'PUT', 1, '123', NULL, '/system/menu', '127.0.0.1', '内网IP', '{\"children\":[],\"component\":\"blog/tag\",\"icon\":\"dict\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2004,\"menuName\":\"标签管理\",\"menuType\":\"C\",\"orderNum\":4,\"params\":{},\"parentId\":2000,\"path\":\"tag\",\"perms\":\"blog:tag:list\",\"status\":\"0\",\"updateBy\":\"123\",\"visible\":\"0\"}', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-12-05 13:56:47', 27);
INSERT INTO `sys_oper_log` VALUES (108, '菜单管理', 2, 'cn.qingweico.admin.ruoyi.web.controller.system.SysMenuController.edit()', 'PUT', 1, '123', NULL, '/system/menu', '127.0.0.1', '内网IP', '{\"children\":[],\"component\":\"system/WebConfig/index\",\"icon\":\"international\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2005,\"menuName\":\"网站设置\",\"menuType\":\"C\",\"orderNum\":5,\"params\":{},\"parentId\":2000,\"path\":\"webConfig\",\"perms\":\"blog:website:list\",\"status\":\"0\",\"updateBy\":\"123\",\"visible\":\"0\"}', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-12-05 13:57:02', 33);
INSERT INTO `sys_oper_log` VALUES (109, '用户头像', 2, 'cn.qingweico.admin.ruoyi.web.controller.system.SysProfileController.avatar()', 'POST', 1, 'admin', NULL, '/system/user/profile/avatar', '127.0.0.1', '内网IP', '', '{\"msg\":\"操作成功\",\"imgUrl\":\"/profile/avatar/2026/12/05/blob_20261205145543A001.png\",\"code\":200}', 0, NULL, '2026-12-05 14:55:43', 46);
INSERT INTO `sys_oper_log` VALUES (110, '菜单管理', 2, 'cn.qingweico.admin.ruoyi.web.controller.system.SysMenuController.edit()', 'PUT', 1, 'admin', NULL, '/system/menu', '127.0.0.1', '内网IP', '{\"children\":[],\"component\":\"message/comment\",\"icon\":\"message\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2002,\"menuName\":\"评论管理\",\"menuType\":\"C\",\"orderNum\":2,\"params\":{},\"parentId\":2000,\"path\":\"comment\",\"perms\":\"blog:comment:list\",\"status\":\"0\",\"updateBy\":\"admin\",\"visible\":\"0\"}', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-12-05 14:56:04', 20);
INSERT INTO `sys_oper_log` VALUES (111, '菜单管理', 2, 'cn.qingweico.admin.ruoyi.web.controller.system.SysMenuController.edit()', 'PUT', 1, 'admin', NULL, '/system/menu', '127.0.0.1', '内网IP', '{\"children\":[],\"component\":\"blog/friendLink\",\"icon\":\"link\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2008,\"menuName\":\"友链管理\",\"menuType\":\"C\",\"orderNum\":8,\"params\":{},\"parentId\":2000,\"path\":\"friendLink\",\"perms\":\"blog:friendLink:list\",\"status\":\"0\",\"updateBy\":\"admin\",\"visible\":\"0\"}', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-12-05 15:40:49', 51);
INSERT INTO `sys_oper_log` VALUES (112, '部门管理', 1, 'cn.qingweico.admin.ruoyi.web.controller.system.SysDeptController.add()', 'POST', 1, 'admin', NULL, '/system/dept', '127.0.0.1', '内网IP', '{\"ancestors\":\"0,100\",\"children\":[],\"createBy\":\"admin\",\"deptName\":\"123\",\"email\":\"17796706221@163.com\",\"leader\":\"132\",\"orderNum\":1,\"params\":{},\"parentId\":100,\"phone\":\"17796706221\",\"status\":\"0\"}', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-12-05 16:23:39', 73);
INSERT INTO `sys_oper_log` VALUES (113, '部门管理', 2, 'cn.qingweico.admin.ruoyi.web.controller.system.SysDeptController.edit()', 'PUT', 1, 'admin', NULL, '/system/dept', '127.0.0.1', '内网IP', '{\"ancestors\":\"0,100\",\"children\":[],\"deptId\":200,\"deptName\":\"123\",\"email\":\"17796706221@163.com\",\"leader\":\"132\",\"orderNum\":1,\"params\":{},\"parentId\":100,\"parentName\":\"Golden Years\",\"phone\":\"17796706221\",\"status\":\"0\",\"updateBy\":\"admin\"}', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-12-05 16:23:46', 23);
INSERT INTO `sys_oper_log` VALUES (114, '岗位管理', 1, 'cn.qingweico.admin.ruoyi.web.controller.system.SysPostController.add()', 'POST', 1, 'admin', NULL, '/system/post', '127.0.0.1', '内网IP', '{\"createBy\":\"admin\",\"flag\":false,\"params\":{},\"postCode\":\"123\",\"postId\":1,\"postName\":\"123\",\"postSort\":0,\"remark\":\"213\",\"status\":\"0\"}', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-12-05 16:24:16', 13);
INSERT INTO `sys_oper_log` VALUES (115, '岗位管理', 2, 'cn.qingweico.admin.ruoyi.web.controller.system.SysPostController.edit()', 'PUT', 1, 'admin', NULL, '/system/post', '127.0.0.1', '内网IP', '{\"createBy\":\"admin\",\"createTime\":\"2026-12-05 16:24:16\",\"flag\":false,\"params\":{},\"postCode\":\"123\",\"postId\":1,\"postName\":\"123\",\"postSort\":0,\"remark\":\"213\",\"status\":\"0\",\"updateBy\":\"admin\"}', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-12-05 16:24:18', 7);
INSERT INTO `sys_oper_log` VALUES (116, '字典类型', 9, 'cn.qingweico.admin.ruoyi.web.controller.system.SysDictTypeController.refreshCache()', 'DELETE', 1, 'admin', NULL, '/system/dict/type/refreshCache', '127.0.0.1', '内网IP', '{}', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-12-05 16:24:22', 4);
INSERT INTO `sys_oper_log` VALUES (117, '字典类型', 9, 'cn.qingweico.admin.ruoyi.web.controller.system.SysDictTypeController.refreshCache()', 'DELETE', 1, 'admin', NULL, '/system/dict/type/refreshCache', '127.0.0.1', '内网IP', '{}', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-12-05 16:24:22', 2);
INSERT INTO `sys_oper_log` VALUES (118, '参数管理', 1, 'cn.qingweico.admin.ruoyi.web.controller.system.SysConfigController.add()', 'POST', 1, 'admin', NULL, '/system/config', '127.0.0.1', '内网IP', '{\"configKey\":\"123\",\"configName\":\"123\",\"configType\":\"Y\",\"configValue\":\"1123\",\"createBy\":\"admin\",\"params\":{}}', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-12-05 16:24:42', 9);

-- ----------------------------
-- Table structure for sys_post
-- ----------------------------
DROP TABLE IF EXISTS `sys_post`;
CREATE TABLE `sys_post`  (
  `post_id` bigint NOT NULL AUTO_INCREMENT COMMENT '岗位ID',
  `post_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '岗位编码',
  `post_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '岗位名称',
  `post_sort` int NOT NULL COMMENT '显示顺序',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '状态（0正常 1停用）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`post_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '岗位信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_post
-- ----------------------------
INSERT INTO `sys_post` VALUES (1, '123', '123', 0, '0', 'admin', '2026-12-05 16:24:16', 'admin', '2026-12-05 16:24:18', '213');

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `role_id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色名称',
  `role_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色权限字符串',
  `role_sort` int NOT NULL COMMENT '显示顺序',
  `data_scope` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '1' COMMENT '数据范围（1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限）',
  `menu_check_strictly` tinyint(1) NULL DEFAULT 1 COMMENT '菜单树选择项是否关联显示',
  `dept_check_strictly` tinyint(1) NULL DEFAULT 1 COMMENT '部门树选择项是否关联显示',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色状态（0正常 1停用）',
  `del_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`role_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 100 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '角色信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role` VALUES (1, '超级管理员', 'admin', 1, '1', 1, 1, '0', '0', '', NULL, '', NULL, NULL);

-- ----------------------------
-- Table structure for sys_role_dept
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_dept`;
CREATE TABLE `sys_role_dept`  (
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `dept_id` bigint NOT NULL COMMENT '部门ID',
  PRIMARY KEY (`role_id`, `dept_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '角色和部门关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role_dept
-- ----------------------------

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu`  (
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`role_id`, `menu_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '角色和菜单关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role_menu
-- ----------------------------

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `user_id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `dept_id` bigint NULL DEFAULT NULL COMMENT '部门ID',
  `user_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户账号',
  `nick_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户昵称',
  `user_type` varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '00' COMMENT '用户类型（00系统用户）',
  `email` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '用户邮箱',
  `phonenumber` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '手机号码',
  `sex` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '0' COMMENT '用户性别（0男 1女 2未知）',
  `avatar` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '头像地址',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '密码',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '0' COMMENT '帐号状态（0正常 1停用）',
  `del_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `login_ip` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '最后登录IP',
  `login_date` datetime NULL DEFAULT NULL COMMENT '最后登录时间',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 100 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 100, 'admin', '123', '00', '', '', '1', '/profile/avatar/2026/12/05/blob_20261205145543A001.png', '$2a$10$3nX/YswHyVoD0ahYnLApp.uLATKtZrpOKJDtNBm4LswGHlJDDiXJO', '0', '0', NULL, '2024-11-23 20:21:39', '1', '2024-11-23 20:21:37', '1', '2024-11-23 20:21:34', NULL);

-- ----------------------------
-- Table structure for sys_user_post
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_post`;
CREATE TABLE `sys_user_post`  (
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `post_id` bigint NOT NULL COMMENT '岗位ID',
  PRIMARY KEY (`user_id`, `post_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户与岗位关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user_post
-- ----------------------------

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`  (
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`user_id`, `role_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户和角色关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user_role
-- ----------------------------
INSERT INTO `sys_user_role` VALUES (1, 1);

SET FOREIGN_KEY_CHECKS = 1;
