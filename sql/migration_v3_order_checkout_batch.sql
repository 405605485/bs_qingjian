-- =============================================================================
-- V3: 购物车批量结算批次号 + 多子订单共享核销码
-- =============================================================================

ALTER TABLE `orders`
  ADD COLUMN `checkout_no` varchar(64) DEFAULT NULL COMMENT '购物车结算批次号' AFTER `orderid`,
  ADD KEY `idx_orders_checkout_no` (`checkout_no`);

UPDATE `orders`
SET `checkout_no` = `orderid`
WHERE `checkout_no` IS NULL OR `checkout_no` = '';

-- 同一批次内多个商家子订单会共享同一个核销码，所以核销码不能全表唯一。
-- 每条子订单仍然只能有自己的核销记录。
ALTER TABLE `order_verification`
  DROP INDEX `uk_ov_code`,
  ADD UNIQUE KEY `uk_ov_order_code` (`order_id`, `verify_code`),
  ADD KEY `idx_ov_code` (`verify_code`);
