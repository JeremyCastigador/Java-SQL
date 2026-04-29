package loloserve.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import loloserve.database.DbConnection;
import loloserve.model.ResidentFilterCriteria;
import loloserve.model.BlotterReport;

/**
 * Blotter reports. Path: LoloServe/src/loloserve/dao/BlotterDao.java
 */
public class BlotterDao {

    public int insert(int complainantResidentId, String respondentName, String complaint, String blotterStatus,
                     LocalDate incidentStart, LocalDate incidentEnd, int staffId) throws SQLException {
        String sql = """
            INSERT INTO blotterdetails (complainant_resident_id, respondent_name, complaint, blotter_status, incident_date_start, incident_date_end, staff_id)
            VALUES (?, ?, ?, ?, ?, ?, ?)""";
        try (Connection c = DbConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, complainantResidentId);
            ps.setString(2, respondentName);
            ps.setString(3, complaint);
            ps.setString(4, blotterStatus);
            ps.setDate(5, Date.valueOf(incidentStart));
            if (incidentEnd != null) {
                ps.setDate(6, Date.valueOf(incidentEnd));
            } else {
                ps.setNull(6, java.sql.Types.DATE);
            }
            ps.setInt(7, staffId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("No generated key for blotter");
    }

    public List<BlotterReport> findAllJoined() throws SQLException {
        List<BlotterReport> list = new ArrayList<>();
        String sql = """
            SELECT b.blotter_id, b.complainant_resident_id, r.full_name AS complainant_name, b.respondent_name,
                   b.complaint, b.blotter_status, b.incident_date_start, b.incident_date_end, b.date_filed, b.staff_id, s.full_name AS staff_name
            FROM blotterdetails b
            JOIN residentdetails r ON r.resident_id = b.complainant_resident_id
            JOIN staffdetails s ON s.staff_id = b.staff_id
            ORDER BY b.date_filed DESC""";
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<BlotterReport> findAllJoinedByResidentCriteria(ResidentFilterCriteria c) throws SQLException {
        if (c == null) {
            return findAllJoined();
        }

        StringBuilder sql = new StringBuilder(
                "SELECT b.blotter_id, b.complainant_resident_id, r.full_name AS complainant_name, b.respondent_name, " +
                        "b.complaint, b.blotter_status, b.incident_date_start, b.incident_date_end, b.date_filed, b.staff_id, s.full_name AS staff_name " +
                        "FROM blotterdetails b " +
                        "JOIN residentdetails r ON r.resident_id = b.complainant_resident_id " +
                        "JOIN staffdetails s ON s.staff_id = b.staff_id " +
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

        sql.append(" ORDER BY b.date_filed DESC");

        List<BlotterReport> list = new ArrayList<>();
        try (Connection cdb = DbConnection.getConnection();
             PreparedStatement ps = cdb.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM blotterdetails";
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    private static BlotterReport mapRow(ResultSet rs) throws SQLException {
        BlotterReport b = new BlotterReport();
        b.setBlotterId(rs.getInt("blotter_id"));
        b.setComplainantResidentId(rs.getInt("complainant_resident_id"));
        b.setComplainantName(rs.getString("complainant_name"));
        b.setRespondentName(rs.getString("respondent_name"));
        b.setComplaint(rs.getString("complaint"));
        b.setBlotterStatus(rs.getString("blotter_status"));
        Date s = rs.getDate("incident_date_start");
        if (s != null) {
            b.setIncidentDateStart(s.toLocalDate());
        }
        Date e = rs.getDate("incident_date_end");
        if (e != null) {
            b.setIncidentDateEnd(e.toLocalDate());
        }
        Timestamp tf = rs.getTimestamp("date_filed");
        if (tf != null) {
            b.setDateFiled(tf.toLocalDateTime());
        }
        b.setStaffId(rs.getInt("staff_id"));
        b.setStaffName(rs.getString("staff_name"));
        return b;
    }
}
