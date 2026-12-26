JAVA SWING + SQLITE STUDENT INFORMATION SYSTEM (MVC)
Open/import this folder as a Maven project in NetBeans or IntelliJ IDEA. Maven
will download the SQLite JDBC driver and add it to the runtime classpath.

The application creates student_information.db and its tables automatically
in the current working directory on first launch. database.sql contains the
same schema if you want to create the tables manually with a SQLite tool.
No database server, username, or password is required.

Run com.batula.sis.App from the IDE, or run `mvn clean compile exec:java` from
this folder. The SQLite driver is provided by the Maven dependency; no separate
driver JAR setup is needed.

MVC:
Model: Student.java stores student information.
View: MainFrame.java displays Swing screens.
Controller: MainController.java handles button events and application flow.
DAO: AdminDAO.java and StudentDAO.java perform SQL queries.
Utility: DBConnection.java and PasswordUtil.java provide shared functions.

This is a starter MVC implementation. It includes admin registration/login, student enrollment,
photo path selection, student search/listing, deletion, and a basic enrollment confirmation.
The interface and receipt are simplified from the original Python application.
