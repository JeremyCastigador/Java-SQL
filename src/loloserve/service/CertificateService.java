package loloserve.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import loloserve.dao.DocumentDao;
import loloserve.model.ResidentFilterCriteria;
import loloserve.model.DocumentTransaction;
import loloserve.model.DocumentType;

/** Path: LoloServe/src/loloserve/service/CertificateService.java */
public class CertificateService {

    private final DocumentDao dao = new DocumentDao();

    public List<DocumentType> listDocumentTypes() throws SQLException {
        return dao.findAllTypes();
    }

    public int issueCertificate(int residentId, int documentId, String reason, LocalDate dateIssued, int staffId) throws SQLException {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Reason / purpose is required");
        }
        if (dateIssued == null) {
            throw new IllegalArgumentException("Date of creation is required");
        }
        return dao.insertTransaction(residentId, documentId, reason.trim(), dateIssued, staffId);
    }

    public List<DocumentTransaction> listTransactions() throws SQLException {
        return dao.findAllTransactionsJoined();
    }

    public List<DocumentTransaction> searchTransactions(ResidentFilterCriteria criteria) throws SQLException {
        return dao.findAllTransactionsJoinedByResidentCriteria(criteria);
    }
}
