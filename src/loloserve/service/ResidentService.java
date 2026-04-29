package loloserve.service;

import java.sql.SQLException;
import java.util.List;

import loloserve.dao.ResidentDao;
import loloserve.model.Resident;
import loloserve.model.ResidentFilterCriteria;

/** Path: LoloServe/src/loloserve/service/ResidentService.java */
public class ResidentService {

    private final ResidentDao dao = new ResidentDao();

    public int addResident(Resident r) throws SQLException {
        validate(r);
        return dao.insert(r);
    }

    public void updateResident(Resident r) throws SQLException {
        validate(r);
        if (r.getResidentId() <= 0) {
            throw new IllegalArgumentException("Resident ID is required for update");
        }
        dao.update(r);
    }

    public List<Resident> listResidents() throws SQLException {
        return dao.findAll();
    }

    public List<Resident> searchResidents(ResidentFilterCriteria criteria) throws SQLException {
        return dao.searchByCriteria(criteria);
    }

    public Resident getById(int id) throws SQLException {
        return dao.findById(id);
    }

    private static void validate(Resident r) {
        if (r.getFullName() == null || r.getFullName().isBlank()) {
            throw new IllegalArgumentException("Full name required");
        }
        if (r.getBirthdate() == null) {
            throw new IllegalArgumentException("Birthdate required");
        }
        if (r.getResidentStatus() == null || r.getResidentStatus().isBlank()) {
            throw new IllegalArgumentException("Resident status required");
        }
        String contact = r.getContactInfo() != null ? r.getContactInfo().trim() : "";
        if (!contact.matches("^\\d{11}$")) {
            throw new IllegalArgumentException("Contact number must be exactly 11 digits (example: 09463231727)");
        }
    }
}
