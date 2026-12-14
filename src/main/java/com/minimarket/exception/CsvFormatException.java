package com.minimarket.exception;

public class CsvFormatException extends MiniMarketException {
    public CsvFormatException(String message) {
        super(message);
    }

    public CsvFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}
