package com.minimarket.io;

import com.minimarket.exception.CsvFormatException;
import com.minimarket.exception.DataStorageException;
import com.minimarket.exception.DuplicateCodeException;
import com.minimarket.exception.MiniMarketException;
import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.model.ProductType;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class CsvFiles {
    public static final String HEADER = "type,code,name,quantity,unitPrice,extra1,extra2,extra3";
    private static final int COLUMNS = 8;

    private CsvFiles() {
    }

    public static String toCsvLine(Product p) throws CsvFormatException {
        String[] fields = switch (p) {
            case Food f -> fields(f, f.getManufactureDate().toString(), f.getExpiryDate().toString(), f.getSupplier());
            case Crockery c -> fields(c, c.getManufacturer(), c.getImportDate().toString(), "");
            case Electronics e -> fields(e, Integer.toString(e.getWarrantyMonths()), e.getPowerKw().toPlainString(), "");
        };
        for (String field : fields) {
            if (field.contains(",") || field.contains("\"") || field.contains("\n") || field.contains("\r")) {
                throw new CsvFormatException("Hàng " + p.getCode()
                        + " có trường chứa dấu phẩy, nháy kép hoặc xuống dòng: " + field);
            }
        }
        return String.join(",", fields);
    }

    public static void exportProducts(Path target, Collection<Product> products) throws MiniMarketException {
        writeSnapshot(target, snapshotLines(products));
    }

    public static List<String> snapshotLines(Collection<Product> products) throws CsvFormatException {
        List<String> rows = new ArrayList<>();
        for (Product p : products) {
            rows.add(toCsvLine(p));
        }
        return List.copyOf(rows);
    }

    public static void writeSnapshot(Path target, List<String> rows) throws DataStorageException {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        lines.addAll(rows);
        writeLines(target, lines);
    }

    public static void writeLines(Path target, List<String> lines) throws DataStorageException {
        Path absolute = target.toAbsolutePath();
        Path temp = null;
        try {
            Files.createDirectories(absolute.getParent());
            temp = Files.createTempFile(absolute.getParent(), "products", ".tmp");
            try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                for (String line : lines) {
                    writer.write(line);
                    writer.newLine();
                }
            }
            Files.move(temp, absolute, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            DataStorageException error = new DataStorageException(
                    "Không ghi được file " + target + ", file cũ được giữ nguyên", e);
            if (temp != null) {
                try {
                    Files.deleteIfExists(temp);
                } catch (IOException cleanup) {
                    error.addSuppressed(cleanup);
                }
            }
            throw error;
        }
    }

    public static List<Product> importProducts(Path file, LocalDate today) throws MiniMarketException {
        ImportResult result = inspectProducts(file, today);
        if (!result.errors().isEmpty()) {
            ImportError first = result.errors().get(0);
            throw new CsvFormatException("Dòng " + first.line() + ": " + first.message(), first.cause());
        }
        return result.accepted();
    }

    public static ImportResult inspectProducts(Path file, LocalDate today) throws MiniMarketException {
        List<Product> accepted = new ArrayList<>();
        List<ImportError> errors = new ArrayList<>();
        Set<String> codes = new HashSet<>();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            if (!HEADER.equals(reader.readLine())) {
                throw new CsvFormatException("Dòng 1: header phải là " + HEADER);
            }
            String line;
            int lineNo = 1;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                if (line.isBlank()) {
                    continue;
                }
                try {
                    Product p = parseProductLine(line, today);
                    if (!codes.add(p.getCode())) {
                        throw new DuplicateCodeException(p.getCode());
                    }
                    accepted.add(p);
                } catch (MiniMarketException e) {
                    errors.add(new ImportError(lineNo, e.getMessage(), e));
                }
            }
        } catch (IOException e) {
            throw new DataStorageException("Không đọc được file " + file, e);
        }
        return new ImportResult(accepted, errors);
    }

    public static Product parseProductLine(String line, LocalDate today) throws CsvFormatException {
        if (line.contains("\"")) {
            throw new CsvFormatException("Trường không được chứa dấu nháy kép");
        }
        String[] f = line.split(",", -1);
        if (f.length != COLUMNS) {
            throw new CsvFormatException("Cần " + COLUMNS + " cột, nhận được " + f.length);
        }
        for (int i = 0; i < f.length; i++) {
            f[i] = f[i].strip();
        }
        try {
            ProductType type = ProductType.valueOf(f[0]);
            int quantity = Integer.parseInt(f[3]);
            BigDecimal unitPrice = new BigDecimal(f[4]);
            Product p = switch (type) {
                case FOOD -> new Food(f[1], f[2], quantity, unitPrice,
                        LocalDate.parse(f[5]), LocalDate.parse(f[6]), f[7]);
                case CROCKERY -> new Crockery(f[1], f[2], quantity, unitPrice, f[5], LocalDate.parse(f[6]));
                case ELECTRONICS -> new Electronics(f[1], f[2], quantity, unitPrice,
                        Integer.parseInt(f[5]), new BigDecimal(f[6]));
            };
            if (type != ProductType.FOOD && !f[7].isEmpty()) {
                throw new IllegalArgumentException("extra3 phải rỗng với " + type);
            }
            if (p instanceof Crockery c) {
                c.validateImportDate(today);
            }
            return p;
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new CsvFormatException("Dữ liệu không hợp lệ: " + e.getMessage(), e);
        }
    }

    private static String[] fields(Product p, String extra1, String extra2, String extra3) {
        return new String[] {p.getType().name(), p.getCode(), p.getName(), Integer.toString(p.getQuantity()),
                p.getUnitPrice().toPlainString(), extra1, extra2, extra3};
    }
}
