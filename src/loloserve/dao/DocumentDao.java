package loloserve.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import loloserve.database.DbConnection;
import loloserve.model.ResidentFilterCriteria;
import loloserve.model.DocumentTransaction;
import loloserve.model.DocumentType;

/**
 * Certificates / documents. Path: LoloServe/src/loloserve/dao/DocumentDao.java
 */
public class DocumentDao {

    public List<DocumentType> findAllTypes() throws SQLException {
        List<DocumentType> list = new ArrayList<>();
        String sql = """
            SELECT document_id, document_name
            FROM documentdetails
            WHERE LOWER(document_name) <> 'good moral character'
            ORDER BY document_name""";
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new DocumentType(rs.getInt("document_id"), rs.getString("document_name")));
            }
        }
        return list;
    }

    public int insertTransaction(int residentId, int documentId, String reason, LocalDate dateIssued, int staffId) throws SQLException {
        String sql = """
            INSERT INTO documenttransaction (resident_id, document_id, reason, date_issued, staff_id)
            VALUES (?, ?, ?, ?, ?)""";
        try (Connection c = DbConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, residentId);
            ps.setInt(2, documentId);
            ps.setString(3, reason);
            ps.setDate(4, Date.valueOf(dateIssued));
            ps.setInt(5, staffId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("No generated key for document transaction");
    }

    public List<DocumentTransaction> findAllTransactionsJoined() throws SQLException {
        List<DocumentTransaction> list = new ArrayList<>();
        String sql = """
            SELECT t.transaction_id, t.resident_id, r.full_name AS resident_name, t.document_id, d.document_name,
                   t.reason, t.date_issued, t.staff_id, s.full_name AS staff_name
            FROM documenttransaction t
            JOIN residentdetails r ON r.resident_id = t.resident_id
            JOIN documentdetails d ON d.document_id = t.document_id
            JOIN staffdetails s ON s.staff_id = t.staff_id
            ORDER BY t.date_created DESC""";
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapTransaction(rs));
            }
        }
        return list;
    }

    public List<DocumentTransaction> findAllTransactionsJoinedByResidentCriteria(ResidentFilterCriteria c) throws SQLException {
        if (c == null) {
            return findAllTransactionsJoined();
        }

        StringBuilder sql = new StringBuilder(
                "SELECT t.transaction_id, t.resident_id, r.full_name AS resident_name, t.document_id, d.document_name, " +
                        "t.reason, t.date_issued, t.staff_id, s.full_name AS staff_name " +
                        "FROM documenttransaction t " +
                        "JOIN residentdetails r ON r.resident_id = t.resident_id " +
                        "JOIN documentdetails d ON d.document_id = t.document_id " +
                        "JOIN staffdetails s ON s.staff_id = t.staff_id " +
                        "WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        Integer id = c.getResidentIdOrNull();
        if (id != null) {
            sql.append(" AND r.resident_id = ?");
            params.add(id);
        }
        if (c.getFullName() != null) {
            sql.append(" AND r.full_name LIKE ?");
            params.add("%" + c.getFullName() + "%");
        }
        if (c.getGender() != null) {
            sql.append(" AND UPPER(r.gender) = UPPER(?)");
            params.add(c.getGender());
        }

        Integer birthMonth = c.getBirthMonthOrNull();
        if (birthMonth != null) {
            sql.append(" AND MONTH(r.birthdate) = ?");
            params.add(birthMonth);
        } else if (c.getBirthdateText() != null) {
            sql.append(" AND DATE_FORMAT(r.birthdate, '%Y-%m-%d') LIKE ?");
            params.add("%" + c.getBirthdateText() + "%");
        }

        if (c.getCivilStatus() != null) {
            sql.append(" AND r.civil_status LIKE ?");
            params.add("%" + c.getCivilStatus() + "%");
        }
        if (c.getNationality() != null) {
            sql.append(" AND r.nationality LIKE ?");
            params.add("%" + c.getNationality() + "%");
        }
        if (c.getAddress() != null) {
            sql.append(" AND r.address LIKE ?");
            params.add("%" + c.getAddress() + "%");
        }
        if (c.getContactInfo() != null) {
            sql.append(" AND r.contact_info LIKE ?");
            params.add("%" + c.getContactInfo() + "%");
        }

        sql.append(" ORDER BY t.date_created DESC");

        List<DocumentTransaction> list = new ArrayList<>();
        try (Connection cdb = DbConnection.getConnection();
             PreparedStatement ps = cdb.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapTransaction(rs));
                }
            }
        }
        return list;
    }

    public int countTransactions() throws SQLException {
        String sql = "SELECT COUNT(*) FROM documenttransaction";
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    /** Count per document type name (stable order by known labels). */
    public Map<String, Integer> countByDocumentName() throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = """
            SELECT d.document_name, COUNT(*) AS cnt
            FROM documenttransaction t
            JOIN documentdetails d ON d.document_id = t.document_id
            GROUP BY d.document_id, d.document_name
            ORDER BY d.document_name""";
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("document_name"), rs.getInt("cnt"));
            }
        }
        return map;
    }

    private static DocumentTransaction mapTransaction(ResultSet rs) throws SQLException {
        DocumentTransaction t = new DocumentTransaction();
        t.setTransactionId(rs.getInt("transaction_id"));
        t.setResidentId(rs.getInt("resident_id"));
        t.setResidentName(rs.getString("resident_name"));
        t.setDocumentId(rs.getInt("document_id"));
        t.setDocumentName(rs.getString("document_name"));
        t.setReason(rs.getString("reason"));
        Date d = rs.getDate("date_issued");
        if (d != null) {
            t.setDateIssued(d.toLocalDate());
        }
        t.setStaffId(rs.getInt("staff_id"));
        t.setStaffName(rs.getString("staff_name"));
        return t;
    }
}
