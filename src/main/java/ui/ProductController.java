package ui;

import model.Product;
import service.ProductService;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ProductController {
    private final ProductService service;
    private final Scanner scanner;

    public ProductController(ProductService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
    }

    public void start() {
        while (true) {
            ConsoleFormatter.printMenu();
            try {
                switch (scanner.nextLine().strip()) {
                    case "0" -> { return; }
                    case "1" -> display(service.getAllProducts());
                    case "2" -> display(List.of(selectProduct()));
                    case "3" -> display(service.searchByName(read("Part of name")));
                    case "4" -> display(service.findByCategory(read("Category")));
                    case "5" -> add();
                    case "6" -> update();
                    case "7" -> delete();
                    case "8" -> display(service.findBySku(read("SKU")).stream().toList());
                    case "9" -> System.out.println("Total products: " + service.countProducts());
                    case "10" -> batchInsert();
                    default -> ConsoleFormatter.printError("Choose 0 through 10.");
                }
            } catch (NoSuchElementException endOfInput) {
                return;
            } catch (NumberFormatException ex) {
                ConsoleFormatter.printError("Invalid number. Use whole numbers for ID and stock.");
            } catch (IllegalArgumentException | IllegalStateException ex) {
                ConsoleFormatter.printError(ex.getMessage());
            }
        }
    }

    private String read(String label) {
        System.out.print(label + ": ");
        String value = scanner.nextLine().strip();
        if (value.isEmpty()) throw new IllegalArgumentException(label + " is required.");
        return value;
    }

    private Product selectProduct() {
        long id = Long.parseLong(read("Product ID"));
        return service.findById(id).orElseThrow(() -> new IllegalArgumentException("Product not found."));
    }

    private void display(List<Product> products) {
        if (products.isEmpty()) {
            System.out.println("No products found.");
            return;
        }
        System.out.println("ID | SKU | Name | Category | Price | Stock");
        for (Product p : products) {
            System.out.printf("%d | %s | %s | %s | %.2f | %d%n", p.getId(), p.getSku(),
                    p.getName(), p.getCategory(), p.getPrice(), p.getQuantity());
        }
    }

    private Product readProduct() {
        return new Product(read("SKU"), read("Name"), read("Category"),
                new BigDecimal(read("Price")), Integer.parseInt(read("Stock")));
    }

    private void add() {
        System.out.println("Added product with ID " + service.addProduct(readProduct()).getId());
    }

    private void batchInsert() {
        int count = Integer.parseInt(read("Number of products"));
        if (count <= 0) throw new IllegalArgumentException("Enter a positive number of products.");
        List<Product> products = new java.util.ArrayList<>();
        for (int i = 0; i < count; i++) {
            System.out.printf("Product %d of %d%n", i + 1, count);
            products.add(readProduct());
        }
        service.addProducts(products);
        System.out.println("Added " + count + " products.");
    }

    private void update() {
        Product product = selectProduct();
        display(List.of(product));
        System.out.print("New price (Enter to keep): ");
        String price = scanner.nextLine().strip();
        if (!price.isEmpty()) product.setPrice(new BigDecimal(price));
        System.out.print("New stock (Enter to keep): ");
        String stock = scanner.nextLine().strip();
        if (!stock.isEmpty()) product.setQuantity(Integer.parseInt(stock));
        if (price.isEmpty() && stock.isEmpty()) return;
        System.out.println(service.updateProduct(product) ? "Product updated." : "Product not found.");
    }

    private void delete() {
        Product product = selectProduct();
        System.out.print("Delete " + product.getName() + " [" + product.getSku() + "]? (y/N): ");
        if ("y".equalsIgnoreCase(scanner.nextLine().strip())) {
            System.out.println(service.deleteProduct(product.getId()) ? "Product deleted." : "Product not found.");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }
}
