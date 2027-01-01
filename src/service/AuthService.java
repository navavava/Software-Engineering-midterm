package service;

import model.User;
import java.util.ArrayList;
import java.util.List;

public class AuthService {
    private final List<User> users = new ArrayList<>();
    private User current;

    public void register(String username, String password) {
        String name = username == null ? "" : username.strip();
        if (find(name) != null) {
            throw new IllegalArgumentException("Username taken.");
        }
        users.add(new User(users.size() + 1, name, password));
    }

    public void login(String username, String password) {
        User user = find(username == null ? "" : username.strip());
        if (user == null || !user.checkPassword(password)) {
            throw new IllegalArgumentException("Invalid credentials.");
        }
        current = user;
    }

    public boolean loggedIn() {
        return current != null;
    }

    public User currentUser() {
        if (current == null) throw new IllegalStateException("Please log in.");
        return current;
    }

    public void logout() {
        current = null;
    }

    private User find(String name) {
        for (User user : users) {
            if (user.getUsername().equals(name)) return user;
        }
        return null;
    }
}
