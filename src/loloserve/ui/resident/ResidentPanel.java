package loloserve.ui.resident;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import loloserve.model.Resident;
import loloserve.model.ResidentFilterCriteria;
import loloserve.pdf.PdfExportUtil;
import loloserve.service.ResidentService;
import loloserve.ui.common.TableFilterField;
import loloserve.ui.common.ResidentFilterDialog;
import loloserve.ui.common.UiTheme;

/**
 * Resident list, filter, add, PDF export (filtered rows).
 * Path: LoloServe/src/loloserve/ui/resident/ResidentPanel.java
 */
public class ResidentPanel extends JPanel {

    private final JFrame parent;
    private final ResidentService service = new ResidentService();
    private List<Resident> currentRows = new ArrayList<>();
    private TableFilterField quickFilter;
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Full name", "Gender", "Birthdate", "Civil status", "Resident status", "Nationality", "Address", "Contact"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public ResidentPanel(JFrame parent) {
        this.parent = parent;
        setLayout(new BorderLayout(8, 8));
        setOpaque(false);
        setBorder(new EmptyBorder(8, 8, 8, 8));

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setOpaque(false);
        JLabel title = new JLabel("Residents");
        title.setFont(UiTheme.TITLE);
        title.setForeground(UiTheme.TEXT);
        top.add(title, BorderLayout.WEST);

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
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
        JButton add = new JButton("Add resident");
        UiTheme.stylePrimaryButton(add);
        add.addActionListener(e -> openAdd());
        JButton update = new JButton("Update resident");
        UiTheme.styleOutlineButton(update);
        update.addActionListener(e -> openUpdate());
        JButton pdf = new JButton("Export table to PDF");
        UiTheme.styleOutlineButton(pdf);
        pdf.addActionListener(e -> PdfExportUtil.exportFilteredTable(parent, table, "Residents (filtered)"));
        tools.add(add);
        tools.add(update);
        tools.add(pdf);
        top.add(tools, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        table.setFillsViewportHeight(true);
        table.setRowHeight(28);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int viewRow = table.rowAtPoint(e.getPoint());
                int viewCol = table.columnAtPoint(e.getPoint());
                if (viewRow >= 0 && viewCol == 1) { // Full name column
                    showResidentDetails(viewRow);
                }
            }
        });
        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(UiTheme.CARD);
        sp.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        add(sp, BorderLayout.CENTER);
    }

    public void refreshData() {
        try {
            model.setRowCount(0);
            currentRows = service.listResidents();
            for (Resident r : currentRows) {
                Vector<Object> row = new Vector<>();
                row.add("RESIDENT_" + r.getResidentId());
                row.add(r.getFullName());
                row.add(r.getGender());
                row.add(r.getBirthdate() != null ? r.getBirthdate().toString() : "");
                row.add(r.getCivilStatus());
                row.add(r.getResidentStatus());
                row.add(r.getNationality());
                row.add(r.getAddress());
                row.add(r.getContactInfo());
                model.addRow(row);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent,
                    "Could not load residents from the database.\n\n"
                    + "Check: database name is bms, table is residentdetails, "
                    + "and column names match the app (full_name, birthdate, etc.).\n\n"
                    + ex.getMessage(),
                    "Residents",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openFilterDialog() {
        ResidentFilterDialog d = new ResidentFilterDialog(parent, "Filter residents",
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
            currentRows = service.searchResidents(criteria);
            for (Resident r : currentRows) {
                Vector<Object> row = new Vector<>();
                row.add("RESIDENT_" + r.getResidentId());
                row.add(r.getFullName());
                row.add(r.getGender());
                row.add(r.getBirthdate() != null ? r.getBirthdate().toString() : "");
                row.add(r.getCivilStatus());
                row.add(r.getResidentStatus());
                row.add(r.getNationality());
                row.add(r.getAddress());
                row.add(r.getContactInfo());
                model.addRow(row);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent,
                    ex.getMessage(),
                    "Residents",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openAdd() {
        ResidentFormDialog d = new ResidentFormDialog(parent);
        d.setVisible(true);
        if (d.isSaved()) {
            refreshData();
        }
    }

    private void openUpdate() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(parent, "Select a resident to update.", "Residents", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= currentRows.size()) {
            return;
        }
        Resident selected = currentRows.get(modelRow);
        ResidentFormDialog d = new ResidentFormDialog(parent, selected);
        d.setVisible(true);
        if (d.isSaved()) {
            refreshData();
        }
    }

    private void showResidentDetails(int viewRow) {
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= currentRows.size()) {
            return;
        }
        Resident r = currentRows.get(modelRow);
        String msg = """
                ID: RESIDENT_%d
                Full name: %s
                Gender: %s
                Birthdate: %s
                Civil status: %s
                Resident status: %s
                Nationality: %s
                Address: %s
                Contact: %s
                """.formatted(
                r.getResidentId(),
                safe(r.getFullName()),
                safe(r.getGender()),
                r.getBirthdate() != null ? r.getBirthdate().toString() : "",
                safe(r.getCivilStatus()),
                safe(r.getResidentStatus()),
                safe(r.getNationality()),
                safe(r.getAddress()),
                safe(r.getContactInfo())
        );
        JOptionPane.showMessageDialog(parent, msg, "Resident details", JOptionPane.INFORMATION_MESSAGE);
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }
}
