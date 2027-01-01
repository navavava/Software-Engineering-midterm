package cli;

import model.*;
import service.AuthService;
import service.ListService;
import service.TaskService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class TodoCli {
    private final Scanner input = new Scanner(System.in, java.nio.charset.StandardCharsets.UTF_8);
    private final AuthService auth;
    private final ListService lists;
    private final TaskService tasks;

    public TodoCli(AuthService auth, ListService lists, TaskService tasks) {
        this.auth = auth;
        this.lists = lists;
        this.tasks = tasks;
    }

    private String ask(String prompt) {
        System.out.print(prompt + " ");
        return input.nextLine();
    }

    private int id(String type) {
        try {
            return Integer.parseInt(ask(type + " ID:").strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("مورد یافت نشد");
        }
    }

    public void run() {
        while (true) {
            try {
                System.out.println(auth.loggedIn()
                        ? "\n3 Logout | 4 Create list | 5 My lists | 6 Delete list | 7 Add task"
                        + "\n8 View tasks | 9 Edit | 10 Status | 11 Delete task | 12 Overdue | 0 Exit"
                        : "\n1 Register | 2 Login | 0 Exit");
                String choice = ask(">").strip();
                if (choice.equals("0")) return;
                if (auth.loggedIn()) userAction(choice);
                else guestAction(choice);
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println(e.getMessage());
            } catch (NoSuchElementException e) {
                return;
            }
        }
    }

    private void guestAction(String choice) {
        switch (choice) {
            case "1" -> {
                auth.register(ask("Username:"), ask("Password:"));
                System.out.println("Registered.");
            }
            case "2" -> {
                auth.login(ask("Username:"), ask("Password:"));
                System.out.println("Logged in.");
            }
            default -> System.out.println("Please log in.");
        }
    }

    private void userAction(String choice) {
        switch (choice) {
            case "3" -> auth.logout();
            case "4" -> System.out.println("List ID: " + lists.create(ask("List name:")));
            case "5" -> showLists();
            case "6" -> {
                lists.delete(id("List"));
                System.out.println("List deleted.");
            }
            case "7" -> {
                int listId = id("List");
                lists.get(listId);
                System.out.println("Task ID: " + tasks.add(listId, readDetails(null)));
            }
            case "8" -> {
                List<Task> items = tasks.all(id("List"));
                if (items.isEmpty()) System.out.println("No tasks in this list.");
                items.forEach(this::printTask);
            }
            case "9" -> edit();
            case "10" -> changeStatus();
            case "11" -> deleteTask();
            case "12" -> showOverdue();
            default -> System.out.println("Unknown option.");
        }
    }

    private void showLists() {
        List<TodoList> items = lists.mine();
        if (items.isEmpty()) System.out.println("No lists yet.");
        for (TodoList list : items) {
            System.out.printf("%d | %s | Remaining: %d%n", list.getId(), list.getName(),
                    list.remainingCount());
        }
    }

    private void printTask(Task task) {
        TaskDetails d = task.getDetails();
        System.out.printf("%d | %s | %s | %s | %s%n", task.getId(), d.title(), d.priority(),
                d.hasDeadline() ? d.deadline() : "بدون مهلت", task.getStatus());
    }

    private TaskDetails readDetails(TaskDetails old) {
        if (old != null) System.out.println("Press Enter to keep each current value.");
        String title = ask("Title:");
        if (old != null && title.isEmpty()) title = old.title();

        String level = ask("Priority (low/medium/high):").strip();
        Priority priority;
        try {
            priority = old != null && level.isEmpty()
                    ? old.priority() : Priority.valueOf(level.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid priority.");
        }

        String date = ask("Deadline (YYYY-MM-DD, - for none):").strip();
        LocalDate deadline = null;
        if (old != null && date.isEmpty()) deadline = old.deadline();
        else if (!date.isEmpty() && !date.equals("-")) {
            try {
                deadline = LocalDate.parse(date);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Invalid deadline.");
            }
        }
        return new TaskDetails(title, priority, deadline);
    }

    private void edit() {
        Task task = tasks.get(id("Task"));
        if (task.getStatus() == TaskStatus.DONE) {
            System.out.println("Reopen this task before editing.");
            return;
        }
        printTask(task);
        tasks.edit(task.getId(), readDetails(task.getDetails()));
        printTask(task);
    }

    private void changeStatus() {
        Task task = tasks.get(id("Task"));
        String value = ask("Status (done/unfinished):").strip().toUpperCase(Locale.ROOT);
        TaskStatus status;
        try {
            status = TaskStatus.valueOf(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status.");
        }
        tasks.changeStatus(task.getId(), status);
        showLists();
    }

    private void deleteTask() {
        Task task = tasks.get(id("Task"));
        printTask(task);
        boolean confirmed = ask("Delete task? (y/N)").strip().equalsIgnoreCase("y");
        tasks.delete(task.getId(), confirmed);
        System.out.println(confirmed ? "Task deleted." : "Task kept.");
    }

    private void showOverdue() {
        List<TaskService.OverdueTask> rows = tasks.overdue();
        if (rows.isEmpty()) System.out.println("No overdue tasks.");
        for (TaskService.OverdueTask row : rows) {
            System.out.print(row.listName() + " | ");
            printTask(row.task());
        }
    }
}
