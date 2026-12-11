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
- `InventoryReport`: total inventory value and total VAT (each line rounded `HALF_UP`)
- `Product.toSummary()` returns the `ProductSummary` record
- Compare amounts with `compareTo`: `equals` also checks scale, so `37501.50` is not equal to `37501.5`

## Bài 2 — Control statements (console menu)

`Main` starts `MarketApp`, a `do-while` + `switch` menu seeded with fixture M1-menu
(F01 Sữa tươi 20 × 32000, C01 Bát sứ 0 × 45000, E01 Nồi cơm điện 7 × 1500000):

| Option | Action |
|---|---|
| 1 | List products numbered `1.`, `2.`, ... |
| 2 | Add product: code/name read by line, quantity via `readInt`, price via `new BigDecimal(input.strip())` (re-asked on `NumberFormatException`) |
| 3 | Find by code (normalized); invalid format is reported, valid but missing code prints `Không tìm thấy hàng ...` |
| 4 | Stock report: in-stock items only, total quantity, total value, low stock count (0 < qty < 10), chart with one `*` per 5 units |
| 0 | Exit |

Any other number prints `Lựa chọn không hợp lệ`; non-numeric input is re-asked instead of crashing.

- `ProductStore` keeps products in a fixed `Product[100]` array with `count`; it rejects `null`, duplicate codes (after normalization) and a full store without changing data.
- `InventoryReport.totalQuantity` returns `long`; `lowStockCount` and `stockBar` back the report.
