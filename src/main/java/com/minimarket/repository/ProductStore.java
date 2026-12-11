package com.minimarket.repository;

import com.minimarket.model.Product;
import com.minimarket.model.ProductCodes;
import java.util.Arrays;

public class ProductStore {
    public static final int CAPACITY = 100;

    private final Product[] products = new Product[CAPACITY];
    private int count;

    public void add(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Hàng thêm vào không được null");
        }
        if (isFull()) {
            throw new IllegalStateException("Kho đã đầy " + CAPACITY + " mặt hàng");
        }
        if (findByCode(product.getCode()) != null) {
            throw new IllegalArgumentException("Mã " + product.getCode() + " đã tồn tại");
        }
        products[count] = product;
        count++;
    }

    public Product findByCode(String rawCode) {
        String code = ProductCodes.normalize(rawCode);
        for (int i = 0; i < count; i++) {
            if (products[i].getCode().equals(code)) {
                return products[i];
            }
        }
        return null;
    }

    public boolean isFull() {
        return count == CAPACITY;
    }

    public int size() {
        return count;
    }

    public Product[] getAll() {
        return Arrays.copyOf(products, count);
    }
}
