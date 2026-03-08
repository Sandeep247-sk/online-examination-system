package com.exam.model;

public class Result {
    private String studentId;
    private int score;
    private int totalQuestions;

    public Result(String studentId, int score, int totalQuestions) {
        this.studentId = studentId;
        this.score = score;
        this.totalQuestions = totalQuestions;
    }

    public String getStudentId() { return studentId; }
    public int getScore() { return score; }
    public int getTotalQuestions() { return totalQuestions; }

    public double getPercentage() {
        return ((double) score / totalQuestions) * 100;
    }
}
