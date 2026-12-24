package org.example.test_fin.common;

public final class UserContext {
    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> ROLE = new ThreadLocal<>();
    private UserContext() {}
    public static void set(Long id, String role) { USER_ID.set(id); ROLE.set(role); }
    public static Long getUserId() { return USER_ID.get(); }
    public static String getRole() { return ROLE.get(); }
    public static boolean isAdmin() { return Constants.ROLE_ADMIN.equals(ROLE.get()); }
    public static void clear() { USER_ID.remove(); ROLE.remove(); }
}