package com.cl.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.ShangjiaEntity;
import com.cl.entity.UsersEntity;
import com.cl.entity.YonghuEntity;
import com.cl.security.JwtTokenProvider;
import com.cl.security.JwtUserDetails;
import com.cl.security.PasswordSupport;
import com.cl.service.AuthService;
import com.cl.service.ShangjiaService;
import com.cl.service.UsersService;
import com.cl.service.YonghuService;
import com.cl.utils.R;
import java.util.Date;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service("authService")
public class AuthServiceImpl implements AuthService {

    private final UsersService usersService;
    private final YonghuService yonghuService;
    private final ShangjiaService shangjiaService;
    private final PasswordSupport passwordSupport;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthServiceImpl(
        UsersService usersService,
        YonghuService yonghuService,
        ShangjiaService shangjiaService,
        PasswordSupport passwordSupport,
        JwtTokenProvider jwtTokenProvider
    ) {
        this.usersService = usersService;
        this.yonghuService = yonghuService;
        this.shangjiaService = shangjiaService;
        this.passwordSupport = passwordSupport;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public R loginUsers(String username, String password) {
        UsersEntity user = usersService.selectOne(new EntityWrapper<UsersEntity>().eq("username", username));
        if (user == null || !passwordSupport.matches(password, user.getPassword())) {
            return R.error(401, "???????????");
        }
        upgradeUsersPasswordIfNeeded(user, password);
        String role = StringUtils.defaultIfBlank(user.getRole(), "?????");
        return buildAuthResponse(user.getId(), user.getUsername(), role, "users");
    }

    @Override
    public R loginYonghu(String username, String password) {
        YonghuEntity user = yonghuService.selectOne(new EntityWrapper<YonghuEntity>().eq("zhanghao", username));
        if (user == null || !passwordSupport.matches(password, user.getMima())) {
            return R.error(401, "???????????");
        }

        String status = StringUtils.trimToEmpty(user.getStatus());
        if ("????".equals(status) || "DISABLED".equalsIgnoreCase(status) || "FORBIDDEN".equalsIgnoreCase(status)) {
            return R.error(403, "??????????");
        }

        upgradeYonghuPasswordIfNeeded(user, password);
        user.setLastLoginTime(new Date());
        yonghuService.updateById(user);

        return buildAuthResponse(user.getId(), user.getZhanghao(), "???", "yonghu");
    }

    @Override
    public R loginShangjia(String username, String password) {
        ShangjiaEntity shangjia = shangjiaService.selectOne(new EntityWrapper<ShangjiaEntity>().eq("zhanghao", username));
        if (shangjia == null || !passwordSupport.matches(password, shangjia.getMima())) {
            return R.error(401, "???????????");
        }

        String status = StringUtils.trimToEmpty(shangjia.getStatus());
        if ("????".equals(status) || "DISABLED".equalsIgnoreCase(status) || "FORBIDDEN".equalsIgnoreCase(status)) {
            return R.error(403, "??????????");
        }

        String shenheStatus = StringUtils.trimToEmpty(shangjia.getShenheStatus());
        if ("?????".equals(shenheStatus)) {
            return R.error("???????????��?????????");
        }
        if ("?????".equals(shenheStatus)) {
            return R.error("??????��?????" + StringUtils.defaultIfBlank(shangjia.getShenheRemark(), "??????????"));
        }

        upgradeShanjiaPasswordIfNeeded(shangjia, password);
        shangjia.setLastLoginTime(new Date());
        shangjiaService.updateById(shangjia);

        return buildAuthResponse(shangjia.getId(), shangjia.getZhanghao(), "???", "shangjia");
    }

    @Override
    public R refresh(String refreshToken) {
        JwtUserDetails currentUser = jwtTokenProvider.getUserFromRefreshToken(refreshToken);
        if (currentUser == null) {
            return R.error(401, "???????????????????????????");
        }
        return buildAuthResponse(
            currentUser.getUserId(),
            currentUser.getUsername(),
            currentUser.getRole(),
            currentUser.getTableName()
        );
    }

    @Override
    public R changePassword(JwtUserDetails currentUser, String currentPassword, String newPassword) {
        if (currentUser == null) {
            return R.error(401, "??????");
        }
        if (StringUtils.isBlank(currentPassword) || StringUtils.isBlank(newPassword)) {
            return R.error("?????????");
        }
        if (StringUtils.length(newPassword) < 6) {
            return R.error("???????????? 6 ??");
        }
        if (StringUtils.equals(currentPassword, newPassword)) {
            return R.error("??????????????????");
        }

        if (StringUtils.equals("users", currentUser.getTableName())) {
            UsersEntity user = usersService.selectById(currentUser.getUserId());
            if (user == null || !passwordSupport.matches(currentPassword, user.getPassword())) {
                return R.error("????????");
            }
            user.setPassword(passwordSupport.encode(newPassword));
            usersService.updateById(user);
            return R.ok("?????????");
        }

        if (StringUtils.equals("yonghu", currentUser.getTableName())) {
            YonghuEntity user = yonghuService.selectById(currentUser.getUserId());
            if (user == null || !passwordSupport.matches(currentPassword, user.getMima())) {
                return R.error("????????");
            }
            user.setMima(passwordSupport.encode(newPassword));
            yonghuService.updateById(user);
            return R.ok("?????????");
        }

        return R.error(403, "?????????????");
    }

    private R buildAuthResponse(Long userId, String username, String role, String tableName) {
        JwtUserDetails userDetails = new JwtUserDetails(userId, username, role, tableName);
        return R.ok()
            .put("token", jwtTokenProvider.generateAccessToken(userDetails))
            .put("refreshToken", jwtTokenProvider.generateRefreshToken(userDetails))
            .put("role", role)
            .put("tableName", tableName)
            .put("username", username);
    }

    private void upgradeUsersPasswordIfNeeded(UsersEntity user, String rawPassword) {
        if (!passwordSupport.isEncoded(user.getPassword())) {
            user.setPassword(passwordSupport.encode(rawPassword));
            usersService.updateById(user);
        }
    }

    private void upgradeYonghuPasswordIfNeeded(YonghuEntity user, String rawPassword) {
        if (!passwordSupport.isEncoded(user.getMima())) {
            user.setMima(passwordSupport.encode(rawPassword));
            yonghuService.updateById(user);
        }
    }

    private void upgradeShanjiaPasswordIfNeeded(ShangjiaEntity shangjia, String rawPassword) {
        if (!passwordSupport.isEncoded(shangjia.getMima())) {
            shangjia.setMima(passwordSupport.encode(rawPassword));
            shangjiaService.updateById(shangjia);
        }
    }
}

