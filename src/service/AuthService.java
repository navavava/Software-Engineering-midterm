package service;

import model.User;
import repository.UserRepository;

public class AuthService {
    private final UserRepository users;
    private User current;

    public AuthService(UserRepository users) {
        this.users = users;
    }

    public void register(String username, String password) {
        String name = username == null ? "" : username.strip();
        if (users.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Username taken.");
        }
        users.add(new User(users.nextId(), name, password));
    }

    public void login(String username, String password) {
        User user = users.findByName(username == null ? "" : username.strip()).orElse(null);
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
}
