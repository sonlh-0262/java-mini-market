package com.minimarket.exception;

public class ProductNotFoundException extends MiniMarketException {
    public ProductNotFoundException(String code) {
        super("Không tìm thấy hàng " + code);
    }
}
