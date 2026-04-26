package com.example.studentattandance.models;

public class StudentModel {
    public int id;
    public String studentId; // Roll/ID
    public String name;
    public String session;
    public String gender;
    public String address;
    public int classId;
    public String status; // Present, Absent or null/empty

    public StudentModel(int id, String studentId, String name, String session, String gender, String address, int classId) {
        this.id = id;
        this.studentId = studentId;
        this.name = name;
        this.session = session;
        this.gender = gender;
        this.address = address;
        this.classId = classId;
    }

    public StudentModel(int id, String studentId, String name, String session, String gender, String address, int classId, String status) {
        this(id, studentId, name, session, gender, address, classId);
        this.status = status;
    }
}
