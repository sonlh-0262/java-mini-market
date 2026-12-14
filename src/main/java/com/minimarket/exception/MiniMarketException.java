package com.minimarket.exception;

public class MiniMarketException extends Exception {
    public MiniMarketException(String message) {
        super(message);
    }

    public MiniMarketException(String message, Throwable cause) {
        super(message, cause);
    }
}
