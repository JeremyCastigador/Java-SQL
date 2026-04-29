package loloserve.ui.resident;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import loloserve.model.Resident;
import loloserve.service.ResidentService;
import loloserve.ui.common.UiTheme;

/**
 * Add resident dialog. Path: LoloServe/src/loloserve/ui/resident/ResidentFormDialog.java
 */
public class ResidentFormDialog extends JDialog {

    private final JTextField fullName = new JTextField(20);
    private final JComboBox<String> gender = new JComboBox<>(new String[]{"Male", "Female"});
    private final JTextField birthdate = new JTextField(12);
    private final JComboBox<String> civilStatus = new JComboBox<>(new String[]{"Single", "Married", "Divorced", "Widowed"});
    private final JComboBox<String> residentStatus = new JComboBox<>(new String[]{"Active", "Move Out", "Deceased"});
    private final JTextField nationality = new JTextField(12);
    private final JTextArea address = new JTextArea(3, 20);
    private final JTextField contact = new JTextField(16);
    private final ResidentService service = new ResidentService();
    private final Resident editingResident;
    private boolean saved;

    public ResidentFormDialog(JFrame owner) {
        this(owner, null);
    }

    public ResidentFormDialog(JFrame owner, Resident existing) {
        super(owner, existing == null ? "Add resident" : "Update resident", true);
        this.editingResident = existing;
        setSize(500, 540);
        setLocationRelativeTo(owner);
        getContentPane().setBackground(UiTheme.BG);
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        root.setBackground(UiTheme.BG);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.anchor = GridBagConstraints.WEST;
        int y = 0;
        addRow(form, g, y++, "Full name", fullName);
        addRow(form, g, y++, "Gender", gender);
        addRow(form, g, y++, "Birthdate (yyyy-MM-dd)", birthdate);
        addRow(form, g, y++, "Civil status", civilStatus);
        if (existing != null) {
            addRow(form, g, y++, "Resident status", residentStatus);
        }
        addRow(form, g, y++, "Nationality", nationality);
        g.gridx = 0;
        g.gridy = y++;
        form.add(new JLabel("Address"), g);
        g.gridx = 1;
        g.fill = GridBagConstraints.BOTH;
        address.setLineWrap(true);
        address.setWrapStyleWord(true);
        address.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        form.add(new JScrollPane(address), g);
        g.fill = GridBagConstraints.NONE;
        addRow(form, g, y++, "Contact number (11 digits)", contact);

        UiTheme.styleTextField(fullName);
        gender.setFont(UiTheme.INPUT);
        UiTheme.styleTextField(birthdate);
        civilStatus.setFont(UiTheme.INPUT);
        residentStatus.setFont(UiTheme.INPUT);
        UiTheme.styleTextField(nationality);
        address.setFont(UiTheme.INPUT);
        UiTheme.styleTextField(contact);

        JButton ok = new JButton(existing == null ? "Save" : "Update");
        UiTheme.stylePrimaryButton(ok);
        ok.addActionListener(e -> save());

        root.add(form, BorderLayout.CENTER);
        root.add(ok, BorderLayout.SOUTH);
        add(root);

        if (existing != null) {
            fullName.setText(existing.getFullName());
            gender.setSelectedItem(existing.getGender());
            birthdate.setText(existing.getBirthdate() != null ? existing.getBirthdate().toString() : "");
            civilStatus.setSelectedItem(existing.getCivilStatus());
            residentStatus.setSelectedItem(existing.getResidentStatus());
            nationality.setText(existing.getNationality());
            address.setText(existing.getAddress());
            contact.setText(existing.getContactInfo());
        }
    }

    private static void addRow(JPanel form, GridBagConstraints g, int row, String label, javax.swing.JComponent field) {
        g.gridx = 0;
        g.gridy = row;
        g.gridwidth = 1;
        g.weightx = 0;
        form.add(new JLabel(label), g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, g);
        g.fill = GridBagConstraints.NONE;
    }

    private void save() {
        try {
            Resident r = editingResident != null ? editingResident : new Resident();
            r.setFullName(fullName.getText().trim());
            r.setGender((String) gender.getSelectedItem());
            r.setBirthdate(LocalDate.parse(birthdate.getText().trim()));
            r.setCivilStatus((String) civilStatus.getSelectedItem());
            if (editingResident == null) {
                r.setResidentStatus("Active");
            } else {
                r.setResidentStatus((String) residentStatus.getSelectedItem());
            }
            r.setNationality(nationality.getText().trim());
            r.setAddress(address.getText().trim());
            r.setContactInfo(contact.getText().trim());
            if (editingResident == null) {
                service.addResident(r);
            } else {
                service.updateResident(r);
            }
            saved = true;
            dispose();
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid birthdate. Use yyyy-MM-dd.", "Add resident", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Add resident", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
