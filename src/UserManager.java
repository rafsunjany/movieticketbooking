import java.util.ArrayList;

/** Manages user registration and login authentication for Admin and User roles. */
public class UserManager {
    private final ArrayList<User> users = new ArrayList<>();
    private String lastError = "";

    public UserManager() {
        // Default Admin account
        users.add(new User("admin", "admin123", "System Administrator", "ADMIN"));
        // Default sample User account for quick testing
        users.add(new User("user", "user123", "Demo User", "USER"));
    }

    public synchronized String getLastError() {
        return lastError;
    }

    /** Registers a new regular user after validation. */
    public synchronized boolean registerUser(String fullName, String username, String password) {
        lastError = "";
        if (fullName == null || fullName.trim().isEmpty()) {
            lastError = "Full name is required.";
            return false;
        }
        if (username == null || username.trim().isEmpty()) {
            lastError = "Username is required.";
            return false;
        }
        if (password == null || password.trim().length() < 4) {
            lastError = "Password must be at least 4 characters.";
            return false;
        }
        String cleanUser = username.trim();
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(cleanUser)) {
                lastError = "Username '" + cleanUser + "' is already taken.";
                return false;
            }
        }
        users.add(new User(cleanUser, password, fullName.trim(), "USER"));
        return true;
    }

    /** Authenticates either an ADMIN or a USER depending on expectedRole. */
    public synchronized User login(String username, String password, String expectedRole) {
        lastError = "";
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            lastError = "Please enter both username and password.";
            return null;
        }
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username.trim()) && u.getPassword().equals(password)) {
                if (!u.getRole().equalsIgnoreCase(expectedRole)) {
                    lastError = "Access denied: This account is not registered as " + expectedRole + ".";
                    return null;
                }
                return u;
            }
        }
        lastError = "Invalid username or password.";
        return null;
    }

    public synchronized ArrayList<User> getAllUsers() {
        return new ArrayList<>(users);
    }
}
