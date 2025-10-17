
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBManager {
    private static DBManager instance;
    private Connection conn;
    private static boolean testMode = false;

    public static void setTestMode(boolean mode) {
        DBManager.testMode = mode;
    }

    private DBManager() throws SQLException {
        if (testMode) {
            conn = DriverManager.getConnection("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1", "sa", "");
        } else {
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3307/new_schema?useSSL=false&serverTimezone=UTC", "root", "password");
        }
        conn.setAutoCommit(true);
    }

    public static DBManager getInstance() throws SQLException {

        if (instance == null) instance = new DBManager();
        return instance;
    }

    public Connection getConnection(){
        return conn;
    }

    public static void reset() throws SQLException {
        if (instance != null && instance.conn != null && !instance.conn.isClosed()) {
            instance.conn.close();
        }
        instance = null;
    }
}