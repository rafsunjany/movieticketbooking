/** Represents an application user (Admin or Regular User). */
public class User {
    private final String username;
    private final String password;
    private final String fullName;
    private final String role; // "ADMIN" or "USER"

    public User(String username, String password, String fullName, String role) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public String getRole() { return role; }
    public boolean isAdmin() { return "ADMIN".equalsIgnoreCase(role); }
}
