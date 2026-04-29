package loloserve.model;

/**
 * Certificate / document type. Path: LoloServe/src/loloserve/model/DocumentType.java
 */
public class DocumentType {

    private int documentId;
    private String documentName;

    public DocumentType() {
    }

    public DocumentType(int documentId, String documentName) {
        this.documentId = documentId;
        this.documentName = documentName;
    }

    public int getDocumentId() {
        return documentId;
    }

    public void setDocumentId(int documentId) {
        this.documentId = documentId;
    }

    public String getDocumentName() {
        return documentName;
    }

    public void setDocumentName(String documentName) {
        this.documentName = documentName;
    }

    @Override
    public String toString() {
        return documentName;
    }
}
