package com.cl.controller;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.annotation.IgnoreAuth;
import com.cl.entity.ShangpinxinxiEntity;
import com.cl.entity.view.ShangpinxinxiView;
import com.cl.security.CurrentUserService;
import com.cl.service.NotificationService;
import com.cl.service.RedisCacheService;
import com.cl.service.ShangpinxinxiService;
import com.cl.service.StoreupService;
import com.cl.utils.InputSanitizer;
import com.cl.utils.MPUtil;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.entity.StoreupEntity;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * ??????
 * ?????
 */
@RestController
@RequestMapping("/shangpinxinxi")
public class ShangpinxinxiController {
    @Autowired
    private ShangpinxinxiService shangpinxinxiService;

    @Autowired
    private StoreupService storeupService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private CurrentUserService currentUserService;

    @Autowired
    private RedisCacheService redisCacheService;

    @Value("${app.cache.goods-list-ttl-seconds:120}")
    private long goodsListTtlSeconds;

    @Value("${app.cache.goods-detail-ttl-seconds:300}")
    private long goodsDetailTtlSeconds;

    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, ShangpinxinxiEntity shangpinxinxi, HttpServletRequest request) {
        // 说明：
        // - “普通用户(买家)”需要能看到全站已上架商品；不能强制按账号过滤
        // - 只有在“我的商品/管理端”场景才按当前账号过滤（前端会带 mine=1）
        if (currentUserService.isYonghu() || "shangjia".equals(currentUserService.getTableNameOrEmpty())) {
            String mine = request.getParameter("mine");
            if ("1".equals(mine) && StringUtils.isBlank(shangpinxinxi.getZhanghao())) {
                shangpinxinxi.setZhanghao(currentUserService.requireJwtUser().getUsername());
            }
        }
        if (shangpinxinxi.getIsDeleted() == null) {
            shangpinxinxi.setIsDeleted(0);
        }

        EntityWrapper<ShangpinxinxiEntity> ew = new EntityWrapper<ShangpinxinxiEntity>();
        PageUtils page = shangpinxinxiService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, shangpinxinxi), params), params));
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, ShangpinxinxiEntity shangpinxinxi, HttpServletRequest request) {
        if (redisCacheService != null) {
            String cacheKey = redisCacheService.key(RedisCacheService.GOODS_PREFIX + "list:", redisCacheService.requestParams(request));
            return redisCacheService.getOrLoad(cacheKey, goodsListTtlSeconds, () -> {
                if (StringUtils.isBlank(shangpinxinxi.getStatus())) {
                    shangpinxinxi.setStatus("宸查€氳繃");
                }
                if (shangpinxinxi.getIsDeleted() == null) {
                    shangpinxinxi.setIsDeleted(0);
                }
                EntityWrapper<ShangpinxinxiEntity> ew = new EntityWrapper<ShangpinxinxiEntity>();
                PageUtils page = shangpinxinxiService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, shangpinxinxi), params), params));
                return R.ok().put("data", page);
            });
        }
        if (StringUtils.isBlank(shangpinxinxi.getStatus())) {
            // 默认只展示审核通过且未删除的商品
            shangpinxinxi.setStatus("已通过");
        }
        if (shangpinxinxi.getIsDeleted() == null) {
            shangpinxinxi.setIsDeleted(0);
        }

        EntityWrapper<ShangpinxinxiEntity> ew = new EntityWrapper<ShangpinxinxiEntity>();
        PageUtils page = shangpinxinxiService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, shangpinxinxi), params), params));
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R list(ShangpinxinxiEntity shangpinxinxi) {
        EntityWrapper<ShangpinxinxiEntity> ew = new EntityWrapper<ShangpinxinxiEntity>();
        ew.allEq(MPUtil.allEQMapPre(shangpinxinxi, "shangpinxinxi"));
        return R.ok().put("data", shangpinxinxiService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(ShangpinxinxiEntity shangpinxinxi) {
        EntityWrapper<ShangpinxinxiEntity> ew = new EntityWrapper<ShangpinxinxiEntity>();
        ew.allEq(MPUtil.allEQMapPre(shangpinxinxi, "shangpinxinxi"));
        ShangpinxinxiView shangpinxinxiView = shangpinxinxiService.selectView(ew);
        return R.ok("????????????").put("data", shangpinxinxiView);
    }

    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id) {
        String cacheKey = redisCacheService.key(RedisCacheService.GOODS_PREFIX + "info:", id);
        return redisCacheService.getOrLoad(cacheKey, goodsDetailTtlSeconds, () -> loadGoodsInfo(id));
    }

    private R loadGoodsInfo(Long id) {
        ShangpinxinxiEntity shangpinxinxi = shangpinxinxiService.selectView(new EntityWrapper<ShangpinxinxiEntity>().eq("id", id));
        return R.ok().put("data", shangpinxinxi);
    }

    @IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id) {
        String cacheKey = redisCacheService.key(RedisCacheService.GOODS_PREFIX + "detail:", id);
        R result = redisCacheService.getOrLoad(cacheKey, goodsDetailTtlSeconds, () -> loadGoodsInfo(id));
        if (result.get("data") != null) {
            jdbcTemplate.update("UPDATE shangpinxinxi SET clicknum = IFNULL(clicknum,0) + 1 WHERE id = ?", id);
        }
        return result;
    }

    @RequestMapping("/like/{id}")
    @Transactional
    public R like(@PathVariable("id") Long id) {
        Long userId = currentUserService.requireUserId();
        ShangpinxinxiEntity goods = shangpinxinxiService.selectById(id);
        if (goods == null || (goods.getIsDeleted() != null && goods.getIsDeleted() == 1)) {
            return R.error("商品不存在");
        }

        Integer exist = jdbcTemplate.queryForObject(
            "SELECT COUNT(1) FROM storeup WHERE tablename=? AND type=? AND refid=? AND userid=?",
            Integer.class,
            "shangpinxinxi",
            "21",
            id,
            userId
        );
        if (exist != null && exist > 0) {
            return R.ok().put("liked", true).put("likeCount", queryLikeCount(id)).put("message", "already_liked");
        }

        StoreupEntity storeup = new StoreupEntity();
        storeup.setId(new Date().getTime() + Double.valueOf(Math.floor(Math.random() * 1000)).longValue());
        storeup.setRefid(id);
        storeup.setTablename("shangpinxinxi");
        storeup.setName(StringUtils.defaultString(goods.getShangpinbiaoti(), ""));
        storeup.setPicture(firstPicture(goods.getShangpintupian()));
        storeup.setType("21");
        storeup.setUserid(userId);
        storeupService.insert(storeup);

        refreshLikeCount(id);
        evictGoodsCache();
        return R.ok().put("liked", true).put("likeCount", queryLikeCount(id));
    }

    @RequestMapping("/like/state")
    public R likeState(@RequestBody Map<String, Object> payload) {
        List<Long> ids = parseIds(payload == null ? null : payload.get("ids"));
        Map<String, Object> state = buildLikeState(ids, currentUserService.getUserIdOrNull());
        return R.ok().put("data", state);
    }

    @RequestMapping("/save")
    public R save(@RequestBody ShangpinxinxiEntity shangpinxinxi, HttpServletRequest request) {
        normalizeGoodsPayload(shangpinxinxi, request);
        shangpinxinxi.setId(new Date().getTime() + Double.valueOf(Math.floor(Math.random() * 1000)).longValue());
        if (StringUtils.isBlank(shangpinxinxi.getStatus())) {
            shangpinxinxi.setStatus("????");
        }
        if (shangpinxinxi.getIsDeleted() == null) {
            shangpinxinxi.setIsDeleted(0);
        }
        shangpinxinxiService.insert(shangpinxinxi);

        auditLog("goods", shangpinxinxi.getId(), "CREATE", getCurrentOperatorId(request), "???????");
        evictGoodsCache();
        return R.ok();
    }

    @RequestMapping("/add")
    public R add(@RequestBody ShangpinxinxiEntity shangpinxinxi, HttpServletRequest request) {
        return save(shangpinxinxi, request);
    }

    @RequestMapping("/update")
    @Transactional
    public R update(@RequestBody ShangpinxinxiEntity shangpinxinxi, HttpServletRequest request) {
        if (shangpinxinxi.getId() == null) {
            return R.error("???ID???????");
        }
        ShangpinxinxiEntity db = shangpinxinxiService.selectById(shangpinxinxi.getId());
        if (db == null) {
            return R.error("?????????");
        }

        String oldStatus = StringUtils.defaultString(db.getStatus(), "????");
        String newStatus = StringUtils.trimToEmpty(shangpinxinxi.getStatus());
        boolean statusChanged = StringUtils.isNotBlank(newStatus) && !StringUtils.equals(oldStatus, newStatus);

        normalizeGoodsPayload(shangpinxinxi, request);
        if (statusChanged) {
            shangpinxinxi.setAuditTime(new Date());
            shangpinxinxi.setAuditUserId(getCurrentOperatorId(request));
        }

        shangpinxinxiService.updateById(shangpinxinxi);

        if (statusChanged) {
            String action = "AUDIT_" + newStatus;
            auditLog("goods", shangpinxinxi.getId(), action, getCurrentOperatorId(request), StringUtils.defaultString(shangpinxinxi.getAuditRemark(), ""));
            notificationService.sendToYonghuAccount(
                db.getZhanghao(),
                getCurrentOperatorId(request),
                "audit",
                "???????????",
                "????????" + StringUtils.defaultString(db.getShangpinbiaoti(), "") + "??????????" + newStatus + "??",
                "shangpinxinxi",
                db.getId()
            );
        }

        evictGoodsCache();
        return R.ok();
    }

    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids) {
        shangpinxinxiService.deleteBatchIds(Arrays.asList(ids));
        evictGoodsCache();
        return R.ok();
    }

    private void evictGoodsCache() {
        redisCacheService.evictByPrefix(RedisCacheService.GOODS_PREFIX);
    }

    private void normalizeGoodsPayload(ShangpinxinxiEntity shangpinxinxi, HttpServletRequest request) {
        if (StringUtils.isNotBlank(shangpinxinxi.getShangpinbiaoti())) {
            shangpinxinxi.setShangpinbiaoti(InputSanitizer.sanitizeNullableText(shangpinxinxi.getShangpinbiaoti()));
        }
        if (StringUtils.isNotBlank(shangpinxinxi.getPinpai())) {
            shangpinxinxi.setPinpai(InputSanitizer.sanitizeNullableText(shangpinxinxi.getPinpai()));
        }
        if (StringUtils.isNotBlank(shangpinxinxi.getShangpinleixing())) {
            shangpinxinxi.setShangpinleixing(InputSanitizer.sanitizeNullableText(shangpinxinxi.getShangpinleixing()));
        }
        if (StringUtils.isNotBlank(shangpinxinxi.getShangpinchengse())) {
            shangpinxinxi.setShangpinchengse(InputSanitizer.sanitizeNullableText(shangpinxinxi.getShangpinchengse()));
        }
        if (StringUtils.isNotBlank(shangpinxinxi.getAuditRemark())) {
            shangpinxinxi.setAuditRemark(InputSanitizer.sanitizeNullableText(shangpinxinxi.getAuditRemark()));
        }
        if (StringUtils.isNotBlank(shangpinxinxi.getOffShelfReason())) {
            shangpinxinxi.setOffShelfReason(InputSanitizer.sanitizeNullableText(shangpinxinxi.getOffShelfReason()));
        }
        if (StringUtils.isNotBlank(shangpinxinxi.getShangpinxiangqing())) {
            shangpinxinxi.setShangpinxiangqing(InputSanitizer.sanitizeRichText(shangpinxinxi.getShangpinxiangqing()));
        }

        if (currentUserService.isYonghu() && StringUtils.isBlank(shangpinxinxi.getZhanghao())) {
            shangpinxinxi.setZhanghao(currentUserService.requireJwtUser().getUsername());
        }
    }

    private Long getCurrentOperatorId(HttpServletRequest request) {
        return currentUserService.getUserIdOrNull();
    }

    private void auditLog(String bizType, Long bizId, String action, Long operatorId, String remark) {
        jdbcTemplate.update(
            "INSERT INTO audit_log(biz_type,biz_id,action,operator_id,remark) VALUES(?,?,?,?,?)",
            bizType,
            bizId,
            action,
            operatorId,
            StringUtils.defaultString(remark, "")
        );
    }

    private void refreshLikeCount(Long goodsId) {
        jdbcTemplate.update(
            "UPDATE shangpinxinxi SET storeupnum=(SELECT COUNT(1) FROM storeup WHERE tablename=? AND type=? AND refid=?) WHERE id=?",
            "shangpinxinxi",
            "21",
            goodsId,
            goodsId
        );
    }

    private int queryLikeCount(Long goodsId) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(1) FROM storeup WHERE tablename=? AND type=? AND refid=?",
            Integer.class,
            "shangpinxinxi",
            "21",
            goodsId
        );
        return count == null ? 0 : count;
    }

    private Map<String, Object> buildLikeState(List<Long> ids, Long userId) {
        Map<String, Object> result = new HashMap<String, Object>();
        if (ids == null || ids.isEmpty()) {
            return result;
        }
        for (Long id : ids) {
            if (id == null) {
                continue;
            }
            Map<String, Object> item = new HashMap<String, Object>();
            item.put("likeCount", queryLikeCount(id));
            if (userId == null) {
                item.put("liked", false);
            } else {
                Integer liked = jdbcTemplate.queryForObject(
                    "SELECT COUNT(1) FROM storeup WHERE tablename=? AND type=? AND refid=? AND userid=?",
                    Integer.class,
                    "shangpinxinxi",
                    "21",
                    id,
                    userId
                );
                item.put("liked", liked != null && liked > 0);
            }
            result.put(String.valueOf(id), item);
        }
        return result;
    }

    private List<Long> parseIds(Object idsObj) {
        List<Long> ids = new ArrayList<Long>();
        if (!(idsObj instanceof List)) {
            return ids;
        }
        List<?> raw = (List<?>) idsObj;
        for (Object obj : raw) {
            if (obj == null) {
                continue;
            }
            try {
                ids.add(Long.valueOf(String.valueOf(obj)));
            } catch (Exception ignore) {
            }
        }
        return ids;
    }

    private String firstPicture(String picture) {
        if (StringUtils.isBlank(picture)) {
            return "";
        }
        String[] arr = picture.split(",");
        return arr.length > 0 ? arr[0] : "";
    }
}
