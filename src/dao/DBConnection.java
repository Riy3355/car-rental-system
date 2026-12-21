package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * PostgreSQL JDBC connection helper.
 * Reads connection settings from environment variables:
 *   DB_URL, DB_USER, DB_PASSWORD
 */
public final class DBConnection {

    private static final String URL      = env("DB_URL", "jdbc:postgresql://localhost:5432/car_rental");
    private static final String USER     = env("DB_USER", "postgres");
    private static final String PASSWORD = env("DB_PASSWORD", "");

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(
                "PostgreSQL JDBC driver not found. Add postgresql-xx.jar to the classpath.");
        }
    }

    private DBConnection() { }

    /** Returns a new JDBC connection; close it using try-with-resources. */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static String env(String key, String defaultValue) {
        String v = System.getenv(key);
        return (v == null || v.isEmpty()) ? defaultValue : v;
    }
}
