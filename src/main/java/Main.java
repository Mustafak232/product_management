import config.DataSourceProvider;
import dao.ProductDao;
import dao.ProductDaoImpl;
import service.ProductService;
import ui.ProductController;
import java.util.Scanner;



public class Main {


    public static void main(String[] args) {


DataSourceProvider dataSourceProvider = new DataSourceProvider();
        ProductDao productDao = new ProductDaoImpl(dataSourceProvider);
        ProductService productService = new ProductService(productDao,dataSourceProvider);
        System.out.println("Welcome to the product service");
     try ( Scanner scanner = new Scanner(System.in)){
             ProductController controller = new ProductController(productService,scanner);
             controller.start();

     } catch (Exception e) {
         System.out.println(e.getMessage());
     }
    }
}
