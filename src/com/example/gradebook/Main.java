package com.example.gradebook;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Gradebook gb = new Gradebook();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== STUDENT GRADEBOOK =====");
            System.out.println("1) Add Student");
            System.out.println("2) Add Grade");
            System.out.println("3) List Students");
            System.out.println("4) Show Student Report");
            System.out.println("0) Exit");
            System.out.print("Choose: ");
            String option = sc.nextLine();

            try {
                switch (option) {
                    case "1": addStudent(sc, gb); break;
                    case "2": addGrade(sc, gb); break;
                    case "3": listStudents(gb); break;
                    case "4": showReport(sc, gb); break;
                    case "0": 
                        System.out.println("Goodbye!");
                        return;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void addStudent(Scanner sc, Gradebook gb) {
        System.out.print("Name: ");
        String name = sc.nextLine();
        System.out.print("Email: ");
        String email = sc.nextLine();
        Student s = gb.addStudent(name, email);
        System.out.println("Added: " + s);
    }

    private static void addGrade(Scanner sc, Gradebook gb) {
        System.out.print("Student ID: ");
        int id = Integer.parseInt(sc.nextLine());
        System.out.print("Subject: ");
        String subject = sc.nextLine();
        System.out.print("Score: ");
        double score = Double.parseDouble(sc.nextLine());
        gb.addGrade(id, subject, score);
        System.out.println("Grade added!");
    }

    private static void listStudents(Gradebook gb) {
        List<Student> list = gb.listStudents();
        if (list.isEmpty()) {
            System.out.println("(No students)");
            return;
        }
        System.out.println("\nStudents:");
        list.forEach(System.out::println);
    }

    private static void showReport(Scanner sc, Gradebook gb) {
        System.out.print("Student ID: ");
        int id = Integer.parseInt(sc.nextLine());

        var studentOpt = gb.findById(id);
        if (studentOpt.isEmpty()) {
            System.out.println("Not found");
            return;
        }

        Student s = studentOpt.get();
        System.out.println("\nReport for " + s.getName());
        List<Grade> g = gb.getGradesForStudent(id);

        if (g.isEmpty()) {
            System.out.println("No grades yet");
        } else {
            g.forEach(System.out::println);
            System.out.printf("Average: %.2f%n", gb.getAverage(id));
        }
    }
}