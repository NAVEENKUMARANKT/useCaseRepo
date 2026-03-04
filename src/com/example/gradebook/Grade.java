package com.example.gradebook;

public class Grade {
    private int studentId;
    private String subject;
    private double score;

    public Grade(int studentId, String subject, double score) {
        this.studentId = studentId;
        this.subject = subject;
        this.score = score;
    }

    public int getStudentId() { return studentId; }
    public String getSubject() { return subject; }
    public double getScore() { return score; }

    @Override
    public String toString() {
        return "Student #" + studentId + " | " + subject + " = " + score;
    }
}