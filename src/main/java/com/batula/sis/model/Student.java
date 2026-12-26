package com.batula.sis.model;
import java.time.LocalDate;
public class Student {
 private int id, age; private String name,address,email,phone,school,year,course,photo; private LocalDate birthday;
 public Student(int id,String name,int age,LocalDate birthday,String address,String email,String phone,String school,String year,String course,String photo){
  this.id=id;this.name=name;this.age=age;this.birthday=birthday;this.address=address;this.email=email;this.phone=phone;this.school=school;this.year=year;this.course=course;this.photo=photo;
 }
 public Student(String name,int age,LocalDate birthday,String address,String email,String phone,String school,String year,String course,String photo){
  this(0,name,age,birthday,address,email,phone,school,year,course,photo);
 }
 public int getId(){return id;} public int getAge(){return age;} public String getName(){return name;}
 public LocalDate getBirthday(){return birthday;} public String getAddress(){return address;} public String getEmail(){return email;}
 public String getPhone(){return phone;} public String getSchool(){return school;} public String getYear(){return year;}
 public String getCourse(){return course;} public String getPhoto(){return photo;}
}
