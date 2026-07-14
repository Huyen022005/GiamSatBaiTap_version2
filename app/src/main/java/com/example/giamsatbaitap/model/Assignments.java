package com.example.giamsatbaitap.model;

public class Assignments {
    public String assignmentId;
    public String assignmentTitle;
    public String assighmentPublicUrl;
    public String classId;
   // public String teacherId;
    public String assignmentDescription;
    public long assighmentCreatedTime;
    public long assighmentDeadline;

    public Assignments() {
    }

   // public Assignments(String assignmentId , String assignmentTitle, String assighmentPublicUrl, String classId,String teacherId, String assignmentDescription,long assighmentCreatedTime, long assighmentDeadline) {
    public Assignments(String assignmentId , String assignmentTitle, String assighmentPublicUrl, String classId, String assignmentDescription, long assighmentCreatedTime, long assighmentDeadline) {
        this.assignmentId= assignmentId;
        this.assignmentTitle = assignmentTitle;
        this.assighmentPublicUrl = assighmentPublicUrl;
        this.classId = classId;
        //this.teacherId=teacherId;
        this.assignmentDescription=assignmentDescription;
        this.assighmentCreatedTime = assighmentCreatedTime;
        this.assighmentDeadline = assighmentDeadline;
    }
}
