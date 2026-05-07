package com.cl.controller;

import com.cl.security.CurrentUserService;
import com.cl.service.CreditService;
import com.cl.service.NotificationService;
import com.cl.utils.InputSanitizer;
import com.cl.utils.R;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/userReport")
public class UserReportController {

    private final JdbcTemplate jdbcTemplate;
    private final CurrentUserService currentUserService;
    private final NotificationService notificationService;
    private final CreditService creditService;

    public UserReportController(JdbcTemplate jdbcTemplate, CurrentUserService currentUserService,
                                NotificationService notificationService, CreditService creditService) {
        this.jdbcTemplate = jdbcTemplate;
        this.currentUserService = currentUserService;
        this.notificationService = notificationService;
        this.creditService = creditService;
    }

    @RequestMapping("/submit")
    public R submit(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long reporterId = currentUserService.isYonghu() ? currentUserService.requireUserId() : null;
        if (reporterId == null) return R.error(401, "请先登录");
        Long reportedUserId = parseLong(body.get("reportedUserId"));
        if (reportedUserId == null || reportedUserId <= 0) return R.error("请指定被举报人");
        if (reportedUserId.equals(reporterId)) return R.error("不能举报自己");
        String reason = sanitize(body.get("reason"));
        if (StringUtils.isBlank(reason)) return R.error("请填写举报原因");
        jdbcTemplate.update(
            "INSERT INTO user_report(report_user_id,reported_user_id,order_id,goods_id,reason,description,evidence_urls,status) VALUES(?,?,?,?,?,?,?,'待处理')",
            reporterId, reportedUserId, parseLong(body.get("orderId")), parseLong(body.get("goodsId")), reason,
            sanitize(body.get("description")), sanitize(body.get("evidenceUrls"))
        );
        return R.ok("举报已提交，等待处理");
    }

    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params) {
        if (!currentUserService.isAdmin()) return R.error(403, "无权限访问");
        int page = parseInt(params.get("page"), 1);
        int limit = clampLimit(parseInt(params.get("limit"), 20));
        String status = trim(params.get("status"));
        String reason = trim(params.get("reason"));
        String sort = resolveSortColumn(trim(params.get("sort")));
        String order = "ASC".equalsIgnoreCase(trim(params.get("order"))) ? "ASC" : "DESC";

        StringBuilder where = new StringBuilder(" FROM user_report ur WHERE 1=1 ");
        List<Object> args = new ArrayList<Object>();
        if (StringUtils.isNotBlank(status)) {
            where.append(" AND ur.status = ? ");
            args.add(status);
        }
        if (StringUtils.isNotBlank(reason)) {
            where.append(" AND ur.reason LIKE ? ");
            args.add(reason);
        }
        return buildPagedResult(page, limit, sort, order, where, args, false);
    }

    @RequestMapping("/myPage")
    public R myPage(@RequestParam Map<String, Object> params) {
        if (!currentUserService.isYonghu()) return R.error(401, "请先登录");
        int page = parseInt(params.get("page"), 1);
        int limit = clampLimit(parseInt(params.get("limit"), 20));
        String status = trim(params.get("status"));

        StringBuilder where = new StringBuilder(" FROM user_report ur WHERE ur.report_user_id = ? ");
        List<Object> args = new ArrayList<Object>();
        args.add(currentUserService.requireUserId());
        if (StringUtils.isNotBlank(status)) {
            where.append(" AND ur.status = ? ");
            args.add(status);
        }
        return buildPagedResult(page, limit, "ur.id", "DESC", where, args, true);
    }

    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id) {
        if (!currentUserService.isAdmin()) return R.error(403, "无权限访问");
        List<Map<String, Object>> list = jdbcTemplate.queryForList(baseSelect(false) + " WHERE ur.id = ? LIMIT 1", id);
        return R.ok().put("data", list.isEmpty() ? null : list.get(0));
    }

    @RequestMapping("/handle")
    @Transactional
    public R handle(@RequestBody Map<String, Object> body) {
        if (!currentUserService.isAdmin()) return R.error(403, "无权限操作");
        Long id = parseLong(body.get("id"));
        if (id == null || id <= 0) return R.error("举报记录不存在");
        String status = sanitize(body.get("status"));
        if (!"处理中".equals(status) && !"已成立".equals(status) && !"已驳回".equals(status)) return R.error("处理状态不正确");

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
            "SELECT id,report_user_id,reported_user_id,status,reason FROM user_report WHERE id=? LIMIT 1", id
        );
        if (rows.isEmpty()) return R.error("举报记录不存在");
        Map<String, Object> row = rows.get(0);
        String oldStatus = trim(row.get("status"));
        if ("已成立".equals(oldStatus) || "已驳回".equals(oldStatus)) return R.error("该举报已处理完成，请勿重复处理");

        Long adminId = currentUserService.requireUserId();
        String result = sanitize(body.get("result"));
        String handleRemark = sanitize(body.get("handleRemark"));
        jdbcTemplate.update(
            "UPDATE user_report SET status=?,result=?,handle_remark=?,handler_id=?,handle_time=NOW() WHERE id=?",
            status, result, handleRemark, adminId, id
        );

        Long reporterId = parseLong(row.get("report_user_id"));
        Long reportedUserId = parseLong(row.get("reported_user_id"));
        String reason = trim(row.get("reason"));
        if ("已成立".equals(status) && reportedUserId != null) {
            int penalty = parseInt(body.get("creditPenalty"), -8);
            int violationDelta = parseInt(body.get("violationDelta"), 1);
            int reportDelta = parseInt(body.get("reportDelta"), 1);
            if (penalty != 0) creditService.adjustUserCredit(reportedUserId, penalty, "举报成立：" + reason, "user_report", id, adminId);
            jdbcTemplate.update(
                "UPDATE yonghu SET violation_count=IFNULL(violation_count,0)+?,report_count=IFNULL(report_count,0)+? WHERE id=?",
                violationDelta, reportDelta, reportedUserId
            );
        }
        if (reporterId != null) {
            notificationService.sendToUser(
                reporterId, "用户", adminId, "report", "举报处理结果通知",
                "您提交的举报（原因：" + StringUtils.defaultIfBlank(reason, "未填写") + "）已处理，结果为【" + status + "】"
                    + (StringUtils.isNotBlank(result) ? "，处理结论：" + result : "")
                    + (StringUtils.isNotBlank(handleRemark) ? "，备注：" + handleRemark : ""),
                "user_report", id
            );
        }
        if (reportedUserId != null && "已成立".equals(status)) {
            notificationService.sendToUser(
                reportedUserId, "用户", adminId, "report", "举报成立通知",
                "您收到一条举报处理结果通知：因【" + StringUtils.defaultIfBlank(reason, "未填写") + "】举报已成立，请注意规范平台交易行为。"
                    + (StringUtils.isNotBlank(result) ? "处理结论：" + result : ""),
                "user_report", id
            );
        }
        jdbcTemplate.update(
            "INSERT INTO audit_log(biz_type,biz_id,action,operator_id,remark) VALUES(?,?,?,?,?)",
            "user_report", id, "HANDLE_" + status, adminId, StringUtils.defaultString(handleRemark, result)
        );
        return R.ok("处理成功");
    }

    private R buildPagedResult(int page, int limit, String sort, String order, StringBuilder where, List<Object> args, boolean mine) {
        Long total = jdbcTemplate.queryForObject("SELECT COUNT(1)" + where.toString(), args.toArray(), Long.class);
        List<Object> listArgs = new ArrayList<Object>(args);
        listArgs.add((Math.max(page, 1) - 1) * limit);
        listArgs.add(limit);
        List<Map<String, Object>> list = jdbcTemplate.queryForList(
            baseSelect(mine) + where + " ORDER BY " + sort + " " + order + " LIMIT ?, ?",
            listArgs.toArray()
        );
        Map<String, Object> data = new HashMap<String, Object>();
        data.put("list", list);
        data.put("total", total == null ? 0 : total);
        data.put("pageSize", limit);
        data.put("currPage", page);
        return R.ok().put("data", data);
    }

    private String baseSelect(boolean mine) {
        String fields = "SELECT ur.id,ur.addtime,ur.report_user_id AS reportUserId,ur.reported_user_id AS reportedUserId,"
            + "ur.order_id AS orderId,ur.goods_id AS goodsId,ur.reason,ur.description,ur.evidence_urls AS evidenceUrls,"
            + "ur.status,ur.result,ur.handler_id AS handlerId,ur.handle_time AS handleTime,ur.handle_remark AS handleRemark,";
        if (mine) {
            return fields + " reported.zhanghao AS reportedName FROM user_report ur LEFT JOIN yonghu reported ON reported.id=ur.reported_user_id";
        }
        return fields + " reporter.zhanghao AS reporterName,reported.zhanghao AS reportedName,handler.username AS handlerName"
            + " FROM user_report ur LEFT JOIN yonghu reporter ON reporter.id=ur.report_user_id"
            + " LEFT JOIN yonghu reported ON reported.id=ur.reported_user_id"
            + " LEFT JOIN users handler ON handler.id=ur.handler_id";
    }

    private int clampLimit(int limit) {
        return limit < 1 || limit > 200 ? 20 : limit;
    }

    private String sanitize(Object value) {
        return InputSanitizer.sanitizeNullableText(value == null ? null : String.valueOf(value));
    }

    private String trim(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }

    private int parseInt(Object value, int defaultValue) {
        try { return value == null || StringUtils.isBlank(String.valueOf(value)) ? defaultValue : Integer.parseInt(String.valueOf(value)); }
        catch (Exception ex) { return defaultValue; }
    }

    private Long parseLong(Object value) {
        try { return value == null || StringUtils.isBlank(String.valueOf(value)) ? null : Long.valueOf(String.valueOf(value)); }
        catch (Exception ex) { return null; }
    }

    private String resolveSortColumn(String sort) {
        if ("addtime".equalsIgnoreCase(sort)) return "ur.addtime";
        if ("status".equalsIgnoreCase(sort)) return "ur.status";
        if ("handleTime".equalsIgnoreCase(sort) || "handle_time".equalsIgnoreCase(sort)) return "ur.handle_time";
        return "ur.id";
    }
}
