package loloserve.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * JDBC connection to MySQL database {@code bms} on localhost.
 * Path: LoloServe/src/loloserve/database/DbConnection.java
 */
public final class DbConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/bms?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private DbConnection() {
    }

    /**
     * Loads the MySQL driver and opens a new connection.
     *
     * @return open JDBC connection (caller must close)
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver not found. Add mysql-connector-j to classpath.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
