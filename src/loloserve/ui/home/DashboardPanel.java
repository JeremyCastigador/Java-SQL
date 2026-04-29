package loloserve.ui.home;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

import loloserve.service.BackupService;
import loloserve.service.DashboardService;
import loloserve.ui.common.UiTheme;

/**
 * Dashboard metrics and backup. Path: LoloServe/src/loloserve/ui/home/DashboardPanel.java
 */
public class DashboardPanel extends JPanel {

    private final JFrame parent;
    private final DashboardService dashService = new DashboardService();
    private final BackupService backupService = new BackupService();
    private final JLabel lblResidents = statLabel("0");
    private final JLabel lblBlotters = statLabel("0");
    private final JLabel lblCertsTotal = statLabel("0");
    private final JPanel certGrid = new JPanel(new GridLayout(0, 3, 8, 8));
    private final JList<String> newestList = new JList<>();

    public DashboardPanel(JFrame parent) {
        this.parent = parent;
        setLayout(new BorderLayout(12, 12));
        setOpaque(false);
        setBorder(new EmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("Home — Dashboard");
        title.setFont(UiTheme.TITLE);
        title.setForeground(UiTheme.TEXT);

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        topRow.setOpaque(false);
        topRow.add(title);
        JButton backup = new JButton("Backup (create bmsN)");
        UiTheme.stylePrimaryButton(backup);
        backup.addActionListener(e -> runBackup());
        topRow.add(backup);

        JButton restore = new JButton("Restore (from bmsN)");
        UiTheme.styleOutlineButton(restore);
        restore.addActionListener(e -> runRestore());
        topRow.add(restore);

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        stats.setOpaque(false);
        stats.add(wrapCard("Residents", lblResidents));
        stats.add(wrapCard("Blotter reports", lblBlotters));
        stats.add(wrapCard("Certificates (all types)", lblCertsTotal));

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(topRow, BorderLayout.NORTH);
        north.add(stats, BorderLayout.CENTER);

        certGrid.setOpaque(false);
        JScrollPane certScroll = new JScrollPane(certGrid);
        certScroll.setBorder(UiTheme.titledBorder("Certificates by type"));
        certScroll.getViewport().setBackground(UiTheme.CARD);

        JPanel newestPanel = new JPanel(new BorderLayout());
        newestPanel.setOpaque(false);
        newestPanel.setBorder(UiTheme.titledBorder("Newest registered residents (full name)"));
        newestList.setFont(UiTheme.INPUT);
        newestList.setForeground(UiTheme.TEXT);
        newestList.setBackground(UiTheme.CARD);
        newestPanel.add(new JScrollPane(newestList), BorderLayout.CENTER);
        newestPanel.setPreferredSize(new Dimension(200, 200));

        JPanel southSplit = new JPanel(new GridLayout(1, 2, 12, 0));
        southSplit.setOpaque(false);
        southSplit.add(certScroll);
        southSplit.add(newestPanel);

        add(north, BorderLayout.NORTH);
        add(southSplit, BorderLayout.CENTER);
    }

    private static JLabel statLabel(String t) {
        JLabel l = new JLabel(t, JLabel.CENTER);
        l.setFont(new Font("Segoe UI", Font.BOLD, 28));
        l.setForeground(UiTheme.TEXT);
        return l;
    }

    private static JPanel wrapCard(String cap, JLabel value) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UiTheme.CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                new EmptyBorder(12, 16, 12, 16)));
        JLabel c = new JLabel(cap, JLabel.CENTER);
        c.setFont(UiTheme.SUB);
        c.setForeground(UiTheme.TEXT);
        p.add(c, BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        p.setPreferredSize(new Dimension(220, 100));
        return p;
    }

    public void refreshData() {
        try {
            lblResidents.setText(String.valueOf(dashService.residentCount()));
            lblBlotters.setText(String.valueOf(dashService.blotterCount()));
            lblCertsTotal.setText(String.valueOf(dashService.certificateTotal()));

            certGrid.removeAll();
            Map<String, Integer> byType = dashService.certificateCountsByType();
            for (Map.Entry<String, Integer> e : byType.entrySet()) {
                JPanel cell = new JPanel(new BorderLayout());
                cell.setBackground(UiTheme.CARD);
                cell.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
                JLabel name = new JLabel("<html><div style='width:140px;color:#FFFFFF'>" + e.getKey() + "</div></html>");
                name.setFont(UiTheme.SUB);
                JLabel num = new JLabel(String.valueOf(e.getValue()), JLabel.CENTER);
                num.setFont(new Font("Segoe UI", Font.BOLD, 20));
                num.setForeground(UiTheme.TEXT);
                cell.add(name, BorderLayout.NORTH);
                cell.add(num, BorderLayout.CENTER);
                certGrid.add(cell);
            }
            certGrid.revalidate();
            certGrid.repaint();

            List<String> names = dashService.newestResidentNames(12);
            newestList.setListData(names.toArray(new String[0]));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(), "Dashboard", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void runBackup() {
        try {
            String created = backupService.createBackupDatabase();
            JOptionPane.showMessageDialog(parent,
                    "Backup created in MySQL: " + created,
                    "Backup",
                    JOptionPane.INFORMATION_MESSAGE);
            refreshData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, "Backup failed: " + ex.getMessage(), "Backup", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void runRestore() {
        try {
            java.util.List<String> backups = backupService.listBackupDatabases();
            if (backups.isEmpty()) {
                JOptionPane.showMessageDialog(parent, "No backup databases found (bms1, bms2, ...).", "Restore", JOptionPane.WARNING_MESSAGE);
                return;
            }

            JComboBox<String> box = new JComboBox<>(backups.toArray(new String[0]));
            int res = JOptionPane.showConfirmDialog(
                    parent,
                    box,
                    "Select database to restore (overwrites bms):",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );
            if (res != JOptionPane.OK_OPTION) {
                return;
            }

            String selected = (String) box.getSelectedItem();
            if (selected == null) {
                return;
            }

            backupService.restoreMainFromDatabase(selected);
            JOptionPane.showMessageDialog(parent, "Restored main database from: " + selected, "Restore", JOptionPane.INFORMATION_MESSAGE);
            refreshData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, "Restore failed: " + ex.getMessage(), "Restore", JOptionPane.ERROR_MESSAGE);
        }
    }
}
