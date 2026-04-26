package com.example.studentattandance.models;

public class ClassModel {
    public int id;
    public String name;
    public String department;
    public int presentCount;
    public int absentCount;

    public ClassModel(int id, String name, String department, int presentCount, int absentCount) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.presentCount = presentCount;
        this.absentCount = absentCount;
    }
}
