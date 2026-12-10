package cl.duoc.levelup.security;

/** Usuario autenticado que queda en el SecurityContext a partir del JWT. */
public record AuthUser(Long id, String email, String role) {
    public boolean isAdmin() {
        return "admin".equals(role);
    }
}
