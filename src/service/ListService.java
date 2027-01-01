package service;

import model.TodoList;
import model.User;
import repository.ListRepository;
import java.util.List;

public class ListService {
    private final AuthService auth;
    private final ListRepository lists;

    public ListService(AuthService auth, ListRepository lists) {
        this.lists = lists;
        this.auth = auth;
    }

    public int create(String name) {
        User owner = auth.currentUser();
        TodoList list = new TodoList(lists.nextListId(), owner.getId(), name);
        for (TodoList existing : mine()) {
            if (existing.getName().equals(list.getName())) {
                throw new IllegalArgumentException("List name taken.");
            }
        }
        lists.add(list);
        return list.getId();
    }

    public List<TodoList> mine() {
        User owner = auth.currentUser();
        return lists.findByOwner(owner.getId());
    }

    public TodoList get(int id) {
        return lists.findList(auth.currentUser().getId(), id)
                .orElseThrow(() -> new IllegalArgumentException("مورد یافت نشد"));
    }

    public void delete(int id) {
        TodoList list = get(id);
        if (!list.isEmpty()) {
            throw new IllegalStateException("List still contains tasks.");
        }
        lists.remove(id);
    }
}
