package com.cl.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

public final class InputSanitizer {

    private static volatile List<String> campusEmailSuffixes = defaultCampusSuffixes();

    private InputSanitizer() {
    }

    private static List<String> defaultCampusSuffixes() {
        List<String> list = new ArrayList<String>();
        list.add("@zut.edu.cn");
        list.add("@stu.zut.edu.cn");
        return list;
    }

    /**
     * 由 Spring 启动时注入 application.yml 中的后缀列表；传 null 或空则保留默认。
     */
    public static void configureEmailSuffixes(List<String> suffixes) {
        if (suffixes == null || suffixes.isEmpty()) {
            return;
        }
        List<String> normalized = new ArrayList<String>();
        for (String s : suffixes) {
            if (StringUtils.isNotBlank(s)) {
                normalized.add(s.trim().toLowerCase());
            }
        }
        if (!normalized.isEmpty()) {
            campusEmailSuffixes = Collections.unmodifiableList(normalized);
        }
    }

    public static String sanitizeText(String input) {
        if (input == null) {
            return null;
        }
        String value = input;
        value = value.replaceAll("(?i)<script[\\s\\S]*?>[\\s\\S]*?</script>", "");
        value = value.replaceAll("(?i)javascript:", "");
        value = value.replaceAll("(?i)on\\w+\\s*=", "");
        value = value.replace("<", "").replace(">", "");
        value = value.trim();
        return value;
    }

    public static String sanitizeNullableText(String input) {
        String value = sanitizeText(input);
        return StringUtils.isBlank(value) ? null : value;
    }

    public static String sanitizeRichText(String input) {
        if (input == null) {
            return null;
        }
        String value = input;
        value = value.replaceAll("(?i)<script[\\s\\S]*?>[\\s\\S]*?</script>", "");
        value = value.replaceAll("(?i)<iframe[\\s\\S]*?>[\\s\\S]*?</iframe>", "");
        value = value.replaceAll("(?i)javascript:", "");
        value = value.replaceAll("(?i)on\\w+\\s*=", "");
        return value.trim();
    }

    public static boolean isCampusEmail(String email) {
        if (StringUtils.isBlank(email)) {
            return false;
        }
        String value = email.trim().toLowerCase();
        for (String suffix : campusEmailSuffixes) {
            if (value.endsWith(suffix)) {
                return true;
            }
        }
        return false;
    }
}

