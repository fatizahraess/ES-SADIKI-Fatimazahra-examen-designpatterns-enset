package net.essadiki.expedition.security;

public class SecurityContext {

    private static Role role = Role.CLIENT;

    public static Role getRole() {
        return role;
    }

    public static void setRole(Role role) {
        SecurityContext.role = role;
    }
}