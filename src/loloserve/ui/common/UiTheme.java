package loloserve.ui.common;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 * Shared colors and fonts. Path: LoloServe/src/loloserve/ui/common/UiTheme.java
 * Text #FFFFFF; backgrounds #403F3F and #333333.
 * Buttons use {@link BasicButtonUI} so fill colors are visible on Windows LAF.
 */
public final class UiTheme {

    /** Primary text and icon color */
    public static final Color TEXT = new Color(0xFFFFFF);
    /** Main window / content background */
    public static final Color BG = new Color(0x403F3F);
    /** Sidebar, cards, inputs, tables (secondary surface) */
    public static final Color SURFACE = new Color(0x333333);
    public static final Color SIDEBAR = SURFACE;
    /** Nav buttons / highlights */
    public static final Color SIDEBAR_HOVER = BG;
    /** Filled action buttons — medium gray, clearly not white on #333 cards */
    public static final Color BUTTON_PRIMARY = new Color(0x6E6E6E);
    public static final Color ACCENT = BUTTON_PRIMARY;
    public static final Color CARD = SURFACE;
    public static final Color BORDER = new Color(0x2a2a2a);
    public static final Color INPUT_BG = SURFACE;
    /** Outline / secondary actions */
    public static final Color BUTTON_OUTLINE = new Color(0x9A9A9A);

    public static final Font TITLE = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font SUB = new Font("Segoe UI", Font.PLAIN, 16);
    public static final Font BTN = new Font("Segoe UI Semibold", Font.PLAIN, 17);
    public static final Font INPUT = new Font("Segoe UI", Font.PLAIN, 16);

    private static final Border PRIMARY_PAD = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xA0A0A0), 1),
            new EmptyBorder(14, 32, 14, 32));
    private static final Border OUTLINE_PAD = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BUTTON_OUTLINE, 2),
            new EmptyBorder(12, 20, 12, 20));
    private static final Border NAV_PAD = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x707070), 1),
            new EmptyBorder(14, 16, 14, 16));

    private UiTheme() {
    }

    /** Main actions: gray fill + white text (always visible on Windows). */
    public static void stylePrimaryButton(JButton b) {
        b.setUI(new BasicButtonUI());
        b.setBackground(BUTTON_PRIMARY);
        b.setForeground(TEXT);
        b.setFont(BTN);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(true);
        b.setBorder(PRIMARY_PAD);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /** Secondary: bordered, dark fill, white text (Export PDF, etc.). */
    public static void styleOutlineButton(JButton b) {
        b.setUI(new BasicButtonUI());
        b.setBackground(SURFACE);
        b.setForeground(TEXT);
        b.setFont(BTN);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(true);
        b.setBorder(OUTLINE_PAD);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /** Sidebar navigation. */
    public static void styleNavButton(JButton b) {
        b.setUI(new BasicButtonUI());
        b.setBackground(SIDEBAR_HOVER);
        b.setForeground(TEXT);
        b.setFont(BTN);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(true);
        b.setBorder(NAV_PAD);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /** Log out — distinct but still readable. */
    public static void styleLogoutButton(JButton b) {
        b.setUI(new BasicButtonUI());
        b.setBackground(new Color(0x5A3A3A));
        b.setForeground(TEXT);
        b.setFont(BTN);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(true);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x8A6A6A), 1),
                new EmptyBorder(14, 24, 14, 24)));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /** Text-only link style on dark background. */
    public static void styleLinkButton(JButton b) {
        b.setUI(new BasicButtonUI());
        b.setForeground(new Color(0xB8D4FF));
        b.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void styleTextField(javax.swing.JTextField f) {
        f.setFont(INPUT);
    }

    public static void stylePasswordField(javax.swing.JPasswordField f) {
        f.setFont(INPUT);
    }

    /**
     * Swing defaults so labels, fields, tables, lists, and dialogs use #FFFFFF on #333333 / #403F3F.
     * Call after {@code UIManager.setLookAndFeel(...)}.
     */
    public static void applyGlobalUiDefaults() {
        ColorUIResource text = new ColorUIResource(TEXT);
        ColorUIResource bg = new ColorUIResource(BG);
        ColorUIResource surface = new ColorUIResource(SURFACE);
        ColorUIResource border = new ColorUIResource(BORDER);
        ColorUIResource btnBg = new ColorUIResource(BUTTON_PRIMARY);

        UIManager.put("Panel.background", bg);
        UIManager.put("Label.foreground", text);
        UIManager.put("Label.font", SUB);
        UIManager.put("Button.font", BTN);
        UIManager.put("Button.background", btnBg);
        UIManager.put("Button.foreground", text);
        UIManager.put("ToggleButton.foreground", text);
        UIManager.put("CheckBox.foreground", text);
        UIManager.put("RadioButton.foreground", text);
        UIManager.put("TitledBorder.titleColor", TEXT);
        UIManager.put("TitledBorder.font", SUB);

        UIManager.put("TextField.background", surface);
        UIManager.put("TextField.foreground", text);
        UIManager.put("TextField.font", INPUT);
        UIManager.put("TextField.caretForeground", text);
        UIManager.put("FormattedTextField.background", surface);
        UIManager.put("FormattedTextField.foreground", text);
        UIManager.put("FormattedTextField.font", INPUT);
        UIManager.put("PasswordField.background", surface);
        UIManager.put("PasswordField.foreground", text);
        UIManager.put("PasswordField.font", INPUT);
        UIManager.put("TextArea.background", surface);
        UIManager.put("TextArea.foreground", text);
        UIManager.put("TextArea.font", INPUT);
        UIManager.put("TextPane.background", surface);
        UIManager.put("TextPane.foreground", text);
        UIManager.put("EditorPane.background", surface);
        UIManager.put("EditorPane.foreground", text);

        UIManager.put("ComboBox.background", surface);
        UIManager.put("ComboBox.foreground", text);
        UIManager.put("ComboBox.font", INPUT);
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(BUTTON_PRIMARY));
        UIManager.put("ComboBox.selectionForeground", text);

        UIManager.put("List.background", surface);
        UIManager.put("List.foreground", text);
        UIManager.put("List.font", INPUT);
        UIManager.put("List.selectionBackground", new ColorUIResource(BUTTON_PRIMARY));
        UIManager.put("List.selectionForeground", text);

        UIManager.put("Table.background", surface);
        UIManager.put("Table.foreground", text);
        UIManager.put("Table.font", INPUT);
        UIManager.put("Table.gridColor", border);
        UIManager.put("Table.selectionBackground", new ColorUIResource(BUTTON_PRIMARY));
        UIManager.put("Table.selectionForeground", text);
        UIManager.put("TableHeader.background", surface);
        UIManager.put("TableHeader.foreground", text);
        UIManager.put("TableHeader.font", new Font("Segoe UI Semibold", Font.PLAIN, 15));

        UIManager.put("ScrollPane.background", bg);
        UIManager.put("Viewport.background", surface);

        UIManager.put("OptionPane.background", bg);
        UIManager.put("OptionPane.messageForeground", text);
        UIManager.put("OptionPane.font", SUB);

        UIManager.put("FileChooser.background", bg);
    }

    /** Titled border readable on dark panels */
    public static TitledBorder titledBorder(String title) {
        TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER), title);
        tb.setTitleColor(TEXT);
        tb.setTitleFont(SUB);
        return tb;
    }
}
