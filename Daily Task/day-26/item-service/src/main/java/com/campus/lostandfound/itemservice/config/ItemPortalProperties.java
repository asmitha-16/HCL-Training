package com.campus.lostandfound.itemservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Type-safe externalized configuration properties for Campus Lost & Found item-service.
 * Values switch dynamically across dev, test, and prod Spring profiles.
 */
@ConfigurationProperties(prefix = "campus.item")
public record ItemPortalProperties(
        String environmentLabel,
        int expiryDays,
        String defaultLockerPrefix,
        boolean privacyMaskEnabled,
        int maxCatalogPageSize
) {}
