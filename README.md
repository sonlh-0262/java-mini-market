# java-mini-market

Ứng dụng console quản lý tồn kho siêu thị mini (Food / Crockery / Electronics), lưu dữ liệu bằng CSV. Đây là Mini Project của học phần Java Core.

## Mục lục

1. [Yêu cầu](#1-yêu-cầu)
2. [Build và chạy](#2-build-và-chạy)
3. [Menu console](#3-menu-console)
4. [Cấu trúc mã nguồn](#4-cấu-trúc-mã-nguồn)
5. [Quy tắc nghiệp vụ](#5-quy-tắc-nghiệp-vụ)
6. [Collections, Generics, Lambda và Stream](#6-collections-generics-lambda-và-stream)
7. [Xử lý ngoại lệ](#7-xử-lý-ngoại-lệ)
8. [Nhập/xuất CSV](#8-nhậpxuất-csv)
9. [Đa luồng](#9-đa-luồng)
10. [Chế độ demo](#10-chế-độ-demo)
11. [Kiểm thử](#11-kiểm-thử)
12. [Quyết định thiết kế](#12-quyết-định-thiết-kế)
13. [Hợp tác với AI](#13-hợp-tác-với-ai)

## 1. Yêu cầu

- JDK 21 (Temurin)
- Maven 3.9

## 2. Build và chạy

```bash
mvn clean verify            # build và chạy toàn bộ test
mvn -q compile exec:java    # chạy menu console (com.minimarket.Main)
mvn test -Dtest=CsvFilesTest  # chạy một test class
```

Khi khởi động, kho được nạp từ `data/autosave.csv` (file tự lưu của lần chạy trước), rồi mới bật tự lưu:

- File chưa có (lần chạy đầu) → dùng fixture **M2-collections** bên dưới.
- File có nhưng đọc lỗi → báo lỗi kèm số dòng và **dừng chương trình**, không bật tự lưu, để không ghi đè file đang hỏng. Sửa hoặc di chuyển file rồi chạy lại.

Fixture **M2-collections**:

| Mã | Số lượng | Đơn giá |
|---|---|---|
| F01 | 10 | 30000 |
| F02 | 5 | 15000 |
| C01 | 60 | 120000 |
| E01 | 2 | 1500000 |
| E02 | 8 | 450000 |

Các chế độ demo (truyền qua `-Dexec.args=...`) được liệt kê ở [mục 10](#10-chế-độ-demo).

## 3. Menu console

Menu dùng vòng lặp `do-while` + `switch`, nằm trong `ConsoleMenu`.

| Lựa chọn | Chức năng |
|---|---|
| 1 | Xem danh sách: lọc theo loại (Enter = tất cả), sắp xếp theo mã (mặc định) / tên / giá / tồn; hàng hết hạn có nhãn `[HẾT HẠN]` |
| 2 | Thêm hàng (Food hỏi ngày sản xuất + hạn dùng, Crockery hỏi ngày nhập) |
| 3 | Tìm theo mã (mã được chuẩn hóa trước khi tìm) |
| 4 | Báo cáo tồn kho: tổng số lượng, tổng giá trị, số hàng sắp hết (0 < qty < 10), biểu đồ `*` (mỗi `*` = 5 đơn vị) |
| 5 | Báo cáo VAT: VAT từng dòng, VAT theo loại, tổng VAT |
| 6 | Báo cáo mức bán |
| 7 | Tìm theo tên (không phân biệt hoa thường) |
| 8 | Báo cáo hạn dùng và số ngày lưu kho, kèm danh sách thực phẩm sắp hết hạn trong 7 ngày |
| 9 | Lọc hàng: sắp hết, đã hết hạn, điện tử sắp hết |
| 10 | Thống kê bằng Stream |
| 11 | Cập nhật tồn kho (`+` để nhập, `-` để bán) |
| 12 | Xuất CSV (Enter để dùng `data/products.csv`) |
| 13 | Nhập CSV, thay thế toàn bộ kho |
| 14 | Xuất 3 báo cáo song song vào `out/` |
| 15 | Sửa hàng theo mã: tên, đơn giá, thuộc tính riêng (Enter = giữ giá trị cũ); không sửa được mã, số lượng sửa ở mục 11 |
| 16 | Xóa hàng theo mã, hỏi xác nhận `(c/k)` trước khi xóa |
| 0 | Thoát (lưu bản cuối vào `data/autosave.csv`) |

Nhập sai không làm chương trình dừng:

- Số không hợp lệ (`abc`, `-`) → in `'abc' không phải số nguyên` và hỏi lại (`readInt`).
- Ngày không hợp lệ (`31/02/2026`) → in `Ngày không hợp lệ: 31/02/2026` và hỏi lại (`readDate`).
- Lựa chọn ngoài danh sách → in `Lựa chọn không hợp lệ`.
- Hết input → menu kết thúc bình thường.
- Lỗi ngoài dự kiến (`RuntimeException`) → in `Lỗi không mong đợi, thao tác bị hủy` và quay lại menu. Đây chỉ là lớp phòng vệ cuối; dữ liệu sai vẫn phải bị chặn bằng validate.

## 4. Cấu trúc mã nguồn

```text
src/main/java/com/minimarket/
  Main.java        khởi động menu, autosave và các chế độ demo
  ui/              ConsoleMenu: đọc input, in kết quả, bắt lỗi
  model/           Product (abstract), Food, Crockery, Electronics, ProductType,
                   ProductCodes, Identifiable, Taxable, SaleEvaluable, ProductSummary
  repository/      Repository<T>, InMemoryRepository<T>, ProductStore
  service/         ProductService, ProductRules, InventoryReport, InventoryStats,
                   StockReport, ProductFilters, ProductComparators, CollectionUtils, ReportRow
  io/              CsvFiles, ImportResult, ImportError
  exception/       MiniMarketException và các lớp con
  task/            SnapshotWriter, AutoSaver, ReportExporter
demos/             ví dụ độc lập (đa luồng, suppressed exception, shadowing)
data/products.csv  file CSV mẫu
```

`demos/` được thêm vào test source roots (`maven-compiler-plugin`), nên `mvn clean verify` cũng chạy test của demo.

## 5. Quy tắc nghiệp vụ

### Mã hàng

- Chuẩn hóa bằng `strip().toUpperCase(Locale.ROOT)`, phải khớp `^[FCE][0-9]{2}$`. Tiền tố phải khớp loại: `F` ↔ `FOOD`, `C` ↔ `CROCKERY`, `E` ↔ `ELECTRONICS`.
- Toàn bộ logic chuẩn hóa nằm trong `ProductCodes`; `code` là `final`, không có setter.
- Tên hàng được gom khoảng trắng: `"  Sữa   tươi  Vinamilk "` → `"Sữa tươi Vinamilk"` (`ProductCodes.normalizeName`).

### Tiền và VAT

- Tiền luôn là `BigDecimal`; so sánh bằng `compareTo` (vì `equals` so cả scale: `37501.50` khác `37501.5`).
- **Giả định AS-10 (chờ trainer xác nhận):** đơn giá ≤ `10000000000`, công suất ≤ `1000` kW, cả hai tối đa 2 chữ số thập phân (sau `stripTrailingZeros()`). Lý do: `new BigDecimal` nhận dạng số mũ như `1e999999999`; giá trị này qua được kiểm tra "> 0" nhưng làm `setScale` khi tính VAT ném `ArithmeticException`.
- Thuế suất lấy qua đa hình `vatRate()` của interface `Taxable`: `Food` `0.05`, `Crockery` và `Electronics` `0.10`.
- VAT làm tròn **từng dòng** bằng `setScale(0, HALF_UP)`; tổng VAT = tổng các dòng đã làm tròn.

### Ngày

- Console dùng định dạng `dd/MM/uuuu` với `ResolverStyle.STRICT` (chế độ `SMART` mặc định sẽ âm thầm đổi `31/02` thành `28/02`). CSV dùng ISO `uuuu-MM-dd`.
- Hàng hết hạn ⇔ `expiryDate` trước hôm nay (hạn đúng hôm nay vẫn chưa hết hạn). Hàng đã hết hạn vẫn là dữ liệu hợp lệ.
- "Hôm nay" luôn được truyền vào. `StockReport` nhận một `Clock` và quy đổi theo múi giờ `Asia/Ho_Chi_Minh`, nên kết quả không phụ thuộc máy chạy. Số ngày tính bằng `ChronoUnit.DAYS.between` (không dùng `Period.getDays()`).

### Mức bán (`SaleEvaluable.evaluateSale(today)`)

| Loại | Điều kiện | Nhãn |
|---|---|---|
| ELECTRONICS | qty < 3 | `bán được` |
| FOOD | qty > 0 và đã hết hạn | `khó bán` |
| CROCKERY | qty > 50 và lưu kho > 10 ngày | `bán chậm` |
| Còn lại | — | `bình thường` |

### Thao tác bị từ chối không đổi dữ liệu

- Mọi kiểm tra chạy xong mới ghi. Ví dụ `ProductService.updateQuantity(code, delta)`: chuẩn hóa mã → tìm hàng → `Math.addExact` → kiểm tra không âm → cuối cùng mới `setQuantity`.
- Thêm mã trùng (sau chuẩn hóa) bị từ chối, kho giữ nguyên.
- Lượng nhập/xuất bằng 0 bị từ chối (BR-13).
- Mọi hàng vào kho (thêm, sửa, nhập CSV) đều qua `ProductService.validate`. Cổng này kiểm cả luật CSV (không chứa `,` `"` xuống dòng) bằng `CsvFiles.toCsvLine`, nên hàng không lưu được ra file sẽ bị chặn ngay lúc nhập.
- Sửa hàng tạo một object mới cùng mã (constructor validate toàn bộ giá trị mới) rồi mới thay trong kho; sửa và xóa chạy trong `inventoryLock`.

## 6. Collections, Generics, Lambda và Stream

- **Lưu trữ**: kho dùng `LinkedHashMap<String, Product>` với khóa là mã canonical (tìm nhanh theo mã, không trùng, giữ thứ tự thêm). Các hàm `findAll()`, `findBy(...)` trả về một `List` mới. Ở M1, `ProductStore` dùng mảng có `count`, tự nhân đôi dung lượng bằng `Arrays.copyOf` và xóa bằng `System.arraycopy`.
- **Generic repository**: `Repository<T extends Identifiable>` có `add`, `findByCode`, `update`, `deleteByCode`, `findAll`, `replaceAll`, cùng hai default method `addAll(Collection<? extends T>)` và `findBy(Predicate<? super T>)` (nguyên tắc PECS). `InMemoryRepository<T>` là bản cài đặt duy nhất.
- **Lọc**: `CollectionUtils.filter(List<T>, Predicate<T>)`; các predicate có sẵn trong `ProductFilters`: `LOW_STOCK`, `ELECTRONICS`, `expired(today)`, `ofType(type)`, `expiringWithinSevenDays(today)` (Food có `today ≤ expiryDate ≤ today + 7`, BR-26). Có thể ghép điều kiện, ví dụ `ELECTRONICS.and(LOW_STOCK)`.
- **Sắp xếp**: `ProductComparators` (`BY_CODE`, `BY_NAME`, `BY_PRICE`, `BY_PRICE_DESC`, `BY_QUANTITY`, `REPORT`, …) tạo bằng `Comparator.comparing` và method reference.
- **Thống kê** (`InventoryStats`), chỉ dùng Stream pipeline:
  - giá trị theo loại: `groupingBy(..., TreeMap::new, reducing(...))`
  - số hàng theo mức bán: `groupingBy(..., counting())`
  - top 3 giá trị: `sorted(...).limit(3)`

## 7. Xử lý ngoại lệ

```text
MiniMarketException (checked)
├── DuplicateCodeException      mã đã tồn tại, giữ lại code
├── InvalidProductException     dữ liệu hàng không hợp lệ
├── ProductNotFoundException    không tìm thấy mã
├── CsvFormatException          lỗi định dạng CSV, message bắt đầu bằng "Dòng N:"
└── DataStorageException        lỗi đọc/ghi file, bọc IOException làm cause
```

- Lỗi tầng thấp (`IllegalArgumentException` từ constructor, `ArithmeticException` khi tràn số, `NumberFormatException`, `DateTimeParseException`) được bọc vào exception của dự án và **giữ nguyên `cause`**.
- Luồng lan truyền: model / `ProductCodes` / `Math.addExact` → `ProductService` chuyển thành `MiniMarketException` → menu in thông báo cho người dùng.
- Menu bắt `DuplicateCodeException` và `MiniMarketException` riêng để in thông báo phù hợp. Lựa chọn 11 có khối `finally` luôn in `[menu] hoàn tất thao tác cập nhật`.
- Menu chỉ in `Dòng N: message`, không in stack trace. Muốn xem chuỗi cause đầy đủ thì dùng chế độ `csv-debug`.

## 8. Nhập/xuất CSV

Contract 8 cột, UTF-8, dòng 1 là header:

```text
type,code,name,quantity,unitPrice,extra1,extra2,extra3
```

- Tiền ghi bằng `toPlainString()`, ngày theo ISO. Trường chứa `,`, `"` hoặc xuống dòng bị từ chối cả khi đọc lẫn khi ghi (đây không phải parser RFC 4180).
- **Xuất an toàn**: dựng xong mọi dòng → ghi file tạm cùng thư mục → `Files.move(ATOMIC_MOVE)`. Nếu lỗi: xóa file tạm, ném `DataStorageException`, file cũ giữ nguyên.
- **Nhập an toàn**:
  1. `CsvFiles.importProducts` đọc toàn bộ file vào một list tạm và kiểm tra header, số cột, kiểu dữ liệu, quy tắc constructor, mã trùng.
  2. `ProductService.replaceAllValidated` kiểm tra lại toàn bộ snapshot.
  3. `Repository.replaceAll` dựng map mới rồi thay trong một bước (không `clear()` rồi thêm từng dòng).
- `CsvFiles.inspectProducts` trả về `ImportResult(accepted, errors)` để menu in mọi dòng lỗi, hỏi xác nhận `(c/k)` rồi mới thay kho.
- `data/products.csv` là file mẫu, có cố ý hai dòng lỗi (tháng 13, giá `abc`).

## 9. Đa luồng

### Lưu tự động

- `ProductService` có một `inventoryLock`. Mọi thao tác ghi (`add`, `updateQuantity`, `replaceAllValidated`) và việc chụp dữ liệu (`snapshotCsv`, `reportSnapshot`) đều chạy trong `synchronized (inventoryLock)`. Snapshot là dữ liệu bất biến, không trả `Product` sống ra ngoài.
- `SnapshotWriter` có `ReentrantLock saveLock` riêng. Thứ tự khóa luôn là `saveLock` → `inventoryLock`, nên một snapshot cũ không bao giờ ghi đè snapshot mới hơn.
- `AutoSaver` dùng `newSingleThreadScheduledExecutor` + `scheduleWithFixedDelay`, lưu `data/autosave.csv` mỗi 5 giây.
  - Lưu lỗi chỉ in `[auto-save] Lưu thất bại: ...`, lịch vẫn chạy tiếp (exception thoát khỏi task sẽ hủy mọi lần chạy sau).
  - `stop(timeout)`: `cancel` → `shutdown` → `awaitTermination` → `shutdownNow`. Chỉ khi scheduler đã dừng hẳn mới ghi bản cuối; nếu không thì báo chưa lưu và trả về `false`.

### Xuất báo cáo song song

`ReportExporter.exportAll(dir, today)` chụp một snapshot rồi dùng `invokeAll` chạy 3 `Callable<Path>` trên `newFixedThreadPool(3)`:

| File | Nội dung |
|---|---|
| `ton-kho.csv` | `code,quantity,value` + dòng `TOTAL` |
| `vat.csv` | `code,vat` + dòng `TOTAL` |
| `ban-cham.csv` | các hàng có mức bán `bán chậm` |

Một báo cáo lỗi không ảnh hưởng hai báo cáo còn lại; lỗi lộ ra dưới dạng `ExecutionException` khi gọi `Future.get()`.

### Ví dụ độc lập trong `demos/`

| Demo | Nội dung |
|---|---|
| `StockRaceDemo` | Hai luồng cộng 10.000 lần: bản không `synchronized` mất cập nhật (lost update), bản `synchronized` luôn ra 20000 |
| `StockSaleDemo` | Tồn 100, hai quầy cùng bán 60: kiểm tra và trừ trong cùng một khóa, nên chỉ một quầy bán được, tồn cuối 40 |
| `StockLedgerDemo` | 10.000 task trên virtual thread với `ConcurrentHashMap` (`merge`, `computeIfPresent`), so sánh với bản `get` rồi `put` |
| `LockOrderDemo` | Tạo deadlock do khóa ngược thứ tự, phát hiện bằng `ThreadMXBean.findDeadlockedThreads()` |
| `SuppressedDemo` | Hai `AutoCloseable` ném lỗi khi `close()`: đóng theo thứ tự ngược, lỗi khi đóng gắn vào `addSuppressed` |
| `ShadowingDemo` | Biến cục bộ che field cùng tên |

```bash
cd demos
javac StockCounter.java UnsafeStockCounter.java StockRaceDemo.java && java StockRaceDemo
javac StockCounter.java StockCounters.java StockSaleDemo.java && java StockSaleDemo
javac Ledger.java StockLedger.java UnsafeStockLedger.java StockLedgerDemo.java && java StockLedgerDemo
javac LockOrderDemo.java && java LockOrderDemo
java SuppressedDemo.java
java ShadowingDemo.java
```

Lưu ý: bản không an toàn không phải lần chạy nào cũng sai. Một lần ra đúng kết quả không chứng minh code thread-safe.

## 10. Chế độ demo

Chạy bằng `mvn -q compile exec:java -Dexec.args=<chế độ>`. Các demo dùng ngày cố định **2026-10-12** nên kết quả giống nhau mỗi lần chạy.

| Chế độ | Minh họa |
|---|---|
| `store-demo` | Thêm F01, C01, rồi `f01` → bị từ chối vì trùng mã sau chuẩn hóa |
| `sort-demo` | Thêm 10 hàng, xóa C03, sắp xếp theo mã |
| `report-demo` | Báo cáo hạn dùng với `Clock.fixed` |
| `inheritance-demo` | Tạo `Food` / `Crockery` / `Electronics`, từ chối bảo hành âm |
| `interface-demo` | VAT và mức bán tại hai ngày khác nhau (đa hình qua interface) |
| `repository-demo` | Thêm 12 hàng qua menu, sau đó thêm trùng F01 |
| `comparator-demo` | Sắp xếp bằng `ProductComparators.REPORT`; `TreeSet` theo giá và theo giá rồi mã |
| `collections-demo` | Xóa F02, thêm lại E01 (trùng), tìm E99 (không có) |
| `filter-demo` | Lọc bằng `Predicate` |
| `lambda-demo` | Sắp xếp bằng method reference, `forEach`, đếm theo loại |
| `generic-demo` | `Repository<T>`, `addAll(List<Food>)` |
| `stats-demo` | Thống kê bằng Stream |
| `csv-debug [file]` | In stack trace của dòng lỗi đầu tiên (mặc định `data/products.csv`), thấy rõ `Caused by: DateTimeParseException` |

## 11. Kiểm thử

Ngày test cố định là 2026-10-12. Tiền được so sánh bằng `compareTo`.

| Nhóm | Test class | Nội dung chính |
|---|---|---|
| Model | `ProductTest`, `ProductCodesTest`, `TaxableTest`, `SaleEvaluableTest` | Invariant, chuẩn hóa mã, VAT, mức bán |
| Repository | `ProductStoreTest`, `InMemoryRepositoryTest` | Thêm/xóa/trùng mã, không đổi dữ liệu khi bị từ chối |
| Service | `ProductRulesTest`, `ProductServiceTest`, `InventoryReportTest`, `InventoryStatsTest`, `StockReportTest`, `ProductFiltersTest`, `ProductComparatorsTest`, `CollectionUtilsTest` | Ca biên (hạn đúng hôm nay, đúng 10 ngày, qty 50 và 3), kết quả Stream đối chiếu với vòng lặp thường |
| CSV | `CsvFilesTest` | Round-trip export → import, 11 file lỗi báo đúng số dòng, file cũ không bị hỏng khi ghi lỗi |
| Đa luồng | `SnapshotWriterTest`, `AutoSaverTest`, `ReportExporterTest`, `StockCounterTest`, `StockSaleTest`, `StockLedgerTest`, `LockOrderDemoTest` | Snapshot nhất quán khi có luồng ghi song song; race condition tái hiện bằng `CyclicBarrier`, không dùng `sleep` |
| Menu | `ConsoleMenuTest` | Giả lập input sai/đúng, sửa/xóa hàng, giá trị cực trị; kiểm tra dữ liệu lưu trong kho |
| Khởi động | `MainTest` | Chưa có file → fixture; có file → nạp đúng nội dung; file hỏng → từ chối, kho rỗng, file giữ nguyên |

## 12. Quyết định thiết kế

### `Repository<T>` generic thay vì repository riêng cho `Product`

| Tiêu chí | (A) Chỉ cho Product | (B) Generic (đã chọn) |
|---|---|---|
| Thêm loại entity mới (ví dụ nhà cung cấp) | Chép lại cả class | Implement `Identifiable` là dùng được |
| Độ phức tạp | Không có | Bounded type, wildcard (PECS); do type erasure nên không thể `new T()` |
| Truy vấn riêng cho hàng hóa | Method trực tiếp (`findByName`) | Qua `findBy(Predicate)` ở nơi gọi |
| Kiểm tra kiểu | — | `Repository<Food>` không nhận `Electronics` ngay lúc biên dịch |

### `MiniMarketException` là checked exception

Spec gợi ý unchecked (AS-06), nhưng dự án chọn **checked** vì người dùng có thể xử lý được lỗi (nhập mã khác, sửa ngày), và trình biên dịch buộc mọi nơi gọi `ProductService` phải bắt hoặc khai báo. Model vẫn dùng `IllegalArgumentException` cho tham số constructor không hợp lệ; service bọc lại thành `InvalidProductException`.

## 13. Hợp tác với AI

| Mục tiêu | Gợi ý của AI | Quyết định | Lý do | Kiểm chứng |
|---|---|---|---|---|
| Sửa mất dữ liệu khi mở lại app (issue #7 ①) | Dùng `data/products.csv` làm file dữ liệu chính, đúng chữ FR-08; chuyển file mẫu lỗi sang file riêng | **Từ chối**, chọn `data/autosave.csv` | `products.csv` đang là file mẫu có dòng lỗi cho bài 8.5 và được git theo dõi; `autosave.csv` đã bị ignore, ít thay đổi hơn mà vẫn đạt hành vi "không mất dữ liệu" | `MainTest` 3 ca; chạy thật: thêm C02 → thoát → mở lại vẫn còn C02 |
| Chặn dấu phẩy trong tên (issue #7 ②) | Gọi `CsvFiles.toCsvLine` trong `ProductService.validate` để luật CSV chỉ nằm một chỗ | **Chấp nhận** | Chặn được ở mọi lối vào (thêm, sửa, nhập CSV), không lặp code | `ProductServiceTest` 3 ca; tạm bỏ dòng này thì 3 test đỏ |
| Chặn giá cực trị (issue #7 ⑤) | AI review phát hiện `0e-999999999` lọt qua vì `stripTrailingZeros()` của 0 không giữ scale | **Chấp nhận** | Lỗi thật, có thể gây `OutOfMemoryError` | Viết test trước (đỏ) → sửa → xanh; `ProductTest` từ 6.8 giây còn 0.2 giây |
