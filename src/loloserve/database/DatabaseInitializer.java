package loloserve.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Creates tables and seeds document types if missing.
 * Path: LoloServe/src/loloserve/database/DatabaseInitializer.java
 */
public final class DatabaseInitializer {

    private static final String[] DOCUMENT_NAMES = {
            "Indigency",
            "Barangay clearance",
            "Residency",
            "No income",
            "Solo Parent",
            "Barangay Business Clearance",
            "Death",
            "Transfer"
    };

    private DatabaseInitializer() {
    }

    public static void ensureSchema() throws SQLException {
        ensureDatabaseExists();
        try (Connection c = DbConnection.getConnection(); Statement st = c.createStatement()) {
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS residentdetails (
                    resident_id INT AUTO_INCREMENT PRIMARY KEY,
                    full_name VARCHAR(200) NOT NULL,
                    gender VARCHAR(20) NOT NULL,
                    birthdate DATE NOT NULL,
                    civil_status VARCHAR(50) NOT NULL,
                    resident_status VARCHAR(20) NOT NULL DEFAULT 'Active',
                    nationality VARCHAR(100) NOT NULL,
                    address TEXT NOT NULL,
                    contact_info VARCHAR(150) NOT NULL,
                    date_registered TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )""");
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS staffdetails (
                    staff_id INT AUTO_INCREMENT PRIMARY KEY,
                    full_name VARCHAR(200) NOT NULL,
                    role VARCHAR(100) NOT NULL,
                    contact_info VARCHAR(150) NOT NULL,
                    username VARCHAR(80) NOT NULL UNIQUE,
                    password_hash VARCHAR(128) NOT NULL,
                    date_registered TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )""");
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS documentdetails (
                    document_id INT AUTO_INCREMENT PRIMARY KEY,
                    document_name VARCHAR(120) NOT NULL UNIQUE
                )""");
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS documenttransaction (
                    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
                    resident_id INT NOT NULL,
                    document_id INT NOT NULL,
                    reason TEXT,
                    date_issued DATE NOT NULL,
                    staff_id INT NOT NULL,
                    date_created TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (resident_id) REFERENCES residentdetails(resident_id),
                    FOREIGN KEY (document_id) REFERENCES documentdetails(document_id),
                    FOREIGN KEY (staff_id) REFERENCES staffdetails(staff_id)
                )""");
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS blotterdetails (
                    blotter_id INT AUTO_INCREMENT PRIMARY KEY,
                    complainant_resident_id INT NOT NULL,
                    respondent_name VARCHAR(200) NOT NULL,
                    complaint TEXT NOT NULL,
                    blotter_status VARCHAR(20) NOT NULL DEFAULT 'Ongoing',
                    incident_date_start DATE NOT NULL,
                    incident_date_end DATE,
                    date_filed TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    staff_id INT NOT NULL,
                    FOREIGN KEY (complainant_resident_id) REFERENCES residentdetails(resident_id),
                    FOREIGN KEY (staff_id) REFERENCES staffdetails(staff_id)
                )""");
        }
        try (Connection c = DbConnection.getConnection()) {
            migrateDocumentDetailsColumnIfNeeded(c);
            ensureStatusColumns(c);
        }
        seedDocuments();
    }

    /**
     * Older/manual schemas often use a different column name. The app requires {@code document_name}.
     * {@code CREATE TABLE IF NOT EXISTS} does not alter existing tables, so we fix the column here.
     */
    private static void migrateDocumentDetailsColumnIfNeeded(Connection c) throws SQLException {
        if (!tableExists(c, "documentdetails") || columnExists(c, "documentdetails", "document_name")) {
            return;
        }
        try (Statement st = c.createStatement()) {
            if (columnExists(c, "documentdetails", "name")) {
                st.executeUpdate("ALTER TABLE documentdetails CHANGE COLUMN `name` `document_name` VARCHAR(120) NOT NULL");
                return;
            }
            if (columnExists(c, "documentdetails", "document_type")) {
                st.executeUpdate("ALTER TABLE documentdetails CHANGE COLUMN `document_type` `document_name` VARCHAR(120) NOT NULL");
                return;
            }
            if (columnExists(c, "documentdetails", "doc_name")) {
                st.executeUpdate("ALTER TABLE documentdetails CHANGE COLUMN `doc_name` `document_name` VARCHAR(120) NOT NULL");
                return;
            }
            if (columnExists(c, "documentdetails", "type")) {
                st.executeUpdate("ALTER TABLE documentdetails CHANGE COLUMN `type` `document_name` VARCHAR(120) NOT NULL");
                return;
            }
            st.executeUpdate("ALTER TABLE documentdetails ADD COLUMN `document_name` VARCHAR(120) NULL");
        }
    }

    private static boolean tableExists(Connection c, String table) throws SQLException {
        String sql = """
            SELECT COUNT(*) FROM information_schema.tables
            WHERE table_schema = DATABASE() AND table_name = ?""";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, table);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private static boolean columnExists(Connection c, String table, String column) throws SQLException {
        String sql = """
            SELECT COUNT(*) FROM information_schema.columns
            WHERE table_schema = DATABASE() AND table_name = ? AND column_name = ?""";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, table);
            ps.setString(2, column);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private static void ensureStatusColumns(Connection c) throws SQLException {
        try (Statement st = c.createStatement()) {
            if (!columnExists(c, "residentdetails", "resident_status")) {
                st.executeUpdate("ALTER TABLE residentdetails ADD COLUMN `resident_status` VARCHAR(20) NOT NULL DEFAULT 'Active'");
            }
            if (!columnExists(c, "blotterdetails", "blotter_status")) {
                st.executeUpdate("ALTER TABLE blotterdetails ADD COLUMN `blotter_status` VARCHAR(20) NOT NULL DEFAULT 'Ongoing'");
            }
        }
    }

    /** Creates database {@code bms} if it does not exist (connects without default schema). */
    private static void ensureDatabaseExists() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver not found.", e);
        }
        String url = "jdbc:mysql://localhost:3306/?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
        try (Connection c = DriverManager.getConnection(url, "root", "");
             Statement st = c.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS bms");
        }
    }

    private static void seedDocuments() throws SQLException {
        String sql = "INSERT IGNORE INTO documentdetails (document_name) VALUES (?)";
        try (Connection c = DbConnection.getConnection();
             var ps = c.prepareStatement(sql)) {
            for (String name : DOCUMENT_NAMES) {
                ps.setString(1, name);
                ps.executeUpdate();
            }
        }
    }
}
