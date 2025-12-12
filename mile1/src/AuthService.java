import java.util.Objects;

 class AuthService {
    public User register(String username, String password, Main.Role role) {
        if (findUserByUsername(username) != null) throw new RuntimeException("Username exists");
        // Simple "hash" - in real app use a secure hash + salt
        String ph = simpleHash(password);
        User u = new User(username, ph, role);
        Database.users.add(u);
        return u;
    }
    public User login(String username, String password) {
        User u = findUserByUsername(username);
        if (u == null) return null;
        if (u.checkPassword(simpleHash(password))) return u;
        return null;
    }
    private User findUserByUsername(String username) {
        return Database.users.stream().filter(x -> x.getUsername().equals(username)).findFirst().orElse(null);
    }
    private String simpleHash(String p) { return Integer.toHexString(Objects.hash(p)); }
}