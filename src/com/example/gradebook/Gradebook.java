package com.example.gradebook;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Gradebook {

    private List<Student> students = new ArrayList<>();
    private List<Grade> grades = new ArrayList<>();
    private int nextId = 1;

    // Add student
    public Student addStudent(String name, String email) {
        Student s = new Student(nextId++, name, email);
        students.add(s);
        return s;
    }

    // Add grade
    public void addGrade(int studentId, String subject, double score) {
        grades.add(new Grade(studentId, subject, score));
    }

    // List all students
    public List<Student> listStudents() {
        return students;
    }

    // List grades by student
    public List<Grade> getGradesForStudent(int studentId) {
        List<Grade> result = new ArrayList<>();
        for (Grade g : grades) {
            if (g.getStudentId() == studentId) {
                result.add(g);
            }
        }
        return result;
    }

    // Calculate average
    public double getAverage(int studentId) {
        List<Grade> list = getGradesForStudent(studentId);
        if (list.isEmpty()) return 0;
        double total = 0;
        for (Grade g : list) {
            total += g.getScore();
        }
        return total / list.size();
    }

    // Find student
    public Optional<Student> findById(int id) {
        return students.stream()
                .filter(s -> s.getId() == id)
                .findFirst();
    }
}