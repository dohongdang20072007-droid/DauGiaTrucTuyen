package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton cấu hình kết nối database.
 */
public class DatabaseConfig {

    private static DatabaseConfig instance;

    private final String url;
    private final String username;
    private final String password;

    private DatabaseConfig() {
        this.url      = System.getProperty("db.url",      "jdbc:mysql://localhost:3306/auction_db?useSSL=false&serverTimezone=UTC");
        this.username = System.getProperty("db.username", "root");
        this.password = System.getProperty("db.password", "password");
    }

    public static synchronized DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Driver not found", e);
        }
        return DriverManager.getConnection(url, username, password);
    }
}

