package com.minimarket.io;

import com.minimarket.model.Product;
import java.util.List;

public record ImportResult(List<Product> accepted, List<ImportError> errors) {
    public ImportResult {
        accepted = List.copyOf(accepted);
        errors = List.copyOf(errors);
    }
}
