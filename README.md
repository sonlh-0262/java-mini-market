# java-mini-market

Console app for mini market inventory (Java Core mini project).

## Requirements

- JDK 21 (Temurin)
- Maven 3.9

## Build and run

```bash
mvn clean verify          # build and run tests
mvn -q compile exec:java  # run com.minimarket.Main
mvn -q compile exec:java -Dexec.args=store-demo   # Bài 3.1: add F01, C01, f01 to a new store
mvn -q compile exec:java -Dexec.args=sort-demo    # Bài 3.4: add 10 products, remove C03, sort by code
mvn -q compile exec:java -Dexec.args=report-demo  # Bài 3.5: stock report with Clock.fixed on 12/10/2026
mvn -q compile exec:java -Dexec.args=collections-demo  # Bài 6.1: M2-collections, remove F02, add E01 again, find E99
mvn -q compile exec:java -Dexec.args=filter-demo       # Bài 6.2: generic filter with Predicate on 12/10/2026
mvn -q compile exec:java -Dexec.args=lambda-demo       # Bài 6.3: sort with method references, forEach, count by type
mvn -q compile exec:java -Dexec.args=generic-demo      # Bài 6.4: Repository<T>, addAll(List<Food>)
mvn -q compile exec:java -Dexec.args=stats-demo        # Bài 6.5: Stream statistics on 12/10/2026
java demos/ShadowingDemo.java
mvn -q compile exec:java -Dexec.args=csv-debug  # Bài 8.5: stack trace of the first bad line in data/products.csv
java demos/SuppressedDemo.java                   # Bài 8.5: two AutoCloseable resources throwing on close
```

## Milestone M1

- `Product`: canonical code (`^[FCE][0-9]{2}$`), name, quantity >= 0, unit price > 0 (`BigDecimal`)
- `restock(amount)` and `restock(amount, newUnitPrice)` reject invalid input without changing data
- `InventoryReport`: total inventory value and total VAT (each line rounded `HALF_UP`)
- `Product.toSummary()` returns the `ProductSummary` record
- Compare amounts with `compareTo`: `equals` also checks scale, so `37501.50` is not equal to `37501.5`

## Bài 2 — Control statements (console menu)

`Main` starts `MarketApp`, a `do-while` + `switch` menu seeded with fixture M2-collections
(F01 10 × 30000, F02 5 × 15000, C01 60 × 120000, E01 2 × 1500000, E02 8 × 450000):

| Option | Action |
|---|---|
| 1 | List products numbered `1.`, `2.`, ... |
| 2 | Add product: code/name read by line, quantity via `readInt`, price via `new BigDecimal(input.strip())` (re-asked on `NumberFormatException`) |
| 3 | Find by code (normalized); invalid format is reported, valid but missing code prints `Không tìm thấy hàng ...` |
| 4 | Stock report: in-stock items only, total quantity, total value, low stock count (0 < qty < 10), chart with one `*` per 5 units |
| 5 | VAT report: line value and VAT per product (`setScale(0, HALF_UP)`), total VAT = sum of rounded lines |
| 6 | Sales rating per product, using `LocalDate.now()` read only in `MarketApp` |
| 7 | Find by name (Bài 3) |
| 8 | Expiry and storage report (Bài 3) |
| 9 | Filter products: low stock, expired, low stock electronics (Bài 6) |
| 10 | Statistics with Stream: value by type, count by sales rating, top 3 value, total VAT (Bài 6) |
| 0 | Exit |

Any other number prints `Lựa chọn không hợp lệ`; non-numeric input is re-asked instead of crashing.

- `ProductStore` keeps products in an array with `count`; it rejects `null` with an exception and duplicate codes (after normalization) by returning `false`, without changing data.
- `InventoryReport.totalQuantity` returns `long`; `lowStockCount` and `stockBar` back the report.

## Bài 4–5 — Switch expression, VAT and sales rating

- `ProductType { FOOD, CROCKERY, ELECTRONICS }`; `Product.getType()` must match the code prefix (F, C, E).
- `Product.food(..., expiryDate)`, `Product.crockery(..., importDate)`, `Product.electronics(...)`; the date a type does not use stays `null`.
- `ProductRules.vatRate(ProductType)` is a switch expression without `default`: FOOD 0.05, CROCKERY and ELECTRONICS 0.10. Adding a constant such as `COSMETIC` fails the build with `the switch expression does not cover all possible input values`.
- `ProductRules.evaluateSales(Product, LocalDate today)` uses guard clauses: ELECTRONICS qty < 3 → `bán được`; FOOD qty > 0 and expired → `khó bán`; CROCKERY qty > 50 and stored > 10 days → `bán chậm`; otherwise `bình thường`.
- `ProductRulesTest` runs the five cases from section 3.2 with today = 2026-10-12, plus boundaries (expiry today, exactly 10 days, qty 50 and 3).
- Adding food asks for manufacture and expiry dates, crockery for the import date.

## Bài 3 — String, Array & Date

- `ProductStore`: `items` + `count`; `indexOf(code)` normalizes with `ProductCodes.normalize` and compares canonical codes; `add` returns `false` on duplicate; `toArray()` returns `Arrays.copyOf(items, count)` (a shallow copy: same `Product` objects).
- `store-demo` adds F01, C01, then f01 to a new store: prints `Đã thêm F01`, `Đã thêm C01`, `Mã đã tồn tại: f01` and exactly 2 rows.
- `ProductCodes.normalizeName` strips and collapses whitespace (`"  Sữa   tươi  Vinamilk "` → `"Sữa tươi Vinamilk"`); the `Product` constructor uses it, and `normalize` for the final `code`.
- `findByName(keyword)` matches `contains` on `toLowerCase(Locale.ROOT)` of both sides (AS-05) and returns an empty array when nothing matches; menu option 7 prints the result as a `StringBuilder` table formatted with `Locale.ROOT`.
- `Product` holds three dates for now: `manufactureDate`, `expiryDate` (food) and `importDate` (crockery). Expiry before manufacture is rejected; an already expired product is still valid.
- Console dates use one formatter `dd/MM/uuuu` with `ResolverStyle.STRICT`: `31/02/2026` prints `Ngày không hợp lệ: 31/02/2026` and is asked again (the default `SMART` style would silently give 28/02/2026).
- Lists show dates as `dd/MM/uuuu` and tag `[HẾT HẠN]` when `isExpired(today)` (expiry strictly before today). `LocalDate.now()` is read only in `MarketApp.today()`.

### Extension — growing array store (Bài 4)

- Initial capacity 4; when full, `add` doubles it with `Arrays.copyOf` (10 products → capacity 16).
- `remove(code)` shifts the tail left with `System.arraycopy`, decrements `count` and sets the old last slot to `null`; a missing code returns `false`, an invalid code throws, and the store is unchanged in both cases.
- `sortByCode()` sorts only `[0, count)` with `Arrays.sort(items, 0, count, Comparator.comparing(Product::getCode))`.
- `sort-demo` adds 10 products, removes C03 from the middle (9 left, order kept, no `null`) and prints them sorted C…, E…, F….

### Extension — testable expiry and storage report (Bài 5)

- `StockReport` takes a `Clock` in its constructor; "now" is `ZonedDateTime.ofInstant(clock.instant(), Asia/Ho_Chi_Minh)`, so the date does not depend on the clock's or the machine's zone.
- `daysLeft` and `daysInStock` use `ChronoUnit.DAYS.between` (total days, not `Period.getDays()`).
- The title ends with the time formatted `dd/MM/yyyy HH:mm XXX`.
- `report-demo` uses `Clock.fixed(2026-10-12T00:00:00Z)`: title `12/10/2026 07:00 +07:00`, `C01 … lưu kho 41 ngày`, `F01 … quá hạn 7 ngày` — the same output on any day.
- The menu uses the system clock through the same `StockReport`, which is now the only source of "today" in `MarketApp`.

## Bài 6 — Collections, Generics & Lambda

### Bài 1 — Store from array to Map and List

- `ProductStore` and `InMemoryProductRepository` keep products in a `LinkedHashMap<String, Product>` keyed by canonical code: lookup by code, no duplicate keys, insertion order kept when listing.
- `getAll()` / `findAll()` / `findByName()` return a new `List<Product>` (a copy of the container; the `Product` objects are shared).
- `Taxable.totalVat(Collection<? extends Taxable>)`, `InventoryReport`, `StockReport` and the menu take `List<Product>`; `src/main` no longer uses `Product[]`.
- `sort-demo` sorts a copy from `getAll()` with `Comparator.comparing(Product::getCode)`; the store keeps insertion order.
- `collections-demo` loads M2-collections, removes F02, adds E01 again (`Mã đã tồn tại: E01`), prints F01, C01, E01, E02 and `Không tìm thấy E99`.

### Bài 2 — Generic filter with Predicate

- `CollectionUtils.filter(List<T>, Predicate<T>)` returns a new list of the items that match, in the original order.
- `ProductFilters.LOW_STOCK` (0 < qty < 10, same rule as `lowStockCount`), `ProductFilters.ELECTRONICS`, and `ProductFilters.expired(today)` (today is passed in, not read inside).
- Menu option 9 `Lọc hàng`: 1 low stock, 2 expired, 3 low stock electronics (`ELECTRONICS.and(LOW_STOCK)`).
- `filter-demo` on M2-collections with today 2026-10-12: low stock `[F02, E01, E02]`, expired `[F02]`, low stock electronics `[E01, E02]`, even numbers `[2, 4]`.

### Bài 3 — Sort, iterate and count with lambda

- `ProductComparators.BY_CODE`, `BY_PRICE_DESC` and `BY_QUANTITY` use `Comparator.comparing` / `comparingInt` with method references; there is no separate comparator class.
- `lambda-demo` sorts M2-collections three ways: `[C01, E01, E02, F01, F02]`, `[E01, E02, C01, F01, F02]`, `[E01, F02, E02, F01, C01]`, and prints the list with `forEach`.
- `InventoryReport.countByType` counts products per class name into a `TreeMap` with `getOrDefault`; the demo prints it through `entrySet()`: `Crockery: 1`, `Electronics: 2`, `Food: 2`.

### Bài 4 — Generic `Repository<T>` (B1)

- `Identifiable { String getCode(); }`; `Product implements Identifiable`.
- `Repository<T extends Identifiable>`: `add`, `findByCode`, `update`, `deleteByCode`, `findAll`, plus default `addAll(Collection<? extends T>)` (producer → `extends`) and `findBy(Predicate<? super T>)` (consumer → `super`).
- `InMemoryRepository<T>` stores items in a `LinkedHashMap` keyed by code; it rejects `null` and objects whose code is not canonical (strip + upper case); `findAll()` returns `List.copyOf`.
- `ConsoleMenu` takes `Repository<Product>`; `ProductRepository` and `InMemoryProductRepository` were removed. Name search (option 7) uses `findBy`.
- `generic-demo`: `addAll` of 2 foods into `Repository<Product>` returns 2; a `Repository<Food>` accepts the `Predicate<Product>` `LOW_STOCK`.
- `repoFood.add(electronics)` does not compile: `incompatible types: Electronics cannot be converted to Food` (checked with `javac` on a scratch file, not kept in the source).
- `ConsoleMenuTest.menuWorksOnGenericRepository` drives the menu (list, bad input, name search, filter, invalid option, add F03, duplicate e01) on `InMemoryRepository<Product>` and checks the stored data.

Design review — (A) `Repository<Product>` on `LinkedHashMap` vs (B) `Repository<T extends Identifiable>` + `InMemoryRepository<T>`:

| Criterion | (A) Product-only | (B) Generic |
|---|---|---|
| New entity type (e.g. supplier) | Copy the whole class | Implement `Identifiable`, reuse |
| Generics complexity | None | Bounded type, wildcards (PECS); type erasure means no `new T()` or `instanceof T` |
| Product-specific queries | Direct methods (`findByName`) | Through `findBy(Predicate)` in the caller |
| Risk of over-abstraction | Low | Medium: only one entity type today |
| Testing | One test class per repository | One generic test class covers every type |

Decision: (B). The type check (`Repository<Food>` rejects `Electronics`) and `addAll`/`findBy` are reused across types, and the menu regression test shows the swap did not break the menu. Product-specific search stays in the menu.

### Bài 5 — Stock statistics with Stream (B1)

- `InventoryStats` uses only Stream pipelines (no `for`, no `forEach` writing to outside variables):
  - `valueByType`: `groupingBy(class name, TreeMap::new, reducing(ZERO, taxableValue, add))`
  - `countBySale(today)`: `groupingBy(evaluateSale, TreeMap::new, counting())`
  - `top3ByValue`: `sorted(comparing(taxableValue).reversed()).limit(3)`
  - total VAT reuses `Taxable.totalVat(Collection)`.
- Menu option 10 `Thống kê` prints `InventoryStats.lines(...)` with the menu's today.
- `stats-demo` on M2-collections with today 2026-10-12: `{Crockery=7200000, Electronics=6600000, Food=375000}`, `{bán chậm=1, bán được=1, bình thường=2, khó bán=1}`, top 3 `C01, E02, E01`, total VAT `1,398,750`.
- `InventoryStatsTest` checks each Stream result against a plain loop on the same fixture with `BigDecimal.compareTo`.

## Bài 8 — Handle Exceptions

### Bài 1 — Menu does not stop on invalid input

- `ConsoleMenu.readInt(prompt)` reads a line and parses it with `Integer.parseInt`; on `NumberFormatException` it prints `'abc' không phải số nguyên` and asks again (`abc`, `-`, `2026-13-01` are all re-asked).
- `ConsoleMenu.readDate(prompt)` parses `dd/MM/uuuu` with `ResolverStyle.STRICT`; on `DateTimeParseException` it prints `Ngày không hợp lệ: 31/02/2026` and asks again; `15/12/2026` is accepted.
- Menu choice, quantity, warranty and filter choice all go through `readInt(prompt)`; every console date goes through `readDate(prompt)`. A filter number other than 1–3 is reported as `Lỗi: Bộ lọc không hợp lệ`.
- Console dates stay `dd/MM/uuuu` (Bài 3); CSV files use ISO `uuuu-MM-dd` only.
- `ConsoleMenuTest` drives the menu with `abc`, `-`, `2026-13-01`, `31/02/2026` and checks the product is stored with the valid values; the menu ends normally when the input runs out.

### Bài 2 — Custom exceptions for business errors

- `com.minimarket.exception`: `MiniMarketException extends Exception` (checked), `DuplicateCodeException` (keeps the duplicate `code`, message `Mã hàng đã tồn tại: F01`) and `InvalidProductException`; both subclasses have a constructor that keeps the `cause`.
- Why checked: the user can recover (enter another code, fix a date), and javac forces every caller of `ProductService.add` to catch or declare it. The spec suggests unchecked (AS-06); this project chooses checked everywhere and keeps the model's `IllegalArgumentException` for invalid constructor arguments.
- `ProductService(Repository<Product>)` uses the menu's repository, not a second map. `add(product, today)` throws `InvalidProductException` for `null` or crockery imported after today (cause kept) and `DuplicateCodeException` when the repository already has the canonical code; nothing is stored in both cases.
- Negative quantity and expiry before manufacture are already rejected by the `Food`/`Crockery`/`Electronics` constructors (Bài 4). The menu wraps that `IllegalArgumentException` into `InvalidProductException("Dữ liệu thực phẩm không hợp lệ: ...", e)`.
- The menu catches `DuplicateCodeException` (`Lỗi: Mã hàng đã tồn tại: F01. Vui lòng nhập mã khác.`) and `MiniMarketException` (`Dữ liệu không hợp lệ: Dữ liệu thực phẩm không hợp lệ: Hạn dùng không được trước ngày sản xuất`) separately. The duplicate code is reported after all fields are entered, by `ProductService.add`.
- `ProductServiceTest` covers `" f01 "` when `F01` exists, `null`, future crockery and an expired food (still accepted); `ConsoleMenuTest` adds F01 twice and a food expiring before manufacture and checks the repository size.

### Bài 3 — Exception propagation and finally

- `ProductService.updateQuantity(code, delta)` normalizes the code with `ProductCodes.normalize` (invalid → `InvalidProductException` with cause), finds it or throws `ProductNotFoundException`, computes `next = Math.addExact(quantity, delta)` (overflow → `InvalidProductException` with the `ArithmeticException` as cause) and rejects `next < 0`. `setQuantity(next)` is called only after every check passes, so a rejected update leaves the stock unchanged.
- Propagation: `Product.setQuantity` / `ProductCodes` / `Math.addExact` → `ProductService` turns low-level errors into `MiniMarketException` (cause kept, not swallowed) → the menu prints the message.
- Menu option 11 `Cập nhật tồn kho` (+ to restock, − to sell) catches `MiniMarketException` and its `finally` always prints `[menu] hoàn tất thao tác cập nhật`, on success and on error.
- Manual run with E01 = 2: `-5` → `Lỗi: Tồn kho không đủ: còn 2, thay đổi -5`, then `[menu] hoàn tất thao tác cập nhật`, stock stays 2; `+1` → `Đã cập nhật E01: tồn 3` followed by the same finally line.

### Bài 4 — CSV round-trip and data safety

- `com.minimarket.io.CsvFiles` follows the 8-column contract `type,code,name,quantity,unitPrice,extra1,extra2,extra3` (UTF-8, ISO dates, money with `toPlainString()`) for FOOD, CROCKERY and ELECTRONICS. A field with `,`, `"` or a line break is rejected when writing and when reading (this is not an RFC 4180 parser).
- New exceptions: `CsvFormatException` (bad header, column count, type, number, date or business rule; the message starts with `Dòng N:`, the header is line 1) and `DataStorageException` (wraps the `IOException` as cause).
- `exportProducts(target, products)` builds every row first, writes a temp file in the target folder with try-with-resources, then `Files.move(temp, target, ATOMIC_MOVE)`. On any `IOException` it deletes the temp file and throws `DataStorageException`; the old target is never deleted or truncated.
- `importProducts(file, today)` reads the whole file into a new list (header, 8 columns with `split(",", -1)`, types, constructor rules, crockery import date, duplicate code after normalization) and throws on the first bad line; the store is not touched. `ProductService.replaceAllValidated(items, today)` validates the whole snapshot again and only then calls `Repository.replaceAll`, which builds a new map and swaps it in one step (no `clear()` then add).
- Extension: `inspectProducts(file, today)` returns `ImportResult(accepted, errors)`; each `ImportError(line, message, cause)` keeps the `MiniMarketException` (and its own cause) for debugging. `importProducts` is built on it and fails on the first error.
- Menu option 12 `Xuất CSV` and 13 `Nhập CSV (thay thế toàn bộ kho)`; Enter uses `data/products.csv`. Import prints every bad line, asks `Thay toàn bộ kho bằng N hàng hợp lệ? (c/k)` and prints `Đã nhập N hàng` only after `replaceAllValidated` succeeds. `data/products.csv` is a sample with the CSV-3 rows plus two bad rows (month 13, price `abc`).
- `CsvFilesTest` (`@TempDir`): export CSV-3 gives the exact 4 lines; export → import into a new repository compares type, code, name, quantity, price (`compareTo`), dates, supplier/manufacturer, warranty and power, plus the sale ratings (F01 khó bán, C01 bán chậm, E01 bán được on 2026-10-12); 11 bad files (wrong header, missing last column, `" f01 "` duplicate, month 13, negative price, comma, quote, future crockery, non-empty extra3, unknown type, empty file) are rejected with the right line number and the old store unchanged; a missing file gives `DataStorageException` with `NoSuchFileException`; a name with a comma or a target that cannot be replaced (a non-empty folder) leaves the old target intact and no temp file; a 10-row file with 3 errors gives 7 accepted rows and errors on lines 5, 7, 10.

### Bài 5 — Exception chaining and suppressed exceptions

- `CsvFiles.parseProductLine` wraps both parse errors (`NumberFormatException`, `DateTimeParseException`, unknown type) and constructor invariant errors (`IllegalArgumentException`, e.g. expiry before manufacture) into `CsvFormatException(message, e)`, so the original error stays as `getCause()`.
- Debug mode `csv-debug [file]` (default `data/products.csv`) runs `inspectProducts` and calls `errors().get(0).cause().printStackTrace()`: for the month-13 line it prints `CsvFormatException` followed by `Caused by: java.time.format.DateTimeParseException`. The normal menu only prints `Dòng N: message`, never a stack trace.
- `demos/SuppressedDemo.java` opens two `AutoCloseable` resources A and B whose `close()` throws, inside a try body that also throws. Output: `Mở A`, `Mở B`, `Đóng B`, `Đóng A`, `Bắt: lỗi trong thân try`, then `suppressed: close lỗi: B` and `suppressed: close lỗi: A` (resources close in reverse order; the body exception stays primary and the close errors are attached with `addSuppressed`).
- `CsvFilesTest.parseProductLineKeepsCauseOfParseAndConstructorErrors` checks both causes.

## Bài 7 — Working with Threads

`demos/` is compiled with the tests (`maven-compiler-plugin` adds it to the test source roots), so `mvn clean verify` also runs the demo tests. Run the demos alone:

```bash
cd demos
javac StockCounter.java UnsafeStockCounter.java StockRaceDemo.java && java StockRaceDemo
javac StockCounter.java StockCounters.java StockSaleDemo.java && java StockSaleDemo
javac Ledger.java StockLedger.java UnsafeStockLedger.java StockLedgerDemo.java && java StockLedgerDemo
javac LockOrderDemo.java && java LockOrderDemo
```

### Bài 1 — Background autosave thread (B2)

- `ProductService` owns one `inventoryLock`. `add`, `replaceAllValidated`, `updateQuantity` and the new `snapshotCsv()` all run inside `synchronized (inventoryLock)`. `snapshotCsv()` turns every product into an immutable CSV line while holding the lock, so the snapshot never mixes old and new values. The menu is the only thread that writes, and all its writes go through this lock.
- `CsvFiles.snapshotLines(products)` builds the 8-column rows; `CsvFiles.writeSnapshot(target, rows)` writes header + rows to a temp file and `ATOMIC_MOVE`s it over the target. `exportProducts` now calls these two methods (same behaviour as Bài 8).
- `task.SnapshotWriter(productService)`: `saveSnapshot(file)` takes its own `ReentrantLock saveLock`, captures `snapshotCsv()` and writes it outside `inventoryLock`. Lock order is always `saveLock` → `inventoryLock`. Autosave and the final save use the same writer, so an old snapshot can never be written after a newer one. The background thread never reads the repository directly.
- `task.AutoSaveTask` (replaced by a scheduler in Bài 4): sleeps `interval` (5 seconds in the app), then saves; a failed save (`DataStorageException`, which wraps the `IOException`) is reported as `[auto-save] Lưu thất bại: ...` and the loop keeps going; `InterruptedException` restores the interrupt flag and ends `run()`.
- `task.AutoSaver` ran the task on a non-daemon thread named `auto-save` (no priority change). `stop(timeout)` interrupted the worker, joined it with the timeout and checked `isAlive()`. Only when the worker has really stopped does it write the final snapshot (still true after Bài 4) with the same writer and report `Đã lưu N mặt hàng vào data/autosave.csv`. If the worker is still alive, or the final save fails, it reports that and returns `false`.
- `Main` starts `AutoSaver` with `data/autosave.csv` (ignored by git), runs the menu with the same `ProductService`, and calls `stop` in `finally` when the menu ends, so no more changes can arrive.
- Manual run: the menu keeps answering while `[auto-save] Đã lưu 5 mặt hàng` appears every 5 seconds; option 11 F01 +3, then 0 prints `Đã lưu 5 mặt hàng vào data\autosave.csv` and the file has F01 = 13.
- `SnapshotWriterTest`: a snapshot has the header and 5 rows and imports back; while another thread adds 1 to F01 a thousand times, 50 snapshots in a row all import with 5 products and F01 never goes down. `AutoSaverTest`: two periodic saves, then F01 +5, `stop` returns `true` and the file has F01 = 15; a target that cannot be replaced reports `[auto-save] Lưu thất bại` and `stop` returns `false` with `Chưa lưu được dữ liệu cuối`; a worker blocked on a monitor (not interruptible) is still alive after the timeout, so `stop` returns `false` and nothing claims the data was saved.

### Bài 2 — Race condition when importing stock

- `StockCounter` (in `demos/`, separate from `Product`): `addStock` and `getQuantity` are `synchronized`; `addStock` rejects `amount <= 0` and uses `Math.addExact`, so overflow throws before the field changes.
- `UnsafeStockCounter` is the same counter without `synchronized`.
- `StockRaceDemo`: two threads `quay-1`, `quay-2` each call `addStock(1)` 10,000 times, `join` both, then read the total.
- Five UNSAFE runs on this machine: `11198`, `19413`, `19687`, `18279`, `20000`. The safe version printed `20000`.
- Lost update: `quantity += 1` is read, add, write. With `quantity = 100`, `quay-1` reads 100, `quay-2` reads 100, `quay-1` writes 101, `quay-2` writes 101: two imports, +1 in total. A run that prints 20000 only means this interleaving did not happen that time; it does not prove the code is thread-safe.
- `StockCounterTest`: two threads give exactly 20000 after `join`; `addStock(0)`, `addStock(-1)` throw `IllegalArgumentException` and `addStock(1)` on `Integer.MAX_VALUE` throws `ArithmeticException`, with the quantity unchanged.

### Bài 3 — Concurrent sales never make stock negative

- `StockCounter.removeStock(amount)` is `synchronized`: it rejects `amount <= 0`, returns `false` when `amount > quantity`, and checks and subtracts inside the same lock, so two counters cannot both see enough stock and both subtract.
- `StockSaleDemo`: stock 100, `quay-1` and `quay-2` each ask for 60. Successful sales are counted with an `AtomicInteger` read after `join`. Output: one counter prints `Không đủ hàng`, `Thành công: 1`, `Tồn cuối: 40`, `nhập=0, xuất=1`. Which counter wins is not fixed.
- `StockCounters` keeps `importCount` and `exportCount` under two separate locks (`importLock`, `exportLock`) because the two counts have no shared rule.
- `StockSaleTest`: exactly 1 success, final stock 40, counters 0/1; `removeStock(0)`, `removeStock(-1)` throw `IllegalArgumentException` and `removeStock(101)` returns `false`, with the stock unchanged.

### Bài 4 — Scheduled autosave and parallel reports with ExecutorService (B2)

- `AutoSaver` keeps the same `start()` / `stop(timeout)` API, but `AutoSaveTask` is gone: it uses `Executors.newSingleThreadScheduledExecutor` (non-daemon thread `auto-save`) and `scheduleWithFixedDelay(saveOnce, interval, interval)` with the same `SnapshotWriter`. Fixed delay counts from the end of the previous save, so two saves never run back to back.
- `saveOnce` catches `MiniMarketException | RuntimeException` and reports `[auto-save] Lưu thất bại: ...`; an exception escaping a scheduled task would silently cancel every later run.
- `stop(timeout)`: `periodic.cancel(false)`, `shutdown()`, `awaitTermination(timeout)`, then `shutdownNow()` and one more `awaitTermination(timeout)`. Only if the scheduler is terminated does it write the final snapshot; otherwise it reports `Luồng lưu tự động chưa dừng sau N ms, chưa lưu dữ liệu cuối` and returns `false`. An `InterruptedException` while waiting calls `shutdownNow()`, restores the flag and returns `false`. `isTerminated()` exposes the result. The 5 second timeout in `Main` is a configurable example, not a promise that the JVM stops within 1 second.
- `ProductService.reportSnapshot(today)` builds an immutable `List<ReportRow>` (`record ReportRow(code, quantity, value, vat, sale)`) inside `inventoryLock`. No live `Product` is handed to the workers.
- `task.ReportExporter.exportAll(dir, today)` takes one snapshot, then `invokeAll` runs three `Callable<Path>` on `Executors.newFixedThreadPool(3)` (closed by try-with-resources) outside the lock: `ton-kho.csv` (`code,quantity,value` + `TOTAL`), `vat.csv` (`code,vat` + `TOTAL`, sum of the rounded lines), `ban-cham.csv` (products rated `bán chậm`). Each file is written with `CsvFiles.writeLines` (temp file + `ATOMIC_MOVE`; `writeSnapshot` now uses it too). It returns every `Future`; a failed report shows up as `ExecutionException` when `get()` is called.
- Menu option 14 `Xuất 3 báo cáo song song` writes to `out/` (ignored by git). `invokeAll` waits for all three, so the menu waits too in this lab. It prints `Đã xuất: out\ton-kho.csv` / `out\vat.csv` / `out\ban-cham.csv`, or `Lỗi xuất báo cáo: ...` for a failed one. On M2-collections (2026-10-12): `TOTAL,85,14175000`, `TOTAL,1398750`, and only `C01,60` is slow-moving.
- `ReportExporterTest` checks each `Future` result and the exact lines of the three files. In a second test, `vat.csv` is a non-empty folder, so only that job fails, with `DataStorageException` caused by an `IOException`. The other two `Future`s still return their files. A snapshot taken before `updateQuantity("F01", 5)` still says 10. `AutoSaverTest` also asserts `isTerminated()` after `stop` and waits for two failed saves, which shows the schedule keeps running after an error. No test checks thread names or durations. This is not a performance benchmark.

### Bài 5 — Concurrent load test with virtual threads (B2)

- `StockLedger` (separate from the Mini Project store, no second stock source in `src/main`) keeps `ConcurrentHashMap<String, Integer>`. `add` uses `merge(code, amount, Math::addExact)`; `remove` uses `computeIfPresent` to check and subtract in one atomic step, returns `true`/`false`, and never removes the key (stock can reach 0). Both reject `amount <= 0`.
- `UnsafeStockLedger` does the same with `get` then `put`; an optional `afterRead` hook runs between the read and the write.
- `StockLedgerDemo`: stock 100, 5000 tasks `add(1)` and 5000 tasks `remove(1)` on `Executors.newVirtualThreadPerTaskExecutor()`; every `Future` is kept and `get()`, then it counts successful imports, successful exports and rejected exports and checks `final = 100 + imports − exports`, `final >= 0`.
- Runs on this machine: `StockLedger` → imports 5000, exports 5000, rejected 0, final 100, invariant holds. UNSAFE five runs → final `89`, `32`, `153`, `35`, `101`, invariant broken each time. UNSAFE is not required to fail on every run.
- Controlled test, no `sleep`: in `StockLedgerTest` the UNSAFE hook is a `CyclicBarrier(2)`, so both workers read before either writes: two `add(1)` from 100 give 101 (lost update) and two `remove(1)` from 1 both return `true` (the last item is sold twice). The same two workers on `StockLedger`, started together with a `CountDownLatch`, give 102 and exactly one sale.
- `LockOrderDemo`: `worker-1` locks A→B and `worker-2` locks B→A (`ReentrantLock.lockInterruptibly`). A `CountDownLatch` makes both hold their first lock before asking for the second, so the deadlock always forms. Each thread is joined with a 1 second timeout, then `ThreadMXBean.findDeadlockedThreads()` gives the wait-for graph (`worker-1 chờ … do worker-2 giữ`, `worker-2 chờ … do worker-1 giữ`), then both threads are interrupted so the test never hangs. The proof is the thread dump, not the run time. With the same order A→B for both, the latch only waits for the thread itself (count 1), and there is no deadlock.
- This lab shows per-key synchronization; it does not show that virtual threads make CPU-bound work faster.
