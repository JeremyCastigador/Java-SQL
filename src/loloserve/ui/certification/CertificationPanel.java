package loloserve.ui.certification;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import loloserve.model.DocumentTransaction;
import loloserve.model.DocumentType;
import loloserve.model.Resident;
import loloserve.pdf.DraftDocumentPdfUtil;
import loloserve.pdf.PdfExportUtil;
import loloserve.service.CertificateService;
import loloserve.service.ResidentService;
import loloserve.session.SessionContext;
import loloserve.model.ResidentFilterCriteria;
import loloserve.ui.common.TableFilterField;
import loloserve.ui.common.ResidentFilterDialog;
import loloserve.ui.common.UiTheme;

/**
 * Issue certificates using stored resident data + reason and date.
 * Path: LoloServe/src/loloserve/ui/certification/CertificationPanel.java
 */
public class CertificationPanel extends JPanel {

    private final JFrame parent;
    private final ResidentService residentService = new ResidentService();
    private final CertificateService certService = new CertificateService();
    private TableFilterField quickFilter;
    private final JComboBox<Resident> residentBox = new JComboBox<>();
    private final JComboBox<DocumentType> docBox = new JComboBox<>();
    private final JTextArea reason = new JTextArea(3, 24);
    private final JTextField dateIssued = new JTextField(12);
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Resident", "Document", "Reason", "Date issued", "Staff"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public CertificationPanel(JFrame parent) {
        this.parent = parent;
        setLayout(new BorderLayout(8, 8));
        setOpaque(false);
        setBorder(new EmptyBorder(8, 8, 8, 8));

        JLabel title = new JLabel("Certifications");
        title.setFont(UiTheme.TITLE);
        title.setForeground(UiTheme.TEXT);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(true);
        form.setBackground(UiTheme.CARD);
        form.setBorder(UiTheme.titledBorder("Create certificate"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;
        g.gridy = 0;
        form.add(new JLabel("Resident"), g);
        g.gridx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        residentBox.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel lb = new JLabel(value == null ? "" : value.getFullName() + " (RESIDENT_" + value.getResidentId() + ")");
            lb.setOpaque(true);
            lb.setBackground(isSelected ? UiTheme.BG : UiTheme.CARD);
            lb.setForeground(UiTheme.TEXT);
            return lb;
        });
        form.add(residentBox, g);
        g.gridx = 0;
        g.gridy++;
        g.weightx = 0;
        form.add(new JLabel("Document type"), g);
        g.gridx = 1;
        g.weightx = 1;
        form.add(docBox, g);
        g.gridx = 0;
        g.gridy++;
        g.weightx = 0;
        form.add(new JLabel("Reason / purpose"), g);
        g.gridx = 1;
        reason.setLineWrap(true);
        form.add(new JScrollPane(reason), g);
        g.gridx = 0;
        g.gridy++;
        form.add(new JLabel("Date of creation (yyyy-MM-dd)"), g);
        g.gridx = 1;
        form.add(dateIssued, g);

        residentBox.setFont(UiTheme.INPUT);
        docBox.setFont(UiTheme.INPUT);
        reason.setFont(UiTheme.INPUT);
        UiTheme.styleTextField(dateIssued);

        JButton issue = new JButton("Issue certificate");
        UiTheme.stylePrimaryButton(issue);
        issue.addActionListener(e -> issueCert());
        g.gridx = 1;
        g.gridy++;
        g.anchor = GridBagConstraints.EAST;
        form.add(issue, g);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(title, BorderLayout.NORTH);
        north.add(form, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        JPanel listWrap = new JPanel(new BorderLayout(8, 8));
        listWrap.setOpaque(false);
        JPanel bottomTitle = new JPanel(new BorderLayout(8, 8));
        bottomTitle.setOpaque(false);
        JLabel hist = new JLabel("Issued certificates");
        hist.setFont(UiTheme.SUB);
        hist.setForeground(UiTheme.TEXT);
        bottomTitle.add(hist, BorderLayout.WEST);
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tools.setOpaque(false);
        JLabel fl = new JLabel("Filter:");
        fl.setFont(UiTheme.SUB);
        tools.add(fl);
        TableFilterField.installSorter(table, model);
        quickFilter = new TableFilterField(table);
        quickFilter.setColumns(22);
        UiTheme.styleTextField(quickFilter);
        tools.add(quickFilter);

        JButton advancedFilter = new JButton("Advanced filter");
        UiTheme.styleOutlineButton(advancedFilter);
        advancedFilter.addActionListener(e -> openFilterDialog());
        tools.add(advancedFilter);
        JButton pdf = new JButton("Export table to PDF");
        UiTheme.styleOutlineButton(pdf);
        pdf.addActionListener(e -> PdfExportUtil.exportFilteredTable(parent, table, "Certifications (filtered)"));
        tools.add(pdf);
        bottomTitle.add(tools, BorderLayout.EAST);
        listWrap.add(bottomTitle, BorderLayout.NORTH);

        table.setRowHeight(28);
        table.setFillsViewportHeight(true);
        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(UiTheme.CARD);
        sp.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        listWrap.add(sp, BorderLayout.CENTER);
        add(listWrap, BorderLayout.CENTER);
    }

    public void refreshData() {
        try {
            residentBox.removeAllItems();
            for (Resident r : residentService.listResidents()) {
                residentBox.addItem(r);
            }
            docBox.removeAllItems();
            for (DocumentType d : certService.listDocumentTypes()) {
                docBox.addItem(d);
            }
            model.setRowCount(0);
            for (DocumentTransaction t : certService.listTransactions()) {
                Vector<Object> row = new Vector<>();
                row.add("CERTIFICATE_" + t.getTransactionId());
                row.add(t.getResidentName());
                row.add(t.getDocumentName());
                row.add(t.getReason());
                row.add(t.getDateIssued() != null ? t.getDateIssued().toString() : "");
                row.add(t.getStaffName());
                model.addRow(row);
            }
            dateIssued.setText(LocalDate.now().toString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(), "Certification", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openFilterDialog() {
        ResidentFilterDialog d = new ResidentFilterDialog(parent, "Filter residents (certifications)",
                this::applyResidentFilter,
                this::reloadAll);
        d.setVisible(true);
    }

    private void reloadAll() {
        if (quickFilter != null) {
            quickFilter.setText("");
        }
        refreshData();
    }

    private void applyResidentFilter(ResidentFilterCriteria criteria) {
        try {
            if (quickFilter != null) {
                quickFilter.setText("");
            }
            model.setRowCount(0);
            for (DocumentTransaction t : certService.searchTransactions(criteria)) {
                Vector<Object> row = new Vector<>();
                row.add("CERTIFICATE_" + t.getTransactionId());
                row.add(t.getResidentName());
                row.add(t.getDocumentName());
                row.add(t.getReason());
                row.add(t.getDateIssued() != null ? t.getDateIssued().toString() : "");
                row.add(t.getStaffName());
                model.addRow(row);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(), "Certification", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void issueCert() {
        Resident r = (Resident) residentBox.getSelectedItem();
        DocumentType d = (DocumentType) docBox.getSelectedItem();
        if (r == null || d == null) {
            JOptionPane.showMessageDialog(parent, "Select resident and document type.", "Certification", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            LocalDate dt = LocalDate.parse(dateIssued.getText().trim());
            int staffId = SessionContext.getCurrentStaff().getStaffId();
            String purpose = reason.getText();
            String staffName = SessionContext.getCurrentStaff().getFullName();
            int certificateId = certService.issueCertificate(r.getResidentId(), d.getDocumentId(), purpose, dt, staffId);

            try {
                DraftDocumentPdfUtil.exportCertificateDraft(parent, r, d, purpose, dt, staffName, certificateId);
            } catch (Exception pdfEx) {
                JOptionPane.showMessageDialog(parent,
                        "Certificate recorded, but PDF export failed:\n" + pdfEx.getMessage(),
                        "Certification",
                        JOptionPane.ERROR_MESSAGE);
                // Continue with UI refresh even if PDF fails.
            }

            reason.setText("");
            refreshData();
            JOptionPane.showMessageDialog(parent, "Certificate recorded.", "Certification", JOptionPane.INFORMATION_MESSAGE);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(parent, "Invalid date. Use yyyy-MM-dd.", "Certification", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(), "Certification", JOptionPane.ERROR_MESSAGE);
        }
    }
}
