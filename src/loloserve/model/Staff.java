package loloserve.model;

/**
 * Staff entity. Path: LoloServe/src/loloserve/model/Staff.java
 */
public class Staff {

    private int staffId;
    private String fullName;
    private String role;
    private String contactInfo;
    private String username;
    /** Plain password only used during registration; not loaded from DB after login. */
    private String plainPassword;

    public Staff() {
    }

    public Staff(int staffId, String fullName, String role, String contactInfo, String username) {
        this.staffId = staffId;
        this.fullName = fullName;
        this.role = role;
        this.contactInfo = contactInfo;
        this.username = username;
    }

    public int getStaffId() {
        return staffId;
    }

    public void setStaffId(int staffId) {
        this.staffId = staffId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPlainPassword() {
        return plainPassword;
    }

    public void setPlainPassword(String plainPassword) {
        this.plainPassword = plainPassword;
    }
}
