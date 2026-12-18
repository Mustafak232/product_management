import config.DataSourceProvider;
import dao.ProductDaoImpl;
import service.ProductService;
import ui.ProductController;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        var db = new DataSourceProvider();
        var service = new ProductService(new ProductDaoImpl(db), db);
        try (var scanner = new Scanner(System.in)) {
            new ProductController(service, scanner).start();
        }
    }
}
