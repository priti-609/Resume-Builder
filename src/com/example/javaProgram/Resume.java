package com.example.javaProgram;

public class Resume {

    private int id;
    private String name;
    private String email;
    private String phone;
    private String skills;
    private String education;

    public Resume(int id, String name, String email, String phone, String skills, String education) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.skills = skills;
        this.education = education;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getSkills() { return skills; }
    public String getEducation() { return education; }
}