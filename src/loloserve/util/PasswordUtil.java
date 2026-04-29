package loloserve.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * SHA-256 password hashing. Path: LoloServe/src/loloserve/util/PasswordUtil.java
 */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    public enum Strength {
        WEAK,
        MEDIUM,
        STRONG
    }

    public static String hash(String plain) {
        if (plain == null) {
            throw new IllegalArgumentException("password");
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(plain.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(dig);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static boolean matches(String plain, String storedHash) {
        return storedHash != null && hash(plain).equalsIgnoreCase(storedHash);
    }

    public static Strength evaluateStrength(String password) {
        if (password == null) {
            return Strength.WEAK;
        }

        String p = password;
        int len = p.length();
        if (len < 6) {
            return Strength.WEAK;
        }

        boolean hasLower = false;
        boolean hasUpper = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;

        for (int i = 0; i < p.length(); i++) {
            char ch = p.charAt(i);
            if (ch >= 'a' && ch <= 'z') {
                hasLower = true;
            } else if (ch >= 'A' && ch <= 'Z') {
                hasUpper = true;
            } else if (ch >= '0' && ch <= '9') {
                hasDigit = true;
            } else {
                hasSpecial = true;
            }
        }

        int variety = 0;
        if (hasLower) variety++;
        if (hasUpper) variety++;
        if (hasDigit) variety++;
        if (hasSpecial) variety++;

        if (len >= 10 && variety >= 3 && hasDigit && (hasLower || hasUpper)) {
            return Strength.STRONG;
        }
        if (variety >= 2) {
            return Strength.MEDIUM;
        }
        return Strength.WEAK;
    }

    public static String strengthLabel(String password) {
        Strength s = evaluateStrength(password);
        return switch (s) {
            case WEAK -> "Weak";
            case MEDIUM -> "Medium";
            case STRONG -> "Strong";
        };
    }
}
