package loloserve.ui.signin;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.Box;
import javax.swing.BoxLayout;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import loloserve.model.Staff;
import loloserve.service.AuthService;
import loloserve.session.SessionContext;
import loloserve.ui.common.UiTheme;
import loloserve.ui.home.HomeFrame;
import loloserve.ui.signup.SignUpFrame;

/**
 * Staff sign-in. Path: LoloServe/src/loloserve/ui/signin/SignInFrame.java
 */
public class SignInFrame extends JFrame {

    private final JTextField userField = new JTextField(28);
    private final JPasswordField passField = new JPasswordField(28);
    private final AuthService authService = new AuthService();

    public SignInFrame() {
        setTitle("Barangay Management System — Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1485, 780);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UiTheme.BG);
        setLayout(new BorderLayout());

        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(40, 40, 40, 40));

        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(UiTheme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                new EmptyBorder(28, 32, 28, 32)));
        card.setPreferredSize(new Dimension(520, 400));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        JLabel brand = new JLabel("Barangay Management System", SwingConstants.CENTER);
        brand.setAlignmentX(0.5f);
        brand.setFont(UiTheme.TITLE);
        brand.setForeground(UiTheme.TEXT);
        header.add(brand);
        header.add(Box.createVerticalStrut(4));
        card.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Username"), gbc);
        gbc.gridy++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        form.add(userField, gbc);
        gbc.gridy++;
        gbc.weightx = 0;
        form.add(new JLabel("Password"), gbc);
        gbc.gridy++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        UiTheme.styleTextField(userField);

        // Password show/hide toggle
        char defaultEchoChar = passField.getEchoChar();
        JButton showHide = new JButton("Show");
        UiTheme.styleOutlineButton(showHide);
        showHide.addActionListener(e -> {
            if (passField.getEchoChar() == 0) {
                passField.setEchoChar(defaultEchoChar);
                showHide.setText("Show");
            } else {
                passField.setEchoChar((char) 0);
                showHide.setText("Hide");
            }
        });
        JPanel passWrap = new JPanel(new BorderLayout(8, 0));
        passWrap.setOpaque(false);
        passWrap.add(passField, BorderLayout.CENTER);
        passWrap.add(showHide, BorderLayout.EAST);

        UiTheme.stylePasswordField(passField);
        form.add(passWrap, gbc);

        JPanel south = new JPanel(new BorderLayout(0, 14));
        south.setOpaque(false);
        JButton login = new JButton("Sign In");
        UiTheme.stylePrimaryButton(login);
        login.addActionListener(e -> doLogin());
        south.add(form, BorderLayout.NORTH);
        south.add(login, BorderLayout.CENTER);

        JPanel linkRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        linkRow.setOpaque(false);
        JLabel l = new JLabel("No account?");
        l.setFont(UiTheme.SUB);
        JButton signUp = new JButton("<html><u>Staff registration</u></html>");
        UiTheme.styleLinkButton(signUp);
        signUp.addActionListener(e -> openSignUp());
        linkRow.add(l);
        linkRow.add(signUp);
        south.add(linkRow, BorderLayout.SOUTH);

        card.add(south, BorderLayout.SOUTH);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        wrap.add(card, c);
        add(wrap, BorderLayout.CENTER);
    }

    private void doLogin() {
        String u = userField.getText();
        String p = new String(passField.getPassword());
        try {
            Staff s = authService.login(u, p);
            if (s == null) {
                JOptionPane.showMessageDialog(this, "Invalid username or password.", "Sign In", JOptionPane.WARNING_MESSAGE);
                return;
            }
            SessionContext.setCurrentStaff(s);
            dispose();
            new HomeFrame().setVisible(true);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Sign In", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openSignUp() {
        new SignUpFrame(this).setVisible(true);
    }
}
