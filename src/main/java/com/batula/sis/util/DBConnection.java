package com.batula.sis.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnection {
 private static final String URL = "jdbc:sqlite:student_information.db";

 public static Connection getConnection() throws SQLException {
  Connection connection = DriverManager.getConnection(URL);
  try (Statement statement = connection.createStatement()) {
   statement.execute("PRAGMA foreign_keys = ON");
   statement.execute("CREATE TABLE IF NOT EXISTS admins ("
     + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
     + "username TEXT NOT NULL UNIQUE, "
     + "password TEXT NOT NULL)");
   statement.execute("CREATE TABLE IF NOT EXISTS students ("
     + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
     + "fullname TEXT NOT NULL, "
     + "age INTEGER NOT NULL, "
     + "birthday TEXT NOT NULL, "
     + "address TEXT NOT NULL, "
     + "email TEXT NOT NULL, "
     + "phone TEXT NOT NULL, "
     + "school TEXT NOT NULL, "
     + "year_level TEXT NOT NULL, "
     + "course TEXT NOT NULL, "
     + "image_path TEXT)");
  } catch (SQLException e) {
   connection.close();
   throw e;
  }
  return connection;
 }
}
