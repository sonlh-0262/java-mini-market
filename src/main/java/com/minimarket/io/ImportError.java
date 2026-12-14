package com.minimarket.io;

import com.minimarket.exception.MiniMarketException;

public record ImportError(int line, String message, MiniMarketException cause) {
}
