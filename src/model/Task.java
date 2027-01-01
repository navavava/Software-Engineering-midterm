package model;

import java.time.LocalDate;

public class Task {
    private final int id;
    private TaskDetails details;
    private TaskStatus status = TaskStatus.UNFINISHED;

    public Task(int id, TaskDetails details) {
        this.id = id;
        this.details = details;
    }

    public int getId() { return id; }
    public TaskDetails getDetails() { return details; }
    public TaskStatus getStatus() { return status; }

    public void edit(TaskDetails details) {
        if (status == TaskStatus.DONE) {
            throw new IllegalStateException("Reopen this task before editing.");
        }
        this.details = details;
    }

    public void changeStatus(TaskStatus status) {
        if (status == null || status == this.status) {
            throw new IllegalArgumentException("Choose a different status.");
        }
        this.status = status;
    }

    public boolean isOverdue(LocalDate today) {
        return status == TaskStatus.UNFINISHED && details.hasDeadline()
                && details.deadline().isBefore(today);
    }
}
