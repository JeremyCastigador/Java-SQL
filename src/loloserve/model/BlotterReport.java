package loloserve.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Blotter report. Path: LoloServe/src/loloserve/model/BlotterReport.java
 */
public class BlotterReport {

    private int blotterId;
    private int complainantResidentId;
    private String complainantName;
    private String respondentName;
    private String complaint;
    private String blotterStatus;
    private LocalDate incidentDateStart;
    private LocalDate incidentDateEnd;
    private LocalDateTime dateFiled;
    private int staffId;
    private String staffName;

    public BlotterReport() {
    }

    public int getBlotterId() {
        return blotterId;
    }

    public void setBlotterId(int blotterId) {
        this.blotterId = blotterId;
    }

    public int getComplainantResidentId() {
        return complainantResidentId;
    }

    public void setComplainantResidentId(int complainantResidentId) {
        this.complainantResidentId = complainantResidentId;
    }

    public String getComplainantName() {
        return complainantName;
    }

    public void setComplainantName(String complainantName) {
        this.complainantName = complainantName;
    }

    public String getRespondentName() {
        return respondentName;
    }

    public void setRespondentName(String respondentName) {
        this.respondentName = respondentName;
    }

    public String getComplaint() {
        return complaint;
    }

    public void setComplaint(String complaint) {
        this.complaint = complaint;
    }

    public String getBlotterStatus() {
        return blotterStatus;
    }

    public void setBlotterStatus(String blotterStatus) {
        this.blotterStatus = blotterStatus;
    }

    public LocalDate getIncidentDateStart() {
        return incidentDateStart;
    }

    public void setIncidentDateStart(LocalDate incidentDateStart) {
        this.incidentDateStart = incidentDateStart;
    }

    public LocalDate getIncidentDateEnd() {
        return incidentDateEnd;
    }

    public void setIncidentDateEnd(LocalDate incidentDateEnd) {
        this.incidentDateEnd = incidentDateEnd;
    }

    public LocalDateTime getDateFiled() {
        return dateFiled;
    }

    public void setDateFiled(LocalDateTime dateFiled) {
        this.dateFiled = dateFiled;
    }

    public int getStaffId() {
        return staffId;
    }

    public void setStaffId(int staffId) {
        this.staffId = staffId;
    }

    public String getStaffName() {
        return staffName;
    }

    public void setStaffName(String staffName) {
        this.staffName = staffName;
    }
}
