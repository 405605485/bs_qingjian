package com.cl.service;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.YonghuEntity;
import java.sql.Timestamp;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final JdbcTemplate jdbcTemplate;
    private final YonghuService yonghuService;

    public NotificationService(JdbcTemplate jdbcTemplate, YonghuService yonghuService) {
        this.jdbcTemplate = jdbcTemplate;
        this.yonghuService = yonghuService;
    }

    public void sendToUser(Long receiverUserId, String receiverRole, Long senderUserId,
                           String messageType, String title, String content,
                           String bizType, Long bizId) {
        if (receiverUserId == null || StringUtils.isBlank(title) || StringUtils.isBlank(content)) {
            return;
        }
        String safeType = StringUtils.defaultIfBlank(messageType, "system");
        String safeRole = StringUtils.defaultIfBlank(receiverRole, "用户");
        String safeBizType = StringUtils.defaultString(bizType, "system");
        jdbcTemplate.update(
            "INSERT INTO message_notice(receiver_user_id, receiver_role, sender_user_id, message_type, title, content, biz_type, biz_id, is_read, created_at) "
                + "VALUES(?,?,?,?,?,?,?,?,0,?)",
            receiverUserId,
            safeRole,
            senderUserId,
            safeType,
            title,
            content,
            safeBizType,
            bizId,
            new Timestamp(System.currentTimeMillis())
        );
    }

    public void sendToYonghuAccount(String zhanghao, Long senderUserId,
                                    String messageType, String title, String content,
                                    String bizType, Long bizId) {
        if (StringUtils.isBlank(zhanghao)) {
            return;
        }
        YonghuEntity yonghu = yonghuService.selectOne(new EntityWrapper<YonghuEntity>().eq("zhanghao", zhanghao));
        if (yonghu == null || yonghu.getId() == null) {
            return;
        }
        sendToUser(yonghu.getId(), "用户", senderUserId, messageType, title, content, bizType, bizId);
    }
}

