package service;

import model.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TaskService {
    private final ListService lists;
    private int nextId = 1;

    public TaskService(ListService lists) {
        this.lists = lists;
    }

    public List<Task> all(int listId) {
        return lists.get(listId).getTasks();
    }

    private TodoList containing(int id) {
        for (TodoList list : lists.mine()) {
            for (Task task : list.getTasks()) {
                if (task.getId() == id) return list;
            }
        }
        throw new IllegalArgumentException("مورد یافت نشد");
    }

    public Task get(int id) {
        return containing(id).getTasks().stream()
                .filter(task -> task.getId() == id).findFirst().orElseThrow();
    }

    private void checkDate(LocalDate deadline) {
        if (deadline != null && deadline.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Deadline cannot be in the past.");
        }
    }

    public int add(int listId, TaskDetails details) {
        TodoList list = lists.get(listId);
        checkDate(details.deadline());
        list.addTask(new Task(nextId, details));
        return nextId++;
    }

    public void edit(int id, TaskDetails details) {
        Task task = get(id);
        // An unchanged deadline may have passed since the task was created.
        if (!java.util.Objects.equals(details.deadline(), task.getDetails().deadline())) {
            checkDate(details.deadline());
        }
        task.edit(details);
    }

    public void changeStatus(int id, TaskStatus status) {
        get(id).changeStatus(status);
    }

    public void delete(int id, boolean confirmed) {
        TodoList list = containing(id);
        if (confirmed) list.removeTask(id);
    }

    public record OverdueTask(String listName, Task task) {}

    public List<OverdueTask> overdue() {
        LocalDate today = LocalDate.now();
        List<OverdueTask> result = new ArrayList<>();
        for (TodoList list : lists.mine()) {
            for (Task task : list.getTasks()) {
                if (task.isOverdue(today)) {
                    result.add(new OverdueTask(list.getName(), task));
                }
            }
        }
        result.sort(Comparator.comparing((OverdueTask row) -> row.task().getDetails().deadline())
                .thenComparingInt(row -> row.task().getId()));
        return result;
    }
}
