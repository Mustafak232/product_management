package service;

import config.DataSourceProvider;
import dao.ProductDao;
import model.Product;

import java.math.BigDecimal;

// business rules , validation
public class ProductService {

    private final ProductDao productDao;

    private final DataSourceProvider dataSourceProvider;

    public ProductService(ProductDao productDao, DataSourceProvider dataSourceProvider) {
        this.productDao = productDao;
        this.dataSourceProvider = dataSourceProvider;
    }


    public Product addProduct(Product product) {
        // validation
        validateProduct(product);
        // check if this product sku is not exists

        if(productDao.findBySku(product.getSku()).isPresent()){
            throw new IllegalArgumentException("Product already exists");
        }
        // productDao.create()

        return productDao.create(product);
    }



    private void validateProduct(Product product) {

        if(product== null){
            throw new IllegalArgumentException("Product cannot be null");
        }

        if(product.getSku()==null ||product.getSku().trim().isEmpty() ) {
            throw new IllegalArgumentException("Product sku cannot be empty");
        }

        if(product.getName()==null || product.getName().trim().isEmpty() ) {
            throw new IllegalArgumentException("Product name cannot be empty");
        }

        if(product.getCategory()==null || product.getCategory().trim().isEmpty() ) {
            throw new IllegalArgumentException("Product category cannot be empty");
        }

        if(product.getPrice()== null || product.getPrice().compareTo(BigDecimal.ZERO)<0){
            throw new IllegalArgumentException("Product price cannot be negative");
        }
        if(product.getQuantity()< 0){
            throw new IllegalArgumentException("Product quantity cannot be negative");
        }
    }
}
