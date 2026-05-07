-- =============================================================================
-- Campus second-hand trading - 新增商家表 (shangjia)
-- Target: MySQL 5.7+ / utf8mb4
--
-- 【手动执行】mysql -u root -p cl27359140 < migration_v2_shangjia.sql
-- 执行前请备份数据库。
--
-- 说明：
-- 1) shangjia 作为独立角色表，与 users(管理员) / yonghu(用户) 并列
-- 2) 商家通过后台登录管理自己的店铺、商品、订单
-- 3) 登录字段 zhanghao/mima 与 yonghu 保持一致风格
-- 4) 需配合后端 ShangjiaEntity/Dao/Service/Controller 使用
-- =============================================================================

USE `cl27359140`;

-- -----------------------------------------------------------------------------
-- 1) 新建商家表 shangjia
-- -----------------------------------------------------------------------------
DROP TABLE IF EXISTS `shangjia`;
CREATE TABLE `shangjia` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `zhanghao` varchar(200) NOT NULL COMMENT '账号',
  `mima` varchar(200) NOT NULL COMMENT '密码',
  `shangjiaxingming` varchar(200) DEFAULT NULL COMMENT '商家姓名',
  `dianpumingcheng` varchar(200) DEFAULT NULL COMMENT '店铺名称',
  `xingbie` varchar(200) DEFAULT NULL COMMENT '性别',
  `shouji` varchar(200) DEFAULT NULL COMMENT '手机',
  `youxiang` varchar(200) DEFAULT NULL COMMENT '邮箱',
  `shenfenzheng` varchar(200) DEFAULT NULL COMMENT '身份证号',
  `touxiang` longtext COMMENT '头像',
  `dianpujieshao` longtext COMMENT '店铺介绍',
  `dianputupian` longtext COMMENT '店铺图片',
  `jingyingfanwei` varchar(500) DEFAULT NULL COMMENT '经营范围',
  `yingyezhizhao` longtext COMMENT '营业执照',
  `money` double DEFAULT '0' COMMENT '余额',
  `credit_score` int(11) NOT NULL DEFAULT '100' COMMENT '信用分',
  `credit_level` varchar(32) DEFAULT '良好' COMMENT '信用等级',
  `status` varchar(32) NOT NULL DEFAULT '正常' COMMENT '账号状态(正常/待审核/禁用)',
  `shenhe_status` varchar(32) NOT NULL DEFAULT '待审核' COMMENT '入驻审核状态(待审核/已通过/已驳回)',
  `shenhe_remark` varchar(500) DEFAULT NULL COMMENT '审核备注',
  `shenhe_time` datetime DEFAULT NULL COMMENT '审核时间',
  `trade_success_count` int(11) NOT NULL DEFAULT '0' COMMENT '成交次数',
  `trade_cancel_count` int(11) NOT NULL DEFAULT '0' COMMENT '取消次数',
  `report_count` int(11) NOT NULL DEFAULT '0' COMMENT '被举报次数',
  `last_login_time` datetime DEFAULT NULL COMMENT '最近登录时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_shangjia_zhanghao` (`zhanghao`),
  KEY `idx_shangjia_status` (`status`),
  KEY `idx_shangjia_shenhe` (`shenhe_status`),
  KEY `idx_shangjia_dianpu` (`dianpumingcheng`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='商家';

-- -----------------------------------------------------------------------------
-- 2) 插入测试数据（6条，密码均为 123456）
-- -----------------------------------------------------------------------------
INSERT INTO `shangjia` (`id`, `addtime`, `zhanghao`, `mima`, `shangjiaxingming`, `dianpumingcheng`, `xingbie`, `shouji`, `youxiang`, `shenfenzheng`, `touxiang`, `dianpujieshao`, `jingyingfanwei`, `money`, `credit_score`, `credit_level`, `status`, `shenhe_status`) VALUES
(101, NOW(), 'shangjia01', '123456', '张明', '明哥数码店',    '男', '13800001001', 'zm@example.com', '410100200001011234', NULL, '专营二手数码产品，品质保证', '数码/手机/电脑',  500, 100, '良好', '正常', '已通过'),
(102, NOW(), 'shangjia02', '123456', '李娜', '娜姐服饰屋',    '女', '13800001002', 'ln@example.com', '410100200002022345', NULL, '校园时尚服饰，物美价廉',    '服饰/鞋帽/箱包',  300, 100, '良好', '正常', '已通过'),
(103, NOW(), 'shangjia03', '123456', '王磊', '磊哥书店',      '男', '13800001003', 'wl@example.com', '410100200003033456', NULL, '教材教辅、考研资料一站式',  '图书/教材/文具',  200, 100, '良好', '正常', '已通过'),
(104, NOW(), 'shangjia04', '123456', '赵雪', '小雪生活馆',    '女', '13800001004', 'zx@example.com', '410100200004044567', NULL, '二手生活好物，宿舍必备',    '生活用品/家居/电器', 100, 100, '良好', '正常', '已通过'),
(105, NOW(), 'shangjia05', '123456', '孙浩', '浩子运动装备',  '男', '13800001005', 'sh@example.com', '410100200005055678', NULL, '运动健身器材，品质二手',    '运动/健身/户外',  150, 100, '良好', '正常', '已通过'),
(106, NOW(), 'shangjia06', '123456', '周静', '静姐美妆阁',    '女', '13800001006', 'zj@example.com', '410100200006066789', NULL, '正品美妆护肤，低价转让',    '美妆/护肤/个护',  80,  100, '良好', '正常', '已通过');

-- -----------------------------------------------------------------------------
-- 3) 商品表增加商家关联字段（可选，用于区分商品归属于用户还是商家）
-- -----------------------------------------------------------------------------
ALTER TABLE `shangpinxinxi`
  ADD COLUMN `shangjia_id` bigint(20) DEFAULT NULL COMMENT '商家id(商家发布时填写)' AFTER `zhanghao`,
  ADD KEY `idx_sp_shangjia` (`shangjia_id`);

-- -----------------------------------------------------------------------------
-- 4) 订单表增加商家关联字段
-- -----------------------------------------------------------------------------
ALTER TABLE `orders`
  ADD COLUMN `shangjia_id` bigint(20) DEFAULT NULL COMMENT '商家id' AFTER `zhanghao`,
  ADD KEY `idx_orders_shangjia` (`shangjia_id`);

-- =============================================================================
-- 执行完成后还需要：
-- 1) 后端新增 ShangjiaEntity / ShangjiaDao / ShangjiaService / ShangjiaController
-- 2) 前端新增 shangjia 目录 (list.vue / formModel.vue / center.vue / register.vue)
-- 3) 更新 menu 表的 menujson，为管理员增加「商家管理」菜单，为商家增加独立菜单
-- 4) login.vue 中 DEFAULT_ROLE_OPTIONS 增加商家角色选项
-- =============================================================================
