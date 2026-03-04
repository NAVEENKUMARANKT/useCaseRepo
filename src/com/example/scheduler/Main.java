package com.example.scheduler;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Path dir = Paths.get("data");
        CsvStorage storage = new CsvStorage(
                dir.resolve("services.csv"),
                dir.resolve("staff.csv"),
                dir.resolve("appointments.csv")
        );
        ScheduleService scheduler = new ScheduleService();

        // Load existing data
        try {
            var svc = storage.loadServices();
            var stf = storage.loadStaff();
            var aps = storage.loadAppointments();
            scheduler.clearAndLoad(svc, stf, aps);
            System.out.println("✓ Loaded: " + svc.size() + " services, " + stf.size() + " staff, " + aps.size() + " appointments");
        } catch (Exception e) {
            System.out.println("Starting fresh: " + e.getMessage());
        }

        // Seed a couple for first-time convenience (only if empty)
        if (scheduler.listServices().isEmpty()) {
            scheduler.addService("Haircut", 30);
            scheduler.addService("Facial", 45);
        }
        if (scheduler.listStaff().isEmpty()) {
            scheduler.addStaff("Priya");
            scheduler.addStaff("Arun");
        }

        try (Scanner sc = new Scanner(System.in)) {
            loop(sc, scheduler, storage);
        }
    }

    private static void loop(Scanner sc, ScheduleService scheduler, CsvStorage storage) {
        while (true) {
            System.out.println("\n--- Appointment Scheduler ---");
            System.out.println("1) List services");
            System.out.println("2) List staff");
            System.out.println("3) Add service");
            System.out.println("4) Add staff");
            System.out.println("5) Book appointment");
            System.out.println("6) List appointments for day");
            System.out.println("7) Cancel appointment");
            System.out.println("8) Save");
            System.out.println("0) Exit");
            System.out.print("Choose: ");
            String ch = sc.nextLine().trim();

            try {
                switch (ch) {
                    case "1": scheduler.listServices().forEach(System.out::println); break;
                    case "2": scheduler.listStaff().forEach(System.out::println); break;
                    case "3": addService(sc, scheduler); break;
                    case "4": addStaff(sc, scheduler); break;
                    case "5": book(sc, scheduler); break;
                    case "6": listDay(sc, scheduler); break;
                    case "7": cancel(sc, scheduler); break;
                    case "8": save(storage, scheduler); break;
                    case "0":
                        save(storage, scheduler);
                        System.out.println("Bye!");
                        return;
                    default:
                        System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
    }

    private static void addService(Scanner sc, ScheduleService scheduler) {
        System.out.print("Service name: ");
        String name = sc.nextLine().trim();
        System.out.print("Duration (minutes): ");
        int mins = Integer.parseInt(sc.nextLine().trim());
        System.out.println("Added: " + scheduler.addService(name, mins));
    }

    private static void addStaff(Scanner sc, ScheduleService scheduler) {
        System.out.print("Staff name: ");
        String name = sc.nextLine().trim();
        System.out.println("Added: " + scheduler.addStaff(name));
    }

    private static void book(Scanner sc, ScheduleService scheduler) {
        System.out.print("Staff ID: ");
        int staffId = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Service ID: ");
        int serviceId = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Client name: ");
        String client = sc.nextLine().trim();

        System.out.print("Date (yyyy-mm-dd): ");
        LocalDate date = LocalDate.parse(sc.nextLine().trim());
        System.out.print("Start time (HH:mm, e.g., 09:30): ");
        LocalTime time = LocalTime.parse(sc.nextLine().trim());

        LocalDateTime start = LocalDateTime.of(date, time);
        var ap = scheduler.book(staffId, serviceId, client, start);
        System.out.println("Booked: " + ap);
    }

    private static void listDay(Scanner sc, ScheduleService scheduler) {
        System.out.print("Date (yyyy-mm-dd, blank=today): ");
        String ds = sc.nextLine().trim();
        LocalDate d = ds.isEmpty() ? LocalDate.now() : LocalDate.parse(ds);
        var list = scheduler.listDay(d);
        if (list.isEmpty()) System.out.println("(no appointments)");
        else list.forEach(System.out::println);
    }

    private static void cancel(Scanner sc, ScheduleService scheduler) {
        System.out.print("Appointment ID to cancel: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.println(scheduler.cancel(id) ? "Cancelled." : "Not found.");
    }

    private static void save(CsvStorage storage, ScheduleService scheduler) {
        try {
            storage.save(
                    scheduler.listServices(),
                    scheduler.listStaff(),
                    scheduler.allAppointments()
            );
            System.out.println("✓ Saved to:\n  " + storage.getServicesPath().toAbsolutePath() +
                    "\n  " + storage.getStaffPath().toAbsolutePath() +
                    "\n  " + storage.getApptsPath().toAbsolutePath());
        } catch (Exception e) {
            System.err.println("Save failed: " + e.getMessage());
        }
    }
}