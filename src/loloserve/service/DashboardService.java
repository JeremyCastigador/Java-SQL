package loloserve.service;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import loloserve.dao.BlotterDao;
import loloserve.dao.DocumentDao;
import loloserve.dao.ResidentDao;

/** Aggregates dashboard metrics. Path: LoloServe/src/loloserve/service/DashboardService.java */
public class DashboardService {

    private static final List<String> DOC_ORDER = List.of(
            "Indigency",
            "Barangay clearance",
            "Residency",
            "No income",
            "Solo Parent",
            "Barangay Business Clearance",
            "Death",
            "Transfer"
    );

    private final ResidentDao residentDao = new ResidentDao();
    private final BlotterDao blotterDao = new BlotterDao();
    private final DocumentDao documentDao = new DocumentDao();

    public int residentCount() throws SQLException {
        return residentDao.countAll();
    }

    public List<String> newestResidentNames(int limit) throws SQLException {
        return residentDao.findNewestFullNames(limit);
    }

    public int blotterCount() throws SQLException {
        return blotterDao.countAll();
    }

    public int certificateTotal() throws SQLException {
        return documentDao.countTransactions();
    }

    /** Per-type counts; zeros for types with no rows yet. */
    public Map<String, Integer> certificateCountsByType() throws SQLException {
        Map<String, Integer> fromDb = documentDao.countByDocumentName();
        Map<String, Integer> out = new LinkedHashMap<>();
        for (String name : DOC_ORDER) {
            out.put(name, fromDb.getOrDefault(name, 0));
        }
        for (Map.Entry<String, Integer> e : fromDb.entrySet()) {
            if (!out.containsKey(e.getKey())) {
                out.put(e.getKey(), e.getValue());
            }
        }
        return out;
    }
}
