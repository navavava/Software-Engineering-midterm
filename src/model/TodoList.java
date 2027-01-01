package model;

import java.util.ArrayList;
import java.util.List;

public class TodoList {
    private final int id;
    private final int ownerId;
    private final String name;
    private final List<Task> tasks = new ArrayList<>();

    public TodoList(int id, int ownerId, String name) {
        this.id = id;
        this.ownerId = ownerId;
        this.name = name == null ? "" : name.strip();
        if (this.name.isEmpty() || this.name.codePointCount(0, this.name.length()) > 40) {
            throw new IllegalArgumentException("List name must contain 1 to 40 characters.");
        }
    }

    public int getId() { return id; }
    public int getOwnerId() { return ownerId; }
    public String getName() { return name; }
    public List<Task> getTasks() { return List.copyOf(tasks); }

    public void addTask(Task task) {
        tasks.add(task);
    }

    public void removeTask(int taskId) {
        tasks.removeIf(task -> task.getId() == taskId);
    }

    public int remainingCount() {
        int count = 0;
        for (Task task : tasks) {
            if (task.getStatus() == TaskStatus.UNFINISHED) count++;
        }
        return count;
    }

    public boolean isEmpty() {
        return tasks.isEmpty();
    }
}
