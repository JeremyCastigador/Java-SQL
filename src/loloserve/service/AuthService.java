package loloserve.service;

import java.sql.SQLException;

import loloserve.dao.StaffDao;
import loloserve.model.Staff;

/**
 * Login and staff registration. Path: LoloServe/src/loloserve/service/AuthService.java
 */
public class AuthService {

    private final StaffDao staffDao = new StaffDao();

    public Staff login(String username, String password) throws SQLException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            return null;
        }
        return staffDao.findByUsernameAndPassword(username.trim(), password);
    }

    public void registerStaff(Staff staff, String password) throws SQLException {
        if (staff.getUsername() == null || staff.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username required");
        }
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters");
        }
        if (staffDao.existsUsername(staff.getUsername().trim())) {
            throw new IllegalStateException("Username already taken");
        }
        staffDao.insert(staff, password);
    }
}
