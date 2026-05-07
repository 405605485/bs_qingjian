package com.cl.controller;

import java.util.Arrays;
import java.util.Map;
import java.util.HashMap;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.ArrayList;
import java.sql.Timestamp;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.annotation.IgnoreAuth;

import com.cl.entity.CartEntity;
import com.cl.entity.view.CartView;
import com.cl.entity.ShangpinxinxiEntity;
import com.cl.entity.YonghuEntity;

import com.cl.security.CurrentUserService;
import com.cl.service.CartService;
import com.cl.service.ShangpinxinxiService;
import com.cl.service.YonghuService;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.utils.MPUtil;

/**
 * 购物车
 * 后端接口
 * @author 
 * @email 
 * @date 2024-03-19 00:30:59
 */
@RestController
@RequestMapping("/cart")
public class CartController {
    @Autowired
    private CartService cartService;

    @Autowired
    private CurrentUserService currentUserService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ShangpinxinxiService shangpinxinxiService;

    @Autowired
    private YonghuService yonghuService;

    private static final String PICKUP_CODE_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";



    


    /**
     * 后端列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,CartEntity cart,
		HttpServletRequest request){
    	if(!currentUserService.isAdmin()) {
    		cart.setUserid(currentUserService.requireUserId());
    	}
        EntityWrapper<CartEntity> ew = new EntityWrapper<CartEntity>();

		PageUtils page = cartService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, cart), params), params));

        return R.ok().put("data", page);
    }
    
    /**
     * 前端列表
     */
	@IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,CartEntity cart, 
		HttpServletRequest request){
        EntityWrapper<CartEntity> ew = new EntityWrapper<CartEntity>();

		PageUtils page = cartService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, cart), params), params));
        return R.ok().put("data", page);
    }

	/**
     * 列表
     */
    @RequestMapping("/lists")
    public R list( CartEntity cart){
       	EntityWrapper<CartEntity> ew = new EntityWrapper<CartEntity>();
      	ew.allEq(MPUtil.allEQMapPre( cart, "cart")); 
        return R.ok().put("data", cartService.selectListView(ew));
    }

	 /**
     * 查询
     */
    @RequestMapping("/query")
    public R query(CartEntity cart){
        EntityWrapper< CartEntity> ew = new EntityWrapper< CartEntity>();
 		ew.allEq(MPUtil.allEQMapPre( cart, "cart")); 
		CartView cartView =  cartService.selectView(ew);
		return R.ok("查询购物车成功").put("data", cartView);
    }
	
    /**
     * 后端详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        CartEntity cart = cartService.selectById(id);
		cart = cartService.selectView(new EntityWrapper<CartEntity>().eq("id", id));
        return R.ok().put("data", cart);
    }

    /**
     * 前端详情
     */
	@IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        CartEntity cart = cartService.selectById(id);
		cart = cartService.selectView(new EntityWrapper<CartEntity>().eq("id", id));
        return R.ok().put("data", cart);
    }
    



    /**
     * 后端保存
     */
    @RequestMapping("/save")
    public R save(@RequestBody CartEntity cart, HttpServletRequest request){
    	cart.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
    	//ValidatorUtils.validateEntity(cart);
    	cart.setUserid(currentUserService.requireUserId());
        cartService.insert(cart);
        return R.ok();
    }
    
    /**
     * 前端保存
     */
    @RequestMapping("/add")
    public R add(@RequestBody CartEntity cart, HttpServletRequest request){
    	cart.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
    	//ValidatorUtils.validateEntity(cart);
    	cart.setUserid(currentUserService.requireUserId());
        cartService.insert(cart);
        return R.ok();
    }



    /**
     * 修改
     */
    @RequestMapping("/update")
    @Transactional
    public R update(@RequestBody CartEntity cart, HttpServletRequest request){
        //ValidatorUtils.validateEntity(cart);
        cartService.updateById(cart);//全部更新
        return R.ok();
    }



    

    /**
     * 删除
     */
    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids){
        cartService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }

    /**
     * 购物车勾选批量结算：一次性扣余额，生成一个结算批次号和一个核销码，
     * 再按商品/商家拆成多条子订单，并清理购物车。
     * payload: { "cartIds": [1,2,3] }
     */
    @RequestMapping("/checkout")
    @Transactional
    public R checkout(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        if (!currentUserService.isYonghu()) {
            return R.error(403, "仅普通用户可结算");
        }
        Object idsObj = payload == null ? null : payload.get("cartIds");
        if (!(idsObj instanceof List)) {
            return R.error("cartIds不能为空");
        }
        @SuppressWarnings("unchecked")
        List<Object> rawIds = (List<Object>) idsObj;
        if (rawIds.isEmpty()) {
            return R.error("请选择要结算的购物车商品");
        }

        Long buyerId = currentUserService.requireUserId();
        List<Long> cartIds = new ArrayList<Long>();
        for (Object o : rawIds) {
            try {
                cartIds.add(Long.valueOf(String.valueOf(o)));
            } catch (Exception ignore) {
            }
        }
        if (cartIds.isEmpty()) {
            return R.error("cartIds参数不合法");
        }

        List<CartEntity> carts = cartService.selectList(new EntityWrapper<CartEntity>().in("id", cartIds).eq("userid", buyerId));
        if (carts == null || carts.isEmpty()) {
            return R.error("购物车数据不存在或无权限");
        }

        // 1) 校验商品与库存，计算总价
        double totalAmount = 0D;
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        for (CartEntity c : carts) {
            if (c.getGoodid() == null) {
                return R.error("购物车商品缺失");
            }
            ShangpinxinxiEntity<?> goods = shangpinxinxiService.selectById(c.getGoodid());
            if (goods == null) {
                return R.error("商品不存在：" + c.getGoodid());
            }
            int qty = c.getBuynumber() == null ? 1 : Math.max(1, c.getBuynumber());
            int stock = goods.getAlllimittimes() == null ? 0 : goods.getAlllimittimes();
            if (stock < qty) {
                return R.error("库存不足：" + StringUtils.defaultString(goods.getShangpinbiaoti(), "商品") + "（剩余" + stock + "）");
            }
            double price = c.getDiscountprice() != null ? c.getDiscountprice() : (c.getPrice() != null ? c.getPrice() : (goods.getPrice() != null ? goods.getPrice() : 0D));
            if (price <= 0D) {
                return R.error("价格异常：" + StringUtils.defaultString(goods.getShangpinbiaoti(), "商品"));
            }
            double itemTotal = price * qty;
            totalAmount += itemTotal;

            Map<String, Object> it = new HashMap<String, Object>();
            it.put("cart", c);
            it.put("goods", goods);
            it.put("qty", qty);
            it.put("price", price);
            it.put("itemTotal", itemTotal);
            items.add(it);
        }
        if (totalAmount <= 0D) {
            return R.error("结算金额异常");
        }

        // 2) 一次性扣余额（余额不足直接失败）
        int moneyUpdated = jdbcTemplate.update(
            "UPDATE yonghu SET money = money - ? WHERE id = ? AND IFNULL(money,0) >= ?",
            totalAmount,
            buyerId,
            totalAmount
        );
        if (moneyUpdated <= 0) {
            return R.error("余额不足，无法结算");
        }

        // 3) 扣库存 + 生成同一批次的子订单 + 共享核销码
        String checkoutNo = generateCheckoutNo();
        String sharedPickupCode = generatePickupCode16Unique();
        Timestamp expireTime = new Timestamp(System.currentTimeMillis() + 24L * 60L * 60L * 1000L);
        List<Map<String, Object>> created = new ArrayList<Map<String, Object>>();
        for (Map<String, Object> it : items) {
            CartEntity c = (CartEntity) it.get("cart");
            ShangpinxinxiEntity<?> goods = (ShangpinxinxiEntity<?>) it.get("goods");
            int qty = (Integer) it.get("qty");
            double price = (Double) it.get("price");
            double itemTotal = (Double) it.get("itemTotal");

            int stockUpdated = jdbcTemplate.update(
                "UPDATE shangpinxinxi SET alllimittimes = alllimittimes - ? WHERE id = ? AND IFNULL(alllimittimes,0) >= ?",
                qty,
                goods.getId(),
                qty
            );
            if (stockUpdated <= 0) {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                return R.error("库存不足，结算失败：" + StringUtils.defaultString(goods.getShangpinbiaoti(), "商品"));
            }

            Long orderId = new Date().getTime() + Double.valueOf(Math.floor(Math.random() * 1000)).longValue();
            String orderNo = String.valueOf(System.currentTimeMillis()) + (100 + new Random().nextInt(900));

            // 卖家：优先从商品发布账号找到 yonghu.id（找不到也允许为空，商家端用 zhanghao 过滤可看到）
            Long sellerId = null;
            if (StringUtils.isNotBlank(goods.getZhanghao())) {
                YonghuEntity<?> seller = yonghuService.selectOne(new EntityWrapper<YonghuEntity>().eq("zhanghao", goods.getZhanghao()));
                if (seller != null) sellerId = seller.getId();
            }

            jdbcTemplate.update(
                "INSERT INTO orders(id, picture, buynumber, price, discountprice, total, discounttotal, type, status, "
                    + "userid, orderid, checkout_no, tablename, goodid, goodname, zhanghao, buyer_id, seller_id, "
                    + "pickup_code, pickup_code_status, pickup_code_expire_time, pay_time, order_status, pay_status, frozen_amount, version_num) "
                    + "VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?, NOW(), 'WAIT_VERIFY', 'PAID', ?, 0)",
                orderId,
                StringUtils.defaultIfBlank(c.getPicture(), goods.getShangpintupian()),
                qty,
                price,
                price,
                itemTotal,
                itemTotal,
                "余额",
                "待核销",
                buyerId,
                orderNo,
                checkoutNo,
                StringUtils.defaultIfBlank(c.getTablename(), "shangpinxinxi"),
                goods.getId(),
                StringUtils.defaultIfBlank(c.getGoodname(), goods.getShangpinbiaoti()),
                StringUtils.defaultIfBlank(c.getZhanghao(), goods.getZhanghao()),
                buyerId,
                sellerId,
                sharedPickupCode,
                "CREATED",
                expireTime,
                itemTotal
            );

            jdbcTemplate.update(
                "INSERT INTO order_verification(order_id, verify_code, verify_status, expire_time) VALUES(?, ?, '待核销', ?)",
                orderId,
                sharedPickupCode,
                expireTime
            );
            jdbcTemplate.update(
                "INSERT INTO order_status_log(order_id, from_status, to_status, operator_id, operator_role, operator_account, remark) VALUES(?,?,?,?,?,?,?)",
                orderId,
                "",
                "待核销",
                buyerId,
                currentUserService.getRoleOrEmpty(),
                currentUserService.getUsernameOrEmpty(),
                "购物车批量结算，批次号：" + checkoutNo
            );

            Map<String, Object> one = new HashMap<String, Object>();
            one.put("orderId", orderId);
            one.put("orderNo", orderNo);
            one.put("checkoutNo", checkoutNo);
            one.put("pickupCode", sharedPickupCode);
            one.put("amount", itemTotal);
            created.add(one);
        }

        // 4) 清理购物车
        cartService.deleteBatchIds(cartIds);

        Map<String, Object> data = new HashMap<String, Object>();
        data.put("checkoutNo", checkoutNo);
        data.put("pickupCode", sharedPickupCode);
        data.put("totalAmount", totalAmount);
        data.put("count", created.size());
        data.put("orders", created);
        return R.ok("结算成功").put("data", data);
    }

    private String generateCheckoutNo() {
        return "CO" + System.currentTimeMillis() + (100 + new Random().nextInt(900));
    }

    private String generatePickupCode16Unique() {
        Random random = new Random();
        for (int i = 0; i < 10; i++) {
            StringBuilder sb = new StringBuilder(16);
            for (int j = 0; j < 16; j++) {
                sb.append(PICKUP_CODE_ALPHABET.charAt(random.nextInt(PICKUP_CODE_ALPHABET.length())));
            }
            String code = sb.toString();
            try {
                Integer count = jdbcTemplate.queryForObject("SELECT COUNT(1) FROM orders WHERE pickup_code = ?", new Object[]{code}, Integer.class);
                if (count == null || count == 0) {
                    return code;
                }
            } catch (Exception ignore) {
            }
        }
        String base = Long.toString(System.currentTimeMillis(), 36);
        StringBuilder sb = new StringBuilder(base);
        while (sb.length() < 16) {
            sb.append(PICKUP_CODE_ALPHABET.charAt(random.nextInt(PICKUP_CODE_ALPHABET.length())));
        }
        return sb.substring(0, 16);
    }
    
	








}
