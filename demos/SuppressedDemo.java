public class SuppressedDemo {
    static class DemoResource implements AutoCloseable {
        private final String name;

        DemoResource(String name) {
            this.name = name;
            System.out.println("Mở " + name);
        }

        @Override
        public void close() {
            System.out.println("Đóng " + name);
            throw new IllegalStateException("close lỗi: " + name);
        }
    }

    public static void main(String[] args) {
        try (DemoResource a = new DemoResource("A"); DemoResource b = new DemoResource("B")) {
            throw new RuntimeException("lỗi trong thân try");
        } catch (RuntimeException e) {
            System.out.println("Bắt: " + e.getMessage());
            for (Throwable s : e.getSuppressed()) {
                System.out.println("  suppressed: " + s.getMessage());
            }
        }
    }
}
