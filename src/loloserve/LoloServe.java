package loloserve;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import loloserve.database.DatabaseInitializer;
import loloserve.ui.common.UiTheme;
import loloserve.ui.signin.SignInFrame;
import com.formdev.flatlaf.FlatDarkLaf;

/**
 * Application entry. Path: LoloServe/src/loloserve/LoloServe.java
 *
 * <p>Package layout:</p>
 * <ul>
 *   <li>{@code loloserve.database} — JDBC connection and schema init</li>
 *   <li>{@code loloserve.dao} — data access (prepared statements)</li>
 *   <li>{@code loloserve.model} — resident, staff, documents, blotter</li>
 *   <li>{@code loloserve.service} — business logic</li>
 *   <li>{@code loloserve.session} — logged-in staff</li>
 *   <li>{@code loloserve.util} — password hashing</li>
 *   <li>{@code loloserve.pdf} — PDF export (iText 5)</li>
 *   <li>{@code loloserve.ui.signin} — sign-in frame</li>
 *   <li>{@code loloserve.ui.signup} — staff registration</li>
 *   <li>{@code loloserve.ui.home} — dashboard shell</li>
 *   <li>{@code loloserve.ui.resident} — residents UI</li>
 *   <li>{@code loloserve.ui.certification} — certificates UI</li>
 *   <li>{@code loloserve.ui.blotter} — blotter UI</li>
 *   <li>{@code loloserve.ui.common} — theme, table filter helper</li>
 * </ul>
 */
public class LoloServe {

    public static void main(String[] args) {
       FlatDarkLaf.setup();
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception ignored) {
        }
        UiTheme.applyGlobalUiDefaults();

        try {
            DatabaseInitializer.ensureSchema();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Could not initialize database (create DB `bms` and ensure MySQL is running):\n" + e.getMessage(),
                    "Barangay Management System",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        SwingUtilities.invokeLater(() -> new SignInFrame().setVisible(true));
    }
}
