package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionManager {
    private static final String URL = System.getenv("DB_URL");
    private static final String USER = System.getenv("DB_USER");
    private static final String PASSWORD = System.getenv("DB_PASSWORD");

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e){
            throw new RuntimeException("PostgreSQL driver not found. Check pom.xml!");
        }
    }

    private ConnectionManager() {
    }

    public static Connection open() throws SQLException{
        return DriverManager.getConnection(URL,USER,PASSWORD);
    }
}
