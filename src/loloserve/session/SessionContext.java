package loloserve.session;

import loloserve.model.Staff;

/**
 * Logged-in staff session. Path: LoloServe/src/loloserve/session/SessionContext.java
 */
public final class SessionContext {

    private static Staff current;

    private SessionContext() {
    }

    public static void setCurrentStaff(Staff staff) {
        current = staff;
    }

    public static Staff getCurrentStaff() {
        return current;
    }

    public static void clear() {
        current = null;
    }
}
