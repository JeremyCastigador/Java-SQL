package loloserve.ui.common;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import loloserve.model.ResidentFilterCriteria;

/**
 * Advanced resident-based filtering dialog (8 fields + Apply/Reload).
 * Can be reused for Resident/Certification/Blotter tables.
 */
public class ResidentFilterDialog extends JDialog {

    private final JTextField tfResidentId = new JTextField(12);
    private final JTextField tfFullName = new JTextField(18);
    private final JComboBox<String> cbGender = new JComboBox<>(new String[]{"", "Male", "Female"});
    private final JTextField tfBirthdate = new JTextField(18);
    private final JTextField tfCivilStatus = new JTextField(16);
    private final JTextField tfNationality = new JTextField(16);
    private final JTextField tfAddress = new JTextField(18);
    private final JTextField tfContact = new JTextField(18);

    private final Consumer<ResidentFilterCriteria> onApply;
    private final Runnable onReload;

    public ResidentFilterDialog(JFrame owner,
                                 String title,
                                 Consumer<ResidentFilterCriteria> onApply,
                                 Runnable onReload) {
        super(owner, title, true);
        this.onApply = onApply;
        this.onReload = onReload;

        setSize(750, 380);
        setLocationRelativeTo(owner);
        getContentPane().setBackground(UiTheme.BG);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setOpaque(false);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(true);
        form.setBackground(UiTheme.CARD);
        form.setBorder(UiTheme.titledBorder("Filter residents"));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;
        int y = 0;

        addRow(form, g, y++, "Resident ID", tfResidentId);
        addRow(form, g, y++, "Full name", tfFullName);
        addRow(form, g, y++, "Gender", cbGender);
        addRow(form, g, y++, "Birthdate (yyyy-MM-dd or Month)", tfBirthdate);
        addRow(form, g, y++, "Civil status", tfCivilStatus);
        addRow(form, g, y++, "Nationality", tfNationality);
        addRow(form, g, y++, "Address", tfAddress);
        addRow(form, g, y++, "Contact number", tfContact);

        UiTheme.styleTextField(tfResidentId);
        UiTheme.styleTextField(tfFullName);
        cbGender.setFont(UiTheme.INPUT);
        UiTheme.styleTextField(tfBirthdate);
        UiTheme.styleTextField(tfCivilStatus);
        UiTheme.styleTextField(tfNationality);
        UiTheme.styleTextField(tfAddress);
        UiTheme.styleTextField(tfContact);

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);

        JButton apply = new JButton("Apply filter");
        UiTheme.stylePrimaryButton(apply);
        apply.addActionListener(e -> {
            ResidentFilterCriteria c = new ResidentFilterCriteria(
                    tfResidentId.getText(),
                    tfFullName.getText(),
                    (String) cbGender.getSelectedItem(),
                    tfBirthdate.getText(),
                    tfCivilStatus.getText(),
                    tfNationality.getText(),
                    tfAddress.getText(),
                    tfContact.getText()
            );
            onApply.accept(c);
            dispose();
        });

        JButton reload = new JButton("Reload");
        UiTheme.styleOutlineButton(reload);
        reload.addActionListener(e -> {
            tfResidentId.setText("");
            tfFullName.setText("");
            cbGender.setSelectedIndex(0);
            tfBirthdate.setText("");
            tfCivilStatus.setText("");
            tfNationality.setText("");
            tfAddress.setText("");
            tfContact.setText("");
            onReload.run();
            dispose();
        });

        buttons.add(reload);
        buttons.add(apply);

        root.add(form, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        add(root);
    }

    private static void addRow(JPanel form, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridy = row;
        g.gridx = 0;
        g.weightx = 0;
        g.fill = GridBagConstraints.NONE;
        form.add(new JLabel(label), g);

        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, g);
    }
}

