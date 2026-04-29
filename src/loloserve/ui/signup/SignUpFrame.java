package loloserve.ui.signup;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import loloserve.model.Staff;
import loloserve.service.AuthService;
import loloserve.util.PasswordUtil;
import loloserve.ui.common.UiTheme;

/**
 * Staff registration. Path: LoloServe/src/loloserve/ui/signup/SignUpFrame.java
 */
public class SignUpFrame extends JFrame {

    private final JTextField fullName = new JTextField(28);
    private final JTextField role = new JTextField(28);
    private final JTextField contact = new JTextField(28);
    private final JTextField username = new JTextField(28);
    private final JPasswordField password = new JPasswordField(28);
    private final JPasswordField password2 = new JPasswordField(28);
    private final JLabel strengthIndicator = new JLabel("Strength: Weak");
    private final AuthService authService = new AuthService();
    private final JFrame parent;

    public SignUpFrame(JFrame parent) {
        this.parent = parent;
        setTitle("Barangay Management System — Staff Registration");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(580, 580);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(UiTheme.BG);

        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(new EmptyBorder(20, 24, 20, 24));
        root.setOpaque(false);

        JLabel title = new JLabel("Create staff account");
        title.setFont(UiTheme.TITLE);
        title.setForeground(UiTheme.TEXT);
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                new EmptyBorder(16, 16, 16, 16)));
        form.setBackground(UiTheme.CARD);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;
        int y = 0;
        addRow(form, g, y++, "Full name", fullName);
        addRow(form, g, y++, "Role in barangay", role);
        addRow(form, g, y++, "Contact info", contact);
        addRow(form, g, y++, "Username", username);

        UiTheme.styleTextField(fullName);
        UiTheme.styleTextField(role);
        UiTheme.styleTextField(contact);
        UiTheme.styleTextField(username);

        // Password #1 with show/hide + strength indicator
        char defaultEcho1 = password.getEchoChar();
        JButton toggle1 = new JButton("Show");
        UiTheme.styleOutlineButton(toggle1);
        toggle1.addActionListener(e -> {
            if (password.getEchoChar() == 0) {
                password.setEchoChar(defaultEcho1);
                toggle1.setText("Show");
            } else {
                password.setEchoChar((char) 0);
                toggle1.setText("Hide");
            }
        });
        UiTheme.stylePasswordField(password);

        JPanel pass1Wrap = new JPanel(new BorderLayout(8, 0));
        pass1Wrap.setOpaque(false);
        pass1Wrap.add(password, BorderLayout.CENTER);
        pass1Wrap.add(toggle1, BorderLayout.EAST);

        strengthIndicator.setFont(UiTheme.SUB);
        strengthIndicator.setForeground(UiTheme.TEXT);

        JPanel pass1Column = new JPanel(new BorderLayout(0, 6));
        pass1Column.setOpaque(false);
        pass1Column.add(pass1Wrap, BorderLayout.CENTER);
        pass1Column.add(strengthIndicator, BorderLayout.SOUTH);

        g.gridx = 0;
        g.gridy = y++;
        g.gridwidth = 1;
        g.weightx = 0;
        form.add(new JLabel("Password"), g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        form.add(pass1Column, g);
        g.fill = GridBagConstraints.NONE;

        // Live strength update
        password.getDocument().addDocumentListener(new DocumentListener() {
            private void update() {
                String p = new String(password.getPassword());
                strengthIndicator.setText("Strength: " + PasswordUtil.strengthLabel(p));
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                update();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                update();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                update();
            }
        });

        // Password #2 with show/hide
        char defaultEcho2 = password2.getEchoChar();
        JButton toggle2 = new JButton("Show");
        UiTheme.styleOutlineButton(toggle2);
        toggle2.addActionListener(e -> {
            if (password2.getEchoChar() == 0) {
                password2.setEchoChar(defaultEcho2);
                toggle2.setText("Show");
            } else {
                password2.setEchoChar((char) 0);
                toggle2.setText("Hide");
            }
        });
        UiTheme.stylePasswordField(password2);

        JPanel pass2Wrap = new JPanel(new BorderLayout(8, 0));
        pass2Wrap.setOpaque(false);
        pass2Wrap.add(password2, BorderLayout.CENTER);
        pass2Wrap.add(toggle2, BorderLayout.EAST);

        g.gridx = 0;
        g.gridy = y++;
        g.gridwidth = 1;
        g.weightx = 0;
        form.add(new JLabel("Confirm password"), g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        form.add(pass2Wrap, g);
        g.fill = GridBagConstraints.NONE;

        JButton save = new JButton("Register");
        UiTheme.stylePrimaryButton(save);
        save.addActionListener(e -> register());

        g.gridx = 0;
        g.gridy = y;
        g.gridwidth = 2;
        g.fill = GridBagConstraints.HORIZONTAL;
        form.add(save, g);

        root.add(form, BorderLayout.CENTER);
        add(root);
    }

    private static void addRow(JPanel form, GridBagConstraints g, int row, String label, JTextField field) {
        g.gridy = row;
        g.gridx = 0;
        g.gridwidth = 1;
        g.weightx = 0;
        form.add(new JLabel(label), g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, g);
        g.fill = GridBagConstraints.NONE;
    }

    private void register() {
        String p1 = new String(password.getPassword());
        String p2 = new String(password2.getPassword());
        if (!p1.equals(p2)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", "Sign up", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Staff s = new Staff();
        s.setFullName(fullName.getText().trim());
        s.setRole(role.getText().trim());
        s.setContactInfo(contact.getText().trim());
        s.setUsername(username.getText().trim());
        try {
            authService.registerStaff(s, p1);
            JOptionPane.showMessageDialog(this, "Registration successful. You may sign in.", "Sign up", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            if (parent != null) {
                parent.toFront();
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Sign up", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Sign up", JOptionPane.ERROR_MESSAGE);
        }
    }
}
