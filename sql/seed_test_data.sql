-- =============================================================================
-- Campus second-hand trading - 测试数据填充脚本
-- 在执行完 cl27359140.sql、migration_v1_upgrade.sql、migration_v2_shangjia.sql 后运行
--
-- 【手动执行】mysql -u root -p cl27359140 < seed_test_data.sql
-- =============================================================================

USE `cl27359140`;

-- =============================================================================
-- 1) 更新商品类型 —— 把占位名称替换为真实校园二手分类
-- =============================================================================
UPDATE `shangpinleixing` SET `leixing` = '数码电子'   WHERE `id` = 41;
UPDATE `shangpinleixing` SET `leixing` = '教材图书'   WHERE `id` = 42;
UPDATE `shangpinleixing` SET `leixing` = '服饰鞋帽'   WHERE `id` = 43;
UPDATE `shangpinleixing` SET `leixing` = '生活用品'   WHERE `id` = 44;
UPDATE `shangpinleixing` SET `leixing` = '运动户外'   WHERE `id` = 45;
UPDATE `shangpinleixing` SET `leixing` = '乐器文玩'   WHERE `id` = 46;

INSERT INTO `shangpinleixing` (`id`, `addtime`, `leixing`) VALUES
(47, NOW(), '美妆个护'),
(48, NOW(), '虚拟物品'),
(49, NOW(), '家具家电'),
(50, NOW(), '代步工具');

-- =============================================================================
-- 2) 更新用户 —— 把占位用户替换为真实校园人物，同时填充 v1 迁移新增字段
-- =============================================================================
UPDATE `yonghu` SET
  `zhanghao` = 'liuwei',  `mima` = '123456', `xingbie` = '男',
  `shouji` = '13912345001', `money` = 500,
  `email` = 'liuwei@zut.edu.cn', `email_verified` = 1, `campus_verified` = 1,
  `real_name` = '刘伟', `student_no` = '202101001', `identity_status` = '已认证',
  `credit_score` = 100, `credit_level` = '优秀', `status` = '正常',
  `trade_success_count` = 12, `trade_cancel_count` = 0
WHERE `id` = 31;

UPDATE `yonghu` SET
  `zhanghao` = 'zhangmin', `mima` = '123456', `xingbie` = '女',
  `shouji` = '13912345002', `money` = 350,
  `email` = 'zhangmin@zut.edu.cn', `email_verified` = 1, `campus_verified` = 1,
  `real_name` = '张敏', `student_no` = '202101002', `identity_status` = '已认证',
  `credit_score` = 95, `credit_level` = '良好', `status` = '正常',
  `trade_success_count` = 8, `trade_cancel_count` = 1
WHERE `id` = 32;

UPDATE `yonghu` SET
  `zhanghao` = 'wangtao', `mima` = '123456', `xingbie` = '男',
  `shouji` = '13912345003', `money` = 200,
  `email` = 'wangtao@zut.edu.cn', `email_verified` = 1, `campus_verified` = 1,
  `real_name` = '王涛', `student_no` = '202201003', `identity_status` = '已认证',
  `credit_score` = 88, `credit_level` = '良好', `status` = '正常',
  `trade_success_count` = 5, `trade_cancel_count` = 2
WHERE `id` = 33;

UPDATE `yonghu` SET
  `zhanghao` = 'chenyue', `mima` = '123456', `xingbie` = '女',
  `shouji` = '13912345004', `money` = 680,
  `email` = 'chenyue@zut.edu.cn', `email_verified` = 1, `campus_verified` = 0,
  `real_name` = '陈悦', `student_no` = '202201004', `identity_status` = '未认证',
  `credit_score` = 100, `credit_level` = '良好', `status` = '正常',
  `trade_success_count` = 3, `trade_cancel_count` = 0
WHERE `id` = 34;

UPDATE `yonghu` SET
  `zhanghao` = 'sunhao', `mima` = '123456', `xingbie` = '男',
  `shouji` = '13912345005', `money` = 120,
  `email` = 'sunhao@zut.edu.cn', `email_verified` = 1, `campus_verified` = 1,
  `real_name` = '孙浩', `student_no` = '202301005', `identity_status` = '已认证',
  `credit_score` = 92, `credit_level` = '良好', `status` = '正常',
  `trade_success_count` = 6, `trade_cancel_count` = 1
WHERE `id` = 35;

UPDATE `yonghu` SET
  `zhanghao` = 'zhoujing', `mima` = '123456', `xingbie` = '女',
  `shouji` = '13912345006', `money` = 450,
  `email` = 'zhoujing@zut.edu.cn', `email_verified` = 1, `campus_verified` = 1,
  `real_name` = '周静', `student_no` = '202301006', `identity_status` = '已认证',
  `credit_score` = 100, `credit_level` = '优秀', `status` = '正常',
  `trade_success_count` = 10, `trade_cancel_count` = 0
WHERE `id` = 36;

-- 新增几个用户
INSERT INTO `yonghu` (`id`, `addtime`, `zhanghao`, `mima`, `xingbie`, `shouji`, `money`,
  `email`, `email_verified`, `campus_verified`, `real_name`, `student_no`,
  `identity_status`, `credit_score`, `credit_level`, `status`,
  `trade_success_count`, `trade_cancel_count`) VALUES
(37, NOW(), 'liqiang',  '123456', '男', '13912345007', 260,
 'liqiang@zut.edu.cn',  1, 1, '李强',  '202101007', '已认证', 100, '良好', '正常', 4, 0),
(38, NOW(), 'huangyan', '123456', '女', '13912345008', 180,
 'huangyan@zut.edu.cn', 1, 1, '黄燕',  '202201008', '已认证', 96,  '良好', '正常', 7, 1),
(39, NOW(), 'xulei',    '123456', '男', '13912345009', 90,
 'xulei@zut.edu.cn',    1, 0, '徐磊',  '202301009', '未认证', 85,  '良好', '正常', 2, 0),
(40, NOW(), 'wudan',    '123456', '女', '13912345010', 320,
 'wudan@zut.edu.cn',    1, 1, '吴丹',  '202201010', '已认证', 100, '优秀', '正常', 9, 0);

-- =============================================================================
-- 3) 更新并新增商品信息 —— 贴近校园二手场景
--    图片使用已有文件路径模式（file/shangpinxinxiShangpintupian*.jpg）
-- =============================================================================

-- 先更新已有的 6 条占位商品
UPDATE `shangpinxinxi` SET
  `zhanghao` = 'liuwei', `shangjia_id` = NULL,
  `shangpinbiaoti` = '苹果 MacBook Air M1 2020 8+256G',
  `shangpinchengse` = '9成新', `pinpai` = 'Apple',
  `shangpinleixing` = '数码电子',
  `shangpintupian` = 'file/shangpinxinxiShangpintupian1.jpg,file/shangpinxinxiShangpintupian2.jpg',
  `shangpinxiangqing` = '<p>大四毕业出，2020年购入，电池循环86次，屏幕无划痕，键盘无打油，日常办公写论文用，性能完全够用。包装盒、充电器齐全，可当面验机。</p>',
  `storeupnum` = 23, `price` = 3200, `onelimittimes` = 1, `alllimittimes` = 1,
  `status` = '已通过', `clicknum` = 156
WHERE `id` = 51;

UPDATE `shangpinxinxi` SET
  `zhanghao` = 'zhangmin', `shangjia_id` = NULL,
  `shangpinbiaoti` = '考研英语全套资料（张剑黄皮书+恋练有词）',
  `shangpinchengse` = '8成新', `pinpai` = '张剑',
  `shangpinleixing` = '教材图书',
  `shangpintupian` = 'file/shangpinxinxiShangpintupian3.jpg,file/shangpinxinxiShangpintupian4.jpg',
  `shangpinxiangqing` = '<p>2025考研全套英语资料，包含：张剑黄皮书英语一真题（2000-2024）、恋练有词、王江涛高分写作、田静语法。已上岸，资料笔记超详细，重点部分有荧光标注。打包带走价更优！</p>',
  `storeupnum` = 45, `price` = 35, `onelimittimes` = 1, `alllimittimes` = 3,
  `status` = '已通过', `clicknum` = 320
WHERE `id` = 52;

UPDATE `shangpinxinxi` SET
  `zhanghao` = 'wangtao', `shangjia_id` = NULL,
  `shangpinbiaoti` = 'Nike Air Force 1 空军一号 白色 42码',
  `shangpinchengse` = '9成新', `pinpai` = 'Nike',
  `shangpinleixing` = '服饰鞋帽',
  `shangpintupian` = 'file/shangpinxinxiShangpintupian5.jpg,file/shangpinxinxiShangpintupian6.jpg',
  `shangpinxiangqing` = '<p>去年双十一购入，穿了不到10次，鞋底几乎全新。原价799，因为买大了一码忍痛出。可小刀，仅限同城自提（西区操场附近）。</p>',
  `storeupnum` = 18, `price` = 280, `onelimittimes` = 1, `alllimittimes` = 1,
  `status` = '已通过', `clicknum` = 210
WHERE `id` = 53;

UPDATE `shangpinxinxi` SET
  `zhanghao` = 'chenyue', `shangjia_id` = NULL,
  `shangpinbiaoti` = '小米台灯 Pro 护眼学习灯',
  `shangpinchengse` = '9成新', `pinpai` = '小米',
  `shangpinleixing` = '生活用品',
  `shangpintupian` = 'file/shangpinxinxiShangpintupian7.jpg,file/shangpinxinxiShangpintupian8.jpg',
  `shangpinxiangqing` = '<p>小米台灯Pro，无频闪无蓝光，支持小爱同学语音控制。用了一个学期，功能完好。毕业搬宿舍带不走，亏本出。</p>',
  `storeupnum` = 12, `price` = 68, `onelimittimes` = 1, `alllimittimes` = 1,
  `status` = '已通过', `clicknum` = 98
WHERE `id` = 54;

UPDATE `shangpinxinxi` SET
  `zhanghao` = 'sunhao', `shangjia_id` = NULL,
  `shangpinbiaoti` = '迪卡侬公路自行车 RC120 铝合金车架',
  `shangpinchengse` = '8成新', `pinpai` = '迪卡侬',
  `shangpinleixing` = '代步工具',
  `shangpintupian` = 'file/shangpinxinxiShangpintupian1.jpg,file/shangpinxinxiShangpintupian3.jpg',
  `shangpinxiangqing` = '<p>迪卡侬RC120公路车，铝合金车架+Shimano Claris变速，骑了大概2000公里，正常使用痕迹。前后刹车片刚换新的，轮胎八成新。适合通勤和入门骑行，可到北门车棚验车。</p>',
  `storeupnum` = 31, `price` = 850, `onelimittimes` = 1, `alllimittimes` = 1,
  `status` = '已通过', `clicknum` = 275
WHERE `id` = 55;

UPDATE `shangpinxinxi` SET
  `zhanghao` = 'zhoujing', `shangjia_id` = NULL,
  `shangpinbiaoti` = '雅马哈 F310 民谣吉他 41寸',
  `shangpinchengse` = '8成新', `pinpai` = '雅马哈',
  `shangpinleixing` = '乐器文玩',
  `shangpintupian` = 'file/shangpinxinxiShangpintupian2.jpg,file/shangpinxinxiShangpintupian4.jpg',
  `shangpinxiangqing` = '<p>雅马哈F310经典入门吉他，音色温暖手感好。大一买的，学了半年，现在没时间弹了。面板有一处小磕碰（不影响使用），送琴包+变调夹+拨片。</p>',
  `storeupnum` = 27, `price` = 380, `onelimittimes` = 1, `alllimittimes` = 1,
  `status` = '已通过', `clicknum` = 189
WHERE `id` = 56;

-- 新增更多商品
INSERT INTO `shangpinxinxi` (`id`, `addtime`, `zhanghao`, `shangjia_id`,
  `shangpinbiaoti`, `shangpinchengse`, `pinpai`, `shangpinleixing`,
  `shangpintupian`, `shangpinxiangqing`,
  `storeupnum`, `price`, `onelimittimes`, `alllimittimes`,
  `status`, `clicknum`) VALUES

-- 商家发布的商品
(1001, NOW(), 'shangjia01', 101,
 'iPad Air 5 M1芯片 64G WiFi版 星光色', '95成新', 'Apple', '数码电子',
 'file/shangpinxinxiShangpintupian1.jpg,file/shangpinxinxiShangpintupian5.jpg',
 '<p>iPad Air 5 M1 芯片，64G WiFi版，星光色。去年618购入，贴膜+壳保护，屏幕完美无划痕。原装充电器+数据线齐全，可验AppleCare+到明年3月。适合上课记笔记、画画。</p>',
 38, 2680, 1, 2, '已通过', 412),

(1002, NOW(), 'shangjia01', 101,
 '索尼 WH-1000XM4 头戴式降噪耳机 黑色', '9成新', 'Sony', '数码电子',
 'file/shangpinxinxiShangpintupian2.jpg,file/shangpinxinxiShangpintupian6.jpg',
 '<p>索尼大法好！XM4降噪耳机，图书馆学习神器。降噪效果一流，续航30小时。耳罩皮质完好，无掉皮。配件齐全：收纳包+3.5mm线+充电线+飞机转接头。</p>',
 22, 980, 1, 1, '已通过', 267),

(1003, NOW(), 'shangjia02', 102,
 '优衣库 U系列 宽松圆领T恤 3件套 L码', '全新', '优衣库', '服饰鞋帽',
 'file/shangpinxinxiShangpintupian3.jpg,file/shangpinxinxiShangpintupian7.jpg',
 '<p>优衣库U系列T恤3件（白/黑/灰），L码。网购尺码买错了，吊牌都没拆。原价59×3=177，打包价卖。喜欢的同学速来！</p>',
 8, 99, 1, 1, '已通过', 134),

(1004, NOW(), 'shangjia03', 103,
 '高等数学同济第七版上下册+习题全解', '7成新', '同济大学', '教材图书',
 'file/shangpinxinxiShangpintupian4.jpg,file/shangpinxinxiShangpintupian8.jpg',
 '<p>高数同济七版上下册+配套习题全解指南。有少量笔记标注（铅笔可擦），重点章节有详细批注。大一大二必备！学弟学妹们省点钱～</p>',
 52, 25, 1, 5, '已通过', 456),

(1005, NOW(), 'shangjia03', 103,
 '线性代数+概率论教材及考研660题', '8成新', '高教出版社', '教材图书',
 'file/shangpinxinxiShangpintupian5.jpg,file/shangpinxinxiShangpintupian1.jpg',
 '<p>线性代数同济六版+浙大概率论第四版+李永乐660题。打包出售，考研党福音。660题做了大约一半，答案解析很详细。</p>',
 34, 30, 1, 3, '已通过', 389),

(1006, NOW(), 'liqiang', NULL,
 '小米移动电源3 20000mAh 50W超级快充版', '95成新', '小米', '数码电子',
 'file/shangpinxinxiShangpintupian6.jpg,file/shangpinxinxiShangpintupian2.jpg',
 '<p>小米充电宝20000毫安，50W超级快充。出门一天完全够用。买了两个留一个够了，这个用了不到一个月，几乎全新。</p>',
 15, 89, 1, 1, '已通过', 176),

(1007, NOW(), 'huangyan', NULL,
 '完美日记眼影盘+花西子散粉 两件套', '全新', '完美日记/花西子', '美妆个护',
 'file/shangpinxinxiShangpintupian7.jpg,file/shangpinxinxiShangpintupian3.jpg',
 '<p>完美日记小狗盘（动物眼影盘03号）+花西子空气蜜粉。双十一囤货囤多了，全新未拆封带防伪码。两件打包价，不单出。</p>',
 19, 75, 1, 2, '已通过', 201),

(1008, NOW(), 'xulei', NULL,
 '罗技 G502 有线游戏鼠标', '9成新', '罗技', '数码电子',
 'file/shangpinxinxiShangpintupian8.jpg,file/shangpinxinxiShangpintupian4.jpg',
 '<p>罗技G502 HERO有线鼠标，FPS游戏利器。微动无双击，滚轮正常，配重块齐全。换了无线版所以出这个，学生党游戏入门首选。</p>',
 11, 120, 1, 1, '已通过', 155),

(1009, NOW(), 'wudan', NULL,
 '宜家 KALLAX 卡莱克 4格书架 白色', '8成新', '宜家', '家具家电',
 'file/shangpinxinxiShangpintupian1.jpg,file/shangpinxinxiShangpintupian6.jpg',
 '<p>宜家经典款KALLAX四格柜，白色，适合放书和收纳。搬宿舍带不走。有轻微使用痕迹，整体很新。需自提（东区宿舍楼下），可帮忙搬到一楼。</p>',
 7, 60, 1, 1, '已通过', 88),

(1010, NOW(), 'shangjia04', 104,
 '美的电热水壶 1.7L 304不锈钢', '95成新', '美的', '家具家电',
 'file/shangpinxinxiShangpintupian2.jpg,file/shangpinxinxiShangpintupian7.jpg',
 '<p>美的电热水壶，1.7L大容量，304不锈钢内胆。用了一个学期，功能完好，烧水很快。毕业清宿舍，便宜出。</p>',
 5, 35, 1, 3, '已通过', 72),

(1011, NOW(), 'shangjia05', 105,
 '李宁羽毛球拍 风刃900 全碳素', '8成新', 'Li-Ning', '运动户外',
 'file/shangpinxinxiShangpintupian3.jpg,file/shangpinxinxiShangpintupian8.jpg',
 '<p>李宁风刃900，进攻型羽毛球拍，全碳素材质。穿的26磅线，手柄无汗渍。送原装拍套+2个手胶。校队退役装备，性能杠杠的。</p>',
 16, 220, 1, 1, '已通过', 198),

(1012, NOW(), 'liuwei', NULL,
 'Switch 健身环大冒险 国行版', '9成新', 'Nintendo', '运动户外',
 'file/shangpinxinxiShangpintupian4.jpg,file/shangpinxinxiShangpintupian1.jpg',
 '<p>健身环大冒险国行版，环+腿带+游戏卡带全套。疫情买的，玩了大概20小时，现在吃灰了。功能完全正常，健身环弹性OK。</p>',
 20, 168, 1, 1, '已通过', 230),

(1013, NOW(), 'zhangmin', NULL,
 '网易云音乐×三月兽 蓝牙音箱 限定款', '全新', '网易云音乐', '数码电子',
 'file/shangpinxinxiShangpintupian5.jpg,file/shangpinxinxiShangpintupian2.jpg',
 '<p>网易云音乐联名款蓝牙音箱，抽奖中的，全新未拆封。外观很Q很可爱，音质也不错。不是自己的风格，出给喜欢的同学。</p>',
 9, 88, 1, 1, '已通过', 145),

(1014, NOW(), 'shangjia06', 106,
 '兰蔻小黑瓶精华液 50ml 专柜正品', '全新', '兰蔻', '美妆个护',
 'file/shangpinxinxiShangpintupian6.jpg,file/shangpinxinxiShangpintupian3.jpg',
 '<p>兰蔻小黑瓶肌底精华液50ml，专柜购入有小票。朋友送的，自己已经有一瓶了。全新密封未开封，保质期到2027年。</p>',
 28, 420, 1, 1, '已通过', 312),

(1015, NOW(), 'wangtao', NULL,
 '小牛电动车 G0 40 新国标 白色', '8成新', '小牛', '代步工具',
 'file/shangpinxinxiShangpintupian7.jpg,file/shangpinxinxiShangpintupian4.jpg',
 '<p>小牛G0 40新国标电动车，续航约40km。骑了两个学期，电池健康度90%+。有行驶证，可过户。日常通勤代步神器，毕业忍痛出。</p>',
 35, 1500, 1, 1, '已通过', 380),

(1016, NOW(), 'chenyue', NULL,
 '得力考研计时器+晨光中性笔套装', '全新', '得力/晨光', '生活用品',
 'file/shangpinxinxiShangpintupian8.jpg,file/shangpinxinxiShangpintupian5.jpg',
 '<p>得力计时器（倒计时+正计时双模式）+晨光考试专用中性笔10支装。全新，考研买多了，用不完。适合考研/考公备考的同学。</p>',
 6, 18, 1, 5, '已通过', 65),

(1017, NOW(), 'shangjia01', 101,
 '华为 MatePad 11 2023 骁龙865 8+128G', '9成新', '华为', '数码电子',
 'file/shangpinxinxiShangpintupian1.jpg,file/shangpinxinxiShangpintupian7.jpg',
 '<p>华为MatePad 11寸平板，120Hz高刷屏，骁龙865芯片。日常看网课记笔记，流畅无卡顿。配件：原装充电器+手写笔+磁吸键盘。</p>',
 25, 1680, 1, 1, '已通过', 298),

(1018, NOW(), 'liqiang', NULL,
 '斯伯丁 NBA比赛用球 7号 室内外通用', '9成新', 'Spalding', '运动户外',
 'file/shangpinxinxiShangpintupian2.jpg,file/shangpinxinxiShangpintupian8.jpg',
 '<p>斯伯丁NBA比赛用球，PU材质手感好。打了一个学期，表面纹路清晰。校篮球赛结束了用不上了，便宜出。</p>',
 4, 55, 1, 2, '已通过', 82),

(1019, NOW(), 'huangyan', NULL,
 'CET-6 六级真题+星火词汇+王菲写作', '8成新', '星火英语', '教材图书',
 'file/shangpinxinxiShangpintupian3.jpg,file/shangpinxinxiShangpintupian6.jpg',
 '<p>六级备考全套：华研外语真题（2018-2024）+星火六级词汇+王菲六级写作。已过六级，资料里有自己整理的高频词汇表，学妹学弟拿去直接背！</p>',
 29, 22, 1, 4, '已通过', 267),

(1020, NOW(), 'shangjia02', 102,
 'Vans Old Skool 经典黑白 39码', '95成新', 'Vans', '服饰鞋帽',
 'file/shangpinxinxiShangpintupian4.jpg,file/shangpinxinxiShangpintupian7.jpg',
 '<p>Vans经典款Old Skool黑白配色，39码。穿了3次左右，鞋底干净。不太适合我脚型所以出了，百搭款谁穿谁好看～</p>',
 14, 165, 1, 1, '已通过', 178);

-- =============================================================================
-- 4) 插入地址 —— 为新用户补充校内地址
-- =============================================================================
INSERT INTO `address` (`id`, `addtime`, `address`, `name`, `phone`, `isdefault`, `userid`) VALUES
(101, NOW(), '中原工学院 东区宿舍 3号楼 512', '李强',  '13912345007', '是', 37),
(102, NOW(), '中原工学院 西区宿舍 7号楼 203', '黄燕',  '13912345008', '是', 38),
(103, NOW(), '中原工学院 北区宿舍 1号楼 618', '徐磊',  '13912345009', '是', 39),
(104, NOW(), '中原工学院 东区宿舍 5号楼 320', '吴丹',  '13912345010', '是', 40),
(105, NOW(), '中原工学院 西区快递驿站',        '刘伟',  '13912345001', '否', 31),
(106, NOW(), '中原工学院 南门菜鸟驿站',        '张敏',  '13912345002', '否', 32);

-- 更新已有地址为更真实的内容
UPDATE `address` SET `address` = '中原工学院 东区宿舍 1号楼 301', `name` = '刘伟' WHERE `id` = 1;
UPDATE `address` SET `address` = '中原工学院 西区宿舍 2号楼 415', `name` = '张敏' WHERE `id` = 2;
UPDATE `address` SET `address` = '中原工学院 北区宿舍 4号楼 108', `name` = '王涛' WHERE `id` = 3;
UPDATE `address` SET `address` = '中原工学院 东区宿舍 6号楼 221', `name` = '陈悦' WHERE `id` = 4;
UPDATE `address` SET `address` = '中原工学院 西区宿舍 8号楼 510', `name` = '孙浩' WHERE `id` = 5;
UPDATE `address` SET `address` = '中原工学院 南区宿舍 3号楼 402', `name` = '周静' WHERE `id` = 6;

-- =============================================================================
-- 5) 插入评论 —— 商品评论和回复
-- =============================================================================
INSERT INTO `discussshangpinxinxi` (`id`, `addtime`, `refid`, `userid`, `nickname`, `content`, `reply`,
  `parent_id`, `root_id`, `level`, `status`) VALUES
(1001, NOW(), 51, 32, 'zhangmin', '请问这个MacBook电池健康度还有多少？', NULL, NULL, 1001, 0, 1),
(1002, NOW(), 51, 31, 'liuwei',   '电池健康度92%，循环86次，续航五六个小时没问题', NULL, 1001, 1001, 1, 1),
(1003, NOW(), 51, 34, 'chenyue',  '可以小刀吗？3000拿走？', NULL, NULL, 1003, 0, 1),
(1004, NOW(), 51, 31, 'liuwei',   '最低3100，已经很便宜了', NULL, 1003, 1003, 1, 1),

(1005, NOW(), 52, 35, 'sunhao',   '学姐你好，这套资料适合英语一还是英语二？', NULL, NULL, 1005, 0, 1),
(1006, NOW(), 52, 32, 'zhangmin', '英语一的哦，真题是英语一的，但恋练有词通用的', NULL, 1005, 1005, 1, 1),
(1007, NOW(), 52, 39, 'xulei',    '还有吗？想买一套', NULL, NULL, 1007, 0, 1),

(1008, NOW(), 53, 37, 'liqiang',  '鞋码偏大吗？我正常穿42', NULL, NULL, 1008, 0, 1),
(1009, NOW(), 53, 33, 'wangtao',  'AF1建议买小半码，42的话你穿正合适', NULL, 1008, 1008, 1, 1),

(1010, NOW(), 1001, 38, 'huangyan', 'iPad Air5成色确实不错，已入手，卖家靠谱！', NULL, NULL, 1010, 0, 1),
(1011, NOW(), 1001, 40, 'wudan',    '还有货吗？想给室友也来一个', NULL, NULL, 1011, 0, 1),

(1012, NOW(), 1004, 36, 'zhoujing', '学姐推荐！这套高数教材笔记超详细，期末考前看一遍就够了', NULL, NULL, 1012, 0, 1),
(1013, NOW(), 1004, 39, 'xulei',    '请问下册微积分部分有笔记吗？', NULL, NULL, 1013, 0, 1),

(1014, NOW(), 55, 37, 'liqiang',   '自行车还在吗？想周末过去看看', NULL, NULL, 1014, 0, 1),
(1015, NOW(), 55, 35, 'sunhao',    '在的，周末下午2点到5点都可以来北门车棚', NULL, 1014, 1014, 1, 1),

(1016, NOW(), 1015, 38, 'huangyan', '电动车能跑多远？学校到火车站够吗？', NULL, NULL, 1016, 0, 1),
(1017, NOW(), 1015, 33, 'wangtao',  '实测满电到火车站还能剩30%左右，够用的', NULL, 1016, 1016, 1, 1),

(1018, NOW(), 1002, 40, 'wudan',    '请问耳机有没有底噪？戴着睡觉能用吗？', NULL, NULL, 1018, 0, 1),
(1019, NOW(), 1014, 34, 'chenyue',  '兰蔻小黑瓶价格能再少点吗？400行不行', NULL, NULL, 1019, 0, 1),
(1020, NOW(), 56, 39, 'xulei',     '吉他弦是原装的还是换过？', NULL, NULL, 1020, 0, 1);

-- =============================================================================
-- 6) 插入收藏记录
-- =============================================================================
INSERT INTO `storeup` (`id`, `addtime`, `refid`, `tablename`, `name`, `picture`, `type`, `userid`) VALUES
(2001, NOW(), 51,   'shangpinxinxi', '苹果 MacBook Air M1 2020 8+256G',             'file/shangpinxinxiShangpintupian1.jpg', '1', 32),
(2002, NOW(), 51,   'shangpinxinxi', '苹果 MacBook Air M1 2020 8+256G',             'file/shangpinxinxiShangpintupian1.jpg', '1', 34),
(2003, NOW(), 52,   'shangpinxinxi', '考研英语全套资料（张剑黄皮书+恋练有词）',      'file/shangpinxinxiShangpintupian3.jpg', '1', 35),
(2004, NOW(), 52,   'shangpinxinxi', '考研英语全套资料（张剑黄皮书+恋练有词）',      'file/shangpinxinxiShangpintupian3.jpg', '1', 39),
(2005, NOW(), 1001, 'shangpinxinxi', 'iPad Air 5 M1芯片 64G WiFi版 星光色',        'file/shangpinxinxiShangpintupian1.jpg', '1', 38),
(2006, NOW(), 1001, 'shangpinxinxi', 'iPad Air 5 M1芯片 64G WiFi版 星光色',        'file/shangpinxinxiShangpintupian1.jpg', '1', 40),
(2007, NOW(), 1004, 'shangpinxinxi', '高等数学同济第七版上下册+习题全解',            'file/shangpinxinxiShangpintupian4.jpg', '1', 36),
(2008, NOW(), 53,   'shangpinxinxi', 'Nike Air Force 1 空军一号 白色 42码',          'file/shangpinxinxiShangpintupian5.jpg', '1', 37),
(2009, NOW(), 1015, 'shangpinxinxi', '小牛电动车 G0 40 新国标 白色',                'file/shangpinxinxiShangpintupian7.jpg', '1', 38),
(2010, NOW(), 55,   'shangpinxinxi', '迪卡侬公路自行车 RC120 铝合金车架',           'file/shangpinxinxiShangpintupian1.jpg', '1', 37),
(2011, NOW(), 1002, 'shangpinxinxi', '索尼 WH-1000XM4 头戴式降噪耳机 黑色',        'file/shangpinxinxiShangpintupian2.jpg', '1', 40),
(2012, NOW(), 1014, 'shangpinxinxi', '兰蔻小黑瓶精华液 50ml 专柜正品',             'file/shangpinxinxiShangpintupian6.jpg', '1', 34);

-- =============================================================================
-- 7) 插入订单 —— 多种状态展示
-- =============================================================================
INSERT INTO `orders` (`id`, `addtime`, `picture`, `buynumber`, `price`, `discountprice`,
  `total`, `discounttotal`, `type`, `status`, `address`, `tel`, `consignee`, `remark`,
  `logistics`, `userid`, `orderid`, `tablename`, `goodid`, `goodname`, `zhanghao`,
  `shangjia_id`, `order_status`, `buyer_id`, `seller_id`) VALUES

-- 已完成订单
(2001, '2025-12-10 09:30:00',
 'file/shangpinxinxiShangpintupian3.jpg', 1, 35, 35, 35, 35, '1', '已完成',
 '中原工学院 西区宿舍 8号楼 510', '13912345005', '孙浩', '考研加油',
 '<p>已送达</p>', 35, '20251210093000000001', 'shangpinxinxi', 52,
 '考研英语全套资料（张剑黄皮书+恋练有词）', 'zhangmin', NULL, '已完成', 35, 32),

-- 已支付订单
(2002, '2026-01-15 14:20:00',
 'file/shangpinxinxiShangpintupian1.jpg', 1, 2680, 2680, 2680, 2680, '1', '已支付',
 '中原工学院 东区宿舍 5号楼 320', '13912345010', '吴丹', '请包好泡泡纸',
 NULL, 40, '20260115142000000002', 'shangpinxinxi', 1001,
 'iPad Air 5 M1芯片 64G WiFi版 星光色', 'shangjia01', 101, '已支付', 40, NULL),

-- 已发货订单
(2003, '2026-02-20 10:15:00',
 'file/shangpinxinxiShangpintupian5.jpg', 1, 280, 280, 280, 280, '1', '已发货',
 '中原工学院 东区宿舍 3号楼 512', '13912345007', '李强', '谢谢',
 '<p>顺丰快递 SF1234567890</p>', 37, '20260220101500000003', 'shangpinxinxi', 53,
 'Nike Air Force 1 空军一号 白色 42码', 'wangtao', NULL, '已发货', 37, 33),

-- 未支付订单
(2004, '2026-03-05 16:45:00',
 'file/shangpinxinxiShangpintupian2.jpg', 1, 980, 980, 980, 980, '1', '未支付',
 '中原工学院 北区宿舍 1号楼 618', '13912345009', '徐磊', '',
 NULL, 39, '20260305164500000004', 'shangpinxinxi', 1002,
 '索尼 WH-1000XM4 头戴式降噪耳机 黑色', 'shangjia01', 101, '未支付', 39, NULL),

-- 已完成订单（教材类）
(2005, '2026-01-08 11:30:00',
 'file/shangpinxinxiShangpintupian4.jpg', 1, 25, 25, 25, 25, '1', '已完成',
 '中原工学院 南区宿舍 3号楼 402', '13912345006', '周静', '上下册都要',
 '<p>已签收</p>', 36, '20260108113000000005', 'shangpinxinxi', 1004,
 '高等数学同济第七版上下册+习题全解', 'shangjia03', 103, '已完成', 36, NULL),

-- 已取消订单
(2006, '2026-03-10 08:00:00',
 'file/shangpinxinxiShangpintupian7.jpg', 1, 1500, 1500, 1500, 1500, '1', '已取消',
 '中原工学院 西区宿舍 7号楼 203', '13912345008', '黄燕', '想了想还是算了',
 NULL, 38, '20260310080000000006', 'shangpinxinxi', 1015,
 '小牛电动车 G0 40 新国标 白色', 'wangtao', NULL, '已取消', 38, 33),

-- 已退款订单
(2007, '2026-02-28 19:20:00',
 'file/shangpinxinxiShangpintupian7.jpg', 1, 68, 68, 68, 68, '1', '已退款',
 '中原工学院 东区宿舍 6号楼 221', '13912345004', '陈悦', '灯座有点松',
 NULL, 34, '20260228192000000007', 'shangpinxinxi', 54,
 '小米台灯 Pro 护眼学习灯', 'chenyue', NULL, '已退款', 34, 34),

-- 已完成订单（运动类）
(2008, '2025-11-20 15:00:00',
 'file/shangpinxinxiShangpintupian3.jpg', 1, 220, 220, 220, 220, '1', '已完成',
 '中原工学院 东区宿舍 1号楼 301', '13912345001', '刘伟', '周末来取',
 '<p>已签收</p>', 31, '20251120150000000008', 'shangpinxinxi', 1011,
 '李宁羽毛球拍 风刃900 全碳素', 'shangjia05', 105, '已完成', 31, NULL),

-- 已支付等发货
(2009, '2026-04-01 12:00:00',
 'file/shangpinxinxiShangpintupian6.jpg', 1, 420, 420, 420, 420, '1', '已支付',
 '中原工学院 西区宿舍 2号楼 415', '13912345002', '张敏', '正品吧？',
 NULL, 32, '20260401120000000009', 'shangpinxinxi', 1014,
 '兰蔻小黑瓶精华液 50ml 专柜正品', 'shangjia06', 106, '已支付', 32, NULL),

-- 已完成订单（图书类）
(2010, '2026-03-15 09:00:00',
 'file/shangpinxinxiShangpintupian3.jpg', 1, 22, 22, 22, 22, '1', '已完成',
 '中原工学院 东区宿舍 3号楼 512', '13912345007', '李强', '六级必过！',
 '<p>已签收</p>', 37, '20260315090000000010', 'shangpinxinxi', 1019,
 'CET-6 六级真题+星火词汇+王菲写作', 'huangyan', NULL, '已完成', 37, 38);

-- =============================================================================
-- 8) 购物车 —— 模拟几个用户有待购商品
-- =============================================================================
INSERT INTO `cart` (`id`, `addtime`, `tablename`, `goodid`, `goodname`, `picture`,
  `buynumber`, `price`, `discountprice`, `userid`, `zhanghao`) VALUES
(3001, NOW(), 'shangpinxinxi', 1001, 'iPad Air 5 M1芯片 64G WiFi版 星光色',
 'file/shangpinxinxiShangpintupian1.jpg', 1, 2680, NULL, 34, 'shangjia01'),
(3002, NOW(), 'shangpinxinxi', 1006, '小米移动电源3 20000mAh 50W超级快充版',
 'file/shangpinxinxiShangpintupian6.jpg', 1, 89, NULL, 35, 'liqiang'),
(3003, NOW(), 'shangpinxinxi', 1005, '线性代数+概率论教材及考研660题',
 'file/shangpinxinxiShangpintupian5.jpg', 1, 30, NULL, 39, 'shangjia03'),
(3004, NOW(), 'shangpinxinxi', 1017, '华为 MatePad 11 2023 骁龙865 8+128G',
 'file/shangpinxinxiShangpintupian1.jpg', 1, 1680, NULL, 38, 'shangjia01'),
(3005, NOW(), 'shangpinxinxi', 1007, '完美日记眼影盘+花西子散粉 两件套',
 'file/shangpinxinxiShangpintupian7.jpg', 1, 75, NULL, 36, 'huangyan');

-- =============================================================================
-- Done! 测试数据填充完毕
-- 商品类型: 10 个真实分类
-- 用户: 10 个（含原有 + 新增）
-- 商品: 26 件真实校园二手商品
-- 评论: 20 条（含回复/楼中楼）
-- 订单: 10 笔（含多种状态）
-- 收藏: 12 条
-- 购物车: 5 条
-- 地址: 12 条
-- =============================================================================
