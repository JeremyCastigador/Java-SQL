package loloserve.model;

import java.util.Locale;

/**
 * Filters based on resident fields.
 * Used by Resident, Certification, and Blotter UIs.
 */
public class ResidentFilterCriteria {

    private final String residentIdText;
    private final String fullName;
    private final String gender;
    private final String birthdateText;
    private final String civilStatus;
    private final String nationality;
    private final String address;
    private final String contactInfo;

    public ResidentFilterCriteria(String residentIdText,
                                   String fullName,
                                   String gender,
                                   String birthdateText,
                                   String civilStatus,
                                   String nationality,
                                   String address,
                                   String contactInfo) {
        this.residentIdText = emptyToNull(residentIdText);
        this.fullName = emptyToNull(fullName);
        this.gender = emptyToNull(gender);
        this.birthdateText = emptyToNull(birthdateText);
        this.civilStatus = emptyToNull(civilStatus);
        this.nationality = emptyToNull(nationality);
        this.address = emptyToNull(address);
        this.contactInfo = emptyToNull(contactInfo);
    }

    private static String emptyToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    public Integer getResidentIdOrNull() {
        if (residentIdText == null) {
            return null;
        }
        String digits = residentIdText.replaceAll("\\D+", "");
        if (digits.isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public String getFullName() {
        return fullName;
    }

    public String getGender() {
        return gender;
    }

    public String getBirthdateText() {
        return birthdateText;
    }

    public String getCivilStatus() {
        return civilStatus;
    }

    public String getNationality() {
        return nationality;
    }

    public String getAddress() {
        return address;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    /**
     * Supports inputs like:
     * - "Month of October"
     * - "October"
     * - "Oct"
     */
    public Integer getBirthMonthOrNull() {
        if (birthdateText == null) {
            return null;
        }
        String lower = birthdateText.trim().toLowerCase(Locale.ENGLISH);
        if (lower.isEmpty()) {
            return null;
        }
        // Basic aliases so "Oct" and "October" both work.
        String[][] months = {
                {"january", "jan"},
                {"february", "feb"},
                {"march", "mar"},
                {"april", "apr"},
                {"may"},
                {"june", "jun"},
                {"july", "jul"},
                {"august", "aug"},
                {"september", "sep"},
                {"october", "oct"},
                {"november", "nov"},
                {"december", "dec"}
        };
        for (int i = 0; i < months.length; i++) {
            for (String alias : months[i]) {
                if (lower.contains(alias)) {
                    return i + 1; // MySQL MONTH() uses 1-12
                }
            }
        }
        return null;
    }
}

