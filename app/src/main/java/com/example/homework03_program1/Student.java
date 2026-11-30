package com.example.homework03_program1;

/*
 * Name: Madison McKinney
 * Date: November 26, 2026
 * Description: Keeps the information for one student.
 */
public class Student
{
    public String firstName;
    public String lastName;
    public String username;
    public String email;
    public int age;
    public double gpa;
    public String major;

    public Student(String firstName, String lastName, String username, String email, int age, double gpa, String major)
    {
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.email = email;
        this.age = age;
        this.gpa = gpa;
        this.major = major;
    }
}
