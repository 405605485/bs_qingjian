package com.cl.security;

import com.cl.entity.EIException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 纯 JWT 场景下的当前登录用户（来自 {@link org.springframework.security.core.context.SecurityContext}），
 * 不读写 HttpSession。
 */
@Service
public class CurrentUserService {

    private final JwtTokenProvider jwtTokenProvider;

    public CurrentUserService(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public JwtUserDetails getJwtUserOrNull() {
        return jwtTokenProvider.getCurrentUser();
    }

    public JwtUserDetails requireJwtUser() {
        JwtUserDetails user = getJwtUserOrNull();
        if (user == null) {
            throw new EIException("请先登录", 401);
        }
        return user;
    }

    public Long getUserIdOrNull() {
        JwtUserDetails user = getJwtUserOrNull();
        return user == null ? null : user.getUserId();
    }

    public Long requireUserId() {
        return requireJwtUser().getUserId();
    }

    public String getUsernameOrEmpty() {
        JwtUserDetails user = getJwtUserOrNull();
        return user == null ? "" : StringUtils.defaultString(user.getUsername(), "");
    }

    public String getRoleOrEmpty() {
        JwtUserDetails user = getJwtUserOrNull();
        return user == null ? "" : StringUtils.defaultString(user.getRole(), "");
    }

    public String getTableNameOrEmpty() {
        JwtUserDetails user = getJwtUserOrNull();
        return user == null ? "" : StringUtils.defaultString(user.getTableName(), "");
    }

    /** 后台管理员（users 表） */
    public boolean isAdmin() {
        JwtUserDetails user = getJwtUserOrNull();
        return user != null && "users".equals(user.getTableName());
    }

    /** 前台用户（yonghu 表） */
    public boolean isYonghu() {
        JwtUserDetails user = getJwtUserOrNull();
        return user != null && "yonghu".equals(user.getTableName());
    }
}
