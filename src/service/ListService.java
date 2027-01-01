package service;

import model.TodoList;
import model.User;
import java.util.ArrayList;
import java.util.List;

public class ListService {
    private final AuthService auth;
    private final List<TodoList> lists = new ArrayList<>();
    private int nextId = 1;

    public ListService(AuthService auth) {
        this.auth = auth;
    }

    public int create(String name) {
        User owner = auth.currentUser();
        TodoList list = new TodoList(nextId, owner.getId(), name);
        for (TodoList existing : mine()) {
            if (existing.getName().equals(list.getName())) {
                throw new IllegalArgumentException("List name taken.");
            }
        }
        lists.add(list);
        return nextId++;
    }

    public List<TodoList> mine() {
        User owner = auth.currentUser();
        return lists.stream().filter(owner::owns).toList();
    }

    public TodoList get(int id) {
        for (TodoList list : mine()) {
            if (list.getId() == id) return list;
        }
        throw new IllegalArgumentException("مورد یافت نشد");
    }

    public void delete(int id) {
        TodoList list = get(id);
        if (!list.isEmpty()) {
            throw new IllegalStateException("List still contains tasks.");
        }
        lists.remove(list);
    }
}
