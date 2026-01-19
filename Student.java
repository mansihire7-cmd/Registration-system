package com.company.model;

public class Student {

    private int id;
    private int prn;
    private String name;
    private String email;
    private int age;
    private String gender;


    // DB-related
    private int courseId;        // for insert/update
    private String courseName;   // for display

    // Constructor for FETCH (JOIN result)
    public Student(int id, int prn,String name, String email, int age,String gender, String courseName) {
        this.id = id;
        this.prn=prn;
        this.name = name;
        this.email = email;
        this.age = age;
        this.gender = gender;
        this.courseName = courseName;
    }

    // Constructor for INSERT / UPDATE
    public Student(int prn, String name, String email, int age, String gender, int courseId) {
        this.prn = prn;
        this.name = name;
        this.email = email;
        this.age = age;
        this.gender = gender ;
        this.courseId = courseId;
    }

    // Full constructor (optional)
    public Student(int id, int prn, String name, String email, int age, int courseId) {
        this.id = id;
        this.prn =prn;
        this.name = name;
        this.email = email;
        this.age = age;
        this.courseId = courseId;
    }

    // Getters
    public int getId() { return id; }
    public int getPrn(){return prn;}
    public String getName() { return name; }
    public String getEmail() { return email; }
    public int getAge() { return age; }
    public String getGender() { return gender; }


    public int getCourseId() { return courseId; }
    public String getCourseName() { return courseName; }

    // Setters (needed for update feature)
    public void setId(int id) { this.id = id; }
    public void setPrn(int prn){ this.prn =prn;}
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setAge(int age) { this.age = age; }
    public void setGender(String gender) {this.gender = gender;}
    public void setCourseId(int courseId) { this.courseId = courseId; }
}
