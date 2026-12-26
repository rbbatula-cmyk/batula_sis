package com.batula.sis.dao;
import com.batula.sis.model.Student;
import com.batula.sis.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
public class StudentDAO {
 public int insert(Student s) throws SQLException {
  String q="INSERT INTO students(fullname,age,birthday,address,email,phone,school,year_level,course,image_path) VALUES(?,?,?,?,?,?,?,?,?,?)";
  try(Connection c=DBConnection.getConnection();PreparedStatement x=c.prepareStatement(q)){
   x.setString(1,s.getName());x.setInt(2,s.getAge());x.setString(3,s.getBirthday().toString());x.setString(4,s.getAddress());
   x.setString(5,s.getEmail());x.setString(6,s.getPhone());x.setString(7,s.getSchool());x.setString(8,s.getYear());
   x.setString(9,s.getCourse());x.setString(10,s.getPhoto());
   if(x.executeUpdate()!=1)throw new SQLException("Database did not insert the student record.");
   try(Statement statement=c.createStatement();ResultSet r=statement.executeQuery("SELECT last_insert_rowid()")){
    if(r.next())return r.getInt(1);
   }
  } throw new SQLException("No generated student ID.");
 }
 public List<Student> search(String term) throws SQLException {
  List<Student> out=new ArrayList<>(); String q="SELECT * FROM students WHERE fullname LIKE ? OR email LIKE ? OR phone LIKE ? OR school LIKE ? ORDER BY fullname";
  try(Connection c=DBConnection.getConnection();PreparedStatement x=c.prepareStatement(q)){
   String k="%"+term+"%";for(int i=1;i<=4;i++)x.setString(i,k);
   try(ResultSet r=x.executeQuery()){while(r.next())out.add(new Student(r.getInt("id"),r.getString("fullname"),r.getInt("age"),parseBirthday(r.getString("birthday")),r.getString("address"),r.getString("email"),r.getString("phone"),r.getString("school"),r.getString("year_level"),r.getString("course"),r.getString("image_path")));}
  } return out;
 }
 private LocalDate parseBirthday(String stored) throws SQLException {
  if(stored==null||stored.trim().isEmpty())throw new SQLException("Student birthday is empty in the database.");
  try{return LocalDate.parse(stored.trim());}
  catch(java.time.format.DateTimeParseException ignored){
   try{return Instant.ofEpochMilli(Long.parseLong(stored.trim())).atZone(ZoneId.systemDefault()).toLocalDate();}
   catch(RuntimeException ex){throw new SQLException("Invalid student birthday stored in the database: "+stored,ex);}
  }
 }
 public void delete(int id) throws SQLException {try(Connection c=DBConnection.getConnection();PreparedStatement x=c.prepareStatement("DELETE FROM students WHERE id=?")){x.setInt(1,id);x.executeUpdate();}}
}
