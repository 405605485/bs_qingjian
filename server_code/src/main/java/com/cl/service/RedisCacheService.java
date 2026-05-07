package com.cl.service;

import com.cl.utils.MD5Util;
import java.io.IOException;
import java.lang.reflect.Array;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.stereotype.Service;

@Service
public class RedisCacheService {

    public static final String GOODS_PREFIX = "campus:goods:";
    public static final String CATEGORY_PREFIX = "campus:category:";
    public static final String MENU_PREFIX = "campus:menu:";
    public static final String CONFIG_PREFIX = "campus:config:";

    @Value("${app.cache.enabled:true}")
    private boolean enabled;

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    private volatile long redisUnavailableUntil = 0L;

    @SuppressWarnings("unchecked")
    public <T> T getOrLoad(String key, long ttlSeconds, Supplier<T> loader) {
        if (!cacheAvailable()) {
            return loader.get();
        }
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value != null) {
                return (T) value;
            }
        } catch (Exception ignore) {
            markRedisUnavailable();
            return loader.get();
        }

        T value = loader.get();
        if (value != null) {
            try {
                redisTemplate.opsForValue().set(key, value, ttlWithJitter(ttlSeconds), TimeUnit.SECONDS);
            } catch (Exception ignore) {
                markRedisUnavailable();
            }
        }
        return value;
    }

    public String key(String prefix, Object... parts) {
        return prefix + MD5Util.md5(canonical(parts));
    }

    public Map<String, Object> requestParams(HttpServletRequest request) {
        Map<String, Object> result = new TreeMap<String, Object>();
        if (request == null) {
            return result;
        }
        Map<String, String[]> raw = request.getParameterMap();
        for (Map.Entry<String, String[]> entry : raw.entrySet()) {
            String[] value = entry.getValue();
            if (value == null) {
                result.put(entry.getKey(), null);
            } else if (value.length == 1) {
                result.put(entry.getKey(), value[0]);
            } else {
                result.put(entry.getKey(), Arrays.asList(value));
            }
        }
        return result;
    }

    public void evictByPrefix(String prefix) {
        if (!cacheAvailable()) {
            return;
        }
        Set<String> keys = scanKeys(prefix + "*");
        if (!keys.isEmpty()) {
            try {
                redisTemplate.delete(keys);
            } catch (Exception ignore) {
                markRedisUnavailable();
            }
        }
    }

    private boolean cacheAvailable() {
        return enabled && redisTemplate != null && System.currentTimeMillis() >= redisUnavailableUntil;
    }

    private void markRedisUnavailable() {
        redisUnavailableUntil = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(30);
    }

    private long ttlWithJitter(long ttlSeconds) {
        long safeTtl = Math.max(1L, ttlSeconds);
        long jitter = Math.max(1L, safeTtl / 10L);
        return safeTtl + ThreadLocalRandom.current().nextLong(jitter + 1L);
    }

    private Set<String> scanKeys(String pattern) {
        Set<String> keys = new TreeSet<String>();
        RedisConnection connection = null;
        Cursor<byte[]> cursor = null;
        try {
            connection = redisTemplate.getConnectionFactory().getConnection();
            cursor = connection.scan(ScanOptions.scanOptions().match(pattern).count(500).build());
            while (cursor.hasNext()) {
                keys.add(new String(cursor.next(), StandardCharsets.UTF_8));
            }
        } catch (Exception ignore) {
            markRedisUnavailable();
        } finally {
            if (cursor != null) {
                try {
                    cursor.close();
                } catch (IOException ignore) {
                }
            }
            if (connection != null) {
                try {
                    connection.close();
                } catch (Exception ignore) {
                }
            }
        }
        return keys;
    }

    private String canonical(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Map) {
            TreeMap<String, Object> sorted = new TreeMap<String, Object>();
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet()) {
                sorted.put(String.valueOf(entry.getKey()), entry.getValue());
            }
            StringBuilder sb = new StringBuilder("{");
            for (Map.Entry<String, Object> entry : sorted.entrySet()) {
                sb.append(entry.getKey()).append("=").append(canonical(entry.getValue())).append(";");
            }
            return sb.append("}").toString();
        }
        if (value instanceof Iterable) {
            List<String> items = new ArrayList<String>();
            for (Object item : (Iterable<?>) value) {
                items.add(canonical(item));
            }
            return "[" + String.join(",", items) + "]";
        }
        if (value.getClass().isArray()) {
            List<String> items = new ArrayList<String>();
            int length = Array.getLength(value);
            for (int i = 0; i < length; i++) {
                items.add(canonical(Array.get(value, i)));
            }
            return "[" + String.join(",", items) + "]";
        }
        return String.valueOf(value);
    }
}
