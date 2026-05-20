import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/collab_hub";
    private static final String USER = "root";
    private static final String PASSWORD = "root123"; // change if needed

    public static Connection getConnection() {

        Connection conn = null;

        try {
            // Load MySQL driver (safe for all IDEs)
            Class.forName("com.mysql.cj.jdbc.Driver");

            conn = DriverManager.getConnection(URL, USER, PASSWORD);

            System.out.println("✅ Connected to collab_hub Database!");

        } catch (ClassNotFoundException e) {
            System.out.println("❌ MySQL Driver not found!");
            e.printStackTrace();

        } catch (SQLException e) {
            System.out.println("❌ Database Connection Error!");
            e.printStackTrace();
        }

        return conn;
    }
}
