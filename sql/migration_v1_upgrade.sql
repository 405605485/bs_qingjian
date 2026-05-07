-- =============================================================================
-- Campus second-hand trading - DB upgrade v1
-- Target: MySQL 5.7+ / utf8mb4 (可与现有 utf8 库共存，建议库字符集逐步迁 utf8mb4)
--
-- 【手动执行】mysql -u root -p cl27359140 < migration_v1_upgrade.sql
-- 执行前请备份数据库。
--
-- 说明：
-- 1) 首次在已有 cl27359140 库执行；若列已存在会报错，可跳过对应 ALTER 或先查 information_schema。
-- 2) Java 侧已开启 map-underscore-to-camel-case，下列新增列统一使用 snake_case。
-- 3) message_notice 表结构与 MessageController(JdbcTemplate) 中 SQL 一致，必建。
-- 4) user_verify_record.user_id 允许 NULL，便于「注册前发验证码」流水。
-- =============================================================================

USE `cl27359140`;

-- ----------------------------------------------------------------------------- 
-- 1) yonghu：校园认证 / 信用 / 账号状态（与 YonghuEntity 对齐）
-- -----------------------------------------------------------------------------
ALTER TABLE `yonghu`
  ADD COLUMN `email` varchar(200) DEFAULT NULL COMMENT '邮箱' AFTER `money`,
  ADD COLUMN `email_verified` tinyint(4) NOT NULL DEFAULT '0' COMMENT '邮箱是否验证 0否1是' AFTER `email`,
  ADD COLUMN `campus_verified` tinyint(4) NOT NULL DEFAULT '0' COMMENT '校园认证 0否1是' AFTER `email_verified`,
  ADD COLUMN `real_name` varchar(100) DEFAULT NULL COMMENT '真实姓名' AFTER `campus_verified`,
  ADD COLUMN `student_no` varchar(64) DEFAULT NULL COMMENT '学号' AFTER `real_name`,
  ADD COLUMN `identity_status` varchar(32) NOT NULL DEFAULT '未认证' COMMENT '认证状态' AFTER `student_no`,
  ADD COLUMN `credit_score` int(11) NOT NULL DEFAULT '100' COMMENT '信用分' AFTER `identity_status`,
  ADD COLUMN `credit_level` varchar(32) DEFAULT '良好' COMMENT '信用等级' AFTER `credit_score`,
  ADD COLUMN `status` varchar(32) NOT NULL DEFAULT '正常' COMMENT '账号状态' AFTER `credit_level`,
  ADD COLUMN `ban_reason` varchar(500) DEFAULT NULL COMMENT '封禁原因' AFTER `status`,
  ADD COLUMN `ban_until` datetime DEFAULT NULL COMMENT '封禁截止时间' AFTER `ban_reason`,
  ADD COLUMN `trade_success_count` int(11) NOT NULL DEFAULT '0' COMMENT '成交次数' AFTER `ban_until`,
  ADD COLUMN `trade_cancel_count` int(11) NOT NULL DEFAULT '0' COMMENT '取消次数' AFTER `trade_success_count`,
  ADD COLUMN `report_count` int(11) NOT NULL DEFAULT '0' COMMENT '被举报次数' AFTER `trade_cancel_count`,
  ADD COLUMN `violation_count` int(11) NOT NULL DEFAULT '0' COMMENT '违规次数' AFTER `report_count`,
  ADD COLUMN `last_login_time` datetime DEFAULT NULL COMMENT '最近登录时间' AFTER `violation_count`;

ALTER TABLE `yonghu`
  ADD KEY `idx_yonghu_email` (`email`),
  ADD KEY `idx_yonghu_status` (`status`),
  ADD KEY `idx_yonghu_campus` (`campus_verified`);

-- ----------------------------------------------------------------------------- 
-- 2) shangpinxinxi：审核 / 浏览 / 推荐 / 软删（与 ShangpinxinxiEntity 对齐）
-- 已有数据默认已通过，避免线上列表被误过滤；新发布逻辑可在业务层写入「待审核」
-- -----------------------------------------------------------------------------
ALTER TABLE `shangpinxinxi`
  ADD COLUMN `status` varchar(32) NOT NULL DEFAULT '已通过' COMMENT '审核/上架状态' AFTER `alllimittimes`,
  ADD COLUMN `audit_remark` varchar(500) DEFAULT NULL COMMENT '审核备注' AFTER `status`,
  ADD COLUMN `audit_time` datetime DEFAULT NULL COMMENT '审核时间' AFTER `audit_remark`,
  ADD COLUMN `audit_user_id` bigint(20) DEFAULT NULL COMMENT '审核人(管理员id)' AFTER `audit_time`,
  ADD COLUMN `off_shelf_reason` varchar(500) DEFAULT NULL COMMENT '下架原因' AFTER `audit_user_id`,
  ADD COLUMN `clicknum` int(11) NOT NULL DEFAULT '0' COMMENT '点击量' AFTER `off_shelf_reason`,
  ADD COLUMN `recommend_score` decimal(10,4) DEFAULT NULL COMMENT '推荐排序分' AFTER `clicknum`,
  ADD COLUMN `is_deleted` tinyint(4) NOT NULL DEFAULT '0' COMMENT '逻辑删除 0否1是' AFTER `recommend_score`,
  ADD COLUMN `publish_time` datetime DEFAULT NULL COMMENT '发布时间' AFTER `is_deleted`,
  ADD COLUMN `update_time` datetime DEFAULT NULL COMMENT '更新时间' AFTER `publish_time`;

UPDATE `shangpinxinxi` SET `publish_time` = `addtime` WHERE `publish_time` IS NULL;

ALTER TABLE `shangpinxinxi`
  ADD KEY `idx_sp_status_deleted` (`status`, `is_deleted`),
  ADD KEY `idx_sp_publish_time` (`publish_time`),
  ADD KEY `idx_sp_leixing_price` (`shangpinleixing`, `price`);

-- ----------------------------------------------------------------------------- 
-- 3) orders：状态机维度、买卖双方、线下核销（与 OrdersEntity 对齐；保留原 status 兼容旧前端）
-- -----------------------------------------------------------------------------
ALTER TABLE `orders`
  ADD COLUMN `order_status` varchar(64) DEFAULT NULL COMMENT '规范状态码(可映射原status)' AFTER `zhanghao`,
  ADD COLUMN `pay_status` varchar(32) DEFAULT NULL COMMENT '支付子状态' AFTER `order_status`,
  ADD COLUMN `delivery_status` varchar(32) DEFAULT NULL COMMENT '履约/发货子状态' AFTER `pay_status`,
  ADD COLUMN `refund_status` varchar(32) DEFAULT NULL COMMENT '退款子状态' AFTER `delivery_status`,
  ADD COLUMN `trade_type` varchar(32) DEFAULT '快递' COMMENT '快递/线下等' AFTER `refund_status`,
  ADD COLUMN `seller_id` bigint(20) DEFAULT NULL COMMENT '卖家用户id' AFTER `trade_type`,
  ADD COLUMN `buyer_id` bigint(20) DEFAULT NULL COMMENT '买家用户id' AFTER `seller_id`,
  ADD COLUMN `pickup_code` varchar(64) DEFAULT NULL COMMENT '线下核销码' AFTER `buyer_id`,
  ADD COLUMN `pickup_code_status` varchar(32) DEFAULT NULL COMMENT '核销码状态' AFTER `pickup_code`,
  ADD COLUMN `pickup_code_expire_time` datetime DEFAULT NULL COMMENT '核销码过期时间' AFTER `pickup_code_status`,
  ADD COLUMN `meet_time` datetime DEFAULT NULL COMMENT '预约见面时间' AFTER `pickup_code_expire_time`,
  ADD COLUMN `meet_location` varchar(255) DEFAULT NULL COMMENT '见面地点' AFTER `meet_time`,
  ADD COLUMN `offline_trade_confirmed` tinyint(4) NOT NULL DEFAULT '0' COMMENT '线下交易双方确认' AFTER `meet_location`,
  ADD COLUMN `buyer_confirm_status` varchar(32) DEFAULT NULL COMMENT '买家确认' AFTER `offline_trade_confirmed`,
  ADD COLUMN `seller_confirm_status` varchar(32) DEFAULT NULL COMMENT '卖家确认' AFTER `buyer_confirm_status`,
  ADD COLUMN `pay_time` datetime DEFAULT NULL COMMENT '支付时间' AFTER `seller_confirm_status`,
  ADD COLUMN `cancel_time` datetime DEFAULT NULL COMMENT '取消时间' AFTER `pay_time`,
  ADD COLUMN `finish_time` datetime DEFAULT NULL COMMENT '完成时间' AFTER `cancel_time`,
  ADD COLUMN `refund_time` datetime DEFAULT NULL COMMENT '退款时间' AFTER `finish_time`,
  ADD COLUMN `close_reason` varchar(500) DEFAULT NULL COMMENT '关单/取消原因' AFTER `refund_time`,
  ADD COLUMN `frozen_amount` decimal(12,2) DEFAULT NULL COMMENT '冻结金额' AFTER `close_reason`,
  ADD COLUMN `settle_status` varchar(32) DEFAULT NULL COMMENT '结算状态' AFTER `frozen_amount`,
  ADD COLUMN `version_num` int(11) NOT NULL DEFAULT '0' COMMENT '乐观锁/并发版本' AFTER `settle_status`;

-- 历史数据：买家即原 userid；卖家可先空，由任务按 goodid->shangpinxinxi.zhanghao 回填
UPDATE `orders` SET `buyer_id` = `userid` WHERE `buyer_id` IS NULL;

ALTER TABLE `orders`
  ADD KEY `idx_orders_buyer` (`buyer_id`),
  ADD KEY `idx_orders_seller` (`seller_id`),
  ADD KEY `idx_orders_order_status` (`order_status`),
  ADD KEY `idx_orders_pickup` (`pickup_code`);

-- ----------------------------------------------------------------------------- 
-- 4) discussshangpinxinxi：楼中楼（与 DiscussshangpinxinxiEntity 对齐）
-- -----------------------------------------------------------------------------
ALTER TABLE `discussshangpinxinxi`
  ADD COLUMN `parent_id` bigint(20) DEFAULT NULL COMMENT '父评论id' AFTER `reply`,
  ADD COLUMN `root_id` bigint(20) DEFAULT NULL COMMENT '根评论id' AFTER `parent_id`,
  ADD COLUMN `reply_user_id` bigint(20) DEFAULT NULL COMMENT '回复发起人' AFTER `root_id`,
  ADD COLUMN `reply_user_name` varchar(200) DEFAULT NULL COMMENT '回复发起人昵称' AFTER `reply_user_id`,
  ADD COLUMN `reply_to_user_id` bigint(20) DEFAULT NULL COMMENT '被@用户' AFTER `reply_user_name`,
  ADD COLUMN `reply_to_user_name` varchar(200) DEFAULT NULL COMMENT '被@用户昵称' AFTER `reply_to_user_id`,
  ADD COLUMN `level` int(11) NOT NULL DEFAULT '0' COMMENT '层级深度' AFTER `reply_to_user_name`,
  ADD COLUMN `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT '1正常0隐藏' AFTER `level`;

UPDATE `discussshangpinxinxi` SET `root_id` = `id`, `level` = 0 WHERE `parent_id` IS NULL AND `root_id` IS NULL;

ALTER TABLE `discussshangpinxinxi`
  ADD KEY `idx_dsc_ref_root` (`refid`, `root_id`),
  ADD KEY `idx_dsc_parent` (`parent_id`);

-- ----------------------------------------------------------------------------- 
-- 5) 新表：校园认证流水（验证码、凭证、审核）
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `user_verify_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id(注册前验证码阶段可为空)',
  `email` varchar(200) DEFAULT NULL COMMENT '待验证邮箱',
  `verify_code` varchar(32) DEFAULT NULL COMMENT '邮件验证码',
  `code_expire_time` datetime DEFAULT NULL COMMENT '验证码过期时间',
  `verified` tinyint(4) NOT NULL DEFAULT '0' COMMENT '本条记录是否已验证通过',
  `school_name` varchar(200) DEFAULT NULL COMMENT '学校名称',
  `real_name` varchar(100) DEFAULT NULL COMMENT '实名',
  `student_no` varchar(64) DEFAULT NULL COMMENT '学号',
  `campus_card_url` varchar(500) DEFAULT NULL COMMENT '校园卡/凭证图片',
  `audit_status` varchar(32) NOT NULL DEFAULT '待审核' COMMENT '待审核/通过/驳回',
  `audit_remark` varchar(500) DEFAULT NULL COMMENT '审核说明',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_uvr_user` (`user_id`),
  KEY `idx_uvr_email` (`email`),
  KEY `idx_uvr_audit` (`audit_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户校园/邮箱认证记录';

-- ----------------------------------------------------------------------------- 
-- 6) 新表：信用流水 + 举报（信用汇总字段在 yonghu 表已加）
-- 若 user_report 已存在旧表结构，请先执行下面补字段语句，再参考 CREATE TABLE 校验字段完整性
-- -----------------------------------------------------------------------------
ALTER TABLE `user_report`
  ADD COLUMN `handle_remark` varchar(500) DEFAULT NULL COMMENT '处理备注' AFTER `result`,
  ADD COLUMN `handle_time` datetime DEFAULT NULL COMMENT '处理时间' AFTER `handler_id`;

CREATE TABLE IF NOT EXISTS `user_credit_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `user_id` bigint(20) NOT NULL COMMENT '用户id',
  `change_score` int(11) NOT NULL COMMENT '变动分值(可负)',
  `reason` varchar(500) DEFAULT NULL COMMENT '原因说明',
  `biz_type` varchar(64) DEFAULT NULL COMMENT '业务类型',
  `biz_id` bigint(20) DEFAULT NULL COMMENT '业务主键',
  `operator_id` bigint(20) DEFAULT NULL COMMENT '操作人(管理员id)',
  PRIMARY KEY (`id`),
  KEY `idx_ucr_user` (`user_id`),
  KEY `idx_ucr_biz` (`biz_type`, `biz_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信用变动流水';

CREATE TABLE IF NOT EXISTS `user_report` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `report_user_id` bigint(20) NOT NULL COMMENT '举报人',
  `reported_user_id` bigint(20) NOT NULL COMMENT '被举报人',
  `order_id` bigint(20) DEFAULT NULL COMMENT '关联订单',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '关联商品',
  `reason` varchar(200) NOT NULL COMMENT '举报类型/理由摘要',
  `description` text COMMENT '详细描述',
  `evidence_urls` text COMMENT '凭证图片URL JSON或逗号分隔',
  `status` varchar(32) NOT NULL DEFAULT '待处理' COMMENT '待处理/处理中/已关闭',
  `result` varchar(500) DEFAULT NULL COMMENT '处理结果',
  `handler_id` bigint(20) DEFAULT NULL COMMENT '处理人',
  PRIMARY KEY (`id`),
  KEY `idx_ur_reported` (`reported_user_id`),
  KEY `idx_ur_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户举报/纠纷';

-- ----------------------------------------------------------------------------- 
-- 7) 新表：订单状态流转日志
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `order_status_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `order_id` bigint(20) NOT NULL COMMENT '订单id',
  `from_status` varchar(64) DEFAULT NULL COMMENT '原状态',
  `to_status` varchar(64) NOT NULL COMMENT '新状态',
  `operator_id` bigint(20) DEFAULT NULL COMMENT '操作人用户id',
  `operator_role` varchar(64) DEFAULT NULL COMMENT '用户/卖家/买家/管理员',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_osl_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单状态变更日志';

-- ----------------------------------------------------------------------------- 
-- 8) 新表：核销记录（可与 orders.pickup_code 配合）
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `order_verification` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `order_id` bigint(20) NOT NULL COMMENT '订单id',
  `verify_code` varchar(64) NOT NULL COMMENT '核销码',
  `verify_status` varchar(32) NOT NULL DEFAULT '待核销' COMMENT '待核销/已核销/已过期',
  `verified_by` bigint(20) DEFAULT NULL COMMENT '核销操作人用户id',
  `verified_time` datetime DEFAULT NULL COMMENT '核销时间',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ov_code` (`verify_code`),
  KEY `idx_ov_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单线下核销记录';

-- ----------------------------------------------------------------------------- 
-- 9) 新表：站内消息（与 MessageController 一致）
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `message_notice` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `receiver_user_id` bigint(20) NOT NULL COMMENT '接收用户id',
  `receiver_role` varchar(64) DEFAULT NULL COMMENT '接收端角色',
  `sender_user_id` bigint(20) DEFAULT NULL COMMENT '发送方用户id',
  `message_type` varchar(64) NOT NULL COMMENT '订单/审核/评论/系统',
  `title` varchar(255) NOT NULL DEFAULT '' COMMENT '标题',
  `content` text NOT NULL COMMENT '内容',
  `biz_type` varchar(64) DEFAULT NULL COMMENT '业务类型 orders/shangpinxinxi等',
  `biz_id` bigint(20) DEFAULT NULL COMMENT '业务主键',
  `is_read` tinyint(4) NOT NULL DEFAULT '0' COMMENT '0未读1已读',
  `read_time` datetime DEFAULT NULL COMMENT '已读时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_mn_receiver_read` (`receiver_user_id`, `is_read`),
  KEY `idx_mn_created` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内消息通知';

-- ----------------------------------------------------------------------------- 
-- 10) 新表：后台审计日志（可选，报表与追责）
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `audit_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `biz_type` varchar(64) NOT NULL COMMENT '业务类型',
  `biz_id` bigint(20) NOT NULL COMMENT '业务主键',
  `action` varchar(128) NOT NULL COMMENT '动作描述',
  `operator_id` bigint(20) DEFAULT NULL COMMENT '操作人',
  `remark` varchar(1000) DEFAULT NULL COMMENT '备注/快照',
  PRIMARY KEY (`id`),
  KEY `idx_al_biz` (`biz_type`, `biz_id`),
  KEY `idx_al_time` (`addtime`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理操作审计日志';

-- -----------------------------------------------------------------------------
-- 11) 历史订单回填卖家（商品发布者 zhanghao 对应 yonghu.id）
-- -----------------------------------------------------------------------------
UPDATE `orders` o
INNER JOIN `shangpinxinxi` s ON o.`goodid` = s.`id`
INNER JOIN `yonghu` y ON s.`zhanghao` = y.`zhanghao`
SET o.`seller_id` = y.`id`
WHERE o.`seller_id` IS NULL AND y.`id` IS NOT NULL;

-- =============================================================================
-- 执行完成后建议：
-- 1) 新订单创建时业务层写入 seller_id / buyer_id，便于消息与信用统计
-- 2) 订单状态变更已由 OrdersController 写入 order_status_log（需表已存在）
-- 3) 生产环境配置发件箱后，将 YonghuController 中控制台打印验证码改为真实发信
-- =============================================================================
