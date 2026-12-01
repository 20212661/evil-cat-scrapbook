package com.evilcat.scrapbook.config;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 单管理员登录：密码与配置里的 SHA-256 比对，登录后发一个随机 token（内存保存，重启后需重新登录）。
 * 第一版不做用户表和权限系统，够用且好维护。
 */
@Component
public class AdminAuth {

    private static final Logger log = LoggerFactory.getLogger(AdminAuth.class);

    private final AppProperties props;
    private final Map<String, Instant> tokens = new ConcurrentHashMap<>();

    public AdminAuth(AppProperties props) {
        this.props = props;
    }

    public boolean matchesPassword(String raw) {
        String expected = props.admin().passwordHash();
        if (expected == null || expected.isBlank()) {
            log.warn("未配置 app.admin.password-hash，拒绝登录");
            return false;
        }
        return raw != null && sha256(raw).equalsIgnoreCase(expected.trim());
    }

    /** 登录成功返回 token 与过期时间。 */
    public Map<String, Object> login(String raw) {
        if (!matchesPassword(raw)) {
            return Map.of();
        }
        String token = UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
        Instant expires = Instant.now().plusSeconds(props.admin().tokenTtlHours() * 3600);
        tokens.put(token, expires);
        return Map.of("token", token, "expiresAt", expires.toString());
    }

    public boolean isValid(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        Instant expires = tokens.get(token);
        if (expires == null) {
            return false;
        }
        if (expires.isBefore(Instant.now())) {
            tokens.remove(token);
            return false;
        }
        return true;
    }

    public void revoke(String token) {
        if (token != null) {
            tokens.remove(token);
        }
    }

    static String sha256(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
