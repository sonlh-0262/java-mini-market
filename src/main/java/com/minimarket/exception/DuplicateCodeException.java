package com.minimarket.exception;

public class DuplicateCodeException extends MiniMarketException {
    private final String code;

    public DuplicateCodeException(String code) {
        super("Mã hàng đã tồn tại: " + code);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
