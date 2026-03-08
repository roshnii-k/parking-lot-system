import java.sql.Connection;

public class TestDBConnection {
    public static void main(String[] args) {
        System.out.println("TestDBConnection: attempting to open JDBC connection using db.properties...");
        try (Connection conn = DBConnection.getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("Connection successful! Database product: " + conn.getMetaData().getDatabaseProductName());
            } else {
                System.out.println("Connection returned null or closed connection.");
            }
        } catch (Exception e) {
            System.err.println("Failed to open JDBC connection: " + e.getMessage());
            System.err.println("If you see a driver/class not found error, download a JDBC driver (e.g., SQLite JDBC or MySQL Connector/J) and place the jar in the project folder, then run javac/java with -cp <jar>;.\nExample (PowerShell):");
            System.err.println("javac -cp .;sqlite-jdbc-<version>.jar src\\*.java && java -cp .;sqlite-jdbc-<version>.jar TestDBConnection");
        }
    }
}
