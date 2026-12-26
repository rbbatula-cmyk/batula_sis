package com.batula.sis.dao;
import com.batula.sis.util.DBConnection; import java.sql.*;
public class AdminDAO {
 public void register(String u,String hash) throws SQLException {
  try(Connection c=DBConnection.getConnection();PreparedStatement x=c.prepareStatement("INSERT INTO admins(username,password) VALUES(?,?)")){x.setString(1,u);x.setString(2,hash);x.executeUpdate();}
 }
 public String getPasswordHash(String u) throws SQLException {
  try(Connection c=DBConnection.getConnection();PreparedStatement x=c.prepareStatement("SELECT password FROM admins WHERE username=?")){x.setString(1,u);try(ResultSet r=x.executeQuery()){return r.next()?r.getString(1):null;}}
 }
}
