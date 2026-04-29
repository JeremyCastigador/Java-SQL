package loloserve.model;

import java.time.LocalDate;

/**
 * Resident entity. Path: LoloServe/src/loloserve/model/Resident.java
 */
public class Resident {

    private int residentId;
    private String fullName;
    private String gender;
    private LocalDate birthdate;
    private String civilStatus;
    private String residentStatus;
    private String nationality;
    private String address;
    private String contactInfo;

    public Resident() {
    }

    public Resident(int residentId, String fullName, String gender, LocalDate birthdate,
                    String civilStatus, String nationality, String address, String contactInfo) {
        this.residentId = residentId;
        this.fullName = fullName;
        this.gender = gender;
        this.birthdate = birthdate;
        this.civilStatus = civilStatus;
        this.nationality = nationality;
        this.address = address;
        this.contactInfo = contactInfo;
    }

    public int getResidentId() {
        return residentId;
    }

    public void setResidentId(int residentId) {
        this.residentId = residentId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public LocalDate getBirthdate() {
        return birthdate;
    }

    public void setBirthdate(LocalDate birthdate) {
        this.birthdate = birthdate;
    }

    public String getCivilStatus() {
        return civilStatus;
    }

    public void setCivilStatus(String civilStatus) {
        this.civilStatus = civilStatus;
    }

    public String getNationality() {
        return nationality;
    }

    public String getResidentStatus() {
        return residentStatus;
    }

    public void setResidentStatus(String residentStatus) {
        this.residentStatus = residentStatus;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    @Override
    public String toString() {
        return fullName + " (RESIDENT_" + residentId + ")";
    }
}
