package com.evilcat.scrapbook.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * 业务配置，前缀 app.*。不可变，用 record 做构造器绑定。
 */
@ConfigurationProperties(prefix = "app")
public record AppProperties(Upload upload, Admin admin, Seed seed, Guestbook guestbook) {

    public record Upload(
            @DefaultValue("./uploads") String dir,
            @DefaultValue("52428800") long maxSize,
            @DefaultValue("jpg,jpeg,png,webp,gif,svg,mp4,webm,mov") List<String> allowedExtensions) {
    }

    public record Admin(
            @DefaultValue("") String passwordHash,
            @DefaultValue("72") long tokenTtlHours) {
    }

    public record Seed(@DefaultValue("true") boolean enabled) {
    }

    public record Guestbook(@DefaultValue("false") boolean autoApprove) {
    }
}
