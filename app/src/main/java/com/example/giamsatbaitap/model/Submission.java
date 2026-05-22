package com.example.giamsatbaitap.model;

public class Submission {
    public String sumissionId;
    public String studentId;
    public String assignmentId;
    public long submissionTime;


     public Submission(){};

    public Submission(String sumissionId, String studentId, String assignmentId, long submissionTime) {
        this.sumissionId = sumissionId;
        this.studentId = studentId;
        this.assignmentId = assignmentId;
        this.submissionTime = submissionTime;
    }
}