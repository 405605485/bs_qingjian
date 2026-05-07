package com.cl.controller;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.annotation.IgnoreAuth;
import com.cl.entity.YonghuEntity;
import com.cl.entity.view.YonghuView;
import com.cl.security.CurrentUserService;
import com.cl.security.JwtTokenProvider;
import com.cl.security.JwtUserDetails;
import com.cl.security.PasswordSupport;
import com.cl.service.AuthService;
import com.cl.service.NotificationService;
import com.cl.service.YonghuService;
import com.cl.utils.InputSanitizer;
import com.cl.utils.MPUtil;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import java.sql.Timestamp;
import java.util.Arrays;
import java.util.Date;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户
 * 后端接口
 */
@RestController
@RequestMapping("/yonghu")
public class YonghuController {
    @Autowired
    private YonghuService yonghuService;

    @Autowired
    private AuthService authService;

    @Autowired
    private PasswordSupport passwordSupport;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private CurrentUserService currentUserService;

    @IgnoreAuth
    @RequestMapping(value = "/login")
    public R login(String username, String password, String captcha, HttpServletRequest request) {
        return authService.loginYonghu(username, password);
    }

    @IgnoreAuth
    @RequestMapping("/sendemail")
    public R sendEmailCode(String email) {
        String safeEmail = InputSanitizer.sanitizeNullableText(email);
        if (StringUtils.isBlank(safeEmail)) {
            return R.error("邮箱不能为空");
        }
        if (!safeEmail.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            return R.error("邮箱格式不正确");
        }
        if (!InputSanitizer.isCampusEmail(safeEmail)) {
            return R.error("仅支持校园邮箱");
        }
        Integer used = jdbcTemplate.queryForObject(
            "SELECT COUNT(1) FROM yonghu WHERE email = ?",
            new Object[] { safeEmail },
            Integer.class
        );
        if (used != null && used > 0) {
            return R.error("该邮箱已被注册");
        }

        String code = String.valueOf((int) (Math.random() * 900000) + 100000);
        Timestamp expireTime = new Timestamp(System.currentTimeMillis() + 10L * 60L * 1000L);

        jdbcTemplate.update(
            "INSERT INTO user_verify_record(user_id, email, verify_code, code_expire_time, verified, audit_status) VALUES(NULL, ?, ?, ?, 0, '待审核')",
            safeEmail,
            code,
            expireTime
        );

        System.out.println("[DEV] campus email verify code for " + safeEmail + " = " + code);
        return R.ok("验证码已发送");
    }

    @IgnoreAuth
    @RequestMapping("/register")
    @Transactional
    public R register(@RequestBody YonghuEntity yonghu) {
        String username = InputSanitizer.sanitizeNullableText(yonghu.getZhanghao());
        String rawPassword = yonghu.getMima();
        String phone = InputSanitizer.sanitizeNullableText(yonghu.getShouji());
        String email = InputSanitizer.sanitizeNullableText(yonghu.getEmail());

        if (StringUtils.isBlank(username)) {
            return R.error("账号不能为空");
        }
        if (StringUtils.isBlank(rawPassword)) {
            return R.error("密码不能为空");
        }
        if (rawPassword.length() < 6) {
            return R.error("密码至少6位");
        }
        if (StringUtils.isBlank(email) || !InputSanitizer.isCampusEmail(email)) {
            return R.error("请填写有效的 @zut.edu.cn 校园邮箱");
        }

        YonghuEntity existed = yonghuService.selectOne(new EntityWrapper<YonghuEntity>().eq("zhanghao", username));
        if (existed != null) {
            return R.error("用户已存在");
        }
        YonghuEntity emailUsed = yonghuService.selectOne(new EntityWrapper<YonghuEntity>().eq("email", email));
        if (emailUsed != null) {
            return R.error("该邮箱已被注册");
        }

        yonghu.setId(new Date().getTime() + Double.valueOf(Math.floor(Math.random() * 1000)).longValue());
        yonghu.setZhanghao(username);
        yonghu.setMima(passwordSupport.encode(rawPassword));
        yonghu.setShouji(phone);
        yonghu.setEmail(email);
        // 无需邮箱验证码：后缀由 isCampusEmail 校验；信箱未验证
        yonghu.setEmailVerified(0);
        // 通过后缀视为校园域内账号
        yonghu.setCampusVerified(1);
        yonghu.setIsCampusVerified(1);
        yonghu.setIdentityStatus(StringUtils.defaultIfBlank(yonghu.getIdentityStatus(), "未认证"));
        yonghu.setCreditScore(yonghu.getCreditScore() == null ? 100 : yonghu.getCreditScore());
        yonghu.setCreditLevel(resolveCreditLevel(yonghu.getCreditScore()));
        yonghu.setStatus(StringUtils.defaultIfBlank(yonghu.getStatus(), "正常"));
        yonghu.setTradeSuccessCount(0);
        yonghu.setTradeCancelCount(0);
        yonghu.setReportCount(0);
        yonghu.setViolationCount(0);

        yonghuService.insert(yonghu);

        notificationService.sendToUser(
            yonghu.getId(),
            "用户",
            null,
            "system",
            "注册成功",
            "欢迎加入校园二手交易平台。",
            "yonghu",
            yonghu.getId()
        );

        return R.ok();
    }

    @RequestMapping("/logout")
    public R logout() {
        SecurityContextHolder.clearContext();
        return R.ok("退出成功");
    }

    @RequestMapping("/session")
    public R getCurrUser() {
        JwtUserDetails current = jwtTokenProvider.getCurrentUser();
        if (current == null || !"yonghu".equals(current.getTableName())) {
            return R.error(401, "请先登录");
        }
        Long id = current.getUserId();
        YonghuEntity u = yonghuService.selectById(id);
        if (u != null) {
            u.setIsCampusVerified(u.getCampusVerified());
        }
        return R.ok().put("data", u);
    }

    @IgnoreAuth
    @RequestMapping(value = "/resetPass")
    public R resetPass(String username, HttpServletRequest request) {
        YonghuEntity u = yonghuService.selectOne(new EntityWrapper<YonghuEntity>().eq("zhanghao", username));
        if (u == null) {
            return R.error("账号不存在");
        }
        u.setMima(passwordSupport.encode("123456"));
        yonghuService.updateById(u);
        return R.ok("密码已重置为：123456");
    }

    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, YonghuEntity yonghu, HttpServletRequest request) {
        EntityWrapper<YonghuEntity> ew = new EntityWrapper<YonghuEntity>();
        PageUtils page = yonghuService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, yonghu), params), params));
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, YonghuEntity yonghu, HttpServletRequest request) {
        EntityWrapper<YonghuEntity> ew = new EntityWrapper<YonghuEntity>();
        PageUtils page = yonghuService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, yonghu), params), params));
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R list(YonghuEntity yonghu) {
        EntityWrapper<YonghuEntity> ew = new EntityWrapper<YonghuEntity>();
        ew.allEq(MPUtil.allEQMapPre(yonghu, "yonghu"));
        return R.ok().put("data", yonghuService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(YonghuEntity yonghu) {
        EntityWrapper<YonghuEntity> ew = new EntityWrapper<YonghuEntity>();
        ew.allEq(MPUtil.allEQMapPre(yonghu, "yonghu"));
        YonghuView yonghuView = yonghuService.selectView(ew);
        return R.ok("查询用户成功").put("data", yonghuView);
    }

    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id) {
        YonghuEntity yonghu = yonghuService.selectView(new EntityWrapper<YonghuEntity>().eq("id", id));
        if (yonghu != null) {
            yonghu.setIsCampusVerified(yonghu.getCampusVerified());
        }
        return R.ok().put("data", yonghu);
    }

    @IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id) {
        YonghuEntity yonghu = yonghuService.selectView(new EntityWrapper<YonghuEntity>().eq("id", id));
        if (yonghu != null) {
            yonghu.setIsCampusVerified(yonghu.getCampusVerified());
        }
        return R.ok().put("data", yonghu);
    }

    @RequestMapping("/save")
    public R save(@RequestBody YonghuEntity yonghu, HttpServletRequest request) {
        YonghuEntity u = yonghuService.selectOne(new EntityWrapper<YonghuEntity>().eq("zhanghao", yonghu.getZhanghao()));
        if (u != null) {
            return R.error("用户已存在");
        }
        if (StringUtils.isBlank(yonghu.getMima())) {
            return R.error("密码不能为空");
        }

        yonghu.setId(new Date().getTime());
        yonghu.setZhanghao(InputSanitizer.sanitizeNullableText(yonghu.getZhanghao()));
        yonghu.setShouji(InputSanitizer.sanitizeNullableText(yonghu.getShouji()));
        yonghu.setEmail(InputSanitizer.sanitizeNullableText(yonghu.getEmail()));
        yonghu.setMima(passwordSupport.encode(yonghu.getMima()));
        if (StringUtils.isBlank(yonghu.getStatus())) {
            yonghu.setStatus("正常");
        }
        if (yonghu.getCreditScore() == null) {
            yonghu.setCreditScore(100);
            yonghu.setCreditLevel(resolveCreditLevel(100));
        }
        yonghuService.insert(yonghu);
        return R.ok();
    }

    @RequestMapping("/add")
    public R add(@RequestBody YonghuEntity yonghu, HttpServletRequest request) {
        return save(yonghu, request);
    }

    @RequestMapping("/update")
    @Transactional
    public R update(@RequestBody YonghuEntity yonghu, HttpServletRequest request) {
        if (StringUtils.isNotBlank(yonghu.getMima())) {
            yonghu.setMima(passwordSupport.encodeIfNeeded(yonghu.getMima()));
        } else {
            yonghu.setMima(null);
        }

        if (StringUtils.isNotBlank(yonghu.getZhanghao())) {
            yonghu.setZhanghao(InputSanitizer.sanitizeNullableText(yonghu.getZhanghao()));
        }
        if (StringUtils.isNotBlank(yonghu.getShouji())) {
            yonghu.setShouji(InputSanitizer.sanitizeNullableText(yonghu.getShouji()));
        }
        if (StringUtils.isNotBlank(yonghu.getEmail())) {
            yonghu.setEmail(InputSanitizer.sanitizeNullableText(yonghu.getEmail()));
        }

        if (yonghu.getCreditScore() != null && StringUtils.isBlank(yonghu.getCreditLevel())) {
            yonghu.setCreditLevel(resolveCreditLevel(yonghu.getCreditScore()));
        }

        yonghuService.updateById(yonghu);
        return R.ok();
    }

    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids) {
        yonghuService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }

    private String resolveCreditLevel(Integer score) {
        int s = score == null ? 100 : score;
        if (s >= 110) {
            return "优秀";
        }
        if (s >= 90) {
            return "良好";
        }
        if (s >= 70) {
            return "一般";
        }
        return "风险";
    }
}
