public class ShadowingDemo {
    static class Item {
        private String name;

        Item(String name) {
            name = name;
        }
    }

    public static void main(String[] args) {
        Item item = new Item("Fresh milk");
        System.out.println("name = " + item.name);
    }
}
