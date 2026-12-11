# java-mini-market

Console app for mini market inventory (Java Core mini project).

## Requirements

- JDK 21 (Temurin)
- Maven 3.9

## Build and run

```bash
mvn clean verify          # build and run tests
mvn -q compile exec:java  # run com.minimarket.Main
java demos/ShadowingDemo.java
```

## Milestone M1

- `Product`: canonical code (`^[FCE][0-9]{2}$`), name, quantity >= 0, unit price > 0 (`BigDecimal`)
- `restock(amount)` and `restock(amount, newUnitPrice)` reject invalid input without changing data
- `Main` demos: product list, rejected input, integer vs double division, pass-by-value
- `InventoryReport`: total inventory value and total VAT (each line rounded `HALF_UP`)
- `Product.toSummary()` returns the `ProductSummary` record
- Compare amounts with `compareTo`: `equals` also checks scale, so `37501.50` is not equal to `37501.5`
