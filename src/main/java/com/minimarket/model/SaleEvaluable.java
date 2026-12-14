package com.minimarket.model;

import java.time.LocalDate;

public interface SaleEvaluable {
    String evaluateSale(LocalDate today);
}
