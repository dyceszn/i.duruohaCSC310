package cafeteriaapp;

/**
 * represents a user (customer or manager) in the system.
 * This model is populated from the users table after login.
 */
public class User {

    private int    id;
    private String firstName;
    private String lastName;
    private String email;
    private String role;           // 'customer' or 'manager'
    private double accountBalance;

    /** Full constructor used when loading a user from the database */
    public User(int id, String firstName, String lastName,
                String email, String role, double accountBalance) {
        this.id             = id;
        this.firstName      = firstName;
        this.lastName       = lastName;
        this.email          = email;
        this.role           = role;
        this.accountBalance = accountBalance;
    }

    // --- Getters ---

    public int getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public double getAccountBalance() {
        return accountBalance;
    }

    // --- Setters ---

    public void setId(int id) {
        this.id = id;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRole(String role) {
        this.role = role;
    }

    /** call this after a successful order to keep the session balance in sync */
    public void setAccountBalance(double accountBalance) {
        this.accountBalance = accountBalance;
    }

    /** Convenience: true when this user has the manager role */
    public boolean isManager() {
        return "manager".equalsIgnoreCase(role);
    }
}
