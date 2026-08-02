package com.label.bookstore3399.service;

import com.label.bookstore3399.api.AppException;
import org.springframework.util.StringUtils;

public final class ImageUrlPolicy {

    public static final String UNSPLASH_PREFIX = "https://images.unsplash.com/";

    private ImageUrlPolicy() {
    }

    public static String requireUnsplashOrNull(String value, String fieldName) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String normalized = value.trim();
        if (!normalized.startsWith(UNSPLASH_PREFIX)) {
            throw new AppException(400, fieldName + "仅支持 " + UNSPLASH_PREFIX + " 开头的图片链接");
        }
        return normalized;
    }
}
