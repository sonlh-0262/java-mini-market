package com.minimarket.model;

import java.math.BigDecimal;

public record ProductSummary(String code, String name, BigDecimal value) {
}
