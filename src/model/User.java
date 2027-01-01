package model;

public class User {
    private final int id;
    private final String username;
    private final PasswordHash passwordHash;

    public User(int id, String username, String password) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required.");
        }
        this.id = id;
        this.username = username.strip();
        this.passwordHash = new PasswordHash(password);
    }

    public int getId() { return id; }
    public String getUsername() { return username; }

    public boolean checkPassword(String raw) {
        return passwordHash.matches(raw);
    }

    public boolean owns(TodoList list) {
        return list.getOwnerId() == id;
    }
}
