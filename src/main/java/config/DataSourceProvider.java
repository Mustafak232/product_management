package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DataSourceProvider {
    private final String url;
    private final String user;
    private final String password;

    public DataSourceProvider() {
        this(System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/product_db"),
                System.getenv().getOrDefault("DB_USER", "postgres"), System.getenv("DB_PASSWORD"));
    }

    public DataSourceProvider(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
