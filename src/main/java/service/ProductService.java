package service;

import config.DataSourceProvider;
import dao.ProductDao;
import model.Product;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ProductService {
    private final ProductDao dao;
    private final DataSourceProvider db;

    public ProductService(ProductDao dao, DataSourceProvider db) {
        this.dao = dao;
        this.db = db;
    }

    public Product addProduct(Product product) {
        validate(product);
        if (dao.findBySku(product.getSku()).isPresent()) {
            throw new IllegalArgumentException("SKU already exists.");
        }
        return dao.create(product);
    }

    public void addProducts(List<Product> products) {
        if (products == null || products.isEmpty()) throw new IllegalArgumentException("Enter at least one product.");
        products.forEach(this::validate);
        try (var conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try {
                dao.batchInsert(products, conn);
                conn.commit();
            } catch (RuntimeException | SQLException ex) {
                try {
                    conn.rollback();
                } catch (SQLException rollback) {
                    ex.addSuppressed(rollback);
                }
                throw ex;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not save batch.", ex);
        }
    }

    public List<Product> getAllProducts() {
        return dao.findAll();
    }

    public Optional<Product> findById(long id) {
        return dao.findById(id);
    }

    public Optional<Product> findBySku(String sku) {
        return dao.findBySku(required(sku, "SKU"));
    }

    public long countProducts() {
        return dao.count();
    }

    public boolean updatePriceAndStock(long id, java.math.BigDecimal price, int quantity) {
        Product product = findById(id).orElseThrow(() -> new IllegalArgumentException("Product not found."));
        product.setPrice(price);
        product.setQuantity(quantity);
        return updateProduct(product);
    }

    public List<Product> searchByName(String keyword) {
        return dao.searchByName(required(keyword, "Name"));
    }

    public List<Product> findByCategory(String category) {
        return dao.findByCategory(required(category, "Category"));
    }

    public boolean updateProduct(Product product) {
        validate(product);
        if (product.getId() == null || product.getId() <= 0) {
            throw new IllegalArgumentException("A valid product ID is required.");
        }
        return dao.update(product);
    }

    public boolean deleteProduct(long id) {
        return dao.deleteById(id);
    }

    private static String required(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required.");
        return value.strip();
    }

    private void validate(Product product) {
        if (product == null) throw new IllegalArgumentException("Product is required.");
        product.setSku(required(product.getSku(), "SKU"));
        product.setName(required(product.getName(), "Name"));
        product.setCategory(required(product.getCategory(), "Category"));
        var price = product.getPrice();
        if (price == null || price.signum() < 0 || price.stripTrailingZeros().scale() > 2
                || (long) price.precision() - price.scale() > 10) {
            throw new IllegalArgumentException("Enter a price from 0 to 9999999999.99 with at most two decimal places.");
        }
        if (product.getQuantity() < 0) throw new IllegalArgumentException("Stock cannot be negative.");
    }
}
