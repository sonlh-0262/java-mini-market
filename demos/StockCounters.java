public class StockCounters {
    private long importCount = 0;
    private long exportCount = 0;
    private final Object importLock = new Object();
    private final Object exportLock = new Object();

    public void incImport() {
        synchronized (importLock) {
            importCount++;
        }
    }

    public void incExport() {
        synchronized (exportLock) {
            exportCount++;
        }
    }

    public long getImportCount() {
        synchronized (importLock) {
            return importCount;
        }
    }

    public long getExportCount() {
        synchronized (exportLock) {
            return exportCount;
        }
    }
}
