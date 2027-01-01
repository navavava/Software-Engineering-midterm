package service;

import model.*;
import repository.ListRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TaskService {
    private final AuthService auth;
    private final ListRepository lists;

    public TaskService(AuthService auth, ListRepository lists) {
        this.auth = auth;
        this.lists = lists;
    }

    private TodoList owned(int listId) {
        return lists.findList(auth.currentUser().getId(), listId)
                .orElseThrow(() -> new IllegalArgumentException("مورد یافت نشد"));
    }

    public List<Task> all(int listId) {
        return owned(listId).getTasks();
    }

    private TodoList containing(int id) {
        return lists.findByTask(auth.currentUser().getId(), id)
                .orElseThrow(() -> new IllegalArgumentException("مورد یافت نشد"));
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
        TodoList list = owned(listId);
        checkDate(details.deadline());
        int id = lists.nextTaskId();
        list.addTask(new Task(id, details));
        return id;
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
        for (TodoList list : lists.findByOwner(auth.currentUser().getId())) {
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
