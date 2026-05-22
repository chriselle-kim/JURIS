import java.sql.*;

public class DBConfig {
    private static final String DB_HOST = "localhost";
    private static final String DB_PORT = "3306";
    private static final String DB_NAME = "finals";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    private static final String URL =
        "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME +
        "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private static Connection connection = null;

    private DatabaseConfig() {}

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, DB_USER, DB_PASS);
            }
        } catch (ClassNotFoundException e) {
            System.err.println("[DB ERROR] MySQL JDBC driver not found. Add mysql-connector-j.jar to classpath.");
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Cannot connect: " + e.getMessage());
        }
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException ignored) {}
    }

    public static boolean testConnection() {
        Connection c = getConnection();
        if (c != null) {
            System.out.println("[DB] Connected to: " + DB_NAME + " @ " + DB_HOST);
            return true;
        }
        return false;
    }
}