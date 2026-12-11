package dao;

// Logging system
// log.warn()
// log.error()
// log.info();

// slf4j // logback

import config.DataSourceProvider;
import model.Product;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductDaoImpl implements ProductDao{

    private final DataSourceProvider dataSourceProvider;

    public ProductDaoImpl(DataSourceProvider dataSourceProvider) {
        this.dataSourceProvider = dataSourceProvider;
    }

    @Override
    public Product create(Product product) {
        // INSERT INTO products (sku,name,category,price, quantity, created_at, update_at)
        // values ("abc12","book","textbook", 200.11, 25, 2026/11/6 3:00:16, 2026/12/8 4:00)
        // (?,?,?,?,?,?,?)

        final String sql = """
                INSERT INTO products (sku, name, category, price,
                quantity, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try(Connection conn = dataSourceProvider.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)){

            LocalDateTime now = LocalDateTime.now();
            product.setCreatedAt(now);
            product.setUpdatedAt(now);
            ps.setString(1,product.getSku());
            ps.setString(2,product.getName());
            ps.setString(3,product.getCategory());
            ps.setBigDecimal(4,product.getPrice());
            ps.setInt(5,product.getQuantity());
            ps.setTimestamp(6, Timestamp.valueOf(now));
            ps.setTimestamp(7, Timestamp.valueOf(now));

            int affectedRows =    ps.executeUpdate();

            if(affectedRows == 0){
                throw new RuntimeException("Error inserting product");
            }

            try (ResultSet generatedKeys = ps.getGeneratedKeys()){
                if (generatedKeys.next()) {
           product.setId(generatedKeys.getLong(1));
                } else  {
                    throw new RuntimeException("Error retrieving id for product");
                }
            }

            return  product;

        } catch (SQLException e){
            System.out.println("Error inserting product"+e.getMessage());
            throw new RuntimeException(e);

        }

    }

    @Override
    public List<Product> findAll() {
        final String sql = "SELECT * FROM products ORDER BY id ASC";

        List<Product> productList = new ArrayList<>();



        try (Connection conn = dataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()){

            while (rs.next()) {
                productList.add(mapRowToProduct(rs));
            }

            return productList;

        }
        catch (SQLException e){
            throw new RuntimeException("Failed to fetch all products ",e);
        }

    }

    @Override
    public Optional<Product> findById(Long id) {

        final String sql = "SELECT * FROM products WHERE id = ?";
       try (Connection conn = dataSourceProvider.getConnection();
       PreparedStatement ps = conn.prepareStatement(sql)){
           ps.setLong(1, id);

           try(ResultSet rs = ps.executeQuery()){
               if(rs.next()){
                   return Optional.of(mapRowToProduct(rs));
               }
               return Optional.empty();
           }
       }catch (SQLException e){
           throw new RuntimeException("Error finding product by id " + id,e);
       }

    }

    @Override
    public Optional<Product> findBySku(String sku) {
        final String sql = "SELECT * FROM products WHERE sku = ?";

      try (Connection conn = dataSourceProvider.getConnection();
      PreparedStatement ps = conn.prepareStatement(sql)){
          ps.setString(1,sku);
          try(ResultSet rs = ps.executeQuery()){
              if(rs.next()){
                  return Optional.of(mapRowToProduct(rs));
              }
              return Optional.empty();
          }
      } catch (SQLException e) {
          throw new RuntimeException(
                  "Error finding product by sku " + sku + ": " + e.getMessage()
                          + " (SQLState " + e.getSQLState() + ")",
                  e);
      }
    }

    @Override
    public List<Product> findByCategory(String category) {
        return List.of();
    }

    @Override
    public List<Product> searchByName(String keyword) {
        return List.of();
    }

    @Override
    public boolean update(Product product) {
        return false;
    }

    @Override
    public boolean deleteById(Long id) {

        final String sql = "DELETE FROM products WHERE id = ?";


        try(Connection conn = dataSourceProvider.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setLong(1, id);

            return ps.executeUpdate() > 0; //

        }catch (SQLException e){
            throw new RuntimeException("Failed to delete product by id " + id,e);
        }
    }

    @Override
    public long count() {
        return 0;
    }

    @Override
    public void batchInsert(List<Product> products, Connection connection) {

    }

    private Product mapRowToProduct(ResultSet rs ) throws SQLException {
        Timestamp createdAt = rs.getTimestamp("created_at");
        Timestamp updatedAt = rs.getTimestamp("updated_at");

        return new  Product(rs.getLong("id"),
                rs.getString("sku"),
                rs.getString("name"),
                rs.getString("category"),
                rs.getBigDecimal("price"),
                rs.getInt("quantity"),
                createdAt != null ? createdAt.toLocalDateTime() : null,
                updatedAt != null ? updatedAt.toLocalDateTime() : null);
    }
}
