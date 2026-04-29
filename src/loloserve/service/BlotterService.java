package loloserve.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import loloserve.dao.BlotterDao;
import loloserve.model.BlotterReport;
import loloserve.model.ResidentFilterCriteria;

/** Path: LoloServe/src/loloserve/service/BlotterService.java */
public class BlotterService {

    private final BlotterDao dao = new BlotterDao();

    public int createBlotter(int complainantResidentId, String respondentName, String complaint, String blotterStatus,
                            LocalDate incidentStart, LocalDate incidentEnd, int staffId) throws SQLException {
        if (respondentName == null || respondentName.isBlank()) {
            throw new IllegalArgumentException("Respondent name required");
        }
        if (complaint == null || complaint.isBlank()) {
            throw new IllegalArgumentException("Complaint / reason required");
        }
        if (blotterStatus == null || blotterStatus.isBlank()) {
            throw new IllegalArgumentException("Blotter status required");
        }
        if (incidentStart == null) {
            throw new IllegalArgumentException("Incident date required");
        }
        return dao.insert(complainantResidentId, respondentName.trim(), complaint.trim(), blotterStatus.trim(),
                incidentStart, incidentEnd, staffId);
    }

    public List<BlotterReport> listBlotters() throws SQLException {
        return dao.findAllJoined();
    }

    public List<BlotterReport> searchBlotters(ResidentFilterCriteria criteria) throws SQLException {
        return dao.findAllJoinedByResidentCriteria(criteria);
    }
}
