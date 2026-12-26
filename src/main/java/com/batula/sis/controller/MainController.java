package com.batula.sis.controller;

import com.batula.sis.dao.AdminDAO;
import com.batula.sis.dao.StudentDAO;
import com.batula.sis.model.Student;
import com.batula.sis.util.PasswordUtil;
import com.batula.sis.view.MainFrame;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import java.awt.Component;
import java.awt.Container;
import java.awt.FileDialog;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MainController {
    private final MainFrame v;
    private final AdminDAO admins = new AdminDAO();
    private final StudentDAO students = new StudentDAO();
    private boolean loggedIn = false;
    private String pageBeforeEnrollment = "home";

    public MainController(MainFrame v) {
        this.v = v;
        for (Component c : all(v)) {
            if (c instanceof JButton) {
                final JButton button = (JButton) c;
                button.addActionListener(e -> act(button.getActionCommand()));
            }
        }
    }

    private List<Component> all(Container parent) {
        List<Component> components = new ArrayList<Component>();
        for (Component c : parent.getComponents()) {
            components.add(c);
            if (c instanceof Container) components.addAll(all((Container) c));
        }
        return components;
    }

    private void act(String command) {
        try {
            switch (command) {
                case "LOGIN_PAGE": v.showPage("login"); break;
                case "REGISTER_PAGE": v.showPage("register"); break;
                case "ENROLL_PAGE":
                    pageBeforeEnrollment = loggedIn ? "dashboard" : "home";
                    v.showPage("enroll");
                    break;
                case "HOME": v.showPage("home"); break;
                case "CANCEL_ENROLLMENT": v.showPage(pageBeforeEnrollment); break;
                case "REGISTER": {
                    String username = v.regUser.getText().trim();
                    String password = new String(v.regPass.getPassword());
                    if (username.isEmpty() || password.isEmpty() || !password.equals(new String(v.confirm.getPassword()))) {
                        v.message("Check username and matching passwords."); break;
                    }
                    admins.register(username, PasswordUtil.hash(password));
                    v.message("Admin registered."); v.showPage("login"); break;
                }
                case "LOGIN": {
                    String hash = admins.getPasswordHash(v.loginUser.getText().trim());
                    if (hash != null && hash.equals(PasswordUtil.hash(new String(v.loginPass.getPassword())))) {
                        loggedIn = true; load(""); v.showPage("dashboard");
                    } else v.message("Invalid username or password.");
                    break;
                }
                case "PHOTO": {
                    FileDialog chooser = new FileDialog(v, "Choose student photo", FileDialog.LOAD);
                    chooser.setFilenameFilter((dir, name) -> {
                        String lower = name.toLowerCase();
                        return lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".gif");
                    });
                    chooser.setVisible(true);
                    if (chooser.getFile() != null) {
                        java.io.File selected = new java.io.File(chooser.getDirectory(), chooser.getFile());
                        v.photoPath = selected.getAbsolutePath();
                        v.photoLabel.setText(selected.getName());
                    }
                    break;
                }
                case "SAVE_STUDENT": {
                    LocalDate birthday = v.selectedBirthday();
                    if (v.name.getText().trim().isEmpty()) { v.message("Full name is required."); break; }
                    if (v.age.getText().trim().isEmpty()) { v.message("Age is required."); break; }
                    if (birthday == null) { v.message("Choose a complete, valid birthday."); break; }
                    if (v.selectedSchool() == null) { v.message("Choose an NEMSU campus."); break; }
                    if (v.course.getSelectedIndex() == 0) { v.message("Choose a course."); break; }
                    final int age;
                    try { age = Integer.parseInt(v.age.getText().trim()); }
                    catch (NumberFormatException ex) { v.message("Enter age as a whole number."); break; }
                    if (age < 1 || age > 120) { v.message("Enter a valid age from 1 to 120."); break; }
                    Student student = new Student(v.name.getText().trim(), age, birthday, v.address.getText().trim(), v.email.getText().trim(), v.phone.getText().trim(), v.selectedSchool(), (String) v.year.getSelectedItem(), (String) v.course.getSelectedItem(), v.photoPath);
                    int id = students.insert(student);
                    v.message("Student enrolled successfully. Receipt ID: " + id);
                    if (loggedIn) { load(""); v.showPage("dashboard"); } else v.showPage("home");
                    break;
                }
                case "SEARCH": load(v.search.getText().trim()); break;
                case "REFRESH": v.search.setText(""); load(""); break;
                case "DELETE": {
                    int id = v.selectedId();
                    if (id < 0) { v.message("Select a student first."); break; }
                    if (JOptionPane.showConfirmDialog(v, "Delete selected student?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                        students.delete(id); load(v.search.getText().trim());
                    }
                    break;
                }
                case "LOGOUT": loggedIn = false; v.showPage("home"); break;
                default: break;
            }
        } catch (Throwable ex) { v.showError(ex); }
    }

    private void load(String query) throws Exception { v.showStudents(students.search(query)); }
}
