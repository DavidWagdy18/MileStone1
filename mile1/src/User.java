import java.util.UUID;

class User {
    private final String id = UUID.randomUUID().toString();
    private final String username;
    private final String passwordHash;
    private final Main.Role role;
    private int capacityPerSprint = 40; // default story points capacity

    public User(String username, String passwordHash, Main.Role role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }
    public String getId() { return id; }
    public String getUsername() { return username; }
    public boolean checkPassword(String passwordHash) { return this.passwordHash.equals(passwordHash); }
    public Main.Role getRole() { return role; }
    public int getCapacityPerSprint() { return capacityPerSprint; }
    public void setCapacityPerSprint(int c) { this.capacityPerSprint = c; }
    public boolean canCreateHighLevelRequest() { return role == Main.Role.STAKEHOLDER || role == Main.Role.SCRUM_MASTER; }
    @Override public String toString() { return username + " (" + role + ")"; }
}