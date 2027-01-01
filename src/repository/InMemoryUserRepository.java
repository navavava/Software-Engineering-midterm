package repository;

import model.User;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryUserRepository implements UserRepository {
    private final Map<String, User> users = new LinkedHashMap<>();

    public Optional<User> findByName(String name) {
        return Optional.ofNullable(users.get(name));
    }

    public int nextId() {
        return users.size() + 1;
    }

    public void add(User user) {
        if (users.putIfAbsent(user.getUsername(), user) != null) {
            throw new IllegalArgumentException("Username taken.");
        }
    }
}
