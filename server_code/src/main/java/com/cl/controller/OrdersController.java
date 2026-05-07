package com.cl.controller;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.annotation.IgnoreAuth;
import com.cl.entity.OrdersEntity;
import com.cl.entity.ShangpinxinxiEntity;
import com.cl.entity.YonghuEntity;
import com.cl.entity.view.OrdersView;
import com.cl.entity.view.YonghuView;
import com.cl.security.CurrentUserService;
import com.cl.security.JwtUserDetails;
import com.cl.service.CreditService;
import com.cl.service.NotificationService;
import com.cl.service.OrdersService;
import com.cl.service.RedisCacheService;
import com.cl.service.ShangpinxinxiService;
import com.cl.service.YonghuService;
import com.cl.utils.MPUtil;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import java.sql.Timestamp;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.regex.Pattern;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商品订单
 */
@RestController
@RequestMapping("/orders")
public class OrdersController {

    private static final Pattern PICKUP_CODE_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{4,32}$");
    private static final Map<String, Set<String>> ORDER_TRANSITIONS = buildTransitions();
    private static final String PICKUP_CODE_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private final OrdersService ordersService;
    private final JdbcTemplate jdbcTemplate;
    private final NotificationService notificationService;
    private final ShangpinxinxiService shangpinxinxiService;
    private final YonghuService yonghuService;
    private final CreditService creditService;
    private final CurrentUserService currentUserService;
    private final RedisCacheService redisCacheService;

    public OrdersController(
        OrdersService ordersService,
        JdbcTemplate jdbcTemplate,
        NotificationService notificationService,
        ShangpinxinxiService shangpinxinxiService,
        YonghuService yonghuService,
        CreditService creditService,
        CurrentUserService currentUserService,
        RedisCacheService redisCacheService
    ) {
        this.ordersService = ordersService;
        this.jdbcTemplate = jdbcTemplate;
        this.notificationService = notificationService;
        this.shangpinxinxiService = shangpinxinxiService;
        this.yonghuService = yonghuService;
        this.creditService = creditService;
        this.currentUserService = currentUserService;
        this.redisCacheService = redisCacheService;
    }

    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, OrdersEntity<?> orders, HttpServletRequest request) {
        String checkoutNo = params.get("checkoutNo") == null ? null : String.valueOf(params.get("checkoutNo")).trim();
        orders.setCheckoutNo(null);
        // 数据含义：
        // - orders.userid：买家用户id（yonghu.id）
        // - orders.zhanghao：卖家账号（可能来自 yonghu.zhanghao 或 shangjia.zhanghao）
        // - orders.shangjia_id：商家id（shangjia.id，可选）
        if (currentUserService.isAdmin()) {
            // 管理员不过滤
        } else if (currentUserService.isYonghu()) {
            // 买家：只看自己下的单
            orders.setUserid(currentUserService.requireUserId());
            // 避免误用 zhanghao 过滤导致看不到订单
            orders.setZhanghao(null);
        } else if ("shangjia".equals(currentUserService.getTableNameOrEmpty())) {
            // 商家：看自己店铺的单（优先按账号过滤；若前端带 shangjiaId 也可走 id）
            orders.setUserid(null);
            if (StringUtils.isBlank(orders.getZhanghao())) {
                orders.setZhanghao(currentUserService.requireJwtUser().getUsername());
            }
        } else {
            // 其他角色默认按 userid 过滤
            orders.setUserid(currentUserService.requireUserId());
        }
        EntityWrapper<OrdersEntity> ew = new EntityWrapper<OrdersEntity>();
        if (StringUtils.isNotBlank(checkoutNo)) {
            if (checkoutNo.contains("%")) {
                ew.like("checkout_no", checkoutNo.replace("%", ""));
            } else {
                ew.eq("checkout_no", checkoutNo);
            }
        }
        PageUtils page = ordersService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, orders), params), params));
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, OrdersEntity<?> orders, HttpServletRequest request) {
        EntityWrapper<OrdersEntity> ew = new EntityWrapper<OrdersEntity>();
        PageUtils page = ordersService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, orders), params), params));
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R list(OrdersEntity<?> orders) {
        EntityWrapper<OrdersEntity> ew = new EntityWrapper<OrdersEntity>();
        ew.allEq(MPUtil.allEQMapPre(orders, "orders"));
        return R.ok().put("data", ordersService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(OrdersEntity<?> orders) {
        EntityWrapper<OrdersEntity> ew = new EntityWrapper<OrdersEntity>();
        ew.allEq(MPUtil.allEQMapPre(orders, "orders"));
        OrdersView ordersView = (OrdersView) ordersService.selectView(ew);
        return R.ok("查询商品订单成功").put("data", ordersView);
    }

    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id) {
        OrdersEntity<?> orders = (OrdersEntity<?>) ordersService.selectView(new EntityWrapper<OrdersEntity>().eq("id", id));
        return R.ok().put("data", orders);
    }

    @IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id) {
        OrdersEntity<?> orders = (OrdersEntity<?>) ordersService.selectView(new EntityWrapper<OrdersEntity>().eq("id", id));
        return R.ok().put("data", orders);
    }

    @RequestMapping("/save")
    @Transactional
    public R save(@RequestBody OrdersEntity<?> orders, HttpServletRequest request) {
        orders.setId(new Date().getTime() + Double.valueOf(Math.floor(Math.random() * 1000)).longValue());
        orders.setUserid(currentUserService.requireUserId());
        fillBuyerSeller(orders);
        if (StringUtils.isBlank(orders.getStatus())) {
            orders.setStatus("未支付");
        }
        if (StringUtils.isBlank(orders.getCheckoutNo())) {
            orders.setCheckoutNo(generateCheckoutNo());
        }
        ordersService.insert(orders);
        applyStatusSideEffects(orders.getId(), orders.getStatus());
        logOrderStatusChange(orders.getId(), null, orders.getStatus(), request, "创建订单");
        return R.ok();
    }

    @RequestMapping("/add")
    @Transactional
    public R add(@RequestBody OrdersEntity<?> orders, HttpServletRequest request) {
        orders.setId(new Date().getTime() + Double.valueOf(Math.floor(Math.random() * 1000)).longValue());
        if (StringUtils.isBlank(orders.getStatus())) {
            orders.setStatus("未支付");
        }
        orders.setUserid(currentUserService.requireUserId());
        fillBuyerSeller(orders);
        if (StringUtils.isBlank(orders.getCheckoutNo())) {
            orders.setCheckoutNo(generateCheckoutNo());
        }
        ordersService.insert(orders);
        applyStatusSideEffects(orders.getId(), orders.getStatus());
        logOrderStatusChange(orders.getId(), null, orders.getStatus(), request, "创建订单");
        return R.ok();
    }

    @RequestMapping("/update")
    @Transactional
    public R update(@RequestBody OrdersEntity<?> orders, HttpServletRequest request) {
        if (orders.getId() == null) {
            return R.error("订单ID不能为空");
        }
        OrdersEntity<?> dbOrder = (OrdersEntity<?>) ordersService.selectById(orders.getId());
        if (dbOrder == null) {
            return R.error("订单不存在");
        }

        String oldStatus = StringUtils.trimToEmpty(dbOrder.getStatus());
        String newStatus = StringUtils.trimToEmpty(orders.getStatus());
        boolean statusChanged = StringUtils.isNotBlank(newStatus) && !StringUtils.equals(oldStatus, newStatus);

        if (statusChanged && !canTransitStatus(oldStatus, newStatus)) {
            return R.error("非法状态流转: " + oldStatus + " -> " + newStatus);
        }

        ordersService.updateById(orders);

        if (statusChanged) {
            applyStatusSideEffects(orders.getId(), newStatus);
            logOrderStatusChange(orders.getId(), oldStatus, newStatus, request, "订单状态更新");
            OrdersEntity<?> latest = (OrdersEntity<?>) ordersService.selectById(orders.getId());
            creditService.onOrderMainStatusChanged(latest, oldStatus, newStatus);
            notifyOrderStatusChange(latest, newStatus, request);
        }

        return R.ok();
    }

    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids) {
        ordersService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }

    @RequestMapping("/createPickupCode/{id}")
    @Transactional
    public R createPickupCode(@PathVariable("id") Long id, HttpServletRequest request) {
        OrdersEntity<?> order = (OrdersEntity<?>) ordersService.selectById(id);
        if (order == null) {
            return R.error("订单不存在");
        }
        String status = StringUtils.trimToEmpty(order.getStatus());
        if (!canTransitStatus(status, "待核销")) {
            return R.error("订单状态为" + status + "，不可生成核销码");
        }

        String code = generatePickupCode16();
        Timestamp expireTime = new Timestamp(System.currentTimeMillis() + 24L * 60L * 60L * 1000L);

        jdbcTemplate.update(
            "UPDATE orders SET pickup_code = ?, pickup_code_status = 'CREATED', pickup_code_expire_time = ?, status = ?, order_status = 'WAIT_VERIFY', checkout_no = IFNULL(checkout_no, ?) WHERE id = ?",
            code,
            expireTime,
            "待核销",
            generateCheckoutNo(),
            id
        );
        jdbcTemplate.update(
            "INSERT INTO order_verification(order_id, verify_code, verify_status, expire_time) VALUES(?, ?, '未使用', ?)",
            id,
            code,
            expireTime
        );

        logOrderStatusChange(id, status, "待核销", request, "生成核销码");

        OrdersEntity<?> latest = (OrdersEntity<?>) ordersService.selectById(id);
        notifyOrderStatusChange(latest, "待核销", request);

        Map<String, Object> data = new HashMap<String, Object>();
        data.put("pickupCode", code);
        data.put("expireTime", expireTime);
        return R.ok().put("data", data);
    }

    /**
     * 买家余额支付：扣减余额 + 扣减库存 + 生成16位取货核销码 + 状态改为待取货(待核销)
     */
    @RequestMapping("/pay/{id}")
    @Transactional
    public R pay(@PathVariable("id") Long id, HttpServletRequest request) {
        if (!currentUserService.isYonghu()) {
            return R.error(403, "仅普通用户可支付");
        }
        OrdersEntity<?> order = (OrdersEntity<?>) ordersService.selectById(id);
        if (order == null) {
            return R.error("订单不存在");
        }
        Long buyerId = currentUserService.requireUserId();
        if (order.getUserid() == null || !order.getUserid().equals(buyerId)) {
            return R.error(403, "无权支付该订单");
        }
        String status = StringUtils.trimToEmpty(order.getStatus());
        if (!"未支付".equals(status)) {
            return R.error("订单状态为" + status + "，不可支付");
        }

        double amount = 0D;
        if (order.getDiscounttotal() != null) {
            amount = order.getDiscounttotal();
        } else if (order.getTotal() != null) {
            amount = order.getTotal();
        }
        if (amount <= 0D) {
            // 兜底：按单价*数量计算
            double price = order.getDiscountprice() != null ? order.getDiscountprice() : (order.getPrice() != null ? order.getPrice() : 0D);
            int qty = order.getBuynumber() == null ? 1 : Math.max(1, order.getBuynumber());
            amount = price * qty;
        }
        if (amount <= 0D) {
            return R.error("订单金额异常");
        }

        // 1) 扣减库存（乐观：不足直接失败）
        int qty = order.getBuynumber() == null ? 1 : Math.max(1, order.getBuynumber());
        if (order.getGoodid() == null) {
            return R.error("订单商品缺失");
        }
        int stockUpdated = jdbcTemplate.update(
            "UPDATE shangpinxinxi SET alllimittimes = alllimittimes - ? WHERE id = ? AND IFNULL(alllimittimes,0) >= ?",
            qty,
            order.getGoodid(),
            qty
        );
        if (stockUpdated <= 0) {
            return R.error("库存不足，无法支付");
        }

        // 2) 扣减余额（原子更新，余额不足直接失败）
        int moneyUpdated = jdbcTemplate.update(
            "UPDATE yonghu SET money = money - ? WHERE id = ? AND IFNULL(money,0) >= ?",
            amount,
            buyerId,
            amount
        );
        if (moneyUpdated <= 0) {
            // 回滚库存扣减
            jdbcTemplate.update("UPDATE shangpinxinxi SET alllimittimes = alllimittimes + ? WHERE id = ?", qty, order.getGoodid());
            return R.error("余额不足，无法支付");
        }

        // 3) 填充买卖双方 + 生成核销码并写入订单（待取货/待核销）
        OrdersEntity<?> patch = new OrdersEntity<Object>();
        patch.setId(id);
        patch.setUserid(buyerId);
        patch.setBuyerId(order.getBuyerId() == null ? buyerId : order.getBuyerId());
        if (order.getSellerId() == null) {
            // 尝试回填 seller_id
            OrdersEntity<?> tmp = new OrdersEntity<Object>();
            tmp.setGoodid(order.getGoodid());
            tmp.setUserid(buyerId);
            fillBuyerSeller(tmp);
            patch.setSellerId(tmp.getSellerId());
        }

        String pickupCode = null;
        Timestamp expireTime = new Timestamp(System.currentTimeMillis() + 24L * 60L * 60L * 1000L);
        for (int i = 0; i < 10; i++) {
            String code = generatePickupCode16();
            try {
                jdbcTemplate.update(
                    "INSERT INTO order_verification(order_id, verify_code, verify_status, expire_time) VALUES(?, ?, '待核销', ?)",
                    id,
                    code,
                    expireTime
                );
                pickupCode = code;
                break;
            } catch (Exception ignore) {
                // 可能触发 uk_ov_code 唯一冲突，重试
            }
        }
        if (pickupCode == null) {
            pickupCode = generatePickupCode16();
        }

        jdbcTemplate.update(
            "UPDATE orders SET status='待核销', order_status='WAIT_VERIFY', pay_status='PAID', pay_time=IFNULL(pay_time,NOW()), "
                + "pickup_code=?, pickup_code_status='CREATED', pickup_code_expire_time=?, checkout_no=IFNULL(checkout_no, ?), frozen_amount=?, version_num=IFNULL(version_num,0)+1 "
                + "WHERE id=?",
            pickupCode,
            expireTime,
            generateCheckoutNo(),
            amount,
            id
        );
        // 同步 entity 更新（避免后续读取还是旧值）
        ordersService.updateById(patch);

        logOrderStatusChange(id, status, "待核销", request, "余额支付并生成核销码");
        OrdersEntity<?> latest = (OrdersEntity<?>) ordersService.selectById(id);
        notifyOrderStatusChange(latest, "待核销", request);

        Map<String, Object> data = new HashMap<String, Object>();
        data.put("pickupCode", pickupCode);
        data.put("expireTime", expireTime);
        data.put("paidAmount", amount);
        evictGoodsCache();
        return R.ok("支付成功").put("data", data);
    }

    @RequestMapping("/verifyPickupCode")
    @Transactional
    public R verifyPickupCode(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        Long orderId = parseLong(payload.get("orderId"));
        String pickupCode = payload.get("pickupCode") == null ? null : String.valueOf(payload.get("pickupCode")).trim();
        if (orderId == null || StringUtils.isBlank(pickupCode)) {
            return R.error("参数不完整");
        }
        if (!PICKUP_CODE_PATTERN.matcher(pickupCode).matches()) {
            return R.error("核销码格式不正确");
        }

        OrdersEntity<?> order = (OrdersEntity<?>) ordersService.selectById(orderId);
        if (order == null) {
            return R.error("订单不存在");
        }
        // 商家核销必须是自己订单
        if ("shangjia".equals(currentUserService.getTableNameOrEmpty())) {
            String currentSeller = currentUserService.getUsernameOrEmpty();
            if (StringUtils.isBlank(currentSeller) || !StringUtils.equals(StringUtils.trimToEmpty(order.getZhanghao()), currentSeller)) {
                return R.error(403, "无权核销该订单");
            }
        } else if (currentUserService.isYonghu()) {
            // 买家不允许做核销动作
            return R.error(403, "无权核销该订单");
        }

        String status = StringUtils.trimToEmpty(order.getStatus());
        if (!canTransitStatus(status, "已完成")) {
            return R.error("订单状态为" + status + "，不可核销完成");
        }

        Map<String, Object> row = jdbcTemplate.queryForMap(
            "SELECT pickup_code, pickup_code_expire_time FROM orders WHERE id = ?",
            orderId
        );
        String dbCode = row.get("pickup_code") == null ? null : String.valueOf(row.get("pickup_code"));
        if (!StringUtils.equals(dbCode, pickupCode)) {
            return R.error("核销码错误");
        }

        Timestamp expireTime = (Timestamp) row.get("pickup_code_expire_time");
        if (expireTime != null && expireTime.getTime() < System.currentTimeMillis()) {
            return R.error("核销码已过期");
        }

        jdbcTemplate.update(
            "UPDATE orders SET status = '已完成', order_status = 'COMPLETED', pickup_code_status = 'VERIFIED', finish_time = IFNULL(finish_time, NOW()) WHERE id = ?",
            orderId
        );
        jdbcTemplate.update(
            "UPDATE order_verification SET verify_status = '已核销', verified_by = ?, verified_time = NOW() WHERE order_id = ? AND verify_code = ?",
            getCurrentOperatorId(request),
            orderId,
            pickupCode
        );

        logOrderStatusChange(orderId, status, "已完成", request, "核销完成");
        OrdersEntity<?> latest = (OrdersEntity<?>) ordersService.selectById(orderId);
        creditService.onOrderMainStatusChanged(latest, status, "已完成");
        notifyOrderStatusChange(latest, "已完成", request);

        return R.ok();
    }

    @RequestMapping("/statusLogs/{id}")
    public R statusLogs(@PathVariable("id") Long id) {
        List<Map<String, Object>> list = jdbcTemplate.queryForList(
            "SELECT l.id, l.order_id AS orderId, l.from_status AS fromStatus, l.to_status AS toStatus, "
                + "l.operator_id AS operatorId, l.operator_role AS operatorRole, "
                + "COALESCE(l.operator_account, "
                + "CASE WHEN l.operator_role IN ('商家','shangjia') THEN sj.zhanghao ELSE NULL END, "
                + "CASE WHEN l.operator_role IN ('用户','yonghu') THEN y.zhanghao ELSE NULL END, "
                + "CASE WHEN l.operator_role IN ('管理员','users') THEN u.username ELSE NULL END, "
                + "sj.zhanghao, y.zhanghao, u.username, "
                + "CASE WHEN l.operator_role NOT IN ('用户','商家','管理员','yonghu','shangjia','users') THEN l.operator_role ELSE '' END) AS operatorAccount, "
                + "l.remark, l.addtime "
                + "FROM order_status_log l "
                + "LEFT JOIN shangjia sj ON sj.id = l.operator_id "
                + "LEFT JOIN yonghu y ON y.id = l.operator_id "
                + "LEFT JOIN users u ON u.id = l.operator_id "
                + "WHERE l.order_id = ? ORDER BY l.id DESC",
            id
        );
        return R.ok().put("data", list);
    }

    @RequestMapping("/cancel/{id}")
    @Transactional
    public R cancel(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> payload, HttpServletRequest request) {
        OrdersEntity<?> order = (OrdersEntity<?>) ordersService.selectById(id);
        if (order == null) {
            return R.error("订单不存在");
        }
        Long currentUserId = currentUserService.requireUserId();
        boolean owner = currentUserService.isAdmin()
            || (order.getUserid() != null && order.getUserid().equals(currentUserId))
            || (order.getBuyerId() != null && order.getBuyerId().equals(currentUserId));
        if (!owner) {
            return R.error(403, "无权取消该订单");
        }
        String status = StringUtils.trimToEmpty(order.getStatus());
        if (!canTransitStatus(status, "已取消")) {
            return R.error("订单状态为" + status + "，不可取消");
        }
        String cancelReason = payload == null ? null : StringUtils.trimToEmpty(String.valueOf(payload.get("cancelReason")));
        jdbcTemplate.update(
            "UPDATE orders SET status='已取消', order_status='CANCELED', cancel_time=IFNULL(cancel_time,NOW()), close_reason=? WHERE id=?",
            StringUtils.defaultString(cancelReason, "用户取消订单"),
            id
        );
        logOrderStatusChange(id, status, "已取消", request, StringUtils.defaultString(cancelReason, "用户取消订单"));
        OrdersEntity<?> latest = (OrdersEntity<?>) ordersService.selectById(id);
        creditService.onOrderMainStatusChanged(latest, status, "已取消");
        notifyOrderStatusChange(latest, "已取消", request);
        return R.ok("订单已取消");
    }

    private void notifyOrderStatusChange(OrdersEntity<?> order, String status, HttpServletRequest request) {
        if (order == null) {
            return;
        }
        Long senderId = getCurrentOperatorId(request);
        String orderNo = StringUtils.defaultIfBlank(order.getOrderid(), String.valueOf(order.getId()));
        String title = "订单状态更新";
        String content = "订单" + orderNo + "状态已更新为【" + status + "】";
        if ("已取消".equals(status) && StringUtils.isNotBlank(order.getCloseReason())) {
            content += "，原因：" + order.getCloseReason();
        }
        if (order.getUserid() != null) {
            notificationService.sendToUser(order.getUserid(), "用户", senderId, "order", title, content, "orders", order.getId());
        }
        if (order.getSellerId() != null && !order.getSellerId().equals(order.getUserid())) {
            notificationService.sendToUser(order.getSellerId(), "用户", senderId, "order", title, content, "orders", order.getId());
        }
    }

    private void evictGoodsCache() {
        redisCacheService.evictByPrefix(RedisCacheService.GOODS_PREFIX);
    }

    private void applyStatusSideEffects(Long orderId, String status) {
        if (orderId == null || StringUtils.isBlank(status)) {
            return;
        }
        if ("未支付".equals(status)) {
            jdbcTemplate.update("UPDATE orders SET order_status='UNPAID', pay_status='UNPAID' WHERE id=?", orderId);
            return;
        }
        if ("拼团中".equals(status)) {
            jdbcTemplate.update("UPDATE orders SET order_status='GROUPING' WHERE id=?", orderId);
            return;
        }
        if ("已支付".equals(status)) {
            jdbcTemplate.update("UPDATE orders SET order_status='PAID', pay_status='PAID', pay_time=IFNULL(pay_time,NOW()) WHERE id=?", orderId);
            return;
        }
        if ("已发货".equals(status)) {
            jdbcTemplate.update("UPDATE orders SET order_status='SHIPPED', delivery_status='SHIPPED' WHERE id=?", orderId);
            return;
        }
        if ("待核销".equals(status)) {
            jdbcTemplate.update("UPDATE orders SET order_status='WAIT_VERIFY', pickup_code_status=IF(pickup_code_status='NONE','CREATED',pickup_code_status) WHERE id=?", orderId);
            return;
        }
        if ("已完成".equals(status)) {
            jdbcTemplate.update("UPDATE orders SET order_status='COMPLETED', delivery_status='RECEIVED', finish_time=IFNULL(finish_time,NOW()) WHERE id=?", orderId);
            return;
        }
        if ("已退款".equals(status)) {
            jdbcTemplate.update("UPDATE orders SET order_status='REFUNDED', refund_status='REFUNDED', refund_time=IFNULL(refund_time,NOW()) WHERE id=?", orderId);
            return;
        }
        if ("已取消".equals(status)) {
            jdbcTemplate.update("UPDATE orders SET order_status='CANCELED', cancel_time=IFNULL(cancel_time,NOW()) WHERE id=?", orderId);
        }
    }

    private void logOrderStatusChange(Long orderId, String fromStatus, String toStatus, HttpServletRequest request, String remark) {
        if (orderId == null || StringUtils.isBlank(toStatus)) {
            return;
        }
        jdbcTemplate.update(
            "INSERT INTO order_status_log(order_id, from_status, to_status, operator_id, operator_role, operator_account, remark) VALUES(?,?,?,?,?,?,?)",
            orderId,
            StringUtils.defaultString(fromStatus, ""),
            toStatus,
            getCurrentOperatorId(request),
            getCurrentOperatorRole(request),
            getCurrentOperatorAccount(request),
            StringUtils.defaultString(remark, "")
        );
    }

    private void fillBuyerSeller(OrdersEntity<?> orders) {
        if (orders == null) {
            return;
        }
        if (orders.getBuyerId() == null && orders.getUserid() != null) {
            orders.setBuyerId(orders.getUserid());
        }
        if (orders.getSellerId() != null || orders.getGoodid() == null) {
            return;
        }
        ShangpinxinxiEntity<?> goods = shangpinxinxiService.selectById(orders.getGoodid());
        if (goods == null || StringUtils.isBlank(goods.getZhanghao())) {
            return;
        }
        YonghuView seller = (YonghuView) yonghuService.selectOne(new EntityWrapper<YonghuEntity>().eq("zhanghao", goods.getZhanghao()));
        if (seller != null) {
            orders.setSellerId(seller.getId());
        }
    }

    private Long getCurrentOperatorId(HttpServletRequest request) {
        return currentUserService.getUserIdOrNull();
    }

    private String getCurrentOperatorRole(HttpServletRequest request) {
        JwtUserDetails jwtUser = currentUserService.getJwtUserOrNull();
        if (jwtUser == null) {
            return "";
        }
        return StringUtils.defaultIfBlank(jwtUser.getRole(), jwtUser.getTableName());
    }

    private String getCurrentOperatorAccount(HttpServletRequest request) {
        JwtUserDetails jwtUser = currentUserService.getJwtUserOrNull();
        return jwtUser == null ? "" : StringUtils.defaultString(jwtUser.getUsername(), "");
    }

    private Long parseLong(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Long.valueOf(String.valueOf(value));
        } catch (Exception ex) {
            return null;
        }
    }

    private boolean canTransitStatus(String fromStatus, String toStatus) {
        if (StringUtils.isBlank(toStatus)) {
            return true;
        }
        String from = StringUtils.defaultString(fromStatus, "");
        if (StringUtils.isBlank(from) || StringUtils.equals(from, toStatus)) {
            return true;
        }
        Set<String> next = ORDER_TRANSITIONS.get(from);
        return next != null && next.contains(toStatus);
    }

    private String generatePickupCode16() {
        Random random = new Random();
        for (int i = 0; i < 10; i++) {
            StringBuilder sb = new StringBuilder(16);
            for (int j = 0; j < 16; j++) {
                sb.append(PICKUP_CODE_ALPHABET.charAt(random.nextInt(PICKUP_CODE_ALPHABET.length())));
            }
            String code = sb.toString();
            try {
                Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(1) FROM orders WHERE pickup_code = ?",
                    new Object[]{code},
                    Integer.class
                );
                if (count == null || count == 0) {
                    return code;
                }
            } catch (Exception ignore) {
            }
        }
        // 兜底：时间戳 + 随机补齐到16位（仅字母数字）
        String base = Long.toString(System.currentTimeMillis(), 36);
        StringBuilder sb = new StringBuilder(base);
        while (sb.length() < 16) {
            sb.append(PICKUP_CODE_ALPHABET.charAt(random.nextInt(PICKUP_CODE_ALPHABET.length())));
        }
        return sb.substring(0, 16);
    }

    private String generateCheckoutNo() {
        return "CO" + System.currentTimeMillis() + (100 + new Random().nextInt(900));
    }

    private static Map<String, Set<String>> buildTransitions() {
        Map<String, Set<String>> map = new HashMap<String, Set<String>>();
        map.put("未支付", asSet("已支付", "已取消"));
        map.put("拼团中", asSet("已支付", "已取消"));
        map.put("已支付", asSet("已发货", "待核销", "已退款", "已取消"));
        map.put("已发货", asSet("待核销", "已完成", "已退款"));
        map.put("待核销", asSet("已完成", "已退款", "已取消"));
        map.put("已完成", Collections.<String>emptySet());
        map.put("已退款", Collections.<String>emptySet());
        map.put("已取消", Collections.<String>emptySet());
        return map;
    }

    private static Set<String> asSet(String... values) {
        Set<String> set = new HashSet<String>();
        set.addAll(Arrays.asList(values));
        return set;
    }
}
