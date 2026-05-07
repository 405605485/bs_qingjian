package com.cl.controller;

import com.cl.annotation.IgnoreAuth;
import com.cl.security.JwtTokenProvider;
import com.cl.security.JwtUserDetails;
import com.cl.service.AuthService;
import com.cl.utils.R;
import java.util.Map;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthController(AuthService authService, JwtTokenProvider jwtTokenProvider) {
        this.authService = authService;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @IgnoreAuth
    @PostMapping("/refresh")
    public R refresh(@RequestHeader(value = "Refresh-Token", required = false) String refreshToken) {
        return authService.refresh(refreshToken);
    }

    @PostMapping("/password")
    public R changePassword(@RequestBody Map<String, String> payload) {
        JwtUserDetails currentUser = jwtTokenProvider.getCurrentUser();
        String currentPassword = payload == null ? null : payload.get("currentPassword");
        String newPassword = payload == null ? null : payload.get("newPassword");
        return authService.changePassword(currentUser, currentPassword, newPassword);
    }

    @PostMapping("/logout")
    public R logout() {
        SecurityContextHolder.clearContext();
        return R.ok();
    }
}
