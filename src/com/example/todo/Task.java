package com.example.todo;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

public class Task implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private String title;
    private String description;
    private TaskStatus status;
    private LocalDate dueDate;   
    private Priority priority;  
    public Task(int id, String title, String description, LocalDate dueDate, Priority priority) {
        this.id = id;
        this.title = Objects.requireNonNull(title, "title");
        this.description = description == null ? "" : description;
        this.status = TaskStatus.PENDING;
        this.dueDate = dueDate;
        this.priority = (priority == null) ? Priority.MEDIUM : priority;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public TaskStatus getStatus() { return status; }
    public LocalDate getDueDate() { return dueDate; }
    public Priority getPriority() { return priority; }

    public void setTitle(String title) { this.title = Objects.requireNonNull(title); }
    public void setDescription(String description) { this.description = (description == null ? "" : description); }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public void setPriority(Priority priority) { this.priority = (priority == null ? Priority.MEDIUM : priority); }

    public void markDone() { this.status = TaskStatus.DONE; }
    public void markPending() { this.status = TaskStatus.PENDING; }

    @Override
    public String toString() {
        String box = (status == TaskStatus.DONE) ? "[✓]" : "[ ]";
        String dd = (dueDate == null) ? "-" : dueDate.toString();
        return String.format("%s #%d  %-12s  %-5s  due:%-10s  %s",
                box, id, priority, status, dd, title);
    }
}