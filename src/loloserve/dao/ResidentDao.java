package loloserve.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import loloserve.database.DbConnection;
import loloserve.model.ResidentFilterCriteria;
import loloserve.model.Resident;

/**
 * Data access for residents. Path: LoloServe/src/loloserve/dao/ResidentDao.java
 */
public class ResidentDao {

    public int insert(Resident r) throws SQLException {
        String sql = """
            INSERT INTO residentdetails (full_name, gender, birthdate, civil_status, resident_status, nationality, address, contact_info)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)""";
        try (Connection c = DbConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.getFullName());
            ps.setString(2, r.getGender());
            ps.setDate(3, Date.valueOf(r.getBirthdate()));
            ps.setString(4, r.getCivilStatus());
            ps.setString(5, r.getResidentStatus());
            ps.setString(6, r.getNationality());
            ps.setString(7, r.getAddress());
            ps.setString(8, r.getContactInfo());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("No generated key for resident");
    }

    public List<Resident> findAll() throws SQLException {
        List<Resident> list = new ArrayList<>();
        String sql = "SELECT resident_id, full_name, gender, birthdate, civil_status, resident_status, nationality, address, contact_info FROM residentdetails ORDER BY full_name";
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public void update(Resident r) throws SQLException {
        String sql = """
            UPDATE residentdetails
            SET full_name = ?, gender = ?, birthdate = ?, civil_status = ?, resident_status = ?, nationality = ?, address = ?, contact_info = ?
            WHERE resident_id = ?""";
        try (Connection c = DbConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.getFullName());
            ps.setString(2, r.getGender());
            ps.setDate(3, Date.valueOf(r.getBirthdate()));
            ps.setString(4, r.getCivilStatus());
            ps.setString(5, r.getResidentStatus());
            ps.setString(6, r.getNationality());
            ps.setString(7, r.getAddress());
            ps.setString(8, r.getContactInfo());
            ps.setInt(9, r.getResidentId());
            ps.executeUpdate();
        }
    }

    public List<Resident> searchByCriteria(ResidentFilterCriteria c) throws SQLException {
        if (c == null) {
            return findAll();
        }

        StringBuilder sql = new StringBuilder(
                "SELECT resident_id, full_name, gender, birthdate, civil_status, resident_status, nationality, address, contact_info " +
                        "FROM residentdetails r WHERE 1=1");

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

        sql.append(" ORDER BY full_name");

        List<Resident> list = new ArrayList<>();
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

    public List<String> findNewestFullNames(int limit) throws SQLException {
        List<String> names = new ArrayList<>();
        String sql = "SELECT full_name FROM residentdetails ORDER BY date_registered DESC, resident_id DESC LIMIT ?";
        try (Connection c = DbConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    names.add(rs.getString("full_name"));
                }
            }
        }
        return names;
    }

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM residentdetails";
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public Resident findById(int id) throws SQLException {
        String sql = "SELECT resident_id, full_name, gender, birthdate, civil_status, resident_status, nationality, address, contact_info FROM residentdetails WHERE resident_id = ?";
        try (Connection c = DbConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    private static Resident mapRow(ResultSet rs) throws SQLException {
        Date bd = rs.getDate("birthdate");
        LocalDate birth = bd != null ? bd.toLocalDate() : null;
        Resident r = new Resident();
        r.setResidentId(rs.getInt("resident_id"));
        r.setFullName(rs.getString("full_name"));
        r.setGender(rs.getString("gender"));
        r.setBirthdate(birth);
        r.setCivilStatus(rs.getString("civil_status"));
        r.setResidentStatus(rs.getString("resident_status"));
        r.setNationality(rs.getString("nationality"));
        r.setAddress(rs.getString("address"));
        r.setContactInfo(rs.getString("contact_info"));
        return r;
    }
}
