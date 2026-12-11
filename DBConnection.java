import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // EDIT these three to match your local MySQL setup
    private static final String URL = "jdbc:mysql://localhost:3306/placementfit";
    private static final String USER = "root";
    private static final String PASSWORD = System.getenv("DB_PASSWORD");

    public static Connection getConnection() throws SQLException {
        // In modern JDBC (4.0+) you usually don't even need Class.forName() -
        // it's auto-loaded. But older interview answers still mention it, so know both:
        // Class.forName("com.mysql.cj.jdbc.Driver"); // optional in newer JDBC versions
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
