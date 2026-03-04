package com.example.todo;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Path data = Paths.get("data", "tasks.csv");
        CsvStorage storage = new CsvStorage(data);
        TaskManager manager = new TaskManager();

        // Load existing tasks
        try {
            var loaded = storage.load();
            manager.clearAndLoad(loaded);
            System.out.println("✓ Loaded " + loaded.size() + " task(s) from " + storage.getPath().toAbsolutePath());
        } catch (Exception e) {
            System.out.println("No existing tasks or failed to load. Starting fresh.");
        }

        try (Scanner sc = new Scanner(System.in)) {
            loop(sc, manager, storage);
        }
    }

    private static void loop(Scanner sc, TaskManager manager, CsvStorage storage) {
        while (true) {
            System.out.println("\n--- Personal To-Do Manager ---");
            System.out.println("1) List all");
            System.out.println("2) List pending");
            System.out.println("3) List done");
            System.out.println("4) Add task");
            System.out.println("5) Mark done");
            System.out.println("6) Mark pending");
            System.out.println("7) Delete task");
            System.out.println("8) Save");
            System.out.println("0) Exit");
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();

            try {
                switch (choice) {
                    case "1": list(manager.listAllSorted()); break;
                    case "2": list(manager.listByStatus(TaskStatus.PENDING)); break;
                    case "3": list(manager.listByStatus(TaskStatus.DONE)); break;
                    case "4": add(sc, manager); break;
                    case "5": mark(sc, manager, true); break;
                    case "6": mark(sc, manager, false); break;
                    case "7": delete(sc, manager); break;
                    case "8": save(storage, manager); break;
                    case "0":
                        save(storage, manager); // auto-save on exit
                        System.out.println("Bye!");
                        return;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
    }

    private static void list(List<Task> tasks) {
        if (tasks.isEmpty()) {
            System.out.println("(no tasks)");
            return;
        }
        System.out.println("ID  | Details");
        System.out.println("----+---------------------------------------------------------------");
        for (Task t : tasks) {
            System.out.println(t);
        }
    }

    private static void add(Scanner sc, TaskManager manager) {
        System.out.print("Title: ");
        String title = sc.nextLine().trim();
        if (title.isEmpty()) { System.out.println("Title required."); return; }

        System.out.print("Description (optional): ");
        String desc = sc.nextLine();

        System.out.print("Due date (yyyy-mm-dd, blank=none): ");
        String ds = sc.nextLine().trim();
        LocalDate due = ds.isEmpty() ? null : LocalDate.parse(ds);

        System.out.print("Priority (LOW/MEDIUM/HIGH, default=MEDIUM): ");
        String ps = sc.nextLine().trim().toUpperCase();
        Priority pri = (ps.isEmpty()) ? Priority.MEDIUM : Priority.valueOf(ps);

        Task t = manager.add(title, desc, due, pri);
        System.out.println("Added: " + t);
    }

    private static void mark(Scanner sc, TaskManager manager, boolean done) {
        System.out.print("Task ID: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        boolean ok = done ? manager.markDone(id) : manager.markPending(id);
        System.out.println(ok ? "Updated." : "Task not found.");
    }

    private static void delete(Scanner sc, TaskManager manager) {
        System.out.print("Task ID to delete: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Confirm (y/N): ");
        if (!"y".equalsIgnoreCase(sc.nextLine().trim())) { System.out.println("Cancelled."); return; }
        System.out.println(manager.remove(id) ? "Deleted." : "Task not found.");
    }

    private static void save(CsvStorage storage, TaskManager manager) {
        try {
            storage.save(manager.all());
            System.out.println("✓ Saved to " + storage.getPath().toAbsolutePath());
        } catch (Exception e) {
            System.err.println("Save failed: " + e.getMessage());
        }
    }
}