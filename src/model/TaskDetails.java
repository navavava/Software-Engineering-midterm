package model;

import java.time.LocalDate;

public record TaskDetails(String title, Priority priority, LocalDate deadline) {
    public TaskDetails {
        title = title == null ? "" : title.strip();
        if (title.isEmpty() || title.codePointCount(0, title.length()) > 80) {
            throw new IllegalArgumentException("Title must contain 1 to 80 characters.");
        }
        if (priority == null) {
            throw new IllegalArgumentException("Priority is required.");
        }
    }

    public boolean hasDeadline() {
        return deadline != null;
    }
}
