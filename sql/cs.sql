-- 测试买家：testbuyer / 123456，余额充足
INSERT INTO `yonghu`
(`id`, `addtime`, `zhanghao`, `mima`, `xingbie`, `shouji`, `touxiang`, `money`)
VALUES
    (90001, NOW(), 'testbuyer', '123456', '男', '18800009001', 'file/yonghuTouxiang1.jpg', 5000)
    ON DUPLICATE KEY UPDATE
                         `mima` = VALUES(`mima`),
                         `money` = 5000;

-- 测试商家：seller01 / 123456，seller02 / 123456
INSERT INTO `shangjia`
(`id`, `addtime`, `zhanghao`, `mima`, `shangjiaxingming`, `dianpumingcheng`, `xingbie`, `shouji`, `youxiang`, `shenfenzheng`,
 `touxiang`, `dianpujieshao`, `jingyingfanwei`, `money`, `credit_score`, `credit_level`, `status`, `shenhe_status`)
VALUES
    (90101, NOW(), 'seller01', '123456', '陈商家', '校园数码小铺', '男', '18800009101', 'seller01@test.com', '410100200101019001',
     NULL, '二手数码设备交易', '数码/电脑/手机', 0, 100, '良好', '正常', '已通过'),
    (90102, NOW(), 'seller02', '123456', '李商家', '校园图书生活馆', '女', '18800009102', 'seller02@test.com', '410100200102029002',
     NULL, '教材资料和生活用品', '图书/生活用品', 0, 100, '良好', '正常', '已通过')
    ON DUPLICATE KEY UPDATE
                         `mima` = VALUES(`mima`),
                         `status` = '正常',
                         `shenhe_status` = '已通过';

-- 商品：两个商家分别发布，库存充足，审核通过
INSERT INTO `shangpinxinxi`
(`id`, `addtime`, `zhanghao`, `shangjia_id`, `shangpinbiaoti`, `shangpinchengse`, `pinpai`, `shangpinleixing`,
 `shangpintupian`, `shangpinxiangqing`, `storeupnum`, `price`, `onelimittimes`, `alllimittimes`,
 `status`, `is_deleted`, `publish_time`, `update_time`)
VALUES
    (91001, NOW(), 'seller01', 90101, '测试商品A MacBook保护壳', '轻微使用痕迹', 'Apple', '数码配件',
     'file/shangpinxinxiShangpintupian1.jpg', '<p>用于测试购物车批量结算，商家 seller01。</p>', 0, 68, 1, 20,
     '已通过', 0, NOW(), NOW()),
    (91002, NOW(), 'seller02', 90102, '测试商品B 考研英语资料', '明显使用痕迹', '无', '图书资料',
     'file/shangpinxinxiShangpintupian2.jpg', '<p>用于测试多商家拆单，商家 seller02。</p>', 0, 35, 1, 30,
     '已通过', 0, NOW(), NOW()),
    (91003, NOW(), 'seller01', 90101, '测试商品C 蓝牙鼠标', '全新', 'Logitech', '数码配件',
     'file/shangpinxinxiShangpintupian3.jpg', '<p>同一商家的第二件商品，用于测试同批次多子订单。</p>', 0, 99, 1, 15,
     '已通过', 0, NOW(), NOW())
    ON DUPLICATE KEY UPDATE
                         `zhanghao` = VALUES(`zhanghao`),
                         `shangjia_id` = VALUES(`shangjia_id`),
                         `price` = VALUES(`price`),
                         `alllimittimes` = VALUES(`alllimittimes`),
                         `status` = '已通过',
                         `is_deleted` = 0;

-- 清理该买家的旧测试购物车，避免重复
DELETE FROM `cart`
WHERE `userid` = 90001
  AND `goodid` IN (91001, 91002, 91003);

-- 给 testbuyer 放入 3 个购物车商品，总价 68 + 35*2 + 99 = 237
INSERT INTO `cart`
(`id`, `addtime`, `tablename`, `goodid`, `goodname`, `picture`, `buynumber`, `price`, `discountprice`, `userid`, `zhanghao`)
VALUES
    (92001, NOW(), 'shangpinxinxi', 91001, '测试商品A MacBook保护壳', 'file/shangpinxinxiShangpintupian1.jpg', 1, 68, NULL, 90001, 'seller01'),
    (92002, NOW(), 'shangpinxinxi', 91002, '测试商品B 考研英语资料', 'file/shangpinxinxiShangpintupian2.jpg', 2, 35, NULL, 90001, 'seller02'),
    (92003, NOW(), 'shangpinxinxi', 91003, '测试商品C 蓝牙鼠标', 'file/shangpinxinxiShangpintupian3.jpg', 1, 99, NULL, 90001, 'seller01')
    ON DUPLICATE KEY UPDATE
                         `buynumber` = VALUES(`buynumber`),
                         `price` = VALUES(`price`),
                         `userid` = VALUES(`userid`);
