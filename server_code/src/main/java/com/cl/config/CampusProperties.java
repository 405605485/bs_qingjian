package com.cl.config;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.campus")
public class CampusProperties {

    /**
     * 允许的校园邮箱后缀（小写比较），例如 @zut.edu.cn
     */
    private List<String> emailSuffixes = new ArrayList<String>();

    public List<String> getEmailSuffixes() {
        return emailSuffixes;
    }

    public void setEmailSuffixes(List<String> emailSuffixes) {
        this.emailSuffixes = emailSuffixes;
    }
}
