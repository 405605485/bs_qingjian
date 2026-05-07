package com.cl.config;

import com.cl.utils.InputSanitizer;
import java.util.List;
import javax.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class CampusEmailBootstrap {

    private final CampusProperties campusProperties;

    public CampusEmailBootstrap(CampusProperties campusProperties) {
        this.campusProperties = campusProperties;
    }

    @PostConstruct
    public void applySuffixes() {
        List<String> configured = campusProperties.getEmailSuffixes();
        InputSanitizer.configureEmailSuffixes(configured);
    }
}
