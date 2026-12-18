package ui;

public class ConsoleFormatter {
    public static void printMenu() {
        System.out.print("""

                PRODUCT MANAGEMENT
                1. List all products
                2. Find product by ID
                3. Search by name
                4. Filter by category
                5. Add product
                6. Update price or stock
                7. Delete product
                8. Find product by SKU
                9. Count products
                10. Add multiple products
                0. Exit
                Enter your choice (0-10) >\s""");
    }

    public static void printError(String message) {
        System.out.println("[ERROR] " + message);
    }
}
