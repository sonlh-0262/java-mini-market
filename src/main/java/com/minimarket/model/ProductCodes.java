package com.minimarket.model;

import java.util.Locale;
import java.util.regex.Pattern;

public final class ProductCodes {
    private static final Pattern CODE_PATTERN = Pattern.compile("^[FCE][0-9]{2}$");

    private ProductCodes() {
    }

    public static String normalize(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Mã hàng không được để trống");
        }
        String code = raw.strip().toUpperCase(Locale.ROOT);
        if (!CODE_PATTERN.matcher(code).matches()) {
            throw new IllegalArgumentException("Mã hàng không hợp lệ: '" + raw + "' (đúng dạng F01, C01, E01)");
        }
        return code;
    }

    public static String normalizeName(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Tên hàng không được để trống");
        }
        return String.join(" ", raw.strip().split("\\s+"));
    }

    public static ProductType typeOf(String code) {
        String canonical = normalize(code);
        return switch (canonical.charAt(0)) {
            case 'F' -> ProductType.FOOD;
            case 'C' -> ProductType.CROCKERY;
            case 'E' -> ProductType.ELECTRONICS;
            default -> throw new IllegalArgumentException("Mã hàng không hợp lệ: '" + code + "'");
        };
    }
}
