package com.cl.service.impl;

import com.cl.entity.OrdersEntity;
import com.cl.entity.YonghuEntity;
import com.cl.service.CreditService;
import com.cl.service.YonghuService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class CreditServiceImpl implements CreditService {

    private final JdbcTemplate jdbcTemplate;
    private final YonghuService yonghuService;

    public CreditServiceImpl(JdbcTemplate jdbcTemplate, YonghuService yonghuService) {
        this.jdbcTemplate = jdbcTemplate;
        this.yonghuService = yonghuService;
    }

    @Override
    public void onOrderMainStatusChanged(OrdersEntity<?> order, String oldStatus, String newStatus) {
        if (order == null || StringUtils.isBlank(newStatus)) {
            return;
        }
        String oldS = StringUtils.trimToEmpty(oldStatus);
        String newS = StringUtils.trimToEmpty(newStatus);
        if (StringUtils.equals(oldS, newS)) {
            return;
        }
        if ("已完成".equals(newS) && !"已完成".equals(oldS)) {
            rewardOrderComplete(order);
            return;
        }
        if ("已取消".equals(newS) && !"已取消".equals(oldS)) {
            Long buyerId = order.getBuyerId() != null ? order.getBuyerId() : order.getUserid();
            if (buyerId != null) {
                adjustUserCredit(buyerId, -1, "订单取消", "order", order.getId(), null);
                jdbcTemplate.update("UPDATE yonghu SET trade_cancel_count = IFNULL(trade_cancel_count,0) + 1 WHERE id = ?", buyerId);
            }
        }
    }

    @Override
    public void adjustUserCredit(Long userId, int changeScore, String reason, String bizType, Long bizId, Long operatorId) {
        if (userId == null || changeScore == 0) {
            return;
        }
        jdbcTemplate.update(
            "INSERT INTO user_credit_record(user_id, change_score, reason, biz_type, biz_id, operator_id) VALUES(?,?,?,?,?,?)",
            userId, changeScore, reason, bizType, bizId, operatorId
        );
        YonghuEntity<?> user = yonghuService.selectById(userId);
        if (user == null) {
            return;
        }
        int base = user.getCreditScore() == null ? 100 : user.getCreditScore();
        int next = Math.max(0, Math.min(200, base + changeScore));
        user.setCreditScore(next);
        user.setCreditLevel(resolveLevel(next));
        yonghuService.updateById(user);
    }

    private void rewardOrderComplete(OrdersEntity<?> order) {
        Long buyerId = order.getBuyerId() != null ? order.getBuyerId() : order.getUserid();
        if (buyerId != null) {
            adjustUserCredit(buyerId, 2, "订单完成", "order", order.getId(), null);
            jdbcTemplate.update("UPDATE yonghu SET trade_success_count = IFNULL(trade_success_count,0) + 1 WHERE id = ?", buyerId);
        }
        if (order.getSellerId() != null && !order.getSellerId().equals(buyerId)) {
            adjustUserCredit(order.getSellerId(), 2, "订单完成(卖家)", "order", order.getId(), null);
            jdbcTemplate.update("UPDATE yonghu SET trade_success_count = IFNULL(trade_success_count,0) + 1 WHERE id = ?", order.getSellerId());
        }
    }

    private String resolveLevel(int score) {
        if (score >= 110) {
            return "优秀";
        }
        if (score >= 90) {
            return "良好";
        }
        if (score >= 70) {
            return "一般";
        }
        return "风险";
    }
}
