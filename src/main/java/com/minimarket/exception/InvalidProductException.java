package com.minimarket.exception;

public class InvalidProductException extends MiniMarketException {
    public InvalidProductException(String message) {
        super(message);
    }

    public InvalidProductException(String message, Throwable cause) {
        super(message, cause);
    }
}
