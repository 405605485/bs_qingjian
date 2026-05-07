package com.cl.controller;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.annotation.IgnoreAuth;
import com.cl.entity.ShangjiaEntity;
import com.cl.entity.view.ShangjiaView;
import com.cl.security.CurrentUserService;
import com.cl.security.JwtTokenProvider;
import com.cl.security.JwtUserDetails;
import com.cl.security.PasswordSupport;
import com.cl.service.AuthService;
import com.cl.service.ShangjiaService;
import com.cl.utils.InputSanitizer;
import com.cl.utils.MPUtil;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import java.util.Arrays;
import java.util.Date;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商家
 * 后端接口
 */
@RestController
@RequestMapping("/shangjia")
public class ShangjiaController {

    @Autowired
    private ShangjiaService shangjiaService;

    @Autowired
    private AuthService authService;

    @Autowired
    private PasswordSupport passwordSupport;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private CurrentUserService currentUserService;

    /**
     * 登录
     */
    @IgnoreAuth
    @RequestMapping(value = "/login")
    public R login(String username, String password, String captcha, HttpServletRequest request) {
        return authService.loginShangjia(username, password);
    }

    /**
     * 注销
     */
    @RequestMapping("/logout")
    public R logout() {
        SecurityContextHolder.clearContext();
        return R.ok("退出成功");
    }

    /**
     * 获取当前登录商家 session 信息
     */
    @RequestMapping("/session")
    public R getCurrUser() {
        JwtUserDetails current = jwtTokenProvider.getCurrentUser();
        if (current == null || !"shangjia".equals(current.getTableName())) {
            return R.error(401, "请先登录");
        }
        ShangjiaEntity shangjia = shangjiaService.selectById(current.getUserId());
        return R.ok().put("data", shangjia);
    }

    /**
     * 重置密码
     */
    @IgnoreAuth
    @RequestMapping(value = "/resetPass")
    public R resetPass(String username, HttpServletRequest request) {
        ShangjiaEntity s = shangjiaService.selectOne(new EntityWrapper<ShangjiaEntity>().eq("zhanghao", username));
        if (s == null) {
            return R.error("账号不存在");
        }
        s.setMima(passwordSupport.encode("123456"));
        shangjiaService.updateById(s);
        return R.ok("密码已重置为：123456");
    }

    /**
     * 分页列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, ShangjiaEntity shangjia, HttpServletRequest request) {
        EntityWrapper<ShangjiaEntity> ew = new EntityWrapper<ShangjiaEntity>();
        PageUtils page = shangjiaService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, shangjia), params), params));
        return R.ok().put("data", page);
    }

    /**
     * 列表
     */
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, ShangjiaEntity shangjia, HttpServletRequest request) {
        EntityWrapper<ShangjiaEntity> ew = new EntityWrapper<ShangjiaEntity>();
        PageUtils page = shangjiaService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, shangjia), params), params));
        return R.ok().put("data", page);
    }

    /**
     * 列表（不分页）
     */
    @RequestMapping("/lists")
    public R lists(ShangjiaEntity shangjia) {
        EntityWrapper<ShangjiaEntity> ew = new EntityWrapper<ShangjiaEntity>();
        ew.allEq(MPUtil.allEQMapPre(shangjia, "shangjia"));
        return R.ok().put("data", shangjiaService.selectListView(ew));
    }

    /**
     * 查询
     */
    @RequestMapping("/query")
    public R query(ShangjiaEntity shangjia) {
        EntityWrapper<ShangjiaEntity> ew = new EntityWrapper<ShangjiaEntity>();
        ew.allEq(MPUtil.allEQMapPre(shangjia, "shangjia"));
        ShangjiaView shangjiaView = shangjiaService.selectView(ew);
        return R.ok("查询商家成功").put("data", shangjiaView);
    }

    /**
     * 信息
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id) {
        ShangjiaEntity shangjia = shangjiaService.selectView(new EntityWrapper<ShangjiaEntity>().eq("id", id));
        return R.ok().put("data", shangjia);
    }

    /**
     * 详情（公开）
     */
    @IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id) {
        ShangjiaEntity shangjia = shangjiaService.selectView(new EntityWrapper<ShangjiaEntity>().eq("id", id));
        return R.ok().put("data", shangjia);
    }

    /**
     * 新增
     */
    @RequestMapping("/save")
    public R save(@RequestBody ShangjiaEntity shangjia, HttpServletRequest request) {
        ShangjiaEntity existed = shangjiaService.selectOne(new EntityWrapper<ShangjiaEntity>().eq("zhanghao", shangjia.getZhanghao()));
        if (existed != null) {
            return R.error("账号已存在");
        }
        if (StringUtils.isBlank(shangjia.getMima())) {
            return R.error("密码不能为空");
        }
        shangjia.setId(new Date().getTime());
        shangjia.setZhanghao(InputSanitizer.sanitizeNullableText(shangjia.getZhanghao()));
        shangjia.setShouji(InputSanitizer.sanitizeNullableText(shangjia.getShouji()));
        shangjia.setMima(passwordSupport.encode(shangjia.getMima()));
        if (StringUtils.isBlank(shangjia.getStatus())) {
            shangjia.setStatus("正常");
        }
        if (StringUtils.isBlank(shangjia.getShenheStatus())) {
            shangjia.setShenheStatus("待审核");
        }
        if (shangjia.getCreditScore() == null) {
            shangjia.setCreditScore(100);
            shangjia.setCreditLevel("良好");
        }
        shangjia.setTradeSuccessCount(0);
        shangjia.setTradeCancelCount(0);
        shangjia.setReportCount(0);
        shangjiaService.insert(shangjia);
        return R.ok();
    }

    /**
     * 修改
     */
    @RequestMapping("/update")
    public R update(@RequestBody ShangjiaEntity shangjia, HttpServletRequest request) {
        if (StringUtils.isNotBlank(shangjia.getMima())) {
            shangjia.setMima(passwordSupport.encodeIfNeeded(shangjia.getMima()));
        } else {
            shangjia.setMima(null);
        }
        if (StringUtils.isNotBlank(shangjia.getZhanghao())) {
            shangjia.setZhanghao(InputSanitizer.sanitizeNullableText(shangjia.getZhanghao()));
        }
        if (StringUtils.isNotBlank(shangjia.getShouji())) {
            shangjia.setShouji(InputSanitizer.sanitizeNullableText(shangjia.getShouji()));
        }
        shangjiaService.updateById(shangjia);
        return R.ok();
    }

    /**
     * 删除
     */
    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids) {
        shangjiaService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }

    /**
     * 修改个人信息（商家自己操作）
     */
    @RequestMapping("/updateSelf")
    public R updateSelf(@RequestBody ShangjiaEntity shangjia) {
        JwtUserDetails current = jwtTokenProvider.getCurrentUser();
        if (current == null || !"shangjia".equals(current.getTableName())) {
            return R.error(401, "请先登录");
        }
        shangjia.setId(current.getUserId());
        if (StringUtils.isNotBlank(shangjia.getMima())) {
            shangjia.setMima(passwordSupport.encodeIfNeeded(shangjia.getMima()));
        } else {
            shangjia.setMima(null);
        }
        shangjiaService.updateById(shangjia);
        return R.ok();
    }
}
