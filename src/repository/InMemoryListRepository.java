package repository;

import model.TodoList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryListRepository implements ListRepository {
    private final Map<Integer, TodoList> lists = new LinkedHashMap<>();
    private int lastListId;
    private int lastTaskId;

    public List<TodoList> findByOwner(int ownerId) {
        return lists.values().stream().filter(list -> list.getOwnerId() == ownerId).toList();
    }

    public Optional<TodoList> findList(int ownerId, int listId) {
        return Optional.ofNullable(lists.get(listId)).filter(list -> list.getOwnerId() == ownerId);
    }

    public Optional<TodoList> findByTask(int ownerId, int taskId) {
        return findByOwner(ownerId).stream()
                .filter(list -> list.getTasks().stream().anyMatch(t -> t.getId() == taskId))
                .findFirst();
    }

    public int nextListId() {
        return lastListId + 1;
    }

    public int nextTaskId() {
        return ++lastTaskId;
    }

    public void add(TodoList list) {
        lists.put(list.getId(), list);
        lastListId = Math.max(lastListId, list.getId());
    }

    public void remove(int listId) {
        lists.remove(listId);
    }
}
