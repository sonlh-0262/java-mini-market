package com.minimarket.model;

import java.util.Locale;
import java.util.regex.Pattern;

public final class ProductCodes {
    private static final Pattern CODE_PATTERN = Pattern.compile("^[FCE][0-9]{2}$");

    private ProductCodes() {
    }

    public static String normalize(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Product code is required");
        }
        String code = raw.strip().toUpperCase(Locale.ROOT);
        if (!CODE_PATTERN.matcher(code).matches()) {
            throw new IllegalArgumentException("Invalid product code: " + raw);
        }
        return code;
    }
}
