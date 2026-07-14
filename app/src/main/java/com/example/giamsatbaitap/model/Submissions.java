package com.example.giamsatbaitap.model;

public class Submissions {
    public String sumissionId;
    public String studentId;
    public String assignmentId;
    public String submissionPublicUrl;
    public String question;
    public long submissionTime;



     public Submissions(){};

    public Submissions(String sumissionId, String studentId, String assignmentId, String submissionPublicUrl, String question, long submissionTime) {
        this.sumissionId = sumissionId;
        this.studentId = studentId;
        this.assignmentId = assignmentId;
        this.submissionPublicUrl=submissionPublicUrl;
        this.question= question;
        this.submissionTime = submissionTime;
    }


}