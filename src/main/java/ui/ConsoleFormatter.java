package ui;

public class ConsoleFormatter {

    public static  void printMenu(){
        System.out.println("\n -- -- -- -- -- -- -- -- --");

        System.out.println("1. List all products");
        System.out.println("2. Find product by ID");
        System.out.println("3. Find product by name");
        System.out.println("4. Filter products by category");
        System.out.println("5. Add new  product");
        System.out.println("6. Update product price / stock");
        System.out.println("7. Delete product");
        System.out.println("0. Exit");
        System.out.println();
        System.out.println(" -- -- -- -- -- -- -- -- --");
        System.out.println("Enter your choice (0-7)");
    }


    public static void  printError(String message){
        System.out.println("[ERROR] "+message);
    }
}
