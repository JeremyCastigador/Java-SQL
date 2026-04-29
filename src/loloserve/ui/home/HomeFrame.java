package loloserve.ui.home;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import loloserve.session.SessionContext;
import loloserve.ui.blotter.BlotterPanel;
import loloserve.ui.certification.CertificationPanel;
import loloserve.ui.common.UiTheme;
import loloserve.ui.resident.ResidentPanel;
import loloserve.ui.signin.SignInFrame;

/**
 * Main shell: sidebar navigation, dashboard, residents, certifications, blotter, logout.
 * Path: LoloServe/src/loloserve/ui/home/HomeFrame.java
 */
public class HomeFrame extends JFrame {

    private static final String CARD_HOME = "HOME";
    private static final String CARD_RES = "RES";
    private static final String CARD_CERT = "CERT";
    private static final String CARD_BLOT = "BLOT";

    private final CardLayout cards = new CardLayout();
    private final JPanel center = new JPanel(cards);
    private final DashboardPanel dashboard;
    private final ResidentPanel residents;
    private final CertificationPanel certifications;
    private final BlotterPanel blotters;
    private final JLabel staffName = new JLabel(" ");
    private final JLabel staffRole = new JLabel(" ");

    public HomeFrame() {
        setTitle("Barangay Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1485, 780);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UiTheme.BG);
        setLayout(new BorderLayout());

        if (SessionContext.getCurrentStaff() == null) {
            JOptionPane.showMessageDialog(null, "No active session.", "Barangay Management System", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        dashboard = new DashboardPanel(this);
        residents = new ResidentPanel(this);
        certifications = new CertificationPanel(this);
        blotters = new BlotterPanel(this);

        center.setOpaque(false);
        center.add(dashboard, CARD_HOME);
        center.add(residents, CARD_RES);
        center.add(certifications, CARD_CERT);
        center.add(blotters, CARD_BLOT);

        JPanel sidebar = buildSidebar();
        add(sidebar, BorderLayout.WEST);
        JPanel mainPad = new JPanel(new BorderLayout());
        mainPad.setBorder(new EmptyBorder(0, 0, 0, 12));
        mainPad.setOpaque(false);
        mainPad.add(center, BorderLayout.CENTER);
        add(mainPad, BorderLayout.CENTER);

        bindStaffHeader();
        showCard(CARD_HOME);
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setPreferredSize(new Dimension(268, 0));
        side.setBackground(UiTheme.SIDEBAR);
        side.setBorder(new EmptyBorder(16, 12, 16, 12));

        JPanel head = new JPanel();
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        head.setOpaque(false);
        JLabel app = new JLabel("Barangay Management System");
        app.setForeground(UiTheme.TEXT);
        app.setFont(new Font("Segoe UI", Font.BOLD, 22));
        app.setAlignmentX(0f);
        staffName.setForeground(UiTheme.TEXT);
        staffName.setFont(UiTheme.SUB);
        staffName.setAlignmentX(0f);
        staffRole.setForeground(UiTheme.TEXT);
        staffRole.setFont(UiTheme.SUB);
        staffRole.setAlignmentX(0f);
        head.add(app);
        head.add(Box.createVerticalStrut(12));
        head.add(staffName);
        head.add(Box.createVerticalStrut(4));
        head.add(staffRole);

        JPanel nav = new JPanel(new GridBagLayout());
        nav.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.insets = new Insets(4, 0, 4, 0);
        g.gridy = 0;
        nav.add(navButton("Home", () -> showCard(CARD_HOME)), g);
        g.gridy++;
        nav.add(navButton("Resident", () -> {
            showCard(CARD_RES);
            residents.refreshData();
        }), g);
        g.gridy++;
        nav.add(navButton("Certification", () -> {
            showCard(CARD_CERT);
            certifications.refreshData();
        }), g);
        g.gridy++;
        nav.add(navButton("Blotter", () -> {
            showCard(CARD_BLOT);
            blotters.refreshData();
        }), g);

        JButton logout = new JButton("Log out");
        UiTheme.styleLogoutButton(logout);
        logout.addActionListener(e -> logout());

        side.add(head, BorderLayout.NORTH);
        side.add(nav, BorderLayout.CENTER);
        side.add(logout, BorderLayout.SOUTH);
        return side;
    }

    private JButton navButton(String text, Runnable action) {
        JButton b = new JButton(text);
        UiTheme.styleNavButton(b);
        b.addActionListener(e -> action.run());
        return b;
    }

    private void bindStaffHeader() {
        var s = SessionContext.getCurrentStaff();
        staffName.setText("Full name: " + s.getFullName());
        staffRole.setText("Role: " + s.getRole());
    }

    private void showCard(String name) {
        cards.show(center, name);
        if (CARD_HOME.equals(name)) {
            dashboard.refreshData();
        }
    }

    private void logout() {
        SessionContext.clear();
        dispose();
        new SignInFrame().setVisible(true);
    }
}
