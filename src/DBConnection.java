import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:postgresql://localhost:5432/eticketing_db";
    private static final String USER = "eticket_user";
    private static final String PASSWORD = "parola123";

    private static Connection connection;

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("org.postgresql.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                connection.setAutoCommit(true); // 👈 adaugă asta
            }
        } catch (SQLException | ClassNotFoundException e) {
            System.out.println("Eroare la conectare: " + e.getMessage());
        }
        return connection;
    }
}