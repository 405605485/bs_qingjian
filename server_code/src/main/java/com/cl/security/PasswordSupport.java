package com.cl.security;

import org.apache.commons.lang3.StringUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class PasswordSupport {

    private final PasswordEncoder passwordEncoder;

    public PasswordSupport(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public String encode(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    public boolean matches(String rawPassword, String storedPassword) {
        if (StringUtils.isBlank(rawPassword) || StringUtils.isBlank(storedPassword)) {
            return false;
        }
        if (isEncoded(storedPassword)) {
            return passwordEncoder.matches(rawPassword, storedPassword);
        }
        return StringUtils.equals(rawPassword, storedPassword);
    }

    public String encodeIfNeeded(String password) {
        if (StringUtils.isBlank(password) || isEncoded(password)) {
            return password;
        }
        return encode(password);
    }

    public boolean isEncoded(String password) {
        return StringUtils.startsWith(password, "$2a$")
            || StringUtils.startsWith(password, "$2b$")
            || StringUtils.startsWith(password, "$2y$");
    }
}
