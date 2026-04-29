package loloserve.service;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import loloserve.database.DbConnection;

/**
 * SQL dump backup via JDBC (no mysqldump required).
 * Path: LoloServe/src/loloserve/service/BackupService.java
 */
public class BackupService {

    private static final String MAIN_DB = "bms";

    private static final String[] TABLES = {
            "residentdetails",
            "staffdetails",
            "documentdetails",
            "documenttransaction",
            "blotterdetails"
    };

    /**
     * Creates a backup database named bmsN (e.g. bms1, bms2...) and copies all app tables into it.
     *
     * @return created backup database name
     */
    public String createBackupDatabase() throws SQLException {
        String backupDb = determineNextBackupDbName();
        try (Connection c = DbConnection.getConnection(); Statement st = c.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + backupDb + "`");

            // Create tables in dependency order so foreign keys can reference already-created tables.
            for (String table : TABLES) {
                st.executeUpdate("DROP TABLE IF EXISTS `" + backupDb + "`.`" + table + "`");
                st.executeUpdate("CREATE TABLE `" + backupDb + "`.`" + table + "` LIKE `" + MAIN_DB + "`.`" + table + "`");
            }

            st.executeUpdate("SET FOREIGN_KEY_CHECKS=0");
            for (String table : TABLES) {
                st.executeUpdate("INSERT INTO `" + backupDb + "`.`" + table + "` SELECT * FROM `" + MAIN_DB + "`.`" + table + "`");
            }
            st.executeUpdate("SET FOREIGN_KEY_CHECKS=1");
        }
        return backupDb;
    }

    public List<String> listBackupDatabases() throws SQLException {
        List<String> out = new ArrayList<>();
        try (Connection c = DbConnection.getConnection(); Statement st = c.createStatement()) {
            try (ResultSet rs = st.executeQuery("SHOW DATABASES LIKE 'bms%'")) {
                while (rs.next()) {
                    String name = rs.getString(1);
                    if (name != null && name.matches("^bms\\d+$")) {
                        out.add(name);
                    }
                }
            }
        }
        out.sort(String::compareTo);
        return out;
    }

    public void restoreMainFromDatabase(String backupDb) throws SQLException {
        if (backupDb == null || !backupDb.matches("^bms\\d+$")) {
            throw new IllegalArgumentException("Invalid backup database: " + backupDb);
        }

        try (Connection c = DbConnection.getConnection(); Statement st = c.createStatement()) {
            st.executeUpdate("SET FOREIGN_KEY_CHECKS=0");
            for (String table : TABLES) {
                st.executeUpdate("DELETE FROM `" + MAIN_DB + "`.`" + table + "`");
            }
            for (String table : TABLES) {
                st.executeUpdate("INSERT INTO `" + MAIN_DB + "`.`" + table + "` SELECT * FROM `" + backupDb + "`.`" + table + "`");
            }
            st.executeUpdate("SET FOREIGN_KEY_CHECKS=1");
        }
    }

    private String determineNextBackupDbName() throws SQLException {
        int max = 0;
        try (Connection c = DbConnection.getConnection(); Statement st = c.createStatement()) {
            try (ResultSet rs = st.executeQuery("SHOW DATABASES LIKE 'bms%'")) {
                while (rs.next()) {
                    String name = rs.getString(1);
                    if (name != null && name.matches("^bms\\d+$")) {
                        String digits = name.substring("bms".length());
                        try {
                            max = Math.max(max, Integer.parseInt(digits));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
            }
        }
        return "bms" + (max + 1);
    }

    public void backupToFile(Path targetFile) throws SQLException, IOException {
        try (Connection c = DbConnection.getConnection();
             BufferedWriter w = Files.newBufferedWriter(targetFile, StandardCharsets.UTF_8)) {
            w.write("-- LoloServe backup ");
            w.write(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            w.newLine();
            w.write("SET FOREIGN_KEY_CHECKS=0;");
            w.newLine();
            for (String table : TABLES) {
                dumpTable(c, w, table);
            }
            w.write("SET FOREIGN_KEY_CHECKS=1;");
            w.newLine();
        }
    }

    private static void dumpTable(Connection c, BufferedWriter w, String table) throws SQLException, IOException {
        w.write("\n-- Table `");
        w.write(table);
        w.write("`\n");
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM `" + table + "`")) {
            ResultSetMetaData md = rs.getMetaData();
            int cols = md.getColumnCount();
            while (rs.next()) {
                w.write("INSERT INTO `");
                w.write(table);
                w.write("` (");
                for (int i = 1; i <= cols; i++) {
                    if (i > 1) {
                        w.write(", ");
                    }
                    w.write("`");
                    w.write(md.getColumnLabel(i));
                    w.write("`");
                }
                w.write(") VALUES (");
                for (int i = 1; i <= cols; i++) {
                    if (i > 1) {
                        w.write(", ");
                    }
                    w.write(sqlLiteral(rs.getObject(i), md.getColumnType(i)));
                }
                w.write(");");
                w.newLine();
            }
        }
    }

    private static String sqlLiteral(Object val, int sqlType) {
        if (val == null) {
            return "NULL";
        }
        if (val instanceof Number) {
            return val.toString();
        }
        if (val instanceof java.sql.Timestamp ts) {
            return "'" + ts.toString().replace("'", "''") + "'";
        }
        if (val instanceof java.sql.Date d) {
            return "'" + d.toString() + "'";
        }
        if (val instanceof java.sql.Time t) {
            return "'" + t.toString() + "'";
        }
        if (val instanceof byte[] bytes) {
            return "0x" + hex(bytes);
        }
        String s = val.toString().replace("\\", "\\\\").replace("'", "''");
        return "'" + s + "'";
    }

    private static String hex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
