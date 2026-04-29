package loloserve.ui.blotter;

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

import loloserve.model.BlotterReport;
import loloserve.model.ResidentFilterCriteria;
import loloserve.model.Resident;
import loloserve.pdf.DraftDocumentPdfUtil;
import loloserve.pdf.PdfExportUtil;
import loloserve.service.BlotterService;
import loloserve.service.ResidentService;
import loloserve.session.SessionContext;
import loloserve.ui.common.TableFilterField;
import loloserve.ui.common.ResidentFilterDialog;
import loloserve.ui.common.UiTheme;

/**
 * Blotter reports. Path: LoloServe/src/loloserve/ui/blotter/BlotterPanel.java
 */
public class BlotterPanel extends JPanel {

    private final JFrame parent;
    private final ResidentService residentService = new ResidentService();
    private final BlotterService blotterService = new BlotterService();
    private TableFilterField quickFilter;
    private final JComboBox<Resident> complainantBox = new JComboBox<>();
    private final JComboBox<String> blotterStatusBox = new JComboBox<>(new String[]{"Ongoing", "Settled", "Dismissed"});
    private final JTextField respondent = new JTextField(20);
    private final JTextArea complaint = new JTextArea(3, 24);
    private final JTextField incidentStart = new JTextField(12);
    private final JTextField incidentEnd = new JTextField(12);
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Complainant", "Respondent", "Status", "Complaint", "Incident from", "Incident to", "Filed", "Staff"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public BlotterPanel(JFrame parent) {
        this.parent = parent;
        setLayout(new BorderLayout(8, 8));
        setOpaque(false);
        setBorder(new EmptyBorder(8, 8, 8, 8));

        JLabel title = new JLabel("Blotter");
        title.setFont(UiTheme.TITLE);
        title.setForeground(UiTheme.TEXT);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(true);
        form.setBackground(UiTheme.CARD);
        form.setBorder(UiTheme.titledBorder("New blotter report"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;
        g.gridy = 0;
        form.add(new JLabel("Complainant (resident)"), g);
        g.gridx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        complainantBox.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel lb = new JLabel(value == null ? "" : value.getFullName() + " (RESIDENT_" + value.getResidentId() + ")");
            lb.setOpaque(true);
            lb.setBackground(isSelected ? UiTheme.BG : UiTheme.CARD);
            lb.setForeground(UiTheme.TEXT);
            return lb;
        });
        form.add(complainantBox, g);
        g.gridx = 0;
        g.gridy++;
        g.weightx = 0;
        form.add(new JLabel("Accused / respondent name"), g);
        g.gridx = 1;
        g.weightx = 1;
        form.add(respondent, g);
        g.gridx = 0;
        g.gridy++;
        g.weightx = 0;
        form.add(new JLabel("Blotter status"), g);
        g.gridx = 1;
        g.weightx = 1;
        form.add(blotterStatusBox, g);
        g.gridx = 0;
        g.gridy++;
        g.weightx = 0;
        form.add(new JLabel("Complaint / reason"), g);
        g.gridx = 1;
        complaint.setLineWrap(true);
        form.add(new JScrollPane(complaint), g);
        g.gridx = 0;
        g.gridy++;
        form.add(new JLabel("Incident date from (yyyy-MM-dd)"), g);
        g.gridx = 1;
        form.add(incidentStart, g);
        g.gridx = 0;
        g.gridy++;
        form.add(new JLabel("Incident date to (optional)"), g);
        g.gridx = 1;
        form.add(incidentEnd, g);

        complainantBox.setFont(UiTheme.INPUT);
        blotterStatusBox.setFont(UiTheme.INPUT);
        UiTheme.styleTextField(respondent);
        complaint.setFont(UiTheme.INPUT);
        UiTheme.styleTextField(incidentStart);
        UiTheme.styleTextField(incidentEnd);

        JButton create = new JButton("Create blotter");
        UiTheme.stylePrimaryButton(create);
        create.addActionListener(e -> createBlotter());
        g.gridx = 1;
        g.gridy++;
        g.anchor = GridBagConstraints.EAST;
        form.add(create, g);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(title, BorderLayout.NORTH);
        north.add(form, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        JPanel listWrap = new JPanel(new BorderLayout(8, 8));
        listWrap.setOpaque(false);
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        JLabel hist = new JLabel("Blotter records");
        hist.setFont(UiTheme.SUB);
        hist.setForeground(UiTheme.TEXT);
        bar.add(hist, BorderLayout.WEST);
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
        pdf.addActionListener(e -> PdfExportUtil.exportFilteredTable(parent, table, "Blotter reports (filtered)"));
        tools.add(pdf);
        bar.add(tools, BorderLayout.EAST);
        listWrap.add(bar, BorderLayout.NORTH);
        table.setFillsViewportHeight(true);
        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(UiTheme.CARD);
        sp.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        listWrap.add(sp, BorderLayout.CENTER);
        add(listWrap, BorderLayout.CENTER);
    }

    public void refreshData() {
        try {
            complainantBox.removeAllItems();
            for (Resident r : residentService.listResidents()) {
                complainantBox.addItem(r);
            }
            model.setRowCount(0);
            for (BlotterReport b : blotterService.listBlotters()) {
                Vector<Object> row = new Vector<>();
                row.add("BLOTTER_" + b.getBlotterId());
                row.add(b.getComplainantName());
                row.add(b.getRespondentName());
                row.add(b.getBlotterStatus());
                row.add(b.getComplaint());
                row.add(b.getIncidentDateStart() != null ? b.getIncidentDateStart().toString() : "");
                row.add(b.getIncidentDateEnd() != null ? b.getIncidentDateEnd().toString() : "");
                row.add(b.getDateFiled() != null ? b.getDateFiled().toString() : "");
                row.add(b.getStaffName());
                model.addRow(row);
            }
            incidentStart.setText(LocalDate.now().toString());
            incidentEnd.setText("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(), "Blotter", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openFilterDialog() {
        ResidentFilterDialog d = new ResidentFilterDialog(parent, "Filter residents (blotter)",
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
            for (BlotterReport b : blotterService.searchBlotters(criteria)) {
                Vector<Object> row = new Vector<>();
                row.add("BLOTTER_" + b.getBlotterId());
                row.add(b.getComplainantName());
                row.add(b.getRespondentName());
                row.add(b.getBlotterStatus());
                row.add(b.getComplaint());
                row.add(b.getIncidentDateStart() != null ? b.getIncidentDateStart().toString() : "");
                row.add(b.getIncidentDateEnd() != null ? b.getIncidentDateEnd().toString() : "");
                row.add(b.getDateFiled() != null ? b.getDateFiled().toString() : "");
                row.add(b.getStaffName());
                model.addRow(row);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(), "Blotter", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void createBlotter() {
        Resident r = (Resident) complainantBox.getSelectedItem();
        if (r == null) {
            JOptionPane.showMessageDialog(parent, "Select complainant resident.", "Blotter", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            LocalDate start = LocalDate.parse(incidentStart.getText().trim());
            String endTxt = incidentEnd.getText().trim();
            LocalDate end = endTxt.isEmpty() ? null : LocalDate.parse(endTxt);
            int staffId = SessionContext.getCurrentStaff().getStaffId();

            String respondentName = respondent.getText();
            String complaintText = complaint.getText();
            String blotterStatus = (String) blotterStatusBox.getSelectedItem();
            String staffName = SessionContext.getCurrentStaff().getFullName();

            int blotterId = blotterService.createBlotter(r.getResidentId(), respondentName, complaintText, blotterStatus, start, end, staffId);

            try {
                DraftDocumentPdfUtil.exportBlotterDraft(parent, r, respondentName, complaintText, start, end, blotterId, staffName);
            } catch (Exception pdfEx) {
                JOptionPane.showMessageDialog(parent,
                        "Blotter recorded, but PDF export failed:\n" + pdfEx.getMessage(),
                        "Blotter",
                        JOptionPane.ERROR_MESSAGE);
                // Continue with UI refresh even if PDF fails.
            }

            respondent.setText("");
            complaint.setText("");
            refreshData();
            JOptionPane.showMessageDialog(parent, "Blotter saved.", "Blotter", JOptionPane.INFORMATION_MESSAGE);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(parent, "Invalid date. Use yyyy-MM-dd.", "Blotter", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(), "Blotter", JOptionPane.ERROR_MESSAGE);
        }
    }
}
