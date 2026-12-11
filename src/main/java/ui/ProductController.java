package ui;

import model.Product;
import service.ProductService;

import java.math.BigDecimal;
import java.util.Scanner;

public class ProductController {
    // controller-> service -> dao(connect, model) -> database


    private final ProductService productService;
    private final Scanner scanner;

    public ProductController(ProductService productService,Scanner scanner) {
        this.productService = productService;
        this.scanner = scanner;
    }


    public void start() {
        System.out.println("start");
        boolean running = true;

        while (running ){
            System.out.println("Here");
            ConsoleFormatter.printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice){
                case "1" : handleListAll();
                    break;
                case "2" :handleFindById();
                break;
                case "3" : handleSearchByName();
                break;
                case "4" : handleFilterByCategory();
                break;

                case "5" : handleAddProduct();
                break;

                default : System.out.println("Invalid choice");
            }
        }
    }

    private void handleAddProduct() {

        System.out.println("\n --- Add  New product ---");

        String sku = readLine("Enter SKU (unique code , e.g ELEC-007): ");

        if(sku.isEmpty()){
            ConsoleFormatter.printError("Invalid SKU");
            return;
        }

        String name = readLine("Enter Product Name: ");
        if(name.isEmpty()){
        ConsoleFormatter.printError("Invalid Product Name");
        }

        String category = readLine("Enter Product Category: ");
        if(category.isEmpty()){
            ConsoleFormatter.printError("Invalid Product Category");
        }

        BigDecimal price = new BigDecimal(readLine("Enter Product Price:(eg 29.99) "));

        if(price == null){
           return;
        }
        Integer quantity = readInteger("Enter Product Quantity:(eg 100)");
        if (quantity == null){
           return;
        }
        try{
            Product product = new Product(sku,name,category,price, quantity);
           Product createdProduct =     productService.addProduct(product);
            System.out.println("Product added successfully with ID : "+createdProduct.getId());
            System.out.println(createdProduct);
        }catch (Exception e){
            ConsoleFormatter.printError("Failed to add product "+e.getMessage());
        }


    }

    private void handleFilterByCategory() {
    }

    private void handleSearchByName() {
    }

    private void handleFindById() {
    }

    private void handleListAll() {
    }

    private String readLine(String prompt){
        System.out.println(prompt);
        if(!scanner.hasNextLine()){
            return "";
        }
        return scanner.nextLine().trim();
    }

    private Integer readInteger(String prompt){
        String input = readLine(prompt);
        if(input.isEmpty()){
            return null;
        }
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            ConsoleFormatter.printError("Invalid input");
            return null;
        }
    }
}
