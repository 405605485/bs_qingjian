package com.cl.service;

import com.cl.security.JwtUserDetails;
import com.cl.utils.R;

public interface AuthService {
    R loginUsers(String username, String password);

    R loginYonghu(String username, String password);

    R loginShangjia(String username, String password);

    R refresh(String refreshToken);

    R changePassword(JwtUserDetails currentUser, String currentPassword, String newPassword);
}
