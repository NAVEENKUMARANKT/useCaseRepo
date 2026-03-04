package com.example.todo;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class TaskManager {
    private final Map<Integer, Task> tasks = new HashMap<>();
    private int nextId = 1;

    public Task add(String title, String description, LocalDate dueDate, Priority priority) {
        Task t = new Task(nextId++, title, description, dueDate, priority);
        tasks.put(t.getId(), t);
        return t;
    }

    public boolean remove(int id) {
        return tasks.remove(id) != null;
    }

    public Optional<Task> find(int id) {
        return Optional.ofNullable(tasks.get(id));
    }

    public boolean markDone(int id) {
        Task t = tasks.get(id);
        if (t == null) return false;
        t.markDone();
        return true;
    }

    public boolean markPending(int id) {
        Task t = tasks.get(id);
        if (t == null) return false;
        t.markPending();
        return true;
    }

    public List<Task> listAllSorted() {
        return tasks.values().stream()
                .sorted(Comparator
                        .comparing(Task::getStatus) // PENDING first (enum order)
                        .thenComparing((Task t) -> Optional.ofNullable(t.getDueDate()).orElse(LocalDate.MAX))
                        .thenComparing((Task t) -> -t.getPriority().ordinal()) // HIGH first
                        .thenComparing(Task::getId))
                .collect(Collectors.toList());
    }

    public List<Task> listByStatus(TaskStatus status) {
        return listAllSorted().stream()
                .filter(t -> t.getStatus() == status)
                .collect(Collectors.toList());
    }

    public Collection<Task> all() {
        return Collections.unmodifiableCollection(tasks.values());
    }

    public void clearAndLoad(Collection<Task> loaded) {
        tasks.clear();
        int maxId = 0;
        for (Task t : loaded) {
            tasks.put(t.getId(), t);
            if (t.getId() > maxId) maxId = t.getId();
        }
        nextId = maxId + 1;
    }
}