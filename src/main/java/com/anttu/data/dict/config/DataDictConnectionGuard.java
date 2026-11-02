package com.anttu.data.dict.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * 数据字典动态连接安全校验
 */
@Component
@ConfigurationProperties(prefix = "data-dict.security")
public class DataDictConnectionGuard {
    private static final Pattern HOST_PATTERN = Pattern.compile("^[0-9A-Za-z._:-]+$");

    /**
     * 是否开启连接地址校验
     */
    private boolean enabled = true;

    /**
     * 是否允许回环地址和通配地址
     */
    private boolean allowLoopback = false;

    /**
     * 允许连接的主机通配列表（空表示不过滤）
     * 示例：["10.10.*", "db*.corp.local", "192.168.1.10"]
     */
    private List<String> allowedHostPatterns = new ArrayList<>();

    public void validateHost(String hostInput) {
        if (!enabled) {
            return;
        }

        String host = normalizeHost(hostInput);
        String lower = host.toLowerCase(Locale.ROOT);
        if (!allowLoopback && isLoopbackHost(lower)) {
            throw new IllegalArgumentException("目标地址不允许使用回环/通配地址");
        }

        if (!allowedHostPatterns.isEmpty() && !matchesAllowList(host)) {
            throw new IllegalArgumentException("目标地址不在允许列表中");
        }
    }

    private String normalizeHost(String source) {
        if (!StringUtils.hasText(source)) {
            throw new IllegalArgumentException("url 不能为空");
        }
        String host = source.trim();

        if (host.startsWith("[") && host.endsWith("]")) {
            host = host.substring(1, host.length() - 1);
        }

        if (host.contains("://") || host.contains("/") || host.contains("?") || host.contains("#")) {
            throw new IllegalArgumentException("url 仅支持主机名/IP，不支持完整 URL");
        }
        if (!HOST_PATTERN.matcher(host).matches()) {
            throw new IllegalArgumentException("url 含非法字符");
        }
        return host;
    }

    private boolean isLoopbackHost(String lowerHost) {
        return "localhost".equals(lowerHost)
                || "127.0.0.1".equals(lowerHost)
                || "::1".equals(lowerHost)
                || "0.0.0.0".equals(lowerHost)
                || "::".equals(lowerHost);
    }

    private boolean matchesAllowList(String host) {
        for (String pattern : allowedHostPatterns) {
            if (!StringUtils.hasText(pattern)) {
                continue;
            }
            String regex = toRegex(pattern.trim());
            if (host.matches(regex)) {
                return true;
            }
        }
        return false;
    }

    private String toRegex(String wildcard) {
        StringBuilder builder = new StringBuilder("^");
        for (char c : wildcard.toCharArray()) {
            if (c == '*') {
                builder.append(".*");
            } else if ("\\.[]{}()+-^$|?".indexOf(c) >= 0) {
                builder.append("\\").append(c);
            } else {
                builder.append(c);
            }
        }
        builder.append("$");
        return builder.toString();
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isAllowLoopback() {
        return allowLoopback;
    }

    public void setAllowLoopback(boolean allowLoopback) {
        this.allowLoopback = allowLoopback;
    }

    public List<String> getAllowedHostPatterns() {
        return allowedHostPatterns;
    }

    public void setAllowedHostPatterns(List<String> allowedHostPatterns) {
        this.allowedHostPatterns = allowedHostPatterns == null ? new ArrayList<>() : allowedHostPatterns;
    }
}
