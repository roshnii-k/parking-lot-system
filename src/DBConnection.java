
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Simple JDBC connection helper that reads settings from project
 * `db.properties`.
 *
 * db.properties example: # JDBC driver class (optional) driver=org.sqlite.JDBC
 * # JDBC URL url=jdbc:sqlite:parking_lot.db # username (optional) user= #
 * password (optional) password=
 */
public class DBConnection {

    private static final String PROPS_FILE = "db.properties";
    private static Properties props = null;

    private static void loadProperties() throws IOException {
        if (props != null) {
            return;
        }
        props = new Properties();
        File f = new File(PROPS_FILE);
        if (f.exists()) {
            try (FileInputStream fis = new FileInputStream(f)) {
                props.load(fis);
            }
        } else {
            // Use sensible defaults (embedded SQLite file in project folder)
            props.setProperty("url", "jdbc:sqlite:parking_lot.db");
        }
    }

    public static Connection getConnection() throws SQLException, IOException {
        loadProperties();
        String driver = props.getProperty("driver");
        String url = props.getProperty("url");
        String user = props.getProperty("user");
        String password = props.getProperty("password");

        if (driver != null && !driver.trim().isEmpty()) {
            try {
                Class.forName(driver.trim());
            } catch (ClassNotFoundException e) {
                // Let DriverManager try without explicit registration
                System.err.println("JDBC driver not found on classpath: " + driver);
            }
        }

        if (user == null) {
            user = "";
        }
        if (password == null) {
            password = "";
        }

        if (user.isEmpty() && password.isEmpty()) {
            return DriverManager.getConnection(url);
        }
        return DriverManager.getConnection(url, user, password);
    }
}
