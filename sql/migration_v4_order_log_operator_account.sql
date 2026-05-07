-- =============================================================================
-- V4: 订单状态日志增加操作账号，避免把当前查看人误显示为操作人
-- =============================================================================

ALTER TABLE `order_status_log`
  ADD COLUMN `operator_account` varchar(200) DEFAULT NULL COMMENT '操作账号' AFTER `operator_role`;

-- 兼容旧数据：之前部分代码把账号写进 operator_role。
UPDATE `order_status_log`
SET `operator_account` = `operator_role`
WHERE (`operator_account` IS NULL OR `operator_account` = '')
  AND `operator_role` IS NOT NULL
  AND `operator_role` NOT IN ('用户', '商家', '管理员', 'yonghu', 'shangjia', 'users');
