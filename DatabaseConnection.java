package com.mycompany.libyanheritageproject;

import java.security.Security;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Manages JDBC connections to the Microsoft SQL Server database (LibyanHeritageDB).
 *
 * @author Student 03463
 */
public class DatabaseConnection {

    private static final String URL =
            "jdbc:sqlserver://127.0.0.1:1433;databaseName=LibyanHeritageDB;encrypt=false;trustServerCertificate=true;";
    private static final String USER = "sa";
    private static final String PASSWORD = "123456";

    static {
        enableLegacyTlsIfNeeded();
    }

    /**
     * Prevents instantiation of this utility class.
     */
    private DatabaseConnection() {
    }

    /**
     * Allows TLS 1.0/1.1 negotiation when connecting to older local SQL Server Express instances.
     */
    private static void enableLegacyTlsIfNeeded() {
        String disabled = Security.getProperty("jdk.tls.disabledAlgorithms");
        if (disabled != null) {
            disabled = disabled.replace("TLSv1.1,", "")
                               .replace("TLSv1,", "")
                               .replace("TLSv1.1", "")
                               .replace("TLSv1", "");
            Security.setProperty("jdk.tls.disabledAlgorithms", disabled);
        }
    }

    /**
     * Opens and returns a JDBC connection to SQL Server.
     *
     * @return active SQL Connection
     * @throws SQLException if the server cannot be reached or authentication fails
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Checks whether the application can currently connect to the database.
     *
     * @return true if connection succeeds, false otherwise
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
