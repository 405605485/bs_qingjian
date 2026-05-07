package com.cl.controller;

import com.cl.security.CurrentUserService;
import com.cl.utils.R;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/message")
public class MessageController {

    private final JdbcTemplate jdbcTemplate;
    private final CurrentUserService currentUserService;

    public MessageController(JdbcTemplate jdbcTemplate, CurrentUserService currentUserService) {
        this.jdbcTemplate = jdbcTemplate;
        this.currentUserService = currentUserService;
    }

    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return R.error(401, "请先登录");
        }

        int page = parseInt(params.get("page"), 1);
        int limit = parseInt(params.get("limit"), 20);
        if (page < 1) {
            page = 1;
        }
        if (limit < 1 || limit > 200) {
            limit = 20;
        }

        String type = StringUtils.trimToEmpty((String) params.get("type"));
        String isRead = StringUtils.trimToEmpty(params.get("isread") == null ? null : String.valueOf(params.get("isread")));
        String sort = resolveSortColumn(StringUtils.trimToEmpty((String) params.get("sort")));
        String order = "ASC".equalsIgnoreCase((String) params.get("order")) ? "ASC" : "DESC";

        StringBuilder where = new StringBuilder(" FROM message_notice WHERE receiver_user_id = ? ");
        List<Object> args = new ArrayList<Object>();
        args.add(userId);

        if (StringUtils.isNotBlank(type)) {
            where.append(" AND message_type = ? ");
            args.add(type);
        }
        if ("0".equals(isRead) || "1".equals(isRead)) {
            where.append(" AND is_read = ? ");
            args.add(Integer.valueOf(isRead));
        }

        Long total = jdbcTemplate.queryForObject("SELECT COUNT(1) " + where.toString(), args.toArray(), Long.class);

        List<Object> listArgs = new ArrayList<Object>(args);
        listArgs.add((page - 1) * limit);
        listArgs.add(limit);

        String sql = "SELECT id,title,content,message_type AS type,is_read AS isread,"
            + "DATE_FORMAT(created_at,'%Y-%m-%d %H:%i:%s') AS addtime,biz_type AS bizType,biz_id AS bizId,biz_id AS bizid,"
            + "CASE WHEN biz_type='orders' THEN (SELECT orderid FROM orders o WHERE o.id = message_notice.biz_id LIMIT 1) ELSE NULL END AS orderid "
            + where.toString()
            + " ORDER BY " + sort + " " + order + " LIMIT ?, ?";

        List<Map<String, Object>> list = jdbcTemplate.queryForList(sql, listArgs.toArray());

        Map<String, Object> data = new HashMap<String, Object>();
        data.put("list", list);
        data.put("total", total == null ? 0 : total);
        data.put("pageSize", limit);
        data.put("currPage", page);

        return R.ok().put("data", data);
    }

    @RequestMapping("/unreadCount")
    public R unreadCount() {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return R.ok().put("data", 0);
        }
        Long count = jdbcTemplate.queryForObject(
            "SELECT COUNT(1) FROM message_notice WHERE receiver_user_id = ? AND is_read = 0",
            new Object[] { userId },
            Long.class
        );
        return R.ok().put("data", count == null ? 0 : count);
    }

    @RequestMapping("/read/{id}")
    public R markRead(@PathVariable("id") Long id) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return R.error(401, "请先登录");
        }
        int updated = jdbcTemplate.update(
            "UPDATE message_notice SET is_read = 1, read_time = NOW() WHERE id = ? AND receiver_user_id = ?",
            id,
            userId
        );
        if (updated <= 0) {
            return R.error("消息不存在或无权操作");
        }
        return R.ok();
    }

    @RequestMapping("/readAll")
    public R markAllRead() {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return R.error(401, "请先登录");
        }
        jdbcTemplate.update(
            "UPDATE message_notice SET is_read = 1, read_time = NOW() WHERE receiver_user_id = ? AND is_read = 0",
            userId
        );
        return R.ok();
    }

    private Long getCurrentUserId() {
        return currentUserService.getUserIdOrNull();
    }

    private int parseInt(Object value, int defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (Exception ex) {
            return defaultValue;
        }
    }

    private String resolveSortColumn(String sort) {
        if ("addtime".equalsIgnoreCase(sort) || "created_at".equalsIgnoreCase(sort)) {
            return "created_at";
        }
        if ("isread".equalsIgnoreCase(sort) || "is_read".equalsIgnoreCase(sort)) {
            return "is_read";
        }
        if ("type".equalsIgnoreCase(sort) || "message_type".equalsIgnoreCase(sort)) {
            return "message_type";
        }
        return "id";
    }
}
