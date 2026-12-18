package dao;

import model.Product;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface ProductDao {

    /**
     * @param product model to persist
     * @return  persisted product with generated ID
     */

   Product create(Product product);


    /**
     * Retrieves all products ordered by ID
     *
     * @return list of all products
     */

    List<Product> findAll();

    Optional<Product> findById(Long id);

    Optional<Product> findBySku(String sku);


    List<Product> findByCategory(String category);


    List<Product> searchByName(String keyword);


    boolean update(Product product);


    boolean deleteById(Long id);


    long count();

    void batchInsert(List<Product> products, Connection connection);


}
