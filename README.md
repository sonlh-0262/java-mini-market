# java-mini-market

Console app for mini market inventory (Java Core mini project).

## Requirements

- JDK 21 (Temurin)
- Maven 3.9

## Build and run

```bash
mvn clean verify          # build and run tests
mvn -q compile exec:java  # run com.minimarket.Main
mvn -q compile exec:java -Dexec.args=store-demo  # Bài 3: add F01, C01, f01 to a new store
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
(F01 Sữa tươi Vinamilk 20 × 32000, C01 Bát sứ Minh Long 0 × 45000, E01 Nồi cơm điện 7 × 1500000):

| Option | Action |
|---|---|
| 1 | List products numbered `1.`, `2.`, ... |
| 2 | Add product: code/name read by line, quantity via `readInt`, price via `new BigDecimal(input.strip())` (re-asked on `NumberFormatException`) |
| 3 | Find by code (normalized); invalid format is reported, valid but missing code prints `Không tìm thấy hàng ...` |
| 4 | Stock report: in-stock items only, total quantity, total value, low stock count (0 < qty < 10), chart with one `*` per 5 units |
| 5 | VAT report: line value and VAT per product (`setScale(0, HALF_UP)`), total VAT = sum of rounded lines |
| 6 | Sales rating per product, using `LocalDate.now()` read only in `MarketApp` |
| 7 | Find by name (Bài 3) |
| 0 | Exit |

Any other number prints `Lựa chọn không hợp lệ`; non-numeric input is re-asked instead of crashing.

- `ProductStore` keeps products in a fixed `Product[100]` array with `count`; it rejects `null` with an exception, and duplicate codes (after normalization) or a full store by returning `false`, without changing data.
- `InventoryReport.totalQuantity` returns `long`; `lowStockCount` and `stockBar` back the report.

## Bài 4–5 — Switch expression, VAT and sales rating

- `ProductType { FOOD, CROCKERY, ELECTRONICS }`; `Product.getType()` must match the code prefix (F, C, E).
- `Product.food(..., expiryDate)`, `Product.crockery(..., importDate)`, `Product.electronics(...)`; the date a type does not use stays `null`.
- `ProductRules.vatRate(ProductType)` is a switch expression without `default`: FOOD 0.05, CROCKERY and ELECTRONICS 0.10. Adding a constant such as `COSMETIC` fails the build with `the switch expression does not cover all possible input values`.
- `ProductRules.evaluateSales(Product, LocalDate today)` uses guard clauses: ELECTRONICS qty < 3 → `bán được`; FOOD qty > 0 and expired → `khó bán`; CROCKERY qty > 50 and stored > 10 days → `bán chậm`; otherwise `bình thường`.
- `ProductRulesTest` runs the five cases from section 3.2 with today = 2026-10-12, plus boundaries (expiry today, exactly 10 days, qty 50 and 3).
- Adding food asks for manufacture and expiry dates, crockery for the import date.

## Bài 3 — String, Array & Date

- `ProductStore`: `items` + `count`; `indexOf(code)` normalizes with `ProductCodes.normalize` and compares canonical codes; `add` returns `false` on duplicate or full store; `toArray()` returns `Arrays.copyOf(items, count)` (a shallow copy: same `Product` objects).
- `store-demo` adds F01, C01, then f01 to a new store: prints `Đã thêm F01`, `Đã thêm C01`, `Mã đã tồn tại: f01` and exactly 2 rows.
- `ProductCodes.normalizeName` strips and collapses whitespace (`"  Sữa   tươi  Vinamilk "` → `"Sữa tươi Vinamilk"`); the `Product` constructor uses it, and `normalize` for the final `code`.
- `findByName(keyword)` matches `contains` on `toLowerCase(Locale.ROOT)` of both sides (AS-05) and returns an empty array when nothing matches; menu option 7 prints the result as a `StringBuilder` table formatted with `Locale.ROOT`.
- `Product` holds three dates for now: `manufactureDate`, `expiryDate` (food) and `importDate` (crockery). Expiry before manufacture is rejected; an already expired product is still valid.
- Console dates use one formatter `dd/MM/uuuu` with `ResolverStyle.STRICT`: `31/02/2026` prints `Ngày không hợp lệ: 31/02/2026` and is asked again (the default `SMART` style would silently give 28/02/2026).
- Lists show dates as `dd/MM/uuuu` and tag `[HẾT HẠN]` when `isExpired(today)` (expiry strictly before today). `LocalDate.now()` is read only in `MarketApp.today()`.
