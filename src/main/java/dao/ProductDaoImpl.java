package dao;

import config.DataSourceProvider;
import model.Product;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductDaoImpl implements ProductDao {
    private static final String INSERT = """
            INSERT INTO products (sku, name, category, price, quantity, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
            """;
    private final DataSourceProvider db;

    public ProductDaoImpl(DataSourceProvider db) {
        this.db = db;
    }

    private static void bind(PreparedStatement ps, Product product) throws SQLException {
        ps.setString(1, product.getSku());
        ps.setString(2, product.getName());
        ps.setString(3, product.getCategory());
        ps.setBigDecimal(4, product.getPrice());
        ps.setInt(5, product.getQuantity());
    }

    private static IllegalStateException failure(SQLException ex) {
        String message = "23505".equals(ex.getSQLState()) ? "SKU already exists."
                : "Database error (" + ex.getSQLState() + "). Check connection and schema.";
        return new IllegalStateException(message, ex);
    }

    @Override
    public Product create(Product product) {
        try (var conn = db.getConnection();
             var ps = conn.prepareStatement(INSERT, new String[]{"id", "created_at", "updated_at"})) {
            bind(ps, product);
            ps.executeUpdate();
            try (var keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Missing generated ID");
                product.setId(keys.getLong(1));
                product.setCreatedAt(keys.getObject(2, LocalDateTime.class));
                product.setUpdatedAt(keys.getObject(3, LocalDateTime.class));
                return product;
            }
        } catch (SQLException ex) {
            throw failure(ex);
        }
    }

    @Override
    public void batchInsert(List<Product> products, Connection connection) {
        try (var ps = connection.prepareStatement(INSERT)) {
            for (Product product : products) {
                bind(ps, product);
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException ex) {
            throw failure(ex);
        }
    }

    private List<Product> query(String sql, Object... parameters) {
        try (var conn = db.getConnection(); var ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) {
                ps.setObject(i + 1, parameters[i]);
            }
            try (var rs = ps.executeQuery()) {
                List<Product> products = new ArrayList<>();
                while (rs.next()) {
                    products.add(new Product(rs.getLong("id"), rs.getString("sku"),
                            rs.getString("name"), rs.getString("category"), rs.getBigDecimal("price"),
                            rs.getInt("quantity"), rs.getObject("created_at", LocalDateTime.class),
                            rs.getObject("updated_at", LocalDateTime.class)));
                }
                return products;
            }
        } catch (SQLException ex) {
            throw failure(ex);
        }
    }

    @Override
    public List<Product> findAll() {
        return query("SELECT * FROM products ORDER BY id");
    }

    @Override
    public Optional<Product> findById(Long id) {
        return query("SELECT * FROM products WHERE id = ?", id).stream().findFirst();
    }

    @Override
    public Optional<Product> findBySku(String sku) {
        return query("SELECT * FROM products WHERE sku = ?", sku).stream().findFirst();
    }

    @Override
    public List<Product> findByCategory(String category) {
        return query("SELECT * FROM products WHERE lower(category) = lower(?) ORDER BY id", category);
    }

    @Override
    public List<Product> searchByName(String keyword) {
        return query("SELECT * FROM products WHERE position(lower(?) in lower(name)) > 0 ORDER BY id", keyword);
    }

    @Override
    public boolean update(Product product) {
        String sql = """
                UPDATE products SET sku=?, name=?, category=?, price=?, quantity=?, updated_at=CURRENT_TIMESTAMP
                WHERE id=?
                """;
        try (var conn = db.getConnection(); var ps = conn.prepareStatement(sql)) {
            bind(ps, product);
            ps.setLong(6, product.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw failure(ex);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        try (var conn = db.getConnection(); var ps = conn.prepareStatement("DELETE FROM products WHERE id=?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw failure(ex);
        }
    }

    @Override
    public long count() {
        try (var conn = db.getConnection(); var ps = conn.prepareStatement("SELECT count(*) FROM products");
             var rs = ps.executeQuery()) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException ex) {
            throw failure(ex);
        }
    }
}
